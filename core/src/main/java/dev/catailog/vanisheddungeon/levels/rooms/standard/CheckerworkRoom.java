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

//2x2 벽돌 덩이 사이로 폭 1 바람길이 바둑판처럼 난다. 안쪽이 3k+1칸이어야 덩이와 길이 맞아떨어져 가로세로는 9나 12다.
//모든 길이 고리로 이어지게 둔다. 세 면이 벽인 막다른 칸은 숨은 문 자리처럼 보인다
public class CheckerworkRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.pairs( new int[][]{ {9, 9, 2}, {9, 12, 1}, {12, 9, 1} } );

	private static final int STEP = 3;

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
		p.fill( 1, 1, p.w - 2, p.h - 2, '.' );
		for (int y = 1; y < p.h - 1; y++) {
			for (int x = 1; x < p.w - 1; x++) {
				if (!lane( x ) && !lane( y )) p.set( x, y, '#' );
			}
		}
		for (int x = 1 + STEP; x < p.w - 2; x += STEP) {
			p.set( x, 0, '+' ).set( x, p.h - 1, '+' ).set( x, 2, ',' ).set( x, p.h - 3, ',' );
		}
		for (int y = 1 + STEP; y < p.h - 2; y += STEP) {
			p.set( 0, y, '+' ).set( p.w - 1, y, '+' ).set( 1, y, ',' ).set( p.w - 2, y, ',' );
		}
	}

	private static boolean lane( int i ) {
		return (i - 1) % STEP == 0;
	}
}
