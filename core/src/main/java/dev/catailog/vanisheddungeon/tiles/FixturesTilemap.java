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
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;

//설치물(계단, 우물, 연금솥)을 그리는 층. 지형 층은 그 칸에 바닥만 그리고, 이 층이 카펫 층 위에 설치물을 얹는다.
//벽 그림자보다는 아래라 그림자가 덮는다
public class FixturesTilemap extends DungeonTilemap {

	public FixturesTilemap() {
		super( Dungeon.level.featuresTex() );
		map( Dungeon.level.map, Dungeon.level.width() );
	}

	@Override
	protected int getTileVisual( int pos, int tile, boolean flat ) {
		return drawn( pos, tile ) ? paged( pos, TerrainFeaturesTilemap.fixtureVisual( tile ) ) : -1;
	}

	//이 층이 그 칸의 설치물을 그리는지. 덧그림이 덮은 칸은 지형 층이 덧그림 밑에 그린다
	public static boolean drawn( int pos, int tile ) {
		int width = Dungeon.level.width();
		return Level.fixture( tile ) && !CustomTilemap.coversFixture( pos % width, pos / width );
	}

	public static Image image( int pos ) {
		int tile = Dungeon.level.map[pos];
		if (!drawn( pos, tile )) return null;
		Image img = new Image( Dungeon.level.featuresTex() );
		img.frame( new TextureFilm( img.texture, SIZE, SIZE ).get( paged( pos, TerrainFeaturesTilemap.fixtureVisual( tile ) ) ) );
		return img;
	}
}
