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

package dev.catailog.vanisheddungeon.levels;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Challenges;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.ChampionEnemy;
import dev.catailog.vanisheddungeon.actors.buffs.Hunger;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.mobs.DM100;
import dev.catailog.vanisheddungeon.actors.mobs.DM200;
import dev.catailog.vanisheddungeon.actors.mobs.DemonGladiator;
import dev.catailog.vanisheddungeon.actors.mobs.DrunkDwarf;
import dev.catailog.vanisheddungeon.actors.mobs.Elemental;
import dev.catailog.vanisheddungeon.actors.mobs.EmptyArmor;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.MobSpawner;
import dev.catailog.vanisheddungeon.actors.mobs.Necromancer;
import dev.catailog.vanisheddungeon.actors.mobs.QuartzBolas;
import dev.catailog.vanisheddungeon.actors.mobs.Searchlight;
import dev.catailog.vanisheddungeon.actors.mobs.Shaman;
import dev.catailog.vanisheddungeon.actors.mobs.Spinner;
import dev.catailog.vanisheddungeon.actors.mobs.SpoolRat;
import dev.catailog.vanisheddungeon.actors.mobs.Thief;
import dev.catailog.vanisheddungeon.actors.mobs.Warlock;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.ArenaDoorkeeper;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Imp;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.items.EquipableItem;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.armor.Armor;
import dev.catailog.vanisheddungeon.items.armor.ClothArmor;
import dev.catailog.vanisheddungeon.items.armor.PlateArmor;
import dev.catailog.vanisheddungeon.items.artifacts.Artifact;
import dev.catailog.vanisheddungeon.items.food.SmallRation;
import dev.catailog.vanisheddungeon.items.potions.PotionOfExperience;
import dev.catailog.vanisheddungeon.items.potions.PotionOfHealing;
import dev.catailog.vanisheddungeon.items.potions.PotionOfStrength;
import dev.catailog.vanisheddungeon.items.quest.EscapeCrystal;
import dev.catailog.vanisheddungeon.items.rings.Ring;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfLullaby;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfMagicMapping;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfMirrorImage;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfRage;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfRecharging;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfRemoveCurse;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfRetribution;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfTeleportation;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfTerror;
import dev.catailog.vanisheddungeon.items.stones.StoneOfAggression;
import dev.catailog.vanisheddungeon.items.stones.StoneOfAugmentation;
import dev.catailog.vanisheddungeon.items.stones.StoneOfBlast;
import dev.catailog.vanisheddungeon.items.stones.StoneOfBlink;
import dev.catailog.vanisheddungeon.items.stones.StoneOfDeepSleep;
import dev.catailog.vanisheddungeon.items.stones.StoneOfEnchantment;
import dev.catailog.vanisheddungeon.items.stones.StoneOfFlock;
import dev.catailog.vanisheddungeon.items.stones.StoneOfShock;
import dev.catailog.vanisheddungeon.items.wands.Wand;
import dev.catailog.vanisheddungeon.items.wands.WandOfLivingEarth;
import dev.catailog.vanisheddungeon.items.weapon.Weapon;
import dev.catailog.vanisheddungeon.items.weapon.melee.MeleeWeapon;
import dev.catailog.vanisheddungeon.items.weapon.melee.WornShortsword;
import dev.catailog.vanisheddungeon.items.weapon.missiles.MissileWeapon;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.levels.traps.BurningTrap;
import dev.catailog.vanisheddungeon.levels.traps.GrippingTrap;
import dev.catailog.vanisheddungeon.levels.traps.OozeTrap;
import dev.catailog.vanisheddungeon.levels.traps.PoisonDartTrap;
import dev.catailog.vanisheddungeon.levels.traps.ShockingTrap;
import dev.catailog.vanisheddungeon.levels.traps.ToxicTrap;
import dev.catailog.vanisheddungeon.levels.traps.Trap;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.plants.Sungrass;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.InterlevelScene;
import dev.catailog.vanisheddungeon.sprites.ArenaDoorkeeperSprite;
import dev.catailog.vanisheddungeon.sprites.ImpSprite;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import dev.catailog.vanisheddungeon.utils.GLog;
import dev.catailog.vanisheddungeon.windows.WndBag;
import dev.catailog.vanisheddungeon.windows.WndColosseumPrize;
import dev.catailog.vanisheddungeon.windows.WndOptions;
import dev.catailog.vanisheddungeon.windows.WndTitledMessage;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.function.IntConsumer;

public class ColosseumLevel extends Level {

	public static final int BRANCH = 3;

	@Override
	public boolean sealsExp() {
		return true;
	}

	public static final int STAGES = 8;
	public static final int SCORE_PER_STAGE = 500;

	public enum Kind { START, NORMAL, ELITE, REST, GAMBLE, BOSS }
	public enum Rule { NONE, NARROW, TRAPS, DARK, GRASS, WATER }
	public enum Bet { NO_WANDS, NO_POTIONS, NO_SEEDS, NO_THROWN, NO_ARMOR }
	public enum Prize { WEAPON, ARMOR, WAND, RING }

	//tight: 문이나 기둥 줄이 길을 좁혀 큰 적이 다니지 못하는 배치
	public enum Layout {
		NONE( false ), COVER( false ), CENTRE_WALL( false ), HALVES( true ), GRASS_RING( false ), POOL( false ), ZIGZAG( false ),
		THREE_ROOMS( true ), KEEP( false ), LOW_MAZE( true ), TOWERS( false );

		public final boolean tight;

		Layout( boolean tight ) {
			this.tight = tight;
		}
	}

	private static final int SHUT = 0;
	private static final int OPEN = 1;
	private static final int ACTIVE = 2;
	private static final int DONE = 3;
	private static final int PASSED = 4;

	private static final int MARGIN = 2;
	private static final int NORMAL_RADIUS = 6;
	private static final int ELITE_RADIUS = 7;
	//가장 큰 전투 경기장의 울타리 바로 바깥이 갈림목
	private static final int REACH = ELITE_RADIUS + 2;
	private static final int PITCH = 2 * REACH + 4;
	private static final int ROW_PITCH = 2 * ELITE_RADIUS + 4;
	private static final int BOSS_RADIUS = 7;
	private static final int BOSS_REACH = BOSS_RADIUS + 3;
	private static final int START_X = MARGIN + REACH;
	private static final int MID_Y = ROW_PITCH + REACH;
	private static final int WIDTH = columnX( STAGES ) + BOSS_REACH + MARGIN + 1;
	private static final int HEIGHT = 2 * MID_Y + 1;

	private static final int FIRST_SPECIAL_STAGE = 3;
	private static final float ELITE_CHANCE = 1 / 3f;

	private static final int[] FOE_COUNT = { 0, 1, 2, 1, 2, 1, 2, 2 };
	private static final int[] FOE_TRAITS = { 0, 0, 0, 1, 1, 1, 1, 2 };

	private static final int[] PRIZE_TIER = { 0, 2, 2, 3, 3, 4, 4, 5 };
	private static final int[] PRIZE_LEVEL = { 0, 1, 1, 1, 1, 1, 1, 1 };
	private static final int PLAIN = 0;
	private static final int ENCHANTED = 1;
	private static final int CURSED = 2;
	private static final int HEALING_EVERY = 2;
	private static final int REMOVE_CURSE_STAGE = 3;
	static final Class<?>[] NO_POTIONS = { PotionOfHealing.class, PotionOfExperience.class, PotionOfStrength.class };
	static final Class<?>[] NO_SEEDS = { Sungrass.Seed.class };
	//층을 밝히거나 경기장 밖으로 옮겨 가거나 물약을 감정하는 것은 빼고, 경기에서 쓸 것만
	static final Class<?>[] SUPPLY_SCROLLS = {
			ScrollOfMirrorImage.class, ScrollOfRecharging.class, ScrollOfLullaby.class,
			ScrollOfRage.class, ScrollOfRetribution.class, ScrollOfTerror.class
	};
	static final Class<?>[] SUPPLY_STONES = {
			StoneOfFlock.class, StoneOfShock.class, StoneOfBlink.class, StoneOfDeepSleep.class,
			StoneOfAggression.class, StoneOfBlast.class, StoneOfEnchantment.class, StoneOfAugmentation.class
	};

	private static final int CHANGE_LOW = -1;
	private static final int CHANGE_HIGH = 1;

	private static final int REST_HEALING = 1;
	private static final int REST_SUNGRASS = 2;

	//결승 경기장의 기둥 고리. 검투사의 돌진이 기둥에 처박히면 벽과 같이 빈틈이 생긴다.
	//기둥 때문에 예고를 한 걸음으로 못 피하는 자리가 새로 생기지 않는 배치다
	private static final int[][] BOSS_PILLARS = { { 0, -5 }, { 0, 5 }, { 4, 4 }, { -4, 4 }, { 4, -4 }, { -4, -4 } };
	private static final int[][] TREASURE_SPOTS = { { -2, -2 }, { 0, -2 }, { 2, -2 }, { -2, 2 }, { 0, 2 }, { 2, 2 } };
	private static final int TREASURE_ARTIFACT_LEVEL = 5;

	private static final int DARK_VIEW = 2;
	private static final int TRAP_COUNT = 4;
	private static final int HIDDEN_TRAP_COUNT = 3;
	private static final float GRASS_CHANCE = 0.5f;
	private static final int PILLAR_SPACING = 2;
	private static final int NARROW_SHRINK = 3;
	private static final float GRASS_PATCH_CHANCE = 0.6f;

	private static final Layout[] NORMAL_LAYOUTS = {
			Layout.COVER, Layout.CENTRE_WALL, Layout.HALVES, Layout.GRASS_RING, Layout.POOL, Layout.ZIGZAG
	};
	private static final Layout[] ELITE_LAYOUTS = {
			Layout.THREE_ROOMS, Layout.KEEP, Layout.LOW_MAZE, Layout.TOWERS
	};
	private static final int SIGN_REACH = 4;

	//단계마다 적을 뽑는 층 범위. 이번 판에 영웅이 지나온 갈래(감옥이나 관저, 동굴이나 석영 동굴, 도시나 물약 공방)의
	//그 층 몬스터만 나오고, 투기장 입구 층보다 깊은 층은 보지 않는다. 뒤 단계일수록 더 깊은 층까지 본다
	private static final int[][] FOE_FLOORS = {
			{}, { 6, 7 }, { 6, 9 }, { 11, 12 }, { 11, 14 }, { 16, 16 }, { 16, 17 }, { 16, 19 }
	};
	//도둑은 보급품을 훔쳐 벽 뒤로 달아나면 그 물건이 봉쇄된 경기장에서 영영 사라진다
	private static final Class<?>[] UNFIT_FOES = { Thief.class };

