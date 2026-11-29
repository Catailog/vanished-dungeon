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

public class CoreFlameSprite extends MobSprite {

	public static final int FRAME_WIDTH  = 40;
	public static final int FRAME_HEIGHT = 36;

	private static final int BODY_LEFT  = 10;
	private static final int BODY_WIDTH = 20;
	private static final int BODY_TOP   = 7;

	private Animation heatUp;
	private Animation heated;
	private Animation chargeIn;
	private Animation charge;

	public CoreFlameSprite() {
		super();

		texture( Assets.Sprites.CORE_FLAME );

		TextureFilm frames = new TextureFilm( texture, FRAME_WIDTH, FRAME_HEIGHT );

		idle = new Animation( 6, true );
		idle.frames( frames, 0, 1, 2 );

		run = new Animation( 8, true );
		run.frames( frames, 3, 4, 5, 6 );

		attack = new Animation( 10, false );
		attack.frames( frames, 7, 8, 9 );

		die = new Animation( 12, false );
		die.frames( frames, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22 );

		heatUp = new Animation( 6, false );
		heatUp.frames( frames, 27, 28, 29 );

		heated = new Animation( 8, true );
		heated.frames( frames, 33, 34, 35, 36 );

		//몸이 먼저 달아오르고 불이 번진 뒤에 큰 불덩이가 되풀이됨
		chargeIn = new Animation( 6, false );
		chargeIn.frames( frames, 27, 28, 29, 30, 31, 32 );

		charge = new Animation( 8, true );
		charge.frames( frames, 23, 24, 25, 26 );

		play( idle );
	}

	//몸만 하얗게 달아오른 채 웅크림
	public void heat() {
		play( heatUp );
	}

	//몸 전체가 큰 불덩이가 되어 타오름
	public void charge() {
		play( chargeIn );
	}

	@Override
	public void onComplete( Animation anim ) {
		if (anim == heatUp) {
			play( heated );
			return;
		}
		if (anim == chargeIn) {
			play( charge );
			return;
		}
		super.onComplete( anim );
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

	@Override
	public int blood() {
		return 0xFFFF9A2A;
	}
}
