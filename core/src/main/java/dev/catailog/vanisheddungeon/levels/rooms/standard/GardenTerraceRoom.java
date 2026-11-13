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

//L자 테라스를 장미 울타리 띠가 문 틈 셋 말고는 끊기지 않고 한 바퀴 두른다. 불이 띠를 따라 돌며 안쪽 의자를 차례로 태우는 도화선이라
//크기가 바뀌어도 띠를 비우지 않는다. 세로가 늘면 세로 팔이, 가로가 늘면 가로 팔이 길어진다
public class GardenTerraceRoom extends FlexRoom {

	private static final float[] EVEN = { 1, 1, 1 };
	private static final Sizes SIZES = Sizes.grid(
			Axis.of( new int[]{ 10, 11, 12 }, EVEN ),
			Axis.of( new int[]{ 8, 9, 10 }, EVEN ) );

	//세로 팔의 오른쪽 울타리 열
	private static final int ARM_EDGE = 5;

	@Override
	protected Sizes sizes() {
		return SIZES;
	}

	@Override
	protected int openFaces() {
		return faces( TOP, RIGHT, BOTTOM );
	}

	private static int armTop( int h ) {
		return h - 5;
	}

	@Override
	protected void build( Plan p ) {
		int w = p.w, h = p.h, top = armTop( h );
		p.fill( 1, 1, ARM_EDGE, h - 2, '.' ).fill( 1, top, w - 2, h - 2, '.' );
		p.fill( 1, 1, ARM_EDGE, 1, '^' ).fill( 1, 1, 1, h - 2, '^' ).fill( ARM_EDGE, 1, ARM_EDGE, top, '^' );
		p.fill( ARM_EDGE, top, w - 2, top, '^' ).fill( w - 2, top, w - 2, h - 2, '^' ).fill( 1, h - 2, w - 2, h - 2, '^' );
		p.set( 3, 1, '.' ).set( 6, h - 2, '.' ).set( w - 2, top + 2, '.' );
		p.set( 2, 2, 'R' ).set( 4, 2, 'R' ).set( 3, top, 'S' ).set( 3, top + 2, 'R' ).set( w - 3, top + 1, 'R' );
		p.fill( 5, top + 1, 6, top + 2, '~' );
		p.set( 3, 0, '+' ).set( 6, h - 1, '+' ).set( w - 1, top + 2, '+' );
	}

	//계단은 가로 팔 안쪽, 웅덩이와 끝 의자 사이부터
	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		int top = armTop( map.length );
		if (x > 6 && y > top && y < map.length - 2) return (y - top) * map[0].length() + x;
		return 3 * map[0].length() + super.stairOrderAt( map, x, y );
	}
}
