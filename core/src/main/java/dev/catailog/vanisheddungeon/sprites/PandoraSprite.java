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
import dev.catailog.vanisheddungeon.actors.mobs.Pandora;
import com.watabou.noosa.TextureFilm;

public class PandoraSprite extends MobSprite {

	private static final int BODY_LEFT = 8;
	private static final int BODY_WIDTH = 11;
	private static final int BODY_TOP = 2;

	private final Animation open;
	private final Animation hold;
	private final Animation kneel;

	public PandoraSprite() {
		super();

		texture( Assets.Sprites.PANDORA );
		TextureFilm frames = new TextureFilm( texture, 28, 19 );

		idle = new Animation( 2, true );
		idle.frames( frames, 0, 0, 1, 0, 2 );

		run = new Animation( 12, true );
		run.frames( frames, 3, 4, 5, 6 );

		attack = new Animation( 12, false );
		attack.frames( frames, 7, 8, 9, 9, 10 );

		open = new Animation( 10, false );
		open.frames( frames, 11, 12, 13 );

		hold = new Animation( 6, true );
		hold.frames( frames, 12, 13 );

		kneel = new Animation( 2, true );
		kneel.frames( frames, 14, 14, 15 );

		die = new Animation( 8, false );
		die.frames( frames, 16, 17, 18, 19, 20 );

		play( idle );
	}

	@Override
	public void idle() {
		Pandora boss = ch instanceof Pandora ? (Pandora) ch : null;
		if (boss != null && boss.helpless()) {
			play( kneel );
		} else if (boss != null && boss.casting()) {
			if (curAnim != open) play( hold );
		} else {
			super.idle();
		}
	}

	//휘두르는 도중에도 끊고 뚜껑을 엶
	public void open() {
		if (curAnim != open && curAnim != hold) play( open );
	}

	@Override
	public synchronized void onComplete( Animation anim ) {
		super.onComplete( anim );
		if (anim == open) idle();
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
