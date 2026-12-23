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
import dev.catailog.vanisheddungeon.actors.mobs.Aion;
import dev.catailog.vanisheddungeon.actors.mobs.AionAfterimage;
import dev.catailog.vanisheddungeon.actors.mobs.AionGear;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.effects.particles.WindParticle;
import dev.catailog.vanisheddungeon.items.Amulet;
import dev.catailog.vanisheddungeon.items.journal.VanishedPage;
import dev.catailog.vanisheddungeon.journal.Document;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.tiles.CustomTilemap;
import dev.catailog.vanisheddungeon.tiles.DungeonTileSheet;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.Tilemap;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;

public class LastLevel extends Level {

	{
		color1 = 0x8c2f00;
		color2 = 0x994c00;

		viewDistance = Math.min(4, viewDistance);
	}

	@Override
	protected Class<?> textClass() {
		return HallsLevel.class;
	}

	@Override
	public void playLevelMusic() {
		if (Aion.fightActive()) {
			//저장 후 전투 도중에 로드했을 때 전투를 이어 가게 하는 것도 이거
			Aion.onFightEntered();
		} else if (Statistics.amuletObtained) {
			Music.INSTANCE.end();
		} else {
			Music.INSTANCE.play(Assets.Music.THEME_FINALE, true);
		}
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_HALLS;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_HOT_SPRING;
	}

	@Override
	public void create() {
		super.create();
		applyFlags();
	}

	//이 플래그들은 저장하지 않고 다시 만들어서 로드할 때마다 다시 적용해야 함
	void applyFlags() {
		for (int i=0; i < length(); i++) {
			int flags = Terrain.flags[map[i]];
			if ((flags & Terrain.PIT) != 0){
				passable[i] = avoid[i] = false;
				solid[i] = true;
			}
		}
		int top = storyTop();
		for (int i = (top + STORY_HEIGHT-ROOM_TOP+2)*width; i < length(); i++){
			passable[i] = avoid[i] = false;
			solid[i] = true;
		}
		for (int i = (top + STORY_HEIGHT-ROOM_TOP+1)*width; i < length(); i++){
			int x = i % width - storyX();
			int y = i / width - top;
			if (x < 4 || x > 12 || y >= STORY_HEIGHT-1){
				discoverable[i] = false;
			} else {
				visited[i] = true;
			}
		}
		//옛 판은 이 위에 아이온 아레나가 붙어 있었다. 아레나는 갈래 층으로 옮겨 그 칸은 아무것도 없는 검은 칸이다
		for (int i = 0; i < top*width; i++){
			discoverable[i] = false;
		}
	}

	private static final int ROOM_TOP = 10;

	private static final int STORY_WIDTH = 16;
	private static final int STORY_HEIGHT = 64;
	private static final int MID = STORY_WIDTH/2;

	//옛 판은 위에 아레나 21줄이 붙은 21칸 너비 층이라, 길과 방의 자리를 층 크기로 셈
	private int storyTop() {
		return height - STORY_HEIGHT;
	}

	private int storyX() {
		return (width - STORY_WIDTH)/2;
	}

	int storyCell( int x, int y ) {
		return (storyTop() + y)*width + storyX() + x;
	}

	public int amuletPos() {
		return storyCell( MID, 12 );
	}

	//길을 두른 것은 몇 칸 높이라, 밑이 보이면 위까지 보인다. 밟는 칸은 더 보이지 않는다
	@Override
	public void updateFieldOfView( Char c, boolean[] fieldOfView ) {
		super.updateFieldOfView( c, fieldOfView );
		if (c != Dungeon.hero) return;
		for (CustomTilemap tiles : customTerrain) {
			if (tiles instanceof EdgeVisuals) ((EdgeVisuals) tiles).showWhole( this, fieldOfView );
		}
	}

	protected EdgeVisuals edgeVisuals() {
		return new EdgeVisuals();
	}

	protected EdgeWalls edgeWalls() {
		return new EdgeWalls();
	}

	//길을 두른 것은 낭떠러지 위에 선 장애물이다
	private static boolean chasm( int terrain ) {
		return terrain == Terrain.CHASM || terrain == Terrain.REGION_DECO_ALT;
	}

