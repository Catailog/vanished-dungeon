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
import dev.catailog.vanisheddungeon.actors.mobs.Aion;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.InterlevelScene;
import dev.catailog.vanisheddungeon.tiles.CustomTilemap;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.badlogic.gdx.graphics.Pixmap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Texture;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.Calendar;
import java.util.GregorianCalendar;

//아이온과 싸우는 26층의 갈래 층. 시계 아레나만 있고 들어갈 때마다 새로 짓는다
public class AionLevel extends Level {

	public static final int BRANCH = 6;

	private static final int RADIUS = 9;
	public static final int SIZE = 2*RADIUS + 5;
	private static final int MIDDLE = SIZE/2;

	public static final int CENTRE = MIDDLE*SIZE + MIDDLE;

	public static final int GEAR_COUNT = 12;
	private static final int GEAR_RADIUS = 8;

	public static final int HERO_START = (MIDDLE + GEAR_RADIUS - 2)*SIZE + MIDDLE;

	//옮겨 가는 동안만 들고 있다가 층을 지을 때 넘김
	private static int comingReturn = -1;
	private static int comingBranch = 0;
	private static boolean comingBelowKing = false;

	//싸움이 끝난 뒤에도 이 층에서는 그대로이고, 다른 층으로 가면 그 층의 시야가 된다
	public static final int VIEW_DISTANCE = 20;

	private int returnCell = -1;
	private int returnBranch = 0;
	//삼켜진 제왕 판의 26층에서 왔는지. 바닥과 벽은 떠나온 층의 것을 쓴다
	private boolean belowKing = false;

	{
		viewDistance = VIEW_DISTANCE;
	}

	public static int gearCell( int index ) {
		double angle = Math.toRadians( 360.0 * index / GEAR_COUNT );
		int dx = roundAway( GEAR_RADIUS * Math.sin( angle ) );
		int dy = -roundAway( GEAR_RADIUS * Math.cos( angle ) );
		return (MIDDLE + dy)*SIZE + MIDDLE + dx;
	}

	//작은 보정값은 부동소수점 때문에 0.5 바로 밑으로 나온 값(sin 30도가 0.49999999999999994)이
	//엉뚱한 쪽으로 반올림되는 걸 막음
	private static int roundAway( double value ) {
		return (int) (Math.signum( value ) * Math.floor( Math.abs( value ) + 0.5 + 1e-9 ));
	}

	public static boolean inArena( int cell ) {
		return inClock( cell % SIZE - MIDDLE, cell / SIZE - MIDDLE );
	}

	static boolean inClock( int dx, int dy ) {
		return dx*dx + dy*dy <= RADIUS*RADIUS + RADIUS;
	}

	public boolean[] arenaZone() {
		boolean[] zone = new boolean[length()];
		for (int i = 0; i < zone.length; i++) zone[i] = inArena( i );
		return zone;
	}

	public static void enter( int returnCell, int returnBranch, boolean belowKing ) {
		Dungeon.generatedLevels.remove( Integer.valueOf( Dungeon.depth + 1000 * BRANCH ) );
		comingReturn = returnCell;
		comingBranch = returnBranch;
		comingBelowKing = belowKing;
		travel( Dungeon.depth, BRANCH, HERO_START );
	}

	private static void travel( int depth, int branch, int pos ) {
		Level.beforeTransition();
		InterlevelScene.mode = InterlevelScene.Mode.RETURN;
		InterlevelScene.returnDepth = depth;
		InterlevelScene.returnBranch = branch;
		InterlevelScene.returnPos = pos;
		Game.switchScene( InterlevelScene.class );
	}

	public int returnCell() {
		return returnCell;
	}

	public int returnBranch() {
		return returnBranch;
	}

	//떠나온 26층과 같은 종류의 빈 층. 그림 파일과 지형 이름만 묻고, 칸을 보는 것은 이 층이 직접 답한다
	private Level look = null;

	private Level look() {
		if (look == null) look = belowKing ? new DevouredKingLastLevel() : new LastLevel();
		return look;
	}

	@Override
	protected Class<?> textClass() {
		return look().textClass();
	}

	@Override
	public String tilesTex() {
		return look().tilesTex();
	}

	@Override
	public int leafColor() {
		return look().leafColor();
	}

