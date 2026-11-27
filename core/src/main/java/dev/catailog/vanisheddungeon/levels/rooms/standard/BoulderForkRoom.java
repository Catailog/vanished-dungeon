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

//T자 갈림목. 가로 띠 양끝에 랜턴 기둥 둘씩, 아래 갈래 양옆 벽에 붙어 랜턴 둘, 한가운데 광산 이정표가 서서 좌우가 같다.
//가로가 짝수면 이정표는 가운데 두 칸 양옆에 둘이다(맞붙으면 방을 돌렸을 때 위아래로 겹친다)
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
		int w = p.w, h = p.h, c0 = (w - 1) / 2, c1 = w - 1 - c0;
		p.fill( 1, 1, w - 2, 3, '.' ).fill( 3, 4, w - 4, h - 2, '.' );
		p.set( 2, 1, 'P' ).set( 2, 3, 'P' ).set( w - 3, 1, 'P' ).set( w - 3, 3, 'P' );
		if (c0 == c1) p.set( c0, 2, '>' );
		else p.set( c0 - 1, 2, '>' ).set( c1 + 1, 2, '>' );
		p.set( 3, h - 3, 'P' ).set( w - 4, h - 3, 'P' ).fill( c0, h - 4, c1, h - 4, ',' );
		p.fill( 0, 1, 0, 3, '+' ).fill( w - 1, 1, w - 1, 3, '+' ).fill( c0 - 1, h - 1, c1 + 1, h - 1, '+' );
	}

	//계단은 가로 띠 윗줄(랜턴과 이정표 사이)부터
	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		return y == 1 ? 0 : 1;
	}
}
