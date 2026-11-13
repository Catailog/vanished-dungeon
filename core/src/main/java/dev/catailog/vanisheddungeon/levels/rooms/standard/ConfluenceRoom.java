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

//물은 배수구에서 나오므로 두 장식 벽은 물줄기가 시작하는 칸 바로 위에 둔다
public class ConfluenceRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.grid(
			Axis.of( new int[]{ 9, 11 }, new float[]{ 1, 1 } ),
			Axis.of( new int[]{ 10, 11, 12 }, new float[]{ 1, 1, 1 } ) );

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
		int w = p.w, h = p.h, cx = p.cx();
		int bends = (w - 7) / 2;
		int straight = (h - 7 - bends) / 2;
		p.fill( 1, 2, w - 2, h - 2, '.' );
		p.set( cx, 1, '.' ).set( cx - bends, 1, 'D' ).set( cx + bends, 1, 'D' );
		for (int x : new int[]{ 1, 2, w - 3, w - 2 }) p.set( x, h - 2, '#' );
		p.set( 1, h - 3, '#' ).set( w - 2, h - 3, '#' );

		int rows = bends + straight;
		int x = cx - bends;
		for (int i = 0; i < rows; i++) {
			water( p, x, 2 + i );
			if (i >= rows - (bends - 1)) {
				water( p, x + 1, 2 + i );
				x++;
			}
		}
		int lid = 2 + rows, statue = lid + 1, wide = lid + 2, narrow = lid + 3;
		p.fill( cx - 1, lid, cx + 1, lid, '~' ).fill( cx - 1, narrow, cx + 1, narrow, '~' );
		p.set( cx - 1, statue, '~' ).set( cx, statue, 'S' ).set( cx + 1, statue, '~' );
		p.fill( cx - 2, wide, cx + 2, wide, '~' );
		p.fill( cx, narrow + 1, cx, h - 2, '~' );

		p.fill( 1, statue - 2, 2, statue, 's' ).fill( w - 3, statue - 2, w - 2, statue, 's' );
		p.set( 1, statue - 1, 'R' ).set( w - 2, statue - 1, 'R' );
		p.set( 1, 2, 'P' ).set( w - 2, 2, 'A' ).set( 2, h - 3, 'A' ).set( w - 3, h - 3, 'P' );

		p.set( cx, 0, '+' );
		for (int y : new int[]{ statue - 2, statue }) p.set( 0, y, '+' ).set( w - 1, y, '+' );
		for (int c : new int[]{ cx - 2, cx - 1, cx + 1, cx + 2 }) {
			if (p.at( c, h - 2 ) == '.') p.set( c, h - 1, '+' );
		}
	}

	private static void water( Plan p, int x, int y ) {
		p.set( x, y, '~' ).set( p.w - 1 - x, y, '~' );
	}

	//계단은 목 바로 아래 두 물줄기 사이부터
	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		float dx = x - map[0].length() / 2, dy = y - 2;
		return dx * dx + dy * dy;
	}
}
