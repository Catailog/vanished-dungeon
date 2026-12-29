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

import dev.catailog.vanisheddungeon.actors.mobs.npcs.GorgonMerchant;
import dev.catailog.vanisheddungeon.actors.mobs.Smintheus;
import dev.catailog.vanisheddungeon.actors.mobs.Sisyphus;
import dev.catailog.vanisheddungeon.actors.mobs.Moirai;
import dev.catailog.vanisheddungeon.actors.mobs.Aion;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.items.scrolls.exotic.ScrollOfPassage;
import dev.catailog.vanisheddungeon.actors.hero.HeroClass;
import dev.catailog.vanisheddungeon.actors.hero.HeroUnlock;
import dev.catailog.vanisheddungeon.actors.mobs.Iason;
import dev.catailog.vanisheddungeon.extras.Extras;
import dev.catailog.vanisheddungeon.items.Ankh;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.Waterskin;
import dev.catailog.vanisheddungeon.items.food.Food;
import dev.catailog.vanisheddungeon.items.potions.PotionOfHealing;
import dev.catailog.vanisheddungeon.items.potions.PotionOfStrength;
import dev.catailog.vanisheddungeon.items.quest.DarkGold;
import dev.catailog.vanisheddungeon.items.quest.QuartzOre;
import dev.catailog.vanisheddungeon.items.rings.Ring;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfUpgrade;
import dev.catailog.vanisheddungeon.items.weapon.missiles.ThrowingStone;
import dev.catailog.vanisheddungeon.journal.Bestiary;
import dev.catailog.vanisheddungeon.journal.Document;
import dev.catailog.vanisheddungeon.journal.Journal;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;

import java.io.IOException;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;

public class Legacy {

	//탈출 보상: (CLEAR_BASE + 처치한 숨겨진 보스마다 (HIDDEN_BOSS_REWARD + 보스 보너스)) * (1 + 도전마다 CHALLENGE_BONUS)
	//여기에 가진 치유 물약과 앙크 몫을 배율 없이 더함
	public static final int CLEAR_BASE          = 10;
	public static final int HIDDEN_BOSS_REWARD  = 5;
	public static final float CHALLENGE_BONUS   = 0.5f;
	public static final int HEALING_POTIONS_PER_OBOL = 3;
	//물약을 끝없이 모으는 방법이 있어도 한 판에서 얻는 몫은 여기까지다
	public static final int MAX_HEALING_POTION_OBOLS = 10;
	public static final int ANKH_REWARD         = 1;

	public static final int FIRST_CLEAR_REWARD  = 10;
	public static final int FIRST_BOSS_REWARD   = 10;

	public static final int HEALTH_PER_LEVEL    = 1;
	public static final int GOLD_PER_LEVEL      = 50;
	public static final int BOSS_BONUS_AMOUNT   = 2;
	public static final int STRENGTH_PER_LEVEL  = 1;
	public static final int ORE_PER_LEVEL       = 10;
	public static final int ORE_DEPTH           = 11;
	public static final int IASON_KILLS_PER_LEVEL = 2;
	public static final int AION_TURNS_PER_LEVEL  = 200;
	public static final int CROWN_GOLD_PER_LEVEL  = 500;
	//부적을 얻기 전에 쓰러졌을 때 처치한 층의 보스마다
	public static final int BOSS_DEFEAT_REWARD    = 1;

	public enum Category {
		HERO,
		SUPPLIES,
		KNOWLEDGE,
		TRINKET,
		REWARD,
		HIDDEN_BOSS;

		public String title() {
			return Messages.get( Legacy.class, "category_" + name() );
		}
	}

	//유산 창은 이 순서대로, 묶음마다 제목을 달아 보여 줌
	public enum Upgrade {
		HEALTH          ( Category.HERO, 15, 20, 30, 45, 60 ),
		START_STRENGTH  ( Category.HERO, 120 ),
		START_ARMOR     ( Category.HERO, 120 ),
		REVIVE          ( Category.HERO, 500 ),

