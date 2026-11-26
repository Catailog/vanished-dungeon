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
import dev.catailog.vanisheddungeon.levels.CavesLevel;
import dev.catailog.vanisheddungeon.levels.rooms.quest.GemcutterRoom;
import dev.catailog.vanisheddungeon.messages.Messages;
import com.badlogic.gdx.graphics.Pixmap;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;

import java.util.ArrayDeque;

//덧그림이 투명하게 비워 둔 자리 밑에 지형 층이 깔 바닥(공방 물건 칸). 그 칸 지형은 막힌 칸이라 원래 맨바닥이나 물만 깔리지만,
//칸 가장자리와 이어진 투명한 자리에는 정해 둔 바닥을 그리고, 물을 담은 칸은 테에 둘러싸인 안쪽만 비워 밑에 깔린 물 층이 비치게 한다
public final class CustomGrounds {

	private static final int SIZE = DungeonTilemap.SIZE;

	public static final int TROUGH = 18, TOOL = 7;

	//덧그림 칸(텍스처, 칸 번호)과 그 밑에 깔 그림(그 칸에 기록된 바닥이면 -1, 아니면 같은 텍스처의 칸), 물을 담는지
	private static final Object[] TEXTURES = { Assets.Environment.CAVES_QUEST, Assets.Environment.QUARTZ_QUEST, Assets.Environment.QUARTZ_QUEST };
	private static final int[] ART = { TROUGH, TROUGH, TOOL };
	private static final int[] GROUNDS = { -1, GemcutterRoom.PLATE, GemcutterRoom.PLATE };
	private static final boolean[] WATER = { true, true, false };

	static final int CELLS = TEXTURES.length * WaterShores.LANDS.length;

	private final int first;

	CustomGrounds( int[] tiles, SheetPixels out, int first ) {
		this.first = first;
		int lands = WaterShores.LANDS.length;
		for (int g = 0; g < TEXTURES.length; g++) {
			Pixmap sheet = TextureCache.get( TEXTURES[g] ).bitmap;
			boolean[] water = WATER[g] ? water( sheet, ART[g] ) : new boolean[SIZE * SIZE];
			for (int l = 0; l < lands; l++) {
				int slot = first + g * lands + l;
				for (int y = 0; y < SIZE; y++) {
					for (int x = 0; x < SIZE; x++) {
						int ground = GROUNDS[g] < 0 ? SheetPixels.at( tiles, out.cols, WaterShores.LANDS[l], x, y ) | 0xFF
								: pixel( sheet, GROUNDS[g], x, y );
						out.put( slot, x, y, water[x + y * SIZE] ? 0 : ground );
					}
				}
			}
		}
	}

	private static int pixel( Pixmap sheet, int cell, int x, int y ) {
		int cols = sheet.getWidth() / SIZE;
		return sheet.getPixel( (cell % cols) * SIZE + x, (cell / cols) * SIZE + y );
	}

	//투명한 픽셀 중 칸 가장자리에서 투명한 픽셀로 이어 닿지 않는 것
	private static boolean[] water( Pixmap sheet, int cell ) {
		int cols = sheet.getWidth() / SIZE;
		int ox = (cell % cols) * SIZE, oy = (cell / cols) * SIZE;
		boolean[] clear = new boolean[SIZE * SIZE];
		for (int i = 0; i < clear.length; i++) {
			clear[i] = (sheet.getPixel( ox + i % SIZE, oy + i / SIZE ) & 0xFF) == 0;
		}
		boolean[] outside = new boolean[SIZE * SIZE];
		ArrayDeque<Integer> open = new ArrayDeque<>();
		for (int i = 0; i < clear.length; i++) {
			int x = i % SIZE, y = i / SIZE;
			if (clear[i] && (x == 0 || y == 0 || x == SIZE - 1 || y == SIZE - 1)) {
				outside[i] = true;
				open.add( i );
			}
		}
		while (!open.isEmpty()) {
			int i = open.poll();
			int x = i % SIZE, y = i / SIZE;
			int[] next = { x > 0 ? i - 1 : -1, x < SIZE - 1 ? i + 1 : -1, y > 0 ? i - SIZE : -1, y < SIZE - 1 ? i + SIZE : -1 };
			for (int n : next) {
				if (n >= 0 && clear[n] && !outside[n]) {
					outside[n] = true;
					open.add( n );
				}
			}
		}
		boolean[] water = new boolean[SIZE * SIZE];
		for (int i = 0; i < water.length; i++) water[i] = clear[i] && !outside[i];
		return water;
	}

	public static int of( Object texture, int cell ) {
		for (int g = 0; g < TEXTURES.length; g++) {
			if (ART[g] == cell && TEXTURES[g].equals( texture )) return g;
		}
		return -1;
	}

	//그 칸에 기록된 바닥 대신 정해 둔 그림을 까는지
	public static boolean ownGround( int ground ) {
		return GROUNDS[ground] >= 0;
	}

	//정해 둔 그림은 공방 판이고, 석영 동굴 것도 동굴 특수 바닥과 같은 금속판이다
	public static String name( int ground ) {
		return Messages.get( CavesLevel.class, "special_floor_name" );
	}

	public static String desc( int ground ) {
		return Messages.get( CavesLevel.class, "special_floor_desc" );
	}

	//덧그림 칸 ground 밑에 바닥 그림 base를 깐 칸. 기록된 바닥을 깔 칸에서 base가 물가 칸과 같은 바닥 목록에 없으면 물만 깐다
	public int visual( int ground, int base ) {
		int lands = WaterShores.LANDS.length;
		if (ownGround( ground )) return first + ground * lands;
		for (int l = 0; l < lands; l++) {
			if (WaterShores.LANDS[l] == base) return first + ground * lands + l;
		}
		return DungeonTileSheet.WATER;
	}
}
