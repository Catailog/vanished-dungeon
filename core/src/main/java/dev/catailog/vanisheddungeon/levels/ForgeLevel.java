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
import dev.catailog.vanisheddungeon.levels.rooms.standard.ChasmRingRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.ClassroomRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.HeatTreatmentRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.LavaGeyserRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.SmallFoundryRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.StandardRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.StorehouseRoom;
import dev.catailog.vanisheddungeon.messages.Messages;

import java.util.ArrayList;

public class ForgeLevel extends HallsLevel {

	@SuppressWarnings("unchecked")
	public static final Class<? extends StandardRoom>[] FORGE_ROOMS = new Class[]{
			LavaGeyserRoom.class, StorehouseRoom.class, SmallFoundryRoom.class,
			HeatTreatmentRoom.class, ClassroomRoom.class, ChasmRingRoom.class
	};

	private static final float[] FORGE_CHANCES = {1, 1, 1, 1, 1, 1};

	@Override
	protected ArrayList<Class<? extends Mob>> mobRotation() {
		return MobSpawner.getFurnaceMobRotation( Dungeon.depth );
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
	public String featuresTex() {
		return Assets.Environment.TERRAIN_FEATURES_FORGE;
	}

	@Override
	public String tileName( int tile ) {
		switch (tile) {
			case Terrain.GRASS:
				return Messages.get(ForgeLevel.class, "grass_name");
			case Terrain.HIGH_GRASS:
				return Messages.get(ForgeLevel.class, "high_grass_name");
			case Terrain.STATUE:
				return Messages.get(ForgeLevel.class, "statue_name");
			case Terrain.STATUE_SP:
				return Messages.get(ForgeLevel.class, "statue_sp_name");
			case Terrain.REGION_DECO:
				return Messages.get(ForgeLevel.class, "region_deco_name");
			case Terrain.REGION_DECO_ALT:
				return Messages.get(ForgeLevel.class, "region_deco_alt_name");
			default:
				return super.tileName( tile );
		}
	}

	@Override
	public String tileDesc( int tile ) {
		switch (tile) {
			case Terrain.STATUE:
				return Messages.get(ForgeLevel.class, "statue_desc");
			case Terrain.STATUE_SP:
				return Messages.get(ForgeLevel.class, "statue_sp_desc");
			case Terrain.WALL_DECO:
				return Messages.get(ForgeLevel.class, "wall_deco_desc");
			case Terrain.REGION_DECO:
				return Messages.get(ForgeLevel.class, "region_deco_desc");
			case Terrain.REGION_DECO_ALT:
				return Messages.get(ForgeLevel.class, "region_deco_alt_desc");
			default:
				return super.tileDesc( tile );
		}
	}
}