		START_GOLD      ( Category.SUPPLIES, 5, 10, 15 ),
		START_POTION    ( Category.SUPPLIES, 10, 20, 40 ),
		START_SCROLL    ( Category.SUPPLIES, 10, 20, 40 ),
		START_SEED      ( Category.SUPPLIES, 10, 20, 40 ),
		START_FOOD      ( Category.SUPPLIES, 10, 20 ),
		START_DEW       ( Category.SUPPLIES, 10, 20, 30 ),
		START_ENERGY    ( Category.SUPPLIES, 20, 30, 50 ),
		START_MISSILE   ( Category.SUPPLIES, 40 ),
		QUEST_ORE       ( Category.SUPPLIES, 60, 100, 150 ),
		PASSAGE         ( Category.SUPPLIES, 100, 200, 300 ),

		KNOW_POTION     ( Category.KNOWLEDGE, 15, 30, 50 ),
		KNOW_SCROLL     ( Category.KNOWLEDGE, 15, 30, 50 ),
		KNOW_RING       ( Category.KNOWLEDGE, 15, 30, 50 ),
		RAT_KING_ROOM   ( Category.KNOWLEDGE, 100 ),

		TRINKET_REROLL  ( Category.TRINKET, 50, 100 ),
		TRINKET_CHOICE  ( Category.TRINKET, 80 ),

		BOSS_BONUS      ( Category.REWARD, 100 ),

		GORGON_FLOOR    ( Category.HIDDEN_BOSS, GorgonMerchant.class, 200 ),
		AION_TURNS      ( Category.HIDDEN_BOSS, Aion.class, 150, 250, 350 ),
		IASON_KILLS     ( Category.HIDDEN_BOSS, Iason.class, 150, 250, 350 ),
		SMINTHEUS_PRICE ( Category.HIDDEN_BOSS, Smintheus.class, 100, 200, 300 ),
		SISYPHUS_CLIMB  ( Category.HIDDEN_BOSS, Sisyphus.class, 150, 300 ),
		MOIRAI_FLOOR    ( Category.HIDDEN_BOSS, Moirai.class, 200 );

		public final Category category;
		private final int[] prices;
		private final Class<?> boss;

		Upgrade( Category category, int... prices ) {
			this( category, null, prices );
		}

		Upgrade( Category category, Class<?> boss, int... prices ) {
			this.category = category;
			this.boss = boss;
			this.prices = prices;
		}

		public int maxLevel() {
			return prices.length;
		}

		//숨겨진 보스의 조건을 낮추는 유산은 그 보스를 처치해 본 뒤에야 나타난다
		public boolean available() {
			return boss == null || level( this ) > 0 || hasSlainHiddenBoss( boss );
		}

		public int price( int level ) {
			return prices[level - 1];
		}

		public int value( int level ) {
			switch (this) {
				case HEALTH:         return level * HEALTH_PER_LEVEL;
				case START_GOLD:     return level * GOLD_PER_LEVEL;
				case BOSS_BONUS:     return level * BOSS_BONUS_AMOUNT;
				case START_STRENGTH: return level * STRENGTH_PER_LEVEL;
				case QUEST_ORE:      return level * ORE_PER_LEVEL;
				case IASON_KILLS:    return level * IASON_KILLS_PER_LEVEL;
				case AION_TURNS:     return level * AION_TURNS_PER_LEVEL;
				case SMINTHEUS_PRICE: return level * CROWN_GOLD_PER_LEVEL;
				default:             return level;
			}
		}

		public String title() {
			return Messages.get( Legacy.class, name() + ".title" );
		}

		//단계가 하나뿐인 유산은 단계 줄 없이 수치까지 이 설명에 담는다
		public String desc() {
			if (maxLevel() == 1) return Messages.get( Legacy.class, name() + ".desc", value( 1 ) );
			return Messages.get( Legacy.class, name() + ".desc" );
		}

		public String levelDesc( int level ) {
			return Messages.get( Legacy.class, name() + ".level", value( level ) );
		}

		public String desc( int level ) {
			if (maxLevel() == 1) return desc();
			return desc() + "\n\n" + Messages.get( Legacy.class, "level_line", level, levelDesc( level ) );
		}
	}

