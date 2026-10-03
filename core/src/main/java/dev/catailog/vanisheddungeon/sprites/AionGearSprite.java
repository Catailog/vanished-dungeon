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

public class AionGearSprite extends MobSprite {

	private final Animation spinning;

	public AionGearSprite() {
		super();

		texture( Assets.Sprites.AION_GEAR );

		TextureFilm frames = new TextureFilm( texture, 16, 16 );

		idle = new Animation( 1, true );
		idle.frames( frames, 0 );

		spinning = new Animation( 8, true );
		spinning.frames( frames, 1, 2, 3, 4 );

		//태엽은 걷지도 싸우지도 죽지도 않지만 스프라이트 베이스 클래스가 이 애니를 무조건 재생함
		run = idle.clone();
		attack = idle.clone();
		zap = idle.clone();
		die = idle.clone();

		play( idle );
	}

	public void spin( boolean on ) {
		play( on ? spinning : idle );
	}
}
