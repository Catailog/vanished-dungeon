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
import dev.catailog.vanisheddungeon.levels.Terrain;
import com.badlogic.gdx.graphics.Pixmap;
import com.watabou.gltextures.TextureCache;

import java.util.HashMap;

//물이 고인 칸의 덧그림은 그 칸 물가의 땅 자리에만 그린다. 덧그림이 그 칸의 바닥이라 물이 그 위에 고인 것처럼 보이고,
//잘라 낸 자리로는 지형 층이 그린 물가의 반투명 띠와 밑에 깔린 물 층이 비친다.
//잘라 낸 칸은 덧그림 텍스처를 옮긴 그림 아래에 쓰는 대로 이어 붙인다.
//물 위 판(over)이 있으면 그 판의 불투명한 픽셀 자리는 자르지 않고, 그 아래 장면을 물이 든 칸 위에 얹는다
public final class WaterCut {

	private static final int SIZE = DungeonTilemap.SIZE;
	//텍스처 하나에 잘라 낸 칸을 이만큼까지 담는다. 넘치면 자르지 않고 원래 칸을 그린다
	private static final int CAPACITY = 256;

	private static final HashMap<Object, WaterCut> cache = new HashMap<>();
	private static final HashMap<String, boolean[][]> lands = new HashMap<>();

	public final Pixmap atlas;
	private final int cols;
	private final int first;
	private final Pixmap over;
	private final int frameRows;
	private final HashMap<String, Integer> slots = new HashMap<>();
	private boolean dirty;

	//텍스처 캐시가 비워지면 그림도 함께 버려지므로 다시 만든다.
	//over: 덧그림 텍스처와 가로 폭, 칸 자리가 같은 물 위 판(없으면 null). frameRows 줄마다 장면이 하나씩 이어진다(첫 frameRows 줄은 남길 픽셀)
	public static WaterCut of( Object texture, Object over, int frameRows ) {
		Object key = over == null ? texture : texture + "|" + over;
		WaterCut cut = cache.get( key );
		if (cut == null || !TextureCache.contains( cut.atlas )) {
			cut = new WaterCut( texture, over, frameRows );
			TextureCache.get( cut.atlas );
			cache.put( key, cut );
		}
		return cut;
	}

	private WaterCut( Object texture, Object over, int frameRows ) {
		this.over = over == null ? null : TextureCache.get( over ).bitmap;
		this.frameRows = frameRows;
		Pixmap source = TextureCache.get( texture ).bitmap;
		cols = source.getWidth() / SIZE;
		int rows = source.getHeight() / SIZE;
		first = rows * cols;
		atlas = new Pixmap( source.getWidth(), (rows + (CAPACITY + cols - 1) / cols) * SIZE, Pixmap.Format.RGBA8888 );
		atlas.setBlending( Pixmap.Blending.None );
		atlas.drawPixmap( source, 0, 0 );
	}

	//물이 고인 칸이 아니면 art 그대로, 남길 것이 없는 물 칸이면 -1, 아니면 잘라 낸 칸. frame은 물 위 판의 장면(0부터)
	public int shown( int cell, int art, int frame ) {
		if (art < 0 || art >= first || Dungeon.level.map[cell] != Terrain.WATER) return art;
		int bits = DungeonTerrainTilemap.shoreBits( cell );
		if (bits == 0 && over == null) return -1;
		String tilesTex = Dungeon.level.tilesTex();
		String key = tilesTex + "/" + art + "/" + bits + "/" + frame;
		Integer slot = slots.get( key );
		if (slot == null) {
			if (slots.size() >= CAPACITY) return art;
			slot = first + slots.size();
			draw( art, slot, bits == 0 ? null : land( tilesTex, bits ), frame );
			slots.put( key, slot );
			dirty = true;
		}
		return slot;
	}

	private void draw( int art, int slot, boolean[] land, int frame ) {
		int ax = (art % cols) * SIZE, ay = (art / cols) * SIZE;
		int sx = (slot % cols) * SIZE, sy = (slot / cols) * SIZE;
		int fy = ay + (frame + 1) * frameRows * SIZE;
		for (int y = 0; y < SIZE; y++) {
			for (int x = 0; x < SIZE; x++) {
				boolean kept = land != null && land[x + y * SIZE] || opaque( ax + x, ay + y );
				int color = kept ? atlas.getPixel( ax + x, ay + y ) : 0;
				if (over != null && opaque( ax + x, fy + y )) color = over.getPixel( ax + x, fy + y );
				atlas.drawPixel( sx + x, sy + y, color );
			}
		}
	}

	private boolean opaque( int x, int y ) {
		return over != null && y < over.getHeight() && (over.getPixel( x, y ) & 0xFF) != 0;
	}

	//그리는 스레드에서 부른다
	public void upload() {
		if (!dirty) return;
		dirty = false;
		TextureCache.get( atlas ).bitmap( atlas );
	}

	private static boolean[] land( String tilesTex, int bits ) {
		boolean[][] all = lands.get( tilesTex );
		if (all == null) {
			Pixmap sheet = TextureCache.get( tilesTex ).bitmap;
			int[] tiles = SheetPixels.pixels( sheet );
			int cols = sheet.getWidth() / SIZE;
			boolean rimmed = WaterShores.rimmed( tilesTex );
			all = new boolean[16][];
			for (int b = 1; b < 16; b++) {
				all[b] = new boolean[SIZE * SIZE];
				for (int i = 0; i < SIZE * SIZE; i++) {
					all[b][i] = WaterShores.land( tiles, cols, rimmed, DungeonTileSheet.WATER + b, i % SIZE, i / SIZE );
				}
			}
			lands.put( tilesTex, all );
		}
		return all[bits];
	}
}
