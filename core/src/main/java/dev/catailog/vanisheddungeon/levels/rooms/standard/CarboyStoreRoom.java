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

//벽감 단위(벽감 3칸과 기둥 1칸)를 통째로 되풀이해서, 대병과 통로 사이가 크기와 상관없이 늘 2칸이다.
//통로에서 터진 폭탄은 대병에 닿지 않고, 벽감 안에서 터지면 그 벽감의 대병 둘만 깨진다
public class CarboyStoreRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.grid( Axis.range( 9, 17 ), Axis.fixed( 7 ) );

	private static final int HALL_TOP = 3;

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
		int niches = (p.w - 1) / 4;
		int spare = ((p.w - 1) - 4 * niches) / 2;
		for (int i = 0; i < niches; i++) {
			int x0 = 1 + spare + 4 * i;
			p.set( x0, 1, 'A' ).set( x0 + 1, 1, 's' ).set( x0 + 2, 1, 'A' );
			p.fill( x0, 2, x0 + 2, 2, 's' );
			p.set( x0 + 1, 0, '+' );
		}
		int hallBottom = p.h - 2;
		p.fill( 1, HALL_TOP, p.w - 2, hallBottom, '.' );
		for (int x = 1; x < p.w - 1; x++) {
			//가운데에서 떨어진 거리의 두 배라 짝수 폭에서도 정수다
			int fromCenter = Math.abs( 2 * x - (p.w - 1) );
			if (fromCenter <= 1) p.set( x, (HALL_TOP + hallBottom) / 2, ',' );
			if (fromCenter <= 4) p.set( x, p.h - 1, '+' );
		}
		for (int y = HALL_TOP; y <= hallBottom; y++) {
			p.set( 0, y, '+' ).set( p.w - 1, y, '+' );
		}
	}

	//계단은 통로에, 가운데 얼룩 칸부터
	@Override
	protected boolean stairZoneAt( String[] map, int x, int y ) {
		return y >= HALL_TOP;
	}

	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		float dx = x - map[0].length() / 2, dy = y - (HALL_TOP + map.length - 2) / 2;
		return dx * dx + dy * dy;
	}
}
