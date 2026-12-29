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
import com.watabou.noosa.TextureFilm;

public class PirateSailorSprite extends MobSprite {

	private static final int BODY_LEFT = 2;
	private static final int BODY_WIDTH = 12;

	public PirateSailorSprite() {
		super();

		texture( Assets.Sprites.PIRATE_SAILOR );
		TextureFilm film = new TextureFilm( texture, 16, 16 );

		idle = new Animation( 2, true );
		idle.frames( film, 0, 0, 0, 0, 1, 1, 0, 0, 0 );

		run = new Animation( 20, true );
		run.frames( film, 2, 3, 4, 5, 6, 7 );

		attack = new Animation( 15, false );
		attack.frames( film, 8, 9, 10, 0 );

		die = new Animation( 10, false );
		die.frames( film, 11, 12, 13, 14 );

		play( idle );
	}

	@Override
	protected float bodyLeft() {
		return BODY_LEFT;
	}

	@Override
	public float bodyWidth() {
		return BODY_WIDTH;
	}
}
