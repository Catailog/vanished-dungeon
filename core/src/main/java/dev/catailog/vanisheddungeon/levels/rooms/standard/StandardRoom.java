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

package dev.catailog.vanisheddungeon.levels.rooms.standard;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.items.journal.GuidePage;
import dev.catailog.vanisheddungeon.items.journal.Guidebook;
import dev.catailog.vanisheddungeon.journal.Document;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.levels.rooms.Room;
import com.watabou.utils.Bundle;
import com.watabou.utils.Point;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;

public abstract class StandardRoom extends Room {
	
	public enum SizeCategory {
		
		NORMAL(4, 10, 1),
		LARGE(10, 14, 2),
		GIANT(14, 18, 3);
		
		public final int minDim, maxDim;
		public final int roomValue;
		
		SizeCategory(int min, int max, int val){
			minDim = min;
			maxDim = max;
			roomValue = val;
		}
		
	}
	
	public SizeCategory sizeCat;
	{ setSizeCat(); }
	
	//Note that if a room wishes to allow itself to be forced to a certain size category,
	//but would (effectively) never roll that size category, consider using Float.MIN_VALUE
	public float[] sizeCatProbs(){
		//always normal by default
		return new float[]{1, 0, 0};
	}
	
	//-1: 아무 크기, 0: 짝수만, 1: 홀수만
	//가운데 한 칸(홀수)이나 가운데 2x2(짝수)를 기준으로 그리는 방은 크기가 맞아야 네 변이 균형 잡혀 보임
	protected int sizeParity(){
		return -1;
	}

	public int symmetricSize( int n ){
		int parity = sizeParity();
		return parity >= 0 && n % 2 != parity ? n - 1 : n;
	}

	@Override
	public boolean setSize(){
		boolean ok = super.setSize();
		if (ok) keepSymmetric();
		return ok;
	}

	@Override
	public boolean setSizeWithLimit( int w, int h ){
		boolean ok = super.setSizeWithLimit( w, h );
		if (ok) keepSymmetric();
		return ok;
	}

	private void keepSymmetric(){
		resize( symmetricSize( width() ) - 1, symmetricSize( height() ) - 1 );
	}

	protected ArrayList<Point> entrancePoints(){
		ArrayList<Point> points = new ArrayList<>();
		for (Door door : connected.values()) points.add( pointInside( door, 1 ) );
		return points;
	}

	protected static boolean nearPoint( ArrayList<Point> points, int x, int y, int distance ){
		for (Point p : points) {
			if (Math.abs( p.x - x ) <= distance && Math.abs( p.y - y ) <= distance) return true;
		}
		return false;
	}

	protected void placeFree( Level level, ArrayList<Point> entrances, int x, int y, int terrain ){
		if (x <= left || x >= right || y <= top || y >= bottom) return;
		if (level.map[x + y * level.width()] != Terrain.EMPTY) return;
		if (nearPoint( entrances, x, y, 1 )) return;
		Painter.set( level, x, y, terrain );
	}

	protected void surroundWithSpecialFloor( Level level, int terrain ) {
		int[] around = { -1, 0, 1 };
		for (int x = left + 1; x < right; x++) {
			for (int y = top + 1; y < bottom; y++) {
				if (level.map[x + y * level.width()] != terrain) continue;
				for (int dx : around) {
					for (int dy : around) {
						int cell = (x + dx) + (y + dy) * level.width();
						if (level.map[cell] == Terrain.EMPTY) level.map[cell] = Terrain.EMPTY_SP;
					}
				}
			}
		}
	}

	public boolean setSizeCat(){
		return setSizeCat(0, SizeCategory.values().length-1);
	}
	
	//assumes room value is always ordinal+1
	public boolean setSizeCat( int maxRoomValue ){
		return setSizeCat(0, maxRoomValue-1);
	}
	
	//returns false if size cannot be set
	public boolean setSizeCat( int minOrdinal, int maxOrdinal ) {
		float[] probs = sizeCatProbs();
		SizeCategory[] categories = SizeCategory.values();
		
		if (probs.length != categories.length) return false;
		
		for (int i = 0; i < minOrdinal; i++)                    probs[i] = 0;
		for (int i = maxOrdinal+1; i < categories.length; i++)  probs[i] = 0;
		
		int ordinal = Random.chances(probs);
		
		if (ordinal != -1){
			sizeCat = categories[ordinal];
			return true;
		} else {
			return false;
		}
	}
	
	@Override
	public int minWidth() { return sizeCat.minDim; }
	public int maxWidth() { return sizeCat.maxDim; }
	
