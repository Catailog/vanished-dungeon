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

package dev.catailog.vanisheddungeon.levels;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.levels.painters.RegularPainter;
import dev.catailog.vanisheddungeon.levels.rooms.Room;
import dev.catailog.vanisheddungeon.levels.rooms.standard.EmptyRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.StandardRoom;
import com.watabou.noosa.Game;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;
import com.watabou.utils.SparseArray;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.function.Consumer;

//타이틀 배경에 까는 지도. 그 던전 층이 고르는 일반 방을 게임의 방 그리기 코드로 칠해 3행 3열로 늘어놓고,
//문, 물, 풀, 꾸미기도 그 층의 칠하기 단계로 칠한다. 방이나 확률표가 바뀌면 지도도 그대로 따라간다
public final class TitleDungeonMap {

	private static final int COLUMNS = 3;
	private static final int ROWS = 3;
	//아홉 칸 중 한 칸은 빈 방이다
	private static final int ROOMS = COLUMNS * ROWS - 1;
	//층이 방을 고르는 그대로 여러 번 뽑아 그 던전에 가장 자주 나오는 방들을 쓴다. 확률이 1뿐인 공용 방보다 그 던전의 방이 앞선다
	private static final int DRAWS = 2000;
	private static final int ATTEMPTS = 20;
	private static final int LAYOUTS = 30;

	private TitleDungeonMap() {}

	//방이 깊이를 읽으므로 그 던전의 일반 층 깊이로 짓는다. 짓는 동안 바꾼 Dungeon.level, depth, branch는 되돌린다.
	//지을 수 없으면 null
	public static Level create( Class<? extends RegularLevel> levelClass, int depth ) {
		Level outerLevel = Dungeon.level;
		int outerDepth = Dungeon.depth;
		int outerBranch = Dungeon.branch;
		Dungeon.depth = depth;
		Dungeon.branch = 0;
		try {
			ArrayList<Class<? extends StandardRoom>> pool = commonRooms( Reflection.newInstance( levelClass ) );
			for (int i = 0; i < ATTEMPTS; i++) {
				RegularLevel level = Reflection.newInstance( levelClass );
				if (paint( level, pool )) return level;
			}
			return null;
		} finally {
			Dungeon.level = outerLevel;
			Dungeon.depth = outerDepth;
			Dungeon.branch = outerBranch;
			if (outerLevel != null) PathFinder.setMapSize( outerLevel.width(), outerLevel.height() );
		}
	}

	private static ArrayList<Class<? extends StandardRoom>> commonRooms( RegularLevel level ) {
		HashMap<Class<? extends StandardRoom>, Integer> counts = new HashMap<>();
		for (int i = 0; i < DRAWS; i++) {
			Class<? extends StandardRoom> room = level.createStandardRoom().getClass();
			Integer n = counts.get( room );
			counts.put( room, n == null ? 1 : n + 1 );
		}
		ArrayList<Class<? extends StandardRoom>> pool = new ArrayList<>( counts.keySet() );
		Collections.sort( pool, ( a, b ) -> counts.get( b ) - counts.get( a ) );
		while (pool.size() > ROOMS) pool.remove( pool.size() - 1 );
		return pool;
	}

	public static final int THUMB_COLS = 3;
	public static final int THUMB_ROWS = 2;

	//고르기 창의 작은 그림에 쓰는 지도: 벽 한 줄 앞에 장애물 하나와 바닥 둘. 둘레 한 칸씩은 벽이 이어져 보이게 둔 벽이다.
	//그 층에 없는 장애물 자리에는 그 층의 방이 석상 자리에 세우는 지형을 세운다
	public static Level thumbnail( Class<? extends RegularLevel> levelClass, int depth, int obstacle ) {
		return small( levelClass, depth, THUMB_COLS, THUMB_ROWS, level -> {
			Painter.set( level, THUMB_COLS, 1, Terrain.WALL_DECO );
			Painter.fill( level, 1, THUMB_ROWS, THUMB_COLS, 1, Terrain.EMPTY );
			Painter.set( level, 1, THUMB_ROWS, level.placesObstacle( obstacle ) ? obstacle : level.statueTerrain() );
		} );
	}

