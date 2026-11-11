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

package dev.catailog.vanisheddungeon.windows;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.actors.blobs.Evaporation;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.items.bombs.BreachBomb;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.ui.IconButton;
import dev.catailog.vanisheddungeon.tiles.CustomTilemap;
import dev.catailog.vanisheddungeon.tiles.DungeonTerrainTilemap;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

public class WndInfoCell extends WndTitledMessage {

	private ColorBlock floorSep;
	private IconTitle floorTitle;
	private RenderedTextBlock floorDesc;

	public WndInfoCell( int cell ) {
		super( new IconTitle( cellImage( cell ), cellName( cell ) ), cellDesc( cell ), false );
		addFloorBeneath( cell );
		Traits traits = new Traits( cell );
		if (traits.count() > 0) footer( traits, Traits.SIZE );
		layoutWindow();
	}

	//장애물 칸은 구분선 아래에 그 밑(밟힌 풀, 불씨, 물, 바닥)도 보여 준다
	private void addFloorBeneath( int cell ) {
		if (Dungeon.level.drawnBeneath( cell ) == Level.NO_FLOOR || !Level.obstacle( Dungeon.level.map[cell] )
				|| customTileAt( cell % Dungeon.level.width(), cell / Dungeon.level.width() ) != null) {
			return;
		}
		int floor = Dungeon.level.floorBeneath( cell );
		floorSep = new ColorBlock( 1, 1, 0xFF000000 );
		addToBody( floorSep );
		floorTitle = new IconTitle( DungeonTerrainTilemap.floorIcon( cell, floor ), Dungeon.level.tileName( floor ) );
		addToBody( floorTitle );
		floorDesc = PixelScene.renderTextBlock( Dungeon.level.tileDesc( floor ), 6 );
		addToBody( floorDesc );
	}

	@Override
	protected float layoutBody( int width ) {
		float y = super.layoutBody( width );
		if (floorTitle == null) return y;
		y += 2 * GAP;
		floorSep.size( width, 1 );
		floorSep.x = 0;
		floorSep.y = y;
		y += 1 + 2 * GAP;
		floorTitle.setRect( 0, y, width, 0 );
		y = floorTitle.bottom() + 2 * GAP;
		floorDesc.maxWidth( width );
		floorDesc.setPos( 0, y );
		return floorDesc.bottom();
	}

	public WndInfoCell( Image image, String name, String desc ) {
		super( new IconTitle( image, name ), desc );
	}

	public static Image cellImage( int cell ){
		for (Blob blob : Dungeon.level.blobs.values()) {
			if (shownOn( blob, cell )) {
				Image icon = blob.tileIcon( cell );
				if (icon != null) return icon;
			}
		}

		int tile = Dungeon.level.map[cell];
		if (Dungeon.level.water[cell]) {
			tile = Terrain.WATER;
		} else if (Dungeon.level.pit[cell]) {
			tile = Terrain.CHASM;
		}

		int x = cell % Dungeon.level.width();
		int y = cell / Dungeon.level.width();
		CustomTilemap customTile = customTileAt(x, y);

		if (customTile != null){
			return customTile.image(x - customTile.tileX, y - customTile.tileY);
		} else {

			Image composed = DungeonTerrainTilemap.examineIcon( cell, Dungeon.level.map[cell] );
			if (composed != null) return composed;

			if (tile == Terrain.WATER) {
				Image water = new Image(Evaporation.isRealWater(cell) ? Dungeon.level.realWaterTex() : Dungeon.level.waterTex());
				water.frame(0, 0, DungeonTilemap.SIZE, DungeonTilemap.SIZE);
				return water;
			} else {
				return DungeonTerrainTilemap.tile(cell, tile);
			}
		}
	}

	private static CustomTilemap customTileAt( int x, int y ){
		CustomTilemap found = customTileAt(Dungeon.level.customTiles, x, y);
		return found != null ? found : customTileAt(Dungeon.level.customTerrain, x, y);
	}

	private static CustomTilemap customTileAt( ArrayList<CustomTilemap> tilemaps, int x, int y ){
		CustomTilemap found = null;
		for (CustomTilemap i : tilemaps){
			if ((x >= i.tileX && x < i.tileX+i.tileW) &&
					(y >= i.tileY && y < i.tileY+i.tileH)){
				if (i.image(x - i.tileX, y - i.tileY) != null) {
					found = i;
				}
			}
		}
		return found;
	}

