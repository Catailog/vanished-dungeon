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
import dev.catailog.vanisheddungeon.effects.Speck;
import com.watabou.noosa.TextureFilm;

public class ArenaDoorkeeperSprite extends MobSprite {

	private Animation talk;

	public ArenaDoorkeeperSprite() {
		super();

		texture( Assets.Sprites.ARENA_DOORKEEPER );

		TextureFilm frames = new TextureFilm( texture, 12, 14 );

		idle = new Animation( 5, true );
		idle.frames( frames, 0, 0, 1, 1, 0, 0, 2, 0 );

		run = new Animation( 5, true );
		run.frames( frames, 0 );

		die = new Animation( 5, false );
		die.frames( frames, 0 );

		talk = new Animation( 2, false );
		talk.frames( frames, 3 );

		play( idle );
	}

	public void talk() {
		play( talk );
	}

	@Override
	public void onComplete( Animation anim ) {
		if (anim == talk) {
			idle();
		} else if (anim == die) {
			emitter().burst( Speck.factory( Speck.WOOL ), 8 );
			killAndErase();
		} else {
			super.onComplete( anim );
		}
	}
}
