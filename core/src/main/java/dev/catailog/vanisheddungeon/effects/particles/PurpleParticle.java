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

public class PurpleParticle extends DrawnParticle {

	public static final Emitter.Factory BURST = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			((PurpleParticle) emitter.recycle( PurpleParticle.class )).resetBurst( x, y );
		}
	};

	public void resetBurst( float x, float y ) {
		begin( GLINT, x, y, 0.6f );
		glow( 0xE23CE2, 0.25f );
		scatter( 25, 60 );
		twinkle( 2 );
	}

	@Override
	public void update() {
		super.update();
		drag( 0.05f );
		twinkle( 2 );
	}
}
