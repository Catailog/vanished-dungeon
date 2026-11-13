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

public class SewerForkRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.grid(
			Axis.of( new int[]{ 9, 11 }, new float[]{ 1, 1 } ),
			Axis.of( new int[]{ 8, 9 }, new float[]{ 1, 1 } ) );

	@Override
	protected Sizes sizes() {
		return SIZES;
	}

	@Override
	protected int openFaces() {
		return faces( LEFT, TOP, RIGHT, BOTTOM );
	}

	private static int steps( int w ) {
		return (w - 7) / 2;
	}

	@Override
	protected void build( Plan p ) {
		int w = p.w, h = p.h, cx = p.cx(), n = steps( w );
		p.set( 1, 1, 'R' ).set( 2, 1, '^' ).set( 1, 2, '.' ).set( 2, 2, '.' );
		p.set( w - 2, 1, 'P' ).set( w - 3, 1, '^' ).set( w - 2, 2, '.' ).set( w - 3, 2, '.' );
		for (int i = 1; i <= n; i++) {
			for (int x = 1 + i; x <= 2 + i; x++) p.set( x, 2 + i, '.' ).set( w - 1 - x, 2 + i, '.' );
		}
		p.fill( cx - 1, 3 + n, cx + 1, 3 + n, 's' );
		for (int y = 4 + n; y < h - 1; y++) p.set( cx - 1, y, 's' ).set( cx, y, '~' ).set( cx + 1, y, 's' );
		p.set( 2, 0, '+' ).set( w - 3, 0, '+' ).set( 0, 2, '+' ).set( w - 1, 2, '+' );
		p.set( cx - 1, h - 1, '+' ).set( cx + 1, h - 1, '+' );
	}

	//계단은 한쪽 갈래의 마지막 칸, 줄기 머리 바로 위다
	@Override
	protected boolean stairZoneAt( String[] map, int x, int y ) {
		int w = map[0].length(), n = steps( w );
		return y == 2 + n && (x == 2 + n || x == w - 3 - n);
	}
}