	//챔피언 특성. 순서는 저장된 경기장의 속성 번호라 바꾸지 않는다
	private static final Class<?>[] CHAMPIONS = {
			ChampionEnemy.Blazing.class, ChampionEnemy.Projecting.class, ChampionEnemy.AntiMagic.class,
			ChampionEnemy.Blessed.class, ChampionEnemy.Growing.class
	};
	//거대(피해 5분의 1)와 축복(명중, 회피 4배)은 투기장 장비로 뚫을 수 없어 붙이지 않는다
	private static final int[] PICKED_TRAITS = { 0, 1, 2, 4 };
	private static final int BLAZING = 1;
	private static final int PROJECTING = 1 << 1;
	private static final int FIRST_FULL_ELITE_STAGE = 5;
	private static final int[] EARLY_ELITE_TRAITS = { 2, 4 };

	private static final Class<?>[] SHOOTERS = {
			Spinner.class, DM100.class, DM200.class, Shaman.class, Warlock.class, Elemental.class,
			Searchlight.class, SpoolRat.class, QuartzBolas.class, DrunkDwarf.class, Necromancer.class
	};

	private static final Class<?>[] TRAPS = {
			GrippingTrap.class, PoisonDartTrap.class, ShockingTrap.class,
			BurningTrap.class, OozeTrap.class, ToxicTrap.class
	};

	{
		color1 = 0x2e6222;
		color2 = 0x4e8c2c;
	}

	private ArrayList<Arena> arenas = new ArrayList<>();

	private int stagesCleared = 0;

	private int active = -1;
	private int[] foeIds = new int[0];

	private Bet challenge = null;
	private boolean challengeFailed = false;

	private ArrayList<Item> prizes = null;

	private boolean briefed = false;

	//나가는 중에 저장된 층에만 있다. 이때는 돌아갈 자리를 적은 탈출 수정이 이미 없다
	private int wayOut = -1;
	private Item keepsakeLeft = null;

	private static int columnX( int stage ) {
		return START_X + stage * PITCH + (stage == STAGES ? BOSS_REACH - REACH : 0);
	}

	private static int reach( int stage ) {
		return stage == STAGES ? BOSS_REACH : REACH;
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_COLOSSEUM;
	}

	//경기장 문은 쇠창살이라 타지 않음
	@Override
	protected boolean flamableTerrain( int terrain ) {
		return terrain != Terrain.DOOR && terrain != Terrain.OPEN_DOOR && super.flamableTerrain( terrain );
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_CITY;
	}

	@Override
	public String featuresTex() {
		return Assets.Environment.TERRAIN_FEATURES_COLOSSEUM;
	}

	@Override
	public String raisedTerrainTex() {
		return Assets.Environment.RAISED_TERRAIN_COLOSSEUM;
	}

	@Override
	public void playLevelMusic() {
		Music.INSTANCE.play( Assets.Music.CITY_TENSE, true );
	}

	@Override
	protected boolean build() {
		setSize( WIDTH, HEIGHT );
		Arrays.fill( map, Terrain.WALL );

		arenas = new ArrayList<>();
		ArrayList<ArrayList<Arena>> stages = new ArrayList<>();

		Arena start = new Arena( Kind.START, 0, columnX( 0 ), MID_Y );
		arenas.add( start );
		stages.add( new ArrayList<>( Arrays.asList( start ) ) );

		for (int stage = 1; stage <= STAGES; stage++) {
			int count = stage == STAGES ? 1 : Random.IntRange( 2, 3 );
			int special = stage >= FIRST_SPECIAL_STAGE && stage < STAGES && Random.Int( 2 ) == 0 ? Random.Int( count ) : -1;
			Kind specialKind = Random.Int( 2 ) == 0 ? Kind.REST : Kind.GAMBLE;

			ArrayList<Arena> column = new ArrayList<>();
			for (int i = 0; i < count; i++) {
				Kind kind;
				if (stage == STAGES) kind = Kind.BOSS;
				else if (i == special) kind = specialKind;
				else if (stage == 1) kind = Kind.NORMAL;
				else kind = Random.Float() < ELITE_CHANCE ? Kind.ELITE : Kind.NORMAL;

				int cy = MID_Y + Math.round( (2 * i - (count - 1)) * ROW_PITCH / 2f );
				Arena a = new Arena( kind, stage, columnX( stage ), cy );
				plan( a );
				arenas.add( a );
				column.add( a );
			}
			stages.add( column );
		}

		for (int stage = 0; stage < STAGES; stage++) {
			link( stages.get( stage ), stages.get( stage + 1 ) );
		}

		for (Arena a : arenas) paint( a );
		for (Arena a : arenas) {
			for (int n : a.next) carveCorridor( a, arenas.get( n ) );
		}
		for (Arena a : arenas) {
			for (int n : a.next) {
				Arena to = arenas.get( n );
				to.addSign( placeSign( branch( a, to ), approaches( to ) ) );
			}
		}

		start.state = DONE;
		map[exitCell( start )] = Terrain.DOOR;
		for (int n : start.next) {
			Arena a = arenas.get( n );
			a.state = OPEN;
			map[entryCell( a )] = Terrain.EMPTY;
		}

		//돌아갈 수 없는 층이라 계단을 그리지 않는다. 도착 자리로 쓸 전이만 남긴다
		int entrance = xy( start.cx - 1, start.cy );
		transitions.add( new LevelTransition( this,
				entrance,
				LevelTransition.Type.BRANCH_ENTRANCE,
				Dungeon.depth,
				0,
				LevelTransition.Type.BRANCH_EXIT ) );
		return true;
	}

	private int xy( int x, int y ) {
		return x + y * width();
	}

	//도전 과제가 이미 막아 둔 것을 포기하는 내기는 거는 것이 없다
	private static boolean wonForFree( Bet bet ) {
		return bet == Bet.NO_SEEDS && Dungeon.isChallenged( Challenges.NO_HERBALISM );
	}

	private void plan( Arena a ) {
		if (a.combat()) {
			if (a.kind != Kind.BOSS && a.stage >= 2) {
				//규칙 없음으로 나온 굴림은 기둥 투기장을 만듦. 이건 모양이지 규칙이 아님
				int roll = Random.Int( Rule.values().length );
				if (roll == 0) a.pillars = true;
				else a.rule = Rule.values()[roll];
			}
			if (a.kind != Kind.BOSS && !a.pillars && a.rule != Rule.NARROW) {
				a.layout = Random.element( a.kind == Kind.ELITE ? ELITE_LAYOUTS : NORMAL_LAYOUTS );
			}
			a.prize = Random.element( Prize.values() );

			Bet[] challenges = Bet.values().clone();
			Random.shuffle( challenges );
			a.challenges = new Bet[2];
			int offered = 0;
			for (Bet bet : challenges) {
				if (offered < a.challenges.length && !wonForFree( bet )) a.challenges[offered++] = bet;
			}

			if (a.kind == Kind.BOSS) {
				a.foes = new Class[]{ DemonGladiator.class };
				a.traits = new int[]{ 0 };
			} else {
				Class<?>[] pool = foePool( a.stage );
				int count = FOE_COUNT[a.stage];
				a.foes = new Class[count];
				a.traits = new int[count];
				for (int i = 0; i < count; i++) {
					Class<?> cls;
					do {
						cls = Random.element( pool );
						if (cls == Shaman.class) cls = Shaman.random();
						else if (cls == Elemental.class) cls = Elemental.random();
					} while (a.cramped() && isLarge( cls ));
					a.foes[i] = cls;
				}
				int traits = FOE_TRAITS[a.stage] + (a.kind == Kind.ELITE ? 1 : 0);
				for (int t = 0; t < traits; t++) {
					int to = 0;
					for (int i = 1; i < count; i++) {
						if (Integer.bitCount( a.traits[i] ) < Integer.bitCount( a.traits[to] )) to = i;
					}
					boolean early = a.kind == Kind.ELITE && t == traits - 1 && a.stage < FIRST_FULL_ELITE_STAGE;
					int trait;
					do {
						int[] choices = early ? EARLY_ELITE_TRAITS : PICKED_TRAITS;
						trait = choices[Random.Int( choices.length )];
					} while ((a.traits[to] & (1 << trait)) != 0 || !traitsFit( a.foes[to], a.traits[to] | (1 << trait) ));
					a.traits[to] |= 1 << trait;
				}
			}
		}
		a.seed = Random.Long();
	}

	static Class<?>[] foePool( int stage ) {
		int first = FOE_FLOORS[stage][0];
		int last = Math.max( first, Math.min( FOE_FLOORS[stage][1], Dungeon.depth ) );
		LinkedHashSet<Class<?>> pool = new LinkedHashSet<>();
		for (int depth = first; depth <= last; depth++) pool.addAll( MobSpawner.floorMobs( depth ) );
		pool.removeAll( Arrays.asList( UNFIT_FOES ) );
		return pool.toArray( new Class<?>[0] );
	}

	static boolean traitsFit( Class<?> foe, int traits ) {
		if ((traits & PROJECTING) == 0) return true;
		if ((traits & BLAZING) != 0) return false;
		for (Class<?> shooter : SHOOTERS) {
			if (shooter.isAssignableFrom( foe )) return false;
		}
		return true;
	}

	private static boolean isLarge( Class<?> cls ) {
		return ((Mob) Reflection.newInstance( cls )).properties().contains( Char.Property.LARGE );
	}

	private void link( ArrayList<Arena> from, ArrayList<Arena> to ) {
		if (from.size() == 1) {
			int[] next = new int[to.size()];
			for (int j = 0; j < to.size(); j++) next[j] = arenas.indexOf( to.get( j ) );
			from.get( 0 ).next = next;
			return;
		}

		ArrayList<int[]> links;
		int tries = 0;
		do {
			links = staircase( from.size(), to.size() );
			tries++;
		} while (tries < 20 && mostLinksFromOne( links, from.size() ) > 2);

		for (int i = 0; i < from.size(); i++) {
			ArrayList<Integer> next = new ArrayList<>();
			for (int[] l : links) {
				if (l[0] == i) next.add( arenas.indexOf( to.get( l[1] ) ) );
			}
			int[] arr = new int[next.size()];
			for (int k = 0; k < arr.length; k++) arr[k] = next.get( k );
			from.get( i ).next = arr;
		}
	}

	private static ArrayList<int[]> staircase( int n, int m ) {
		ArrayList<int[]> links = new ArrayList<>();
		int i = 0, j = 0;
		links.add( new int[]{ i, j } );
		while (i < n - 1 || j < m - 1) {
			boolean moveI, moveJ;
			if (i == n - 1) {
				moveI = false;
				moveJ = true;
			} else if (j == m - 1) {
				moveI = true;
				moveJ = false;
			} else {
				int roll = Random.Int( 3 );
				moveI = roll != 1;
				moveJ = roll != 0;
			}
			if (moveI) i++;
			if (moveJ) j++;
			links.add( new int[]{ i, j } );
		}
		return links;
	}

	private static int mostLinksFromOne( ArrayList<int[]> links, int n ) {
		int most = 0;
		for (int i = 0; i < n; i++) {
			int count = 0;
			for (int[] l : links) if (l[0] == i) count++;
			most = Math.max( most, count );
		}
		return most;
	}

