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

package dev.catailog.vanisheddungeon;

import dev.catailog.vanisheddungeon.items.bombs.Bomb;
import dev.catailog.vanisheddungeon.items.bombs.TrackingBomb;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Amok;
import dev.catailog.vanisheddungeon.actors.buffs.AscensionChallenge;
import dev.catailog.vanisheddungeon.actors.buffs.Awareness;
import dev.catailog.vanisheddungeon.actors.buffs.Light;
import dev.catailog.vanisheddungeon.actors.buffs.MagicalSight;
import dev.catailog.vanisheddungeon.actors.buffs.MindVision;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.HeroClass;
import dev.catailog.vanisheddungeon.actors.hero.GamblerTalents;
import dev.catailog.vanisheddungeon.actors.hero.GravekeeperTalents;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.actors.mobs.Mimic;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Blacksmith;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Ghost;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Imp;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Wandmaker;
import dev.catailog.vanisheddungeon.effects.Shattering;
import dev.catailog.vanisheddungeon.extras.Extras;
import dev.catailog.vanisheddungeon.items.ElementalOrb;
import dev.catailog.vanisheddungeon.items.ForgeOrb;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.trinkets.DoubleSidedAce;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.artifacts.TimekeepersHourglass;
import dev.catailog.vanisheddungeon.items.artifacts.SecondHeart;
import dev.catailog.vanisheddungeon.items.artifacts.TalismanOfForesight;
import dev.catailog.vanisheddungeon.items.potions.elixirs.ElixirOfTreasureSense;
import dev.catailog.vanisheddungeon.items.potions.Potion;
import dev.catailog.vanisheddungeon.items.potions.PotionOfExperience;
import dev.catailog.vanisheddungeon.items.quest.ThracianPickaxe;
import dev.catailog.vanisheddungeon.items.rings.Ring;
import dev.catailog.vanisheddungeon.items.scrolls.Scroll;
import dev.catailog.vanisheddungeon.items.wands.WandOfRegrowth;
import dev.catailog.vanisheddungeon.items.wands.WandOfWarding;
import dev.catailog.vanisheddungeon.items.trinkets.OldMapScrap;
import dev.catailog.vanisheddungeon.journal.Notes;
import dev.catailog.vanisheddungeon.levels.AionLevel;
import dev.catailog.vanisheddungeon.levels.AntlionBossLevel;
import dev.catailog.vanisheddungeon.levels.CavesBossLevel;
import dev.catailog.vanisheddungeon.levels.CavesLevel;
import dev.catailog.vanisheddungeon.levels.MoiraiLevel;
import dev.catailog.vanisheddungeon.levels.PandoraLevel;
import dev.catailog.vanisheddungeon.levels.PangaionLevel;
import dev.catailog.vanisheddungeon.levels.SisyphusLevel;
import dev.catailog.vanisheddungeon.levels.QuartzCavesLevel;
import dev.catailog.vanisheddungeon.levels.ResidenceLevel;
import dev.catailog.vanisheddungeon.levels.BreweryLevel;
import dev.catailog.vanisheddungeon.levels.CityBossLevel;
import dev.catailog.vanisheddungeon.levels.CoreFlameBossLevel;
import dev.catailog.vanisheddungeon.levels.CityLevel;
import dev.catailog.vanisheddungeon.levels.DeadEndLevel;
import dev.catailog.vanisheddungeon.levels.DevouredKingLastLevel;
import dev.catailog.vanisheddungeon.levels.DevouredKingLevel;
import dev.catailog.vanisheddungeon.levels.IasonLevel;
import dev.catailog.vanisheddungeon.levels.ImpShopLevel;
import dev.catailog.vanisheddungeon.levels.HallsBossLevel;
import dev.catailog.vanisheddungeon.levels.ForgeLevel;
import dev.catailog.vanisheddungeon.levels.HallsLevel;
import dev.catailog.vanisheddungeon.levels.LastLevel;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.MiningLevel;
import dev.catailog.vanisheddungeon.levels.QuartzMiningLevel;
import dev.catailog.vanisheddungeon.levels.ElementalBossLevel;
import dev.catailog.vanisheddungeon.levels.PrisonBossLevel;
import dev.catailog.vanisheddungeon.levels.PrisonGroundsLevel;
import dev.catailog.vanisheddungeon.levels.PrisonLevel;
import dev.catailog.vanisheddungeon.levels.RegularLevel;
import dev.catailog.vanisheddungeon.levels.SewerBossLevel;
import dev.catailog.vanisheddungeon.levels.SewerLevel;
import dev.catailog.vanisheddungeon.levels.VaultLevel;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.levels.rooms.secret.RatKingRoom;
import dev.catailog.vanisheddungeon.levels.rooms.secret.SecretRoom;
import dev.catailog.vanisheddungeon.levels.rooms.special.ElementalAltarRoom;
import dev.catailog.vanisheddungeon.levels.rooms.special.ForgeAltarRoom;
import dev.catailog.vanisheddungeon.levels.rooms.special.SpecialRoom;
import dev.catailog.vanisheddungeon.levels.traps.Trap;
import dev.catailog.vanisheddungeon.levels.traps.ScatteredTrap;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.replay.ReplayStage;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.ui.DungeonArea;
import dev.catailog.vanisheddungeon.ui.QuickSlotButton;
import dev.catailog.vanisheddungeon.utils.GLog;
import dev.catailog.vanisheddungeon.ui.Toolbar;
import dev.catailog.vanisheddungeon.utils.DungeonSeed;
import dev.catailog.vanisheddungeon.utils.GLogHistory;
import dev.catailog.vanisheddungeon.windows.WndResurrect;
import dev.catailog.vanisheddungeon.levels.ColosseumLevel;
import dev.catailog.vanisheddungeon.items.quest.EscapeCrystal;
import com.watabou.noosa.Game;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.SparseArray;

import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.Locale;
import java.util.TimeZone;

public class Dungeon {

	//enum of items which have limited spawns, records how many have spawned
	//could all be their own separate numbers, but this allows iterating, much nicer for bundling/initializing.
	public static enum LimitedDrops {
		//limited world drops
		STRENGTH_POTIONS,
		UPGRADE_SCROLLS,
		ARCANE_STYLI,
		ENCH_STONE,
		INT_STONE,
		TRINKET_CATA,
		LAB_ROOM, //actually a room, but logic is the same

		//Health potion sources
		//enemies
		SWARM_HP,
		NECRO_HP,
		BAT_HP,
		WARLOCK_HP,
		QUARTERMASTER_HP,
		//Demon spawners are already limited in their spawnrate, no need to limit their health drops
		//alchemy
		COOKING_HP,
		BLANDFRUIT_SEED,

		//Other limited enemy drops
		SLIME_WEP,
		SKELE_WEP,
		THEIF_MISC,
		GUARD_ARM,
		SHAMAN_WAND,
		DM200_EQUIP,
		GOLEM_EQUIP,
		EMPTY_ARMOR_ARM,
		TOME_MISC,
		DUMMY_WEP,
		BOLAS_WEP,

		//containers
		VELVET_POUCH,
		SCROLL_HOLDER,
		POTION_BANDOLIER,
		MAGICAL_HOLSTER,

		SECOND_HEART,
		ARTIFACT_TRANSMUTES,

		LORE_SEWERS,
		LORE_PRISON,
		LORE_CAVES,
		LORE_CITY,
		LORE_HALLS;

		public int count = 0;

