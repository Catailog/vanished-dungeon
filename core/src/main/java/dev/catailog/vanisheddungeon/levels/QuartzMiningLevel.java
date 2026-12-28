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

import dev.catailog.vanisheddungeon.ui.CellIcon;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Blindness;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.mobs.Bombardier;
import dev.catailog.vanisheddungeon.actors.mobs.HornChief;
import dev.catailog.vanisheddungeon.actors.mobs.HornSoldier;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.QuartzMoth;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Blacksmith;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.levels.rooms.Room;
import dev.catailog.vanisheddungeon.levels.rooms.quest.MineLargeRoom;
import dev.catailog.vanisheddungeon.levels.rooms.quest.MineSecretRoom;
import dev.catailog.vanisheddungeon.mechanics.ShadowCaster;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.tiles.CustomTilemap;
import dev.catailog.vanisheddungeon.tiles.DungeonTileSheet;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.PriorityQueue;

public class QuartzMiningLevel extends MiningLevel {

	public static final int LIGHT_RADIUS = 3;
	private static final int DARK_VIEW_DISTANCE = 1;
	private static final int LIT_VIEW_DISTANCE = 8;

	private final HashSet<Integer> litLanterns = new HashSet<>();
	private boolean[] lit;

	{
		color1 = QuartzCavesLevel.LEAF_COLOR1;
		color2 = QuartzCavesLevel.LEAF_COLOR2;

		if (lanternMine()) viewDistance = DARK_VIEW_DISTANCE;
	}

	public static boolean lanternMine(){
		return Blacksmith.Quest.Type() == Blacksmith.Quest.LANTERN;
	}

	public static boolean inQuartzMine(){
		return Dungeon.level instanceof QuartzMiningLevel;
	}

	public static boolean railMine(){
		return Blacksmith.Quest.Type() == Blacksmith.Quest.RAIL;
	}

	private final HashSet<Integer> rails = new HashSet<>();
	private final ArrayList<Integer> stations = new ArrayList<>();

	private static final int OTHER_STATIONS = 2;
	private static final int[] HUB_RINGS = {2, 4};
	private static final int HUB_SPOKE = 6;

	public boolean isRail( int cell ){
		return rails.contains(cell);
	}

	public static boolean railAt( int cell ){
		return Dungeon.level instanceof QuartzMiningLevel && ((QuartzMiningLevel) Dungeon.level).isRail(cell);
	}

	public ArrayList<Integer> stations(){
		return new ArrayList<>(stations);
	}

	@Override
	protected boolean build() {
		if (!super.build()) return false;
		if (railMine()){
			pickStations();
			layRails();
			RailTiles vis = new RailTiles();
			vis.setRect(0, 0, width(), height());
			customTiles.add(vis);
		}
		return true;
	}

	private void pickStations(){
		stations.clear();
		int chief = -1;
		for (Mob m : mobs){
			if (m instanceof HornChief) chief = m.pos;
		}
		if (chief == -1) return;
		stations.add(chief);
		final int from = chief;
		ArrayList<Room> large = new ArrayList<>();
		for (Room r : rooms){
			if (r instanceof MineLargeRoom) large.add(r);
		}
		Collections.sort(large, (a, b) -> Integer.compare(distance(from, pointToCell(b.center())),
				distance(from, pointToCell(a.center()))));
		for (int i = 0; i < Math.min(OTHER_STATIONS, large.size()); i++){
			stations.add(stationIn(large.get(i)));
		}
	}

	//방 한가운데에 함정이나 광석이 놓일 수 있어, 레일을 깔 수 있는 칸 중 한가운데에서 가장 가까운 칸을 거점으로 삼는다
	private int stationIn( Room room ){
		int center = pointToCell(room.center());
		int best = center;
		int bestDist = Integer.MAX_VALUE;
		for (Point p : room.getPoints()){
			if (!hubCell(room, p.x, p.y)) continue;
			int d = distance(center, pointToCell(p));
			if (d < bestDist){
				best = pointToCell(p);
				bestDist = d;
			}
		}
		return best;
	}