	private void paint( Arena a ) {
		int r = a.r;
		for (int y = a.cy - r - 1; y <= a.cy + r + 1; y++) {
			for (int x = a.cx - r - 1; x <= a.cx + r + 1; x++) {
				if (a.inside( x, y )) {
					map[xy( x, y )] = floor( a, x - a.cx, y - a.cy );
				} else if (a.bordersInside( x, y )) {
					map[xy( x, y )] = a.fence();
				}
			}
		}

		if (a.layout != Layout.NONE) {
			lay( a );
			scatterGrass( a );
		}
		if (a.kind == Kind.BOSS) {
			for (int[] p : BOSS_PILLARS) put( a, 1, 1, p[0], p[1], Terrain.STATUE_SP );
		}
		//기둥은 경기장 모래 위에 선다. 관중석(지역 장식)은 관중 연출이 통째 그림에 붙으므로 기록하지 않는다
		for (int y = a.cy - r; y <= a.cy + r; y++) {
			for (int x = a.cx - r; x <= a.cx + r; x++) {
				if (a.inside( x, y ) && map[xy( x, y )] == Terrain.STATUE_SP) recordFloorBeneath( xy( x, y ), Terrain.EMPTY );
			}
		}
		applyRule( a );
		clearGateRows( a );

		if (a.rule == Rule.TRAPS) {
			ArrayList<Integer> spots = new ArrayList<>();
			for (int cell : a.floorCells( this )) {
				int dx = Math.abs( cell % width() - a.cx );
				int dy = Math.abs( cell / width() - a.cy );
				if (dy > 0 && dx + dy > 1 && map[cell] == Terrain.EMPTY) spots.add( cell );
			}
			for (int k = 0; k < TRAP_COUNT + HIDDEN_TRAP_COUNT && !spots.isEmpty(); k++) {
				int cell = spots.remove( Random.Int( spots.size() ) );
				Trap trap = k < TRAP_COUNT ? makeTrap().reveal() : makeHiddenTrap();
				setTrap( trap, cell );
				map[cell] = trap.visible ? Terrain.TRAP : Terrain.SECRET_TRAP;
			}
		}

		if (a.kind != Kind.START) {
			map[entryCell( a )] = closedGate( a );
			map[exitCell( a )] = a.fence();
		}
	}

	private static Trap makeTrap() {
		return (Trap) Reflection.newInstance( Random.element( TRAPS ) );
	}

	private static Trap makeHiddenTrap() {
		Trap trap;
		do {
			trap = makeTrap();
		} while (!trap.canBeHidden);
		return trap.hide();
	}

	private int floor( Arena a, int dx, int dy ) {
		switch (a.kind) {
			case REST:
				return dx == 0 && dy == 0 ? Terrain.EMPTY_WELL : Terrain.EMPTY;
			case GAMBLE:
				return dx == 0 && dy == 0 ? Terrain.PEDESTAL : Terrain.EMPTY;
			case START: case BOSS:
				return Terrain.EMPTY;
		}
		if (a.pillars) {
			//문을 잇는 선은 비워 둬서 투기장을 항상 가로지를 수 있음
			return dy != 0 && dx % PILLAR_SPACING == 0 && dy % PILLAR_SPACING == 0 ? Terrain.STATUE_SP : Terrain.EMPTY;
		}
		if (a.rule == Rule.NARROW) {
			return dy == 0 || a.inside( a.cx + dx, a.cy + dy, a.r - NARROW_SHRINK ) ? Terrain.EMPTY : Terrain.WALL;
		}
		return Terrain.EMPTY;
	}

	//배치는 바닥을 다 깐 뒤 얹는다. 거울(좌우, 상하)도 시드로 정해 같은 배치가 네 가지 모습으로 나온다
	private void lay( Arena a ) {
		int mx = Random.Int( 2 ) == 0 ? 1 : -1;
		int my = Random.Int( 2 ) == 0 ? 1 : -1;
		int r = a.r;
		switch (a.layout) {
			case COVER: {
				int d = Random.IntRange( 2, 3 );
				for (int sx = -1; sx <= 1; sx += 2) {
					for (int sy = -1; sy <= 1; sy += 2) {
						put( a, mx, my, d * sx, d * sy, Terrain.STATUE_SP );
						//기둥은 위 칸까지 올라가 그려져서 위아래로 붙이면 겹쳐 보인다. 세로로 늘일 때는 한 칸 띄운다
						if (Random.Int( 2 ) == 0) put( a, mx, my, (d + 1) * sx, d * sy, Terrain.STATUE_SP );
						else put( a, mx, my, d * sx, (d + 2) * sy, Terrain.STATUE_SP );
					}
				}
				if (Random.Int( 2 ) == 0) {
					put( a, mx, my, 0, 1 - r, Terrain.STATUE_SP );
					put( a, mx, my, 0, r - 1, Terrain.STATUE_SP );
				}
				break;
			}
			case CENTRE_WALL: {
				int h = Random.IntRange( 1, 2 );
				for (int dy = -h; dy <= h; dy++) put( a, mx, my, 0, dy, Terrain.WALL );
				corners( a, 3, 3 );
				break;
			}
			case HALVES: {
				for (int dy = -r; dy <= r; dy++) put( a, mx, my, 0, dy, Terrain.WALL );
				int d = Random.IntRange( 2, 3 );
				put( a, mx, my, 0, -d, Terrain.DOOR );
				put( a, mx, my, 0, d, Terrain.DOOR );
				for (int sx = -1; sx <= 1; sx += 2) {
					if (Random.Float() < 0.6f) put( a, mx, my, 3 * sx, 0, Terrain.STATUE_SP );
				}
				break;
			}
			case GRASS_RING: {
				for (int dy = -r; dy <= r; dy++) {
					for (int dx = -r; dx <= r; dx++) {
						int d2 = dx * dx + dy * dy;
						if (d2 >= 6 && d2 <= 13 && Random.Float() < 0.8f) {
							put( a, mx, my, dx, dy, dy == 0 ? Terrain.GRASS : Terrain.HIGH_GRASS );
						}
					}
				}
				put( a, mx, my, 0, 0, Terrain.STATUE_SP );
				break;
			}
			case POOL: {
				for (int dy = -r; dy <= r; dy++) {
					for (int dx = -r; dx <= r; dx++) {
						int d2 = dx * dx + dy * dy;
						if (d2 <= 5) put( a, mx, my, dx, dy, Terrain.WATER );
						else if (d2 >= 30 && Random.Int( 2 ) == 0) put( a, mx, my, dx, dy, Terrain.HIGH_GRASS );
					}
				}
				corners( a, 3, 3 );
				break;
			}
			case ZIGZAG: {
				int x = Random.IntRange( 2, 3 );
				int stop = Random.IntRange( 1, 2 );
				for (int dy = -r; dy <= -stop; dy++) put( a, mx, my, -x, dy, Terrain.WALL );
				for (int dy = stop; dy <= r; dy++) put( a, mx, my, x, dy, Terrain.WALL );
				if (Random.Int( 2 ) == 0) {
					put( a, mx, my, 0, -3, Terrain.STATUE_SP );
					put( a, mx, my, 0, 3, Terrain.STATUE_SP );
				}
				break;
			}
			case THREE_ROOMS: {
				for (int sx = -1; sx <= 1; sx += 2) {
					int x = 3 * sx;
					for (int dy = -r; dy <= r; dy++) put( a, mx, my, x, dy, Terrain.WALL );
					if (Random.Int( 2 ) == 0) {
						int[] spots = { -4, -2, 2, 4 };
						Random.shuffle( spots );
						put( a, mx, my, x, spots[0], Terrain.DOOR );
						put( a, mx, my, x, spots[1], Terrain.DOOR );
					} else {
						put( a, mx, my, x, Random.Int( 2 ) == 0 ? -3 : 3, Terrain.DOOR );
					}
					put( a, mx, my, x, 0, Terrain.EMPTY );
				}
				put( a, mx, my, 0, -2, Terrain.STATUE_SP );
				put( a, mx, my, 0, 2, Terrain.STATUE_SP );
				break;
			}
			case KEEP: {
				for (int dy = -1; dy <= 1; dy++) {
					for (int dx = -1; dx <= 1; dx++) put( a, mx, my, dx, dy, Terrain.WALL );
				}
				corners( a, 4, 3 );
				corners( a, 3, 4 );
				for (int dy = -r; dy <= r; dy++) {
					for (int dx = -r; dx <= r; dx++) {
						if (Math.abs( dx ) + Math.abs( dy ) >= 8 && Random.Float() < 0.4f) put( a, mx, my, dx, dy, Terrain.HIGH_GRASS );
					}
				}
				break;
			}
			//기둥 미로. 배치 이름은 세이브에 저장되어 바꾸지 않는다
			case LOW_MAZE: {
				for (int row : new int[]{ -4, -2, 2, 4 }) {
					int x = Random.Int( 2 ) == 0 ? -r : 1 - r;
					while (x <= r) {
						int length = Random.IntRange( 2, 3 );
						for (int k = 0; k < length; k++) put( a, mx, my, x + k, row, Terrain.STATUE_SP );
						x += length + Random.IntRange( 1, 2 );
					}
				}
				break;
			}
			case TOWERS: {
				int d = Random.IntRange( 2, 3 );
				for (int sx = -1; sx <= 1; sx += 2) {
					for (int sy = -1; sy <= 1; sy += 2) {
						for (int ox = 0; ox <= 1; ox++) {
							for (int oy = 0; oy <= 1; oy++) put( a, mx, my, sx * (d + ox), sy * (d + oy), Terrain.WALL );
						}
					}
				}
				if (Random.Int( 2 ) == 0) {
					for (int dy = -r; dy <= r; dy++) {
						if (Math.abs( dy ) < 5) continue;
						for (int dx = -r; dx <= r; dx++) {
							if (terrainAt( a, dx, dy ) == Terrain.EMPTY) put( a, 1, 1, dx, dy, Terrain.WATER );
						}
					}
				}
				break;
			}
			default:
				break;
		}
	}

	private void corners( Arena a, int dx, int dy ) {
		for (int sx = -1; sx <= 1; sx += 2) {
			for (int sy = -1; sy <= 1; sy += 2) put( a, 1, 1, dx * sx, dy * sy, Terrain.STATUE_SP );
		}
	}

	private void put( Arena a, int mx, int my, int dx, int dy, int terrain ) {
		int x = a.cx + dx * mx, y = a.cy + dy * my;
		if (a.inside( x, y )) map[xy( x, y )] = terrain;
	}

	private int terrainAt( Arena a, int dx, int dy ) {
		int x = a.cx + dx, y = a.cy + dy;
		return a.inside( x, y ) ? map[xy( x, y )] : Terrain.WALL;
	}

