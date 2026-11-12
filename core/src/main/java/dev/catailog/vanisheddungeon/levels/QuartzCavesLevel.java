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

package dev.catailog.vanisheddungeon.levels;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.MobSpawner;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.rooms.standard.CaveRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.CavesFissureRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.CirclePitRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.CircleWallRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.CrossroadsRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.CrystalFissureRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.CrystalForestRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.GeodeHallRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.MinerRestRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.RegionDecoBridgeRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.ResonanceRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.StandardRoom;
import dev.catailog.vanisheddungeon.levels.traps.RockfallTrap;
import dev.catailog.vanisheddungeon.messages.Messages;

import java.util.ArrayList;

public class QuartzCavesLevel extends CavesLevel {

	@SuppressWarnings("unchecked")
	public static final Class<? extends StandardRoom>[] QUARTZ_ROOMS = new Class[]{
			CrystalForestRoom.class, GeodeHallRoom.class, CrystalFissureRoom.class,
			CrossroadsRoom.class, ResonanceRoom.class, MinerRestRoom.class
	};

	@SuppressWarnings("unchecked")
	private static final Class<? extends StandardRoom>[] STANDARD_ROOMS = new Class[]{
			CrystalForestRoom.class, GeodeHallRoom.class, CrystalFissureRoom.class,
			CrossroadsRoom.class, ResonanceRoom.class, MinerRestRoom.class,
			CaveRoom.class, RegionDecoBridgeRoom.class, CavesFissureRoom.class, CirclePitRoom.class, CircleWallRoom.class
	};
	private static final float[] STANDARD_CHANCES = {2, 2, 2, 2, 2, 2, 1, 1, 1, 1, 1};

	@Override
	protected StandardRoom createStandardRoom() {
		return StandardRoom.createRoom( STANDARD_ROOMS, STANDARD_CHANCES );
	}

	@Override
	protected StandardRoom createStairRoom() {
		return StandardRoom.createStairRoom( STANDARD_ROOMS, STANDARD_CHANCES );
	}

	@Override
	protected boolean quartz() {
		return true;
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_QUARTZ_CAVES;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_QUARTZ_CAVES;
	}

	@Override
	public String featuresTex() {
		return Assets.Environment.TERRAIN_FEATURES_QUARTZ_CAVES;
	}

	@Override
	public String raisedTerrainTex() {
		return Assets.Environment.RAISED_TERRAIN_QUARTZ_CAVES;
	}

	@Override
	public boolean regionDecoAltStitchesWater() {
		return true;
	}

	@Override
	protected ArrayList<Class<?extends Mob>> mobRotation() {
		return MobSpawner.getMobRotation(Dungeon.depth, MobSpawner.QUARTZ_CAVES_SUBSTITUTES);
	}

	//광부 랜턴 기둥은 폭발에도 버틴다
	@Override
	protected boolean breakableTerrain( int terrain ) {
		return terrain == Terrain.STATUE || terrain == Terrain.REGION_DECO || terrain == Terrain.REGION_DECO_ALT;
	}

	@Override
	protected boolean quartzRegion() {
		return true;
	}

	@Override
	public void shatter( int cell ) {
		int sign = obstacleVariant( cell );
		super.shatter( cell );
		if (sign == SIGN_ROCKFALL) {
			new RockfallTrap().around( 1 ).set( cell ).activate();
		}
	}

	@Override
	protected boolean cavesObstacles() {
		return false;
	}
}
