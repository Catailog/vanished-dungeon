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

public class VineCellRoom extends FlexRoom {

	private static final float[] EVEN = { 1, 1, 1 };
	private static final Sizes SIZES = Sizes.grid(
			Axis.of( new int[]{ 9, 11, 13 }, EVEN ),
			Axis.of( new int[]{ 5, 6, 7 }, EVEN ) );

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
		int w = p.w, h = p.h, cellW = (w - 3) / 2, cellH = h - 2;
		int wall = cellW + 1, mid = cellH / 2 + 1, right0 = cellW + 2, right1 = w - 2;
		p.fill( 1, 1, w - 2, h - 2, '.' );
		p.fill( wall, 1, wall, h - 2, '#' ).set( wall, mid, '+' );
		p.set( cellW - 1, cellH, '~' ).set( cellW, cellH, '~' ).set( right0, cellH, 'S' ).set( right1, 1, 'P' );
		for (int[] c : new int[][]{ {1, 1}, {2, 1}, {1, 2}, {right1 - 2, 1}, {right1 - 1, 1}, {right1, 2} }) {
			p.set( c[0], c[1], '^' );
		}
		p.set( right1 - 1, 2, ',' ).set( right1 - 1, cellH, '^' );
		//가장 넓은 크기에는 왼쪽 웅덩이 위에도 덩굴이 자란다
		if (cellW * cellH >= 24) p.set( cellW - 1, cellH - 1, '^' );

		p.set( cellW - 1, 0, '+' ).set( cellW, 0, '+' ).set( right0, 0, '+' );
		p.set( 1, h - 1, '+' ).set( 2, h - 1, '+' ).set( right0 + 1, h - 1, '+' ).set( right1, h - 1, '+' );
		p.set( 0, mid, '+' ).set( 0, mid + 1, '+' ).set( w - 1, mid, '+' ).set( w - 1, mid + 1, '+' );
	}

	//계단은 왼쪽 독방 가운데부터, 그다음 오른쪽 독방 가운데부터
	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		int w = map[0].length(), cellW = (w - 3) / 2;
		float cy = (map.length - 1) / 2f;
		float cx = x <= cellW ? (1 + cellW) / 2f : (cellW + w) / 2f;
		return (x <= cellW ? 0 : 100) + Math.abs( x - cx ) + Math.abs( y - cy );
	}
}
