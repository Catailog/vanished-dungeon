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
import com.watabou.utils.Random;

public class HeatTreatmentRoom extends StandardRoom {

	private static final int MIN_SIZE = 15;
	private static final int END_GAP = 2;
	private static final int LANE_SPACING = 4;

	@Override
	public int minWidth() {
		return Math.max(MIN_SIZE, super.minWidth());
	}

	@Override
	public int minHeight() {
		return Math.max(MIN_SIZE, super.minHeight());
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
	public void paint(Level level) {
		Painter.fill( level, this, Terrain.WALL );
		Painter.fill( level, this, 1 , Terrain.EMPTY );
		for (Door door : connected.values()) {
			door.set( Door.Type.REGULAR );
		}

		boolean flip = Random.Int( 2 ) == 0;
		int w = width();
		int h = height();
		int midX = (w - 1) / 2;
		int midY = (h - 1) / 2;

		for (int lane = -1; lane <= 1; lane++) {
			int lx = midX + lane * LANE_SPACING;
			put( level, flip, lx, END_GAP, Terrain.STATUE_SP );
			put( level, flip, lx, h - 1 - END_GAP, Terrain.REGION_DECO );
			for (int ly = END_GAP + 2; ly <= h - 1 - END_GAP - 2; ly += 2) {
				put( level, flip, lx, ly, Terrain.EMPTY_DECO );
			}
		}

		put( level, flip, midX - LANE_SPACING / 2, midY, Terrain.STATUE );
		put( level, flip, midX + LANE_SPACING / 2, midY, Terrain.STATUE );
		surroundWithSpecialFloor( level, Terrain.STATUE_SP );
	}

	private void put( Level level, boolean flip, int lx, int ly, int terrain ) {
		Painter.set( level, left + lx, flip ? bottom - ly : top + ly, terrain );
	}
}
