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
import dev.catailog.vanisheddungeon.levels.Level;

//설치물(계단, 우물, 연금솥)을 카펫 층 위에 한 번 더 그린다. 지형 층은 바닥과 합친 칸을 그려서
//카펫이 덮으면 설치물까지 가려진다. 벽 그림자보다는 아래라 그림자가 계속 덮는다
public class FixturesTilemap extends DungeonTilemap {

	public FixturesTilemap() {
		super( FeatureAtlas.of( Dungeon.level ).atlas );
		map( Dungeon.level.map, Dungeon.level.width() );
	}

	@Override
	protected int getTileVisual( int pos, int tile, boolean flat ) {
		if (!Level.fixture( tile ) || CustomTilemap.coversFixture( pos % mapWidth, pos / mapWidth )) return -1;
		return TerrainFeaturesTilemap.fixtureVisual( tile );
	}
}