	private void layRails(){
		rails.clear();
		boolean[] secret = new boolean[length()];
		for (Room r : rooms){
			if (r instanceof MineSecretRoom){
				for (Point pt : r.getPoints()) secret[pointToCell(pt)] = true;
			}
		}
		for (int i = 0; i < stations.size(); i++){
			if (i > 0) joinToRails(stations.get(i), secret);
			layHub(stations.get(i));
		}
		for (int cell : rails){
			if (map[cell] == Terrain.MINE_BOULDER || map[cell] == Terrain.BARRICADE || map[cell] == Terrain.WALL){
				map[cell] = Terrain.EMPTY_DECO;
			}
		}
	}

	private void joinToRails( int station, boolean[] secret ){
		int[] cost = new int[length()];
		int[] from = new int[length()];
		Arrays.fill(cost, Integer.MAX_VALUE);
		Arrays.fill(from, -1);
		cost[station] = 0;
		PriorityQueue<int[]> open = new PriorityQueue<>((x, y) -> Integer.compare(x[0], y[0]));
		open.add(new int[]{0, station});
		int reached = -1;
		while (!open.isEmpty()){
			int[] top = open.poll();
			int cell = top[1];
			if (top[0] > cost[cell]) continue;
			if (rails.contains(cell)){
				reached = cell;
				break;
			}
			for (int dir : PathFinder.NEIGHBOURS4){
				int next = cell + dir;
				if (!insideMap(next) || secret[next]) continue;
				int step = railCost(next);
				if (step < 0) continue;
				//이미 깔린 레일 바로 옆을 따라가면 모든 칸에서 레일이 붙어 버림
				if (!rails.contains(next) && !railWays(next).isEmpty()) step += ALONGSIDE_COST;
				if (cost[cell] + step >= cost[next]) continue;
				cost[next] = cost[cell] + step;
				from[next] = cell;
				open.add(new int[]{cost[next], next});
			}
		}
		for (int cell = reached; cell != -1; cell = from[cell]){
			rails.add(cell);
		}
	}

	private void layHub( int station ){
		Room room = null;
		for (Room r : rooms){
			if (!(r instanceof MineSecretRoom) && r.inside(cellToPoint(station))) room = r;
		}
		HashSet<Integer> hub = new HashSet<>();
		hub.add(station);
		int sx = station % width(), sy = station / width();
		for (int ring : HUB_RINGS){
			for (int y = sy - ring; y <= sy + ring; y++){
				for (int x = sx - ring; x <= sx + ring; x++){
					if (Math.max(Math.abs(x - sx), Math.abs(y - sy)) != ring) continue;
					if (hubCell(room, x, y)) hub.add(x + y*width());
				}
			}
		}
		for (int[] d : new int[][]{{0, -1}, {1, 0}, {0, 1}, {-1, 0}}){
			for (int k = 1; k <= HUB_SPOKE && hubCell(room, sx + k*d[0], sy + k*d[1]); k++){
				hub.add(sx + k*d[0] + (sy + k*d[1])*width());
			}
		}
		HashSet<Integer> kept = new HashSet<>();
		ArrayDeque<Integer> open = new ArrayDeque<>();
		kept.add(station);
		open.add(station);
		while (!open.isEmpty()){
			int cell = open.poll();
			for (int dir : PathFinder.NEIGHBOURS4){
				if (hub.contains(cell + dir) && kept.add(cell + dir)) open.add(cell + dir);
			}
		}
		rails.addAll(kept);
	}

	private boolean hubCell( Room room, int x, int y ){
		if (room == null || x < 0 || y < 0 || x >= width() || y >= height()) return false;
		int cell = x + y*width();
		if (!room.inside(new Point(x, y)) || traps.get(cell) != null) return false;
		int cost = railCost(cell);
		return cost == 1 || cost == 3;
	}