	//안쪽 cols x rows를 paint가 칠하는 작은 지도. 둘레 한 칸씩은 벽이 이어져 보이게 둔 벽이다
	public static Level small( Class<? extends RegularLevel> levelClass, int depth, int cols, int rows, Consumer<RegularLevel> paint ) {
		Level outerLevel = Dungeon.level;
		int outerDepth = Dungeon.depth;
		int outerBranch = Dungeon.branch;
		Dungeon.depth = depth;
		Dungeon.branch = 0;
		try {
			RegularLevel level = Reflection.newInstance( levelClass );
			prepare( level );
			level.setSize( cols + 2, rows + 2 );
			paint.accept( level );
			finish( level );
			return level;
		} finally {
			Dungeon.level = outerLevel;
			Dungeon.depth = outerDepth;
			Dungeon.branch = outerBranch;
			if (outerLevel != null) PathFinder.setMapSize( outerLevel.width(), outerLevel.height() );
		}
	}

	private static void prepare( RegularLevel level ) {
		level.transitions = new ArrayList<>();
		level.mobs = new HashSet<>();
		level.heaps = new SparseArray<>();
		level.blobs = new HashMap<>();
		level.plants = new SparseArray<>();
		level.traps = new SparseArray<>();
		level.customTiles = new ArrayList<>();
		level.customTerrain = new ArrayList<>();
		level.customWalls = new ArrayList<>();
		Dungeon.level = level;
	}

	private static void finish( Level level ) {
		level.buildFlagMaps();
		level.cleanWalls();
		Arrays.fill( level.heroFOV, true );
	}

	private static boolean paint( RegularLevel level, ArrayList<Class<? extends StandardRoom>> pool ) {
		prepare( level );

		ArrayList<Room> rooms = arrange( pool );
		if (rooms == null) return false;
		try {
			RegularPainter painter = (RegularPainter) level.painter();
			painter.setTraps( 0, new Class<?>[0], new float[0] );
			if (!painter.paint( level, rooms )) return false;
		} catch (RuntimeException e) {
			Game.reportException( e );
			return false;
		}

		//숨은 문은 벽으로 그려져 복도가 벽에 막힌 것처럼 보이므로 연다. 방이 놓은 함정도 걷어 낸다
		for (int i = 0; i < level.length(); i++) {
			int t = level.map[i];
			if (t == Terrain.SECRET_DOOR) {
				level.map[i] = Terrain.DOOR;
			} else if (t == Terrain.TRAP || t == Terrain.SECRET_TRAP || t == Terrain.INACTIVE_TRAP) {
				level.map[i] = Terrain.EMPTY;
			}
		}
		level.traps.clear();
		finish( level );
		return true;
	}

	//방들을 3행 3열로 벽을 나눠 쓰며 붙여 직사각형 하나를 채운다. 방 사이에 빈 땅이 있으면 타이틀을 훑는 동안 검은 칸이 드러난다.
	//한 줄에서 키가 작은 방의 위나 아래, 너비가 모자란 줄의 끝은 방을 하나 더 넣어 메운다
	private static ArrayList<Room> arrange( ArrayList<Class<? extends StandardRoom>> pool ) {
		ArrayList<Fit> fits = new ArrayList<>();
		for (int i = 0; i < ROOMS; i++) fits.add( new Fit( Reflection.newInstance( pool.get( i % pool.size() ) ) ) );
		fits.add( new Fit( new EmptyRoom() ) );
		//크기가 한 칸 어긋나 벽 두 줄이 붙는 곳이 적은 배치부터 찾는다
		for (int misfits = 0; misfits <= COLUMNS * ROWS; misfits++) {
			for (int i = 0; i < LAYOUTS; i++) {
				Random.shuffle( fits );
				ArrayList<Room> rooms = pack( fits, pool, misfits );
				if (rooms != null) return rooms;
			}
		}
		return null;
	}

