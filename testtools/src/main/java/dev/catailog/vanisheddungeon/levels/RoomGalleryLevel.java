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
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.levels.rooms.Room;
import dev.catailog.vanisheddungeon.levels.rooms.standard.CaveRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.CavesFissureRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.CellBlockRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.ChasmBridgeRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.CircleBasinRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.CirclePitRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.CircleWallRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.HallwayRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.LibraryHallRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.LibraryRingRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.PillarsRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.RingRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.SegmentedLibraryRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.SegmentedRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.SewerPipeRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.StandardRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.StatuesRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.WaterBridgeRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.ChasmRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.EmptyRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.RegionDecoBridgeRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.RegionDecoLineRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.RegionDecoPatchRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.RitualRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.RuinsRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.SkullsRoom;
import com.watabou.utils.Reflection;

public class RoomGalleryLevel extends TestLevel {

	@SuppressWarnings("unchecked")
	private static final Class<? extends Room>[] FORGE_ROOMS = ForgeLevel.FORGE_ROOMS;

	@SuppressWarnings("unchecked")
	private static final Class<? extends Room>[] HALLS_ROOMS = new Class[]{
			RuinsRoom.class, RegionDecoPatchRoom.class, ChasmRoom.class, SkullsRoom.class, RitualRoom.class
	};

	@SuppressWarnings("unchecked")
	private static final Class<? extends Room>[] SEWER_ROOMS = new Class[]{
			SewerPipeRoom.class, RingRoom.class, WaterBridgeRoom.class, RegionDecoPatchRoom.class, CircleBasinRoom.class
	};

	@SuppressWarnings("unchecked")
	private static final Class<? extends Room>[] PRISON_ROOMS = new Class[]{
			RegionDecoLineRoom.class, SegmentedRoom.class, PillarsRoom.class, ChasmBridgeRoom.class, CellBlockRoom.class
	};

	private static final Class<? extends Room>[] QUARTZ_CAVES_ROOMS = QuartzCavesLevel.QUARTZ_ROOMS;

	@SuppressWarnings("unchecked")
	private static final Class<? extends Room>[] CAVES_ROOMS = new Class[]{
			CaveRoom.class, RegionDecoBridgeRoom.class, CavesFissureRoom.class, CirclePitRoom.class, CircleWallRoom.class
	};

	@SuppressWarnings("unchecked")
	private static final Class<? extends Room>[] CITY_ROOMS = new Class[]{
			HallwayRoom.class, LibraryHallRoom.class, LibraryRingRoom.class, StatuesRoom.class, SegmentedLibraryRoom.class
	};

	public static final int LOWEST_DEPTH = -10;

	private static Class<? extends Room>[] rooms() {
		switch (Dungeon.depth) {
			case -5:
				return HALLS_ROOMS;
			case -6:
				return SEWER_ROOMS;
			case -7:
				return PRISON_ROOMS;
			case -8:
				return CAVES_ROOMS;
			case -9:
				return QUARTZ_CAVES_ROOMS;
			case -10:
				return CITY_ROOMS;
			default:
				return FORGE_ROOMS;
		}
	}

	private static final int MIN_ROOM_SPAN = 12;
	private static final int GAP = 4;
	private static final int TOP_ROOM_Y = 2;

	{
		color1 = 0x534f3e;
		color2 = 0xb9d661;
	}

	@Override
	public String tilesTex() {
		switch (Dungeon.depth) {
			case -5:
				return Assets.Environment.TILES_HALLS;
			case -6:
				return Assets.Environment.TILES_SEWERS;
			case -7:
				return Assets.Environment.TILES_PRISON;
			case -8:
				return Assets.Environment.TILES_CAVES;
			case -9:
				return Assets.Environment.TILES_QUARTZ_CAVES;
			case -10:
				return Assets.Environment.TILES_CITY;
			default:
				return Assets.Environment.TILES_FORGE;
		}
	}

	@Override
	protected Class<?> textClass() {
		switch (Dungeon.depth) {
			case -5:
				return HallsLevel.class;
			case -6:
				return SewerLevel.class;
			case -7:
				return PrisonLevel.class;
			case -8:
				return CavesLevel.class;
			case -9:
				return QuartzCavesLevel.class;
			case -10:
				return CityLevel.class;
			default:
				return ForgeLevel.class;
		}
	}

