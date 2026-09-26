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
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;

//용광로에서 마르는 진짜 물 칸에 표시를 함. 부피는 의미 없고 아무것도 그리지 않음.
//표시된 칸은 사라질 물이고, 표시 없는 물 칸은 식은 용암임.
//몇 턴마다 물 아닌 것과 닿은 물 칸이 증발해서 웅덩이가 가장자리부터 줄어듦.
//식은 용암은 표시되지 않고 그대로 남음
public class Evaporation extends Blob {

	private static final int FIRST_DEPTH = 21;
	private static final int LAST_DEPTH = 24;

	private static final int TURNS_PER_STEP = 3;

	private int turns = 0;

	public static boolean appliesHere() {
		return Dungeon.depth >= FIRST_DEPTH && Dungeon.depth <= LAST_DEPTH;
	}

	public static boolean isColdLava( int cell ) {
		return Dungeon.level.water[cell] && Blob.volumeAt( cell, Evaporation.class ) == 0;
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
			GameScene.add( Blob.seed( cell, 1, Evaporation.class, level ) );
		}
	}

	private static final String TURNS = "turns";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( TURNS, turns );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		turns = bundle.getInt( TURNS );
	}

	private boolean isOuter( int cell ) {
		for (int n : PathFinder.NEIGHBOURS8) {
			int c = cell + n;
			if (Dungeon.level.insideMap( c ) && Dungeon.level.map[c] != Terrain.WATER) {
				return true;
			}
		}
		return false;
	}

	@Override
	protected void evolve() {
		Level level = Dungeon.level;

		boolean dry = ++turns >= TURNS_PER_STEP;
		if (dry) turns = 0;

		//변경 전에 미리 정해서 가장자리 전체가 같은 순간에 사라짐
		boolean[] evaporating = new boolean[level.length()];
		for (int cell = 0; cell < level.length(); cell++) {
			if (cur[cell] > 0) {
				if (level.map[cell] != Terrain.WATER) {
					off[cell] = 0;
				} else if (dry && isOuter( cell )) {
					evaporating[cell] = true;
					off[cell] = 0;
				} else {
					off[cell] = cur[cell];
					volume += cur[cell];
				}
			} else {
				off[cell] = 0;
			}
		}

		for (int cell = 0; cell < evaporating.length; cell++) {
			if (evaporating[cell]) {
				Level.set( cell, Terrain.EMPTY, level );
				GameScene.updateMap( cell );
				if (level.heroFOV[cell]) {
					CellEmitter.get( cell ).burst( Speck.factory( Speck.SMOKE ), 3 );
				}
			}
		}
	}

}
