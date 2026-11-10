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

import dev.catailog.vanisheddungeon.levels.Level;
import com.badlogic.gdx.graphics.Pixmap;
import com.watabou.gltextures.TextureCache;

import java.util.HashMap;

//장식 층은 칸마다 그림 하나만 그리므로, 장애물 밑에 깔린 밟힌 풀이나 불씨는 장애물과 합친 칸으로 그린다.
//층의 장식 시트 아래에 그 칸들을 이어 붙인 그림을 만들고, 장식 층은 장식 시트 대신 이 그림을 쓴다
public final class FeatureAtlas {

	private static final HashMap<String, FeatureAtlas> cache = new HashMap<>();

	public final Pixmap atlas;
	private final HashMap<Integer, Integer> slots = new HashMap<>();

	public static FeatureAtlas of( Level level ) {
		String key = level.featuresTex() + "/" + level.featureStage();
		FeatureAtlas features = cache.get( key );
		if (features == null || !TextureCache.contains( features.atlas )) {
			features = new FeatureAtlas( level );
			TextureCache.get( features.atlas );
			cache.put( key, features );
		}
		return features;
	}

	private FeatureAtlas( Level level ) {
		Pixmap sheet = TextureCache.get( level.featuresTex() ).bitmap;
		int[] pixels = SheetPixels.pixels( sheet );
		int[] obstacles = TerrainFeaturesTilemap.obstacleVisuals( level.featureStage() );
		int[] middles = TerrainFeaturesTilemap.middleVisuals( level.featureStage() );
		SheetPixels out = new SheetPixels( pixels, sheet.getWidth(), sheet.getHeight(), obstacles.length * middles.length );

		int slot = out.first;
		for (int obstacle : obstacles) {
			for (int middle : middles) {
				slots.put( key( obstacle, middle ), slot );
				for (int y = 0; y < SheetPixels.SIZE; y++) {
					for (int x = 0; x < SheetPixels.SIZE; x++) {
						out.put( slot, x, y, SheetPixels.over(
								SheetPixels.at( pixels, out.cols, obstacle, x, y ),
								SheetPixels.at( pixels, out.cols, middle, x, y ) ) );
					}
				}
				slot++;
			}
		}
		atlas = out.toPixmap();
	}

	//장애물 칸 그림을 그 밑 가운데 층 그림과 합친 칸. 합친 칸이 없으면 장애물 그림 그대로다
	public int visual( int obstacle, int middle ) {
		Integer slot = slots.get( key( obstacle, middle ) );
		return slot == null ? obstacle : slot;
	}

	private static int key( int obstacle, int middle ) {
		return (obstacle << 16) | middle;
	}
}
