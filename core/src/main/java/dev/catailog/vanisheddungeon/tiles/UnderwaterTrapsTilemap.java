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

package dev.catailog.vanisheddungeon.tiles;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.levels.traps.Trap;

//물에 잠긴 진짜 함정(고장 난 흔적, 망가지지 않는 함정은 작동하는 모습). 물 밑 바닥과 카펫 위, 비치는 물 밑에 그린다
public class UnderwaterTrapsTilemap extends DungeonTilemap {

	public UnderwaterTrapsTilemap() {
		super( Dungeon.level.featuresTex() );
		map( Dungeon.level.map, Dungeon.level.width() );
	}

	@Override
	protected int getTileVisual( int pos, int tile, boolean flat ) {
		Trap trap = Dungeon.level.drownedTrap( pos );
		if (trap == null || !Dungeon.level.showsUnderWater( pos )) return -1;
		return TerrainFeaturesTilemap.trapVisual( trap );
	}
}
