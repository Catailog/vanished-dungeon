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
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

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
			@Override
			protected NoosaScript script() {
				//allow lighting for custom tilemaps
				return NoosaScript.get();
			}

			@Override
			public void map( int[] data, int cols ) {
				tiles = data;
				super.map( data, cols );
			}

			@Override
			public synchronized void updateMap() {
				updateAll(data);
				super.updateMap();
			}

			@Override
			public synchronized void updateMapCell(int cell) {
				int custX = cell % Dungeon.level.width() - tileX;
				int custY = cell / Dungeon.level.width() - tileY;
				if (custX >= 0 && custY >= 0
						&& custX < tileW && custY < tileH) {
					if (updateCell(cell, data)) {
						super.updateMap(); //for now we update the whole map if something was changed
					} else if (hidesOverChasm()) {
						super.updateMapCell( custX + custY * mapWidth );
					}
				}
			}

			@Override
			protected boolean needsRender(int pos) {
				return super.needsRender(pos) && !overChasm( tileX + pos % mapWidth, tileY + pos / mapWidth );
			}
		};
		vis.x = tileX*SIZE;
		vis.y = tileY*SIZE;
		return vis;
	}

	protected boolean updateCell(int cell, int[] data){
		return false; //do nothing by default, returns true if something was changed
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
		return image(tileX, tileY) == null;
	}

	//x and y here are the coordinates tapped within the tile visual
	public Image image(int tileX, int tileY){
		if (vis == null){
			return null;
		} else {
			return vis.image(tileX, tileY);
		}
	}

	//겹치면 나중에 놓인 것이 위에 그려진다
	public static CustomTilemap at( int x, int y ){
		CustomTilemap found = at( Dungeon.level.customTiles, x, y );
		return found != null ? found : at( Dungeon.level.customTerrain, x, y );
	}

	private static CustomTilemap at( ArrayList<CustomTilemap> tilemaps, int x, int y ){
		CustomTilemap found = null;
		for (CustomTilemap i : tilemaps){
			if (x >= i.tileX && x < i.tileX + i.tileW && y >= i.tileY && y < i.tileY + i.tileH
					&& i.image( x - i.tileX, y - i.tileY ) != null){
				found = i;
			}
		}
		return found;
	}

	//카펫 층이 이어 그리는 깔개인지. 따로 그림을 만들지 않고 설치물도 덮지 않는다
	public boolean inCarpetLayer(){
		return false;
	}

	//설치물 층은 덧그림이 덮은 칸에 설치물을 다시 그리지 않는다(임프 방 입구는 계단 칸 위에 구멍을 그린다)
	public static boolean coversFixture( int x, int y ){
		for (CustomTilemap i : Dungeon.level.customTiles){
			if (!i.inCarpetLayer() && x >= i.tileX && x < i.tileX + i.tileW && y >= i.tileY && y < i.tileY + i.tileH){
				return true;
			}
		}
		return false;
	}

	//조사하면 밑의 지형이 나오는 칸에서 그 지형 설명 뒤에 덧붙이는 문장
	public String note(int tileX, int tileY){
		return null;
	}

	public static ArrayList<String> notesAt( int x, int y ){
		ArrayList<String> notes = new ArrayList<>();
		notesAt( Dungeon.level.customTiles, x, y, notes );
		notesAt( Dungeon.level.customTerrain, x, y, notes );
		return notes;
	}

	private static void notesAt( ArrayList<CustomTilemap> tilemaps, int x, int y, ArrayList<String> notes ){
		for (CustomTilemap i : tilemaps){
			if (x >= i.tileX && x < i.tileX + i.tileW && y >= i.tileY && y < i.tileY + i.tileH){
				String note = i.note( x - i.tileX, y - i.tileY );
				if (note != null) notes.add( note );
			}
		}
	}

	public String name(int tileX, int tileY){
		return tileText( tileX, tileY, "name" );
	}

	public String desc(int tileX, int tileY){
		return tileText( tileX, tileY, "desc" );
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
