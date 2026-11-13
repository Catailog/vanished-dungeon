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
import dev.catailog.vanisheddungeon.levels.rooms.special.ArmoryRoom;
import dev.catailog.vanisheddungeon.levels.rooms.special.CryptRoom;
import dev.catailog.vanisheddungeon.levels.rooms.special.CrystalChoiceRoom;
import dev.catailog.vanisheddungeon.levels.rooms.special.CrystalPathRoom;
import dev.catailog.vanisheddungeon.levels.rooms.special.CrystalVaultRoom;
import dev.catailog.vanisheddungeon.levels.rooms.special.GardenRoom;
import dev.catailog.vanisheddungeon.levels.rooms.special.LaboratoryRoom;
import dev.catailog.vanisheddungeon.levels.rooms.special.LibraryRoom;
import dev.catailog.vanisheddungeon.levels.rooms.special.MagicWellRoom;
import dev.catailog.vanisheddungeon.levels.rooms.special.MagicalFireRoom;
import dev.catailog.vanisheddungeon.levels.rooms.special.PitRoom;
import dev.catailog.vanisheddungeon.levels.rooms.special.PoolRoom;
import dev.catailog.vanisheddungeon.levels.rooms.special.RunestoneRoom;
import dev.catailog.vanisheddungeon.levels.rooms.special.SacrificeRoom;
import dev.catailog.vanisheddungeon.levels.rooms.special.SentryRoom;
import dev.catailog.vanisheddungeon.levels.rooms.special.StatueRoom;
import dev.catailog.vanisheddungeon.levels.rooms.special.StorageRoom;
import dev.catailog.vanisheddungeon.levels.rooms.special.ToxicGasRoom;
import dev.catailog.vanisheddungeon.levels.rooms.special.TrapsRoom;
import dev.catailog.vanisheddungeon.levels.rooms.special.TreasuryRoom;
import dev.catailog.vanisheddungeon.levels.rooms.special.WeakFloorRoom;
import dev.catailog.vanisheddungeon.levels.rooms.secret.SecretArtilleryRoom;
import dev.catailog.vanisheddungeon.levels.rooms.secret.SecretChestChasmRoom;
import dev.catailog.vanisheddungeon.levels.rooms.secret.SecretGardenRoom;
import dev.catailog.vanisheddungeon.levels.rooms.secret.SecretHoardRoom;
import dev.catailog.vanisheddungeon.levels.rooms.secret.SecretHoneypotRoom;
import dev.catailog.vanisheddungeon.levels.rooms.secret.SecretLaboratoryRoom;
import dev.catailog.vanisheddungeon.levels.rooms.secret.SecretLarderRoom;
import dev.catailog.vanisheddungeon.levels.rooms.secret.SecretLibraryRoom;
import dev.catailog.vanisheddungeon.levels.rooms.secret.SecretMazeRoom;
import dev.catailog.vanisheddungeon.levels.rooms.secret.SecretRunestoneRoom;
import dev.catailog.vanisheddungeon.levels.rooms.secret.SecretSummoningRoom;
import dev.catailog.vanisheddungeon.levels.rooms.secret.SecretWellRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.CaveRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.AbyssBridgeRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.BypassChannelRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.CloisterGardenRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.ConfluenceRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.BlastingTunnelRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.BloodAltarRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.BoneBarricadeRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.ExecutionPitRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.FuseTunnelRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.IncenseShrineRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.LayoutRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.MortuaryRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.MushroomFarmRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.MushroomGrottoRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.OvergrownStoreRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.ReadingHallRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.RuneCarvingRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.RuneGraveyardRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.ScaffoldYardRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.SewerForkRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.SolitaryCorridorRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.SteppedDrainRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.VineCellRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.WatchtowerRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.WeaponStoreRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.CavesFissureRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.CellBlockRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.CircleBasinRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.CirclePitRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.LibraryRingRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.PillarsRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.RingRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.SegmentedLibraryRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.SealedDiggingRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.SegmentedRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.SewerPipeRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.StandardRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.ChasmRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.EmptyRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.RegionDecoBridgeRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.RitualRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.RockfallSlopeRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.RuinsRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.SkullsRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.TunnelJunctionRoom;
import com.watabou.utils.Point;
import com.watabou.utils.Reflection;

import java.util.Arrays;
import java.util.Comparator;

public class RoomGalleryLevel extends TestLevel {

	@SuppressWarnings("unchecked")
	private static final Class<? extends Room>[] FORGE_ROOMS = ForgeLevel.FORGE_ROOMS;

