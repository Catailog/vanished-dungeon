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
import dev.catailog.vanisheddungeon.actors.mobs.DevouredKing;
import com.watabou.noosa.TextureFilm;

public class DevouredKingSprite extends MobSprite {

	private static final int FRAME_WIDTH  = 36;
	private static final int FRAME_HEIGHT = 28;

	private static final int BODY_LEFT  = 8;
	private static final int BODY_WIDTH = 20;
	private static final int BODY_TOP   = 5;

	private static final int NONE = 0, KING = 1, YOG = 2, BOTH = KING | YOG;

	//자세에 들어가는 동작과 그 뒤 멈춰 있는 동작
	private final Animation[] enter = new Animation[BOTH + 1];
	private final Animation[] hold  = new Animation[BOTH + 1];

	private int shown = NONE;

	public DevouredKingSprite() {
		super();

		texture( Assets.Sprites.DEVOURED_KING );

		TextureFilm frames = new TextureFilm( texture, FRAME_WIDTH, FRAME_HEIGHT );

		idle = new Animation( 12, true );
		idle.frames( frames, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 2, 2 );

		run = new Animation( 12, true );
		run.frames( frames, 3, 4, 5, 6, 7, 8 );

		attack = new Animation( 12, false );
		attack.frames( frames, 9, 10, 11, 12 );

		die = new Animation( 8, false );
		die.frames( frames, 27, 28, 29, 30, 31 );

		pose( KING, frames, 13, 14, 15 );
		pose( YOG,  frames, 16, 17, 18 );
		pose( BOTH, frames, 19, 20, 21 );

		play( idle );
	}

	private void pose( int which, TextureFilm frames, int first, int second, int third ) {
		enter[which] = new Animation( 8, false );
		enter[which].frames( frames, first, second, third );
		hold[which] = new Animation( 3, true );
		hold[which].frames( frames, third, second );
	}

	private int wanted() {
		if (!(ch instanceof DevouredKing) || !ch.isAlive()) return NONE;
		DevouredKing king = (DevouredKing) ch;
		return (king.commands( false ) ? KING : NONE) | (king.commands( true ) ? YOG : NONE);
	}

	@Override
	public void update() {
		super.update();
		if (isMoving || curAnim == null || !curAnim.looped && !finished) return;

		int now = wanted();
		if (now == shown) {
			if (now != NONE) play( hold[now] );
			return;
		}
		shown = now;
		if (now == NONE) idle();
		else             play( enter[now] );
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