	@Override
	public String waterTex() {
		return look().waterTex();
	}

	@Override
	public boolean hasMoltenDross() {
		return look().hasMoltenDross();
	}

	//삼켜진 제왕 판의 물은 그 층처럼 증발하지 않은 진짜 물만 불을 끈다
	@Override
	public boolean quenchesFire( int cell ) {
		return belowKing ? Evaporation.isRealWater( cell ) : super.quenchesFire( cell );
	}

	@Override
	public String featuresTex() {
		return look().featuresTex();
	}

	@Override
	public String raisedTerrainTex() {
		return look().raisedTerrainTex();
	}

	@Override
	public String tileName( int tile ) {
		return look().tileName( tile );
	}

	@Override
	public String tileDesc( int tile ) {
		return look().tileDesc( tile );
	}

	@Override
	public void playLevelMusic() {
		if (Aion.fightActive()) {
			//싸움 도중 저장한 판을 불러올 때 싸움을 이어 가게 하는 것도 이것
			Aion.onFightEntered();
			Aion.playMusic();
		} else {
			look().playLevelMusic();
		}
	}

	@Override
	protected boolean build() {
		setSize( SIZE, SIZE );
		for (int cell = 0; cell < length(); cell++) {
			map[cell] = inArena( cell ) ? Terrain.EMPTY : Terrain.WALL;
		}
		returnCell = comingReturn;
		returnBranch = comingBranch;
		belowKing = comingBelowKing;
		comingReturn = -1;
		comingBranch = 0;
		comingBelowKing = false;

		transitions.add( new LevelTransition( this, HERO_START, LevelTransition.Type.BRANCH_ENTRANCE,
				Dungeon.depth, returnBranch, LevelTransition.Type.REGULAR_ENTRANCE ) );

		ArenaFloor floor = new ArenaFloor();
		floor.setRect( MIDDLE - ArenaFloor.MIDDLE, MIDDLE - ArenaFloor.MIDDLE, ArenaFloor.SIZE, ArenaFloor.SIZE );
		floor.stopClock();
		customTiles.add( floor );

		ArenaShade shade = new ArenaShade();
		shade.setRect( floor.tileX, floor.tileY, ArenaFloor.SIZE, ArenaFloor.SIZE );
		customTiles.add( shade );

		feeling = Feeling.NONE;
		return true;
	}

	@Override
	public void create() {
		super.create();
		applyFlags();
	}

	//시계 밖 벽은 벽돌 앞면이 보이는 칸(바로 밑이 시계 바닥)만 드러난다. 나머지는 아무것도 없는 검은 칸이다
	void applyFlags() {
		for (int cell = 0; cell < length(); cell++) {
			int below = cell + width();
			discoverable[cell] = inArena( cell ) || below < length() && inArena( below );
		}
	}

	@Override
	public boolean ignoresTap( int cell ) {
		return !discoverable[cell];
	}

	//검은 칸이 된 벽은 윗턱도 그리지 않아 시계 바닥이 그 끝에서 바로 끊긴다
	@Override
	public boolean drawsWallLip( int wall ) {
		return discoverable[wall];
	}

	@Override
	protected void createMobs() {
		Aion.place( this );
	}

	@Override
	public void occupyCell( Char ch ) {
		super.occupyCell( ch );
		Aion.onCellOccupied( ch );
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
	protected void createItems() {
	}

	@Override
	public int randomRespawnCell( Char ch ) {
		for (int tries = 0; tries < 200; tries++) {
			int cell = Random.Int( length() );
			if (inArena( cell ) && passable[cell] && Actor.findChar( cell ) == null) return cell;
		}
		return HERO_START;
	}

	public void openExit() {
		Level.set( CENTRE, Terrain.EXIT, this );
		GameScene.updateMap( CENTRE );
		transitions.clear();
		transitions.add( new LevelTransition( this, CENTRE, LevelTransition.Type.BRANCH_ENTRANCE,
				Dungeon.depth, returnBranch, LevelTransition.Type.REGULAR_ENTRANCE ) );
	}

	//26층부터는 올라가는 계단만 눌러서 타므로 가운데 계단을 더함
	@Override
	public boolean takenByTap( LevelTransition transition ) {
		return transition.cell() == CENTRE || super.takenByTap( transition );
	}

	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ) {
		if (locked || transition.cell() != CENTRE) return false;
		travel( Dungeon.depth, returnBranch, returnCell );
		return true;
	}

