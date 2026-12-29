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

package dev.catailog.vanisheddungeon.services.cloud;

import com.watabou.utils.Bundle;
import dev.catailog.vanisheddungeon.Badges;
import dev.catailog.vanisheddungeon.Legacy;
import dev.catailog.vanisheddungeon.Rankings;
import dev.catailog.vanisheddungeon.actors.hero.HeroClass;
import dev.catailog.vanisheddungeon.extras.Extras;
import dev.catailog.vanisheddungeon.journal.Bestiary;
import dev.catailog.vanisheddungeon.journal.Catalog;
import dev.catailog.vanisheddungeon.journal.Document;
import dev.catailog.vanisheddungeon.journal.Journal;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

//이 기기의 기록을 읽어 내고, 합친 기록을 되돌려 넣는다. 넣는 일은 던전 밖에서만 한다.
//판을 하는 동안 읽으면 다른 스레드가 배지를 더하다 ConcurrentModificationException이 날 수 있다
final class ProfileStore {

	private ProfileStore() {}

	//각 기록이 자기 파일에 쓰는 열쇠
	private static final String BADGES          = "badges";
	private static final String DOCUMENTS       = "documents";
	static final String FIRST_KILLS             = "first_kills";
	private static final String MET_BOSSES      = "met_bosses";
	static final String HEROES      = "heroes";
	private static final String TALLIES     = "tallies";
	private static final String DUNGEONS        = "visited_dungeons";
	private static final String[] CATALOG       = { "catalog_classes", "catalog_seen", "catalog_uses" };
	private static final String[] BESTIARY      = { "bestiary_classes", "bestiary_seen", "bestiary_encounters" };

	static Profile read() {
		Profile profile = new Profile();

		Rankings rankings = Rankings.INSTANCE;
		rankings.load();
		for (Rankings.Record record : rankings.records) {
			Bundle bundle = new Bundle();
			record.storeInBundle( bundle );
			profile.records.put( record.gameID, bundle );
		}
		profile.totalGames = rankings.totalNumber;
		profile.wonGames = rankings.wonNumber;

		Bundle badges = new Bundle();
		Badges.store( badges, Badges.allUnlocked() );
		profile.badges.addAll( Profile.strings( badges, BADGES ) );

		Journal.loadGlobal();
		Bundle journal = new Bundle();
		Catalog.store( journal );
		Bestiary.store( journal );
		Document.store( journal );
		Extras.storeGlobal( journal );
		readDiscoveries( journal, CATALOG, profile.items );
		readDiscoveries( journal, BESTIARY, profile.foes );
		Bundle documents = journal.getBundle( DOCUMENTS );
		for (String doc : documents.getKeys()) {
			Bundle pages = documents.getBundle( doc );
			for (String page : pages.getKeys()) profile.pages.put( doc + "/" + page, pages.getInt( page ) );
		}
		profile.dungeons.addAll( Profile.strings( journal, DUNGEONS ) );

		Legacy.load();
		Bundle legacy = new Bundle();
		Legacy.store( legacy );
		profile.firstKills.addAll( Profile.strings( legacy, FIRST_KILLS ) );
		profile.metBosses.addAll( Profile.strings( legacy, MET_BOSSES ) );
		profile.heroes.addAll( Profile.strings( legacy, HEROES ) );
		Profile.readInts( legacy, TALLIES, profile.tallies );
		profile.obols.add( ObolLink.contribution() );
		return profile;
	}

	private static void readDiscoveries( Bundle journal, String[] keys, Profile.Discoveries into ) {
		String[] classes = journal.getStringArray( keys[0] );
		boolean[] seen = journal.getBooleanArray( keys[1] );
		int[] counts = journal.getIntArray( keys[2] );
		for (int i = 0; i < classes.length; i++) {
			if (seen[i]) into.seen.add( classes[i] );
			if (counts[i] > 0) into.counts.put( classes[i], counts[i] );
		}
	}

	//merged는 이 기기의 기록을 합친 것이어야 한다. 빠진 기록을 지우는 일은 순위표에서 밀려난 것뿐이다
	static void apply( Profile merged ) {
		applyBadges( merged );
		applyLegacy( merged );
		applyJournal( merged );
		applyRankings( merged );
	}

	private static void applyBadges( Profile merged ) {
		HashSet<Badges.Badge> badges = new HashSet<>();
		for (String name : merged.badges) {
			Badges.Badge badge = Badges.byName( name );
			if (badge != null) badges.add( badge );
		}
		Badges.addGlobal( badges );
		Badges.saveGlobal();
	}

	//만난 숨겨진 보스로 도감을 채우므로 일지보다 먼저 한다
	private static void applyLegacy( Profile merged ) {
		Legacy.load();
		Bundle legacy = new Bundle();
		Legacy.store( legacy );
		legacy.put( FIRST_KILLS, merged.firstKills.toArray( new String[0] ) );
		legacy.put( MET_BOSSES, merged.metBosses.toArray( new String[0] ) );
		legacy.put( HEROES, merged.heroes.toArray( new String[0] ) );
		legacy.put( TALLIES, Profile.toBundleOf( merged.tallies ) );
		Legacy.restore( legacy );
		Legacy.save();
		ObolLink.receive( merged.obols );
	}

