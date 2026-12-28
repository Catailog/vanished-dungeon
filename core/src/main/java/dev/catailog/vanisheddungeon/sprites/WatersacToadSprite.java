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
import dev.catailog.vanisheddungeon.effects.CoolantBlob;
import com.watabou.noosa.Game;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

public class WatersacToadSprite extends MobSprite {

	public WatersacToadSprite() {
		super();

		texture( Assets.Sprites.WATERSAC_TOAD );

		TextureFilm frames = new TextureFilm( texture, 16, 16 );

		idle = new Animation( 2, true );
		idle.frames( frames, 0, 0, 0, 1 );

		run = new Animation( 10, true );
		run.frames( frames, 0, 2, 3, 4, 5 );

		attack = new Animation( 12, false );
		attack.frames( frames, 0, 6, 7, 8, 7, 6 );

		swell = new Animation( 6, true );
		swell.frames( frames, 9, 9, 14, 14 );

		zap = new Animation( 10, false );
		zap.frames( frames, 9, 15, 15, 5, 5, 0 );

		die = new Animation( 8, false );
		die.frames( frames, 9, 10, 11, 12, 13 );

		play( idle );
	}

	private static final int MOUTH = 6;

	private Animation swell;

	public void swell() {
		play( swell );
	}

	//냉각수를 뱉고, 떨어지면 부름
	public void spit( int cell, Callback landed ) {
		turnTo( ch.pos, cell );
		play( zap );
		PointF mouth = center();
		mouth.x += flipHorizontal ? -MOUTH : MOUTH;
		CoolantBlob.fly( mouth, cell, landed );
	}

	private float turnIn = Random.Float( 2f, 5f );
	private boolean lookingBack = false;

	private static final float HOP_HEIGHT = 2f;

	@Override
	public void draw() {
		float baseY = y;
		if (curAnim == run && motion != null && motion.elapsed >= 0 && motion.interval > 0) {
			float p = Math.min( 1f, motion.elapsed / motion.interval );
			y -= HOP_HEIGHT * (float) Math.sin( Math.PI * p );
		}
		super.draw();
		y = baseY;
	}

	@Override
	public void update() {
		super.update();

		if (curAnim == idle) {
			turnIn -= Game.elapsed;
			if (turnIn <= 0) {
				flipHorizontal = !flipHorizontal;
				lookingBack = !lookingBack;
				turnIn = lookingBack ? Random.Float( 0.8f, 1.4f ) : Random.Float( 3f, 7f );
			}
		} else {
			lookingBack = false;
		}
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
		return 0xFF7a8f3c;
	}
}
