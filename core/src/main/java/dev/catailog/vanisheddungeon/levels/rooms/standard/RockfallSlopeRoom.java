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

//비스듬히 내려가는 폭 5의 띠 한가운데에 낙석 경고판이 대각선으로 2칸 간격으로 서서,
//비스듬히 내려가는 폭 11의 띠. 한가운데에 낙석 경고판이 대각선으로 2칸 간격으로 서서,
//두 판 사이에서 터진 폭탄이 두 판을 함께 부순다
public class RockfallSlopeRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.pairs( new int[][]{ { 9, 8, 2 }, { 10, 9, 5 }, { 11, 10, 2 } } );

	private static final int MAX_SIGNS = 3;

	@Override
	protected Sizes sizes() {
		return SIZES;
	}

	@Override
	protected int openFaces() {
		return faces( LEFT, TOP, RIGHT, BOTTOM );
	}

	private static int slopeLeft( int y ) {
		return Math.max( 1, y - 4 );
	}

	private static int slopeRight( int w, int y ) {
		return Math.min( w - 2, y + 6 );
	}

	@Override
	protected void build( Plan p ) {
		int w = p.w, h = p.h;
		for (int y = 1; y < h - 1; y++) p.fill( slopeLeft( y ), y, slopeRight( w, y ), y, '.' );
		p.set( 1, 1, 'P' );
		for (int y = 2, n = 0; y < h - 2 && n < MAX_SIGNS; y += 2, n++) {
			p.set( y + 1, y, '!' );
			if (n > 0) p.set( slopeRight( w, y - 1 ) - 1, y - 1, '^' );
		}
		p.fill( 2, 0, 4, 0, '+' ).set( 0, 2, '+' );
		//띠가 오른쪽 벽에 닿는 아래 승강장 세 줄과 맨 아랫줄
		p.fill( w - 1, h - 4, w - 1, h - 2, '+' ).fill( slopeLeft( h - 2 ), h - 1, w - 2, h - 1, '+' );
	}

	//계단은 위나 아래 승강장에 가까운 칸부터
	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		return Math.min( x + y, (map[0].length() - x) + (map.length - y) );
	}
}
