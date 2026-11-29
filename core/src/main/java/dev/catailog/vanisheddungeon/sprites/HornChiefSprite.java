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

public class HornChiefSprite extends GnollGeomancerSprite {

	private static final int BODY_LEFT  = 5;
	private static final int BODY_WIDTH = 20;
	private static final int BODY_TOP   = 1;

	private Animation charge;

	public HornChiefSprite() {
		super( Assets.Sprites.HORN_CHIEF, 1f );
	}

	@Override
	protected void updateAnims() {
		TextureFilm frames = new TextureFilm( texture, 30, 21 );

		if (isStatue) {
			idle = new Animation( 2, true );
			idle.frames( frames, 18, 18, 19, 19 );

			run = new Animation( 1, true );
			run.frames( frames, 18 );

			attack = new Animation( 8, false );
			attack.frames( frames, 20, 18 );
		} else {
			idle = new Animation( 4, true );
			idle.frames( frames, 0, 0, 1, 0, 2, 0, 3, 0 );

			run = new Animation( 10, true );
			run.frames( frames, 4, 5, 6, 7 );

			attack = new Animation( 10, false );
			attack.frames( frames, 8, 9, 10 );
		}

		zap = attack.clone();

		charge = new Animation( 8, true );
		charge.frames( frames, 11, 12 );

		die = new Animation( 10, false );
		die.frames( frames, 13, 14, 15, 16, 17 );

		play( idle );
	}

	public void charge() {
		play( charge );
	}

	public void showShell() {
		isStatue = true;
		updateAnims();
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
