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

//가로 = 3 x 벽감 수 + 1. 벽감(2칸)마다 칸막이 벽이 있어 한 벽감의 불이 풀을 타고 옆 벽감으로 넘지 않는다
public class CooperageRoom extends FlexRoom {

	//장애물이 좌우로 붙어 있어 가로와 세로를 맞바꾸면 위아래로 겹쳐 보인다
	@Override
	protected boolean turnable() {
		return false;
	}

	private static final Sizes SIZES = Sizes.grid( Axis.of( new int[]{ 10, 13 }, new float[]{ 2, 1 } ), Axis.steps( 7, 2, 3 ) );

	private static final int WORK_ROW = 4;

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
		for (int x = 1; x < p.w - 1; x += 3) {
			p.fill( x, 1, x + 1, 1, 'R' ).fill( x, 2, x + 1, 2, '.' );
		}
		p.fill( 1, WORK_ROW - 1, p.w - 2, p.h - 2, '.' );
		for (int y = WORK_ROW - 1; y <= WORK_ROW + 1; y++) {
			p.set( 0, y, '+' ).set( p.w - 1, y, '+' );
		}
		p.set( 2, WORK_ROW, 'S' ).set( p.w - 3, WORK_ROW, 'S' );
		//두 탁자 사이에 담금통이 왼쪽, 화덕 불씨가 오른쪽. 가장 좁을 때는 한 칸씩 붙는다
		if (p.w - 8 < 5) {
			p.set( 4, WORK_ROW, '~' ).set( 5, WORK_ROW, 'e' );
		} else {
			p.set( 4, WORK_ROW, '~' ).set( 5, WORK_ROW, '~' ).set( p.w - 6, WORK_ROW, 'e' ).set( p.w - 5, WORK_ROW, 'e' );
		}
		p.fill( 1, p.h - 1, p.w - 2, p.h - 1, '+' );
	}

	//화덕 불씨 둘레에는 계단을 두지 않는다
	@Override
	protected boolean stairZoneAt( String[] map, int x, int y ) {
		return !near( map, x, y, 'e' );
	}

	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		return y == WORK_ROW ? 0 : 1;
	}
}
