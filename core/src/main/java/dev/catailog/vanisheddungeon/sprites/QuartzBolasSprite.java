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
import dev.catailog.vanisheddungeon.actors.mobs.QuartzBolas;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Callback;

public class QuartzBolasSprite extends MobSprite {

	private int cellToAttack;

	public QuartzBolasSprite() {
		super();

		texture( Assets.Sprites.QUARTZ_BOLAS );

		TextureFilm frames = new TextureFilm( texture, 16, 16 );

		idle = new Animation( 6, true );
		idle.frames( frames, 0, 0, 0, 0, 0, 0, 1, 2, 3 );

		run = new Animation( 12, true );
		run.frames( frames, 4, 5, 6, 7 );

		attack = new Animation( 12, false );
		attack.frames( frames, 8, 9, 10 );

		zap = attack.clone();

		die = new Animation( 10, false );
		die.frames( frames, 11, 12, 13, 14 );

		play( idle );
	}

	@Override
	public void attack( int cell ) {
		if (ch instanceof QuartzBolas && ((QuartzBolas) ch).throwsAt( cell )) {

			cellToAttack = cell;
			zap( cell );

		} else {

			super.attack( cell );

		}
	}

	@Override
	public void onComplete( Animation anim ) {
		if (anim == zap) {
			idle();

			QuartzBallSprite.fromChar( parent, this, cellToAttack, new Callback() {
				@Override
				public void call() {
					ch.onAttackComplete();
				}
			} );
		} else {
			super.onComplete( anim );
		}
	}
}
