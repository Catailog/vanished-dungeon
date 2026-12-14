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
import dev.catailog.vanisheddungeon.levels.Terrain;
import com.badlogic.gdx.graphics.Pixmap;
import com.watabou.gltextures.TextureCache;

//설치물(계단, 출구, 우물, 연금솥) 칸에 지형 층이 그리는 바닥. 설치물 그림은 설치물 층이 장식 시트에서 그 위에 얹는다.
//장식 시트 칸에는 불투명한 그림만 있다. 물이 비치는 자리(우물 안 그늘, 연금솥 수면)는 바닥과 함께 그린
//타일 시트 칸의 반투명하거나 투명한 픽셀을 바닥에 그대로 남겨 밑에 깔린 물 층이 비친다.
//덧그림 밑에 깔리는 설치물은 덧그림보다 위에 그릴 수 없어, 바닥 위에 설치물까지 얹은 칸을 지형 층이 그린다
public final class FixtureCells {

	private static final int PER_KIND = Level.FIXTURES.length * WaterShores.LANDS.length;
	static final int CELLS = PER_KIND * 2;

	private final int first;
	//장식 시트에 그림이 있는 설치물. 그림이 없는 시트의 층은 타일 시트에 바닥과 함께 그린 칸을 그대로 쓴다
	private final boolean[] drawn = new boolean[Level.FIXTURES.length];
	//얹은 칸에 밑 바닥 픽셀이 남는 설치물(장식 시트 그림이 바닥 자리를 다 덮지 않음)
	private final boolean[] landShown = new boolean[Level.FIXTURES.length];

	FixtureCells( Level level, int[] tiles, SheetPixels out, int first ) {
		this.first = first;
		Pixmap sheet = TextureCache.get( level.featuresTex() ).bitmap;
		int[] features = SheetPixels.pixels( sheet );
		int featureCols = sheet.getWidth() / SheetPixels.SIZE;
		int lands = WaterShores.LANDS.length;

		for (int f = 0; f < Level.FIXTURES.length; f++) {
			int terrain = Level.FIXTURES[f];
			int whole = wholeVisual( terrain );
			int feature = TerrainFeaturesTilemap.fixtureVisual( terrain );
			for (int y = 0; y < SheetPixels.SIZE; y++) {
				for (int x = 0; x < SheetPixels.SIZE; x++) {
					boolean featurePixel = (SheetPixels.at( features, featureCols, feature, x, y ) & 0xFF) == 0xFF;
					if (featurePixel) drawn[f] = true;
					else if ((SheetPixels.at( tiles, out.cols, whole, x, y ) & 0xFF) == 0xFF) landShown[f] = true;
				}
			}
			for (int l = 0; l < lands; l++) {
				int slot = first + f * lands + l;
				for (int y = 0; y < SheetPixels.SIZE; y++) {
					for (int x = 0; x < SheetPixels.SIZE; x++) {
						int c = SheetPixels.at( tiles, out.cols, whole, x, y );
						int ground = c;
						if ((c & 0xFF) == 0xFF) {
							ground = SheetPixels.at( tiles, out.cols, WaterShores.LANDS[l], x, y );
							int d = SheetPixels.at( features, featureCols, feature, x, y );
							c = (d & 0xFF) == 0xFF ? d : ground;
						}
						out.put( slot, x, y, c );
						out.put( slot + PER_KIND, x, y, ground );
					}
				}
			}
		}
	}

	//바닥과 함께 그린 타일 시트 칸
	static int wholeVisual( int terrain ) {
		switch (terrain) {
			case Terrain.ALCHEMY:   return DungeonTileSheet.RAISED_ALCHEMY_POT;
			default:                return DungeonTileSheet.directVisuals.get( terrain );
		}
	}

	public int ground( int terrain, int land ) {
		int whole = visual( terrain, land );
		return whole == -1 ? -1 : whole + PER_KIND;
	}

	boolean drawn( int terrain ) {
		for (int i = 0; i < Level.FIXTURES.length; i++) {
			if (Level.FIXTURES[i] == terrain) return drawn[i];
		}
		return false;
	}

	//설치물 지형을 바닥 그림 land 위에 얹은 칸. land가 물가 칸과 같은 바닥 목록에 없거나 장식 시트에 그림이 없으면 -1
	public int visual( int terrain, int land ) {
		int f = -1, l = -1;
		for (int i = 0; i < Level.FIXTURES.length; i++) {
			if (Level.FIXTURES[i] == terrain) f = i;
		}
		for (int i = 0; i < WaterShores.LANDS.length; i++) {
			if (WaterShores.LANDS[i] == land) l = i;
		}
		return f < 0 || l < 0 || !drawn[f] ? -1 : first + f * WaterShores.LANDS.length + l;
	}

	public boolean showsLand( int terrain ) {
		for (int f = 0; f < Level.FIXTURES.length; f++) {
			if (Level.FIXTURES[f] == terrain) return landShown[f];
		}
		return false;
	}

	public boolean shows( int terrain, int visual ) {
		if (visual == wholeVisual( terrain )) return true;
		int lands = WaterShores.LANDS.length;
		for (int f = 0; f < Level.FIXTURES.length; f++) {
			if (Level.FIXTURES[f] == terrain) {
				int from = first + f * lands;
				return visual >= from && visual < from + lands
						|| visual >= from + PER_KIND && visual < from + PER_KIND + lands;
			}
		}
		return false;
	}
}
