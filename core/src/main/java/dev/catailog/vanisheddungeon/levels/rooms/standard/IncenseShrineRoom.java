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

import dev.catailog.vanisheddungeon.levels.Terrain;

//초승달 모양 공양소. 재스민 띠가 위 팔에서 왼쪽 등뼈를 지나 아래 팔까지 끊기지 않아 불이 붙으면 모두 타지만,
//제단 둘레의 불씨 칸은 타지 않는 섬으로 남는다. 가로는 띠가 다 타는 시간에 묶여 그대로다
public class IncenseShrineRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.grid( Axis.fixed( 10 ), Axis.range( 8, 10 ) );

	private static final String[] ARM = { "###^^eee.+", "##^^^eee##" };
	private static final String SPINE = "#ee^..####";
	private static final int SPINE_TOP = 3;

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
		int h = p.h, spine = h - 6;
		for (int i = 0; i < ARM.length; i++) p.row( 1 + i, ARM[i] ).row( h - 2 - i, ARM[i] );
		for (int y = SPINE_TOP; y < SPINE_TOP + spine; y++) p.row( y, SPINE );
		p.set( 2, SPINE_TOP + (spine - 1) / 2, 'A' );
		p.fill( 4, 0, 5, 0, '+' ).fill( 4, h - 1, 5, h - 1, '+' );
		for (int y : middle( SPINE_TOP, SPINE_TOP + spine - 1, 3 )) p.set( 0, y, '+' );
	}

	//팔 끝 칸은 오른쪽 문이 안 나면 불타는 제단으로 막는다
	@Override
	public int neckTerrain() {
		return Terrain.REGION_DECO_ALT;
	}
}
