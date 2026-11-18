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

import dev.catailog.vanisheddungeon.levels.Terrain;

//병 선반 줄과 폭 1 통로 줄이 번갈아 놓인다. 선반 줄은 가운데와 양쪽 벽 옆에서만 끊겨 세로 틈이 늘 폭 1이다
public class BottleStoreRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.grid( Axis.range( 9, 13 ), Axis.steps( 6, 2, 3 ) );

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
		for (int y = 1; y < p.h - 1; y++) {
			if (y % 2 == 0) {
				p.fill( 1, y, p.w - 2, y, '.' ).set( 0, y, '+' ).set( p.w - 1, y, '+' );
				continue;
			}
			p.fill( 1, y, p.w - 2, y, 'B' ).set( cx, y, '.' );
			//맨 윗줄 선반은 벽에 붙는다
			if (y > 1) p.set( 1, y, '.' ).set( p.w - 2, y, '.' );
		}
		p.set( cx, 0, '+' );
		p.fill( cx - 1, p.h - 1, cx + 1, p.h - 1, '+' );
	}

	//위 문 앞 목은 양옆이 병 선반이라 선반으로 잇는다
	@Override
	public int neckTerrain() {
		return Terrain.BOOKSHELF;
	}
}
