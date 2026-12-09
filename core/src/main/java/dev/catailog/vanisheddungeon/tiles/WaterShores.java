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
import com.badlogic.gdx.graphics.Pixmap;
import com.watabou.gltextures.TextureCache;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;

//물은 어느 바닥 위에나 고인다. 물가 칸의 땅 픽셀을 그 물 칸 밑 바닥 그림의 같은 자리 픽셀로 바꿔 그린다.
//낭떠러지로 떨어지는 물 옆의 땅도 같다: 시트는 일반 바닥의 낭떠러지 가장자리로 그려 두었으므로 그 픽셀을
//위 물 칸 밑 바닥의 낭떠러지 가장자리 픽셀로 바꾼다.
//반투명 띠와 투명한 물 부분은 시트 그대로라 밑에 깔린 물 층이 비친다
public final class WaterShores {

	private static final int SIZE = DungeonTilemap.SIZE;
	private static final int SHORES = 15;

	//물과 설치물 밑에 깔릴 수 있는 바닥 그림(대체 그림 포함)
	static final int[] LANDS = {
			DungeonTileSheet.FLOOR, DungeonTileSheet.FLOOR_ALT_1, DungeonTileSheet.FLOOR_ALT_2,
			DungeonTileSheet.FLOOR_DECO, DungeonTileSheet.FLOOR_DECO_ALT,
			DungeonTileSheet.MINE_FLOOR_DECO_HEAVY, DungeonTileSheet.MINE_FLOOR_DECO_HEAVY_ALT,
			DungeonTileSheet.FLOOR_SP, DungeonTileSheet.FLOOR_SP_ALT
	};

	//물이 떨어지는 낭떠러지 칸 중 옆에 땅이 있는 것
	private static final int[] FALLS = {
			DungeonTileSheet.CHASM_WATER_SHORE_LEFT, DungeonTileSheet.CHASM_WATER_SHORE_RIGHT,
			DungeonTileSheet.CHASM_WATER_SHORE_LEFT + DungeonTileSheet.CHASM_WATER_SHORE_RIGHT - DungeonTileSheet.CHASM_WATER
	};
	//물 밑 바닥마다의 낭떠러지 가장자리 중 시트가 땅으로 그린 것(CHASM_FLOOR) 말고 다른 것
	private static final int[] FALL_EDGES = { DungeonTileSheet.CHASM_FLOOR_SP };

	//물가 안쪽에 테두리 선을 그린 시트는 바닥과 비슷한 픽셀만 땅이고 선은 남긴다
	private static final HashSet<String> RIMMED = new HashSet<>( Arrays.asList( Assets.Environment.TILES_ALCHEMY ) );
	private static final int RIM_TOLERANCE = 10;
	private static final int[] RIM_FLOORS = { DungeonTileSheet.FLOOR, DungeonTileSheet.FLOOR_ALT_1, DungeonTileSheet.FLOOR_ALT_2 };

	//나란히 떨어지는 두 액체 사이의 땅. 위 물 칸 물가가 아래 끝에서 남기는 폭만큼 바닥의 낭떠러지 가장자리를 세운다
	private static final int[] LIQUID_FALLS = { DungeonTileSheet.CHASM_WATER, DungeonTileSheet.CHASM_COOLANT };
	private static final int[] BETWEEN_EDGES = { DungeonTileSheet.CHASM_FLOOR, DungeonTileSheet.CHASM_FLOOR_SP };
	private static final int BETWEEN_SIDES = 3;
	private static final int BETWEEN_WIDTH = 2;

	static final int CELLS = LANDS.length * SHORES + FALL_EDGES.length * FALLS.length
			+ LIQUID_FALLS.length * BETWEEN_EDGES.length * BETWEEN_SIDES;

	//타일 시트가 이 줄 수보다 길면 그 아래는 층이 따로 쓰는 바닥 칸이다. 칸이 많아 그 위의 물가와 설치물 밑 바닥을 미리 다 그려 두지 않고,
	//(바닥 칸, 얹는 칸)이 처음 쓰일 때 지형 판 끝의 POOL칸에 그린다
	static final int STANDARD_ROWS = 16;
	static final int POOL = 160;

	//냉각수 물가 테를 다른 시트에서 빌려 오는 층이 따로 더 두는 칸
	static final int COOLANT_CELLS = LANDS.length * SHORES;

