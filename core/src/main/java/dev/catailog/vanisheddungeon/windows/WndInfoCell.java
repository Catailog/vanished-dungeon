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
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.tiles.CustomTilemap;
import dev.catailog.vanisheddungeon.tiles.DungeonTerrainTilemap;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class WndInfoCell extends WndTitledMessage {

	public WndInfoCell( int cell ) {
		super( new IconTitle( cellImage( cell ), cellName( cell ) ), cellDesc( cell ) );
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

			if (tile == Terrain.WATER) {
				Image water = new Image(Dungeon.level.waterTex());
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
}
