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
import dev.catailog.vanisheddungeon.tiles.custom.Carpet;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

//글자 지도 그대로 그리는 방. 지도의 테두리 줄이 방의 벽이고, 테두리의 +만 문 자리다.
//문 자리 바로 안쪽 칸은 걸어 들어갈 수 있어야 하고, 문이 나도 지도 그대로 둔다(문이 안 나 막다른 칸이 되면 막는다)
public abstract class LayoutRoom extends StandardRoom {

	protected abstract String[] layout();

	//지도가 가로로 길면 층이 옆으로만 넓어진다. 층을 지을 때 지도를 대각선으로 뒤집어(가로와 세로를 맞바꿔) 세로로도 놓고,
	//그다음 좌우나 위아래로도 뒤집어 모양을 다양하게 한다(둘을 함께 쓰면 90도, 180도, 270도 돌린 모습도 나온다).
	//방마다 지도 좌표로 정한 계단 구역과 순서는 바꾸기 전 지도로 묻고, 구역은 방과 같이 돌린다(stairZone).
	//빌더가 크기와 문 자리를 묻기 전에 정한다
	private boolean turned = false, mirroredX = false, mirroredY = false;

	//뒤집으면 어색한 방만 덮어쓴다
	protected boolean turnable() {
		return true;
	}

	//화살표 표지판은 좌우로 뒤집으면 방향이 틀어진다
	protected boolean mirrorableX() {
		return !hasGlyph( ">" );
	}

	//책장 앞면과 위쪽 장식 벽은 위아래로 뒤집으면 아래쪽 벽을 향한다
	protected boolean mirrorableY() {
		if (hasGlyph( "B>" )) return false;
		for (String[] rows : sampleLayouts()) {
			if (rows[0].indexOf( 'D' ) >= 0 || rows[0].indexOf( 'd' ) >= 0) return false;
		}
		return true;
	}

	//크기가 정해지기 전에 지도 글자를 볼 때 쓰는 지도들(크기가 바뀌는 방은 모든 크기)
	protected List<String[]> sampleLayouts() {
		return Collections.singletonList( layout() );
	}

	private boolean hasGlyph( String glyphs ) {
		for (String[] rows : sampleLayouts()) {
			for (String row : rows) {
				for (char c : glyphs.toCharArray()) {
					if (row.indexOf( c ) >= 0) return true;
				}
			}
		}
		return false;
	}

	protected final boolean turned() {
		return turned;
	}

	protected final boolean mirroredX() {
		return mirroredX;
	}

	protected final boolean mirroredY() {
		return mirroredY;
	}

	public void turn( boolean turned ) {
		this.turned = turned && turnable();
		orientedFrom = null;
	}

	//계단 방은 계단 자리가 남는 방향만 쓴다. 안 남으면 위아래 뒤집기, 대각선 뒤집기 차례로 푼다.
	//좌우 뒤집기는 계단 규칙이 좌우로 같아 자리가 그대로 남는다
	public void mirror( boolean x, boolean y ) {
		mirroredX = x && mirrorableX();
		mirroredY = y && mirrorableY();
		orientedFrom = null;
		if (stairRole() == StairRole.NONE) return;
		if (!canHoldStairs()) mirroredY = false;
		if (!canHoldStairs()) turned = false;
	}

	//방향마다 다른 수. 방향에 따라 달라지는 값을 기억해 둘 때 쓴다
	protected final int orientation() {
		return (turned ? 4 : 0) + (mirroredY ? 2 : 0) + (mirroredX ? 1 : 0);
	}

	private String[] orientedFrom, orientedMap;

	//방에 실제로 놓이는 지도
	protected final String[] map() {
		String[] rows = layout();
		if (!turned && !mirroredX && !mirroredY) return rows;
		if (rows != orientedFrom) {
			orientedMap = orient( rows );
			orientedFrom = rows;
		}
		return orientedMap;
	}

	//바꾸기 전 지도를 이 방의 방향으로 놓은 지도
	private String[] orient( String[] rows ) {
		if (!turned && !mirroredX && !mirroredY) return rows;
		int w = turned ? rows.length : rows[0].length(), h = turned ? rows[0].length() : rows.length;
		String[] out = new String[h];
		for (int y = 0; y < h; y++) {
			char[] line = new char[w];
			for (int x = 0; x < w; x++) {
				Point b = baseCell( x, y, w, h );
				line[x] = rows[b.y].charAt( b.x );
			}
			out[y] = new String( line );
		}
		return out;
	}

