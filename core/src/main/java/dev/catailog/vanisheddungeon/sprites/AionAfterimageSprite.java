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

import dev.catailog.vanisheddungeon.Dungeon;
import com.watabou.noosa.TextureFilm;

public class AionAfterimageSprite extends CharSprite {

	private static final int RUN_FRAMERATE = 20;
	private static final int GHOST_COLOR = 0x66B8FF;
	private static final float GHOST_STRENGTH = 0.65f;
	private static final float GHOST_ALPHA = 0.75f;

	public AionAfterimageSprite() {
		super();

		texture( HeroSprite.look( Dungeon.hero ).spritesheet() );
		TextureFilm film = HeroSprite.film( texture, Dungeon.hero.tier() );

		idle = new Animation( 1, true );
		idle.frames( film, 0 );

		run = new Animation( RUN_FRAMERATE, true );
		run.frames( film, 2, 3, 4, 5, 6, 7 );

		//잔상은 서서 따라다니기만 하는데 스프라이트 베이스 클래스가 이 애니를 무조건 재생함
		attack = idle.clone();
		zap = idle.clone();
		die = idle.clone();

		play( idle );

		shade();
	}

	private void shade() {
		tint( GHOST_COLOR, GHOST_STRENGTH );
		alpha( GHOST_ALPHA );
	}

	//스프라이트 베이스 클래스는 연결되거나 번쩍일 때마다 색을 리셋하는데
	//그러면 영웅 원래 색이 돌아옴
	@Override
	public void resetColor() {
		super.resetColor();
		shade();
	}
}
