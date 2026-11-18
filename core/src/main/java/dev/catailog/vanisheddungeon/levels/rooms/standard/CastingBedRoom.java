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

//폭 1 거푸집이 빗살처럼 늘어서고(가로가 홀수라 양 끝이 거푸집), 그 앞 첫 줄은 게의 길목, 둘째 줄은 안전한 줄이다.
//계단 방이면 맨 아래에 맨바닥 한 줄을 더해 안전한 줄에 계단을 둔다
public class CastingBedRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.grid( Axis.steps( 9, 2, 3 ), Axis.range( 6, 8 ) );
	private static final Sizes STAIR_SIZES = Sizes.grid( Axis.steps( 9, 2, 3 ), Axis.range( 7, 9 ) );

	@Override
	protected Sizes sizes() {
		return SIZES;
	}

	@Override
	protected Sizes stairRoomSizes() {
		return STAIR_SIZES;
	}

	@Override
	protected int openFaces() {
		return faces( LEFT, TOP, RIGHT, BOTTOM );
	}

	@Override
	protected void build( Plan p ) {
		int cx = p.cx();
		int lane = p.h - (p.stairs ? 4 : 3);
		for (int x = 1; x < p.w - 1; x += 2) {
			p.fill( x, 1, x, lane - 1, '~' );
			p.set( x, 0, x == cx ? 'd' : '+' );
		}
		p.fill( 1, lane, p.w - 2, p.h - 2, '.' );
		p.set( cx - 2, lane + 1, ',' ).set( cx + 2, lane + 1, ',' );
		for (int y = lane; y <= lane + 1; y++) {
			p.set( 0, y, '+' ).set( p.w - 1, y, '+' );
		}
		p.fill( cx - 1, p.h - 1, cx + 1, p.h - 1, '+' );
	}

	//계단은 안전한 줄 가운데부터. 게의 길목은 비운다
	@Override
	protected boolean stairZoneAt( String[] map, int x, int y ) {
		return y == lane( map ) + 1;
	}

	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		return Math.abs( x - map[0].length() / 2 );
	}

	private static int lane( String[] map ) {
		int y = 1;
		while (map[y].charAt( 1 ) != '.') y++;
		return y;
	}

	//거푸집 끝은 문이 안 나도 거푸집 모양으로 남긴다
	@Override
	public boolean closesNecks() {
		return false;
	}

	@Override
	protected boolean plainDecoDoorSpots() {
		return true;
	}
}