	//바꾸기 전 지도의 칸 (x, y)부터 w x h에 카펫을 깐다. 방의 방향대로 돌려 놓는다
	protected final void layCarpet( Level level, int x, int y, int w, int h ) {
		int pw = width(), ph = height();
		int minX = pw, minY = ph, maxX = -1, maxY = -1;
		for (int py = 0; py < ph; py++) {
			for (int px = 0; px < pw; px++) {
				Point b = baseCell( px, py, pw, ph );
				if (b.x < x || b.y < y || b.x >= x + w || b.y >= y + h) continue;
				minX = Math.min( minX, px );
				minY = Math.min( minY, py );
				maxX = Math.max( maxX, px );
				maxY = Math.max( maxY, py );
			}
		}
		if (maxX < 0) return;
		Carpet carpet = new Carpet();
		carpet.setRect( left + minX, top + minY, maxX - minX + 1, maxY - minY + 1 );
		level.customTiles.add( carpet );
	}

	//놓인 지도(w x h)의 칸이 바꾸기 전 지도의 어느 칸인지
	private Point baseCell( int x, int y, int w, int h ) {
		if (mirroredX) x = w - 1 - x;
		if (mirroredY) y = h - 1 - y;
		return turned ? new Point( y, x ) : new Point( x, y );
	}

	@Override
	public float[] sizeCatProbs() {
		return new float[]{1, 0, 0};
	}

	@Override
	public int minWidth() { return map()[0].length(); }
	@Override
	public int maxWidth() { return minWidth(); }
	@Override
	public int minHeight() { return map().length; }
	@Override
	public int maxHeight() { return minHeight(); }

	@Override
	public boolean canMerge( Level l, Room other, Point p, int mergeTerrain ) {
		return false;
	}

	@Override
	public boolean canConnect( Point p ) {
		return super.canConnect( p ) && doorSpot( charAt( map(), p.x - left, p.y - top ) );
	}

