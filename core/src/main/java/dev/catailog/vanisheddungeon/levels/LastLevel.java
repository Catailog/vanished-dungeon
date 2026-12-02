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
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.items.Amulet;
import dev.catailog.vanisheddungeon.items.journal.VanishedPage;
import dev.catailog.vanisheddungeon.journal.Document;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.tiles.CustomTilemap;
import dev.catailog.vanisheddungeon.tiles.DungeonTileSheet;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.badlogic.gdx.graphics.Pixmap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Texture;
import com.watabou.noosa.Group;
import com.watabou.noosa.NoosaScript;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.Tilemap;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.GregorianCalendar;

public class LastLevel extends Level {

	{
		color1 = 0x801500;
		color2 = 0xa68521;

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

	//전투가 아레나를 드러냈는지 여부. 그전엔 아레나 칸이 발견 불가라서 마법 지도로도 드러나지 않음
	//열린 뒤에는 발견 가능해야 함. 안 그러면 시야 가림이 발견 불가 영역의 모든 칸을 검게 칠함
	//영웅이 얼마나 잘 보든 상관없음. 저장 안 함. 로드 후에는 아이온이 살아 있는 동안만 열려 있음
	private boolean arenaOpen = false;

	//이 플래그들은 저장하지 않고 다시 만들어서 로드할 때마다 다시 적용해야 함
	void applyFlags() {
		for (int i=0; i < length(); i++) {
			int flags = Terrain.flags[map[i]];
			if ((flags & Terrain.PIT) != 0){
				passable[i] = avoid[i] = false;
				solid[i] = true;
			}
		}
		for (int i = (STORY_TOP + STORY_HEIGHT-ROOM_TOP+2)*width; i < length(); i++){
			passable[i] = avoid[i] = false;
			solid[i] = true;
		}
		for (int i = (STORY_TOP + STORY_HEIGHT-ROOM_TOP+1)*width; i < length(); i++){
			int x = i % width - STORY_X;
			int y = i / width - STORY_TOP;
			if (x < 4 || x > 12 || y >= STORY_HEIGHT-1){
				discoverable[i] = false;
			} else {
				visited[i] = true;
			}
		}
		if (!arenaOpen) {
			for (int i = 0; i < ARENA_SIZE*width; i++){
				discoverable[i] = false;
			}
		}
	}

	private static final int ROOM_TOP = 10;

	private static final int STORY_WIDTH = 16;
	private static final int STORY_HEIGHT = 64;
	private static final int MID = STORY_WIDTH/2;

	private static final int ARENA_RADIUS = 9;
	private static final int ARENA_SIZE = 2*ARENA_RADIUS + 3;
	private static final int ARENA_CX = ARENA_SIZE/2;
	private static final int ARENA_CY = ARENA_SIZE/2;

	private static final int WIDTH = Math.max( STORY_WIDTH, ARENA_SIZE );
	private static final int HEIGHT = ARENA_SIZE + STORY_HEIGHT;
	private static final int STORY_X = (WIDTH - STORY_WIDTH)/2;
	private static final int STORY_TOP = ARENA_SIZE;

	private static int storyCell( int x, int y ) {
		return (STORY_TOP + y)*WIDTH + STORY_X + x;
	}

	public static final int AMULET_POS = storyCell( MID, 12 );

	public static final int ARENA_CENTER = ARENA_CY*WIDTH + ARENA_CX;

	public static final int GEAR_COUNT = 12;
	private static final int GEAR_RADIUS = 8;

	public static final int ARENA_HERO_START = (ARENA_CY + GEAR_RADIUS - 2)*WIDTH + ARENA_CX;

	public static int gearCell( int index ) {
		double angle = Math.toRadians( 360.0 * index / GEAR_COUNT );
		int dx = roundAway( GEAR_RADIUS * Math.sin( angle ) );
		int dy = -roundAway( GEAR_RADIUS * Math.cos( angle ) );
		return (ARENA_CY + dy)*WIDTH + ARENA_CX + dx;
	}

	//작은 보정값은 부동소수점 때문에 0.5 바로 밑으로 나온 값(sin 30도가 0.49999999999999994)이
	//엉뚱한 쪽으로 반올림되는 걸 막음
	private static int roundAway( double value ) {
		return (int) (Math.signum( value ) * Math.floor( Math.abs( value ) + 0.5 + 1e-9 ));
	}

