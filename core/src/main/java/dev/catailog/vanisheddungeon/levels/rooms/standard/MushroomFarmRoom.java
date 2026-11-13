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

//잉걸불버섯 이랑과 온천수 도랑이 한 줄씩 번갈아 놓이고, 도랑마다 마른 칸 하나가 오른쪽, 왼쪽을 번갈아 이랑을 잇는다.
//세로가 홀수라 이랑으로 시작해 이랑으로 끝나고, 불은 이랑 수와 상관없이 위에서부터 뱀처럼 내려간다
public class MushroomFarmRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.grid( Axis.range( 9, 13 ), Axis.steps( 5, 2, 3 ) );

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
		int last = p.h - 2;
		for (int y = 1; y <= last; y++) {
			if (y % 2 == 1) {
				p.fill( 1, y, p.w - 2, y, '^' );
			} else {
				p.fill( 1, y, p.w - 2, y, '~' ).set( (y / 2) % 2 == 1 ? p.w - 3 : 2, y, '^' );
			}
		}
		p.set( 1, 1, '#' ).set( 1, 2, '#' ).set( 2, 1, '.' ).set( p.w - 2, 1, '.' );
		p.set( 2, 0, '+' ).set( p.w - 2, 0, '+' ).set( p.w - 1, 1, '+' );
		for (int y = 3; y <= last; y += 2) {
			p.set( 1, y, '.' ).set( 0, y, '+' );
		}
		p.set( p.w - 2, last, '#' ).set( p.w - 3, last, '.' );
		p.set( 1, p.h - 1, '+' ).set( p.w - 3, p.h - 1, '+' );
	}
}
