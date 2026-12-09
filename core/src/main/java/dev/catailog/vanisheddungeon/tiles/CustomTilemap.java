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

package dev.catailog.vanisheddungeon.tiles;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.messages.Messages;
import com.badlogic.gdx.graphics.Pixmap;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

public abstract class CustomTilemap implements Bundlable {

	protected static final int SIZE = DungeonTilemap.SIZE;

	public int tileX, tileY;   //x and y coords for texture within a level
	public int tileW = 1, tileH = 1; //width and height in tiles
	
	protected Object texture;
	protected Tilemap vis = null;
	//vis에 올린 그림 칸 번호(칸마다 이름을 찾을 때 씀)
	private int[] tiles = null;

	public void pos(int pos) {
		pos( pos, Dungeon.level );
	}

	public void pos(int pos, Level level) {
		pos( pos%level.width(), pos/level.width() );
	}

	public void pos(int tileX, int tileY){
		this.tileX = tileX;
		this.tileY = tileY;
	}

	public void setRect(int topLeft, int bottomRight){
		setRect( topLeft%Dungeon.level.width(),
				topLeft/Dungeon.level.width(),
				bottomRight%Dungeon.level.width() - topLeft%Dungeon.level.width(),
				bottomRight/Dungeon.level.width() - topLeft/Dungeon.level.width()
		);
	}

	public void setRect(int tileX, int tileY, int tileW, int tileH){
		this.tileX = tileX;
		this.tileY = tileY;
		this.tileW = tileW;
		this.tileH = tileH;
	}
	
	//utility method for getting data for a simple image
	//assumes tileW and tileH have already been set
	protected int[] mapSimpleImage(int txX, int txY, int texW){
		int[] data = new int[tileW * tileH];
		int texTileWidth = texW/SIZE;
		int x = txX, y = txY;
		for (int i = 0; i < data.length; i++){
			data[i] = x + (texTileWidth*y);
			
			x++;
			if ((x - txX) == tileW){
				x = txX;
				y++;
			}
		}
		return data;
	}
	
	public Tilemap create(){
		if (vis != null && vis.alive) vis.killAndErase();
		vis = new Tilemap(texture, new TextureFilm( texture, SIZE, SIZE )){

			//물에 잘린 칸을 그릴 때만 쓴다. tiles는 덧그림이 정한 칸 그대로이고, data가 그 칸을 잘라 낸 칸으로 바꿔 그린다
			private WaterCut cut;
			private boolean recut;
			private int frame;

			@Override
			protected NoosaScript script() {
				//allow lighting for custom tilemaps
				return NoosaScript.get();
			}

			@Override
			public void update() {
				updateVisual();
				int frames = waterFrames();
				if (frames > 0) {
					int now = (int)(Game.timeTotal / WATER_FRAME_TIME) % frames;
					if (now != frame) {
						frame = now;
						recut = true;
					}
				}
				super.update();
			}

			@Override
			public void map( int[] data, int cols ) {
				tiles = data;
				super.map( landOnlyOnWater() ? data.clone() : data, cols );
			}

			@Override
			public synchronized void updateMap() {
				if (tiles != null) updateAll(tiles);
				recut = true;
				super.updateMap();
			}

			@Override
			public synchronized void updateMapCell(int cell) {
				int custX = cell % Dungeon.level.width() - tileX;
				int custY = cell / Dungeon.level.width() - tileY;
				//물가 모양은 옆 칸 지형에 따라서도 바뀐다
				if (custX >= -1 && custY >= -1 && custX <= tileW && custY <= tileH) recut = true;
				if (custX >= 0 && custY >= 0
						&& custX < tileW && custY < tileH) {
					if (updateCell(cell, tiles)) {
						super.updateMap(); //for now we update the whole map if something was changed
					} else if (hidesOverChasm()) {
						super.updateMapCell( custX + custY * mapWidth );
					}
				}
			}

			@Override
			public void draw() {
				if (recut && landOnlyOnWater() && Dungeon.level != null) {
					recut = false;
					cutForWater();
				}
				super.draw();
			}

			private void cutForWater() {
				for (int i = 0; i < data.length; i++) {
					int cell = tileX + i % mapWidth + (tileY + i / mapWidth) * Dungeon.level.width();
					int shown = tiles[i];
					if (shown >= 0 && Dungeon.level.map[cell] == Terrain.WATER) {
						if (cut == null) {
							cut = WaterCut.of( CustomTilemap.this.texture, overWater(), tileH );
							texture = TextureCache.get( cut.atlas );
							tileset = new TextureFilm( cut.atlas, SIZE, SIZE );
							super.updateMap();
						}
						shown = cut.shown( cell, shown, frame );
					}
					if (data[i] != shown) {
						data[i] = shown;
						super.updateMapCell( i );
					}
				}
				if (cut != null) cut.upload();
			}

			@Override
			protected boolean needsRender(int pos) {
				return super.needsRender(pos) && !overChasm( tileX + pos % mapWidth, tileY + pos / mapWidth );
			}
		};
		vis.x = tileX*SIZE;
		vis.y = tileY*SIZE;
		int[] art = artTiles( Dungeon.level );
		if (art != null) vis.map( art, tileW );
		return vis;
	}

