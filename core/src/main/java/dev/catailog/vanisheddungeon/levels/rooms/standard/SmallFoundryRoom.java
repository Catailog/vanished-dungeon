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

import java.util.ArrayList;

//가운데 보일러를 식은 용암 바위 미로가 감싼다. 미로는 가운데 칸을 뺀 칸들을 방마다 시드로 새로 파서,
//왼쪽 입구에서 오른쪽 출구까지 길은 하나뿐이고 나머지는 막다른 길이다. 미로 벽 바위는 일부러 위아래로 쌓는다
public class SmallFoundryRoom extends FlexRoom {

	//장애물이 좌우로 붙어 있어 가로와 세로를 맞바꾸면 위아래로 겹쳐 보인다
	@Override
	protected boolean turnable() {
		return false;
	}

	private static final Sizes SIZES = Sizes.pairs( new int[][]{ {11, 9, 3}, {15, 9, 1} } );

	private static final int[][] SIDES = { {1, 0}, {-1, 0}, {0, 1}, {0, -1} };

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
		int cols = (p.w - 5) / 2, rows = (p.h - 3) / 2;
		p.fill( 2, 1, p.w - 3, p.h - 2, 'A' );
		p.fill( 1, 1, 1, p.h - 2, '.' ).fill( p.w - 2, 1, p.w - 2, p.h - 2, '.' );

		int boiler = cols / 2 + rows / 2 * cols;
		ArrayList<Integer> cells = new ArrayList<>();
		for (int i = 0; i < cols * rows; i++) {
			if (i != boiler) cells.add( i );
		}
		boolean[] dug = new boolean[cols * rows];
		ArrayList<Integer> path = new ArrayList<>();
		int start = cells.get( Random.Int( cells.size() ) );
		dug[start] = true;
		path.add( start );
		dig( p, start % cols, start / cols );
		while (!path.isEmpty()) {
			int c = path.get( path.size() - 1 );
			int cx = c % cols, cy = c / cols;
			ArrayList<Integer> next = new ArrayList<>();
			for (int[] d : SIDES) {
				int nx = cx + d[0], ny = cy + d[1];
				int n = nx + ny * cols;
				if (nx >= 0 && ny >= 0 && nx < cols && ny < rows && n != boiler && !dug[n]) next.add( n );
			}
			if (next.isEmpty()) {
				path.remove( path.size() - 1 );
				continue;
			}
			int n = next.get( Random.Int( next.size() ) );
			dug[n] = true;
			path.add( n );
			dig( p, n % cols, n / cols );
			p.set( 3 + cx + n % cols, 2 + cy + n / cols, '~' );
		}
		p.set( 3 + 2 * (boiler % cols), 2 + 2 * (boiler / cols), 'P' );

		int mid = 2 + 2 * (rows / 2);
		p.set( 2, mid, '~' ).set( p.w - 3, mid, '~' );
		p.set( 1, 0, '+' ).set( p.w - 2, 0, '+' ).set( 1, p.h - 1, '+' ).set( p.w - 2, p.h - 1, '+' );
		for (int y = mid - 1; y <= mid + 1; y++) {
			p.set( 0, y, '+' ).set( p.w - 1, y, '+' );
		}
	}

	private static void dig( Plan p, int i, int j ) {
		p.set( 3 + 2 * i, 2 + 2 * j, '~' );
	}
}
