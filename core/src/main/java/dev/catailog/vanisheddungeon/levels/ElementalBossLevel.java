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
import dev.catailog.vanisheddungeon.Bones;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.actors.blobs.CorrosiveGas;
import dev.catailog.vanisheddungeon.actors.blobs.ToxicGas;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.Shinobi;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.items.ElementalOrb;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.levels.rooms.special.ToxicGasRoom;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;
import com.watabou.utils.Rect;

import java.util.ArrayList;

public class ElementalBossLevel extends Level {

	{
		color1 = 0x6a723d;
		color2 = 0x88924c;

		viewDistance = 12;
	}

	private static final int CX_IN = 13;
	private static final int CX_OUT = 19;

	private static final Point ENTRANCE_POINT = new Point( CX_IN, 3 );
	private static final Point TOP_DOOR_POINT = new Point( CX_IN, 15 );
	private static final Point BOT_DOOR_POINT = new Point( CX_OUT, 35 );
	private static final Point EXIT_POINT     = new Point( CX_OUT, 47 );

	//방 덩어리. 7x7 방(안쪽 5x5) 4개가 한 겹 벽을 공유하며 고리 모양으로 이어짐
	//이웃한 방끼리 벽 열이나 행을 정확히 하나씩 공유해서 전체가 13x13(2*7 - 1)
	//좌상단/좌하단 열은 입구 복도(13) 아래에 중앙 정렬
	//우상단/우하단 열은 출구 복도(19) 아래에 중앙 정렬
	private static final int ROOM_TL = 0;
	private static final int ROOM_TR = 1;
	private static final int ROOM_BL = 2;
	private static final int ROOM_BR = 3;
	private static final Rect[] ROOMS = new Rect[]{
			new Rect(10, 19, 17, 26),   //top left
			new Rect(16, 19, 23, 26),
			new Rect(10, 25, 17, 32),   //bottom left
			new Rect(16, 25, 23, 32),
	};

	private static final Point DOOR_TL_TR = new Point( 16, 22 );
	private static final Point DOOR_TL_BL = new Point( 13, 25 );
	private static final Point DOOR_TR_BR = new Point( 19, 25 );
	private static final Point DOOR_BL_BR = new Point( 16, 28 );

	private static final Point ENTRY_DOOR = new Point( CX_IN, 19 );
	private static final Point EXIT_DOOR  = new Point( CX_OUT, 31 );

	private static final Point[] TORCHES = new Point[]{
			new Point( CX_IN - 3, 4 ), new Point( CX_IN + 3, 4 ),
			new Point( CX_OUT - 3, 46 ), new Point( CX_OUT + 3, 46 )
	};

	private ElementalOrb.Element element = ElementalOrb.Element.EMBER;

	public void setElement( ElementalOrb.Element element ) {
		this.element = element;
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_PRISON;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_PRISON;
	}

	@Override
	public void playLevelMusic() {
		if (locked) {
			Music.INSTANCE.play( Assets.Music.PRISON_BOSS, true );
		} else {
			Music.INSTANCE.playTracks( PrisonLevel.PRISON_TRACK_LIST, PrisonLevel.PRISON_TRACK_CHANCES, false );
		}
	}

	@Override
	protected boolean build() {
		setSize( 27, 51 );

		Painter.fill( this, 0, 0, 27, 51, Terrain.WALL );

		Painter.fill( this, CX_IN - 2, ENTRANCE_POINT.y - 2, 5, 3, Terrain.EMPTY );
		Painter.fill( this, CX_OUT - 2, EXIT_POINT.y, 5, 3, Terrain.EMPTY );

		colonnade( CX_IN, ENTRANCE_POINT.y + 1, TOP_DOOR_POINT.y - 1, ENTRANCE_POINT.y + 3 );
		colonnade( CX_OUT, BOT_DOOR_POINT.y + 1, EXIT_POINT.y - 1, BOT_DOOR_POINT.y + 3 );

		//문 행마다 벽을 가로로 통째로 세우고 문 하나만 뚫어서 우회할 수 없게 함
		//그냥 채우면 폭 7짜리 틈이 남음
		Painter.fill( this, CX_IN - 3, TOP_DOOR_POINT.y, 7, 1, Terrain.WALL );
		Painter.set( this, pointToCell( TOP_DOOR_POINT ), Terrain.DOOR );
		Painter.fill( this, CX_OUT - 3, BOT_DOOR_POINT.y, 7, 1, Terrain.WALL );
		Painter.set( this, pointToCell( BOT_DOOR_POINT ), Terrain.DOOR );

		buildRoomCluster();

		int entrance = pointToCell( ENTRANCE_POINT );
		int exit = pointToCell( EXIT_POINT );
		Painter.set( this, entrance, Terrain.ENTRANCE );
		Painter.set( this, exit, Terrain.EXIT );

		transitions.add( new LevelTransition( this, entrance, LevelTransition.Type.REGULAR_ENTRANCE ) );
		transitions.add( new LevelTransition( this, exit, LevelTransition.Type.REGULAR_EXIT ) );

		for (Point p : TORCHES) {
			Painter.set( this, p, Terrain.WALL_DECO );
		}

		return true;
	}

