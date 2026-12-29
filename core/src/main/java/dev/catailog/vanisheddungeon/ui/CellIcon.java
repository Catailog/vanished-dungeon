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

package dev.catailog.vanisheddungeon.ui;

import com.watabou.noosa.Image;
import dev.catailog.vanisheddungeon.Assets;

//칸 조사 창에서 이름 앞에 붙는 작은 그림 가운데 버프 아이콘이 아닌 것. interfaces/cell_icons.png의 칸 순서
public class CellIcon extends Image {

	public static final int NONE = -1;

	public static final int CARPET = 0, BURNT_CARPET = 1, ALTAR = 2, RAIL = 3, NEST = 4, TREASURE = 5;
	public static final int INFERNO = 6, GREEN_FLAME = 7, STEAM = 8, BLIZZARD = 9, COOLING = 10, WIRE = 11, PARALYTIC = 12, STENCH = 13,
			BEWILDER = 14, SLOW = 15, SMOG = 16, SMOKE = 17, GLUE = 18, SPILLED = 19, SACRIFICE = 20, DARK_ENERGY = 21, AWARENESS = 22;
	public static final int TOXIC = 23, CORROSIVE = 24, VERTIGO = 25, BEDLAM = 26, STORM = 27, DARKNESS = 28;

	private static final int SIZE = BuffIndicator.SIZE_SMALL;

	public CellIcon( int icon ) {
		super( Assets.Interfaces.CELL_ICONS, icon * SIZE, 0, SIZE, SIZE );
	}
}
