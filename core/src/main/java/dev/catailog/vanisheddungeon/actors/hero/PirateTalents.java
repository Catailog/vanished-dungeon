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

import dev.catailog.vanisheddungeon.effects.HarpoonRope;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.watabou.utils.PointF;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.Drag;
import dev.catailog.vanisheddungeon.actors.buffs.AbilityCooldown;
import dev.catailog.vanisheddungeon.actors.buffs.Blindness;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Corrosion;
import dev.catailog.vanisheddungeon.actors.buffs.FlavourBuff;
import dev.catailog.vanisheddungeon.actors.buffs.HarpoonRopes;
import dev.catailog.vanisheddungeon.actors.buffs.Shadows;
import dev.catailog.vanisheddungeon.actors.buffs.Weakness;
import dev.catailog.vanisheddungeon.actors.hero.ability.PirateAbilities;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.items.trinkets.EyeOfNewt;
import dev.catailog.vanisheddungeon.items.trinkets.WatchmanLantern;
import dev.catailog.vanisheddungeon.items.KindOfWeapon;
import dev.catailog.vanisheddungeon.items.weapon.missiles.HarpoonShot;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.mechanics.Ballistica;
import dev.catailog.vanisheddungeon.mechanics.ShadowCaster;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.MissileSprite;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;

import java.util.ArrayList;
import java.util.Collections;

//작살의 공통 규칙과 1, 2티어. 3, 4티어는 HarpoonerTalents와 RaiderTalents
public class PirateTalents {

	private PirateTalents() {
	}

	//저절로 빠지거나 줄이 끊어졌을 때만 생기는 대기
	public static final float SLIP_COOLDOWN = 10f;
	private static final float ROPE_SLOW = 0.5f;
	//작살이 날아가는 속도(MissileSprite 240의 1.5배)로 한 타일을 끌려오는 시간
	public static final float TILE_TIME = 16f / 360f;

	private static final float[] DECK_MEAL = { 5f, 8f };
	private static final int[] REEL_RANGE = { 5, 8 };
	public static final float REEL_COOLDOWN = 100f;
	private static final int[] BARBS = { 1, 2 };
	private static final int[] TAUT = { 1, 2 };
	private static final float[] LIME = { 1f, 0.5f };
	private static final float[] COLLISION = { 0.3f, 0.5f };
	private static final float[] SEAWAY = { 0.25f, 0.5f };
	private static final float[] WALL_ROPE_COOLDOWN = { 150f, 100f };

	static int rank( Hero hero, Talent talent ) {
		return hero == null ? 0 : hero.pointsInTalent( talent );
	}

	static float pick( float[] table, int rank ) {
		return rank <= 0 ? 0f : table[Math.min( rank, table.length ) - 1];
	}

	static int pick( int[] table, int rank ) {
		return rank <= 0 ? 0 : table[Math.min( rank, table.length ) - 1];
	}

	public static int reelRange( Hero hero ) {
		return pick( REEL_RANGE, rank( hero, Talent.REEL_IN ) );
	}

	public static float wallRopeCooldown( Hero hero ) {
		return pick( WALL_ROPE_COOLDOWN, rank( hero, Talent.WALL_ROPE ) );
	}

	// *** 겨누기 ***

	//영웅이 제 눈으로 보는 칸. heroFOV는 심안, 예지처럼 벽 너머를 밝히는 효과까지 합친 것이라 쓸 수 없다
	public static boolean sees( Hero hero, int cell ) {
		Level level = Dungeon.level;
		if (hero.buff( Blindness.class ) != null || hero.buff( Shadows.class ) != null) {
			return level.adjacent( hero.pos, cell );
		}
		boolean[] seen = new boolean[level.length()];
		int distance = Math.round( hero.viewDistance * EyeOfNewt.visionRangeMultiplier() * WatchmanLantern.visionRangeMultiplier() );
		ShadowCaster.castShadow( hero.pos % level.width(), hero.pos / level.width(), level.width(), seen, level.losBlocking, distance );
		return seen[cell];
	}

	public static boolean onCooldown( Hero hero ) {
		return new PirateAbilities.Aim().remaining( hero ) > 0f;
	}

