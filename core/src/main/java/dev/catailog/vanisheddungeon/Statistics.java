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

import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.mobs.Iason;
import com.watabou.utils.Bundle;
import com.watabou.utils.SparseArray;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;

public class Statistics {

	public static int goldCollected;
	public static int deepestFloor;
	public static int highestAscent;
	public static int enemiesSlain;
	public static int foodEaten;
	public static int itemsCrafted;
	public static int piranhasKilled;
	public static int hazardAssistedKills;
	public static int ankhsUsed;
	//tracks every item type 'seen' this run (i.e. would be added to catalogs)
	public static HashSet<Class> itemTypesDiscovered = new HashSet<>();

	public static SparseArray<Float> floorsExplored = new SparseArray<>();
	public static int[] bossScores = new int[5];
	public static int[] questScores = new int[5];

	//used for hero unlock badges
	public static int upgradesUsed;
	public static int sneakAttacks;
	public static int thrownAttacks;
	public static int cursesRemoved;

	public static ArrayList<String> hiddenBossesSlain = new ArrayList<>();
	public static boolean legacyReviveUsed;
	//유산 부활로 아이템을 고르는 중. 이때 저장했다 불러와도 부활 창을 다시 띄움
	public static boolean legacyRevivePending;
	public static boolean legacyOreGiven;
	public static EnumMap<Legacy.Reward, Integer> obolRewards = new EnumMap<>( Legacy.Reward.class );
	public static int badgeObols;
	//쓰러져서 받은 오볼. 순위의 점수에는 들어가지 않는다
	public static int defeatObols;
	//부적을 얻기 전에 처치한 5, 10, 15, 20, 25층 보스의 수
	public static int floorBossesSlain;

	public static int spawnersAlive;
	
	public static float duration;

	//duration은 층을 옮기거나 저장할 때만 지금 층에서 흐른 시간을 받으므로 판 안의 지금 턴은 이것으로 잰다
	public static float elapsed() {
		return duration + Actor.now();
	}

	public static boolean qualifiedForRandomVictoryBadge = false;

	public static boolean vaultInjureWarned = false;
	
	public static boolean amuletObtained = false;
	public static boolean gameWon = false;
	public static boolean aionDone = false;
	public static int[] iasonKills = new int[Iason.KILL_FLOORS];
	public static boolean iasonDone = false;
	public static boolean smintheusDone = false;
	public static boolean fakeCrownStocked = false;
	public static boolean pangaionDone = false;
	public static boolean sisyphusDone = false;
	//부적을 얻은 뒤 알면서도 마신 해로운 물약의 종류
	public static boolean pandoraDone = false;
	//시시포스 다시 오르기: 0은 아직 되돌려지지 않음, 그 밖에는 다음에 올라가는 계단을 밟아야 할 층(16이면 다 채움)
	public static int sisyphusClimb = 0;
	public static boolean moiraiDone = false;

	public static void reset() {
		
		goldCollected	= 0;
		deepestFloor	= 0;
		highestAscent	= 0;
		enemiesSlain	= 0;
		foodEaten		= 0;
		itemsCrafted    = 0;
		piranhasKilled	= 0;
		hazardAssistedKills = 0;
		ankhsUsed		= 0;
		itemTypesDiscovered.clear();

		floorsExplored  = new SparseArray<>();
		bossScores      = new int[5];
		questScores     = new int[5];
		
		upgradesUsed    = 0;
		sneakAttacks    = 0;
		thrownAttacks   = 0;
		cursesRemoved   = 0;
		hiddenBossesSlain = new ArrayList<>();
		legacyReviveUsed  = false;
		legacyRevivePending = false;
		legacyOreGiven = false;
		obolRewards       = new EnumMap<>( Legacy.Reward.class );
		badgeObols        = 0;
		defeatObols       = 0;
		floorBossesSlain  = 0;

		spawnersAlive   = 0;
		
		duration	    = 0;
		
		qualifiedForRandomVictoryBadge = GamesInProgress.randomizedClass;

		vaultInjureWarned = false;
		
		amuletObtained = false;
		gameWon = false;
		aionDone = false;
		iasonKills = new int[Iason.KILL_FLOORS];
		iasonDone = false;
		smintheusDone = false;
		fakeCrownStocked = false;
		pangaionDone = false;
		sisyphusDone = false;
		pandoraDone = false;
		sisyphusClimb = 0;
		moiraiDone = false;

	}
	
	private static final String GOLD		= "score";
	private static final String DEEPEST		= "maxDepth";
	private static final String HIGHEST		= "maxAscent";
	private static final String SLAIN		= "enemiesSlain";
	private static final String FOOD		= "foodEaten";
	private static final String ALCHEMY		= "potionsCooked";
	private static final String PIRANHAS	= "priranhas";
	private static final String HAZARD_ASSISTS	= "hazard_assists";
	private static final String ANKHS		= "ankhsUsed";

