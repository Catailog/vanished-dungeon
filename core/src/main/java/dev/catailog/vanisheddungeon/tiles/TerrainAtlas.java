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

//지형 층이 쓰는 그림: 층의 타일 시트 아래에 물가 칸, 설치물 칸, 공방 물건 밑 바닥 칸을 이어 붙인 것.
//타일 시트가 층이 따로 쓰는 바닥 칸을 담고 있으면 그 위의 물가와 설치물 밑 바닥을 그때그때 그릴 칸을 맨 끝에 더 둔다
public final class TerrainAtlas {

	private static final HashMap<String, TerrainAtlas> cache = new HashMap<>();

	public final String key;
	public final Pixmap atlas;
	public final WaterShores shores;
	public final FixtureCells fixtures;
	public final CustomGrounds grounds;

	public static String key( Level level ) {
		return level.tilesTex() + "/" + level.featuresTex() + "/" + level.coolantShoreTex();
	}

	//텍스처 캐시가 비워지면 그림도 함께 버려지므로 다시 만든다
	public static TerrainAtlas of( Level level ) {
		String key = key( level );
		TerrainAtlas terrain = cache.get( key );
		if (terrain == null || !TextureCache.contains( terrain.atlas )) {
			terrain = new TerrainAtlas( level, key );
			TextureCache.get( terrain.atlas );
			cache.put( key, terrain );
		}
		return terrain;
	}

	private TerrainAtlas( Level level, String key ) {
		this.key = key;
		Pixmap sheet = TextureCache.get( level.tilesTex() ).bitmap;
		int[] tiles = SheetPixels.pixels( sheet );
		int fixed = WaterShores.CELLS + FixtureCells.CELLS + CustomGrounds.CELLS;
		int pool = sheet.getHeight() > WaterShores.STANDARD_ROWS * DungeonTilemap.SIZE ? WaterShores.POOL : 0;
		String coolantShores = level.coolantShoreTex();
		int coolant = coolantShores != null ? WaterShores.COOLANT_CELLS : 0;
		SheetPixels out = new SheetPixels( tiles, sheet.getWidth(), sheet.getHeight(), fixed + coolant + pool );
		shores = new WaterShores( level.tilesTex(), tiles, out, out.first, out.first + fixed + coolant, pool );
		if (coolant > 0) shores.drawCoolant( SheetPixels.pixels( TextureCache.get( coolantShores ).bitmap ), out, out.first + fixed );
		fixtures = new FixtureCells( level, tiles, out, out.first + WaterShores.CELLS );
		grounds = new CustomGrounds( tiles, out, out.first + WaterShores.CELLS + FixtureCells.CELLS );
		atlas = out.toPixmap();
		shores.attach( atlas );
	}
}
