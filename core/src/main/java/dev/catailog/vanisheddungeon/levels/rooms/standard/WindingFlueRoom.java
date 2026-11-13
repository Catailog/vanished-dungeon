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

import java.util.Arrays;

//폭 2 ㄹ자 통로. 다리 수는 (세로 - 1) / 3이고, 남는 줄은 시드로 고른 연결부부터 한 줄씩 길어진다.
//다리 수가 홀수여야 두 끝이 서로 다른 옆면에 닿아 문 자리가 네 면에 다 있으므로 세로는 10-12만 쓴다
public class WindingFlueRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.grid( Axis.range( 7, 9 ), Axis.range( 10, 12 ) );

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
		int legs = (p.h - 1) / 3;
		int[] links = new int[legs - 1];
		Arrays.fill( links, 1 );
		int first = Random.Int( links.length );
		for (int i = 0; i < p.h - 1 - 3 * legs; i++) links[(first + i) % links.length]++;

		int y0 = 1;
		for (int i = 0; i < legs; i++) {
			p.fill( 1, y0, p.w - 2, y0 + 1, '.' );
			if (i == legs - 1) break;
			//보일러는 다리가 다음 연결부로 꺾이는 끝의 바깥 모서리에
			boolean right = i % 2 == 0;
			int x0 = right ? p.w - 3 : 1;
			p.fill( x0, y0 + 2, x0 + 1, y0 + 1 + links[i], '.' );
			p.set( right ? p.w - 2 : 1, y0, 'P' );
			y0 += 2 + links[i];
		}
		p.set( 1, 1, ',' ).set( 1, p.h - 2, ',' ).set( p.w - 2, p.h - 2, ',' );
		p.set( 1, 0, '+' ).set( 2, 0, '+' ).set( 0, 1, '+' ).set( 0, 2, '+' );
		p.set( p.w - 1, p.h - 3, '+' ).set( p.w - 1, p.h - 2, '+' ).set( p.w - 3, p.h - 1, '+' ).set( p.w - 2, p.h - 1, '+' );
	}

	//꺾이는 모퉁이의 보일러 둘레는 비운다
	@Override
	protected boolean stairZoneAt( String[] map, int x, int y ) {
		return !near( map, x, y, 'P' );
	}
}
