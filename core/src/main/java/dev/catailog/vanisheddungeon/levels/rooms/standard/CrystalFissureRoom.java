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

public class CrystalFissureRoom extends CavesFissureRoom {

	private static final int END_GAP = 3;

	@Override
	public int minWidth() {
		return Math.max(9, super.minWidth());
	}

	@Override
	public int minHeight() {
		return Math.max(9, super.minHeight());
	}

	@Override
	public float[] sizeCatProbs() {
		return new float[]{3, 2, 1};
	}

	@Override
	public void paint(Level level) {
		Painter.fill( level, this, Terrain.WALL );
		Painter.fill( level, this, 1, Terrain.EMPTY );
		for (Door door : connected.values()) {
			door.set( Door.Type.REGULAR );
		}

		int y = (top + bottom) / 2;
		Painter.fill( level, left + END_GAP, y, width() - 2 * END_GAP, 2, Terrain.CHASM );

		for (int x = left + END_GAP - 1; x <= right - END_GAP + 1; x++) {
			for (int rim = y - 1; rim <= y + 2; rim++) {
				if (level.map[x + rim * level.width()] == Terrain.EMPTY) Painter.set( level, x, rim, Terrain.EMPTY_SP );
			}
		}

		int quarter = (width() - 2 * END_GAP) / 4;
		int[] bridges = {left + END_GAP + quarter, right - END_GAP - quarter};
		for (int bridge : bridges) {
			Painter.fill( level, bridge, y, 1, 2, Terrain.EMPTY_SP );
		}

		for (int x = left + END_GAP; x <= right - END_GAP; x++) {
			if (x == bridges[0] || x == bridges[1]) continue;
			Painter.set( level, x, y - 1, Terrain.REGION_DECO_ALT );
			Painter.set( level, x, y + 2, Terrain.REGION_DECO_ALT );
		}
	}
}
