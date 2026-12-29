/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * Vanished Dungeon
 * Copyright (C) 2026 Catailog
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package dev.catailog.vanisheddungeon.actors.hero;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Bleeding;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.FlavourBuff;
import dev.catailog.vanisheddungeon.actors.buffs.HarpoonRopes;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.items.weapon.missiles.HarpoonShot;
import dev.catailog.vanisheddungeon.levels.FightZone;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.mechanics.Ballistica;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collections;

//작살잡이의 3티어와 심해, 작살비의 4티어
public class HarpoonerTalents {

	private HarpoonerTalents() {
	}

	private static final float[] PIERCING = { 0.4f, 0.6f, 0.8f };
	private static final float[] SLACK = { 0.35f, 0.2f, 0f };
	private static final float[] QUICK_REEL = { 0.2f, 0.35f, 0.5f };
	private static final float[] EBB_COOLDOWN = { 30f, 25f, 20f };
	private static final float[] SPARE_ROPE = { 7f, 4f, 1f };
	private static final float[] FANG = { 2f, 2.5f, 3f, 3.5f };
	public static final float FANG_COOLDOWN = 50f;
	private static final float[] WOUND = { 0.3f, 0.4f, 0.5f, 0.6f };
	private static final float[] DROWNING = { 0.15f, 0.25f, 0.35f, 0.45f };
	private static final float[] WHALE = { 0.2f, 0.35f, 0.5f, 0.65f };
	private static final float[] SECOND_COOLDOWN = { 30f, 25f, 20f, 15f };
	private static final float[] VOLLEY = { 0.5f, 0.6f, 0.7f, 0.8f };
	public static final float VOLLEY_COOLDOWN = 100f;
	private static final int VOLLEY_RANGE = 3;
	private static final float[] BUNDLE = { 0.4f, 0.45f, 0.5f, 0.55f };
	private static final int BUNDLE_OTHERS = 2;
	private static final float[] RETURNING = { 0.5f, 0.7f, 0.9f, 1.1f };

	private static float at( float[] table, Hero hero, Talent talent ) {
		return PirateTalents.pick( table, PirateTalents.rank( hero, talent ) );
	}

	//배우기 전에도 주문 설명에는 첫 랭크의 값을 보인다
	private static float shown( float[] table, Hero hero, Talent talent ) {
		return PirateTalents.pick( table, Math.max( 1, PirateTalents.rank( hero, talent ) ) );
	}

	public static float ebbCooldown( Hero hero ) {
		return shown( EBB_COOLDOWN, hero, Talent.EBB_TIDE );
	}

	public static float fangPower( Hero hero ) {
		return shown( FANG, hero, Talent.ABYSSAL_FANG );
	}

	public static float secondCooldown( Hero hero ) {
		return shown( SECOND_COOLDOWN, hero, Talent.SECOND_HARPOON );
	}

	public static float volleyPower( Hero hero ) {
		return shown( VOLLEY, hero, Talent.HARPOON_VOLLEY );
	}

	public static float bundlePower( Hero hero ) {
		return at( BUNDLE, hero, Talent.HARPOON_BUNDLE );
	}

	public static float piercingPower( Hero hero ) {
		return at( PIERCING, hero, Talent.PIERCING_HARPOON );
	}

	// *** 핵심이 부르는 자리 ***

	//작살로 입히는 피해에 더하는 비율
	static void harpoonBonus( Hero hero, Char enemy, HarpoonShot shot, TalentDamage sum ) {
		if (enemy.touchesWater()) sum.add( at( DROWNING, hero, Talent.DROWNING ) );
		if (Char.hasProp( enemy, Char.Property.LARGE ) || enemy.staysPut() || Char.isBoss( enemy )) sum.add( at( WHALE, hero, Talent.WHALE_HUNT ) );
	}

	//작살이 꽂힌 동안 이동 속도가 감소하는 비율
	static float ropeSlow( Hero hero, float slow ) {
		return hero.hasTalent( Talent.SLACK_ROPE ) ? at( SLACK, hero, Talent.SLACK_ROPE ) : slow;
	}

