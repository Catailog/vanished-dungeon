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

public class ChasmRingRoom extends StandardRoom {

	private static final int ISLAND_MARGIN = 2;

	@Override
	public int minWidth() {
		return Math.max(10, super.minWidth());
	}

	@Override
	public int minHeight() {
		return Math.max(10, super.minHeight());
	}

	@Override
	protected int sizeParity() {
		return 0;
	}

	@Override
	public float[] sizeCatProbs() {
		return new float[]{0, 3, 1};
	}

	@Override
	public void paint(Level level) {
		Painter.fill( level, this, Terrain.WALL );
		Painter.fill( level, this, 1 , Terrain.CHASM );

		//크기가 짝수여야 2x2 벽이 섬 정중앙에 옴
		int w = (width() - 2 * ISLAND_MARGIN) & ~1;
		int h = (height() - 2 * ISLAND_MARGIN) & ~1;
		int x = left + ISLAND_MARGIN;
		int y = top + ISLAND_MARGIN;
		Painter.fillEllipse( level, x, y, w, h, Terrain.EMPTY );
		Painter.fill( level, x + w / 2 - 1, y + h / 2 - 1, 2, 2, Terrain.WALL );

		Point middle = new Point( x + w / 2, y + h / 2 );
		for (Door door : connected.values()) {
			door.set( Door.Type.REGULAR );
			pathToIsland( level, pointInside( door, 1 ), middle );
		}
	}

	private void pathToIsland( Level level, Point from, Point middle ) {
		Point p = new Point( from );
		for (int steps = width() + height(); steps > 0 && level.map[level.pointToCell( p )] != Terrain.EMPTY; steps--) {
			Painter.set( level, p, Terrain.EMPTY );
			if (Math.abs( middle.x - p.x ) >= Math.abs( middle.y - p.y )) {
				p.x += Integer.signum( middle.x - p.x );
			} else {
				p.y += Integer.signum( middle.y - p.y );
			}
		}
	}
}
