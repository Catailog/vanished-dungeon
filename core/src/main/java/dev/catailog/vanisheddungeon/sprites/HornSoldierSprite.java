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

public class HornSoldierSprite extends MobSprite {

	private static final int BODY_LEFT  = 13;
	private static final int BODY_WIDTH = 10;
	private static final int BODY_TOP   = 3;

	private Animation charge;

	public HornSoldierSprite() {
		super();

		texture( Assets.Sprites.HORN_SOLDIER );

		TextureFilm frames = new TextureFilm( texture, 36, 16 );

		idle = new Animation( 3, true );
		idle.frames( frames, 0, 0, 0, 1, 1, 1 );

		run = new Animation( 10, true );
		run.frames( frames, 2, 3, 4, 5 );

		attack = new Animation( 10, false );
		attack.frames( frames, 6, 7, 8 );

		zap = attack.clone();

		die = new Animation( 10, false );
		die.frames( frames, 9, 10, 11, 12, 13 );

		charge = new Animation( 1, true );
		charge.frames( frames, 14 );

		play( idle );
	}

	public void charge() {
		play( charge );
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
}
