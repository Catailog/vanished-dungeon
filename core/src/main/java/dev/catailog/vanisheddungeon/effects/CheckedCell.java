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

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.effects.particles.DrawnParticle;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;

public class CheckedCell extends Image {
	
	private static final float FRAME_TIME = 0.07f, LIFE = FRAME_TIME * DrawnParticle.FRAMES, FULL = 0.85f;

	private float alpha;
	private float delay;
	//네 귀퉁이에서 모이는 틀. 예전 모습은 칸을 덮은 네모가 줄어든다
	private final boolean drawn;
	
	public CheckedCell() {
		super();
		drawn = !EffectLook.classic();
		if (drawn) {
			texture( Assets.Effects.PARTICLES );
			show( 0 );
		} else {
			texture( TextureCache.createSolid( 0xFF55AAFF ) );
		}
	}

	private void show( int frame ) {
		frame( texture.uvRectBySize( frame * DrawnParticle.SIZE, DrawnParticle.CHECK * DrawnParticle.SIZE, DrawnParticle.SIZE, DrawnParticle.SIZE ) );
	}

	public void reset( int pos, int visSource ){
		revive();
		if (!drawn) origin.set( 0.5f );

		point( DungeonTilemap.tileToWorld( pos ).offset(
				DungeonTilemap.SIZE / 2,
				DungeonTilemap.SIZE / 2 ) );

		if (drawn) {
			point( DungeonTilemap.tileToWorld( pos ) );
			show( 0 );
			alpha = LIFE;
			alpha( FULL );
		} else {
			alpha = 0.8f;
			scale.set( DungeonTilemap.SIZE * alpha );
		}

		delay = (Dungeon.level.trueDistance(pos, visSource)-1f);
		//delay steadily accelerates as distance increases
		if (delay > 0) {
			delay = (float)Math.pow(delay, 0.67f)/10f;
			alpha( 0 );
		}
	}
	
	@Override
	public void update() {
		if ((delay -= Game.elapsed) > 0){
			alpha( 0 );
		} else if ((alpha -= Game.elapsed) > 0 && drawn) {
			show( Math.min( DrawnParticle.FRAMES - 1, (int) ((LIFE - alpha) / FRAME_TIME) ) );
			alpha( FULL * Math.min( 1, 2 * alpha / LIFE ) );
		} else if (alpha > 0) {
			alpha( alpha );
			scale.set( DungeonTilemap.SIZE * alpha );
		} else {
			kill();
		}
	}
}
