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
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.hero.Belongings;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.HeroClass;
import dev.catailog.vanisheddungeon.actors.hero.HeroMastery;
import dev.catailog.vanisheddungeon.actors.hero.HeroSubClass;
import dev.catailog.vanisheddungeon.extras.Extras;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.bags.Bag;
import dev.catailog.vanisheddungeon.items.potions.Potion;
import dev.catailog.vanisheddungeon.items.rings.Ring;
import dev.catailog.vanisheddungeon.items.scrolls.Scroll;
import dev.catailog.vanisheddungeon.items.trinkets.Trinket;
import dev.catailog.vanisheddungeon.journal.Notes;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.QuickSlotButton;
import dev.catailog.vanisheddungeon.ui.Toolbar;
import dev.catailog.vanisheddungeon.items.quest.EscapeCrystal;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;

import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public enum Rankings {
	
	INSTANCE;
	
	public static final int TABLE_SIZE	= 11;
	public static final int CLASS_TABLE_SIZE	= 10;
	
	public static final String RANKINGS_FILE = "rankings.dat";
	
	public ArrayList<Record> records;
	public int lastRecord;
	public int totalNumber;
	public int wonNumber;

	//The number of runs which are only present locally, not in the cloud
	public int localTotal;
	public int localWon;

	//일일 도전과 시드 판은 오볼을 받지 않으므로 일반 판과 순위를 나눈다
	public enum Category {
		NORMAL, DAILY, SEED;

		public static Category of( Record rec ) {
			if (rec.daily) return DAILY;
			return rec.customSeed.isEmpty() ? NORMAL : SEED;
		}
	}

	//탈출 수정에 맡겨 둔 소지품을 돌려받는다. 소지품을 세거나 적기 전에 부른다
	public static void takeBackStoredItems() {
		EscapeCrystal crystal = Dungeon.hero.belongings.getItem(EscapeCrystal.class);
		if (crystal != null && crystal.storedItems != null){
			crystal.detachAll(Dungeon.hero.belongings.backpack);
			crystal.restoreHeroBelongings(Dungeon.hero, null);
		}
	}

	public void submit( boolean win, Object cause ) {

		Legacy.runEnded();

		load();
		
		Record rec = new Record();

		//we trim version to just the numbers, ignoring alpha/beta, etc.
		Pattern p = Pattern.compile("\\d+\\.\\d+\\.\\d+");
		Matcher m = p.matcher(VanishedDungeon.version);
		if (m.find()) {
			rec.version = "v" + m.group();
		} else {
			rec.version = "";
		}

		takeBackStoredItems();

		DateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);
		rec.date = format.format(new Date(Game.realTime));

		rec.cause = cause instanceof Class ? (Class)cause
				: cause instanceof Char ? ((Char)cause).rankingsCause() : cause.getClass();
		rec.win		= win;
		rec.heroClass	= Dungeon.hero.heroClass;
		rec.armorTier	= Dungeon.hero.tier();
		rec.herolevel	= Dungeon.hero.lvl;
		if (Statistics.highestAscent == 0){
			rec.depth = Statistics.deepestFloor;
		} else {
			rec.depth = Statistics.highestAscent;
		}
		rec.score       = Legacy.runObols();
		rec.customSeed  = Dungeon.customSeedText;
		rec.daily       = Dungeon.daily;

		Extras.onRunRecorded( win, rec.cause );
		
		INSTANCE.saveGameData(rec);

		rec.gameID = UUID.randomUUID().toString();

		if (rec.daily && Dungeon.dailyReplay) return;

		//정렬은 동점을 그대로 두므로, 맨 앞에 넣어야 같은 조건의 판 중 최근 판이 위에 온다
		records.add( 0, rec );

		Collections.sort( records, scoreComparator );
		
		//방금 끝난 판은 그 영웅의 꼴찌여도 한 번은 보이게, 넘치면 그 바로 위 기록을 지운다
		List<Record> sameClass = forClass( Category.of( rec ), rec.heroClass );
		while (sameClass.size() > CLASS_TABLE_SIZE) {
			Record dropped = sameClass.get( sameClass.size() - 1 );
			if (dropped == rec) dropped = sameClass.get( sameClass.size() - 2 );
			sameClass.remove( dropped );
			records.remove( dropped );
		}

		lastRecord = records.indexOf( rec );

		if (Category.of( rec ) == Category.NORMAL) {
			totalNumber++;
			if (win) {
				wonNumber++;
			}
		}
		
		save();
	}

	public List<Record> inCategory( Category category ) {
		List<Record> result = new ArrayList<>();
		for (Record rec : records) {
			if (Category.of( rec ) == category) result.add( rec );
		}
		return result;
	}

	public List<Record> forClass( Category category, HeroClass heroClass ) {
		List<Record> result = new ArrayList<>();
		for (Record rec : inCategory( category )) {
			if (rec.heroClass == heroClass) result.add( rec );
		}
		return result;
	}

	//기록은 영웅마다 따로 남기므로 전체 순위는 위에서부터 자르고, 방금 끝난 판이 밀려나면 마지막 줄에 둔다
	public List<Record> top( Category category ) {
		List<Record> all = inCategory( category );
		List<Record> result = new ArrayList<>( all.subList( 0, Math.min( TABLE_SIZE, all.size() ) ) );
		Record latest = lastRecord >= 0 && lastRecord < records.size() ? records.get( lastRecord ) : null;
		if (latest != null && all.indexOf( latest ) >= TABLE_SIZE) {
			result.set( TABLE_SIZE - 1, latest );
		}
		return result;
	}

	public static final String HERO         = "hero";
	public static final String STATS        = "stats";
	public static final String HANDLERS     = "handlers";
	public static final String CHALLENGES   = "challenges";
	public static final String GAME_VERSION = "game_version";
	public static final String SEED         = "seed";
	public static final String CUSTOM_SEED	= "custom_seed";
	public static final String DAILY	    = "daily";
	public static final String DAILY_REPLAY	= "daily_replay";

	public void saveGameData(Record rec){
		if (Dungeon.hero == null){
			rec.gameData = null;
			return;
		}

		rec.gameData = new Bundle();

		Belongings belongings = Dungeon.hero.belongings;

		//save the hero and belongings
		ArrayList<Item> allItems = (ArrayList<Item>) belongings.backpack.items.clone();
		//remove items that won't show up in the rankings screen
		for (Item item : belongings.backpack.items.toArray( new Item[0])) {
			if (item instanceof Bag){
				for (Item bagItem : ((Bag) item).items.toArray( new Item[0])){
					if (Dungeon.quickslot.contains(bagItem)
							&& !Dungeon.quickslot.contains(item)){
						belongings.backpack.items.add(bagItem);
					}
				}
			}
			if (!(item instanceof Trinket) && !Dungeon.quickslot.contains(item)) {
				belongings.backpack.items.remove(item);
			}
		}

		//remove all buffs (ones tied to equipment will be re-applied)
		for(Buff b : Dungeon.hero.buffs()){
			if (!b.affectsGearStats) Dungeon.hero.remove(b);
		}

		rec.gameData.put( HERO, Dungeon.hero );

		//save stats
		Bundle stats = new Bundle();
		Statistics.storeInBundle(stats);
		rec.gameData.put( STATS, stats);

		//save handler information
		Bundle handler = new Bundle();
		Scroll.saveSelectively(handler, belongings.backpack.items);
		Potion.saveSelectively(handler, belongings.backpack.items);
		//include potentially worn rings
		if (belongings.misc != null)        belongings.backpack.items.add(belongings.misc);
		if (belongings.ring != null)        belongings.backpack.items.add(belongings.ring);
		Ring.saveSelectively(handler, belongings.backpack.items);
		rec.gameData.put( HANDLERS, handler);

		//restore items now that we're done saving
		belongings.backpack.items = allItems;
		
		//save challenges
		rec.gameData.put( CHALLENGES, Dungeon.challenges );

		rec.gameData.put( GAME_VERSION, Dungeon.initialVersion );

		rec.gameData.put( SEED, Dungeon.seed );
		rec.gameData.put( CUSTOM_SEED, Dungeon.customSeedText );
		rec.gameData.put( DAILY, Dungeon.daily );
		rec.gameData.put( DAILY_REPLAY, Dungeon.dailyReplay );
	}

	public void loadGameData(Record rec){
		Bundle data = rec.gameData;

		Actor.clear();
		Dungeon.hero = null;
		Dungeon.level = null;
		Generator.fullReset();
		Notes.reset();
		Dungeon.quickslot.reset();
		QuickSlotButton.reset();
		Toolbar.shownSet = 0;

		if (data == null) return;

		Bundle handler = data.getBundle(HANDLERS);
		Scroll.restore(handler);
		Potion.restore(handler);
		Ring.restore(handler);

		Dungeon.hero = (Hero)data.get(HERO);
		Dungeon.hero.belongings.identify();

		Statistics.restoreFromBundle(data.getBundle(STATS));
		
		Dungeon.challenges = data.getInt(CHALLENGES);

		Dungeon.initialVersion = data.getInt(GAME_VERSION);

		rec.score = Legacy.runObols();

		if (rec.gameData.contains(SEED)){
			Dungeon.seed = rec.gameData.getLong(SEED);
			Dungeon.customSeedText = rec.gameData.getString(CUSTOM_SEED);
			Dungeon.daily = rec.gameData.getBoolean(DAILY);
			Dungeon.dailyReplay = rec.gameData.getBoolean(DAILY_REPLAY);
		} else {
			Dungeon.seed = -1;
			Dungeon.customSeedText = "";
			Dungeon.daily = Dungeon.dailyReplay = false;
		}
	}
	
	private static final String RECORDS	= "records";
	private static final String LATEST	= "latest";
	private static final String TOTAL	= "total";
	private static final String WON     = "won";

	private boolean saveNeeded = false;

	public synchronized boolean unsaved() {
		return saveNeeded;
	}

	//저장 공간이 모자라 쓰지 못한 것이 있으면 다시 쓴다
	public synchronized void saveIfNeeded() {
		if (saveNeeded) save();
	}

	//Legacy.save처럼 묶고 쓰기까지 한 잠금으로 한다
	public synchronized void save() {
		saveNeeded = true;
		Bundle bundle = new Bundle();
		bundle.put( RECORDS, records );
		bundle.put( LATEST, lastRecord );
		bundle.put( TOTAL, totalNumber );
		bundle.put( WON, wonNumber );

		try {
			FileUtils.bundleToFile( RANKINGS_FILE, bundle);
			saveNeeded = false;
		} catch (IOException e) {
			VanishedDungeon.reportException(e);
		}

	}
	
	public void load() {
		
		if (records != null) {
			return;
		}
		
		records = new ArrayList<>();
		
		try {
			Bundle bundle = FileUtils.recordsFromFile( RANKINGS_FILE );
			
			for (Bundlable record : bundle.getCollection( RECORDS )) {
				records.add( (Record)record );
			}
			lastRecord = bundle.getInt( LATEST );

			Record latest = lastRecord >= 0 && lastRecord < records.size() ? records.get( lastRecord ) : null;
			for (Iterator<Record> it = records.iterator(); it.hasNext(); ) {
				if (it.next().heroClass == null) it.remove();
			}
			if (latest != null && latest.heroClass == null) {
				latest = null;
				lastRecord = -1;
			}
			Collections.sort( records, scoreComparator );
			if (latest != null) lastRecord = records.indexOf( latest );

			totalNumber = bundle.getInt( TOTAL );
			if (totalNumber == 0) {
				totalNumber = inCategory( Category.NORMAL ).size();
			}

			wonNumber = bundle.getInt( WON );
			if (wonNumber == 0) {
				for (Record rec : inCategory( Category.NORMAL )) {
					if (rec.win) {
						wonNumber++;
					}
				}
			}

		} catch (IOException e) {
		}
	}
	
	public static class Record implements Bundlable {

		private static final String CAUSE   = "cause";
		private static final String WIN		= "win";
		private static final String SCORE	= "score";
		private static final String CLASS	= "class";
		private static final String TIER	= "tier";
		private static final String LEVEL	= "level";
		private static final String DEPTH	= "depth";
		private static final String DATA	= "gameData";
		private static final String ID      = "gameID";
		private static final String SEED    = "custom_seed";
		private static final String DAILY   = "daily";

		private static final String DATE    = "date";
		private static final String VERSION = "version";

		public Class cause;
		public boolean win;

		public HeroClass heroClass;
		public int armorTier;
		public int herolevel;
		public int depth;

		public Bundle gameData;
		public String gameID;

		//Note this is for summary purposes, visible score should be re-calculated from game data
		public int score;

		public String customSeed;
		public boolean daily;

		public String date;
		public String version;

		public HeroSubClass subClass(){
			return gameData == null ? HeroSubClass.NONE : Hero.subClassIn( gameData.getBundle( HERO ) );
		}

		public HeroMastery mastery(){
			return gameData == null ? HeroMastery.NONE : Hero.masteryIn( gameData.getBundle( HERO ) );
		}

		public String desc(){
			if (win){
				return Messages.get(this, "escaped");
			} else if (cause == null) {
				return Messages.get(this, "something");
			} else {
				String result = Messages.get(cause, "rankings_desc", (Messages.get(cause, "name")));
				if (result.contains(Messages.NO_TEXT_FOUND)){
					return Messages.get(this, "something");
				} else {
					return result;
				}
			}
		}
		
		@Override
		public void restoreFromBundle( Bundle bundle ) {
			
			if (bundle.contains( CAUSE )) {
				cause = bundle.getClass( CAUSE );
			} else {
				cause = null;
			}
			
			win		    = bundle.getBoolean( WIN );
			score	    = bundle.getInt( SCORE );
			customSeed  = bundle.getString( SEED );
			daily       = bundle.getBoolean( DAILY );

			//지금 없는 직업의 기록은 null로 두고 load()에서 뺀다
			heroClass   = null;
			String className = bundle.getString( CLASS );
			for (HeroClass cls : HeroClass.values()) {
				if (cls.name().equals( className )) heroClass = cls;
			}
			armorTier	= bundle.getInt( TIER );
			herolevel   = bundle.getInt( LEVEL );
			depth       = bundle.getInt( DEPTH );

			if (bundle.contains( DATE )){
				date = bundle.getString( DATE );
				version = bundle.getString( VERSION );
			} else {
				date = version = null;
			}

			if (bundle.contains(DATA))  gameData = bundle.getBundle(DATA);
			if (bundle.contains(ID))   gameID = bundle.getString(ID);
			
			if (gameID == null) gameID = UUID.randomUUID().toString();

		}
		
		@Override
		public void storeInBundle( Bundle bundle ) {
			
			if (cause != null) bundle.put( CAUSE, cause );

			bundle.put( WIN, win );
			bundle.put( SCORE, score );
			bundle.put( SEED, customSeed );
			bundle.put( DAILY, daily );

			bundle.put( CLASS, heroClass );
			bundle.put( TIER, armorTier );
			bundle.put( LEVEL, herolevel );
			bundle.put( DEPTH, depth );

			bundle.put( DATE, date );
			bundle.put( VERSION, version );

			if (gameData != null) bundle.put( DATA, gameData );
			bundle.put( ID, gameID );
		}
	}

	public static final Comparator<Record> scoreComparator = new Comparator<Rankings.Record>() {
		@Override
		public int compare( Record lhs, Record rhs ) {
			//this covers custom seeded runs and dailies
			if (rhs.customSeed.isEmpty() && !lhs.customSeed.isEmpty()){
				return +1;
			} else if (lhs.customSeed.isEmpty() && !rhs.customSeed.isEmpty()){
				return -1;
			}

			int result = Boolean.compare( rhs.win, lhs.win );
			if (result == 0) result = Integer.compare( rhs.score, lhs.score );
			if (result == 0) result = Integer.compare( rhs.depth, lhs.depth );
			if (result == 0) result = Integer.compare( rhs.herolevel, lhs.herolevel );
			//date는 yyyy-MM-dd 글자라 글자 순서가 날짜 순서다. 날짜가 없는 옛 기록은 가장 오래된 것으로 친다
			if (result == 0) result = (rhs.date == null ? "" : rhs.date).compareTo( lhs.date == null ? "" : lhs.date );
			return result;
		}
	};
}
