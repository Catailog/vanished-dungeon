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

public class WeaponStoreRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.grid(
			Axis.of( new int[]{ 9, 11, 13 }, new float[]{ 1, 1, 1 } ),
			Axis.fixed( 9 ) );

	@Override
	protected Sizes sizes() {
		return SIZES;
	}

	@Override
	protected int openFaces() {
		return faces( TOP, BOTTOM );
	}

	@Override
	protected void build( Plan p ) {
		int w = p.w, h = p.h, cx = p.cx();
		int rack = (w - 5) / 2, groups = (h - 1) / 4;
		for (int g = 0; g < groups; g++) {
			int base = 4 * g;
			for (int y : new int[]{ base + 1, base + 3 }) {
				p.fill( 1, y, rack, y, 'R' ).fill( w - 1 - rack, y, w - 2, y, 'R' ).set( cx, y, '.' );
			}
			p.fill( 1, base + 2, w - 2, base + 2, '.' );
			if (g < groups - 1) p.set( cx, base + 4, '.' );
		}
		p.set( cx, 2, '^' );
		p.set( cx, 0, '+' ).set( cx, h - 1, '+' );
	}
}
