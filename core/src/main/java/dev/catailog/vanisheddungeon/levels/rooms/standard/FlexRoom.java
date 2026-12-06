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

import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

//크기가 바뀌는 글자 지도 방. 크기마다 build가 지도를 짜고, 칠하기는 LayoutRoom 그대로다.
//지도는 방을 만들 때 층 시드 흐름에서 뽑은 값과 크기로만 정해져서, 층을 짓다 크기가 몇 번 바뀌어도 같은 크기면 같은 지도다.
//이 값은 저장하지 않으므로 불러온 층에서 방 모양이 필요하면 layout()이 아니라 level.map을 읽는다
public abstract class FlexRoom extends LayoutRoom {

	protected abstract Sizes sizes();

	//계단 방일 때 쓸 크기 후보. 계단 방이면 지도가 달라지는 방(p.stairs를 보는 방)만 덮어쓴다
	protected Sizes stairRoomSizes() {
		return sizes();
	}

	//문 자리가 있는 벽면. 빌더가 크기를 정하기 전에 물으므로 크기와 상관없이 같아야 한다
	protected abstract int openFaces();

	//p.w x p.h 격자(바깥 벽 포함)를 지도 글자로 채운다. 무작위가 필요하면 Random을 그대로 쓴다(이 방의 시드로 감싸 부른다)
	protected abstract void build( Plan p );

	protected static int faces( int... sides ) {
		int bits = 0;
		for (int side : sides) bits |= 1 << side;
		return bits;
	}

	protected static boolean near( String[] map, int x, int y, char c ) {
		for (int dy = -1; dy <= 1; dy++) {
			for (int dx = -1; dx <= 1; dx++) {
				if (charAt( map, x + dx, y + dy ) == c) return true;
			}
		}
		return false;
	}

	//(x, y)에서 chars 중 한 글자인 칸까지의 거리(가로세로 중 먼 쪽). 그런 칸이 없으면 지도 가로와 세로의 합
	protected static int distanceTo( String[] map, int x, int y, String chars ) {
		int best = map.length + map[0].length();
		for (int yy = 0; yy < map.length; yy++) {
			for (int xx = 0; xx < map[yy].length(); xx++) {
				if (chars.indexOf( map[yy].charAt( xx ) ) >= 0) best = Math.min( best, Math.max( Math.abs( x - xx ), Math.abs( y - yy ) ) );
			}
		}
		return best;
	}

	//lo부터 hi까지에서 가운데 count개. 남는 칸이 홀수면 앞쪽으로 한 칸 치우친다
	protected static int[] middle( int lo, int hi, int count ) {
		int n = Math.min( count, hi - lo + 1 );
		int[] values = new int[n];
		for (int i = 0; i < n; i++) values[i] = lo + (hi - lo + 1 - n) / 2 + i;
		return values;
	}

	private final long layoutSeed = Random.Long();
	private final HashMap<Integer, String[]> maps = new HashMap<>();

	@Override
	protected final String[] layout() {
		return turned() ? mapFor( height(), width() ) : mapFor( width(), height() );
	}

	@Override
	protected List<String[]> sampleLayouts() {
		Sizes s = sizes();
		List<String[]> maps = new ArrayList<>();
		for (int i = 0; i < s.count(); i++) maps.add( mapFor( s.width( i ), s.height( i ) ) );
		return maps;
	}

	//빌더가 정한 크기의 지도. 가로세로를 맞바꾼 방도 바꾸기 전 모양
	public final String[] mapPlaced() {
		return layout();
	}

	public final String[] mapFor( int w, int h ) {
		return mapFor( w, h, stairRole() != StairRole.NONE );
	}

	private String[] mapFor( int w, int h, boolean stairs ) {
		int key = (w * 1000 + h) * 2 + (stairs ? 1 : 0);
		String[] map = maps.get( key );
		if (map == null) {
			Random.pushGenerator( layoutSeed * 31 + w * 1009L + h );
			try {
				Plan p = new Plan( w, h, stairs );
				build( p );
				map = p.rows();
			} finally {
				Random.popGenerator();
			}
			maps.put( key, map );
		}
		return map;
	}

	private Sizes stairSizes, stairSizesOf;
	private int stairSizesOrientation;

	//계단 자리가 나는 크기(이 방의 방향으로 놓았을 때). 계단 방이 될 수 있는지는 일반 방에서도 물으므로 계단 방의 지도로 본다
	private Sizes stairSizes() {
		Sizes all = stairRoomSizes();
		if (stairSizesOf != all || stairSizesOrientation != orientation()) {
			stairSizes = all.where( ( w, h ) -> stairSize( w, h ) && holdsStairs( mapFor( w, h, true ) ) );
			stairSizesOf = all;
			stairSizesOrientation = orientation();
		}
		return stairSizes;
	}

