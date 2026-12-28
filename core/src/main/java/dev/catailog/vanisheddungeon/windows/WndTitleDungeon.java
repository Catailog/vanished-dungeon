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

import dev.catailog.vanisheddungeon.extras.Extras;
import dev.catailog.vanisheddungeon.extras.ExtrasSettings;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.tiles.DungeonTileSheet;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import dev.catailog.vanisheddungeon.ui.DungeonArea;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.Visual;

import java.util.ArrayList;

//타이틀 화면 배경을 고르는 창. 들어가 본 적 없는 던전은 잠긴 문으로 가린다
public class WndTitleDungeon extends WndThumbPicker {

	private static final int TILE = DungeonTilemap.SIZE;

	public WndTitleDungeon( Runnable onChange ) {
		super( onChange );

		ArrayList<DungeonEntry> entries = new ArrayList<>();
		entries.add( new DungeonEntry( null ) );
		boolean anyLocked = false;
		for (DungeonArea d : DungeonArea.values()) {
			entries.add( new DungeonEntry( d ) );
			if (!open( d )) anyLocked = true;
		}

		layoutGrid( Messages.get( this, "title" ), entries, anyLocked ? Messages.get( this, "locked" ) : null );
	}

	private static boolean open( DungeonArea d ) {
		return d == null || d.visited();
	}

	private static String chosenName() {
		DungeonArea d = Extras.chosenTitleDungeon();
		return d == null ? "" : d.name();
	}

	private class DungeonEntry extends Entry {

		private final DungeonArea dungeon;

		DungeonEntry( DungeonArea dungeon ) {
			super( open( dungeon ), chosenName().equals( dungeon == null ? "" : dungeon.name() ) );
			this.dungeon = dungeon;

			boolean open = open( dungeon );
			if (!open) {
				lockedThumb();
			} else if (dungeon == null) {
				defaultThumb();
			} else {
				dungeonThumb();
			}

			label( !open ? Messages.get( WndTitleDungeon.class, "unknown" )
					: dungeon == null ? Messages.get( WndTitleDungeon.class, "default" ) : dungeon.title() );
		}

		//하수구 시트의 잠긴 문을 어둡게 보여 준다. 문 양옆 벽은 문 쪽이 트인 그림이다
		private void lockedThumb() {
			Image back = new Image( TextureCache.createSolid( 0xFF101010 ) );
			back.scale.set( THUMB_W, THUMB_H );
			part( back, 0, 0 );
			String tex = Assets.Environment.TILES_SEWERS;
			TextureFilm film = new TextureFilm( tex, TILE, TILE );
			part( tile( tex, film, DungeonTileSheet.DOOR_OVERHANG ), TILE, 0 );
			part( tile( tex, film, DungeonTileSheet.RAISED_WALL + 1 ), 0, TILE );
			part( tile( tex, film, DungeonTileSheet.RAISED_DOOR_LOCKED ), TILE, TILE );
			part( tile( tex, film, DungeonTileSheet.RAISED_WALL_ALT + 2 ), 2 * TILE, TILE );
			for (Visual v : parts) v.brightness( 0.5f );
		}

		private void defaultThumb() {
			Image back = new Image( TextureCache.createSolid( 0xFF000000 ) );
			back.scale.set( THUMB_W, THUMB_H );
			part( back, 0, 0 );
			Image arch = new Image( Assets.Splashes.Title.ARCHS, 0, 0, 2 * THUMB_W, 2 * THUMB_H );
			arch.scale.set( 0.5f );
			part( arch, 0, 0 );
		}

		//그 던전 층으로 지은 작은 지도를 게임과 같은 타일맵으로 그린다. 장애물이나 타일 그림이 바뀌면 그대로 따라간다
		private void dungeonThumb() {
			map( dungeon.thumbnail(), dungeon.depth );
		}

		private Image tile( String tex, TextureFilm film, int index ) {
			Image img = new Image( tex );
			img.frame( film.get( index ) );
			return img;
		}

		@Override
		protected void select() {
			ExtrasSettings.titleDungeon( dungeon == null ? "" : dungeon.name() );
		}
	}
}
