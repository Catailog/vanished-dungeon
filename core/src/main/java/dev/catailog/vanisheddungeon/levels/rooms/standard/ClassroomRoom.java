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

import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

public class ClassroomRoom extends StandardRoom {

	private static final int OUTER = 4;
	private static final int INNER = 2;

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
		return new float[]{0, 3, 1};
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

		int side = Random.Int( 4 );
		Painter.drawSquare( level, cx, cy, OUTER, Terrain.BOOKSHELF );
		Painter.set( level, Painter.squareSideCenter( cx, cy, OUTER, side ), Terrain.EMPTY );
		Painter.drawSquare( level, cx, cy, INNER, Terrain.BOOKSHELF );
		Painter.set( level, Painter.squareSideCenter( cx, cy, INNER, (side + 2) % 4 ), Terrain.EMPTY );

		Painter.fill( level, cx - 1, cy - 1, 3, 3, Terrain.EMPTY_SP );
		Painter.set( level, cx, cy, Terrain.PEDESTAL );
		placeloot( level, new Point( cx, cy ) );
	}

	protected void placeloot( Level level, Point p ) {
		level.drop( Generator.random( Generator.Category.SCROLL ), level.pointToCell( p ) );
	}
}