	@Override
	protected int regionDecoAltFloor() {
		return Terrain.CHASM;
	}

	@Override
	public boolean regionDecoAltHangsOverChasm() {
		return true;
	}

	private void fillStory( int x, int y, int w, int h, int terrain ) {
		Painter.fill( this, storyX() + x, storyTop() + y, w, h, terrain );
	}

	@Override
	protected boolean build() {
		
		setSize(STORY_WIDTH, STORY_HEIGHT);
		Arrays.fill( map, Terrain.CHASM );

		fillStory( 0, STORY_HEIGHT-1, STORY_WIDTH, 1, Terrain.WALL );
		fillStory( MID - 1, 10, 3, (STORY_HEIGHT-11), Terrain.EMPTY);
		fillStory( MID - 2, STORY_HEIGHT - 3, 5, 1, Terrain.EMPTY);
		fillStory( MID - 3, STORY_HEIGHT - 2, 7, 1, Terrain.EMPTY);

		int entrance = storyCell( MID, STORY_HEIGHT-ROOM_TOP );
		fillStory( 0, STORY_HEIGHT - ROOM_TOP, STORY_WIDTH, 2, Terrain.WALL);
		map[entrance] = Terrain.ENTRANCE;
		map[entrance+width] = Terrain.ENTRANCE;
		LevelTransition entry = new LevelTransition(this, entrance, LevelTransition.Type.REGULAR_ENTRANCE);
		entry.left--;
		entry.right++;
		entry.bottom += 2;
		transitions.add(entry);
		fillStory( 0, STORY_HEIGHT - ROOM_TOP + 2, STORY_WIDTH, 8, Terrain.EMPTY);
		fillStory( MID-1, STORY_HEIGHT - ROOM_TOP + 2, 3, 1, Terrain.ENTRANCE);

		for (int i=0; i < length(); i++) {
			if (map[i] == Terrain.EMPTY && Random.Int( 5 ) == 0) {
				map[i] = Terrain.EMPTY_DECO;
			}
		}

		fillStory( MID - 2, 9, 5, 7, Terrain.EMPTY);
		fillStory( MID - 3, 10, 7, 5, Terrain.EMPTY);

		placeCandles();
		map[amuletPos()] = Terrain.PEDESTAL;

		feeling = Feeling.NONE;
		viewDistance = Math.min(4, defaultViewDistance());

		CustomTilemap vis = new CustomFloor();
		vis.setRect( FLOOR_LEFT, 0, CustomFloor.WIDTH, STORY_HEIGHT - ROOM_TOP);
		customTiles.add(vis);

		vis = new CenterPieceVisuals();
		vis.pos(0, STORY_HEIGHT - ROOM_TOP);
		customTiles.add(vis);

		vis = new CenterPieceWalls();
		vis.pos(0, STORY_HEIGHT - ROOM_TOP-1);
		customWalls.add(vis);

		EdgeVisuals edge = edgeVisuals();
		edge.setRect( EDGE_X, EDGE_Y, EDGE_WIDTH, EDGE_HEIGHT );
		customTerrain.add(edge);
		edge.paint( this );

		vis = edgeWalls();
		vis.setRect( EDGE_X, EDGE_Y, EDGE_WIDTH, EDGE_HEIGHT );
		customWalls.add(vis);

		return true;
	}
	
	private static final int FLOOR_LEFT = 5;
	private static final int CENTER_X = 4, CENTER_Y = 1;

	//입구 쪽 길 끝은 어둠이 덮으므로 밝은 양초를 두지 않는 줄 수
	private static final int CANDLE_FREE_ROWS = 3;