	//한 판에서 받는 오볼의 출처. 판의 점수는 이 항목들의 합(runObols)
	public enum Reward {
		ESCAPE,
		HIDDEN_BOSSES,
		CHALLENGES,
		HEALING_POTIONS,
		ANKHS;

		public String title() {
			return Messages.get( Legacy.class, "reward_" + name() );
		}
	}

	public static int hiddenBossReward( int bossBonusLevel ) {
		return HIDDEN_BOSS_REWARD + Upgrade.BOSS_BONUS.value( bossBonusLevel );
	}

	public static EnumMap<Reward, Integer> clearReward( int hiddenBossesSlain, int challenges, int bossBonusLevel, int healingPotions, int ankhs ) {
		int bosses = hiddenBossReward( bossBonusLevel ) * hiddenBossesSlain;
		int beforeChallenges = CLEAR_BASE + bosses;

		EnumMap<Reward, Integer> reward = new EnumMap<>( Reward.class );
		reward.put( Reward.ESCAPE, CLEAR_BASE );
		reward.put( Reward.HIDDEN_BOSSES, bosses );
		reward.put( Reward.CHALLENGES, Math.round( beforeChallenges * (1 + CHALLENGE_BONUS * challenges) ) - beforeChallenges );
		reward.put( Reward.HEALING_POTIONS, Math.min( healingPotions / HEALING_POTIONS_PER_OBOL, MAX_HEALING_POTION_OBOLS ) );
		reward.put( Reward.ANKHS, ankhs * ANKH_REWARD );
		return reward;
	}

	public static int sum( Map<Reward, Integer> rewards ) {
		int total = 0;
		for (int amount : rewards.values()) total += amount;
		return total;
	}

	public static int runObols() {
		return sum( Statistics.obolRewards );
	}

	//이 런이 obol을 주는지. 직접 입력한 시드나 일일 시드 런은 안 줌. 던전을 미리 알 수 있어서
	public static boolean paysObols() {
		return Dungeon.customSeedText.isEmpty() && !Dungeon.daily && !Dungeon.dailyReplay;
	}

	//지금 던전을 탈출하면 받을 것
	private static EnumMap<Reward, Integer> rewardNow() {
		Hero hero = Dungeon.hero;
		return clearReward( Statistics.hiddenBossesSlain.size(), Integer.bitCount( Dungeon.challenges ),
				active( Upgrade.BOSS_BONUS ), heldCount( hero, PotionOfHealing.class ), heldCount( hero, Ankh.class ) );
	}

	//부적을 얻은 뒤에 쓰러지면 탈출했으면 받았을 것의 절반, 그 전이면 처치한 층의 보스마다 조금씩 준다. 순위의 점수에는 넣지 않는다
	public static void onDefeat() {
		if (!paysObols() || Statistics.defeatObols > 0) return;
		int amount = Statistics.amuletObtained ? sum( rewardNow() ) / 2 : Statistics.floorBossesSlain * BOSS_DEFEAT_REWARD;
		if (amount == 0) return;
		Statistics.defeatObols = amount;
		load();
		Extras.onObolsEarned( amount );
		addObols( amount );
	}

	public static void onClear() {
		EnumMap<Reward, Integer> reward = rewardNow();
		for (Reward r : reward.keySet()) earn( r, reward.get( r ) );
	}

	private static int heldCount( Hero hero, Class<? extends Item> kind ) {
		int count = 0;
		for (Item item : hero.belongings.getAllItems( kind )) count += item.quantity();
		return count;
	}

	public static void onHiddenBossSlain( Class<?> boss ) {
		String id = boss.getSimpleName();
		if (!Statistics.hiddenBossesSlain.contains( id )) Statistics.hiddenBossesSlain.add( id );

		load();
		if (paysObols() && firstKills.add( id )) {
			earnBadgeReward( bossReward( id ), FIRST_BOSS_REWARD );
		}
	}

	//한 번만 주는 보상의 이름
	public static final String FIRST_CLEAR = "first_clear";

	public static String bossReward( String boss ) {
		return "boss_" + boss;
	}

