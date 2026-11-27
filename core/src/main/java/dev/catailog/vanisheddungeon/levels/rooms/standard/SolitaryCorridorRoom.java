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

public class SolitaryCorridorRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.grid(
			Axis.of( new int[]{ 10, 13 }, new float[]{ 1, 1 } ),
			Axis.fixed( 7 ) );

	@Override
	protected Sizes sizes() {
		return SIZES;
	}

	@Override
	protected int openFaces() {
		return faces( LEFT, RIGHT, BOTTOM );
	}

	//독방 안의 다른 칸은 고문대나 독방 문 옆이라, 계단 방은 끝 독방의 고문대를 빼고 그 자리에 계단을 놓는다
	private static int stairCellX( int w ) {
		return w - 3;
	}

	@Override
	protected void build( Plan p ) {
		int w = p.w, h = p.h, depth = h - 5;
		for (int x = 1; x < w - 1; x += 3) {
			p.fill( x, 1, x + 1, depth, '.' );
			if (!p.stairs || x != stairCellX( w )) p.set( x, 1, 'P' );
			p.set( x + 1, depth + 1, '+' );
		}
		p.fill( 1, depth + 2, w - 2, depth + 3, '.' );
		p.fill( 0, depth + 2, 0, depth + 3, '+' ).fill( w - 1, depth + 2, w - 1, depth + 3, '+' );
		for (int x = 3; x < w - 1; x += 3) p.set( x, h - 1, '+' );
	}

	@Override
	protected boolean stairZoneAt( String[] map, int x, int y ) {
		return y == 1 && x == stairCellX( map[0].length() );
	}
}