	public static String cellName( int cell ){

		int x = cell % Dungeon.level.width();
		int y = cell / Dungeon.level.width();
		CustomTilemap customTile = customTileAt(x, y);
		if (customTile != null){
			x -= customTile.tileX;
			y -= customTile.tileY;
		}

		if (customTile != null && customTile.name(x, y) != null){
			return customTile.name(x, y);
		} else {
			return Dungeon.level.cellName(cell);
		}
	}

	private static String cellDesc( int cell ) {

		int x = cell % Dungeon.level.width();
		int y = cell / Dungeon.level.width();
		CustomTilemap customTile = customTileAt(x, y);
		if (customTile != null){
			x -= customTile.tileX;
			y -= customTile.tileY;
		}

		String desc = "";
		if (customTile != null && customTile.desc(x, y) != null){
			desc += customTile.desc(x, y);
		} else {
			desc += Dungeon.level.cellDesc(cell);
		}

		for (Blob blob : Dungeon.level.blobs.values()) {
			if (shownOn( blob, cell ) && blob.tileDesc( cell ) != null) {
				if (desc.length() > 0) {
					desc += "\n\n";
				}
				desc += blob.tileDesc( cell );
			}
		}

		return desc.length() == 0 ? Messages.get(WndInfoCell.class, "nothing") : desc;
	}

	private static boolean shownOn( Blob blob, int cell ) {
		return (Dungeon.level.heroFOV[cell] || blob.alwaysVisible)
				&& blob.volume > 0 && blob.cur[cell] > 0;
	}

	//지형이 게임에서 어떻게 동작하는지 버프 아이콘처럼 보여 준다. 누르면 설명이 뜬다
	private static class Traits extends Component {

		private static final int SIZE = 16;
		//interfaces/terrain_traits.png의 칸 순서
		private static final int BURNS = 0, BREAKS = 1, HOLDS = 2, WATER = 3, EXPLODES = 4, SPREADS_FIRE = 5, GAS = 6, LAVA = 7, SPILLS_WATER = 8;

		private static Image traitIcon( int index ) {
			Image img = new Image( Assets.Interfaces.TERRAIN_TRAITS );
			img.frame( index * SIZE, 0, SIZE, SIZE );
			return img;
		}

		private final ArrayList<IconButton> buttons = new ArrayList<>();

		Traits( int cell ) {
			super();
			Level level = Dungeon.level;
			int terrain = level.map[cell];
			boolean floorLike = level.passable[cell] && !level.pit[cell];
			if (level.flamable[cell])    add( BURNS, "burns", level.burnNote( terrain ) );
			//폭발은 부서지는 장애물이 아니어도 타는 지형(풀, 책장, 문, 나무 장애물)을 태워 없앤다
			boolean breakable = level.breakable( cell );
			if (breakable || level.flamable[cell]) add( BREAKS, "breaks", level.breakNote( terrain ) );
			if (breakable) {
				int effects = level.breakEffects( terrain );
				if ((effects & Level.BREAK_EXPLODES) != 0) add( EXPLODES, "explodes", null );
				if ((effects & Level.BREAK_FIRE) != 0)     add( SPREADS_FIRE, "spreads_fire", null );
				if ((effects & Level.BREAK_GAS) != 0)      add( GAS, "gas", null );
				if ((effects & Level.BREAK_LAVA) != 0)     add( LAVA, "lava", null );
				if ((effects & Level.BREAK_WATER) != 0)    add( SPILLS_WATER, "spills_water", null );
			}
			//우물은 길찾기가 피해 가는 칸이라 passable이 아니지만 직접 올라서는 땅이다. 열린 문은 땅이 아니라 뺀다
			boolean ground = (floorLike || terrain == Terrain.WELL) && terrain != Terrain.OPEN_DOOR;
			if (ground && !BreachBomb.collapses( cell )) add( HOLDS, "holds", null );
			if (level.quenchesFire( cell )) add( WATER, "water", null );
		}

		private void add( int buffIcon, String key, String note ) {
			String title = Messages.get( WndInfoCell.class, "trait_" + key );
			String desc = Messages.get( WndInfoCell.class, "trait_" + key + "_desc" ) + (note == null ? "" : "\n\n" + note);
			IconButton b = new IconButton( traitIcon( buffIcon ) ) {
				@Override
				protected void onClick() {
					GameScene.show( new WndTitledMessage( traitIcon( buffIcon ), title, desc ) );
				}
			};
			buttons.add( b );
			add( b );
		}

		int count() {
			return buttons.size();
		}

		@Override
		protected void layout() {
			for (int i = 0; i < buttons.size(); i++) {
				buttons.get( i ).setRect( x + i * (SIZE + 2), y, SIZE, SIZE );
			}
			height = SIZE;
		}
	}
}
