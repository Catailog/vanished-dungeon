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

import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;
import com.watabou.utils.Random;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.potions.PotionOfStrength;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfUpgrade;
import dev.catailog.vanisheddungeon.journal.Bestiary;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.utils.GLog;

import java.io.IOException;
import java.util.EnumMap;
import java.util.HashSet;

public class Legacy {

	//클리어한 런의 보상: (CLEAR_BASE + 처치한 숨은 보스마다 (HIDDEN_BOSS_REWARD + 보스 보너스)) * (1 + 결투당 CHALLENGE_BONUS)
	public static final int CLEAR_BASE          = 10;
	public static final int HIDDEN_BOSS_REWARD  = 5;
	public static final float CHALLENGE_BONUS   = 0.5f;

	public static final int FIRST_CLEAR_REWARD  = 10;
	public static final int FIRST_BOSS_REWARD   = 10;

	public static final int HEALTH_PER_LEVEL    = 1;
	public static final int GOLD_PER_LEVEL      = 50;
	public static final int BOSS_BONUS_AMOUNT   = 2;
	public static final int STRENGTH_PER_LEVEL  = 1;

	public enum Upgrade {
		HEALTH          ( 15, 20, 30, 45, 60 ),
		START_POTION    ( 10, 20, 40 ),
		START_SCROLL    ( 10, 20, 40 ),
		START_GOLD      ( 5, 10, 15 ),
		BOSS_BONUS      ( 100 ),
		START_STRENGTH  ( 120 ),
		REVIVE          ( 150 ),
		TRINKET_REROLL  ( 50, 100 );

		private final int[] prices;

		Upgrade( int... prices ) {
			this.prices = prices;
		}

		public int maxLevel() {
			return prices.length;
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
				default:             return level;
			}
		}

		public String title() {
			return Messages.get( Legacy.class, name() + ".title" );
		}

