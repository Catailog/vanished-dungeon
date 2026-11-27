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

//위는 원석 선반 줄, 아래는 장애물 줄인 곧은 운반 갱. 그 사이가 바닥 세 줄과 판석 한 줄이다.
//아래 장애물 줄은 좌우가 같다: 가로가 홀수면 이정표 양옆 2칸에 장애물, 짝수면 이정표 없이 가운데 두 칸 양옆에 장애물
public class HaulageWayRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.grid( Axis.range( 9, 13 ), Axis.fixed( 8 ) );

	private static final int ROAD = 2, RAIL = 5;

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
		int w = p.w;
		p.fill( 1, ROAD, w - 2, RAIL - 1, '.' ).fill( 1, RAIL, w - 2, RAIL, 's' );
		p.fill( 2, ROAD - 1, w - 3, ROAD - 1, 'B' );
		int left = w / 2 - 2;
		p.set( left, RAIL + 1, NOOK ).set( w - 1 - left, RAIL + 1, NOOK );
		if (w % 2 == 1) p.set( w / 2, RAIL + 1, '>' );
		p.fill( 0, ROAD, 0, RAIL, '+' ).fill( w - 1, ROAD, w - 1, RAIL, '+' );
	}

	//계단은 아래 장애물 바로 위 판석부터, 그다음 갱도 가운데에 가까운 칸
	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		if (y == RAIL && map[y + 1].charAt( x ) == NOOK) return 0;
		return 1 + Math.abs( 2 * x - (map[0].length() - 1) );
	}
}