	private static final int ALONGSIDE_COST = 8;

	//칸에 레일을 까는 비용. 바닥이 가장 싸고, 잔해와 바리케이드는 치우느라 더 들고,
	//일반 바위는 파야 해서 가장 비쌈. 광석, 계단, 나머지는 절대 깔지 않음(-1)
	private int railCost( int cell ){
		int terrain = map[cell];
		if (terrain == Terrain.ENTRANCE || terrain == Terrain.EXIT || terrain == Terrain.ENTRANCE_SP){
			return -1;
		}
		if ((Terrain.flags[terrain] & Terrain.PASSABLE) != 0) return 1;
		if (terrain == Terrain.MINE_BOULDER || terrain == Terrain.BARRICADE) return 3;
		if (terrain == Terrain.WALL) return 6;
		return -1;
	}

	public ArrayList<Integer> railWays( int cell ){
		ArrayList<Integer> ways = new ArrayList<>();
		for (int dir : PathFinder.NEIGHBOURS4){
			if (rails.contains(cell + dir)) ways.add(dir);
		}
		return ways;
	}

	public static class RailTiles extends CustomTilemap {

		{
			texture = Assets.Environment.QUARTZ_RAILS;
		}

		@Override
		protected boolean cutsForWater() {
			return true;
		}

		@Override
		protected int[] artTiles( Level level ) {
			int[] data = new int[tileW*tileH];
			if (level instanceof QuartzMiningLevel) {
				QuartzMiningLevel mine = (QuartzMiningLevel) level;
				int w = mine.width();
				for (int i = 0; i < data.length; i++) {
					if (!mine.isRail(i)) {
						data[i] = -1;
						continue;
					}
					//나가는 쪽 비트는 +1 위, +2 오른쪽, +4 아래, +8 왼쪽. 같은 번호의 타일을 씀
					data[i] = (mine.isRail(i - w) ? 1 : 0) | (mine.isRail(i + 1) ? 2 : 0)
							| (mine.isRail(i + w) ? 4 : 0) | (mine.isRail(i - 1) ? 8 : 0);
				}
			}
			return data;
		}

		private boolean railHere( int tileX, int tileY ){
			return railAt( tileX + tileY*Dungeon.level.width() );
		}

		@Override
		public int floorIcon( int tileX, int tileY ) {
			return CellIcon.RAIL;
		}

		@Override
		public String name( int tileX, int tileY ) {
			return railHere(tileX, tileY) ? Messages.get(QuartzMiningLevel.class, "rail_name") : null;
		}

		@Override
		public String desc( int tileX, int tileY ) {
			return railHere(tileX, tileY) ? Messages.get(QuartzMiningLevel.class, "rail_desc") : null;
		}
	}

	@Override
	public String tilesTex() {
		switch (Blacksmith.Quest.Type()){
			case Blacksmith.Quest.RAIL:     return Assets.Environment.TILES_QUARTZ_CAVES_RAIL;
			case Blacksmith.Quest.LANTERN:  return Assets.Environment.TILES_QUARTZ_CAVES_LANTERN;
			default:                        return Assets.Environment.TILES_QUARTZ_CAVES;
		}
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_QUARTZ_CAVES;
	}

	@Override
	public String featuresTex() {
		return Assets.Environment.TERRAIN_FEATURES_QUARTZ_CAVES;
	}

	@Override
	public String raisedTerrainTex() {
		return Assets.Environment.RAISED_TERRAIN_QUARTZ_CAVES;
	}

	@Override
	public boolean regionDecoAltStitchesWater() {
		return true;
	}

	@Override
	protected boolean secretOreExtra() {
		return lanternMine();
	}

	@Override
	public Mob createMob() {
		return lanternMine() ? new QuartzMoth() : new HornSoldier();
	}

