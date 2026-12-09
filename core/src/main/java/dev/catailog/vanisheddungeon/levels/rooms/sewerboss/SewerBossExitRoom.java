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
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.levels.rooms.Room;
import dev.catailog.vanisheddungeon.levels.rooms.standard.exit.ExitRoom;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.tiles.CustomTilemap;
import dev.catailog.vanisheddungeon.tiles.DungeonTerrainTilemap;
import com.watabou.noosa.Image;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Point;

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
		
		//윗줄은 출구 양옆 벽면. 벽 층에 두면 바로 아래 칸의 영웅과 효과를 덮는다
		private static final int[] layout = new int[]{
				21, -1, 22,
				23, 23, 23,
				24, 24, 24
		};

		@Override
		protected int[] artTiles( Level level ) {
			return layout;
		}

		@Override
		public Image image(int tileX, int tileY) {
			if ((tileX == 1 && tileY == 0) || tileY == 2){
				return null;
			}
			return super.image(tileX, tileY);
		}
		@Override
		public String name(int tileX, int tileY) {
			if (tileY == 0 && tileX == 1) return Dungeon.level.cellName(exitCell(this, 0));
			return tileY == 1 ? Messages.get(this, "grate_name") : super.name(tileX, tileY);
		}

		@Override
		public String desc(int tileX, int tileY) {
			if (tileY == 0 && tileX == 1) return Dungeon.level.cellDesc(exitCell(this, 0));
			return tileY == 1 ? Messages.get(this, "grate_desc") : super.desc(tileX, tileY);
		}

		@Override
		public boolean examines(int tileX, int tileY) {
			return tileY == 0;
		}

		@Override
		public Image whole(int tileX, int tileY) {
			return tileY == 0 ? facade(exitCell(this, 0)) : null;
		}
	}

	private static int exitCell(CustomTilemap tiles, int rowsAbove) {
		return tiles.tileX + 1 + (tiles.tileY + rowsAbove) * Dungeon.level.width();
	}

	//출구 문간 전체: 상인방 줄, 검은 문간 줄, 횃불 아치와 쇠창살 줄. 상인방 줄은 그 칸 바닥을 빼고 벽 그림만
	private static Image facade(int exitCell) {
		int w = Dungeon.level.width();
		return DungeonTerrainTilemap.drawnArea(exitCell % w - 1, exitCell / w - 2, 3, 3, 1);
	}
	
	public static class SewerExitOverhang extends CustomTilemap {
		
		{
			texture = Assets.Environment.SEWER_BOSS;
			
			tileW = 3;
			tileH = 2;
		}

		private static final int[] layout = new int[]{
				16, 17, 18,
				19, -1, 20
		};
		
		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			v.map(layout, 3);
			return v;
		}
		
		@Override
		public Image image(int tileX, int tileY) {
			return null;
		}

		//문간 윗줄: 양옆은 큰 돌벽, 가운데 검은 칸은 막힌 계단의 문간 안쪽
		@Override
		public boolean examines(int tileX, int tileY) {
			return tileY == 1;
		}

		@Override
		public String name(int tileX, int tileY) {
			return tileX == 1 ? Dungeon.level.cellName(exitCell(this, 2)) : super.name(tileX, tileY);
		}

		@Override
		public String desc(int tileX, int tileY) {
			return tileX == 1 ? Dungeon.level.cellDesc(exitCell(this, 2)) : super.desc(tileX, tileY);
		}

		@Override
		public Image whole(int tileX, int tileY) {
			return facade(exitCell(this, 2));
		}
	}
}
