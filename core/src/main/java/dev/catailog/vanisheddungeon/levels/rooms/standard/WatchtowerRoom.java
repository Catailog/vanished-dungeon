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

public class WatchtowerRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.pairs( new int[][]{ {9, 9, 2}, {11, 9, 1}, {9, 11, 1} } );

	@Override
	protected Sizes sizes() {
		return SIZES;
	}

	@Override
	protected int openFaces() {
		return faces( LEFT, TOP, RIGHT, BOTTOM );
	}

	@Override
	protected void build( Plan p ) {
		int w = p.w, h = p.h, cx = p.cx(), cy = p.cy();
		int armX = (w - 7) / 2, armY = (h - 7) / 2;
		boolean big = armX > 1 || armY > 1;
		p.fill( 1, 1, w - 2, h - 2, '.' );
		for (int x : new int[]{ 1, 2, w - 3, w - 2 }) p.set( x, 1, '#' ).set( x, h - 2, '#' );
		p.set( 1, 2, '#' ).set( w - 2, 2, '#' ).set( 1, h - 3, '#' ).set( w - 2, h - 3, '#' );

		for (int y = 1; y < h - 1; y++) {
			for (int x = 1; x < w - 1; x++) {
				if (tower( x - cx, y - cy, armX, armY, big )) p.set( x, y, '#' );
			}
		}
		//탑에 닿는 칸이 특수 바닥 밑동이고, 좌우 문으로 이어지는 가운데 줄만 맨바닥으로 둔다
		for (int y = 1; y < h - 1; y++) {
			if (y == cy) continue;
			for (int x = 1; x < w - 1; x++) {
				if (p.at( x, y ) != '.') continue;
				for (int[] d : new int[][]{ {1, 0}, {-1, 0}, {0, 1}, {0, -1} }) {
					if (tower( x + d[0] - cx, y + d[1] - cy, armX, armY, big )) p.set( x, y, 's' );
				}
			}
		}
		p.set( 2, 2, 'R' ).set( w - 3, 2, 'R' ).set( 2, h - 3, 'R' ).set( w - 3, h - 3, 'R' );
		p.set( cx, 1, '^' ).set( 1, cy - 1, '^' ).set( w - 2, cy, ',' );

		p.fill( cx - 1, 0, cx + 1, 0, '+' ).fill( cx - 1, h - 1, cx + 1, h - 1, '+' );
		p.fill( 0, cy - 1, 0, cy + 1, '+' ).fill( w - 1, cy - 1, w - 1, cy + 1, '+' );
	}

	private static boolean tower( int dx, int dy, int armX, int armY, boolean big ) {
		return dy == 0 && Math.abs( dx ) <= armX || dx == 0 && Math.abs( dy ) <= armY
				|| big && Math.abs( dx ) <= 1 && Math.abs( dy ) <= 1;
	}
}
