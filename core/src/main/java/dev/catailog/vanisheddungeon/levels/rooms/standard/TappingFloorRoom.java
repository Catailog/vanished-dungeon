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

//세로가 늘면 옆 줄기가 바깥 벽을 따라 쇳물통까지 길어질 뿐, 갈래와 쇳물통의 관계는 그대로다.
//가로는 줄기 셋과 마른 길 둘(3, 5번 열)이 꽉 찬 9칸이다
public class TappingFloorRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.grid( Axis.fixed( 9 ), Axis.range( 8, 10 ) );

	private static final String[] HEAD = {
			"####D####",
			"###.~.###",
			"#.~~~~~.#",
			"+.~.~.~.+",
			"+~~.~.~~+" };
	private static final String SIDE_STREAMS = "#~s.~.s~#";
	private static final String[] TAIL = {
			"#Rs.~.sR#",
			"#ss.R.ss#",
			"#+++#+++#" };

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
		int y = 0;
		for (String row : HEAD) p.row( y++, row );
		while (y < p.h - TAIL.length) p.row( y++, SIDE_STREAMS );
		for (String row : TAIL) p.row( y++, row );
	}

	//마른 길 둘에는 계단을 두지 않고, 철판 단부터 고른다
	@Override
	protected boolean stairZoneAt( String[] map, int x, int y ) {
		return x != 3 && x != 5;
	}

	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		return map[y].charAt( x ) == 's' ? 0 : 1;
	}
}
