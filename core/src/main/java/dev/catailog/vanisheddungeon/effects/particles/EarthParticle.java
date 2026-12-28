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

package dev.catailog.vanisheddungeon.effects.particles;

import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Random;

public class EarthParticle extends DrawnParticle {

	private static final int DUST = 0x786042;
	private boolean clod;

	public static final Emitter.Factory FACTORY = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			((EarthParticle) emitter.recycle( EarthParticle.class )).reset( index % 3 != 0, x, y, 70 );
		}
	};

	public static final Emitter.Factory SMALL = small();
	//개미귀신이 헤집은 흙. 예전에는 돌이 튀었음
	public static final Emitter.Factory GRIT = small();

	private static Emitter.Factory small() {
		return new Emitter.Factory() {
			@Override
			public void emit( Emitter emitter, int index, float x, float y ) {
				((EarthParticle) emitter.recycle( EarthParticle.class )).reset( index % 4 != 0, x, y, 40 );
			}
		};
	}

	public static final Emitter.Factory FALLING = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			((EarthParticle) emitter.recycle( EarthParticle.class )).resetFalling( x, y );
		}
	};

	//흙덩이나 흙먼지가 사방으로 흩어짐
	public void reset( boolean clod, float x, float y, float fast ) {
		this.clod = clod;
		begin( clod ? CLOD : PUFF, x, y, Random.Float( 0.5f, 0.8f ) );
		scatter( clod ? fast / 2 : fast / 6, clod ? fast : fast / 3 );
		if (clod) show( Random.Int( FRAMES ) );
		else {
			hardlight( DUST );
			showAge();
		}
	}

	public void resetFalling( float x, float y ) {
		reset( true, x, y, 1 );
		left = lifespan = 1f;
		acc.y = 30;
		speed.set( 0, -5 );
	}

	@Override
	public void update() {
		super.update();
		if (acc.y == 0) drag( 0.03f );
		if (!clod) showAge();
		am = (clod ? 1 : 0.7f) * Math.min( 1, 3 * (1 - age()) );
	}
}
