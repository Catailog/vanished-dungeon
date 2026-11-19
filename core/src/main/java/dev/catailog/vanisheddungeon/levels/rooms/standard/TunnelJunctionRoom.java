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

//고사리 우거진 십자 갈림목. 갈래 어귀마다 광산 이정표가 서고, 한가운데 낙석 경고판의 둘레 3x3이 갈림목 한복판 전체다
public class TunnelJunctionRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.grid( Axis.range( 11, 13 ), Axis.fixed( 7 ) );

	//계단 방은 가로 갈래를 이정표 너머로 늘여 갈래 끝에 계단을 둔다
	private static final Sizes STAIR_SIZES = Sizes.grid( Axis.fixed( 15 ), Axis.fixed( 7 ) );

	private static final int MID = 3;

	@Override
	protected Sizes sizes() {
		return SIZES;
	}

	@Override
	protected Sizes stairRoomSizes() {
		return STAIR_SIZES;
	}

	@Override
	protected int openFaces() {
		return faces( LEFT, TOP, RIGHT, BOTTOM );
	}

	//계단 방은 가로 갈래 끝에만 계단을 둔다
	@Override
	protected boolean stairZoneAt( String[] map, int x, int y ) {
		return y == MID && Math.abs( x - map[0].length() / 2 ) > 3;
	}

	@Override
	protected void build( Plan p ) {
		int w = p.w, h = p.h;
		//짝수 가로는 가로 갈래 한쪽이 한 칸 길다
		int cx = w % 2 == 1 ? w / 2 : w / 2 - 1 + Random.Int( 2 );
		p.fill( 1, MID - 1, w - 2, MID + 1, '.' );
		p.set( cx - 3, MID, '>' ).set( cx - 2, MID, '^' ).set( cx, MID, '!' ).set( cx + 2, MID, '^' ).set( cx + 3, MID, '>' );
		for (int y : new int[]{ 1, h - 2 }) {
			p.fill( cx - 2, y, cx + 2, y, '.' ).set( cx - 1, y, '>' ).set( cx + 1, y, '>' );
		}
		for (int x = cx - 2; x <= cx + 2; x += 2) p.set( x, 0, '+' ).set( x, h - 1, '+' );
		p.fill( 0, MID - 1, 0, MID + 1, '+' ).fill( w - 1, MID - 1, w - 1, MID + 1, '+' );
	}
}
