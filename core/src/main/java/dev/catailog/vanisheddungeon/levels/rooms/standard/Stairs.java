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

package dev.catailog.vanisheddungeon.levels.rooms.standard;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import com.watabou.utils.Point;

import java.util.Collection;

//입구, 출구 계단의 자리 규칙과 놓기. 모든 방이 같은 규칙을 쓰고, 방은 구역과 고르는 순서만 정한다
public final class Stairs {

	private Stairs() {
	}

	public interface Terrains {
		int at( int x, int y );
	}

	public static Terrains of( Level level ) {
		return ( x, y ) -> x < 0 || y < 0 || x >= level.width() || y >= level.height()
				? Terrain.WALL : level.map[x + y * level.width()];
	}

	public static boolean isStair( int terrain ) {
		return terrain == Terrain.ENTRANCE || terrain == Terrain.ENTRANCE_SP || terrain == Terrain.EXIT
				|| terrain == Terrain.LOCKED_EXIT || terrain == Terrain.UNLOCKED_EXIT;
	}

	//바로 위의 계단을 가리는 지형. 옷장은 책장 칸이다
	public static boolean wallLike( int terrain ) {
		return terrain == Terrain.WALL || terrain == Terrain.WALL_DECO || terrain == Terrain.BOOKSHELF;
	}

	private static boolean blocks( int terrain ) {
		return Level.obstacle( terrain ) || terrain == Terrain.ALCHEMY;
	}

	private static boolean walkable( int terrain ) {
		int flags = Terrain.flags[terrain];
		return (flags & Terrain.PASSABLE) != 0 && (flags & Terrain.PIT) == 0;
	}

	private static final int[][] ORTHOGONAL = { {0, -1}, {0, 1}, {-1, 0}, {1, 0} };

	//장애물 그림은 위 칸으로만 올라가므로 대각선 이웃의 장애물은 계단을 가리지 않는다.
	//doors는 문 자리다. 글자 지도 방은 지도의 문 자리 전부, 다른 방은 실제로 난 문이다
	public static boolean allowed( Terrains t, int x, int y, Collection<? extends Point> doors ) {
		int here = t.at( x, y );
		if (here != Terrain.EMPTY && here != Terrain.EMPTY_SP && here != Terrain.EMPTY_DECO) return false;
		if (wallLike( t.at( x, y + 1 ) )) return false;
		for (int[] d : ORTHOGONAL) {
			if (blocks( t.at( x + d[0], y + d[1] ) )) return false;
		}
		for (Point door : doors) {
			if (Math.abs( door.x - x ) + Math.abs( door.y - y ) <= 1) return false;
		}
		boolean narrowAcross = !walkable( t.at( x - 1, y ) ) && !walkable( t.at( x + 1, y ) );
		boolean narrowAlong = !walkable( t.at( x, y - 1 ) ) && !walkable( t.at( x, y + 1 ) );
		return !narrowAcross && !narrowAlong;
	}

	//출구는 설치물 층이 밑 바닥을 기억해 그 위에 그리므로 특수 바닥 계단이 따로 없다
	public static void place( Level level, StandardRoom room, int cell ) {
		if (room.isEntrance()) {
			Painter.set( level, cell, level.map[cell] == Terrain.EMPTY_SP ? Terrain.ENTRANCE_SP : Terrain.ENTRANCE );
			level.transitions.add( new LevelTransition( level, cell, Dungeon.depth == 1
					? LevelTransition.Type.SURFACE : LevelTransition.Type.REGULAR_ENTRANCE ) );
		} else {
			Painter.set( level, cell, Terrain.EXIT );
			level.transitions.add( new LevelTransition( level, cell, LevelTransition.Type.REGULAR_EXIT ) );
		}
	}

	//방을 다 칠한 뒤 층 전체에 더하는 것이 피할 계단 둘레. diagonal이 아니면 상하좌우만 본다
	public static boolean near( Level level, int cell, boolean diagonal ) {
		int w = level.width();
		int x = cell % w, y = cell / w;
		for (int dy = -1; dy <= 1; dy++) {
			for (int dx = -1; dx <= 1; dx++) {
				if (dx == 0 && dy == 0 || !diagonal && dx != 0 && dy != 0) continue;
				int nx = x + dx, ny = y + dy;
				if (nx < 0 || ny < 0 || nx >= w || ny >= level.height()) continue;
				if (isStair( level.map[nx + ny * w] )) return true;
			}
		}
		return false;
	}
}