	@Override
	public int minHeight() { return sizeCat.minDim; }
	public int maxHeight() { return sizeCat.maxDim; }

	//빌더가 크기를 정하기 전에 셈하는 벽 안쪽 넓이. 크기는 Random.NormalIntRange로 뽑혀 평균이 최솟값과 최댓값의 가운데다
	public float expectedArea(){
		return ((minWidth() + maxWidth()) / 2f - 2) * ((minHeight() + maxHeight()) / 2f - 2);
	}

	//larger standard rooms generally count as multiple rooms for various counting/weighting purposes
	//but there can be exceptions
	public int sizeFactor(){
		return sizeCat.roomValue;
	}

	public int mobSpawnWeight(){
		if (isEntrance()){
			return 1; //entrance rooms don't have higher mob spawns even if they're larger
		}
		return sizeFactor();
	}

	public int connectionWeight(){
		return sizeFactor() * sizeFactor();
	}

	@Override
	public boolean canMerge(Level l, Room other, Point p, int mergeTerrain) {
		int cell = l.pointToCell(pointInside(p, 1));
		return (Terrain.flags[l.map[cell]] & Terrain.SOLID) == 0;
	}

	//입구, 출구 방은 하위 클래스가 아니라 이 표시로 정한다. 그 던전의 일반 방에 계단 하나를 놓은 방이다
	public enum StairRole {
		NONE, ENTRANCE, EXIT
	}

	private StairRole stairRole = StairRole.NONE;

	public StairRole stairRole(){
		return stairRole;
	}

	//계단 방에서만 쓰는 크기가 있어서 크기 등급을 다시 뽑는다
	public StandardRoom asEntrance(){
		stairRole = StairRole.ENTRANCE;
		setStairSizeCat();
		return this;
	}

	public StandardRoom asExit(){
		stairRole = StairRole.EXIT;
		setStairSizeCat();
		return this;
	}

	//원작처럼 계단 방은 아주 큰 크기를 쓰지 않는다. 아주 큰 크기만 있는 방은 그대로 둔다
	private void setStairSizeCat(){
		if (!setSizeCat( 0, SizeCategory.LARGE.ordinal() )) setSizeCat();
	}

	protected void markStairs( StairRole role ){
		stairRole = role;
	}

	@Override
	public boolean isEntrance() {
		return stairRole == StairRole.ENTRANCE;
	}

	@Override
	public boolean isExit() {
		return stairRole == StairRole.EXIT;
	}

	@Override
	public boolean canPlaceTrap(Point p) {
		return !(isEntrance() && Dungeon.depth == 1) && super.canPlaceTrap(p);
	}

	@Override
	public boolean canPlaceCharacter(Point p, Level l) {
		return super.canPlaceCharacter(p, l) && !(isExit() && l.pointToCell(p) == l.exit());
	}

	//글자 지도 방은 지도에 계단 자리가 있어야 한다
	public boolean canHoldStairs(){
		return true;
	}

	//다리나 관 어귀처럼 방의 장면을 이루는 칸은 방마다 뺀다
	protected boolean stairZone( Level level, Point p ){
		return true;
	}

	//작은 것부터 고르고, 같으면 던전 시드로 고른다
	protected float stairOrder( Level level, Point p ){
		float dx = p.x - (left + right) / 2f;
		float dy = p.y - (top + bottom) / 2f;
		return dx * dx + dy * dy;
	}

	protected Collection<? extends Point> stairDoorSpots(){
		return connected.values();
	}

	//없으면 -1
	public int stairCell( Level level ){
		Stairs.Terrains terrains = Stairs.of( level );
		Collection<? extends Point> doors = stairDoorSpots();
		boolean[] reached = reachedFromDoors( level );
		ArrayList<Integer> best = new ArrayList<>();
		float bestOrder = Float.MAX_VALUE;
		for (int y = top + 1; y < bottom; y++) {
			for (int x = left + 1; x < right; x++) {
				Point p = new Point( x, y );
				int cell = level.pointToCell( p );
				if (!stairZone( level, p ) || !Stairs.allowed( terrains, x, y, doors ) || level.findMob( cell ) != null
						|| reached != null && !reached[cell]) {
					continue;
				}
				float order = stairOrder( level, p );
				if (order < bestOrder) {
					bestOrder = order;
					best.clear();
				}
				if (order == bestOrder) best.add( cell );
			}
		}
		return best.isEmpty() ? -1 : Random.element( best );
	}