	@SuppressWarnings("unchecked")
	private static final Class<? extends Room>[] HALLS_ROOMS = new Class[]{
			RuinsRoom.class, ChasmRoom.class, SkullsRoom.class, RitualRoom.class, AbyssBridgeRoom.class,
			BloodAltarRoom.class, BoneBarricadeRoom.class, MushroomFarmRoom.class
	};

	@SuppressWarnings("unchecked")
	private static final Class<? extends Room>[] SEWER_ROOMS = new Class[]{
			SewerPipeRoom.class, RingRoom.class, CircleBasinRoom.class, OvergrownStoreRoom.class,
			ConfluenceRoom.class, SewerForkRoom.class, SteppedDrainRoom.class, BypassChannelRoom.class
	};

	@SuppressWarnings("unchecked")
	private static final Class<? extends Room>[] PRISON_ROOMS = new Class[]{
			SegmentedRoom.class, PillarsRoom.class, CellBlockRoom.class, SolitaryCorridorRoom.class,
			ExecutionPitRoom.class, WatchtowerRoom.class, VineCellRoom.class, WeaponStoreRoom.class
	};

	@SuppressWarnings("unchecked")
	private static final Class<? extends Room>[] CAVES_ROOMS = new Class[]{
			CaveRoom.class, RegionDecoBridgeRoom.class, CavesFissureRoom.class, CirclePitRoom.class,
			ScaffoldYardRoom.class, MushroomGrottoRoom.class, BlastingTunnelRoom.class, FuseTunnelRoom.class
	};

	@SuppressWarnings("unchecked")
	private static final Class<? extends Room>[] CITY_ROOMS = new Class[]{
			LibraryRingRoom.class, SegmentedLibraryRoom.class,
			RuneGraveyardRoom.class, CloisterGardenRoom.class, RuneCarvingRoom.class, ReadingHallRoom.class,
			MortuaryRoom.class, IncenseShrineRoom.class
	};

	@SuppressWarnings("unchecked")
	private static final Class<? extends Room>[] QUARTZ_ROOMS = new Class[]{
			RockfallSlopeRoom.class, SealedDiggingRoom.class, TunnelJunctionRoom.class
	};

	@SuppressWarnings("unchecked")
	private static final Class<? extends Room>[] COMMON_ROOMS = new Class[]{
			ArmoryRoom.class,
			CryptRoom.class,
			CrystalChoiceRoom.class,
			CrystalPathRoom.class,
			CrystalVaultRoom.class,
			GardenRoom.class,
			LaboratoryRoom.class,
			LibraryRoom.class,
			MagicWellRoom.class,
			MagicalFireRoom.class,
			PitRoom.class,
			PoolRoom.class,
			RunestoneRoom.class,
			SacrificeRoom.class,
			SentryRoom.class,
			StatueRoom.class,
			StorageRoom.class,
			ToxicGasRoom.class,
			TrapsRoom.class,
			TreasuryRoom.class,
			WeakFloorRoom.class,
			SecretArtilleryRoom.class,
			SecretChestChasmRoom.class,
			SecretGardenRoom.class,
			SecretHoardRoom.class,
			SecretHoneypotRoom.class,
			SecretLaboratoryRoom.class,
			SecretLarderRoom.class,
			SecretLibraryRoom.class,
			SecretMazeRoom.class,
			SecretRunestoneRoom.class,
			SecretSummoningRoom.class,
			SecretWellRoom.class
	};

	public static final int LOWEST_DEPTH = -7;

	private static Class<? extends Room>[] rooms() {
		switch (Dungeon.depth) {
			case -1:
				return SEWER_ROOMS;
			case -2:
				return PRISON_ROOMS;
			case -3:
				return CAVES_ROOMS;
			case -4:
				return QUARTZ_ROOMS;
			case -5:
				return CITY_ROOMS;
			case -6:
				return HALLS_ROOMS;
			default:
				return FORGE_ROOMS;
		}
	}