	private final int first;
	private int coolantFirst = -1;
	private final int fallsFirst;
	private final int betweenFirst;
	private final HashMap<Integer, Integer> lands = new HashMap<>();

	private final int[] tiles;
	private final int cols;
	private final boolean rimmed;
	private final int ownFloors;
	private final int poolFirst;
	private final int pool;
	private final HashMap<Integer, Integer> pooled = new HashMap<>();
	private Pixmap atlas;
	private boolean dirty;
	//칸이 다 차서 비울 때마다 바뀐다. 그 전에 받은 칸 번호는 다른 그림이 되므로 지형 층이 모든 칸을 다시 고른다
	private int generation;

	//타일 시트 tiles의 물가 칸을 out의 first번 칸부터 CELLS칸에 그리고, pool이 0보다 크면 poolFirst번 칸부터 그만큼 비워 둔다
	WaterShores( String tilesTex, int[] tiles, SheetPixels out, int first, int poolFirst, int pool ) {
		int cols = out.cols;
		this.first = first;
		this.tiles = tiles;
		this.cols = cols;
		this.poolFirst = poolFirst;
		this.pool = pool;
		ownFloors = cols * STANDARD_ROWS;
		fallsFirst = first + LANDS.length * SHORES;
		betweenFirst = fallsFirst + FALL_EDGES.length * FALLS.length;
		boolean rimmed = rimmed( tilesTex );
		this.rimmed = rimmed;

		for (int l = 0; l < LANDS.length; l++) lands.put( LANDS[l], l );
		drawShores( tiles, out, first );

		for (int e = 0; e < FALL_EDGES.length; e++) {
			for (int f = 0; f < FALLS.length; f++) {
				int slot = fallsFirst + e * FALLS.length + f;
				for (int y = 0; y < SIZE; y++) {
					for (int x = 0; x < SIZE; x++) {
						int c = SheetPixels.at( tiles, cols, FALLS[f], x, y );
						if (c == SheetPixels.at( tiles, cols, DungeonTileSheet.CHASM_FLOOR, x, y )
								&& c != SheetPixels.at( tiles, cols, DungeonTileSheet.CHASM_WATER, x, y )) {
							c = SheetPixels.at( tiles, cols, FALL_EDGES[e], x, y );
						}
						out.put( slot, x, y, c );
					}
				}
			}
		}

		for (int l = 0; l < LIQUID_FALLS.length; l++) {
			for (int e = 0; e < BETWEEN_EDGES.length; e++) {
				for (int sides = 1; sides <= BETWEEN_SIDES; sides++) {
					int slot = between( l, e, sides );
					for (int y = 0; y < SIZE; y++) {
						for (int x = 0; x < SIZE; x++) {
							boolean land = (sides & 1) != 0 && x < BETWEEN_WIDTH || (sides & 2) != 0 && x >= SIZE - BETWEEN_WIDTH;
							out.put( slot, x, y, SheetPixels.at( tiles, cols, land ? BETWEEN_EDGES[e] : LIQUID_FALLS[l], x, y ) );
						}
					}
				}
			}
		}
	}

	//shoreTiles의 물가 칸에서 땅을 이 층의 바닥으로 바꿔 그린다
	private void drawShores( int[] shoreTiles, SheetPixels out, int from ) {
		for (int l = 0; l < LANDS.length; l++) {
			for (int bits = 1; bits <= SHORES; bits++) {
				int shore = DungeonTileSheet.WATER + bits;
				int slot = from + l * SHORES + bits - 1;
				for (int y = 0; y < SIZE; y++) {
					for (int x = 0; x < SIZE; x++) {
						int c = SheetPixels.at( shoreTiles, cols, shore, x, y );
						if (land( shoreTiles, cols, rimmed, shore, x, y )) {
							c = SheetPixels.at( tiles, cols, LANDS[l], x, y ) | 0xFF;
						}
						out.put( slot, x, y, c );
					}
				}
			}
		}
	}

	void drawCoolant( int[] shoreTiles, SheetPixels out, int from ) {
		coolantFirst = from;
		drawShores( shoreTiles, out, from );
	}

	private int between( int liquid, int edge, int sides ) {
		return betweenFirst + (liquid * BETWEEN_EDGES.length + edge) * BETWEEN_SIDES + sides - 1;
	}