	//방 안에서 문으로 걸어 닿는 칸(대각선 걸음 포함). 원작 기둥 방처럼 기둥이 맞물려 막힌 칸이 생기는 방이 있다. 문이 없으면 null
	protected boolean[] reachedFromDoors( Level level ){
		if (connected.isEmpty()) return null;
		boolean[] reached = new boolean[level.length()];
		ArrayList<Integer> queue = new ArrayList<>();
		for (Door door : connected.values()) {
			int cell = level.pointToCell( pointInside( door, 1 ) );
			if (!reached[cell] && walkableInside( level, cell )) {
				reached[cell] = true;
				queue.add( cell );
			}
		}
		int w = level.width();
		for (int i = 0; i < queue.size(); i++) {
			for (int n : new int[]{ -w - 1, -w, -w + 1, -1, 1, w - 1, w, w + 1 }) {
				int next = queue.get( i ) + n;
				if (!reached[next] && walkableInside( level, next )) {
					reached[next] = true;
					queue.add( next );
				}
			}
		}
		return reached;
	}

	private boolean walkableInside( Level level, int cell ){
		if (!inside( level.cellToPoint( cell ) )) return false;
		int flags = Terrain.flags[level.map[cell]];
		return (flags & Terrain.PASSABLE) != 0 && (flags & Terrain.PIT) == 0;
	}

	//규칙에 맞는 칸이 없을 때: 원작 동굴 입구 방처럼 벽에서 두 칸 안쪽의 칸 하나를 골라 둘레 8칸을 맨바닥으로 만든다
	protected int clearedStairCell( Level level ){
		int w = level.width();
		int[] around = { -w - 1, -w, -w + 1, -1, 1, w - 1, w, w + 1 };
		int[] sides = { -w, -1, 1, w };
		int cell = level.pointToCell( center() );
		for (int tries = 0; tries < 200; tries++) {
			int c = level.pointToCell( random( 2 ) );
			if (level.findMob( c ) != null) continue;
			//need extra logic here as these rooms can spawn small and cramped in very rare cases
			boolean valid = !Stairs.wallLike( level.map[c] );
			if (!valid && tries >= 30) {
				for (int i : sides) valid |= !Stairs.wallLike( level.map[c + i] );
			}
			if (valid) {
				cell = c;
				break;
			}
		}
		for (int i : around) Painter.set( level, cell + i, Terrain.EMPTY );
		Painter.set( level, cell, Terrain.EMPTY );
		return cell;
	}

	//RegularPainter가 방을 칠한 바로 뒤에 부른다. 방이 칠하면서 계단을 직접 놓았으면 그대로 둔다
	public void paintStairs( Level level ){
		if (stairRole == StairRole.NONE) return;
		for (LevelTransition t : level.transitions) {
			if (inside( level.cellToPoint( t.cell() ) )) return;
		}
		int cell = stairCell( level );
		if (cell == -1) cell = clearedStairCell( level );
		Stairs.place( level, this, cell );
		if (isEntrance()) level.placeLast( () -> placeEarlyGuidePages( level ) );
	}

	private static final long GUIDE_PAGE_SALT = 4241L;

	private void placeEarlyGuidePages( Level level ){
		//use a separate generator here so meta progression doesn't affect levelgen
		Random.pushGenerator( Dungeon.seedCurDepth() + GUIDE_PAGE_SALT );

		//places the first guidebook page on floor 1
		if (Dungeon.depth == 1 && !Document.ADVENTURERS_GUIDE.isPageRead(Document.GUIDE_INTRO)){
			level.drop( new Guidebook(), guidePageCell( level ) );
			Document.ADVENTURERS_GUIDE.deletePage(Document.GUIDE_INTRO);
		}

		//places the third guidebook page on floor 2
		if (Dungeon.depth == 2 && !Document.ADVENTURERS_GUIDE.isPageFound(Document.GUIDE_SEARCHING)){
			GuidePage p = new GuidePage();
			p.page(Document.GUIDE_SEARCHING);
			level.drop( p, guidePageCell( level ) );
		}

		Random.popGenerator();
	}

	//can't be on bottom row of tiles. 계단 방은 일반 방이라 벽, 장애물, 물, 낭떠러지 칸은 고르지 않는다
	//그런 칸이 하나도 없으면 물, 풀, 맨 아랫줄이라도 고른다. 계단 위에 놓으면 영웅의 발밑에 가려진다
	private int guidePageCell( Level level ){
		ArrayList<Integer> cells = new ArrayList<>();
		ArrayList<Integer> spare = new ArrayList<>();
		for (int y = top + 1; y < bottom; y++) {
			for (int x = left + 1; x < right; x++) {
				int cell = level.pointToCell( new Point( x, y ) );
				int t = level.map[cell];
				if (cell == level.entrance() || !level.passable[cell] || level.traps.get( cell ) != null
						|| level.heaps.get( cell ) != null || level.findMob( cell ) != null) continue;
				if (y <= bottom - 2 && (t == Terrain.EMPTY || t == Terrain.EMPTY_SP || t == Terrain.EMPTY_DECO
						|| t == Terrain.GRASS || t == Terrain.EMBERS)) {
					cells.add( cell );
				} else {
					spare.add( cell );
				}
			}
		}
		if (cells.isEmpty()) cells = spare;
		return cells.isEmpty() ? level.entrance() : Random.element( cells );
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		if (stairRole != StairRole.NONE) bundle.put( STAIR_ROLE, stairRole );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		if (bundle.contains( STAIR_ROLE )) stairRole = bundle.getEnum( STAIR_ROLE, StairRole.class );
	}

