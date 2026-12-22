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

public class AbominationSprite extends MobSprite {

	//팔을 치켜드는 공격 때문에 프레임이 몸보다 훨씬 넓다. 체력바와 효과는 혹, 몸, 다리만 따른다
	private static final int BODY_LEFT  = 17;
	private static final int BODY_WIDTH = 17;
	private static final int BODY_TOP   = 7;

	private static final int GRASP_WIDTH = 23;

	public AbominationSprite() {
		super();

		texture( Assets.Sprites.ABOMINATION );

		TextureFilm frames = new TextureFilm( texture, 50, 27 );

		idle = new Animation( 3, true );
		idle.frames( frames, 0, 0, 0, 1, 1, 0, 1, 1 );

		run = new Animation( 10, true );
		run.frames( frames, 2, 3, 4, 5 );

		attack = new Animation( 10, false );
		attack.frames( frames, 6, 7, 8, 9 );

		die = new Animation( 8, false );
		die.frames( frames, 10, 11, 12, 13, 14 );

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

	//속박은 몸통에서 뺀 큰 팔까지 함께 묶음
	@Override
	public float graspX() {
		return x + (flipHorizontal ? width() - BODY_LEFT - GRASP_WIDTH : BODY_LEFT);
	}

	@Override
	public float graspWidth() {
		return GRASP_WIDTH;
	}
}
