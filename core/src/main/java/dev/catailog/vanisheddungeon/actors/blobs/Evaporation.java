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

package dev.catailog.vanisheddungeon.actors.blobs;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import com.watabou.utils.PathFinder;

//용광로에서 마르는 진짜 물 칸에 표시를 함. 칸의 값은 증발까지 남은 턴임.
//표시된 칸은 사라질 물이고, 표시 없는 물 칸은 식은 용암임.
//가장자리 칸은 가장자리가 된 때부터 TURNS_PER_STEP턴 뒤에 증발함. 한 웅덩이의 가장자리는
//같은 턴에 가장자리가 되므로 한꺼번에 사라지고, 안쪽은 드러날 때까지 기다림
public class Evaporation extends Blob {

	private static final int TURNS_PER_STEP = 3;

	public static boolean appliesHere() {
		return Dungeon.level != null && Dungeon.level.hasColdLava();
	}

	public static boolean isColdLava( int cell ) {
		return appliesHere() && Dungeon.level.water[cell] && Blob.volumeAt( cell, Evaporation.class ) == 0;
	}

	public static boolean isRealWater( int cell ) {
		return appliesHere() && Dungeon.level.water[cell] && Blob.volumeAt( cell, Evaporation.class ) > 0;
	}

	public static boolean[] coldLava() {
		boolean[] result = new boolean[Dungeon.level.length()];
		for (int cell = 0; cell < result.length; cell++) {
			result[cell] = isColdLava( cell );
		}
		return result;
	}

	public static void track( Level level, int cell ) {
		if (!appliesHere()) return;

		Evaporation evaporation = (Evaporation) level.blobs.get( Evaporation.class );
		if (evaporation == null || evaporation.volume == 0 || evaporation.cur[cell] == 0) {
			GameScene.add( Blob.seed( cell, TURNS_PER_STEP, Evaporation.class, level ) );
		}
	}

	//차가운 용암도 물 칸이지만 마르지 않으므로 바깥으로 친다. 아니면 차가운 용암에 둘러싸인 물은 영영 남음
	private boolean isOuter( int cell ) {
		for (int n : PathFinder.NEIGHBOURS8) {
			int c = cell + n;
			if (Dungeon.level.insideMap( c ) && (cur[c] <= 0 || !Dungeon.level.wet( c ))) {
				return true;
			}
		}
		return false;
	}

	@Override
	protected void evolve() {
		Level level = Dungeon.level;

		//변경 전에 미리 정해서 가장자리 전체가 같은 순간에 사라짐
		boolean[] evaporating = new boolean[level.length()];
		for (int cell = 0; cell < level.length(); cell++) {
			off[cell] = 0;
			if (cur[cell] <= 0 || !level.wet( cell )) {
				continue;
			}
			int left = isOuter( cell ) ? cur[cell] - 1 : TURNS_PER_STEP;
			if (left <= 0) {
				evaporating[cell] = true;
			} else {
				off[cell] = left;
				volume += left;
			}
		}

		for (int cell = 0; cell < evaporating.length; cell++) {
			if (evaporating[cell]) {
				level.dryWater( cell );
				GameScene.updateMap( cell );
				if (level.heroFOV[cell]) {
					CellEmitter.get( cell ).burst( Speck.factory( Speck.STEAM ), 10 );
				}
			}
		}
	}

}
