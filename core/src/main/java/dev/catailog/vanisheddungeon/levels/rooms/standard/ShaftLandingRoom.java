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

//안쪽 벽에 붙은 수직갱 앞 승강장. 깊이(판석 한 줄과 바닥 두 줄)는 크기와 상관없이 그대로라
//안쪽 벽에 붙은 수직갱 앞 승강장. 출입 금지판은 늘 양옆 벽에 붙고, 석상과 수직갱이 그 사이를 채워 좌우가 같다.
//깊이(판석 한 줄과 바닥 세 줄)는 크기와 상관없이 그대로라 2칸 밀치기로 갱에 떨어지는 칸과 출입 금지판에 부딪히는 칸의 관계가 같다
public class ShaftLandingRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.grid( Axis.range( 9, 13 ), Axis.fixed( 8 ) );

	private static final int LANDING_ROW = 3;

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
		int s0 = shaftLeft( w ), s1 = w - 1 - s0;
		p.fill( 1, 1, w - 2, LANDING_ROW - 1, '.' ).fill( s0, 1, s1, LANDING_ROW - 1, ':' );
		p.set( s0 - 1, LANDING_ROW - 1, 'P' ).set( s1 + 1, LANDING_ROW - 1, 'P' );
		p.fill( 1, LANDING_ROW, w - 2, h - 2, '.' ).fill( s0 - 1, LANDING_ROW, s1 + 1, LANDING_ROW, 's' );
		p.set( 1, LANDING_ROW, 'x' ).set( w - 2, LANDING_ROW, 'x' );
		p.set( s0 - 1, h - 2, ',' ).set( s1 + 1, h - 2, ',' );
		int d0 = (w - 1) / 2 - 1, d1 = w - 1 - d0;
		p.fill( d0, h - 1, d1, h - 1, '+' ).set( 0, LANDING_ROW + 1, '+' ).set( w - 1, LANDING_ROW + 1, '+' );
	}

	//수직갱 왼쪽 끝. 벽 옆 출입 금지판과 석상 다음 칸이라, 수직갱은 가로-6칸으로 방 폭을 따라간다
	private static int shaftLeft( int w ) {
		return 3;
	}

	//계단은 갱에서 먼 줄부터
	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		return -y;
	}
}
