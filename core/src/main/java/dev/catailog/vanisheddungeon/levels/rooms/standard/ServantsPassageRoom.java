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

//카펫 방 위 칸막이 뒤로 하인 통로가 숨어 있다. 통로는 왼쪽 끝 세로 칸으로만 방과 이어지고 오른쪽 끝 문 하나로만 나가며,
//칸막이를 셋으로 나눈 자리의 옷장 둘이 통로에 등을 대고 있어 옷장을 태우면 지름길이 열린다
public class ServantsPassageRoom extends FlexRoom {

	private static final float[] EVEN = { 1, 1, 1 };
	private static final Sizes SIZES = Sizes.grid(
			Axis.of( new int[]{ 9, 11, 13 }, EVEN ),
			Axis.of( new int[]{ 7, 8, 9 }, EVEN ) );

	private static final int PASSAGE = 1, PARTITION = 2, CARPET_TOP = 4;

	@Override
	protected Sizes sizes() {
		return SIZES;
	}

	@Override
	protected int openFaces() {
		return faces( LEFT, RIGHT, BOTTOM );
	}

	@Override
	protected void build( Plan p ) {
		int w = p.w, h = p.h, cx = p.cx();
		p.fill( 1, 1, w - 2, h - 2, '.' ).fill( 2, PARTITION, w - 2, PARTITION, '#' );
		int left = 2 + (w - 4) / 3, right = w - left;
		p.set( left - 1, PARTITION, 'D' ).set( left, PARTITION, 'B' ).set( right, PARTITION, 'B' ).set( right + 1, PARTITION, 'D' );
		int marks = (w - 2) / 3;
		for (int i = 0; i < marks; i++) p.set( Math.round( 2 + i * (w - 4) / (float)(marks - 1) ), PASSAGE, ',' );
		p.fill( 3, CARPET_TOP, w - 4, h - 3, 's' );
		p.set( 1, CARPET_TOP, 'S' ).set( w - 2, CARPET_TOP, 'S' ).set( 3, h - 2, 'R' ).set( w - 4, h - 2, 'R' );

		p.set( w - 1, PASSAGE, '+' );
		p.fill( Math.max( 4, cx - 1 ), h - 1, Math.min( w - 5, cx + 1 ), h - 1, '+' );
		for (int y = h - 3; y <= h - 2; y++) {
			if (y > CARPET_TOP) p.set( 0, y, '+' );
		}
	}

	//숨은 통로와 그리로 오르는 왼쪽 세로 칸에는 계단을 두지 않는다
	@Override
	protected boolean stairZoneAt( String[] map, int x, int y ) {
		return y > PASSAGE && !(x == 1 && y <= PARTITION + 1);
	}

	//카펫 윗줄 가운데부터
	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		int cx = map[0].length() / 2;
		if (x == cx && y == CARPET_TOP) return 0;
		if (x == cx && y == CARPET_TOP - 1) return 1;
		return 2 + super.stairOrderAt( map, x, y );
	}
}
