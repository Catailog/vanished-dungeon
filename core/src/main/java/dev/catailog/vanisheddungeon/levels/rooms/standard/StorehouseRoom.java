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

public class StorehouseRoom extends StandardRoom {

	private static final int BELT = 2;
	private static final int STACK = 3;
	private static final int CLOSET_HALF = 2;
	private static final int MIN_SIZE = 17;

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

		boolean flipX = Random.Int( 2 ) == 0;
		boolean flipY = Random.Int( 2 ) == 0;
		int w = width();
		int h = height();

		for (int ly = 1; ly <= h - 2; ly++) {
			for (int lx = 1; lx <= w - 2; lx++) {
				if (cart( lx, ly, w, h )) put( level, flipX, flipY, lx, ly, Terrain.STATUE );
			}
		}

		for (Door door : connected.values()) {
			for (int depth = 1; depth <= BELT; depth++) {
				Painter.set( level, pointInside( door, depth ), Terrain.EMPTY );
			}
		}

		int closetX = BELT + 2 + CLOSET_HALF;
		int wallBottom = h - 1 - (BELT + 1) - 1;
		closet( level, flipX, flipY, closetX, wallBottom - 2 * CLOSET_HALF );
		closet( level, flipX, flipY, w - 1 - closetX, wallBottom - 2 * CLOSET_HALF );
	}

	private static boolean cart( int lx, int ly, int w, int h ) {
		if (ly <= BELT || ly >= h - 1 - BELT) return inStack( lx );
		if (lx <= BELT || lx >= w - 1 - BELT) return inStack( ly );
		return false;
	}

	private static boolean inStack( int pos ) {
		return (pos - 1) % (STACK + 1) != STACK;
	}

	private void closet( Level level, boolean flipX, boolean flipY, int cx, int wallTop ) {
		int wallBottom = wallTop + 2 * CLOSET_HALF;
		for (int lx = cx - CLOSET_HALF; lx <= cx + CLOSET_HALF; lx++) {
			put( level, flipX, flipY, lx, wallTop, Terrain.WALL );
			put( level, flipX, flipY, lx, wallBottom, Terrain.WALL );
		}
		for (int ly = wallTop; ly <= wallBottom; ly++) {
			put( level, flipX, flipY, cx - CLOSET_HALF, ly, Terrain.WALL );
			put( level, flipX, flipY, cx + CLOSET_HALF, ly, Terrain.WALL );
		}
		put( level, flipX, flipY, cx, wallTop, Terrain.DOOR );
		put( level, flipX, flipY, cx, wallTop + CLOSET_HALF, Terrain.STATUE );
	}

	private void put( Level level, boolean flipX, boolean flipY, int lx, int ly, int terrain ) {
		Painter.set( level, flipX ? right - lx : left + lx, flipY ? bottom - ly : top + ly, terrain );
	}
}