	public static ArrayList<Integer> placeLanterns( Level level, Room room, int count ){
		ArrayList<Integer> placed = new ArrayList<>();
		for (int tries = 0; tries < 200 && placed.size() < count; tries++){
			int cell = level.pointToCell(room.random(1));
			boolean wantOpen = tries < 100;
			if (canHoldLantern(level, cell, wantOpen)){
				Painter.set(level, cell, Terrain.STATUE_SP);
				placed.add(cell);
			}
		}
		return placed;
	}

	private static int[] ring( int width ){
		return new int[]{-width-1, -width, -width+1, 1, width+1, width, width-1, -1};
	}

	private static boolean floor( int terrain ){
		return terrain == Terrain.EMPTY || terrain == Terrain.EMPTY_DECO;
	}

	private static boolean walkable( int terrain ){
		return (Terrain.flags[terrain] & Terrain.PASSABLE) != 0;
	}

	private static boolean canHoldLantern( Level level, int cell, boolean open ){
		if (!floor(level.map[cell]) || level.findMob(cell) != null || level.entrance() == cell){
			return false;
		}
		int[] ring = ring(level.width());
		int walkable = 0, breaks = 0;
		for (int i = 0; i < ring.length; i++){
			boolean here = walkable(level.map[cell + ring[i]]);
			boolean next = walkable(level.map[cell + ring[(i+1) % ring.length]]);
			if (here) walkable++;
			if (here != next) breaks++;
		}
		if (open){
			return walkable == ring.length;
		}
		return walkable >= 3 && breaks <= 2;
	}

	//랜턴 갱도 시트의 랜턴은 렌즈가 꺼진 회색이라, 켜진 랜턴은 지역 타일셋의 노란 렌즈 칸을 그 위에 덮는다
	@Override
	public Group addWallVisuals() {
		super.addWallVisuals();
		if (lanternMine()) {
			for (int i = 0; i < length(); i++) {
				if (map[i] == Terrain.STATUE_SP) wallVisuals.addToBack( new LitLens( i ) );
			}
		}
		return wallVisuals;
	}

	private class LitLens extends Image {

		private final int cell;

		LitLens( int cell ) {
			super( Assets.Environment.TILES_QUARTZ_CAVES,
					(DungeonTileSheet.STATUE_SP_OVERHANG % 16) * DungeonTilemap.SIZE,
					(DungeonTileSheet.STATUE_SP_OVERHANG / 16) * DungeonTilemap.SIZE,
					DungeonTilemap.SIZE, DungeonTilemap.SIZE );
			this.cell = cell;
			PointF above = DungeonTilemap.tileToWorld( cell - QuartzMiningLevel.this.width() );
			x = above.x;
			y = above.y;
		}

		@Override
		public void update() {
			super.update();
			visible = lanternLit( cell );
		}
	}

	public boolean isLantern( int cell ){
		return lanternMine() && insideMap(cell) && map[cell] == Terrain.STATUE_SP;
	}

	public boolean isLit( int cell ){
		return lit != null && lit[cell];
	}

	public boolean lanternLit( int cell ){
		return litLanterns.contains(cell);
	}

	@Override
	public boolean isUnlitLantern( int cell ){
		return isLantern(cell) && !lanternLit(cell);
	}

	@Override
	public void lightLantern( int cell ){
		if (!isLantern(cell) || !litLanterns.add(cell)) return;
		updateLight();
		if (Dungeon.level == this) {
			CellEmitter.center(cell).burst(Speck.factory(Speck.STAR), 6);
			Sample.INSTANCE.play(Assets.Sounds.EVOKE);
			Dungeon.observe();
			GameScene.updateFog();
		}
	}

	public void extinguishLantern( int cell ){
		if (!litLanterns.remove(cell)) return;
		updateLight();
		if (Dungeon.level == this) {
			CellEmitter.get(cell).burst(Speck.factory(Speck.SMOKE), 4);
			Sample.INSTANCE.play(Assets.Sounds.PUFF);
			Dungeon.observe();
			GameScene.updateFog();
		}
	}