	private static void applyJournal( Profile merged ) {
		Journal.loadGlobal();
		Bundle journal = new Bundle();
		writeDiscoveries( journal, CATALOG, merged.items );
		writeDiscoveries( journal, BESTIARY, merged.foes );

		Map<String, Bundle> documents = new LinkedHashMap<>();
		for (Map.Entry<String, Integer> page : merged.pages.entrySet()) {
			int split = page.getKey().indexOf( '/' );
			String doc = page.getKey().substring( 0, split );
			if (!documents.containsKey( doc )) documents.put( doc, new Bundle() );
			documents.get( doc ).put( page.getKey().substring( split + 1 ), page.getValue() );
		}
		Bundle allDocuments = new Bundle();
		for (Map.Entry<String, Bundle> doc : documents.entrySet()) allDocuments.put( doc.getKey(), doc.getValue() );
		journal.put( DOCUMENTS, allDocuments );
		journal.put( DUNGEONS, merged.dungeons.toArray( new String[0] ) );

		Catalog.restore( journal );
		Bestiary.restore( journal );
		Document.restore( journal );
		Extras.restoreGlobal( journal );
		Journal.saveGlobal( true );
	}

	//옛 버전이 올린 옛 클래스 이름과 지금 이름이 함께 있으면 한 종류이므로 합친다
	private static void writeDiscoveries( Bundle journal, String[] keys, Profile.Discoveries from ) {
		HashSet<String> names = new HashSet<>( from.seen );
		names.addAll( from.counts.keySet() );
		String[] all = names.toArray( new String[0] );
		Bundle lookup = new Bundle();
		lookup.put( keys[0], all );
		Class<?>[] classes = lookup.getClassArray( keys[0] );

		Map<Class<?>, Integer> counts = new LinkedHashMap<>();
		HashSet<Class<?>> seen = new HashSet<>();
		for (int i = 0; i < all.length; i++) {
			if (classes[i] == null) continue;
			Integer count = from.counts.get( all[i] ), known = counts.get( classes[i] );
			counts.put( classes[i], Math.max( count == null ? 0 : count, known == null ? 0 : known ) );
			if (from.seen.contains( all[i] )) seen.add( classes[i] );
		}

		Class<?>[] kinds = counts.keySet().toArray( new Class<?>[0] );
		boolean[] kindSeen = new boolean[kinds.length];
		int[] kindCounts = new int[kinds.length];
		for (int i = 0; i < kinds.length; i++) {
			kindSeen[i] = seen.contains( kinds[i] );
			kindCounts[i] = counts.get( kinds[i] );
		}
		journal.put( keys[0], kinds );
		journal.put( keys[1], kindSeen );
		journal.put( keys[2], kindCounts );
	}

	private static void applyRankings( Profile merged ) {
		Rankings rankings = Rankings.INSTANCE;
		rankings.load();
		Rankings.Record latest = rankings.lastRecord >= 0 && rankings.lastRecord < rankings.records.size()
				? rankings.records.get( rankings.lastRecord ) : null;

		//비긴 기록은 최근 판이 위에 오던 차례를 지키도록 있던 기록을 있던 차례대로 앞에 둔다
		ArrayList<Rankings.Record> records = new ArrayList<>();
		HashSet<String> known = new HashSet<>();
		for (Rankings.Record record : rankings.records) {
			if (record == latest || merged.records.containsKey( record.gameID )) records.add( record );
			known.add( record.gameID );
		}
		for (Map.Entry<String, Bundle> e : merged.records.entrySet()) {
			if (known.contains( e.getKey() ) || !playable( Profile.heroOf( e.getValue() ) )) continue;
			Rankings.Record record = new Rankings.Record();
			record.restoreFromBundle( e.getValue() );
			records.add( record );
		}
		Collections.sort( records, Rankings.scoreComparator );
		rankings.records = records;

		//방금 끝난 판은 순위에서 밀려나도 한 번은 보여야 하므로 그 바로 위 기록이 대신 빠진다
		if (latest != null && !merged.records.containsKey( latest.gameID )) {
			List<Rankings.Record> table = rankings.forClass( Rankings.Category.of( latest ), latest.heroClass );
			if (table.size() > Rankings.CLASS_TABLE_SIZE) {
				table.remove( latest );
				records.remove( table.get( table.size() - 1 ) );
			}
		}

		rankings.lastRecord = latest == null ? -1 : records.indexOf( latest );
		rankings.totalNumber = merged.totalGames;
		rankings.wonNumber = merged.wonGames;
		rankings.save();
	}

	private static boolean playable( String heroClass ) {
		try {
			HeroClass.valueOf( heroClass );
			return true;
		} catch (IllegalArgumentException e) {
			return false;
		}
	}
}
