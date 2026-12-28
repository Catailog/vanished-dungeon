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

public class CorrosionParticle extends DropParticle {

	private static final int COLOR = 0xF08A32;

	public static final Emitter.Factory MISSILE = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			((CorrosionParticle) emitter.recycle( CorrosionParticle.class )).resetMissile( x, y );
		}
	};

	public static final Emitter.Factory SPLASH = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			((CorrosionParticle) emitter.recycle( CorrosionParticle.class )).resetSplash( x, y );
		}
	};

	public void resetMissile( float x, float y ) {
		spill( COLOR, x, y, 0.6f );
		scatter( 0, 10 );
	}

	public void resetSplash( float x, float y ) {
		splash( COLOR, x, y, 0, PointF.PI2, 25, 60 );
	}
}