	public static boolean inArena( int cell ) {
		int dx = cell % WIDTH - ARENA_CX;
		int dy = cell / WIDTH - ARENA_CY;
		return dx*dx + dy*dy <= ARENA_RADIUS*ARENA_RADIUS + ARENA_RADIUS;
	}

	//투기장이 없던 때 저장했거나 투기장 위치가 다른 저장은 레벨 모양이 다름
	public boolean hasArena() {
		return width == WIDTH && height == HEIGHT;
	}

	public boolean[] arenaZone() {
		boolean[] zone = new boolean[length()];
		for (int i = 0; i < ARENA_SIZE*WIDTH; i++) {
			zone[i] = inArena( i );
		}
		return zone;
	}

	public void revealArena() {
		arenaOpen = true;
		for (CustomTilemap tiles : customTiles) {
			if (tiles instanceof ArenaFloor) ((ArenaFloor) tiles).stopClock();
		}
		//discoverable은 맵에서 계산되므로 투기장 칸은 다시 계산해야 함
		cleanWalls();
		applyFlags();
		for (int i = 0; i < ARENA_SIZE*WIDTH; i++) {
			if (inArena( i )) visited[i] = true;
		}
		GameScene.updateFog( 0, 0, WIDTH, ARENA_SIZE );
	}

	@Override
	public void occupyCell( Char ch ) {
		super.occupyCell( ch );
		Aion.onCellOccupied( ch );
	}

	private void paintArena() {
		Painter.fill( this, 0, 0, WIDTH, ARENA_SIZE, Terrain.WALL );
		for (int i = 0; i < ARENA_SIZE*WIDTH; i++) {
			if (inArena( i )) map[i] = Terrain.EMPTY;
		}
		map[ARENA_CENTER] = Terrain.EMPTY_SP;
		for (int i = 0; i < GEAR_COUNT; i++) {
			map[gearCell( i )] = Terrain.EMPTY_SP;
		}
	}

	private void fillStory( int x, int y, int w, int h, int terrain ) {
		Painter.fill( this, STORY_X + x, STORY_TOP + y, w, h, terrain );
	}

	@Override
	protected boolean build() {
		
		setSize(WIDTH, HEIGHT);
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

		paintArena();

		feeling = Feeling.NONE;
		viewDistance = 4;

		CustomTilemap vis = new CustomFloor();
		vis.setRect( STORY_X + 5, STORY_TOP, 7, STORY_HEIGHT - ROOM_TOP);
		customTiles.add(vis);

		vis = new CenterPieceVisuals();
		vis.pos(STORY_X, STORY_TOP + STORY_HEIGHT - ROOM_TOP);
		customTiles.add(vis);

		vis = new CenterPieceWalls();
		vis.pos(STORY_X, STORY_TOP + STORY_HEIGHT - ROOM_TOP-1);
		customWalls.add(vis);

		vis = new ArenaFloor();
		vis.setRect( 0, 0, WIDTH, ARENA_SIZE );
		customTiles.add(vis);

		return true;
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
		drop( new Amulet(), AMULET_POS );
		if (!Document.VANISHED_RECORD.isPageFound(Document.VANISHED_INTRO)){
			VanishedPage page = new VanishedPage();
			page.page(Document.VANISHED_INTRO);
			drop( page, AMULET_POS );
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
		return visuals;
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		arenaOpen = false;
		for (Mob mob : mobs) {
			if (mob instanceof Aion && mob.isAlive()) arenaOpen = true;
		}
		applyFlags();
	}

	static final int ARENA_PICTURE_COLUMNS = 32;

	static int[] arenaFloorTiles( int width, int firstCell, int cells ) {
		int[] tiles = new int[cells];
		for (int i = 0; i < cells; i++) {
			int column = i % width;
			int row = i / width;
			tiles[i] = inArena( firstCell + row*WIDTH + column ) ? column + row*ARENA_PICTURE_COLUMNS : -1;
		}
		return tiles;
	}

	public static class ArenaFloor extends CustomTilemap {

		private static final int NOT_MET = -1;
		//만나기 전에는 보이지 않지만 그림은 있어야 해서 둔 시각
		private static final int BEFORE_MET = 10*60 + 10;

		//바늘이 멈춘 시각(12시부터 센 분). 아이온을 처음 만난 순간의 기기 시각에 멈춘다
		private int stoppedAt = NOT_MET;

		{
			texture = Assets.Environment.AION_ARENA;
		}

		void stopClock() {
			if (stoppedAt != NOT_MET) return;
			Calendar now = GregorianCalendar.getInstance();
			stoppedAt = now.get( Calendar.HOUR ) * 60 + now.get( Calendar.MINUTE );
		}

		private int shownTime() {
			return stoppedAt == NOT_MET ? BEFORE_MET : stoppedAt;
		}

		@Override
		public Tilemap create() {
			if (vis != null && vis.alive) vis.killAndErase();
			SmartTexture face = ClockFace.show( shownTime() );
			texture = face;
			vis = new Tilemap( face, new TextureFilm( face, SIZE, SIZE ) ) {
				@Override
				protected NoosaScript script() {
					return NoosaScript.get();
				}

				//바늘은 액터 스레드에서 멈추므로 텍스처는 화면 스레드에서 다시 찍는다
				@Override
				public void update() {
					ClockFace.show( shownTime() );
					super.update();
				}
			};
			vis.x = tileX * SIZE;
			vis.y = tileY * SIZE;
			vis.map( arenaFloorTiles( tileW, tileX + tileY * Dungeon.level.width(), tileW * tileH ), tileW );
			return vis;
		}

		//바늘을 찍은 텍스처는 파일이 아니라 칸 번호 키를 쓸 수 없어 칸 자리로 고른다
		private String arenaText( int tileX, int tileY, String suffix ) {
			int cell = this.tileX + tileX + (this.tileY + tileY) * WIDTH;
			if (!inArena( cell )) return null;
			String part = "clock_face";
			if (cell == ARENA_CENTER) {
				part = "clock_axle";
			} else {
				for (int i = 0; i < GEAR_COUNT; i++) {
					if (gearCell( i ) == cell) part = "gear_mount";
				}
			}
			return Messages.get( LastLevel.class, part + "_" + suffix );
		}

		@Override
		public String name( int tileX, int tileY ) {
			return arenaText( tileX, tileY, "name" );
		}

		@Override
		public String desc( int tileX, int tileY ) {
			return arenaText( tileX, tileY, "desc" );
		}

		private static final String STOPPED_AT = "stopped_at";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( STOPPED_AT, stoppedAt );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			stoppedAt = bundle.contains( STOPPED_AT ) ? bundle.getInt( STOPPED_AT ) : NOT_MET;
		}
	}