	private static final String FLR_EXPL        = "flr_expl_";
	private static final String BOSS_SCORES		= "boss_scores";
	private static final String QUEST_SCORES	= "quest_scores";
	
	private static final String UPGRADES	= "upgradesUsed";
	private static final String SNEAKS		= "sneakAttacks";
	private static final String THROWN		= "thrownAssists";
	private static final String CURSES		= "cursesRemoved";
	private static final String HIDDEN_BOSSES	= "hiddenBossesSlain";
	private static final String LEGACY_REVIVE	= "legacyReviveUsed";
	private static final String LEGACY_REVIVE_PENDING = "legacyRevivePending";
	private static final String LEGACY_ORE	= "legacyOreGiven";
	private static final String OBOL_REWARDS	= "obol_rewards";
	private static final String BADGE_OBOLS	= "badge_obols";
	private static final String DEFEAT_OBOLS	= "defeat_obols";
	private static final String FLOOR_BOSSES	= "floor_bosses_slain";

	private static final String ITEM_TYPES_DISCOVERED    = "item_types_discovered";

	private static final String SPAWNERS	= "spawnersAlive";
	
	private static final String DURATION	= "duration";

	private static final String RANDOM_VICTORY_QUALIFIED= "qualifiedForRandomVictory";
	
	private static final String AMULET          = "amuletObtained";
	private static final String WON		        = "won";
	private static final String AION_DONE       = "aionDone";
	private static final String IASON_KILLS     = "iasonKills";
	private static final String IASON_DONE      = "iasonDone";
	private static final String SMINTHEUS_DONE  = "smintheusDone";
	private static final String FAKE_CROWN      = "fakeCrownStocked";
	private static final String PANGAION_DONE   = "pangaionDone";
	private static final String SISYPHUS_DONE   = "sisyphusDone";
	private static final String PANDORA_DONE    = "pandoraDone";
	private static final String SISYPHUS_CLIMB  = "sisyphusClimb";
	private static final String MOIRAI_DONE     = "moiraiDone";

	public static void storeInBundle( Bundle bundle ) {
		bundle.put( GOLD,		goldCollected );
		bundle.put( DEEPEST,	deepestFloor );
		bundle.put( HIGHEST,	highestAscent );
		bundle.put( SLAIN,		enemiesSlain );
		bundle.put( FOOD,		foodEaten );
		bundle.put( ALCHEMY,    itemsCrafted );
		bundle.put( PIRANHAS,	piranhasKilled );
		bundle.put(HAZARD_ASSISTS, hazardAssistedKills);
		bundle.put( ANKHS,		ankhsUsed );
		bundle.put( ITEM_TYPES_DISCOVERED, itemTypesDiscovered.toArray(new Class<?>[0]) );

		for (int i = 1; i < 26; i++){
			if (floorsExplored.containsKey(i)){
				bundle.put( FLR_EXPL+i, floorsExplored.get(i) );
			}
		}
		bundle.put( BOSS_SCORES, bossScores );
		bundle.put( QUEST_SCORES,questScores );
		
		bundle.put( UPGRADES,   upgradesUsed );
		bundle.put( SNEAKS,		sneakAttacks );
		bundle.put( THROWN,     thrownAttacks);
		bundle.put( CURSES,     cursesRemoved );
		bundle.put( HIDDEN_BOSSES, hiddenBossesSlain.toArray( new String[0] ) );
		bundle.put( LEGACY_REVIVE, legacyReviveUsed );
		bundle.put( LEGACY_REVIVE_PENDING, legacyRevivePending );
		bundle.put( LEGACY_ORE, legacyOreGiven );
		Bundle rewards = new Bundle();
		for (Legacy.Reward reward : obolRewards.keySet()) rewards.put( reward.name(), obolRewards.get( reward ) );
		bundle.put( OBOL_REWARDS, rewards );
		bundle.put( BADGE_OBOLS, badgeObols );
		bundle.put( DEFEAT_OBOLS, defeatObols );
		bundle.put( FLOOR_BOSSES, floorBossesSlain );

		bundle.put( SPAWNERS,	spawnersAlive );
		
		bundle.put( DURATION,	duration );

		bundle.put(RANDOM_VICTORY_QUALIFIED, qualifiedForRandomVictoryBadge);
		
		bundle.put( AMULET,		amuletObtained );
		bundle.put( WON,        gameWon );
		bundle.put( AION_DONE,  aionDone );
		bundle.put( IASON_KILLS, iasonKills );
		bundle.put( IASON_DONE, iasonDone );
		bundle.put( SMINTHEUS_DONE, smintheusDone );
		bundle.put( FAKE_CROWN, fakeCrownStocked );
		bundle.put( PANGAION_DONE, pangaionDone );
		bundle.put( SISYPHUS_DONE, sisyphusDone );
		bundle.put( PANDORA_DONE, pandoraDone );
		bundle.put( SISYPHUS_CLIMB, sisyphusClimb );
		bundle.put( MOIRAI_DONE, moiraiDone );
	}
	
