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

import dev.catailog.vanisheddungeon.levels.Terrain;

//1칸 갱도들이 3칸 폭 연결목으로 지그재그로 이어지고, 갱도 사이 얇은 벽마다 연결목 반대쪽 끝 가까이에 폭약 상자가 박혀 있다.
//상자를 터뜨리면 돌아가는 길 대신 막다른 끝 가까이에 지름길이 난다
public class BlastingTunnelRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.grid( Axis.range( 11, 13 ), Axis.steps( 7, 2, 2 ) );

	@Override
	protected Sizes sizes() {
		return SIZES;
	}

	@Override
	protected int openFaces() {
		return faces( LEFT, TOP, BOTTOM );
	}

	@Override
	protected boolean stairSize( int w, int h ) {
		return h != 5;
	}

	@Override
	protected void build( Plan p ) {
		int w = p.w, h = p.h, tunnels = (h - 1) / 2;
		for (int k = 0; k < tunnels; k++) {
			int y = 1 + 2 * k;
			p.fill( 1, y, w - 2, y, '.' );
			if (k == tunnels - 1) continue;
			if (k % 2 == 0) p.fill( w - 4, y + 1, w - 2, y + 1, '.' ).set( 3, y + 1, 'S' );
			else p.fill( 1, y + 1, 3, y + 1, '.' ).set( w - 4, y + 1, 'S' );
		}
		//마지막 연결목이 왼쪽이면 마지막 갱도 오른쪽 끝이 숨은 문 자리처럼 보이는 막다른 홈이 되어 쥐 석상으로 메운다
		if (tunnels % 2 == 1) p.set( w - 2, h - 2, 'P' );
		for (int x = 3; x < w - 1; x += 4) p.set( x, 0, 'D' );
		p.set( 1, 0, '+' ).set( 0, 1, '+' ).set( 0, h - 2, '+' ).set( 1, h - 1, '+' );
	}

	//목에는 쥐 석상만 둔다. 폭약 상자는 터뜨리면 지름길이 나는 자리에만 둔다
	@Override
	public boolean neckObstacle( int terrain ) {
		return terrain == Terrain.STATUE_SP;
	}

	//계단은 연결목 줄부터
	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		return y % 2 == 0 ? 0 : 1;
	}
}
