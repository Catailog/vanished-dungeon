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
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.TestMode;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.actors.blobs.ConfusionGas;
import dev.catailog.vanisheddungeon.actors.blobs.ParalyticGas;
import dev.catailog.vanisheddungeon.actors.blobs.SmokeScreen;
import dev.catailog.vanisheddungeon.actors.blobs.ToxicGas;
import dev.catailog.vanisheddungeon.actors.mobs.Iason;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.LostBackpack;
import dev.catailog.vanisheddungeon.items.weapon.missiles.MissileWeapon;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.levels.painters.AlchemyPainter;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.levels.rooms.Room;
import dev.catailog.vanisheddungeon.levels.rooms.secret.SecretLaboratoryRoom;
import dev.catailog.vanisheddungeon.levels.rooms.secret.SecretRoom;
import dev.catailog.vanisheddungeon.levels.rooms.special.LaboratoryRoom;
import dev.catailog.vanisheddungeon.levels.rooms.special.SpecialRoom;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.levels.rooms.standard.AthanorRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.CarboyStoreRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.DistilleryRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.FiltrationRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.GrimoireLibraryRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.HerbDryingRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.LavenderGardenRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.StandardRoom;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import dev.catailog.vanisheddungeon.levels.traps.AlarmTrap;
import dev.catailog.vanisheddungeon.levels.traps.ChillingTrap;
import dev.catailog.vanisheddungeon.levels.traps.ConfusionTrap;
import dev.catailog.vanisheddungeon.levels.traps.OozeTrap;
import dev.catailog.vanisheddungeon.levels.traps.ShockingTrap;
import dev.catailog.vanisheddungeon.levels.traps.TeleportationTrap;
import dev.catailog.vanisheddungeon.levels.traps.ToxicTrap;
import dev.catailog.vanisheddungeon.levels.traps.WornDartTrap;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.PointF;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;

public class IasonLevel extends RegularLevel {

	public static final int HALL_BRANCH = 1;

	public static final int VIEW_DISTANCE = 24;

	public static final Class<? extends StandardRoom>[] IASON_ROOMS = StandardRoom.withCommonRooms(
			LavenderGardenRoom.class, CarboyStoreRoom.class, GrimoireLibraryRoom.class, AthanorRoom.class, FiltrationRoom.class );

	private static final float[] IASON_CHANCES = {8, 8, 8, 8, 8, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1};

	//연금술 솥이 있는 고정 방. 둘 중 하나가 늘 나온다
	@SuppressWarnings("unchecked")
	private static final Class<? extends StandardRoom>[] CAULDRON_ROOMS = new Class[]{
			DistilleryRoom.class, HerbDryingRoom.class
	};

	//방 표는 1층 이상 기준으로 쓰여 있어서 0층도 1층처럼 방을 뽑음
	private static final int TABLE_DEPTH = 1;

	{
		color1 = 0x6a8e1e;
		color2 = 0x74961c;
	}

	public static LevelTransition wayUp( Level firstFloor, int cell ) {
		return new LevelTransition( firstFloor, cell, LevelTransition.Type.SURFACE, 0, HALL_BRANCH, LevelTransition.Type.REGULAR_EXIT );
	}

	@Override
	protected Class<?> textClass() {
		return IasonLevel.class;
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_ALCHEMY;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_ALCHEMY;
	}

	@Override
	public String featuresTex() {
		return Assets.Environment.TERRAIN_FEATURES_ALCHEMY;
	}

	@Override
	public String raisedTerrainTex() {
		return Assets.Environment.RAISED_TERRAIN_ALCHEMY;
	}

	@Override
	public void playLevelMusic() {
		if (Iason.fightActive()) {
			//저장 후 전투 도중에 로드했을 때 전투를 이어 가게 하는 것도 이거
			Iason.onFightEntered();
			Iason.playMusic();
		} else {
			Music.INSTANCE.end();
		}
	}

	@Override
	protected int standardRooms( boolean forceMax ) {
		if (forceMax) return 6;
		return 4 + Random.chances( new float[]{ 1, 3, 1 } );
	}

