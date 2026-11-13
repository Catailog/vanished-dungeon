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

import com.watabou.utils.Random;

//곧은 갱도 가운데가 무너져 낙석 경고판이 길을 막고, 무너진 더미 위로 1칸 폭 아치 굴이 두 방을 잇는다.
//방 폭을 4칸 아래로 줄이지 않아 넓은 방에서는 귀퉁이로 빠져나갈 수 있다
public class CollapsedTunnelRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.grid( Axis.range( 15, 17 ), Axis.range( 5, 7 ) ).where( ( w, h ) -> w + h <= 22 );

	private static final int MIN_SIDE = 4, MAX_SIDE = 5;

	@Override
	protected Sizes sizes() {
		return SIZES;
	}

	@Override
	protected int openFaces() {
		return faces( LEFT, RIGHT );
	}

	@Override
	protected void build( Plan p ) {
		int w = p.w, h = p.h, sides = w - 7, path = h - 2;
		int lo = Math.max( MIN_SIDE, sides - MAX_SIDE ), hi = Math.min( MAX_SIDE, sides - MIN_SIDE );
		int left = lo + Random.Int( hi - lo + 1 ), right = sides - left;
		int rubble = left + 1;
		p.fill( 1, 1, left, path, '.' ).fill( w - 1 - right, 1, w - 2, path, '.' );
		p.fill( rubble, path, rubble + 4, path, '.' ).set( rubble + 2, path, '!' );
		p.fill( rubble + 1, 1, rubble + 1, path - 1, '.' ).fill( rubble + 3, 1, rubble + 3, path - 1, '.' ).set( rubble + 2, 1, '.' );
		p.set( rubble, path - 1, 'P' ).set( rubble + 4, path - 1, 'P' );
		for (int y : middle( Math.max( 2, path - 2 ), path, 3 )) p.set( 0, y, '+' ).set( w - 1, y, '+' );
	}

	//계단은 양쪽 방의 둘째 줄부터
	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		return y == 2 ? 0 : 1;
	}
}
