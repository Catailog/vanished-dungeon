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

public class SoulParticle extends DrawnParticle {

	public static final Emitter.Factory FACTORY = factory( 0xC4F2D2 );
	//감옥 간수장의 색
	public static final Emitter.Factory WARDEN = factory( 0xB4E6FF );

	private static Emitter.Factory factory( int color ) {
		return new Emitter.Factory() {
			@Override
			public void emit( Emitter emitter, int index, float x, float y ) {
				((SoulParticle) emitter.recycle( SoulParticle.class )).reset( x, y, color );
			}
		};
	}

	private float sway;
	private float swaySpeed;

	public void reset( float x, float y, int color ) {
		begin( SOUL, x, y, Random.Float( 1f, 1.6f ) );
		hardlight( color );
		speed.y = -Random.Float( 12, 20 );
		sway = Random.Float( PointF.PI2 );
		swaySpeed = Random.Float( 3, 5 );
		update();
	}

	@Override
	public void update() {
		speed.x = 5 * (float) Math.sin( sway + age() * swaySpeed );
		super.update();
		showAge();
		am = Math.max( 0, Math.min( 1, Math.min( 5 * age(), 2.5f * (1 - age()) ) ) );
	}
}
