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

package dev.catailog.vanisheddungeon.effects.terrain;

import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.tiles.DungeonTerrainTilemap;
import dev.catailog.vanisheddungeon.tiles.DungeonTileSheet;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;

import java.util.ArrayList;

//층 타일 시트에서 칸 그림의 픽셀을 읽는다. 좌표는 아래 칸 왼쪽 위가 (0, 0)이고, 위 칸(올라간 부분)은 y가 -16에서 -1
public final class TileArt {

	public static final int SIZE = DungeonTilemap.SIZE;

	public interface Pick {
		boolean test( int r, int g, int b );
	}

	public static final class Px {
		public final int x, y, argb;

		Px( int x, int y, int argb ) {
			this.x = x;
			this.y = y;
			this.argb = argb;
		}

		public int r() { return (argb >> 16) & 0xFF; }
		public int g() { return (argb >> 8) & 0xFF; }
		public int b() { return argb & 0xFF; }
		public int rgb() { return argb & 0xFFFFFF; }
	}

	private static SmartTexture sheet() {
		return DungeonTerrainTilemap.sheet();
	}

	//지금 보는 칸이 쓰는 시트 쪽의 첫 칸 번호. 한 쪽 안의 칸 번호를 이만큼 옮겨 읽는다
	static int page = 0;

	//지금 보는 칸을 덮은 덧그림의 픽셀. 덧그림이 다른 색으로 가린 지형 픽셀은 화면에 없으니 고르지 않는다
	static int[] cover = null;

	public static int argb( int visual, int x, int y ) {
		if (visual < 0 || x < 0 || x >= SIZE || y < 0 || y >= SIZE) return 0;
		if (visual < Level.SHEET_PAGE) visual += page;
		SmartTexture tx = sheet();
		int cols = tx.width / SIZE;
		return tx.getPixel( (visual % cols) * SIZE + x, (visual / cols) * SIZE + y );
	}

	public static boolean opaque( int argb ) {
		return (argb >>> 24) != 0;
	}

	//아래 칸 그림과 그 위 칸 그림(없으면 -1)에서 조건에 맞는 불투명 픽셀
	public static ArrayList<Px> pick( int lower, int upper, Pick pick ) {
		ArrayList<Px> out = new ArrayList<>();
		collect( out, upper, -SIZE, pick );
		collect( out, lower, 0, pick );
		return out;
	}

	//층 타일 시트가 아닌 그림(보스층 전용 그림 등)의 한 칸에서 조건에 맞는 불투명 픽셀
	public static ArrayList<Px> pick( Object texture, int index, Pick pick ) {
		ArrayList<Px> out = new ArrayList<>();
		SmartTexture tx = TextureCache.get( texture );
		int cols = tx.width / SIZE;
		for (int y = 0; y < SIZE; y++) {
			for (int x = 0; x < SIZE; x++) {
				int c = tx.getPixel( (index % cols) * SIZE + x, (index / cols) * SIZE + y );
				if (opaque( c ) && pick.test( (c >> 16) & 0xFF, (c >> 8) & 0xFF, c & 0xFF )) {
					out.add( new Px( x, y, c ) );
				}
			}
		}
		return out;
	}

	public static ArrayList<Px> holes( int visual ) {
		ArrayList<Px> out = new ArrayList<>();
		for (int y = 0; y < SIZE; y++) {
			for (int x = 0; x < SIZE; x++) {
				if (!opaque( argb( visual, x, y ) )) out.add( new Px( x, y, 0 ) );
			}
		}
		return out;
	}

	private static void collect( ArrayList<Px> out, int visual, int dy, Pick pick ) {
		if (visual < 0) return;
		for (int y = 0; y < SIZE; y++) {
			for (int x = 0; x < SIZE; x++) {
				int c = argb( visual, x, y );
				if (dy == 0 && hidden( x, y, c )) continue;
				if (opaque( c ) && pick.test( (c >> 16) & 0xFF, (c >> 8) & 0xFF, c & 0xFF )) {
					out.add( new Px( x, y + dy, c ) );
				}
			}
		}
	}

	private static boolean hidden( int x, int y, int c ) {
		if (cover == null) return false;
		int over = cover[x + y * SIZE];
		return opaque( over ) && over != c;
	}

	//올라간 그림의 투명한 곳에 실제로 비치는 색: 윗칸 바닥 그림, 그것도 비면 층의 기본 바닥
	public static int behindOverhang( int pos, int x, int y ) {
		int above = pos - Dungeon.level.width();
		int c = above >= 0 ? argb( TerrainEffects.terrainVisual( above ), x, y + SIZE ) : 0;
		return opaque( c ) ? c : argb( DungeonTileSheet.FLOOR, x, y + SIZE );
	}

	//픽셀 묶음(자리와 색)을 나타내는 글. 같은 묶음의 칸끼리 구운 그림을 함께 쓸 때 쓴다
	static String key( ArrayList<Px> pts ) {
		StringBuilder b = new StringBuilder();
		for (Px p : pts) b.append( p.x ).append( ',' ).append( p.y ).append( ',' ).append( Integer.toHexString( p.argb ) ).append( ';' );
		return b.toString();
	}

	public static float centreX( ArrayList<Px> pts ) {
		float s = 0;
		for (Px p : pts) s += p.x;
		return s / pts.size() + 0.5f;
	}

	public static float centreY( ArrayList<Px> pts ) {
		float s = 0;
		for (Px p : pts) s += p.y;
		return s / pts.size() + 0.5f;
	}
}
