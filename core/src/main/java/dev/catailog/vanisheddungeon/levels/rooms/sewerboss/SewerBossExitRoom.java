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

package dev.catailog.vanisheddungeon.levels.rooms.sewerboss;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.PrisonLevel;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.levels.rooms.Room;
import dev.catailog.vanisheddungeon.levels.rooms.standard.exit.ExitRoom;
import dev.catailog.vanisheddungeon.tiles.CustomTilemap;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.Point;

import java.util.Arrays;

public class SewerBossExitRoom extends ExitRoom {
	
	@Override
	public int minWidth() {
		return Math.max(super.minWidth(), 8);
	}
	
	@Override
	public int minHeight() {
		return Math.max(super.minHeight(), 8);
	}
	
	public void paint(Level level) {
		
		Painter.fill( level, this, Terrain.WALL );
		Painter.fill( level, this, 1, Terrain.EMPTY );
		
		for (Room.Door door : connected.values()) {
			door.set( Room.Door.Type.REGULAR );
		}
		
		Point c = center();
		
		Painter.fill( level, c.x-1, c.y-1, 3, 2, Terrain.WALL );
		Painter.fill( level, c.x-1, c.y+1, 3, 1, Terrain.EMPTY_SP );
		
		int exitCell = level.pointToCell(c);
		Painter.set( level, exitCell, Terrain.LOCKED_EXIT );
		LevelTransition exit = new LevelTransition(level, exitCell, LevelTransition.Type.REGULAR_EXIT);
		exit.top--;
		exit.left--;
		exit.right++;
		level.transitions.add(exit);
		
		CustomTilemap vis = new SewerExit();
		vis.pos(c.x-1, c.y);
		level.customTiles.add(vis);
		
		vis = new SewerExitOverhang();
		vis.pos(c.x-1, c.y-2);
		level.customWalls.add(vis);
		
	}
	
	//보스와 싸우는 동안에는 구멍이 벽이 되고 그 그림도 사라진다(SewerBossLevel.seal())
	private static int[] shown( Level level, int cell, int[] layout ) {
		int[] tiles = layout.clone();
		if (level.map[cell] == Terrain.WALL) Arrays.fill( tiles, -1 );
		return tiles;
	}

	public static class SewerExit extends CustomTilemap {
		
		{
			texture = Assets.Environment.SEWER_BOSS;
			
			tileW = 3;
			tileH = 3;
		}

		@Override
		protected boolean cutsForWater() {
			return true;
		}
		
		//윗줄은 출구 양옆 벽면. 벽 층에 두면 바로 아래 칸의 영웅과 효과를 덮는다. 맨 아랫줄(쇠창살 그늘)은 그리지 않는다
		private static final int[] layout = new int[]{
				21, -1, 22,
				23, 23, 23,
				-1, -1, -1
		};

		@Override
		protected int[] artTiles( Level level ) {
			return shown( level, tileX + 1 + tileY * level.width(), layout );
		}

		@Override
		public Image image(int tileX, int tileY) {
			if (artTiles( Dungeon.level )[tileX + tileY * tileW] < 0){
				return null;
			}
			return super.image(tileX, tileY);
		}

		@Override
		protected Object borrowedSheet() {
			return Assets.Environment.TILES_PRISON;
		}

		@Override
		protected Class<?> borrowedText() {
			return PrisonLevel.class;
		}
	}
	
	public static class SewerExitOverhang extends CustomTilemap {
		
		{
			texture = Assets.Environment.SEWER_BOSS;
			
			tileW = 3;
			tileH = 3;
		}

		//가운데 아랫줄은 출구 칸의 문틀(상인방과 문기둥), 그 위는 문 바로 위 벽 칸의 검정. 영웅 위에 그려 영웅이 문 안에 선 것처럼 보인다
		//(영웅은 원근으로 올려 그려져 머리가 위 칸으로 넘어간다)
		private static final int[] layout = new int[]{
				16, 17, 18,
				19, 26, 20,
				-1, 25, -1
		};

		//출구 칸 줄이 없던 세이브
		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			tileH = layout.length / tileW;
		}
		
		@Override
		protected int[] artTiles( Level level ) {
			return shown( level, tileX + 1 + (tileY + 2) * level.width(), layout );
		}
		
		@Override
		public Image image(int tileX, int tileY) {
			return null;
		}
	}
}
