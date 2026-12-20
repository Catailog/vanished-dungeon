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
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.rooms.standard.BoulderForkRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.BranchedFaceRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.CollapsedTunnelRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.HaulageWayRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.RockfallSlopeRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.SealedDiggingRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.ShaftLandingRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.StandardRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.TunnelJunctionRoom;
import dev.catailog.vanisheddungeon.levels.traps.RockfallTrap;
import dev.catailog.vanisheddungeon.messages.Messages;

import java.util.ArrayList;

public class QuartzCavesLevel extends CavesLevel {

	public static final Class<? extends StandardRoom>[] QUARTZ_ROOMS = StandardRoom.withCommonRooms(
			RockfallSlopeRoom.class, SealedDiggingRoom.class, TunnelJunctionRoom.class, ShaftLandingRoom.class,
			BoulderForkRoom.class, BranchedFaceRoom.class, CollapsedTunnelRoom.class, HaulageWayRoom.class );

	private static final float[] QUARTZ_CHANCES = {8, 14, 16, 8, 10, 8, 14, 8, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1};

	public static final int LEAF_COLOR1 = 0x326064, LEAF_COLOR2 = 0x487776;

	{
		color1 = LEAF_COLOR1;
		color2 = LEAF_COLOR2;
	}

	@Override
	protected Document regionLore() {
		return Document.QUARTZ_GEMCUTTER;
	}

	@Override
	protected float standardAreaPerSlot() {
		return 39.2f;
	}

	@Override
	protected float loopStretch() {
		return 0.86f;
	}

	@Override
	protected float extraConnectionChance() {
		return 1f;
	}

	@Override
	protected int branchPlacements() {
		return 40;
	}

	@Override
	protected float turnChance() {
		return 0.56f;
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
		return StandardRoom.createRoom( QUARTZ_ROOMS, QUARTZ_CHANCES );
	}

	@Override
	public Class<? extends StandardRoom>[] standardRoomClasses() {
		return QUARTZ_ROOMS;
	}

	@Override
	protected StandardRoom createStairRoom() {
		return StandardRoom.createStairRoom( QUARTZ_ROOMS, QUARTZ_CHANCES );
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
