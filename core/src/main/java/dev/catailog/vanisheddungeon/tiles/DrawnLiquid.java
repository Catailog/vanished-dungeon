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
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.actors.blobs.Evaporation;
import dev.catailog.vanisheddungeon.levels.Terrain;

//칸에 그려지는 액체. 물 위에 선 장애물 칸도 밑의 액체로 친다.
//Evaporation의 isMoltenDross와 isRealWater는 몸이 잠기는 물 칸만 보는 규칙이라 그림에는 쓰지 않는다
public enum DrawnLiquid {

	NONE,
	//그 층의 물 그림(용광로에서는 쇳물 찌꺼기)
	COMMON,
	COOLANT;

	public static DrawnLiquid at( int cell ) {
		if (cell < 0 || cell >= Dungeon.level.length() || !Dungeon.level.wet( cell )) return NONE;
		return Evaporation.appliesHere() && Blob.volumeAt( cell, Evaporation.class ) > 0 ? COOLANT : COMMON;
	}

	public static boolean differ( int a, int b ) {
		DrawnLiquid first = at( a ), second = at( b );
		return first != NONE && second != NONE && first != second;
	}

	public static DrawnLiquid fallingAt( int cell ) {
		int width = Dungeon.level.width();
		if (cell < width || cell >= Dungeon.level.length()) return NONE;
		if (Dungeon.level.map[cell] != Terrain.CHASM && Dungeon.level.drawnBeneath( cell ) != Terrain.CHASM) return NONE;
		return at( cell - width );
	}

	public static String tex( int cell ) {
		return at( cell ) == COOLANT ? Dungeon.level.realWaterTex() : Dungeon.level.waterTex();
	}

	//그 칸 맨 밑에 비치는 물 그림. 물 층은 물이 없는 칸 밑에도 깔려 있다
	public static Object textureAt( int cell ) {
		return at( cell ) == COOLANT || fallingAt( cell ) == COOLANT ? Dungeon.level.realWaterTex() : Dungeon.level.waterTex();
	}
}
