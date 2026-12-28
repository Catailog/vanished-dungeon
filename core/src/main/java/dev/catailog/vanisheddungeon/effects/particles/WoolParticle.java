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
import com.watabou.utils.ColorMath;
import com.watabou.utils.Random;

public class WoolParticle extends DrawnParticle {

	public static final Emitter.Factory FACTORY = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			((WoolParticle) emitter.recycle( WoolParticle.class )).reset( x, y );
		}
	};

	public void reset( float x, float y ) {
		begin( PUFF, x, y, Random.Float( 0.6f, 1f ) );
		hardlight( ColorMath.random( 0xC8C8C0, 0xF4F4EA ) );
		scatter( 8, 30 );
		update();
	}

	@Override
	public void update() {
		super.update();
		drag( 0.05f );
		show( (int) (3 * (1 - age())) );
		am = Math.min( 1, 3 * (1 - age()) );
	}
}
