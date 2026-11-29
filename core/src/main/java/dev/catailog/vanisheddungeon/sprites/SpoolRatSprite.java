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

public class SpoolRatSprite extends MobSprite {

	private static final int BODY_LEFT  = 6;
	private static final int BODY_WIDTH = 17;
	private static final int BODY_TOP   = 1;

	public SpoolRatSprite() {
		super();

		texture( Assets.Sprites.SPOOL_RAT );

		TextureFilm frames = new TextureFilm( texture, 30, 18 );

		idle = new Animation( 6, true );
		idle.frames( frames, 0, 0, 0, 0, 1, 0, 1, 0 );

		run = new Animation( 12, true );
		run.frames( frames, 2, 3, 4, 5 );

		attack = new Animation( 12, false );
		attack.frames( frames, 6, 7, 8 );

		//꼬리를 튕겨 실을 던짐
		zap = new Animation( 15, false );
		zap.frames( frames, 1, 1 );

		die = new Animation( 8, false );
		die.frames( frames, 9, 10, 11, 12, 13 );

		play( idle );
	}

	@Override
	public void onComplete( Animation anim ) {
		super.onComplete( anim );
		if (anim == zap) {
			idle();
		}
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