	//계단 방일 때는 계단 자리가 나는 크기만 쓴다. 뒤집은 방은 가로와 세로가 바뀐다
	private Sizes usableSizes() {
		Sizes sizes = stairRole() == StairRole.NONE ? sizes() : stairSizes();
		return turned() ? sizes.turned() : sizes;
	}

	@Override
	public boolean canHoldStairs() {
		return !stairSizes().isEmpty();
	}

	@Override
	public int minWidth() { return usableSizes().minWidth(); }
	@Override
	public int maxWidth() { return usableSizes().maxWidth(); }
	@Override
	public int minHeight() { return usableSizes().minHeight(); }
	@Override
	public int maxHeight() { return usableSizes().maxHeight(); }

	@Override
	public float expectedArea() {
		return usableSizes().expectedArea();
	}

	@Override
	public boolean setSize() {
		return setSizeWithLimit( Integer.MAX_VALUE, Integer.MAX_VALUE );
	}

	//원작처럼 아무 크기로나 줄이지 않고, 공간에 들어가는 크기 중에서만 몫대로 뽑는다
	@Override
	public boolean setSizeWithLimit( int w, int h ) {
		int[] size = usableSizes().pick( w, h );
		if (size == null) return false;
		resize( size[0] - 1, size[1] - 1 );
		return true;
	}

	@Override
	public boolean forceSize( int w, int h ) {
		if (!usableSizes().allows( w, h )) return false;
		resize( w - 1, h - 1 );
		return true;
	}

	@Override
	public boolean hasDoorSpot( int direction ) {
		if (mirroredX() && (direction == LEFT || direction == RIGHT)) direction = direction == LEFT ? RIGHT : LEFT;
		if (mirroredY() && (direction == TOP || direction == BOTTOM)) direction = direction == TOP ? BOTTOM : TOP;
		if (turned()) {
			switch (direction) {
				case LEFT: direction = TOP; break;
				case TOP: direction = LEFT; break;
				case RIGHT: direction = BOTTOM; break;
				case BOTTOM: direction = RIGHT; break;
			}
		}
		return (openFaces() & (1 << direction)) != 0;
	}

	public static final class Axis {

		final int[] values;
		final float[] weights;

		private Axis( int[] values, float[] weights ) {
			this.values = values;
			this.weights = weights;
		}

		//min부터 max까지 모든 정수. 몫은 Random.NormalIntRange와 같다(가운데 값이 잦다)
		public static Axis range( int min, int max ) {
			return steps( min, 1, max - min + 1 );
		}

		//first부터 step 간격으로 count개(가운데 칸이 필요한 방의 홀수만 등). 몫은 Random.NormalIntRange와 같다
		public static Axis steps( int first, int step, int count ) {
			int[] values = new int[count];
			for (int i = 0; i < count; i++) values[i] = first + i * step;
			return new Axis( values, normalWeights( count ) );
		}

		public static Axis fixed( int value ) {
			return new Axis( new int[]{ value }, new float[]{ 1 } );
		}

		public static Axis of( int[] values, float[] weights ) {
			return new Axis( values.clone(), weights.clone() );
		}

		//min + (int)((Float() + Float()) * n / 2)가 k번째 값이 될 확률
		private static float[] normalWeights( int n ) {
			float[] w = new float[n];
			for (int k = 0; k < n; k++) w[k] = (float)(triangle( 2.0 * (k + 1) / n ) - triangle( 2.0 * k / n ));
			return w;
		}

		private static double triangle( double t ) {
			if (t <= 0) return 0;
			if (t >= 2) return 1;
			return t <= 1 ? t * t / 2 : 1 - (2 - t) * (2 - t) / 2;
		}
	}

	public interface SizeTest {
		boolean test( int w, int h );
	}

	public static final class Sizes {

		private final int[] widths, heights;
		private final float[] weights;

		private Sizes( int[] widths, int[] heights, float[] weights ) {
			this.widths = widths;
			this.heights = heights;
			this.weights = weights;
		}

		//가로, 세로를 따로 뽑는다
		public static Sizes grid( Axis w, Axis h ) {
			int n = w.values.length * h.values.length;
			int[] ws = new int[n], hs = new int[n];
			float[] ps = new float[n];
			int i = 0;
			for (int a = 0; a < w.values.length; a++) {
				for (int b = 0; b < h.values.length; b++, i++) {
					ws[i] = w.values[a];
					hs[i] = h.values[b];
					ps[i] = w.weights[a] * h.weights[b];
				}
			}
			return new Sizes( ws, hs, ps );
		}

