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

//벽으로 나뉜 두 채굴장을 가운데 1칸 구멍이 잇고, 구멍의 대각 네 칸에 막은 까닭인 낙석 경고판이 선다.
//구멍에서 터진 폭탄은 넷을 함께 부숴 두 채굴장의 구멍 둘레에 낙석을 떨어뜨린다
public class SealedDiggingRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.grid( Axis.range( 9, 13 ), Axis.fixed( 9 ) );

	private static final int HOLE_ROW = 4;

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
		p.fill( 1, 1, w - 2, HOLE_ROW - 1, '.' ).fill( 1, HOLE_ROW + 1, w - 2, h - 2, '.' ).set( cx, HOLE_ROW, '.' );
		for (int x = cx - 1; x <= cx + 1; x += 2) p.set( x, HOLE_ROW - 1, '!' ).set( x, HOLE_ROW + 1, '!' );
		p.set( 1, 1, 'P' ).set( w - 3, 1, 'P' );
		p.set( 2, h - 2, 'x' ).set( 4, h - 2, 'x' ).set( w - 3, h - 2, 'P' );
		//고사리는 구멍에서 먼 쪽에 자랐다: 바깥 벽 줄의 두 문 앞 사이와 그 안쪽 줄의 양옆
		grow( p, 1, 2, w - 4 );
		grow( p, h - 2, 3, w - 4 );
		for (int y : new int[]{ 2, h - 3 }) p.fill( 2, y, cx - 2, y, '^' ).fill( cx + 2, y, w - 3, y, '^' );
		p.set( 2, 0, '+' ).set( w - 4, 0, '+' ).set( 3, h - 1, '+' ).set( w - 4, h - 1, '+' );
		for (int y : new int[]{ 2, 3, 5, 6 }) p.set( 0, y, '+' ).set( w - 1, y, '+' );
	}

	private static void grow( Plan p, int y, int doorA, int doorB ) {
		for (int x = doorA + 1; x < doorB; x++) {
			if (p.at( x, y ) == '.') p.set( x, y, '^' );
		}
	}

	//계단은 구멍 열에 가까운 칸부터
	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		return Math.abs( x - map[0].length() / 2 );
	}
}