	//벽 두 줄이 붙는 곳이 maxMisfits보다 많거나 방을 다 이을 수 없으면 null
	private static ArrayList<Room> pack( ArrayList<Fit> fits, ArrayList<Class<? extends StandardRoom>> pool, int maxMisfits ) {
		int[][] heights = new int[ROWS][];
		int[] rowH = new int[ROWS];
		ArrayList<HashMap<Integer, ArrayList<int[]>>> sums = new ArrayList<>();
		HashSet<Integer> totals = new HashSet<>();
		int misfits = 0;
		for (int r = 0; r < ROWS; r++) {
			List<Fit> row = fits.subList( r * COLUMNS, (r + 1) * COLUMNS );
			int best = Integer.MAX_VALUE;
			ArrayList<Integer> candidates = new ArrayList<>();
			for (Fit fit : row) candidates.addAll( fit.heights() );
			Random.shuffle( candidates );
			for (int h : candidates) {
				int[] hs = new int[COLUMNS];
				int score = 0;
				for (int c = 0; c < COLUMNS && score < Integer.MAX_VALUE; c++) {
					hs[c] = within( row.get( c ).heights(), h );
					score = hs[c] == 0 ? Integer.MAX_VALUE : score + gapCost( h - hs[c] );
				}
				if (score < best) {
					best = score;
					heights[r] = hs;
					rowH[r] = h;
				}
			}
			if (best == Integer.MAX_VALUE) return null;
			misfits += best / MISFIT;

			HashMap<Integer, ArrayList<int[]>> byTotal = new HashMap<>();
			ArrayList<ArrayList<Integer>> widths = new ArrayList<>();
			for (int c = 0; c < COLUMNS; c++) widths.add( row.get( c ).widths( heights[r][c] ) );
			combine( widths, new int[COLUMNS], 0, byTotal );
			sums.add( byTotal );
			totals.addAll( byTotal.keySet() );
		}

		int width = 0, best = Integer.MAX_VALUE;
		ArrayList<Integer> candidates = new ArrayList<>( totals );
		Random.shuffle( candidates );
		for (int w : candidates) {
			int score = 0;
			for (int r = 0; r < ROWS && score < Integer.MAX_VALUE; r++) {
				int fit = within( sums.get( r ).keySet(), w );
				score = fit == 0 ? Integer.MAX_VALUE : score + gapCost( w - fit );
			}
			if (score < best) {
				best = score;
				width = w;
			}
		}
		if (best == Integer.MAX_VALUE) return null;
		misfits += best / MISFIT;
		if (misfits > maxMisfits) return null;

		ArrayList<Room> rooms = new ArrayList<>();
		int y = 0;
		for (int r = 0; r < ROWS; r++) {
			int[] widths = Random.element( sums.get( r ).get( within( sums.get( r ).keySet(), width ) ) );
			int x = 0;
			for (int c = 0; c < COLUMNS; c++) {
				int w = widths[c], h = heights[r][c];
				boolean top = Random.Int( 2 ) == 0;
				rooms.add( fits.get( r * COLUMNS + c ).place( x, top ? y : y + rowH[r] - h, w, h ) );
				if (rowH[r] - h > 1) rooms.add( filler( pool, x, top ? y + h - 1 : y, w, rowH[r] - h + 1 ) );
				x += w - 1;
			}
			if (width - x > 2) rooms.add( filler( pool, x, y, width - x, rowH[r] ) );
			y += rowH[r] - 1;
		}

		ArrayList<Room[]> links = new ArrayList<>();
		for (int i = 0; i < rooms.size(); i++) {
			for (int j = i + 1; j < rooms.size(); j++) {
				if (rooms.get( i ).addNeigbour( rooms.get( j ) )) links.add( new Room[]{ rooms.get( i ), rooms.get( j ) } );
			}
		}
		Random.shuffle( links );

		HashMap<Room, Room> group = new HashMap<>();
		for (Room room : rooms) group.put( room, room );
		int groups = rooms.size();
		ArrayList<Room[]> loops = new ArrayList<>();
		for (Room[] link : links) {
			Room a = root( group, link[0] ), b = root( group, link[1] );
			if (a == b) {
				loops.add( link );
			} else if (link[0].connect( link[1] )) {
				group.put( a, b );
				groups--;
			}
		}
		if (groups > 1) return null;

		//실제 층처럼 한 바퀴 도는 길도 몇 개 둔다
		for (Room[] link : loops) {
			if (Random.Int( 2 ) == 0) link[0].connect( link[1] );
		}
		return rooms;
	}

	//남는 자리에 방을 넣으려면 벽을 나눠 써도 세 칸은 남아야 한다. 한 칸만 남으면 벽 두 줄이 붙는다
	private static final int MISFIT = 1000;

	private static int gapCost( int gap ) {
		return gap == 0 ? 0 : gap == 1 ? MISFIT : 1;
	}

	//target 이하에서 남는 길이가 가장 덜 어색한 값. 없으면 0
	private static int within( Collection<Integer> values, int target ) {
		int best = 0;
		for (int v : values) {
			if (v > target) continue;
			int cost = gapCost( target - v ), bestCost = gapCost( target - best );
			if (best == 0 || cost < bestCost || cost == bestCost && v > best) best = v;
		}
		return best;
	}

