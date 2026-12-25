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

import dev.catailog.vanisheddungeon.Bones;
import dev.catailog.vanisheddungeon.Challenges;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.TestMode;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.actors.blobs.SacrificialFire;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.actors.mobs.EbonyMimic;
import dev.catailog.vanisheddungeon.actors.mobs.GoldenMimic;
import dev.catailog.vanisheddungeon.actors.mobs.Mimic;
import dev.catailog.vanisheddungeon.actors.mobs.LavaCrab;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.Statue;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Ghost;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.Torch;
import dev.catailog.vanisheddungeon.items.artifacts.Artifact;
import dev.catailog.vanisheddungeon.items.artifacts.DriedRose;
import dev.catailog.vanisheddungeon.items.food.ForbiddenFruit;
import dev.catailog.vanisheddungeon.items.food.SupplyRation;
import dev.catailog.vanisheddungeon.items.journal.DocumentPage;
import dev.catailog.vanisheddungeon.items.journal.GuidePage;
import dev.catailog.vanisheddungeon.items.journal.RegionLorePage;
import dev.catailog.vanisheddungeon.items.keys.CrystalKey;
import dev.catailog.vanisheddungeon.items.keys.GoldenKey;
import dev.catailog.vanisheddungeon.items.keys.Key;
import dev.catailog.vanisheddungeon.items.trinkets.CrackedSpyglass;
import dev.catailog.vanisheddungeon.items.trinkets.MimicTooth;
import dev.catailog.vanisheddungeon.items.trinkets.TrinketCatalyst;
import dev.catailog.vanisheddungeon.journal.Document;
import dev.catailog.vanisheddungeon.journal.Notes;
import dev.catailog.vanisheddungeon.levels.builders.Builder;
import dev.catailog.vanisheddungeon.levels.builders.FigureEightBuilder;
import dev.catailog.vanisheddungeon.levels.builders.LoopBuilder;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.levels.rooms.Room;
import dev.catailog.vanisheddungeon.levels.rooms.secret.SecretRoom;
import dev.catailog.vanisheddungeon.levels.rooms.special.MagicalFireRoom;
import dev.catailog.vanisheddungeon.levels.rooms.special.PitRoom;
import dev.catailog.vanisheddungeon.levels.rooms.special.SacrificeRoom;
import dev.catailog.vanisheddungeon.levels.rooms.special.ShopRoom;
import dev.catailog.vanisheddungeon.levels.rooms.special.SpecialRoom;
import dev.catailog.vanisheddungeon.levels.rooms.special.StatueRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.LayoutRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.StandardRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.entrance.EntranceRoom;
import dev.catailog.vanisheddungeon.levels.traps.BlazingTrap;
import dev.catailog.vanisheddungeon.levels.traps.BurningTrap;
import dev.catailog.vanisheddungeon.levels.traps.ChillingTrap;
import dev.catailog.vanisheddungeon.levels.traps.DisintegrationTrap;
import dev.catailog.vanisheddungeon.levels.traps.ExplosiveTrap;
import dev.catailog.vanisheddungeon.levels.traps.FrostTrap;
import dev.catailog.vanisheddungeon.levels.traps.PitfallTrap;
import dev.catailog.vanisheddungeon.levels.traps.Trap;
import dev.catailog.vanisheddungeon.levels.traps.WornDartTrap;
import dev.catailog.vanisheddungeon.mechanics.ShadowCaster;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;

public abstract class RegularLevel extends Level {
	
	protected ArrayList<Room> rooms;
	
	protected Builder builder;
	
	protected Room roomEntrance;
	protected Room roomExit;
	
	@Override
	protected boolean build() {

		if (TestMode.isRoomGallery(this)) return TestMode.buildRoomGallery(this);

		//1층은 런을 시작할 수 있게 빌드 가능으로 두고, 첫 하강 때 중단을 일으킴
		if (TestMode.forceLevelGenFailure() && Dungeon.depth > 1) {
			throw new LevelGenAbortedException(this);
		}

		builder = builder();

		ArrayList<Room> initRooms = initRooms();
		Random.shuffle(initRooms);

		int attempts = 0;
		Room missing = null;
		do {
			if (missing != null) initRooms.add( missing );
			if (++attempts > MAX_BUILD_ATTEMPTS) {
				throw new LevelGenAbortedException(this);
			}
			for (Room r : initRooms){
				r.neigbours.clear();
				r.connected.clear();
			}
			rooms = builder.build((ArrayList<Room>)initRooms.clone());
			missing = rooms == null ? null : missingRoom( rooms );
		} while (rooms == null || missing != null);
		
		return painter().paint(this, rooms);
		
	}
	
	//방의 자리와 크기가 정해진 뒤에도 꼭 있어야 하는데 없는 방. 있으면 더해서 다시 놓음
	protected Room missingRoom( ArrayList<Room> placed ) {
		return null;
	}

