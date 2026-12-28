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
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.TestMode;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.actors.blobs.Evaporation;
import dev.catailog.vanisheddungeon.actors.blobs.Fire;
import dev.catailog.vanisheddungeon.actors.blobs.SacrificialFire;
import dev.catailog.vanisheddungeon.actors.blobs.ScatteredTurns;
import dev.catailog.vanisheddungeon.actors.blobs.SmokeScreen;
import dev.catailog.vanisheddungeon.actors.blobs.WellWater;
import dev.catailog.vanisheddungeon.actors.buffs.Awareness;
import dev.catailog.vanisheddungeon.actors.buffs.Blindness;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Burning;
import dev.catailog.vanisheddungeon.actors.buffs.ChampionEnemy;
import dev.catailog.vanisheddungeon.actors.buffs.LockedFloor;
import dev.catailog.vanisheddungeon.actors.buffs.MagicalSight;
import dev.catailog.vanisheddungeon.actors.buffs.MindVision;
import dev.catailog.vanisheddungeon.actors.buffs.Ooze;
import dev.catailog.vanisheddungeon.actors.buffs.PinCushion;
import dev.catailog.vanisheddungeon.actors.buffs.Shadows;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.RogueTalents;
import dev.catailog.vanisheddungeon.actors.hero.HexbladeTalents;
import dev.catailog.vanisheddungeon.effects.RuneGlow;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.effects.Splash;
import dev.catailog.vanisheddungeon.effects.TargetedCell;
import dev.catailog.vanisheddungeon.effects.particles.FlameParticle;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.actors.hero.TalentAnnounce;
import dev.catailog.vanisheddungeon.actors.mobs.ArmorCaptain;
import dev.catailog.vanisheddungeon.actors.mobs.EmptyArmor;
import dev.catailog.vanisheddungeon.actors.mobs.GnollGeomancer;
import dev.catailog.vanisheddungeon.actors.mobs.Mimic;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.MobSpawner;
import dev.catailog.vanisheddungeon.actors.mobs.YogFist;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.NPC;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Sheep;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.EffectLook;
import dev.catailog.vanisheddungeon.effects.particles.FlowParticle;
import dev.catailog.vanisheddungeon.effects.particles.PitfallParticle;
import dev.catailog.vanisheddungeon.effects.particles.SacrificialParticle;
import dev.catailog.vanisheddungeon.effects.particles.WindParticle;
import dev.catailog.vanisheddungeon.extras.Extras;
import dev.catailog.vanisheddungeon.items.FallenHeap;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.Stylus;
import dev.catailog.vanisheddungeon.items.artifacts.RewindConch;
import dev.catailog.vanisheddungeon.items.artifacts.TalismanOfForesight;
import dev.catailog.vanisheddungeon.items.potions.elixirs.ElixirOfTreasureSense;
import dev.catailog.vanisheddungeon.items.artifacts.TimekeepersHourglass;
import dev.catailog.vanisheddungeon.items.trinkets.MimicTooth;
import dev.catailog.vanisheddungeon.items.bombs.Bomb;
import dev.catailog.vanisheddungeon.items.bombs.TrackingBomb;
import dev.catailog.vanisheddungeon.items.potions.PotionOfStrength;
import dev.catailog.vanisheddungeon.items.quest.EscapeCrystal;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfUpgrade;
import dev.catailog.vanisheddungeon.items.scrolls.exotic.ScrollOfChallenge;
import dev.catailog.vanisheddungeon.items.stones.StoneOfEnchantment;
import dev.catailog.vanisheddungeon.items.stones.StoneOfIntuition;
import dev.catailog.vanisheddungeon.items.trinkets.DimensionalSundial;
import dev.catailog.vanisheddungeon.items.trinkets.WatchmanLantern;
import dev.catailog.vanisheddungeon.items.trinkets.EyeOfNewt;
import dev.catailog.vanisheddungeon.items.trinkets.MossyClump;
import dev.catailog.vanisheddungeon.items.trinkets.TrapMechanism;
import dev.catailog.vanisheddungeon.items.trinkets.TrinketCatalyst;
import dev.catailog.vanisheddungeon.items.wands.WandOfRegrowth;
import dev.catailog.vanisheddungeon.items.wands.WandOfWarding;
import dev.catailog.vanisheddungeon.items.weapon.missiles.HeavyBoomerang;
import dev.catailog.vanisheddungeon.levels.features.Chasm;
import dev.catailog.vanisheddungeon.levels.features.Door;
import dev.catailog.vanisheddungeon.levels.features.HighGrass;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.levels.rooms.secret.RatKingRoom;
import dev.catailog.vanisheddungeon.levels.traps.ScatteredTrap;
import dev.catailog.vanisheddungeon.levels.traps.Trap;
import dev.catailog.vanisheddungeon.mechanics.ShadowCaster;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.plants.Plant;
import dev.catailog.vanisheddungeon.plants.Swiftthistle;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.InterlevelScene;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.tiles.CustomTilemap;
import dev.catailog.vanisheddungeon.tiles.DrawnLiquid;
import dev.catailog.vanisheddungeon.tiles.custom.Carpet;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.badlogic.gdx.utils.IntIntMap;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.ColorMath;
import com.watabou.utils.GameMath;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;
import com.watabou.utils.Rect;
import com.watabou.utils.Reflection;
import com.watabou.utils.SparseArray;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public abstract class Level implements Bundlable, Cloneable {
	
	public static enum Feeling {
		NONE,
		CHASM,
		WATER,
		GRASS,
		DARK,
		LARGE,
		TRAPS,
		SECRETS;

		public String title(){
			return Messages.get(this, name()+"_title");
		}

		public String desc() {
			return Messages.get(this, name()+"_desc");
		}
	}

	protected int width;
	protected int height;
	protected int length;
	
	protected static final float TIME_TO_RESPAWN	= 50;

	public static final int MAX_BUILD_ATTEMPTS = 1000;

	public int version;
	
	public int[] map;
	public boolean[] visited;
	public boolean[] mapped;

	private boolean[] forgottenVisited;
	private boolean[] forgottenMapped;
	public boolean[] discoverable;

	public int viewDistance = defaultViewDistance();

	protected static int defaultViewDistance(){
		return Dungeon.isChallenged( Challenges.DARKNESS ) ? 2 : 8;
	}
	
	public boolean[] heroFOV;
	
	public boolean[] passable;
	public boolean[] losBlocking;
	public boolean[] flamable;
	public boolean[] secret;
	public boolean[] solid;
	public boolean[] avoid;
	public boolean[] water;
	public boolean[] pit;

	public boolean[] openSpace;
	
	public Feeling feeling = Feeling.NONE;
	
	public int entrance;
	public int exit;

	public ArrayList<LevelTransition> transitions;

	//when a boss level has become locked.
	public boolean locked = false;

	//그 판에서 처음 만들어져 영웅이 들어서는 중인 층. 저장하지 않아서 불러온 층은 언제나 false
	public boolean firstVisit = false;

	public HashSet<Mob> mobs;
	public SparseArray<Heap> heaps;
	public HashMap<Class<? extends Blob>,Blob> blobs;
	public SparseArray<Plant> plants;
	public SparseArray<Trap> traps;
	//보스전 중에 턴 스레드가 더하고 빼는 동안에도 화면이 훑는다
	public List<CustomTilemap> customTiles;
	public List<CustomTilemap> customTerrain;
	public List<CustomTilemap> customWalls;
	
	protected ArrayList<Item> itemsToSpawn = new ArrayList<>();

	protected Group visuals;
	protected Group wallVisuals;
	
	//풀잎 입자 색의 양 끝. 그 층 풀 장식 그림에서 가장 많은 두 색이다
	public int color1 = 0x004400;
	public int color2 = 0x88CC44;

	public int leafColor() {
		return ColorMath.random( color1, color2 );
	}

	private static final String VERSION     = "version";
	private static final String WIDTH       = "width";
	private static final String HEIGHT      = "height";
	private static final String MAP			= "map";
	private static final String FLOOR_LAYER	= "floor_layer";
	private static final String MIDDLE_LAYER	= "middle_layer";
	private static final String FIXED_SIGN_CELLS	= "fixed_sign_cells";
	private static final String FIXED_SIGN_KINDS	= "fixed_sign_kinds";
	private static final String RUNE_CELLS	= "rune_cells";
	private static final String RUNE_KINDS	= "rune_kinds";
	private static final String OLD_FLOOR_UNDER	= "floor_under";
	private static final String OLD_WATER_FLOOR	= "water_floor";
	private static final String VISITED		= "visited";
	private static final String MAPPED		= "mapped";
	private static final String FORGOTTEN_VISITED	= "forgotten_visited";
	private static final String FORGOTTEN_MAPPED	= "forgotten_mapped";
	private static final String TRANSITIONS	= "transitions";
	private static final String LOCKED      = "locked";
	private static final String HEAPS		= "heaps";
	private static final String PLANTS		= "plants";
	private static final String TRAPS       = "traps";
	private static final String CUSTOM_TILES= "customTiles";
	private static final String CUSTOM_TERRAIN= "customTerrain";
	private static final String CUSTOM_WALLS= "customWalls";
	protected static final String MOBS		= "mobs";
	private static final String BLOBS		= "blobs";
	private static final String FEELING		= "feeling";

	public static boolean rollsFeeling( int depth, int branch ){
		return !Dungeon.bossLevel( depth ) && branch == 0 && depth > 1;
	}

	public void create() {

		TargetedCell.cells.clear();

		Random.pushGenerator( Dungeon.seedCurDepth() );

		//TODO maybe just make this part of RegularLevel?
		if (!Dungeon.bossLevel() && Dungeon.branch == 0) {

			addItemToSpawn(Generator.random(Generator.Category.FOOD));

			if (Dungeon.posNeeded()) {
				Dungeon.LimitedDrops.STRENGTH_POTIONS.count++;
				addItemToSpawn( new PotionOfStrength() );
			}
			if (Dungeon.souNeeded()) {
				Dungeon.LimitedDrops.UPGRADE_SCROLLS.count++;
				//every 2nd scroll of upgrade is removed with forbidden runes challenge on
				//TODO while this does significantly reduce this challenge's levelgen impact, it doesn't quite remove it
				//for 0 levelgen impact, we need to do something like give the player all SOU, but nerf them
				//or give a random scroll (from a separate RNG) instead of every 2nd SOU
				if (!Dungeon.isChallenged(Challenges.NO_SCROLLS) || Dungeon.LimitedDrops.UPGRADE_SCROLLS.count%2 != 0){
					addItemToSpawn(new ScrollOfUpgrade());
				} else {
					//주문서 묶음을 줄이지 않아 다른 자리의 주문서 종류는 그대로 남는다
					addItemToSpawn( Generator.randomUsingDefaults( Generator.Category.SCROLL ) );
				}
			}
			if (Dungeon.asNeeded()) {
				Dungeon.LimitedDrops.ARCANE_STYLI.count++;
				addItemToSpawn( new Stylus() );
			}
			if ( Dungeon.enchStoneNeeded() ){
				Dungeon.LimitedDrops.ENCH_STONE.drop();
				addItemToSpawn( new StoneOfEnchantment() );
			}
			if ( Dungeon.intStoneNeeded() ){
				Dungeon.LimitedDrops.INT_STONE.drop();
				addItemToSpawn( new StoneOfIntuition() );
			}
			if ( Dungeon.trinketCataNeeded() ){
				Dungeon.LimitedDrops.TRINKET_CATA.drop();
				addItemToSpawn( new TrinketCatalyst());
			}
			
			if (rollsFeeling( Dungeon.depth, Dungeon.branch )) {
				//50% chance of getting a level feeling
				//~7.15% chance for each feeling
				switch (Random.Int( 14 )) {
					case 0:
						feeling = Feeling.CHASM;
						break;
					case 1:
						feeling = Feeling.WATER;
						break;
					case 2:
						feeling = Feeling.GRASS;
						break;
					case 3:
						feeling = Feeling.DARK;
						break;
					case 4:
						feeling = Feeling.LARGE;
						break;
					case 5:
						feeling = Feeling.TRAPS;
						break;
					case 6:
						feeling = Feeling.SECRETS;
						break;
					default:
						//한 번에 확률 하나만 0보다 크므로 if-else로 충분
						//Random 호출 횟수가 항상 같도록 float를 미리 뽑아 둠
						float mossyChance = Random.Float();
						float trapMechChance = Random.Float();
						if (mossyChance < MossyClump.overrideNormalLevelChance()){
							feeling = MossyClump.getNextFeeling();
						} else if (trapMechChance < TrapMechanism.overrideNormalLevelChance()) {
							feeling = TrapMechanism.getNextFeeling();
						} else {
							feeling = Feeling.NONE;
						}
				}

				//굴림은 그대로 하고 결과만 바꿔 같은 시드의 나머지 생성이 덜 흔들린다
				Feeling forced = TestMode.takeForcedLevelFeeling();
				if (forced != null) feeling = forced;

				if (feeling == Feeling.DARK){
					viewDistance = Math.round(5*viewDistance/8f);
				} else if (feeling == Feeling.LARGE){
					addItemToSpawn(Generator.random(Generator.Category.FOOD));
				}
			}
		}
		
		do {
			width = height = length = 0;

			transitions = new ArrayList<>();

			mobs = new HashSet<>();
			heaps = new SparseArray<>();
			blobs = new HashMap<>();
			plants = new SparseArray<>();
			traps = new SparseArray<>();
			customTiles = new CopyOnWriteArrayList<>();
			customTerrain = new CopyOnWriteArrayList<>();
			customWalls = new CopyOnWriteArrayList<>();
			lastToPlace.clear();
			toothMimics.clear();

		} while (!build());
		
		buildFlagMaps();
		cleanWalls();
		carveRunes();

		//방 테스트 층에는 방이 직접 놓은 것만 둔다
		if (!TestMode.isRoomGallery( this )) {
			createMobs();
			createItems();
			settleGiants();
		}

		for (Runnable place : lastToPlace) place.run();
		lastToPlace.clear();

		Random.popGenerator();
	}

	//판을 넘어 남는 기록에 따라 놓이거나 놓이지 않는 것. 먼저 놓으면 뒤에 정하는 자리가 이것을 피해 같은 시드의 층이 달라진다
	private final ArrayList<Runnable> lastToPlace = new ArrayList<>();

	public void placeLast( Runnable place ) {
		lastToPlace.add( place );
	}

	protected void settleGiants() {
	}

	private static class ToothMimic {
		final int cell;
		final Class<? extends Mimic> kind;
		final Item key;

		ToothMimic( int cell, Class<? extends Mimic> kind, Item key ) {
			this.cell = cell;
			this.kind = kind;
			this.key = key;
		}
	}

	private final ArrayList<ToothMimic> toothMimics = new ArrayList<>();
	private static final long TOOTH_SALT = 6871L;

	//미믹 이빨 때문에 미믹이 되는 상자. 먼저 상자로 놓고, 층의 난수를 쓰는 것을 다 놓은 뒤에 바꾼다.
	//key는 그 상자의 황금 열쇠로, 미믹이 되면 쓸 곳이 없으므로 층에서 치운다
	public void becomeMimicLater( int cell, Class<? extends Mimic> kind, Item key ) {
		toothMimics.add( new ToothMimic( cell, kind, key ) );
	}

	protected void applyMimicTooth() {
		if (!MimicTooth.stealthyMimics()) return;
		Random.pushGenerator( Dungeon.seedCurDepth() + TOOTH_SALT );
		ArrayList<Mimic> mimics = new ArrayList<>();
		for (Mob mob : mobs) {
			if (mob instanceof Mimic) mimics.add( (Mimic) mob );
		}
		Collections.sort( mimics, ( a, b ) -> a.pos - b.pos );
		for (Mimic mimic : mimics) mimic.addToothPrize();

		for (ToothMimic mimic : toothMimics) {
			Heap chest = heaps.get( mimic.cell );
			if (chest == null || findMob( mimic.cell ) != null) continue;
			if (mimic.key != null && !takeAway( mimic.key )) continue;
			heaps.remove( mimic.cell );
			mobs.add( Mimic.spawnAt( mimic.cell, mimic.kind, false, chest.items.toArray( new Item[0] ) ) );
		}
		toothMimics.clear();
		Random.popGenerator();
	}

	private boolean takeAway( Item item ) {
		for (Heap heap : heaps.valueList()) {
			for (Item other : heap.items) {
				if (other != item) continue;
				heap.items.remove( item );
				if (heap.isEmpty()) heaps.remove( heap.pos );
				return true;
			}
		}
		return false;
	}
	
	public void setSize(int w, int h){
		
		width = w;
		height = h;
		length = w * h;
		
		map = new int[length];
		Arrays.fill( map, feeling == Level.Feeling.CHASM ? Terrain.CHASM : Terrain.WALL );
		floor = new int[length];
		Arrays.fill( floor, NO_FLOOR );
		middle = new int[length];
		Arrays.fill( middle, NO_FLOOR );
		fixedVariants.clear();
		runes.clear();
		
		visited     = new boolean[length];
		mapped      = new boolean[length];
		
		heroFOV     = new boolean[length];
		
		passable	= new boolean[length];
		losBlocking	= new boolean[length];
		flamable	= new boolean[length];
		secret		= new boolean[length];
		solid		= new boolean[length];
		avoid		= new boolean[length];
		water		= new boolean[length];
		pit			= new boolean[length];

		openSpace   = new boolean[length];
		
		PathFinder.setMapSize(w, h);
	}
	
	public void reset() {
		
		for (Mob mob : mobs.toArray( new Mob[0] )) {
			if (!mob.reset()) {
				mobs.remove( mob );
			}
		}
		if (!TestMode.isRoomGallery( this )) {
			createMobs();
			settleGiants();
		}
	}

	public void playLevelMusic(){
		//do nothing by default
	}
	
	@Override
	public void restoreFromBundle( Bundle bundle ) {

		version = bundle.getInt( VERSION );

		setSize( bundle.getInt(WIDTH), bundle.getInt(HEIGHT));
		
		mobs = new HashSet<>();
		heaps = new SparseArray<>();
		blobs = new HashMap<>();
		plants = new SparseArray<>();
		traps = new SparseArray<>();
		customTiles = new CopyOnWriteArrayList<>();
		customTerrain = new CopyOnWriteArrayList<>();
		customWalls = new CopyOnWriteArrayList<>();

		map		= bundle.getIntArray( MAP );
		floor = new int[map.length];
		Arrays.fill( floor, NO_FLOOR );
		middle = new int[map.length];
		Arrays.fill( middle, NO_FLOOR );
		if (bundle.contains( FLOOR_LAYER )) {
			floor = bundle.getIntArray( FLOOR_LAYER );
			middle = bundle.getIntArray( MIDDLE_LAYER );
		} else if (bundle.contains( OLD_FLOOR_UNDER )) {
			restoreOldLayers( bundle.getIntArray( OLD_FLOOR_UNDER ),
					bundle.contains( OLD_WATER_FLOOR ) ? bundle.getIntArray( OLD_WATER_FLOOR ) : null );
		}
		if (bundle.contains( FIXED_SIGN_CELLS )) {
			int[] cells = bundle.getIntArray( FIXED_SIGN_CELLS );
			int[] kinds = bundle.getIntArray( FIXED_SIGN_KINDS );
			for (int i = 0; i < cells.length; i++) fixedVariants.put( cells[i], kinds[i] );
		}
		if (bundle.contains( RUNE_CELLS )) {
			int[] cells = bundle.getIntArray( RUNE_CELLS );
			int[] kinds = bundle.getIntArray( RUNE_KINDS );
			for (int i = 0; i < cells.length; i++) runes.put( cells[i], kinds[i] );
		}

		visited	= bundle.getBooleanArray( VISITED );
		mapped	= bundle.getBooleanArray( MAPPED );
		if (bundle.contains( FORGOTTEN_VISITED )){
			forgottenVisited = bundle.getBooleanArray( FORGOTTEN_VISITED );
			forgottenMapped = bundle.getBooleanArray( FORGOTTEN_MAPPED );
		}

		transitions = new ArrayList<>();
		for (Bundlable b : bundle.getCollection( TRANSITIONS )){
			transitions.add((LevelTransition) b);
		}

		locked      = bundle.getBoolean( LOCKED );
		
		Collection<Bundlable> collection = bundle.getCollection( HEAPS );
		for (Bundlable h : collection) {
			Heap heap = (Heap)h;
			if (!heap.isEmpty())
				heaps.put( heap.pos, heap );
		}
		
		collection = bundle.getCollection( PLANTS );
		for (Bundlable p : collection) {
			Plant plant = (Plant)p;
			plants.put( plant.pos, plant );
		}

		collection = bundle.getCollection( TRAPS );
		for (Bundlable p : collection) {
			Trap trap = (Trap)p;
			traps.put( trap.pos, trap );
			if (trap instanceof ScatteredTrap) ((ScatteredTrap) trap).uncoverGround( this );
		}

		collection = bundle.getCollection( CUSTOM_TILES );
		for (Bundlable p : collection) {
			CustomTilemap vis = (CustomTilemap)p;
			customTiles.add(vis);
		}

		collection = bundle.getCollection( CUSTOM_TERRAIN );
		for (Bundlable p : collection) {
			CustomTilemap vis = (CustomTilemap)p;
			customTerrain.add(vis);
		}

		collection = bundle.getCollection( CUSTOM_WALLS );
		for (Bundlable p : collection) {
			CustomTilemap vis = (CustomTilemap)p;
			customWalls.add(vis);
		}
		
		collection = bundle.getCollection( MOBS );
		for (Bundlable m : collection) {
			Mob mob = (Mob)m;
			if (mob != null) {
				mobs.add( mob );
			}
		}
		
		collection = bundle.getCollection( BLOBS );
		for (Bundlable b : collection) {
			Blob blob = (Blob)b;
			blobs.put( blob.getClass(), blob );
			if (blob instanceof ScatteredTurns) ((ScatteredTurns) blob).layOut( this );
		}

		feeling = bundle.getEnum( FEELING, Feeling.class );
		if (feeling == Feeling.DARK) {
			viewDistance = Math.round(5 * viewDistance / 8f);
		}

		if (bundle.contains( "mobs_to_spawn" )) {
			for (Class<? extends Mob> mob : bundle.getClassArray("mobs_to_spawn")) {
				if (mob != null) mobsToSpawn.add(mob);
			}
		}

		if (bundle.contains( "respawner" )){
			respawner = (MobSpawner) bundle.get("respawner");
		}

		TargetedCell.cells.clear();
		if (bundle.contains( "targeted_cells" )){
			for (Bundlable c : bundle.getCollection( "targeted_cells" )) {
				TargetedCell cell = (TargetedCell)c;
				if (cell != null) {
					TargetedCell.cells.put(cell.pos, cell);
				}
			}
		}

		buildFlagMaps();
		cleanWalls();

	}
	
	@Override
	public void storeInBundle( Bundle bundle ) {
		bundle.put( VERSION, Game.versionCode );
		bundle.put( WIDTH, width );
		bundle.put( HEIGHT, height );
		bundle.put( MAP, map );
		bundle.put( FLOOR_LAYER, floor );
		bundle.put( MIDDLE_LAYER, middle );
		if (fixedVariants.size > 0) {
			int[] cells = new int[fixedVariants.size];
			int[] kinds = new int[fixedVariants.size];
			int i = 0;
			for (IntIntMap.Entry e : fixedVariants) {
				cells[i] = e.key;
				kinds[i++] = e.value;
			}
			bundle.put( FIXED_SIGN_CELLS, cells );
			bundle.put( FIXED_SIGN_KINDS, kinds );
		}
		if (runes.size > 0) {
			int[] cells = new int[runes.size];
			int[] kinds = new int[runes.size];
			int i = 0;
			for (IntIntMap.Entry e : runes) {
				cells[i] = e.key;
				kinds[i++] = e.value;
			}
			bundle.put( RUNE_CELLS, cells );
			bundle.put( RUNE_KINDS, kinds );
		}
		bundle.put( VISITED, visited );
		bundle.put( MAPPED, mapped );
		if (forgottenVisited != null){
			bundle.put( FORGOTTEN_VISITED, forgottenVisited );
			bundle.put( FORGOTTEN_MAPPED, forgottenMapped );
		}
		bundle.put( TRANSITIONS, transitions );
		bundle.put( LOCKED, locked );
		bundle.put( HEAPS, heaps.valueList() );
		bundle.put( PLANTS, plants.valueList() );
		bundle.put( TRAPS, traps.valueList() );
		bundle.put( CUSTOM_TILES, customTiles );
		bundle.put( CUSTOM_TERRAIN, customTerrain );
		bundle.put( CUSTOM_WALLS, customWalls );
		bundle.put( MOBS, mobs );
		bundle.put( BLOBS, blobs.values() );
		bundle.put( FEELING, feeling );
		bundle.put( "mobs_to_spawn", mobsToSpawn.toArray(new Class[0]));
		bundle.put( "respawner", respawner );
		bundle.put( "targeted_cells", TargetedCell.saved() );
	}
	
	public int tunnelTile() {
		return feeling == Feeling.CHASM ? Terrain.EMPTY_SP : Terrain.EMPTY;
	}

	public int width() {
		return width;
	}

	public int height() {
		return height;
	}

	public int length() {
		return length;
	}
	
	public String tilesTex() {
		return null;
	}
	
	public String waterTex() {
		return null;
	}

	//물 칸이 다른 액체로 보이는 층에서 진짜 물 칸에 따로 깔 물 그림. 없으면 null
	public String realWaterTex() {
		return hasMoltenDross() ? Assets.Environment.WATER_COOLANT : null;
	}

	public static final float WATER_OPACITY = 0.65f;

	//1보다 작으면 물 칸 밑의 바닥과 바닥 그림을 먼저 그리고 물을 이만큼만 덮어 물 밑이 비쳐 보인다
	public float waterOpacity() {
		Float forced = TestMode.waterOpacity();
		return forced != null ? forced : WATER_OPACITY;
	}

	//층의 물 그림(waterTex)이 물 밑을 덮는 정도. 물이 아닌 액체를 물 칸으로 쓰는 층은 다르게 줄 수 있다
	public float commonLiquidOpacity() {
		return waterOpacity();
	}

	public float liquidOpacity( int cell ) {
		return DrawnLiquid.at( cell ) == DrawnLiquid.COOLANT ? waterOpacity() : commonLiquidOpacity();
	}

	public boolean showsUnderSomeLiquid() {
		return commonLiquidOpacity() < 1 || realWaterTex() != null && waterOpacity() < 1;
	}

	//물 밑이 비쳐 보이는 칸: 물 칸이나 물 위에 선 장애물 칸. 용광로의 쇳물 찌꺼기도 물처럼 비친다
	public boolean showsUnderWater( int cell ) {
		return wet( cell ) && liquidOpacity( cell ) < 1;
	}

	//냉각수 물가의 테를 빌려 올 타일 시트. 층의 물가 테가 그 층 액체의 색이라 냉각수와 어울리지 않을 때 준다. null이면 층 시트의 테 그대로다
	public String coolantShoreTex() {
		return null;
	}

	public boolean hasMoltenDross() {
		return false;
	}

	public boolean regionDecoAltStitchesWater() {
		return Dungeon.regionDepth() > 20;
	}

	//지역 장식 대체 칸이 낭떠러지 위에 매달린 물건이면 그 아래 칸도 그냥 낭떠러지로 그린다
	public boolean regionDecoAltHangsOverChasm() {
		return Dungeon.regionDepth() > 5 && Dungeon.regionDepth() <= 10;
	}

	public String featuresTex() {
		return REGION_FEATURES[ region() ];
	}

	private static final String[] REGION_FEATURES = {
			Assets.Environment.TERRAIN_FEATURES_SEWERS, Assets.Environment.TERRAIN_FEATURES_PRISON,
			Assets.Environment.TERRAIN_FEATURES_CAVES, Assets.Environment.TERRAIN_FEATURES_CITY,
			Assets.Environment.TERRAIN_FEATURES_HALLS };

	//하수도가 0인 지역 번호
	public int region() {
		return Math.max( 0, Math.min( (Dungeon.regionDepth() - 1) / 5, REGION_FEATURES.length - 1 ) );
	}

	//카펫 시트에서 이 층 카펫이 쓰는 줄(지역 번호)
	public int carpetRegion() {
		return region();
	}

	public boolean readsOnTap( int cell ) {
		return false;
	}

	public boolean isUnlitLantern( int cell ) {
		return false;
	}

	public void lightLantern( int cell ) {
	}

	public boolean[] teleportArea( int from ) {
		return null;
	}

	//보스를 쓰러뜨려야 열리는 잠긴 문. 열쇠, 열쇠를 만드는 특성, 해골 열쇠로도 열리지 않는다.
	//참을 돌려주는 층은 그 문을 조사하거나 열려 할 때 나오는 boss_door_desc 문구를 둔다
	public boolean bossLocked( int cell ) {
		return false;
	}

	//소지품을 맡겼다 돌려주는 층은 안에서 얻은 것이 밖에 남지 않게 경험치를 고정한다.
	//경험치를 얻는 계산과 그에 걸린 효과는 그대로 돌고, 경험치 막대와 레벨에만 더하지 않는다
	public boolean sealsExp() {
		return false;
	}

	//열쇠는 깊이로만 구분되므로, 같은 깊이에 본 층이 있는 갈래 층에서는 본 층의 열쇠로 열리지 않게 쓰지 않는다
	public boolean keysWork() {
		return Dungeon.branch == 0;
	}

	public String bossDoorDesc() {
		return Messages.get( this, "boss_door_desc" );
	}

	//참이면 이 층의 그 불은 몸에 불을 붙이지 않고 칸을 데운다. 데워진 칸에 서 있으면 차례마다 heat()가 피해를 준다
	public boolean heats( Class<? extends Blob> fire ) {
		return false;
	}

	public void heat( Char ch ) {
	}

	public String raisedTerrainTex() {
		return Assets.Environment.RAISED_TERRAIN;
	}

	
	abstract protected boolean build();
	
	private ArrayList<Class<?extends Mob>> mobsToSpawn = new ArrayList<>();
	
	public Mob createMob() {
		if (mobsToSpawn == null || mobsToSpawn.isEmpty()) {
			mobsToSpawn = mobRotation();
		}

		Mob m = Reflection.newInstance(mobsToSpawn.remove(0));
		ChampionEnemy.rollForChampion(m);
		return m;
	}

	protected ArrayList<Class<?extends Mob>> mobRotation() {
		return MobSpawner.getMobRotation(Dungeon.depth);
	}

	abstract protected void createMobs();

	abstract protected void createItems();

	public int entrance(){
		LevelTransition l = getTransition(null);
		if (l != null){
			return l.cell();
		}
		return 0;
	}

	public int exit(){
		LevelTransition l = getTransition(LevelTransition.Type.REGULAR_EXIT);
		if (l != null){
			return l.cell();
		}
		return 0;
	}

	public LevelTransition getTransition(LevelTransition.Type type){
		if (transitions.isEmpty()){
			return null;
		}
		for (LevelTransition transition : transitions){
			//if we don't specify a type, prefer to return any entrance
			if (type == null &&
					(transition.type == LevelTransition.Type.REGULAR_ENTRANCE
							|| transition.type == LevelTransition.Type.BRANCH_ENTRANCE
							|| transition.type == LevelTransition.Type.SURFACE)){
				return transition;
			} else if (transition.type == type){
				return transition;
			}
		}
		return type != null ? getTransition(null) : transitions.get(0);
	}

	//층을 짓는 동안(Dungeon.level이 아직 이 층이 아닐 때)에도 불리므로 이 층의 칸 좌표로 본다
	public LevelTransition getTransition(int cell){
		Point p = cellToPoint( cell );
		for (LevelTransition transition : transitions){
			if (transition.inside(p)){
				return transition;
			}
		}
		return null;
	}

	public int arrivalCell( LevelTransition transition ){
		return transition.cell();
	}

	public boolean drawsWallLip( int wall ) {
		return true;
	}

	public boolean ignoresTap( int cell ) {
		return false;
	}

	//26층부터는 올라가는 계단만 누르면 걸어가서 탐
	public boolean takenByTap( LevelTransition transition ) {
		if (hidden( transition )) return false;
		return Dungeon.depth < 26 || transition.type == LevelTransition.Type.REGULAR_ENTRANCE;
	}

	//보스와 싸우는 동안 바닥이나 벽으로 바뀌어 보이지 않는 출입구
	private boolean hidden( LevelTransition transition ) {
		int terrain = map[transition.cell()];
		return locked && (terrain == Terrain.EMPTY || terrain == Terrain.EMPTY_SP || terrain == Terrain.WALL);
	}

	//returns true if we immediately transition, false otherwise
	public boolean activateTransition(Hero hero, LevelTransition transition){
		if (locked){
			return false;
		}

		beforeTransition();
		InterlevelScene.curTransition = transition;
		if (transition.type == LevelTransition.Type.REGULAR_EXIT
				|| transition.type == LevelTransition.Type.BRANCH_EXIT) {
			InterlevelScene.mode = InterlevelScene.Mode.DESCEND;
		} else {
			InterlevelScene.mode = InterlevelScene.Mode.ASCEND;
		}
		Game.switchScene(InterlevelScene.class);
		return true;
	}

	//some buff effects have special logic or are cancelled from the hero before transitioning levels
	public static void beforeTransition(){

		//time freeze effects need to resolve their pressed cells before transitioning
		TimekeepersHourglass.timeFreeze timeFreeze = Dungeon.hero.buff(TimekeepersHourglass.timeFreeze.class);
		if (timeFreeze != null) timeFreeze.disarmPresses();
		Swiftthistle.TimeBubble timeBubble = Dungeon.hero.buff(Swiftthistle.TimeBubble.class);
		if (timeBubble != null) timeBubble.disarmPresses();

		//iron stomach and challenge arena do not persist between floors
		Talent.WarriorFoodImmunity foodImmune = Dungeon.hero.buff(Talent.WarriorFoodImmunity.class);
		if (foodImmune != null) foodImmune.detach();
		ScrollOfChallenge.ChallengeArena arena = Dungeon.hero.buff(ScrollOfChallenge.ChallengeArena.class);
		if (arena != null) arena.detach();
		//awareness also doesn't, honestly it's weird that it's a buff
		Awareness awareness = Dungeon.hero.buff(Awareness.class);
		if (awareness != null) awareness.detach();

		//금고와 투기장은 일시정지라 턴 중간에 들어가도 바깥의 시각을 그대로 둔다
		if (EscapeCrystal.pausing( Dungeon.hero )) return;

		//spend the hero's partial turns,  so the hero cannot take partial turns between floors
		Dungeon.hero.spendToWhole();
		for (Actor a : Actor.all()){
			//also adjust any other actors that are now ahead of the hero due to this
			if (a.cooldown() < Dungeon.hero.cooldown()){
				a.spendToWhole();
			}
		}
	}

	public void seal(){
		if (!locked) {
			locked = true;
			Buff.affect(Dungeon.hero, LockedFloor.class);
			RewindConch.clearHistory(Dungeon.hero);
		}
	}

	public void unseal(){
		if (locked) {
			locked = false;
			if (Dungeon.hero.buff(LockedFloor.class) != null){
				Dungeon.hero.buff(LockedFloor.class).detach();
			}
		}
	}

	public ArrayList<Item> getItemsToPreserveFromSealedResurrect(){
		ArrayList<Item> items = new ArrayList<>();
		for (Heap h : heaps.valueList()){
			if (h.type == Heap.Type.HEAP) {
				for (Item i : h.items){
					if (i.fixedInPlace) continue;
					if (i instanceof Bomb){
						((Bomb) i).fuse = null;
					}
					items.add(i);
				}
			}
		}
		for (Mob m : mobs){
			for (PinCushion b : m.buffs(PinCushion.class)){
				items.addAll(b.getStuckItems());
			}
		}
		for (HeavyBoomerang.CircleBack b : Dungeon.hero.buffs(HeavyBoomerang.CircleBack.class)){
			if (b.activeDepth() == Dungeon.depth) items.add(b.cancel());
		}
		return items;
	}

	public Group addVisuals() {
		if (visuals == null || visuals.parent == null){
			visuals = new Group();
		} else {
			visuals.clear();
			visuals.camera = null;
		}
		fallVisuals.clear();
		for (int i=0; i < length(); i++) {
			if (opensToChasm( i )) {
				addFallVisuals( i, false );
			}
		}
		for (CustomTilemap cust : customTiles) cust.addVisuals( visuals );
		Extras.decorate( this, visuals );
		return visuals;
	}

	private final HashMap<Long, Emitter> fallVisuals = new HashMap<>();

	//낭떠러지가 보이는 칸. 매단 장애물은 칸을 차지해 떨어지지 않지만 밑은 낭떠러지다
	public boolean opensToChasm( int cell ) {
		return pit[cell] || map[cell] == Terrain.REGION_DECO_ALT && regionDecoAltHangsOverChasm();
	}

	//낭떠러지 칸의 바람과, 둘레의 물 칸에서 그 칸으로 떨어지는 물
	private void addFallVisuals( int pit, boolean skipExisting ) {
		if (!skipExisting || !shown( pit )) {
			fallVisuals.put( (long) pit, (Emitter) visuals.add( new WindParticle.Wind( pit ) ) );
		}
		int[] from = { pit - width(), pit % width() != 0 ? pit - 1 : -1, (pit + 1) % width() != 0 ? pit + 1 : -1, EffectLook.classic() ? -1 : pit + width() };
		for (int f : from) {
			long key = (f + 1L) * length() + pit;
			if (f >= 0 && f < length() && wet( f ) && (!skipExisting || !shown( key ))) {
				fallVisuals.put( key, (Emitter) visuals.add( new FlowParticle.Flow( f, pit ) ) );
			}
		}
	}

	//지형이 바뀐 칸에 층 연출(낭떠러지 바람, 떨어지는 물 등)을 바로 붙인다. 층을 다시 들어올 때까지 기다리지 않게 한다
	public void refreshVisuals( int cell ) {
		if (!showsVisuals()) return;
		if (runeStele( cell ) && wallVisuals != null && wallVisuals.parent != null) showRune( cell );
		for (int c : new int[]{ cell, cell + width(), cell - width(), cell - 1, cell + 1 }) {
			if (c >= 0 && c < length() && opensToChasm( c )) {
				addFallVisuals( c, true );
			}
		}
		Extras.refreshVisuals( this, visuals, cell );
	}

	protected boolean showsVisuals() {
		return visuals != null && visuals.parent != null;
	}

	private boolean shown( long key ) {
		Emitter e = fallVisuals.get( key );
		return e != null && e.parent == visuals;
	}

	//벽 앞면과 윗면에 붙어, 장애물 연출과 달리 가스보다도 앞에 그려지는 것
	public Group addVisualsOverWalls(){
		return new Group();
	}

	//for visual effects that should render above wall overhang tiles
	public Group addWallVisuals(){
		if (wallVisuals == null || wallVisuals.parent == null){
			wallVisuals = new Group();
		} else {
			wallVisuals.clear();
			wallVisuals.camera = null;
		}
		Extras.decorateWalls( this, wallVisuals );
		return wallVisuals;
	}

	
	public int mobLimit() {
		return 0;
	}

	public int mobCount(){
		float count = 0;
		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])){
			if (mob.alignment == Char.Alignment.ENEMY && !mob.properties().contains(Char.Property.ELITE)) {
				count += mob.spawningWeight();
			}
		}
		return Math.round(count);
	}

	public Mob findMob( int pos ){
		for (Mob mob : mobs){
			if (mob.pos == pos){
				return mob;
			}
		}
		return null;
	}

	private MobSpawner respawner;

	public Actor addRespawner() {
		if (TestMode.isRoomGallery( this )) return null;
		if (respawner == null){
			respawner = new MobSpawner();
			Actor.addDelayed(respawner, respawnCooldown());
		} else {
			Actor.add(respawner);
			if (respawner.cooldown() > respawnCooldown()){
				respawner.resetCooldown();
			}
		}
		return respawner;
	}

	public float respawnCooldown(){
		float cooldown;
		if (Statistics.amuletObtained){
			if (Dungeon.depth == 1){
				//very fast spawns on floor 1! 0/2/4/6/8/10/12, etc.
				cooldown = (Dungeon.level.mobCount()) * (TIME_TO_RESPAWN / 25f);
			} else {
				//respawn time is 5/5/10/15/20/25/25, etc.
				cooldown = Math.round(GameMath.gate( TIME_TO_RESPAWN/10f, Dungeon.level.mobCount() * (TIME_TO_RESPAWN / 10f), TIME_TO_RESPAWN / 2f));
			}
		} else if (Dungeon.level.feeling == Feeling.DARK){
			cooldown = 2*TIME_TO_RESPAWN/3f;
		} else {
			cooldown = TIME_TO_RESPAWN;
		}
		return cooldown / DimensionalSundial.spawnMultiplierAtCurrentTime();
	}

	public boolean spawnMob(int disLimit){
		PathFinder.buildDistanceMap(Dungeon.hero.pos, BArray.or(passable, avoid, null));

		Mob mob = createMob();
		if (mob == null) return false;
		if (mob.state != mob.PASSIVE) {
			mob.state = mob.WANDERING;
		}
		int tries = 30;
		do {
			mob.pos = randomRespawnCell(mob);
			tries--;
		} while ((mob.pos == -1 || PathFinder.distance[mob.pos] < disLimit) && tries > 0);

		if (Dungeon.hero.isAlive() && mob.pos != -1 && PathFinder.distance[mob.pos] >= disLimit) {
			GameScene.add( mob );
			if (!mob.buffs(ChampionEnemy.class).isEmpty()){
				GLog.w(GLog.MONSTER | GLog.DUNGEON, Messages.get(ChampionEnemy.class, "warn"));
			}
			return true;
		} else {
			return false;
		}
	}
	
	//층에 들어서는 중에는 층의 몬스터가 아직 턴에 들지 않아 Actor.findChar로는 보이지 않는다
	public int randomRespawnCell( Char ch ) {
		int cell;
		int count = 0;
		do {

			if (++count > 30) {
				return -1;
			}

			cell = Random.Int( length() );

		} while ((Dungeon.level == this && heroFOV[cell] && !dev.catailog.vanisheddungeon.TestMode.seeEverything())
				|| !passable[cell]
				|| (Char.hasProp(ch, Char.Property.LARGE) && !openSpace[cell])
				|| Actor.findChar( cell ) != null
				|| findMob( cell ) != null);
		return cell;
	}
	
	//ch는 null일 수 있고, 그때는 구역과 상관없이 층 전체에서 고른다.
	//순간이동 범위를 나눈 층에서는 떠도는 적의 목적지도 그 구역 안에서 고른다. 골렘은 못 가는 목적지로 순간이동하므로 구역 밖을 고르면 빠져나간다
	public int randomDestination( Char ch ) {
		boolean[] area = ch == null ? null : teleportArea( ch.pos );
		ArrayList<Integer> cells = new ArrayList<>();
		for (int cell = 0; cell < length(); cell++) {
			if ((area == null || area[cell]) && passable[cell] && (!Char.hasProp( ch, Char.Property.LARGE ) || openSpace[cell])) {
				cells.add( cell );
			}
		}
		if (cells.isEmpty()) return ch == null ? -1 : ch.pos;
		return Random.element( cells );
	}
	
	public void addItemToSpawn( Item item ) {
		if (item != null) {
			itemsToSpawn.add( item );
		}
	}

	public Item findPrizeItem(){ return findPrizeItem(null); }

	public Item findPrizeItem(Class<?extends Item> match){
		if (itemsToSpawn.size() == 0)
			return null;

		if (match == null){
			//if we have a trinket catalyst, always return that first
			for (Item item : itemsToSpawn){
				if (item instanceof TrinketCatalyst){
					itemsToSpawn.remove(item);
					return item;
				}
			}

			Item item = Random.element(itemsToSpawn);
			itemsToSpawn.remove(item);
			return item;
		}

		for (Item item : itemsToSpawn){
			if (match.isInstance(item)){
				itemsToSpawn.remove( item );
				return item;
			}
		}

		return null;
	}

	protected void forgetMap() {
		if (forgottenVisited == null){
			forgottenVisited = visited.clone();
			forgottenMapped = mapped.clone();
		}
		buildFlagMaps();
		cleanWalls();
		BArray.setFalse( visited );
		BArray.setFalse( mapped );
		GameScene.resetMap();
		Dungeon.observe();
	}

	protected void restoreMap() {
		buildFlagMaps();
		cleanWalls();
		if (forgottenVisited != null){
			for (int i = 0; i < visited.length; i++){
				visited[i] |= forgottenVisited[i];
				mapped[i] |= forgottenMapped[i];
			}
			forgottenVisited = null;
			forgottenMapped = null;
		}
		GameScene.resetMap();
		Dungeon.observe();
	}

	public void buildFlagMaps() {
		
		for (int i=0; i < length(); i++) {
			int flags = Terrain.flags[map[i]];
			passable[i]     = (flags & Terrain.PASSABLE) != 0;
			losBlocking[i]  = (flags & Terrain.LOS_BLOCKING) != 0;
			flamable[i]     = flamableAt( i );
			secret[i]       = (flags & Terrain.SECRET) != 0;
			solid[i]        = (flags & Terrain.SOLID) != 0;
			avoid[i]        = (flags & Terrain.AVOID) != 0 || workingSunkenTrap( i );
			water[i]        = (flags & Terrain.LIQUID) != 0;
			pit[i]          = (flags & Terrain.PIT) != 0;
		}

		for (Blob b : blobs.values()){
			b.onBuildFlagMaps(this);
		}

		for (Trap t : traps.valueList()) {
			if (t instanceof ScatteredTrap) ((ScatteredTrap) t).flag( this );
		}
		
		int lastRow = length() - width();
		for (int i=0; i < width(); i++) {
			passable[i] = avoid[i] = false;
			losBlocking[i] = solid[i] = true;
			passable[lastRow + i] = avoid[lastRow + i] = false;
			losBlocking[lastRow + i] = solid[lastRow + i] = true;
		}
		for (int i=width(); i < lastRow; i += width()) {
			passable[i] = avoid[i] = false;
			losBlocking[i] = solid[i] = true;
			passable[i + width()-1] = avoid[i + width()-1] = false;
			losBlocking[i + width()-1] = solid[i + width()-1] = true;
		}

		//an open space is large enough to fit large mobs. A space is open when it is not solid
		// and there is an open corner with both adjacent cells opens
		for (int i=0; i < length(); i++) {
			if (solid[i]){
				openSpace[i] = false;
			} else {
				for (int j = 1; j < PathFinder.CIRCLE8.length; j += 2){
					if (solid[i+PathFinder.CIRCLE8[j]]) {
						openSpace[i] = false;
					} else if (!solid[i+PathFinder.CIRCLE8[(j+1)%8]]
							&& !solid[i+PathFinder.CIRCLE8[(j+2)%8]]){
						openSpace[i] = true;
						break;
					}
				}
			}
		}

	}

	//updates open space both on the cell itself and adjacent cells
	public void updateOpenSpace(int cell){
		for (int i : PathFinder.NEIGHBOURS9) {
			if (!insideMap(cell+i)) continue;
			if (solid[cell+i]){
				openSpace[cell+i] = false;
			} else {
				for (int j = 1; j < PathFinder.CIRCLE8.length; j += 2){
					if (solid[cell+i+PathFinder.CIRCLE8[j]]) {
						openSpace[cell+i] = false;
					} else if (!solid[cell+i+PathFinder.CIRCLE8[(j+1)%8]]
							&& !solid[cell+i+PathFinder.CIRCLE8[(j+2)%8]]){
						openSpace[cell+i] = true;
						break;
					}
				}
			}
		}
	}

	//지형 플래그가 기본이고, 레벨마다 타는 지형을 더하거나 뺌
	protected boolean flamableTerrain( int terrain ) {
		return (Terrain.flags[terrain] & Terrain.FLAMABLE) != 0;
	}

	//파괴 폭탄과 폭발이 이 칸의 지형을 바꾸지 못하는지(퀘스트 방, 상점, 인물이 선 칸)
	public boolean keepsTerrain( int cell ) {
		Mob mob = findMob( cell );
		return mob instanceof NPC && ((NPC) mob).holdsGround();
	}

	//폭발에 부서지는 장애물인지
	public boolean breakable( int cell ) {
		return (breaksObstacles() || breaksDespiteBoss( cell )) && !keepsTerrain( cell ) && breakableTerrain( map[cell] );
	}

	protected boolean breaksDespiteBoss( int cell ) {
		return false;
	}

	//일반 층만 장애물이 부서진다. 보스층과 갈림 층(퀘스트 지도)은 지키는 장치가 장애물에 기대므로 막는다
	protected boolean breaksObstacles() {
		return false;
	}

	protected boolean breakableTerrain( int terrain ) {
		return terrain == Terrain.STATUE || terrain == Terrain.STATUE_SP
				|| terrain == Terrain.REGION_DECO || terrain == Terrain.REGION_DECO_ALT;
	}

	//칸은 세 층이다: 바닥 < 가운데(물, 함정, 풀, 불씨) < 장애물. map은 맨 위에 보이는 지형이다.
	//floor는 가운데 층, 장애물, 설치물 밑의 바닥, middle은 장애물 밑의 가운데 층(물, 밟힌 풀, 불씨)이다.
	//지도를 문자 배열로 바로 만든 층처럼 기록되지 않은 칸은 NO_FLOOR이고, 밑 바닥은 defaultFloor다
	public static final int NO_FLOOR = -1;
	private int[] floor;
	private int[] middle;

	//그 순간의 층을 담은 복사본. 몬스터는 담지 않는다. 앞선 복사본(last)과 같은 것은 함께 써서 자리를 아낀다
	public Level snapshot( Level last ) {
		Level copy;
		try {
			copy = (Level) super.clone();
		} catch (CloneNotSupportedException e) {
			throw new AssertionError( e );
		}
		copy.visuals = copy.wallVisuals = null;
		copy.mobs = new HashSet<>();

		copy.map = kept( map, last == null ? null : last.map );
		copy.floor = kept( floor, last == null ? null : last.floor );
		copy.middle = kept( middle, last == null ? null : last.middle );
		boolean[][] flags = cellFlags();
		boolean[][] before = last == null ? new boolean[flags.length][] : last.cellFlags();
		for (int i = 0; i < flags.length; i++) flags[i] = kept( flags[i], before[i] );
		copy.useCellFlags( flags );

		copy.plants = new SparseArray<>();
		copy.plants.putAll( plants );
		copy.traps = new SparseArray<>();
		for (int cell : traps.keyArray()) {
			Trap trap = traps.get( cell );
			Trap old = last == null ? null : last.traps.get( cell );
			copy.traps.put( cell, trap.looksLike( old ) ? old : trap.snapshot() );
		}
		copy.heaps = new SparseArray<>();
		for (int cell : heaps.keyArray()) {
			Heap heap = heaps.get( cell );
			Heap old = last == null ? null : last.heaps.get( cell );
			copy.heaps.put( cell, heap.looksLike( old ) ? old : heap.snapshot() );
		}
		copy.blobs = new HashMap<>();
		for (Class<? extends Blob> type : blobs.keySet()) {
			Blob old = last == null ? null : last.blobs.get( type );
			Blob blob = blobs.get( type ).snapshot();
			if (old != null) blob.cur = kept( blob.cur, old.cur );
			copy.blobs.put( type, blob );
		}
		copy.customTiles = new CopyOnWriteArrayList<>( customTiles );
		copy.customTerrain = new CopyOnWriteArrayList<>( customTerrain );
		copy.customWalls = new CopyOnWriteArrayList<>( customWalls );
		return copy;
	}

	private static int[] kept( int[] now, int[] before ) {
		return now == null ? null : Arrays.equals( now, before ) ? before : now.clone();
	}

	private static boolean[] kept( boolean[] now, boolean[] before ) {
		return now == null ? null : Arrays.equals( now, before ) ? before : now.clone();
	}

	private boolean[][] cellFlags() {
		return new boolean[][]{ visited, mapped, discoverable, heroFOV, passable, losBlocking, flamable, secret, solid, avoid, water, pit, openSpace };
	}

	private void useCellFlags( boolean[][] flags ) {
		int i = 0;
		visited = flags[i++];
		mapped = flags[i++];
		discoverable = flags[i++];
		heroFOV = flags[i++];
		passable = flags[i++];
		losBlocking = flags[i++];
		flamable = flags[i++];
		secret = flags[i++];
		solid = flags[i++];
		avoid = flags[i++];
		water = flags[i++];
		pit = flags[i++];
		openSpace = flags[i];
	}

	//칸 배열과 함정, 식물 모음은 타일맵이 붙들고 있으므로 바꿔 끼우지 않고 내용만 옮긴다.
	//다시 그릴 칸을 redraw에 담고, 시야나 밝혀진 곳이 달라진 범위를 돌려준다
	public Rect follow( Level shot, Collection<Integer> redraw ) {
		Rect lit = new Rect();
		for (int i = 0; i < length; i++) {
			if (map[i] != shot.map[i] || floor[i] != shot.floor[i] || middle[i] != shot.middle[i]
					|| plants.get( i ) != shot.plants.get( i ) || traps.get( i ) != shot.traps.get( i )) redraw.add( i );
			if (visited[i] != shot.visited[i] || mapped[i] != shot.mapped[i] || heroFOV[i] != shot.heroFOV[i]) {
				lit.union( i % width, i / width );
			}
		}
		System.arraycopy( shot.map, 0, map, 0, length );
		System.arraycopy( shot.floor, 0, floor, 0, length );
		System.arraycopy( shot.middle, 0, middle, 0, length );
		boolean[][] mine = cellFlags(), theirs = shot.cellFlags();
		for (int i = 0; i < mine.length; i++) {
			if (mine[i] != null && theirs[i] != null) System.arraycopy( theirs[i], 0, mine[i], 0, length );
		}
		plants.clear();
		plants.putAll( shot.plants );
		traps.clear();
		traps.putAll( shot.traps );
		locked = shot.locked;
		return lit;
	}

	public static boolean obstacle( int terrain ) {
		return terrain == Terrain.STATUE || terrain == Terrain.STATUE_SP
				|| terrain == Terrain.REGION_DECO || terrain == Terrain.REGION_DECO_ALT || terrain == Terrain.BARRICADE;
	}

	//바닥과 장애물 사이 층의 설치물. 밑 바닥을 지켜서 그 칸의 땅은 꺼지지 않는다. 덮인 가운데 층(물, 풀)은 없어진다
	public static final int[] FIXTURES = { Terrain.ENTRANCE, Terrain.ENTRANCE_SP, Terrain.EXIT,
			Terrain.WELL, Terrain.EMPTY_WELL, Terrain.ALCHEMY, Terrain.PEDESTAL };

	public static boolean fixture( int terrain ) {
		for (int f : FIXTURES) {
			if (f == terrain) return true;
		}
		return false;
	}

	//바닥과 나눠 그리는 지형
	public static boolean onFloor( int terrain ) {
		return obstacle( terrain ) || fixture( terrain ) || grassOrEmbers( terrain );
	}

	private static boolean grassOrEmbers( int terrain ) {
		return grass( terrain ) || terrain == Terrain.EMBERS;
	}

	private static boolean grass( int terrain ) {
		return terrain == Terrain.GRASS || terrain == Terrain.HIGH_GRASS || terrain == Terrain.FURROWED_GRASS;
	}

	//함정은 맨바닥 위에만 놓여서 밑 바닥을 기록하지 않는다
	private static boolean middleLayer( int terrain ) {
		return terrain == Terrain.WATER || grassOrEmbers( terrain );
	}

	//낭떠러지는 감옥 방식의 층과 물약 공방에서 매다는 장애물(지역 장식 대체 칸) 밑이다
	private static boolean floorTerrain( int terrain ) {
		return terrain == Terrain.EMPTY || terrain == Terrain.EMPTY_SP || terrain == Terrain.EMPTY_DECO
				|| terrain == Terrain.CUSTOM_DECO_EMPTY || terrain == Terrain.CHASM;
	}

	//카펫이 깔린 바닥. 물은 카펫 위에 고이고, 마르면 카펫 바닥으로 돌아간다
	public boolean carpetFloor( int cell ) {
		return map[cell] == Terrain.CUSTOM_DECO_EMPTY && Carpet.covers( this, cell );
	}

	//밑 바닥이 기록되지 않았을 때 쓰는 바닥
	public int defaultFloor( int terrain ) {
		if (terrain == Terrain.STATUE_SP || terrain == Terrain.ENTRANCE_SP || terrain == Terrain.ALCHEMY) {
			return Terrain.EMPTY_SP;
		}
		if (terrain == Terrain.REGION_DECO_ALT) return regionDecoAltFloor();
		//막힌 물 칸은 공방 물통 하나뿐이고 공방 특수 바닥 위에 놓인다. 옛 세이브에는 그 밑이 기록되지 않았다
		if (terrain == Terrain.CUSTOM_DECO_WTR) return Terrain.EMPTY_SP;
		return Terrain.EMPTY;
	}

	//지역 장식 대체 칸이 놓이는 바닥. 매다는 장애물이면 낭떠러지다
	protected int regionDecoAltFloor() {
		return Terrain.EMPTY_SP;
	}

	//Painter가 칸을 바꾸기 직전에 부른다. 바닥을 새로 깔면 옛 기록을 지운다.
	//장애물은 영웅처럼 칸을 차지해서 높은 풀과 회색 풀을 밟힌 풀로 쓰러뜨리고, 장애물이 없어져도 풀은 다시 서지 않는다.
	//가운데 층끼리는 서로 덮어쓴다(물에 잠긴 불씨는 사라지고, 마르면 바닥이 드러난다).
	//낭떠러지 위에는 매다는 장애물만 놓인다. 제물 방처럼 낭떠러지를 깔고 그 위에 석상과 불씨를 놓는 방은
	//그 칸을 발판으로 쓰는 것이라 맨바닥 위에 놓인 것으로 친다(특수 석상도 특수 바닥이 아니다)
	public void recordLayers( int cell, int terrain ) {
		if (floor == null) return;
		int old = map[cell];
		if (obstacle( terrain )) {
			if (obstacle( old )) return;
			if (middleLayer( old )) {
				if (floor[cell] == NO_FLOOR) floor[cell] = Terrain.EMPTY;
				middle[cell] = old == Terrain.HIGH_GRASS || old == Terrain.FURROWED_GRASS ? Terrain.GRASS : old;
			} else if (!fixture( old )) {
				floor[cell] = groundUnder( old, terrain );
				middle[cell] = NO_FLOOR;
			}
		} else if (fixture( terrain )) {
			if (fixture( old )) return;
			if (obstacle( old ) || middleLayer( old )) {
				if (floor[cell] == NO_FLOOR) floor[cell] = obstacle( old ) ? defaultFloor( old ) : Terrain.EMPTY;
			} else {
				floor[cell] = groundUnder( old, terrain );
			}
			middle[cell] = NO_FLOOR;
		} else if (middleLayer( terrain ) || terrain == Terrain.CUSTOM_DECO_WTR) {
			if (obstacle( old ) || fixture( old )) {
				if (floor[cell] == NO_FLOOR) floor[cell] = defaultFloor( old );
			} else if (!middleLayer( old )) {
				floor[cell] = groundUnder( old, terrain );
			}
			middle[cell] = NO_FLOOR;
		} else {
			floor[cell] = NO_FLOOR;
			middle[cell] = NO_FLOOR;
		}
	}

	private int groundUnder( int old, int terrain ) {
		if (old == Terrain.CHASM && defaultFloor( terrain ) != Terrain.CHASM) return Terrain.EMPTY;
		return floorTerrain( old ) ? old : NO_FLOOR;
	}

	//예전 세이브는 장애물, 풀, 불씨 밑(물 포함)과 물 밑(불씨 포함)을 따로 기록했다
	private void restoreOldLayers( int[] floorUnder, int[] waterFloor ) {
		for (int cell = 0; cell < map.length; cell++) {
			int under = floorUnder[cell];
			int water = waterFloor == null ? NO_FLOOR : waterFloor[cell];
			if (map[cell] == Terrain.WATER) {
				floor[cell] = water == Terrain.EMBERS ? under : water;
			} else if (obstacle( map[cell] ) && under == Terrain.WATER) {
				floor[cell] = water == Terrain.EMBERS ? Terrain.EMPTY : water;
				middle[cell] = Terrain.WATER;
			} else if (onFloor( map[cell] ) && !fixture( map[cell] )) {
				floor[cell] = under;
			}
			if (floor[cell] != NO_FLOOR && !floorTerrain( floor[cell] )) floor[cell] = Terrain.EMPTY;
		}
	}

	//칸 맨 아래의 바닥
	public int floorAt( int cell ) {
		int terrain = map[cell];
		if (!onFloor( terrain ) && terrain != Terrain.WATER && terrain != Terrain.CUSTOM_DECO_WTR) return terrain;
		int f = floor == null ? NO_FLOOR : floor[cell];
		return f != NO_FLOOR ? f : defaultFloor( terrain );
	}

	//장애물 밑의 가운데 층. 없으면 NO_FLOOR
	public int middleUnder( int cell ) {
		return middle != null && obstacle( map[cell] ) ? middle[cell] : NO_FLOOR;
	}

	//장애물이 없어진 뒤 드러나는 것
	public int floorBeneath( int cell ) {
		int m = middleUnder( cell );
		return m != NO_FLOOR ? m : floorAt( cell );
	}

	//지형 층이 이 칸에 그리는 바닥. 그 위의 풀, 불씨, 장애물은 장식 층이, 설치물은 설치물 층이 그린다.
	//어느 층에서나 같고, 기록이 없는 칸(그리는 도구가 바로 깐 것)은 defaultFloor 위에 나눠 그린다.
	//타일 시트의 풀, 불씨, 장애물 칸은 시트 바닥이 구워져 있어 덧그림 바닥이나 다른 바닥 위에서 네모로 보이기 때문이다
	public int drawnBeneath( int cell ) {
		int terrain = map[cell];
		if (!onFloor( terrain ) || !drawsFloorApart( terrain )) return NO_FLOOR;
		if (obstacle( terrain ) && middle[cell] == Terrain.WATER) return Terrain.WATER;
		return floorAt( cell );
	}

	public boolean drawsFloorApart( int terrain ) {
		return floor != null && (grassOrEmbers( terrain ) || drawsApart( terrain ));
	}

	//지도를 바로 칠하는 층(기록 없이 map에 쓰는 층)이 장애물 밑 바닥을 남긴다
	protected void recordFloorBeneath( int cell, int ground ) {
		if (floor != null && obstacle( map[cell] ) && floor[cell] == NO_FLOOR) floor[cell] = ground;
	}

	//낭떠러지를 가로질러 선 장애물. 부서지면 밑의 낭떠러지가 드러난다
	protected void spanChasm( int cell ) {
		if (floor == null || !obstacle( map[cell] )) return;
		floor[cell] = Terrain.CHASM;
		middle[cell] = NO_FLOOR;
	}

	//웅덩이 안에 먼저 선 장애물은 칸은 그대로 두고 밑에만 물을 깐다. ground는 밑 바닥이 기록되지 않았을 때의 바닥이다
	public void floodBeneath( int cell, int ground ) {
		if (floor == null || !obstacle( map[cell] ) || middleUnder( cell ) != NO_FLOOR) return;
		recordFloorBeneath( cell, ground );
		middle[cell] = Terrain.WATER;
	}

	//물 밑에서도 작동하는 망가지지 않는 함정. 보이는 함정처럼 길찾기가 피한다
	private boolean workingSunkenTrap( int cell ) {
		Trap trap = drownedTrap( cell );
		return trap != null && trap.active;
	}

	//물 밑에 남은 함정(고장 난 흔적, 또는 그대로 작동하는 망가지지 않는 함정). 없으면 null
	public Trap drownedTrap( int cell ) {
		Trap trap = traps.get( cell );
		return map[cell] == Terrain.WATER && trap != null && !(trap instanceof ScatteredTrap) ? trap : null;
	}

	//물 칸이거나 물 위에 선 장애물 칸
	public boolean wet( int cell ) {
		return map[cell] == Terrain.WATER || middleUnder( cell ) == Terrain.WATER;
	}

	public void dryWater( int cell ) {
		if (map[cell] == Terrain.WATER) {
			Trap sunk = drownedTrap( cell );
			set( cell, sunk == null ? floorAt( cell ) : sunk.active ? Terrain.TRAP : Terrain.INACTIVE_TRAP, this );
		} else if (middleUnder( cell ) == Terrain.WATER) {
			middle[cell] = NO_FLOOR;
		}
	}

	//물을 들이지 않는 덧그림 밑의 물은 덧그림이 그린 물이라 말리지 않는다. 쇳물 찌꺼기도 물 칸이지만 마르지 않는다
	public boolean evaporate( int cell ) {
		if (!wet( cell ) || !customTilesAllowWater( cell ) || Evaporation.isMoltenDross( cell )) return false;
		dryWater( cell );
		GameScene.updateMap( cell );
		if (heroFOV[cell]) CellEmitter.steam( cell, 4 );
		return true;
	}

	//낭떠러지나 물 위의 것은 타거나 부서져도 불씨가 남지 않고 그 낭떠러지와 물이 드러난다
	private boolean opensBeneath( int cell ) {
		int beneath = floorBeneath( cell );
		return beneath == Terrain.CHASM || beneath == Terrain.WATER;
	}

	//장식 시트 한 칸으로 그릴 수 없는 장애물(같은 장식 시트를 쓰는 타일 시트마다 그림이 다른 것)은 바닥과 함께 그린다
	protected boolean drawsApart( int terrain ) {
		return true;
	}

	//칸마다 그림이 여럿인 장애물에서 이 칸이 쓰는 그림. NO_VARIANT면 시트의 기본 칸을 쓴다
	public static final int NO_VARIANT = -1;

	//석영 계열 층은 지역 장식 대체 칸에 표지판 셋 중 하나를 칸마다 던전 시드로 고른다
	public static final int SIGN_ARROW = 0, SIGN_ROCKFALL = 1, SIGN_PROHIBITION = 2;
	private static final String[] SIGN_KEYS = {"sign_arrow", "sign_rockfall", "sign_prohibition"};

	protected boolean quartzRegion() {
		return false;
	}

	//석영 계열 층에는 석상 칸과 지역 장식 칸이 없고 시트의 그 칸도 비어 있다.
	//지형 번호를 정해 두고 그리는 곳(타이틀의 작은 그림, 조사 도감, 지형 전시)도 이것으로 거른다
	public boolean placesObstacle( int terrain ) {
		return !quartzRegion() || terrain != Terrain.STATUE && terrain != Terrain.REGION_DECO;
	}

	//석상을 세우는 방은 광부 랜턴 기둥을 세우고, 이어지지 않은 방 사이 틈은 벽으로 남는다
	public int statueTerrain() {
		return placesObstacle( Terrain.STATUE ) ? Terrain.STATUE : Terrain.STATUE_SP;
	}

	public int sentryObstacle() {
		return statueTerrain();
	}

	public int gapObstacle() {
		return placesObstacle( Terrain.REGION_DECO ) ? Terrain.REGION_DECO : Terrain.WALL;
	}

	//막다른 홈을 메우는 장애물. 나무 장애물과 매다는 장애물은 홈을 메운 것으로 보이지 않아 쓰지 않는다
	public ArrayList<Integer> nookObstacles( boolean besideChasm ) {
		ArrayList<Integer> kinds = new ArrayList<>();
		for (int terrain : new int[]{ Terrain.STATUE, Terrain.STATUE_SP, Terrain.REGION_DECO, Terrain.REGION_DECO_ALT }) {
			if (placesObstacle( terrain ) && !hangsOverChasm( terrain ) && fillsNook( terrain, besideChasm )) kinds.add( terrain );
		}
		return kinds;
	}

	protected boolean fillsNook( int terrain, boolean besideChasm ) {
		return true;
	}

	//광산 이정표는 나무라 탄다
	private boolean flamableAt( int cell ) {
		return flamableTerrain( map[cell] ) || breaksObstacles() && obstacleVariant( cell ) == SIGN_ARROW;
	}

	//석상 칸의 변형: 쥐 대왕 방의 석상. 표지판 번호 다음이라 장식 시트와 타일 시트에서 표지판 칸 바로 뒤를 쓴다
	public static final int RAT_KING_STATUE = 3;
	//석상 칸의 변형: 바닥에 세운 양초 무리. 원작 전당 덧그림의 양초 칸 모양 그대로다(길의 무리, 부적 둘레 가장자리 넷, 빽빽한 무리 둘)
	public static final int CANDLES_PATH = 4, CANDLES_EDGE = 5, CANDLES_DENSE = 9, CANDLE_KINDS = 7;
	//변형마다 원작 halls_special.png의 켜진 칸과 꺼진 칸. 조사 창 글도 이 칸의 글을 쓴다
	private static final int[] CANDLES_LIT_ART = { 27, 42, 43, 44, 45, 46, 47 };
	private static final int[] CANDLES_OUT_ART = { 31, 50, 51, 52, 53, 54, 55 };

	public static boolean candles( int variant ) {
		return variant >= CANDLES_PATH && variant < CANDLES_PATH + CANDLE_KINDS;
	}

	public boolean candlesLit() {
		return true;
	}

	//방이 칸마다 정해 둔 변형. 정해 두지 않은 표지판 칸은 던전 시드로 고른다
	private final IntIntMap fixedVariants = new IntIntMap();

	public void fixVariant( int cell, int variant ) {
		fixedVariants.put( cell, variant );
	}

	//방이 정해 둔 변형 그대로(그 칸의 장애물이 없어진 뒤에도 남는다)
	public int fixedVariant( int cell ) {
		return fixedVariants.get( cell, NO_VARIANT );
	}

	public int obstacleVariant( int cell ) {
		int fixed = fixedVariants.get( cell, NO_VARIANT );
		if (map[cell] == Terrain.STATUE) return fixed == RAT_KING_STATUE || candles( fixed ) ? fixed : NO_VARIANT;
		if (!quartzRegion() || map[cell] != Terrain.REGION_DECO_ALT) return NO_VARIANT;
		if (fixed != NO_VARIANT) return fixed;
		Random.pushGenerator( Dungeon.seedCurDepth() + cell * 31L );
		int sign = Random.Int( SIGN_KEYS.length );
		Random.popGenerator();
		return sign;
	}

	//룬 비석(도시 타일 시트의 특수 석상)마다 새겨진 룬: 주문서 룬 열두 개 중 하나
	public static final int NO_RUNE = -1;
	private final IntIntMap runes = new IntIntMap();
	private final HashMap<Integer, RuneGlow> shownRunes = new HashMap<>();

	//다음 지역 그림을 덧그린 칸이 있는 보스층은 칸으로 묻는다
	protected boolean cityArt( int cell ) {
		return Assets.Environment.TILES_CITY.equals( tilesTex() );
	}

	public boolean runeStele( int cell ) {
		return map[cell] == Terrain.STATUE_SP && cityArt( cell );
	}

	//기록이 없는 비석(룬을 저장하기 전의 세이브, 게임 중에 놓인 비석)은 여기서 정해 기록한다.
	//저장하기 전에는 이 식으로 고른 룬을 그렸으므로 식을 바꾸면 그때 세이브의 룬이 달라진다
	public int runeAt( int cell ) {
		if (!runeStele( cell )) return NO_RUNE;
		int rune = runes.get( cell, NO_RUNE );
		if (rune == NO_RUNE) {
			Random.pushGenerator( Dungeon.seedCurDepth() + cell );
			rune = Random.Int( RuneGlow.COUNT );
			Random.popGenerator();
			runes.put( cell, rune );
		}
		return rune;
	}

	protected void carveRune( int cell, int rune ) {
		runes.put( cell, rune );
	}

	//룬 비석 빛의 색: 어두운 획, 밝은 획, 둘레 조명
	public int[] runeColors( int cell ) {
		return RuneGlow.COLORS;
	}

	private void carveRunes() {
		for (int cell = 0; cell < length; cell++) runeAt( cell );
	}

	protected void showRune( int cell ) {
		RuneGlow shown = shownRunes.get( cell );
		if (shown == null || shown.parent != wallVisuals) {
			shownRunes.put( cell, (RuneGlow) wallVisuals.add( new RuneGlow( this, cell ) ) );
		}
	}

	public void flashRune( int cell ) {
		RuneGlow shown = shownRunes.get( cell );
		if (shown != null) shown.flash();
	}

	private String variantText( int cell, String suffix ) {
		int variant = obstacleVariant( cell );
		if (variant == NO_VARIANT) return null;
		if (variant == RAT_KING_STATUE) return Messages.get( RatKingRoom.RatKingRoomDeco.class, "statue" + suffix );
		if (candles( variant )) {
			int kind = variant - CANDLES_PATH;
			return Messages.get( "tiles.custom.halls_special." + (candlesLit() ? CANDLES_LIT_ART : CANDLES_OUT_ART)[kind] + suffix );
		}
		return Messages.get( QuartzCavesLevel.class, SIGN_KEYS[variant] + suffix );
	}

	//장애물이 부서질 때 일어나는 일. 조사 창이 아이콘으로 보여 준다
	public static final int BREAK_EXPLODES = 1, BREAK_FIRE = 2, BREAK_GAS = 4, BREAK_DROSS = 8, BREAK_WATER = 16;

	//같은 지형이라도 칸에 따라 일어나지 않을 수 있는 일은 maybe로 감싼다. 조사 창이 "?"를 붙인다
	public static int maybe( int effects ) {
		return effects << 8;
	}

	public int breakEffects( int terrain ) {
		return 0;
	}

	//문은 밑 바닥을 기록하지 않으므로 부서진 문(타지 않는 철문) 자리는 맨바닥이다
	public void shatter( int cell ) {
		int terrain = map[cell];
		if (terrain == Terrain.DOOR || terrain == Terrain.OPEN_DOOR) set( cell, Terrain.EMPTY );
		else set( cell, flamable[cell] && !opensBeneath( cell ) ? Terrain.EMBERS : floorBeneath( cell ) );
		GameScene.updateMap( cell );
		if (heroFOV[cell]) CellEmitter.get( cell ).burst( Speck.factory( Speck.RUBBLE ), 6 );
	}

	//땅이 꺼질 수 있는 지형: 바닥과 그 위에 놓이는 것(가운데 층, 함정, 장애물), 문.
	//설치물(계단, 우물, 연금솥)은 밑 바닥을 지키고, 벽, 잠긴 문, 수정 문 같은 특수 지형도 꺼지지 않는다
	private static boolean overGround( int terrain ) {
		if (fixture( terrain )) return false;
		return floorTerrain( terrain ) || middleLayer( terrain ) || trap( terrain ) || obstacle( terrain )
				|| terrain == Terrain.DOOR || terrain == Terrain.OPEN_DOOR;
	}

	//칸 밑에 꺼질 땅이 있는지. 지형을 지키는 방인지는 보지 않는다(낭떠러지 위에 매단 장애물은 이미 땅이 없다)
	public boolean hasGround( int cell ) {
		return overGround( map[cell] ) && floorAt( cell ) != Terrain.CHASM;
	}

	public boolean collapsible( int cell ) {
		return hasGround( cell ) && !keepsTerrain( cell );
	}

	public boolean hangsOverChasm( int terrain ) {
		return obstacle( terrain ) && defaultFloor( terrain ) == Terrain.CHASM;
	}

	//땅이 꺼져 낭떠러지가 된다. 가운데 층(물, 풀, 불씨, 함정)과 식물, 쌓인 아이템은 함께 떨어진다.
	//낭떠러지 위에 있을 수 없는 장애물은 타거나 부서질 때와 달리 불씨나 불, 폭발 같은 효과 없이 없어지고, 매다는 장애물은 낭떠러지 위에 남는다.
	//칸 위의 대상은 부른 쪽이 떨어뜨린다
	public boolean collapse( int cell ) {
		if (!collapsible( cell )) return false;
		int terrain = map[cell];
		boolean hangs = hangsOverChasm( terrain );
		if (hangs) {
			floor[cell] = Terrain.CHASM;
			middle[cell] = NO_FLOOR;
		} else {
			set( cell, Terrain.CHASM, this );
		}
		plants.remove( cell );

		Heap heap = heaps.get( cell );
		if (heap != null && heap.type != Heap.Type.FOR_SALE) {
			//상자와 무덤은 통째로 떨어지고, 해골과 그냥 쌓인 물건은 흩어져 떨어진다
			if (FallenHeap.fallsWhole( heap )) {
				Dungeon.dropToChasm( new FallenHeap( heap ) );
			} else {
				for (Item item : heap.items) Dungeon.dropToChasm( item );
			}
			heap.sprite.kill();
			GameScene.discard( heap );
			heaps.remove( cell );
		}

		GameScene.updateMap( cell );
		if (heroFOV[cell]) {
			//낭떠러지가 되어 도로 닫히지 않으므로 닫히는 구멍은 그리지 않는다
			if (EffectLook.classic()) CellEmitter.floor( cell ).burst( PitfallParticle.FACTORY8, 12 );
			if (!EffectLook.classic() || obstacle( terrain ) && !hangs) CellEmitter.get( cell ).burst( Speck.factory( Speck.RUBBLE ), 6 );
		}
		return true;
	}

	//담긴 물(용광로는 쇳물 찌꺼기)이 퍼진다. 퍼지는 범위는 간헐천 함정과 같다: 벽을 돌아 2칸 거리까지, 2칸째는 셋 중 둘
	protected void spill( int cell ) {
		PathFinder.buildDistanceMap( cell, BArray.not( solid, null ), 2 );
		for (int i = 0; i < PathFinder.distance.length; i++) {
			if (PathFinder.distance[i] < 2 || (PathFinder.distance[i] == 2 && Random.Int( 3 ) > 0)) {
				if (pour( i )) GameScene.updateMap( i );
			}
		}
	}

	protected boolean pour( int cell ) {
		return setCellToWater( cell );
	}

	//부서진 장애물에서 나오는 것. 굴림과 아이템은 칸마다 던전 시드로 정해져 같은 시드면 같은 칸에서 같은 것이 나온다
	protected void dropSeeded( int cell, java.util.function.Function<Float, Item> pick ) {
		Random.pushGenerator( Dungeon.seedCurDepth() + cell * 31L );
		Item drop = pick.apply( Random.Float() );
		Random.popGenerator();
		if (drop == null) return;
		if (heldDrops > 0) {
			pendingDrops.add( new Object[]{ drop, cell } );
		} else {
			drop( drop, cell ).sprite.drop();
		}
	}

	//폭발이 이어지는 동안 부서진 장애물에서 나온 것은 폭발이 모두 끝난 뒤 떨어뜨린다.
	//연쇄 폭발(쌓인 폭탄)이 그 자리를 다시 휩쓸어도 폭발 전에 없던 물건은 휘말리지 않는다
	private int heldDrops = 0;
	private final ArrayList<Object[]> pendingDrops = new ArrayList<>();
	//폭발에 열린 상자와 해골의 물건도 같은 연쇄 폭발에는 휘말리지 않는다
	private final HashSet<Heap> sparedHeaps = new HashSet<>();

	public void holdDrops() {
		heldDrops++;
	}

	public void spareFromBlasts( Heap heap ) {
		if (heldDrops > 0) sparedHeaps.add( heap );
	}

	public boolean sparedFromBlasts( Heap heap ) {
		return sparedHeaps.contains( heap );
	}

	public void releaseDrops() {
		if (--heldDrops > 0) return;
		heldDrops = 0;
		sparedHeaps.clear();
		ArrayList<Object[]> drops = new ArrayList<>( pendingDrops );
		pendingDrops.clear();
		for (Object[] d : drops) {
			drop( (Item) d[0], (int) d[1] ).sprite.drop();
		}
		blastsSettled();
	}

	protected boolean blastsRunning() {
		return heldDrops > 0;
	}

	protected void blastsSettled() {
	}

	//공중에 떠 있으면 지나가는 칸. 바닥에서 솟은 가시는 벽과 달리 넘어갈 수 있다
	public boolean flyable( int cell ) {
		return passable[cell] || avoid[cell] || (map[cell] == Terrain.MINE_CRYSTAL && insideMap( cell ));
	}

	public void shatterSpike( int cell ) {
		if (map[cell] != Terrain.MINE_CRYSTAL) return;
		set( cell, Terrain.EMPTY, this );
		GameScene.updateMap( cell );
		if (heroFOV[cell]) {
			Splash.at( cell, 0xFFFFFF, 5 );
			Sample.INSTANCE.play( Assets.Sounds.SHATTER );
		}
	}

	//이 칸에 들어가면 몸에 붙은 불이 꺼지는지
	public boolean quenchesFire( int cell ) {
		return water[cell];
	}

	//주변 3x3의 막히지 않은 칸에 불을 붙인다
	protected void explodeInFlames( int cell ) {
		Bomb.setOff( cell, () -> {
			new Bomb.ObstacleBlast().explode( cell );
			fireAround( cell );
		} );
	}

	protected void fireAround( int cell ) {
		fireAt( cell, PathFinder.NEIGHBOURS9 );
	}

	protected void fireAt( int cell, int[] offsets ) {
		for (int i : offsets) {
			int c = cell + i;
			if (!insideMap( c ) || solid[c]) continue;
			GameScene.add( Blob.seed( c, pit[c] ? 2 : 10, Fire.class ) );
			CellEmitter.get( c ).burst( FlameParticle.FACTORY, 5 );
		}
	}

	public void destroy( int pos ) {
		//타는 소모성 함정이 먼저 타 없어져야 그 밑 바닥이 맨바닥처럼 불씨가 된다. 남는 것(마름쇠) 밑에는 불씨가 깔리지 않는다
		ScatteredTrap lying = ScatteredTrap.at( this, pos );
		if (lying != null && lying.burns()) lying.disarm();
		//if raw tile type is flammable or empty
		int terr = map[pos];
		if (obstacle( terr ) && opensBeneath( pos )) {
			set(pos, floorBeneath( pos ));
		} else if (terr == Terrain.EMPTY || terr == Terrain.EMPTY_DECO
				|| flamable[pos]) {
			//타일 위 그림 칸에는 불씨가 남지 않고 밑 바닥이 드러난다
			set(pos, keepsBare( pos ) ? floorAt( pos ) : Terrain.EMBERS);
		}
	}

	public void cleanWalls() {
		if (discoverable == null || discoverable.length != length) {
			discoverable = new boolean[length()];
		}

		for (int i=0; i < length(); i++) {
			
			boolean d = false;
			
			for (int j=0; j < PathFinder.NEIGHBOURS9.length; j++) {
				int n = i + PathFinder.NEIGHBOURS9[j];
				if (n >= 0 && n < length() && map[n] != Terrain.WALL && map[n] != Terrain.WALL_DECO) {
					d = true;
					break;
				}
			}
			
			discoverable[i] = d;
		}
	}
	
	public static void set( int cell, int terrain ){
		set( cell, terrain, Dungeon.level );
	}
	
	//설치물 칸에는 가운데 층이 없다: 물, 함정, 풀, 불씨는 설치물을 덮지 않고 그대로 둔다
	public static void set( int cell, int terrain, Level level ) {
		if (fixture( level.map[cell] ) && (middleLayer( terrain ) || trap( terrain ))) return;
		ScatteredTrap lying = ScatteredTrap.at( level, cell );
		if (lying != null && lying.keepsGround( terrain )) return;
		if (grassOrEmbers( terrain ) && !grassOrEmbers( level.map[cell] ) && level.keepsBare( cell )) return;
		int before = level.map[cell];
		if (terrain != level.map[cell]) level.runes.remove( cell, NO_RUNE );
		Painter.set(level, cell, terrain);

		if (!trap( terrain ) && (lying == null || !lying.staysOn( terrain ))) {
			if (lying != null) lying.lift( level );
			Trap real = level.traps.get( cell );
			//물에 잠긴 진짜 함정은 고장 난 흔적으로 물 밑에 남는다. 물이 마르면 바닥 위 흔적으로 드러난다.
			//망가지지 않는 함정은 물 밑에서도 그대로 작동한다
			if (terrain == Terrain.WATER && real != null && !(real instanceof ScatteredTrap)) {
				if (real.disarmedByActivation) real.active = false;
				real.visible = true;
			} else {
				level.traps.remove(cell);
			}
		}
		//물과 함정은 식물을 발동시키지 않고 덮어써 없앤다
		if ((terrain == Terrain.WATER || trap( terrain )) && level.plants.get( cell ) != null) level.uproot( cell );

		level.updateCellFlags(cell);
		if (level.map[cell] != before) level.terrainChanged( cell, before );
	}

	//층을 다 지은 뒤 칸의 지형이 바뀐 순간
	protected void terrainChanged( int cell, int before ) {
	}

	private static boolean trap( int terrain ) {
		return terrain == Terrain.TRAP || terrain == Terrain.SECRET_TRAP || terrain == Terrain.INACTIVE_TRAP;
	}

	public void updateCellFlags( int cell ){
		int terrain = map[cell];

		int flags = Terrain.flags[terrain];
		passable[cell]      = (flags & Terrain.PASSABLE) != 0;
		losBlocking[cell]   = (flags & Terrain.LOS_BLOCKING) != 0;
		flamable[cell]      = flamableAt( cell );
		secret[cell]        = (flags & Terrain.SECRET) != 0;
		solid[cell]         = (flags & Terrain.SOLID) != 0;
		avoid[cell]         = (flags & Terrain.AVOID) != 0 || workingSunkenTrap( cell );
		pit[cell]           = (flags & Terrain.PIT) != 0;
		water[cell]         = terrain == Terrain.WATER;

		for (Blob b : blobs.values()){
			b.onUpdateCellFlags(this, cell);
		}

		ScatteredTrap lying = ScatteredTrap.at( this, cell );
		if (lying != null) lying.flag( this );

		updateOpenSpace(cell);
	}
	
	public Heap drop( Item item, int cell ) {

		if (item == null || Challenges.isItemBlocked(item)){

			//더미 힙과 더미 스프라이트를 만들어 게임에 추가하지 않고 반환.
			//호출한 로직이 하려는 일(아이템 드롭 포함)을 사실상 무효로 만듦
			Heap heap = new Heap();
			ItemSprite sprite = heap.sprite = new ItemSprite();
			sprite.link(heap);
			return heap;

		}

		//아이템 층은 설치물 위다. 밟을 수 없는 설치물(연금솥) 위에는 놓이지 않고 옆 칸으로 떨어진다
		if (fixture( map[cell] ) && (Terrain.flags[map[cell]] & (Terrain.PASSABLE | Terrain.AVOID)) == 0) {
			return drop( item, besideCell( cell ) );
		}

		if (wideTransition( cell ) != null) {
			int front = frontOfWideTransition( cell );
			if (front != -1) return drop( item, front );
		}

		Heap heap = heaps.get( cell );
		if (heap == null) {
			
			heap = new Heap();
			heap.seen = Dungeon.level == this && heroFOV[cell];
			heap.pos = cell;
			heap.drop(item);
			if (map[cell] == Terrain.CHASM || (Dungeon.level != null && pit[cell])) {
				Dungeon.dropToChasm( item );
				GameScene.discard( heap );
			} else {
				heaps.put( cell, heap );
				GameScene.add( heap );
			}
			
		} else if (heap.type == Heap.Type.LOCKED_CHEST || heap.type == Heap.Type.CRYSTAL_CHEST) {

			return drop( item, besideCell( cell ) );

		} else {
			heap.drop(item);
		}
		
		if (Dungeon.level != null && VanishedDungeon.scene() instanceof GameScene) {
			pressCell( cell );
		}
		
		return heap;
	}

	//여러 칸짜리 출구나 입구. 1칸짜리 계단은 null. 구역이 넓어도 벽이 아닌 칸이 하나뿐이면(하수도 보스 출구, 열리기 전 출구) 1칸짜리다
	public LevelTransition wideTransition( int cell ) {
		Point p = cellToPoint( cell );
		for (LevelTransition t : transitions) {
			if (t.inside( p ) && openCells( t ) > 1) return t;
		}
		return null;
	}

	//여러 칸짜리 출구나 입구의 칸은 하나하나가 날아가는 것에게 벽이다. 그 칸 위에 선 채 쏘아도 다음 칸 앞에서 멈춘다
	public boolean wallToBolts( int cell ) {
		return wideTransition( cell ) != null;
	}

	private int openCells( LevelTransition t ) {
		int open = 0;
		for (int y = t.top; y <= t.bottom; y++) {
			for (int x = t.left; x <= t.right; x++) {
				if (x >= 0 && y >= 0 && x < width() && y < height() && !solid[x + y * width()]) open++;
			}
		}
		return open;
	}

	//여러 칸짜리 출구나 입구 칸에서 걸어 닿는 가장 가까운 바깥 칸. 없으면 -1
	private int frontOfWideTransition( int cell ) {
		boolean[] seen = new boolean[length()];
		ArrayList<Integer> queue = new ArrayList<>();
		queue.add( cell );
		seen[cell] = true;
		for (int i = 0; i < queue.size(); i++) {
			int c = queue.get( i );
			if (c != cell && wideTransition( c ) == null) return c;
			for (int n : PathFinder.NEIGHBOURS8) {
				int next = c + n;
				if (!insideMap( next ) || seen[next] || !passable[next] || pit[next]) continue;
				seen[next] = true;
				queue.add( next );
			}
		}
		return -1;
	}

	//영웅이 마지막으로 선 칸. 층에 들어온 뒤 아직 움직이지 않았으면 -1
	private int lastHeroPos = -1;

	//밀리거나 끌려 여러 칸짜리 출구나 입구에 들어서면 그 자리에서 넘어간다. 그러지 않으면 출구 통로를 지나 낭떠러지로 떨어지기도 한다.
	//제 발로 걸어 들어가거나, 층에 들어와 그 안에 선 채 걷는 것으로는 넘어가지 않는다
	private void crossIfPushed( Hero hero ) {
		int from = lastHeroPos;
		lastHeroPos = hero.pos;
		LevelTransition t = wideTransition( hero.pos );
		if (t == null || hero.stepping() || from == -1 || t.inside( cellToPoint( from ) )) return;
		if (hero.isAlive() && passable[hero.pos]) activateTransition( hero, t );
	}

	private int besideCell( int cell ) {
		int n;
		do {
			n = cell + PathFinder.NEIGHBOURS8[Random.Int( 8 )];
		} while (!passable[n] && !avoid[n]);
		return n;
	}

	//식물은 가운데 층이라 설치물 칸에는 자라지 않는다
	public boolean plantable( int cell ) {
		return !fixture( map[cell] ) && !pit[cell] && groundTrap( cell ) == null && ScatteredTrap.at( this, cell ) == null
				&& !keepsBare( cell );
	}

	public Plant plant( Plant.Seed seed, int pos ) {

		if (!plantable( pos )) return null;

		Plant plant = plants.get( pos );
		if (plant != null) {
			plant.wither();
		}

		if (map[pos] == Terrain.HIGH_GRASS ||
				map[pos] == Terrain.FURROWED_GRASS ||
				map[pos] == Terrain.EMPTY ||
				map[pos] == Terrain.EMBERS ||
				map[pos] == Terrain.EMPTY_DECO) {
			set(pos, Terrain.GRASS, this);
			GameScene.updateMap(pos);
		}

		//we have to get this far as grass placement has RNG implications in levelgen
		if (Dungeon.isChallenged(Challenges.NO_HERBALISM)){
			return null;
		}
		
		plant = seed.couch( pos, this );
		plants.put( pos, plant );
		
		GameScene.plantSeed( pos );

		for (Char ch : Actor.chars()){
			if (ch instanceof WandOfRegrowth.Lotus
					&& ((WandOfRegrowth.Lotus) ch).inRange(pos)
					&& Actor.findChar(pos) != null){
				plant.trigger();
				return null;
			}
		}
		
		return plant;
	}
	
	public void uproot( int pos ) {
		plants.remove(pos);
		GameScene.updateMap( pos );
	}

	//설치물 칸에는 놓지 않고 함정만 돌려준다. 진짜 함정은 물 칸을 맨바닥으로 바꾸고 놓이고, 소모성 함정은 물 위에 얹힌다
	public Trap setTrap( Trap trap, int pos ){
		if (fixture( map[pos] )) return trap;
		if (map[pos] == Terrain.WATER && !(trap instanceof ScatteredTrap)) set( pos, Terrain.EMPTY, this );
		Trap existingTrap = traps.get(pos);
		if (existingTrap != null){
			traps.remove( pos );
		}
		trap.set( pos );
		traps.put( pos, trap );
		GameScene.updateMap( pos );
		return trap;
	}

	//그 칸의 함정. 바닥에 깔린 것은 함정으로 치지 않고, 그것에 덮인 함정은 침
	public Trap groundTrap( int cell ) {
		ScatteredTrap lying = ScatteredTrap.at( this, cell );
		return lying != null ? lying.beneath() : traps.get( cell );
	}

	public void disarmTrap( int pos ) {
		set(pos, Terrain.INACTIVE_TRAP);
		GameScene.updateMap(pos);
	}

	public void discover( int cell ) {
		set( cell, Terrain.discover( map[cell] ) );
		Trap trap = groundTrap( cell );
		if (trap != null)
			trap.reveal();
		GameScene.updateMap( cell );
	}

	public ArrayList<ArrayList<Integer>> hiddenRoomEntrances(){
		return new ArrayList<>();
	}

	//장애물 칸에는 들지 않는다: 장애물 밑의 물은 층을 그릴 때만 생긴다
	public boolean setCellToWater( int cell ){
		if (!flood( cell )) return false;
		Evaporation.lay( this, cell );
		GameScene.updateMap( cell );
		return true;
	}

	//칸을 물 칸으로 만든다. 물이 마르는 층에서는 이미 물 칸이어도 새 물이 그 위를 덮어쓰므로 참이다
	protected boolean flood( int cell ){
		if (!customTilesAllowWater( cell )) return false;

		int terr = map[cell];
		//설치물 칸에는 물이 들지 않으므로 먼저 바닥으로 바꾼다
		if (terr == Terrain.EXIT && exitTakesWater( cell )) {
			set( cell, Terrain.EMPTY );
			terr = Terrain.EMPTY;
		}
		if (terr == Terrain.WATER) return hasMoltenDross();
		if (terr == Terrain.EMPTY || terr == Terrain.GRASS || carpetFloor( cell ) ||
				terr == Terrain.EMBERS || terr == Terrain.EMPTY_SP ||
				terr == Terrain.HIGH_GRASS || terr == Terrain.FURROWED_GRASS
				|| terr == Terrain.EMPTY_DECO || terr == Terrain.SECRET_TRAP
				|| terr == Terrain.TRAP || terr == Terrain.INACTIVE_TRAP){
			set(cell, Terrain.WATER);
			return true;
		}

		return false;
	}
	
	//보스층 출구 그림이 바닥으로 그린 출구 칸. 이긴 뒤에는 걸어 다니는 바닥이라 물이 든다.
	//물 칸이 되어도 내려가는 것은 칸이 아니라 출구 구역이 정한다
	protected boolean exitTakesWater( int cell ){
		return false;
	}

	private interface CustomTileRule {
		boolean allows( CustomTilemap cust, int tileX, int tileY );
	}

	private boolean customTilesAllow( int cell, CustomTileRule rule ){
		int x = cell % width(), y = cell / width();
		for (CustomTilemap cust : customTiles){
			if (x >= cust.tileX && y >= cust.tileY && x < cust.tileX + cust.tileW && y < cust.tileY + cust.tileH
					&& !rule.allows( cust, x - cust.tileX, y - cust.tileY )){
				return false;
			}
		}
		return true;
	}

	private boolean customTilesAllowWater( int cell ){
		return customTilesAllow( cell, CustomTilemap::allowWater );
	}

	//타일 위 그림이 덮은 칸이라 풀, 불씨, 식물, 함정이 생기지 않는지
	public boolean underTileArt( int cell ){
		return !customTilesAllow( cell, (cust, x, y) -> !cust.coversGround( this, x, y ) );
	}

	//지형은 장애물이 아니지만 장애물로 치는 칸(보스층 왕좌). 조사 창이 장애물처럼 특성을 보인다
	public boolean fixedObstacle( int cell ){
		return false;
	}

	//벽 윗면 줄만 보이는 벽 칸. 윗면은 바로 위 칸의 아래쪽과 이 칸의 위쪽에 걸쳐 그려진다.
	//안쪽 벽처럼 검게 덮지 않는다: 안개는 바로 위 칸을 따르고, 벽 가림판은 얹지 않는다
	public boolean ledgeWall( int cell ){
		return false;
	}

	//풀, 불씨, 식물, 함정이 생기지 않는 칸: 타일 위 그림이 덮은 칸과, 올라서면 바로 층을 옮기는 출입구 구역
	public boolean keepsBare( int cell ){
		return underTileArt( cell ) || getTransition( cell ) != null;
	}

	//물 칸은 물 밑 바닥으로 본 지형. 덧그림이 바닥 모양으로 칸 그림을 고를 때 쓰면 물이 들어도(다시 불러와도) 같은 그림을 고른다
	public int dryTerrain( int cell ){
		return map[cell] == Terrain.WATER ? floorAt( cell ) : map[cell];
	}

	public int[] dryMap(){
		int[] dry = new int[length()];
		for (int i = 0; i < dry.length; i++) dry[i] = dryTerrain( i );
		return dry;
	}

	//보스전 동안 계단을 비우는 층은 entrance()가 0이 되므로, 그동안의 자리는 싸움터 안에서 이것으로 고른다
	protected int randomFreeCell( Iterable<Integer> cells, Char ch ) {
		ArrayList<Integer> free = new ArrayList<>();
		for (int cell : cells) {
			if (passable[cell] && Actor.findChar( cell ) == null
					&& (!Char.hasProp( ch, Char.Property.LARGE ) || openSpace[cell])) {
				free.add( cell );
			}
		}
		return free.isEmpty() ? -1 : Random.element( free );
	}

	//늘 같은 칸만 주는 층이 있어, 그 칸을 쓸 수 없으면 아무리 다시 뽑아도 끝나지 않는다
	public static final int MAX_CELL_TRIES = 1000;

	public int fallCell( boolean fallIntoPit ) {
		int result;
		int tries = 0;
		do {
			result = randomRespawnCell( null );
			if (result == -1 || ++tries > MAX_CELL_TRIES) return -1;
		} while (traps.get(result) != null
				|| findMob(result) != null);
		return result;
	}
	
	private boolean obstacleEntering = false;

	//움직이는 장애물이 칸에 들어선다. 장애물이 무엇 위에 서는지의 규칙을 따른다: 식물은 발동시키지 않고 없애 밟힌 풀을 남기고,
	//함정과 소모성 함정은 숨은 것까지 발동시키며, 긴 풀과 회색 풀은 씨앗과 이슬 없이 쓰러뜨린다
	public void obstacleEnters( Char ch ){
		if (plants.get( ch.pos ) != null) uproot( ch.pos );
		obstacleEntering = true;
		try {
			occupyCell( ch );
		} finally {
			obstacleEntering = false;
		}
	}

	public void occupyCell( Char ch ){
		ScatteredTrap lying = ScatteredTrap.at( this, ch.pos );
		if (lying != null) lying.entered( ch );

		if (Blob.volumeAt(ch.pos, SacrificialFire.class) > 0 && ch.buff( SacrificialFire.Marked.class ) == null){
			if (Dungeon.level.heroFOV[ch.pos]) {
				CellEmitter.get(ch.pos).burst( SacrificialParticle.FACTORY, 5 );
			}
			Buff.prolong( ch, SacrificialFire.Marked.class, SacrificialFire.Marked.DURATION );
		}

		if (!ch.flying){

			//we call act here instead of detach in case the debuffs haven't managed to deal dmg once yet
			if (map[ch.pos] == Terrain.WATER){
				if (ch.buff(Burning.class) != null){
					ch.buff(Burning.class).act();
				}
				if (ch.buff(Ooze.class) != null){
					ch.buff(Ooze.class).act();
				}
			}

			if (ch == Dungeon.hero && EmptyArmor.Pieces.at(ch.pos)){
				EmptyArmor.Pieces.kick(ch.pos);
			}

			if (ch == Dungeon.hero && ArmorCaptain.Pieces.at(ch.pos)){
				ArmorCaptain.Pieces.kick(ch.pos);
			}

			if (pit[ch.pos]){
				if (ch == Dungeon.hero) {
					Chasm.heroFall(ch.pos);
				} else if (ch instanceof Mob) {
					Chasm.mobFall( (Mob)ch );
				}
				return;
			}
			
			//characters which are not the hero or a sheep 'soft' press cells
			pressCell( ch.pos, ch instanceof Hero || ch instanceof Sheep || obstacleEntering );
		} else {
			if (map[ch.pos] == Terrain.DOOR){
				Door.enter( ch.pos );
			}
		}

		if (ch.isAlive() && ch.aquatic() && !water[ch.pos]){
			ch.leftWater();
		}

		if (ch == Dungeon.hero) crossIfPushed( (Hero) ch );
	}
	
	//public method for forcing the hard press of a cell. e.g. when an item lands on it
	public void pressCell( int cell ){
		pressCell( cell, true );
	}
	
	//a 'soft' press ignores hidden traps
	//a 'hard' press triggers all things
	private void pressCell( int cell, boolean hard ) {

		ScatteredTrap lying = ScatteredTrap.at( this, cell );
		ScatteredTrap springing = lying != null && lying.springs() && (obstacleEntering || !lying.undisturbedBy( Actor.findChar( cell ) )) ? lying : null;
		Trap trap = springing;
		
		switch (map[cell]) {
		
		case Terrain.SECRET_TRAP:
			if (hard) {
				trap = groundTrap( cell );
				trap.announceHidden();
			}
			break;
			
		case Terrain.TRAP:
			trap = groundTrap( cell );
			break;

		case Terrain.WATER:
			Trap sunk = drownedTrap( cell );
			if (sunk != null && sunk.active) trap = sunk;
			break;
			
		case Terrain.HIGH_GRASS:
		case Terrain.FURROWED_GRASS:
			HighGrass.trample( this, cell, !obstacleEntering );
			break;
			
		case Terrain.WELL:
			WellWater.affectCell( cell );
			break;
			
		case Terrain.DOOR:
			Door.enter( cell );
			break;
		}

		TimekeepersHourglass.timeFreeze timeFreeze =
				Dungeon.hero.buff(TimekeepersHourglass.timeFreeze.class);

		Swiftthistle.TimeBubble bubble =
				Dungeon.hero.buff(Swiftthistle.TimeBubble.class);

		if (trap != null) {
			if (bubble != null){
				Sample.INSTANCE.play(Assets.Sounds.TRAP);
				discover(cell);
				bubble.setDelayedPress(cell);
				
			} else if (timeFreeze != null){
				Sample.INSTANCE.play(Assets.Sounds.TRAP);
				discover(cell);
				timeFreeze.setDelayedPress(cell);
				
			} else {
				if (Dungeon.hero.pos == cell) {
					Dungeon.hero.interrupt();
				}
				//순간이동 함정은 발동하면서 영웅을 다른 칸으로 옮긴다
				boolean heroStepped = Dungeon.hero.pos == cell;
				if (heroStepped && trap.active && trap != lying && RogueTalents.veiledStep(Dungeon.hero)) {
					Sample.INSTANCE.play(Assets.Sounds.TRAP);
					discover(cell);
					trap.disarm();
					TalentAnnounce.show(Dungeon.hero, Talent.VEILED_STEP);
				} else {
					trap.trigger();
				}

				if (heroStepped && trap.grantsHazardStack
						&& Dungeon.hero.hasTalent(Talent.QUENCHING)){
					Buff.affect(Dungeon.hero, Talent.QuenchingStacks.class).add(trap.dangerLevel);
				}

				//발동해도 꺼지지 않는 함정 위에 얹힌 것은 그 함정과 함께 밟힌다
				if (springing != null && trap != springing) springing.springAlone();

			}
		}
		
		Plant plant = plants.get( cell );
		if (plant != null) {
			if (bubble != null){
				Sample.INSTANCE.play(Assets.Sounds.TRAMPLE, 1, Random.Float( 0.96f, 1.05f ) );
				bubble.setDelayedPress(cell);

			} else if (timeFreeze != null){
				Sample.INSTANCE.play(Assets.Sounds.TRAMPLE, 1, Random.Float( 0.96f, 1.05f ) );
				timeFreeze.setDelayedPress(cell);

			} else {
				plant.trigger();

			}
		}

		if (hard && lying != null && !lying.springs() && traps.get( cell ) == lying) lying.disarm();
	}

	private static boolean[] heroMindFov;

	private static boolean[] modifiableBlocking;

	public void updateFieldOfView( Char c, boolean[] fieldOfView ) {

		int cx = c.pos % width();
		int cy = c.pos / width();
		
		boolean sighted = c.buff( Blindness.class ) == null && c.buff( Shadows.class ) == null
						&& c.isAlive();
		if (sighted) {
			boolean[] blocking = null;

			if (modifiableBlocking == null || modifiableBlocking.length != Dungeon.level.losBlocking.length){
				modifiableBlocking = new boolean[Dungeon.level.losBlocking.length];
			}

			//grass is see-through by some specific entities
			if (c instanceof YogFist.SoiledFist || c instanceof GnollGeomancer) {
				if (blocking == null) {
					System.arraycopy(Dungeon.level.losBlocking, 0, modifiableBlocking, 0, modifiableBlocking.length);
					blocking = modifiableBlocking;
				}
				for (int i = 0; i < blocking.length; i++) {
					if (blocking[i] && (Dungeon.level.map[i] == Terrain.HIGH_GRASS || Dungeon.level.map[i] == Terrain.FURROWED_GRASS)) {
						blocking[i] = false;
					}
				}
			}

			if (c.alignment != Char.Alignment.ALLY && !(c instanceof GnollGeomancer)) {
				for (Blob s : Dungeon.level.blobs.values()) {
					if (!(s instanceof SmokeScreen) || s.volume <= 0) continue;

					if (blocking == null) {
						System.arraycopy(Dungeon.level.losBlocking, 0, modifiableBlocking, 0, modifiableBlocking.length);
						blocking = modifiableBlocking;
					}
					for (int i = 0; i < blocking.length; i++){
						if (!blocking[i] && s.cur[i] > 0){
							blocking[i] = true;
						}
					}
				}
			}

			if (blocking == null){
				blocking = Dungeon.level.losBlocking;
			}

			float viewDist = c.viewDistance;
			if (c instanceof Hero){
				viewDist *= EyeOfNewt.visionRangeMultiplier();
				viewDist *= WatchmanLantern.visionRangeMultiplier();
			}
			
			ShadowCaster.castShadow( cx, cy, width(), fieldOfView, blocking, Math.round(viewDist) );
		} else {
			BArray.setFalse(fieldOfView);
		}
		
		int sense = 1;
		//Currently only the hero can get mind vision
		if (c.isAlive() && c == Dungeon.hero) {
			for (Buff b : c.buffs( MindVision.class )) {
				sense = Math.max( ((MindVision)b).distance, sense );
			}
			if (c.buff(MagicalSight.class) != null){
				sense = Math.max( MagicalSight.DISTANCE, sense );
			}
		}
		
		//uses rounding
		if (!sighted || sense > 1) {
			
			int[][] rounding = ShadowCaster.rounding;
			
			int left, right;
			int pos;
			for (int y = Math.max(0, cy - sense); y <= Math.min(height()-1, cy + sense); y++) {
				if (rounding[sense][Math.abs(cy - y)] < Math.abs(cy - y)) {
					left = cx - rounding[sense][Math.abs(cy - y)];
				} else {
					left = sense;
					while (rounding[sense][left] < rounding[sense][Math.abs(cy - y)]){
						left--;
					}
					left = cx - left;
				}
				right = Math.min(width()-1, cx + cx - left);
				left = Math.max(0, left);
				pos = left + y * width();
				System.arraycopy(discoverable, pos, fieldOfView, pos, right - left + 1);
			}
		}

		//Currently only the hero can get mind vision or awareness
		if (c.isAlive() && c == Dungeon.hero) {

			if (heroMindFov == null || heroMindFov.length != length()){
				heroMindFov = new boolean[length];
			} else {
				BArray.setFalse(heroMindFov);
			}

			Dungeon.hero.mindVisionEnemies.clear();
			if (c.buff( MindVision.class ) != null) {
				for (Mob mob : mobs) {
					if ((mob instanceof Mimic && mob.alignment == Char.Alignment.NEUTRAL && ((Mimic) mob).stealthy())
							|| !mob.canBeSensed()){
						continue;
					}
					for (int i : PathFinder.NEIGHBOURS9) {
						heroMindFov[mob.pos + i] = true;
					}
				}
			} else {

				int mindVisRange = EyeOfNewt.mindVisionRange();
				mindVisRange = Math.max(mindVisRange, RogueTalents.nightSightRange((Hero) c));
				mindVisRange = Math.max(mindVisRange, HexbladeTalents.bladesEyeRange((Hero) c));

				if (mindVisRange >= 1) {
					for (Mob mob : mobs) {
						if ((mob instanceof Mimic && mob.alignment == Char.Alignment.NEUTRAL && ((Mimic) mob).stealthy())
								|| !mob.canBeSensed()){
							continue;
						}
						int p = mob.pos;
						if (!fieldOfView[p] && distance(c.pos, p) <= mindVisRange) {
							for (int i : PathFinder.NEIGHBOURS9) {
								heroMindFov[mob.pos + i] = true;
							}
						}
					}
				}
			}
			
			if (c.buff( Awareness.class ) != null) {
				for (Heap heap : heaps.valueList()) {
					int p = heap.pos;
					for (int i : PathFinder.NEIGHBOURS9) heroMindFov[p+i] = true;
				}
			}

			for (TalismanOfForesight.CharAwareness a : c.buffs(TalismanOfForesight.CharAwareness.class)){
				Char ch = (Char) Actor.findById(a.charID);
				if (ch == null || !ch.isAlive() || !ch.canBeSensed()) {
					continue;
				}
				int p = ch.pos;
				for (int i : PathFinder.NEIGHBOURS9) heroMindFov[p+i] = true;
			}

			for (TalismanOfForesight.HeapAwareness h : c.buffs(TalismanOfForesight.HeapAwareness.class)){
				if (Dungeon.depth != h.depth || Dungeon.branch != h.branch) continue;
				for (int i : PathFinder.NEIGHBOURS9) heroMindFov[h.pos+i] = true;
			}

			if (c.buff(ElixirOfTreasureSense.TreasureSense.class) != null){
				for (Heap h : heaps.valueList()){
					for (int i : PathFinder.NEIGHBOURS9) heroMindFov[h.pos+i] = true;
				}
			}
			for (Mob m : mobs){
				if (m.buff(TrackingBomb.Tracked.class) != null){
					for (int i : PathFinder.NEIGHBOURS9) heroMindFov[m.pos+i] = true;
				}
			}


			for (Mob m : mobs){
				if (m instanceof WandOfWarding.Ward
						|| m instanceof WandOfRegrowth.Lotus){
					if (m.fieldOfView == null || m.fieldOfView.length != length()){
						m.fieldOfView = new boolean[length()];
						Dungeon.level.updateFieldOfView( m, m.fieldOfView );
					}
					BArray.or(heroMindFov, m.fieldOfView, heroMindFov);
				}
			}

			//set mind vision chars
			for (Mob mob : mobs) {
				if (heroMindFov[mob.pos] && !fieldOfView[mob.pos]){
					Dungeon.hero.mindVisionEnemies.add(mob);
				}
			}

			BArray.or(heroMindFov, fieldOfView, fieldOfView);

		}

		//층 전체를 보여주는 테스트 토글과 유령 모드. 영웅이 본 것을 계산하기 전에 여기서 처리해야 함.
		//안 그러면 힙이 본 것으로 계산되지 않음
		if (c == Dungeon.hero && Dungeon.seesEverything()) {
			java.util.Arrays.fill( fieldOfView, true );
		}

		if (c == Dungeon.hero) {
			for (Heap heap : heaps.valueList())
				if (!heap.seen && fieldOfView[heap.pos])
					heap.seen = true;
		}

	}

	public float levelExplorePercent( int depth ){
		return 0;
	}
	
	public int distance( int a, int b ) {
		int ax = a % width();
		int ay = a / width();
		int bx = b % width();
		int by = b / width();
		return Math.max( Math.abs( ax - bx ), Math.abs( ay - by ) );
	}
	
	public boolean adjacent( int a, int b ) {
		return distance( a, b ) == 1;
	}
	
	//uses pythagorean theorum for true distance, as if there was no movement grid
	public float trueDistance(int a, int b){
		int ax = a % width();
		int ay = a / width();
		int bx = b % width();
		int by = b / width();
		return (float)Math.sqrt(Math.pow(Math.abs( ax - bx ), 2) + Math.pow(Math.abs( ay - by ), 2));
	}

	public boolean allowsMining() {
		return false;
	}

	public boolean rockGivesWay() {
		return true;
	}

	public boolean veinsYieldOre() {
		return true;
	}

	//usually just if a cell is solid, but other cases exist too
	public boolean invalidHeroPos( int tile ){
		int flags = Terrain.flags[map[tile]];
		return (flags & Terrain.PASSABLE) == 0 && (flags & Terrain.AVOID) == 0;
	}

	//returns true if the input is a valid tile within the level
	public boolean insideMap( int tile ){
				//top and bottom row and beyond
		return !((tile < width || tile >= length - width) ||
				//left and right column
				(tile % width == 0 || tile % width == width-1));
	}

	public Point cellToPoint( int cell ){
		return new Point(cell % width(), cell / width());
	}

	public int pointToCell( Point p ){
		return p.x + p.y*width();
	}
	
	protected Class<?> textClass() {
		return getClass();
	}

	private String regionText( int tile, String suffix ) {
		return regionText( textClass(), tile, suffix );
	}

	//region 던전(문구 클래스)이 그 지형에 붙인 이름이나 설명. 없으면 null
	public static String regionText( Class<?> region, int tile, String suffix ) {
		String key = textKey( tile );
		if (key == null) return null;
		String text = Messages.get(region, key + suffix);
		return text.equals(Messages.NO_TEXT_FOUND) ? null : text;
	}

	//조사 창의 "부서짐", "불에 탐" 아이콘 설명에 덧붙는 이 층만의 결과. 없으면 null
	public String breakNote( int tile ) {
		return ownNote( tile, "_break" );
	}

	public String burnNote( int tile ) {
		return ownNote( tile, "_burn" );
	}

	//결과는 그 지형 이름을 정한 던전의 것만 쓴다. 이름을 따로 정한 하위 던전(물약 공방의 구리 솥)에 상위 던전(도시의 룬 비석)의 결과가 붙지 않게
	private String ownNote( int tile, String suffix ) {
		String key = textKey( tile );
		if (key == null) return null;
		for (Class<?> c = textClass(); c != null; c = c.getSuperclass()) {
			if (defines( c, key + "_name" )) return defines( c, key + suffix ) ? Messages.get( c, key + suffix ) : null;
		}
		return regionText( tile, suffix );
	}

	private static boolean defines( Class<?> c, String key ) {
		String full = c.getName().replace( "dev.catailog.vanisheddungeon.", "" ) + "." + key;
		return !Messages.get( (Class<?>) null, full ).equals( Messages.NO_TEXT_FOUND );
	}

	//덧그림 밑의 막힌 칸(CUSTOM_DECO, CUSTOM_DECO_WTR)은 지형 층이 맨바닥과 물로 그리므로 그 이름을 쓴다
	private static String textKey( int tile ) {
		switch (tile) {
			case Terrain.EMPTY:
			case Terrain.CUSTOM_DECO_EMPTY:
			case Terrain.CUSTOM_DECO:
			case Terrain.SECRET_TRAP:
				return "floor";
			case Terrain.EMPTY_SP:
				return "special_floor";
			case Terrain.EMPTY_DECO:
				return "deco_floor";
			case Terrain.EMBERS:
				return "embers";
			case Terrain.GRASS:
				return "grass";
			case Terrain.HIGH_GRASS:
				return "high_grass";
			case Terrain.FURROWED_GRASS:
				return "furrowed_grass";
			case Terrain.WATER:
			case Terrain.CUSTOM_DECO_WTR:
				return "water";
			case Terrain.CHASM:
				return "chasm";
			case Terrain.WALL:
			case Terrain.SECRET_DOOR:
				return "wall";
			case Terrain.WALL_DECO:
				return "wall_deco";
			case Terrain.BOOKSHELF:
				return "bookshelf";
			case Terrain.DOOR:
				return "door";
			case Terrain.OPEN_DOOR:
				return "open_door";
			case Terrain.LOCKED_DOOR:
			case Terrain.HERO_LKD_DR:
				return "locked_door";
			case Terrain.CRYSTAL_DOOR:
				return "crystal_door";
			case Terrain.ENTRANCE:
			case Terrain.ENTRANCE_SP:
				return "entrance";
			case Terrain.EXIT:
				return "exit";
			case Terrain.LOCKED_EXIT:
				return "locked_exit";
			case Terrain.UNLOCKED_EXIT:
				return "unlocked_exit";
			case Terrain.PEDESTAL:
				return "pedestal";
			case Terrain.BARRICADE:
				return "barricade";
			case Terrain.WELL:
				return "well";
			case Terrain.EMPTY_WELL:
				return "empty_well";
			case Terrain.ALCHEMY:
				return "alchemy";
			case Terrain.INACTIVE_TRAP:
				return "inactive_trap";
			case Terrain.STATUE:
				return "statue";
			case Terrain.STATUE_SP:
				return "statue_sp";
			case Terrain.REGION_DECO:
				return "region_deco";
			case Terrain.REGION_DECO_ALT:
				return "region_deco_alt";
			default:
				return null;
		}
	}

	//칸마다 임의로 고르는 타일 변주(0에서 99) 가운데 이 층이 정해 두는 칸
	public void arrangeVariance( byte[] variance ) {
	}

	//지형 층이 이 칸에 그릴 바닥 그림. visual은 타일 시트의 바닥 칸(대체 그림 포함)이다
	public int floorVisual( int pos, int visual ) {
		return visual;
	}

	//물 무늬를 흐름과 따로 더 옮기는 거리(픽셀, 아래로 갈수록 음수)
	public float waterDrift() {
		return 0;
	}

	public String cellName( int cell ) {
		String sign = variantText( cell, "_name" );
		return sign != null ? sign : tileName( groundTile( cell ) );
	}

	public String cellDesc( int cell ) {
		String sign = variantText( cell, "_desc" );
		if (sign != null) return sign;
		if (map[cell] == Terrain.LOCKED_DOOR && bossLocked( cell )) return bossDoorDesc();
		return tileDesc( groundTile( cell ) );
	}

	//함정은 따로 조사하므로, 함정이 놓인 칸의 지형은 그 밑의 바닥으로 설명한다
	private int groundTile( int cell ) {
		return trap( map[cell] ) && traps.get( cell ) != null ? Terrain.EMPTY : map[cell];
	}

	public String tileName( int tile ) {

		String text = regionText( tile, "_name" );
		if (text != null) return text;

		switch (tile) {
			case Terrain.CHASM:
				return Messages.get(Level.class, "chasm_name");
			case Terrain.EMPTY:
			case Terrain.EMPTY_SP:
			case Terrain.EMPTY_DECO:
			case Terrain.CUSTOM_DECO_EMPTY:
			case Terrain.CUSTOM_DECO:
			case Terrain.SECRET_TRAP:
				return Messages.get(Level.class, "floor_name");
			case Terrain.GRASS:
				return Messages.get(Level.class, "grass_name");
			case Terrain.WATER:
			case Terrain.CUSTOM_DECO_WTR:
				return Messages.get(Level.class, "water_name");
			case Terrain.WALL:
			case Terrain.WALL_DECO:
			case Terrain.SECRET_DOOR:
				return Messages.get(Level.class, "wall_name");
			case Terrain.DOOR:
				return Messages.get(Level.class, "closed_door_name");
			case Terrain.OPEN_DOOR:
				return Messages.get(Level.class, "open_door_name");
			case Terrain.ENTRANCE:
			case Terrain.ENTRANCE_SP:
				return Messages.get(Level.class, "entrace_name");
			case Terrain.EXIT:
				return Messages.get(Level.class, "exit_name");
			case Terrain.EMBERS:
				return Messages.get(Level.class, "embers_name");
			case Terrain.FURROWED_GRASS:
				return Messages.get(Level.class, "furrowed_grass_name");
			case Terrain.LOCKED_DOOR:
			case Terrain.HERO_LKD_DR:
				return Messages.get(Level.class, "locked_door_name");
			case Terrain.CRYSTAL_DOOR:
				return Messages.get(Level.class, "crystal_door_name");
			case Terrain.PEDESTAL:
				return Messages.get(Level.class, "pedestal_name");
			case Terrain.BARRICADE:
				return Messages.get(Level.class, "barricade_name");
			case Terrain.HIGH_GRASS:
				return Messages.get(Level.class, "high_grass_name");
			case Terrain.LOCKED_EXIT:
				return Messages.get(Level.class, "locked_exit_name");
			case Terrain.UNLOCKED_EXIT:
				return Messages.get(Level.class, "unlocked_exit_name");
			case Terrain.WELL:
				return Messages.get(Level.class, "well_name");
			case Terrain.EMPTY_WELL:
				return Messages.get(Level.class, "empty_well_name");
			case Terrain.STATUE:
			case Terrain.STATUE_SP:
				return Messages.get(Level.class, "statue_name");
			case Terrain.INACTIVE_TRAP:
				return Messages.get(Level.class, "inactive_trap_name");
			case Terrain.BOOKSHELF:
				return Messages.get(Level.class, "bookshelf_name");
			case Terrain.ALCHEMY:
				return Messages.get(Level.class, "alchemy_name");
			default:
				return Messages.get(Level.class, "default_name");
		}
	}
	
	public String tileDesc( int tile ) {

		String text = regionText( tile, "_desc" );
		if (text != null) return text;

		switch (tile) {
			case Terrain.CHASM:
				return Messages.get(Level.class, "chasm_desc");
			case Terrain.WATER:
			case Terrain.CUSTOM_DECO_WTR:
				return Messages.get(Level.class, "water_desc");
			case Terrain.ENTRANCE:
			case Terrain.ENTRANCE_SP:
				return Messages.get(Level.class, "entrance_desc");
			case Terrain.EXIT:
			case Terrain.UNLOCKED_EXIT:
				return Messages.get(Level.class, "exit_desc");
			case Terrain.EMBERS:
				return Messages.get(Level.class, "embers_desc");
			case Terrain.HIGH_GRASS:
			case Terrain.FURROWED_GRASS:
				return Messages.get(Level.class, "high_grass_desc");
			case Terrain.LOCKED_DOOR:
			case Terrain.HERO_LKD_DR:
				return Messages.get(Level.class, "locked_door_desc");
			case Terrain.CRYSTAL_DOOR:
				return Messages.get(Level.class, "crystal_door_desc");
			case Terrain.LOCKED_EXIT:
				return Messages.get(Level.class, "locked_exit_desc");
			case Terrain.BARRICADE:
				return Messages.get(Level.class, "barricade_desc");
			case Terrain.INACTIVE_TRAP:
				return Messages.get(Level.class, "inactive_trap_desc");
			case Terrain.STATUE:
			case Terrain.STATUE_SP:
				return Messages.get(Level.class, "statue_desc");
			case Terrain.ALCHEMY:
				return Messages.get(Level.class, "alchemy_desc");
			case Terrain.EMPTY_WELL:
				return Messages.get(Level.class, "empty_well_desc");
			default:
				return "";
		}
	}
}
