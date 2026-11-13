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

//둥근 앞방과 금장 문 하나 너머 열쇠 구멍 모양 안치실. 안치실 끝은 앞방 어디서나 4칸 넘게 떨어져,
//금장 문이 닫히면 앞방의 구울이 안치실 끝에서 쓰러진 짝을 일으키지 못한다
public class MortuaryRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.grid( Axis.range( 12, 16 ), Axis.fixed( 7 ) );

	private static final int MID = 3, MIN_ANTE = 3, MAX_ANTE = 5;

	@Override
	protected Sizes sizes() {
		return SIZES;
	}

	@Override
	protected int openFaces() {
		return faces( LEFT, TOP, BOTTOM );
	}

	@Override
	protected void build( Plan p ) {
		int w = p.w, h = p.h;
		int ante = Math.max( MIN_ANTE, Math.min( MAX_ANTE, (w - 5) / 2 ) ), chamberEnd = w - 2;
		for (int y = 1; y < h - 1; y++) p.fill( y == 1 || y == h - 2 ? 2 : 1, y, ante, y, '.' );
		p.set( 1 + ante / 2, MID, 'R' );
		p.set( ante + 1, MID - 1, 'S' ).set( ante + 1, MID, '.' ).set( ante + 1, MID + 1, 'S' );
		p.set( ante + 2, MID, '+' ).set( ante + 3, MID, 's' );
		p.fill( ante + 4, MID - 1, chamberEnd, MID + 1, 's' ).set( chamberEnd, MID - 1, 'A' ).set( chamberEnd, MID + 1, 'A' );
		for (int x : middle( 2, ante, 3 )) p.set( x, 0, '+' ).set( x, h - 1, '+' );
		p.fill( 0, MID - 1, 0, MID + 1, '+' );
	}

	//계단은 안치실 테라코타 위에만
	@Override
	protected boolean stairZoneAt( String[] map, int x, int y ) {
		return x > map[MID].indexOf( '+', 1 );
	}

	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		float dx = x - (map[MID].indexOf( '+', 1 ) + 2 + map[0].length() - 2) / 2f, dy = y - MID;
		return dx * dx + dy * dy;
	}
}