		public String desc( int level ) {
			return Messages.get( Legacy.class, name() + ".desc", value( level ) );
		}
	}

	public static int clearReward( int hiddenBossesSlain, int challenges, int bossBonusLevel ) {
		int perBoss = HIDDEN_BOSS_REWARD + Upgrade.BOSS_BONUS.value( bossBonusLevel );
		return Math.round( (CLEAR_BASE + perBoss * hiddenBossesSlain) * (1 + CHALLENGE_BONUS * challenges) );
	}

	//이 런이 obol을 주는지. 직접 입력한 시드나 일일 시드 런은 안 줌. 던전을 미리 알 수 있어서
	public static boolean paysObols() {
		return Dungeon.customSeedText.isEmpty() && !Dungeon.daily && !Dungeon.dailyReplay;
	}

	public static void onClear() {
		if (!paysObols()) return;

		int reward = clearReward( Statistics.hiddenBossesSlain.size(), Integer.bitCount( Dungeon.challenges ), level( Upgrade.BOSS_BONUS ) );
		earn( reward );
		GLog.p( Messages.get( Legacy.class, "cleared", reward ) );
	}

	public static void onHiddenBossSlain( Class<?> boss ) {
		String id = boss.getSimpleName();
		if (!Statistics.hiddenBossesSlain.contains( id )) Statistics.hiddenBossesSlain.add( id );

		load();
		if (paysObols() && firstKills.add( id )) {
			earn( FIRST_BOSS_REWARD );
			GLog.p( Messages.get( Legacy.class, "first_boss", FIRST_BOSS_REWARD ) );
		}
	}

	public static void onHiddenBossMet( Class<?> boss ) {
		load();
		if (metBosses.add( boss.getSimpleName() )) save();
		Bestiary.setSeen( boss );
	}

	public static boolean hasMetHiddenBoss( Class<?> boss ) {
		load();
		String id = boss.getSimpleName();
		return metBosses.contains( id ) || firstKills.contains( id );
	}

	public static void applyToNewHero( Hero hero ) {
		int health = Upgrade.HEALTH.value( level( Upgrade.HEALTH ) );
		if (health > 0) {
			hero.HTBoost += health;
			hero.updateHT( true );
		}

		hero.STR += Upgrade.START_STRENGTH.value( level( Upgrade.START_STRENGTH ) );
		Dungeon.gold += Upgrade.START_GOLD.value( level( Upgrade.START_GOLD ) );

		giveRandom( Generator.Category.POTION, Upgrade.START_POTION.value( level( Upgrade.START_POTION ) ), PotionOfStrength.class, 1 );
		giveRandom( Generator.Category.SCROLL, Upgrade.START_SCROLL.value( level( Upgrade.START_SCROLL ) ), ScrollOfUpgrade.class, 2 );
	}

	public static boolean canRevive() {
		return level( Upgrade.REVIVE ) > 0 && !Statistics.legacyReviveUsed;
	}

	//미감정, 던전 시드로 뽑음. 던전의 어떤 덱도 소모하지 않게 기본 확률을 쓰고
	//시작 선물이 아닌 그 아이템 하나는 절대 안 나옴
	private static void giveRandom( Generator.Category category, int count, Class<? extends Item> banned, int salt ) {
		if (count <= 0) return;

		Random.pushGenerator( Dungeon.seed + SEED_SALT * salt );
		try {
			for (int i = 0; i < count; i++) {
				Item item = null;
				for (int tries = 0; tries < MAX_TRIES; tries++) {
					Item drawn = Generator.randomUsingDefaults( category );
					if (banned.isInstance( drawn ) || Challenges.isItemBlocked( drawn )) continue;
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

	private static final long SEED_SALT = 7919L;
	private static final int MAX_TRIES  = 100;

	public static final String LEGACY_FILE = "legacy.dat";
	private static final String OBOLS       = "obols";
	private static final String FIRST_KILLS = "first_kills";
	private static final String MET_BOSSES  = "met_bosses";

	private static int obols = 0;
	private static final EnumMap<Upgrade, Integer> levels = new EnumMap<>( Upgrade.class );
	private static final HashSet<String> firstKills = new HashSet<>();
	private static final HashSet<String> metBosses = new HashSet<>();
	private static boolean loaded = false;

	public static void restore( Bundle bundle ) {
		obols = bundle.getInt( OBOLS );
		levels.clear();
		for (Upgrade upgrade : Upgrade.values()) {
			int level = bundle.getInt( upgrade.name() );
			if (level > 0) levels.put( upgrade, Math.min( level, upgrade.maxLevel() ) );
		}
		firstKills.clear();
		if (bundle.contains( FIRST_KILLS )) {
			for (String id : bundle.getStringArray( FIRST_KILLS )) firstKills.add( id );
		}
		metBosses.clear();
		if (bundle.contains( MET_BOSSES )) {
			for (String id : bundle.getStringArray( MET_BOSSES )) metBosses.add( id );
		}
		loaded = true;
	}

	public static void store( Bundle bundle ) {
		bundle.put( OBOLS, obols );
		for (Upgrade upgrade : Upgrade.values()) {
			if (levels.containsKey( upgrade )) bundle.put( upgrade.name(), levels.get( upgrade ) );
		}
		bundle.put( FIRST_KILLS, firstKills.toArray( new String[0] ) );
		bundle.put( MET_BOSSES, metBosses.toArray( new String[0] ) );
	}

	public static void load() {
		if (loaded) return;
		try {
			restore( FileUtils.bundleFromFile( LEGACY_FILE ) );
		} catch (IOException e) {
			restore( new Bundle() );
		}
	}

	public static void save() {
		try {
			Bundle bundle = new Bundle();
			store( bundle );
			FileUtils.bundleToFile( LEGACY_FILE, bundle );
		} catch (IOException e) {
			ShatteredPixelDungeon.reportException( e );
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

	public static void earn( int amount ) {
		load();
		obols += amount;
		Statistics.obolsEarned += amount;
		save();
	}

	private static int unseenEarnings = 0;

	public static void runEnded() {
		unseenEarnings = Statistics.obolsEarned;
	}

	public static int takeUnseenEarnings() {
		int earnings = unseenEarnings;
		unseenEarnings = 0;
		return earnings;
	}

	public static int nextPrice( Upgrade upgrade ) {
		int level = level( upgrade );
		return level >= upgrade.maxLevel() ? -1 : upgrade.price( level + 1 );
	}

	public static boolean canBuy( Upgrade upgrade ) {
		int price = nextPrice( upgrade );
		return price >= 0 && price <= obols();
	}

	public static boolean buy( Upgrade upgrade ) {
		if (!canBuy( upgrade )) return false;

		obols -= nextPrice( upgrade );
		levels.put( upgrade, level( upgrade ) + 1 );
		save();
		return true;
	}
}
