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
import dev.catailog.vanisheddungeon.actors.blobs.Evaporation;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.DevouredKing;
import dev.catailog.vanisheddungeon.actors.mobs.DevouredKingDecree;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.Pushing;
import dev.catailog.vanisheddungeon.effects.particles.FlameParticle;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.tiles.CustomTilemap;
import dev.catailog.vanisheddungeon.tiles.DungeonTileSheet;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.Tilemap;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;

public class DevouredKingLevel extends Level {

	private static final String BUILDING = Assets.Environment.DEVOURED_KING_25;

	private static final int W = 25;
	private static final int H = 40;
	private static final int CX = 12;
	private static final int CY = 22;
	private static final int REACH = 10;
	private static final int CORNER = 14;
	private static final int DOOR_ROW = CY + REACH + 1;
	private static final int ENTRANCE_ROW = DOOR_ROW + 4;

	private static final int BUILDING_LEFT = CX - 4;
	private static final int BUILDING_TOP  = 2;
	private static final int BUILDING_W    = 9;
	private static final int BUILDING_H    = 10;
	private static final int EXIT_ROW      = BUILDING_TOP + 1;
	private static final int THRONE_ROW    = BUILDING_TOP + 4;
	private static final int STAIRS_END    = BUILDING_TOP + BUILDING_H - 2;

	{
		color1 = ForgeLevel.LEAF_COLOR1;
		color2 = ForgeLevel.LEAF_COLOR2;
		viewDistance = 14;
	}

	private int phase = 1;
	private boolean soldiers = false;
	private boolean started = false;

	public void startAt( int phase, boolean soldiers ) {
		this.phase = phase;
		this.soldiers = soldiers;
	}

	public int startPhase() {
		return phase;
	}

	public boolean startsWithSoldiers() {
		return soldiers;
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_DEVOURED_KING;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_DEVOURED_KING;
	}

	@Override
	public String featuresTex() {
		return Assets.Environment.TERRAIN_FEATURES_DEVOURED_KING;
	}

	@Override
	public String raisedTerrainTex() {
		return Assets.Environment.RAISED_TERRAIN_FORGE;
	}

	@Override
	protected Class<?> textClass() {
		return ForgeLevel.class;
	}

	@Override
	public boolean hasMoltenDross() {
		return true;
	}

	//차가운 용암은 물이 아니라 밑이 비치지 않는다. 냉각수는 다른 물처럼 비친다
	@Override
	public float commonLiquidOpacity() {
		return 1;
	}

	@Override
	public String coolantShoreTex() {
		return Assets.Environment.TILES_FORGE;
	}

	//물 혼합물 등으로 생긴 물은 용광로 층처럼 진짜 물(냉각수)이라 불을 끄고 마른다
	@Override
	public boolean quenchesFire( int cell ) {
		return Evaporation.isRealWater( cell );
	}

	@Override
	public void playLevelMusic() {
		if (locked) Music.INSTANCE.play( Assets.Music.HALLS_BOSS, true );
		else        Music.INSTANCE.end();
	}

	public int centre() {
		return CX + CY * W;
	}

	public boolean inHall( int cell ) {
		int dx = Math.abs( cell % W - CX ), dy = Math.abs( cell / W - CY );
		return dx <= REACH && dy <= REACH && dx + dy <= CORNER;
	}

	//석상 둘은 좌우를 뒤집은 짝이라 지형이 다르다
	private static int obstacle( int dx, int dy ) {
		if (Math.abs( dx ) == 4 && Math.abs( dy ) == 8) return Terrain.REGION_DECO;
		if (Math.abs( dx ) != 8) return -1;
		if (dy == 4)  return Terrain.REGION_DECO_ALT;
		if (dy == -4) return dx < 0 ? Terrain.STATUE : Terrain.STATUE_SP;
		return -1;
	}

	@Override
	protected int regionDecoAltFloor() {
		return Terrain.EMPTY;
	}

