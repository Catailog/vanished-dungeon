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

import java.util.ArrayList;

public class ResonanceRoom extends QuartzRoom {

	private static final int INNER_RING = 3;
	private static final int OUTER_RING = 6;

	@Override
	public int minWidth() {
		return Math.max(11, super.minWidth());
	}

	@Override
	public int minHeight() {
		return Math.max(11, super.minHeight());
	}

	@Override
	protected int sizeParity() {
		return 1;
	}

	@Override
	public float[] sizeCatProbs() {
		return new float[]{0, 3, 1};
	}

	@Override
	public void paint(Level level) {
		paintShell( level );
		ArrayList<Point> entrances = entrancePoints();

		int cx = middleX();
		int cy = middleY();
		Painter.fill( level, cx - 1, cy - 1, 3, 3, Terrain.EMPTY_SP );
		Painter.set( level, cx, cy, Terrain.PEDESTAL );
		placeScroll( level, new Point( cx, cy ) );

		ring( level, entrances, cx, cy, INNER_RING );
		if (reach() >= OUTER_RING + 1) {
			ring( level, entrances, cx, cy, OUTER_RING );
		}
		surroundWithSpecialFloor( level, Terrain.STATUE_SP );
	}

	private void ring( Level level, ArrayList<Point> entrances, int cx, int cy, int radius ) {
		int diagonal = radius * 2 / 3;
		int[][] offsets = {{radius, 0}, {-radius, 0}, {0, radius}, {0, -radius},
				{diagonal, diagonal}, {-diagonal, diagonal}, {diagonal, -diagonal}, {-diagonal, -diagonal}};
		for (int[] offset : offsets) {
			placeFree( level, entrances, cx + offset[0], cy + offset[1], Terrain.STATUE_SP );
		}
	}
}
