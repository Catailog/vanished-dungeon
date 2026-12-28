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

package dev.catailog.vanisheddungeon.effects.particles;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

//낭떠러지 위를 바람에 실려 지나가는 먼지
public class WindParticle extends DrawnParticle {

	public static final Emitter.Factory FACTORY = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			((WindParticle) emitter.recycle( WindParticle.class )).reset( x, y );
		}
	};

	//왼쪽 위로 부는 바람. 모든 먼지가 함께 조금씩 방향을 바꿈
	private static final float HEADING = -0.78f * (float) Math.PI, VEER = 0.3f;

	private float strength, flutter;

	public void reset( float x, float y ) {
		begin( DUST, x, y, Random.Float( 1.4f, 2.4f ) );
		show( Random.Int( FRAMES ) );
		strength = Random.Float( 0.25f, 0.6f );
		flutter = Random.Float( PointF.PI2 );
		//짙은 먼지일수록 가까이 있어 빠름
		speed.polar( HEADING + VEER * (float) Math.sin( Game.timeRunning * 0.25f ), 22 * strength );
		place( x - speed.x * lifespan / 2, y - speed.y * lifespan / 2 );
		am = 0;
	}

	@Override
	public void update() {
		super.update();
		y += 1.5f * Game.elapsed * (float) Math.sin( flutter + left * 4 );
		am = strength * Math.max( 0, Math.min( 1, 2.5f * Math.min( age(), 1 - age() ) ) );
	}

	public static class Wind extends Emitter {
		
		private int pos;
		private final int terrain;
		
		public Wind( int pos ) {
			super();

			this.pos = pos;
			terrain = Dungeon.level.map[pos];
			PointF p = DungeonTilemap.tileToWorld( pos );
			pos(p.x, p.y, DungeonTilemap.SIZE, DungeonTilemap.SIZE);
			
			pour(FACTORY, 2.5f);
		}
		
		@Override
		public void update() {
			
			if (Dungeon.level.map[pos] != terrain && !Dungeon.level.opensToChasm( pos )) {
				killAndErase();
				return;
			}

			if (visible = (pos < Dungeon.level.heroFOV.length && Dungeon.level.heroFOV[pos])) {
				
				super.update();

			}
		}
	}
}