	@Override
	protected StandardRoom createStandardRoom() {
		return StandardRoom.createRoom( IASON_ROOMS, IASON_CHANCES );
	}

	@Override
	public Class<? extends StandardRoom>[] standardRoomClasses() {
		Class<? extends StandardRoom>[] all = Arrays.copyOf( IASON_ROOMS, IASON_ROOMS.length + CAULDRON_ROOMS.length );
		System.arraycopy( CAULDRON_ROOMS, 0, all, IASON_ROOMS.length, CAULDRON_ROOMS.length );
		return all;
	}

	//방 표를 뽑는 동안 깊이를 1층으로 두지만, 입구는 1층 시작 자리의 빈 방이 아니라 자기 방이다
	@Override
	protected StandardRoom createEntranceRoom() {
		return createStairRoom().asEntrance();
	}

	@Override
	protected StandardRoom createStairRoom() {
		return StandardRoom.createStairRoom( IASON_ROOMS, IASON_CHANCES );
	}

	@Override
	protected int specialRooms( boolean forceMax ) {
		if (forceMax) return 2;
		return 1 + Random.chances( new float[]{ 1, 4 } );
	}

	@Override
	protected ArrayList<Room> initRooms() {
		int depth = Dungeon.depth;
		Dungeon.depth = TABLE_DEPTH;
		try {
			ArrayList<Room> rooms = super.initRooms();
			for (int i = 0; i < rooms.size(); i++) {
				if (rooms.get( i ) instanceof LaboratoryRoom) rooms.set( i, SpecialRoom.createRoom() );
				while (rooms.get( i ) instanceof SecretLaboratoryRoom) rooms.set( i, SecretRoom.createRoom() );
			}
			rooms.add( Reflection.newInstance( CAULDRON_ROOMS[Random.Int( CAULDRON_ROOMS.length )] ) );
			return rooms;
		} finally {
			Dungeon.depth = depth;
		}
	}

	//이 층의 연금술 솥에서는 늘 김이 오른다
	@Override
	public Group addVisuals() {
		super.addVisuals();
		for (int i = 0; i < length(); i++) {
			if (map[i] != Terrain.ALCHEMY) continue;
			PointF p = DungeonTilemap.tileToWorld( i );
			Emitter steam = new Emitter();
			steam.pos( p.x + 4, p.y + 2, 8, 4 );
			steam.pour( Speck.factory( Speck.STEAM ), 0.5f );
			visuals.add( steam );
		}
		return visuals;
	}

	@Override
	protected Painter painter() {
		return new AlchemyPainter()
				.setWater( 0.25f, 5 )
				.setGrass( 0.15f, 4 )
				.setTraps( nTraps(), trapClasses(), trapChances() );
	}

	@Override
	protected Class<?>[] trapClasses() {
		return new Class<?>[]{
				ChillingTrap.class, ShockingTrap.class, ToxicTrap.class, WornDartTrap.class,
				AlarmTrap.class, OozeTrap.class, ConfusionTrap.class, TeleportationTrap.class };
	}

	@Override
	protected float[] trapChances() {
		return new float[]{ 4, 4, 4, 4, 2, 2, 1, 1 };
	}

	@Override
	protected boolean build() {
		boolean built = super.build();
		if (!built) return false;
		//방 테스트 층의 계단은 그 층 번호의 위아래 층으로 이어진 그대로 둔다
		if (TestMode.isRoomGallery( this )) return true;

		for (LevelTransition transition : transitions.toArray( new LevelTransition[0] )) {
			if (transition.type == LevelTransition.Type.REGULAR_EXIT) {
				transition.destDepth = 1;
				transition.destBranch = 0;
				transition.destType = LevelTransition.Type.SURFACE;
			} else if (transition.type == LevelTransition.Type.REGULAR_ENTRANCE) {
				Painter.set( this, transition.cell(), floorAt( transition.cell() ) );
				transitions.remove( transition );
			}
		}
		return true;
	}