	//왼쪽이나 오른쪽 낭떠러지 칸에 다른 액체가 떨어지는 칸으로 지형 층이 그릴 칸. edge는 위 물 칸 밑 바닥의 낭떠러지 가장자리
	public int fallBeside( boolean coolant, boolean left, boolean right, int edge ) {
		return between( coolant ? 1 : 0, edge == DungeonTileSheet.CHASM_FLOOR_SP ? 1 : 0, (left ? 1 : 0) + (right ? 2 : 0) );
	}

	//물가 칸(WATER + 땅 비트)과 그 물 칸 밑 바닥 그림으로 지형 층이 그릴 칸. 땅이 없는 물 칸은 그대로다
	public int visual( int shore, int base ) {
		return visual( false, shore, base );
	}

	public int visual( boolean coolant, int shore, int base ) {
		if (shore == DungeonTileSheet.WATER) return shore;
		Integer land = lands.get( base );
		if (land != null) return (coolant && coolantFirst >= 0 ? coolantFirst : first) + land * SHORES + shore - DungeonTileSheet.WATER - 1;
		return over( shore, base );
	}

	static boolean isLand( int visual ) {
		for (int land : LANDS) {
			if (land == visual) return true;
		}
		return false;
	}

	//타일 시트 칸 cell의 땅 픽셀을 층이 따로 쓰는 바닥 칸 base의 같은 자리 픽셀로 바꾼 칸. base가 그런 바닥이 아니면 cell 그대로다
	public int over( int cell, int base ) {
		if (pool == 0 || base < ownFloors) return cell;
		int key = base * (tiles.length / (SIZE * SIZE)) + cell;
		Integer slot = pooled.get( key );
		if (slot != null) return slot;
		if (pooled.size() == pool) {
			pooled.clear();
			generation++;
		}
		slot = poolFirst + pooled.size();
		pooled.put( key, slot );
		if (atlas != null) {
			int x0 = (slot % cols) * SIZE, y0 = (slot / cols) * SIZE;
			for (int y = 0; y < SIZE; y++) {
				for (int x = 0; x < SIZE; x++) {
					int c = SheetPixels.at( tiles, cols, cell, x, y );
					if (land( tiles, cols, rimmed, cell, x, y )) c = SheetPixels.at( tiles, cols, base, x, y ) | 0xFF;
					atlas.drawPixel( x0 + x, y0 + y, c );
				}
			}
			dirty = true;
		}
		return slot;
	}

	void attach( Pixmap atlas ) {
		this.atlas = atlas;
		atlas.setBlending( Pixmap.Blending.None );
	}

	public int generation() {
		return generation;
	}

	public void upload() {
		if (!dirty) return;
		dirty = false;
		TextureCache.get( atlas ).bitmap( atlas );
	}

	//물이 떨어지는 낭떠러지 칸과 위 물 칸 밑 바닥의 낭떠러지 가장자리로 지형 층이 그릴 칸
	public int fall( int chasm, int edge ) {
		int f = Arrays.binarySearch( FALLS, chasm );
		int e = -1;
		for (int i = 0; i < FALL_EDGES.length; i++) {
			if (FALL_EDGES[i] == edge) e = i;
		}
		return f < 0 || e < 0 ? chasm : fallsFirst + e * FALLS.length + f;
	}

	//물가 칸 shore의 x, y 픽셀이 땅인지
	static boolean land( int[] tiles, int cols, boolean rimmed, int shore, int x, int y ) {
		int c = SheetPixels.at( tiles, cols, shore, x, y );
		return (c & 0xFF) == 0xFF && (!rimmed || nearFloor( tiles, cols, c, x, y ));
	}

	static boolean rimmed( String tilesTex ) {
		return RIMMED.contains( tilesTex );
	}

	private static boolean nearFloor( int[] tiles, int cols, int c, int x, int y ) {
		for (int floor : RIM_FLOORS) {
			int f = SheetPixels.at( tiles, cols, floor, x, y );
			if (Math.abs( (c >>> 24) - (f >>> 24) ) <= RIM_TOLERANCE
					&& Math.abs( ((c >>> 16) & 0xFF) - ((f >>> 16) & 0xFF) ) <= RIM_TOLERANCE
					&& Math.abs( ((c >>> 8) & 0xFF) - ((f >>> 8) & 0xFF) ) <= RIM_TOLERANCE) {
				return true;
			}
		}
		return false;
	}
}
