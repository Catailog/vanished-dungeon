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
import dev.catailog.vanisheddungeon.journal.Document;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.MobSpawner;
import dev.catailog.vanisheddungeon.levels.rooms.standard.ChandelierPassageRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.CollapsedBanquetRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.ConservatoryRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.DressingRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.GardenTerraceRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.GuestRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.ReadingRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.ServantsPassageRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.StandardRoom;

import java.util.ArrayList;

public class ResidenceLevel extends PrisonGroundsLevel {

	public static final Class<? extends StandardRoom>[] RESIDENCE_ROOMS = StandardRoom.withCommonRooms(
			ReadingRoom.class, CollapsedBanquetRoom.class, ConservatoryRoom.class,
			DressingRoom.class, GuestRoom.class, ChandelierPassageRoom.class, ServantsPassageRoom.class,
			GardenTerraceRoom.class );

	private static final float[] RESIDENCE_CHANCES = {5, 4, 4, 5, 5, 5, 4, 4, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1};

	{
		color1 = 0x284a24;
		color2 = 0x467434;
	}

	@Override
	protected Document regionLore() {
		return Document.RESIDENCE_WARDEN;
	}

	@Override
	protected boolean residence() {
		return true;
	}

	@Override
	protected float standardAreaPerSlot() {
		return 46.1f;
	}

	@Override
	protected float loopStretch() {
		return 1.4f;
	}

	@Override
	protected float extraConnectionChance() {
		return 0.5f;
	}

	@Override
	protected int branchPlacements() {
		return 120;
	}

	@Override
	protected float loopCurve() {
		return 0f;
	}

	@Override
	protected float turnChance() {
		return 0.3f;
	}

	@Override
	protected float[] pathTunnelChances() {
		return new float[]{7, 2, 1};
	}

	@Override
	protected float[] branchTunnelChances() {
		return new float[]{5, 2, 0};
	}

	@Override
	protected StandardRoom createStandardRoom() {
		return StandardRoom.createRoom( RESIDENCE_ROOMS, RESIDENCE_CHANCES );
	}

	@Override
	public Class<? extends StandardRoom>[] standardRoomClasses() {
		return RESIDENCE_ROOMS;
	}

	@Override
	protected StandardRoom createStairRoom() {
		return StandardRoom.createStairRoom( RESIDENCE_ROOMS, RESIDENCE_CHANCES );
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_RESIDENCE;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_RESIDENCE;
	}

	@Override
	public String featuresTex() {
		return Assets.Environment.TERRAIN_FEATURES_RESIDENCE;
	}

	@Override
	public String raisedTerrainTex() {
		return Assets.Environment.RAISED_TERRAIN_RESIDENCE;
	}

	@Override
	protected ArrayList<Class<? extends Mob>> mobRotation() {
		return MobSpawner.getResidenceMobRotation( Dungeon.depth );
	}

	@Override
	protected boolean flamableTerrain( int terrain ) {
		return terrain == Terrain.REGION_DECO || super.flamableTerrain( terrain );
	}
}