	public int nearestLitLantern( int from, int range ){
		int closest = -1;
		for (int l : litLanterns){
			if (distance(from, l) <= range && (closest == -1 || distance(from, l) < distance(from, closest))){
				closest = l;
			}
		}
		return closest;
	}

	public int randomLitLantern(){
		if (litLanterns.isEmpty()) return -1;
		return Random.element(new ArrayList<>(litLanterns));
	}

	private void updateLight(){
		if (lit == null || lit.length != length()){
			lit = new boolean[length()];
		}
		for (int i = 0; i < lit.length; i++){
			lit[i] = false;
			for (int l : litLanterns){
				if (distance(i, l) <= LIGHT_RADIUS){
					lit[i] = true;
					break;
				}
			}
		}
	}

	private boolean[] litSight;

	@Override
	public void updateFieldOfView( Char c, boolean[] fieldOfView ) {
		super.updateFieldOfView( c, fieldOfView );

		if (!lanternMine() || !(c instanceof Hero) || lit == null) return;

		if (c.buff(Blindness.class) == null && c.isAlive()) {
			if (litSight == null || litSight.length != length()) {
				litSight = new boolean[length()];
			}
			ShadowCaster.castShadow(c.pos % width(), c.pos / width(), width(), litSight, losBlocking, LIT_VIEW_DISTANCE);
			for (int i = 0; i < length(); i++) {
				if (litSight[i] && lit[i]) fieldOfView[i] = true;
			}
		}

		for (int i = 0; i < length(); i++){
			if (fieldOfView[i] && map[i] == Terrain.WALL_DECO && !lit[i]){
				fieldOfView[i] = false;
			}
		}
	}

	@Override
	protected Class<?> textClass() {
		return QuartzCavesLevel.class;
	}

	@Override
	public String tileName( int tile ) {
		if (tile == Terrain.STATUE_SP && lanternMine()){
			return Messages.get(QuartzMiningLevel.class, "lantern_name");
		}
		return super.tileName( tile );
	}

	@Override
	public String tileDesc( int tile ) {
		if (tile == Terrain.STATUE_SP && lanternMine()){
			return Messages.get(QuartzMiningLevel.class, "lantern_desc");
		} else if (tile == Terrain.BARRICADE){
			return Messages.get(QuartzMiningLevel.class, "barricade_desc");
		}
		return super.tileDesc( tile );
	}

	private static final String LIT_LANTERNS = "lit_lanterns";
	private static final String RAILS = "rails";
	private static final String STATIONS = "stations";

	private static int[] toArray( HashSet<Integer> cells ){
		int[] arr = new int[cells.size()];
		int i = 0;
		for (int c : cells) arr[i++] = c;
		return arr;
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( LIT_LANTERNS, toArray(litLanterns) );
		bundle.put( RAILS, toArray(rails) );
		int[] st = new int[stations.size()];
		for (int i = 0; i < st.length; i++) st[i] = stations.get(i);
		bundle.put( STATIONS, st );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		if (lanternMine()) viewDistance = DARK_VIEW_DISTANCE;
		litLanterns.clear();
		if (bundle.contains(LIT_LANTERNS)) {
			for (int l : bundle.getIntArray(LIT_LANTERNS)) litLanterns.add(l);
		}
		updateLight();
		rails.clear();
		if (bundle.contains(RAILS)) {
			for (int r : bundle.getIntArray(RAILS)) rails.add(r);
		}
		stations.clear();
		if (bundle.contains(STATIONS)) {
			for (int st : bundle.getIntArray(STATIONS)) stations.add(st);
		}
	}

	//광부 랜턴 기둥은 석영 계열 시트마다 그림이 달라 장식 시트 한 칸에 담을 수 없다
	@Override
	protected boolean drawsApart( int terrain ) {
		return terrain != Terrain.STATUE_SP;
	}

	@Override
	protected boolean quartzRegion() {
		return true;
	}
}
