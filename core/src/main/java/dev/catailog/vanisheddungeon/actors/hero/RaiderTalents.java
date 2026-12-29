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

import dev.catailog.vanisheddungeon.ui.CellIcon;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.AbilityCooldown;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.FlavourBuff;
import dev.catailog.vanisheddungeon.actors.buffs.Hunger;
import dev.catailog.vanisheddungeon.actors.hero.ability.RaiderAbilities;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.PirateFlag;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.PirateSailor;
import dev.catailog.vanisheddungeon.effects.FloatingText;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.items.Gold;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.armor.Armor;
import dev.catailog.vanisheddungeon.items.artifacts.DebtLedger;
import dev.catailog.vanisheddungeon.items.weapon.melee.MeleeWeapon;
import dev.catailog.vanisheddungeon.items.weapon.missiles.HarpoonShot;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.RegularLevel;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.rooms.special.SpecialRoom;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.tiles.CustomTilemap;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import dev.catailog.vanisheddungeon.ui.HeroIcon;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

//약탈자의 3티어와 노획, 검은 깃발의 4티어
public class RaiderTalents {

	private RaiderTalents() {
	}

	private static final float[] FALSE_BOTTOM = { 0.25f, 0.40f, 0.55f };
	private static final float[] MAP_ITEM = { 0.15f, 0.30f, 0.45f };
	private static final float[] RATIONS = { 5f, 8f, 11f };
	private static final float[] BOARDING_COOLDOWN = { 30f, 25f, 20f };
	private static final float[] NOTORIETY = { 0.01f, 0.02f, 0.03f };
	public static final int NOTORIETY_MAX = 10;

	private static final int[] STOLEN_ARMOR = { 2, 4, 6, 8 };
	private static final float[] SHARE_HEAL = { 0.02f, 0.03f, 0.04f, 0.05f };
	private static final float SHARE_GOLD = 0.20f;
	private static final int[] TROPHY_STEP = { 45, 36, 29, 23 };
	private static final int[] STRIP = { 2, 4, 6, 8 };

	public static final int FLAG_RANGE = 5;
	public static final float FLAG_TURNS = 15f;
	public static final float FLAG_COOLDOWN = 150f;
	private static final int CREW_REACH = 3;
	private static final int[] WIDER = { 1, 2, 3, 4 };
	private static final int CREW = 3;
	private static final int[] MORE_CREW = { 1, 2, 3, 4 };
	private static final float[] CREW_GEAR = { 0f, 0.20f, 0.40f, 0.60f };

	private static final int GUARD_REACH = 3;
	private static final float[] GUARD = { 0.15f, 0.25f, 0.35f, 0.45f };

	private static final long TREASURE_PLACE_SALT = 60_411L;
	private static final long TREASURE_ITEM_SALT = 60_412L;

	private static int rank( Hero hero, Talent talent ) {
		return PirateTalents.rank( hero, talent );
	}

	public static float boardingCooldown( Hero hero ) {
		return PirateTalents.pick( BOARDING_COOLDOWN, rank( hero, Talent.BOARDING ) );
	}

	// *** 전리품 ***

	private static boolean lootable( Mob mob ) {
		return mob.alignment == Char.Alignment.ENEMY && mob.countsForTalentStacks() && mob.givesExp() && !Char.isBoss( mob );
	}

	private static void countLoot( Hero hero ) {
		Buff.affect( hero, LootTally.class ).add();
	}

	public static int lootCount( Hero hero ) {
		LootTally tally = hero == null ? null : hero.buff( LootTally.class );
		return tally == null ? 0 : tally.count;
	}

	private static int pileShare( float share ) {
		return Math.max( 1, Math.round( new Gold().random().quantity() * share ) );
	}

	//전리품 걸이가 작살 피해에 더하는 고정값
	public static int trophyDamage( Hero hero ) {
		int step = PirateTalents.pick( TROPHY_STEP, rank( hero, Talent.TROPHY_RACK ) );
		return step <= 0 ? 0 : lootCount( hero ) / step;
	}

