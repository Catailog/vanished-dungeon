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

public class OvergrownStoreRoom extends FlexRoom {

	//장애물이 좌우로 붙어 있어 가로와 세로를 맞바꾸면 위아래로 겹쳐 보인다
	@Override
	protected boolean turnable() {
		return false;
	}

	private static final Sizes SIZES = Sizes.grid(
			Axis.of( new int[]{ 9, 11 }, new float[]{ 1, 1 } ),
			Axis.of( new int[]{ 8, 9 }, new float[]{ 1, 1 } ) );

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
		int w = p.w, h = p.h, cx = p.cx();
		int band = (w - 5) / 2, nicheEnd = (w - 1) / 2, hallBottom = h - 2;
		p.fill( 1, 1, nicheEnd, 2, 's' ).fill( 1, HALL_TOP, w - 2, hallBottom, '.' );
		for (int x = 1; x < nicheEnd; x += 2) p.set( x, 1, 'A' );
		p.set( nicheEnd, 1, 'R' );

		p.fill( 3, HALL_TOP, w - 4, HALL_TOP, '^' );
		p.fill( 2, HALL_TOP + 1, 1 + band, hallBottom - 1, '^' ).fill( w - 2 - band, HALL_TOP + 1, w - 3, hallBottom - 1, '^' );
		for (int y = HALL_TOP + 1, i = 0; y < hallBottom; y += 2, i++) p.set( cx, y, i % 2 == 0 ? 'P' : 'A' );
		p.set( 1, HALL_TOP + 1, 'R' ).set( w - 2, HALL_TOP + 1, 'R' );
		for (int x : new int[]{ 1, 2, w - 3, w - 2 }) p.set( x, hallBottom, '^' );

		p.set( 2, 0, '+' ).set( 0, 2, '+' ).set( 0, HALL_TOP + 2, '+' );
		p.set( w - 1, HALL_TOP, '+' ).set( w - 1, HALL_TOP + 2, '+' );
		p.fill( cx - 1, h - 1, cx + 1, h - 1, '+' );
	}
}
