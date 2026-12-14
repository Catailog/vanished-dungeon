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

package dev.catailog.vanisheddungeon.journal;

import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.ui.DungeonArea;
import com.watabou.utils.Bundle;

import java.util.EnumSet;

//한 번이라도 들어가 본 던전. 판과 상관없이 남는다
public class VisitedDungeons {

	private static final String VISITED = "visited_dungeons";

	private static final EnumSet<DungeonArea> visited = EnumSet.noneOf( DungeonArea.class );

	public static boolean contains( DungeonArea dungeon ) {
		return visited.contains( dungeon );
	}

	public static void visit( Level level ) {
		Journal.loadGlobal();
		DungeonArea dungeon = DungeonArea.of( level );
		if (dungeon != null && visited.add( dungeon )) {
			Journal.saveNeeded = true;
		}
	}

	public static void unlockAll() {
		visited.addAll( EnumSet.allOf( DungeonArea.class ) );
		Journal.saveNeeded = true;
	}

	public static void resetAll() {
		visited.clear();
		Journal.saveNeeded = true;
	}

	public static void store( Bundle bundle ) {
		String[] names = new String[visited.size()];
		int i = 0;
		for (DungeonArea d : visited) names[i++] = d.name();
		bundle.put( VISITED, names );
	}

	//Document보다 뒤에 불러야 한다. 이 기록이 없던 저장은 지역 소개 쪽으로 다섯 기본 던전만 연다
	public static void restore( Bundle bundle ) {
		visited.clear();
		if (bundle.contains( VISITED )) {
			for (String name : bundle.getStringArray( VISITED )) {
				try {
					visited.add( DungeonArea.valueOf( name ) );
				} catch (IllegalArgumentException e) {
					//사라진 던전 이름은 건너뛴다
				}
			}
			return;
		}
		for (DungeonArea d : DungeonArea.values()) {
			if (d.introPage != null && Document.INTROS.isPageFound( d.introPage )) {
				visited.add( d );
			}
		}
	}

}
