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

//뼈 무더기 방벽은 벽에서 벽까지 이어지고 가운데 한 칸 틈으로만 뚫린다. 가로가 홀수라 틈이 가운데다
public class BoneBarricadeRoom extends FlexRoom {

	//장애물이 좌우로 붙어 있어 가로와 세로를 맞바꾸면 위아래로 겹쳐 보인다
	@Override
	protected boolean turnable() {
		return false;
	}

	private static final Sizes SIZES = Sizes.grid( Axis.steps( 9, 2, 3 ), Axis.fixed( 8 ) );

	private static final int BARRICADE = 3;

	@Override
	protected Sizes sizes() {
		return SIZES;
	}

	@Override
	protected int openFaces() {
		return faces( LEFT, TOP, RIGHT, BOTTOM );
	}

	@Override
	protected boolean stairSize( int w, int h ) {
		return w != 9 && w != 11;
	}

	@Override
	protected void build( Plan p ) {
		int cx = p.cx();
		p.fill( 1, 1, p.w - 2, BARRICADE - 1, '.' ).set( 2, 1, 'P' ).set( p.w - 3, 1, 'P' );
		p.fill( 1, BARRICADE, p.w - 2, BARRICADE, 'A' ).set( cx, BARRICADE, '.' );
		int altarRows = p.h - 5;
		p.fill( 3, BARRICADE + 1, p.w - 4, BARRICADE + altarRows, '.' );
		for (int i = 1; i < altarRows - 1; i += 2) {
			p.set( cx - 1, BARRICADE + 1 + i, 'S' ).set( cx + 1, BARRICADE + 1 + i, 'S' );
		}
		p.fill( 3, 0, p.w - 4, 0, '+' );
		for (int y = 1; y < BARRICADE; y++) {
			p.set( 0, y, '+' ).set( p.w - 1, y, '+' );
		}
		p.fill( cx - 1, p.h - 1, cx + 1, p.h - 1, '+' );
	}

	//방벽 틈과 그 앞뒤 칸은 비운다
	@Override
	protected boolean stairZoneAt( String[] map, int x, int y ) {
		return x != map[0].length() / 2 || Math.abs( y - BARRICADE ) > 1;
	}

	//계단은 안쪽 제단에
	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		return y > BARRICADE ? 0 : 1;
	}
}
