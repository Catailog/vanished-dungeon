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

//꺼진 바닥의 가로세로가 늘 홀수라 샹들리에가 두 칸 간격으로 걸리고, 그 열마다 위아래로 안락의자가 마주 본다.
//카펫 고리와 그 안 맨바닥 고리가 한 바퀴 두른다
public class CollapsedBanquetRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.grid(
			Axis.of( new int[]{ 9, 11, 13 }, new float[]{ 1, 1, 1 } ),
			Axis.fixed( 9 ) );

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
		int w = p.w, h = p.h, cx = p.cx(), cy = p.cy();
		int pitW = w - 6, pitH = h - 6;
		p.fill( 1, 1, w - 2, h - 2, 's' ).fill( 2, 2, w - 3, h - 3, '.' );
		p.set( 1, 1, 'S' ).set( w - 2, 1, 'S' ).set( 1, h - 2, 'S' ).set( w - 2, h - 2, 'S' );
		p.fill( 3, 3, w - 4, h - 4, ':' );
		for (int i = 1; i < pitW - 1; i += 2) {
			for (int j = 1; j < pitH - 1; j += 2) p.set( 3 + i, 3 + j, 'A' );
			p.set( 3 + i, 2, 'R' ).set( 3 + i, h - 3, 'R' );
		}
		p.set( cx - 3, 0, 'D' ).set( cx + 3, 0, 'D' );
		p.fill( cx - 1, 0, cx + 1, 0, '+' ).fill( cx - 1, h - 1, cx + 1, h - 1, '+' );
		int down = Math.min( 3, pitH );
		p.fill( 0, cy - down / 2, 0, cy + down / 2, '+' ).fill( w - 1, cy - down / 2, w - 1, cy + down / 2, '+' );
	}
}
