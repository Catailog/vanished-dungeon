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

//룬 비석을 새기던 작업장. 비석 두 줄이 바닥 한 줄을 사이에 두고 늘어서고, 아래로 좁아지는 곳 가운데에 제단이 있다.
//제단이 가운데 열에 서야 해서 가로는 홀수만 쓴다
public class RuneCarvingRoom extends FlexRoom {

	//장애물이 좌우로 붙어 있어 가로와 세로를 맞바꾸면 위아래로 겹쳐 보인다
	@Override
	protected boolean turnable() {
		return false;
	}

	private static final Sizes SIZES = Sizes.grid( Axis.steps( 9, 2, 3 ), Axis.fixed( 8 ) );

	//줄마다 바닥이 벽에서 들어온 칸 수
	private static final int[] INSET = { 0, 1, 0, 0, 0, 1, 2 };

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
		int w = p.w, cx = p.cx();
		for (int y = 1; y < INSET.length; y++) p.fill( 1 + INSET[y], y, w - 2 - INSET[y], y, '.' );
		p.fill( 3, 1, w - 4, 1, 'P' ).fill( 3, 3, w - 4, 3, 'P' ).set( cx, 5, 'A' );
		p.set( 2, 0, '+' ).set( w - 3, 0, '+' ).fill( 0, 2, 0, 4, '+' ).fill( w - 1, 2, w - 1, 4, '+' );
		for (int x : middle( 3, w - 4, 5 )) p.set( x, p.h - 1, '+' );
	}

	//계단은 제단에 가까운 칸부터
	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		return distanceTo( map, x, y, "A" );
	}
}
