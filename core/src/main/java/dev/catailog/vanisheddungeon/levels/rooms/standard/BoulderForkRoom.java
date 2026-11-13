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

//T자 갈림목. 세 갈래 끝마다 랜턴 기둥 둘이 한 칸 틈을 만들고, 갈림목 한가운데 광산 이정표가 선다
public class BoulderForkRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.grid( Axis.range( 9, 13 ), Axis.range( 8, 10 ) );

	@Override
	protected Sizes sizes() {
		return SIZES;
	}

	@Override
	protected int openFaces() {
		return faces( LEFT, RIGHT, BOTTOM );
	}

	@Override
	protected void build( Plan p ) {
		int w = p.w, h = p.h, cx = p.cx();
		p.fill( 1, 1, w - 2, 3, '.' ).fill( cx - 1, 4, cx + 1, h - 2, '.' );
		p.set( 2, 1, 'P' ).set( 2, 3, 'P' ).set( w - 3, 1, 'P' ).set( w - 3, 3, 'P' ).set( cx, 2, '>' );
		p.set( cx - 1, h - 3, 'P' ).set( cx + 1, h - 3, 'P' ).set( cx, h - 4, ',' );
		p.fill( 0, 1, 0, 3, '+' ).fill( w - 1, 1, w - 1, 3, '+' ).fill( cx - 1, h - 1, cx + 1, h - 1, '+' );
	}

	//계단은 가로 띠 윗줄(랜턴과 이정표 사이)부터
	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		return y == 1 ? 0 : 1;
	}
}