	private void colonnade( int cx, int yTop, int yBottom, int firstPillarY ) {
		Painter.fill( this, cx - 3, yTop, 7, yBottom - yTop + 1, Terrain.EMPTY );
		for (int y = firstPillarY; y <= yBottom - 2; y += 2) {
			Painter.set( this, cx - 3, y, Terrain.STATUE );
			Painter.set( this, cx + 3, y, Terrain.STATUE );
		}
		Painter.set( this, cx - 3, yTop, Terrain.WALL );
		Painter.set( this, cx + 3, yTop, Terrain.WALL );
		Painter.set( this, cx - 3, yBottom, Terrain.WALL );
		Painter.set( this, cx + 3, yBottom, Terrain.WALL );
	}

	private void buildRoomCluster() {
		for (Rect r : ROOMS) {
			Painter.fill( this, r, Terrain.WALL );
			Painter.fill( this, r, 1, Terrain.EMPTY );
		}
		for (Point d : new Point[]{ DOOR_TL_TR, DOOR_TL_BL, DOOR_TR_BR, DOOR_BL_BR }) {
			Painter.set( this, d, Terrain.DOOR );
		}

		Painter.fill( this, CX_IN, TOP_DOOR_POINT.y + 1, 1, ROOMS[ROOM_TL].top - (TOP_DOOR_POINT.y + 1), Terrain.EMPTY );
		Painter.set( this, ENTRY_DOOR, Terrain.DOOR );

		Painter.fill( this, CX_OUT, ROOMS[ROOM_BR].bottom, 1, BOT_DOOR_POINT.y - ROOMS[ROOM_BR].bottom, Terrain.EMPTY );
		Painter.set( this, EXIT_DOOR, Terrain.DOOR );

		//ToxicGasRoom이 바닥에 표시하는 것과 같은 소진된 분출구 함정
		//완전히 비활성인 Trap(active=false, activate()는 아무것도 안 함)이라
		//영웅이 미리 건드릴 게 없고, 이미 가스를 뿜은 듯한 같은 칸 그림으로 칠함
		//방마다 중앙에 하나씩 둬서 나중에 거기서 가스가 터져도 뜬금없지 않게 함
		//spawnGas()/spawnCorrosiveGas()는 가스를 직접 뿌려서 이 함정이 있든 없든 상관없음
		for (int i = 0; i < ROOMS.length; i++) {
			int cell = roomCenter( i );
			setTrap( new ToxicGasRoom.ToxicVent().reveal(), cell );
			Painter.set( this, cell, Terrain.INACTIVE_TRAP );
		}
	}

	@Override
	protected void createMobs() {
	}

	@Override
	protected void createItems() {
		ArrayList<Item> bonesItems = Bones.get();
		if (bonesItems != null) {
			int pos = pointToCell( new Point( ENTRANCE_POINT.x, ENTRANCE_POINT.y + 2 ) );
			for (Item i : bonesItems) {
				drop( i, pos ).setHauntedIfCursed().type = Heap.Type.REMAINS;
			}
		}
	}

	@Override
	public Actor addRespawner() {
		return null;
	}

	@Override
	public int randomRespawnCell( Char ch ) {
		int entrance = entrance();
		for (int i : PathFinder.NEIGHBOURS8) {
			int cell = entrance + i;
			if (passable[cell] && Actor.findChar( cell ) == null) {
				return cell;
			}
		}
		return -1;
	}