	public static String escapeRules( int bossBonusLevel ) {
		return Messages.get( Legacy.class, "escape_rules", CLEAR_BASE, hiddenBossReward( bossBonusLevel ),
				Math.round( CHALLENGE_BONUS * 100 ), HEALING_POTIONS_PER_OBOL, MAX_HEALING_POTION_OBOLS, ANKH_REWARD );
	}

	//부적을 얻기 전에 쓰러졌을 때의 보상까지 적은 것
	public static String rewardRules( int bossBonusLevel ) {
		return escapeRules( bossBonusLevel ) + "\n" + Messages.get( Legacy.class, "early_defeat_rule", BOSS_DEFEAT_REWARD );
	}

	public static void onFloorBossSlain() {
		if (Dungeon.bossLevel() && Dungeon.branch == 0 && !Statistics.amuletObtained) {
			Statistics.floorBossesSlain = Dungeon.depth / 5;
		}
	}

	public static void onHiddenBossMet( Class<?> boss ) {
		load();
		if (metBosses.add( boss.getSimpleName() )) save();
		Bestiary.setSeen( boss );
	}

	public static boolean hasSlainHiddenBoss( Class<?> boss ) {
		load();
		return firstKills.contains( boss.getSimpleName() );
	}

	public static boolean hasMetHiddenBoss( Class<?> boss ) {
		load();
		String id = boss.getSimpleName();
		return metBosses.contains( id ) || firstKills.contains( id );
	}

	public static void applyToNewHero( Hero hero ) {
		int health = Upgrade.HEALTH.value( active( Upgrade.HEALTH ) );
		if (health > 0) {
			hero.HTBoost += health;
			hero.updateHT( true );
		}

		hero.STR += Upgrade.START_STRENGTH.value( active( Upgrade.START_STRENGTH ) );
		Dungeon.gold += Upgrade.START_GOLD.value( active( Upgrade.START_GOLD ) );

		Dungeon.energy += Upgrade.START_ENERGY.value( active( Upgrade.START_ENERGY ) );

		if (hero.belongings.armor != null) {
			for (int i = 0; i < Upgrade.START_ARMOR.value( active( Upgrade.START_ARMOR ) ); i++) {
				hero.belongings.armor.upgrade();
			}
		}

		Waterskin waterskin = hero.belongings.getItem( Waterskin.class );
		if (waterskin != null) waterskin.fill( Upgrade.START_DEW.value( active( Upgrade.START_DEW ) ) );

		if (active( Upgrade.START_MISSILE ) > 0) {
			new ThrowingStone().identify().collect();
		}

		int rations = Upgrade.START_FOOD.value( active( Upgrade.START_FOOD ) );
		if (rations > 0) {
			Item food = new Food().quantity( rations );
			if (!Challenges.isItemBlocked( food )) food.collect();
		}

		giveRandom( Generator.Category.POTION, Upgrade.START_POTION.value( active( Upgrade.START_POTION ) ), PotionOfStrength.class, 1 );
		giveRandom( Generator.Category.SCROLL, Upgrade.START_SCROLL.value( active( Upgrade.START_SCROLL ) ), ScrollOfUpgrade.class, 2 );
		giveRandom( Generator.Category.SEED, Upgrade.START_SEED.value( active( Upgrade.START_SEED ) ), null, 3 );

		identifyRandom( Generator.Category.POTION, Upgrade.KNOW_POTION.value( active( Upgrade.KNOW_POTION ) ), PotionOfStrength.class, 4 );
		identifyRandom( Generator.Category.SCROLL, Upgrade.KNOW_SCROLL.value( active( Upgrade.KNOW_SCROLL ) ), ScrollOfUpgrade.class, 5 );
		identifyRandom( Generator.Category.RING, Upgrade.KNOW_RING.value( active( Upgrade.KNOW_RING ) ), null, 6 );
	}

