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

//가운데 통(높이 3)의 네 귀퉁이에서 폭 1 관이 위아래로 나가 방 모서리로 꺾이고, 좌우 가운데에도 짧은 관이 있다.
//관은 어느 크기든 폭 1이라 매연이 고이고, 통만 넓어 금방 걷힌다. 세로가 짝수면 아래 관이 한 칸 길다
public class DustCollectorRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.grid( Axis.range( 9, 13 ), Axis.range( 9, 13 ) );

	private static final int SIDE_PIPE = 2;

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
		int tankLeft = tankLeft(), tankRight = tankRight( p.w );
		int tankTop = tankTop( p.h ), mid = tankTop + 1;
		for (int x : new int[]{ tankLeft, tankRight }) {
			p.fill( x, 1, x, p.h - 2, '.' );
		}
		p.fill( 1, 1, tankLeft, 1, '.' ).fill( tankRight, 1, p.w - 2, 1, '.' );
		p.fill( 1, p.h - 2, tankLeft, p.h - 2, '.' ).fill( tankRight, p.h - 2, p.w - 2, p.h - 2, '.' );
		p.fill( 1, mid, p.w - 2, mid, '.' );
		p.fill( tankLeft, tankTop, tankRight, tankTop + 2, '.' );

		int width = tankRight - tankLeft + 1, cx = p.cx();
		if (width == 3) {
			p.set( cx, mid, ',' );
		} else if (width % 2 == 1) {
			p.set( cx - 1, mid, ',' ).set( cx + 1, mid, ',' );
		} else {
			p.set( tankLeft + width / 2 - 1, mid, ',' ).set( tankLeft + width / 2, mid, ',' );
		}

		p.set( 1, 0, '+' ).set( p.w - 2, 0, '+' ).set( 1, p.h - 1, '+' ).set( p.w - 2, p.h - 1, '+' );
		for (int y : new int[]{ 1, mid, p.h - 2 }) {
			p.set( 0, y, '+' ).set( p.w - 1, y, '+' );
		}
	}

	private static int tankLeft() {
		return 1 + SIDE_PIPE;
	}

	private static int tankRight( int w ) {
		return w - 2 - SIDE_PIPE;
	}

	private static int tankTop( int h ) {
		return 2 + (h - 7) / 2;
	}

	//계단은 통 안에만. 관이 닿는 통 양 끝 열(관 어귀)과 통 한가운데는 비운다
	@Override
	protected boolean stairZoneAt( String[] map, int x, int y ) {
		int w = map[0].length(), top = tankTop( map.length );
		return x > tankLeft() && x < tankRight( w ) && y >= top && y <= top + 2 && !(x == w / 2 && y == top + 1);
	}

	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		return Math.abs( x - map[0].length() / 2 ) <= 1 ? 0 : 1;
	}

	//이 방의 목은 문이 안 나도 방 모양으로 남긴다
	@Override
	public boolean closesNecks() {
		return false;
	}
}
