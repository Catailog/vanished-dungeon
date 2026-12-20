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
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.actors.blobs.Evaporation;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.MobSpawner;
import dev.catailog.vanisheddungeon.levels.rooms.Room;
import dev.catailog.vanisheddungeon.levels.rooms.special.DemonSpawnerRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.CastingBedRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.CheckerworkRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.FireproofStoreRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.KindlingBedRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.SlagChuteRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.SmallFoundryRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.StandardRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.TappingFloorRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.WindingFlueRoom;
import dev.catailog.vanisheddungeon.messages.Messages;
import java.util.ArrayList;

public class ForgeLevel extends HallsLevel {

	public static final Class<? extends StandardRoom>[] FORGE_ROOMS = StandardRoom.withCommonRooms(
			SmallFoundryRoom.class, TappingFloorRoom.class, KindlingBedRoom.class, SlagChuteRoom.class,
			WindingFlueRoom.class, CastingBedRoom.class, FireproofStoreRoom.class, CheckerworkRoom.class );

	private static final float[] FORGE_CHANCES = {6, 6, 2, 6, 6, 6, 6, 6, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1};

	public static final int LEAF_COLOR1 = 0x703e28, LEAF_COLOR2 = 0xd66e2c;

	{
		color1 = LEAF_COLOR1;
		color2 = LEAF_COLOR2;

		viewDistance = defaultViewDistance();
	}

	@Override
	protected Document regionLore() {
		return Document.FORGE_STOKER;
	}

	//용광로의 문은 철문이라 타지 않지만 폭발에 부서진다
	@Override
	protected boolean breakableTerrain( int terrain ) {
		return terrain == Terrain.DOOR || terrain == Terrain.OPEN_DOOR || super.breakableTerrain( terrain );
	}

	@Override
	protected boolean flamableTerrain( int terrain ) {
		return terrain == Terrain.STATUE
				|| terrain != Terrain.DOOR && terrain != Terrain.OPEN_DOOR && super.flamableTerrain( terrain );
	}

	@Override
	public int sentryObstacle() {
		return Terrain.STATUE_SP;
	}

	//쇳물 찌꺼기는 속이 녹아 있어 몸에 붙은 불을 끄지 못한다. 진짜 물은 끈다
	@Override
	public boolean quenchesFire( int cell ) {
		return Evaporation.isRealWater( cell );
	}

	//찌꺼기 통에서 쏟아지는 것은 쇳물 찌꺼기라 마르지 않는다. 냉각수가 고인 칸이면 덮어쓴다
	@Override
	protected boolean pour( int cell ) {
		if (!flood( cell )) return false;
		Blob evaporation = blobs.get( Evaporation.class );
		if (evaporation != null) evaporation.clear( cell );
		return true;
	}

	@Override
	public String cellName( int cell ) {
		return Evaporation.isRealWater( cell ) ? Messages.get( this, "coolant_name" ) : super.cellName( cell );
	}

	@Override
	public String cellDesc( int cell ) {
		return Evaporation.isRealWater( cell ) ? Messages.get( this, "coolant_desc" ) : super.cellDesc( cell );
	}

	@Override
	public boolean hasMoltenDross() {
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
	protected float standardAreaPerSlot() {
		return 41.5f;
	}

	@Override
	protected float extraConnectionChance() {
		return 0.2f;
	}

	@Override
	protected float loopStretch() {
		return 1.15f;
	}

	@Override
	protected int branchPlacements() {
		return 2;
	}

	@Override
	protected float turnChance() {
		return 0.7f;
	}

	@Override
	protected float[] pathTunnelChances() {
		return new float[]{4, 4, 1};
	}

	@Override
	protected float[] branchTunnelChances() {
		return new float[]{3, 2, 0};
	}

	@Override
	protected StandardRoom createStandardRoom() {
		return StandardRoom.createRoom( FORGE_ROOMS, FORGE_CHANCES );
	}

	@Override
	public Class<? extends StandardRoom>[] standardRoomClasses() {
		return FORGE_ROOMS;
	}

	@Override
	protected StandardRoom createStairRoom() {
		return StandardRoom.createStairRoom( FORGE_ROOMS, FORGE_CHANCES );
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
	public String raisedTerrainTex() {
		return Assets.Environment.RAISED_TERRAIN_FORGE;
	}

	@Override
	public int breakEffects( int terrain ) {
		switch (terrain) {
			case Terrain.STATUE: return BREAK_EXPLODES | BREAK_FIRE;
			case Terrain.STATUE_SP: return BREAK_FIRE;
			case Terrain.REGION_DECO: return BREAK_DROSS;
			default: return 0;
		}
	}

	//석탄 보관함은 불이 붙어 다 타면 석탄이 터진다
	@Override
	public void destroy( int pos ) {
		boolean coal = map[pos] == Terrain.STATUE;
		super.destroy( pos );
		if (coal) explodeInFlames( pos );
	}

	//석탄 보관함은 타는 장애물이라 폭발에도 shatter가 아니라 destroy로 부서진다
	@Override
	public void shatter( int cell ) {
		int terrain = map[cell];
		super.shatter( cell );
		switch (terrain) {
			case Terrain.STATUE_SP:
				fireAround( cell );
				break;
			case Terrain.REGION_DECO:
				spill( cell );
				break;
		}
	}
}
