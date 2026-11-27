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

public class DressingRoom extends FlexRoom {

	private static final float[] EVEN = { 1, 1, 1 };
	private static final Sizes SIZES = Sizes.grid(
			Axis.of( new int[]{ 9, 11, 13 }, EVEN ),
			Axis.of( new int[]{ 9, 11, 13 }, EVEN ) );

	@Override
	protected Sizes sizes() {
		return SIZES;
	}

	@Override
	protected int openFaces() {
		return faces( TOP, BOTTOM );
	}

	@Override
	protected void build( Plan p ) {
		int w = p.w, h = p.h, cx = p.cx(), length = (w - 5) / 2;
		p.fill( 1, 1, w - 2, h - 2, '.' ).fill( cx, 1, cx, h - 2, 's' );
		for (int y = 2; y < h - 2; y += 2) {
			p.fill( 2, y, 1 + length, y, 'B' ).fill( w - 2 - length, y, w - 3, y, 'B' );
		}
		p.set( cx, 0, '+' ).set( cx, h - 1, '+' );
	}

	//계단은 바깥 통로의 네 모서리, 왼쪽 위부터
	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		int w = map[0].length(), h = map.length;
		int[][] corners = { {1, 1}, {1, h - 2}, {w - 2, h - 2}, {w - 2, 1} };
		for (int i = 0; i < corners.length; i++) {
			if (x == corners[i][0] && y == corners[i][1]) return i;
		}
		return corners.length + super.stairOrderAt( map, x, y );
	}
}
