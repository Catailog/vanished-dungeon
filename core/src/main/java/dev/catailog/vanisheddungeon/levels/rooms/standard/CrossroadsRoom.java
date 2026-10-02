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

public class CrossroadsRoom extends QuartzRoom {

	private static final int POST_SPACING = 3;

	@Override
	public int minWidth() {
		return Math.max(13, super.minWidth());
	}

	@Override
	public int minHeight() {
		return Math.max(13, super.minHeight());
	}

	@Override
	protected int sizeParity() {
		return 1;
	}

	@Override
	public float[] sizeCatProbs() {
		return new float[]{0, 2, 1};
	}

	@Override
	public void paint(Level level) {
		Painter.fill( level, this, Terrain.WALL );
		Painter.fillEllipse( level, this, 1, Terrain.EMPTY );

		int cx = middleX();
		int cy = middleY();

		//방 모서리 근처 문은 둥근 바닥 밖이라 거기까지 길을 이음
		//길을 먼저 깔고 나중에 깔리는 선로가 그 위를 덮음
		Point middle = new Point( cx, cy );
		for (Door door : connected.values()) {
			door.set( Door.Type.REGULAR );
			Painter.carveToward( level, pointInside( door, 1 ), middle, Terrain.EMPTY, Terrain.EMPTY );
		}
		ArrayList<Point> entrances = entrancePoints();

		for (int x = left + 1; x < right; x++) {
			if (level.map[x + cy * level.width()] == Terrain.EMPTY) Painter.set( level, x, cy, Terrain.EMPTY_SP );
		}
		for (int y = top + 1; y < bottom; y++) {
			if (level.map[cx + y * level.width()] == Terrain.EMPTY) Painter.set( level, cx, y, Terrain.EMPTY_SP );
		}

		for (int x = left + 1; x < right; x++) {
			if ((x - cx) % POST_SPACING == 0 && Math.abs( x - cx ) >= 2) {
				placeFree( level, entrances, x, cy - 1, Terrain.STATUE_SP );
				placeFree( level, entrances, x, cy + 1, Terrain.STATUE_SP );
			}
		}
		for (int y = top + 1; y < bottom; y++) {
			if ((y - cy) % POST_SPACING == 0 && Math.abs( y - cy ) >= 2) {
				placeFree( level, entrances, cx - 1, y, Terrain.STATUE_SP );
				placeFree( level, entrances, cx + 1, y, Terrain.STATUE_SP );
			}
		}
		for (int dx = -1; dx <= 1; dx += 2) {
			for (int dy = -1; dy <= 1; dy += 2) {
				placeFree( level, entrances, cx + dx, cy + dy, Terrain.STATUE_SP );
			}
		}
		surroundWithSpecialFloor( level, Terrain.STATUE_SP );
	}
}