	private static String textKey( int tile ) {
		switch (tile) {
			case Terrain.STATUE:
			case Terrain.STATUE_SP:   return "statue";
			case Terrain.REGION_DECO: return "region_deco";
			case Terrain.WALL_DECO:   return "emblem";
			//홀 고리의 액체는 용광로의 쇳물 찌꺼기가 아니라 차가운 용암이다(그림, 이름, 설명). 작동은 쇳물 찌꺼기와 같다
			case Terrain.WATER:       return "water";
			default:                  return null;
		}
	}

	//장식 벽의 다른 그림은 왕관 문장이 아니라 흘러내린 용암이다
	private boolean lavaWall( int cell ) {
		return map[cell] == Terrain.WALL_DECO
				&& DungeonTileSheet.getVisualWithAlts( DungeonTileSheet.FLAT_WALL_DECO, cell ) != DungeonTileSheet.FLAT_WALL_DECO;
	}

	@Override
	public String cellName( int cell ) {
		if (Evaporation.isRealWater( cell )) return Messages.get( ForgeLevel.class, "coolant_name" );
		return lavaWall( cell ) ? Messages.get( DevouredKingLevel.class, "lava_name" ) : super.cellName( cell );
	}

	@Override
	public String cellDesc( int cell ) {
		if (Evaporation.isRealWater( cell )) return Messages.get( ForgeLevel.class, "coolant_desc" );
		return lavaWall( cell ) ? Messages.get( DevouredKingLevel.class, "lava_desc" ) : super.cellDesc( cell );
	}

	@Override
	public String tileName( int tile ) {
		String key = textKey( tile );
		return key != null ? Messages.get( DevouredKingLevel.class, key + "_name" ) : super.tileName( tile );
	}

	@Override
	public String tileDesc( int tile ) {
		String key = textKey( tile );
		return key != null ? Messages.get( DevouredKingLevel.class, key + "_desc" ) : super.tileDesc( tile );
	}

	private boolean channel( int cell ) {
		int dx = cell % W - CX, dy = cell / W - CY;
		double r = Math.sqrt( dx * dx + dy * dy );
		return r >= 4.5 && r < 6.5 && Math.abs( dx ) > 1 && Math.abs( dy ) > 1;
	}

	public ArrayList<Integer> hallCells() {
		ArrayList<Integer> cells = new ArrayList<>();
		for (int cell = 0; cell < length(); cell++) {
			if (inHall( cell )) cells.add( cell );
		}
		return cells;
	}

	@Override
	protected boolean build() {
		setSize( W, H );
		for (int cell : hallCells()) {
			Painter.set( this, cell, Terrain.EMPTY );
			int obstacle = obstacle( cell % W - CX, cell / W - CY );
			if (channel( cell ))     Painter.set( this, cell, Terrain.WATER );
			else if (obstacle != -1) Painter.set( this, cell, obstacle );
		}
		Painter.fill( this, CX - 1, DOOR_ROW, 3, ENTRANCE_ROW - DOOR_ROW + 1, Terrain.EMPTY );
		for (int cell = 0; cell < length(); cell++) {
			if (map[cell] == Terrain.EMPTY && Random.Int( 20 ) == 0) map[cell] = Terrain.EMPTY_DECO;
		}
		buildExit();
		decorateWalls();
		int entrance = CX + ENTRANCE_ROW * W;
		map[entrance] = Terrain.ENTRANCE;
		transitions.add( new LevelTransition( this, entrance, LevelTransition.Type.REGULAR_ENTRANCE ) );
		return true;
	}

