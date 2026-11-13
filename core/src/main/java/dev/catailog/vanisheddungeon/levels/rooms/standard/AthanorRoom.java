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

import com.watabou.utils.Random;

//왼쪽 위에서 오른쪽 아래로 내려가는 띠에 아타노르가 계단처럼 엇갈린다. 이웃한 아타노르는 2-3칸 떨어져
//사이로 지나갈 수 있고, 사이에서 터진 폭탄 하나가 둘을 다 부순다. 좌우는 던전 시드로 뒤집는다
public class AthanorRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.grid( Axis.range( 11, 13 ), Axis.range( 9, 10 ) );

	private static final int MAX_GAP = 3;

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
		int w = p.w, h = p.h;
		//위 3줄은 왼쪽 벽에, 아래 4줄은 오른쪽 벽에 붙고 그 사이 경계가 고르게 옮겨 간다
		for (int y = 1; y < h - 1; y++) {
			int left = y <= 3 ? 1 : 1 + (y - 3) * (w - 8) / (h - 5);
			int right = y >= h - 5 ? w - 2 : 5 + ((y - 1) * (w - 7) + h - 7) / (h - 6);
			p.fill( left, y, right, y, '.' );
		}
		//(3, 1)에서 (가로-4, 세로-4)까지 고른 간격으로, 간격이 MAX_GAP을 넘지 않는 가장 적은 수
		int span = Math.max( w - 7, h - 5 );
		int n = Math.max( 3, (span + MAX_GAP - 1) / MAX_GAP + 1 );
		for (int i = 0; i < n; i++) {
			int x = (int)Math.round( 3 + (w - 7) * i / (double)(n - 1) );
			int y = (int)Math.round( 1 + (h - 5) * i / (double)(n - 1) );
			p.set( x, y, 'S' ).set( x, y + 1, 'e' );
		}
		p.fill( 1, 0, 2, 0, '+' );
		p.fill( 0, 1, 0, 3, '+' );
		p.fill( w - 1, h - 4, w - 1, h - 2, '+' );
		p.fill( w - 4, h - 1, w - 2, h - 1, '+' );
		if (Random.Int( 2 ) == 0) p.flipLeftRight();
	}

	//계단은 띠 가운데(아타노르 줄에서 위 문 쪽으로 한 칸)부터, 아타노르와 대각선으로도 닿지 않는 칸을 먼저
	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		int w = map[0].length();
		boolean flipped = map[0].charAt( 1 ) != '+';
		float centerX = (w - 1) / 2f - 1;
		float dx = x - (flipped ? w - 1 - centerX : centerX), dy = y - (map.length - 1) / 2f;
		float order = dx * dx + dy * dy;
		for (int ny = y - 1; ny <= y + 1; ny++) {
			for (int nx = x - 1; nx <= x + 1; nx++) {
				if (charAt( map, nx, ny ) == 'S') return order + 1000;
			}
		}
		return order;
	}
}
