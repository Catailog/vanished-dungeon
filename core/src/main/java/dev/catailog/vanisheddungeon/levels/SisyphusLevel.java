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
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.actors.blobs.DecoyMist;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.Sisyphus;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.levels.traps.LethePuddle;
import dev.catailog.vanisheddungeon.levels.traps.ScatteredTrap;
import dev.catailog.vanisheddungeon.levels.traps.Trap;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.plants.Plant;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.tiles.CustomTilemap;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.badlogic.gdx.graphics.Pixmap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Texture;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;
import com.watabou.noosa.NoosaScriptNoLighting;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.Tilemap;
import com.watabou.noosa.tweeners.Tweener;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;

//시시포스와 바위는 제자리에 있고, 밀 때마다 비탈이 한 줄씩 흘러내려 맨 위에 새 줄이 나옴
public class SisyphusLevel extends Level {

	public static final int BRANCH = 4;

	public static final int WIDTH = 13;
	public static final int HEIGHT = 16;

	public static final float SLIDE_TIME = 0.5f;

	public static final int TOP_ROW = 1;
	public static final int BOTTOM_ROW = HEIGHT - 2;

	public static final int CENTRE_COL = 6;
	public static final int STONE_REACH = 1;
	public static final int STONE_ROW = 3;
	public static final int SISYPHUS_ROW = STONE_ROW + STONE_REACH + 1;

	public static final int LETHE_MAX = 2;

	public static void forgetOldHill() {
		Dungeon.generatedLevels.remove( Integer.valueOf( Sisyphus.TOP_DEPTH + 1000 * BRANCH ) );
	}

	{
		color1 = 0x465240;
		color2 = 0x647056;
	}

	//지금까지 흘러내린 줄 수. 바닥 무늬와 물 무늬가 이만큼 내려가 보임
	private int flows = 0;

	public int flows() {
		return flows;
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_SISYPHUS;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_SISYPHUS;
	}

	@Override
	public String featuresTex() {
		return Assets.Environment.TERRAIN_FEATURES_SISYPHUS;
	}

	@Override
	public String raisedTerrainTex() {
		return Assets.Environment.RAISED_TERRAIN_SISYPHUS;
	}

	@Override
	public void playLevelMusic() {
		Music.INSTANCE.play( Assets.Music.CAVES_TENSE, true );
	}

	public int cell( int col, int row ) {
		return col + row * width();
	}

	public int col( int cell ) {
		return cell % width();
	}

	public int row( int cell ) {
		return cell / width();
	}

	public int arrival() {
		return cell( CENTRE_COL, SISYPHUS_ROW + 3 );
	}

	@Override
	protected boolean build() {
		setSize( WIDTH, HEIGHT );

		for (int c = 0; c < length(); c++) {
			map[c] = insideMap( c ) ? Terrain.EMPTY : Terrain.WALL;
		}

		Shade shade = new Shade();
		shade.setRect( 1, TOP_ROW, WIDTH - 2, SLOPE_ROWS );
		customTiles.add( shade );

		//올라온 칸. 영웅을 놓는 데만 쓰고 싸움이 시작되면 지움. 올라가는 계단은 시시포스가 쓰러진 칸에 생김
		transitions.add( new LevelTransition( this, arrival(),
				LevelTransition.Type.BRANCH_ENTRANCE, Dungeon.depth, 0,
				LevelTransition.Type.REGULAR_ENTRANCE ) );
		return true;
	}

	//비탈을 한 줄 흘러내림. 맨 아랫줄은 더 내려가지 않아 바로 윗줄과 겹치고, 맨 위에는 새 줄이 나옴.
	//캐릭터는 시시포스가 따로 옮김
	public void flowDown() {
		int w = width();
		for (int row = BOTTOM_ROW; row > TOP_ROW; row--) {
			for (int col = 1; col < w - 1; col++) {
				int c = cell( col, row );
				map[c] = map[c - w];
				visited[c] = visited[c - w];
				mapped[c] = mapped[c - w];
			}
		}
		flows++;
		for (int col = 1; col < w - 1; col++) map[cell( col, TOP_ROW )] = Terrain.EMPTY;
		flowTraps();
		buildFlagMaps();

		flowPlants();
		flowHeaps();
		flowBlobs();
		GameScene.updateMap();
		Slide.start();
	}

