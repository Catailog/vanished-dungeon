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

//철제 구조물 난간이 낭떠러지를 빈틈없이 두르고, 난간 아랫변 가운데 권양기에서 금속판과 아래 문까지 한 줄로 이어진다
public class ScaffoldYardRoom extends FlexRoom {

	//장애물이 좌우로 붙어 있어 가로와 세로를 맞바꾸면 위아래로 겹쳐 보인다
	@Override
	protected boolean turnable() {
		return false;
	}

	private static final Sizes SIZES = Sizes.grid( Axis.range( 11, 13 ), Axis.range( 9, 11 ) );

	private static final int RAIL_TOP = 3;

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
		int w = p.w, h = p.h, cx = p.cx(), railBottom = h - 3;
		p.fill( 3, 1, w - 4, 1, '.' );
		p.fill( 1, 2, w - 2, h - 2, '.' );
		p.fill( 2, RAIL_TOP, w - 3, railBottom, 'R' );
		p.fill( 3, RAIL_TOP + 1, w - 4, railBottom - 1, ':' );
		p.set( cx, railBottom, 'A' );
		p.fill( cx - 1, h - 2, cx + 1, h - 2, 's' );
		p.fill( cx - 1, 0, cx + 1, 0, '+' ).fill( cx - 1, h - 1, cx + 1, h - 1, '+' );
		for (int y : middle( RAIL_TOP, railBottom - 1, 3 )) p.set( 0, y, '+' ).set( w - 1, y, '+' );
	}

	//계단은 윗줄 깎인 귀퉁이 바로 안쪽부터
	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		return y == 1 ? 0 : 1;
	}
}