	private void buildExit() {
		//벽이 두 줄이면 첫 줄이 안쪽 벽으로 쳐져 안개에 가린다
		Painter.fill( this, BUILDING_LEFT, BUILDING_TOP, BUILDING_W, 1, Terrain.WALL_DECO );
		Painter.fill( this, BUILDING_LEFT, EXIT_ROW, BUILDING_W, STAIRS_END - EXIT_ROW + 1, Terrain.CUSTOM_DECO );
		Painter.fill( this, BUILDING_LEFT + 2, EXIT_ROW + 1, BUILDING_W - 4, STAIRS_END - EXIT_ROW, Terrain.EMPTY );
		Painter.fill( this, BUILDING_LEFT, STAIRS_END + 1, BUILDING_W, 1, Terrain.EMPTY );
		Painter.set( this, CX, THRONE_ROW, Terrain.CUSTOM_DECO );

		LevelTransition exit = new LevelTransition( this, CX + EXIT_ROW * W, LevelTransition.Type.REGULAR_EXIT );
		widenExit( exit );
		transitions.add( exit );

		customTiles.add( new BuildingFloor() );
		CustomTilemap cover = new BuildingCover();
		cover.setRect( BUILDING_LEFT, BUILDING_TOP, BUILDING_W, BUILDING_H );
		customTiles.add( cover );
		customWalls.add( new BuildingWalls() );
		placeGate( this, BUILDING_LEFT + GATE_LEFT - 1, BUILDING_TOP - 1, new KingsGate(), new KingsGateTop() );
	}

	//출구 구역은 열린 왕의 문 안 3x2칸(내려가는 철계단 그림)이다. 밟는 칸은 가운데 열의 두 칸뿐이고, 양옆 칸을 누르면 가운데 계단으로 간다
	private static void widenExit( LevelTransition exit ) {
		exit.set( CX - 1, BUILDING_TOP, CX + 1, EXIT_ROW );
	}

	static void placeGate( Level level, int left, int top, KingsGate gate, KingsGate wall ) {
		gate.pos( left, top );
		level.customTerrain.add( gate );
		wall.pos( left, top );
		level.customWalls.add( wall );
	}

	private void decorateWalls() {
		for (int y = STAIRS_END; y < DOOR_ROW; y++) {
			for (int x = 1; x < W - 1; x++) {
				int cell = x + y * W;
				if (map[cell] == Terrain.WALL && inHall( cell + W ) && Math.min( x, W - 1 - x ) % 2 == 1) map[cell] = Terrain.WALL_DECO;
			}
		}
	}

	//장식 벽은 낮은 변주가 흘러내린 용암, 높은 변주가 왕관 문장이다
	@Override
	public void arrangeVariance( byte[] variance ) {
		for (int cell = STAIRS_END * W; cell < length(); cell++) {
			if (map[cell] == Terrain.WALL_DECO) variance[cell] = 99;
		}
	}

	@Override
	protected boolean breaksDespiteBoss( int cell ) {
		return true;
	}

	@Override
	public boolean fixedObstacle( int cell ) {
		return cell == CX + THRONE_ROW * W;
	}

	private static boolean exitOpen() {
		return Dungeon.level.map[Dungeon.level.exit()] == Terrain.EXIT;
	}

	//시트는 닫힌 건물, 열린 건물, 낱칸, 왕좌와 용암 덩이 순서다
	private static final int OPEN        = 96;
	private static final int THRONE_BACK = 188;
	private static final int OPEN_LINTEL = 190;
	private static final int OPEN_DARK   = 286;
	private static final int COVER       = 192;
	private static final int COVER_END   = 8;
	//양쪽 옆벽의 귀퉁이와, 건물 아래 한 줄까지 이어지는 벽돌 면
	private static final int LEFT_CORNER  = 282;
	private static final int RIGHT_CORNER = 283;
	private static final int LEFT_FACE    = 284;
	private static final int RIGHT_FACE   = 285;
	//건물 윗벽과 문 앞면이 건물 위 칸으로 올라간 아랫부분(닫힌 건물, 열린 건물 9칸씩), 양쪽 귀퉁이, 열린 문 상인방
	private static final int ABOVE        = 288;
	private static final int ABOVE_OPEN   = 297;
	private static final int LEFT_CORNER_ABOVE  = 306;
	private static final int RIGHT_CORNER_ABOVE = 307;
	private static final int OPEN_LINTEL_ABOVE  = 308;

