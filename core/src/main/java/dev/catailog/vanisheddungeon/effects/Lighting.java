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

package dev.catailog.vanisheddungeon.effects;

import com.badlogic.gdx.graphics.Pixmap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Blending;
import com.watabou.glwrap.Texture;
import com.watabou.noosa.Image;

public final class Lighting {

	private Lighting() {}

	//구워 둔 텍스처를 덧칠하는 그림
	public static class Lit extends Image {

		public Lit( SmartTexture tx ) {
			super( tx );
		}

		@Override
		public void draw() {
			beginLight();
			super.draw();
			endLight();
		}

		//여러 그림을 이어 그릴 때 섞기 전환을 줄이려고 덮어쓴다
		protected void beginLight() {
			Blending.setLightMode();
		}

		protected void endLight() {
			Blending.setNormalMode();
		}
	}

	//가운데서 (1 - d)^2로 옅어지는 둥근 빛
	public static class Light extends Lit {

		private static final Object CACHE_KEY = Light.class;
		private static final int R = 32;

		public Light( float radius, int color ) {
			super( texture() );
			hardlight( color );
			scale.set( radius / R );
			alpha( 0 );
		}

		private static SmartTexture texture() {
			if (!TextureCache.contains( CACHE_KEY )) {
				SmartTexture tx = TextureCache.create( CACHE_KEY, 2 * R, 2 * R );
				Pixmap pm = tx.bitmap;
				pm.setBlending( Pixmap.Blending.None );
				for (int y = 0; y < 2 * R; y++) {
					for (int x = 0; x < 2 * R; x++) {
						float d = (float) Math.hypot( x + 0.5f - R, y + 0.5f - R ) / R;
						int a = d < 1 ? Math.round( 255 * (1 - d) * (1 - d) ) : 0;
						pm.drawPixel( x, y, 0xFFFFFF00 | a );
					}
				}
				tx.filter( Texture.LINEAR, Texture.LINEAR );
			}
			return TextureCache.get( CACHE_KEY );
		}

		public Light point( float x, float y ) {
			this.x = x - width() / 2f;
			this.y = y - height() / 2f;
			return this;
		}
	}
}