	protected ArrayList<Room> initRooms() {
		ArrayList<Room> initRooms = new ArrayList<>();
		initRooms.add ( roomEntrance = createEntranceRoom());
		Room exit = createExitRoom();
		for (int tries = 0; tries < 20 && exit.getClass() == roomEntrance.getClass(); tries++){
			exit = createExitRoom();
		}
		initRooms.add( roomExit = exit );

		//force max standard rooms and multiple by 1.5x for large levels
		int standards = standardRooms(feeling == Feeling.LARGE);
		if (feeling == Feeling.LARGE){
			standards = (int)Math.ceil(standards * 1.5f);
		}
		float areaPerSlot = standardAreaPerSlot();
		if (areaPerSlot <= 0) {
			for (int i = 0; i < standards; i++) {
				StandardRoom s;
				do {
					s = createStandardRoom();
				} while (!s.setSizeCat( standards-i ));
				i += s.sizeFactor()-1;
				initRooms.add(s);
			}
		} else {
			//방마다 크기가 달라 개수로만 세면 넓은 방이 많은 던전이 원작보다 커진다. 다음 방을 넣으면 목표 넓이를
			//반 방 넘게 넘어설 때 멈춘다
			float target = standards * areaPerSlot;
			float filled = 0;
			int slotsLeft = standards;
			while (true) {
				StandardRoom s;
				do {
					s = createStandardRoom();
				} while (!s.setSizeCat( Math.max( 1, slotsLeft ) ));
				float area = s.expectedArea();
				if (filled > 0 && filled + area / 2f > target) break;
				filled += area;
				slotsLeft -= s.sizeFactor();
				initRooms.add(s);
			}
		}
		
		for (Room r : initRooms) {
			if (r instanceof LayoutRoom) {
				((LayoutRoom) r).turn( Random.Float() < turnChance() );
				((LayoutRoom) r).mirror( Random.Int( 2 ) == 0, Random.Int( 2 ) == 0 );
			}
		}

		if (Dungeon.shopOnLevel())
			initRooms.add(new ShopRoom());

		//force max special rooms and add one more for large levels
		int specials = specialRooms(feeling == Feeling.LARGE);
		if (feeling == Feeling.LARGE){
			specials++;
		}
		SpecialRoom.initForFloor();
		for (int i = 0; i < specials; i++) {
			SpecialRoom s = SpecialRoom.createRoom();
			if (s instanceof PitRoom) specials++;
			initRooms.add(s);
		}
		
		int secrets = SecretRoom.secretsForFloor(Dungeon.depth);
		//one additional secret for secret levels
		if (feeling == Feeling.SECRETS) secrets++;
		for (int i = 0; i < secrets; i++) {
			initRooms.add(SecretRoom.createRoom());
		}
		
		return initRooms;
	}
	
	protected StandardRoom createStandardRoom(){
		return StandardRoom.createRoom();
	}

	//이 층에 나올 수 있는 일반 방 전부. 일반 방 표를 덮어쓰거나 고정 일반 방을 더하는 던전은 이것도 같게 덮어쓴다
	public Class<? extends StandardRoom>[] standardRoomClasses(){
		return StandardRoom.regionRooms( region() );
	}

	protected StandardRoom createEntranceRoom(){
		if (Dungeon.depth == 1) return new EntranceRoom();
		StandardRoom room = createStairRoom();
		//상점은 입구 방에 바로 붙는다. 고리가 입구 방의 두 벽면을 쓰므로, 문 자리가 있는 벽면이 둘뿐인 방이면
		//상점이 붙을 자리가 없어 다시 짓기를 다 써 버린다
		for (int tries = 0; tries < 20 && Dungeon.shopOnLevel() && doorFaces( room ) < 3; tries++){
			room = createStairRoom();
		}
		return room.asEntrance();
	}

	private static int doorFaces( Room room ){
		int faces = 0;
		for (int side = Room.LEFT; side <= Room.BOTTOM; side++){
			if (room.hasDoorSpot( side )) faces++;
		}
		return faces;
	}

	protected StandardRoom createExitRoom(){
		return createStairRoom().asExit();
	}

	//일반 방 표를 덮어쓴 던전은 이것도 같은 표로 덮어쓴다
	protected StandardRoom createStairRoom(){
		return StandardRoom.createStairRoom();
	}

	protected int standardRooms(boolean forceMax){
		return 0;
	}

	//일반 방 칸(크기 등급 1) 하나가 차지할 벽 안쪽 넓이. 0이면 원작처럼 일반 방을 개수로 센다.
	//던전마다 원작 같은 깊이 층의 일반 방 걸음 칸 수에 맞춘 값을 둔다
	protected float standardAreaPerSlot(){
		return 0;
	}

	//지도 방을 가로와 세로를 맞바꿔 놓을 확률. 지도 방은 대개 가로로 길어서, 던전마다 원작 층의 폭과 높이에 맞춘 값을 둔다
	protected float turnChance(){
		return 0.5f;
	}

	//방 사이 통로 방 0, 1, 2개의 몫. 빌더가 하나 뽑을 때마다 1씩 빼므로 정수로 둔다.
	//던전마다 원작 같은 깊이 층의 복도 칸 수에 맞춘 값을 둔다
	protected float[] pathTunnelChances(){
		return new float[]{2, 2, 1};
	}

	protected float[] branchTunnelChances(){
		return new float[]{1, 1, 0};
	}
	
	protected int specialRooms(boolean forceMax){
		return 0;
	}
	
	//고리를 한쪽으로 길게 늘이는 정도에 곱하는 값. 1이 원작이고, 0이면 고리가 둥글게 놓여 층이 덜 퍼진다
	protected float loopCurve(){
		return 1f;
	}

	protected int branchPlacements(){
		return 1;
	}

	//이 모드 빌더는 원작보다 층이 가로로 넓게 나와, 던전마다 원작 층의 폭과 높이에 맞춘 값을 둔다
	protected float loopStretch(){
		return 1f;
	}

	//지도 크기는 그대로 두고 복도 칸만 늘거나 준다
	protected float extraConnectionChance(){
		return 0.30f;
	}

