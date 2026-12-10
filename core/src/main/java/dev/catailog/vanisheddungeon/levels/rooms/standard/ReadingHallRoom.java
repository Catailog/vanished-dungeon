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

import dev.catailog.vanisheddungeon.levels.Level;

//책장 두 줄이 엇갈린 틈(왼쪽 아래, 오른쪽 위)을 남겨, 왼쪽 문에서 오른쪽 문까지 길이 가운데 홀을 뱀처럼 지난다
public class ReadingHallRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.grid( Axis.range( 9, 10 ), Axis.range( 7, 10 ) );

	private static final int LEFT_GAP = 2;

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
		int w = p.w, h = p.h, half = (h - 1) / 2;
		p.fill( 1, 1, w - 2, h - 2, '.' );
		p.fill( 2, 1, 2, h - 2 - LEFT_GAP, 'B' ).fill( w - 3, 2, w - 3, h - 2, 'B' );
		p.set( 1, 0, 'D' ).set( w - 3, 0, 'D' );
		p.fill( 0, 1, 0, half, '+' ).fill( w - 1, h - 1 - half, w - 1, h - 2, '+' );
	}

	@Override
	public void paint( Level level ) {
		super.paint( level );
		String[] base = layout();
		layCarpet( level, 4, 2, base[0].length() - 8, base.length - 4 );
	}

	//계단은 가운데 높이부터
	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		return Math.abs( y - map.length / 2 );
	}
}