	//타일 시트 16번 줄부터 붙인 비탈 칸. 0-10열은 바위 자국이 있는 비탈, 11-13열은 자국이 없는 가운데 세 열이다.
	//24줄이 한 주기라 흘러내린 줄 수만큼 다음 줄 칸을 쓰면 땅에 붙어 함께 내려가고, 위에서 새로 나오는 줄도 이어진다
	static final int SHEET_COLS = 16, SLOPE_CELLS = 16 * SHEET_COLS, SLOPE_CELL_ROWS = 24;
	private static final int TRACK_COL = CENTRE_COL - STONE_REACH;

	@Override
	public int floorVisual( int pos, int visual ) {
		int col = pos % width(), row = pos / width();
		if (col < 1 || col >= width() - 1 || row < TOP_ROW || row > BOTTOM_ROW) return visual;
		int c = col - 1;
		//바위가 아직 지나지 않은 위쪽 줄. 바뀌는 줄은 바위에 가려 보이지 않음
		if (row <= STONE_ROW - STONE_REACH && Math.abs( col - CENTRE_COL ) <= STONE_REACH) c = WIDTH - 2 + col - TRACK_COL;
		return SLOPE_CELLS + c + Math.floorMod( row - TOP_ROW - flows, SLOPE_CELL_ROWS ) * SHEET_COLS;
	}

	@Override
	public float waterDrift() {
		return -flows * DungeonTilemap.SIZE;
	}

	//장면이 바닥 레이어를 다 만든 뒤에 불리므로 여기서 흘러내리는 레이어를 감쌈
	@Override
	public Group addWallVisuals() {
		Group visuals = super.addWallVisuals();
		if (GameScene.terrain() != null) {
			Slide.wrap( GameScene.terrain(), BOTTOM_ROW );
			Slide.wrap( GameScene.raisedTerrain(), BOTTOM_ROW );
			//맨 아랫줄에는 밑의 벽 윗부분이 올라와 그려지므로 흘리지 않음
			Slide.wrap( GameScene.walls(), BOTTOM_ROW - 1 );
			if (GameScene.obstacleTops() != null) Slide.wrap( GameScene.obstacleTops(), BOTTOM_ROW - 1 );
		}
		return visuals;
	}

	//맨 아랫줄의 함정은 비탈 밖으로 떠내려감. 레테의 물웅덩이는 바위 밑으로 함께 흘러내려 바위 아래로 나오고, 다른 함정은 바위 밑으로 들어가면 깔려 없어짐.
	//새 맨 윗줄에는 레테의 물웅덩이가 생김
	private void flowTraps() {
		int w = width();
		HashSet<Integer> stones = stoneCells();
		for (int row = BOTTOM_ROW; row >= TOP_ROW; row--) {
			for (int col = 1; col < w - 1; col++) {
				int c = cell( col, row );
				Trap trap = traps.get( c );
				if (trap == null) continue;
				if (row == BOTTOM_ROW || (stones.contains( c + w ) && !(trap instanceof LethePuddle))) {
					if (trap instanceof ScatteredTrap) ((ScatteredTrap) trap).lift( this );
					else traps.remove( c );
					continue;
				}
				traps.remove( c );
				trap.pos = c + w;
				traps.put( c + w, trap );
			}
		}
		ArrayList<Integer> open = new ArrayList<>();
		for (int col = 1; col < w - 1; col++) {
			int c = cell( col, TOP_ROW );
			if (!stones.contains( c )) open.add( c );
		}
		Random.shuffle( open );
		int puddles = Random.Int( LETHE_MAX + 1 );
		for (int i = 0; i < puddles && i < open.size(); i++) {
			ScatteredTrap.scatter( new LethePuddle(), open.get( i ) );
		}
	}

	private void flowPlants() {
		int w = width();
		for (int row = BOTTOM_ROW; row >= TOP_ROW; row--) {
			for (int col = 1; col < w - 1; col++) {
				int c = cell( col, row );
				Plant plant = plants.get( c );
				if (plant == null) continue;
				plants.remove( c );
				if (row < BOTTOM_ROW && free( c + w )) {
					plant.pos = c + w;
					plants.put( c + w, plant );
				}
			}
		}
	}