	protected Builder builder(){
		if (Random.Int(2) == 0){
			return new LoopBuilder()
					.setLoopShape( 2 ,
							Random.Float(0f, 0.65f) * loopCurve(),
							Random.Float(0f, 0.50f))
					.setTunnelLength( pathTunnelChances(), branchTunnelChances() )
					.setExtraConnectionChance( extraConnectionChance() )
					.setBranchPlacements( branchPlacements() )
					.setLoopStretch( loopStretch() );
		} else {
			return new FigureEightBuilder()
					.setLoopShape( 2 ,
							Random.Float(0.3f, 0.8f) * loopCurve(),
							0f)
					.setTunnelLength( pathTunnelChances(), branchTunnelChances() )
					.setExtraConnectionChance( extraConnectionChance() )
					.setBranchPlacements( branchPlacements() )
					.setLoopStretch( loopStretch() );
		}

	}
	
	protected abstract Painter painter();
	
	protected int nTraps() {
		return Random.NormalIntRange( 2, 3 + (Dungeon.depth/5) );
	}
	
	protected Class<?>[] trapClasses(){
		return new Class<?>[]{WornDartTrap.class};
	}

	protected float[] trapChances() {
		return new float[]{1};
	}
	
	@Override
	public int mobLimit() {
		if (Dungeon.depth <= 1){
			if (!Statistics.amuletObtained) return 0;
			else                            return 10;
		}

		int mobs = 3 + Dungeon.depth % 5 + Random.Int(3);
		if (feeling == Feeling.LARGE){
			mobs = (int)Math.ceil(mobs * 1.33f);
		}
		return mobs;
	}
	
	@Override
	protected void createMobs() {
		//on floor 1, 8 pre-set mobs are created so the player can get level 2.
		int mobsToSpawn = Dungeon.depth == 1 ? 8 : mobLimit();

		ArrayList<Room> stdRooms = new ArrayList<>();
		for (Room room : rooms) {
			if (room instanceof StandardRoom) {
				for (int i = 0; i < ((StandardRoom) room).mobSpawnWeight(); i++) {
					stdRooms.add(room);
				}
			}
		}
		Random.shuffle(stdRooms);
		Iterator<Room> stdRoomIter = stdRooms.iterator();

		//enemies cannot be within a 8-tile FOV or 8-tile open space walk from the entrance
		boolean[] entranceFOV = new boolean[length()];
		Point c = cellToPoint(entrance());
		ShadowCaster.castShadow(c.x, c.y, width(), entranceFOV, losBlocking, 8);

		boolean[] entranceWalkable = BArray.not(solid, null);

		//doors within the entrance room are ignored for this walk, but doors on the edge are not
		for (int y = roomEntrance.top+1; y < roomEntrance.bottom; y++){
			for (int x = roomEntrance.left+1; x < roomEntrance.right; x++){
				int cell = x + y*width();
				if (passable[cell]){
					entranceWalkable[cell] = true;
				}
			}
		}

		PathFinder.buildDistanceMap(entrance(), entranceWalkable, 8);

		Mob mob = null;
		while (mobsToSpawn > 0) {
			if (mob == null) mob = createMob();
			Room roomToSpawn;
			
			if (!stdRoomIter.hasNext()) {
				stdRoomIter = stdRooms.iterator();
			}
			roomToSpawn = stdRoomIter.next();

			if (mob instanceof LavaCrab) {
				boolean[] tooClose = new boolean[length()];
				for (int i = 0; i < tooClose.length; i++) {
					tooClose[i] = entranceFOV[i] || PathFinder.distance[i] != Integer.MAX_VALUE;
				}
				mob.pos = randomMoltenDrossCell(tooClose);
				if (mob.pos == -1) {
					mob = null;
					continue;
				}
				mobsToSpawn--;
				mobs.add(mob);
				mob = null;
				continue;
			}

			int tries = 30;
			do {
				mob.pos = pointToCell(roomToSpawn.random());
				tries--;
			} while (tries >= 0 && (findMob(mob.pos) != null
					|| entranceFOV[mob.pos] || PathFinder.distance[mob.pos] != Integer.MAX_VALUE
					|| !passable[mob.pos]
					|| solid[mob.pos]
					|| !roomToSpawn.canPlaceCharacter(cellToPoint(mob.pos), this)
					|| mob.pos == exit()
					|| traps.get(mob.pos) != null || plants.get(mob.pos) != null
					|| (!openSpace[mob.pos] && mob.properties().contains(Char.Property.LARGE))));

			if (tries >= 0) {
				mobsToSpawn--;
				mobs.add(mob);
				mob = null;

				//chance to add a second mob to this room, except on floor 1
				if (Dungeon.depth > 1 && mobsToSpawn > 0 && Random.Int(4) == 0){
					mob = createMob();
					if (mob instanceof LavaCrab) continue;

					tries = 30;
					do {
						mob.pos = pointToCell(roomToSpawn.random());
						tries--;
					} while (tries >= 0 && (findMob(mob.pos) != null
							|| entranceFOV[mob.pos] || PathFinder.distance[mob.pos] != Integer.MAX_VALUE
							|| !passable[mob.pos]
							|| solid[mob.pos]
							|| !roomToSpawn.canPlaceCharacter(cellToPoint(mob.pos), this)
							|| mob.pos == exit()
							|| traps.get(mob.pos) != null || plants.get(mob.pos) != null
							|| (!openSpace[mob.pos] && mob.properties().contains(Char.Property.LARGE))));

					if (tries >= 0) {
						mobsToSpawn--;
						mobs.add(mob);
						mob = null;
					}
				}
			}
		}

		for (Mob m : mobs){
			if (map[m.pos] == Terrain.HIGH_GRASS || map[m.pos] == Terrain.FURROWED_GRASS) {
				map[m.pos] = Terrain.GRASS;
				losBlocking[m.pos] = false;
			}

		}

	}

