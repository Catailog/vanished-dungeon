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

//가운데 3x3 고사리 칸을 사방 격실이 두르고, 사이는 안쪽 철문이다. 크기가 바뀌면 격실 깊이만 바뀐다.
//오른쪽 격실은 깊이 2 이상이라 석탄 보관함이 철문에서 2칸 떨어져 폭발(3x3)이 철문에 닿지 않는다
public class FireproofStoreRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.grid( Axis.range( 10, 12 ), Axis.range( 9, 13 ) );

	private static final int MAX_DEPTH = 3;

	@Override
	protected Sizes sizes() {
		return SIZES;
	}

	@Override
	protected int openFaces() {
		return faces( LEFT, TOP, RIGHT, BOTTOM );
	}

	@Override
	protected boolean stairSize( int w, int h ) {
		return h < 9 || h > 11;
	}

	@Override
	protected void build( Plan p ) {
		int[] lr = split( p.w - 7, 1, 2 );
		int[] tb = split( p.h - 7, 1, 1 );
		int left = lr[0], top = tb[0];
		int x0 = left + 2, y0 = top + 2;
		int cx = x0 + 1, cy = y0 + 1;

		p.fill( x0, y0, x0 + 2, y0 + 2, '^' );
		p.set( x0 - 1, cy, '+' ).set( x0 + 3, cy, '+' ).set( cx, y0 - 1, '+' ).set( cx, y0 + 3, '+' );
		p.fill( 1, cy - 1, left, cy + 1, '.' ).set( left, cy, '^' );
		p.fill( cx - 1, 1, cx + 1, top, '.' );
		p.set( cx - 1, top, 'B' ).set( cx, top, '^' ).set( cx + 1, top, 'B' );
		p.fill( cx - 1, y0 + 4, cx + 1, p.h - 2, 's' ).set( cx, y0 + 4, ',' );
		p.fill( x0 + 4, cy - 1, p.w - 2, cy + 1, '.' ).set( x0 + 4, cy, '^' ).set( p.w - 2, cy, 'S' );

		for (int y = cy - 1; y <= cy + 1; y++) p.set( 0, y, '+' );
		p.set( p.w - 1, cy - 1, '+' ).set( p.w - 1, cy + 1, '+' );
		for (int x = cx - 1; x <= cx + 1; x++) {
			if (p.at( x, 1 ) != 'B') p.set( x, 0, '+' );
			p.set( x, p.h - 1, '+' );
		}
	}

	//마주 보는 두 격실 깊이(각 1-3). 되도록 같게 나누고, 남는 한 칸은 시드로 어느 쪽에
	private static int[] split( int total, int minA, int minB ) {
		int a = total / 2, b = total - a;
		if (a != b && Random.Int( 2 ) == 0) {
			int t = a;
			a = b;
			b = t;
		}
		a = Math.max( minA, Math.min( MAX_DEPTH, a ) );
		b = Math.max( minB, Math.min( MAX_DEPTH, b ) );
		if (a + b != total) a = total - b;
		return new int[]{ a, b };
	}

	//계단은 아래 격실 철판 위부터
	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		return map[y].charAt( x ) == 's' ? 0 : 1;
	}

	//격실 문 앞 칸은 문이 안 나도 격실 모양으로 남긴다
	@Override
	public boolean closesNecks() {
		return false;
	}
}
