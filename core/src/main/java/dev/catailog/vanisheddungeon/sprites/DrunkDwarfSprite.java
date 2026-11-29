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

public class DrunkDwarfSprite extends MobSprite {

	private static final int BODY_LEFT  = 5;
	private static final int BODY_WIDTH = 12;
	private static final int BODY_TOP   = 7;

	//잔이 손을 떠나는 프레임에서 던지기를 끊고, 빈손을 휘두르는 프레임은 잔이 날아가는 동안 재생함
	private Animation followThrough;

	public DrunkDwarfSprite() {
		super();

		texture( Assets.Sprites.DRUNK_DWARF );

		TextureFilm frames = new TextureFilm( texture, 30, 24 );

		idle = new Animation( 4, true );
		idle.frames( frames, 0, 0, 1, 0, 0, 2 );

		run = new Animation( 8, true );
		run.frames( frames, 3, 4, 5, 6 );

		zap = new Animation( 10, false );
		zap.frames( frames, 7, 8 );

		followThrough = new Animation( 10, false );
		followThrough.frames( frames, 9 );

		die = new Animation( 8, false );
		die.frames( frames, 10, 11, 12, 13, 14 );

		attack = new Animation( 12, false );
		attack.frames( frames, 15, 16, 17 );

		play( idle );
	}

	@Override
	public void onComplete( Animation anim ) {
		super.onComplete( anim );
		if (anim == zap) {
			play( followThrough );
		} else if (anim == followThrough) {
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