	//길의 장식 바닥 칸과 부적 둘레에 양초를 세운다. 길이 막히지 않게 한 줄에 하나까지만 둔다
	private void placeCandles() {
		for (int y = 0; y < STORY_HEIGHT - ROOM_TOP; y++) {
			boolean placed = y >= STORY_HEIGHT - ROOM_TOP - CANDLE_FREE_ROWS;
			for (int x = FLOOR_LEFT; x < FLOOR_LEFT + CustomFloor.WIDTH; x++) {
				int cell = storyCell( x, y );
				if (map[cell] != Terrain.EMPTY_DECO) continue;
				Painter.set( this, cell, Terrain.EMPTY );
				if (placed) continue;
				Painter.set( this, cell, Terrain.STATUE );
				fixVariant( cell, CANDLES_PATH );
				placed = true;
			}
		}
		int ringTop = amuletPos() - 3 - 3*width;
		for (int i = 0; i < CustomFloor.CANDLES.length; i++) {
			int art = CustomFloor.CANDLES[i];
			if (art <= CustomFloor.DIRT) continue;
			int cell = ringTop + i % 7 + (i / 7) * width;
			Painter.set( this, cell, Terrain.STATUE );
			fixVariant( cell, art == CustomFloor.CANDLES_DENSE ? CANDLES_DENSE + Random.Int( 2 ) : CANDLES_EDGE + art - CustomFloor.CANDLES_EDGE_ART );
		}
	}

	@Override
	public boolean candlesLit() {
		return !Statistics.amuletObtained;
	}

	@Override
	public Mob createMob() {
		return null;
	}
	
	@Override
	protected void createMobs() {
	}

	public Actor addRespawner() {
		return null;
	}

	@Override
	protected void createItems() {
		drop( new Amulet(), amuletPos() );
		if (!Document.VANISHED_RECORD.isPageFound(Document.VANISHED_INTRO)){
			VanishedPage page = new VanishedPage();
			page.page(Document.VANISHED_INTRO);
			drop( page, amuletPos() );
		}
	}