	//건물 칸이 무엇인지: # 벽, G 문, P 단의 철판, S 계단, T 왕좌, L 굳은 용암, D와 U 아래층과 위층으로 가는 통로, 나머지는 지형 그대로
	private static final String PARTS =
			"###GGG###" +
			"###GGG###" +
			"LLPPPPPLL" +
			"LLPPPPPLL" +
			"LLPPTPPLL" +
			"LLPPPPPLL" +
			"LLSSSSSLL" +
			"LLSSSSSLL" +
			"LL.....LL" +
			".........";

	static String partText( char part, boolean gateOpen, boolean name ) {
		String key;
		switch (part) {
			case '#': return terrainText( Terrain.WALL, name );
			case 'P': return terrainText( Terrain.EMPTY_SP, name );
			case 'G': key = gateOpen ? "gate_open" : "gate"; break;
			case 'S': key = "stairs"; break;
			case 'T': key = "throne"; break;
			case 'L': key = "lava";   break;
			case 'D': key = "passage_down"; break;
			case 'U': key = "passage_up";   break;
			default:  return null;
		}
		if (part == 'G' && name) key = "gate";
		return Messages.get( DevouredKingLevel.class, key + (name ? "_name" : "_desc") );
	}

	private static String terrainText( int terrain, boolean name ) {
		return name ? Dungeon.level.tileName( terrain ) : Dungeon.level.tileDesc( terrain );
	}

	private static char part( int tileX, int tileY ) {
		if (tileY >= BUILDING_H) return '.';
		boolean passage = exitOpen() && gate( tileX, tileY ) && tileX == CX - BUILDING_LEFT;
		return passage ? 'D' : PARTS.charAt( tileX + tileY * BUILDING_W );
	}

	private static final int THRONE_LEFT = 3;
	private static final int THRONE_TOP  = 3;
	static final int THRONE_W            = 3;
	private static final int THRONE_H    = 2;

	static boolean throne( int x, int y ) {
		return y == THRONE_TOP + 1 && x >= THRONE_LEFT && x < THRONE_LEFT + THRONE_W || y == THRONE_TOP && x == THRONE_LEFT + 1;
	}

	static int coverTile( int x, int y, int first, int end ) {
		boolean lava = (x < 2 || x > 6) && y >= 3 && y <= end;
		return throne( x, y ) || lava ? first + x + y * BUILDING_W : -1;
	}

	static int[] throneTiles( int first ) {
		int[] tiles = new int[THRONE_W * THRONE_H];
		for (int i = 0; i < tiles.length; i++) {
			int x = THRONE_LEFT + i % THRONE_W, y = THRONE_TOP + i / THRONE_W;
			tiles[i] = throne( x, y ) ? first + x + y * BUILDING_W : -1;
		}
		return tiles;
	}

	static final int GATE_LEFT           = 3;
	static final int GATE_W              = 3;
	private static final int GATE_H      = 2;
	static final int GATE_ART_H          = GATE_H + 1;
	static final int GATE_PILLAR         = 2;

	private static boolean gate( int x, int y ) {
		return y < GATE_H && x >= GATE_LEFT && x < GATE_LEFT + GATE_W;
	}

	private static int[][] gateTiles( boolean open ) {
		int cols = GATE_W + 2;
		int[] floor = new int[cols * GATE_ART_H];
		int[] above = new int[cols * GATE_ART_H];
		Arrays.fill( above, -1 );
		for (int i = 0; i < floor.length; i++) {
			int x = GATE_LEFT - 1 + i % cols, y = i / cols - 1;
			floor[i] = y < 0 ? (open ? ABOVE_OPEN : ABOVE) + x : x + y * BUILDING_W + (open ? OPEN : 0);
		}
		if (open) {
			above[cols / 2] = OPEN_LINTEL_ABOVE;
			above[cols + cols / 2] = OPEN_LINTEL;
			above[2 * cols + cols / 2] = OPEN_DARK;
		}
		return new int[][]{ floor, above };
	}

