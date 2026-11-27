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

//두 팔을 잇는 길은 늘 솥 줄 바로 위의 판석 줄이라, 솥을 깨면 그 길이 불로 막힌다
public class WortBoilingRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.grid( Axis.range( 9, 13 ), Axis.fixed( 7 ) );

	@Override
	protected Sizes sizes() {
		return SIZES;
	}

	@Override
	protected int openFaces() {
		return faces( TOP );
	}

	@Override
	protected void build( Plan p ) {
		int arm = p.h - 4;
		p.fill( 1, 1, 3, arm, '.' ).fill( p.w - 4, 1, p.w - 2, arm, '.' );
		int table = 1 + arm / 2;
		p.set( 2, table, 'S' ).set( p.w - 3, table, 'S' );
		p.fill( 1, p.h - 3, p.w - 2, p.h - 2, 's' );
		for (int x = 2; x < p.w - 2; x += 2) p.set( x, p.h - 2, 'P' );
		p.fill( 1, 0, 3, 0, '+' ).set( p.w - 4, 0, '+' ).set( p.w - 3, 0, 'D' ).set( p.w - 2, 0, '+' );
	}
}