	//그 길이 멈춘 칸의 다음 칸. 없으면 -1
	public static int next( Ballistica path ) {
		return path.path.size() > path.dist + 1 ? path.path.get( path.dist + 1 ) : -1;
	}

	//닫힌 문은 지나갈 수 있어 뺀다
	private static boolean blocks( int cell ) {
		return Dungeon.level.solid[cell] && !Dungeon.level.passable[cell];
	}

	//벽 속이나 가 보지 않은 칸을 고르면 그쪽으로 처음 닿는 벽으로 바꾼다. 벽의 보이는 면에만 꽂힌다
	public static int wallFace( Hero hero, int cell ) {
		Level level = Dungeon.level;
		//길이 조금씩 틀어져 바꾼 벽 앞에 다른 벽이 걸릴 수 있다
		for (int i = 0; i < 4 && (blocks( cell ) || !level.visited[cell] && !level.mapped[cell] && !level.heroFOV[cell]); i++) {
			Ballistica path = new Ballistica( hero.pos, cell, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID );
			if (path.collisionPos == cell || blocks( cell ) && level.adjacent( path.collisionPos, cell )) break;
			int wall = next( path );
			if (wall == -1 || !blocks( wall )) break;
			cell = wall;
		}
		return cell;
	}

	//벽을 겨눈 작살이 꽂히는 벽. 벽 앞에서 적을 맞히면 -1
	public static int wallHit( Ballistica path, int aimed ) {
		int cell = path.collisionPos;
		Char ch = Actor.findChar( cell );
		if (ch != null && ch != Dungeon.hero && ch.visibleToHero() && !ch.stealthedFromHero()) return -1;
		int wall = wallFace( Dungeon.hero, aimed );
		return wall != cell && blocks( wall ) && Dungeon.level.adjacent( cell, wall ) ? wall : -1;
	}

	// *** 쏘기 ***

	public interface Landed {
		//hit은 적에게 꽂혔는지. 빗나갔거나 적이 없었으면 거짓
		void call( Char target, boolean hit );
	}

	//한 발을 쏘아 맞은 적이나 닿은 칸에 꽂는다. 턴은 부르는 쪽이 쓴다
	public static void shoot( Hero hero, int aimed, HarpoonShot shot, float pullPower, Landed done ) {
		fire( hero, aimed, shot, pullPower, true, done );
	}

	public static void fire( final Hero hero, final int aimed, final HarpoonShot shot, final float pullPower, final boolean stick, final Landed done ) {
		Ballistica path = new Ballistica( hero.pos, aimed, Ballistica.PROJECTILE );
		fly( hero, null, null, path.collisionPos, aimed, shot, pullPower, stick, done );
	}

	//front를 frontShot으로 꿰뚫고 지나가 그 뒤의 cell에 꽂는다
	public static void pierce( Hero hero, Char front, HarpoonShot frontShot, int cell, HarpoonShot shot, float pullPower, Landed done ) {
		fly( hero, front, frontShot, cell, cell, shot, pullPower, true, done );
	}

	private static void fly( final Hero hero, final Char front, final HarpoonShot frontShot, final int cell, final int aimed, final HarpoonShot shot, final float pullPower, final boolean stick, final Landed done ) {
		final Char enemy = Actor.findChar( cell ) == hero ? null : Actor.findChar( cell );
		//벽을 겨눴으면 작살은 벽에 꽂혀 보이고, 줄은 벽 앞 칸까지로 친다
		final int shown = enemy == null && aimed != cell && blocks( aimed ) && Dungeon.level.adjacent( cell, aimed ) ? aimed : cell;

		hero.busy();
		hero.sprite.zap( shown );
		Sample.INSTANCE.play( Assets.Sounds.ATK_CROSSBOW, 1f, 0.8f );
		Callback land = new Callback() {
			@Override
			public void call() {
				boolean hit = false;
				if (enemy != null && enemy.isAlive()) hit = hero.shoot( enemy, shot );
				if (stick) {
					if (hit) {
						if (enemy.isAlive()) HarpoonRopes.stick( hero, enemy, enemy.pos, enemy.pos, pullPower ).second = shot.second;
					} else {
						HarpoonRopes.stick( hero, null, cell, shown, pullPower ).second = shot.second;
					}
				}
				done.call( enemy, hit );
			}
		};
		if (front != null) {
			final int passed = front.pos;
			fling( hero, hero.sprite.center(), front.sprite.center(), frontShot, () -> {
				if (front.isAlive()) hero.shoot( front, frontShot );
				fling( hero, spot( passed ), spot( shown ), shot, land );
			} );
		} else if (enemy != null && enemy.sprite != null) {
			fling( hero, hero.sprite.center(), enemy.sprite.center(), shot, land );
		} else {
			fling( hero, hero.sprite.center(), spot( shown ), shot, land );
		}
	}