		//for items which can only be dropped once, should directly access count otherwise.
		public boolean dropped(){
			return count != 0;
		}
		public void drop(){
			count = 1;
		}

		public static void reset(){
			for (LimitedDrops lim : values()){
				lim.count = 0;
			}
		}

		public static void store( Bundle bundle ){
			for (LimitedDrops lim : values()){
				bundle.put(lim.name(), lim.count);
			}
		}

		public static void restore( Bundle bundle ){
			for (LimitedDrops lim : values()){
				if (bundle.contains(lim.name())){
					lim.count = bundle.getInt(lim.name());
				} else {
					lim.count = 0;
				}
				
			}
		}

	}

	public static int challenges;
	public static float mobsToChampion;

	public static Hero hero;
	public static Level level;

	public static QuickSlot quickslot = new QuickSlot();
	
	public static int depth;
	//determines path the hero is on. Current uses:
	// 0 is the default path
	// 1 is for quest sub-floors
	public static int branch;

	//keeps track of what levels the game should try to load instead of creating fresh
	public static ArrayList<Integer> generatedLevels = new ArrayList<>();

	//지금 층에 머무는 것이 이 판에서 몇 번째인지와, 이번에 처음 온 층인지.
	//유물을 벗고 있거나 두고 다니는 동안에도 층을 떠났는지 알 수 있게 유물이 아니라 여기서 센다
	private static int stay;
	private static int stayFloor;
	private static boolean stayOnNewFloor;

	public static int stay(){
		return stay;
	}

	public static boolean onNewFloor(){
		return stayOnNewFloor;
	}

	//되살아나거나 이어 하거나 층이 새로 지어진 것은 떠난 것이 아니고,
	//소지품을 맡기고 들어가는 금고와 투기장은 원래 층에 머무는 것으로 친다
	public static void arrive( Level level ){
		if (level instanceof VaultLevel || level instanceof ColosseumLevel) {
			//옛 세이브를 그 안에서 이어 했으면 돌아갈 층에 머물고 있던 것이다
			if (stay == 0) stayFloor = depth;
			return;
		}
		int floor = depth + 1000*branch;
		if (floor == stayFloor) return;
		stay++;
		stayFloor = floor;
		stayOnNewFloor = level.firstVisit || TestMode.isTestFloor( level );
		if (TestMode.isTestFloor( level )) {
			SecondHeart.onNewDepth( hero, Statistics.deepestFloor );
		} else if (stayOnNewFloor && branch == 0 && depth == Statistics.deepestFloor) {
			SecondHeart.onNewDepth( hero, depth - 1 );
		}
	}

	public static ElementalOrb.Element tenthBoss;
	public static Boolean forcedWardenResidence;
	public static Boolean forcedBrewery;
	public static Boolean forcedQuartzCaves;

	public static ForgeOrb.Element twentiethBoss;

	public static int elementalAltarPos = -1;

	public static int forgeAltarPos = -1;

	public static int gold;
	public static int energy;
	
	public static HashSet<Integer> chapters;

	public static SparseArray<ArrayList<Item>> droppedItems;

	//first variable is only assigned when game is started, second is updated every time game is saved
	public static int initialVersion;
	public static int version;

	public static boolean daily;
	public static boolean dailyReplay;
	public static String customSeedText = "";
	public static long seed;
	public static long lastPlayed;

