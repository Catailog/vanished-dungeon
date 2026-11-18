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

	static final int CELLS = LANDS.length * SHORES + FALL_EDGES.length * FALLS.length;

	private final int first;
	private final int fallsFirst;
	private final HashMap<Integer, Integer> lands = new HashMap<>();

	//타일 시트 tiles의 물가 칸을 out의 first번 칸부터 CELLS칸에 그린다
	WaterShores( String tilesTex, int[] tiles, SheetPixels out, int first ) {
		int cols = out.cols;
		this.first = first;
		fallsFirst = first + LANDS.length * SHORES;
		boolean rimmed = rimmed( tilesTex );

		for (int l = 0; l < LANDS.length; l++) {
			int base = LANDS[l];
			lands.put( base, l );
			for (int bits = 1; bits <= SHORES; bits++) {
				int shore = DungeonTileSheet.WATER + bits;
				int slot = first + l * SHORES + bits - 1;
				for (int y = 0; y < SIZE; y++) {
					for (int x = 0; x < SIZE; x++) {
						int c = SheetPixels.at( tiles, cols, shore, x, y );
						if (land( tiles, cols, rimmed, shore, x, y )) {
							c = SheetPixels.at( tiles, cols, base, x, y ) | 0xFF;
						}
						out.put( slot, x, y, c );
					}
				}
			}
		}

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
	}

	//물가 칸(WATER + 땅 비트)과 그 물 칸 밑 바닥 그림으로 지형 층이 그릴 칸. 땅이 없는 물 칸은 그대로다
	public int visual( int shore, int base ) {
		if (shore == DungeonTileSheet.WATER) return shore;
		Integer land = lands.get( base );
		return land == null ? shore : first + land * SHORES + shore - DungeonTileSheet.WATER - 1;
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
