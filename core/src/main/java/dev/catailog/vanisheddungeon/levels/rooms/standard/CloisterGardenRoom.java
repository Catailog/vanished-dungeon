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

//특수 바닥 회랑이 안뜰을 두르고, 안뜰 한가운데 분수대의 상하좌우에 물, 네 사분면에 재스민이 있다.
//분수대가 가운데 열과 줄에 서야 해서 가로는 홀수만 쓴다
public class CloisterGardenRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.grid( Axis.steps( 9, 2, 3 ), Axis.fixed( 9 ) );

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
		int w = p.w, h = p.h, cx = p.cx(), cy = p.cy();
		p.fill( 1, 1, w - 2, h - 2, 's' ).fill( 2, 2, w - 3, h - 3, '#' ).fill( 3, 3, w - 4, h - 4, '^' );
		p.set( 1, 1, 'S' ).set( w - 2, 1, 'S' ).set( 1, h - 2, 'S' ).set( w - 2, h - 2, 'S' );
		p.fill( cx, 2, cx, h - 3, '.' ).fill( 2, cy, w - 3, cy, '.' );
		p.fill( cx - 1, 2, cx + 1, 2, '.' ).fill( cx - 1, h - 3, cx + 1, h - 3, '.' );
		p.set( cx, cy, 'R' ).set( cx - 1, cy, '~' ).set( cx + 1, cy, '~' ).set( cx, cy - 1, '~' ).set( cx, cy + 1, '~' );
		p.fill( cx - 1, 0, cx + 1, 0, '+' ).fill( cx - 1, h - 1, cx + 1, h - 1, '+' );
		p.fill( 0, cy - 1, 0, cy + 1, '+' ).fill( w - 1, cy - 1, w - 1, cy + 1, '+' );
	}

	//계단은 분수대에 가까운 안뜰 바닥부터
	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		return distanceTo( map, x, y, "R" );
	}
}
