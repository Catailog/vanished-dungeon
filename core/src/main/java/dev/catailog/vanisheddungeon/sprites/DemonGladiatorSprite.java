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

//demon_gladiator.png는 40x38 프레임
//0-3 대기, 4-5 달리기, 6 도발 도입, 7 준비, 8 휘두르는 중간(재생 안 함), 9 타격, 10 도발, 11-14 사망
//칼을 높이 들어 앞으로 내리치므로 프레임이 몸통보다 넓고 큼
public class DemonGladiatorSprite extends MobSprite {

	private static final int BODY_LEFT  = 9;
	private static final int BODY_WIDTH = 19;
	private static final int BODY_TOP   = 10;

	private final Animation taunt;

	public DemonGladiatorSprite() {
		super();

		texture( Assets.Sprites.DEMON_GLADIATOR );

		TextureFilm frames = new TextureFilm( texture, 40, 38 );

		idle = new Animation( 4, true );
		idle.frames( frames, 0, 0, 1, 0, 2, 0, 3, 0 );

		run = new Animation( 10, true );
		run.frames( frames, 4, 0, 5, 0 );

		attack = new Animation( 15, false );
		attack.frames( frames, 7, 9, 0 );

		zap = attack.clone();

		taunt = new Animation( 6, false );
		taunt.frames( frames, 6, 10, 10, 10, 10, 10, 6 );

		die = new Animation( 6, false );
		die.frames( frames, 11, 12, 13, 14 );

		play( idle );
	}

	@Override
	public float bodyX() {
		//몸통이 프레임 중앙보다 왼쪽에 있어서 프레임을 뒤집으면 위치가 바뀜
		return x + (flipHorizontal ? width() - BODY_LEFT - BODY_WIDTH : BODY_LEFT);
	}

	@Override
	public float bodyY() {
		return y + BODY_TOP;
	}

	@Override
	public float bodyWidth() {
		return BODY_WIDTH;
	}

	//치켜든 칼을 내릴 때까지의 초
	public float taunt() {
		play( taunt );
		return taunt.frames.length * taunt.delay;
	}

	@Override
	public void onComplete( Animation anim ) {
		super.onComplete( anim );
		if (anim == taunt) {
			idle();
		}
	}
}
