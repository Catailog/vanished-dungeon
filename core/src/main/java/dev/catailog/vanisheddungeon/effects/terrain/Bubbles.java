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

import java.util.ArrayList;

//연금솥 수면에서 거품이 올라와 터진다
public class Bubbles extends CellEffect {

	private static final float EVERY = 0.45f;
	private static final float LIFE = 0.7f;
	private static final float RISE = 4f;
	private static final int COLOR = 0xE6F4FF;

	//새 소식 연금솥 아이콘도 같은 박자로 거품을 올린다
	public static final Beats BEATS = Beats.of( "bubbles", 0.5f * EVERY, 1.5f * EVERY, 0, 1 );

	private final ArrayList<TileArt.Px> surface;
	private final Beats.Track beats = BEATS.track();

	public Bubbles( int pos, ArrayList<TileArt.Px> surface ) {
		super( pos );
		this.surface = surface;
	}

	@Override
	protected void tick( float dt ) {
		beats.advance( dt );
		for (int e; (e = beats.poll()) >= 0; ) {
			TileArt.Px p = surface.get( beats.index( e, 0, surface.size() ) );
			((Bubble) recycle( Bubble.class )).reset( left + p.x, top + p.y );
		}
	}

	//떠오르는 동안은 한 점, 마지막에 십자로 퍼지며 터진다. 두 모양을 한 그림의 두 칸으로 둔다
	public static class Bubble extends Lit {

		private static final Object CACHE_KEY = Bubble.class;

		private float fromX, fromY, age;
		private boolean popped;

		public Bubble() {
			super( texture() );
			color( COLOR );
			frame( 0, 0, 3, 3 );
		}

		private static SmartTexture texture() {
			if (!TextureCache.contains( CACHE_KEY )) {
				SmartTexture tx = TextureCache.create( CACHE_KEY, 3, 6 );
				Pixmap pm = tx.bitmap;
				pm.setBlending( Pixmap.Blending.None );
				pm.setColor( 0 );
				pm.fill();
				pm.drawPixel( 1, 1, 0xFFFFFFFF );
				int[][] at = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
				for (int[] p : at) pm.drawPixel( 1 + p[0], 4 + p[1], 0xFFFFFFFF );
				tx.filter( Texture.NEAREST, Texture.NEAREST );
			}
			return TextureCache.get( CACHE_KEY );
		}

		public void reset( float x, float y ) {
			revive();
			fromX = x;
			fromY = y;
			age = 0;
			update();
		}

		@Override
		public void update() {
			super.update();
			if ((age += Game.elapsed) >= LIFE) {
				kill();
				return;
			}
			float u = age / LIFE;
			boolean pop = u > 0.8f;
			if (pop != popped) {
				popped = pop;
				frame( 0, pop ? 3 : 0, 3, 3 );
			}
			x = fromX - 1;
			y = Math.round( fromY - RISE * u ) - 1;
			alpha( pop ? 0.5f * (1 - (u - 0.8f) / 0.2f) : 0.7f );
		}
	}
}
