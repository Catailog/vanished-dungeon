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

//화단 넷은 1칸 십자 길과 가운데 웅덩이로 늘 나뉜다. 불이 붙어도 그 화단만 타고, 어느 화단에서든 길을 따라 곧장 웅덩이로 간다.
//웅덩이와 길이 방 한가운데여야 화단 넷이 같은 모양이라 크기는 홀수만 쓴다
public class LavenderGardenRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.grid( Axis.steps( 9, 2, 3 ), Axis.steps( 9, 2, 3 ) );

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
		int cx = p.cx(), cy = p.cy();
		//두 팔이 모두 5칸 이상이면 안쪽 모서리의 계단 모양이 한 단 커진다
		int corner = 4 + Math.max( 0, Math.min( cx - 1, cy - 1 ) - 4 );
		for (int y = 1; y < p.h - 1; y++) {
			for (int x = 1; x < p.w - 1; x++) {
				int dx = Math.abs( x - cx ), dy = Math.abs( y - cy );
				if (dx <= 1 && dy <= 1) p.set( x, y, '~' );
				else if (dx == 0 || dy == 0) p.set( x, y, '.' );
				else if (dx == 1 || dy == 1 || dx + dy <= corner) p.set( x, y, '^' );
			}
		}
		p.set( 0, cy, '+' ).set( p.w - 1, cy, '+' ).set( cx, p.h - 1, '+' ).set( cx, 0, 'd' );
	}

	//계단은 웅덩이 바로 아래 길 칸부터, 그다음 웅덩이에 가까운 길 칸
	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		int cx = map[0].length() / 2, cy = map.length / 2;
		float order = Math.abs( x - cx ) + Math.abs( y - cy );
		return x == cx && y == cy + 2 ? order - 1 : order;
	}
}
