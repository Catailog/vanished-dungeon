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

public class GeodeGiantSprite extends MobSprite {

	private static final int BODY_LEFT  = 8;
	private static final int BODY_WIDTH = 23;
	private static final int BODY_TOP   = 1;

	private Animation slam;

	public GeodeGiantSprite() {
		super();

		texture( Assets.Sprites.GEODE_GIANT );

		TextureFilm frames = new TextureFilm( texture, 38, 29 );

		idle = new Animation( 4, true );
		idle.frames( frames, 0, 0, 1, 0, 2, 0, 3, 0 );

		run = new Animation( 1, true );
		run.frames( frames, 0 );

		attack = new Animation( 10, false );
		attack.frames( frames, 4, 5, 6, 7 );

		zap = attack.clone();

		slam = new Animation( 10, false );
		slam.frames( frames, 4, 5, 6, 7 );

		die = new Animation( 8, false );
		die.frames( frames, 8, 9, 10, 11, 12 );

		play( idle );
	}

	public void slam() {
		play( slam );
	}

	@Override
	public void onComplete( Animation anim ) {
		if (anim == slam) {
			idle();
		} else {
			super.onComplete( anim );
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
