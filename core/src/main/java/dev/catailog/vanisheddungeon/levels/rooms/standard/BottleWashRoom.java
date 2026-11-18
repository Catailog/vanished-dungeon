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

//가운데 열의 도랑이 위 문 안쪽부터 목의 마지막 줄 위까지 끊기지 않아, 어느 크기든 불붙은 몸이 도랑에 들어갈 수 있다
public class BottleWashRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.grid( Axis.steps( 9, 2, 3 ), Axis.range( 7, 9 ) );

	private static final int NECK_TOP = 5;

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
		p.fill( 1, 1, p.w - 2, 1, 'B' ).fill( 1, 2, p.w - 2, 2, '^' );
		for (int x = 1; x < p.w - 1; x++) {
			int fromWall = Math.min( x, p.w - 1 - x );
			p.set( x, 3, fromWall % 2 == 1 ? '^' : '.' );
		}
		p.fill( 1, 4, p.w - 2, 4, '.' );
		p.fill( 3, NECK_TOP, p.w - 4, p.h - 2, '.' );
		p.fill( cx, 1, cx, p.h - 3, '~' );
		p.set( cx, 0, '+' );
		for (int y = 3; y <= 4; y++) {
			p.set( 0, y, '+' ).set( p.w - 1, y, '+' );
		}
		p.fill( cx - 1, p.h - 1, cx + 1, p.h - 1, '+' );
	}

	@Override
	protected boolean stairZoneAt( String[] map, int x, int y ) {
		return x != map[0].length() / 2;
	}

	//계단은 선반 아래 바닥 줄과 목에
	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		return y >= 4 ? 0 : 1;
	}

	//위 문 앞 목은 양옆이 병 선반이라 선반으로 잇는다
	@Override
	public int neckTerrain() {
		return Terrain.BOOKSHELF;
	}
}
