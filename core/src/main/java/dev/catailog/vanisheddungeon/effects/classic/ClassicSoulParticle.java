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

package dev.catailog.vanisheddungeon.effects.classic;

import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.Emitter.Factory;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.ColorMath;
import com.watabou.utils.Random;

public class ClassicSoulParticle extends PixelParticle.Shrinking {

	public static final Emitter.Factory FACTORY = factory( 0x88D9A0, 0xEFFFF4 );
	public static final Emitter.Factory WARDEN = factory( 0x78D2FF, 0xEBFAFF );

	private static Emitter.Factory factory( int dim, int bright ) {
		return new Factory() {
			@Override
			public void emit( Emitter emitter, int index, float x, float y ) {
				((ClassicSoulParticle)emitter.recycle( ClassicSoulParticle.class )).reset( x, y, dim, bright );
			}

			@Override
			public boolean lightMode() {
				return true;
			}
		};
	}

	private float sway;
	private float swaySpeed;
	private int dim, bright;

	public void reset( float x, float y, int dim, int bright ) {
		revive();

		this.dim = dim;
		this.bright = bright;

		this.x = x;
		this.y = y;

		speed.set( 0, Random.Float( -9, -16 ) );
		sway = Random.Float( 0, 6.28f );
		swaySpeed = Random.Float( 2f, 3.5f );

		size = 5;
		left = lifespan = Random.Float( 1.2f, 1.9f );
	}

	@Override
	public void update() {
		super.update();

		float p = left / lifespan;
		speed.x = (float)Math.sin( sway + (1 - p) * swaySpeed * 3 ) * 7f;
		color( ColorMath.interpolate( dim, bright, p ) );
		am = p > 0.85f ? (1 - p) / 0.15f : p / 0.85f;
	}
}
