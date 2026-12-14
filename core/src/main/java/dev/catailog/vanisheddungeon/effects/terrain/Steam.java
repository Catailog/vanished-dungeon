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

import com.badlogic.gdx.graphics.Pixmap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Texture;
import com.watabou.noosa.Game;

//몹에 가리지 않도록 장애물 층에 그린다
public class Steam extends CellEffect {

	private static final float PUFF_EVERY = 1f;
	private static final float PUFF_LIFE = 1.6f;
	private static final float RISE = 9f;
	private static final float DRIFT = 3f;
	private static final float BRIGHTNESS = 0.8f;
	private static final int STEAM = 0xDCDCDC;

	private static final Beats BEATS = Beats.of( "steam", 0.5f * PUFF_EVERY, 1.5f * PUFF_EVERY, 0, 3 );

	private final int x0, y0, x1, y1;
	private final Beats.Track beats = BEATS.track();

	//칸 안 (x0, y0)-(x1, y1) 사이에서 오른다
	public Steam( int pos, int x0, int y0, int x1, int y1 ) {
		super( pos );
		this.x0 = x0;
		this.y0 = y0;
		this.x1 = x1;
		this.y1 = y1;
	}

	@Override
	protected void tick( float dt ) {
		beats.advance( dt );
		for (int e; (e = beats.poll()) >= 0; ) {
			((Puff) recycle( Puff.class )).reset( left + x0 + beats.index( e, 0, x1 - x0 ), top + y0 + beats.index( e, 1, y1 - y0 ),
					DRIFT * (2 * beats.value( e, 2 ) - 1) );
		}
	}

	//김 한 덩이: 가운데 2x2는 진하게, 둘레 네 점은 절반 밝기로 한 장에 그린다
	public static class Puff extends Lit {

		private static final Object CACHE_KEY = Puff.class;
		private static final int[][] CORE = {{0, 0}, {1, 0}, {0, 1}, {1, 1}};
		private static final int[][] RIM = {{0, -1}, {2, 0}, {-1, 1}, {1, 2}};

		private float fromX, fromY, drift, age;

		public Puff() {
			super( texture() );
			color( STEAM );
		}

		private static SmartTexture texture() {
			if (!TextureCache.contains( CACHE_KEY )) {
				SmartTexture tx = TextureCache.create( CACHE_KEY, 4, 4 );
				Pixmap pm = tx.bitmap;
				pm.setBlending( Pixmap.Blending.None );
				pm.setColor( 0 );
				pm.fill();
				for (int[] p : CORE) pm.drawPixel( p[0] + 1, p[1] + 1, 0xFFFFFFFF );
				for (int[] p : RIM) pm.drawPixel( p[0] + 1, p[1] + 1, 0xFFFFFF80 );
				tx.filter( Texture.NEAREST, Texture.NEAREST );
			}
			return TextureCache.get( CACHE_KEY );
		}

		public void reset( float x, float y, float drift ) {
			revive();
			fromX = x;
			fromY = y;
			this.drift = drift;
			age = 0;
			place( 0 );
		}

		private void place( float a ) {
			x = Math.round( fromX + drift * age ) - 1;
			y = Math.round( fromY - RISE * age ) - 1;
			alpha( a );
		}

		@Override
		public void update() {
			super.update();
			if ((age += Game.elapsed) >= PUFF_LIFE) {
				kill();
				return;
			}
			float a = age < 0.2f ? age / 0.2f : 1 - (age - 0.2f) / (PUFF_LIFE - 0.2f);
			place( a * BRIGHTNESS );
		}
	}
}