	//fightTriggered는 영웅이 좌상단 방에 처음 들어갈 때 영구히 켜지고 초기화되지 않음
	//locked/fighting은 시노비가 죽으면 되돌아가서 최초 발동 판정에 쓸 수 없음
	//그러면 보스가 계속 다시 나오는 버그가 생김
	private boolean fightTriggered = false;
	private boolean fighting = false;
	private Shinobi shinobi;

	private boolean doorsOpened = false;

	private final boolean[] armedRooms = new boolean[ROOMS.length];

	private ArrayList<Item> storedItems = new ArrayList<>();

	private ArrayList<Shinobi.Decoy> decoys = new ArrayList<>();

	@Override
	public void occupyCell( Char ch ) {
		if (ch == Dungeon.hero) {
			if (!fightTriggered && roomOf( ch.pos ) == ROOM_TL) {
				startFight();
			} else if (fighting && map[ch.pos] == Terrain.DOOR) {
				for (int i = 0; i < ROOMS.length; i++) {
					if (armedRooms[i] && doorBordersRoom( ch.pos, i )) {
						armedRooms[i] = false;
						spawnGas( i );
					}
				}
			}
		}
		super.occupyCell( ch );
	}

	//칸이 어느 방의 바닥(안쪽만, 벽과 문 제외)에 있는지 반환
	//문은 방 경계에 있어서 Rect.inside()만 쓰면 문 칸이 반대편 방의 안쪽으로도 판정됨
	//그러면 영웅이 입구 문에 올라선 순간(방에 들어가기도 전에) 전투가 시작되고
	//문이 있던 벽 속에 갇혀 버림
	public int roomOf( int cell ) {
		Point p = cellToPoint( cell );
		for (int i = 0; i < ROOMS.length; i++) {
			Rect r = ROOMS[i];
			if (p.x > r.left && p.x < r.right - 1 && p.y > r.top && p.y < r.bottom - 1) return i;
		}
		return -1;
	}

	private boolean doorBordersRoom( int doorCell, int room ) {
		if (doorCell == pointToCell( DOOR_TL_TR )) return room == ROOM_TL || room == ROOM_TR;
		if (doorCell == pointToCell( DOOR_TL_BL )) return room == ROOM_TL || room == ROOM_BL;
		if (doorCell == pointToCell( DOOR_TR_BR )) return room == ROOM_TR || room == ROOM_BR;
		if (doorCell == pointToCell( DOOR_BL_BR )) return room == ROOM_BL || room == ROOM_BR;
		return false;
	}

	private int[] neighborsOf( int room ) {
		switch (room) {
			case ROOM_TL: return new int[]{ ROOM_TR, ROOM_BL };
			case ROOM_TR: return new int[]{ ROOM_TL, ROOM_BR };
			case ROOM_BL: return new int[]{ ROOM_TL, ROOM_BR };
			default:      return new int[]{ ROOM_TR, ROOM_BL };
		}
	}

	public int roomCenter( int room ) {
		Rect r = ROOMS[room];
		return (r.left + r.right - 1) / 2 + width() * ((r.top + r.bottom - 1) / 2);
	}

	public ArrayList<Integer> roomInteriorCells( int room ) {
		Rect r = ROOMS[room];
		ArrayList<Integer> cells = new ArrayList<>();
		for (int y = r.top + 1; y < r.bottom - 1; y++) {
			for (int x = r.left + 1; x < r.right - 1; x++) {
				cells.add( x + width() * y );
			}
		}
		return cells;
	}

