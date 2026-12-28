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

public class RainbowParticle extends DrawnParticle {

	private static final int[] COLORS = { 0xFF5A5A, 0xFFC846, 0x6EE664, 0x5ABEFF, 0xC878FF };

	public static final Emitter.Factory BURST = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			((RainbowParticle) emitter.recycle( RainbowParticle.class )).resetBurst( x, y );
		}
	};

	public void reset( float x, float y ) {
		begin( GLINT, x, y, 0.6f );
		glow( COLORS[Random.Int( COLORS.length )], 0.2f );
		scatter( 0, 8 );
		twinkle( 2 );
	}

	public void resetBurst( float x, float y ) {
		reset( x, y );
		scatter( 25, 60 );
	}

	@Override
	public void update() {
		super.update();
		drag( 0.05f );
		twinkle( 2 );
	}
}
