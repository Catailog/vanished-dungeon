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

//구덩이의 가로세로가 늘 홀수라 매다는 장애물이 두 칸 간격 격자로 들어가고, 특수 바닥 단이 한 바퀴 두른다
public class ExecutionPitRoom extends FlexRoom {

	private static final float[] EVEN = { 1, 1, 1 };
	private static final Sizes SIZES = Sizes.grid(
			Axis.of( new int[]{ 9, 11, 13 }, EVEN ),
			Axis.of( new int[]{ 7, 9, 11 }, EVEN ) );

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
		int pitW = w - 6, pitH = h - 4;
		p.fill( 1, 1, w - 2, h - 2, '.' );
		p.fill( 2, 1, w - 3, 1, 's' ).fill( 2, h - 2, w - 3, h - 2, 's' );
		p.set( 1, 1, '#' ).set( w - 2, 1, '#' ).set( 1, h - 2, '#' ).set( w - 2, h - 2, '#' );
		p.fill( 2, 2, 2, h - 3, 's' ).fill( w - 3, 2, w - 3, h - 3, 's' );
		p.fill( 3, 2, w - 4, h - 3, ':' );
		for (int i = 1; i < pitW - 1; i += 2) {
			for (int j = 1; j < pitH - 1; j += 2) p.set( 3 + i, 2 + j, 'A' );
		}
		p.set( 1, cy - 1, ',' ).set( w - 2, cy + 1, ',' );

		int across = Math.min( 3, pitW - 2 ), down = Math.min( 3, pitH - 2 );
		p.fill( cx - across / 2, 0, cx + across / 2, 0, '+' ).fill( cx - across / 2, h - 1, cx + across / 2, h - 1, '+' );
		p.fill( 0, cy - down / 2, 0, cy + down / 2, '+' ).fill( w - 1, cy - down / 2, w - 1, cy + down / 2, '+' );
	}
}