	static int[] coverTiles( int w, int h, int first, int end ) {
		int[] data = new int[w * h];
		for (int i = 0; i < data.length; i++) data[i] = coverTile( i % w, i / w, first, end );
		return data;
	}

	public static class BuildingCover extends CustomTilemap {

		{
			texture = BUILDING;
		}

		@Override
		protected int[] artTiles( Level level ) {
			return coverTiles( tileW, tileH, COVER, COVER_END );
		}

		//왕좌와 굳은 용암은 바닥에 놓인 물건이라 그 칸에는 물도 풀도 들지 않는다
		@Override
		public boolean coversGround( Level level, int tileX, int tileY ) {
			return artTiles( level )[tileX + tileY * tileW] >= 0;
		}

		private char coverPart( int tileX, int tileY ) {
			return throne( tileX, tileY ) ? 'T' : part( tileX, tileY );
		}

		@Override
		public String name( int tileX, int tileY ) {
			return partText( coverPart( tileX, tileY ), exitOpen(), true );
		}

		@Override
		public String desc( int tileX, int tileY ) {
			return partText( coverPart( tileX, tileY ), exitOpen(), false );
		}

		@Override
		public Image whole( int tileX, int tileY ) {
			return throne( tileX, tileY ) ? join( throneTiles( COVER ), THRONE_W ) : null;
		}
	}

	public static class BuildingFloor extends CustomTilemap {

		{
			texture = BUILDING;
			place();
		}

		private void place() {
			setRect( BUILDING_LEFT, BUILDING_TOP, BUILDING_W, BUILDING_H + 1 );
		}

		//철판 단과 계단은 바닥 그림이라 물에 잠기고 그 위에 풀과 불씨가 생기지 않는다
		@Override
		protected boolean cutsForWater() {
			return true;
		}

		//계단은 높이가 다른 곳으로 보여 물이 들지 않는다(다 올라온 철판 단은 든다)
		@Override
		public boolean allowWater( int tileX, int tileY ) {
			return tileY >= BUILDING_H || PARTS.charAt( tileX + tileY * BUILDING_W ) != 'S';
		}

		//계단 아래 바닥 줄부터는 풀이 자란다. 양끝 아래로 용암이 흘러나온 그림 칸만 막는다
		@Override
		public boolean coversGround( Level level, int tileX, int tileY ) {
			if (tileY < BUILDING_H - 2) return super.coversGround( level, tileX, tileY );
			if (tileY < BUILDING_H && PARTS.charAt( tileX + tileY * BUILDING_W ) == 'L') return true;
			int art = artTiles( level )[tileX + tileY * tileW];
			return art == LEFT_FACE || art == RIGHT_FACE;
		}

		@Override
		protected int[] artTiles( Level level ) {
			int[] data = new int[tileW * tileH];
			int below = BUILDING_W * BUILDING_H;
			for (int i = 0; i < data.length; i++) data[i] = i < below ? i + (exitOpen() ? OPEN : 0) : -1;
			data[below] = LEFT_FACE;
			data[data.length - 1] = RIGHT_FACE;
			return data;
		}

		void show() {
			if (vis != null) vis.map( artTiles( Dungeon.level ), tileW );
		}

		//건물 밖 아랫줄은 대장간 시트의 바닥 칸을 그대로 쓴다
		@Override
		protected Object borrowedSheet() {
			return Assets.Environment.TILES_FORGE;
		}

		@Override
		protected Class<?> borrowedText() {
			return ForgeLevel.class;
		}

