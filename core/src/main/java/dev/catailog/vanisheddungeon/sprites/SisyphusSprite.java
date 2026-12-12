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

public class SisyphusSprite extends MobSprite {

	private static final int FRAME_SIZE = 16;

	private final Animation push;
	private final Animation brace;

	public SisyphusSprite() {
		super();

		texture( Assets.Sprites.SISYPHUS );
		TextureFilm frames = new TextureFilm( texture, FRAME_SIZE, FRAME_SIZE );

		idle = new Animation( 2, true );
		idle.frames( frames, 20, 20, 20, 21 );

		run = new Animation( 10, true );
		run.frames( frames, 2, 3, 4, 5 );

		attack = idle.clone();

		push = new Animation( 10, false );
		push.frames( frames, 16, 17, 18, 19 );

		brace = new Animation( 3, true );
		brace.frames( frames, 20, 21 );

		die = new Animation( 10, false );
		die.frames( frames, 11, 12, 13, 14 );

		play( idle );
	}

	public void push() {
		play( push );
	}

	@Override
	public void onComplete( Animation anim ) {
		super.onComplete( anim );
		if (anim == push) idle();
	}

	public void brace() {
		play( brace );
	}
}