	public static PointF spot( int cell ) {
		return DungeonTilemap.raisedTileCenterToWorld( cell );
	}

	//영웅의 손과 밧줄로 이어진 채 날아가는 작살이나 끌려오는 아이템
	public static void fling( Hero hero, PointF from, PointF to, Item item, Callback done ) {
		HarpoonRope.fly( hero, from, to, item );
		((MissileSprite) hero.sprite.parent.recycle( MissileSprite.class )).reset( from, to, item, done );
	}

	// *** 당기기 ***

	//꽂힌 작살을 모두 뽑는다. 뽑는 피해, 뽑을 때의 효과, 끌어오기 순서다. reel이 거짓이면 영웅이 적에게 다가간 것이라, 끌어오지도 작살이 날아 돌아오지도 않는다
	public static void pullAll( Hero hero, boolean reel ) {
		HarpoonRopes ropes = HarpoonRopes.of( hero );
		if (ropes == null) return;
		ArrayList<HarpoonRopes.Rope> pulled = ropes.takeAll();
		ArrayList<Char> stuck = new ArrayList<>();
		for (HarpoonRopes.Rope rope : pulled) {
			Char ch = rope.ch();
			//한 적에게 둘이 꽂혀 있어도 한 타일만 끌려온다
			if (ch != null && !ally( ch ) && !stuck.contains( ch )) stuck.add( ch );
		}
		for (HarpoonRopes.Rope rope : pulled) {
			Char ch = rope.ch();
			int from = rope.at();
			if (reel) flyBack( hero, from );
			if (ch != null && ch.isAlive() && !ally( ch )) pullOut( hero, ch, rope.power );
			HarpoonerTalents.onReturned( hero, from, stuck );
		}
		if (reel) reelAll( hero, stuck );
		HarpoonerTalents.onPulled( hero );
	}

	//꽂힌 뒤에 타락 등으로 아군이 된 적은 다치지도 끌려오지도 않는다
	private static boolean ally( Char ch ) {
		return ch.alignment == Char.Alignment.ALLY;
	}

	//꽂힌 적에게서 작살을 뽑아 피해와 뽑을 때의 효과를 준다
	public static boolean pullOut( Hero hero, Char ch, float power ) {
		boolean hit = hero.shoot( ch, HarpoonShot.of( power, true ) );
		HarpoonerTalents.onPulledOut( hero, ch, hit );
		RaiderTalents.onPulledOut( hero, ch, hit );
		return hit;
	}

	//벗겨 내기가 방어력을 0 아래로 내린 만큼은 이 뒤에 따로 더해진다
	public static int armorAgainst( Hero hero, int dr ) {
		KindOfWeapon weapon = hero.belongings.attackingWeapon();
		return weapon instanceof HarpoonShot && ((HarpoonShot) weapon).pulling ? 0 : dr;
	}

	public static void flyBack( Hero hero, int from ) {
		if (hero.sprite == null || hero.sprite.parent == null) return;
		fling( hero, spot( from ), hero.sprite.center(), new HarpoonShot(), null );
	}

	public static boolean canReel( Char ch ) {
		return ch.isAlive() && !Char.isBoss( ch ) && !ch.rooted && !ch.staysPut();
	}