	//we initialize the seed separately so that things like interlevelscene can access it early
	public static void initSeed(){
		if (daily) {
			//Ensures that daily seeds are not in the range of user-enterable seeds
			seed = VDSettings.lastDaily() + DungeonSeed.TOTAL_SEEDS;
			DateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);
			format.setTimeZone(TimeZone.getTimeZone("UTC"));
			customSeedText = format.format(new Date(VDSettings.lastDaily()));
		} else if (!VDSettings.customSeed().isEmpty()){
			customSeedText = VDSettings.customSeed();
			seed = DungeonSeed.convertFromText(customSeedText);
		} else {
			customSeedText = "";
			seed = DungeonSeed.randomSeed();
		}
	}
	
	public static void init() {
		newRun( VDSettings.challenges(), GamesInProgress.selectedClass );
		Random.resetGenerators();

		GLogHistory.clear();
		QuickSlotButton.reset();
		Toolbar.shownSet = 0;

		depth = TestMode.startDepth();

		for (int i = hero.lvl; i < TestMode.startLevel(); i++) {
			hero.earnExp( hero.maxExp(), PotionOfExperience.class );
		}
		hero.STR = Math.max( hero.STR, TestMode.startStrength() );

		if (TestMode.grantTestItems()) {
			TestMode.grantItems( hero );
		}

		Extras.onRunStarted();
	}

	//정해 둔 시드로 판의 상태만 새로 연다. 시드 분석도 부르므로, 여기서 새 정적 값을 바꾸면 RunState도 그것을 되돌려야 한다
	public static void newRun( int challenges, HeroClass heroClass ) {

		initialVersion = version = Game.versionCode;
		Dungeon.challenges = challenges;
		mobsToChampion = 1;
		saveFailed = false;
		EscapeCrystal.forgetKeepsake();

		Actor.clear();
		Actor.resetNextID();

		//offset seed slightly to avoid output patterns
		Random.pushGenerator( seed+1 );

			Scroll.initLabels();
			Potion.initColors();
			Ring.initGems();

			SpecialRoom.initForRun();
			SecretRoom.initForRun();
			ElementalOrb.initForRun();
			ForgeOrb.initForRun();

			Generator.fullReset();

		Random.popGenerator();

		Statistics.reset();
		Notes.reset();

		quickslot = new QuickSlot();

		depth = 1;
		branch = 0;
		generatedLevels = new ArrayList<>();
		bossFloorDecks = null;
		stay = 0;
		stayFloor = -1;
		stayOnNewFloor = true;
		tenthBoss = null;
		forcedWardenResidence = null;
		forcedBrewery = null;
		forcedQuartzCaves = null;
		twentiethBoss = null;
		elementalAltarPos = -1;
		forgeAltarPos = -1;

		gold = 0;
		energy = 0;

		droppedItems = new SparseArray<>();

		LimitedDrops.reset();

		chapters = new HashSet<>();

		Ghost.Quest.reset();
		Wandmaker.Quest.reset();
		Blacksmith.Quest.reset();
		Imp.Quest.reset();

		hero = new Hero();
		hero.live();

		Badges.loadGlobal();

		heroClass.initHero( hero );
		Legacy.startRun();
		Legacy.applyToNewHero( hero );
	}

	public static boolean isChallenged( int mask ) {
		return (challenges & mask) != 0;
	}

	public static boolean levelHasBeenGenerated(int depth, int branch){
		return generatedLevels.contains(depth + 1000*branch);
	}
	
	//보스전에서 되살아나면 보스층을 다시 짓는다. 처음 지을 때의 덱으로 다시 지어야 같은 층이 나오고 뒤 층도 밀리지 않는다
	private static Bundle bossFloorDecks = null;

	private static Bundle storeDecks() {
		Bundle decks = new Bundle();
		decks.put( DEPTH, depth );
		Generator.storeInBundle( decks );
		SpecialRoom.storeRoomsInBundle( decks );
		SecretRoom.storeRoomsInBundle( decks );
		return decks;
	}

	private static void restoreDecks( Bundle decks ) {
		Generator.restoreFromBundle( decks );
		SpecialRoom.restoreRoomsFromBundle( decks );
		SecretRoom.restoreRoomsFromBundle( decks );
	}

	private static void rebuildBossFloor( Level level, Level old ) {
		Bundle decks = storeDecks();
		Bundle limitedDrops = new Bundle();
		LimitedDrops.store( limitedDrops );
		TimekeepersHourglass hourglass = hero.belongings.getItem( TimekeepersHourglass.class );
		int sandBags = hourglass == null ? 0 : hourglass.sandBags;

		restoreDecks( bossFloorDecks );
		DoubleSidedAce.placingFloor( level::create );
		restoreDecks( decks );

		//상점은 지닌 것을 보고 물건을 고르는데, 되살아난 영웅은 배낭을 잃은 채다
		if (level instanceof ImpShopLevel && old instanceof ImpShopLevel && ((ImpShopLevel) old).impShop() != null) {
			((ImpShopLevel) level).impShop().keepStock( ((ImpShopLevel) old).impShop().stock() );
			LimitedDrops.restore( limitedDrops );
			if (hourglass != null) hourglass.sandBags = sandBags;
		}
	}

	public static Level newLevel() {

		boolean rebuilt = branch == 0 && bossLevel() && levelHasBeenGenerated( depth, branch )
				&& bossFloorDecks != null && bossFloorDecks.getInt( DEPTH ) == depth;
		Level old = Dungeon.level;
		Dungeon.level = null;
		Actor.clear();
		
		Level level;
		if (branch == 0 && depth < 0) {
			level = TestMode.roomGalleryLevel();
			if (level == null) level = new DeadEndLevel();
		} else if (branch == 0) {
			switch (depth) {
				case 0:
					level = TestMode.trainingGroundsLevel();
					if (level == null) level = new DeadEndLevel();
					break;
				case 1:
				case 2:
				case 3:
				case 4:
					level = new SewerLevel();
					break;
				case 5:
					level = new SewerBossLevel();
					break;
				case 6:
				case 7:
				case 8:
				case 9:
					level = wardenResidence() ? new ResidenceLevel() : new PrisonLevel();
					break;
				case 10:
					level = tenthBossLevel();
					break;
				case 11:
				case 12:
				case 13:
				case 14:
					level = quartzCaves() ? new QuartzCavesLevel() : new CavesLevel();
					break;
				case 15:
					level = quartzCaves() ? new AntlionBossLevel() : new CavesBossLevel();
					break;
				case 16:
				case 17:
				case 18:
				case 19:
					level = brewery() ? new BreweryLevel() : new CityLevel();
					break;
				case 20:
					level = twentiethBossLevel();
					break;
				case 21:
				case 22:
				case 23:
				case 24:
					level = hallsLevel();
					break;
				case 25:
					level = furnaceRoute() ? new DevouredKingLevel() : new HallsBossLevel();
					break;
				case 26:
					level = furnaceRoute() ? new DevouredKingLastLevel() : new LastLevel();
					break;
				default:
					level = new DeadEndLevel();
			}
		} else if (branch == 1) {
			switch (depth) {
				case 0:
					level = new IasonLevel();
					break;
				case 11:
				case 12:
				case 13:
				case 14:
					level = Blacksmith.Quest.quartz() ? new QuartzMiningLevel() : new MiningLevel();
					break;
				case 16:
				case 17:
				case 18:
				case 19:
					level = new VaultLevel();
					break;
				default:
					level = new DeadEndLevel();
			}
		} else if (branch == SisyphusLevel.BRANCH) {
			level = new SisyphusLevel();
		} else if (branch == PangaionLevel.BRANCH) {
			level = new PangaionLevel();
		} else if (branch == ColosseumLevel.BRANCH) {
			level = new ColosseumLevel();
		} else if (branch == MoiraiLevel.BRANCH) {
			level = new MoiraiLevel();
		} else if (branch == AionLevel.BRANCH) {
			level = new AionLevel();
		} else if (branch == PandoraLevel.BRANCH) {
			level = new PandoraLevel();
		} else if (branch == TestMode.TEST_BRANCH) {
			level = TestMode.testRoomLevel();
			if (level == null) level = new DeadEndLevel();
		} else {
			level = new DeadEndLevel();
		}

		//dead end levels (and vault levels for now!) get cleared, don't count as generated
		if (!(level instanceof DeadEndLevel || TestMode.isTestFloor(level))){
			//깊이 값이 0에서 999 또는 -500에서 499 같은 범위 안이라고 가정
			if (!generatedLevels.contains(depth + 1000*branch)) {
				generatedLevels.add(depth + 1000 * branch);
				level.firstVisit = true;
			}

			if (depth > Statistics.deepestFloor && branch == 0) {
				Statistics.deepestFloor = depth;

			}
		}

		if (rebuilt) {
			rebuildBossFloor( level, old );
		} else {
			if (branch == 0 && bossLevel()) bossFloorDecks = storeDecks();
			DoubleSidedAce.placingFloor( level::create );
		}

		return level;
	}

	private static Level tenthBossLevel() {
		if (tenthBoss == null) {
			tenthBoss = resolveTenthBoss();
		}
		if (tenthBoss.isShinobi()) {
			ElementalBossLevel level = new ElementalBossLevel();
			level.setElement( tenthBoss );
			return level;
		}
		return new PrisonBossLevel();
	}

	public static boolean wardenResidence() {
		if (forcedWardenResidence != null) return forcedWardenResidence;
		Random.pushGenerator( seedForDepth( 6, 0 ) );
			boolean residence = Random.Int( 2 ) == 0;
		Random.popGenerator();
		return residence;
	}

	public static boolean brewery() {
		if (forcedBrewery != null) return forcedBrewery;
		Random.pushGenerator( seedForDepth( 16, 0 ) );
			boolean brewery = Random.Int( 2 ) == 0;
		Random.popGenerator();
		return brewery;
	}

	public static boolean quartzCaves() {
		if (forcedQuartzCaves != null) return forcedQuartzCaves;
		Random.pushGenerator( seedForDepth( 11, 0 ) );
			boolean quartz = Random.Int( 2 ) == 0;
		Random.popGenerator();
		return quartz;
	}

	//9층과 19층에서는 곡옥(오브)을 지니지 않으면 보스층으로 내려가지 못한다. 보스가 정해진 뒤에는 막지 않는다
	public static boolean bossDescentBlocked() {
		if (hero == null || branch != 0) return false;
		if (depth == 9) return tenthBoss == null && hero.belongings.getItem( ElementalOrb.class ) == null;
		if (depth == 19) return twentiethBoss == null && hero.belongings.getItem( ForgeOrb.class ) == null;
		return false;
	}

	public static String bossDescentBlockedMessage() {
		return Messages.get( depth == 9 ? ElementalOrb.class : ForgeOrb.class, "descent_blocked" );
	}

	private static ElementalOrb.Element resolveTenthBoss() {
		if (hero != null) {
			ElementalOrb orb = hero.belongings.getItem( ElementalOrb.class );
			if (orb != null) {
				boolean fated = orb.element == null;
				if (fated) orb.resolveSeeded();
				consumeOrb( orb, fated, orb.element == ElementalOrb.Element.EMBER );
				return orb.element;
			}
		}
		return ElementalOrb.dungeonBossElement();
	}

	private static boolean furnaceRoute() {
		if (twentiethBoss == null) {
			twentiethBoss = resolveTwentiethBoss();
		}
		return twentiethBoss.isAlternateBoss();
	}

	private static Level twentiethBossLevel() {
		return furnaceRoute() ? new CoreFlameBossLevel() : new CityBossLevel();
	}

	private static Level hallsLevel() {
		return furnaceRoute() ? new ForgeLevel() : new HallsLevel();
	}

	private static ForgeOrb.Element resolveTwentiethBoss() {
		if (hero != null) {
			ForgeOrb orb = hero.belongings.getItem( ForgeOrb.class );
			if (orb != null) {
				boolean fated = orb.element == null;
				if (fated) orb.resolveSeeded();
				consumeOrb( orb, fated, orb.element == ForgeOrb.Element.EMBER );
				return orb.element;
			}
		}
		return ForgeOrb.dormantElement();
	}

	//층을 만드는 중이라 아직 화면이 없어, 연출과 로그는 도착한 화면에서 보여 준다
	private static void consumeOrb( Item orb, boolean fated, boolean ember ) {
		orb.detachAll( hero.belongings.backpack );
		GameScene.noteOnArrival( Messages.get( orb, fated ? "consumed_fated" : "consumed", orb.name() ) );
		GameScene.effectOnArrival( () -> Shattering.show( hero, orb, ember ) );
	}

	public static void resetLevel() {
		
		Actor.clear();
		
		level.reset();
		switchLevel( level, level.entrance() );
	}

	public static long seedCurDepth(){
		return seedForDepth(depth, branch);
	}

	public static long seedForDepth(int depth, int branch){
		int lookAhead = depth;
		lookAhead += 30*branch; //Assumes depth is always 1-30, and branch is always 0 or higher

		Random.pushGenerator( seed );

			for (int i = 0; i < lookAhead; i ++) {
				Random.Long(); //we don't care about these values, just need to go through them
			}
			long result = Random.Long();

		Random.popGenerator();
		return result;
	}
	
	public static boolean shopOnLevel() {
		return depth == 6 || depth == 11 || depth == 16;
	}
	
	public static boolean bossLevel() {
		return bossLevel( depth );
	}
	
	public static boolean bossLevel( int depth ) {
		return depth == 5 || depth == 10 || depth == 15 || depth == 20 || depth == 25;
	}

	//그림과 연출이 지역을 고를 때 쓰는 깊이와 갈래. 지역과 번호가 맞지 않는 테스트 층에서만 depth, branch와 다르다
	public static int regionDepth() {
		return regionDepth( depth );
	}

	public static int regionDepth( int depth ) {
		return TestMode.regionDepth( depth );
	}

	public static int regionBranch() {
		return TestMode.regionBranch( depth, branch );
	}

	//value used for scaling of damage values and other effects.
	//is usually the dungeon depth, but can be set to 26 when ascending
	public static int scalingDepth(){
		if (Dungeon.hero != null && Dungeon.hero.buff(AscensionChallenge.class) != null){
			return 26;
		} else {
			return depth;
		}
	}

	//갈래 층(퀘스트 광산과 금고, 투기장, 숨겨진 보스)은 한 번 나오면 다른 층에서 되돌아갈 수 없다
	public static boolean canReturnTo( int branch ){
		return branch == 0;
	}

	public static boolean interfloorTeleportAllowed(){
		if (Dungeon.level.locked
				|| Dungeon.level instanceof MiningLevel || Dungeon.level instanceof VaultLevel
				|| Dungeon.level instanceof ColosseumLevel || Dungeon.level instanceof PandoraLevel){
			return false;
		}
		return true;
	}
	
	public static void switchLevel( final Level level, int pos ) {

		//Position of -2 specifically means trying to place the hero the exit
		if (pos == -2){
			LevelTransition t = level.getTransition(LevelTransition.Type.REGULAR_EXIT);
			if (t != null) pos = t.cell();
		}

		//영웅이 맵 밖에 있거나(주로 pos = -1) 잘못된 지형에 있으면 입구에 놓음
		// 광산 층은 그게 정상이라 예외
		if (pos < 0 || pos >= level.length() || level.invalidHeroPos(pos)){
			pos = level.getTransition(null).cell();
		}
		
		PathFinder.setMapSize(level.width(), level.height());

		ThracianPickaxe.onLevelSwitched( Dungeon.level, level, hero );
		
		Dungeon.level = level;
		arrive( level );
		hero.pos = pos;
		//보스가 영웅의 첫 턴보다 먼저 영웅의 시야를 읽을 수 있다
		hero.fieldOfView = level.heroFOV;

		EscapeCrystal.onLevelSwitched( level, pos );
		GamblerTalents.onLevelSwitched( level );

		if (hero.buff(AscensionChallenge.class) != null){
			hero.buff(AscensionChallenge.class).onLevelSwitch();
		}

		Mob.restoreAllies( level, pos );

		Actor.init();

		level.addRespawner();
		
		for(Mob m : level.mobs){
			if (m.pos == hero.pos && !Char.hasProp(m, Char.Property.IMMOVABLE)){
				//displace mob
				for(int i : PathFinder.NEIGHBOURS8){
					if (Actor.findChar(m.pos+i) == null && level.passable[m.pos + i]){
						m.pos += i;
						break;
					}
				}
			}
		}
		
		Light light = hero.buff( Light.class );
		hero.viewDistance = light == null ? level.viewDistance : Math.max( Light.DISTANCE, level.viewDistance );
		
		hero.curAction = hero.lastAction = null;

		restoreAltarOrb( false );

		Talent.onLevelEnter(hero);
		OldMapScrap.onLevelEnter(level);
		RatKingRoom.onLevelEnter(level);
		Legacy.onLevelEnter(level);
		level.firstVisit = false;

		observe();
		trySaveAll();
	}

	//보스가 정해지면 곡옥과 오브는 쓰인 것이라 다시 놓지 않는다
	public static void restoreAltarOrb( boolean announce ) {
		if (branch != 0) return;
		if (depth == 9 && level instanceof PrisonGroundsLevel && tenthBoss == null) {
			ElementalAltarRoom.ensureOrbPresent( level, announce );
		} else if (depth == 19 && level instanceof CityLevel && twentiethBoss == null) {
			ForgeAltarRoom.ensureOrbPresent( level, announce );
		}
	}

	public static void dropToChasm( Item item ) {
		if (item instanceof ElementalOrb
				&& level instanceof PrisonGroundsLevel
				&& elementalAltarPos >= 0 && elementalAltarPos < level.length()
				&& !level.solid[elementalAltarPos]) {
			level.drop( item, elementalAltarPos );
			GLog.i( GLog.ITEM | GLog.DUNGEON, Messages.get( ElementalOrb.class, "returned" ) );
			return;
		}
		if (item instanceof ForgeOrb
				&& level instanceof CityLevel
				&& forgeAltarPos >= 0 && forgeAltarPos < level.length()
				&& !level.solid[forgeAltarPos]) {
			level.drop( item, forgeAltarPos );
			GLog.i( GLog.ITEM | GLog.DUNGEON, Messages.get( ForgeOrb.class, "returned" ) );
			return;
		}

		int depth = Dungeon.depth + 1;
		ArrayList<Item> dropped = Dungeon.droppedItems.get( depth );
		if (dropped == null) {
			Dungeon.droppedItems.put( depth, dropped = new ArrayList<>() );
		}
		dropped.add( item );
	}

	public static boolean posNeeded() {
		//2 POS each floor set
		int posLeftThisSet = 2 - (LimitedDrops.STRENGTH_POTIONS.count - (depth / 5) * 2);
		if (posLeftThisSet <= 0) return false;

		int floorThisSet = (depth % 5);

		//pos drops every two floors, (numbers 1-2, and 3-4) with a 50% chance for the earlier one each time.
		int targetPOSLeft = 2 - floorThisSet/2;
		if (floorThisSet % 2 == 1 && Random.Int(2) == 0) targetPOSLeft --;

		if (targetPOSLeft < posLeftThisSet) return true;
		else return false;

	}
	
	public static boolean souNeeded() {
		int souLeftThisSet;
		//3 SOU each floor set
		souLeftThisSet = 3 - (LimitedDrops.UPGRADE_SCROLLS.count - (depth / 5) * 3);
		if (souLeftThisSet <= 0) return false;

		int floorThisSet = (depth % 5);
		//chance is floors left / scrolls left
		return Random.Int(5 - floorThisSet) < souLeftThisSet;
	}
	
	public static boolean asNeeded() {
		//1 AS each floor set
		int asLeftThisSet = 1 - (LimitedDrops.ARCANE_STYLI.count - (depth / 5));
		if (asLeftThisSet <= 0) return false;

		int floorThisSet = (depth % 5);
		//chance is floors left / scrolls left
		return Random.Int(5 - floorThisSet) < asLeftThisSet;
	}

	public static boolean enchStoneNeeded(){
		//1 enchantment stone, spawns on chapter 2 or 3
		if (!LimitedDrops.ENCH_STONE.dropped()){
			int region = 1+depth/5;
			if (region > 1){
				int floorsVisited = depth - 5;
				if (floorsVisited > 4) floorsVisited--; //skip floor 10
				return Random.Int(9-floorsVisited) == 0; //1/8 chance each floor
			}
		}
		return false;
	}

	public static boolean intStoneNeeded(){
		//one stone on floors 1-3
		return depth < 5 && !LimitedDrops.INT_STONE.dropped() && Random.Int(4-depth) == 0;
	}

	public static boolean trinketCataNeeded(){
		//one trinket catalyst on floors 1-3
		return depth < 5 && !LimitedDrops.TRINKET_CATA.dropped() && Random.Int(4-depth) == 0;
	}

	public static boolean labRoomNeeded(){
		//one laboratory each floor set, in floor 3 or 4, 1/2 chance each floor
		int region = 1+depth/5;
		if (region > LimitedDrops.LAB_ROOM.count){
			int floorThisRegion = depth%5;
			if (floorThisRegion >= 4 || (floorThisRegion == 3 && Random.Int(2) == 0)){
				return true;
			}
		}
		return false;
	}

	private static final String INIT_VER	= "init_ver";
	public  static final String VERSION		= "version";
	private static final String SEED		= "seed";
	private static final String AREA		= "dungeon_area";
	private static final String CUSTOM_SEED	= "custom_seed";
	private static final String DAILY	    = "daily";
	private static final String DAILY_REPLAY= "daily_replay";
	private static final String LAST_PLAYED = "last_played";
	private static final String CHALLENGES	= "challenges";
	private static final String MOBS_TO_CHAMPION	= "mobs_to_champion";
	private static final String HERO		= "hero";
	private static final String DEPTH		= "depth";
	private static final String BRANCH		= "branch";
	private static final String GENERATED_LEVELS    = "generated_levels";
	private static final String BOSS_FLOOR_DECKS = "boss_floor_decks";
	private static final String STAY		= "stay";
	private static final String STAY_FLOOR	= "stay_floor";
	private static final String STAY_ON_NEW_FLOOR	= "stay_on_new_floor";
	private static final String TENTH_BOSS  = "tenth_boss";
	private static final String FORCED_RESIDENCE = "forced_residence";
	private static final String FORCED_BREWERY = "forced_brewery";
	private static final String FORCED_QUARTZ_CAVES = "forced_quartz_caves";
	private static final String TWENTIETH_BOSS = "twentieth_boss";
	private static final String ALTAR_POS   = "elemental_altar_pos";
	private static final String FORGE_ALTAR_POS = "forge_altar_pos";
	private static final String GOLD		= "gold";
	private static final String ENERGY		= "energy";
	private static final String DROPPED     = "dropped%d";
	private static final String PORTED      = "ported%d";
	private static final String LEVEL		= "level";
	private static final String LIMDROPS    = "limited_drops";
	private static final String CHAPTERS	= "chapters";
	private static final String QUESTS		= "quests";
	
	private static Bundle gameBundle() {
		Bundle bundle = new Bundle();

		bundle.put( INIT_VER, initialVersion );
		bundle.put( VERSION, version = Game.versionCode );
		bundle.put( SEED, seed );
		bundle.put( AREA, DungeonArea.at( regionDepth( depth ) ).name() );
		bundle.put( CUSTOM_SEED, customSeedText );
		bundle.put( DAILY, daily );
		bundle.put( DAILY_REPLAY, dailyReplay );
		bundle.put( LAST_PLAYED, lastPlayed = Game.realTime);
		bundle.put( CHALLENGES, challenges );
		bundle.put( MOBS_TO_CHAMPION, mobsToChampion );
		bundle.put( HERO, hero );
		bundle.put( DEPTH, depth );
		bundle.put( BRANCH, branch );
		if (tenthBoss != null) bundle.put( TENTH_BOSS, tenthBoss.name() );
		if (forcedWardenResidence != null) bundle.put( FORCED_RESIDENCE, forcedWardenResidence );
		if (forcedBrewery != null) bundle.put( FORCED_BREWERY, forcedBrewery );
		if (forcedQuartzCaves != null) bundle.put( FORCED_QUARTZ_CAVES, forcedQuartzCaves );
		if (twentiethBoss != null) bundle.put( TWENTIETH_BOSS, twentiethBoss.name() );
		bundle.put( ALTAR_POS, elementalAltarPos );
		bundle.put( FORGE_ALTAR_POS, forgeAltarPos );

		bundle.put( GOLD, gold );
		GLogHistory.storeInBundle( bundle );
		bundle.put( ENERGY, energy );

		for (int d : droppedItems.keyArray()) {
			bundle.put(Messages.format(DROPPED, d), droppedItems.get(d));
		}

		quickslot.storePlaceholders( bundle );

		Bundle limDrops = new Bundle();
		LimitedDrops.store( limDrops );
		bundle.put ( LIMDROPS, limDrops );
		
		int count = 0;
		int ids[] = new int[chapters.size()];
		for (Integer id : chapters) {
			ids[count++] = id;
		}
		bundle.put( CHAPTERS, ids );
		
		Bundle quests = new Bundle();
		Ghost		.Quest.storeInBundle( quests );
		Wandmaker	.Quest.storeInBundle( quests );
		Blacksmith	.Quest.storeInBundle( quests );
		Imp			.Quest.storeInBundle( quests );
		bundle.put( QUESTS, quests );
		
		SpecialRoom.storeRoomsInBundle( bundle );
		SecretRoom.storeRoomsInBundle( bundle );
		ElementalOrb.storeMappingInBundle( bundle );
		ForgeOrb.storeMappingInBundle( bundle );
		
		Statistics.storeInBundle( bundle );
		Legacy.storeRun( bundle );
		Notes.storeInBundle( bundle );
		Generator.storeInBundle( bundle );

		int[] bundleArr = new int[generatedLevels.size()];
		for (int i = 0; i < generatedLevels.size(); i++){
			bundleArr[i] = generatedLevels.get(i);
		}
		bundle.put( GENERATED_LEVELS, bundleArr);
		if (bossFloorDecks != null) bundle.put( BOSS_FLOOR_DECKS, bossFloorDecks );
		bundle.put( STAY, stay );
		bundle.put( STAY_FLOOR, stayFloor );
		bundle.put( STAY_ON_NEW_FLOOR, stayOnNewFloor );
		
		Scroll.save( bundle );
		Potion.save( bundle );
		Ring.save( bundle );

		Actor.storeNextID( bundle );
		
		Extras.storeRun( bundle );

		return bundle;
	}

	public static void saveGame( int save ) {
		try {
			FileUtils.bundleToFile( GamesInProgress.gameFile(save), gameBundle() );
			Extras.onRunSaved();
		} catch (IOException e) {
			GamesInProgress.setUnknown( save );
			saveFailed = true;
			VanishedDungeon.reportException(e);
		}
	}
	
	private static Bundle levelBundle() {
		Bundle bundle = new Bundle();
		bundle.put( LEVEL, level );
		return bundle;
	}

	public static void saveLevel( int save ) throws IOException {
		FileUtils.bundleToFile( GamesInProgress.depthFile( save, depth, branch ), levelBundle() );
	}
	
	//기록이 보이지 않는 화면에서도 저장하므로, 던전 화면(GameScene)이 보일 때 알리고 지운다
	public static boolean saveFailed;

	//저장 공간이 모자라도 판은 이어진다. 떠나는 층은 마지막으로 저장된 모습으로 남는다
	public static boolean trySaveAll() {
		boolean failedBefore = saveFailed;
		saveFailed = false;
		try {
			saveAll();
		} catch (IOException e) {
			saveFailed = true;
			VanishedDungeon.reportException( e );
		}
		boolean saved = !saveFailed;
		saveFailed |= failedBefore;
		return saved;
	}

	public static void saveAll() throws IOException {
		if (spectating()) return;
		Bomb.resolveChain();
		if (hero != null && (hero.isAlive() || WndResurrect.instance != null)) {
			
			Actor.fixTime();
			updateLevelExplored();
			//판과 층 가운데 하나만 저장되면, 이어 할 때 줍거나 내려놓은 아이템이 사라지거나 두 개가 된다.
			//새 층이면 다시 지은 층에서 이미 놓은 것으로 센 아이템과 의뢰 인물도 빠진다
			int save = GamesInProgress.curSlot;
			Bundle floor = levelBundle();
			Bundle game = gameBundle();
			try {
				FileUtils.bundlesToFiles(
						new String[]{ GamesInProgress.depthFile( save, depth, branch ), GamesInProgress.gameFile( save ) },
						new Bundle[]{ floor, game } );
			} catch (IOException e) {
				GamesInProgress.setUnknown( save );
				throw e;
			}
			Extras.onRunSaved();

			GamesInProgress.set( save );

		}
	}
	
	public static void loadGame( int save ) throws IOException {
		loadGame( save, true );
	}
	
	public static void loadGame( int save, boolean fullLoad ) throws IOException {

		saveFailed = false;
		EscapeCrystal.forgetKeepsake();

		Bundle bundle = FileUtils.bundleFromFile( GamesInProgress.gameFile( save ) );

		initialVersion = bundle.getInt( INIT_VER );
		version = bundle.getInt( VERSION );

		seed = bundle.contains( SEED ) ? bundle.getLong( SEED ) : DungeonSeed.randomSeed();
		customSeedText = bundle.getString( CUSTOM_SEED );
		daily = bundle.getBoolean( DAILY );
		dailyReplay = bundle.getBoolean( DAILY_REPLAY );

		Actor.clear();
		Actor.restoreNextID( bundle );

		quickslot.reset();
		QuickSlotButton.reset();
		Toolbar.shownSet = 0;

		Dungeon.challenges = bundle.getInt( CHALLENGES );
		Dungeon.mobsToChampion = bundle.getFloat( MOBS_TO_CHAMPION );
		
		Dungeon.level = null;
		Dungeon.depth = -1;
		
		Scroll.restore( bundle );
		Potion.restore( bundle );
		Ring.restore( bundle );

		quickslot.restorePlaceholders( bundle );
		
		if (fullLoad) {
			
			LimitedDrops.restore( bundle.getBundle(LIMDROPS) );

			chapters = new HashSet<>();
			int ids[] = bundle.getIntArray( CHAPTERS );
			if (ids != null) {
				for (int id : ids) {
					chapters.add( id );
				}
			}
			
			Bundle quests = bundle.getBundle( QUESTS );
			if (!quests.isNull()) {
				Ghost.Quest.restoreFromBundle( quests );
				Wandmaker.Quest.restoreFromBundle( quests );
				Blacksmith.Quest.restoreFromBundle( quests );
				Imp.Quest.restoreFromBundle( quests );
			} else {
				Ghost.Quest.reset();
				Wandmaker.Quest.reset();
				Blacksmith.Quest.reset();
				Imp.Quest.reset();
			}
			
			SpecialRoom.restoreRoomsFromBundle(bundle);
			SecretRoom.restoreRoomsFromBundle(bundle);

			generatedLevels.clear();
			for (int i : bundle.getIntArray(GENERATED_LEVELS)){
				generatedLevels.add(i);
			}
			bossFloorDecks = bundle.contains( BOSS_FLOOR_DECKS ) ? bundle.getBundle( BOSS_FLOOR_DECKS ) : null;
			//1.0.6까지의 세이브에는 없어, 이어 한 층을 처음 온 층으로 보고 0부터 센다
			boolean counted = bundle.contains( STAY );
			stay = counted ? bundle.getInt( STAY ) : 0;
			stayFloor = counted ? bundle.getInt( STAY_FLOOR ) : bundle.getInt( DEPTH ) + 1000*bundle.getInt( BRANCH );
			stayOnNewFloor = !counted || bundle.getBoolean( STAY_ON_NEW_FLOOR );

			droppedItems = new SparseArray<>();
			for (int i=1; i <= 26; i++) {

				//dropped items
				ArrayList<Item> items = new ArrayList<>();
				if (bundle.contains(Messages.format( DROPPED, i )))
					for (Bundlable b : bundle.getCollection( Messages.format( DROPPED, i ) ) ) {
						items.add( (Item)b );
					}
				if (!items.isEmpty()) {
					droppedItems.put( i, items );
				}

			}
		}
		
		Badges.loadGlobal();
		
		Notes.restoreFromBundle( bundle );
		
		hero = null;
		hero = (Hero)bundle.get( HERO );
		quickslot.clearPagesCutSince( bundle );
		
		depth = bundle.getInt( DEPTH );
		branch = bundle.getInt( BRANCH );
		forcedWardenResidence = bundle.contains( FORCED_RESIDENCE ) ? (Boolean) bundle.getBoolean( FORCED_RESIDENCE ) : null;
		forcedBrewery = bundle.contains( FORCED_BREWERY ) ? (Boolean) bundle.getBoolean( FORCED_BREWERY ) : null;
		forcedQuartzCaves = bundle.contains( FORCED_QUARTZ_CAVES ) ? (Boolean) bundle.getBoolean( FORCED_QUARTZ_CAVES ) : null;
		tenthBoss = bundle.contains( TENTH_BOSS )
				? ElementalOrb.Element.valueOf( bundle.getString( TENTH_BOSS ) ) : null;
		twentiethBoss = bundle.contains( TWENTIETH_BOSS )
				? ForgeOrb.Element.valueOf( bundle.getString( TWENTIETH_BOSS ) ) : null;
		elementalAltarPos = bundle.contains( ALTAR_POS ) ? bundle.getInt( ALTAR_POS ) : -1;
		forgeAltarPos = bundle.contains( FORGE_ALTAR_POS ) ? bundle.getInt( FORGE_ALTAR_POS ) : -1;
		ElementalOrb.restoreMappingFromBundle( bundle );
		ForgeOrb.restoreMappingFromBundle( bundle );

		gold = bundle.getInt( GOLD );
		GLogHistory.restoreFromBundle( bundle );
		energy = bundle.getInt( ENERGY );

		Statistics.restoreFromBundle( bundle );
		Legacy.restoreRun( bundle );
		Generator.restoreFromBundle( bundle );
		Extras.restoreRun( bundle );

	}
	
	public static Level loadLevel( int save ) throws IOException {
		
		Dungeon.level = null;
		Actor.clear();

		return readLevel( save, depth, branch );
	}

	public static Level readLevel( int save, int depth, int branch ) throws IOException {
		Bundle bundle = FileUtils.bundleFromFile( GamesInProgress.depthFile( save, depth, branch ));

		Level level = (Level)bundle.get( LEVEL );

		if (level == null){
			throw new IOException();
		} else {
			return level;
		}
	}
	
	public static void deleteGame( int save, boolean deleteLevels ) {

		if (deleteLevels) deleteLevels( save );

		FileUtils.overwriteFile(GamesInProgress.gameFile(save), 1);
		
		GamesInProgress.delete( save );

		//판을 지워 저장 공간이 생겼을 수 있다
		Legacy.saveIfNeeded();
		Rankings.INSTANCE.saveIfNeeded();
	}

	public static void deleteLevels( int save ) {
		String folder = GamesInProgress.gameFolder(save);
		for (String file : FileUtils.filesInDir(folder)){
			if (file.contains("depth")){
				FileUtils.deleteFile(folder + "/" + file);
			}
		}
	}
	
	public static void preview( GamesInProgress.Info info, Bundle bundle ) {
		info.depth = bundle.getInt( DEPTH );
		info.version = bundle.getInt( VERSION );
		info.challenges = bundle.getInt( CHALLENGES );
		info.seed = bundle.getLong( SEED );
		if (bundle.contains( AREA )) {
			try {
				info.area = DungeonArea.valueOf( bundle.getString( AREA ) );
			} catch (IllegalArgumentException e) {
				info.area = null;
			}
		}
		info.customSeed = bundle.getString( CUSTOM_SEED );
		info.daily = bundle.getBoolean( DAILY );
		info.dailyReplay = bundle.getBoolean( DAILY_REPLAY );
		info.lastPlayed = bundle.getLong( LAST_PLAYED );

		Hero.preview( info, bundle.getBundle( HERO ) );
		Statistics.preview( info, bundle );
	}
	
	public static void fail( Object cause ) {
		if (WndResurrect.instance == null) {
			updateLevelExplored();
			Statistics.gameWon = false;
			Rankings.takeBackStoredItems();
			Legacy.onDefeat();
			Rankings.INSTANCE.submit( false, cause );
			//센 횟수는 저장을 미루므로 여기서 써 봐야 정말 못 쓰는지 알 수 있다
			Legacy.saveIfNeeded();
			//저장 공간이 모자라 기록을 쓰지 못했으면 유령 모드가 볼 층보다 기록을 남긴다
			if (Rankings.INSTANCE.unsaved() || Legacy.unsaved()) {
				deleteLevels( GamesInProgress.curSlot );
				Legacy.saveIfNeeded();
				Rankings.INSTANCE.saveIfNeeded();
			}
		}
	}
	
	public static void win( Object cause ) {

		updateLevelExplored();
		Statistics.gameWon = true;

		hero.belongings.identify();

		Badges.validateFirstClear();
		Legacy.onClear();

		Rankings.INSTANCE.submit( true, cause );
	}

	public static void updateLevelExplored(){
		if (branch == 0 && level instanceof RegularLevel && !Dungeon.bossLevel()){
			Statistics.floorsExplored.put( depth, level.levelExplorePercent(depth));
		}
	}

	//default to recomputing based on max hero vision, in case vision just shrank/grew
	public static void observe(){
		int dist = Math.max(Dungeon.hero.viewDistance, 8);
		dist += GravekeeperTalents.viewBonus(Dungeon.hero);

		if (Dungeon.hero.buff(MagicalSight.class) != null){
			dist = Math.max( dist, MagicalSight.DISTANCE );
		}

		observe( dist+1 );
	}
	
	public static void updateHeroFov() {
		int baseView = hero.viewDistance;
		hero.viewDistance += GravekeeperTalents.viewBonus(hero);
		level.updateFieldOfView(hero, level.heroFOV);
		hero.viewDistance = baseView;
	}

	//쓰러진 뒤 던전을 둘러보거나 기록을 다시 보는 중. 이때는 저장, 배지, 도감, 문서가 바뀌면 안 된다
	public static boolean spectating() {
		return GhostMode.active() || ReplayStage.active();
	}

	public static boolean seesEverything() {
		return TestMode.seeEverything() || GhostMode.active();
	}

	private static int lastObservedDist = 0;

	public static void observe( int dist ) {

		if (level == null) {
			return;
		}
		
		updateHeroFov();

		if (seesEverything()) {
			java.util.Arrays.fill( level.heroFOV, true );
			dist = Math.max( level.width(), level.height() );
		}

		//방금 시야 안이던 칸이 빠질 수 있고(영혼 시야 축소) 그 칸의 안개도 다시 그려야 함
		//그래서 처리 범위는 이전 시야와 현재 시야 중 큰 쪽
		int seenBefore = lastObservedDist;
		lastObservedDist = dist;
		dist = Math.max( dist, seenBefore );

		int x = hero.pos % level.width();
		int y = hero.pos / level.width();

		int l = Math.max( 0, x - dist );
		int r = Math.min( x + dist, level.width() - 1 );
		int t = Math.max( 0, y - dist );
		int b = Math.min( y + dist, level.height() - 1 );
	
		int width = r - l + 1;
		int height = b - t + 1;
		
		int pos = l + t * level.width();
	
		for (int i = t; i <= b; i++) {
			BArray.or( level.visited, level.heroFOV, pos, width, level.visited );
			pos+=level.width();
		}

		//always visit adjacent tiles, even if they aren't seen
		for (int i : PathFinder.NEIGHBOURS9){
			level.visited[hero.pos+i] = true;
		}
	
		GameScene.updateFog(l, t, width, height);

		if (hero.buff(MindVision.class) != null){
			for (Mob m : level.mobs.toArray(new Mob[0])){
				if (m instanceof Mimic && m.alignment == Char.Alignment.NEUTRAL && ((Mimic) m).stealthy()){
					continue;
				}
				if (!m.canBeSensed()){
					continue;
				}

				BArray.or( level.visited, level.heroFOV, m.pos - 1 - level.width(), 3, level.visited );
				BArray.or( level.visited, level.heroFOV, m.pos - 1, 3, level.visited );
				BArray.or( level.visited, level.heroFOV, m.pos - 1 + level.width(), 3, level.visited );
				//updates adjacent cells too
				GameScene.updateFog(m.pos, 2);
			}
		}

		for (Mob m : level.mobs.toArray(new Mob[0])){
			if (m.buff(TrackingBomb.Tracked.class) == null) continue;
			BArray.or( level.visited, level.heroFOV, m.pos - 1 - level.width(), 3, level.visited );
			BArray.or( level.visited, level.heroFOV, m.pos - 1, 3, level.visited );
			BArray.or( level.visited, level.heroFOV, m.pos - 1 + level.width(), 3, level.visited );
			GameScene.updateFog(m.pos, 2);
		}

		if (hero.buff(Awareness.class) != null){
			for (Heap h : level.heaps.valueList()){
				BArray.or( level.visited, level.heroFOV, h.pos - 1 - level.width(), 3, level.visited );
				BArray.or( level.visited, level.heroFOV, h.pos - 1, 3, level.visited );
				BArray.or( level.visited, level.heroFOV, h.pos - 1 + level.width(), 3, level.visited );
				GameScene.updateFog(h.pos, 2);
			}
		}

		for (TalismanOfForesight.CharAwareness c : hero.buffs(TalismanOfForesight.CharAwareness.class)){
			Char ch = (Char) Actor.findById(c.charID);
			if (ch == null || !ch.isAlive() || !ch.canBeSensed()) continue;
			BArray.or( level.visited, level.heroFOV, ch.pos - 1 - level.width(), 3, level.visited );
			BArray.or( level.visited, level.heroFOV, ch.pos - 1, 3, level.visited );
			BArray.or( level.visited, level.heroFOV, ch.pos - 1 + level.width(), 3, level.visited );
			GameScene.updateFog(ch.pos, 2);
		}

		for (TalismanOfForesight.HeapAwareness h : hero.buffs(TalismanOfForesight.HeapAwareness.class)){
			if (Dungeon.depth != h.depth || Dungeon.branch != h.branch) continue;
			BArray.or( level.visited, level.heroFOV, h.pos - 1 - level.width(), 3, level.visited );
			BArray.or( level.visited, level.heroFOV, h.pos - 1, 3, level.visited );
			BArray.or( level.visited, level.heroFOV, h.pos - 1 + level.width(), 3, level.visited );
			GameScene.updateFog(h.pos, 2);
		}

		if (hero.buff(ElixirOfTreasureSense.TreasureSense.class) != null){
			for (Heap h : level.heaps.valueList()){
				BArray.or( level.visited, level.heroFOV, h.pos - 1 - level.width(), 3, level.visited );
				BArray.or( level.visited, level.heroFOV, h.pos - 1, 3, level.visited );
				BArray.or( level.visited, level.heroFOV, h.pos - 1 + level.width(), 3, level.visited );
				GameScene.updateFog(h.pos, 2);
			}
		}

		for (Char ch : Actor.chars()){
			if (ch instanceof WandOfWarding.Ward
					|| ch instanceof WandOfRegrowth.Lotus){
				x = ch.pos % level.width();
				y = ch.pos / level.width();

				//left, right, top, bottom
				dist = ch.viewDistance+1;
				l = Math.max( 0, x - dist );
				r = Math.min( x + dist, level.width() - 1 );
				t = Math.max( 0, y - dist );
				b = Math.min( y + dist, level.height() - 1 );

				width = r - l + 1;
				height = b - t + 1;

				pos = l + t * level.width();

				for (int i = t; i <= b; i++) {
					BArray.or( level.visited, level.heroFOV, pos, width, level.visited );
					pos+=level.width();
				}
				GameScene.updateFog(ch.pos, dist);
			}
		}

		GameScene.afterObserve();
	}

	//we store this to avoid having to re-allocate the array with each pathfind
	private static boolean[] passable;

	private static void setupPassable(){
		if (passable == null || passable.length != Dungeon.level.length())
			passable = new boolean[Dungeon.level.length()];
		else
			BArray.setFalse(passable);
	}

	public static boolean[] findPassable(Char ch, boolean[] pass, boolean[] vis, boolean chars){
		return findPassable(ch, pass, vis, chars, chars);
	}

	public static boolean[] findPassable(Char ch, boolean[] pass, boolean[] vis, boolean chars, boolean considerLarge){
		setupPassable();
		if (ch.flying) {
			for (int i = 0; i < passable.length; i++) passable[i] = pass[i] || (!level.passable[i] && level.flyable( i ));
		} else if (ch.buff( Amok.class ) != null) {
			BArray.or( pass, Dungeon.level.avoid, passable );
		} else {
			System.arraycopy( pass, 0, passable, 0, Dungeon.level.length() );
		}

		if (considerLarge && Char.hasProp(ch, Char.Property.LARGE)){
			BArray.and( passable, Dungeon.level.openSpace, passable );
		}

		ch.modifyPassable(passable);
		if (ch == hero) dev.catailog.vanisheddungeon.actors.mobs.Aion.avoidRocks( passable );

		if (chars) {
			for (Char c : Actor.chars()) {
				if (vis[c.pos] && !(ch == hero && c.stealthedFromHero())) {
					passable[c.pos] = false;
				}
			}
		}

		return passable;
	}

	public static PathFinder.Path findPath(Char ch, int to, boolean[] pass, boolean[] vis, boolean chars) {

		boolean[] passable = findPassable(ch, pass, vis, chars);
		if (closeScattered( ch, to, passable )) {
			PathFinder.Path around = PathFinder.find( ch.pos, to, passable );
			if (around != null) return around;
			passable = findPassable(ch, pass, vis, chars);
		}
		return PathFinder.find( ch.pos, to, passable );

	}
	
	public static int findStep(Char ch, int to, boolean[] pass, boolean[] visible, boolean chars ) {

		if (Dungeon.level.adjacent( ch.pos, to )) {
			return Actor.findChar( to ) == null && pass[to] ? to : -1;
		}

		boolean[] passable = findPassable(ch, pass, visible, chars);
		if (closeScattered( ch, to, passable )) {
			int around = PathFinder.getStep( ch.pos, to, passable );
			if (around != -1) return around;
			passable = findPassable(ch, pass, visible, chars);
		}
		return PathFinder.getStep( ch.pos, to, passable );

	}

	//소모성 함정을 피하는 것의 길에서 그 칸들을 막는다. 하나라도 막았으면 true.
	//막은 채로 길이 없으면 막지 않고 다시 찾아야 한다. 안 그러면 함정으로 통로를 막아 적을 세워 둘 수 있다
	private static boolean closeScattered( Char ch, int to, boolean[] passable ) {
		boolean closed = false;
		for (Trap trap : level.traps.valueList()) {
			if (trap.pos != to && passable[trap.pos] && trap instanceof ScatteredTrap && ((ScatteredTrap) trap).avoidedBy( ch )) {
				passable[trap.pos] = false;
				closed = true;
			}
		}
		return closed;
	}

	public static int flee( Char ch, int from, boolean[] pass, boolean[] visible, boolean chars ) {
		boolean[] passable = findPassable(ch, pass, visible, false, true);
		if (closeScattered( ch, -1, passable )) {
			int around = stepBack( ch, from, passable, chars );
			if (around != -1) return around;
			passable = findPassable(ch, pass, visible, false, true);
		}
		return stepBack( ch, from, passable, chars );
	}

	private static int stepBack( Char ch, int from, boolean[] passable, boolean chars ) {
		passable[ch.pos] = true;

		//chars affected by terror have a shorter lookahead and can't approach the fear source
		boolean canApproachFromPos = !ch.isAfraid();
		int step = PathFinder.getStepBack( ch.pos, from, canApproachFromPos ? 8 : 4, passable, canApproachFromPos );

		//only consider chars impassable if our retreat step runs into them
		while (step != -1 && Actor.findChar(step) != null && chars){
			passable[step] = false;
			step = PathFinder.getStepBack( ch.pos, from, canApproachFromPos ? 8 : 4, passable, canApproachFromPos );
		}
		return step;

	}

}
