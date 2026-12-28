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
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

//흘러나온 자리에서 정해진 곳으로 모여드는 빛 알갱이
public class ClassicFateLight extends PixelParticle {

	public static Emitter.Factory factory( final PointF to, final int color ) {
		return new Emitter.Factory() {
			@Override
			public void emit( Emitter emitter, int index, float x, float y ) {
				((ClassicFateLight) emitter.recycle( ClassicFateLight.class )).reset( x, y, to, color );
			}

			@Override
			public boolean lightMode() {
				return true;
			}
		};
	}

	public void reset( float x, float y, PointF to, int color ) {
		reset( x, y, color, 1, Random.Float( 0.4f, 0.7f ) );
		speed.set( (to.x - x) / lifespan, (to.y - y) / lifespan );
	}

	@Override
	public void update() {
		super.update();
		float p = left / lifespan;
		am = p > 0.8f ? (1 - p) * 5 : 1;
		size( 1 + 2 * p );
	}
}
