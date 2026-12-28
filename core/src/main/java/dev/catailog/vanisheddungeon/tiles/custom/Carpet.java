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

package dev.catailog.vanisheddungeon.tiles.custom;

import dev.catailog.vanisheddungeon.ui.CellIcon;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.tiles.CustomTilemap;
import com.watabou.utils.Bundle;
import com.watabou.utils.SparseArray;

public class Carpet extends CustomTilemap {

	{
		texture = Assets.Environment.CARPET;
	}

	protected SparseArray<Integer> tileOverrides = new SparseArray<>();

	public static final int SKIP = -1;
	//first 80 tiles are regular carpet and stiching, so we start customs at 80
	public static final int CITY_STATUE = 80;
	public static final int CITY_PEDESTAL = 81;
	public static final int CITY_ENTRANCE = 82;
	public static final int CITY_STATUE_TR = 83;
	public static final int CITY_STATUE_BR = 84;
	public static final int CITY_STATUE_TL = 85;
	public static final int CITY_STATUE_BL = 86;
	public static final int CITY_PEDESTAL_TR = 87;
	public static final int CITY_PEDESTAL_TL = 88;

	//specify a tile (in carpet coordinates) to override. 0,0 is top-left
	public void overrideTile(int x, int y, int override){
		tileOverrides.put(x + tileW*y, override);
	}

	//specify a tile (int level coords) to override
	public void overrideTile(Level level, int x, int y, int override){
		x -= tileX;
		y -= tileY;
		tileOverrides.put(x + tileW*y, override);
	}

	//specify a tile (in level map index) to override
	public void overrideTile(int tile, Level level, int override){
		int x = tile % level.width() - tileX;
		int y = tile / level.width() - tileY;
		tileOverrides.put(x + tileW*y, override);
	}

	public static final int NOT_LAID = -2;
	//불탄 자리 칸: BURNT + 불탄 자리 안 번호. 카펫 층이 원작 금고 입구 그림의 불탄 카펫 칸으로 그린다
	public static final int BURNT = 1000;

	//계단은 카펫 위에 놓지 않는다
	public static boolean covers(Level level, int cell){
		return top(level, cell) != null;
	}

	//칸을 덮은 카펫 중 맨 위(나중에 깐 것)
	public static Carpet top(Level level, int cell){
		Carpet found = null;
		for (CustomTilemap tiles : level.customTiles){
			if (tiles instanceof Carpet && ((Carpet) tiles).laidOn(level, cell)){
				found = (Carpet) tiles;
			}
		}
		return found;
	}

	private boolean laidOn(Level level, int cell){
		int x = cell % level.width() - tileX, y = cell / level.width() - tileY;
		return x >= 0 && y >= 0 && x < tileW && y < tileH;
	}

	//이 카펫이 그 칸에 그리는 칸. 덧그림(석상, 받침대, 계단, 빈 칸)이 있으면 그것이고, 아니면 사각형 가장자리에 맞춘 카펫 칸이다.
	//석상이나 받침대가 그려진 칸은 그 장애물이 부서지면 카펫 칸으로 돌아간다
	public int carpetTile(Level level, int cell){
		if (!laidOn(level, cell)) return NOT_LAID;
		int x = cell % level.width() - tileX, y = cell / level.width() - tileY;
		Integer override = tileOverrides.get(x + tileW*y);
		//받침대는 지역 장식 장애물이 제 그림으로 서므로 카펫에는 그리지 않는다. 전에 저장한 층에는 남아 있다
		if (override != null && override != CITY_PEDESTAL && (!obstacleArt(override) || Level.obstacle(level.map[cell]))) return override;
		return plainTile(x, y);
	}

	protected int plainTile(int x, int y){
		int tile = baseTile();
		if (y == 0) tile += 1;
		if (x == tileW - 1) tile += 2;
		if (y == tileH - 1) tile += 4;
		if (x == 0) tile += 8;
		return tile;
	}

	private static boolean obstacleArt(int override){
		return override == CITY_STATUE
				|| (override >= CITY_STATUE_TR && override <= CITY_PEDESTAL_TL);
	}

	//이 층 카펫의 가장자리 없는 칸. 가장자리 비트(위 1, 오른쪽 2, 아래 4, 왼쪽 8)를 더하면 가장자리 칸이다
	public static int baseTile(){
		return 16 * Dungeon.level.carpetRegion();
	}

	//덧그림이 아닌 카펫 칸(가장자리 칸 포함)
	public static boolean plain(int tile){
		return tile >= baseTile() && tile < baseTile() + 16;
	}

	@Override
	public boolean inCarpetLayer() {
		return true;
	}

	@Override
	public boolean allowWater(int tileX, int tileY) {
		return true;
	}

	//카펫은 덧그림이 아니라 카펫 층이 그리므로 덧그림 그림이 없다. 조사 창은 카펫 층에서 카펫 줄을 따로 만든다
	@Override
	public int floorIcon( int tileX, int tileY ) {
		return CellIcon.CARPET;
	}

	@Override
	public String name(int tileX, int tileY) {
		return Messages.get(Carpet.class, "name");
	}

	@Override
	public String desc(int tileX, int tileY) {
		return Messages.get(Carpet.class, "desc");
	}

	public static final String OVERRIDES_KEYS = "overrides_keys";
	public static final String OVERRIDES_VALUES = "overrides_values";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		int[] keys = tileOverrides.keyArray();
		int[] values = new int[keys.length];
		for (int i = 0; i < keys.length; i++){
			values[i] = tileOverrides.get(keys[i]);
		}
		bundle.put(OVERRIDES_KEYS, keys);
		bundle.put(OVERRIDES_VALUES, values);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		tileOverrides.clear();
		int[] keys = bundle.getIntArray(OVERRIDES_KEYS);
		int[] values = bundle.getIntArray(OVERRIDES_VALUES);
		for (int i = 0; i < keys.length; i++){
			tileOverrides.put(keys[i], values[i]);
		}
	}
}
