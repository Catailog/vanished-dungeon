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

//팔각 굴 한가운데 폭약 상자까지 위 목에서 버섯 줄기가 끊기지 않고 이어져, 목에 붙은 불이 상자에 닿는다
public class MushroomGrottoRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.grid( Axis.range( 9, 13 ), Axis.range( 7, 9 ) );

	private static final int FIRST_FULL = 3;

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
		int w = p.w, h = p.h, inner = w - 2, cx = (w - 1) / 2;
		int lastFull = h - 4, crateRow = (FIRST_FULL + lastFull + 1) / 2;
		for (int y = 1; y < h - 1; y++) {
			int width = y == 1 ? 3 : y == h - 2 ? 5 : y == 2 || y == h - 3 ? inner - 2 : inner;
			int lo = 1 + (inner - width) / 2, hi = lo + width - 1;
			//벽에 닿는 가장자리의 버섯. 위로 좁아지는 곳은 두 칸씩, 위 목은 모두
			int edge = y == 1 ? width : y == 2 || y == FIRST_FULL ? 2 : 1;
			p.fill( lo, y, hi, y, '.' );
			p.fill( lo, y, lo + edge - 1, y, '^' ).fill( hi - edge + 1, y, hi, y, '^' );
		}
		p.fill( cx, 1, cx, crateRow + 1, '^' );
		p.set( cx - 1, crateRow, '^' ).set( cx + 1, crateRow, '^' ).set( cx, crateRow, 'S' );
		p.set( cx - 2, crateRow, 'P' ).set( cx + 2, crateRow, 'P' );
		p.set( cx - 3, crateRow, ',' ).set( cx + 3, crateRow, ',' ).set( cx, h - 2, ',' );
		p.fill( cx - 1, 0, cx + 1, 0, '+' ).fill( cx - 1, h - 1, cx + 1, h - 1, '+' );
		for (int y : middle( FIRST_FULL, lastFull, 3 )) p.set( 0, y, '+' ).set( w - 1, y, '+' );
	}

	//계단은 특수 석상에서 두 칸 떨어진 바닥부터. 상자나 석상에 대각선으로 붙은 칸은 마지막에 고른다
	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		int d = distanceTo( map, x, y, "P" );
		return near( map, x, y, 'S' ) || d <= 1 ? 100 + d : d;
	}

	//옆 문 앞 버섯 칸은 문이 안 나도 버섯 자리로 남긴다
	@Override
	public boolean closesNecks() {
		return false;
	}
}