	//enemies cannot be within a 8-tile FOV or 8-tile open space walk from the entrance
	private boolean[] nearEntrance() {
		boolean[] near = new boolean[length()];
		Point c = cellToPoint(entrance());
		ShadowCaster.castShadow(c.x, c.y, width(), near, losBlocking, 8);

		boolean[] entranceWalkable = BArray.not(solid, null);

		//doors within the entrance room are ignored for this walk, but doors on the edge are not
		for (int y = roomEntrance.top+1; y < roomEntrance.bottom; y++){
			for (int x = roomEntrance.left+1; x < roomEntrance.right; x++){
				int cell = x + y*width();
				if (passable[cell]){
					entranceWalkable[cell] = true;
				}
			}
		}

		PathFinder.buildDistanceMap(entrance(), entranceWalkable, 8);
		for (int i = 0; i < near.length; i++) {
			near[i] |= PathFinder.distance[i] != Integer.MAX_VALUE;
		}
		return near;
	}

	private static final long GIANT_SALT = 8317L;

	//누가 거대한 강화 개체가 되는지는 그때까지 나온 적의 수를 따르므로, 자리를 정할 때 큰 몸으로 치면
	//같은 시드의 층이 진행에 따라 달라진다. 다 놓은 뒤에 좁은 자리에 선 것만 따로의 난수로 옮긴다
	@Override
	protected void settleGiants() {
		ArrayList<Mob> giants = new ArrayList<>();
		for (Mob mob : mobs) {
			if (Char.hasProp( mob, Char.Property.LARGE ) && !mob.bornLarge()
					&& !openSpace[mob.pos] && !(mob instanceof LavaCrab)) {
				giants.add( mob );
			}
		}
		if (giants.isEmpty()) return;
		Collections.sort( giants, ( a, b ) -> a.pos - b.pos );

		boolean[] tooClose = nearEntrance();
		Random.pushGenerator( Dungeon.seedCurDepth() + GIANT_SALT );
		for (Mob giant : giants) {
			ArrayList<Integer> cells = new ArrayList<>();
			for (int cell = 0; cell < length(); cell++) {
				if (!openSpace[cell] || !passable[cell] || solid[cell] || tooClose[cell]
						|| map[cell] == Terrain.HIGH_GRASS || map[cell] == Terrain.FURROWED_GRASS
						|| cell == exit() || findMob( cell ) != null || heaps.get( cell ) != null
						|| traps.get( cell ) != null || plants.get( cell ) != null) continue;
				Room room = room( cell );
				if (room instanceof StandardRoom && ((StandardRoom) room).mobSpawnWeight() > 0
						&& room.canPlaceCharacter( cellToPoint( cell ), this )) {
					cells.add( cell );
				}
			}
			if (!cells.isEmpty()) giant.pos = Random.element( cells );
		}
		Random.popGenerator();
	}

	private int randomMoltenDrossCell( boolean[] excluded ) {
		ArrayList<Integer> candidates = new ArrayList<>();
		for (int cell = 0; cell < length(); cell++) {
			if (water[cell] && passable[cell] && !solid[cell] && !excluded[cell]
					&& cell != exit()
					&& Actor.findChar( cell ) == null && findMob( cell ) == null
					&& traps.get( cell ) == null && plants.get( cell ) == null) {
				candidates.add( cell );
			}
		}
		return candidates.isEmpty() ? -1 : Random.element( candidates );
	}

	@Override
	public int randomRespawnCell( Char ch ) {
		if (ch instanceof LavaCrab) {
			return randomMoltenDrossCell( heroFOV );
		}

		int count = 0;
		int cell = -1;

		while (true) {

			if (++count > 30) {
				return -1;
			}

			Room room = randomRoom( StandardRoom.class );
			if (room == null || room == roomEntrance) {
				continue;
			}

			cell = pointToCell(room.random(1));
			if (!heroFOV[cell]
					&& Actor.findChar( cell ) == null
					&& findMob( cell ) == null
					&& passable[cell]
					&& !solid[cell]
					&& (!Char.hasProp(ch, Char.Property.LARGE) || openSpace[cell])
					&& room.canPlaceCharacter(cellToPoint(cell), this)
					&& cell != exit()) {
				return cell;
			}

		}
	}
	
	@Override
	public int randomDestination( Char ch ) {
		
		int count = 0;
		int cell = -1;
		
		while (true) {
			
			if (++count > 30) {
				return -1;
			}
			
			Room room = Random.element( rooms );
			if (room == null) {
				continue;
			}

			ArrayList<Point> points = room.charPlaceablePoints(this);
			if (!points.isEmpty()){
				cell = pointToCell(Random.element(points));
				if (passable[cell] && (!Char.hasProp(ch, Char.Property.LARGE) || openSpace[cell])) {
					return cell;
				}
			}
			
		}
	}
	
