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

//판마다 게임 기록 줄을 모아 두고 세이브에 함께 저장한다(기록 창)
public class GLogHistory {

	public static final int MAX_ENTRIES = 1000;

	//세이브에 비트로 남으므로 번호를 바꾸지 않는다
	public enum Tag {
		GOOD(0), BAD(1), WARNING(2), NORMAL(4),
		MONSTER(7), NPC(8), ITEM(9), HERO(6), DUNGEON(11);

		public static final Tag[] TOPICS = { MONSTER, NPC, ITEM, HERO, DUNGEON };

		private final int index;

		Tag( int index ) {
			this.index = index;
		}

		public int bit() {
			return 1 << index;
		}
	}

	//예전 분류: 강조(3), 대사(5), 상태 효과(10), 함정(12), 식물(13), 그 밖(14)
	private static final int OLD_HIGHLIGHT = 1 << 3;
	private static final int OLD_BUFF = 1 << 10;
	private static final int OLD_DUNGEON = 1 << 12 | 1 << 13 | 1 << 14;

	private static int convertOld( int tags ) {
		if ((tags & OLD_HIGHLIGHT) != 0) tags |= Tag.NORMAL.bit();
		if ((tags & OLD_BUFF) != 0) tags |= Tag.HERO.bit();
		if ((tags & OLD_DUNGEON) != 0) tags |= Tag.DUNGEON.bit();
		return tags;
	}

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
			for (Tag t : new Tag[]{ Tag.GOOD, Tag.BAD, Tag.WARNING }) {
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
			tags = convertOld( bundle.getInt( TAGS ) );
			realTime = bundle.getLong( REAL_TIME );
			turn = bundle.getInt( TURN );
			depth = bundle.getInt( DEPTH );
		}
	}

	private static final ArrayList<Entry> entries = new ArrayList<>();

	public static synchronized ArrayList<Entry> entries() {
		return new ArrayList<>( entries );
	}

	public static synchronized void clear() {
		entries.clear();
	}

	static synchronized void record( String text, int topics ) {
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
		}
		if (text.trim().isEmpty()) return;

		e.text = text;
		e.tags = colour.bit() | (topics == 0 ? source().bit() : topicBits( topics ));
		e.realTime = System.currentTimeMillis();
		e.turn = (int) Statistics.elapsed();
		e.depth = Dungeon.depth;

		entries.add( e );
		while (entries.size() > MAX_ENTRIES) entries.remove( 0 );
	}

	private static int topicBits( int topics ) {
		int bits = 0;
		if ((topics & GLog.MONSTER) != 0) bits |= Tag.MONSTER.bit();
		if ((topics & GLog.NPC) != 0)     bits |= Tag.NPC.bit();
		if ((topics & GLog.ITEM) != 0)    bits |= Tag.ITEM.bit();
		if ((topics & GLog.HERO) != 0)    bits |= Tag.HERO.bit();
		if ((topics & GLog.DUNGEON) != 0) bits |= Tag.DUNGEON.bit();
		return bits;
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
			} else if (c.contains( ".levels.traps." )) {
				return Tag.DUNGEON;
			}
		}
		return first == null ? Tag.DUNGEON : first;
	}

	private static Tag topicOf( String c ) {
		if (c.contains( ".actors.mobs.npcs." )) return Tag.NPC;
		if (c.contains( ".actors.mobs." ) || c.contains( ".sprites." )) return Tag.MONSTER;
		if (c.contains( ".actors.hero." ) || c.contains( ".actors.buffs." )) return Tag.HERO;
		if (c.contains( ".items." )) return Tag.ITEM;
		return Tag.DUNGEON;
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