	public static void onLevelEnter( Level level ) {
		int amount = Upgrade.QUEST_ORE.value( active( Upgrade.QUEST_ORE ) );
		if (amount == 0 || Dungeon.depth != ORE_DEPTH || Dungeon.branch != 0
				|| !level.firstVisit || Statistics.legacyOreGiven) return;
		Statistics.legacyOreGiven = true;

		//의뢰는 더 깊은 층에서 정해지므로 의뢰 종류가 아니라 동굴 종류를 보고 고른다
		Item ore = Dungeon.quartzCaves() ? new QuartzOre() : new DarkGold();
		ore.quantity( amount );
		String name = ore.name();
		boolean collected = ore.collectOrDrop();
		GameScene.noteOnArrival( Messages.get( Legacy.class, collected ? "given" : "given_dropped", name, amount ) );
	}

	public static void onAmuletTaken() {
		int amount = Upgrade.PASSAGE.value( active( Upgrade.PASSAGE ) );
		Item scrolls = new ScrollOfPassage().quantity( amount );
		if (amount == 0 || Challenges.isItemBlocked( scrolls )) return;

		scrolls.identify();
		String name = scrolls.name();
		boolean collected = scrolls.collectOrDrop();
		//부적을 주우면 곧바로 다른 화면으로 넘어간다
		GameScene.noteOnArrival( Messages.get( Legacy.class, collected ? "given" : "given_dropped", name, amount ) );
	}

	public static boolean canRevive() {
		return active( Upgrade.REVIVE ) > 0 && !Statistics.legacyReviveUsed;
	}

	//미감정, 던전 시드로 뽑음. 던전의 어떤 덱도 소모하지 않게 기본 확률을 쓰고
	//시작 선물이 아닌 banned 아이템은 절대 안 나옴
	private static void giveRandom( Generator.Category category, int count, Class<? extends Item> banned, int salt ) {
		if (count <= 0) return;

		Random.pushGenerator( Dungeon.seed + SEED_SALT * salt );
		try {
			for (int i = 0; i < count; i++) {
				Item item = null;
				for (int tries = 0; tries < MAX_TRIES; tries++) {
					Item drawn = Generator.randomUsingDefaults( category );
					if ((banned != null && banned.isInstance( drawn )) || Challenges.isItemBlocked( drawn )) continue;
					item = drawn;
					break;
				}
				//종류 전체를 금지하는 결투가 있으면 줄 게 없음
				if (item != null) item.collect();
			}
		} finally {
			Random.popGenerator();
		}
	}

	private static void identifyRandom( Generator.Category category, int count, Class<? extends Item> banned, int salt ) {
		if (count <= 0) return;

		ArrayList<Item> unknown = new ArrayList<>();
		for (Class<?> cls : category.classes) {
			if (cls == banned) continue;
			Item item = (Item) Reflection.newInstance( cls );
			if (item == null || typeKnown( item ) || Challenges.isItemBlocked( item )) continue;
			unknown.add( item );
		}

		Random.pushGenerator( Dungeon.seed + SEED_SALT * salt );
		try {
			Random.shuffle( unknown );
		} finally {
			Random.popGenerator();
		}

		for (int i = 0; i < count && i < unknown.size(); i++) {
			unknown.get( i ).identify();
		}
	}

	//반지의 isIdentified()는 그 반지 하나의 강화 수치까지 알아야 참이라 종류만 아는지는 따로 봄
	private static boolean typeKnown( Item item ) {
		return item instanceof Ring ? ((Ring) item).isKnown() : item.isIdentified();
	}

	private static final long SEED_SALT = 7919L;
	private static final int MAX_TRIES  = 100;

	public static final String LEGACY_FILE = "legacy.dat";
	private static final String OBOLS       = "obols";
	private static final String FIRST_KILLS = "first_kills";
	private static final String MET_BOSSES  = "met_bosses";
	private static final String HEROES      = "heroes";
	private static final String SEEN_HEROES = "seen_heroes";
	private static final String TALLIES     = "tallies";
	private static final String TURNED_OFF  = "turned_off";

