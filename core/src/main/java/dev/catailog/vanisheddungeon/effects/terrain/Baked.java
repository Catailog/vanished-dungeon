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

import dev.catailog.vanisheddungeon.tiles.DungeonTerrainTilemap;
import com.badlogic.gdx.graphics.Pixmap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Texture;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Scene;
import com.watabou.utils.RectF;

import java.util.ArrayList;
import java.util.HashMap;

//칸 그림마다 한 번 구워 두고 같은 그림의 칸끼리 함께 쓰는 텍스처.
//층 타일 시트마다 따로 두고, 화면에 떠 있는 연출 묶음이 쓰지 않는 시트는 최근에 쓴 몇 장 것만 남긴다
final class Baked {

	private static final int SHEETS = 3;

	private static final class Sheet {
		SmartTexture art;
		final HashMap<String, Object> bakes = new HashMap<>();
		final ArrayList<Object> keys = new ArrayList<>();
		//이 시트의 구운 그림을 붙인 연출 묶음. 화면에서 빠진 묶음은 볼 때마다 걸러 낸다
		final ArrayList<Gizmo> users = new ArrayList<>();

		boolean inUse() {
			for (int i = users.size() - 1; i >= 0; i--) {
				if (!onStage( users.get( i ) )) users.remove( i );
			}
			return !users.isEmpty();
		}
	}

	interface Maker<T> {
		T make();
	}

	private static final ArrayList<Sheet> sheets = new ArrayList<>();
	private static Sheet building;
	private static Gizmo user;
	private static int made;

	private Baked() {
	}

	//연출 묶음이 연출을 만들고 움직이는 동안 자기를 넘기고, 끝나면 null을 넘긴다.
	//그동안 구운 시트는 그 묶음이 화면에 남아 있는 한 지우지 않는다
	static void usedBy( Gizmo group ) {
		user = group;
	}

	private static boolean onStage( Gizmo g ) {
		Scene scene = Game.scene();
		for (; g != null; g = g.parent) {
			if (!g.exists) return false;
			if (g == scene) return true;
		}
		return false;
	}

	@SuppressWarnings("unchecked")
	static <T> T get( String name, Maker<T> maker ) {
		Sheet s = current();
		if (user != null && !s.users.contains( user )) s.users.add( user );
		Object b = s.bakes.get( name );
		if (b == null) {
			Sheet outer = building;
			building = s;
			try {
				b = maker.make();
			} finally {
				building = outer;
			}
			s.bakes.put( name, b );
		}
		return (T) b;
	}

	private static Sheet current() {
		SmartTexture art = DungeonTerrainTilemap.sheet();
		Sheet s = null;
		for (Sheet o : sheets) if (o.art == art) s = o;
		if (s != null) {
			sheets.remove( s );
			//지역을 옮기며 텍스처 캐시를 비우면 구운 것도 사라진다
			if (!s.keys.isEmpty() && !TextureCache.contains( s.keys.get( 0 ) )) {
				s.bakes.clear();
				s.keys.clear();
			}
		} else {
			s = new Sheet();
			s.art = art;
		}
		sheets.add( s );
		//지금 시트를 빼고 오래된 것부터 지운다. 쓰는 중인 시트는 남기므로 여러 층을 한꺼번에 띄우면 그만큼 넘게 둔다
		for (int i = 0; sheets.size() > SHEETS && i < sheets.size() - 1; ) {
			Sheet old = sheets.get( i );
			if (old.inUse()) {
				i++;
			} else {
				sheets.remove( i );
				for (Object k : old.keys) TextureCache.remove( k );
			}
		}
		return s;
	}

	//get 안에서만 부른다. 투명하게 비운 새 텍스처
	static SmartTexture texture( int w, int h, boolean smooth ) {
		Object key = "terrain effect bake " + made++;
		building.keys.add( key );
		SmartTexture tx = TextureCache.create( key, w, h );
		tx.bitmap.setBlending( Pixmap.Blending.None );
		tx.bitmap.setColor( 0 );
		tx.bitmap.fill();
		if (!smooth) tx.filter( Texture.NEAREST, Texture.NEAREST );
		return tx;
	}

