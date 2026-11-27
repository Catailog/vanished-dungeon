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

//이아손 층의 증류실: 연금술 솥을 아타노르, 작업대, 유리 대병, 혼천의가 둘러싼다.
//늘리면 가구가 솥에서 멀어지기만 해서, 크기마다 가구가 솥을 바짝 둘러싼 지도를 따로 둔다
public class DistilleryRoom extends FlexRoom {

	//장애물이 좌우로 붙어 있어 가로와 세로를 맞바꾸면 위아래로 겹쳐 보인다
	@Override
	protected boolean turnable() {
		return false;
	}

	private static final String[][] MAPS = {
		{
			"###D+++D###",
			"#S.......S#",
			"#.RR...RR.#",
			"+....a....+",
			"+.A.....A.+",
			"+....s....+",
			"#.P.....P.#",
			"#.........#",
			"####+++####"
		},
		{
			"####D+++D####",
			"#S.........S#",
			"#..RR...RR..#",
			"+.....a.....+",
			"+..A.....A..+",
			"+.....s.....+",
			"#..P.....P..#",
			"#...........#",
			"#####+++#####"
		}
	};

	private static final Sizes SIZES = Sizes.pairs( new int[][]{ {11, 9, 3}, {13, 9, 1} } );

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
		for (String[] map : MAPS) {
			if (map[0].length() != p.w || map.length != p.h) continue;
			for (int y = 0; y < p.h; y++) {
				for (int x = 0; x < p.w; x++) p.set( x, y, map[y].charAt( x ) );
			}
		}
	}
}
