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

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.levels.Level;
import com.badlogic.gdx.graphics.Pixmap;
import com.watabou.gltextures.TextureCache;

import java.util.HashMap;

//카펫 층이 쓰는 그림: 카펫 시트 아래에 물이 고인 카펫 칸과 불탄 카펫 칸을 이어 붙인 것.
//물 칸은 층의 타일 시트 물가 칸에서 땅인 픽셀에만 카펫을 남긴다(나머지는 지형 층의 물이 보임).
//불탄 카펫은 원작 금고 입구 그림(city_quest.png 왼쪽 위 5x5)의 칸을 그대로 옮긴다
public final class CarpetAtlas {

	private static final int SIZE = DungeonTilemap.SIZE;
	private static final int EDGES = 16, SHORES = 15;
	public static final int BURNT_SIZE = 5;

	private static final HashMap<String, CarpetAtlas> cache = new HashMap<>();

	public final Pixmap atlas;
	private final int wetFirst, burntFirst;

	//base: 이 층 카펫의 가장자리 없는 칸 번호(가장자리 비트를 더하면 가장자리 칸)
	public static CarpetAtlas of( Level level, int base ) {
		String key = level.tilesTex() + "/" + base;
		CarpetAtlas carpet = cache.get( key );
		if (carpet == null || !TextureCache.contains( carpet.atlas )) {
			carpet = new CarpetAtlas( level.tilesTex(), base );
			TextureCache.get( carpet.atlas );
			cache.put( key, carpet );
		}
		return carpet;
	}

	private CarpetAtlas( String tilesTex, int base ) {
		Pixmap sheet = TextureCache.get( Assets.Environment.CARPET ).bitmap;
		int[] carpet = SheetPixels.pixels( sheet );
		int carpetCols = sheet.getWidth() / SIZE;

		Pixmap tilesSheet = TextureCache.get( tilesTex ).bitmap;
		int[] tiles = SheetPixels.pixels( tilesSheet );
		int tilesCols = tilesSheet.getWidth() / SIZE;
		boolean rimmed = WaterShores.rimmed( tilesTex );

		SheetPixels out = new SheetPixels( carpet, sheet.getWidth(), sheet.getHeight(),
				EDGES * SHORES + BURNT_SIZE * BURNT_SIZE );
		wetFirst = out.first;
		for (int edges = 0; edges < EDGES; edges++) {
			for (int shore = 1; shore <= SHORES; shore++) {
				for (int y = 0; y < SIZE; y++) {
					for (int x = 0; x < SIZE; x++) {
						boolean land = WaterShores.land( tiles, tilesCols, rimmed, DungeonTileSheet.WATER + shore, x, y );
						out.put( wet( edges, shore ), x, y, land ? SheetPixels.at( carpet, carpetCols, base + edges, x, y ) : 0 );
					}
				}
			}
		}

		burntFirst = wetFirst + EDGES * SHORES;
		Pixmap quest = TextureCache.get( Assets.Environment.CITY_QUEST ).bitmap;
		int[] burnt = SheetPixels.pixels( quest );
		int questCols = quest.getWidth() / SIZE;
		for (int i = 0; i < BURNT_SIZE * BURNT_SIZE; i++) {
			int from = i % BURNT_SIZE + (i / BURNT_SIZE) * questCols;
			for (int y = 0; y < SIZE; y++) {
				for (int x = 0; x < SIZE; x++) {
					out.put( burnt( i ), x, y, SheetPixels.at( burnt, questCols, from, x, y ) );
				}
			}
		}
		atlas = out.toPixmap();
	}

	//물 칸의 카펫. shore는 물가 비트이고 0(사방이 물)이면 카펫이 보이지 않아 칸이 없다
	public int wet( int edges, int shore ) {
		return wetFirst + edges * SHORES + shore - 1;
	}

	public int burnt( int i ) {
		return burntFirst + i;
	}
}
