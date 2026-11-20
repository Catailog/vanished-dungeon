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

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.levels.painters.RegularPainter;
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
import dev.catailog.vanisheddungeon.levels.rooms.standard.EmptyRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.LayoutRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.StandardRoom;
import com.watabou.utils.Point;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;

//음수 층(방 테스트 층). 층은 그 지역의 실제 층 클래스라 겉모습, 연출, 지형 동작이 실제 층과 같고,
//여기서는 그 층이 쓰는 일반 방과 던전 공통 특수 방, 비밀 방을 한 줄 복도 양옆에 늘어놓기만 한다
public class RoomGallery {

	private static final class Floor {
		final Class<? extends RegularLevel> level;
		//방 배치와 칠하기, 그림과 연출이 보는 깊이와 갈래: 그 지역의 첫 층
		final int depth;
		final int branch;

		Floor( Class<? extends RegularLevel> level, int depth ) {
			this( level, depth, 0 );
		}

		Floor( Class<? extends RegularLevel> level, int depth, int branch ) {
			this.level = level;
			this.depth = depth;
			this.branch = branch;
		}
	}

	//-1층부터 던전 순서. 층 번호를 바꾸려면 이 표의 순서만 바꾼다
	private static final Floor[] FLOORS = {
			new Floor( IasonLevel.class, 0, IasonLevel.HALL_BRANCH ),
			new Floor( SewerLevel.class, 1 ),
			new Floor( PrisonLevel.class, 6 ),
			new Floor( ResidenceLevel.class, 6 ),
			new Floor( CavesLevel.class, 11 ),
			new Floor( QuartzCavesLevel.class, 11 ),
			new Floor( CityLevel.class, 16 ),
			new Floor( BreweryLevel.class, 16 ),
			new Floor( HallsLevel.class, 21 ),
			new Floor( ForgeLevel.class, 21 ),
	};

	public static final int LOWEST_DEPTH = -FLOORS.length;