	//아레나 바닥 그림에 시침과 분침을 찍은 텍스처. 바닥 그림에는 바늘이 없다.
	//바늘 방향으로 나간 거리와 옆으로 떨어진 거리로 픽셀을 칠하고, 바늘 뿌리는 가운데 축(반지름 20) 그림이 덮는다.
	//텍스처 하나를 계속 다시 찍어서, 바늘이 멈추면 이미 깔린 바닥이 그대로 바뀐다
	private static final class ClockFace {

		private static final Object KEY = new Object();
		private static final int LIGHT = 0xEDD680FF, MID = 0xC99F16FF;
		private static final float CENTER_X = ARENA_CX * DungeonTilemap.SIZE + DungeonTilemap.SIZE / 2f;
		private static final float CENTER_Y = ARENA_CY * DungeonTilemap.SIZE + DungeonTilemap.SIZE / 2f;
		private static final float HUB = 20, TAIL = 7, EDGE = 0.8f;
		private static final float HOUR_LENGTH = 64, HOUR_HALF_WIDTH = 1.9f;
		//큰 눈금(중심에서 90부터)에 닿으면 바늘과 눈금이 한 줄로 이어져 보인다
		private static final float MINUTE_LENGTH = 88, MINUTE_HALF_WIDTH = 1.3f;

		private static SmartTexture shown;
		private static int shownAt = -1;

		static SmartTexture show( int minutes ) {
			SmartTexture face = TextureCache.create( KEY, 1, 1 );
			if (face != shown || minutes != shownAt) {
				face.filter( Texture.NEAREST, Texture.NEAREST );
				Pixmap old = face.bitmap;
				face.bitmap( draw( minutes ) );
				if (old != null) old.dispose();
				shown = face;
				shownAt = minutes;
			}
			return face;
		}

		private static Pixmap draw( int minutes ) {
			Pixmap floor = TextureCache.get( Assets.Environment.AION_ARENA ).bitmap;
			Pixmap face = new Pixmap( floor.getWidth(), floor.getHeight(), Pixmap.Format.RGBA8888 );
			face.setBlending( Pixmap.Blending.None );
			face.drawPixmap( floor, 0, 0 );
			hand( face, 30f * (minutes / 60) + 0.5f * (minutes % 60), HOUR_LENGTH, HOUR_HALF_WIDTH );
			hand( face, 6f * (minutes % 60), MINUTE_LENGTH, MINUTE_HALF_WIDTH );
			return face;
		}