	private static final float WATER_FRAME_TIME = 0.125f;

	//물이 든 칸을 자를 때 물 위에 그대로 그릴 픽셀(불투명한 픽셀)을 담은 판. texture와 가로 폭, 칸 자리가 같고,
	//tileH 줄 아래부터 tileH 줄씩 물이 든 칸 위에 번갈아 얹을 장면이 waterFrames()개 이어진다. 없으면 null
	protected Object overWater(){
		return null;
	}

	protected int waterFrames(){
		return 0;
	}

	//층 연출(입자 등)을 붙인다. 층 연출을 새로 만들 때마다 부른다
	public void addVisuals( Group visuals ){
	}

	//칸마다 그릴 그림 칸 번호(-1은 비움). 그림을 만들지 않고 층만 보고 구하므로 게임 규칙도 이것으로 그림이 덮은 칸을 안다.
	//null이면 create()를 재정의해 칸을 직접 올리는 덧그림이다
	protected int[] artTiles( Level level ){
		return null;
	}

	//물 밑 판: create()가 올린 칸을 그대로 받아 물 밑이 비쳐 보이는 칸에만 그린다. create() 뒤에 부른다.
	//칸 배열을 같이 쓰므로 updateAll, updateCell이 바꾼 칸도 따라간다
	public Tilemap createSubmerged(){
		if (tiles == null) return null;
		Object submerged = submergedTexture();
		Tilemap sub = new Tilemap(submerged, new TextureFilm( submerged, SIZE, SIZE )){

			@Override
			protected NoosaScript script() {
				return NoosaScript.get();
			}

			@Override
			public synchronized void updateMapCell(int cell) {
				int custX = cell % Dungeon.level.width() - tileX;
				int custY = cell / Dungeon.level.width() - tileY;
				if (custX >= 0 && custY >= 0 && custX < tileW && custY < tileH) {
					if (data != tiles) {
						map( tiles, tileW );
					} else {
						super.updateMap();
					}
				}
			}

			@Override
			protected boolean needsRender(int pos) {
				int x = tileX + pos % mapWidth, y = tileY + pos / mapWidth;
				return super.needsRender(pos) && Dungeon.level.showsUnderWater( x + y * Dungeon.level.width() )
						&& !overChasm( x, y );
			}
		};
		sub.map( tiles, tileW );
		sub.x = tileX*SIZE;
		sub.y = tileY*SIZE;
		return sub;
	}

	private Image submergedImage( int x, int y ){
		int i = x - tileX + (y - tileY) * tileW;
		if (tiles == null || x < tileX || y < tileY || x >= tileX + tileW || y >= tileY + tileH || tiles[i] < 0) return null;
		Object submerged = submergedTexture();
		Image img = new Image( submerged );
		img.frame( new TextureFilm( submerged, SIZE, SIZE ).get( tiles[i] ) );
		return img;
	}

	//물 밑 판이 쓰는 텍스처. 프레임 좌표는 texture와 같아야 한다
	protected Object submergedTexture(){
		return texture;
	}

	public static ArrayList<Image> submergedImagesAt( int x, int y, boolean overCarpets ){
		ArrayList<Image> images = new ArrayList<>();
		for (CustomTilemap t : Dungeon.level.customTiles) {
			if (t.inCarpetLayer() || !t.drawsUnderWater() || t.overCarpets() != overCarpets) continue;
			Image img = t.submergedImage( x, y );
			if (img != null) images.add( img );
		}
		return images;
	}

	//화면 스레드에서 매 프레임 그리기 전에 부른다. 액터 스레드에서 바뀐 것을 그림에 옮기는 자리다
	protected void updateVisual(){
	}

	protected boolean updateCell(int cell, int[] data){
		return false; //do nothing by default, returns true if something was changed
	}

	//바닥에 깐 그림이라, 물이 고이면 그 칸 물가의 땅 자리에만 그리는지
	protected boolean cutsForWater(){
		return false;
	}

