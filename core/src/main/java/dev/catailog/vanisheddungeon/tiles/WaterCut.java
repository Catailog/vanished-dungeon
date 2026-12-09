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
//물 위 판(over)이 있으면 그 판의 불투명한 픽셀 자리는 자르지 않고, 그 아래 장면을 물이 든 칸 위에 얹는다.
//그린 낭떠러지를 남기는 덧그림은 두 줄보다 큰 검정 덩어리도 자르지 않는다(물은 그림 속 낭떠러지 끝에서 멈춘다)
public final class WaterCut {

	private static final int SIZE = DungeonTilemap.SIZE;
	//텍스처 하나에 잘라 낸 칸을 이만큼까지 담는다. 넘치면 자르지 않고 원래 칸을 그린다(물 위에 마른 바닥이 보인다)
	private static final int CAPACITY = 512;

	private static final HashMap<Object, WaterCut> cache = new HashMap<>();
	private static final HashMap<String, boolean[][]> lands = new HashMap<>();

	public final Pixmap atlas;
	private final int cols;
	private final int first;
	private final Pixmap over;
	private final int frameRows;
	//그린 낭떠러지 픽셀(덧그림 텍스처 좌표). 남기지 않으면 null
	private final boolean[] chasm;
	//덧그림 칸마다: 물가가 아니어도 물 위에 남는 픽셀이 있는지, 물 위 장면이 칸에 무엇이라도 그리는지.
	//남는 것이 없으면 자리를 잡지 않고, 장면이 없으면 장면마다 따로 잡지 않는다
	private final boolean[] keeps;
	private final boolean[] animated;
	private final HashMap<String, Integer> slots = new HashMap<>();
	private boolean dirty;

	//텍스처 캐시가 비워지면 그림도 함께 버려지므로 다시 만든다.
	//over: 덧그림 텍스처와 가로 폭, 칸 자리가 같은 물 위 판(없으면 null). frameRows 줄마다 장면이 하나씩 이어진다(첫 frameRows 줄은 남길 픽셀)
	public static WaterCut of( Object texture, Object over, int frameRows, boolean keepsChasm ) {
		Object key = texture + "|" + over + "|" + keepsChasm;
		WaterCut cut = cache.get( key );
		if (cut == null || !TextureCache.contains( cut.atlas )) {
			cut = new WaterCut( texture, over, frameRows, keepsChasm );
			TextureCache.get( cut.atlas );
			cache.put( key, cut );
		}
		return cut;
	}

	private WaterCut( Object texture, Object over, int frameRows, boolean keepsChasm ) {
		this.over = over == null ? null : TextureCache.get( over ).bitmap;
		this.frameRows = frameRows;
		Pixmap source = TextureCache.get( texture ).bitmap;
		chasm = keepsChasm ? drawnChasm( source ) : null;
		cols = source.getWidth() / SIZE;
		int rows = source.getHeight() / SIZE;
		first = rows * cols;
		atlas = new Pixmap( source.getWidth(), (rows + (CAPACITY + cols - 1) / cols) * SIZE, Pixmap.Format.RGBA8888 );
		atlas.setBlending( Pixmap.Blending.None );
		atlas.drawPixmap( source, 0, 0 );
		keeps = new boolean[first];
		animated = new boolean[first];
		for (int art = 0; art < first; art++) {
			int ax = (art % cols) * SIZE, ay = (art / cols) * SIZE;
			for (int i = 0; i < SIZE * SIZE; i++) {
				int x = ax + i % SIZE, y = ay + i / SIZE;
				if (opaque( x, y ) || chasm != null && chasm[x + y * source.getWidth()]) keeps[art] = true;
				for (int fy = y + frameRows * SIZE; this.over != null && fy < this.over.getHeight(); fy += frameRows * SIZE) {
					if (opaque( x, fy )) animated[art] = true;
				}
			}
			if (animated[art]) keeps[art] = true;
		}
	}

	//물이 고인 칸이 아니면 art 그대로, 남길 것이 없는 물 칸이면 -1, 아니면 잘라 낸 칸. frame은 물 위 판의 장면(0부터)
	public int shown( int cell, int art, int frame ) {
		if (art < 0 || art >= first || Dungeon.level.map[cell] != Terrain.WATER) return art;
		int bits = DungeonTerrainTilemap.shoreBits( cell );
		if (bits == 0 && !keeps[art]) return -1;
		if (!animated[art]) frame = 0;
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
				boolean kept = land != null && land[x + y * SIZE] || opaque( ax + x, ay + y )
						|| chasm != null && chasm[ax + x + (ay + y) * atlas.getWidth()];
				int color = kept ? atlas.getPixel( ax + x, ay + y ) : 0;
				if (over != null && opaque( ax + x, fy + y )) color = over.getPixel( ax + x, fy + y );
				atlas.drawPixel( sx + x, sy + y, color );
			}
		}
	}

	//불투명한 순수 검정이 4방향으로 이어진 덩어리 중 두 줄(32픽셀)보다 큰 것. 철판 홈 같은 작은 검정 무늬는 빠진다
	private static boolean[] drawnChasm( Pixmap source ) {
		int w = source.getWidth(), h = source.getHeight();
		boolean[] black = new boolean[w * h];
		for (int i = 0; i < black.length; i++) {
			black[i] = source.getPixel( i % w, i / w ) == 0x000000FF;
		}
		boolean[] result = new boolean[w * h];
		boolean[] seen = new boolean[w * h];
		int[] stack = new int[w * h];
		int[] lump = new int[w * h];
		for (int start = 0; start < black.length; start++) {
			if (!black[start] || seen[start]) continue;
			int top = 0, size = 0;
			stack[top++] = start;
			seen[start] = true;
			while (top > 0) {
				int p = stack[--top];
				lump[size++] = p;
				int x = p % w;
				int[] next = { x > 0 ? p - 1 : -1, x < w - 1 ? p + 1 : -1, p - w, p + w };
				for (int n : next) {
					if (n >= 0 && n < black.length && black[n] && !seen[n]) {
						seen[n] = true;
						stack[top++] = n;
					}
				}
			}
			if (size > SIZE * 2) {
				for (int i = 0; i < size; i++) result[lump[i]] = true;
			}
		}
		return result;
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