	//배우기 전에도 지금까지 센 수를 설명에 보인다
	public static String withCount( Talent talent, String desc ) {
		if (Dungeon.hero == null || talent != Talent.TROPHY_RACK && talent != Talent.NOTORIETY) return desc;
		int count = talent == Talent.TROPHY_RACK ? lootCount( Dungeon.hero ) : notoriety( Dungeon.hero );
		String line = Messages.get( Talent.class, talent.name() + ".count", count );
		int ranks = desc.indexOf( "\n\n_+1:_" );
		return ranks < 0 ? desc + "\n\n" + line : desc.substring( 0, ranks ) + "\n\n" + line + desc.substring( ranks );
	}

	//열면 더미의 종류가 바뀌므로 Heap.open이 그 전에 부른다
	public static void onHeapOpened( Hero hero, Heap heap ) {
		float share = PirateTalents.pick( FALSE_BOTTOM, rank( hero, Talent.FALSE_BOTTOM ) );
		if (share <= 0f) return;
		switch (heap.type) {
			case CHEST: case LOCKED_CHEST: case CRYSTAL_CHEST: case SKELETON:
				break;
			default:
				return;
		}
		int amount = pileShare( share );
		Item held = null;
		for (Item item : heap.items) {
			if (item instanceof Gold) held = item;
		}
		if (held != null) held.quantity( held.quantity() + amount );
		else              heap.items.add( 0, new Gold( amount ) );
		countLoot( hero );
		TalentAnnounce.show( hero, Talent.FALSE_BOTTOM );
	}

	// *** 작살과 처치 ***

	//근접, 투척 무기, 작살 모두의 피해에 더하는 비율
	static void damageBonus( Hero hero, Char enemy, TalentDamage sum ) {
		sum.add( notorietyBonus( hero ) );
	}

	//적에게서 작살을 뽑은 뒤. 적이 그 피해로 쓰러졌을 수도 있다
	static void onPulledOut( Hero hero, Char ch, boolean hit ) {
		if (!(ch instanceof Mob) || !ch.isFoe()) return;
		if (hero.hasTalent( Talent.STRIP_ARMOR ) && ch.isAlive()) {
			Buff.affect( ch, StrippedArmor.class ).strip( hero );
		}
	}