	@SuppressWarnings("unchecked")
	private static final Class<? extends Room>[] SPECIAL_ROOMS = new Class[]{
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

	private static final int MIN_SPECIAL_SPAN = 9;
	//특수 방과 비밀 방의 문은 벽 가운데가 아닌 곳에 있음. 문과 행도 열도 겹치지 않는 자리를 찾는 방이 있는데,
	//방의 가운데 칸은 항상 둘 중 하나가 겹치기 때문
	private static final int SPECIAL_DOOR_OFFSET = 2;
	private static final int MIN_ROOM_SPAN = 12;
	private static final int GAP = 4;
	private static final int TOP_ROOM_Y = 2;

	//짓는 동안은 Dungeon.depth와 branch가 대표 값으로 바뀌어 있어 층 번호로는 갤러리인지 알 수 없다
	private static boolean building = false;

	private static Floor floor( int depth ) {
		int i = -depth - 1;
		return i >= 0 && i < FLOORS.length ? FLOORS[i] : null;
	}

	public static Level newLevel( int depth ) {
		Floor floor = floor( depth );
		return floor == null ? null : Reflection.newInstance( floor.level );
	}

	public static int regionDepth( int depth ) {
		Floor floor = floor( depth );
		return floor == null ? depth : floor.depth;
	}

	public static int regionBranch( int depth, int branch ) {
		Floor floor = branch == 0 ? floor( depth ) : null;
		return floor == null ? branch : floor.branch;
	}

	public static Class<? extends RegularLevel> levelClass( int depth ) {
		Floor floor = floor( depth );
		return floor == null ? null : floor.level;
	}

	public static boolean isGallery( Level level ) {
		return level instanceof RegularLevel && (building || Dungeon.branch == 0 && floor( Dungeon.depth ) != null);
	}

	//방이 깊이로 함정, 상품 등급, 음식을 고르고 지역 painter가 깊이로 장식 양을 정하므로, 그 지역의 첫 층처럼 짓는다
	public boolean build( RegularLevel level ) {
		int depth = Dungeon.depth;
		Floor floor = floor( depth );
		if (floor == null) return false;

		int branch = Dungeon.branch;
		building = true;
		Dungeon.depth = floor.depth;
		Dungeon.branch = floor.branch;
		try {
			layOut( level, depth );
		} finally {
			Dungeon.depth = depth;
			Dungeon.branch = branch;
			building = false;
		}
		return true;
	}

	protected Room newRoom( Class<? extends Room> roomClass ) {
		return Reflection.newInstance( roomClass );
	}

	protected void paintContent( Level level, Room room ) {
		room.paint( level );
	}

	private static int specialSize( Room room ) {
		int size = Math.max( MIN_SPECIAL_SPAN, Math.max( room.minWidth(), room.minHeight() ) );
		return size % 2 == 0 ? size + 1 : size;
	}

	private void paintRoom( Level level, Room room, int left, int top, int size, int doorOffset, boolean upper, int hallY ) {
		paintRoom( level, room, left, top, size, size, doorOffset, upper, hallY );
	}

	private void paintRoom( Level level, Room room, int left, int top, int width, int height, int doorOffset, boolean upper, int hallY ) {
		room.set( left, top, left + width - 1, top + height - 1 );

		Point door = new Point( left + doorOffset, upper ? top + height - 1 : top );
		if (room instanceof LayoutRoom) door = layoutDoor( room, door, upper );
		room.connected.put( new EmptyRoom(), new Room.Door( door ) );

		paintContent( level, room );

		//방 클래스는 문 표시만 함. 실제 지형으로 바꾸는 건 진짜 painter
		level.map[door.y * level.width() + door.x] = Terrain.DOOR;
		//옆 벽의 문은 방 바깥 한 칸으로 나가서 복도까지 곧게 잇는다
		int pathX = door.x == room.left ? door.x - 1 : door.x == room.right ? door.x + 1 : door.x;
		int outsideY = pathX != door.x ? door.y : upper ? door.y + 1 : door.y - 1;
		for (int y = Math.min( outsideY, hallY ); y <= Math.max( outsideY, hallY ); y++) {
			level.map[y * level.width() + pathX] = Terrain.EMPTY;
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

	private void layOut( RegularLevel level, int depth ) {

		Class<? extends StandardRoom>[] roomClasses = level.standardRoomClasses();
		Room[] rooms = new Room[roomClasses.length];

		int roomSpan = MIN_ROOM_SPAN;
		for (int i = 0; i < rooms.length; i++) {
			rooms[i] = newRoom( roomClasses[i] );
			roomSpan = Math.max( roomSpan, Math.max( rooms[i].minWidth(), rooms[i].minHeight() ) - 1 );
		}
		//윗줄 방은 아래 벽, 아랫줄 방은 위 벽에 문을 단다. 한쪽 벽에만 문 자리가 있는 글자 지도 방은 그 벽이 복도를 보는 줄로 보낸다
		Arrays.sort( rooms, Comparator.comparingInt( RoomGallery::galleryRow ) );

		Room[] special = new Room[SPECIAL_ROOMS.length];
		int[] specialSizes = new int[special.length];
		int boxSize = roomSpan + 1;
		int[] rowWidth = new int[2];
		for (int i = 0; i < special.length; i++) {
			special[i] = newRoom( SPECIAL_ROOMS[i] );
			specialSizes[i] = specialSize( special[i] );
			boxSize = Math.max( boxSize, specialSizes[i] );
			rowWidth[i % 2] += specialSizes[i] + GAP;
		}

		int columns = (rooms.length + 1) / 2;
		int topRoomBottom = TOP_ROOM_Y + boxSize - 1;
		int hallY = topRoomBottom + 2;
		int bottomRoomY = hallY + 2;
		int stairsX = 2 + Math.max( rowWidth[0], rowWidth[1] );
		int w = stairsX + columns * (roomSpan + GAP);
		int h = bottomRoomY + boxSize + 2;

		level.setSize( w, h );

		for (int x = 1; x < w - 1; x++) {
			level.map[hallY * w + x] = Terrain.EMPTY;
		}

		int[] nextLeft = { 2, 2 };
		for (int i = 0; i < special.length; i++) {
			boolean upper = i % 2 == 0;
			int size = specialSizes[i];
			int top = upper ? topRoomBottom - size + 1 : bottomRoomY;
			paintRoom( level, special[i], nextLeft[i % 2], top, size, SPECIAL_DOOR_OFFSET, upper, hallY );
			nextLeft[i % 2] += size + GAP;
		}

		for (int i = 0; i < rooms.length; i++) {
			boolean upper = i < columns;
			int left = stairsX + (i % columns) * (roomSpan + GAP);
			Room room = rooms[i];
			if (room instanceof LayoutRoom) {
				int top = upper ? topRoomBottom - room.minHeight() + 1 : bottomRoomY;
				paintRoom( level, room, left, top, room.minWidth(), room.minHeight(), room.minWidth() / 2, upper, hallY );
				continue;
			}
			int size = room instanceof StandardRoom ? ((StandardRoom) room).symmetricSize( roomSpan + 1 ) : roomSpan + 1;
			int top = upper ? topRoomBottom - size + 1 : bottomRoomY;
			paintRoom( level, room, left, top, size, size / 2, upper, hallY );
		}

		//계단이 이어지는 층은 지금 바뀌어 있는 Dungeon.depth가 아니라 이 층 번호의 위아래 층이다
		int exit = hallY * w + stairsX;
		level.transitions.add( new LevelTransition( level, exit, LevelTransition.Type.REGULAR_EXIT,
				depth + 1, 0, LevelTransition.Type.REGULAR_ENTRANCE ) );
		level.map[exit] = Terrain.EXIT;

		if (depth > LOWEST_DEPTH) {
			int entrance = hallY * w + stairsX + 2;
			level.transitions.add( new LevelTransition( level, entrance, LevelTransition.Type.REGULAR_ENTRANCE,
					depth - 1, 0, LevelTransition.Type.REGULAR_EXIT ) );
			level.map[entrance] = Terrain.ENTRANCE;
		}

		level.rooms = new ArrayList<>( Arrays.asList( special ) );
		level.rooms.addAll( Arrays.asList( rooms ) );
		((RegularPainter) level.painter()).paintScattered( level, level.rooms );
	}
}
