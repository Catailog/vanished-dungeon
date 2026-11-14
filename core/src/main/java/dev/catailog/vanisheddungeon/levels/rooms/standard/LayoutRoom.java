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

import dev.catailog.vanisheddungeon.actors.blobs.Alchemy;
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.levels.rooms.Room;
import com.watabou.utils.Point;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

//글자 지도 그대로 그리는 방. 지도의 테두리 줄이 방의 벽이고, 테두리의 +만 문 자리다.
//문 자리 바로 안쪽 칸은 걸어 들어갈 수 있어야 하고, 문이 나도 지도 그대로 둔다
public abstract class LayoutRoom extends StandardRoom {

	protected abstract String[] layout();

	@Override
	public float[] sizeCatProbs() {
		return new float[]{1, 0, 0};
	}

	@Override
	public int minWidth() { return layout()[0].length(); }
	@Override
	public int maxWidth() { return minWidth(); }
	@Override
	public int minHeight() { return layout().length; }
	@Override
	public int maxHeight() { return minHeight(); }

	@Override
	public boolean canMerge( Level l, Room other, Point p, int mergeTerrain ) {
		return false;
	}

	@Override
	public boolean canConnect( Point p ) {
		return super.canConnect( p ) && doorSpot( charAt( p.x - left, p.y - top ) );
	}

	@Override
	public boolean hasDoorSpot( int direction ) {
		String[] rows = layout();
		int w = rows[0].length(), h = rows.length;
		int along = direction == TOP || direction == BOTTOM ? w : h;
		for (int i = 1; i < along - 1; i++) {
			int x = direction == LEFT ? 0 : direction == RIGHT ? w - 1 : i;
			int y = direction == TOP ? 0 : direction == BOTTOM ? h - 1 : i;
			if (doorSpot( rows[y].charAt( x ) )) return true;
		}
		return false;
	}

	//d는 문이 나지 않으면 장식 벽으로 남는 문 자리
	private static boolean doorSpot( char c ) {
		return c == '+' || c == 'd';
	}

	private boolean onRing( int x, int y ) {
		return x == 0 || y == 0 || x == width() - 1 || y == height() - 1;
	}

	@Override
	public void paint( Level level ) {
		String[] rows = layout();
		for (int y = 0; y < rows.length; y++) {
			for (int x = 0; x < rows[y].length(); x++) {
				int cell = level.pointToCell( new Point( left + x, top + y ) );
				if (onRing( x, y )) {
					char c = rows[y].charAt( x );
					Painter.set( level, cell, c == 'D' || c == 'd' ? Terrain.WALL_DECO : Terrain.WALL );
					continue;
				}
				int terrain = terrain( rows[y].charAt( x ) );
				if (terrain == Terrain.STATUE) terrain = level.statueTerrain();
				//장애물과 풀은 밑 바닥을 먼저 깔고 얹어 밑 바닥을 기억하게 한다
				if (Level.onFloor( terrain )) level.map[cell] = floorUnder( level, x, y, terrain );
				Painter.set( level, cell, terrain );
				if (terrain == Terrain.ALCHEMY) Blob.seed( cell, 1, Alchemy.class, level );
				int sign = sign( rows[y].charAt( x ) );
				if (sign != Level.NO_VARIANT) level.fixSign( cell, sign );
			}
		}
		for (Door door : connected.values()) {
			door.set( Door.Type.REGULAR );
		}
	}

	private static final int[] FLOORS = { Terrain.EMPTY, Terrain.EMPTY_SP, Terrain.EMPTY_DECO, Terrain.WATER };

	//지도에는 장애물과 설치물 밑 바닥이 없어서 상하좌우에 가장 많은 바닥으로 정한다(물 가운데 석상은 물 위). 같으면 맨바닥이다.
	//매다는 장애물은 낭떠러지 위, 풀과 불씨는 맨바닥 위다
	private int floorUnder( Level level, int x, int y, int terrain ) {
		int floor = level.defaultFloor( terrain );
		if (!Level.obstacle( terrain ) && !Level.fixture( terrain ) || floor == Terrain.CHASM) return floor;
		int[] count = new int[FLOORS.length];
		for (int[] d : new int[][]{ {0, -1}, {0, 1}, {-1, 0}, {1, 0} }) {
			int near = terrain( charAt( x + d[0], y + d[1] ) );
			for (int i = 0; i < FLOORS.length; i++) {
				if (near == FLOORS[i]) count[i]++;
			}
		}
		int best = 0;
		for (int i = 1; i < FLOORS.length; i++) {
			if (count[i] > count[best]) best = i;
		}
		return FLOORS[best];
	}