	static void onEnemyKilled( Hero hero, Mob mob ) {
		boolean byHarpoon = slainByHarpoon( hero );
		if (byHarpoon && mob.countsForTalentStacks()) {
			if (hero.hasTalent( Talent.NOTORIETY )) Buff.affect( hero, Notoriety.class ).add();
			if (hero.hasTalent( Talent.STOLEN_ARMOR )) Buff.affect( hero, StolenArmor.class ).add();
		}

		if (!lootable( mob )) return;
		if (byHarpoon && hero.hasTalent( Talent.STOLEN_RATIONS )) {
			Hunger hunger = hero.buff( Hunger.class );
			if (hunger != null) hunger.satisfy( PirateTalents.pick( RATIONS, rank( hero, Talent.STOLEN_RATIONS ) ) );
			countLoot( hero );
			TalentAnnounce.show( hero, Talent.STOLEN_RATIONS );
		}
		if (byHarpoon && hero.hasTalent( Talent.PRIZE_SHARE )) {
			int gold = pileShare( SHARE_GOLD );
			Gold.gain( hero, gold );
			hero.sprite.showStatusWithIcon( CharSprite.GOLD, Integer.toString( gold ), FloatingText.GOLD );
			countLoot( hero );
			int heal = DebtLedger.Debt.heal( hero, Math.round( hero.HT * PirateTalents.pick( SHARE_HEAL, rank( hero, Talent.PRIZE_SHARE ) ) ) );
			if (heal > 0) hero.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( heal ), FloatingText.HEALING );
		}
	}

	//쏘거나 뽑은 작살에 쓰러졌는지
	private static boolean slainByHarpoon( Hero hero ) {
		return hero.belongings.attackingWeapon() instanceof HarpoonShot;
	}

	// *** 벗겨 내기 ***

	//굴린 방어력에서 벗겨 낸 만큼 뺀 값. 음수면 그만큼 피해가 늘어난다
	public static int strippedArmor( Char ch, int dr ) {
		StrippedArmor stripped = ch.buff( StrippedArmor.class );
		return stripped == null ? dr : Math.max( dr - stripped.count, Math.min( dr, -stripped.lowest ) );
	}

	public static class StrippedArmor extends Buff {

		{
			type = buffType.NEGATIVE;
		}

		private int count = 0;
		//방어력이 0 아래로 얼마까지 내려가는지
		private int lowest = 0;

		private void strip( Hero hero ) {
			count++;
			lowest = Math.max( lowest, PirateTalents.pick( STRIP, rank( hero, Talent.STRIP_ARMOR ) ) );
		}

		@Override
		public int icon() {
			return BuffIndicator.VULNERABLE;
		}

		@Override
		public int talentIcon() {
			return Talent.STRIP_ARMOR.icon();
		}

		@Override
		public String iconTextDisplay() {
			return Integer.toString( count );
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", count, -lowest );
		}

		private static final String COUNT = "count";
		private static final String LOWEST = "lowest";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( COUNT, count );
			bundle.put( LOWEST, lowest );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			count = bundle.getInt( COUNT );
			lowest = bundle.getInt( LOWEST );
		}
	}

	// *** 쌓이는 것 ***

	private static abstract class Tally extends Buff {

		{
			type = buffType.POSITIVE;
			revivePersists = true;
		}

		protected int count = 0;

		protected abstract Talent talent();

		protected void add() {
			count++;
			BuffIndicator.refreshHero();
		}

		@Override
		public int icon() {
			return ((Hero) target).hasTalent( talent() ) ? BuffIndicator.UPGRADE : BuffIndicator.NONE;
		}

		@Override
		public String iconTextDisplay() {
			return Integer.toString( count );
		}

		private static final String COUNT = "count";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( COUNT, count );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			count = bundle.getInt( COUNT );
		}
	}

	public static class LootTally extends Tally {

		@Override
		protected Talent talent() {
			return Talent.TROPHY_RACK;
		}

		@Override
		public int talentIcon() {
			return Talent.TROPHY_RACK.icon();
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", count, trophyDamage( (Hero) target ) );
		}
	}

	//지금 층에서 쌓은 수. 갈래에서는 0
	private static int onThisFloor( FloorKills buff ) {
		return buff == null || !buff.counts() ? 0 : buff.kills[Dungeon.depth];
	}

	public static int notoriety( Hero hero ) {
		return onThisFloor( hero == null ? null : hero.buff( Notoriety.class ) );
	}

	private static float notorietyBonus( Hero hero ) {
		return notoriety( hero ) * PirateTalents.pick( NOTORIETY, rank( hero, Talent.NOTORIETY ) );
	}

	//빼앗은 갑옷이 이 층에서 더하는 방어력
	public static int stolenArmor( Hero hero ) {
		return Math.min( onThisFloor( hero.buff( StolenArmor.class ) ), PirateTalents.pick( STOLEN_ARMOR, rank( hero, Talent.STOLEN_ARMOR ) ) );
	}

	//층마다 따로 세는 처치 수
	private static abstract class FloorKills extends Buff {

		{
			type = buffType.POSITIVE;
			revivePersists = true;
		}

		private int[] kills = new int[27];

		private boolean counts() {
			return Dungeon.branch == 0 && Dungeon.depth >= 0 && Dungeon.depth < kills.length;
		}

		protected void add() {
			if (!counts()) return;
			kills[Dungeon.depth] = Math.min( NOTORIETY_MAX, kills[Dungeon.depth] + 1 );
			BuffIndicator.refreshHero();
		}

		private static final String KILLS = "kills";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( KILLS, kills );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			kills = bundle.getIntArray( KILLS );
		}
	}

	public static class Notoriety extends FloorKills {

		private int percent() {
			return Math.round( notorietyBonus( (Hero) target ) * 100 );
		}

		@Override
		public int icon() {
			return percent() > 0 ? BuffIndicator.UPGRADE : BuffIndicator.NONE;
		}

		@Override
		public int talentIcon() {
			return Talent.NOTORIETY.icon();
		}

		@Override
		public String iconTextDisplay() {
			return "+" + percent() + "%";
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", notoriety( (Hero) target ), NOTORIETY_MAX, percent() );
		}
	}

	public static class StolenArmor extends FloorKills {

		@Override
		public int icon() {
			return stolenArmor( (Hero) target ) > 0 ? BuffIndicator.ARMOR : BuffIndicator.NONE;
		}

		@Override
		public int talentIcon() {
			return Talent.STOLEN_ARMOR.icon();
		}

		@Override
		public String iconTextDisplay() {
			return "+" + stolenArmor( (Hero) target );
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", stolenArmor( (Hero) target ), PirateTalents.pick( STOLEN_ARMOR, rank( (Hero) target, Talent.STOLEN_ARMOR ) ) );
		}
	}

	// *** 보물 지도 ***

	static void onLevelEnter( Hero hero ) {
		FlagPlanted planted = hero.buff( FlagPlanted.class );
		//투기장에 다녀오면 깃발은 사라졌는데 버프만 들어가기 전으로 되돌아와 있다
		if (planted != null && planted.flag() == null) planted.detach();
		//깃발을 둔 채 떠났던 층
		PirateFlag standing = PirateFlag.standing( hero );
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
			if (mob instanceof PirateFlag && mob != standing || mob instanceof PirateSailor && standing == null) mob.clearAway();
		}
		if (hero.hasTalent( Talent.TREASURE_MAP ) && Dungeon.level.firstVisit) buryTreasure( hero, Dungeon.level );
	}

	private static void buryTreasure( Hero hero, Level level ) {
		if (Dungeon.branch != 0 || Dungeon.depth < 1 || Dungeon.depth > 25 || GamblerTalents.bossFloor( level )) return;

		//영웅은 낭떠러지로 떨어져 들어올 수도 있어, 입구에서 재야 자리가 늘 같다
		int from = level.getTransition( null ) == null ? hero.pos : level.entrance();
		PathFinder.buildDistanceMap( from, level.passable );
		ArrayList<Integer> cells = new ArrayList<>();
		for (int cell = 0; cell < level.length(); cell++) {
			if (cell != from && PathFinder.distance[cell] != Integer.MAX_VALUE && canBury( level, cell )) cells.add( cell );
		}
		if (cells.isEmpty()) return;

		Random.pushGenerator( Dungeon.seedCurDepth() + TREASURE_PLACE_SALT );
		int spot = Random.element( cells );
		Random.popGenerator();

		Treasure treasure = new Treasure();
		treasure.pos( spot, level );
		level.customTiles.add( treasure );
		level.mapped[spot] = true;
	}

	private static boolean canBury( Level level, int cell ) {
		if (level.map[cell] != Terrain.EMPTY && level.map[cell] != Terrain.EMPTY_DECO) return false;
		if (level.heaps.get( cell ) != null || level.traps.get( cell ) != null || level.plants.get( cell ) != null
				|| level.getTransition( cell ) != null) {
			return false;
		}
		//상점이나 불길 방처럼 걸어 닿아도 마음 놓고 팔 수 없는 방
		if (level instanceof RegularLevel && ((RegularLevel) level).room( cell ) instanceof SpecialRoom) return false;
		for (Mob mob : level.mobs) {
			if (mob.pos == cell && mob.alignment != Char.Alignment.ALLY) return false;
		}
		int x = cell % level.width(), y = cell / level.width();
		for (CustomTilemap tiles : level.customTiles) {
			if (x >= tiles.tileX && x < tiles.tileX + tiles.tileW && y >= tiles.tileY && y < tiles.tileY + tiles.tileH) return false;
		}
		return true;
	}

	private static Treasure treasureAt( int cell ) {
		for (CustomTilemap tiles : Dungeon.level.customTiles) {
			if (tiles instanceof Treasure && tiles.tileX + tiles.tileY * Dungeon.level.width() == cell) return (Treasure) tiles;
		}
		return null;
	}

	public static boolean digUnderfoot( Hero hero ) {
		Treasure treasure = treasureAt( hero.pos );
		if (treasure == null) return false;
		hero.operateDevice( hero.pos, () -> dig( hero, treasure ) );
		return true;
	}

	private static void dig( Hero hero, Treasure treasure ) {
		Dungeon.level.customTiles.remove( treasure );
		treasure.erase();

		ArrayList<Item> found = new ArrayList<>();
		Random.pushGenerator( Dungeon.seedCurDepth() + TREASURE_ITEM_SALT );
		found.add( new Gold().random() );
		if (Random.Float() < PirateTalents.pick( MAP_ITEM, rank( hero, Talent.TREASURE_MAP ) )) {
			found.add( Generator.randomUsingDefaults( Random.Int( 2 ) == 0 ? Generator.Category.POTION : Generator.Category.SCROLL ) );
		}
		Random.popGenerator();
		for (Item item : found) Dungeon.level.drop( item, hero.pos ).sprite.drop();
		countLoot( hero );
		TalentAnnounce.show( hero, Talent.TREASURE_MAP );
	}

	//보물이 묻힌 자리. 층에 함께 저장된다
	public static class Treasure extends CustomTilemap {

		{
			texture = Assets.Environment.TREASURE_MARK;
		}

		@Override
		protected int[] artTiles( Level level ) {
			return new int[]{ 0 };
		}

		//그림이 있는 칸은 본디 물을 막는데, 이것은 바닥이 아니라 표시일 뿐이다
		@Override
		public boolean allowWater( int tileX, int tileY ) {
			return true;
		}

		private void erase() {
			if (vis != null && vis.alive) vis.killAndErase();
		}

		@Override
		public int floorIcon( int tileX, int tileY ) {
			return CellIcon.TREASURE;
		}

		@Override
		public String name( int tileX, int tileY ) {
			return Messages.get( this, "name" );
		}

		@Override
		public String desc( int tileX, int tileY ) {
			return Messages.get( this, "desc" );
		}
	}

	// *** 깃발 ***

	public static int crewSize( Hero hero ) {
		return CREW + PirateTalents.pick( MORE_CREW, rank( hero, Talent.ALL_ABOARD ) );
	}

	//깃발에서 이만큼 떨어진 적까지만 선원이 덤빔
	public static int crewReach( Hero hero ) {
		return CREW_REACH + PirateTalents.pick( WIDER, rank( hero, Talent.WIDE_DECK ) );
	}

	//선원이 준 장비로 얻는 피해와 방어력에 곱하는 값
	public static float crewGearFactor( Hero hero ) {
		return 1f + PirateTalents.pick( CREW_GEAR, rank( hero, Talent.ARM_THE_CREW ) );
	}

	//선원이 대신 받는 몫. 때린 적에게 되갚거나 그 적의 효과를 옮겨 받지 않게 출처를 따로 둔다
	public static class CaptainGuard { }

	//깃발 곁의 란이 받을 피해에서 가장 가까운 선원이 대신 받는 만큼을 뺀다
	static int shareWithCrew( Hero hero, int damage, Object src ) {
		float share = PirateTalents.pick( GUARD, rank( hero, Talent.COUNTING_ON_YOU ) );
		if (share <= 0 || damage <= 0 || src instanceof Hunger || !hero.isAlive() || hero.isInvulnerable( src.getClass() )) return damage;
		PirateFlag flag = PirateFlag.standing( hero );
		if (flag == null || Dungeon.level.distance( flag.pos, hero.pos ) > GUARD_REACH) return damage;

		PirateSailor guard = null;
		for (Mob mob : Dungeon.level.mobs) {
			if (mob instanceof PirateSailor && mob.isAlive()
					&& (guard == null || Dungeon.level.trueDistance( hero.pos, mob.pos ) < Dungeon.level.trueDistance( hero.pos, guard.pos ))) {
				guard = (PirateSailor) mob;
			}
		}
		int taken = Math.round( damage * share );
		if (guard == null || taken <= 0) return damage;
		guard.damage( taken, new CaptainGuard() );
		return damage - taken;
	}

	public static void plantFlag( Hero hero, int cell ) {
		Buff.detach( hero, FlagPlanted.class );
		Buff.affect( hero, FlagPlanted.class, FLAG_TURNS ).flag = PirateFlag.plant( cell ).id();
		PirateSailor.board( hero, cell );
	}

	//선원들에게 준 무기와 갑옷. 깃발이 사라지거나 선원이 쓰러져도 남아 다음에 다시 갖추고 나타난다
	public static class CrewGear extends Buff {

		public static final int MOST = CREW + 4;

		{
			revivePersists = true;
		}

		private final MeleeWeapon[] weapons = new MeleeWeapon[MOST];
		private final Armor[] armors = new Armor[MOST];

		public static CrewGear of( Hero hero ) {
			return hero == null ? null : hero.buff( CrewGear.class );
		}

		public MeleeWeapon weapon( int sailor ) {
			return weapons[sailor];
		}

		public Armor armor( int sailor ) {
			return armors[sailor];
		}

		//전에 준 것은 사라진다. 증강만 남기고 평범한 장비로 만든다
		public void give( int sailor, Item item ) {
			item.level( 0 );
			item.cursed = false;
			if (item instanceof Armor) {
				((Armor) item).glyph = null;
				((Armor) item).glyphHardened = false;
				((Armor) item).curseInfusionBonus = false;
			} else {
				((MeleeWeapon) item).enchantment = null;
				((MeleeWeapon) item).enchantHardened = false;
				((MeleeWeapon) item).curseInfusionBonus = false;
			}
			item.identify( false );
			if (item instanceof Armor) armors[sailor] = (Armor) item;
			else                       weapons[sailor] = (MeleeWeapon) item;
		}

		private static final String WEAPON = "weapon";
		private static final String ARMOR = "armor";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			for (int i = 0; i < MOST; i++) {
				if (weapons[i] != null) bundle.put( WEAPON + i, weapons[i] );
				if (armors[i] != null)  bundle.put( ARMOR + i, armors[i] );
			}
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			for (int i = 0; i < MOST; i++) {
				if (bundle.contains( WEAPON + i )) weapons[i] = (MeleeWeapon) bundle.get( WEAPON + i );
				if (bundle.contains( ARMOR + i ))  armors[i] = (Armor) bundle.get( ARMOR + i );
			}
		}
	}

	//깃발이 서 있는 시간. 깃발과 이 버프는 어느 쪽이 먼저 사라져도 함께 사라진다
	public static class FlagPlanted extends FlavourBuff {

		{
			type = buffType.POSITIVE;
		}

		private int flag = 0;
		private int depth = Dungeon.depth;
		private int branch = Dungeon.branch;

		public PirateFlag flag() {
			if (Dungeon.level == null || !here()) return null;
			for (Mob mob : Dungeon.level.mobs) {
				if (mob instanceof PirateFlag && mob.id() == flag) return (PirateFlag) mob;
			}
			return null;
		}

		//깃발이 쓰러져 층에서 이미 빠진 뒤에도 물을 수 있게 번호만 견준다
		public boolean holds( PirateFlag which ) {
			return which.id() == flag;
		}

		private boolean here() {
			return Dungeon.depth == depth && Dungeon.branch == branch;
		}

		@Override
		public void detach() {
			PirateFlag standing = flag();
			super.detach();
			if (standing != null && standing.isAlive()) standing.clearAway();
			if (here()) PirateSailor.leave();
			if (target != null && target.isAlive()) {
				AbilityCooldown.start( target, new RaiderAbilities.PlantFlag(), FLAG_COOLDOWN );
			}
			Item.updateQuickslot();
		}

		@Override
		public int icon() {
			return BuffIndicator.MARK;
		}

		@Override
		public int heroIcon() {
			return new RaiderAbilities.PlantFlag().heroIcon() + HeroIcon.SPELL_ACTION_OFFSET;
		}

		@Override
		public float iconFadePercent() {
			return Math.max( 0, (FLAG_TURNS - visualcooldown()) / FLAG_TURNS );
		}

		@Override
		public String desc() {
			String desc = Messages.get( this, "desc" ) + "\n";
			Hero hero = (Hero) target;
			if (hero.hasTalent( Talent.COUNTING_ON_YOU )) {
				desc += "\n" + Messages.get( this, "guard", Math.round( PirateTalents.pick( GUARD, rank( hero, Talent.COUNTING_ON_YOU ) ) * 100 ) );
			}
			return desc + "\n" + Messages.get( this, "turns", dispTurns() );
		}

		private static final String FLAG = "flag";
		private static final String DEPTH = "depth";
		private static final String BRANCH = "branch";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( FLAG, flag );
			bundle.put( DEPTH, depth );
			bundle.put( BRANCH, branch );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			flag = bundle.getInt( FLAG );
			depth = bundle.getInt( DEPTH );
			branch = bundle.getInt( BRANCH );
		}
	}
}
