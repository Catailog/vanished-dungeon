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

public class ChandelierPassageRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.grid(
			Axis.of( new int[]{ 11, 13, 15, 17 }, new float[]{ 1, 1, 1, 1 } ),
			Axis.fixed( 7 ) );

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
		int w = p.w, h = p.h, chasmH = h - 4;
		int chasmW = w < 15 ? 3 : 5, carpet = w - 4 - 2 * chasmW;
		int carpet0 = chasmW + 2, carpet1 = carpet0 + carpet - 1;
		p.fill( 1, 1, w - 2, h - 2, '.' );
		p.fill( 1, 1, chasmW, chasmH, ':' ).fill( w - 1 - chasmW, 1, w - 2, chasmH, ':' );
		p.fill( carpet0, 1, carpet1, h - 2, 's' );
		for (int i = 1; i < chasmW - 1; i += 2) {
			for (int j = 1; j < chasmH - 1; j += 2) p.set( 1 + i, 1 + j, 'A' ).set( w - 2 - i, 1 + j, 'A' );
		}
		p.set( 1, h - 2, 'S' ).set( w - 2, h - 2, 'S' );
		p.set( chasmW, 0, 'D' ).set( w - 1 - chasmW, 0, 'D' );
		p.fill( carpet0, 0, carpet1, 0, '+' ).fill( carpet0, h - 1, carpet1, h - 1, '+' );
		p.set( 0, chasmH + 1, '+' ).set( w - 1, chasmH + 1, '+' );
	}

	//계단은 카펫 길 한가운데 열에만, 방 높이 가운데부터
	@Override
	protected boolean stairZoneAt( String[] map, int x, int y ) {
		return x == map[0].length() / 2;
	}

	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		return Math.abs( y - map.length / 2 );
	}
}