	@Override
	public boolean regionDecoAltStitchesWater() {
		return Dungeon.depth == -4 || Dungeon.depth == -5;
	}

	@Override
	public String waterTex() {
		switch (Dungeon.depth) {
			case -5:
				return Assets.Environment.WATER_HALLS;
			case -6:
				return Assets.Environment.WATER_SEWERS;
			case -7:
				return Assets.Environment.WATER_PRISON;
			case -8:
				return Assets.Environment.WATER_CAVES;
			case -9:
				return Assets.Environment.WATER_QUARTZ_CAVES;
			case -10:
				return Assets.Environment.WATER_CITY;
			default:
				return Assets.Environment.WATER_FORGE;
		}
	}

	@Override
	public String featuresTex() {
		switch (Dungeon.depth) {
			case -9:
				return Assets.Environment.TERRAIN_FEATURES_QUARTZ_CAVES;
			case -4:
				return Assets.Environment.TERRAIN_FEATURES_FORGE;
			default:
				return Assets.Environment.TERRAIN_FEATURES;
		}
	}

	protected Room newRoom( Class<? extends Room> roomClass ) {
		return Reflection.newInstance( roomClass );
	}

	@Override
	protected boolean build() {

		Class<? extends Room>[] roomClasses = rooms();
		Room[] rooms = new Room[roomClasses.length];

		int roomSpan = MIN_ROOM_SPAN;
		for (int i = 0; i < rooms.length; i++) {
			rooms[i] = newRoom( roomClasses[i] );
			roomSpan = Math.max( roomSpan, Math.max( rooms[i].minWidth(), rooms[i].minHeight() ) - 1 );
		}

		int columns = (rooms.length + 1) / 2;
		int hallY = TOP_ROOM_Y + roomSpan + 2;
		int bottomRoomY = hallY + 2;
		int w = 2 + columns * (roomSpan + GAP);
		int h = bottomRoomY + roomSpan + 2;

		setSize( w, h );

		for (int x = 1; x < w - 1; x++) {
			map[hallY * width() + x] = Terrain.EMPTY;
		}

		Room hub = new EmptyRoom();
		for (int i = 0; i < rooms.length; i++) {
			boolean top = i < columns;
			int left = 2 + (i % columns) * (roomSpan + GAP);
			int roomTop = top ? TOP_ROOM_Y : bottomRoomY;

			Room room = rooms[i];
			int size = room instanceof StandardRoom ? ((StandardRoom) room).symmetricSize( roomSpan + 1 ) : roomSpan + 1;
			room.set( left, roomTop, left + size - 1, roomTop + size - 1 );

			int doorX = left + size / 2;
			int doorY = top ? roomTop + size - 1 : roomTop;
			Room.Door door = new Room.Door( doorX, doorY );
			room.connected.put( hub, door );

			room.paint( this );

			//방 클래스는 문 표시만 함. 실제 지형으로 바꾸는 건 진짜 painter
			map[doorY * width() + doorX] = Terrain.DOOR;
			int outsideY = top ? doorY + 1 : doorY - 1;
			for (int y = Math.min( outsideY, hallY ); y <= Math.max( outsideY, hallY ); y++) {
				map[y * width() + doorX] = Terrain.EMPTY;
			}
		}

		int exit = hallY * width() + 2;
		transitions.add( new LevelTransition( this, exit, LevelTransition.Type.REGULAR_EXIT ) );
		map[exit] = Terrain.EXIT;

		if (Dungeon.depth > LOWEST_DEPTH) {
			int entrance = hallY * width() + 4;
			transitions.add( new LevelTransition( this, entrance, LevelTransition.Type.REGULAR_ENTRANCE ) );
			map[entrance] = Terrain.ENTRANCE;
		}

		return true;
	}

	@Override
	public Mob createMob() {
		return null;
	}

	@Override
	protected void createMobs() {
	}

	@Override
	protected void createItems() {
	}

	@Override
	public Actor addRespawner() {
		return null;
	}

	@Override
	public int randomRespawnCell( Char ch ) {
		return entrance();
	}
}