	@Override
	public int randomRespawnCell( Char ch ) {
		ArrayList<Integer> candidates = new ArrayList<>();
		for (int i : PathFinder.NEIGHBOURS8){
			int cell = entrance() + i;
			if (passable[cell]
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

	@Override
	public Group addVisuals () {
		super.addVisuals();
		for (int i = 0; i < length(); i++) {
			if (map[i] == Terrain.REGION_DECO_ALT) visuals.add( new WindParticle.Wind( i ) );
		}
		return visuals;
	}

	//옛 판의 26층 아레나에서 싸우던 판인지. 불러온 뒤 아이온을 갈래 층에서 처음부터 다시 부름
	private boolean oldFight = false;

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		oldFight = mobs.removeIf( m -> m instanceof Aion || m instanceof AionGear || m instanceof AionAfterimage );
		if (oldFight) locked = false;
		//부적 칸에 받침대가 없던 세이브
		if (map[amuletPos()] != Terrain.PEDESTAL) {
			map[amuletPos()] = Terrain.PEDESTAL;
			buildFlagMaps();
		}
		applyFlags();
	}

	public boolean takeOldFight() {
		boolean was = oldFight;
		oldFight = false;
		return was;
	}

	//옛 판의 26층에 저장된 아레나 바닥 그림. 그 칸은 발견 불가라 보이지 않는다
	public static class ArenaFloor extends AionLevel.ArenaFloor {
	}

	public static class CustomFloor extends CustomTilemap {

		{
			texture = Assets.Environment.HALLS_SP;
		}

		@Override
		protected boolean cutsForWater() {
			return true;
		}

		static final int WIDTH = 7;
		static final int DIRT = 19, CANDLES_EDGE_ART = 42, CANDLES_DENSE = 46;
		private static final int CANDLES_PATCH = 27, AMULET_TAKEN = 8, SNUFFED_PATCH = 31;

		//길 바닥은 타일 시트의 맨바닥이 그리고, 이 덧그림은 양초 칸이 맨바닥인 예전 세이브의 양초만 그린다.
		//부적 둘레 7x7에서 DIRT는 양초가 없는 길이고 나머지가 양초 칸이다
		static final int[] CANDLES = new int[]{
				-1, 42, 46, 46, 46, 43, -1,
				42, 46, 46, 46, 46, 46, 43,
				46, 46, 45, 19, 44, 46, 46,
				46, 46, 19, 19, 19, 46, 46,
				46, 46, 43, 19, 42, 46, 46,
				44, 46, 46, 19, 46, 46, 45,
				-1, 44, 45, 19, 44, 45, -1
		};

		@Override
		protected int[] artTiles( Level level ) {
			int w = level.width();
			int amulet = ((LastLevel) level).amuletPos();
			int ringLeft = amulet % w - 3, ringTop = amulet / w - 3;
			int[] map = level.dryMap();
			int[] data = new int[tileW*tileH];
			Arrays.fill( data, -1 );
			for (int i = 0; i < data.length; i++){
				int x = tileX + i % tileW, y = tileY + i / tileW;
				int cell = x + y * w;
				//양초를 세운 칸은 양초가 부서져도 기록이 남는다
				boolean candles = Level.candles( level.fixedVariant( cell ) );
				int rx = x - ringLeft, ry = y - ringTop;
				if (rx >= 0 && ry >= 0 && rx < 7 && ry < 7) {
					int art = CANDLES[rx + ry * 7];
					if (art > DIRT && !candles) data[i] = oldCandles( art, cell );
				} else if (map[cell] == Terrain.EMPTY_DECO) {
					data[i] = Statistics.amuletObtained ? SNUFFED_PATCH : CANDLES_PATCH;
				}
			}
			return data;
		}

		private static int oldCandles( int art, int cell ) {
			byte[] variance = DungeonTileSheet.tileVariance;
			if (art == CANDLES_DENSE && variance != null && cell < variance.length && variance[cell] >= 50) art++;
			if (Statistics.amuletObtained) art += AMULET_TAKEN;
			return art;
		}

	}

	private static final int EDGE_X = 3;
	private static final int EDGE_Y = 4;
	private static final int EDGE_WIDTH = 11;
	private static final int EDGE_HEIGHT = 50;

	public static class EdgeVisuals extends CustomTilemap {

		{
			texture = Assets.Environment.HALLS_EDGE;
		}

		private static final int[] TOP = new int[]{
				-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
				-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
				-1, -1, -1, -1,  0,  1,  2, -1, -1, -1, -1,
				-1,  3,  4, -1,  5,  6,  7, -1,  8,  9, -1,
				-1, 10, 11, -1, 12, 13, 14, -1, 15, 16, -1,
				-1, 17, 18, -1, -1, -1, -1, -1, 19, 20, -1,
				21, 22, -1, -1, -1, -1, -1, -1, -1, 23, 24,
				25, 26, -1, -1, -1, -1, -1, -1, -1, 27, 28,
				29, 30, -1, -1, -1, -1, -1, -1, -1, 31, 32,
				25, -1, -1, -1, -1, -1, -1, -1, -1, -1, 28,
				33, 34, -1, -1, -1, -1, -1, -1, -1, 35, 36,
				-1, 25, 37, -1, -1, -1, -1, -1, 37, 28, -1,
				-1, 33, 34, 38, -1, -1, -1, 39, 35, 36, -1,
				-1, -1, 25, 26, -1, -1, -1, 27, 28, -1, -1,
				-1, -1, 29, 30, -1, -1, -1, 31, 32, -1, -1,
		};

		private static final int[] BOTTOM = new int[]{
				-1, -1, 25, -1, -1, -1, -1, -1, 28, -1, -1,
				-1, -1, 33, 40, -1, -1, -1, 41, 36, -1, -1,
				-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
		};

		protected int[] tiles() {
			return tiles( TOP, BOTTOM );
		}

		//길 양옆은 위쪽 배열의 마지막 두 줄이 아래쪽 배열까지 되풀이된다
		protected static int[] tiles( int[] top, int[] bottom ) {
			int[] data = Arrays.copyOf( top, EDGE_WIDTH * EDGE_HEIGHT );
			int end = data.length - bottom.length;
			for (int i = top.length; i < end; i++) data[i] = data[i - 2*EDGE_WIDTH];
			System.arraycopy( bottom, 0, data, end, bottom.length );
			return data;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			v.map( tiles(), tileW );
			return v;
		}

		//그림이 밑칸에서 뻗은 범위: 왼쪽, 위, 오른쪽, 아래
		private static final int[] BIG   = { -2, -3, 2, 0 };
		private static final int[] NORTH = { -1, -2, 1, 0 };
		private static final int[] SIDE  = { -1, -2, 1, 1 };

		protected int[] bigReach() {
			return BIG;
		}

		protected int[] northReach() {
			return NORTH;
		}

		protected int[] sideReach() {
			return SIDE;
		}

		private void showWhole( LastLevel level, boolean[] fieldOfView ) {
			//드러난 칸이 이웃한 것의 밑칸일 수 있어, 처음 시야로만 가린다
			boolean[] seen = fieldOfView.clone();
			show( level, seen, fieldOfView, MID, 8, bigReach() );
			for (int side = -1; side <= 1; side += 2) {
				show( level, seen, fieldOfView, MID + 3*side, 9, northReach() );
				for (int y = 11; y <= 51; y += 2) {
					int out = y < 15 ? 4 : y == 15 ? 3 : 2;
					show( level, seen, fieldOfView, MID + out*side, y, sideReach() );
				}
			}
		}

		private static void show( LastLevel level, boolean[] seen, boolean[] fieldOfView, int x, int y, int[] reach ) {
			if (!seen[level.storyCell( x, y )]) return;
			for (int dy = reach[1]; dy <= reach[3]; dy++) {
				for (int dx = reach[0]; dx <= reach[2]; dx++) {
					int cell = level.storyCell( x + dx, y + dy );
					if (chasm( level.map[cell] )) fieldOfView[cell] = true;
				}
			}
		}

		//덧그림이 어느 것의 그림인지. 길의 남쪽 단면뿐인 칸은 null
		protected String part( int tile ) {
			if (tile == 37) return null;
			boolean eye = tile <= 2 || tile >= 5 && tile <= 7 || tile >= 12 && tile <= 14;
			return eye ? "carved_eye" : "giant_rib";
		}

		protected String text( String key ) {
			return Messages.get( LastLevel.class, key );
		}

		private String partAt( int tileX, int tileY ) {
			int tile = tiles()[tileX + tileY * EDGE_WIDTH];
			return tile < 0 ? null : part( tile );
		}

		private String partText( int tileX, int tileY, String suffix ) {
			String part = partAt( tileX, tileY );
			return part == null ? null : text( part + suffix );
		}

		private void paint( LastLevel level ) {
			for (int y = 0; y < EDGE_HEIGHT; y++) {
				for (int x = 0; x < EDGE_WIDTH; x++) {
					if (partAt( x, y ) != null) Painter.set( level, this.tileX + x, this.tileY + y, Terrain.REGION_DECO_ALT );
				}
			}
		}

		@Override
		public boolean hidesObstacle( int tileX, int tileY ) {
			return tileX >= 0 && tileY >= 0 && tileX < tileW && tileY < tileH && partAt( tileX, tileY ) != null;
		}

		private static final int[] EYE       = { 0, 1, 2, 5, 6, 7, 12, 13, 14 };
		//줄지어 겹친 갈비뼈 하나를 다른 갈비뼈가 섞이지 않은 칸들로 잇는다
		private static final int[] LEFT_RIB  = { 21, 22, 25, -1, 33, 40 };
		private static final int[] RIGHT_RIB = { 23, 24, -1, 28, 41, 36 };

		protected Image whole( String part, boolean left ) {
			if (part.equals( "carved_eye" )) return join( EYE, 3 );
			return join( left ? LEFT_RIB : RIGHT_RIB, 2 );
		}

		@Override
		public Image whole( int tileX, int tileY ) {
			String part = partAt( tileX, tileY );
			return part == null ? null : whole( part, tileX < EDGE_WIDTH / 2 );
		}

		@Override
		public String name( int tileX, int tileY ) {
			return partText( tileX, tileY, "_name" );
		}

		@Override
		public String desc( int tileX, int tileY ) {
			return partText( tileX, tileY, "_desc" );
		}
	}

	//부적 자리 남쪽 귀퉁이에서 길에 선 영웅 앞으로 오는 윗부분
	public static class EdgeWalls extends CustomTilemap {

		{
			texture = Assets.Environment.HALLS_EDGE;
		}

		protected void fill( int[] data ) {
			set( data, 5, 13, 26 );
			set( data, 11, 13, 27 );
			set( data, 5, 14, 22 );
			set( data, 11, 14, 23 );
			set( data, 6, 15, 26 );
			set( data, 10, 15, 27 );
		}

		protected static void set( int[] data, int x, int y, int tile ) {
			data[x - EDGE_X + (y - EDGE_Y) * EDGE_WIDTH] = tile;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			int[] data = new int[tileW * tileH];
			Arrays.fill( data, -1 );
			fill( data );
			v.map( data, tileW );
			return v;
		}
	}

	public static class CenterPieceVisuals extends CustomTilemap {

		{
			texture = Assets.Environment.HALLS_SP;

			tileW = 16;
			tileH = 10;
		}

		//둘레는 검은 칸, 가운데에 25층 가운데 방 그림. 맨 윗줄은 길 끝
		private static final int VOID = 0;

		@Override
		protected int[] artTiles( Level level ) {
			int[] data = new int[tileW*tileH];
			Arrays.fill( data, VOID );
			Arrays.fill( data, 0, tileW, -1 );
			data[CENTER_X + HallsBossLevel.CENTER_W / 2] = HallsBossLevel.CENTER_OPEN;
			for (int y = 0; y < HallsBossLevel.CENTER_H; y++) {
				for (int x = 0; x < HallsBossLevel.CENTER_W; x++) {
					data[CENTER_X + x + (CENTER_Y + y) * tileW] = HallsBossLevel.CENTER_PIECE[x + y * HallsBossLevel.CENTER_W];
				}
			}
			data[CENTER_X + HallsBossLevel.CENTER_W / 2 + CENTER_Y * tileW] = HallsBossLevel.CENTER_OPEN;
			return data;
		}

		private static boolean inCenter( int tileX, int tileY ) {
			return tileX >= CENTER_X && tileY >= CENTER_Y && tileX < CENTER_X + HallsBossLevel.CENTER_W && tileY < CENTER_Y + HallsBossLevel.CENTER_H;
		}

		@Override
		protected boolean cutsForWater() {
			return true;
		}

		@Override
		public boolean coversGround( Level level, int tileX, int tileY ) {
			if (!inCenter( tileX, tileY )) return super.coversGround( level, tileX, tileY );
			return HallsBossLevel.centerCovers( tileX - CENTER_X, tileY - CENTER_Y );
		}

		//둘레 검은 칸은 바닥 그림이 아니라 어둠이다
		@Override
		public boolean allowWater( int tileX, int tileY ) {
			if (inCenter( tileX, tileY )) return !HallsBossLevel.centerStairs( tileX - CENTER_X, tileY - CENTER_Y );
			return tileY == 0;
		}

		@Override
		public String name( int tileX, int tileY ) {
			return HallsBossLevel.dirtOverWall( this, tileX, tileY ) ? HallsBossLevel.dirtWallText( "name" ) : super.name( tileX, tileY );
		}

		@Override
		public String desc( int tileX, int tileY ) {
			return HallsBossLevel.dirtOverWall( this, tileX, tileY ) ? HallsBossLevel.dirtWallText( "desc" ) : super.desc( tileX, tileY );
		}
	}

	public static class CenterPieceWalls extends CustomTilemap {

		{
			texture = Assets.Environment.HALLS_SP;

			tileW = 16;
			tileH = 9;
		}

		private static final int[] map = new int[]{
				 4,  4,  4,  4,  4,  4,  4,  5,  7,  3,  4,  4,  4,  4,  4,  4,
				 0,  0,  0,  0,  0,  0,  0,  1, 15,  2,  0,  0,  0,  0,  0,  0,
				-1, -1, -1, -1, -1, -1, -1, -1, 23, -1, -1, -1, -1, -1, -1, -1,
				-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
				-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
				-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
				-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,
				-1, -1, -1, -1, 32, 33, -1, -1, -1, -1, -1, 32, 33, -1, -1, -1,
				-1, -1, -1, -1, 40, 41, -1, -1, -1, -1, -1, 40, 41, -1, -1, -1,
		};

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			v.map(map, tileW);
			return v;
		}
	}
}
