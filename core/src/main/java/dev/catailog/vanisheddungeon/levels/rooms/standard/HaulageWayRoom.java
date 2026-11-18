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

//바닥과 판석 두 줄의 곧은 운반 갱. 가운데의 원석 선반 줄과 아래 이정표 양옆 장애물은 2칸 간격이라 갱도 길이와 상관없다
public class HaulageWayRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.grid( Axis.range( 9, 13 ), Axis.fixed( 6 ) );

	private static final int ROAD = 2, RAIL = 3;

	@Override
	protected Sizes sizes() {
		return SIZES;
	}

	@Override
	protected int openFaces() {
		return faces( LEFT, RIGHT );
	}

	@Override
	protected void build( Plan p ) {
		int w = p.w, cx = p.cx();
		p.fill( 1, ROAD, w - 2, ROAD, '.' ).fill( 1, RAIL, w - 2, RAIL, 's' );
		p.fill( 2, ROAD - 1, w - 3, ROAD - 1, 'B' );
		p.set( cx - 2, RAIL + 1, NOOK ).set( cx, RAIL + 1, '>' ).set( cx + 2, RAIL + 1, NOOK );
		p.fill( 0, ROAD, 0, RAIL, '+' ).fill( w - 1, ROAD, w - 1, RAIL, '+' );
	}

	//계단은 아래 장애물 바로 위 판석부터, 그다음 갱도 가운데에 가까운 칸
	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		int dx = Math.abs( x - map[0].length() / 2 );
		return y == RAIL && dx == 2 ? 0 : 1 + dx;
	}
}
