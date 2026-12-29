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
import dev.catailog.vanisheddungeon.Rankings;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

//판이 끝나도 남는 기록: 순위표, 배지, 일지, 오볼. 두 기기의 것을 어떤 순서로 몇 번을 합쳐도 같은 결과가 나오게,
//모은 것은 합집합으로, 수는 큰 쪽으로 합친다. 이 버전이 모르는 이름도 버리지 않도록 이름은 모두 글자로 다룬다
public final class Profile {

	//순위표 기록. 열쇠는 판마다 붙는 gameID
	final TreeMap<String, Bundle> records = new TreeMap<>();
	int totalGames;
	int wonGames;

	final TreeSet<String> badges = new TreeSet<>();

	final Discoveries items = new Discoveries();
	final Discoveries foes = new Discoveries();
	//"문서/쪽"과 찾음, 읽음 상태
	final TreeMap<String, Integer> pages = new TreeMap<>();
	final TreeSet<String> dungeons = new TreeSet<>();

	//처음 잡은 숨겨진 보스와 만난 숨겨진 보스
	final TreeSet<String> firstKills = new TreeSet<>();
	final TreeSet<String> metBosses = new TreeSet<>();
	//오볼로 해금한 영웅
	final TreeSet<String> heroes = new TreeSet<>();
	final TreeMap<String, Integer> tallies = new TreeMap<>();
	final Obols obols = new Obols();

	//도감 한쪽: 본 것과 종류마다 센 수
	static final class Discoveries {
		final TreeSet<String> seen = new TreeSet<>();
		final TreeMap<String, Integer> counts = new TreeMap<>();

		void add( Discoveries other ) {
			seen.addAll( other.seen );
			addMax( counts, other.counts );
		}

		Bundle toBundle() {
			Bundle bundle = new Bundle();
			put( bundle, SEEN, seen );
			bundle.put( COUNTS, toBundleOf( counts ) );
			return bundle;
		}

		void read( Bundle bundle ) {
			seen.addAll( strings( bundle, SEEN ) );
			readInts( bundle, COUNTS, counts );
		}

		boolean sameAs( Discoveries other ) {
			return seen.equals( other.seen ) && counts.equals( other.counts );
		}
	}

	public static Profile merge( Profile a, Profile b ) {
		Profile result = new Profile();
		for (Profile p : new Profile[]{ a, b }) {
			for (Map.Entry<String, Bundle> r : p.records.entrySet()) {
				if (!result.records.containsKey( r.getKey() )) result.records.put( r.getKey(), r.getValue() );
			}
			result.totalGames = Math.max( result.totalGames, p.totalGames );
			result.wonGames = Math.max( result.wonGames, p.wonGames );
			result.badges.addAll( p.badges );
			result.items.add( p.items );
			result.foes.add( p.foes );
			addMax( result.pages, p.pages );
			result.dungeons.addAll( p.dungeons );
			result.firstKills.addAll( p.firstKills );
			result.metBosses.addAll( p.metBosses );
			result.heroes.addAll( p.heroes );
			addMax( result.tallies, p.tallies );
			result.obols.add( p.obols );
		}
		result.trimRecords();
		return result;
	}

	private static final class Ranked {
		final String id;
		final Rankings.Record record = new Rankings.Record();

		Ranked( String id, Bundle bundle ) {
			this.id = id;
			record.restoreFromBundle( bundle );
		}
	}

	//순위표처럼 종류와 영웅마다 정해진 수만 남긴다. 끝까지 비기면 gameID로 정해, 어느 기기에서 추려도 같은 기록이 남는다
	private void trimRecords() {
		HashMap<String, List<Ranked>> tables = new HashMap<>();
		int normal = 0, normalWon = 0;
		for (Map.Entry<String, Bundle> e : records.entrySet()) {
			Ranked ranked = new Ranked( e.getKey(), e.getValue() );
			Rankings.Category category = Rankings.Category.of( ranked.record );
			//이 버전이 모르는 영웅은 다른 영웅으로 읽히므로 저장된 이름으로 나눈다
			String table = category + " " + heroOf( e.getValue() );
			if (!tables.containsKey( table )) tables.put( table, new ArrayList<>() );
			tables.get( table ).add( ranked );
			if (category == Rankings.Category.NORMAL) {
				normal++;
				if (ranked.record.win) normalWon++;
			}
		}
		for (List<Ranked> table : tables.values()) {
			if (table.size() <= Rankings.CLASS_TABLE_SIZE) continue;
			Collections.sort( table, ( a, b ) -> {
				int result = Rankings.scoreComparator.compare( a.record, b.record );
				return result != 0 ? result : a.id.compareTo( b.id );
			} );
			for (Ranked dropped : table.subList( Rankings.CLASS_TABLE_SIZE, table.size() )) {
				records.remove( dropped.id );
				if (Rankings.Category.of( dropped.record ) == Rankings.Category.NORMAL) {
					normal--;
					if (dropped.record.win) normalWon--;
				}
			}
		}
		//따로 쌓은 두 순위표를 합치면 남은 기록이 센 수보다 많을 수 있다
		totalGames = Math.max( totalGames, normal );
		wonGames = Math.max( wonGames, normalWon );
	}

