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
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class Glints extends CellEffect {

	private final ArrayList<TileArt.Px> spots;
	private final float strength;
	private final Beats.Track beats;

	public Glints( int pos, ArrayList<TileArt.Px> spots, float interval, float strength ) {
		super( pos );
		this.spots = spots;
		this.strength = strength;
		beats = Beats.of( "glints", 0, 2 * interval, 0, 1 ).track();
	}

	@Override
	protected void tick( float dt ) {
		beats.advance( dt );
		for (int e; (e = beats.poll()) >= 0; ) {
			TileArt.Px p = spots.get( beats.index( e, 0, spots.size() ) );
			((Glint) recycle( Glint.class )).reset( left + p.x, top + p.y, strength );
		}
	}

	public static class Glint extends Image implements Additive {

		private static final Object CACHE_KEY = Glint.class;
		private static final float LIFE = 0.5f;
		private static final float PEAK = 0.225f;

		private float age;
		private float strength;

		public Glint() {
			super( texture() );
		}

		private static SmartTexture texture() {
			if (!TextureCache.contains( CACHE_KEY )) {
				Pixmap pm = TextureCache.create( CACHE_KEY, 3, 3 ).bitmap;
				pm.setBlending( Pixmap.Blending.None );
				pm.setColor( 0 );
				pm.fill();
				int arm = 0x79798CFF;
				pm.drawPixel( 1, 0, arm );
				pm.drawPixel( 0, 1, arm );
				pm.drawPixel( 2, 1, arm );
				pm.drawPixel( 1, 2, arm );
				pm.drawPixel( 1, 1, 0xFFFFFFFF );
			}
			return TextureCache.get( CACHE_KEY );
		}

		public void reset( float x, float y, float strength ) {
			revive();
			this.x = x - 1;
			this.y = y - 1;
			this.strength = strength;
			age = 0;
			alpha( 0 );
		}

		@Override
		public void update() {
			super.update();
			if ((age += Game.elapsed) >= LIFE) {
				kill();
				return;
			}
			alpha( strength * Math.max( 0, 1 - Math.abs( age - PEAK ) / (LIFE - PEAK) ) );
		}

		@Override
		public void draw() {
			lightMode();
			super.draw();
			afterLight();
		}
	}
}