	//같은 배치라도 경기장마다 모습이 다르게 풀 덤불 몇 개를 흩뿌린다
	private void scatterGrass( Arena a ) {
		ArrayList<Integer> bare = new ArrayList<>();
		for (int cell : a.floorCells( this )) {
			if (map[cell] == Terrain.EMPTY && cell / width() != a.cy) bare.add( cell );
		}
		int patches = Random.IntRange( 2, 3 );
		for (int p = 0; p < patches && !bare.isEmpty(); p++) {
			int cell = Random.element( bare );
			int grass = Random.Float() < GRASS_PATCH_CHANCE ? Terrain.HIGH_GRASS : Terrain.GRASS;
			int size = Random.IntRange( 3, 5 );
			for (int k = 0; k < size; k++) {
				int next = cell + PathFinder.NEIGHBOURS9[Random.Int( 9 )];
				if (!bare.contains( next )) continue;
				map[next] = grass;
				bare.remove( (Integer) next );
				cell = next;
			}
		}
	}

	private void applyRule( Arena a ) {
		if (a.rule != Rule.GRASS && a.rule != Rule.WATER) return;
		if (a.rule == Rule.WATER) {
			for (int y = a.cy + 1; y <= a.cy + a.r; y++) {
				for (int x = a.cx - a.r; x <= a.cx + a.r; x++) {
					if (a.inside( x, y ) && Level.obstacle( map[xy( x, y )] )) floodBeneath( xy( x, y ), Terrain.EMPTY );
				}
			}
		}
		for (int cell : a.floorCells( this )) {
			int terrain = map[cell];
			if (terrain != Terrain.EMPTY && terrain != Terrain.GRASS && terrain != Terrain.HIGH_GRASS) continue;
			if (a.rule == Rule.GRASS) {
				if (terrain == Terrain.EMPTY && Random.Float() < GRASS_CHANCE) map[cell] = Terrain.HIGH_GRASS;
			} else if (cell / width() > a.cy) {
				map[cell] = Terrain.WATER;
			}
		}
	}

	//입구와 출구 바로 안쪽 두 칸은 무엇을 얹어도 비워 둔다
	private void clearGateRows( Arena a ) {
		if (a.kind == Kind.START || a.kind == Kind.BOSS) return;
		for (int k = 0; k < 2; k++) {
			map[entryCell( a ) + 1 + k] = Terrain.EMPTY;
			map[exitCell( a ) - 1 - k] = Terrain.EMPTY;
		}
	}

	//관중석은 벽이 아니라서 그 자리에 문을 세우면 위아래 벽에 낀 문으로 그려진다.
	//결승 경기장 문은 관중석 고리 바로 바깥 벽에 서고, 그 안쪽 관중석 한 칸이 문과 함께 열리고 닫힌다
	private int entryCell( Arena a ) {
		return a.kind == Kind.BOSS ? mouthCell( a ) - 1 : mouthCell( a );
	}

	private int mouthCell( Arena a ) {
		return xy( a.cx - a.r - 1, a.cy );
	}

	private int closedGate( Arena a ) {
		return a.kind == Kind.BOSS ? Terrain.WALL : a.fence();
	}

	private int exitCell( Arena a ) {
		return xy( a.cx + a.r + 1, a.cy );
	}

	private void carveCorridor( Arena from, Arena to ) {
		for (int x = from.cx + from.r + 2; x <= from.cx + reach( from.stage ); x++) {
			map[xy( x, from.cy )] = Terrain.EMPTY;
		}
		for (int cell : branch( from, to )) map[cell] = Terrain.EMPTY;
	}

	private ArrayList<Integer> branch( Arena from, Arena to ) {
		int gapEnd = to.cx - reach( to.stage );
		ArrayList<Integer> cells = line( from.cx + reach( from.stage ), from.cy, gapEnd, to.cy );
		for (int x = gapEnd + 1; x < entryCell( to ) % width(); x++) cells.add( xy( x, to.cy ) );
		return cells;
	}

	private ArrayList<Integer> line( int x0, int y0, int x1, int y1 ) {
		ArrayList<Integer> cells = new ArrayList<>();
		int dx = Math.abs( x1 - x0 ), dy = Math.abs( y1 - y0 );
		int sx = Integer.signum( x1 - x0 ), sy = Integer.signum( y1 - y0 );
		int x = x0, y = y0;
		int stepsX = 0, stepsY = 0;
		cells.add( xy( x, y ) );
		while (stepsX < dx || stepsY < dy) {
			boolean moveX;
			if (stepsX == dx) moveX = false;
			else if (stepsY == dy) moveX = true;
			else moveX = (stepsX + 0.5f) * dy < (stepsY + 0.5f) * dx;
			if (moveX) {
				stepsX++;
				x += sx;
			} else {
				stepsY++;
				y += sy;
			}
			cells.add( xy( x, y ) );
		}
		return cells;
	}

	private int placeSign( ArrayList<Integer> branch, HashSet<Integer> approaches ) {
		int sign = signSpot( branch, approaches );
		if (sign == -1) sign = signSpot( branch, null );
		if (sign != -1) map[sign] = Terrain.STATUE;
		return sign;
	}

	//approaches가 있으면 갈림목 가까이에서 떨어져 선 자리만 고른다
	private int signSpot( ArrayList<Integer> branch, HashSet<Integer> approaches ) {
		int last = approaches == null ? branch.size() - 1 : Math.min( branch.size() - 1, SIGN_REACH );
		for (int i = 1; i <= last; i++) {
			int cell = branch.get( i );
			boolean across = Math.abs( cell - branch.get( i - 1 ) ) == 1;
			int[] sides = across ? new int[]{ cell - width(), cell + width() } : new int[]{ cell - 1, cell + 1 };
			for (int side : sides) {
				if (map[side] == Terrain.WALL && (approaches == null || standsApart( side, approaches ))) return side;
			}
		}
		return -1;
	}

	//갈림목이나 다른 경기장으로 가는 갈래, 다른 안내판과 맞닿은 안내판은 어느 길을 가리키는지 알 수 없다.
	//경기장 안쪽은 울타리 너머라 길로 보이지 않으니 따지지 않는다
	private boolean standsApart( int spot, HashSet<Integer> approaches ) {
		for (int n : PathFinder.NEIGHBOURS8) {
			int cell = spot + n;
			boolean open = map[cell] == Terrain.STATUE || (Terrain.flags[map[cell]] & Terrain.PASSABLE) != 0;
			if (open && !approaches.contains( cell ) && arenaAt( cell ) == null) return false;
		}
		return true;
	}

	//갈림목을 뺀, 이 경기장으로 오는 모든 갈래의 칸
	private HashSet<Integer> approaches( Arena to ) {
		HashSet<Integer> cells = new HashSet<>();
		for (Arena from : sources( to )) {
			ArrayList<Integer> branch = branch( from, to );
			cells.addAll( branch.subList( 1, branch.size() ) );
		}
		return cells;
	}

	//signs[k]는 sources( to )의 k번째 경기장에서 갈라지는 갈래의 안내판이다(build에서 같은 순서로 세움)
	private ArrayList<Arena> sources( Arena to ) {
		int index = arenas.indexOf( to );
		ArrayList<Arena> from = new ArrayList<>();
		for (Arena a : arenas) {
			for (int n : a.next) if (n == index) from.add( a );
		}
		return from;
	}

	//갈림목에서 본 갈래 방향: up, straight, down. 안내판이 아니면 null
	private String signWay( int sign ) {
		Arena to = signAt( sign );
		if (to == null) return null;
		ArrayList<Arena> from = sources( to );
		for (int k = 0; k < to.signs.length && k < from.size(); k++) {
			if (to.signs[k] != sign) continue;
			int dy = Integer.signum( to.cy - from.get( k ).cy );
			return dy < 0 ? "up" : dy > 0 ? "down" : "straight";
		}
		return null;
	}

	@Override
	public Mob createMob() {
		return null;
	}

	@Override
	protected void createMobs() {
		for (Arena a : arenas) {
			if (a.state == OPEN) mobs.add( newDoorkeeper( a ) );
		}
	}

	@Override
	protected void createItems() {
	}

	@Override
	public Actor addRespawner() {
		settleDoorkeepers();
		Actor referee = new Referee();
		Actor.add( referee );
		return referee;
	}

	public static void foeDown() {
		if (Dungeon.level instanceof ColosseumLevel) Actor.addDelayed( new Judgement(), 0 );
	}

	public static class Judgement extends Actor {

		{
			actPriority = BUFF_PRIO;
		}

		@Override
		protected boolean act() {
			if (Dungeon.level instanceof ColosseumLevel) {
				((ColosseumLevel) Dungeon.level).judge();
			}
			Actor.remove( this );
			return true;
		}
	}

	public static class Referee extends Actor {

		{
			actPriority = BUFF_PRIO;
		}

		@Override
		protected boolean act() {
			if (Dungeon.level instanceof ColosseumLevel) {
				((ColosseumLevel) Dungeon.level).brief();
				((ColosseumLevel) Dungeon.level).judge();
			}
			spend( TICK );
			return true;
		}
	}

