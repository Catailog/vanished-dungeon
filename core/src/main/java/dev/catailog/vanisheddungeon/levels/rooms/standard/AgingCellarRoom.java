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

import java.util.ArrayDeque;

//왼쪽 위에서 오른쪽 아래로 내려가는 사선 띠에 술통 더미가 줄마다 왼쪽, 오른쪽, 없음을 돌아가며 붙는다.
//크기가 바뀌어도 띠가 길어지기만 해서, 어디서 붙은 불이든 아래로 번지는 길이 길어진다
public class AgingCellarRoom extends FlexRoom {

	//장애물이 좌우로 붙어 있어 가로와 세로를 맞바꾸면 위아래로 겹쳐 보인다
	@Override
	protected boolean turnable() {
		return false;
	}

	private static final Sizes SIZES = Sizes.grid( Axis.range( 9, 11 ), Axis.range( 10, 13 ) );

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
		int last = p.h - 2;
		int[] from = new int[p.h], to = new int[p.h];
		for (int y = 1; y <= last; y++) {
			from[y] = Math.max( 1, Math.min( y - 1, p.w - 5 ) );
			to[y] = Math.min( p.w - 2, 2 * y + 2 );
			p.fill( from[y], y, to[y], y, '.' );
		}
		//나가는 맨 아랫줄에는 두지 않고, 그 위 줄은 띠 가운데에 둔다
		for (int y = 1; y < last; y++) {
			int side = (y - 1) % 3;
			if (side == 2) continue;
			int x = y == last - 1 ? from[y] + 1 : side == 0 ? from[y] : to[y] - 1;
			if (p.at( x, y - 1 ) == 'R' || p.at( x + 1, y - 1 ) == 'R' || p.at( x, y + 1 ) == 'R' || p.at( x + 1, y + 1 ) == 'R') continue;
			p.set( x, y, 'R' ).set( x + 1, y, 'R' );
			if (!connected( p )) p.set( x, y, '.' ).set( x + 1, y, '.' );
		}
		for (int x = from[1]; x <= to[1]; x++) door( p, x, 0, x, 1 );
		for (int y = 1; y <= last; y++) {
			if (from[y] == 1) door( p, 0, y, 1, y );
		}
		for (int y = last - 1; y <= last; y++) {
			if (to[y] == p.w - 2) door( p, p.w - 1, y, p.w - 2, y );
		}
		for (int x = from[last]; x <= to[last]; x++) door( p, x, p.h - 1, x, last );
	}

	private static void door( Plan p, int x, int y, int insideX, int insideY ) {
		if (p.at( insideX, insideY ) == '.') p.set( x, y, '+' );
	}

	//바닥 칸이 상하좌우로 한 덩이인지
	private static boolean connected( Plan p ) {
		boolean[][] seen = new boolean[p.h][p.w];
		ArrayDeque<int[]> queue = new ArrayDeque<>();
		int total = 0;
		for (int y = 1; y < p.h - 1; y++) {
			for (int x = 1; x < p.w - 1; x++) {
				if (p.at( x, y ) != '.') continue;
				if (total++ == 0) {
					seen[y][x] = true;
					queue.add( new int[]{ x, y } );
				}
			}
		}
		int reached = 0;
		while (!queue.isEmpty()) {
			int[] c = queue.poll();
			reached++;
			for (int[] d : new int[][]{ {1, 0}, {-1, 0}, {0, 1}, {0, -1} }) {
				int x = c[0] + d[0], y = c[1] + d[1];
				if (seen[y][x] || p.at( x, y ) != '.') continue;
				seen[y][x] = true;
				queue.add( new int[]{ x, y } );
			}
		}
		return reached == total;
	}
}