	private static int obols = 0;
	private static final EnumMap<Upgrade, Integer> levels = new EnumMap<>( Upgrade.class );
	private static boolean turnedOff = false;
	private static final HashSet<String> firstKills = new HashSet<>();
	private static final HashSet<String> metBosses = new HashSet<>();
	//오볼로 해금한 영웅의 이름. 다른 방법으로 열린 영웅은 넣지 않는다
	private static final HashSet<String> heroes = new HashSet<>();
	//횟수를 채워 저절로 열린 것을 영웅 선택 화면에서 이미 본 영웅의 이름
	private static final HashSet<String> seenHeroes = new HashSet<>();
	private static final EnumMap<Tally, Integer> tallies = new EnumMap<>( Tally.class );
	private static boolean loaded = false;

	public static void restore( Bundle bundle ) {
		obols = bundle.getInt( OBOLS );
		levels.clear();
		for (Upgrade upgrade : Upgrade.values()) {
			int level = bundle.getInt( upgrade.name() );
			if (level > 0) levels.put( upgrade, Math.min( level, upgrade.maxLevel() ) );
		}
		turnedOff = bundle.getBoolean( TURNED_OFF );
		firstKills.clear();
		if (bundle.contains( FIRST_KILLS )) {
			for (String id : bundle.getStringArray( FIRST_KILLS )) firstKills.add( id );
		}
		metBosses.clear();
		if (bundle.contains( MET_BOSSES )) {
			for (String id : bundle.getStringArray( MET_BOSSES )) metBosses.add( id );
		}
		heroes.clear();
		if (bundle.contains( HEROES )) {
			for (String id : bundle.getStringArray( HEROES )) heroes.add( id );
		}
		seenHeroes.clear();
		if (bundle.contains( SEEN_HEROES )) {
			for (String id : bundle.getStringArray( SEEN_HEROES )) seenHeroes.add( id );
		}
		tallies.clear();
		if (bundle.contains( TALLIES )) {
			Bundle counted = bundle.getBundle( TALLIES );
			for (Tally t : Tally.values()) {
				if (counted.contains( t.name() )) tallies.put( t, counted.getInt( t.name() ) );
			}
		}
		Extras.restoreLegacy( bundle );
		loaded = true;
	}

	public static void store( Bundle bundle ) {
		bundle.put( OBOLS, obols );
		for (Upgrade upgrade : Upgrade.values()) {
			if (levels.containsKey( upgrade )) bundle.put( upgrade.name(), levels.get( upgrade ) );
		}
		bundle.put( TURNED_OFF, turnedOff );
		bundle.put( FIRST_KILLS, firstKills.toArray( new String[0] ) );
		bundle.put( MET_BOSSES, metBosses.toArray( new String[0] ) );
		if (!heroes.isEmpty()) bundle.put( HEROES, heroes.toArray( new String[0] ) );
		if (!seenHeroes.isEmpty()) bundle.put( SEEN_HEROES, seenHeroes.toArray( new String[0] ) );
		if (!tallies.isEmpty()) {
			Bundle counted = new Bundle();
			for (Tally t : tallies.keySet()) counted.put( t.name(), tallies.get( t ) );
			bundle.put( TALLIES, counted );
		}
		Extras.storeLegacy( bundle );
	}

	public static void load() {
		if (loaded) return;
		try {
			restore( FileUtils.recordsFromFile( LEGACY_FILE ) );
		} catch (IOException e) {
			restore( new Bundle() );
		}
	}

	private static boolean saveNeeded = false;

	public static synchronized boolean unsaved() {
		return saveNeeded;
	}

	//저장 공간이 모자라 쓰지 못한 것이 있으면 다시 쓴다
	public static synchronized void saveIfNeeded() {
		if (saveNeeded) save();
	}

	//묶고 쓰기까지 한 잠금으로 한다. 나누면 앱을 내리는 스레드가 묶어 둔 옛 내용이 턴 스레드가 방금 쓴 것을 덮는다
	public static synchronized void save() {
		saveNeeded = true;
		try {
			Bundle bundle = new Bundle();
			store( bundle );
			FileUtils.bundleToFile( LEGACY_FILE, bundle );
			saveNeeded = false;
		} catch (IOException e) {
			VanishedDungeon.reportException( e );
		}
	}

	public static int obols() {
		load();
		return obols;
	}

	public static void setObols( int amount ) {
		load();
		obols = amount;
		save();
	}