	//줄의 방마다 고를 수 있는 너비를 하나씩 골라 줄 전체 너비별로 모은다. 이웃한 방은 벽 한 줄을 나눠 쓴다
	private static void combine( ArrayList<ArrayList<Integer>> widths, int[] combo, int i, HashMap<Integer, ArrayList<int[]>> byTotal ) {
		if (i == widths.size()) {
			int total = 1;
			for (int w : combo) total += w - 1;
			ArrayList<int[]> list = byTotal.get( total );
			if (list == null) byTotal.put( total, list = new ArrayList<>() );
			list.add( combo.clone() );
			return;
		}
		for (int w : widths.get( i )) {
			combo[i] = w;
			combine( widths, combo, i + 1, byTotal );
		}
	}

	//그 던전 방 중 크기가 맞는 것을 쓰고, 없으면 빈 방을 쓴다
	private static StandardRoom filler( ArrayList<Class<? extends StandardRoom>> pool, int x, int y, int w, int h ) {
		ArrayList<Class<? extends StandardRoom>> order = new ArrayList<>( pool );
		Random.shuffle( order );
		for (Class<? extends StandardRoom> c : order) {
			Fit fit = new Fit( Reflection.newInstance( c ) );
			if (fit.widths( h ).contains( w )) return fit.place( x, y, w, h );
		}
		//빈 방은 크기 분류보다 작아도 칠할 수 있다
		EmptyRoom room = new EmptyRoom();
		room.set( x, y, x + w - 1, y + h - 1 );
		return room;
	}

	private static Room root( HashMap<Room, Room> group, Room room ) {
		while (group.get( room ) != room) room = group.get( room );
		return room;
	}

	//방 하나가 설 수 있는 크기. 크기 분류는 보통 크기와 큰 크기만 쓰고(둘 다 없는 방만 더 큰 크기),
	//방이 홀짝을 맞추느라 다른 크기로 바꾸는 길이는 뺀다
	private static final class Fit {

		private final StandardRoom room;
		private final ArrayList<StandardRoom.SizeCategory> cats = new ArrayList<>();
		private final ArrayList<HashSet<Integer>> widths = new ArrayList<>();
		private final ArrayList<HashSet<Integer>> heights = new ArrayList<>();

		private Fit( StandardRoom room ) {
			this.room = room;
			float[] probs = room.sizeCatProbs();
			StandardRoom.SizeCategory[] all = StandardRoom.SizeCategory.values();
			for (int i = 0; i < all.length; i++) {
				if (probs[i] > 0 && (i <= 1 || cats.isEmpty())) cats.add( all[i] );
			}
			for (StandardRoom.SizeCategory cat : cats) {
				room.sizeCat = cat;
				HashSet<Integer> w = new HashSet<>();
				for (int n = room.minWidth(); n <= room.maxWidth(); n++) {
					if (room.forceSize( n, room.maxHeight() ) && room.width() == n && room.symmetricSize( n ) == n) w.add( n );
				}
				HashSet<Integer> h = new HashSet<>();
				for (int n = room.minHeight(); n <= room.maxHeight(); n++) {
					if (room.forceSize( room.maxWidth(), n ) && room.height() == n && room.symmetricSize( n ) == n) h.add( n );
				}
				widths.add( w );
				heights.add( h );
			}
		}

		private HashSet<Integer> heights() {
			HashSet<Integer> all = new HashSet<>();
			for (HashSet<Integer> h : heights) all.addAll( h );
			return all;
		}

		private ArrayList<Integer> widths( int height ) {
			HashSet<Integer> all = new HashSet<>();
			for (int i = 0; i < cats.size(); i++) {
				if (heights.get( i ).contains( height )) all.addAll( widths.get( i ) );
			}
			return new ArrayList<>( all );
		}

		//되도록 작은 크기 분류로 짓는다
		private StandardRoom place( int x, int y, int w, int h ) {
			room.clearConnections();
			for (int i = 0; i < cats.size(); i++) {
				if (widths.get( i ).contains( w ) && heights.get( i ).contains( h )) {
					room.sizeCat = cats.get( i );
					break;
				}
			}
			room.forceSize( w, h );
			room.shift( x - room.left, y - room.top );
			return room;
		}
	}
}