	private void startFight() {
		fightTriggered = true;
		fighting = true;
		seal();
		Statistics.qualifiedForBossChallengeBadge = true;
		transitions.clear();
		set( pointToCell( ENTRY_DOOR ), Terrain.WALL );
		set( pointToCell( EXIT_DOOR ), Terrain.WALL );

		forgetOutsideCluster();

		shinobi = new Shinobi();
		shinobi.pos = roomCenter( ROOM_BR );
		shinobi.state = shinobi.HUNTING;
		GameScene.add( shinobi, 1 );
		shinobi.notice();

		CellEmitter.get( shinobi.pos ).burst( Speck.factory( Speck.WOOL ), 8 );
		Sample.INSTANCE.play( Assets.Sounds.PUFF );

		//playLevelMusic()은 장면을 만들 때 한 번만 돌아서 영웅이 이 방에 오기 훨씬 전임
		//그래서 여기서 locked를 true로 바꾸는 것만으로는 음악이 안 바뀜
		//텐구의 전투 시작과 같은 직접 호출(렌더 스레드로 미루는 것도 같음)
		//PrisonBossLevel.progress() case START 확인
		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				Music.INSTANCE.play( Assets.Music.PRISON_BOSS, true );
			}
		} );
	}

	private void forgetOutsideCluster() {
		buildFlagMaps();
		cleanWalls();
		BArray.setFalse( visited );
		BArray.setFalse( mapped );
		GameScene.resetMap();
		Dungeon.observe();
	}

	public void onShinobiTeleport( int newShinobiRoom, boolean phaseTwo ) {
		int heroRoom = roomOf( Dungeon.hero.pos );

		resetRoomStates();
		clearDecoys();

		if (phaseTwo && !doorsOpened) {
			removeAllDoors();
			doorsOpened = true;
		}

		for (int i = 0; i < ROOMS.length; i++) {
			if (i != newShinobiRoom && i != heroRoom) spawnDecoy( i );
		}

		//영웅이 문 위에 있으면 heroRoom은 -1(roomOf 확인). punishDecoyRoom()도 이미 막는 같은 예외 상황
		//그 순간이동 한 번은 함정을 건너뛰어도 문제없음
		//2페이즈에 막 없어진 문 위에 오래 서 있을 순 없음
		if (phaseTwo) {
			if (heroRoom != -1) {
				spawnGas( heroRoom );
				Shinobi.triggerRockfall( shinobi, roomInteriorCells( heroRoom ) );
				for (int n : neighborsOf( heroRoom )) {
					Shinobi.triggerRockfall( shinobi, roomInteriorCells( n ) );
				}
			}
		} else {
			for (int i = 0; i < ROOMS.length; i++) {
				armedRooms[i] = false;
			}
			if (heroRoom != -1) {
				armedRooms[heroRoom] = true;
			}
			ArrayList<Integer> candidates = new ArrayList<>();
			for (int i = 0; i < ROOMS.length; i++) {
				if (i != newShinobiRoom && i != heroRoom) candidates.add( i );
			}
			if (!candidates.isEmpty()) {
				armedRooms[ Random.element( candidates ) ] = true;
			}
		}
	}

	private void clearDecoys() {
		for (Shinobi.Decoy decoy : decoys) {
			if (decoy.isAlive()) Actor.remove( decoy );
			mobs.remove( decoy );
			if (decoy.sprite != null) decoy.sprite.killAndErase();
		}
		decoys.clear();
	}

	private void spawnDecoy( int room ) {
		Shinobi.Decoy decoy = new Shinobi.Decoy();
		//진짜 시노비의 체력 바와 똑같이 맞춤
		//안 그러면 한 대 치기도 전에 체력 바만 봐도 어느 쪽이 허수아비인지 알 수 있음
		decoy.HT = shinobi.HT;
		decoy.HP = shinobi.HP;
		decoy.pos = roomCenter( room );
		decoy.state = decoy.HUNTING;
		GameScene.add( decoy, 1 );
		decoys.add( decoy );
	}

	public void punishDecoyRoom( int room ) {
		if (room == -1) return;
		Shinobi.triggerRockfall( shinobi, roomInteriorCells( room ) );
		GameScene.add( Blob.seed( roomCenter( room ), GAS_VOLUME, CorrosiveGas.class ).setStrength( 3 ) );
	}

	private void resetRoomStates() {
		for (Rect r : ROOMS) {
			for (int y = r.top + 1; y < r.bottom - 1; y++) {
				for (int x = r.left + 1; x < r.right - 1; x++) {
					int cell = x + width() * y;
					for (Blob b : blobs.values()) {
						b.clear( cell );
					}
					Heap h = heaps.get( cell );
					if (h != null) {
						storedItems.addAll( h.items );
						h.destroy();
					}
				}
			}
		}
	}

	//200이면 확산이 방 안쪽 25칸 전부에 닿고도 몇 턴 여유가 있음
	//150 아래면 모서리에 닿기 전에 사라짐
	private static final int GAS_VOLUME = 200;

	private void spawnGas( int room ) {
		GameScene.add( Blob.seed( roomCenter( room ), GAS_VOLUME, ToxicGas.class ) );
	}

	//2페이즈부터 덩어리 전체가 하나의 열린 공간
	//낙석 폭발은 문 칸에 닿지 못함(방이 실제로 가진 5x5 안쪽 밖이라서)
	//그걸 특수 처리하는 대신 그 시점엔 문을 아예 없앰
	private void removeAllDoors() {
		for (Point d : new Point[]{ DOOR_TL_TR, DOOR_TL_BL, DOOR_TR_BR, DOOR_BL_BR }) {
			int cell = pointToCell( d );
			set( cell, Terrain.EMPTY );
			GameScene.updateMap( cell );
		}
	}

	@Override
	public void unseal() {
		super.unseal();

		fighting = false;
		clearDecoys();

		//텐구의 WON 전환과 같은 페이드 아웃(PrisonBossLevel.progress() case FIGHT_ARENA 확인)
		//playLevelMusic()의 locked 검사는 다음에 실제로 호출될 때(예: 나중에 레벨에 다시 들어올 때)에야 일반 곡으로 돌아감
		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				Music.INSTANCE.fadeOut( 5f, new Callback() {
					@Override
					public void call() {
						Music.INSTANCE.end();
					}
				} );
			}
		} );

		//시노비가 발동했지만 떨어지는 걸 못 보고 죽은 낙석은
		//죽어도 자기 대기 버프를 떼지 않아서 먼지 낙하 효과를 영원히 쏟아냄
		//(Char.destroy()가 떼는 건 다른 캐릭터가 가진, 그를 대상으로 하는 버프뿐. 예: 매혹/두려움)
		if (shinobi != null) {
			for (Shinobi.ShinobiRockfall rockfall : new ArrayList<>( shinobi.buffs( Shinobi.ShinobiRockfall.class ) )) {
				rockfall.detach();
			}
		}

		set( pointToCell( ENTRY_DOOR ), Terrain.DOOR );
		set( pointToCell( EXIT_DOOR ), Terrain.DOOR );
		forgetOutsideCluster();

		int entrance = pointToCell( ENTRANCE_POINT );
		int exit = pointToCell( EXIT_POINT );
		transitions.add( new LevelTransition( this, entrance, LevelTransition.Type.REGULAR_ENTRANCE ) );
		transitions.add( new LevelTransition( this, exit, LevelTransition.Type.REGULAR_EXIT ) );

		for (Item item : storedItems) {
			drop( item, roomCenter( ROOM_TL ) );
		}
		storedItems.clear();
	}

	private static final String ELEMENT = "element";
	private static final String FIGHT_TRIGGERED = "fight_triggered";
	private static final String FIGHTING = "fighting";
	private static final String DOORS_OPENED = "doors_opened";
	private static final String ARMED_ROOMS = "armed_rooms";
	private static final String STORED_ITEMS = "stored_items";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( ELEMENT, element.name() );
		bundle.put( FIGHT_TRIGGERED, fightTriggered );
		bundle.put( FIGHTING, fighting );
		bundle.put( DOORS_OPENED, doorsOpened );
		bundle.put( ARMED_ROOMS, armedRooms );
		bundle.put( STORED_ITEMS, storedItems );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		fightTriggered = bundle.getBoolean( FIGHT_TRIGGERED );
		fighting = bundle.getBoolean( FIGHTING );
		doorsOpened = bundle.getBoolean( DOORS_OPENED );
		if (bundle.contains( ARMED_ROOMS )) {
			boolean[] restored = bundle.getBooleanArray( ARMED_ROOMS );
			System.arraycopy( restored, 0, armedRooms, 0, armedRooms.length );
		}
		if (bundle.contains( ELEMENT )) {
			element = ElementalOrb.Element.valueOf( bundle.getString( ELEMENT ) );
		}
		for (Bundlable item : bundle.getCollection( STORED_ITEMS )) {
			storedItems.add( (Item) item );
		}
		if (fighting) {
			//몹은 레벨이 로드된 뒤에야 액터에 합류함
			for (Mob mob : mobs) {
				if (mob instanceof Shinobi) shinobi = (Shinobi) mob;
				else if (mob instanceof Shinobi.Decoy) decoys.add( (Shinobi.Decoy) mob );
			}
		}
	}
}
