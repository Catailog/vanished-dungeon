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
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.mobs.BottleCrab;
import com.watabou.noosa.TextureFilm;

public class BottleCrabSprite extends MobSprite {

	private static final int BODY_LEFT  = 3;
	private static final int BODY_WIDTH = 23;
	private static final int BODY_TOP   = 8;

	//시트는 물약 색마다 한 줄이고, 희귀 변종의 줄이 그 뒤에 같은 순서로 이어짐. 빈 병 두 줄(일반, 희귀 변종)이 맨 뒤
	public static final int COLORS = 12;
	public static final int EMPTY_ROW = 2 * COLORS;
	//패딩된 시트의 폭(512)에 프레임이 몇 칸 들어가는지. 프레임 번호는 이 칸 수로 줄을 바꿈
	private static final int FILM_COLUMNS = 17;
	private static final int AMBER_ROW = 1;

	private final TextureFilm frames;

	public BottleCrabSprite() {
		super();

		texture( Assets.Sprites.BOTTLE_CRAB );
		frames = new TextureFilm( texture, 30, 24 );

		useRow( defaultRow() );
		play( idle );
	}

	protected int defaultRow() {
		return AMBER_ROW;
	}

	public void useRow( int row ) {
		int c = row * FILM_COLUMNS;

		idle = new Animation( 6, true );
		idle.frames( frames, c, c, c, c, c + 1, c + 2, c, c );

		run = new Animation( 10, true );
		run.frames( frames, c + 3, c + 4, c + 5, c + 6 );

		attack = new Animation( 12, false );
		attack.frames( frames, c + 7, c + 8, c + 9 );

		die = new Animation( 7, false );
		die.frames( frames, c + 10, c + 11, c + 12, c + 13, c + 14, c + 15 );
	}

	@Override
	public void link( Char ch ) {
		super.link( ch );
		if (ch instanceof BottleCrab) {
			useRow( ((BottleCrab) ch).spriteRow() );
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

	public static class Exotic extends BottleCrabSprite {
		@Override
		protected int defaultRow() {
			return COLORS + super.defaultRow();
		}
	}
}
