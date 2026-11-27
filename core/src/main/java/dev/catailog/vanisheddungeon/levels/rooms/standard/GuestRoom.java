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

//두 카펫은 칸막이에 붙어 있어야 안쪽 문이 곧장 카펫으로 열린다. 가로 10에서는 오른쪽 방이 한 칸 넓다
public class GuestRoom extends FlexRoom {

	private static final float[] EVEN = { 1, 1, 1 };
	private static final Sizes SIZES = Sizes.grid(
			Axis.of( new int[]{ 11, 12, 13 }, EVEN ),
			Axis.of( new int[]{ 8, 9, 10 }, EVEN ) );

	private static final int CARPET_TOP = 2;

	@Override
	protected Sizes sizes() {
		return SIZES;
	}

	@Override
	protected int openFaces() {
		return faces( LEFT, RIGHT, BOTTOM );
	}

	private static int leftWidth( int w ) {
		return (w - 3) / 2;
	}

	@Override
	protected void build( Plan p ) {
		int w = p.w, h = p.h, left = leftWidth( w ), wall = left + 1;
		p.fill( 1, 1, w - 2, h - 2, '.' );
		p.fill( wall, 1, wall, h - 2, '#' ).set( wall, CARPET_TOP + 1, '+' );
		p.fill( left - 2, CARPET_TOP, left, CARPET_TOP + 1, 's' ).set( left - 1, CARPET_TOP, 'R' );
		p.fill( wall + 1, CARPET_TOP, wall + 3, CARPET_TOP + 1, 's' ).set( wall + 2, CARPET_TOP, 'R' );
		p.set( 1, 1, 'B' ).set( w - 2, 1, 'B' ).set( 1, 4, 'S' ).set( w - 2, 4, 'S' );
		p.set( 2, 0, 'D' ).set( w - 3, 0, 'D' );
		p.set( 0, CARPET_TOP + 1, '+' ).set( w - 1, CARPET_TOP + 1, '+' );
		if (h - 2 >= 5) p.set( 0, h - 2, '+' ).set( w - 1, h - 2, '+' );
		for (int x : new int[]{ left - 1, left, wall + 1, wall + 2 }) p.set( x, h - 1, '+' );
	}

	//계단은 왼쪽 방 윗줄의 칸막이 쪽부터, 그다음 오른쪽 방 윗줄
	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		int w = map[0].length(), wall = leftWidth( w ) + 1;
		if (y == 1 && x < wall) return wall - x;
		if (y == 1) return w + w - x;
		return 3 * w + super.stairOrderAt( map, x, y );
	}
}