		@Override
		public String name( int tileX, int tileY ) {
			String text = partText( part( tileX, tileY ), exitOpen(), true );
			return text != null ? text : super.name( tileX, tileY );
		}

		@Override
		public String desc( int tileX, int tileY ) {
			String text = partText( part( tileX, tileY ), exitOpen(), false );
			return text != null ? text : super.desc( tileX, tileY );
		}

		//위에 왕좌나 용암이 겹친 칸에서 이 그림의 글을 덧붙이지 않는다
		@Override
		public boolean namesFloor( int tileX, int tileY ) {
			return true;
		}

		@Override
		public Image whole( int tileX, int tileY ) {
			if (!gate( tileX, tileY ) || part( tileX, tileY ) != 'G') return null;
			int[][] tiles = gateTiles( exitOpen() );
			return join( GATE_W + 2, SIZE - GATE_PILLAR, new Object[]{ BUILDING, Assets.Environment.DEVOURED_KING_GATE, BUILDING },
					new int[][]{ tiles[0], KingsGate.tiles( exitOpen() ? KingsGate.OPENED : KingsGate.CLOSED ), tiles[1] } );
		}
	}

	//왕의 문(기둥, 문짝, 왕관 문장)만 담은 그림. 밑은 건물 바닥 그림의 보강 철판이고, 장애물처럼 그 위에 선다.
	//윗줄은 벽 층 판(KingsGateTop)이 그 뒤에 선 영웅 위에 한 번 더 그린다
	public static class KingsGate extends CustomTilemap {

		{
			texture = Assets.Environment.DEVOURED_KING_GATE;
			tileW = GATE_W + 2;
			tileH = GATE_ART_H;
		}

		//시트는 닫힌 문, 열린 문, 26층 입구 건물 문 순서로 한 판씩이다
		static final int CLOSED = 0, OPENED = 1, ENTRANCE = 2;
		private static final int PANEL = (GATE_W + 2) * GATE_ART_H;

		static int[] tiles( int panel ) {
			int[] data = new int[PANEL];
			for (int i = 0; i < data.length; i++) data[i] = panel * PANEL + i;
			return data;
		}

		protected int panel() {
			return exitOpen() ? OPENED : CLOSED;
		}

		protected boolean topOnly() {
			return false;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			show();
			return v;
		}

		void show() {
			if (vis == null) return;
			int[] data = tiles( panel() );
			if (topOnly()) {
				//문 앞면 윗부분은 위 칸과 건물 맨 윗줄 두 줄에 걸친다
				Arrays.fill( data, 2 * tileW, data.length, -1 );
				//열린 문 가운데 두 칸은 상인방과 통로 어둠이 그린다
				if (panel() != CLOSED) data[tileW / 2] = data[tileW + tileW / 2] = -1;
			}
			vis.map( data, tileW );
		}

		//조사 창은 건물 바닥 그림이 문을 바닥과 겹쳐 보인다(BuildingFloor.whole)
		@Override
		public Image image( int tileX, int tileY ) {
			return null;
		}
	}

	public static class KingsGateTop extends KingsGate {

		@Override
		protected boolean topOnly() {
			return true;
		}
	}

	//문 앞면의 맨 윗줄과 왕좌 등받이는 그 뒤에 선 영웅을 가린다
	public static class BuildingWalls extends CustomTilemap {

		{
			texture = BUILDING;
			place();
		}

		private void place() {
			setRect( BUILDING_LEFT - 1, BUILDING_TOP - 1, BUILDING_W + 2, BUILDING_H + 1 );
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			show();
			return v;
		}

