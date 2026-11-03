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
import dev.catailog.vanisheddungeon.actors.mobs.CoolingValve;
import dev.catailog.vanisheddungeon.effects.Speck;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.particles.Emitter;

public class CoolingValveSprite extends MobSprite {

	//망가진 밸브는 시뻘겋게 달아올라 검은 연기를 올림
	private static final int BROKEN_TINT = 0xFF3A10;
	private static final float BROKEN_TINT_STRENGTH = 0.55f;

	private Animation turn;
	private Animation venting;

	private boolean isVenting = false;
	private Emitter smoke;

	public CoolingValveSprite() {
		super();

		texture( Assets.Sprites.COOLING_VALVE );

		TextureFilm frames = new TextureFilm( texture, 16, 16 );

		idle = new Animation( 1, true );
		idle.frames( frames, 0 );

		run = idle.clone();

		turn = new Animation( 8, false );
		turn.frames( frames, 1, 0 );

		attack = turn.clone();

		venting = new Animation( 6, true );
		venting.frames( frames, 2, 3 );

		die = new Animation( 1, false );
		die.frames( frames, 0 );

		play( idle );
	}

	@Override
	public void link( Char ch ) {
		super.link( ch );
		if (ch instanceof CoolingValve) {
			vent( ((CoolingValve) ch).open() );
			broken( ((CoolingValve) ch).jammed() );
		}
	}

	public void turnWheel() {
		if (!isVenting) play( turn );
	}

	public void vent( boolean on ) {
		isVenting = on;
		play( on ? venting : idle );
	}

	public void broken( boolean on ) {
		if (on) {
			tint( BROKEN_TINT, BROKEN_TINT_STRENGTH );
			if (smoke == null) {
				smoke = emitter();
				smoke.pour( Speck.factory( Speck.SMOKE ), 0.3f );
			}
		} else {
			resetColor();
			if (smoke != null) {
				smoke.on = false;
				smoke = null;
			}
		}
	}

	@Override
	public void onComplete( Animation anim ) {
		if (anim == turn) play( isVenting ? venting : idle );
		super.onComplete( anim );
	}
}