	private void flowHeaps() {
		int w = width();
		for (int row = BOTTOM_ROW; row >= TOP_ROW; row--) {
			for (int col = 1; col < w - 1; col++) {
				int c = cell( col, row );
				Heap heap = heaps.get( c );
				if (heap == null || heap.type != Heap.Type.HEAP) continue;
				int dest = row < BOTTOM_ROW ? c + w : c;
				if (!free( dest )) dest = nearestFree( dest );
				if (dest == c || dest < 0) continue;
				while (heap.size() > 0) {
					Heap moved = drop( heap.pickUp(), dest );
					if (moved.sprite != null) moved.sprite.drop( c );
				}
			}
		}
	}

	private void flowBlobs() {
		for (Blob blob : blobs.values()) {
			flow( blob );
			if (blob instanceof DecoyMist) {
				for (Blob cloud : ((DecoyMist) blob).clouds()) flow( cloud );
			}
		}
	}

	private void flow( Blob blob ) {
		if (blob.volume <= 0 || blob.cur == null) return;
		int w = width();
		int[] cur = blob.cur;
		for (int row = BOTTOM_ROW; row >= TOP_ROW; row--) {
			for (int col = 1; col < w - 1; col++) {
				int c = cell( col, row );
				cur[c] = row > TOP_ROW ? cur[c - w] : 0;
				if (row > TOP_ROW) blob.moved( c - w, c );
			}
		}
		blob.volume = 0;
		for (int v : cur) blob.volume += v;
		blob.area.setEmpty();
		blob.setupArea();
	}

	public ArrayList<Integer> footprint( int centre ) {
		ArrayList<Integer> cells = new ArrayList<>();
		int x = col( centre ), y = row( centre );
		for (int dy = -STONE_REACH; dy <= STONE_REACH; dy++) {
			for (int dx = -STONE_REACH; dx <= STONE_REACH; dx++) {
				int cx = x + dx, cy = y + dy;
				if (cx >= 0 && cy >= 0 && cx < width() && cy < height()) cells.add( cell( cx, cy ) );
			}
		}
		return cells;
	}

	public HashSet<Integer> stoneCells() {
		HashSet<Integer> cells = new HashSet<>();
		for (Mob m : mobs) {
			if (m instanceof Sisyphus.Stone) cells.addAll( footprint( m.pos ) );
		}
		return cells;
	}

	//바위가 centre에 놓일 수 있는지. 벽, 계단, 다른 바위, 누군가 서 있는 칸이 있으면 안 됨.
	//movingStone(움직이려는 그 바위)이 차지한 칸과 ignore 캐릭터는 비어 있는 것으로 봄
	public boolean footprintClear( int centre, Sisyphus.Stone movingStone, Char... ignore ) {
		if (!insideMap( centre )) return false;
		HashSet<Integer> taken = new HashSet<>();
		for (Mob m : mobs) {
			if (m instanceof Sisyphus.Stone && m != movingStone) taken.addAll( footprint( m.pos ) );
		}
		for (int c : footprint( centre )) {
			if (!groundAt( c ) || taken.contains( c )) return false;
			Char ch = Actor.findChar( c );
			if (ch != null && ch != movingStone && !Arrays.asList( ignore ).contains( ch )) return false;
		}
		return true;
	}

	public boolean groundAt( int c ) {
		return insideMap( c ) && (Terrain.flags[map[c]] & Terrain.PASSABLE) != 0 && map[c] != Terrain.ENTRANCE;
	}

	//from에서 가까운 순으로 바위가 들어갈 수 있는 가운데 칸. 밑에 시시포스가 밀 자리가 남아야 함
	public int clearCentreNear( int from, Sisyphus.Stone stone ) {
		int best = -1;
		for (int c = 0; c < length(); c++) {
			if (row( c ) + STONE_REACH + 1 > BOTTOM_ROW || !footprintClear( c, stone )) continue;
			if (best < 0 || trueDistance( from, c ) < trueDistance( from, best )) best = c;
		}
		return best;
	}

	public boolean free( int cell ) {
		return passable[cell];
	}

