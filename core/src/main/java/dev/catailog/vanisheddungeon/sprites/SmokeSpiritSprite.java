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
import dev.catailog.vanisheddungeon.actors.mobs.SmokeSpirit;
import dev.catailog.vanisheddungeon.effects.MagicMissile;
import dev.catailog.vanisheddungeon.effects.Speck;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;

public class SmokeSpiritSprite extends MobSprite {

	public SmokeSpiritSprite() {
		super();

		texture( Assets.Sprites.SMOKE_SPIRIT );

		TextureFilm frames = new TextureFilm( texture, 16, 16 );

		idle = new Animation( 3, true );
		idle.frames( frames, 0, 0, 0, 1 );

		run = new Animation( 8, true );
		run.frames( frames, 2, 3, 4, 3 );

		attack = new Animation( 12, false );
		attack.frames( frames, 5, 6, 7 );

		die = new Animation( 10, false );
		die.frames( frames, 8, 9, 10, 11 );

		zap = new Animation( 10, false );
		zap.frames( frames, 12, 13, 14 );

		play( idle );
	}

	@Override
	public void zap( int cell ) {
		super.zap( cell );

		MagicMissile.boltFromChar( parent,
				MagicMissile.SPECK + Speck.SMOG,
				this,
				cell,
				new Callback() {
					@Override
					public void call() {
						((SmokeSpirit) ch).onZapComplete();
					}
				} );
		Sample.INSTANCE.play( Assets.Sounds.PUFF );
	}

	@Override
	public void onComplete( Animation anim ) {
		if (anim == zap) {
			idle();
		}
		super.onComplete( anim );
	}

	@Override
	public int blood() {
		return 0xFF4a4953;
	}
}