		void show() {
			if (vis == null) return;
			int[] data = new int[tileW * tileH];
			Arrays.fill( data, -1 );
			for (int x = 1; x < tileW - 1; x++) {
				data[x] = (exitOpen() ? ABOVE_OPEN : ABOVE) + x - 1;
				data[tileW + x] = x - 1 + (exitOpen() ? OPEN : 0);
			}
			data[0] = LEFT_CORNER_ABOVE;
			data[tileW - 1] = RIGHT_CORNER_ABOVE;
			data[tileW] = LEFT_CORNER;
			data[2 * tileW - 1] = RIGHT_CORNER;
			if (exitOpen()) {
				data[tileW / 2] = OPEN_LINTEL_ABOVE;
				data[tileW + tileW / 2] = OPEN_LINTEL;
				data[2 * tileW + tileW / 2] = OPEN_DARK;
			}
			data[(THRONE_ROW - BUILDING_TOP) * tileW + tileW / 2] = THRONE_BACK;
			vis.map( data, tileW );
		}
	}

	@Override
	protected void createMobs() {
	}

	@Override
	protected void createItems() {
	}

	@Override
	public Mob createMob() {
		return null;
	}

	@Override
	public Actor addRespawner() {
		if (started) return null;
		Actor watch = new ThroneWatch();
		Actor.add( watch );
		return watch;
	}

	//영웅의 차례 바로 앞마다 영웅이 문을 지나 홀에 들어섰는지 본다
	private static class ThroneWatch extends Actor {

		private static final float RETRY = 0.1f;

		{
			actPriority = HERO_PRIO + 1;
		}

		@Override
		protected boolean act() {
			DevouredKingLevel level = Dungeon.level instanceof DevouredKingLevel ? (DevouredKingLevel) Dungeon.level : null;
			if (level == null || level.started) {
				Actor.remove( this );
			} else if (Dungeon.hero.cooldown() > 0) {
				spendConstant( Dungeon.hero.cooldown() );
			} else if (level.heroInHall()) {
				Actor.remove( this );
				level.startFight();
			} else {
				spendConstant( RETRY );
			}
			return true;
		}
	}

	//병사가 올라오는 용암 고리의 칸. 영웅에게서 떨어진 곳 가운데 가까운 절반에서 고르고, 다 막혔으면 홀의 아무 빈 칸
	public int soldierCell() {
		ArrayList<Integer> far = new ArrayList<>(), near = new ArrayList<>(), any = new ArrayList<>();
		for (int cell : hallCells()) {
			if (!passable[cell] || Actor.findChar( cell ) != null) continue;
			any.add( cell );
			if (!channel( cell )) continue;
			near.add( cell );
			if (distance( cell, Dungeon.hero.pos ) >= 5) far.add( cell );
		}
		far.sort( ( a, b ) -> Float.compare( trueDistance( a, Dungeon.hero.pos ), trueDistance( b, Dungeon.hero.pos ) ) );
		far.subList( (far.size() + 1) / 2, far.size() ).clear();
		ArrayList<Integer> cells = !far.isEmpty() ? far : !near.isEmpty() ? near : any;
		return cells.isEmpty() ? -1 : Random.element( cells );
	}

	@Override
	public int randomRespawnCell( Char ch ) {
		//싸우는 동안 순간이동으로 닫힌 문 밖에 나가면 싸움이 끝나지 않는다
		if (locked) {
			ArrayList<Integer> cells = new ArrayList<>();
			for (int cell : hallCells()) {
				if (passable[cell] && Actor.findChar( cell ) == null) cells.add( cell );
			}
			return cells.isEmpty() ? -1 : Random.element( cells );
		}
		for (int i : PathFinder.NEIGHBOURS8) {
			int cell = entrance() + i;
			if (passable[cell] && Actor.findChar( cell ) == null) return cell;
		}
		return -1;
	}

	private void setDoor( int terrain ) {
		for (int x = CX - 1; x <= CX + 1; x++) Level.set( x + DOOR_ROW * W, terrain, this );
		buildFlagMaps();
		cleanWalls();
		GameScene.updateMap();
		Dungeon.observe();
	}

	private static final int THRONE_FRONT = CX + (THRONE_ROW + 1) * W;

