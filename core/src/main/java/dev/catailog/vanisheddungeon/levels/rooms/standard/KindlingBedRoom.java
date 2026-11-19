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

//모래시계 모양 방을 덮은 잉걸불고사리가 끊기지 않고 이어져 어디에 붙은 불이든 고사리 전체로 번진다. 세로가 늘면 아래 부푼 곳만 길어진다
public class KindlingBedRoom extends FlexRoom {

	private static final Sizes SIZES = Sizes.grid( Axis.fixed( 9 ), Axis.range( 8, 10 ) );

	private static final String[] UPPER = {
			"###+#+###",
			"+^^,P,^^+",
			"#^^^^^^^#",
			"##^^R^^##",
			"###^.^###",
			"##^^.^^##" };
	private static final String WIDE = "#^^.s.^^#";
	private static final String WIDE_DOORS = "+^^.s.^^+";
	private static final String BOTTOM_WALL = "###+++###";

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
		return w != 9 || h != 8;
	}

	@Override
	protected boolean stairZoneAt( String[] map, int x, int y ) {
		return map[y].charAt( x ) == 's';
	}

	@Override
	protected void build( Plan p ) {
		int y = 0;
		for (String row : UPPER) p.row( y++, row );
		while (y < p.h - 2) p.row( y++, WIDE );
		p.row( y++, WIDE_DOORS );
		p.row( y, BOTTOM_WALL );
	}

	//아래 문 줄 양 끝 덤불은 문이 안 나도 온상 모양으로 남긴다
	@Override
	public boolean closesNecks() {
		return false;
	}
}