	public boolean drawsUnderWater(){
		return landOnlyOnWater() && Dungeon.level != null && Dungeon.level.showsUnderSomeLiquid();
	}

	private boolean landOnlyOnWater(){
		return cutsForWater() || stainsFloor();
	}

	protected void updateAll(int[] data){
		//do nothing by default
	}

	//바닥에 깔린 그림은 칸이 낭떠러지가 되면 그 칸만 그리지 않는다(그림 칸 번호는 그대로 둔다)
	protected boolean hidesOverChasm(){
		return false;
	}

	//x, y는 층 좌표
	private boolean overChasm( int x, int y ){
		if (!hidesOverChasm() || Dungeon.level == null) return false;
		return Dungeon.level.map[x + y * Dungeon.level.width()] == Terrain.CHASM;
	}

	public boolean allowWater(int tileX, int tileY){
		return cutsForWater() || image(tileX, tileY) == null;
	}

	//타일 위 그림(물을 받는 바닥 그림)이 덮은 칸. 그림이 훼손되지 않게 그 위에는 풀, 불씨, 식물, 함정이 생기지 않는다
	public boolean coversGround(Level level, int tileX, int tileY){
		if (!cutsForWater()) return false;
		int[] art = artTiles( level );
		return art == null || art[tileX + tileY * tileW] >= 0;
	}

	//x and y here are the coordinates tapped within the tile visual
	//덧그림 전체에 건 알파(비탈 물)는 조사 창 그림에도 건다
	public Image image(int tileX, int tileY){
		if (vis == null){
			return null;
		} else {
			Image img = vis.image(tileX, tileY);
			if (img != null) img.alpha( vis.alpha() );
			return img;
		}
	}

	//image()가 조사 창에서 빼려고 null을 돌려주는 칸도 포함해, 이 덧그림이 그 칸에 실제로 그리는 그림. 그리지 않으면 null
	public Image drawnImage(int tileX, int tileY){
		if (vis == null || tileX < 0 || tileY < 0 || tileX >= tileW || tileY >= tileH) return null;
		Image img = vis.image(tileX, tileY);
		if (img != null) img.alpha( vis.alpha() );
		return img;
	}

	//겹치면 나중에 놓인 것이 위에 그려진다
	public static CustomTilemap at( int x, int y ){
		ArrayList<CustomTilemap> found = allAt( x, y );
		return found.isEmpty() ? null : found.get( 0 );
	}

	//그 칸에 그림이 있는 덧그림을 위에 그려지는 것부터 차례로(at이 고르는 것이 맨 앞)
	//그 칸에 무늬 그림(floorMark)이 있는 덧그림을 위에 그려지는 것부터 차례로
	public static ArrayList<CustomTilemap> marksAt( int x, int y ){
		ArrayList<CustomTilemap> found = new ArrayList<>();
		addMarks( Dungeon.level.customTiles, x, y, found );
		addMarks( Dungeon.level.customTerrain, x, y, found );
		return found;
	}

	private static void addMarks( ArrayList<CustomTilemap> tilemaps, int x, int y, ArrayList<CustomTilemap> found ){
		for (int i = tilemaps.size() - 1; i >= 0; i--){
			CustomTilemap t = tilemaps.get(i);
			if (x >= t.tileX && x < t.tileX + t.tileW && y >= t.tileY && y < t.tileY + t.tileH
					&& t.floorMark( x - t.tileX, y - t.tileY ) != null){
				found.add(t);
			}
		}
	}

	//조사 창이 이 칸을 다른 층 대신 이 덧그림의 물건 하나로 부르는지(이름, 설명, whole 그림). 덧그림이 그 칸에 그리지 않거나
	//벽 층 덧그림이라 조사 창이 덧그림으로 치지 않는 칸도, 화면에서 그 물건의 일부로 보이면 부를 수 있다
	public boolean examines( int tileX, int tileY ){
		return false;
	}

	public static CustomTilemap examinerAt( int x, int y ){
		for (ArrayList<CustomTilemap> maps : Arrays.asList( Dungeon.level.customWalls, Dungeon.level.customTerrain, Dungeon.level.customTiles )){
			for (int i = maps.size() - 1; i >= 0; i--){
				CustomTilemap t = maps.get(i);
				if (x >= t.tileX && x < t.tileX + t.tileW && y >= t.tileY && y < t.tileY + t.tileH
						&& t.examines( x - t.tileX, y - t.tileY )){
					return t;
				}
			}
		}
		return null;
	}