	public static int level( Upgrade upgrade ) {
		load();
		Integer level = levels.get( upgrade );
		return level == null ? 0 : level;
	}

	//진행 중인 판에 적용된 단계. 판을 시작할 때 정해져 그 판의 세이브에 남으므로,
	//나중에 유산을 끄거나 더 사도 이미 시작한 판은 바뀌지 않음
	private static final EnumMap<Upgrade, Integer> runLevels = new EnumMap<>( Upgrade.class );
	private static boolean runEnabled = true;

	public static int active( Upgrade upgrade ) {
		Integer level = runLevels.get( upgrade );
		return level == null ? 0 : level;
	}

	public static boolean runEnabled() {
		return runEnabled;
	}

	public static void startRun() {
		runEnabled = isEnabled();
		runLevels.clear();
		if (runEnabled) {
			for (Upgrade upgrade : Upgrade.values()) {
				if (level( upgrade ) > 0) runLevels.put( upgrade, level( upgrade ) );
			}
		}
	}

	private static final String RUN_ENABLED = "legacy_run_enabled";
	private static final String RUN_LEVELS  = "legacy_run_levels";

	public static void storeRun( Bundle bundle ) {
		bundle.put( RUN_ENABLED, runEnabled );
		Bundle run = new Bundle();
		for (Upgrade upgrade : runLevels.keySet()) run.put( upgrade.name(), runLevels.get( upgrade ) );
		bundle.put( RUN_LEVELS, run );
	}

	public static void restoreRun( Bundle bundle ) {
		//판 상태가 없는 세이브는 지금 유산 상태로 이어 감
		if (!bundle.contains( RUN_LEVELS )) {
			startRun();
			return;
		}
		runLevels.clear();
		runEnabled = bundle.getBoolean( RUN_ENABLED );
		Bundle run = bundle.getBundle( RUN_LEVELS );
		for (Upgrade upgrade : Upgrade.values()) {
			int level = run.getInt( upgrade.name() );
			if (level > 0) runLevels.put( upgrade, level );
		}
	}

	public static boolean isEnabled() {
		load();
		return !turnedOff;
	}

	public static void setEnabled( boolean enabled ) {
		load();
		turnedOff = !enabled;
		save();
	}

	public static int spent() {
		int total = 0;
		for (Upgrade upgrade : Upgrade.values()) {
			for (int i = 1; i <= level( upgrade ); i++) total += upgrade.price( i );
		}
		return total;
	}

	public static void reset() {
		load();
		obols += spent();
		levels.clear();
		save();
	}

	//오볼을 주지 않는 판도 받았을 만큼을 점수로 남김. 일일 도전 기록도 점수로 비교하기 때문
	public static void earn( Reward reward, int amount ) {
		if (amount <= 0) return;

		Integer before = Statistics.obolRewards.get( reward );
		Statistics.obolRewards.put( reward, (before == null ? 0 : before) + amount );
		if (!paysObols()) return;
		load();
		Extras.onObolsEarned( amount );
		addObols( amount );
	}

	//처음 탈출, 숨겨진 보스 첫 처치에 한 번만 주는 오볼. 판의 점수와 도전 배율에는 들어가지 않는다
	public static void earnBadgeReward( String name, int amount ) {
		if (amount <= 0 || !paysObols()) return;
		Statistics.badgeObols += amount;
		if (name.equals( FIRST_CLEAR )) firstEscapeObols = amount;
		load();
		Extras.onRewardEarned( name, amount );
		addObols( amount );
	}

	private static void addObols( int amount ) {
		obols += amount;
		save();
	}

	//첫 탈출 보상은 받은 자리에서 바로 판이 끝나므로 세이브에 남기지 않는다
	private static int firstEscapeObols = 0;
	private static int unseenEarnings = 0;
	private static int unseenFirstEscape = 0;

	public static void runEnded() {
		unseenEarnings = paysObols() ? runObols() + Statistics.badgeObols + Statistics.defeatObols : 0;
		unseenFirstEscape = firstEscapeObols;
		firstEscapeObols = 0;
	}

