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

//폭 2 차가운 용암 줄기가 바위 막대를 지날 때마다 오른쪽, 왼쪽으로 한 칸씩 흔들린다.
//막대 수는 (세로 - 3) / 3이고 남는 줄은 맨 아래 줄기가 길어진다
public class SlagChuteRoom extends FlexRoom {

	//장애물이 좌우로 붙어 있어 가로와 세로를 맞바꾸면 위아래로 겹쳐 보인다
	@Override
	protected boolean turnable() {
		return false;
	}

	private static final Sizes SIZES = Sizes.grid( Axis.fixed( 9 ), Axis.range( 6, 12 ) );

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
		int bars = (p.h - 3) / 3;
		int rows = p.h - 2;
		//줄마다 줄기의 왼쪽 칸. 막대 줄은 막대 가운데 칸이다
		int[] stream = new int[rows + 1];
		boolean[] bar = new boolean[rows + 1];
		int y = 1, at = 4;
		stream[y++] = at;
		for (int i = 0; i < bars; i++) {
			bar[y] = true;
			stream[y++] = at;
			stream[y++] = at;
			at += i % 2 == 0 ? 1 : -1;
			stream[y++] = at;
		}
		while (y <= rows) stream[y++] = at;

		for (y = 1; y <= rows; y++) {
			p.fill( 1, y, p.w - 2, y, '.' );
			if (bar[y]) p.fill( stream[y] - 1, y, stream[y] + 1, y, 'A' );
			else p.set( stream[y], y, '~' ).set( stream[y] + 1, y, '~' );
		}
		p.set( 1, 1, '#' ).set( p.w - 2, 1, '#' ).set( 1, rows, '#' ).set( p.w - 2, rows, '#' );
		p.set( stream[2] - 2, 2, 'e' ).set( 1, 4, ',' );
		for (int x = 2; x < p.w - 2; x++) {
			if (p.at( x, 1 ) == '.') p.set( x, 0, '+' );
			if (p.at( x, rows ) == '.') p.set( x, p.h - 1, '+' );
		}
		p.set( stream[1] + 1, 0, 'D' );
		for (y = 2; y <= rows; y++) {
			if (bar[y - 1]) p.set( 0, y, '+' ).set( p.w - 1, y, '+' );
		}
	}

	//계단은 줄기에서 먼 왼쪽 마른 바닥부터
	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		return x;
	}
}
