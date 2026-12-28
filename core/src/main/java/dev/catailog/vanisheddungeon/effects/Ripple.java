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

package dev.catailog.vanisheddungeon.effects;

import com.watabou.utils.Random;
import dev.catailog.vanisheddungeon.effects.particles.DrawnParticle;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;

public class Ripple extends Image {

	private static final float TIME_TO_FADE = 0.5f;
	
	private static final float FRAME_TIME = TIME_TO_FADE / DrawnParticle.FRAMES;

	//고리, 겹고리, 물방울 둘이 튀는 고리, 셋이 튀는 고리가 나올 몫
	private static final float[] CHANCES = { 1, 1, 3, 2 };

	private float time;
	private int look;
	//커지다가 끊어지며 흩어지는 고리 그림을 넘기는지. 예전 모습은 고리 하나를 키우기만 한다
	private final boolean drawn;

	public Ripple() {
		super();
		drawn = !EffectLook.classic();
		if (drawn) {
			texture( Assets.Effects.PARTICLES );
			show( 0 );
		} else {
			copy( Effects.get( Effects.Type.RIPPLE ) );
		}
	}

	private void show( int frame ) {
		frame( texture.uvRectBySize( frame * DrawnParticle.SIZE, (DrawnParticle.RIPPLE + look) * DrawnParticle.SIZE, DrawnParticle.SIZE, DrawnParticle.SIZE ) );
	}
	
	public void reset( int p ) {
		revive();
		
		x = (p % Dungeon.level.width()) * DungeonTilemap.SIZE;
		y = (p / Dungeon.level.width()) * DungeonTilemap.SIZE;
		
		if (drawn) {
			look = Random.chances( CHANCES );
			show( 0 );
			alpha( 0.7f );
		} else {
			origin.set( width / 2, height / 2 );
			scale.set( 0 );
		}
		
		time = TIME_TO_FADE;
	}
	
	@Override
	public void update() {
		super.update();
		
		if ((time -= Game.elapsed) <= 0) {
			kill();
		} else if (drawn) {
			show( Math.min( DrawnParticle.FRAMES - 1, (int) ((TIME_TO_FADE - time) / FRAME_TIME) ) );
			alpha( 0.7f * Math.min( 1, 1.6f * time / TIME_TO_FADE ) );
		} else {
			float p = time / TIME_TO_FADE;
			scale.set( 1 - p );
			alpha( p );
		}
	}
}
