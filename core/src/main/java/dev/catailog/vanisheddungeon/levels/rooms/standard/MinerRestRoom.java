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

public class MinerRestRoom extends QuartzRoom {

	private static final int PILES = 10;
	private static final int EXTRA_PILES = 10;
	private static final int FLECKS = 30;
	private static final int EXTRA_FLECKS = 20;
	private static final int TRIES = 40;

	@Override
	public int minWidth() {
		return Math.max(11, super.minWidth());
	}

	@Override
	public int minHeight() {
		return Math.max(11, super.minHeight());
	}

	@Override
	public float[] sizeCatProbs() {
		return new float[]{0, 2, 1};
	}

	@Override
	public void paint(Level level) {
		paintShell( level );
		ArrayList<Point> entrances = entrancePoints();

		int piles = PILES + Random.Int( EXTRA_PILES + 1 );
		for (int i = 0; i < piles; i++) {
			for (int tries = 0; tries < TRIES; tries++) {
				int x = left + 2 + Random.Int( width() - 4 );
				int y = top + 2 + Random.Int( height() - 4 );
				if (level.map[x + y * level.width()] != Terrain.EMPTY || nearPoint( entrances, x, y, 1 )) continue;

				Painter.set( level, x, y, Terrain.REGION_DECO );
				if (floorConnected( level, entrances )) break;
				Painter.set( level, x, y, Terrain.EMPTY );
			}
		}

		int flecks = FLECKS + Random.Int( EXTRA_FLECKS + 1 );
		for (int i = 0; i < flecks; i++) {
			int x = left + 1 + Random.Int( width() - 2 );
			int y = top + 1 + Random.Int( height() - 2 );
			if (level.map[x + y * level.width()] == Terrain.EMPTY) {
				Painter.set( level, x, y, Terrain.EMPTY_DECO );
			}
		}
	}

	private static boolean isFloor( int terrain ) {
		return terrain == Terrain.EMPTY || terrain == Terrain.EMPTY_DECO;
	}

	private boolean floorConnected( Level level, ArrayList<Point> entrances ) {
		if (entrances.isEmpty()) return true;
		int w = level.width();

		int total = 0;
		for (int y = top + 1; y < bottom; y++) {
			for (int x = left + 1; x < right; x++) {
				if (isFloor( level.map[x + y * w] )) total++;
			}
		}

		boolean[] seen = new boolean[level.length()];
		ArrayList<Point> queue = new ArrayList<>();
		Point start = entrances.get( 0 );
		seen[start.x + start.y * w] = true;
		queue.add( start );

		int[][] steps = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
		for (int i = 0; i < queue.size(); i++) {
			Point p = queue.get( i );
			for (int[] step : steps) {
				int x = p.x + step[0];
				int y = p.y + step[1];
				if (x <= left || x >= right || y <= top || y >= bottom) continue;
				int cell = x + y * w;
				if (!seen[cell] && isFloor( level.map[cell] )) {
					seen[cell] = true;
					queue.add( new Point( x, y ) );
				}
			}
		}
		return queue.size() == total;
	}
}
