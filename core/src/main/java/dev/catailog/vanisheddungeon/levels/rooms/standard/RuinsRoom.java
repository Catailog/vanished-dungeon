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

package dev.catailog.vanisheddungeon.levels.rooms.standard;

import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.levels.rooms.Room;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

public class RuinsRoom extends PatchRoom {
	
	@Override
	public float[] sizeCatProbs() {
		return new float[]{4, 2, 1};
	}

	@Override
	public int minWidth() {
		return stairRole() == StairRole.NONE ? super.minWidth() : Math.max(super.minWidth(), 7);
	}

	@Override
	public int minHeight() {
		return stairRole() == StairRole.NONE ? super.minHeight() : Math.max(super.minHeight(), 7);
	}

	@Override
	public boolean canMerge(Level l, Room other, Point p, int mergeTerrain) {
		return true;
	}

	@Override
	protected float fill() {
		//fill scales from ~30% at 4x4, to ~60% at 18x18
		// normal   ~30% to ~40%
		// large    ~40% to ~50%
		// giant    ~50% to ~60%
		int scale = Math.min(width()*height(), 18*18);
		return 0.30f + scale/1024f;
	}

	@Override
	protected int clustering() {
		return 0;
	}

	@Override
	protected boolean ensurePath() {
		return connected.size() > 0;
	}

	@Override
	protected boolean cleanEdges() {
		return true;
	}

	@Override
	public void paint(Level level) {
		Painter.fill( level, this, Terrain.WALL );
		Painter.fill( level, this, 1 , Terrain.EMPTY );
		for (Door door : connected.values()) {
			door.set( Door.Type.REGULAR );
		}
		
		setupPatch(level);
		for (int i = top + 1; i < bottom; i++) {
			for (int j = left + 1; j < right; j++) {
				if (patch[xyToPatchCoords(j, i)]) {

					//isolated bits of wall are turned into rubble
					boolean wall;
					if (i > top+1 && i < bottom-1 && j >left+1 && j<right-1){
						int adjacent = 0;
						if (patch[xyToPatchCoords(j-1, i)]) adjacent++;
						if (patch[xyToPatchCoords(j+1, i)]) adjacent++;
						if (patch[xyToPatchCoords(j, i-1)]) adjacent++;
						if (patch[xyToPatchCoords(j, i+1)]) adjacent++;
						wall = Random.Int(2) < adjacent;
					} else {
						wall = true;
					}

					int cell = i * level.width() + j;
					level.map[cell] = wall ? Terrain.WALL : Terrain.REGION_DECO;
				}
			}
		}

		//잔해가 위아래로 붙으면 겹쳐 보이므로 위 칸을 벽으로 세운다. 아래에서부터 훑어야 셋이 붙을 때 가운데만 벽이 된다
		int w = level.width();
		for (int i = bottom - 1; i > top + 1; i--) {
			for (int j = left + 1; j < right; j++) {
				int cell = i * w + j;
				if (level.map[cell] == Terrain.REGION_DECO && level.map[cell - w] == Terrain.REGION_DECO) {
					level.map[cell - w] = Terrain.WALL;
				}
			}
		}
	}
}