	//시야가 아니라 영웅의 자리로 본다. 맵 전체 시야나 동료의 시야로 문 밖에서 시작하면 들어오는 문이 닫혀 영웅이 갇힌다
	boolean heroInHall() {
		Hero hero = Dungeon.hero;
		return hero.isAlive() && hero.pos / W < DOOR_ROW && inHall( hero.pos );
	}

	private int freeNear( int cell ) {
		int best = -1;
		for (int c = 0; c < DOOR_ROW * W; c++) {
			if (!passable[c] || Actor.findChar( c ) != null) continue;
			if (best == -1 || trueDistance( c, cell ) < trueDistance( best, cell )) best = c;
		}
		return best;
	}

	//문이 닫히는 칸에 선 것은 벽에 갇히므로 홀 안으로 들인다
	private void clearDoorway() {
		for (int x = CX - 1; x <= CX + 1; x++) {
			int cell = x + DOOR_ROW * W;
			Char ch = Actor.findChar( cell );
			int to = ch == null ? -1 : freeNear( cell );
			if (to == -1) continue;
			if (ch.sprite != null) Actor.add( new Pushing( ch, cell, to ) );
			ch.pos = to;
			occupyCell( ch );
		}
	}

	private void startFight() {
		started = true;
		seal();
		clearDoorway();
		setDoor( Terrain.WALL );

		DevouredKing boss = new DevouredKingDecree();
		boss.pos = freeNear( THRONE_FRONT );
		GameScene.add( boss, 1f );
		boss.startAt( phase, soldiers );
		boss.emerge();
		boss.notice();

		Dungeon.hero.interrupt();
		Dungeon.hero.checkVisibleMobs();
		Game.runOnRenderThread( () -> Music.INSTANCE.play( Assets.Music.HALLS_BOSS, true ) );
	}

	@Override
	public void unseal() {
		super.unseal();
		setDoor( Terrain.EMPTY );
		openExit();
		Game.runOnRenderThread( () -> Music.INSTANCE.fadeOut( 3f, () -> Music.INSTANCE.end() ) );
	}

	private void openExit() {
		boolean won = true;
		for (Mob mob : mobs) {
			if (mob instanceof DevouredKing && mob.isAlive()) won = false;
		}
		if (!won) return;
		for (int cell : exitCells()) {
			if (cell % W != CX) continue;
			Level.set( cell, Terrain.EXIT, this );
			GameScene.updateMap( cell );
		}
		for (CustomTilemap t : customTiles) if (t instanceof BuildingFloor) ((BuildingFloor) t).show();
		for (CustomTilemap t : customWalls) if (t instanceof BuildingWalls) ((BuildingWalls) t).show();
		for (CustomTilemap t : customTerrain) if (t instanceof KingsGate) ((KingsGate) t).show();
		for (CustomTilemap t : customWalls) if (t instanceof KingsGate) ((KingsGate) t).show();
		CellEmitter.get( exit() ).burst( FlameParticle.FACTORY, 20 );
		Sample.INSTANCE.play( Assets.Sounds.UNLOCK );
		Dungeon.observe();
	}

	private int[] exitCells() {
		LevelTransition exit = getTransition( LevelTransition.Type.REGULAR_EXIT );
		int[] cells = new int[(exit.right - exit.left + 1) * (exit.bottom - exit.top + 1)];
		int i = 0;
		for (int y = exit.top; y <= exit.bottom; y++) {
			for (int x = exit.left; x <= exit.right; x++) cells[i++] = x + y * W;
		}
		return cells;
	}

	private static final String PHASE = "phase";
	private static final String SOLDIERS = "soldiers";
	private static final String STARTED = "started";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( PHASE, phase );
		bundle.put( SOLDIERS, soldiers );
		bundle.put( STARTED, started );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		phase = bundle.getInt( PHASE );
		soldiers = bundle.getBoolean( SOLDIERS );
		started = bundle.getBoolean( STARTED );
	}
}