	//customTerrain은 장식 층 위, customTiles는 그 아래에 그려진다
	public static ArrayList<CustomTilemap> allAt( int x, int y ){
		ArrayList<CustomTilemap> found = new ArrayList<>();
		addAt( Dungeon.level.customTerrain, x, y, found );
		addAt( Dungeon.level.customTiles, x, y, found );
		return found;
	}

	private static void addAt( ArrayList<CustomTilemap> tilemaps, int x, int y, ArrayList<CustomTilemap> found ){
		for (int i = tilemaps.size() - 1; i >= 0; i--){
			CustomTilemap t = tilemaps.get(i);
			if (x >= t.tileX && x < t.tileX + t.tileW && y >= t.tileY && y < t.tileY + t.tileH
					&& t.image( x - t.tileX, y - t.tileY ) != null){
				found.add(t);
			}
		}
	}

	//바닥에 새긴 무늬 덧그림의 그 칸 그림. 덧그림으로 치지 않고(at이 고르지 않고 물도 들어온다)
	//조사 창이 카펫처럼 바닥 바로 위에 한 줄로 보여 준다. 무늬가 아니거나 그 칸에 그림이 없으면 null
	public Image floorMark( int tileX, int tileY ){
		return null;
	}

	//바닥을 덮지 않고 물든 무늬(얼룩)인지. 조사 창 제목은 그 밑 바닥이 갖고 무늬는 덧붙는 줄이 된다
	public boolean stainsFloor(){
		return false;
	}

	//카펫 층이 이어 그리는 깔개인지. 따로 그림을 만들지 않고 설치물도 덮지 않는다
	public boolean inCarpetLayer(){
		return false;
	}

	//설치물 칸을 그림으로 덮어 설치물 층이 그 칸에 설치물을 그리지 않게 하는지
	public boolean coversFixtures(){
		return !inCarpetLayer();
	}

	//카펫 위에 놓인 물건(베개, 입구 구멍)이라 카펫 층보다 위에 그리는지. 아니면 바닥 그림이라 카펫이 덮는다
	public boolean overCarpets(){
		return false;
	}

	//설치물 자리에 대신 그리는 덧그림(광산 사다리). 지형 층은 그 칸에 설치물 대신 기록된 바닥을 그린다
	public boolean replacesFixture(){
		return false;
	}

	//투명하게 비운 자리 밑에 지형 층이 깔 바닥이 정해진 칸이면 그 번호(CustomGrounds.of)
	public int ground( int tileX, int tileY ){
		return -1;
	}

	//덧그림이 그 칸 장애물을 원작 그림으로 대신 그리는 칸. 장식 층은 그 장애물을 그리지 않는다(막힌 칸인 것은 그대로)
	public boolean hidesObstacle( int tileX, int tileY ){
		return false;
	}

	public static boolean hidesObstacleAt( int x, int y ){
		for (CustomTilemap i : Dungeon.level.customTerrain){
			if (i.hidesObstacle( x - i.tileX, y - i.tileY ) && x >= i.tileX && x < i.tileX + i.tileW && y >= i.tileY && y < i.tileY + i.tileH){
				return true;
			}
		}
		return false;
	}

	public static int groundAt( int x, int y ){
		for (CustomTilemap i : Dungeon.level.customTiles){
			if (x >= i.tileX && x < i.tileX + i.tileW && y >= i.tileY && y < i.tileY + i.tileH){
				int ground = i.ground( x - i.tileX, y - i.tileY );
				if (ground >= 0) return ground;
			}
		}
		return -1;
	}

	public static boolean replacesFixture( int x, int y ){
		for (CustomTilemap i : Dungeon.level.customTiles){
			if (i.replacesFixture() && x >= i.tileX && x < i.tileX + i.tileW && y >= i.tileY && y < i.tileY + i.tileH){
				return true;
			}
		}
		return false;
	}

	//설치물 층은 덧그림이 덮은 칸에 설치물을 다시 그리지 않는다(임프 방 입구는 계단 칸 위에 구멍을 그린다)
	public static boolean coversFixture( int x, int y ){
		for (CustomTilemap i : Dungeon.level.customTiles){
			if (i.coversFixtures() && x >= i.tileX && x < i.tileX + i.tileW && y >= i.tileY && y < i.tileY + i.tileH){
				return true;
			}
		}
		return false;
	}

	//여러 칸에 걸친 물건의 칸이면 조사 창에 보일 그 물건 전체의 그림. 아니면 null
	public Image whole( int tileX, int tileY ){
		return null;
	}

	private static final HashMap<String, Pixmap> joined = new HashMap<>();

	//이 그림의 칸들을 가로 cols칸씩 이어 붙이고 빈 여백을 잘라 낸다. -1은 빈 칸
	protected Image join( int[] tiles, int cols ){
		return join( cols, 0, tiles );
	}