	//적에게서 작살을 뽑은 뒤. 적이 그 피해로 쓰러졌을 수도 있다
	static void onPulledOut( Hero hero, Char ch, boolean hit ) {
		if (!ch.isAlive()) return;
		float wound = at( WOUND, hero, Talent.OPEN_WOUND );
		if (hit && wound > 0f && !ch.isImmune( Bleeding.class )) {
			Buff.affect( ch, Bleeding.class ).set( HarpoonShot.roll( hero ) * wound );
		}
	}

	//작살이 from에서 영웅에게 돌아올 때. 이번에 함께 뽑힌 적(stuck)은 뽑는 피해만 받는다
	static void onReturned( Hero hero, int from, ArrayList<Char> stuck ) {
		float power = at( RETURNING, hero, Talent.RETURNING_HARPOON );
		if (power <= 0f || from == hero.pos) return;
		for (int cell : new Ballistica( from, hero.pos, Ballistica.WONT_STOP ).path) {
			if (cell == hero.pos) return;
			Char ch = Actor.findChar( cell );
			if (ch != null && ch.isAlive() && ch.isFoe() && !stuck.contains( ch )) hero.shoot( ch, HarpoonShot.sure( power ) );
		}
	}

	//당기기 한 번이 모두 끝난 뒤
	static void onPulled( Hero hero ) {
		onPulled( hero, PirateTalents.pullsFree( hero ) ? 0f : 1f );
	}

	private static void onPulled( Hero hero, float turns ) {
		//당기는 데 쓴 턴이 지난 바로 다음 차례까지
		if (hero.hasTalent( Talent.QUICK_REEL )) Buff.prolong( hero, ReelReady.class, turns );
	}

	//저절로 빠지거나 줄이 끊어진 뒤의 대기
	static float slipCooldown( Hero hero, float base ) {
		return hero.hasTalent( Talent.SPARE_ROPE ) ? at( SPARE_ROPE, hero, Talent.SPARE_ROPE ) : base;
	}

	// *** 쏠 때 ***

	private static boolean shown( Char ch ) {
		return ch.visibleToHero() && !ch.stealthedFromHero();
	}

	//궤적 미리보기에 그릴 길. 보이는 적에서만 멈추고, 꿰뚫을 적과 그 뒤의 적이 모두 보일 때만 지나간다
	public static Ballistica shotPath( Hero hero, int picked ) {
		int aimed = PirateTalents.wallFace( hero, picked );
		Char front = pierced( hero, aimed );
		Char next = front == null ? null : behind( hero, aimed, front );
		if (next != null && shown( front ) && shown( next )) return new Ballistica( hero.pos, next.pos, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID );
		//STOP_CHARS로 그으면 미리보기가 바꾼 벽이 아니라 고른 칸으로 다시 그어 실제와 어긋난다
		Ballistica path = new Ballistica( hero.pos, aimed, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID );
		for (int i = 1; i < path.dist; i++) {
			Char ch = path.charHitAt( path.path.get( i ) );
			if (ch == null || !shown( ch )) continue;
			path.collisionPos = ch.pos;
			path.dist = i;
			break;
		}
		return path;
	}

	//겨눈 적의 앞을 막은 적. 꿰뚫을 것이 없으면 null
	public static Char pierced( Hero hero, int aimed ) {
		if (!hero.hasTalent( Talent.PIERCING_HARPOON )) return null;
		Char front = inTheWay( hero, aimed, null );
		return front == null || !front.isFoe() || behind( hero, aimed, front ) == null ? null : front;
	}

	//front를 꿰뚫은 작살이 꽂힐 적. 그 뒤로 처음 닿는 것이 적이 아니면 null
	public static Char behind( Hero hero, int aimed, Char front ) {
		Char next = inTheWay( hero, aimed, front );
		if (next == null) next = Actor.findChar( aimed );
		return next != null && next.isFoe() ? next : null;
	}

