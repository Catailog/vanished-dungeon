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

//술통 더미 줄과 폭 1 통로 줄이 번갈아 놓이고, 더미 줄은 가운데 더미 양옆의 틈으로만 뚫린다.
//세로가 짝수라 늘 통로 줄로 끝나고, 안쪽 가로가 짝수면 가운데 더미가 2칸이다
public class BarrelStoreRoom extends FlexRoom {

	//장애물이 좌우로 붙어 있어 가로와 세로를 맞바꾸면 위아래로 겹쳐 보인다
	@Override
	protected boolean turnable() {
		return false;
	}

	private static final Sizes SIZES = Sizes.grid( Axis.range( 9, 11 ), Axis.steps( 8, 2, 3 ) );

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
		int inner = p.w - 2;
		int middle = inner % 2 == 1 ? 1 : 2;
		int gap1 = 1 + (inner - middle - 2) / 2;
		int gap2 = gap1 + middle + 1;
		for (int y = 1; y < p.h - 1; y++) {
			if (y % 2 == 1) {
				p.fill( 1, y, p.w - 2, y, 'R' ).set( gap1, y, '.' ).set( gap2, y, '.' );
			} else {
				p.fill( 1, y, p.w - 2, y, '.' ).set( 0, y, '+' ).set( p.w - 1, y, '+' );
			}
		}
		p.set( gap1, 0, '+' ).set( gap2, 0, '+' );
		p.fill( gap1, p.h - 1, gap2, p.h - 1, '+' );
	}
}