	//같은 자리의 칸을 층마다 차례로 겹쳐 이어 붙인다. inset은 좌우 끝에서 잘라 낼 픽셀(옆 칸에 조금 걸친 물건)
	protected Image join( int cols, int inset, int[]... layers ){
		Object[] textures = new Object[layers.length];
		Arrays.fill( textures, texture );
		return join( cols, inset, textures, layers );
	}

	//층마다 시트가 다를 때. textures[l]이 layers[l]의 칸 번호를 읽는 시트다
	protected Image join( int cols, int inset, Object[] textures, int[][] layers ){
		String key = Arrays.toString( textures ) + Arrays.deepToString( layers ) + cols + "," + inset;
		Pixmap icon = joined.get( key );
		if (icon == null || !TextureCache.contains( icon )) {
			icon = joinedPixels( cols, inset, textures, layers );
			joined.put( key, icon );
		}
		return new Image( TextureCache.get( icon ) );
	}

	private Pixmap joinedPixels( int cols, int inset, Object[] textures, int[][] layers ){
		Pixmap all = new Pixmap( cols * SIZE, (layers[0].length + cols - 1) / cols * SIZE, Pixmap.Format.RGBA8888 );
		for (int l = 0; l < layers.length; l++) {
			Pixmap sheet = TextureCache.get( textures[l] ).bitmap;
			int sheetCols = sheet.getWidth() / SIZE;
			all.setBlending( l == 0 ? Pixmap.Blending.None : Pixmap.Blending.SourceOver );
			int[] tiles = layers[l];
			for (int i = 0; i < tiles.length; i++) {
				if (tiles[i] >= 0) all.drawPixmap( sheet, i % cols * SIZE, i / cols * SIZE, tiles[i] % sheetCols * SIZE, tiles[i] / sheetCols * SIZE, SIZE, SIZE );
			}
		}
		int left = all.getWidth(), top = all.getHeight(), right = 0, bottom = 0;
		for (int y = 0; y < all.getHeight(); y++) {
			for (int x = inset; x < all.getWidth() - inset; x++) {
				if ((all.getPixel( x, y ) & 0xFF) == 0) continue;
				left = Math.min( left, x );
				right = Math.max( right, x + 1 );
				top = Math.min( top, y );
				bottom = Math.max( bottom, y + 1 );
			}
		}
		Pixmap cut = new Pixmap( right - left, bottom - top, Pixmap.Format.RGBA8888 );
		cut.setBlending( Pixmap.Blending.None );
		cut.drawPixmap( all, 0, 0, left, top, right - left, bottom - top );
		all.dispose();
		return cut;
	}

	public String name(int tileX, int tileY){
		return tileText( tileX, tileY, "name" );
	}

	public String desc(int tileX, int tileY){
		return tileText( tileX, tileY, "desc" );
	}

	//이름이 있어도 바닥을 그린 칸이라, 다른 층 밑에 깔렸을 때 조사 창에 설명을 덧붙이지 않는지
	public boolean namesFloor(int tileX, int tileY){
		return false;
	}

	//전용 그림의 칸마다 tiles.custom.<그림 파일 이름>.<칸 번호>_name, _desc 키가 있으면 그 글을 쓴다.
	//없으면 null이라 그 아래 지형의 이름과 설명이 보인다
	private String tileText( int tileX, int tileY, String suffix ){
		if (tiles == null || !(texture instanceof String)) return null;
		int i = tileX + tileY * tileW;
		if (i < 0 || i >= tiles.length || tiles[i] < 0 || overChasm( this.tileX + tileX, this.tileY + tileY )) return null;
		String file = (String) texture;
		String name = file.substring( file.lastIndexOf( '/' ) + 1, file.length() - 4 );
		String text = Messages.get( "tiles.custom." + name + "." + tiles[i] + "_" + suffix );
		return text.equals( Messages.NO_TEXT_FOUND ) ? null : text;
	}

	private static final String TILE_X  = "tileX";
	private static final String TILE_Y  = "tileY";

	private static final String TILE_W  = "tileW";
	private static final String TILE_H  = "tileH";

	@Override
	public void restoreFromBundle(Bundle bundle) {
		tileX = bundle.getInt(TILE_X);
		tileY = bundle.getInt(TILE_Y);

		tileW = bundle.getInt(TILE_W);
		tileH = bundle.getInt(TILE_H);
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		bundle.put(TILE_X, tileX);
		bundle.put(TILE_Y, tileY);

		bundle.put(TILE_W, tileW);
		bundle.put(TILE_H, tileH);
	}
}
