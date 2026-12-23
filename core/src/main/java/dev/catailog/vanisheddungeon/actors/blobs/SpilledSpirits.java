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

package dev.catailog.vanisheddungeon.actors.blobs;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.effects.BlobEmitter;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.Random;

import java.util.ArrayList;

//퍼지지 않고 고여 있다가, 불이 닿으면 이어진 칸으로 한 턴에 한 칸씩 번짐
public class SpilledSpirits extends Blob {

	private static final int BURN_TIME = 3;

	@Override
	protected void evolve() {
		int width = Dungeon.level.width();
		//방금 붙인 불이 옆 칸으로 바로 옮겨붙지 않게 모두 고른 뒤 붙임
		ArrayList<Integer> caught = new ArrayList<>();

		for (int i = area.left; i < area.right; i++) {
			for (int j = area.top; j < area.bottom; j++) {
				int cell = i + j * width;
				off[cell] = 0;
				if (cur[cell] <= 0) continue;

				if (ScatteredFlame.burningAt( cell )
						|| ScatteredFlame.burningAt( cell - 1 )
						|| ScatteredFlame.burningAt( cell + 1 )
						|| ScatteredFlame.burningAt( cell - width )
						|| ScatteredFlame.burningAt( cell + width )) {
					caught.add( cell );
				} else {
					off[cell] = cur[cell] - 1;
					volume += off[cell];
				}
			}
		}
		for (int cell : caught) GameScene.add( Blob.seed( cell, BURN_TIME, Fire.class ) );
	}

	@Override
	public void use( BlobEmitter emitter ) {
		super.use( emitter );
		emitter.pour( Droplet.FACTORY, 0.05f );
	}

	@Override
	public String tileDesc() {
		return Messages.get( this, "desc" );
	}

	public static class Droplet extends PixelParticle.Shrinking {

		private static final int COLOR = 0xD29A3C;

		public static final Emitter.Factory FACTORY = new Emitter.Factory() {
			@Override
			public void emit( Emitter emitter, int index, float x, float y ) {
				((Droplet) emitter.recycle( Droplet.class )).reset( x, y );
			}
		};

		public Droplet() {
			super();

			color( COLOR );
			lifespan = 0.5f;
		}

		public void reset( float x, float y ) {
			revive();

			this.x = x;
			this.y = y;

			left = lifespan;
			size = 3f;

			speed.set( Random.Float( -3, 3 ), -Random.Float( 3, 8 ) );
		}
	}
}
