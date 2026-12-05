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

package dev.catailog.vanisheddungeon.utils;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.Statistics;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.regex.Pattern;

//판마다 게임 기록 줄을 모아 두고 세이브에 함께 저장한다(기록 창)
public class GLogHistory {

	public static final int MAX_ENTRIES = 1000;

	public enum Tag {
		//글자 색에 따른 종류
		GOOD, BAD, WARNING, HIGHLIGHT, NORMAL,
		//누가 남긴 기록인지
		DIALOGUE, HERO, MONSTER, NPC, ITEM, BUFF, TERRAIN, TRAP, PLANT, OTHER;

		public int bit() {
			return 1 << ordinal();
		}

		public boolean isKind() {
			return ordinal() <= NORMAL.ordinal();
		}
	}

	//기록마다 종류 하나와 주제 하나가 붙는다
	public static final int KIND_MASK = (1 << (Tag.NORMAL.ordinal() + 1)) - 1;
	public static final int TOPIC_MASK = ~KIND_MASK;

	public static class Entry implements Bundlable {

		public String text;
		public int tags;
		public long realTime;
		public int turn;
		public int depth;

		public boolean has( Tag tag ) {
			return (tags & tag.bit()) != 0;
		}

		public Tag colour() {
			for (Tag t : new Tag[]{ Tag.GOOD, Tag.BAD, Tag.WARNING, Tag.HIGHLIGHT }) {
				if (has( t )) return t;
			}
			return Tag.NORMAL;
		}

		private static final String TEXT = "text";
		private static final String TAGS = "tags";
		private static final String REAL_TIME = "real_time";
		private static final String TURN = "turn";
		private static final String DEPTH = "depth";

		@Override
		public void storeInBundle( Bundle bundle ) {
			bundle.put( TEXT, text );
			bundle.put( TAGS, tags );
			bundle.put( REAL_TIME, realTime );
			bundle.put( TURN, turn );
			bundle.put( DEPTH, depth );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			text = bundle.getString( TEXT );
			tags = bundle.getInt( TAGS );
			realTime = bundle.getLong( REAL_TIME );
			turn = bundle.getInt( TURN );
			depth = bundle.getInt( DEPTH );
		}
	}

	private static final ArrayList<Entry> entries = new ArrayList<>();

	//몬스터의 외침은 "이름: "말"" 꼴로 남는다
	private static final Pattern SPEECH = Pattern.compile( "^[^\"]{1,40}: \".*" );

	public static synchronized ArrayList<Entry> entries() {
		return new ArrayList<>( entries );
	}

	public static synchronized void clear() {
		entries.clear();
	}

	static synchronized void record( String text ) {
		if (text == null || text.equals( GLog.NEW_LINE )) return;

		Entry e = new Entry();
		Tag colour = Tag.NORMAL;
		if (text.startsWith( GLog.POSITIVE )) {
			colour = Tag.GOOD;
			text = text.substring( GLog.POSITIVE.length() );
		} else if (text.startsWith( GLog.NEGATIVE )) {
			colour = Tag.BAD;
			text = text.substring( GLog.NEGATIVE.length() );
		} else if (text.startsWith( GLog.WARNING )) {
			colour = Tag.WARNING;
			text = text.substring( GLog.WARNING.length() );
		} else if (text.startsWith( GLog.HIGHLIGHT )) {
			colour = Tag.HIGHLIGHT;
			text = text.substring( GLog.HIGHLIGHT.length() );
		}
		if (text.trim().isEmpty()) return;

		e.text = text;
		e.tags = colour.bit() | source().bit();
		if (SPEECH.matcher( text ).matches() || calledFrom( "yell" )) e.tags |= Tag.DIALOGUE.bit();
		e.realTime = System.currentTimeMillis();
		e.turn = (int) Statistics.elapsed();
		e.depth = Dungeon.depth;

		entries.add( e );
		while (entries.size() > MAX_ENTRIES) entries.remove( 0 );
	}

	//기록을 남긴 코드가 게임의 어느 부분인지로 주제를 정한다
	private static Tag source() {
		Tag first = null;
		for (StackTraceElement el : new Throwable().getStackTrace()) {
			String c = el.getClassName();
			if (c.startsWith( GLog.class.getName() ) || c.startsWith( GLogHistory.class.getName() )
					|| c.contains( ".messages." )) {
				continue;
			}
			Tag t = topicOf( c );
			if (first == null) {
				first = t;
				if (first != Tag.ITEM) return first;
			//함정이 순간이동 주문서, 폭탄, 충격파 같은 아이템 효과를 빌려 쓰면 그 줄도 함정 기록이다
			} else if (t == Tag.TRAP) {
				return Tag.TRAP;
			}
		}
		return first == null ? Tag.OTHER : first;
	}

	private static Tag topicOf( String c ) {
		if (c.contains( ".actors.mobs.npcs." )) return Tag.NPC;
		if (c.contains( ".actors.mobs." )) return Tag.MONSTER;
		if (c.contains( ".actors.hero." )) return Tag.HERO;
		if (c.contains( ".actors.buffs." )) return Tag.BUFF;
		if (c.contains( ".actors.blobs." )) return Tag.TERRAIN;
		if (c.contains( ".items." )) return Tag.ITEM;
		if (c.contains( ".levels.traps." )) return Tag.TRAP;
		if (c.contains( ".levels." )) return Tag.TERRAIN;
		if (c.contains( ".plants." )) return Tag.PLANT;
		return Tag.OTHER;
	}

	private static boolean calledFrom( String method ) {
		StackTraceElement[] st = new Throwable().getStackTrace();
		for (int i = 0; i < Math.min( st.length, 8 ); i++) {
			if (st[i].getMethodName().equals( method )) return true;
		}
		return false;
	}

	private static final String ENTRIES = "log_history";

	public static synchronized void storeInBundle( Bundle bundle ) {
		bundle.put( ENTRIES, entries );
	}

	public static synchronized void restoreFromBundle( Bundle bundle ) {
		entries.clear();
		if (!bundle.contains( ENTRIES )) return;
		for (Bundlable b : bundle.getCollection( ENTRIES )) {
			if (b instanceof Entry) entries.add( (Entry) b );
		}
	}
}