	private static final String STAIR_ROLE = "stair_role";

	@SuppressWarnings("unchecked")
	public static final Class<? extends StandardRoom>[] COMMON_ROOMS = new Class[]{
			PlantsRoom.class, AquariumRoom.class, PlatformRoom.class, BurnedRoom.class, FissureRoom.class,
			GrassyGraveRoom.class, StripedRoom.class, StudyRoom.class, SuspiciousChestRoom.class, MinefieldRoom.class
	};

	@SuppressWarnings("unchecked")
	private static final Class<? extends StandardRoom>[] NO_STAIRS = new Class[]{
			OvergrownStoreRoom.class, ExecutionPitRoom.class, WatchtowerRoom.class, WeaponStoreRoom.class,
			CollapsedBanquetRoom.class, IncenseShrineRoom.class, MushroomFarmRoom.class, SmallFoundryRoom.class,
			DistilleryRoom.class, HerbDryingRoom.class
	};

	private static final HashMap<Class<? extends StandardRoom>, Boolean> stairCapable = new HashMap<>();

	public static boolean canHoldStairs( Class<? extends StandardRoom> room ){
		if (Arrays.asList( NO_STAIRS ).contains( room ) || Arrays.asList( COMMON_ROOMS ).contains( room )) return false;
		Boolean capable = stairCapable.get( room );
		if (capable == null) {
			//확인용으로 만든 방의 뽑기가 층 짓기의 시드 흐름을 건드리지 않게 한다
			Random.pushGenerator( 0 );
			try {
				capable = Reflection.newInstance( room ).canHoldStairs();
			} finally {
				Random.popGenerator();
			}
			stairCapable.put( room, capable );
		}
		return capable;
	}

	//확률표도 같은 순서로 공용 방 몫을 뒤에 붙인다
	@SafeVarargs
	public static Class<? extends StandardRoom>[] withCommonRooms( Class<? extends StandardRoom>... regionRooms ){
		Class<? extends StandardRoom>[] all = Arrays.copyOf( regionRooms, regionRooms.length + COMMON_ROOMS.length );
		System.arraycopy( COMMON_ROOMS, 0, all, regionRooms.length, COMMON_ROOMS.length );
		return all;
	}

	//FIXME this is a very messy way of handing variable standard rooms
	private static ArrayList<Class<?extends StandardRoom>> rooms = new ArrayList<>();
	static {
		rooms.add(SewerPipeRoom.class);
		rooms.add(RingRoom.class);
		rooms.add(CircleBasinRoom.class);
		rooms.add(OvergrownStoreRoom.class);
		rooms.add(ConfluenceRoom.class);
		rooms.add(SewerForkRoom.class);
		rooms.add(SteppedDrainRoom.class);
		rooms.add(BypassChannelRoom.class);

		rooms.add(SegmentedRoom.class);
		rooms.add(PillarsRoom.class);
		rooms.add(CellBlockRoom.class);
		rooms.add(SolitaryCorridorRoom.class);
		rooms.add(ExecutionPitRoom.class);
		rooms.add(WatchtowerRoom.class);
		rooms.add(VineCellRoom.class);
		rooms.add(WeaponStoreRoom.class);

		rooms.add(CaveRoom.class);
		rooms.add(RegionDecoBridgeRoom.class);
		rooms.add(CavesFissureRoom.class);
		rooms.add(CirclePitRoom.class);
		rooms.add(ScaffoldYardRoom.class);
		rooms.add(MushroomGrottoRoom.class);
		rooms.add(BlastingTunnelRoom.class);
		rooms.add(FuseTunnelRoom.class);

		rooms.add(LibraryRingRoom.class);
		rooms.add(SegmentedLibraryRoom.class);
		rooms.add(RuneGraveyardRoom.class);
		rooms.add(CloisterGardenRoom.class);
		rooms.add(RuneCarvingRoom.class);
		rooms.add(ReadingHallRoom.class);
		rooms.add(MortuaryRoom.class);
		rooms.add(IncenseShrineRoom.class);

		rooms.add(RuinsRoom.class);
		rooms.add(ChasmRoom.class);
		rooms.add(SkullsRoom.class);
		rooms.add(RitualRoom.class);
		rooms.add(AbyssBridgeRoom.class);
		rooms.add(BloodAltarRoom.class);
		rooms.add(BoneBarricadeRoom.class);
		rooms.add(MushroomFarmRoom.class);

		rooms.addAll(Arrays.asList(COMMON_ROOMS));
	}
	
