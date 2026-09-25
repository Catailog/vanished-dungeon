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

public class LavaGeyserRoom extends StandardRoom {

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
		Painter.fill( level, this, 1 , Terrain.EMPTY );

		Painter.fillEllipse( level, this, 2 , Terrain.WATER );

		ArrayList<Point> entrances = new ArrayList<>();
		for (Door door : connected.values()) {
			door.set( Door.Type.REGULAR );
			entrances.add( pointInside( door, 1 ) );
		}

		for (int x = left + 1; x <= right - 1; x++) {
			for (int y = top + 1; y <= bottom - 1; y++) {
				boolean outerRing = x == left + 1 || x == right - 1 || y == top + 1 || y == bottom - 1;
				if (outerRing && (x + y) % 2 == 0 && !nearEntrance( entrances, x, y )) {
					Painter.set( level, x, y, Terrain.REGION_DECO );
				}
			}
		}
	}

	private static boolean nearEntrance( ArrayList<Point> entrances, int x, int y ) {
		for (Point e : entrances) {
			if (Math.abs( e.x - x ) <= 1 && Math.abs( e.y - y ) <= 1) return true;
		}
		return false;
	}
}