	private char charAt( int x, int y ) {
		return charAt( layout(), x, y );
	}

	protected static char charAt( String[] rows, int x, int y ) {
		return y >= 0 && y < rows.length && x >= 0 && x < rows[y].length() ? rows[y].charAt( x ) : '#';
	}

	//계단은 실제로 난 문이 아니라 지도의 문 자리 전부(바깥 벽의 +, d와 안쪽 문)를 피한다. 그래서 문이 어디 나든 자리가 미리 정해진다
	@Override
	protected Collection<Point> stairDoorSpots() {
		ArrayList<Point> spots = new ArrayList<>();
		for (Point p : doorSpots( layout() )) spots.add( new Point( left + p.x, top + p.y ) );
		return spots;
	}

	private static ArrayList<Point> doorSpots( String[] rows ) {
		ArrayList<Point> spots = new ArrayList<>();
		for (int y = 0; y < rows.length; y++) {
			for (int x = 0; x < rows[y].length(); x++) {
				if (doorSpot( rows[y].charAt( x ) )) spots.add( new Point( x, y ) );
			}
		}
		return spots;
	}

	//지도 좌표(바깥 벽 포함, 왼쪽 위가 0,0)로 정하는 계단 구역과 고르는 순서. 방마다 덮어쓴다
	protected boolean stairZoneAt( String[] map, int x, int y ) {
		return true;
	}

	protected float stairOrderAt( String[] map, int x, int y ) {
		float dx = x - (map[0].length() - 1) / 2f;
		float dy = y - (map.length - 1) / 2f;
		return dx * dx + dy * dy;
	}

	@Override
	protected final boolean stairZone( Level level, Point p ) {
		return stairZoneAt( layout(), p.x - left, p.y - top );
	}

	@Override
	protected final float stairOrder( Level level, Point p ) {
		return stairOrderAt( layout(), p.x - left, p.y - top );
	}

	@Override
	public boolean canHoldStairs() {
		String[] map = layout();
		return stairSize( map[0].length(), map.length ) && !stairSpots( map ).isEmpty();
	}

	//계단 자리가 나도 계단 방으로 뽑지 않는 크기
	protected boolean stairSize( int w, int h ) {
		return true;
	}

	//칠한 지형과 같은 규칙으로 지도에서 바로 찾은 계단 후보(지도 좌표). 바깥 벽의 문 자리는 문이 나지 않은 벽으로 본다
	public List<Point> stairSpots( String[] map ) {
		Stairs.Terrains terrains = ( x, y ) -> {
			char c = charAt( map, x, y );
			boolean ring = x <= 0 || y <= 0 || x >= map[0].length() - 1 || y >= map.length - 1;
			return ring ? (c == 'D' || c == 'd' ? Terrain.WALL_DECO : Terrain.WALL) : terrain( c );
		};
		ArrayList<Point> doors = doorSpots( map );
		ArrayList<Point> spots = new ArrayList<>();
		for (int y = 1; y < map.length - 1; y++) {
			for (int x = 1; x < map[0].length() - 1; x++) {
				if (stairZoneAt( map, x, y ) && Stairs.allowed( terrains, x, y, doors )) spots.add( new Point( x, y ) );
			}
		}
		return spots;
	}

	//석영 계열 층의 표지판(지역 장식 대체 칸)을 종류째 정해 두는 글자
	private static int sign( char c ) {
		switch (c) {
			case '>': return Level.SIGN_ARROW;
			case '!': return Level.SIGN_ROCKFALL;
			case 'x': return Level.SIGN_PROHIBITION;
			default: return Level.NO_VARIANT;
		}
	}

	private static int terrain( char c ) {
		switch (c) {
			case '#': return Terrain.WALL;
			case 'D': return Terrain.WALL_DECO;
			case '+': return Terrain.DOOR;
			case ':': return Terrain.CHASM;
			case 'e': return Terrain.EMBERS;
			case 'S': return Terrain.STATUE;
			case 'P': return Terrain.STATUE_SP;
			case 'R': return Terrain.REGION_DECO;
			case 'A': case '>': case '!': case 'x': return Terrain.REGION_DECO_ALT;
			case 'B': return Terrain.BOOKSHELF;
			case 's': return Terrain.EMPTY_SP;
			case ',': return Terrain.EMPTY_DECO;
			case '^': return Terrain.HIGH_GRASS;
			case '"': return Terrain.GRASS;
			case '~': return Terrain.WATER;
			case 'a': return Terrain.ALCHEMY;
			default: return Terrain.EMPTY;
		}
	}
}
