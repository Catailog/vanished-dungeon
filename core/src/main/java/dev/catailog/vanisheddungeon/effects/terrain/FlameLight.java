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

package dev.catailog.vanisheddungeon.effects.terrain;

import com.watabou.utils.Random;

public class FlameLight extends CellEffect {

	private final Light light;

	public FlameLight( int pos, float x, float y, float radius, int color ) {
		super( pos );
		light = addLight( radius, color );
		light.point( left + x, top + y );
		time = Random.Float( 10 );
		tick( 0 );
	}

	@Override
	protected void tick( float dt ) {
		light.alpha( 0.3f + 0.06f * (float) Math.sin( time * 7 ) + 0.04f * (float) Math.sin( time * 11.9f ) );
	}
}
