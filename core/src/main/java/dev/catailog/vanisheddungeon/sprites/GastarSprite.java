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
import com.watabou.noosa.Game;
import com.watabou.noosa.TextureFilm;

public class GastarSprite extends MobSprite {

	private static final float FLASH_CYCLE = 0.3f;

	private boolean primed = false;

	public GastarSprite() {
		this( Assets.Sprites.GASTAR );
	}

	protected GastarSprite( String textureFile ) {
		super();

		texture( textureFile );

		TextureFilm frames = new TextureFilm( texture, 16, 16 );

		idle = new Animation( 6, true );
		idle.frames( frames, 0, 0, 0, 0, 0, 0, 0, 0, 1, 2, 3, 4, 5, 6 );

		run = new Animation( 10, true );
		run.frames( frames, 7, 8, 9, 8 );

		attack = new Animation( 10, false );
		attack.frames( frames, 10, 11, 12 );

		die = new Animation( 10, false );
		die.frames( frames, 13, 14, 15, 16 );

		play( idle );
	}

	public void prime() {
		primed = true;
	}

	@Override
	public void die() {
		primed = false;
		resetColor();
		super.die();
	}

	@Override
	public void update() {
		super.update();
		if (primed) {
			float phase = (Game.timeTotal % FLASH_CYCLE) / FLASH_CYCLE;
			float strength = phase < 0.5f ? phase * 2f : (1f - phase) * 2f;
			tint( 0xFFFFFF, strength * 0.85f );
		}
	}
}
