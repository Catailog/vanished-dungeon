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
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

public class SmokeParticle extends DrawnParticle {

	static final int COLOR = 0x3E3B40;

	public static final Emitter.Factory FACTORY = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			((SmokeParticle) emitter.recycle( SmokeParticle.class )).reset( x, y );
		}
	};

	public static final Emitter.Factory SPEW = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			((SmokeParticle) emitter.recycle( SmokeParticle.class )).resetSpew( x, y );
		}
	};

	public void reset( float x, float y ) {
		begin( PUFF, x, y, Random.Float( 0.7f, 1.1f ) );
		hardlight( COLOR );
		speed.set( Random.Float( -7, 7 ), Random.Float( -12, 2 ) );
		update();
	}

	public void resetSpew( float x, float y ) {
		reset( x, y );
		acc.set( -40, 40 );
		speed.polar( Random.Float( PointF.PI * 1.7f, PointF.PI * 1.8f ), Random.Float( 30, 60 ) );
	}

	@Override
	public void update() {
		super.update();
		showAge();
		am = 0.8f * Math.min( 1, 2 * (1 - age()) );
	}
}