	private static float[][] chances = new float[27][];
	static {
		chances[1] =  new float[]{5,6,6,5,6,5,5,5,   0,0,0,0,0,0,0,0, 0,0,0,0,0,0,0,0, 0,0,0,0,0,0,0,0, 0,0,0,0,0,0,0,0,  1,0,1,0,1,0,1,1,0,0};
		chances[2] =  new float[]{5,6,6,5,6,5,5,5,   0,0,0,0,0,0,0,0, 0,0,0,0,0,0,0,0, 0,0,0,0,0,0,0,0, 0,0,0,0,0,0,0,0,  1,1,1,1,1,1,1,1,1,1};
		chances[4] =  chances[3] = chances[2];
		chances[5] =  new float[]{5,6,0,5,6,5,5,5,   0,0,0,0,0,0,0,0, 0,0,0,0,0,0,0,0, 0,0,0,0,0,0,0,0, 0,0,0,0,0,0,0,0,  0,0,0,0,0,0,0,0,0,0};

		chances[6] =  new float[]{0,0,0,0,0,0,0,0, 6,5,4,7,5,6,9,7, 0,0,0,0,0,0,0,0, 0,0,0,0,0,0,0,0, 0,0,0,0,0,0,0,0,  1,1,1,1,1,1,1,1,1,1};
		chances[10] = chances[9] = chances[8] = chances[7] = chances[6];

		chances[11] = new float[]{0,0,0,0,0,0,0,0, 0,0,0,0,0,0,0,0, 5,6,6,5,5,2,5,2, 0,0,0,0,0,0,0,0, 0,0,0,0,0,0,0,0,  1,1,1,1,1,1,1,1,1,1};
		chances[15] = chances[14] = chances[13] = chances[12] = chances[11];

		chances[16] = new float[]{0,0,0,0,0,0,0,0, 0,0,0,0,0,0,0,0, 0,0,0,0,0,0,0,0, 7,3,3,3,6,3,8,9, 0,0,0,0,0,0,0,0,  1,1,1,1,1,1,1,1,1,1};
		chances[20] = chances[19] = chances[18] = chances[17] = chances[16];

		chances[21] = new float[]{0,0,0,0,0,0,0,0, 0,0,0,0,0,0,0,0, 0,0,0,0,0,0,0,0, 0,0,0,0,0,0,0,0, 8,8,8,3,8,3,3,3,  1,1,1,1,1,1,1,1,1,1};
		chances[26] = chances[25] = chances[24] = chances[23] = chances[22] = chances[21];
	}
	
	
	public static StandardRoom createRoom(){
		return Reflection.newInstance(rooms.get(Random.chances(chances[Dungeon.depth])));
	}

	//하수도가 0인 지역의 층 중 어느 한 층에서라도 createRoom이 고를 수 있는 방
	@SuppressWarnings("unchecked")
	public static Class<? extends StandardRoom>[] regionRooms( int region ){
		ArrayList<Class<? extends StandardRoom>> found = new ArrayList<>();
		for (int i = 0; i < rooms.size(); i++){
			for (int depth = region*5 + 1; depth <= region*5 + 5; depth++){
				if (chances[depth][i] > 0){
					found.add(rooms.get(i));
					break;
				}
			}
		}
		return found.toArray(new Class[0]);
	}

	public static StandardRoom createRoom( Class<? extends StandardRoom>[] pool, float[] poolChances ){
		return Reflection.newInstance(pool[Random.chances(poolChances)]);
	}

	@SuppressWarnings("unchecked")
	public static StandardRoom createStairRoom(){
		return createStairRoom( rooms.toArray( new Class[0] ), chances[Dungeon.depth] );
	}

	public static StandardRoom createStairRoom( Class<? extends StandardRoom>[] pool, float[] poolChances ){
		float[] stairChances = poolChances.clone();
		for (int i = 0; i < pool.length; i++) {
			if (!canHoldStairs( pool[i] )) stairChances[i] = 0;
		}
		return createRoom( pool, stairChances );
	}
	
}
