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

//가로가 늘면 건조 구덩이만 넓어진다. 솥 단(3x3)과 그 위 모서리 술통의 거리는 그대로다
public class HopLoftRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.grid( Axis.range( 11, 13 ), Axis.fixed( 8 ) );

	private static final int PIT_TOP = 2;

	@Override
	protected Sizes sizes() {
		return SIZES;
	}

	@Override
	protected int openFaces() {
		return faces( RIGHT, BOTTOM );
	}

	@Override
	protected void build( Plan p ) {
		int pitRight = p.w - 5;
		int pitRows = p.h - 5;
		int potLeft = pitRight + 1;
		p.fill( 1, 1, p.w - 3, 1, '.' ).set( p.w - 2, 1, 'R' );
		for (int i = 0; i < pitRows; i++) {
			int y = PIT_TOP + i;
			p.set( 1, y, '.' ).fill( 2, y, pitRight, y, ':' ).fill( potLeft, y, p.w - 2, y, 's' ).set( p.w - 1, y, '+' );
			//홉 다발은 구덩이 가장자리에 닿지 않는다
			if (i % 2 == 1) {
				for (int x = 3; x < pitRight; x += 2) p.set( x, y, 'A' );
			}
		}
		p.set( potLeft + 1, PIT_TOP + pitRows / 2, 'P' );
		int floor = PIT_TOP + pitRows, tables = floor + 1;
		p.set( 1, floor, '^' ).fill( 2, floor, pitRight, floor, '.' ).set( p.w - 2, floor, '.' ).set( p.w - 1, floor, '+' );
		p.set( 1, tables, 'R' ).fill( 2, tables, pitRight, tables, '.' ).set( pitRight - 1, tables, 'S' ).set( p.w - 2, tables, 'R' );
		for (int x = 2; x <= pitRight; x++) {
			if (p.at( x, tables ) == '.') p.set( x, p.h - 1, '+' );
		}
	}

	//계단은 구덩이 바로 아래 바닥 줄에
	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		return y == map.length - 3 ? 0 : 1;
	}
}
