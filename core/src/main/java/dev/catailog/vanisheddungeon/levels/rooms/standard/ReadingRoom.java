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

public class ReadingRoom extends FlexRoom {

	private static final float[] EVEN = { 1, 1, 1 };
	private static final Sizes SIZES = Sizes.grid(
			Axis.of( new int[]{ 9, 11, 13 }, EVEN ),
			Axis.of( new int[]{ 9, 10, 11 }, EVEN ) );

	@Override
	protected Sizes sizes() {
		return SIZES;
	}

	@Override
	protected int openFaces() {
		return faces( LEFT, RIGHT, BOTTOM );
	}

	@Override
	protected void build( Plan p ) {
		int w = p.w, h = p.h, cx = p.cx(), last = h - 3;
		p.fill( 1, 1, w - 2, h - 2, '.' ).fill( 1, 1, w - 2, 1, 'B' );
		p.fill( 2, 3, w - 3, last - 1, 's' ).fill( 3, last, w - 4, last, 's' );
		p.set( cx, 3 + (h - 6) / 2, 'P' );
		p.set( 1, last, 'R' ).set( w - 2, last, 'R' );
		p.fill( 0, 2, 0, Math.min( 4, last - 1 ), '+' ).fill( w - 1, 2, w - 1, Math.min( 4, last - 1 ), '+' );
		p.fill( cx - 1, h - 1, cx + 1, h - 1, '+' );
	}

	//계단은 카펫 왼쪽 위 귀퉁이, 그다음 오른쪽 위 귀퉁이
	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		int w = map[0].length();
		if (y == 3 && x == 2) return 0;
		if (y == 3 && x == w - 3) return 1;
		return 2 + super.stairOrderAt( map, x, y );
	}
}