	private static final int MIN_COMMON_SPAN = 9;
	//특수 방과 비밀 방의 문은 벽 가운데가 아닌 곳에 있음. 문과 행도 열도 겹치지 않는 자리를 찾는 방이 있는데,
	//방의 가운데 칸은 항상 둘 중 하나가 겹치기 때문
	private static final int COMMON_DOOR_OFFSET = 2;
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
			case -1:
				return Assets.Environment.TILES_SEWERS;
			case -2:
				return Assets.Environment.TILES_PRISON;
			case -3:
				return Assets.Environment.TILES_CAVES;
			case -4:
				return Assets.Environment.TILES_QUARTZ_CAVES;
			case -5:
				return Assets.Environment.TILES_CITY;
			case -6:
				return Assets.Environment.TILES_HALLS;
			default:
				return Assets.Environment.TILES_FORGE;
		}
	}

	@Override
	protected Class<?> textClass() {
		switch (Dungeon.depth) {
			case -1:
				return SewerLevel.class;
			case -2:
				return PrisonLevel.class;
			case -3:
				return CavesLevel.class;
			case -4:
				return QuartzCavesLevel.class;
			case -5:
				return CityLevel.class;
			case -6:
				return HallsLevel.class;
			default:
				return ForgeLevel.class;
		}
	}

	@Override
	protected boolean quartzRegion() {
		return Dungeon.depth == -4;
	}

	@Override
	public boolean regionDecoAltStitchesWater() {
		return Dungeon.depth == -6 || Dungeon.depth == -7;
	}

	@Override
	public String waterTex() {
		switch (Dungeon.depth) {
			case -1:
				return Assets.Environment.WATER_SEWERS;
			case -2:
				return Assets.Environment.WATER_PRISON;
			case -3:
				return Assets.Environment.WATER_CAVES;
			case -4:
				return Assets.Environment.WATER_QUARTZ_CAVES;
			case -5:
				return Assets.Environment.WATER_CITY;
			case -6:
				return Assets.Environment.WATER_HALLS;
			default:
				return Assets.Environment.WATER_FORGE;
		}
	}

	@Override
	public String featuresTex() {
		switch (Dungeon.depth) {
			case -4:
				return Assets.Environment.TERRAIN_FEATURES_QUARTZ_CAVES;
			case -7:
				return Assets.Environment.TERRAIN_FEATURES_FORGE;
			default:
				return Assets.Environment.TERRAIN_FEATURES;
		}
	}

	//층 번호가 음수라 기본 계산으로는 시트 밖 줄(씨앗 식물 줄)을 고른다. 보여 주는 지역의 줄을 쓴다
	@Override
	public int featureStage() {
		return Math.min( (paintDepth() - 1) / 5, 4 );
	}

	@Override
	public String raisedTerrainTex() {
		switch (Dungeon.depth) {
			case -4:
				return Assets.Environment.RAISED_TERRAIN_QUARTZ_CAVES;
			case -7:
				return Assets.Environment.RAISED_TERRAIN_FORGE;
			default:
				return super.raisedTerrainTex();
		}
	}

	protected Room newRoom( Class<? extends Room> roomClass ) {
		return Reflection.newInstance( roomClass );
	}

	private static int commonSize( Room room ) {
		int size = Math.max( MIN_COMMON_SPAN, Math.max( room.minWidth(), room.minHeight() ) );
		return size % 2 == 0 ? size + 1 : size;
	}

	//특수 방과 비밀 방이 그리는 동안 보는 깊이. 이 방들은 깊이로 함정, 상품 등급, 음식을 고르는데
	//갤러리 층은 음수라서, 층이 보여주는 지역의 첫 층 깊이를 대신 줌
	private static int paintDepth() {
		switch (Dungeon.depth) {
			case -1:
				return 1;
			case -2:
				return 6;
			case -3:
			case -4:
				return 11;
			case -5:
				return 16;
			default:
				return 21;
		}
	}

	protected void paintContent( Room room ) {
		if (!Arrays.asList( COMMON_ROOMS ).contains( room.getClass() )) {
			room.paint( this );
			return;
		}

		int depth = Dungeon.depth;
		Dungeon.depth = paintDepth();
		try {
			room.paint( this );
		} finally {
			Dungeon.depth = depth;
		}
	}

	private void paintRoom( Room room, int left, int top, int size, int doorOffset, boolean upper, int hallY ) {
		paintRoom( room, left, top, size, size, doorOffset, upper, hallY );
	}

	private void paintRoom( Room room, int left, int top, int width, int height, int doorOffset, boolean upper, int hallY ) {
		room.set( left, top, left + width - 1, top + height - 1 );

		Point door = new Point( left + doorOffset, upper ? top + height - 1 : top );
		if (room instanceof LayoutRoom) door = layoutDoor( room, door, upper );
		room.connected.put( new EmptyRoom(), new Room.Door( door ) );

		paintContent( room );

		//방 클래스는 문 표시만 함. 실제 지형으로 바꾸는 건 진짜 painter
		map[door.y * width() + door.x] = Terrain.DOOR;
		//옆 벽의 문은 방 바깥 한 칸으로 나가서 복도까지 곧게 잇는다
		int pathX = door.x == room.left ? door.x - 1 : door.x == room.right ? door.x + 1 : door.x;
		int outsideY = pathX != door.x ? door.y : upper ? door.y + 1 : door.y - 1;
		for (int y = Math.min( outsideY, hallY ); y <= Math.max( outsideY, hallY ); y++) {
			map[y * width() + pathX] = Terrain.EMPTY;
		}
	}

	//글자 지도 방은 테두리의 + 자리에만 문을 낸다. 복도 쪽 벽에서 원래 자리에 가장 가까운 문 자리를 쓰고,
	//그 벽에 문 자리가 없으면 옆 벽에서 복도에 가장 가까운 문 자리를 쓴다
	private static Point layoutDoor( Room room, Point wanted, boolean upper ) {
		for (int d = 0; d < room.width(); d++) {
			for (int x : new int[]{ wanted.x + d, wanted.x - d }) {
				Point p = new Point( x, wanted.y );
				if (x > room.left && x < room.right && room.canConnect( p )) return p;
			}
		}
		for (int d = 1; d < room.height() - 1; d++) {
			int y = upper ? room.bottom - d : room.top + d;
			for (int x : new int[]{ room.right, room.left }) {
				Point p = new Point( x, y );
				if (room.canConnect( p )) return p;
			}
		}
		return wanted;
	}

	//0: 아래 벽에만 문을 낼 수 있어 윗줄로 감, 2: 위 벽에만 문을 낼 수 있어 아랫줄로 감, 1: 어느 줄이든 됨
	private static int galleryRow( Room room ) {
		if (!(room instanceof LayoutRoom)) return 1;
		boolean top = room.hasDoorSpot( Room.TOP ), bottom = room.hasDoorSpot( Room.BOTTOM );
		return top == bottom ? 1 : top ? 2 : 0;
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
		//윗줄 방은 아래 벽, 아랫줄 방은 위 벽에 문을 단다. 한쪽 벽에만 문 자리가 있는 글자 지도 방은 그 벽이 복도를 보는 줄로 보낸다
		Arrays.sort( rooms, Comparator.comparingInt( RoomGalleryLevel::galleryRow ) );

		Room[] common = new Room[COMMON_ROOMS.length];
		int[] commonSizes = new int[common.length];
		int boxSize = roomSpan + 1;
		int[] rowWidth = new int[2];
		for (int i = 0; i < common.length; i++) {
			common[i] = newRoom( COMMON_ROOMS[i] );
			commonSizes[i] = commonSize( common[i] );
			boxSize = Math.max( boxSize, commonSizes[i] );
			rowWidth[i % 2] += commonSizes[i] + GAP;
		}

		int columns = (rooms.length + 1) / 2;
		int topRoomBottom = TOP_ROOM_Y + boxSize - 1;
		int hallY = topRoomBottom + 2;
		int bottomRoomY = hallY + 2;
		int stairsX = 2 + Math.max( rowWidth[0], rowWidth[1] );
		int w = stairsX + columns * (roomSpan + GAP);
		int h = bottomRoomY + boxSize + 2;

		setSize( w, h );

		for (int x = 1; x < w - 1; x++) {
			map[hallY * width() + x] = Terrain.EMPTY;
		}

		int[] nextLeft = { 2, 2 };
		for (int i = 0; i < common.length; i++) {
			boolean upper = i % 2 == 0;
			int size = commonSizes[i];
			int top = upper ? topRoomBottom - size + 1 : bottomRoomY;
			paintRoom( common[i], nextLeft[i % 2], top, size, COMMON_DOOR_OFFSET, upper, hallY );
			nextLeft[i % 2] += size + GAP;
		}

		for (int i = 0; i < rooms.length; i++) {
			boolean upper = i < columns;
			int left = stairsX + (i % columns) * (roomSpan + GAP);
			Room room = rooms[i];
			if (room instanceof LayoutRoom) {
				int top = upper ? topRoomBottom - room.minHeight() + 1 : bottomRoomY;
				paintRoom( room, left, top, room.minWidth(), room.minHeight(), room.minWidth() / 2, upper, hallY );
				continue;
			}
			int size = room instanceof StandardRoom ? ((StandardRoom) room).symmetricSize( roomSpan + 1 ) : roomSpan + 1;
			int top = upper ? topRoomBottom - size + 1 : bottomRoomY;
			paintRoom( room, left, top, size, size / 2, upper, hallY );
		}

		int exit = hallY * width() + stairsX;
		transitions.add( new LevelTransition( this, exit, LevelTransition.Type.REGULAR_EXIT ) );
		map[exit] = Terrain.EXIT;

		if (Dungeon.depth > LOWEST_DEPTH) {
			int entrance = hallY * width() + stairsX + 2;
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
