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

import dev.catailog.vanisheddungeon.levels.Level;

//팔각 묘역 가운데 열의 특수 바닥 길 머리에 불타는 제단이 있고, 길 양옆 묘 줄마다 룬 비석이 2칸 간격으로 선다.
//맨 아래 묘 줄의 길 바로 옆은 드워프 석상이 지킨다
public class RuneGraveyardRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.grid( Axis.steps( 9, 2, 3 ), Axis.range( 8, 10 ) );

	@Override
	protected Sizes sizes() {
		return SIZES;
	}

	@Override
	protected int openFaces() {
		return faces( LEFT, RIGHT, BOTTOM );
	}

	//위아래 두 줄씩 깎인 팔각형
	private static int cut( int h, int y ) {
		return y == 1 || y == h - 2 ? 2 : y == 2 || y == h - 3 ? 1 : 0;
	}

	@Override
	protected void build( Plan p ) {
		int w = p.w, h = p.h, cx = p.cx();
		for (int y = 1; y < h - 1; y++) p.fill( 1 + cut( h, y ), y, w - 2 - cut( h, y ), y, '.' );
		p.set( cx, 1, 'A' ).fill( cx, 2, cx, h - 3, 's' );
		for (int y = h - 3, row = 0; y > 1; y -= 2, row++) {
			int lo = 1 + cut( h, y ), hi = w - 2 - cut( h, y );
			//맨 위 묘 줄이 제단 바로 아래면 제단 대각선 칸을 비운다
			for (int off = y == 2 ? 2 : 1; off < w; off += 2) {
				for (int x : new int[]{ cx - off, cx + off }) {
					if (x < lo || x > hi || x == 1 || x == w - 2) continue;
					p.set( x, y, row == 0 && off == 1 ? 'S' : 'P' );
				}
			}
		}
		//묘 줄 사이 줄의 양 끝은 위에서부터 한 줄 걸러 부스러기가 난다
		for (int y = 3 + (h - 3) % 2; y < h - 3; y += 4) {
			p.set( 1 + cut( h, y ), y, ',' ).set( w - 2 - cut( h, y ), y, ',' );
		}
		for (int y : middle( 3, h - 4, 3 )) p.set( 0, y, '+' ).set( w - 1, y, '+' );
		p.fill( cx - 1, h - 1, cx + 1, h - 1, '+' );
	}

	@Override
	public void paint( Level level ) {
		super.paint( level );
		String[] base = layout();
		layCarpet( level, base[0].length() / 2, 2, 1, base.length - 4 );
	}

	//계단은 가운데 길부터
	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		return Math.abs( x - map[0].length() / 2 );
	}
}