	public int nearestFree( int from ) {
		int best = -1;
		for (int c = 0; c < length(); c++) {
			if (!free( c ) || Actor.findChar( c ) != null) continue;
			if (best < 0 || trueDistance( from, c ) < trueDistance( from, best )) best = c;
		}
		return best;
	}

	public void openStairs( int at ) {
		set( at, Terrain.ENTRANCE, this );
		GameScene.updateMap( at );
		transitions.add( new LevelTransition( this, at,
				LevelTransition.Type.REGULAR_ENTRANCE, Dungeon.depth - 1, 0,
				LevelTransition.Type.REGULAR_EXIT ) );
	}

	private static final String FLOWS = "flows";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( FLOWS, flows );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		flows = bundle.getInt( FLOWS );
		refreshStones();
	}

	//바위 밑에 깔린 물웅덩이를 물건이 떨어져 건드리지 않게 함
	@Override
	public void pressCell( int cell ) {
		if (!stoneCells().contains( cell )) super.pressCell( cell );
	}

	//바위가 차지한 칸은 지나갈 수 없음. 지형은 그대로라 바위가 놓일 때마다 다시 셈
	public void refreshStones() {
		HashSet<Integer> stones = stoneCells();
		for (int c = 0; c < length(); c++) {
			passable[c] = (Terrain.flags[map[c]] & Terrain.PASSABLE) != 0 && !stones.contains( c );
		}
	}

	@Override
	public void buildFlagMaps() {
		super.buildFlagMaps();
		if (mobs != null) refreshStones();
	}

	private static final int SLOPE_ROWS = BOTTOM_ROW - TOP_ROW + 1;

	private static final int[] SHADE_ALPHA = { 3, 3, 3, 15, 26, 36, 46, 51, 59, 66, 72, 79, 86, 93 };

	//아래쪽 줄일수록 화면 자리에 검게 덮음. 장식 층 밑이라 풀과 물웅덩이는 덮지 않음.
	//바닥 레이어 묶음에 들어 있지만 흘러내릴 때도 화면 자리에 머묾
	public static class Shade extends CustomTilemap {

		private static final Object SHADE_TEXTURE = new Object();

		//덮개라 시시포스가 쓰러진 칸에 생기는 계단은 설치물 층이 그 위에 그린다
		@Override
		public boolean coversFixtures() {
			return false;
		}

		@Override
		public Tilemap create() {
			texture = shadeTexture();
			if (vis != null && vis.alive) vis.killAndErase();
			vis = new Tilemap( texture, new TextureFilm( texture, SIZE, SIZE ) ) {
				@Override
				protected NoosaScript script() {
					return NoosaScript.get();
				}

				@Override
				public void draw() {
					y = tileY * SIZE + Slide.passShift;
					super.draw();
				}

				//층 칸이 바뀌어도 그늘은 그대로라 다시 그릴 것이 없다
				@Override
				public synchronized void updateMapCell( int cell ) {
				}
			};
			vis.x = tileX * SIZE;
			vis.y = tileY * SIZE;
			int[] data = new int[tileW * tileH];
			for (int i = 0; i < data.length; i++) data[i] = i / tileW;
			vis.map( data, tileW );
			return vis;
		}

		@Override
		public Image image( int tileX, int tileY ) {
			return null;
		}

		private static SmartTexture shadeTexture() {
			if (TextureCache.contains( SHADE_TEXTURE )) return TextureCache.get( SHADE_TEXTURE );
			Pixmap out = new Pixmap( SIZE, SLOPE_ROWS * SIZE, Pixmap.Format.RGBA8888 );
			out.setBlending( Pixmap.Blending.None );
			for (int y = 0; y < out.getHeight(); y++) {
				int alpha = Math.round( shadeAlpha( (y + 0.5f) / SIZE - 0.5f ) );
				for (int x = 0; x < SIZE; x++) out.drawPixel( x, y, alpha );
			}
			SmartTexture tx = TextureCache.create( SHADE_TEXTURE, 1, 1 );
			tx.filter( Texture.NEAREST, Texture.NEAREST );
			Pixmap old = tx.bitmap;
			tx.bitmap( out );
			if (old != null) old.dispose();
			return tx;
		}

		static float shadeAlpha( float row ) {
			int last = SHADE_ALPHA.length - 1;
			if (row <= 0) return SHADE_ALPHA[0];
			if (row >= last) return SHADE_ALPHA[last];
			int r = (int) row;
			return SHADE_ALPHA[r] + (SHADE_ALPHA[r + 1] - SHADE_ALPHA[r]) * (row - r);
		}
	}

	//흘러내릴 때 바닥 레이어(지형, 물, 장식, 솟은 지형, 벽)를 비탈 안쪽만 한 줄 위에서 제자리까지 내려 그림.
	//레이어를 두 번 그림: 비탈 안쪽은 내려오는 중인 모습으로, 그 바깥(둘레 벽, 맨 아랫줄 밑에서 드러나는 띠)은 제자리 모습으로
	static class Slide extends Group {

		//지금 내려오는 중인 거리(픽셀). 0이면 제자리
		private static float shift;
		//지금 그리는 차례가 내려 그리는 거리. 그늘이 이만큼 되돌려 화면 자리에 머묾
		static float passShift;
		private static Sink sink;

		private final Gizmo layer;
		private final int lastRow;
		private final Lens lens = new Lens();

		private Slide( Gizmo layer, int lastRow ) {
			this.layer = layer;
			this.lastRow = lastRow;
		}

		//레이어를 장면의 그 자리에서 감쌈. 레이어 안의 그림이 카메라를 처음 물을 때 렌즈를 물려받도록, 처음 그리기 전에 부름
		static void wrap( Gizmo layer, int lastRow ) {
			if (layer == null || !(layer.parent instanceof Group) || layer.parent instanceof Slide) return;
			Slide slide = new Slide( layer, lastRow );
			layer.parent.replace( layer, slide );
			slide.add( layer );
			layer.camera = slide.lens;
			if (sink != null) sink.killAndErase();
			sink = null;
			shift = 0;
		}

		static void start() {
			if (sink != null) sink.killAndErase();
			if (GameScene.terrain() == null || !(GameScene.terrain().parent instanceof Slide)) return;
			sink = new Sink();
			((Slide) GameScene.terrain().parent).add( sink );
		}

		@Override
		public void draw() {
			if (shift <= 0) {
				pass( null, 0 );
				return;
			}
			int s = DungeonTilemap.SIZE;
			float w = Dungeon.level.width() * s, h = Dungeon.level.height() * s;
			float top = TOP_ROW * s, bottom = (lastRow + 1) * s - shift, left = s, right = w - s;
			pass( new float[]{ left, top, right, bottom }, shift );
			pass( new float[]{ 0, 0, w, top }, 0 );
			pass( new float[]{ 0, bottom, w, h }, 0 );
			pass( new float[]{ 0, top, left, bottom }, 0 );
			pass( new float[]{ right, top, w, bottom }, 0 );
			passShift = 0;
			//칸 고르기가 그리기 사이에 지형 층 카메라(렌즈)로 누른 칸을 재므로 장면 카메라와 같게 돌려 둠
			lens.aim( null, 0 );
		}

		//area(왼쪽, 위, 오른쪽, 아래, 층 좌표) 안만 down만큼 위로 올려 그림. area가 없으면 화면 전체를 제자리로
		private void pass( float[] area, float down ) {
			lens.aim( area, down );
			passShift = down;
			//카메라 한 개를 바꿔 가며 쓰므로, 셰이더가 앞 차례의 행렬과 잘라 그리는 영역을 다시 받게 함
			NoosaScript.get().resetCamera();
			NoosaScriptNoLighting.get().resetCamera();
			super.draw();
		}

		//큰 카메라와 똑같이 그리되, 정한 영역 밖은 잘라 내고 그림을 위로 올림
		private static class Lens extends Camera {

			private float down;

			Lens() {
				super( 0, 0, 1, 1, 1 );
			}

			void aim( float[] area, float down ) {
				Camera main = Camera.main;
				this.down = down;
				if (area == null) {
					x = main.x;
					y = main.y;
					zoom = main.zoom;
					scroll.set( main.scroll );
					resize( main.width, main.height );
					fullScreen = main.fullScreen;
					return;
				}
				float[] m = main.matrix;
				int x0 = Math.round( (m[0] * area[0] + m[12] + 1) * Game.width / 2f );
				int x1 = Math.round( (m[0] * area[2] + m[12] + 1) * Game.width / 2f );
				int y0 = Math.round( (1 - m[5] * area[1] - m[13]) * Game.height / 2f );
				int y1 = Math.round( (1 - m[5] * area[3] - m[13]) * Game.height / 2f );
				x = x0;
				y = y0;
				zoom = 1;
				scroll.set( 0, 0 );
				resize( Math.max( 0, x1 - x0 ), Math.max( 0, y1 - y0 ) );
				fullScreen = false;
			}

			@Override
			protected void updateMatrix() {
				System.arraycopy( Camera.main.matrix, 0, matrix, 0, matrix.length );
				matrix[13] -= matrix[5] * down;
			}
		}

		private static class Sink extends Tweener {

			Sink() {
				super( null, SLIDE_TIME );
				shift = DungeonTilemap.SIZE;
			}

			@Override
			protected void updateValues( float progress ) {
				shift = DungeonTilemap.SIZE * (1 - progress) * (1 - progress);
			}

			@Override
			protected void onComplete() {
				shift = 0;
				super.onComplete();
			}
		}
	}

	public void sealArrival() {
		transitions.removeIf( t -> t.type == LevelTransition.Type.BRANCH_ENTRANCE );
	}

	public static int besideStairs( Level brewery ) {
		LevelTransition way = brewery.getTransition( LevelTransition.Type.REGULAR_ENTRANCE );
		if (way != null) {
			for (int i : PathFinder.NEIGHBOURS8) {
				int cell = way.cell() + i;
				if (brewery.passable[cell] && brewery.findMob( cell ) == null) return cell;
			}
			return way.cell();
		}
		int cell = brewery.randomRespawnCell( null );
		return cell >= 0 ? cell : brewery.entrance();
	}

	@Override
	public Mob createMob() {
		return null;
	}

	@Override
	protected void createMobs() {
		Sisyphus.place( this );
		//create()는 buildFlagMaps 뒤에 몹을 놓으므로 바위 칸을 여기서 막음
		refreshStones();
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
		for (int row = BOTTOM_ROW; row >= TOP_ROW; row--) {
			for (int col = 1; col < width() - 1; col++) {
				int c = cell( col, row );
				if (passable[c] && map[c] != Terrain.ENTRANCE && traps.get( c ) == null && Actor.findChar( c ) == null) return c;
			}
		}
		return arrival();
	}

	@Override
	protected Class<?> textClass() {
		return CavesLevel.class;
	}

	@Override
	public String tileName( int tile ) {
		switch (tile) {
			case Terrain.WALL:
				return Messages.get( SisyphusLevel.class, "wall_name" );
			case Terrain.EMPTY:
				return Messages.get( SisyphusLevel.class, "slope_name" );
			case Terrain.WATER:
				return Messages.get( SisyphusLevel.class, "water_name" );
			case Terrain.HIGH_GRASS:
				return Messages.get( SisyphusLevel.class, "high_grass_name" );
			case Terrain.FURROWED_GRASS:
				return Messages.get( SisyphusLevel.class, "furrowed_grass_name" );
			case Terrain.GRASS:
				return Messages.get( SisyphusLevel.class, "grass_name" );
			case Terrain.ENTRANCE:
				return Messages.get( SisyphusLevel.class, "stairs_name" );
			default:
				return super.tileName( tile );
		}
	}

	@Override
	public String tileDesc( int tile ) {
		switch (tile) {
			case Terrain.WALL:
				return Messages.get( SisyphusLevel.class, "wall_desc" );
			case Terrain.EMPTY:
				return Messages.get( SisyphusLevel.class, "slope_desc" );
			case Terrain.WATER:
				return Messages.get( SisyphusLevel.class, "water_desc" );
			case Terrain.HIGH_GRASS:
				return Messages.get( SisyphusLevel.class, "high_grass_desc" );
			case Terrain.GRASS:
				return Messages.get( SisyphusLevel.class, "grass_desc" );
			case Terrain.ENTRANCE:
				return Messages.get( SisyphusLevel.class, "stairs_desc" );
			default:
				return super.tileDesc( tile );
		}
	}
}
