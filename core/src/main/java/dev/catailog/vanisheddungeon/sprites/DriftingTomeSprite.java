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

public class DriftingTomeSprite extends MobSprite {

	private static final int BODY_LEFT  = 6;
	private static final int BODY_WIDTH = 12;
	private static final int BODY_TOP   = 5;

	public DriftingTomeSprite() {
		super();

		texture( Assets.Sprites.DRIFTING_TOME );

		TextureFilm frames = new TextureFilm( texture, 24, 22 );

		idle = new Animation( 6, true );
		idle.frames( frames, 0, 0, 0, 1, 0, 1, 0, 0 );

		run = new Animation( 10, true );
		run.frames( frames, 2, 3, 4, 5 );

		attack = new Animation( 12, false );
		attack.frames( frames, 6, 7, 8 );

		die = new Animation( 8, false );
		die.frames( frames, 9, 10, 11, 12, 13 );

		play( idle );
	}

	@Override
	protected float bodyLeft() {
		return BODY_LEFT;
	}

	@Override
	public float bodyY() {
		return y + BODY_TOP;
	}

	@Override
	public float bodyWidth() {
		return BODY_WIDTH;
	}

	@Override
	public int blood() {
		return 0xFFd8c8a0;
	}
}