	//칸 하나가 혼자 쓰며 고쳐 그리는 텍스처. 다 쓰면 delete를 부른다
	static final class Own {

		private final Object key = "terrain effect own " + made++;
		final SmartTexture texture;
		final Pixmap pixmap;

		Own( int w, int h ) {
			texture = TextureCache.create( key, w, h );
			texture.filter( Texture.NEAREST, Texture.NEAREST );
			pixmap = texture.bitmap;
			pixmap.setBlending( Pixmap.Blending.None );
			clear();
		}

		void clear() {
			pixmap.setColor( 0 );
			pixmap.fill();
		}

		//Noosa 색(ARGB)으로 한 픽셀
		void put( int x, int y, int argb ) {
			pixmap.drawPixel( x, y, (argb << 8) | (argb >>> 24) );
		}

		void upload() {
			texture.bitmap( pixmap );
		}

		void delete() {
			TextureCache.remove( key );
		}
	}

	interface Distance {
		float of( TileArt.Px p, float at );
	}

	//픽셀 위를 지나가는 빛 띠. 띠 가운데에서 1, half만큼 떨어지면 0인 삼각형 밝기다.
	//띠가 step 간격의 자리마다 있을 때를 한 장씩 구워 두고, 그 사이는 이웃한 두 장을 나눠 더한다.
	//픽셀 자리가 step 간격에 맞으면 삼각형이 꺾이는 곳도 구운 자리라 나눠 더한 값이 그대로 맞는다
	static final class Band {

		private final RectF[] frames;
		private final float from, step;
		private final boolean wrap;
		final SmartTexture texture;

		//get 안에서 만든다. 그림 한 장은 TileArt.SIZE x height, 위로 above만큼 올라간 픽셀까지 담는다
		Band( ArrayList<TileArt.Px> pts, int above, int height, int count, float from, float step, boolean wrap,
			  float half, boolean colours, Distance distance ) {
			this.from = from;
			this.step = step;
			this.wrap = wrap;
			frames = new RectF[count];
			ArrayList<int[]> used = new ArrayList<>();
			for (int j = 0; j < count; j++) {
				int[] alpha = new int[pts.size()];
				boolean any = false;
				for (int i = 0; i < alpha.length; i++) {
					alpha[i] = Math.round( 255 * Math.max( 0, 1 - distance.of( pts.get( i ), from + j * step ) / half ) );
					any |= alpha[i] > 0;
				}
				used.add( any ? alpha : null );
			}
			int n = 0;
			for (int[] a : used) if (a != null) n++;
			int s = TileArt.SIZE;
			texture = texture( s, Math.max( 1, n ) * height, false );
			int row = 0;
			for (int j = 0; j < count; j++) {
				int[] alpha = used.get( j );
				if (alpha == null) continue;
				for (int i = 0; i < alpha.length; i++) {
					if (alpha[i] == 0) continue;
					TileArt.Px p = pts.get( i );
					int rgb = colours ? p.rgb() : 0xFFFFFF;
					texture.bitmap.drawPixel( p.x, row * height + p.y + above, (rgb << 8) | alpha[i] );
				}
				frames[j] = texture.uvRect( 0, row * height, s, (row + 1) * height );
				row++;
			}
		}

		//띠가 at에 있을 때. 이웃한 두 장을 a와 b가 나눠 그린다
		void show( Strip a, Strip b, float at, float gain ) {
			float x = (at - from) / step;
			int j = (int) Math.floor( x );
			float f = x - j;
			put( a, j, gain * (1 - f) );
			put( b, j + 1, gain * f );
		}

		private void put( Strip img, int j, float alpha ) {
			if (wrap) j = ((j % frames.length) + frames.length) % frames.length;
			RectF frame = j >= 0 && j < frames.length ? frames[j] : null;
			img.visible = frame != null && alpha > 0;
			if (!img.visible) return;
			if (img.shown != j) {
				img.shown = j;
				img.frame( frame );
			}
			img.alpha( alpha );
		}
	}

	//구운 그림 여러 장 중 한 장을 덧칠하는 그림
	static final class Strip extends CellEffect.Lit {

		private int shown = -1;

		Strip( SmartTexture tx ) {
			super( tx );
		}
	}
}
