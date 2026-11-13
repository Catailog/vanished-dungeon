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

public class ConservatoryRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.grid(
			Axis.of( new int[]{ 9, 11 }, new float[]{ 1, 1 } ),
			Axis.of( new int[]{ 7, 9 }, new float[]{ 1, 1 } ) );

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
		int halfW = (w - 6) / 2, halfH = (h - 6) / 2;
		p.fill( 1, 1, w - 2, h - 2, '^' );
		p.fill( cx - halfW - 1, cy - halfH, cx + halfW + 1, cy + halfH, '"' );
		p.fill( cx - halfW, cy - halfH - 1, cx + halfW, cy + halfH + 1, '"' );
		p.fill( cx - halfW, cy - halfH, cx + halfW, cy + halfH, '~' );
		for (int y = 1; y < h - 1; y++) {
			if (Math.abs( y - cy ) <= halfH) continue;
			p.set( cx - 1, y, '"' ).set( cx, y, '.' ).set( cx + 1, y, '"' );
		}
		p.fill( 1, cy - 1, cx - halfW - 1, cy - 1, '"' ).fill( 1, cy + 1, cx - halfW - 1, cy + 1, '"' );
		p.fill( cx + halfW + 1, cy - 1, w - 2, cy - 1, '"' ).fill( cx + halfW + 1, cy + 1, w - 2, cy + 1, '"' );
		p.set( 1, cy, 'S' ).set( w - 2, cy, 'S' ).set( cx - 1, 1, 'S' ).set( cx + 1, 1, 'S' );

		p.set( cx, 0, '+' ).fill( cx - 1, h - 1, cx + 1, h - 1, '+' );
		p.set( 0, cy - 1, '+' ).set( 0, cy + 1, '+' ).set( w - 1, cy - 1, '+' ).set( w - 1, cy + 1, '+' );
	}

	//계단은 연못 바로 아래 가운데 길, 그다음 바로 위, 그다음 가운데 길을 따라 연못에서 멀어지며
	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		int w = map[0].length(), h = map.length, cy = h / 2, halfH = (h - 6) / 2;
		int below = cy + halfH + 1, above = cy - halfH - 1;
		if (x != w / 2) return 3 * h + super.stairOrderAt( map, x, y );
		if (y >= below) return 2 * (y - below);
		return 2 * (above - y) + 1;
	}
}
