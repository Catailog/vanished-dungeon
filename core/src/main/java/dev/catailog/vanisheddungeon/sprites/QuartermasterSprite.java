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

public class QuartermasterSprite extends MobSprite {

	private static final int BODY_LEFT  = 8;
	private static final int BODY_WIDTH = 12;
	private static final int BODY_TOP   = 3;

	//패딩된 시트의 폭(512)에 프레임이 몇 칸 들어가는지. 프레임 번호는 이 칸 수로 줄을 바꿈
	private static final int FILM_COLUMNS = 18;

	public QuartermasterSprite() {
		super();

		texture( Assets.Sprites.QUARTERMASTER );

		TextureFilm frames = new TextureFilm( texture, 28, 18 );

		int c = texOffset();

		idle = new Animation( 3, true );
		idle.frames( frames, c, c, c, c, c + 1, c + 1, c + 1, c );

		run = new Animation( 10, true );
		run.frames( frames, c + 2, c + 3, c + 4, c + 5 );

		attack = new Animation( 10, false );
		attack.frames( frames, c + 6, c + 7, c + 8 );

		die = new Animation( 8, false );
		die.frames( frames, c + 9, c + 10, c + 11, c + 12, c + 13 );

		play( idle );
	}

	protected int texOffset() {
		return 0;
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

	public static class Head extends QuartermasterSprite {
		@Override
		protected int texOffset() {
			return FILM_COLUMNS;
		}
	}
}