	@Override
	protected void createItems() {
		
		// drops 3/4/5 items 60%/30%/10% of the time
		int nItems = 3 + Random.chances(new float[]{6, 3, 1});

		if (feeling == Feeling.LARGE){
			nItems += 2;
		}
		
		for (int i=0; i < nItems; i++) {

			int artifactsBefore = Generator.Category.ARTIFACT.dropped;
			Item toDrop = Generator.random();
			if (toDrop == null) continue;
			//유물이 바닥나 대신 나온 반지도 유물과 똑같이 굴려야, 앞에서 유물을 얼마나 얻었는지로 층이 달라지지 않는다
			boolean artifact = Generator.Category.ARTIFACT.dropped != artifactsBefore;

			int cell = randomDropCell();
			if (map[cell] == Terrain.HIGH_GRASS || map[cell] == Terrain.FURROWED_GRASS) {
				map[cell] = Terrain.GRASS;
				losBlocking[cell] = false;
			}

			//미믹 이빨 때문에 미믹이 될 상자. 지금 미믹으로 만들면 이빨을 지녔는지에 따라 층의 나머지가 밀린다
			Class<? extends Mimic> toothMimic = null;

			Heap.Type type = null;
			switch (Random.Int( 20 )) {
			case 0:
				type = Heap.Type.SKELETON;
				break;
			case 1:
			case 2:
			case 3:
			case 4:
				//base mimic chance is 1/20, regular chest is 4/20
				// so each +1x mimic spawn rate converts to a 25% chance here
				if (Random.Float() < (MimicTooth.mimicChanceMultiplier() - 1f)/4f) toothMimic = Mimic.class;

				type = Heap.Type.CHEST;
				break;
			case 5:
				if (Dungeon.depth > 1 && findMob(cell) == null){
					mobs.add(Mimic.spawnAt(cell, toDrop));
					continue;
				}
				type = Heap.Type.CHEST;
				break;
			default:
				type = Heap.Type.HEAP;
				break;
			}

			if ((toDrop instanceof Artifact && Random.Int(2) == 0) ||
					(toDrop.isUpgradable() && Random.Int(4 - toDrop.level()) == 0)){

				float mimicChance = 1/10f;
				float mimicRoll = Dungeon.depth > 1 ? Random.Float() : 1f;
				if (mimicRoll < mimicChance && findMob(cell) == null){
					if (artifact && !(toDrop instanceof Artifact)) {
						GoldenMimic mimic = (GoldenMimic) Mimic.spawnAt(cell, GoldenMimic.class);
						mimic.holdSpareRing(toDrop);
						mobs.add(mimic);
					} else {
						mobs.add(Mimic.spawnAt(cell, GoldenMimic.class, toDrop));
					}
				} else {
					Heap dropped = drop(toDrop, cell);
					if (heaps.get(cell) == dropped) {
						dropped.type = Heap.Type.LOCKED_CHEST;
						GoldenKey key = new GoldenKey(Dungeon.depth);
						addItemToSpawn(key);
						if (toothMimic == null && mimicRoll < mimicChance * MimicTooth.mimicChanceMultiplier()) {
							toothMimic = GoldenMimic.class;
						}
						if (toothMimic != null) becomeMimicLater(cell, toothMimic, key);
					}
				}
			} else {
				Heap dropped = drop( toDrop, cell );
				dropped.type = type;
				if (toothMimic != null) becomeMimicLater(cell, toothMimic, null);
				if (type == Heap.Type.SKELETON){
					dropped.setHauntedIfCursed();
				}
			}
			
		}

		for (Item item : itemsToSpawn) {
			int cell = randomDropCell();
			if (item instanceof TrinketCatalyst){
				drop( item, cell ).type = Heap.Type.LOCKED_CHEST;
				int keyCell = randomDropCell();
				drop( new GoldenKey(Dungeon.depth), keyCell ).type = Heap.Type.HEAP;
				if (map[keyCell] == Terrain.HIGH_GRASS || map[keyCell] == Terrain.FURROWED_GRASS) {
					map[keyCell] = Terrain.GRASS;
					losBlocking[keyCell] = false;
				}
			} else {
				drop( item, cell ).type = Heap.Type.HEAP;
			}
			if (map[cell] == Terrain.HIGH_GRASS || map[cell] == Terrain.FURROWED_GRASS) {
				map[cell] = Terrain.GRASS;
				losBlocking[cell] = false;
			}
		}

		//use separate generator(s) for this to prevent held items, meta progress, and talents from affecting levelgen
		//we can use a random long for these as they will be the same longs every time

		Random.pushGenerator( Random.Long() );
			if (Dungeon.isChallenged(Challenges.DARKNESS)){
				int cell = randomDropCell();
				if (map[cell] == Terrain.HIGH_GRASS || map[cell] == Terrain.FURROWED_GRASS) {
					map[cell] = Terrain.GRASS;
					losBlocking[cell] = false;
				}
				drop( new Torch(), cell );
				//add a second torch to help with the larger floor
				if (feeling == Feeling.LARGE){
					cell = randomDropCell();
					if (map[cell] == Terrain.HIGH_GRASS || map[cell] == Terrain.FURROWED_GRASS) {
						map[cell] = Terrain.GRASS;
						losBlocking[cell] = false;
					}
					drop( new Torch(), cell );
				}
			}
		Random.popGenerator();

		Random.pushGenerator( Random.Long() );
			ArrayList<Item> bonesItems = Bones.get();
			if (bonesItems != null) {
				int cell = randomDropCell();
				if (map[cell] == Terrain.HIGH_GRASS || map[cell] == Terrain.FURROWED_GRASS) {
					map[cell] = Terrain.GRASS;
					losBlocking[cell] = false;
				}
				for (Item i : bonesItems) {
					drop(i, cell).setHauntedIfCursed().type = Heap.Type.REMAINS;
				}
			}
		Random.popGenerator();

		Random.pushGenerator( Random.Long() );
			DriedRose rose = Dungeon.hero.belongings.getItem( DriedRose.class );
			if (rose != null && rose.isIdentified() && (!rose.cursed || rose.curseNullified()) && Ghost.Quest.completed()){
				//aim to drop 1 petal every 2 floors
				int petalsNeeded = (int) Math.ceil((float)((Dungeon.depth / 2) - rose.droppedPetals) / 3);

				for (int i=1; i <= petalsNeeded; i++) {
					//the player may miss a single petal and still max their rose.
					if (rose.droppedPetals < 11) {
						Item item = new DriedRose.Petal();
						int cell = randomDropCell();
						drop( item, cell ).type = Heap.Type.HEAP;
						if (map[cell] == Terrain.HIGH_GRASS || map[cell] == Terrain.FURROWED_GRASS) {
							map[cell] = Terrain.GRASS;
							losBlocking[cell] = false;
						}
						rose.droppedPetals++;
					}
				}
			}
		Random.popGenerator();

		//cached rations try to drop in a special room on floors 2/4/7, to a max of 2/3
		//we increment dropped by 2 for compatibility with old saves, when the talent dropped 4/6 items
		Random.pushGenerator( Random.Long() );
			if (Dungeon.hero.hasTalent(Talent.CACHED_RATIONS)){
				Talent.CachedRationsDropped dropped = Buff.affect(Dungeon.hero, Talent.CachedRationsDropped.class);
				int targetFloor = (int)(2 + dropped.count());
				if (dropped.count() > 4) targetFloor++;
				if (Dungeon.depth >= targetFloor && dropped.count() < 2 + 2*Dungeon.hero.pointsInTalent(Talent.CACHED_RATIONS)){
					int cell;
					int tries = 100;
					boolean valid;
					do {
						cell = randomDropCell(SpecialRoom.class);
						valid = cell != -1 && !(room(cell) instanceof SecretRoom)
								&& !(room(cell) instanceof ShopRoom)
								&& map[cell] != Terrain.EMPTY_SP
								&& map[cell] != Terrain.WATER
								&& map[cell] != Terrain.PEDESTAL;
					} while (tries-- > 0 && !valid);
					if (valid) {
						if (map[cell] == Terrain.HIGH_GRASS || map[cell] == Terrain.FURROWED_GRASS) {
							map[cell] = Terrain.GRASS;
							losBlocking[cell] = false;
						}
						drop(new SupplyRation(), cell).type = Heap.Type.CHEST;
						dropped.countUp(2);
					}
				}
			}
		Random.popGenerator();

		Random.pushGenerator( Random.Long() );
			if (Dungeon.hero.hasTalent(Talent.CORRUPTED_MEAL)){
				Talent.CorruptedMealDropped dropped = Buff.affect(Dungeon.hero, Talent.CorruptedMealDropped.class);
				int cap = 2 + 2*Dungeon.hero.pointsInTalent(Talent.CORRUPTED_MEAL);
				int targetFloor = (int)(2 + dropped.count());
				if (Dungeon.depth >= targetFloor && dropped.count() < cap){
					int cell = randomDropCell();
					if (map[cell] == Terrain.HIGH_GRASS || map[cell] == Terrain.FURROWED_GRASS) {
						map[cell] = Terrain.GRASS;
						losBlocking[cell] = false;
					}
					drop(new ForbiddenFruit(), cell).type = Heap.Type.HEAP;
					dropped.countUp(1);
				}
			}
		Random.popGenerator();

		long guideSeed = Random.Long();
		placeLast( () -> placeGuidePage( guideSeed ) );
		long loreSeed = Random.Long();
		placeLast( () -> placeLorePage( loreSeed ) );

		applyMimicTooth();

		//ebony mimics >:)
		Random.pushGenerator(Random.Long());
			if (Random.Float() < MimicTooth.ebonyMimicChance()){
				ArrayList<Integer> candidateCells = new ArrayList<>();
				if (Random.Int(2) == 0){
					for (Heap h : heaps.valueList()){
						if (h.type == Heap.Type.HEAP
								&& !(room(h.pos) instanceof SpecialRoom)
								&& findMob(h.pos) == null){
							candidateCells.add(h.pos);
						}
					}
				}

				if (candidateCells.isEmpty()) {
					if (Random.Int(5) == 0 && findMob(exit()) == null) {
						candidateCells.add(exit());
					} else {
						for (int i = 0; i < length(); i++) {
							if (map[i] == Terrain.DOOR && findMob(i) == null) {
								candidateCells.add(i);
							}
						}
					}
				}

				int pos = Random.element(candidateCells);
				mobs.add(Mimic.spawnAt(pos, EbonyMimic.class, false));
			}
		Random.popGenerator();

		//extra spyglass loot
		Random.pushGenerator(Random.Long());
			int items = (int)(Random.Float() + CrackedSpyglass.extraLootChance());
			for (int i = 0; i < items; i++){
				int cell = randomDropCell();
				if (map[cell] == Terrain.HIGH_GRASS || map[cell] == Terrain.FURROWED_GRASS) {
					map[cell] = Terrain.GRASS;
					losBlocking[cell] = false;
				}
				drop( Generator.randomUsingDefaults(), cell).hidden = true;
			}
		Random.popGenerator();

	}