	//겨눈 칸보다 앞에서 after 다음으로 처음 닿는 캐릭터. 적이 아닐 수도 있다
	private static Char inTheWay( Hero hero, int aimed, Char after ) {
		Ballistica line = new Ballistica( hero.pos, aimed, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID );
		if (line.collisionPos != aimed) return null;
		boolean passed = after == null;
		for (int i = 1; i < line.dist; i++) {
			Char ch = line.charHitAt( line.path.get( i ) );
			if (ch == null) continue;
			if (passed) return ch;
			if (ch == after) passed = true;
		}
		return null;
	}

	private static boolean reaches( Hero hero, Mob mob ) {
		return new Ballistica( hero.pos, mob.pos, Ballistica.PROJECTILE ).collisionPos == mob.pos;
	}

	//겨눈 적과 함께 작살이 꽂힐 적. 가까운 순서
	public static ArrayList<Char> bundled( Hero hero, Char main ) {
		ArrayList<Char> others = new ArrayList<>();
		if (!hero.hasTalent( Talent.HARPOON_BUNDLE )) return others;
		for (Mob mob : hero.getVisibleEnemies()) {
			if (mob != main && mob.isAlive() && PirateTalents.sees( hero, mob.pos ) && reaches( hero, mob )) others.add( mob );
		}
		Collections.sort( others, ( a, b ) -> Float.compare( Dungeon.level.trueDistance( hero.pos, a.pos ), Dungeon.level.trueDistance( hero.pos, b.pos ) ) );
		while (others.size() > BUNDLE_OTHERS) others.remove( others.size() - 1 );
		return others;
	}

	//작살을 뽑은 직후라 이번에 쏘는 데 턴이 들지 않는지
	public static boolean shotIsFree( Hero hero ) {
		ReelReady ready = hero.buff( ReelReady.class );
		if (ready == null) return false;
		ready.detach();
		if (Random.Float() >= at( QUICK_REEL, hero, Talent.QUICK_REEL )) return false;
		TalentAnnounce.show( hero, Talent.QUICK_REEL );
		return true;
	}

	//쏜 쪽의 반대로 밀려날 칸. 밀려날 수 없으면 -1
	public static int recoilCell( Hero hero, int aimed ) {
		if (hero.rooted) return -1;
		Level level = Dungeon.level;
		int step = new Ballistica( hero.pos, aimed, Ballistica.WONT_STOP ).path.get( 1 );
		int back = 2 * hero.pos - step;
		if (!level.insideMap( back ) || !level.passable[back] || level.solid[back] || Actor.findChar( back ) != null) return -1;
		return FightZone.keepsIn( hero, back ) ? -1 : back;
	}

	// *** 작살 세례 ***

	public static ArrayList<Char> volleyTargets( Hero hero ) {
		ArrayList<Char> targets = new ArrayList<>();
		for (Mob mob : hero.getVisibleEnemies()) {
			if (mob.isAlive() && Dungeon.level.distance( hero.pos, mob.pos ) <= VOLLEY_RANGE && PirateTalents.sees( hero, mob.pos )
					&& HarpoonRopes.taut( hero.pos, mob.pos )) targets.add( mob );
		}
		return targets;
	}

	//모두 꽂힌 순간부터 끌어오기까지
	public static void volley( Hero hero, ArrayList<Char> targets ) {
		float power = volleyPower( hero );
		for (Char ch : targets) {
			if (ch.isAlive()) hero.shoot( ch, HarpoonShot.sure( power ) );
		}
		for (Char ch : targets) {
			int from = ch.pos;
			PirateTalents.flyBack( hero, from );
			if (ch.isAlive()) PirateTalents.pullOut( hero, ch, power );
			onReturned( hero, from, targets );
		}
		PirateTalents.reelAll( hero, targets );
		onPulled( hero, 1f );
	}

	// *** 버프 ***

	//뽑은 직후인지만 기억한다. 발동하면 글로 알린다
	public static class ReelReady extends FlavourBuff {
	}
}
