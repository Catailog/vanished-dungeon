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

public class SnowParticle extends DrawnParticle {

	private float sway;
	private boolean flake;

	public static final Emitter.Factory FACTORY = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			((SnowParticle) emitter.recycle( SnowParticle.class )).reset( x, y );
		}
	};

	public void reset( float x, float y ) {
		begin( FROST, x, y - 5, 1.1f );
		speed.y = 10;
		sway = Random.Float( PointF.PI2 );
		flake = Random.Int( 2 ) == 0;
		show( 2 + Random.Int( 2 ) );
		update();
	}

	@Override
	public void update() {
		speed.x = 6 * (float) Math.cos( left * 4 + sway );
		super.update();
		if (flake) show( (int) (left * 5) % 2 );
		am = Math.max( 0, Math.min( 1, 3 * Math.min( age(), 1 - age() ) ) );
	}
}