	//가까운 적이 비킨 칸으로 뒤의 적이 끌려올 수 있게, 하나가 도착한 뒤에 다음을 끈다
	public static void reelAll( Hero hero, ArrayList<Char> pulled ) {
		ArrayList<Char> order = new ArrayList<>( pulled );
		Collections.sort( order, ( a, b ) -> Dungeon.level.distance( hero.pos, a.pos ) - Dungeon.level.distance( hero.pos, b.pos ) );
		reelFrom( hero, order, 0 );
	}

	private static void reelFrom( Hero hero, ArrayList<Char> order, int index ) {
		for (int i = index; i < order.size(); i++) {
			Char ch = order.get( i );
			int to = reelTo( hero, ch );
			if (to == -1) continue;
			int next = i + 1;
			Drag.pull( ch, to, TILE_TIME, () -> reelFrom( hero, order, next ) );
			return;
		}
	}

	//끌려올 칸. 끌려올 수 없으면 -1이고, 다른 캐릭터에 막혔으면 부딪힌다
	private static int reelTo( Hero hero, Char ch ) {
		if (!canReel( ch )) return -1;
		Ballistica line = new Ballistica( ch.pos, hero.pos, Ballistica.WONT_STOP );
		int to = line.path.get( 1 );
		if (to == hero.pos) return -1;
		Char other = Actor.findChar( to );
		if (other != null) {
			collide( hero, ch, other );
			return -1;
		}
		Level level = Dungeon.level;
		if (!level.passable[to] && !level.avoid[to]) return -1;
		if (Char.hasProp( ch, Char.Property.LARGE ) && !level.openSpace[to]) return -1;
		if (ch.keepsOffChasms() && level.pit[to]) return -1;
		return to;
	}

	private static void collide( Hero hero, Char ch, Char other ) {
		float share = pick( COLLISION, rank( hero, Talent.BROADSIDE_COLLISION ) );
		if (share <= 0f || !other.isFoe()) return;
		int damage = Math.round( HarpoonShot.roll( hero ) * share );
		TalentAnnounce.show( hero, Talent.BROADSIDE_COLLISION );
		ch.damage( damage, hero );
		if (other.isAlive()) other.damage( damage, hero );
	}

	public static void onSlipped( Hero hero, String why ) {
		GLog.w( why );
		AbilityCooldown.start( hero, new PirateAbilities.Aim(), slipCooldown( hero ) );
	}

	// *** 다른 곳에서 부르는 자리 ***

	public static void damageBonus( Hero hero, Char enemy, TalentDamage sum ) {
		if (hero.belongings.attackingWeapon() instanceof HarpoonShot) {
			HarpoonShot shot = (HarpoonShot) hero.belongings.attackingWeapon();
			if (shot.pulling) sum.addFlat( pick( BARBS, rank( hero, Talent.SHARPENED_BARBS ) ) );
			HarpoonerTalents.harpoonBonus( hero, enemy, shot, sum );
		}
		RaiderTalents.damageBonus( hero, enemy, sum );
	}

	public static float speedFactor( Hero hero ) {
		float factor = 1f;
		if (HarpoonRopes.any( hero )) factor *= 1f - HarpoonerTalents.ropeSlow( hero, ROPE_SLOW );
		return factor * (1f + seawayBonus( hero ));
	}

	private static float seawayBonus( Hero hero ) {
		return hero.flying || Dungeon.level.map[hero.pos] != Terrain.WATER ? 0f : pick( SEAWAY, rank( hero, Talent.SEAWAY ) );
	}

	public static class SeawayTracker extends Buff {

		@Override
		public boolean act() {
			if (((Hero) target).hasTalent( Talent.SEAWAY )) spend( TICK );
			else                                            detach();
			return true;
		}

		private int percent() {
			return Math.round( seawayBonus( (Hero) target ) * 100 );
		}

		@Override
		public int icon() {
			return percent() > 0 ? BuffIndicator.HASTE : BuffIndicator.NONE;
		}

		@Override
		public int talentIcon() {
			return Talent.SEAWAY.icon();
		}

		@Override
		public String iconTextDisplay() {
			return "+" + percent() + "%";
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", percent() );
		}
	}

