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

import dev.catailog.vanisheddungeon.effects.classic.ClassicFateLight;
import dev.catailog.vanisheddungeon.effects.EffectLook;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

//흘러나온 자리에서 정해진 곳으로 모여드는 빛 알갱이
public class FateLight extends DrawnParticle {

	public static Emitter.Factory factory( final PointF to, final int color ) {
		if (EffectLook.classic()) return ClassicFateLight.factory( to, color );
		return new Emitter.Factory() {
			@Override
			public void emit( Emitter emitter, int index, float x, float y ) {
				((FateLight) emitter.recycle( FateLight.class )).reset( x, y, to, color );
			}

		};
	}

	public void reset( float x, float y, PointF to, int color ) {
		begin( GLINT, x, y, Random.Float( 0.4f, 0.7f ) );
		glow( color, 0.2f );
		twinkle( 1 );
		speed.set( (to.x - x) / lifespan, (to.y - y) / lifespan );
	}

	@Override
	public void update() {
		super.update();
		twinkle( 1 );
		am = Math.min( 1, Math.min( 5 * age(), 3 * (1 - age()) ) );
	}
}
