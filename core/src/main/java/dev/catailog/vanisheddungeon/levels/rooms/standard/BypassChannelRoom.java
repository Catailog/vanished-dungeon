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

//석상이 물길 모서리를 차지하므로 그 안쪽 칸을 물로 두어 물길이 끊기지 않게 한다
public class BypassChannelRoom extends FlexRoom {

	//장애물이 좌우로 붙어 있어 가로와 세로를 맞바꾸면 위아래로 겹쳐 보인다
	@Override
	protected boolean turnable() {
		return false;
	}

	private static final Sizes SIZES = Sizes.grid(
			Axis.of( new int[]{ 8, 9, 10 }, new float[]{ 1, 1, 1 } ),
			Axis.of( new int[]{ 6, 7, 8 }, new float[]{ 1, 1, 1 } ) );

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
		int w = p.w, h = p.h;
		p.fill( 1, 1, w - 2, h - 2, '.' );
		p.fill( 1, 1, w - 2, 1, '~' ).fill( 1, 2, 1, h - 4, '~' ).fill( w - 2, 2, w - 2, h - 4, '~' );
		p.fill( 2, 2, w - 3, 2, 's' ).fill( 2, 2, 2, h - 3, 's' ).fill( w - 3, 2, w - 3, h - 3, 's' );
		p.fill( 3, 3, w - 4, h - 2, '#' );
		p.set( 1, 1, 'S' ).set( 2, 2, '~' );
		p.set( 1, h - 3, 'R' ).set( w - 3, h - 2, 'P' ).set( w - 2, h - 2, 'A' );
		p.set( w / 2, 0, 'D' );
		p.set( 0, h - 2, '+' ).set( 1, h - 1, '+' ).set( 2, h - 1, '+' ).set( w - 1, h - 3, '+' );
	}

	//계단은 특수 바닥 길의 오른쪽 위 모서리부터 오른쪽 다리를 따라 내려가고, 그다음 왼쪽 다리
	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		int w = map[0].length(), h = map.length;
		if (x == w - 3 && y >= 2 && y <= h - 3) return y - 2;
		if (x == 2 && y >= 3 && y <= h - 3) return h + y;
		return 2 * h + super.stairOrderAt( map, x, y );
	}
}