	public static void restoreFromBundle( Bundle bundle ) {
		goldCollected	= bundle.getInt( GOLD );
		deepestFloor	= bundle.getInt( DEEPEST );
		highestAscent   = bundle.getInt( HIGHEST );
		enemiesSlain	= bundle.getInt( SLAIN );
		foodEaten		= bundle.getInt( FOOD );
		itemsCrafted    = bundle.getInt( ALCHEMY );
		piranhasKilled	= bundle.getInt( PIRANHAS );
		hazardAssistedKills = bundle.getInt( HAZARD_ASSISTS );
		ankhsUsed		= bundle.getInt( ANKHS );

		itemTypesDiscovered = new HashSet<>();
		if (bundle.contains( ITEM_TYPES_DISCOVERED )) {
			for (Class<?> type : bundle.getClassArray( ITEM_TYPES_DISCOVERED )) {
				//게임에서 사라진 아이템은 null로 온다. 남겨 두면 다음 저장에서 튕긴다
				if (type != null) itemTypesDiscovered.add( type );
			}
		}

		floorsExplored.clear();
		for (int i = 1; i < 26; i++){
			if (bundle.contains( FLR_EXPL+i )){
				//we have this check to reduce an error with bad conversion specifically in v3.1-BETA-1.0
				if (!Dungeon.bossLevel(i) && i <= deepestFloor){
					floorsExplored.put(i, bundle.getFloat( FLR_EXPL+i ));
				}
			//pre-3.1 saves. The bundle key does have an underscore and is a boolean
			} else if (bundle.contains( "flr_expl"+i )){
				floorsExplored.put(i, bundle.getBoolean( "flr_expl"+i ) ? 1f : 0f);
			}
		}
		if (bundle.contains( BOSS_SCORES )) bossScores = bundle.getIntArray( BOSS_SCORES );
		else                                bossScores = new int[5];
		if (bundle.contains( QUEST_SCORES ))questScores = bundle.getIntArray( QUEST_SCORES );
		else                                questScores = new int[5];
		
		upgradesUsed    = bundle.getInt( UPGRADES );
		sneakAttacks    = bundle.getInt( SNEAKS );
		thrownAttacks   = bundle.getInt( THROWN );
		cursesRemoved   = bundle.getInt( CURSES );
		hiddenBossesSlain = new ArrayList<>();
		if (bundle.contains( HIDDEN_BOSSES )) Collections.addAll( hiddenBossesSlain, bundle.getStringArray( HIDDEN_BOSSES ) );
		legacyReviveUsed  = bundle.getBoolean( LEGACY_REVIVE );
		legacyRevivePending = bundle.getBoolean( LEGACY_REVIVE_PENDING );
		legacyOreGiven = bundle.getBoolean( LEGACY_ORE );
		obolRewards       = new EnumMap<>( Legacy.Reward.class );
		if (bundle.contains( OBOL_REWARDS )) {
			Bundle rewards = bundle.getBundle( OBOL_REWARDS );
			for (Legacy.Reward reward : Legacy.Reward.values()) {
				int amount = rewards.getInt( reward.name() );
				if (amount > 0) obolRewards.put( reward, amount );
			}
		}
		badgeObols        = bundle.getInt( BADGE_OBOLS );
		defeatObols       = bundle.getInt( DEFEAT_OBOLS );
		floorBossesSlain  = bundle.getInt( FLOOR_BOSSES );

		spawnersAlive   = bundle.getInt( SPAWNERS );
		
		duration		= bundle.getFloat( DURATION );

		qualifiedForRandomVictoryBadge = bundle.getBoolean( RANDOM_VICTORY_QUALIFIED );
		
		amuletObtained	= bundle.getBoolean( AMULET );
		gameWon         = bundle.getBoolean( WON );
		aionDone        = bundle.getBoolean( AION_DONE );
		iasonKills      = new int[Iason.KILL_FLOORS];
		int[] storedKills = bundle.getIntArray( IASON_KILLS );
		if (storedKills != null) {
			System.arraycopy( storedKills, 0, iasonKills, 0, Math.min( storedKills.length, iasonKills.length ) );
		}
		iasonDone       = bundle.getBoolean( IASON_DONE );
		smintheusDone   = bundle.getBoolean( SMINTHEUS_DONE );
		fakeCrownStocked = bundle.getBoolean( FAKE_CROWN );
		pangaionDone    = bundle.getBoolean( PANGAION_DONE );
		sisyphusDone    = bundle.getBoolean( SISYPHUS_DONE );
		pandoraDone     = bundle.getBoolean( PANDORA_DONE );
		sisyphusClimb   = bundle.getInt( SISYPHUS_CLIMB );
		moiraiDone      = bundle.getBoolean( MOIRAI_DONE );
	}
	
	public static void preview( GamesInProgress.Info info, Bundle bundle ){
		info.goldCollected  = bundle.getInt( GOLD );
		info.maxDepth       = bundle.getInt( DEEPEST );
	}

}