		//degrees는 12시에서 시계 방향으로 잰 각도
		private static void hand( Pixmap face, float degrees, float length, float halfWidth ) {
			double angle = Math.toRadians( degrees );
			float ux = (float) Math.sin( angle ), uy = (float) -Math.cos( angle );
			int reach = (int) Math.ceil( length ) + 2;
			for (int y = (int) CENTER_Y - reach; y <= (int) CENTER_Y + reach; y++) {
				for (int x = (int) CENTER_X - reach; x <= (int) CENTER_X + reach; x++) {
					float dx = x + 0.5f - CENTER_X, dy = y + 0.5f - CENTER_Y;
					if (dx * dx + dy * dy <= HUB * HUB) continue;
					float along = dx * ux + dy * uy;
					float side = Math.abs( dx * uy - dy * ux );
					if (along >= -TAIL && along <= length && side <= halfWidth) {
						face.drawPixel( x, y, side <= halfWidth - EDGE ? LIGHT : MID );
					}
				}
			}
		}
	}

	public static class CustomFloor extends CustomTilemap {

		{
			texture = Assets.Environment.HALLS_SP;
		}

		private static final int[] CANDLES = new int[]{
				-1, 42, 46, 46, 46, 43, -1,
				42, 46, 46, 46, 46, 46, 43,
				46, 46, 45, 19, 44, 46, 46,
				46, 46, 19, 19, 19, 46, 46,
				46, 46, 43, 19, 42, 46, 46,
				44, 46, 46, 19, 46, 46, 45,
				-1, 44, 45, 19, 44, 45, -1
		};

		@Override
		public Tilemap create() {
			Tilemap v = super.create();

			int candlesStart = AMULET_POS - 3 - 3*Dungeon.level.width();

			int cell = tileX + tileY * Dungeon.level.width();
			int[] map = Dungeon.level.map;
			int[] data = new int[tileW*tileH];
			for (int i = 0; i < data.length; i++){
				if (i % tileW == 0){
					cell = tileX + (tileY + i / tileW) * Dungeon.level.width();
				}
				if (cell == candlesStart){
					for (int candle : CANDLES) {
						if (data[i] == 0) data[i] = candle;

						if (data[i] == 46 && DungeonTileSheet.tileVariance[cell] >= 50){
							data[i] ++;
						}

						if (Statistics.amuletObtained && data[i] > 40){
							data[i] += 8;
						}

						if (map[cell] != Terrain.CHASM && map[cell+Dungeon.level.width] == Terrain.CHASM) {
							data[i+tileW] = 6;
						}

						i++;
						cell++;
						if (i % tileW == 0){
							cell = tileX + (tileY + i / tileW) * Dungeon.level.width();
						}
					}
				}
				if (map[cell] == Terrain.EMPTY_DECO) {
					if (Statistics.amuletObtained){
						data[i] = 31;
					} else {
						data[i] = 27;
					}
				} else if (map[cell] == Terrain.EMPTY) {
					data[i] = 19;
				} else if (data[i] == 0) {
					data[i] = -1;
				}
				cell++;
			}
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

		private static final int[] map = new int[]{
				-1, -1, -1, -1, -1, -1, -1, -1, 19, -1, -1, -1, -1, -1, -1, -1,
				 0,  0,  0,  0,  8,  9, 10, 11, 19, 11, 12, 13, 14,  0,  0,  0,
				 0,  0,  0,  0, 16, 17, 18, 31, 19, 31, 20, 21, 22,  0,  0,  0,
				 0,  0,  0,  0, 24, 25, 26, 19, 19, 19, 28, 29, 30,  0,  0,  0,
				 0,  0,  0,  0, 24, 25, 26, 19, 19, 19, 28, 29, 30,  0,  0,  0,
				 0,  0,  0,  0, 24, 25, 26, 19, 19, 19, 28, 29, 30,  0,  0,  0,
				 0,  0,  0,  0, 24, 25, 34, 35, 35, 35, 34, 29, 30,  0,  0,  0,
				 0,  0,  0,  0, 40, 41, 36, 36, 36, 36, 36, 40, 41,  0,  0,  0,
				 0,  0,  0,  0, 48, 49, 36, 36, 36, 36, 36, 48, 49,  0,  0,  0,
				 0,  0,  0,  0,  0,  0,  0,  0,  0,  0,  0,  0,  0,  0,  0,  0,
		};

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			v.map(map, tileW);
			return v;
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