	@Override
	public boolean hasDoorSpot( int direction ) {
		String[] rows = map();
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

	@Override
	public void paint( Level level ) {
		String[] rows = map();
		int[][] painted = painted( level, rows );
		for (int y = 0; y < rows.length; y++) {
			for (int x = 0; x < rows[y].length(); x++) {
				int cell = level.pointToCell( new Point( left + x, top + y ) );
				int terrain = painted[y][x];
				if (ring( rows, x, y )) {
					Painter.set( level, cell, terrain );
					continue;
				}
				if (terrain == Terrain.STATUE) terrain = level.statueTerrain();
				//장애물과 풀은 밑 바닥을 먼저 깔고 얹어 밑 바닥을 기억하게 한다
				if (Level.onFloor( terrain )) level.map[cell] = floorUnder( level, rows, painted, x, y, terrain );
				Painter.set( level, cell, terrain );
				if (terrain == Terrain.ALCHEMY) Blob.seed( cell, 1, Alchemy.class, level );
				int sign = sign( rows[y].charAt( x ) );
				if (sign != Level.NO_VARIANT) level.fixVariant( cell, sign );
			}
		}
		for (Door door : connected.values()) {
			door.set( Door.Type.REGULAR );
		}
	}

	private int[][] painted( Level level, String[] rows ) {
		int[][] painted = new int[rows.length][];
		for (int y = 0; y < rows.length; y++) {
			painted[y] = new int[rows[y].length()];
			for (int x = 0; x < rows[y].length(); x++) {
				char c = rows[y].charAt( x );
				painted[y][x] = ring( rows, x, y ) ? ringTerrain( c ) : terrain( c );
				if (c == 'd' && plainDecoDoorSpots() && Random.Int( 2 ) == 0) painted[y][x] = Terrain.WALL;
			}
		}
		//위에서부터 메워야 위아래로 붙은 목 둘 중 아래 것이 위 것을 보고 벽이 된다
		for (int y = 1; y < rows.length - 1; y++) {
			for (int x = 1; x < rows[y].length() - 1; x++) {
				if (rows[y].charAt( x ) == NOOK) {
					painted[y][x] = nookObstacle( level, painted, x, y );
				} else if (closesNecks() && closedNeck( rows, x, y )) {
					painted[y][x] = neckFill( level, painted, x, y );
				}
			}
		}
		return painted;
	}

	//그 던전의 홈 장애물 하나를 칠할 때 고르는 글자. 맨바닥 위에 놓는다
	protected static final char NOOK = 'o';

	//문이 안 난 d 문 자리를 장식 벽과 보통 벽 중 던전 시드로 고르는 방만 덮어쓴다
	protected boolean plainDecoDoorSpots() {
		return false;
	}

	private boolean closedNeck( String[] rows, int x, int y ) {
		List<Point> doors = neckDoors( rows, x, y );
		if (doors.isEmpty()) return false;
		for (Point p : doors) {
			if (doorAt( left + p.x, top + p.y )) return false;
		}
		return true;
	}

	//바깥 벽 문 자리 바로 안쪽 칸(목)이 맞닿은 문 자리에 문이 안 나면 막다른 칸이 될 때 그 문 자리들을 돌려준다.
	//막다른 칸은 상하좌우 중 열린 쪽이 하나 이하인 칸이다. 바깥 벽(문이 안 난 문 자리 포함), 벽, 장식 벽, 책장이 막힌 쪽이다.
	//목은 그 문 자리 중 하나에 문이 날 때만 지도대로 두고, 아니면 그 한 칸만 막는다. 문 없이 파인 칸은 숨은 문 자리처럼 보인다
	public static List<Point> neckDoors( String[] rows, int x, int y ) {
		ArrayList<Point> doors = new ArrayList<>();
		if (ring( rows, x, y ) || !walkable( terrain( charAt( rows, x, y ) ) )) return doors;
		int open = 0;
		for (int[] d : ORTHOGONAL) {
			int nx = x + d[0], ny = y + d[1];
			char c = charAt( rows, nx, ny );
			if (ring( rows, nx, ny )) {
				if (doorSpot( c )) doors.add( new Point( nx, ny ) );
			} else if (!closed( c )) {
				open++;
			}
		}
		if (open > 1) doors.clear();
		return doors;
	}

	//막은 목은 방이 정한 지형이나 그 던전의 홈 장애물 하나로 메운다. 장애물은 위아래로 붙이면 겹쳐 보여서 위아래에 장애물이 있으면 벽이다
	private int neckFill( Level level, int[][] painted, int x, int y ) {
		int fill = neckTerrain();
		if (fill != ANY_NOOK_OBSTACLE && !Level.obstacle( fill )) return fill;
		if (Level.obstacle( painted[y - 1][x] ) || Level.obstacle( painted[y + 1][x] )) return Terrain.WALL;
		if (fill != ANY_NOOK_OBSTACLE) return fill;
		return nookObstacle( level, painted, x, y );
	}

	private int nookObstacle( Level level, int[][] painted, int x, int y ) {
		boolean besideChasm = false;
		for (int[] d : ORTHOGONAL) {
			besideChasm |= painted[y + d[1]][x + d[0]] == Terrain.CHASM;
		}
		ArrayList<Integer> kinds = new ArrayList<>();
		for (int terrain : level.nookObstacles( besideChasm )) {
			if (neckObstacle( terrain )) kinds.add( terrain );
		}
		return kinds.isEmpty() ? Terrain.WALL : Random.element( kinds );
	}

	//계단 자리를 미리 찾을 때는 막은 목을 장애물로 본다. 장애물이 벽보다 계단을 넓게 막아서, 실제로 벽이 놓여도 미리 찾은 자리를 쓸 수 있다
	private int plannedNeckFill() {
		int fill = neckTerrain();
		return fill != ANY_NOOK_OBSTACLE && !Level.obstacle( fill ) ? fill : Terrain.STATUE;
	}

	//막다른 목을 방 모양으로 남기는 방만 덮어쓴다
	public boolean closesNecks() {
		return true;
	}

	public static final int ANY_NOOK_OBSTACLE = -1;

	//막은 목을 늘 같은 지형(책장, 그 방의 장애물)으로 메우는 방만 덮어쓴다
	public int neckTerrain() {
		return ANY_NOOK_OBSTACLE;
	}

	//목과 홈 글자에 놓지 않을 장애물이 있는 방만 덮어쓴다
	public boolean neckObstacle( int terrain ) {
		return true;
	}

	private static final int[][] ORTHOGONAL = { {0, -1}, {0, 1}, {-1, 0}, {1, 0} };

	private static boolean ring( String[] rows, int x, int y ) {
		return x <= 0 || y <= 0 || x >= rows[0].length() - 1 || y >= rows.length - 1;
	}

	private static int ringTerrain( char c ) {
		return c == 'D' || c == 'd' ? Terrain.WALL_DECO : Terrain.WALL;
	}

	private static boolean closed( char c ) {
		return c == '#' || c == 'D' || c == 'B';
	}

	private static boolean walkable( int terrain ) {
		int flags = Terrain.flags[terrain];
		return (flags & Terrain.PASSABLE) != 0 && (flags & Terrain.PIT) == 0;
	}

	private boolean doorAt( int x, int y ) {
		for (Door door : connected.values()) {
			if (door.x == x && door.y == y) return true;
		}
		return false;
	}

	private static final int[] FLOORS = { Terrain.EMPTY, Terrain.EMPTY_SP, Terrain.EMPTY_DECO, Terrain.WATER };

	//지도에는 장애물과 설치물 밑 바닥이 없어서 상하좌우에 가장 많은 바닥으로 정한다(물 가운데 석상은 물 위). 같으면 맨바닥이다.
	//매다는 장애물은 낭떠러지 위, 풀과 불씨는 맨바닥 위다. 막은 목은 지도에 그려 둔 그 칸의 바닥 위다
	private int floorUnder( Level level, String[] rows, int[][] painted, int x, int y, int terrain ) {
		int floor = level.defaultFloor( terrain );
		if (!Level.obstacle( terrain ) && !Level.fixture( terrain ) || floor == Terrain.CHASM) return floor;
		if (rows[y].charAt( x ) == NOOK) return Terrain.EMPTY;
		int drawn = terrain( rows[y].charAt( x ) );
		for (int f : FLOORS) {
			if (drawn == f) return f;
		}
		int[] count = new int[FLOORS.length];
		for (int[] d : ORTHOGONAL) {
			int near = painted[y + d[1]][x + d[0]];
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

	protected static char charAt( String[] rows, int x, int y ) {
		return y >= 0 && y < rows.length && x >= 0 && x < rows[y].length() ? rows[y].charAt( x ) : '#';
	}

	//계단은 실제로 난 문이 아니라 지도의 문 자리 전부(바깥 벽의 +, d와 안쪽 문)를 피한다. 그래서 문이 어디 나든 자리가 미리 정해진다
	@Override
	protected Collection<Point> stairDoorSpots() {
		ArrayList<Point> spots = new ArrayList<>();
		for (Point p : doorSpots( map() )) spots.add( new Point( left + p.x, top + p.y ) );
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

	//돌린 방의 계단 구역이 모두 계단 규칙에 걸릴 때만 옮긴 구역(zoneSource)으로 다시 고른다.
	//규칙에 맞는 구역 칸이 하나라도 있으면 지도에 정한 구역 칸에 선다
	private boolean shiftedZone = false;

	@Override
	public int stairCell( Level level ) {
		int cell = super.stairCell( level );
		if (cell != -1 || !turned && !mirroredY) return cell;
		shiftedZone = true;
		try {
			return super.stairCell( level );
		} finally {
			shiftedZone = false;
		}
	}

	@Override
	protected final boolean stairZone( Level level, Point p ) {
		return zoneSource( level, p ) != null;
	}

	@Override
	protected final float stairOrder( Level level, Point p ) {
		Point source = zoneSource( level, p );
		if (source == null) source = baseCell( p.x - left, p.y - top, width(), height() );
		return stairOrderAt( layout(), source.x, source.y );
	}

	private Point zoneSource( Level level, Point p ) {
		Stairs.Terrains terrains = Stairs.of( level );
		Stairs.Terrains placed = ( x, y ) -> terrains.at( left + x, top + y );
		return zoneSource( layout(), p.x - left, p.y - top, width(), height(), placed, doorSpots( map() ), shiftedZone );
	}

	//놓인 지도(w x h) 칸 (x, y)를 계단 구역으로 만드는 바꾸기 전 지도의 구역 칸. 구역이 아니면 null.
	//구역은 방과 같이 돌린다. 옮긴 구역에서는 돌리면서 계단 규칙에 걸리게 된 구역 칸(바꾸기 전 지도에서는 되던 칸) 대신
	//화면에서 그 바로 위 칸이 구역이 된다. 위아래가 뒤집히면 계단이 기대던 바로 아래 바닥이 위로 가고, 아래에 벽이 오기 때문이다
	private Point zoneSource( String[] base, int x, int y, int w, int h, Stairs.Terrains placed, Collection<? extends Point> placedDoors,
			boolean shifted ) {
		Point b = baseCell( x, y, w, h );
		if (!shifted) return stairZoneAt( base, b.x, b.y ) ? b : null;
		if (y + 2 >= h) return null;
		Point below = baseCell( x, y + 1, w, h );
		if (!stairZoneAt( base, below.x, below.y ) || Stairs.allowed( placed, x, y + 1, placedDoors )) return null;
		return Stairs.allowed( plannedTerrains( base ), below.x, below.y, doorSpots( base ) ) ? below : null;
	}

	@Override
	public boolean canHoldStairs() {
		String[] map = layout();
		return stairSize( map[0].length(), map.length ) && holdsStairs( map );
	}

	//바꾸기 전 지도와 이 방의 방향으로 놓은 지도 둘 다에 계단 자리가 있어야 한다. 앞의 것은 방향을 정하기 전에
	//계단 방이 될 수 있는지 묻는 기준(canHoldStairs)과 같고, 뒤의 것이 없으면 계단이 설 칸이 없다
	protected final boolean holdsStairs( String[] base ) {
		Stairs.Terrains terrains = plannedTerrains( base );
		ArrayList<Point> doors = doorSpots( base );
		boolean unturned = false;
		for (int y = 1; y < base.length - 1 && !unturned; y++) {
			for (int x = 1; x < base[0].length() - 1 && !unturned; x++) {
				unturned = stairZoneAt( base, x, y ) && Stairs.allowed( terrains, x, y, doors );
			}
		}
		return unturned && !stairSpots( base ).isEmpty();
	}

	//계단 자리가 나도 계단 방으로 뽑지 않는 크기
	protected boolean stairSize( int w, int h ) {
		return true;
	}

	//칠한 지형과 같은 규칙으로 지도에서 바로 찾은 계단 후보. 바꾸기 전 지도를 받아 이 방의 방향으로 놓은 지도 좌표로 돌려준다
	public List<Point> stairSpots( String[] base ) {
		List<Point> spots = stairSpots( base, false );
		return spots.isEmpty() && (turned || mirroredY) ? stairSpots( base, true ) : spots;
	}

	private List<Point> stairSpots( String[] base, boolean shifted ) {
		String[] map = orient( base );
		Stairs.Terrains terrains = plannedTerrains( map );
		ArrayList<Point> doors = doorSpots( map );
		int w = map[0].length(), h = map.length;
		ArrayList<Point> spots = new ArrayList<>();
		for (int y = 1; y < h - 1; y++) {
			for (int x = 1; x < w - 1; x++) {
				if (zoneSource( base, x, y, w, h, terrains, doors, shifted ) != null && Stairs.allowed( terrains, x, y, doors )) {
					spots.add( new Point( x, y ) );
				}
			}
		}
		return spots;
	}

	//칠하기 전 지도의 지형. 바깥 벽의 문 자리는 문이 나지 않은 벽으로, 목은 막힌 칸으로 본다
	private Stairs.Terrains plannedTerrains( String[] map ) {
		return ( x, y ) -> {
			char c = charAt( map, x, y );
			if (ring( map, x, y )) return ringTerrain( c );
			return closesNecks() && !neckDoors( map, x, y ).isEmpty() ? plannedNeckFill() : terrain( c );
		};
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
			case 'S': case NOOK: return Terrain.STATUE;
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