	//이아손과 싸우는 동안에는 내려가는 계단이 보이지 않는다
	@Override
	public void seal() {
		if (locked) return;
		super.seal();
		setStairs( Terrain.EXIT, Terrain.EMPTY );
	}

	@Override
	public void unseal() {
		if (!locked) return;
		super.unseal();
		setStairs( Terrain.EMPTY, Terrain.EXIT );
	}

	private void setStairs( int from, int to ) {
		int exit = exit();
		if (map[exit] != from) return;
		if (to == Terrain.EXIT && plants.get( exit ) != null) uproot( exit );
		set( exit, to );
		GameScene.updateMap( exit );
	}

	@Override
	public Mob createMob() {
		return null;
	}

	@Override
	public Actor addRespawner() {
		return null;
	}

	@Override
	protected void createMobs() {
		if (Statistics.iasonDone) return;

		Iason boss = new Iason();
		boss.state = boss.HUNTING;
		boss.pos = bossCell( boss );
		mobs.add( boss );

		if (map[boss.pos] == Terrain.HIGH_GRASS || map[boss.pos] == Terrain.FURROWED_GRASS) {
			map[boss.pos] = Terrain.GRASS;
			losBlocking[boss.pos] = false;
		}
	}

	private int bossCell( Mob boss ) {
		PathFinder.buildDistanceMap( exit(), passable );
		int best = -1;
		for (Room room : rooms) {
			if (!(room instanceof StandardRoom) || room == roomEntrance || room == roomExit) continue;
			for (int tries = 0; tries < 30; tries++) {
				int cell = pointToCell( room.random( 1 ) );
				if (PathFinder.distance[cell] == Integer.MAX_VALUE
						|| !passable[cell] || solid[cell]
						|| findMob( cell ) != null
						|| traps.get( cell ) != null || plants.get( cell ) != null
						|| !room.canPlaceCharacter( cellToPoint( cell ), this )) {
					continue;
				}
				if (best == -1 || PathFinder.distance[cell] > PathFinder.distance[best]) best = cell;
				break;
			}
		}
		return best != -1 ? best : randomRespawnCell( boss );
	}

	//싸움만 하는 다른 숨겨진 보스의 층과 달리 처음부터 아이템이 깔려 있다. 줍지 않은 그 아이템까지 주지는 않는다
	@Override
	public ArrayList<Item> getItemsToPreserveFromSealedResurrect() {
		ArrayList<Item> left = new ArrayList<>();
		for (Item i : super.getItemsToPreserveFromSealedResurrect()) {
			if (i.pickedUp || i.droppedByHero || i.droppedByMonster || i instanceof LostBackpack
					|| (i instanceof MissileWeapon && ((MissileWeapon) i).thrownByHero)) {
				left.add( i );
			}
		}
		return left;
	}

	@Override
	protected boolean breaksObstacles() {
		return true;
	}

	//0층에는 본 층이 없어 이 층의 열쇠가 다른 층의 열쇠와 섞이지 않는다
	@Override
	public boolean keysWork() {
		return true;
	}

	@Override
	public int breakEffects( int terrain ) {
		return terrain == Terrain.REGION_DECO_ALT ? BREAK_GAS : 0;
	}

	//유리 대병이 깨지면 담겨 있던 약물이 가스로 피어오른다. 어떤 가스인지는 칸마다 시드로 정한다
	@Override
	public void shatter( int cell ) {
		boolean vial = map[cell] == Terrain.REGION_DECO_ALT;
		super.shatter( cell );
		if (!vial) return;
		Random.pushGenerator( Dungeon.seedCurDepth() + cell );
		int kind = Random.Int( 4 );
		Random.popGenerator();
		switch (kind) {
			case 0: GameScene.add( Blob.seed( cell, 400, ToxicGas.class ) ); break;
			case 1: GameScene.add( Blob.seed( cell, 400, ConfusionGas.class ) ); break;
			case 2: GameScene.add( Blob.seed( cell, 300, ParalyticGas.class ) ); break;
			default: GameScene.add( Blob.seed( cell, 400, SmokeScreen.class ) ); break;
		}
	}
}
