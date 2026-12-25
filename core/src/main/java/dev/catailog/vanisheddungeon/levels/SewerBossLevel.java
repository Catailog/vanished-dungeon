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
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.mobs.Goo;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.levels.builders.Builder;
import dev.catailog.vanisheddungeon.levels.builders.FigureEightBuilder;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.levels.painters.SewerPainter;
import dev.catailog.vanisheddungeon.levels.rooms.Room;
import dev.catailog.vanisheddungeon.levels.rooms.secret.RatKingRoom;
import dev.catailog.vanisheddungeon.levels.rooms.sewerboss.GooBossRoom;
import dev.catailog.vanisheddungeon.levels.rooms.sewerboss.SewerBossEntranceRoom;
import dev.catailog.vanisheddungeon.levels.rooms.sewerboss.SewerBossExitRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.StandardRoom;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class SewerBossLevel extends SewerLevel {

	@Override
	protected boolean breaksDespiteBoss( int cell ) {
		return true;
	}

	{
		color1 = 0x48763c;
		color2 = 0x59994a;
	}
	
	@Override
	public void playLevelMusic() {
		if (locked){
			Music.INSTANCE.play(Assets.Music.SEWERS_BOSS, true);
			return;
		}

		boolean gooAlive = false;
		for (Mob m : mobs){
			if (m instanceof Goo) {
				gooAlive = true;
				break;
			}
		}

		if (gooAlive){
			Music.INSTANCE.end();
		} else {
			Music.INSTANCE.playTracks(SewerLevel.SEWER_TRACK_LIST, SewerLevel.SEWER_TRACK_CHANCES, false);
		}

	}

	@Override
	protected ArrayList<Room> initRooms() {
		ArrayList<Room> initRooms = new ArrayList<>();
		
		initRooms.add( roomEntrance = new SewerBossEntranceRoom() );
		initRooms.add( roomExit = new SewerBossExitRoom() );
		
		int standards = standardRooms(true);
		for (int i = 0; i < standards; i++) {
			StandardRoom s = StandardRoom.createRoom();
			//force to normal size
			s.setSizeCat(0, 0);
			initRooms.add(s);
		}
		
		GooBossRoom gooRoom = GooBossRoom.randomGooRoom();
		initRooms.add(gooRoom);
		((FigureEightBuilder)builder).setLandmarkRoom(gooRoom);
		initRooms.add(new RatKingRoom());
		return initRooms;
	}
	
	@Override
	protected int standardRooms(boolean forceMax) {
		if (forceMax) return 3;
		//2 to 3, average 2.5
		return 2+Random.chances(new float[]{1, 1});
	}

	//보스층은 원작처럼 일반 방을 개수로 센다
	@Override
	protected float standardAreaPerSlot() {
		return 0;
	}
	
	protected Builder builder(){
		return new FigureEightBuilder()
				.setLoopShape( 2 , Random.Float(0.3f, 0.8f), 0f)
				.setPathLength(1f, new float[]{1})
				.setTunnelLength(new float[]{1, 2}, new float[]{1});
	}
	
	@Override
	protected Painter painter() {
		return new SewerPainter()
				.setWater(0.50f, 5)
				.setGrass(0.20f, 4)
				.setTraps(nTraps(), trapClasses(), trapChances());
	}
	
	protected int nTraps() {
		return 0;
	}

	//구와 싸우는 방의 중앙. 여기서 스민테우스가 나타남(Smintheus.begin() 참고).
	//방은 저장되지 않으므로 방이 자리 잡은 뒤 레벨을 만들 때 기록해 둠
	private int arenaCenter = -1;

	@Override
	protected void createMobs() {
		for (Room r : rooms){
			if (r instanceof GooBossRoom){
				arenaCenter = pointToCell(r.center());
				break;
			}
		}
	}

	//스민테우스가 나타나는 곳. 투기장 중앙, 아니면 가장 가까운 빈 칸.
	//투기장 위치를 기록하기 전에 만든 레벨은 아래 계단을 씀
	public int arenaCenter( Char ch ){
		int from = arenaCenter >= 0 ? arenaCenter : exit();
		PathFinder.buildDistanceMap( from, passable );
		int best = -1;
		for (int cell = 0; cell < length(); cell++){
			if (PathFinder.distance[cell] == Integer.MAX_VALUE || Actor.findChar(cell) != null) continue;
			if (!passable[cell] || (Char.hasProp(ch, Char.Property.LARGE) && !openSpace[cell])) continue;
			if (best == -1 || PathFinder.distance[cell] < PathFinder.distance[best]) best = cell;
		}
		return best == -1 ? from : best;
	}
	
	public Actor addRespawner() {
		return null;
	}
	
	@Override
	protected void createItems() {
		Random.pushGenerator(Random.Long());
			ArrayList<Item> bonesItems = Bones.get();
			if (bonesItems != null) {
				int pos;
				do {
					pos = pointToCell(roomEntrance.random());
				} while (pos == entrance() || solid[pos]);
				for (Item i : bonesItems) {
					drop(i, pos).setHauntedIfCursed().type = Heap.Type.REMAINS;
				}
			}
		Random.popGenerator();
	}

	@Override
	public int randomRespawnCell( Char ch ) {
		ArrayList<Integer> candidates = new ArrayList<>();
		for (Point p : roomEntrance.getPoints()){
			int cell = pointToCell(p);
			if (passable[cell]
					&& roomEntrance.inside(p)
					&& Actor.findChar(cell) == null
					&& (!Char.hasProp(ch, Char.Property.LARGE) || openSpace[cell])){
				candidates.add(cell);
			}
		}

		if (candidates.isEmpty()){
			return -1;
		} else {
			return Random.element(candidates);
		}
	}

	
	public void seal() {
		if (!locked) {

			super.seal();
			setStairs( Terrain.EMPTY, Terrain.WALL );

			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					Music.INSTANCE.play(Assets.Music.SEWERS_BOSS, true);
				}
			});
		}
	}
	
	//보스와 싸우는 동안에는 올라가는 계단과 내려가는 구멍이 모두 보이지 않는다
	private void setStairs( int entranceTerrain, int exitTerrain ) {
		int entrance = entrance();
		if (map[entrance] != entranceTerrain) {
			if (entranceTerrain == Terrain.ENTRANCE && plants.get( entrance ) != null) uproot( entrance );
			set( entrance, entranceTerrain );
			GameScene.updateMap( entrance );
			CellEmitter.get( entrance ).burst( Speck.factory( Speck.WOOL ), 8 );
		}
		int exit = exit();
		if (map[exit] == Terrain.LOCKED_EXIT || map[exit] == Terrain.WALL) {
			set( exit, exitTerrain );
			//덧그림은 구멍 위아래 칸에도 걸쳐 있다
			GameScene.updateMap();
		}
		Dungeon.observe();
	}

	public void unseal() {
		if (locked) {

			super.unseal();
			setStairs( Terrain.ENTRANCE, Terrain.LOCKED_EXIT );

			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					Music.INSTANCE.fadeOut(5f, new Callback() {
						@Override
						public void call() {
							Music.INSTANCE.end();
						}
					});
				}
			});
		}
	}
	
	@Override
	public Group addVisuals() {
		super.addVisuals();
		if (map[exit()-1] != Terrain.WALL_DECO) visuals.add(new PrisonLevel.Torch(exit()-1));
		if (map[exit()+1] != Terrain.WALL_DECO) visuals.add(new PrisonLevel.Torch(exit()+1));
		return visuals;
	}
	
	private static final String ARENA_CENTER = "arena_center";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( ARENA_CENTER, arenaCenter );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		roomExit = roomEntrance;
		arenaCenter = bundle.contains( ARENA_CENTER ) ? bundle.getInt( ARENA_CENTER ) : -1;
	}
}