	//unseenEarnings에 이미 들어 있는 몫
	public static int unseenFirstEscape() {
		return unseenFirstEscape;
	}

	public static int unseenEarnings() {
		return unseenEarnings;
	}

	public static void earningsSeen() {
		unseenEarnings = unseenFirstEscape = 0;
	}

	public static int nextPrice( Upgrade upgrade ) {
		int level = level( upgrade );
		return level >= upgrade.maxLevel() ? -1 : upgrade.price( level + 1 );
	}

	public static boolean canBuy( Upgrade upgrade ) {
		int price = nextPrice( upgrade );
		return upgrade.available() && price >= 0 && price <= obols();
	}

	public static boolean hasHero( HeroClass hero ) {
		load();
		return heroes.contains( hero.name() );
	}

	//유산이 아니라서 유산 초기화로 돌려받지 않는다. 계정에는 영웅마다 한 번만 빠지는 몫으로 올린다
	public static boolean buyHero( HeroClass hero ) {
		if (hasHero( hero ) || hero.obolPrice() == 0 || hero.obolPrice() > obols()) return false;

		obols -= hero.obolPrice();
		heroes.add( hero.name() );
		Extras.onRewardEarned( heroPurchase( hero.name() ), -hero.obolPrice() );
		save();
		return true;
	}

	//횟수를 채워 저절로 열렸고 아직 보여 주지 않은 영웅이면 한 번만 참
	public static boolean revealHero( HeroClass hero ) {
		if (hasHero( hero ) || seenHeroes.contains( hero.name() )) return false;
		for (HeroUnlock way : hero.unlocks()) {
			if (!way.met()) continue;
			seenHeroes.add( hero.name() );
			save();
			return true;
		}
		return false;
	}

	//모든 게임에 걸쳐 세는 것. 이름은 저장 파일과 계정에 남으므로 바꾸지 않는다
	public enum Tally {
		SNEAK_ATTACKS,
		THROWN_HITS
	}

	public static int tally( Tally tally ) {
		load();
		Integer count = tallies.get( tally );
		return count == null ? 0 : count;
	}

	//자주 불리므로 바로 쓰지 않고 다음에 게임을 저장할 때 함께 쓴다
	public static synchronized void count( Tally tally ) {
		if (!paysObols()) return;
		tallies.put( tally, tally( tally ) + 1 );
		saveNeeded = true;
	}

	public static String heroPurchase( String hero ) {
		return "hero_" + hero;
	}

	public static boolean buy( Upgrade upgrade ) {
		if (!canBuy( upgrade )) return false;

		obols -= nextPrice( upgrade );
		levels.put( upgrade, level( upgrade ) + 1 );
		save();
		return true;
	}

	//숨겨진 보스 단서 쪽지 한 장의 값. 유산이 아니라 일지에 남는 것이라 유산 초기화로 돌려받지 않는다
	public static final int HINT_PRICE = 5;

	//아직 찾지 못한 쪽이 남은 숨겨진 보스 단서 문서
	public static ArrayList<Document> hintsLeft() {
		Journal.loadGlobal();
		ArrayList<Document> left = new ArrayList<>();
		for (Document doc : Document.HIDDEN_BOSS_HINTS) {
			if (!doc.allPagesFound()) left.add( doc );
		}
		return left;
	}

	public static boolean canBuyHint() {
		return !hintsLeft().isEmpty() && obols() >= HINT_PRICE;
	}

	//고른 문서에서 아직 찾지 못한 첫 쪽을 얻는다. 쪽이 떨어질 때처럼 한 문서 안에서는 앞쪽부터만 얻는다. 얻은 쪽 이름, 못 사면 null
	public static String buyHint( Document doc ) {
		if (!canBuyHint() || doc.allPagesFound()) return null;
		String page = null;
		for (String p : doc.pageNames()) {
			if (!doc.isPageFound( p )) {
				page = p;
				break;
			}
		}
		obols -= HINT_PRICE;
		Extras.onHintBought( HINT_PRICE );
		save();
		doc.findPage( page );
		Journal.saveGlobal( true );
		return page;
	}
}
