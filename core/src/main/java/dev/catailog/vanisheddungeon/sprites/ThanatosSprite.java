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
import dev.catailog.vanisheddungeon.actors.mobs.Sisyphus;
import com.watabou.noosa.TextureFilm;

public class ThanatosSprite extends MobSprite {

	private static final int FRAME_SIZE = 16;
	private static final int THROW_FPS = 12;
	public static final float THROW_TIME = 3f / THROW_FPS;

	private final Animation toss;

	public ThanatosSprite() {
		super();

		texture( Assets.Sprites.THANATOS );
		TextureFilm frames = new TextureFilm( texture, FRAME_SIZE, FRAME_SIZE );

		idle = new Animation( 1, true );
		idle.frames( frames, 0 );
		run = idle.clone();
		attack = idle.clone();
		die = idle.clone();

		toss = new Animation( THROW_FPS, false );
		toss.frames( frames, 1, 2, 3 );

		play( idle );
	}

	//늘 시시포스 쪽을 봄. 좌우 뒤집기는 프레임을 정할 때 들어가므로 지금 프레임을 다시 정함
	@Override
	public void link( Char ch ) {
		super.link( ch );
		if (ch instanceof Sisyphus.Thanatos) flipHorizontal = ((Sisyphus.Thanatos) ch).facesLeft();
		frame( frame() );
	}

	public void toss() {
		play( toss );
	}
}