	private static final String RETURN_CELL = "return_cell";
	private static final String RETURN_BRANCH = "return_branch";
	private static final String BELOW_KING = "below_king";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( RETURN_CELL, returnCell );
		bundle.put( RETURN_BRANCH, returnBranch );
		bundle.put( BELOW_KING, belowKing );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		returnCell = bundle.getInt( RETURN_CELL );
		returnBranch = bundle.getInt( RETURN_BRANCH );
		belowKing = bundle.getBoolean( BELOW_KING );
		applyFlags();
	}

	//시계 바닥 덧그림(21x21칸, 그림 한 줄에 32칸). 바닥은 지형 층이 그 층의 타일로 그리고,
	//덧그림은 시계 무늬가 있는 칸과 바늘이 지나는 칸에만 있다. 가장자리 그늘은 ArenaShade가 따로 덮는다
	public static class ArenaFloor extends CustomTilemap {

		static final int SIZE = 21;
		static final int MIDDLE = SIZE/2;
		static final int PICTURE_COLUMNS = 32;

		//그림이 있는 칸. 바늘은 시각마다 달라 따로 셈
		private static final String[] DRAWN = {
				".....................",
				".....................",
				".......#######.......",
				".....###..#..###.....",
				"....##.#..#..#.##....",
				"...##..#######..##...",
				"...#..###...###..#...",
				"..#####.......#####..",
				"..#..##.......##..#..",
				"..#..#...###...#..#..",
				"..####...###...####..",
				"..#..#...###...#..#..",
				"..#..##.......##..#..",
				"..#####.......#####..",
				"...#..###...###..#...",
				"...##..#######..##...",
				"....##.#..#..#.##....",
				".....###..#..###.....",
				".......#######.......",
				".....................",
				"....................."
		};

		private static final int NOT_MET = -1;
		//만나기 전에는 보이지 않지만 그림은 있어야 해서 둔 시각
		private static final int BEFORE_MET = 10*60 + 10;

		//바늘이 멈춘 시각(12시부터 센 분). 아이온을 처음 만난 순간의 기기 시각에 멈춘다
		private int stoppedAt = NOT_MET;

		{
			texture = Assets.Environment.AION_ARENA;
		}

		@Override
		protected boolean cutsForWater() {
			return true;
		}

		//아이온이 쓰러진 뒤 가운데에 나오는 계단은 설치물 층이 그림. 그 칸의 시계 그림은 비워 조사 창도 계단을 보임
		@Override
		public boolean coversFixtures() {
			return false;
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
			texture = ClockFace.show( shownTime() );
			return super.create();
		}

		private boolean drawn( int x, int y, boolean[] hands ) {
			return x < SIZE && y < SIZE && (DRAWN[y].charAt( x ) == '#' || hands[x + y * SIZE]);
		}

		@Override
		protected int[] artTiles( Level level ) {
			boolean[] hands = ClockFace.handCells( shownTime() );
			int[] tiles = new int[tileW * tileH];
			for (int i = 0; i < tiles.length; i++) {
				int x = i % tileW, y = i / tileW;
				int cell = tileX + x + (tileY + y) * level.width();
				tiles[i] = drawn( x, y, hands ) && !Level.fixture( level.map[cell] ) ? x + y * PICTURE_COLUMNS : -1;
			}
			return tiles;
		}

		@Override
		protected boolean updateCell( int cell, int[] data ) {
			int w = Dungeon.level.width();
			int i = cell % w - tileX + (cell / w - tileY) * tileW;
			int tile = artTiles( Dungeon.level )[i];
			if (data[i] == tile) return false;
			data[i] = tile;
			return true;
		}

		//바늘은 액터 스레드에서 멈추므로 텍스처는 화면 스레드에서 다시 찍는다
		@Override
		protected void updateVisual() {
			ClockFace.show( shownTime() );
		}

		//바늘을 찍은 텍스처는 파일이 아니라 칸 번호 키를 쓸 수 없어 칸 자리로 고른다. 무늬 없는 칸은 그 층 바닥 이름
		private String arenaText( int x, int y, String suffix ) {
			int dx = x - MIDDLE, dy = y - MIDDLE;
			if (!inClock( dx, dy ) || !drawn( x, y, ClockFace.handCells( shownTime() ) )) return null;
			String part = "clock_face";
			if (dx == 0 && dy == 0) {
				part = "clock_axle";
			} else {
				for (int i = 0; i < GEAR_COUNT; i++) {
					int gear = gearCell( i );
					if (gear % AionLevel.SIZE - AionLevel.MIDDLE == dx && gear / AionLevel.SIZE - AionLevel.MIDDLE == dy) part = "gear_mount";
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

	//시계 원 가장자리로 갈수록 어두워지는 검정 반투명 그늘. 바닥 층에 따로 덮는 것이라
	//그 칸은 바닥 그대로다: 풀과 물이 생기고, 조사하면 그 층의 바닥이 나온다
	public static class ArenaShade extends CustomTilemap {

		{
			texture = Assets.Environment.AION_ARENA_SHADE;
		}

		@Override
		protected int[] artTiles( Level level ) {
			int[] tiles = new int[tileW * tileH];
			for (int i = 0; i < tiles.length; i++) {
				int x = i % tileW, y = i / tileW;
				tiles[i] = inClock( x - ArenaFloor.MIDDLE, y - ArenaFloor.MIDDLE ) ? x + y * ArenaFloor.PICTURE_COLUMNS : -1;
			}
			return tiles;
		}

		@Override
		public boolean allowWater( int tileX, int tileY ) {
			return true;
		}

		@Override
		public boolean coversFixtures() {
			return false;
		}

		@Override
		public Image image( int tileX, int tileY ) {
			return null;
		}
	}

	//아레나 바닥 그림에 시침과 분침을 찍은 텍스처. 바닥 그림에는 바늘이 없다.
	//바늘 방향으로 나간 거리와 옆으로 떨어진 거리로 픽셀을 칠하고, 바늘 뿌리는 가운데 축(반지름 20) 그림이 덮는다.
	//텍스처 하나를 계속 다시 찍어서, 바늘이 멈추면 이미 깔린 바닥이 그대로 바뀐다
	private static final class ClockFace {

		private static final Object KEY = new Object();
		private static final int LIGHT = 0xEDD680FF, MID = 0xC99F16FF;
		private static final float CENTER_X = ArenaFloor.MIDDLE * DungeonTilemap.SIZE + DungeonTilemap.SIZE / 2f;
		private static final float CENTER_Y = ArenaFloor.MIDDLE * DungeonTilemap.SIZE + DungeonTilemap.SIZE / 2f;
		private static final float HUB = 20, TAIL = 7, EDGE = 0.8f;
		private static final float HOUR_LENGTH = 64, HOUR_HALF_WIDTH = 1.9f;
		//큰 눈금(중심에서 90부터)에 닿으면 바늘과 눈금이 한 줄로 이어져 보인다
		private static final float MINUTE_LENGTH = 88, MINUTE_HALF_WIDTH = 1.3f;

		private static SmartTexture shown;
		private static int shownAt = -1;

		private interface Paint {
			void pixel( int x, int y, boolean light );
		}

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
			hands( minutes, ( x, y, light ) -> face.drawPixel( x, y, light ? LIGHT : MID ) );
			return face;
		}

		//바늘이 지나는 칸(21x21). 그 칸은 무늬가 없어도 덧그림 칸이라야 바늘이 그려짐
		static boolean[] handCells( int minutes ) {
			boolean[] cells = new boolean[ArenaFloor.SIZE * ArenaFloor.SIZE];
			hands( minutes, ( x, y, light ) -> cells[x / DungeonTilemap.SIZE + y / DungeonTilemap.SIZE * ArenaFloor.SIZE] = true );
			return cells;
		}

		private static void hands( int minutes, Paint paint ) {
			hand( paint, 30f * (minutes / 60) + 0.5f * (minutes % 60), HOUR_LENGTH, HOUR_HALF_WIDTH );
			hand( paint, 6f * (minutes % 60), MINUTE_LENGTH, MINUTE_HALF_WIDTH );
		}

		//degrees는 12시에서 시계 방향으로 잰 각도
		private static void hand( Paint paint, float degrees, float length, float halfWidth ) {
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
						paint.pixel( x, y, side <= halfWidth - EDGE );
					}
				}
			}
		}
	}
}
