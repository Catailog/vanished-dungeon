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

import com.watabou.utils.Random;

//광맥을 쫓아 손가락처럼 판 다섯 갈래 막장. 가운데 셋은 위 벽까지 닿고 바깥 둘은 짧으며 길이가 서로 다르다.
//가운데 갈래 어귀 아래 랜턴 기둥 때문에 가운데 갈래는 손바닥과 대각선으로만 이어진다
public class BranchedFaceRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.grid( Axis.fixed( 11 ), Axis.range( 7, 9 ) );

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
		int h = p.h, palm = h - 3, len = h - 4;
		int left = Math.max( 1, len / 4 );
		int right = Math.max( left + 1, (len + 1) / 2 );
		if (len >= 5 && Random.Int( 2 ) == 0) right = Math.min( len - 1, right + 1 );
		p.fill( 1, palm, p.w - 2, h - 2, '.' );
		int[][] fingers = { { 1, left }, { 3, len }, { 5, len }, { 7, len }, { 9, right } };
		for (int[] f : fingers) {
			int x = f[0], tip = palm - f[1];
			p.fill( x, tip, x, palm - 1, '.' ).set( x, tip, ',' );
			if (f[1] < len) p.set( x, tip - 1, 'D' );
		}
		p.set( 3, 2, ',' ).set( 5, palm, 'P' );
		for (int x = 3; x <= 7; x += 2) p.set( x, 0, 'd' );
		p.set( 4, h - 1, '+' ).set( 6, h - 1, '+' ).fill( 0, palm, 0, h - 2, '+' ).fill( p.w - 1, palm, p.w - 1, h - 2, '+' );
	}

	//계단은 손바닥 아래 귀퉁이 쪽부터
	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		int w = map[0].length();
		return Math.min( x - 1, w - 2 - x ) + (map.length - 2 - y);
	}

	//갈래 끝은 문이 안 나도 막장으로 남긴다
	@Override
	public boolean closesNecks() {
		return false;
	}
}