	private void placeGuidePage( long seed ) {
		Random.pushGenerator( seed );
		Collection<String> allPages = Document.ADVENTURERS_GUIDE.pageNames();
		ArrayList<String> missingPages = new ArrayList<>();
		for ( String page : allPages){
			if (!Document.ADVENTURERS_GUIDE.isPageFound(page)){
				missingPages.add(page);
			}
		}

		//a total of 6 pages drop randomly, the rest are specially dropped or are given at the start
		missingPages.remove(Document.GUIDE_SEARCHING);

		//chance to find a page is 0/25/50/75/100% for floors 1/2/3/4/5+
		float dropChance = 0.25f*(Dungeon.depth-1);
		if (!missingPages.isEmpty() && Random.Float() < dropChance){
			GuidePage p = new GuidePage();
			p.page(missingPages.get(0));
			drop( p, pageCell() );
		}
		Random.popGenerator();
	}

	private void placeLorePage( long seed ) {
		Random.pushGenerator( seed );
		//TODO a fair bit going on here, I might want to refactor/externalize this in the future
		if (Document.ADVENTURERS_GUIDE.allPagesFound()){

			int region = 1+(Dungeon.depth-1)/5;

			Document regionDoc = regionLore();

			if (regionDoc != null && !regionDoc.allPagesFound()) {

				Dungeon.LimitedDrops limit = limitedDocs.get(regionDoc);

				if (limit == null || !limit.dropped()) {

					float totalPages = 0;
					float pagesFound = 0;
					String pageToDrop = null;
					for (String page : regionDoc.pageNames()) {
						totalPages++;
						if (!regionDoc.isPageFound(page)) {
							if (pageToDrop == null) {
								pageToDrop = page;
							}
						} else {
							pagesFound++;
						}
					}
					float percentComplete = pagesFound / totalPages;

					// initial value is the first floor in a region
					int targetFloor = 5*(region-1) + 1;
					targetFloor += Math.round(3*percentComplete);

					//TODO maybe drop last page in boss floor with custom logic?
					if (Dungeon.depth >= targetFloor){
						DocumentPage page = RegionLorePage.pageForDoc(regionDoc);
						page.page(pageToDrop);
						drop(page, pageCell());
						if (limit != null) limit.drop();
					}

				}

			}

		}
		Random.popGenerator();
	}

