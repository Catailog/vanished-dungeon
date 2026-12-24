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

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.actors.blobs.Corpse;
import dev.catailog.vanisheddungeon.actors.buffs.Barrier;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.FarewellStrike;
import dev.catailog.vanisheddungeon.actors.buffs.FlankingMark;
import dev.catailog.vanisheddungeon.actors.buffs.FleshShield;
import dev.catailog.vanisheddungeon.actors.buffs.Hunger;
import dev.catailog.vanisheddungeon.actors.buffs.SwiftCallTracker;
import dev.catailog.vanisheddungeon.actors.buffs.Weakness;
import dev.catailog.vanisheddungeon.actors.buffs.GravekeeperCooldown;
import dev.catailog.vanisheddungeon.actors.buffs.LivingMealTracker;
import dev.catailog.vanisheddungeon.actors.buffs.TieAura;
import dev.catailog.vanisheddungeon.actors.buffs.DeadWrath;
import dev.catailog.vanisheddungeon.actors.mobs.Abomination;
import dev.catailog.vanisheddungeon.actors.mobs.DeadMinion;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.FloatingText;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.effects.particles.SoulParticle;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.items.KindOfWeapon;
import dev.catailog.vanisheddungeon.items.weapon.missiles.MissileWeapon;
import dev.catailog.vanisheddungeon.items.artifacts.BookOfTheDead;
import dev.catailog.vanisheddungeon.actors.hero.gravekeeper.ShroudOfTheDead;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfTeleportation;
import dev.catailog.vanisheddungeon.items.trinkets.ShardOfOblivion;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.utils.GLog;
import dev.catailog.vanisheddungeon.messages.Messages;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class GravekeeperTalents {

	private GravekeeperTalents() {
	}

	private static final int[] DEAD_FEAST = { 2, 4 };
	private static final int[] FAREWELL = { 3, 5 };
	private static final float[] EPITAPH_COOLDOWN = { 150f, 100f };
	private static final int[] LIVING_MEAL = { 2, 4 };
	private static final float[] OBITUARY = { 3f, 5f };
	private static final int[] EMBALMING = { 2, 4 };
	private static final int[] SEEPING_DEAD = { 2, 4 };
	public static final int BASE_GATHER_RANGE = 0;

	private static final int[] TEMPER_CAP = { 5, 10, 15 };
	//단련의 의식과 덧댄 살점 한 번마다 늘어나는 체력과 공격력의 비율
	public static final float GROWTH_STEP = 0.03f;
	private static final int[] SWIFT_CALL = { 4, 3, 2 };
	private static final float[] MEND = { 0.02f, 0.04f, 0.06f };
	private static final int[] SACRIFICIAL = { 4, 6, 8 };
	private static final int[] FLESH_SHIELD = { 3, 5, 7 };
	private static final float[] RESTORED = { 0.20f, 0.35f, 0.50f };
	private static final float[] FLANKING = { 0.20f, 0.30f, 0.40f };
	private static final float[] FLANKING_TURNS = { 3f, 4f, 5f };

	private static final int[] THICKENING = { 2, 4, 6 };
	private static final int[] OFFERING_CAP = { 2, 4, 6 };
	public static final float OFFERING_STEP = 0.10f;
	private static final int[] WANDERING_SOUL = { 2, 3, 4 };
	private static final float[] PRICE_COOLDOWN = { 250f, 200f, 150f };
	private static final float[] TIDE = { 0.4f, 0.7f, 1.0f };

	private static final float[] LAYERED = { 0.04f, 0.06f, 0.08f, 0.10f };
	public static final float LAYERED_MAX = 0.4f;
	private static final int[] ENDLESS = { 1, 2, 3, 4 };
	private static final int[] MARCH = { 2, 3, 4, 5 };
	private static final float[] BOMB = { 0.10f, 0.15f, 0.20f, 0.25f };

	public static final int STITCH_COST = 8;
	private static final float[] STITCH_COOLDOWN = { 100f, 75f, 50f, 20f };
	private static final float[] HEAVY_GRIP = { 2f, 3f, 4f, 5f };
	private static final float[] HOOK_COOLDOWN = { 30f, 25f, 20f, 15f };
	private static final int[] PATCH_CAP = { 3, 6, 9, 12 };

	//소환수 능력치는 망자의 서 강화 수치(+1부터 +10)만 따른다. 새 책(+0)은 +1의 값을 쓴다
	private static final int[] MINION_HEALTH = { 8, 10, 13, 17, 21, 29, 38, 54, 78, 95 };
	private static final int[] MINION_MIN = { 1, 1, 2, 2, 3, 4, 5, 8, 11, 14 };
	private static final int[] MINION_MAX = { 3, 4, 5, 7, 8, 11, 15, 20, 27, 32 };
	public static final float ABOMINATION_HEALTH = 2f;
	public static final float ABOMINATION_DAMAGE = 1.25f;

	private static final int[] SPIRIT_CAP = { 4, 6, 8, 10 };
	private static final int[] SIGHT_STEP = { 6, 5, 4, 3 };
	public static final int SIGHT_MAX = 5;
	private static final int[] FLAME_STEP = { 5, 4, 3, 2 };
	private static final int[] TIE_COST = { 17, 16, 15, 14 };
	private static final float[] TIE_HEAL = { 0.20f, 0.30f, 0.40f, 0.50f };

	private static final int[] LEVY_KILLS = { 3, 2, 1, 1 };
	private static final int[] LEVY_GAIN = { 1, 1, 1, 2 };
	private static final float[] SENTENCE_COOLDOWN = { 175f, 150f, 125f, 100f };
	private static final float[] SENTENCE_DAMAGE = { 0.375f, 0.50f, 0.625f, 0.75f };
	public static final float SENTENCE_BOSS_SHARE = 0.30f;
	public static final int PURGE_MIN_USAGE = 3;
	private static final int[] CLOAK_STEP = { 7, 6, 5, 4 };
	private static final int[] CLOAK_LIMIT = { 21, 36, 45, 56 };
	public static final int CLOAK_NORMAL = 1;
	public static final int CLOAK_ELITE = 5;
	public static final int CLOAK_BOSS = 10;

	public static final int SUMMON_COST = 3;
	public static final int WRATH_COST = 2;
	public static final int SHROUD_COST = 2;
	public static final int EPITAPH_COST = 1;
	public static final int TEMPER_COST = 3;
	public static final int OFFERING_COST = 6;
	public static final int WANDERING_SOUL_COST = 3;
	public static final int HOOK_COST = 3;
	public static final int PATCH_COST = 4;
	public static final int SPIRIT_COST = 12;
	public static final int SENTENCE_COST = 10;
	public static final int BASE_MINION_CAP = 2;

	private static boolean has( Talent talent ) {
		return Dungeon.hero != null && Dungeon.hero.hasTalent( talent );
	}

	public static int rank( Talent talent ) {
		return rank( Dungeon.hero, talent );
	}

	private static int rank( Hero hero, Talent talent ) {
		return hero == null ? 0 : hero.pointsInTalent( talent );
	}

	private static int pick( int[] table, int rank ) {
		return rank <= 0 ? 0 : table[Math.min( rank, table.length ) - 1];
	}

	private static float pick( float[] table, int rank ) {
		return rank <= 0 ? 0f : table[Math.min( rank, table.length ) - 1];
	}

	public static BookOfTheDead book( Hero hero ) {
		return hero == null ? null : hero.belongings.getItem( BookOfTheDead.class );
	}

	public static boolean isGravekeeper( Char ch ) {
		return ch instanceof Hero && ((Hero) ch).heroClass == HeroClass.GRAVEKEEPER;
	}

	public static int deadFeastUsage() {
		return pick( DEAD_FEAST, rank( Talent.DEAD_FEAST ) );
	}

	public static int livingMealGathers() {
		return pick( LIVING_MEAL, rank( Talent.LIVING_MEAL ) );
	}

	public static int farewellBonus() {
		return pick( FAREWELL, rank( Talent.FAREWELL_TO_DEAD ) );
	}

	public static float epitaphCooldown() {
		return pick( EPITAPH_COOLDOWN, rank( Talent.EPITAPH ) );
	}

	public static void onHurt( Hero hero, Object src ) {
		if (src instanceof Hunger || !hero.isAlive() || !hero.hasTalent( Talent.EPITAPH )) return;
		if (hero.HP * 2 >= hero.HT || hero.buff( GravekeeperCooldown.Epitaph.class ) != null) return;

		BookOfTheDead book = book( hero );
		if (book == null || book.usage() < EPITAPH_COST) return;

		book.spendUsage( EPITAPH_COST );
		float cooldown = epitaphCooldown();
		Buff.affect( hero, GravekeeperCooldown.Epitaph.class, cooldown );
		ShroudOfTheDead.shroud( hero );
		TalentAnnounce.show( hero, Talent.EPITAPH );
	}

	public static float incomingMultiplier( Hero hero ) {
		float multiplier = 1f;
		if (hero.hasTalent( Talent.LAYERED_GUARD )) {
			float cut = minions().size() * pick( LAYERED, hero.pointsInTalent( Talent.LAYERED_GUARD ) );
			multiplier *= 1f - Math.min( LAYERED_MAX, cut );
		}
		return multiplier;
	}

	public static float obituaryTurns() {
		return pick( OBITUARY, rank( Talent.OBITUARY ) );
	}

	//기준이 된 캐릭터 자신은 빼고 고른다
	public static Char nearestVisibleEnemy( Char from ) {
		if (Dungeon.level == null) return null;
		Char nearest = null;
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
			if (mob == from || !mob.isAlive() || !mob.isFoe() || !Dungeon.level.heroFOV[mob.pos]) continue;
			if (nearest == null || Dungeon.level.distance( from.pos, mob.pos ) < Dungeon.level.distance( from.pos, nearest.pos )) {
				nearest = mob;
			}
		}
		return nearest;
	}

	public static int embalmingTurns() {
		return pick( EMBALMING, rank( Talent.EMBALMING ) );
	}

	public static int gatherRange( Hero hero ) {
		return BASE_GATHER_RANGE + pick( SEEPING_DEAD, hero.pointsInTalent( Talent.SEEPING_DEAD ) );
	}

	public static int wanderingSoulDamage() {
		return pick( WANDERING_SOUL, rank( Talent.WANDERING_SOUL ) );
	}

	public static void onTalentUpgraded( Hero hero, Talent talent ) {
		if (talent == Talent.THICKENING_BOOK || talent == Talent.SOUL_CLOAKING) {
			BookOfTheDead book = book( hero );
			if (book != null) {
				book.updateCap();
				book.updateQuickslot();
			}
		}
		if (talent == Talent.SOUL_SIGHT && Dungeon.level != null) {
			Dungeon.observe();
		}
	}

	public static void onItemCollected( Hero hero, Item item ) {
		if (!hero.hasTalent( Talent.RELIC_READING ) || !item.droppedByMonster || !Talent.identifiableGear( item )) return;
		boolean read = !item.cursedKnown;
		if (hero.pointsInTalent( Talent.RELIC_READING ) >= 2) {
			read |= !item.isIdentified();
			item.cursedKnown = true;
			ShardOfOblivion.identifyOrReady( item );
		} else {
			item.cursedKnown = true;
		}
		item.droppedByMonster = false;
		if (read) TalentAnnounce.show( hero, Talent.RELIC_READING );
	}

	public static void onFoodEaten( Hero hero ) {
		if (hero.hasTalent( Talent.DEAD_FEAST )) {
			BookOfTheDead book = book( hero );
			if (book != null) {
				showUsageGain( hero, book.gain( deadFeastUsage() ) );
			}
		}
		if (hero.hasTalent( Talent.LIVING_MEAL )) {
			Buff.affect( hero, LivingMealTracker.class ).set( livingMealGathers() );
		}
	}

	//망자의 서가 상한에 걸려 덜 얻거나 못 얻어도 실제로 얻은 양을 0까지 그대로 띄운다. 효과는 발동한 것이다
	public static void showUsageGain( Hero hero, int gained ) {
		if (hero.sprite != null) hero.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( gained ), FloatingText.GRAVE_BOOK );
	}

	public static boolean gather( Hero hero, int cell ) {
		BookOfTheDead book = book( hero );
		if (book == null || !Corpse.hasAt( cell )) return false;

		Class<? extends Blob> kind = Corpse.take( cell );
		if (kind == null) return false;

		int amount = 1;
		LivingMealTracker meal = hero.buff( LivingMealTracker.class );
		if (meal != null && meal.left > 0) {
			amount++;
			meal.left--;
			if (meal.left <= 0) meal.detach();
		}

		int before = book.usage();
		book.gatherCorpse( amount, kind == Corpse.class );
		int gained = book.usage() - before;

		if (Dungeon.level.heroFOV[cell]) {
			CellEmitter.center( cell ).burst( SoulParticle.FACTORY, 6 );
		}
		showUsageGain( hero, gained );
		if (hero.hasTalent( Talent.FAREWELL_TO_DEAD )) {
			Buff.affect( hero, FarewellStrike.class ).set( farewellBonus() );
		}
		return true;
	}

	public static void autoGather( Hero hero ) {
		int range = gatherRange( hero );
		ArrayList<Integer> cells = new ArrayList<>();
		Level level = Dungeon.level;
		int width = level.width();
		for (int dy = -range; dy <= range; dy++) {
			for (int dx = -range; dx <= range; dx++) {
				int x = hero.pos % width + dx;
				int y = hero.pos / width + dy;
				if (x < 0 || y < 0 || x >= width || y >= level.height()) continue;
				int cell = x + y * width;
				if (Corpse.hasAt( cell )) cells.add( cell );
			}
		}

		//망자의 서가 가득 차거나 자라는 중이면 거두는 순서에 따라 얻는 충전량이 달라짐
		while (!cells.isEmpty()) {
			Integer next = null;
			for (Integer cell : cells) {
				if (next == null || Corpse.at( cell ).topTurnsAt( cell ) < Corpse.at( next ).topTurnsAt( next )) next = cell;
			}
			if (!gather( hero, next )) return;
			if (!Corpse.hasAt( next )) cells.remove( next );
		}
	}

	public static boolean corpseFirst( Hero hero, int cell ) {
		return corpseAhead( hero, cell ) && !book( hero ).autoGather;
	}

	//자동 수습이 켜져 있어도 멈춘다. 계단 행동은 도착한 턴에 층을 떠나므로 그 칸에서 멈출 기회가 없다
	public static boolean corpseOnTransition( Hero hero, int cell ) {
		return corpseAhead( hero, cell );
	}

	private static boolean corpseAhead( Hero hero, int cell ) {
		return isGravekeeper( hero ) && cell != hero.pos && Corpse.hasAt( cell ) && book( hero ) != null;
	}

	public static boolean gatherUnderfoot( Hero hero ) {
		return isGravekeeper( hero ) && Corpse.hasAt( hero.pos ) && gather( hero, hero.pos );
	}

	public static int thickeningBonus() {
		return thickeningBonus( Dungeon.hero );
	}

	public static int thickeningBonus( Hero hero ) {
		return pick( THICKENING, rank( hero, Talent.THICKENING_BOOK ) );
	}

	public static int cloakCapBonus( BookOfTheDead book ) {
		return cloakCapBonus( Dungeon.hero, book );
	}

	public static int cloakCapBonus( Hero hero, BookOfTheDead book ) {
		int rank = rank( hero, Talent.SOUL_CLOAKING );
		return rank <= 0 ? 0 : Math.min( book.cloak, pick( CLOAK_LIMIT, rank ) ) / pick( CLOAK_STEP, rank );
	}

	public static int cloakStep() {
		return pick( CLOAK_STEP, rank( Talent.SOUL_CLOAKING ) );
	}

	public static int cloakLimit() {
		return pick( CLOAK_LIMIT, rank( Talent.SOUL_CLOAKING ) );
	}

	//영혼 공양과 저승의 밀물이 충전 속도에 더하는 양. 충전의 반지 보너스와 1에 더하고, 곱하지 않음
	public static float rechargeBonus( Hero hero, BookOfTheDead book ) {
		return book.offering * OFFERING_STEP + tideBonus( hero );
	}

	public static float tideBonus( Hero hero ) {
		if (hero == null || !hero.hasTalent( Talent.UNDERWORLD_TIDE )) return 0f;
		BookOfTheDead book = book( hero );
		if (book == null || book.usage() * 2 > book.capacity()) return 0f;
		return pick( TIDE, hero.pointsInTalent( Talent.UNDERWORLD_TIDE ) );
	}

	public static int temperCap() {
		return pick( TEMPER_CAP, rank( Talent.TEMPERING_RITE ) );
	}

	public static int offeringCap() {
		return pick( OFFERING_CAP, rank( Talent.SOUL_OFFERING ) );
	}

	public static float priceCooldown() {
		return pick( PRICE_COOLDOWN, rank( Talent.PRICE_OF_THE_LIVING ) );
	}

	public static int maxDamageBonus( Hero hero, KindOfWeapon weapon ) {
		if (weapon instanceof MissileWeapon || !hero.hasTalent( Talent.BECOMING_SPIRIT )) return 0;
		BookOfTheDead book = book( hero );
		return book == null ? 0 : book.spirit;
	}

	public static float stitchCooldown() {
		return pick( STITCH_COOLDOWN, rank( Talent.STITCHED_BODY ) );
	}

	public static float heavyGripTurns() {
		return pick( HEAVY_GRIP, rank( Talent.HEAVY_GRIP ) );
	}

	//꿰어 맞춘 몸을 배우면 소환수 대신 흉물 하나만 부린다
	public static boolean abominationForm() {
		return has( Talent.STITCHED_BODY );
	}

	public static int swiftCallEvery() {
		return pick( SWIFT_CALL, rank( Talent.SWIFT_CALL ) );
	}

	public static float mendFraction() {
		return pick( MEND, rank( Talent.SWIFT_CALL ) );
	}

	//다음 소환이 턴을 쓰지 않는지 정하고 횟수를 센다
	public static boolean freeSummon( Hero hero ) {
		SwiftCallTracker tracker = hero.hasTalent( Talent.SWIFT_CALL ) ? Buff.affect( hero, SwiftCallTracker.class ) : null;
		return tracker != null && tracker.onSummon();
	}

	//강화 수치 0은 +1의 값을 쓴다
	private static int byBookLevel( int[] table, int level ) {
		return table[Math.max( 0, Math.min( level, table.length ) - 1 )];
	}

	public static int minionHealth( int level ) {
		return byBookLevel( MINION_HEALTH, level );
	}

	public static int minionMinDamage( int level ) {
		return byBookLevel( MINION_MIN, level );
	}

	public static int minionMaxDamage( int level ) {
		return byBookLevel( MINION_MAX, level );
	}

	public static float hookCooldown() {
		return pick( HOOK_COOLDOWN, rank( Talent.HOOKED_HAND ) );
	}

	public static int patchCap() {
		return pick( PATCH_CAP, rank( Talent.PATCHED_FLESH ) );
	}

	public static int spiritCap() {
		return pick( SPIRIT_CAP, rank( Talent.BECOMING_SPIRIT ) );
	}

	public static float sentenceCooldown() {
		return pick( SENTENCE_COOLDOWN, rank( Talent.DEATH_SENTENCE ) );
	}

	public static float sentenceFraction() {
		return pick( SENTENCE_DAMAGE, rank( Talent.DEATH_SENTENCE ) );
	}

	public static int purgeDamagePerUsage() {
		return 2 + rank( Talent.SOUL_PURGE );
	}

	public static ArrayList<DeadMinion> minions() {
		ArrayList<DeadMinion> list = new ArrayList<>();
		if (Dungeon.level == null) return list;
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
			if (mob instanceof DeadMinion && mob.isAlive()) {
				list.add( (DeadMinion) mob );
			}
		}
		return list;
	}

	public static Abomination abomination() {
		for (DeadMinion minion : minions()) {
			if (minion instanceof Abomination) return (Abomination) minion;
		}
		return null;
	}

	public static int minionCap() {
		return BASE_MINION_CAP + pick( ENDLESS, rank( Talent.ENDLESS_PROCESSION ) );
	}

	public static int marchLimit() {
		return pick( MARCH, rank( Talent.GRAVE_MARCH ) );
	}

	public static ArrayList<DeadMinion> marchers( Level level, int heroPos ) {
		ArrayList<DeadMinion> marchers = new ArrayList<>();
		int limit = marchLimit();
		if (limit <= 0) return marchers;
		for (Mob mob : level.mobs.toArray( new Mob[0] )) {
			if (mob instanceof DeadMinion && !(mob instanceof Abomination) && mob.isAlive() && level.heroFOV[mob.pos]) {
				marchers.add( (DeadMinion) mob );
			}
		}
		final Level floor = level;
		final int from = heroPos;
		Collections.sort( marchers, new Comparator<DeadMinion>() {
			@Override
			public int compare( DeadMinion a, DeadMinion b ) {
				return floor.distance( from, a.pos ) - floor.distance( from, b.pos );
			}
		} );
		return new ArrayList<>( marchers.subList( 0, Math.min( limit, marchers.size() ) ) );
	}

	//흉물은 무덤 행군 수와 상관없이 어디 있든 영웅을 따라온다
	public static ArrayList<DeadMinion> followers( Level level, int heroPos ) {
		ArrayList<DeadMinion> followers = marchers( level, heroPos );
		for (Mob mob : level.mobs.toArray( new Mob[0] )) {
			if (mob instanceof Abomination && mob.isAlive()) followers.add( (DeadMinion) mob );
		}
		return followers;
	}

	//층을 옮길 때 따라오지 못한 소환수는 사라지고 한 마리당 이만큼 충전량을 돌려준다
	public static final int LEFT_BEHIND_REFUND = 1;
	public static final int ABOMINATION_REFUND = STITCH_COST;

	//따라오는 소환수를 층에서 빼낸 뒤에 부른다. 힘의 환원은 굴리지 않고, 상한을 넘는 몫은 버린다
	public static void leaveFloor( Level level ) {
		int refund = 0;
		for (Mob mob : level.mobs.toArray( new Mob[0] )) {
			if (mob instanceof DeadMinion && mob.isAlive()) {
				level.mobs.remove( mob );
				refund += mob instanceof Abomination ? ABOMINATION_REFUND : LEFT_BEHIND_REFUND;
			}
		}
		BookOfTheDead book = book( Dungeon.hero );
		if (refund > 0 && book != null) book.gain( refund );
	}

	public static DeadMinion summon( Hero hero, BookOfTheDead book, boolean abomination, int cost ) {
		ArrayList<Integer> spots = new ArrayList<>();
		for (int offset : PathFinder.NEIGHBOURS8) {
			int cell = hero.pos + offset;
			if (Actor.findChar( cell ) == null && Dungeon.level.passable[cell] && !Dungeon.level.avoid[cell]) {
				spots.add( cell );
			}
		}
		if (spots.isEmpty()) return null;

		DeadMinion minion = abomination ? new Abomination() : new DeadMinion();
		minion.setup( book, hero, cost );
		GameScene.add( minion );
		ScrollOfTeleportation.appear( minion, spots.get( Random.index( spots ) ) );
		return minion;
	}

	public static float flankingBonus( Char enemy ) {
		if (enemy == null || enemy.buff( FlankingMark.class ) == null) return 1f;
		return 1f + pick( FLANKING, rank( Talent.FLANKING_ATTACK ) );
	}

	public static void onMinionGone( DeadMinion minion, boolean killed ) {
		Hero hero = Dungeon.hero;
		if (hero == null || !hero.isAlive()) return;

		//흉물에게는 희생의 방패 대신 살점의 방패가 걸린다
		if (killed && !(minion instanceof Abomination) && hero.hasTalent( Talent.SACRIFICIAL_SHIELD )) {
			int amount = pick( SACRIFICIAL, hero.pointsInTalent( Talent.SACRIFICIAL_SHIELD ) );
			Buff.affect( hero, Barrier.class ).incShield( amount );
			hero.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( amount ), FloatingText.SHIELDING );
		}

		if (hero.hasTalent( Talent.RESTORED_POWER ) && minion.summonCost > 0
				&& Random.Float() < pick( RESTORED, hero.pointsInTalent( Talent.RESTORED_POWER ) )) {
			BookOfTheDead book = book( hero );
			if (book != null) {
				showUsageGain( hero, book.gain( minion.summonCost ) );
				TalentAnnounce.show( hero, Talent.RESTORED_POWER );
			}
		}

		if (killed && minion instanceof Abomination && hero.hasTalent( Talent.STITCHED_BODY )) {
			float cooldown = stitchCooldown();
			Buff.affect( hero, GravekeeperCooldown.StitchedBody.class, cooldown );
		}

		if (killed && hero.hasTalent( Talent.CORPSE_BOMB )) {
			int damage = corpseBombDamage( minion );
			if (Dungeon.level.heroFOV[minion.pos]) {
				CellEmitter.center( minion.pos ).burst( Speck.factory( Speck.BONE ), 8 );
			}
			for (int offset : PathFinder.NEIGHBOURS8) {
				Char ch = Actor.findChar( minion.pos + offset );
				if (ch != null && ch.alignment == Char.Alignment.ENEMY && ch.isAlive()) {
					ch.damage( damage, minion );
				}
			}
		}
	}

	public static int corpseBombDamage( DeadMinion minion ) {
		return Math.max( 1, Math.round( minion.HT * pick( BOMB, rank( Talent.CORPSE_BOMB ) ) ) );
	}

	public static void onAbominationKill( Abomination abomination ) {
		Hero hero = Dungeon.hero;
		if (hero == null || !hero.isAlive() || !hero.hasTalent( Talent.SACRIFICIAL_SHIELD )) return;
		int amount = pick( FLESH_SHIELD, hero.pointsInTalent( Talent.SACRIFICIAL_SHIELD ) );
		Buff.affect( hero, FleshShield.class ).incShield( amount );
		hero.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( amount ), FloatingText.SHIELDING );
	}

	public static float flankingTurns() {
		return pick( FLANKING_TURNS, rank( Talent.FLANKING_ATTACK ) );
	}

	//표적을 하나 만들면 대기 시간 동안 새 표적을 만들지 않으므로, 다시 때려도 유지 시간이 늘지 않는다
	private static void markFlank( Hero hero, Char enemy ) {
		if (!hero.hasTalent( Talent.FLANKING_ATTACK ) || !enemy.isFoe() || !enemy.isAlive()) return;
		if (hero.buff( GravekeeperCooldown.Flanking.class ) != null) return;
		float turns = flankingTurns();
		Buff.affect( enemy, FlankingMark.class, turns );
		Buff.affect( hero, GravekeeperCooldown.Flanking.class, GravekeeperCooldown.Flanking.TOTAL );
	}

	public static int onAttackProc( Hero hero, Char enemy, int dmg ) {
		markFlank( hero, enemy );
		if (!TalentDamage.melee( hero )) return dmg;

		FarewellStrike farewell = hero.buff( FarewellStrike.class );
		if (farewell != null) {
			dmg += farewell.bonus;
			farewell.detach();
		}

		BookOfTheDead book = book( hero );
		if (book != null && hero.hasTalent( Talent.SOUL_FLAME ) && enemy.isAlive()) {
			int flame = book.usage() / pick( FLAME_STEP, hero.pointsInTalent( Talent.SOUL_FLAME ) );
			if (flame > 0) enemy.damage( flame, book );
		}

		if (hero.buff( DeadWrath.class ) != null) {
			dmg += DeadWrath.BONUS;
		}

		return dmg;
	}

	public static void onEnemyKilled( Hero hero, Mob mob ) {
		if (hero.hasTalent( Talent.OBITUARY )) {
			Char next = nearestVisibleEnemy( mob );
			if (next != null) Buff.prolong( next, Weakness.class, obituaryTurns() );
		}

		BookOfTheDead book = book( hero );
		if (book == null) return;

		if (hero.hasTalent( Talent.SOUL_CLOAKING ) && mob.countsForTalentStacks()) {
			int gain = Char.isBoss( mob ) ? CLOAK_BOSS
					: mob.properties().contains( Char.Property.ELITE ) ? CLOAK_ELITE
					: CLOAK_NORMAL;
			book.cloak = Math.min( cloakLimit(), book.cloak + gain );
			book.updateCap();
		}

		if (!hero.hasTalent( Talent.SOUL_LEVY ) || !mob.countsForTalentStacks()) return;

		book.levy++;
		if (book.levy >= levyKills()) {
			book.levy = 0;
			showUsageGain( hero, book.gain( levyGain() ) );
		}
	}

	public static int levyKills() {
		return pick( LEVY_KILLS, rank( Talent.SOUL_LEVY ) );
	}

	public static int levyGain() {
		return pick( LEVY_GAIN, rank( Talent.SOUL_LEVY ) );
	}

	private static int lastSightBonus = 0;

	public static void refreshSight( Hero hero ) {
		if (hero == null || Dungeon.level == null) return;
		int bonus = viewBonus( hero );
		if (bonus != lastSightBonus) {
			lastSightBonus = bonus;
			Dungeon.observe();
		}
	}

	public static int viewBonus( Hero hero ) {
		if (!hero.hasTalent( Talent.SOUL_SIGHT )) return 0;
		BookOfTheDead book = book( hero );
		if (book == null) return 0;
		return Math.min( SIGHT_MAX, book.usage() / pick( SIGHT_STEP, hero.pointsInTalent( Talent.SOUL_SIGHT ) ) );
	}

	private static float pendingTieHeal = 0f;

	public static int tieToLife( Hero hero, int dmg ) {
		if (!hero.hasTalent( Talent.TIE_TO_LIFE ) || dmg < hero.healthWithShields()) return dmg;
		if (hero.buff( GravekeeperCooldown.TieToLife.class ) != null) return dmg;

		BookOfTheDead book = book( hero );
		int rank = hero.pointsInTalent( Talent.TIE_TO_LIFE );
		if (book == null || book.usage() < pick( TIE_COST, rank )) return dmg;

		book.spendUsage( pick( TIE_COST, rank ) );
		Buff.affect( hero, GravekeeperCooldown.TieToLife.class, GravekeeperCooldown.TieToLife.TOTAL );
		pendingTieHeal = pick( TIE_HEAL, rank );
		GLog.p( Messages.get( GravekeeperTalents.class, "tie_to_life" ) );
		Buff.prolong( hero, TieAura.class, TieAura.DURATION );
		Sample.INSTANCE.play( Assets.Sounds.TELEPORT );
		TalentAnnounce.show( hero, Talent.TIE_TO_LIFE );
		return Math.max( 0, hero.healthWithShields() - 1 );
	}

	//이번 피해를 이승의 끈으로 버텼는지를 돌려준다
	public static boolean restoreAfterTie( Hero hero ) {
		if (pendingTieHeal <= 0f) return false;
		float fraction = pendingTieHeal;
		pendingTieHeal = 0f;
		if (hero.isAlive()) {
			int target = Math.round( hero.HT * fraction );
			if (hero.HP < target) hero.HP = target;
		}
		return true;
	}
}