	@Override
	public int randomRespawnCell( Char ch ) {
		return -1;
	}

	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ) {
		GLog.w( GLog.ITEM | GLog.DUNGEON, Messages.get( this, "no_way_back" ) );
		return false;
	}

	@Override
	public void occupyCell( Char ch ) {
		super.occupyCell( ch );
		if (ch == Dungeon.hero) heroStepped( ch.pos );
	}

	private Arena arenaAt( int cell ) {
		int x = cell % width(), y = cell / width();
		for (Arena a : arenas) {
			if (a.kind != Kind.START && a.inside( x, y )) return a;
		}
		return null;
	}

	private void heroStepped( int cell ) {
		if (prizes != null) {
			Dungeon.hero.interrupt();
			showPrizes();
			return;
		}

		Arena a = arenaAt( cell );
		if (a == null) return;

		//문지기를 거치지 않고 열린 경기장 안에 들어와 있으면(문지기가 생기기 전의 세이브 등) 문지기와 같은 창을 띄운다
		if (a.state == OPEN) {
			Dungeon.hero.interrupt();
			offerEntry( a );
		} else if (a.state == ACTIVE && !a.combat()) {
			Dungeon.hero.interrupt();
			offerChoice( a );
		}
	}

	private void impSays( String key, Object... args ) {
		Game.runOnRenderThread( () -> GameScene.show( new WndTitledMessage( new ImpSprite(),
				Messages.titleCase( Messages.get( Imp.class, "name" ) ), Messages.get( this, key, args ) ) ) );
	}

	private void brief() {
		if (briefed) return;
		briefed = true;
		impSays( "brief", Messages.get( WornShortsword.class, "name" ), Messages.get( ClothArmor.class, "name" ) );
	}

	private String kindName( Arena a ) {
		return Messages.get( this, "kind_" + a.kind.name().toLowerCase() );
	}

	private String arenaName( Arena a ) {
		return Messages.get( this, "arena_" + a.kind.name().toLowerCase() + (a.pillars ? "_pillars" : "") );
	}

	//빈 줄 없이 쓰고, 목록마다 강조한 제목 줄로 나눈다: 설명과 경기 규칙 / 나오는 적 / 보상 / 관중의 기대.
	//안내판은 글말로 적고, 문지기는 같은 내용을 반말로 말한다(keeper_ 키)
	public String signText( Arena a, String way, boolean spoken ) {
		String voice = spoken ? "keeper_" : "sign_";
		StringBuilder text = new StringBuilder();
		text.append( Messages.get( this, "sign_stage", a.stage, kindName( a ), arenaName( a ) ) ).append( "\n" );
		ArrayList<String> about = new ArrayList<>();
		if (way != null) about.add( Messages.get( this, "sign_way_" + way ) );
		//일반 전투는 제목의 경기장 이름 말고 덧붙일 설명이 없다
		if (a.kind != Kind.NORMAL) about.add( Messages.get( this, voice + "kind_" + a.kind.name().toLowerCase() ) );
		if (a.pillars) about.add( Messages.get( this, voice + "kind_pillars" ) );
		if (a.layout != Layout.NONE) about.add( Messages.get( this, voice + "layout_" + a.layout.name().toLowerCase() ) );
		if (a.rule != Rule.NONE) about.add( Messages.get( this, "sign_rule", Messages.get( this, "rule_" + a.rule.name().toLowerCase() ) ) );
		text.append( String.join( " ", about ) );
		if (a.kind == Kind.REST) {
			text.append( choices( restOptions() ) );
			text.append( "\n" ).append( Messages.get( this, "sign_no_bout" ) );
		} else if (a.kind == Kind.GAMBLE) {
			text.append( choices( Messages.get( this, "sign_gamble_offer", CHANGE_LOW, CHANGE_HIGH ),
					Messages.get( this, "gamble_pass" ) ) );
			text.append( "\n" ).append( Messages.get( this, "sign_no_bout" ) );
		}
		if (a.combat()) {
			String[] foes = new String[a.foes.length];
			for (int i = 0; i < a.foes.length; i++) {
				StringBuilder traits = new StringBuilder();
				for (int t = 0; t < CHAMPIONS.length; t++) {
					if ((a.traits[i] & (1 << t)) == 0) continue;
					if (traits.length() > 0) traits.append( ", " );
					traits.append( Messages.get( CHAMPIONS[t], "name" ) );
				}
				foes[i] = Messages.get( a.foes[i], "name" )
						+ (traits.length() > 0 ? " " + Messages.get( this, "sign_traits", traits.toString() ) : "");
			}
			text.append( "\n" ).append( Messages.get( this, "sign_foes" ) ).append( listed( foes ) );
			if (a.kind == Kind.BOSS) {
				text.append( "\n" ).append( Messages.get( this, "sign_prize_one", Messages.get( this, "prize_treasure" ) ) );
			} else {
				text.append( "\n" ).append( Messages.get( this, "sign_prize" ) ).append( listed( prizeNames( a ) ) );
			}
			text.append( "\n" ).append( challengeText( a, spoken ) );
		}
		return text.toString();
	}

	private static String listed( String... items ) {
		StringBuilder list = new StringBuilder();
		for (String item : items) list.append( "\n- " ).append( item );
		return list.toString();
	}

	private String choices( String... items ) {
		return "\n" + Messages.get( this, "sign_choose" ) + listed( items );
	}

	private String challengeText( Arena a, boolean spoken ) {
		return Messages.get( this, spoken ? "keeper_bets" : "sign_bets" ) + choices( challengeNames( a ) );
	}

	private String[] prizeNames( Arena a ) {
		return new String[]{
				Messages.get( this, "prize_choice_weapon" ),
				Messages.get( this, "prize_choice_armor" ),
				Messages.get( this, "prize_last_" + a.prize.name().toLowerCase() ) };
	}

	private String[] restOptions() {
		return new String[]{
				Messages.get( this, "rest_healing", REST_HEALING ),
				Messages.get( this, "rest_sungrass", REST_SUNGRASS ),
				Messages.get( this, "rest_recharge" ) };
	}

	private String[] challengeNames( Arena a ) {
		String[] names = new String[a.challenges.length];
		for (int i = 0; i < names.length; i++) names[i] = Messages.get( this, "bet_" + a.challenges[i].name().toLowerCase() );
		return names;
	}

	//결승은 안내판 글 대신 임프의 경고 뒤에 관중의 기대만 붙인다
	private void offerBout( Arena a ) {
		boolean boss = a.kind == Kind.BOSS;
		String text = boss
				? Messages.get( this, "boss_warning" ) + "\n" + challengeText( a, true )
				: signText( a, null, true );
		Game.runOnRenderThread( () -> GameScene.show( new WndOptions( boss ? new ImpSprite() : new ArenaDoorkeeperSprite(),
				Messages.titleCase( boss ? Messages.get( Imp.class, "name" ) : kindName( a ) ),
				text + "\n" + Messages.get( this, "bet_prompt" ),
				challengeNames( a )[0],
				challengeNames( a )[1],
				Messages.get( this, "not_yet" ) ) {
			@Override
			protected void onSelect( int index ) {
				if (index < a.challenges.length) {
					walkIn( a );
					startBout( a, a.challenges[index] );
				} else {
					stayOut( a );
				}
			}

			@Override
			public void onBackPressed() {
				super.onBackPressed();
				stayOut( a );
			}
		} ) );
	}

	public void talkToDoorkeeper( ArenaDoorkeeper keeper ) {
		Arena a = keeper.arena >= 0 && keeper.arena < arenas.size() ? arenas.get( keeper.arena ) : null;
		if (a == null || a.state != OPEN) {
			keeper.leave();
			return;
		}
		offerEntry( a );
	}

	private void offerEntry( Arena a ) {
		if (a.combat()) offerBout( a );
		else offerChoice( a );
	}

	private void walkIn( Arena a ) {
		if (arenaAt( Dungeon.hero.pos ) != a) moveHero( xy( a.cx - a.r, a.cy ) );
	}

	//문지기를 거치지 않고 경기장 안에 있을 때만 문지기 앞으로 내보낸다
	private void stayOut( Arena a ) {
		if (arenaAt( Dungeon.hero.pos ) == a) moveHero( doorstep( a ) );
	}

	//경기장 칸을 밟으면 창을 띄우는 이 층의 occupyCell은 거치지 않는다
	private void moveHero( int cell ) {
		Hero hero = Dungeon.hero;
		hero.sprite.move( hero.pos, cell );
		hero.pos = cell;
		super.occupyCell( hero );
		Dungeon.observe();
		GameScene.updateFog();
	}

	private void begin( Arena a ) {
		shutBehind( a );
		a.state = ACTIVE;
		active = arenas.indexOf( a );
	}

	private void admit( Arena a ) {
		walkIn( a );
		begin( a );
	}

	private void shutBehind( Arena entered ) {
		for (Arena a : arenas) {
			if (a.stage == entered.stage) {
				ArenaDoorkeeper keeper = doorkeeper( a );
				if (keeper != null) keeper.leave();
				shutEntry( a );
				if (a != entered && a.state != DONE) a.state = PASSED;
			} else if (a.stage == entered.stage - 1) {
				place( exitCell( a ), a.fence() );
			}
		}
		buildFlagMaps();
		cleanWalls();
	}

	private void place( int cell, int terrain ) {
		set( cell, terrain, this );
		GameScene.updateMap( cell );
	}

	//열린 경기장 입구 칸에는 문 대신 문지기가 서서 길을 막는다. 경기장에 들어서면 입구가 다시 막힌다
	private void openEntry( Arena a ) {
		place( entryCell( a ), Terrain.EMPTY );
		GameScene.add( newDoorkeeper( a ) );
	}

	//갈래 길의 마지막 칸, 문지기 바로 앞
	private int doorstep( Arena a ) {
		ArrayList<Integer> way = branch( sources( a ).get( 0 ), a );
		return way.get( way.size() - 1 );
	}

	private ArenaDoorkeeper newDoorkeeper( Arena a ) {
		ArenaDoorkeeper keeper = new ArenaDoorkeeper();
		keeper.arena = arenas.indexOf( a );
		keeper.pos = entryCell( a );
		return keeper;
	}

	private ArenaDoorkeeper doorkeeper( Arena a ) {
		int index = arenas.indexOf( a );
		for (Mob mob : mobs) {
			if (mob instanceof ArenaDoorkeeper && ((ArenaDoorkeeper) mob).arena == index) return (ArenaDoorkeeper) mob;
		}
		return null;
	}

	//문지기가 생기기 전의 세이브는 열린 경기장 입구가 열린 문이고(결승은 관중석 한 칸도 열림) 문지기가 없다.
	//그때는 경기 제안 창에서 물러서면 영웅이 문 칸에 섰으므로, 문지기를 세우기 전에 영웅을 문지기 앞으로 옮긴다
	private void settleDoorkeepers() {
		boolean changed = false;
		Hero hero = Dungeon.hero;
		for (Arena a : arenas) {
			if (a.state != OPEN) continue;
			int entry = entryCell( a );
			if (hero != null && (hero.pos == entry || hero.pos == mouthCell( a ))) hero.pos = doorstep( a );
			if (map[entry] != Terrain.EMPTY) {
				set( entry, Terrain.EMPTY, this );
				changed = true;
			}
			if (a.kind == Kind.BOSS && map[mouthCell( a )] != a.fence()) {
				set( mouthCell( a ), a.fence(), this );
				changed = true;
			}
			ArenaDoorkeeper keeper = doorkeeper( a );
			if (keeper == null) {
				keeper = newDoorkeeper( a );
				mobs.add( keeper );
				Actor.add( keeper );
			} else {
				keeper.pos = entry;
			}
		}
		if (changed) {
			buildFlagMaps();
			cleanWalls();
		}
	}

	private void shutEntry( Arena a ) {
		place( entryCell( a ), closedGate( a ) );
		if (a.kind == Kind.BOSS) place( mouthCell( a ), a.fence() );
	}

	private void startBout( Arena a, Bet taken ) {
		begin( a );

		challenge = taken;
		challengeFailed = false;
		if (taken == Bet.NO_ARMOR) stripArmor( Dungeon.hero );

		if (a.rule == Rule.DARK) setView( DARK_VIEW );

		ArrayList<Integer> spots = a.floorCells( this );
		final int heroPos = Dungeon.hero.pos;
		final int centre = xy( a.cx, a.cy );
		Collections.sort( spots, ( c1, c2 ) -> Integer.compare( distance( c1, centre ), distance( c2, centre ) ) );

		foeIds = new int[a.foes.length];
		for (int i = 0; i < a.foes.length; i++) {
			Mob foe = (Mob) Reflection.newInstance( a.foes[i] );
			for (int cell : spots) {
				if (passable[cell] && Actor.findChar( cell ) == null && distance( cell, heroPos ) >= 3) {
					foe.pos = cell;
					break;
				}
			}
			foe.state = foe.HUNTING;
			GameScene.add( foe );
			for (int t = 0; t < CHAMPIONS.length; t++) {
				if ((a.traits[i] & (1 << t)) != 0) Buff.affect( foe, (Class<? extends Buff>) CHAMPIONS[t] );
			}
			foe.notice();
			foeIds[i] = foe.id();
		}

		GLog.w( GLog.HERO | GLog.DUNGEON, Messages.get( this, "bout_start" ) );
		Dungeon.hero.checkVisibleMobs();
	}

	private static void stripArmor( Hero hero ) {
		Armor armor = hero.belongings.armor;
		if (armor == null) return;
		float cooldown = hero.cooldown();
		takeOff( hero, armor, true );
		hero.spendConstant( cooldown - hero.cooldown() );
		GLog.n( GLog.ITEM, Messages.get( ColosseumLevel.class, "bet_armor_off" ) );
	}

	private void setView( int distance ) {
		viewDistance = distance;
		Dungeon.hero.viewDistance = distance;
		Dungeon.observe();
		GameScene.updateFog();
	}

	private void judge() {
		if (active < 0) return;
		Arena a = arenas.get( active );
		if (!a.combat()) return;
		for (int id : foeIds) {
			Actor foe = Actor.findById( id );
			if (hostile( foe ) && arenaAt( ((Char) foe).pos ) != a) bringBack( (Char) foe, a );
		}
		if (!foesLeft( a )) winBout( a );
	}

	private static boolean hostile( Actor actor ) {
		return actor instanceof Char && ((Char) actor).isAlive() && ((Char) actor).isFoe();
	}

	//처음 들인 적만이 아니라 분열체, 다시 일어서려는 갑옷 조각처럼 경기 중에 생긴 적까지 다 쓰러져야 끝난다.
	//타락시켜 영웅 편이 된 적과 중립(양), 토템 벽은 세지 않는다
	private boolean foesLeft( Arena a ) {
		for (int id : foeIds) {
			if (hostile( Actor.findById( id ) )) return true;
		}
		for (Mob mob : mobs) {
			if (hostile( mob ) && arenaAt( mob.pos ) == a) return true;
		}
		Blob pieces = blobs.get( EmptyArmor.Pieces.class );
		if (pieces != null && pieces.volume > 0) {
			//함정 위의 조각도 남은 적이다
			for (int cell = 0; cell < length(); cell++) {
				if (pieces.cur[cell] > 0 && arenaAt( cell ) == a) return true;
			}
		}
		return false;
	}

	//경기장 밖에 남은 적은 영웅이 닿을 수 없어 경기가 끝나지 않는다. 어떤 수로 나갔든 다시 들여놓는다
	private void bringBack( Char foe, Arena a ) {
		if (foe.staysPut()) return;
		int centre = xy( a.cx, a.cy );
		int best = -1;
		for (int cell : a.floorCells( this )) {
			if (!passable[cell] || Actor.findChar( cell ) != null || traps.get( cell ) != null) continue;
			if (Char.hasProp( foe, Char.Property.LARGE ) && !openSpace[cell]) continue;
			if (best == -1 || distance( cell, centre ) < distance( best, centre )) best = cell;
		}
		if (best == -1) return;
		ScrollOfTeleportation.appear( foe, best );
		occupyCell( foe );
	}

	private void winBout( Arena a ) {
		boolean challengeMet = challenge != null && !challengeFailed;
		challenge = null;
		foeIds = new int[0];

		if (a.rule == Rule.DARK) setView( defaultViewDistance() );
		giveStageSupplies( a );
		finish( a );

		if (a.kind == Kind.BOSS) {
			GLog.p( GLog.HERO | GLog.DUNGEON, Messages.get( this, "boss_won" ) );
			if (challengeMet) GLog.p( GLog.HERO | GLog.DUNGEON, Messages.get( this, "bet_won" ) );
			else GLog.n( GLog.HERO | GLog.DUNGEON, Messages.get( this, "bet_lost" ) );
			layTreasure( a, challengeMet ? 1 : 0 );
			return;
		}

		int level = prizeLevel( a.stage, a.kind == Kind.ELITE, challengeMet );
		Random.pushGenerator( a.seed );
		prizes = makePrizes( a.prize, a.stage, level );
		ArrayList<Item> supplies = makeSupplies( a.stage );
		Random.popGenerator();

		GLog.p( GLog.HERO | GLog.DUNGEON, Messages.get( this, "bout_won" ) );
		if (challengeMet) GLog.p( GLog.HERO | GLog.DUNGEON, Messages.get( this, "bet_won" ) );
		else GLog.n( GLog.HERO | GLog.DUNGEON, Messages.get( this, "bet_lost" ) );
		for (Item supply : supplies) give( supply );

		showPrizes();
	}

	private void layTreasure( Arena a, int bonus ) {
		ArrayList<Item> treasure = treasure( bonus );

		for (int i = 0; i < treasure.size(); i++) {
			int cell = xy( a.cx + TREASURE_SPOTS[i][0], a.cy + TREASURE_SPOTS[i][1] );
			drop( treasure.get( i ), cell ).sprite.drop();
			CellEmitter.get( cell ).burst( Speck.factory( Speck.LIGHT ), 6 );
		}
		Sample.INSTANCE.play( Assets.Sounds.TELEPORT );

		give( new ScrollOfMagicMapping() );

		impSays( "treasure_won" );
	}

	//유물은 부를 때의 유물 덱에서 하나를 뽑아 덱에서 없앤다
	public ArrayList<Item> treasure( int bonus ) {
		Random.pushGenerator( arenas.get( arenas.size() - 1 ).seed );
		ArrayList<Item> treasure = makeTreasure( bonus );
		Random.popGenerator();
		return treasure;
	}

	static ArrayList<Item> makeTreasure( int bonus ) {
		ArrayList<Item> treasure = new ArrayList<>();

		Item first = Generator.randomArtifact();
		if (first != null) {
			first.cursed = false;
			first.identify( false );
			((Artifact) first).transferUpgrade( TREASURE_ARTIFACT_LEVEL );
			treasure.add( first );
		} else {
			first = Generator.randomUsingDefaults( Generator.Category.RING );
			treasure.add( readied( first, Random.IntRange( 2, 4 ) + bonus ) );
		}

		Item ring;
		do {
			ring = Generator.randomUsingDefaults( Generator.Category.RING );
		} while (ring.getClass() == first.getClass());
		treasure.add( readied( ring, Random.IntRange( 2, 4 ) + bonus ) );

		boolean meleeBetter = Random.Int( 2 ) == 0;
		Weapon melee = ((Weapon) Generator.randomUsingDefaults( Generator.wepTiers[meleeBetter ? 4 : 3] )).enchant();
		Weapon thrown = ((Weapon) Generator.randomUsingDefaults( Generator.misTiers[meleeBetter ? 3 : 4] )).enchant();
		treasure.add( readied( melee, (meleeBetter ? Random.IntRange( 2, 4 ) : Random.IntRange( 3, 5 )) + bonus ) );
		treasure.add( readied( thrown, (meleeBetter ? Random.IntRange( 3, 5 ) : Random.IntRange( 2, 4 )) + bonus ) );

		treasure.add( readied( new PlateArmor().inscribe(), Random.IntRange( 2, 4 ) + bonus ) );

		treasure.add( readied( Generator.randomUsingDefaults( Generator.Category.WAND ), Random.IntRange( 2, 4 ) + bonus ) );

		return treasure;
	}

	private static Item readied( Item item, int level ) {
		item.cursed = false;
		item.level( level );
		item.identify( false );
		if (item instanceof Wand) ((Wand) item).curCharges = ((Wand) item).maxCharges;
		return item;
	}

	private static boolean sameKindOffered( ArrayList<Item> offered, Item prize ) {
		for (Item p : offered) {
			if (p.getClass() == prize.getClass()) return true;
		}
		return false;
	}

	private void finish( Arena a ) {
		a.state = DONE;
		active = -1;
		stagesCleared = Math.max( stagesCleared, a.stage );
		if (a.next.length > 0) {
			place( exitCell( a ), Terrain.DOOR );
			for (int n : a.next) {
				Arena next = arenas.get( n );
				next.state = OPEN;
				openEntry( next );
			}
			buildFlagMaps();
			cleanWalls();
		}
		if (a.stage == STAGES) GLog.p( GLog.HERO | GLog.DUNGEON, Messages.get( this, "all_done" ) );
	}

	private static void giveStageSupplies( Arena a ) {
		if (a.stage >= STAGES) return;
		if (a.stage % HEALING_EVERY == 0) give( new PotionOfHealing() );
		if (a.stage == REMOVE_CURSE_STAGE) give( new ScrollOfRemoveCurse() );
	}

	private void showPrizes() {
		final ArrayList<Item> offer = prizes;
		Game.runOnRenderThread( () -> GameScene.show( new WndColosseumPrize( offer ) ) );
	}

	public void prizeTaken( Item prize ) {
		prizes = null;
		give( prize );
	}

	private static void give( Item item ) {
		if (item.collectOrDrop()) {
			GameScene.pickUp( item, Dungeon.hero.pos );
			Sample.INSTANCE.play( Assets.Sounds.ITEM );
			Item.gained( Messages.capitalize( Messages.get( Dungeon.hero, "you_now_have", item.name() ) ) , false );
		} else {
			Dungeon.level.drop( item, Dungeon.hero.pos ).sprite.drop();
		}
	}

	static Item makeSwap( Item offered, int level ) {
		Item swap;
		if (offered instanceof Armor) {
			Armor armor = (Armor) Reflection.newInstance( Generator.Category.ARMOR.classes[((Armor) offered).tier - 1] );
			armor.inscribe( ((Armor) offered).glyph );
			swap = armor;
		} else if (offered instanceof Wand) {
			swap = Generator.randomUsingDefaults( Generator.Category.WAND );
		} else if (offered instanceof Ring) {
			swap = Generator.randomUsingDefaults( Generator.Category.RING );
		} else {
			Weapon weapon = (Weapon) Generator.randomUsingDefaults( Generator.wepTiers[((MeleeWeapon) offered).tier - 1] );
			weapon.enchant( ((Weapon) offered).enchantment );
			swap = weapon;
		}
		readied( swap, level );
		swap.cursed = offered.cursed;
		return swap;
	}

	static int prizeLevel( int stage, boolean elite, boolean challengeMet ) {
		return PRIZE_LEVEL[stage] + (elite ? 1 : 0) + (challengeMet ? 1 : 0);
	}

	static ArrayList<Item> makePrizes( Prize last, int stage, int level ) {
		Integer[] states = { PLAIN, ENCHANTED, CURSED };
		Random.shuffle( states );

		ArrayList<Item> prizes = new ArrayList<>();
		prizes.add( makeWeaponChoice( states[0], stage, level ) );
		prizes.add( makeArmorChoice( states[1], stage, level ) );
		switch (last) {
			case WEAPON:
				Item weapon;
				int tries = 0;
				do {
					weapon = makeWeaponChoice( states[2], stage, level );
					tries++;
				} while (tries < 10 && sameKindOffered( prizes, weapon ));
				prizes.add( weapon );
				break;
			case ARMOR:
				prizes.add( makeArmorChoice( states[2], stage, level ) );
				break;
			case WAND:
				prizes.add( readied( Generator.randomUsingDefaults( Generator.Category.WAND ), level ) );
				break;
			case RING: default:
				prizes.add( readied( Generator.randomUsingDefaults( Generator.Category.RING ), level ) );
				break;
		}
		return prizes;
	}

	static Weapon makeWeaponChoice( int state, int stage, int level ) {
		Weapon weapon = (Weapon) Generator.randomUsingDefaults( Generator.wepTiers[PRIZE_TIER[stage] - 1] );
		weapon.enchant( null );
		weapon.cursed = false;
		if (state == ENCHANTED) {
			weapon.enchant();
			level = Math.max( 0, level - 1 );
		} else if (state == CURSED) {
			weapon.enchant( Weapon.Enchantment.randomCurse() );
			weapon.cursed = true;
			level++;
		}
		weapon.level( level );
		weapon.identify( false );
		return weapon;
	}

	static Armor makeArmorChoice( int state, int stage, int level ) {
		Armor armor = (Armor) Reflection.newInstance( Generator.Category.ARMOR.classes[PRIZE_TIER[stage] - 1] );
		armor.cursed = false;
		if (state == ENCHANTED) {
			armor.inscribe();
			level = Math.max( 0, level - 1 );
		} else if (state == CURSED) {
			armor.inscribe( Armor.Glyph.randomCurse() );
			armor.cursed = true;
			level++;
		}
		armor.level( level );
		armor.identify( false );
		return armor;
	}

	private static ArrayList<Item> makeSupplies( int stage ) {
		ArrayList<Item> supplies = new ArrayList<>();
		supplies.add( new SmallRation() );
		supplies.add( makeThrown( stage ) );
		supplies.add( Random.Int( 2 ) == 0
				? (Item) Reflection.newInstance( Random.element( usual( Generator.Category.POTION, NO_POTIONS ) ) )
				: (Item) Reflection.newInstance( Random.element( usual( Generator.Category.SEED, NO_SEEDS ) ) ) );
		supplies.add( (Item) Reflection.newInstance( scrollOrStone() ) );
		return supplies;
	}

	static Class<?> scrollOrStone() {
		return Random.element( Random.Int( 2 ) == 0 ? SUPPLY_SCROLLS : SUPPLY_STONES );
	}

	static MissileWeapon makeThrown( int stage ) {
		MissileWeapon thrown = (MissileWeapon) Generator.randomUsingDefaults(
				Generator.misTiers[Math.min( PRIZE_TIER[stage], Generator.misTiers.length ) - 1] );
		if (thrown.hasCurseEnchant()) thrown.enchant( null );
		thrown.cursed = false;
		thrown.identify( false );
		return thrown;
	}

	static ArrayList<Class<?>> usual( Generator.Category category, Class<?>[] leftOut ) {
		ArrayList<Class<?>> usual = new ArrayList<>();
		for (int i = 0; i < category.classes.length; i++) {
			if (category.defaultProbs[i] > 0 && !Arrays.asList( leftOut ).contains( category.classes[i] )) {
				usual.add( category.classes[i] );
			}
		}
		return usual;
	}

	//문지기 앞에서는 고르기 전에 문이 닫히지 않아 "아직"으로 물러설 수 있다. 문지기가 생기기 전의 세이브는
	//경기장에 들어서 문이 닫힌 채 고르기 전에 저장됐을 수 있고, 그때는 반드시 하나를 골라야 한다
	private void offerChoice( Arena a ) {
		boolean inside = a.state == ACTIVE;
		String notYet = Messages.get( this, "not_yet" );
		if (a.kind == Kind.REST) {
			String[] options = inside ? restOptions() : appended( restOptions(), notYet );
			showChoice( inside, Messages.get( this, "kind_rest" ), Messages.get( this, "rest_prompt" ), options, index -> {
				if (index >= restOptions().length) {
					stayOut( a );
					return;
				}
				if (!inside) admit( a );
				rest( a, index );
			} );
		} else {
			String[] choices = { Messages.get( this, "gamble_offer" ), Messages.get( this, "gamble_pass" ) };
			String[] options = inside ? choices : appended( choices, notYet );
			showChoice( inside, Messages.get( this, "kind_gamble" ), Messages.get( this, "gamble_prompt", CHANGE_LOW, CHANGE_HIGH ), options, index -> {
				if (index == 0) {
					offerChange( a );
				} else if (index == 1) {
					if (!inside) admit( a );
					finish( a );
				} else {
					stayOut( a );
				}
			} );
		}
	}

	private static String[] appended( String[] options, String last ) {
		String[] all = Arrays.copyOf( options, options.length + 1 );
		all[options.length] = last;
		return all;
	}

	private static void showChoice( boolean mustAnswer, String title, String message, String[] options, IntConsumer pick ) {
		Game.runOnRenderThread( () -> GameScene.show( mustAnswer
				? new ChoiceWindow( title, message, options ) {
					@Override
					protected void onSelect( int index ) {
						pick.accept( index );
					}
				}
				: new WndOptions( new ArenaDoorkeeperSprite(), Messages.titleCase( title ), message, options ) {
					@Override
					protected void onSelect( int index ) {
						pick.accept( index );
					}
				} ) );
	}

	//반드시 답해야 하는 창. 닫으면 아무것도 고르지 않은 채 투기장이 닫혀 버림
	private static class ChoiceWindow extends WndOptions {

		public ChoiceWindow( String title, String message, String... options ) {
			super( new ArenaDoorkeeperSprite(), Messages.titleCase( title ), message, options );
		}

		@Override
		public void onBackPressed() {
		}

		@Override
		protected boolean hasCloseButton() {
			return false;
		}
	}

	private void rest( Arena a, int choice ) {
		switch (choice) {
			case 0:
				for (int i = 0; i < REST_HEALING; i++) give( new PotionOfHealing() );
				break;
			case 1:
				for (int i = 0; i < REST_SUNGRASS; i++) give( new Sungrass.Seed().identify() );
				break;
			case 2: default:
				recharge( Dungeon.hero );
				GLog.p( GLog.HERO | GLog.DUNGEON, Messages.get( this, "rest_recharged" ) );
				break;
		}
		finish( a );
	}

	private static void recharge( Hero hero ) {
		for (Item item : hero.belongings) {
			if (item instanceof Wand) ((Wand) item).curCharges = ((Wand) item).maxCharges;
			else if (item instanceof Artifact) ((Artifact) item).fillCharge();
		}
		Item.updateQuickslot();
		Hunger hunger = hero.buff( Hunger.class );
		if (hunger != null) hunger.satisfy( Hunger.STARVING );
	}

	private void offerChange( Arena a ) {
		GameScene.selectItem( new WndBag.ItemSelector() {
			@Override
			public String textPrompt() {
				return Messages.get( ColosseumLevel.class, "gamble_item_prompt" );
			}

			@Override
			public boolean itemSelectable( Item item ) {
				return item instanceof MeleeWeapon || item instanceof Armor || item instanceof Wand || item instanceof Ring;
			}

			@Override
			public void onSelect( Item item ) {
				if (item == null) {
					if (a.state == ACTIVE) offerChoice( a );
					return;
				}
				if (a.state == OPEN) admit( a );
				Hero hero = Dungeon.hero;
				if (item instanceof EquipableItem && ((EquipableItem) item).isEquipped( hero )) {
					takeOff( hero, (EquipableItem) item );
				} else {
					item.detach( hero.belongings.backpack );
				}

				Random.pushGenerator( a.seed );
				int level = item.level() + Random.IntRange( CHANGE_LOW, CHANGE_HIGH );
				Item swapped;
				int tries = 0;
				do {
					swapped = makeSwap( item, level );
					tries++;
				} while (tries < 10 && swapped.getClass() == item.getClass());
				Random.popGenerator();

				GLog.p( GLog.ITEM | GLog.DUNGEON, Messages.get( ColosseumLevel.class, "gamble_done", item.name(), swapped.name() ) );
				int altar = xy( a.cx, a.cy );
				drop( swapped, altar ).sprite.drop();
				CellEmitter.get( altar ).burst( Speck.factory( Speck.LIGHT ), 6 );
				Sample.INSTANCE.play( Assets.Sounds.TELEPORT );
				finish( a );
			}
		} );
	}

	public static void takeOff( Hero hero, EquipableItem item ) {
		takeOff( hero, item, false );
	}

	private static void takeOff( Hero hero, EquipableItem item, boolean collect ) {
		boolean cursed = item.cursed;
		item.cursed = false;
		item.doUnequip( hero, collect, false );
		item.cursed = cursed;
	}

	public static void challengeFailed( Bet rule ) {
		ColosseumLevel level = bout();
		if (level != null && level.challenge == rule && !level.challengeFailed) {
			level.challengeFailed = true;
			GLog.n( GLog.HERO | GLog.DUNGEON, Messages.get( ColosseumLevel.class, "bet_broken" ) );
		}
	}

	private static ColosseumLevel bout() {
		if (Dungeon.level instanceof ColosseumLevel && ((ColosseumLevel) Dungeon.level).fighting()) {
			return (ColosseumLevel) Dungeon.level;
		}
		return null;
	}

	public boolean fighting() {
		return active >= 0 && arenas.get( active ).combat();
	}

	public int stagesCleared() {
		return stagesCleared;
	}

	public int score() {
		return stagesCleared * SCORE_PER_STAGE;
	}

	public void openBossArena() {
		for (Arena a : arenas) {
			if (a.kind == Kind.START) continue;
			ArenaDoorkeeper keeper = doorkeeper( a );
			if (keeper != null) keeper.leave();
			if (a.kind == Kind.BOSS) {
				a.state = OPEN;
				openEntry( a );
			} else {
				a.state = PASSED;
				shutEntry( a );
			}
		}
		stagesCleared = STAGES - 1;
		active = -1;
		buildFlagMaps();
		cleanWalls();
	}

	public int bossDoorstep() {
		for (Arena a : arenas) {
			if (a.kind == Kind.BOSS) return doorstep( a );
		}
		return entrance();
	}

	public void rememberWayOut( int cell, Item keepsake ) {
		wayOut = cell;
		keepsakeLeft = keepsake;
	}

	//모르면 -1이고, 그러면 원래 층의 입구로 간다
	public int wayOut() {
		return wayOut;
	}

	public Item keepsakeLeft() {
		return keepsakeLeft;
	}

	public static void prepareHero( Hero hero ) {
		//live()보다 늦게 거두면 암석 장갑이 지워지지 않고 안까지 따라 들어간다
		WandOfLivingEarth.EarthGuardian.recallAll( Dungeon.level );
		//live()가 지우기 전의 버프와 체력을 맡아야 나올 때 되돌릴 수 있다
		EscapeCrystal.entrustBelongings( hero );
		hero.live();
		Buff.affect( hero, Contender.class );

		hero.belongings.getItem( EscapeCrystal.class ).storeReturn( Dungeon.depth, hero.pos );

		if (hero.belongings.weapon == null) {
			WornShortsword weapon = new WornShortsword();
			weapon.identify( false );
			hero.belongings.weapon = weapon;
		}
		ClothArmor armor = new ClothArmor();
		armor.identify( false );
		hero.belongings.armor = armor;

		hero.updateHT( false );
		hero.HP = hero.HT;
	}

	public static void enter( Hero hero ) {
		prepareHero( hero );
		travelIn();
	}

	public static void travelIn() {
		//한 번만 들어가지만 디버그 도구로 다시 돌아와 또 돌 수 있음
		Dungeon.generatedLevels.remove( (Integer) (Dungeon.depth + 1000 * BRANCH) );

		Level.beforeTransition();
		InterlevelScene.curTransition = new LevelTransition( Dungeon.level, Dungeon.hero.pos,
				LevelTransition.Type.BRANCH_EXIT, Dungeon.depth, BRANCH, LevelTransition.Type.BRANCH_ENTRANCE );
		InterlevelScene.mode = InterlevelScene.Mode.DESCEND;
		Game.switchScene( InterlevelScene.class );
	}

	public static class Contender extends Buff {

		@Override
		public int icon() {
			return BuffIndicator.CONTENDER;
		}
	}

	@Override
	public boolean readsOnTap( int cell ) {
		return signAt( cell ) != null;
	}

	@Override
	public String cellName( int cell ) {
		String way = signWay( cell );
		if (way != null) return Messages.get( this, "sign_name_" + way );
		return super.cellName( cell );
	}

	@Override
	public String cellDesc( int cell ) {
		Arena a = signAt( cell );
		if (a == null) return super.cellDesc( cell );
		return signText( a, signWay( cell ), false );
	}

	@Override
	public boolean[] teleportArea( int from ) {
		Arena here = arenaAt( from );
		boolean[] area = new boolean[length()];
		if (here == null) Arrays.fill( area, true );
		for (Arena a : arenas) {
			if (a.kind == Kind.START || (here != null && a != here)) continue;
			for (int y = a.cy - a.r; y <= a.cy + a.r; y++) {
				for (int x = a.cx - a.r; x <= a.cx + a.r; x++) {
					if (a.inside( x, y )) area[xy( x, y )] = here != null;
				}
			}
		}
		return area;
	}

	private Arena signAt( int cell ) {
		for (Arena a : arenas) {
			for (int sign : a.signs) {
				if (sign == cell) return a;
			}
		}
		return null;
	}

	private static final String ARENAS = "arenas";
	private static final String STAGES_CLEARED = "stages_cleared";
	private static final String ACTIVE_ARENA = "active";
	private static final String FOE_IDS = "foe_ids";
	private static final String CHALLENGE = "bet";
	private static final String CHALLENGE_FAILED = "bet_broken";
	private static final String PRIZES = "prizes";
	private static final String WAY_OUT = "way_out";
	private static final String KEEPSAKE_LEFT = "keepsake_left";
	private static final String BRIEFED = "briefed";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( BRIEFED, briefed );
		bundle.put( ARENAS, arenas );
		bundle.put( STAGES_CLEARED, stagesCleared );
		bundle.put( ACTIVE_ARENA, active );
		bundle.put( FOE_IDS, foeIds );
		if (challenge != null) bundle.put( CHALLENGE, challenge );
		bundle.put( CHALLENGE_FAILED, challengeFailed );
		if (prizes != null) bundle.put( PRIZES, prizes );
		if (wayOut != -1) bundle.put( WAY_OUT, wayOut );
		if (keepsakeLeft != null) bundle.put( KEEPSAKE_LEFT, keepsakeLeft );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		briefed = bundle.getBoolean( BRIEFED );
		arenas = new ArrayList<>();
		for (Bundlable b : bundle.getCollection( ARENAS )) arenas.add( (Arena) b );
		stagesCleared = bundle.getInt( STAGES_CLEARED );
		active = bundle.getInt( ACTIVE_ARENA );
		foeIds = bundle.getIntArray( FOE_IDS );
		challenge = bundle.contains( CHALLENGE ) ? bundle.getEnum( CHALLENGE, Bet.class ) : null;
		challengeFailed = bundle.getBoolean( CHALLENGE_FAILED );
		if (bundle.contains( PRIZES )) {
			prizes = new ArrayList<>();
			for (Bundlable b : bundle.getCollection( PRIZES )) prizes.add( (Item) b );
		}
		wayOut = bundle.contains( WAY_OUT ) ? bundle.getInt( WAY_OUT ) : -1;
		keepsakeLeft = (Item) bundle.get( KEEPSAKE_LEFT );
		if (fighting() && arenas.get( active ).rule == Rule.DARK) viewDistance = DARK_VIEW;
		pillarsForLowWalls();
	}

	//배치에 낮은 담(지역 장식 대체 칸)을 쓰던 판의 세이브는 그 자리를 같은 성질의 기둥으로 바꾼다
	private void pillarsForLowWalls() {
		for (int i = 0; i < length(); i++) {
			if (map[i] == Terrain.REGION_DECO_ALT) map[i] = Terrain.STATUE_SP;
		}
	}

	public static class Arena implements Bundlable {

		public Kind kind;
		public int stage;
		public int cx, cy, r;

		public Rule rule = Rule.NONE;
		public boolean pillars = false;
		public Layout layout = Layout.NONE;
		public Prize prize = Prize.WEAPON;
		public Bet[] challenges = new Bet[0];
		public Class[] foes = new Class[0];
		public int[] traits = new int[0];
		public long seed;

		public int[] next = new int[0];
		public int state = SHUT;
		public int[] signs = new int[0];

		public Arena() {
		}

		public Arena( Kind kind, int stage, int cx, int cy ) {
			this.kind = kind;
			this.stage = stage;
			this.cx = cx;
			this.cy = cy;
			this.r = radius( kind );
		}

		private static int radius( Kind kind ) {
			switch (kind) {
				case START: return 3;
				case REST: return 2;
				case NORMAL: return NORMAL_RADIUS;
				case ELITE: return ELITE_RADIUS;
				case BOSS: return BOSS_RADIUS;
				default: return 4;
			}
		}

		//반지름을 저장하기 전의 세이브는 일반과 정예 경기장이 지금보다 작았다
		private static int savedRadius( Kind kind ) {
			switch (kind) {
				case NORMAL: return 4;
				case ELITE: return 5;
				default: return radius( kind );
			}
		}

		public boolean combat() {
			return kind == Kind.NORMAL || kind == Kind.ELITE || kind == Kind.BOSS;
		}

		public boolean cramped() {
			return pillars || rule == Rule.NARROW || layout.tight;
		}

		public void addSign( int cell ) {
			signs = Arrays.copyOf( signs, signs.length + 1 );
			signs[signs.length - 1] = cell;
		}

		public boolean inside( int x, int y ) {
			return inside( x, y, r );
		}

		public boolean inside( int x, int y, int size ) {
			int dx = Math.abs( x - cx ), dy = Math.abs( y - cy );
			switch (kind) {
				case ELITE:
					return dx <= size && dy <= size && dx + dy <= size + size / 2 + 1;
				case START: case REST:
					return dx <= size && dy <= size;
				case GAMBLE:
					return dx + dy <= size;
				default:
					return dx * dx + dy * dy <= size * size + size;
			}
		}

		public boolean bordersInside( int x, int y ) {
			for (int ox = -1; ox <= 1; ox++) {
				for (int oy = -1; oy <= 1; oy++) {
					if (inside( x + ox, y + oy )) return true;
				}
			}
			return false;
		}

		public int fence() {
			switch (kind) {
				case ELITE: return Terrain.WALL_DECO;
				case BOSS: return Terrain.REGION_DECO;
				default: return Terrain.WALL;
			}
		}

		public ArrayList<Integer> floorCells( Level level ) {
			ArrayList<Integer> cells = new ArrayList<>();
			for (int y = cy - r; y <= cy + r; y++) {
				for (int x = cx - r; x <= cx + r; x++) {
					int cell = x + y * level.width();
					if (inside( x, y ) && level.map[cell] != Terrain.WALL && (Terrain.flags[level.map[cell]] & Terrain.PASSABLE) != 0) {
						cells.add( cell );
					}
				}
			}
			return cells;
		}

		private static final String KIND = "kind";
		private static final String STAGE = "stage";
		private static final String CX = "cx";
		private static final String CY = "cy";
		private static final String RULE = "rule";
		private static final String PILLARS = "pillars";
		private static final String LAYOUT = "layout";
		private static final String RADIUS = "radius";
		private static final String PRIZE = "prize";
		private static final String CHALLENGES = "bets";
		private static final String FOES = "foes";
		private static final String TRAITS = "traits";
		private static final String SEED = "seed";
		private static final String NEXT = "next";
		private static final String STATE = "state";
		private static final String SIGNS = "signs";

		@Override
		public void storeInBundle( Bundle bundle ) {
			bundle.put( KIND, kind );
			bundle.put( STAGE, stage );
			bundle.put( CX, cx );
			bundle.put( CY, cy );
			bundle.put( RULE, rule );
			bundle.put( PILLARS, pillars );
			bundle.put( LAYOUT, layout );
			bundle.put( RADIUS, r );
			bundle.put( PRIZE, prize );
			int[] challengeIds = new int[challenges.length];
			for (int i = 0; i < challenges.length; i++) challengeIds[i] = challenges[i].ordinal();
			bundle.put( CHALLENGES, challengeIds );
			bundle.put( FOES, foes );
			bundle.put( TRAITS, traits );
			bundle.put( SEED, seed );
			bundle.put( NEXT, next );
			bundle.put( STATE, state );
			bundle.put( SIGNS, signs );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			kind = bundle.getEnum( KIND, Kind.class );
			stage = bundle.getInt( STAGE );
			cx = bundle.getInt( CX );
			cy = bundle.getInt( CY );
			r = bundle.contains( RADIUS ) ? bundle.getInt( RADIUS ) : savedRadius( kind );
			rule = bundle.getEnum( RULE, Rule.class );
			pillars = bundle.getBoolean( PILLARS );
			layout = bundle.contains( LAYOUT ) ? bundle.getEnum( LAYOUT, Layout.class ) : Layout.NONE;
			prize = bundle.getEnum( PRIZE, Prize.class );
			int[] challengeIds = bundle.getIntArray( CHALLENGES );
			challenges = new Bet[challengeIds.length];
			for (int i = 0; i < challengeIds.length; i++) challenges[i] = Bet.values()[challengeIds[i]];
			foes = bundle.getClassArray( FOES );
			traits = bundle.getIntArray( TRAITS );
			seed = bundle.getLong( SEED );
			next = bundle.getIntArray( NEXT );
			state = bundle.getInt( STATE );
			signs = bundle.getIntArray( SIGNS );
		}
	}

	@Override
	protected boolean breaksObstacles() {
		return true;
	}

	//밑 바닥을 기록하기 전의 세이브에 있는 기둥도 경기장 모래 위에 서 있다
	@Override
	public int defaultFloor( int terrain ) {
		return terrain == Terrain.STATUE_SP ? Terrain.EMPTY : super.defaultFloor( terrain );
	}

	@Override
	protected boolean breakableTerrain( int terrain ) {
		return terrain == Terrain.STATUE_SP || terrain == Terrain.DOOR || terrain == Terrain.OPEN_DOOR;
	}
}
