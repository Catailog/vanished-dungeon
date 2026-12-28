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
import dev.catailog.vanisheddungeon.Dungeon;

public class LeafParticle extends DrawnParticle {

	public static int color1;
	public static int color2;

	private float turn;

	public static final Emitter.Factory GENERAL = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			((LeafParticle) emitter.recycle( LeafParticle.class )).reset( x, y, ColorMath.random( 0x347018, 0x88CC44 ) );
		}
	};

	public static final Emitter.Factory LEVEL_SPECIFIC = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			((LeafParticle) emitter.recycle( LeafParticle.class )).reset( x, y, Dungeon.level.leafColor() );
		}
	};

	public void reset( float x, float y, int color ) {
		begin( LEAF, x, y, 1.2f );
		glow( color, 0.2f );
		scatter( 12, 36 );
		turn = Random.Float( FRAMES );
		update();
	}

	//흩날리며 팔랑거림
	@Override
	public void update() {
		super.update();
		drag( 0.1f );
		show( (int) (turn + left * 7) % FRAMES );
		am = Math.min( 1, 4 * (1 - age()) );
	}
}
