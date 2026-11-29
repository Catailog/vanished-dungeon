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
import dev.catailog.vanisheddungeon.actors.mobs.InvisibleCloak;
import com.watabou.noosa.Game;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Callback;

public class InvisibleCloakSprite extends MobSprite {

	private static final int BODY_LEFT  = 8;
	private static final int BODY_WIDTH = 13;
	private static final int BODY_TOP   = 3;

	//숨어 있는 동안 심안으로 보이면 반투명하고, 드러나면 서서히 불투명해짐
	private static final float STEALTH_ALPHA = 0.4f;
	private static final float FADE_PER_SECOND = 1.2f;

	private Animation vanish;
	private Animation reveal;

	public InvisibleCloakSprite() {
		super();

		texture( Assets.Sprites.INVISIBLE_CLOAK );

		TextureFilm frames = new TextureFilm( texture, 30, 18 );

		idle = new Animation( 3, true );
		idle.frames( frames, 0, 0, 0, 1, 1, 0 );

		run = new Animation( 12, true );
		run.frames( frames, 2, 3, 4, 5 );

		attack = new Animation( 12, false );
		attack.frames( frames, 6, 7, 8 );

		die = new Animation( 8, false );
		die.frames( frames, 9, 10, 11, 12, 13 );

		vanish = new Animation( 8, false );
		vanish.frames( frames, 14, 15, 16, 17 );

		reveal = new Animation( 8, false );
		reveal.frames( frames, 17, 16, 15, 14 );

		play( idle );
	}

	public void vanish( Callback callback ) {
		animCallback = callback;
		play( vanish );
	}

	public void reveal( Callback callback ) {
		animCallback = callback;
		play( reveal );
	}

	@Override
	public void onComplete( Animation anim ) {
		if (anim == vanish || anim == reveal) {
			idle();
		}
		super.onComplete( anim );
	}

	@Override
	public void update() {
		super.update();
		//죽은 뒤에는 시체가 사라지는 연출이 투명도를 맡음
		if (!(ch instanceof InvisibleCloak) || !ch.isAlive()) return;
		float target = ((InvisibleCloak) ch).stealthed() ? STEALTH_ALPHA : 1f;
		float a = alpha();
		if (a != target) {
			float step = FADE_PER_SECOND * Game.elapsed;
			alpha( a < target ? Math.min( target, a + step ) : Math.max( target, a - step ) );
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
