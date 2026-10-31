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

public class AntlionBoulderSprite extends MobSprite {

	private static final int FRAME_SIZE = 16;

	public AntlionBoulderSprite() {
		super();

		texture( Assets.Sprites.ANTLION_BOULDER );
		TextureFilm frames = new TextureFilm( texture, FRAME_SIZE, FRAME_SIZE );

		idle = new Animation( 3, true );
		idle.frames( frames, 0, 0, 0, 1, 0, 2 );

		run = idle.clone();

		attack = new Animation( 1, false );
		attack.frames( frames, 0 );

		die = attack.clone();

		play( idle );
	}

	//부서지는 순간 돌가루와 함께 바로 사라짐
	@Override
	public void die() {
		super.die();
		killAndErase();
	}

	@Override
	public int blood() {
		return 0xFF8C8C8C;
	}
}
