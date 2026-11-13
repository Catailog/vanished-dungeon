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

//2칸 폭 물줄기가 한 줄에 한 칸씩 내려가고, 왼쪽 걷는 길과 오른쪽 특수 바닥 단도 같은 기울기라 크기가 바뀌어도 대각선 하나로 읽힌다
public class SteppedDrainRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.pairs( new int[][]{ {8, 7, 1}, {9, 8, 1}, {10, 9, 1} } );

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
		int w = p.w, h = p.h, steps = h - 2;
		for (int y = 1; y <= steps; y++) {
			int lo = Math.max( 1, y - 2 );
			int hi = Math.min( w - 2, y == 1 ? y + 3 : y + 4 );
			for (int x = lo; x <= hi; x++) p.set( x, y, x == y || x == y + 1 ? '~' : x < y ? '.' : 's' );
		}
		p.set( Math.min( w - 2, 4 ), 1, 'A' ).set( 1, 3, 'P' ).set( 2, 4, 'S' ).set( w - 2, steps - 2, 'R' );
		p.set( 1, 0, 'D' );
		p.set( 3, 0, '+' ).set( 0, 2, '+' ).set( w - 1, steps - 3, '+' ).set( w - 1, steps - 1, '+' );
		p.set( steps - 2, h - 1, '+' ).set( steps - 1, h - 1, '+' );
	}

	//계단은 특수 바닥 단의 위쪽, 물줄기에서 먼 칸부터
	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		int w = map[0].length();
		return map[y].charAt( x ) == 's' ? y * w - x : map.length * w + x + y;
	}
}
