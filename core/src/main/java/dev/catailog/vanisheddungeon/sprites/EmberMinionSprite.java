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

package dev.catailog.vanisheddungeon.sprites;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.effects.particles.FlameParticle;
import com.watabou.noosa.TextureFilm;

public class EmberMinionSprite extends MobSprite {

	public EmberMinionSprite() {
		this( Assets.Sprites.EMBER_MINION );
	}

	protected EmberMinionSprite( String asset ) {
		super();

		texture( asset );

		TextureFilm frames = new TextureFilm( texture, 16, 16 );

		idle = new Animation( 3, true );
		idle.frames( frames, 0, 0, 0, 1 );

		run = new Animation( 10, true );
		run.frames( frames, 2, 3, 4 );

		attack = new Animation( 12, false );
		attack.frames( frames, 5, 6, 7 );

		die = new Animation( 10, false );
		die.frames( frames, 8, 9, 10, 11 );

		play( idle );
	}

	@Override
	public void die() {
		super.die();
		if (Dungeon.level.heroFOV[ch.pos]) {
			emitter().burst( FlameParticle.FACTORY, 6 );
		}
	}

	@Override
	public int blood() {
		return 0xFF3b3333;
	}
}
