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

public class BloodAltarRoom extends LayoutRoom {

	@Override
	protected String[] layout() {
		return new String[]{
			"##+#+#+##",
			"##.P.P.##",
			"##.....##",
			"#P..e..P#",
			"+..eRe..+",
			"#P..e..P#",
			"##.....##",
			"##.P.P.##",
			"##+#+#+##"
		};
	}

	//가운데 제단 십자가는 비우고, 불씨 고리 바깥 칸부터 고른다
	@Override
	protected boolean stairZoneAt( String[] map, int x, int y ) {
		return Math.abs( x - map[0].length() / 2 ) + Math.abs( y - map.length / 2 ) > 1;
	}

	@Override
	protected float stairOrderAt( String[] map, int x, int y ) {
		return Math.max( Math.abs( x - map[0].length() / 2 ), Math.abs( y - map.length / 2 ) ) == 2 ? 0 : 1;
	}
}
