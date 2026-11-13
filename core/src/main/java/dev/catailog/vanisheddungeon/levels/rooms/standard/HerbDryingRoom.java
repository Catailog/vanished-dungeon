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

//이아손 층의 약초 건조실: 약초 화단 넷 사이에 연금술 솥, 양옆에 연금술사의 선반. 위 벽에 말린 약초 다발.
//길 폭은 크기와 상관없이 3칸이고 남는 칸은 화단이 나눠 갖는다. 짝수라 한 칸이 남으면 오른쪽, 아래 화단이 갖고, 좌우는 던전 시드로 뒤집는다
public class HerbDryingRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.grid( Axis.range( 9, 12 ), Axis.range( 9, 10 ) );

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
		int pathLeft = (w - 3) / 2, pathTop = (h - 3) / 2;
		int potX = pathLeft + 1, potY = pathTop + 1;
		for (int y = 1; y < h - 1; y++) {
			for (int x = 1; x < w - 1; x++) {
				boolean path = x >= pathLeft && x <= pathLeft + 2 || y >= pathTop && y <= pathTop + 2;
				p.set( x, y, path ? '.' : '^' );
			}
		}
		//선반을 세로 길에서 한 칸 띄워 솥 둘레 통로를 막지 않는다
		p.fill( 1, potY, pathLeft - 2, potY, 'B' );
		p.fill( pathLeft + 4, potY, w - 2, potY, 'B' );
		p.set( potX, potY, 'a' );
		for (int x = 2; x < pathLeft; x += 2) p.set( x, 0, 'D' );
		for (int x = w - 3; x > pathLeft + 2; x -= 2) p.set( x, 0, 'D' );
		p.set( pathLeft, 0, 'D' ).set( potX, 0, '+' ).set( pathLeft + 2, 0, 'D' );
		for (int y : new int[]{ pathTop, pathTop + 2 }) {
			p.set( 0, y, '+' ).set( w - 1, y, '+' );
		}
		p.fill( pathLeft, h - 1, pathLeft + 2, h - 1, '+' );
		if (Random.Int( 2 ) == 0) p.flipLeftRight();
	}
}
