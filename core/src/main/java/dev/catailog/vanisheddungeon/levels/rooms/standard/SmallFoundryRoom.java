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

import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class SmallFoundryRoom extends StandardRoom {

	private static final int[][] STEPS = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};

	private static final int CELLS = 4;
	private static final int AISLE = 2;
	private static final int PITCH = AISLE + 1;
	private static final int AREA = CELLS * PITCH + 1;

	@Override
	public int minWidth() {
		return Math.max(AREA + 4, super.minWidth());
	}

	@Override
	public int minHeight() {
		return Math.max(AREA + 4, super.minHeight());
	}

	@Override
	protected int sizeParity() {
		return 1;
	}

	@Override
	public float[] sizeCatProbs() {
		return new float[]{0, 0, 1};
	}

	@Override
	public boolean canPlaceWater(Point p) {
		return false;
	}

	@Override
	public void paint(Level level) {
		Painter.fill( level, this, Terrain.WALL );
		Painter.fill( level, this, 1 , Terrain.EMPTY );
		for (Door door : connected.values()) {
			door.set( Door.Type.REGULAR );
		}

		int cx = (left + right) / 2;
		int cy = (top + bottom) / 2;
		int x0 = cx - AREA / 2;
		int y0 = cy - AREA / 2;
		Painter.fill( level, x0, y0, AREA, AREA, Terrain.REGION_DECO_ALT );

		boolean[][] visited = new boolean[CELLS][CELLS];

		int side = Random.Int( 4 );
		Point entrance = edgeCell( side, Random.Int( CELLS ) );
		Point exit = edgeCell( (side + 2) % 4, Random.Int( CELLS ) );

		ArrayList<Point> stack = new ArrayList<>();
		stack.add( entrance );
		visited[entrance.x][entrance.y] = true;
		fillCell( level, x0, y0, entrance );
		while (!stack.isEmpty()) {
			Point cur = stack.get( stack.size() - 1 );
			ArrayList<int[]> options = new ArrayList<>();
			for (int[] step : STEPS) {
				int nx = cur.x + step[0];
				int ny = cur.y + step[1];
				if (nx >= 0 && ny >= 0 && nx < CELLS && ny < CELLS && !visited[nx][ny]) options.add( step );
			}
			if (options.isEmpty()) {
				stack.remove( stack.size() - 1 );
				continue;
			}
			int[] step = options.get( Random.Int( options.size() ) );
			Point next = new Point( cur.x + step[0], cur.y + step[1] );
			visited[next.x][next.y] = true;
			fillCell( level, x0, y0, next );
			openWall( level, x0, y0, cur, step );
			stack.add( next );
		}
		openWall( level, x0, y0, entrance, STEPS[side] );
		openWall( level, x0, y0, exit, STEPS[(side + 2) % 4] );

		Painter.set( level, x0 + PITCH * (CELLS / 2), y0 + PITCH * (CELLS / 2), Terrain.STATUE_SP );
	}

	private static Point edgeCell( int side, int along ) {
		return new Point( side % 2 == 0 ? along : (side == 1 ? CELLS - 1 : 0),
				side % 2 == 1 ? along : (side == 2 ? CELLS - 1 : 0) );
	}

	private static void fillCell( Level level, int x0, int y0, Point c ) {
		Painter.fill( level, x0 + 1 + PITCH * c.x, y0 + 1 + PITCH * c.y, AISLE, AISLE, Terrain.WATER );
	}

	private static void openWall( Level level, int x0, int y0, Point c, int[] step ) {
		int x = x0 + 1 + PITCH * c.x;
		int y = y0 + 1 + PITCH * c.y;
		if (step[0] != 0) {
			Painter.fill( level, step[0] > 0 ? x + AISLE : x - 1, y, 1, AISLE, Terrain.WATER );
		} else {
			Painter.fill( level, x, step[1] > 0 ? y + AISLE : y - 1, AISLE, 1, Terrain.WATER );
		}
	}
}
