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

//물 밑이 비쳐 보이는 층에서 물 칸 밑 바닥을 물보다 먼저 그린다. 그 칸 물가의 땅과 같은 바닥 그림이다
public class UnderwaterFloorTilemap extends DungeonTilemap {

	public UnderwaterFloorTilemap() {
		super( TerrainAtlas.of( Dungeon.level ).atlas );
		map( Dungeon.level.map, Dungeon.level.width() );
	}

	@Override
	protected int getTileVisual( int pos, int tile, boolean flat ) {
		if (!Dungeon.level.showsUnderWater( pos )) return -1;
		return DungeonTerrainTilemap.wholeVisual( pos, Dungeon.level.floorAt( pos ) );
	}
}