	//저절로 빠지거나 줄이 끊어진 뒤 쏠 수 없는 턴
	public static float slipCooldown( Hero hero ) {
		return hero == null ? SLIP_COOLDOWN : HarpoonerTalents.slipCooldown( hero, SLIP_COOLDOWN );
	}

	//작살이 꽂힌 동안 느려지는 정도를 알리는 줄. 느려지지 않으면 빈 글
	public static String ropeSlowText( Hero hero ) {
		int slow = hero == null ? 0 : ropeSlowPercent( hero );
		return slow <= 0 ? "" : "\n\n" + Messages.get( HarpoonRopes.class, "slowing", slow );
	}

	//꽂힌 작살 버프의 설명에 넣는 값
	public static int ropeSlowPercent( Hero hero ) {
		return Math.round( HarpoonerTalents.ropeSlow( hero, ROPE_SLOW ) * 100 );
	}

	public static int tautRope( Hero hero ) {
		return pick( TAUT, rank( hero, Talent.TAUT_ROPE ) );
	}

	public static int reduceIncoming( Hero hero, int damage, Object src ) {
		int less = tautRope( hero );
		if (less <= 0 || damage <= 0) return damage;
		Object attacker = Char.attackerOf( src );
		if (!(attacker instanceof Char) || !HarpoonRopes.stuckIn( hero, (Char) attacker )) return damage;
		return Math.max( 0, damage - less );
	}

	public static void onLevelEnter( Hero hero ) {
		RaiderTalents.onLevelEnter( hero );
	}

	public static void onEnemyKilled( Hero hero, Mob mob ) {
		RaiderTalents.onEnemyKilled( hero, mob );
	}

	public static void onFoodEaten( Hero hero ) {
		if (hero.hasTalent( Talent.DECK_MEAL )) {
			//먹는 데 든 턴이 지속 시간을 깎아 먹지 않게 그만큼 더한다
			Buff.prolong( hero, DeckMeal.class, pick( DECK_MEAL, rank( hero, Talent.DECK_MEAL ) ) + Math.max( 0f, hero.cooldown() - 1f ) );
		}
		if (hero.hasTalent( Talent.LIME_TOPPING )) limeTopping( hero );
	}

	public static boolean pullsFree( Hero hero ) {
		return hero.buff( DeckMeal.class ) != null;
	}

	public static class DeckMeal extends FlavourBuff {

		{
			type = buffType.POSITIVE;
			announced = true;
		}

		@Override
		public int icon() {
			return BuffIndicator.HASTE;
		}

		@Override
		public int talentIcon() {
			return Talent.DECK_MEAL.icon();
		}

		@Override
		public float iconFadePercent() {
			float total = Math.max( 1f, pick( DECK_MEAL, rank( (Hero) target, Talent.DECK_MEAL ) ) );
			return Math.max( 0, (total - visualcooldown()) / total );
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", dispTurns() );
		}
	}

	//걸린 해로운 효과를 모두 약화로 바꾼다. 이미 걸린 약화도 합에 들어간다
	private static void limeTopping( Hero hero ) {
		float total = 0f;
		ArrayList<Buff> harmful = new ArrayList<>();
		for (Buff buff : hero.buffs()) {
			if (buff.cleansable()) harmful.add( buff );
		}
		if (harmful.isEmpty()) return;
		for (Buff buff : harmful) {
			total += turnsOf( buff );
			buff.detach();
		}
		TalentAnnounce.show( hero, Talent.LIME_TOPPING );
		int weak = Math.round( total * pick( LIME, rank( hero, Talent.LIME_TOPPING ) ) );
		if (weak > 0) Buff.prolong( hero, Weakness.class, weak );
	}

	//턴을 재는 방법이 버프마다 달라, 화면의 아이콘에 적히는 수를 그대로 쓴다. 부식의 아이콘에는 피해량이 적힌다
	private static float turnsOf( Buff buff ) {
		if (buff instanceof Corrosion) return Math.max( 1f, ((Corrosion) buff).turnsLeft() );
		String shown = buff.iconTextDisplay();
		try {
			return Math.max( 1f, Float.parseFloat( shown ) );
		} catch (NumberFormatException e) {
			return 1f;
		}
	}
}
