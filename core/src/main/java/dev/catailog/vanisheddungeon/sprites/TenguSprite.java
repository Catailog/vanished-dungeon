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
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import com.watabou.noosa.TextureFilm;

public class TenguSprite extends ShurikenThrowerSprite {
	
	public TenguSprite() {
		super();
		
		texture( Assets.Sprites.TENGU );
		
		TextureFilm frames = new TextureFilm( texture, 22, 17 );
		
		idle = new Animation( 6, true );
		idle.frames( frames, 0, 0, 0, 1, 2, 2, 3, 2, 2, 1 );
		
		run = new Animation( 15, false );
		run.frames( frames, 4, 5, 6, 7, 0 );
		
		attack = new Animation( 15, false );
		attack.frames( frames, 8, 8, 9, 10, 10, 11 );
		
		zap = attack.clone();
		
		die = new Animation( 8, false );
		die.frames( frames, 12, 13, 14, 14, 14, 14, 14, 14 );
		
		play( run );
		isMoving = true;
	}

	@Override
	public void play(Animation anim) {
		if (isMoving && anim != run){
			synchronized (this){
				isMoving = false;
				notifyAll();
			}
		}
		super.play(anim);
	}

	@Override
	public void move( int from, int to ) {
		
		place( to );
		
		play( run );
		turnTo( from , to );

		isMoving = true;

		if (Dungeon.level.water[to]) {
			GameScene.ripple( to );
		}

	}

	@Override
	public void update() {
		if (paused && !curAnim.looped){
			updateAnimation();
		}
		super.update();
	}

	@Override
	public void onComplete( Animation anim ) {
		if (anim == run) {
			synchronized (this){
				isMoving = false;
				idle();

				notifyAll();
			}
		} else {
			super.onComplete( anim );
		}
	}
}
