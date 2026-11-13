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

//위 벽 선반이 틈 양쪽으로 끊김 없이 이어져 한쪽 끝에 불을 붙이면 줄을 따라 탄다. 방이 넓어지면 불길만 길어진다.
//위 벽의 문 자리 틈, 5칸 줄기, 혼천의가 한가운데 열을 함께 써서 가로는 홀수만 쓴다
public class GrimoireLibraryRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.grid( Axis.steps( 11, 2, 3 ), Axis.fixed( 9 ) );

	private static final int SHELF_PAIR_ROW = 3;
	private static final int HALL_BOTTOM = 4;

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
		int cx = p.cx();
		p.fill( 1, 1, p.w - 2, HALL_BOTTOM, '.' );
		for (int x = 1; x < p.w - 1; x++) {
			if (Math.abs( x - cx ) > 1) p.set( x, 1, 'B' );
		}
		for (int x = 2; x + 1 <= cx - 2; x += 3) {
			for (int xx = x; xx <= x + 1; xx++) {
				p.set( xx, SHELF_PAIR_ROW, 'B' ).set( p.w - 1 - xx, SHELF_PAIR_ROW, 'B' );
			}
		}
		p.fill( cx - 2, HALL_BOTTOM + 1, cx + 2, p.h - 2, 's' );
		p.set( cx, (HALL_BOTTOM + 1 + p.h - 2) / 2, 'P' );
		p.set( cx - 1, 0, '+' ).set( cx, 0, 'D' ).set( cx + 1, 0, '+' );
		for (int y = 2; y <= HALL_BOTTOM; y++) {
			p.set( 0, y, '+' ).set( p.w - 1, y, '+' );
		}
		p.fill( cx - 1, p.h - 1, cx + 1, p.h - 1, '+' );
	}

	//계단은 열람 홀에, 선반 쌍 사이 가운데 칸부터. 혼천의 단은 비워 둔다
	@Override
	protected boolean stairZoneAt( String[] map, int x, int y ) {
		return y <= HALL_BOTTOM;
	}

	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		float dx = x - map[0].length() / 2, dy = y - SHELF_PAIR_ROW;
		return dx * dx + dy * dy;
	}
}