	//높은 풀에 놓으면 풀을 눕혀야 해서 지형이 달라진다
	private int pageCell(){
		int cell;
		int tries = 100;
		do {
			cell = randomDropCell();
		} while (tries-- > 0 && (map[cell] == Terrain.HIGH_GRASS || map[cell] == Terrain.FURROWED_GRASS));
		return cell;
	}

	private static HashMap<Document, Dungeon.LimitedDrops> limitedDocs = new HashMap<>();
	static {
		limitedDocs.put(Document.SEWERS_GUARD, Dungeon.LimitedDrops.LORE_SEWERS);
		limitedDocs.put(Document.PRISON_WARDEN, Dungeon.LimitedDrops.LORE_PRISON);
		limitedDocs.put(Document.CAVES_EXPLORER, Dungeon.LimitedDrops.LORE_CAVES);
		limitedDocs.put(Document.CITY_WARLOCK, Dungeon.LimitedDrops.LORE_CITY);
		limitedDocs.put(Document.HALLS_KING, Dungeon.LimitedDrops.LORE_HALLS);
		//갈래 지역의 일지는 짝 지역과 한 판에 한 장을 나눠 씀
		limitedDocs.put(Document.RESIDENCE_WARDEN, Dungeon.LimitedDrops.LORE_PRISON);
		limitedDocs.put(Document.QUARTZ_GEMCUTTER, Dungeon.LimitedDrops.LORE_CAVES);
		limitedDocs.put(Document.BREWERY_DISTILLER, Dungeon.LimitedDrops.LORE_CITY);
		limitedDocs.put(Document.FORGE_STOKER, Dungeon.LimitedDrops.LORE_HALLS);
	}

	protected Document regionLore(){
		switch( 1+(Dungeon.depth-1)/5 ){
			default: return null;
			case 1: return Document.SEWERS_GUARD;
			case 2: return Document.PRISON_WARDEN;
			case 3: return Document.CAVES_EXPLORER;
			case 4: return Document.CITY_WARLOCK;
			case 5: return Document.HALLS_KING;
		}
	}
	
	public ArrayList<Room> rooms() {
		return new ArrayList<>(rooms);
	}

	@Override
	public ArrayList<ArrayList<Integer>> hiddenRoomEntrances() {
		ArrayList<ArrayList<Integer>> entrances = new ArrayList<>();
		for (Room room : rooms){
			if (!(room instanceof SecretRoom)) continue;
			ArrayList<Integer> doors = new ArrayList<>();
			for (Room.Door door : room.connected.values()){
				int cell = pointToCell(door);
				if (map[cell] == Terrain.SECRET_DOOR) doors.add(cell);
			}
			if (!doors.isEmpty()) entrances.add(doors);
		}
		return entrances;
	}
	
	protected Room randomRoom( Class<?extends Room> type ) {
		Random.shuffle( rooms );
		return room( type );
	}

	public Room room (Class<?extends Room> type){
		for (Room r : rooms) {
			if (type.isInstance(r)) {
				return r;
			}
		}

		return null;
	}
	
	@Override
	protected boolean breaksObstacles() {
		return !Dungeon.bossLevel() && Dungeon.branch == 0;
	}

	@Override
	public boolean keepsTerrain( int cell ) {
		Room r = room( cell );
		return r != null && r.keepsTerrain() || super.keepsTerrain( cell );
	}

