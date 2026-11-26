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
import dev.catailog.vanisheddungeon.tiles.custom.Carpet;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.Tilemap;

import java.util.ArrayList;

//카펫 층: 지형 층 위, 덧그림과 설치물 아래. 카펫마다 한 장씩 깐 순서대로 쌓아, 겹친 카펫은 두 겹으로 보인다.
//물은 카펫 위에 고인다: 물 칸에서는 물가의 땅에만 카펫이 보이고, 물이 마르면 카펫이 그대로 드러난다
public class CarpetLayer extends Group {

	public CarpetLayer() {
		rebuild();
	}

	public synchronized void rebuild() {
		clear();
		CarpetAtlas atlas = atlas();
		for (CustomTilemap tiles : Dungeon.level.customTiles) {
			if (tiles instanceof Carpet) add( new Sheet( (Carpet) tiles, atlas ) );
		}
	}

	public synchronized void updateMap() {
		for (Gizmo g : members) {
			if (g instanceof Sheet) ((Sheet) g).updateMap();
		}
	}

	public synchronized void updateMapCell( int cell ) {
		for (Gizmo g : members) {
			if (g instanceof Sheet) ((Sheet) g).updateMapCell( cell );
		}
	}

	private static CarpetAtlas atlas() {
		return CarpetAtlas.of( Dungeon.level, Carpet.baseTile() );
	}

	private static int visual( CarpetAtlas atlas, Carpet carpet, int cell ) {
		Level level = Dungeon.level;
		int tile = carpet.carpetTile( level, cell );
		if (tile < 0 || level.map[cell] == Terrain.CHASM) return -1;
		if (level.map[cell] == Terrain.WATER) {
			int shore = DungeonTerrainTilemap.shoreBits( cell );
			if (!Carpet.plain( tile ) || shore == 0) return -1;
			return atlas == null ? 0 : atlas.wet( tile - Carpet.baseTile(), shore );
		}
		if (tile >= Carpet.BURNT) return atlas == null ? 0 : atlas.burnt( tile - Carpet.BURNT );
		return tile;
	}

	//맨 위 카펫이 그 칸에 무엇이든 그리는지
	public static boolean drawn( int cell ) {
		Carpet top = Carpet.top( Dungeon.level, cell );
		return top != null && visual( null, top, cell ) >= 0;
	}

	//조사 창 그림: 그 칸에 카펫들이 그리는 그림을 깐 순서대로(밑에서부터)
	public static ArrayList<Image> images( int cell ) {
		ArrayList<Image> images = new ArrayList<>();
		CarpetAtlas atlas = atlas();
		for (CustomTilemap tiles : Dungeon.level.customTiles) {
			if (!(tiles instanceof Carpet)) continue;
			int visual = visual( atlas, (Carpet) tiles, cell );
			if (visual < 0) continue;
			Image img = new Image( atlas.atlas );
			img.frame( new TextureFilm( img.texture, DungeonTilemap.SIZE, DungeonTilemap.SIZE ).get( visual ) );
			images.add( img );
		}
		return images;
	}

	//조사 창에서 카펫이 한 줄을 따로 차지하는지: 맨 위 카펫이 그 칸에 카펫 그림(가장자리, 불탄 자리, 물가 포함)을 그린다.
	//카펫에 그려 넣은 석상, 받침대, 입구는 그 지형의 그림이라 카펫 줄로 치지 않는다
	public static boolean shownAsCarpet( int cell ) {
		Carpet top = Carpet.top( Dungeon.level, cell );
		if (top == null || visual( null, top, cell ) < 0) return false;
		int tile = top.carpetTile( Dungeon.level, cell );
		return Carpet.plain( tile ) || tile >= Carpet.BURNT;
	}

	//카펫 한 장. 물가 모양이 이웃 칸을 따르므로 칸이 바뀌면 둘레 칸까지 다시 그린다
	private static class Sheet extends Tilemap {

		private final Carpet carpet;
		private final CarpetAtlas atlas;

		Sheet( Carpet carpet, CarpetAtlas atlas ) {
			super( atlas.atlas, new TextureFilm( atlas.atlas, DungeonTilemap.SIZE, DungeonTilemap.SIZE ) );
			this.carpet = carpet;
			this.atlas = atlas;
			x = carpet.tileX * DungeonTilemap.SIZE;
			y = carpet.tileY * DungeonTilemap.SIZE;
			map( new int[carpet.tileW * carpet.tileH], carpet.tileW );
		}

		//카펫은 조명을 받는다
		@Override
		protected NoosaScript script() {
			return NoosaScript.get();
		}

		private int cell( int i ) {
			return carpet.tileX + i % mapWidth + (carpet.tileY + i / mapWidth) * Dungeon.level.width();
		}

		@Override
		public synchronized void updateMap() {
			for (int i = 0; i < data.length; i++) {
				data[i] = visual( atlas, carpet, cell( i ) );
			}
			super.updateMap();
		}

		@Override
		public synchronized void updateMapCell( int cell ) {
			int width = Dungeon.level.width();
			int cx = cell % width - carpet.tileX, cy = cell / width - carpet.tileY;
			for (int y = cy - 1; y <= cy + 1; y++) {
				for (int x = cx - 1; x <= cx + 1; x++) {
					if (x < 0 || y < 0 || x >= mapWidth || y >= mapHeight) continue;
					int i = x + y * mapWidth;
					data[i] = visual( atlas, carpet, cell( i ) );
					super.updateMapCell( i );
				}
			}
		}
	}
}
