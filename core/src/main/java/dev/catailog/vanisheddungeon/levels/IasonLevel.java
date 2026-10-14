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
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.mobs.Iason;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.levels.painters.AlchemyPainter;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.levels.rooms.Room;
import dev.catailog.vanisheddungeon.levels.rooms.secret.SecretLaboratoryRoom;
import dev.catailog.vanisheddungeon.levels.rooms.secret.SecretRoom;
import dev.catailog.vanisheddungeon.levels.rooms.special.LaboratoryRoom;
import dev.catailog.vanisheddungeon.levels.rooms.special.SpecialRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.StandardRoom;
import dev.catailog.vanisheddungeon.levels.traps.AlarmTrap;
import dev.catailog.vanisheddungeon.levels.traps.ChillingTrap;
import dev.catailog.vanisheddungeon.levels.traps.ConfusionTrap;
import dev.catailog.vanisheddungeon.levels.traps.OozeTrap;
import dev.catailog.vanisheddungeon.levels.traps.ShockingTrap;
import dev.catailog.vanisheddungeon.levels.traps.TeleportationTrap;
import dev.catailog.vanisheddungeon.levels.traps.ToxicTrap;
import dev.catailog.vanisheddungeon.levels.traps.WornDartTrap;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class IasonLevel extends RegularLevel {

	public static final int HALL_BRANCH = 1;

	public static final int VIEW_DISTANCE = 24;

	//방 표는 1층 이상 기준으로 쓰여 있어서 0층도 1층처럼 방을 뽑음
	private static final int TABLE_DEPTH = 1;

	{
		color1 = 0x6b4a2e;
		color2 = 0xb87333;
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
			return rooms;
		} finally {
			Dungeon.depth = depth;
		}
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

		for (LevelTransition transition : transitions.toArray( new LevelTransition[0] )) {
			if (transition.type == LevelTransition.Type.REGULAR_EXIT) {
				transition.destDepth = 1;
				transition.destBranch = 0;
				transition.destType = LevelTransition.Type.SURFACE;
			} else if (transition.type == LevelTransition.Type.REGULAR_ENTRANCE) {
				map[transition.cell()] = Terrain.EMPTY;
				transitions.remove( transition );
			}
		}
		return true;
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

	@Override
	public void buildFlagMaps() {
		super.buildFlagMaps();
		for (int i = 0; i < length(); i++) {
			if (map[i] == Terrain.REGION_DECO) {
				flamable[i] = true;
			}
		}
	}

	//작업대는 타서 잿불이 됨. 지형 자체는 인화성이 아니라서 기반 클래스는 그냥 놔둠
	@Override
	public void destroy( int pos ) {
		if (map[pos] == Terrain.REGION_DECO) {
			set( pos, Terrain.EMBERS );
		}
		super.destroy( pos );
	}
}