	public Room room( int pos ) {
		for (Room room : rooms) {
			if (room.inside( cellToPoint(pos) )) {
				return room;
			}
		}
		
		return null;
	}

	protected int randomDropCell(){
		return randomDropCell(StandardRoom.class);
	}
	
	protected int randomDropCell( Class<?extends Room> roomType ) {
		int tries = 100;
		while (tries-- > 0) {
			Room room = randomRoom( roomType );
			if (room == null){
				return -1;
			}
			if (room != roomEntrance) {
				int pos = pointToCell(room.random());
				if (passable[pos] && !solid[pos]
						&& pos != exit()
						&& heaps.get(pos) == null
						&& room.canPlaceItem(cellToPoint(pos), this)
						&& findMob(pos) == null) {
					
					Trap t = traps.get(pos);
					
					//items cannot spawn on traps which destroy items
					if (t == null ||
							! (t instanceof BurningTrap || t instanceof BlazingTrap
							|| t instanceof ChillingTrap || t instanceof FrostTrap
							|| t instanceof ExplosiveTrap || t instanceof DisintegrationTrap
							|| t instanceof PitfallTrap)) {
						
						return pos;
					}
				}
			}
		}
		return -1;
	}
	
	@Override
	public int fallCell( boolean fallIntoPit ) {
		if (fallIntoPit) {
			for (Room room : rooms) {
				if (room instanceof PitRoom) {
					ArrayList<Integer> candidates = new ArrayList<>();
					for (Point p : room.getPoints()){
						int cell = pointToCell(p);
						if (passable[cell] &&
								findMob(cell) == null){
							candidates.add(cell);
						}
					}

					if (!candidates.isEmpty()){
						return Random.element(candidates);
					}
				}
			}
		}
		
		return super.fallCell( fallIntoPit );
	}

	@Override
	public float levelExplorePercent( int depth ) {
		//A room is considered not explored if:
		HashSet<Room> missedRooms = new HashSet<>();

		//There are levelgen heaps which are undiscovered, in an openable container, or which contain keys
		for (Heap h : heaps.valueList()){
			if (h.autoExplored) continue;

			//we ignore crystal chests too as not all are openable
			if (!h.seen || (h.type != Heap.Type.HEAP && h.type != Heap.Type.FOR_SALE && h.type != Heap.Type.CRYSTAL_CHEST)){
				missedRooms.add(room(h.pos));
			} else {
				for (Item i : h.items){
					if (i instanceof Key){
						missedRooms.add(room(h.pos));
						break;
					}
				}
			}
		}

		//There is magical fire (blocks items) or sacrificial fire (contains items) in it
		for (Blob b : blobs.values()){
			if (b.volume > 0) {
				if (b instanceof MagicalFireRoom.EternalFire) {
					missedRooms.add(room(MagicalFireRoom.class));
				} else if (b instanceof SacrificialFire) {
					missedRooms.add(room(SacrificeRoom.class));
				}
			}
		}

		//There are undefeated statues or mimics in it
		for (Mob m : mobs.toArray(new Mob[0])){
			if (m.alignment != Char.Alignment.ALLY){
				if (m instanceof Statue && ((Statue) m).levelGenStatue){
					missedRooms.add(room(StatueRoom.class)); //use room the statue came from
				} else if (m instanceof Mimic){
					missedRooms.add(room(m.pos));
				}
			}
		}

		//it contains a barricade, locked door (player locked doors are fine though), or hidden door
		for (int i = 0; i < length; i++){
			if (map[i] == Terrain.BARRICADE || map[i] == Terrain.LOCKED_DOOR || map[i] == Terrain.SECRET_DOOR){
				//we use adjacent cells to find the room this is connected to
				// we ignore connection rooms and prefer rooms already missed
				// note that if the tile borders two non-connection rooms, it only counts one
				Room candidate = null;
				for (int j : PathFinder.NEIGHBOURS4){
					if (room(i+j) != null){
						if (candidate == null || !missedRooms.contains(candidate)){
							candidate = room(i+j);
						}
					}
				}
				if (candidate != null) {
					missedRooms.add(candidate);
				}

			}
		}

		//There are unused crystal keys for this room (only one crystal key room can be on each floor)
		// we ignore regular and golden keys as earlier checks would have already caught them
		for (Notes.KeyRecord rec : Notes.getRecords(Notes.KeyRecord.class)){
			if (rec.depth() == depth && rec.type() == CrystalKey.class){
				for (Room r : rooms()){
					if (SpecialRoom.CRYSTAL_KEY_SPECIALS.contains(r.getClass())){
						missedRooms.add(r);
					}
				}
			}
		}

		//Note that it is NOT required for the player to see every tile or discover every trap.

		//score is reduced by 50%/30%/20% for each room missed
		// at 3 rooms missed this gives a score of 0 for the floor.
		//Yes this is a bit harsh, but it's to preserve balance from older versions
		// where a single missed room gave a score of 0.
		switch (missedRooms.size()){
			case 0:
				return 1f;
			case 1:
				return 0.5f;
			case 2:
				return 0.2f;
			default:
				return 0f;
		}
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( "rooms", rooms );
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		
		rooms = new ArrayList<>( (Collection<Room>) ((Collection<?>) bundle.getCollection( "rooms" )) );
		for (Room r : rooms) {
			r.onLevelLoad( this );
			if (r.isEntrance()){
				roomEntrance = r;
			} else if (r.isExit()){
				roomExit = r;
			}
		}
	}
	
}
