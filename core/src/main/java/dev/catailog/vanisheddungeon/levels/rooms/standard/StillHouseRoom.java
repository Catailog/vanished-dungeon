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

//가로가 홀수여야 위 틈, 아래 맥아 물 세 칸, 솥 줄이 가운데를 두고 대칭이다
public class StillHouseRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.grid( Axis.steps( 9, 2, 3 ), Axis.fixed( 9 ) );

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
		p.fill( 2, 1, p.w - 3, 1, 'R' ).set( cx, 1, '.' );
		for (int y : new int[]{ 2, p.h - 3 }) {
			p.fill( 1, y, p.w - 2, y, '.' );
			p.set( 1, y, '^' ).set( 2, y, '^' ).set( p.w - 3, y, '^' ).set( p.w - 2, y, '^' );
		}
		for (int y = 3; y < p.h - 3; y++) {
			if ((y - 3) % 2 == 1) {
				p.fill( 1, y, p.w - 2, y, '^' );
				continue;
			}
			p.fill( 1, y, p.w - 2, y, '.' ).set( 1, y, '^' ).set( p.w - 2, y, '^' );
			for (int x = 3; x < p.w - 3; x += 2) p.set( x, y, 'P' );
		}
		p.fill( 2, p.h - 2, p.w - 3, p.h - 2, 'R' ).fill( cx - 1, p.h - 2, cx + 1, p.h - 2, '~' );
		p.set( cx, 0, '+' ).set( cx - 2, 0, 'D' ).set( cx + 2, 0, 'D' );
		for (int y = 3; y < p.h - 3; y++) {
			p.set( 0, y, '+' ).set( p.w - 1, y, '+' );
		}
		p.fill( cx - 1, p.h - 1, cx + 1, p.h - 1, '+' );
	}

	//맥아 물 둘레는 불을 끊는 자리라 계단을 두지 않는다
	@Override
	protected boolean stairZoneAt( String[] map, int x, int y ) {
		return !near( map, x, y, '~' );
	}
}