	static String heroOf( Bundle record ) {
		return record.getString( "class" );
	}

	//같은 gameID는 같은 판이라 속은 견주지 않는다
	public boolean sameAs( Profile other ) {
		return records.keySet().equals( other.records.keySet() )
				&& totalGames == other.totalGames && wonGames == other.wonGames
				&& badges.equals( other.badges )
				&& items.sameAs( other.items ) && foes.sameAs( other.foes )
				&& pages.equals( other.pages ) && dungeons.equals( other.dungeons )
				&& firstKills.equals( other.firstKills ) && metBosses.equals( other.metBosses )
				&& heroes.equals( other.heroes ) && tallies.equals( other.tallies )
				&& obols.sameAs( other.obols );
	}

	private static final String RECORDS     = "records";
	private static final String TOTAL       = "total";
	private static final String WON         = "won";
	private static final String BADGES      = "badges";
	private static final String ITEMS       = "items";
	private static final String FOES        = "foes";
	private static final String PAGES       = "pages";
	private static final String DUNGEONS    = "dungeons";
	private static final String FIRST_KILLS = "first_kills";
	private static final String MET_BOSSES  = "met_bosses";
	private static final String HEROES      = "heroes";
	private static final String TALLIES     = "tallies";
	private static final String OBOLS       = "obols";
	private static final String SEEN        = "seen";
	private static final String COUNTS      = "counts";

	public Bundle toBundle() {
		Bundle bundle = new Bundle();
		Bundle table = new Bundle();
		for (Map.Entry<String, Bundle> r : records.entrySet()) table.put( r.getKey(), r.getValue() );
		bundle.put( RECORDS, table );
		bundle.put( TOTAL, totalGames );
		bundle.put( WON, wonGames );
		put( bundle, BADGES, badges );
		bundle.put( ITEMS, items.toBundle() );
		bundle.put( FOES, foes.toBundle() );
		bundle.put( PAGES, toBundleOf( pages ) );
		put( bundle, DUNGEONS, dungeons );
		put( bundle, FIRST_KILLS, firstKills );
		put( bundle, MET_BOSSES, metBosses );
		put( bundle, HEROES, heroes );
		bundle.put( TALLIES, toBundleOf( tallies ) );
		bundle.put( OBOLS, obols.toBundle() );
		return bundle;
	}

	public static Profile from( Bundle bundle ) {
		Profile result = new Profile();
		Bundle table = bundle.getBundle( RECORDS );
		if (!table.isNull()) {
			for (String id : table.getKeys()) result.records.put( id, table.getBundle( id ) );
		}
		result.totalGames = bundle.getInt( TOTAL );
		result.wonGames = bundle.getInt( WON );
		result.badges.addAll( strings( bundle, BADGES ) );
		if (bundle.contains( ITEMS )) result.items.read( bundle.getBundle( ITEMS ) );
		if (bundle.contains( FOES )) result.foes.read( bundle.getBundle( FOES ) );
		readInts( bundle, PAGES, result.pages );
		result.dungeons.addAll( strings( bundle, DUNGEONS ) );
		result.firstKills.addAll( strings( bundle, FIRST_KILLS ) );
		result.metBosses.addAll( strings( bundle, MET_BOSSES ) );
		result.heroes.addAll( strings( bundle, HEROES ) );
		readInts( bundle, TALLIES, result.tallies );
		result.obols.add( Obols.from( bundle.getBundle( OBOLS ) ) );
		return result;
	}

	static void addMax( Map<String, Integer> into, Map<String, Integer> from ) {
		for (Map.Entry<String, Integer> e : from.entrySet()) {
			Integer known = into.get( e.getKey() );
			if (known == null || known < e.getValue()) into.put( e.getKey(), e.getValue() );
		}
	}

	static List<String> strings( Bundle bundle, String key ) {
		return bundle.contains( key ) ? Arrays.asList( bundle.getStringArray( key ) ) : Collections.emptyList();
	}

	private static void put( Bundle bundle, String key, TreeSet<String> names ) {
		bundle.put( key, names.toArray( new String[0] ) );
	}

	static Bundle toBundleOf( Map<String, Integer> values ) {
		Bundle bundle = new Bundle();
		for (Map.Entry<String, Integer> e : values.entrySet()) bundle.put( e.getKey(), e.getValue() );
		return bundle;
	}

	static void readInts( Bundle bundle, String key, Map<String, Integer> into ) {
		if (!bundle.contains( key )) return;
		Bundle values = bundle.getBundle( key );
		for (String name : values.getKeys()) into.put( name, values.getInt( name ) );
	}
}
