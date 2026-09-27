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

public class GeodeHallRoom extends QuartzRoom {

	private static final int RING = 3;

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
		Painter.fill( level, this, Terrain.WALL );
		Painter.fillEllipse( level, this, 1, Terrain.EMPTY );

		int cx = middleX();
		int cy = middleY();
		int diagonal = RING * 2 / 3;
		int[][] ring = {{RING, 0}, {-RING, 0}, {0, RING}, {0, -RING},
				{diagonal, diagonal}, {-diagonal, diagonal}, {diagonal, -diagonal}, {-diagonal, -diagonal}};
		for (int[] offset : ring) {
			Painter.set( level, cx + offset[0], cy + offset[1], Terrain.STATUE );
		}
		Painter.set( level, cx, cy, Terrain.STATUE );

		//방 모서리 근처 문은 둥근 바닥 밖이라 거기까지 길을 이음
		Point middle = new Point( cx, cy );
		for (Door door : connected.values()) {
			door.set( Door.Type.REGULAR );
			Painter.carveToward( level, pointInside( door, 1 ), middle, Terrain.EMPTY, Terrain.EMPTY );
		}
	}
}