		//가로, 세로가 묶인 크기. 줄마다 {가로, 세로, 몫}
		public static Sizes pairs( int[][] sizes ) {
			int n = sizes.length;
			int[] ws = new int[n], hs = new int[n];
			float[] ps = new float[n];
			for (int i = 0; i < n; i++) {
				ws[i] = sizes[i][0];
				hs[i] = sizes[i][1];
				ps[i] = sizes[i][2];
			}
			return new Sizes( ws, hs, ps );
		}

		private Sizes turnedSizes;

		public Sizes turned() {
			if (turnedSizes == null) turnedSizes = new Sizes( heights, widths, weights );
			return turnedSizes;
		}

		public Sizes where( SizeTest keep ) {
			ArrayList<Integer> kept = new ArrayList<>();
			for (int i = 0; i < count(); i++) {
				if (keep.test( widths[i], heights[i] )) kept.add( i );
			}
			int[] ws = new int[kept.size()], hs = new int[kept.size()];
			float[] ps = new float[kept.size()];
			for (int i = 0; i < kept.size(); i++) {
				ws[i] = widths[kept.get( i )];
				hs[i] = heights[kept.get( i )];
				ps[i] = weights[kept.get( i )];
			}
			return new Sizes( ws, hs, ps );
		}

		public int count() { return widths.length; }
		public boolean isEmpty() { return count() == 0; }
		public int width( int i ) { return widths[i]; }
		public int height( int i ) { return heights[i]; }
		public float weight( int i ) { return weights[i]; }

		public int minWidth() { return isEmpty() ? -1 : Arrays.stream( widths ).min().getAsInt(); }
		public int maxWidth() { return isEmpty() ? -1 : Arrays.stream( widths ).max().getAsInt(); }
		public int minHeight() { return isEmpty() ? -1 : Arrays.stream( heights ).min().getAsInt(); }
		public int maxHeight() { return isEmpty() ? -1 : Arrays.stream( heights ).max().getAsInt(); }

		//몫대로 뽑았을 때 벽 안쪽 넓이의 평균
		public float expectedArea() {
			float sum = 0, total = 0;
			for (int i = 0; i < count(); i++) {
				sum += weights[i] * (widths[i] - 2) * (heights[i] - 2);
				total += weights[i];
			}
			return total > 0 ? sum / total : 0;
		}

		public boolean allows( int w, int h ) {
			for (int i = 0; i < count(); i++) {
				if (widths[i] == w && heights[i] == h) return true;
			}
			return false;
		}

		//없으면 null
		public int[] pick( int maxW, int maxH ) {
			float[] fit = new float[count()];
			for (int i = 0; i < count(); i++) {
				fit[i] = widths[i] <= maxW && heights[i] <= maxH ? weights[i] : 0;
			}
			int i = Random.chances( fit );
			return i == -1 ? null : new int[]{ widths[i], heights[i] };
		}
	}

	//지도를 짜는 글자 격자. 처음에는 모두 벽(#)이고 바깥 벽 줄을 포함한다. 글자는 LayoutRoom 지도와 같다
	public static final class Plan {

		public final int w, h;
		public final boolean stairs;
		private final char[][] cells;

		Plan( int w, int h, boolean stairs ) {
			this.w = w;
			this.h = h;
			this.stairs = stairs;
			cells = new char[h][w];
			for (char[] row : cells) Arrays.fill( row, '#' );
		}

		public char at( int x, int y ) {
			return x >= 0 && y >= 0 && x < w && y < h ? cells[y][x] : '#';
		}

		public Plan set( int x, int y, char c ) {
			cells[y][x] = c;
			return this;
		}

		//양 끝을 포함한다
		public Plan fill( int x0, int y0, int x1, int y1, char c ) {
			for (int y = y0; y <= y1; y++) {
				for (int x = x0; x <= x1; x++) cells[y][x] = c;
			}
			return this;
		}

		//바깥 벽 칸까지 w글자다
		public Plan row( int y, String chars ) {
			for (int x = 0; x < w; x++) cells[y][x] = chars.charAt( x );
			return this;
		}

		public Plan flipLeftRight() {
			for (char[] row : cells) {
				for (int a = 0, b = w - 1; a < b; a++, b--) {
					char c = row[a];
					row[a] = row[b];
					row[b] = c;
				}
			}
			return this;
		}

		//가운데 칸. 짝수 길이면 가운데 둘 중 오른쪽(아래쪽)
		public int cx() { return w / 2; }
		public int cy() { return h / 2; }

		String[] rows() {
			String[] rows = new String[h];
			for (int y = 0; y < h; y++) rows[y] = new String( cells[y] );
			return rows;
		}
	}
}
