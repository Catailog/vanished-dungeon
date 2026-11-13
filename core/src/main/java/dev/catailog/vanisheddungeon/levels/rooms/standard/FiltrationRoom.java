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

//위 띠는 침전조 사이가 트인 물터, 아래 다리는 여과대 사이라 도약이 막힌다. 두 구역이 따로 되풀이되어 크기가 바뀌어도 그대로 남는다.
//여과대 줄이 2줄 간격이라 세로는 짝수만 쓴다. 좌우는 던전 시드로 뒤집는다
public class FiltrationRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.grid( Axis.range( 8, 14 ), Axis.of( new int[]{ 10, 12 }, new float[]{ 4, 1 } ) );

	private static final int PLANK_ROW = 3;
	private static final int LEG_RIGHT = 5;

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
		//침전조 2열과 널빤지 1열이 한 단위이고, 남는 열은 오른쪽 끝 널빤지가 된다
		int units = (w - 2) / 3;
		for (int y = 1; y < PLANK_ROW; y++) {
			for (int x = 1; x < w - 1; x++) {
				p.set( x, y, x > 3 * units || (x - 1) % 3 == 2 ? ',' : '~' );
			}
		}
		p.fill( 1, PLANK_ROW, w - 2, PLANK_ROW, ',' );
		p.fill( 1, PLANK_ROW + 1, LEG_RIGHT, h - 2, '.' );
		for (int y = PLANK_ROW + 2; y < h - 2; y += 2) {
			p.set( 2, y, 'R' ).set( 4, y, 'R' );
		}
		p.fill( w - 1, 1, w - 1, PLANK_ROW, '+' );
		p.fill( 0, PLANK_ROW + 3, 0, h - 2, '+' );
		p.fill( 1, h - 1, LEG_RIGHT, h - 1, '+' );
		if (Random.Int( 2 ) == 0) p.flipLeftRight();
	}

	//계단은 널빤지 줄이 다리와 만나는 칸부터
	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		int legCenter = map[map.length - 1].indexOf( '+' ) + 2;
		float dx = x - legCenter, dy = y - PLANK_ROW;
		return dx * dx + dy * dy;
	}
}
