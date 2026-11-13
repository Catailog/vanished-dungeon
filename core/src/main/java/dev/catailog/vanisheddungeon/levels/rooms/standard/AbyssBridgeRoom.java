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

//가운데 열의 다리는 늘 폭 1이고 낭떠러지 줄 수만큼 길어진다. 가로가 홀수라 다리 머리 양옆 오벨리스크가 대칭이다
public class AbyssBridgeRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.grid( Axis.steps( 9, 2, 3 ), Axis.range( 7, 9 ) );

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
		int cx = p.cx(), low = p.h - 2;
		p.fill( 1, 1, p.w - 2, 2, '.' );
		p.set( 1, 1, 'S' ).set( p.w - 2, 1, 'S' ).set( cx - 1, 1, 'R' ).set( cx + 1, 1, 'R' );
		p.set( 1, 2, ',' ).set( p.w - 2, 2, ',' );
		p.fill( 1, 3, p.w - 2, low - 1, ':' );
		p.fill( 1, low, p.w - 2, low, '.' );
		p.set( 1, low, 'A' ).set( p.w - 2, low, 'A' ).set( cx - 1, low, ',' ).set( cx + 1, low, ',' );
		p.fill( cx, 1, cx, low, 's' );
		p.set( cx - 2, 0, '+' ).set( cx, 0, '+' ).set( cx + 2, 0, '+' );
		p.set( 0, 2, '+' ).set( p.w - 1, 2, '+' );
		p.fill( cx - 1, p.h - 1, cx + 1, p.h - 1, '+' );
	}

	@Override
	protected boolean stairZoneAt( String[] map, int x, int y ) {
		return x != map[0].length() / 2;
	}

	//계단은 위 단에
	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		return y <= 2 ? 0 : 1;
	}
}
