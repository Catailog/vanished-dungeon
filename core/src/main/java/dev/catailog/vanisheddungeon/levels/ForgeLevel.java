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
import dev.catailog.vanisheddungeon.levels.rooms.Room;
import dev.catailog.vanisheddungeon.levels.rooms.special.DemonSpawnerRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.ChasmRingRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.ClassroomRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.HeatTreatmentRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.LavaGeyserRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.SmallFoundryRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.StandardRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.StorehouseRoom;

import java.util.ArrayList;

public class ForgeLevel extends HallsLevel {

	@SuppressWarnings("unchecked")
	public static final Class<? extends StandardRoom>[] FORGE_ROOMS = new Class[]{
			LavaGeyserRoom.class, StorehouseRoom.class, SmallFoundryRoom.class,
			HeatTreatmentRoom.class, ClassroomRoom.class, ChasmRingRoom.class
	};

	private static final float[] FORGE_CHANCES = {1, 1, 1, 1, 1, 1};

	{
		viewDistance = defaultViewDistance();
	}

	//용광로의 문은 철문이라 타지 않음
	@Override
	protected boolean flamableTerrain( int terrain ) {
		return terrain != Terrain.DOOR && terrain != Terrain.OPEN_DOOR && super.flamableTerrain( terrain );
	}

	@Override
	public boolean hasColdLava() {
		return true;
	}

	@Override
	protected ArrayList<Class<? extends Mob>> mobRotation() {
		return MobSpawner.getFurnaceMobRotation( Dungeon.depth );
	}

	@Override
	protected ArrayList<Room> initRooms() {
		ArrayList<Room> rooms = super.initRooms();
		rooms.removeIf( r -> r instanceof DemonSpawnerRoom );
		return rooms;
	}

	@Override
	protected StandardRoom createStandardRoom() {
		return StandardRoom.createRoom( FORGE_ROOMS, FORGE_CHANCES );
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_FORGE;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_FORGE;
	}

	@Override
	public String realWaterTex() {
		return Assets.Environment.WATER_PRISON;
	}

	@Override
	public String featuresTex() {
		return Assets.Environment.TERRAIN_FEATURES_FORGE;
	}

	@Override
	public String raisedTerrainTex() {
		return Assets.Environment.RAISED_TERRAIN_FORGE;
	}
}
