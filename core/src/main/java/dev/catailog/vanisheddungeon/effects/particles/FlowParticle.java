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
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.Emitter.Factory;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

public class FlowParticle extends PixelParticle {

	public static final Emitter.Factory FACTORY = new Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			((FlowParticle)emitter.recycle( FlowParticle.class )).reset( x, y );
		}
	};
	
	public FlowParticle() {
		super();
		
		lifespan = 0.6f;
		acc.set( 0, 32 );
		angularSpeed = Random.Float( -360, +360 );
	}
	
	public void reset( float x, float y ) {
		revive();
		
		left = lifespan;
		
		this.x = x;
		this.y = y;
		
		am = 0;
		size( 0 );
		speed.set( 0 );
	}
	
	@Override
	public void update() {
		super.update();
		
		float p = left / lifespan;
		am = (p < 0.5f ? p : 1 - p) * 0.6f;
		size( (1 - p) * 4 );
	}

	public static class Flow extends Emitter {
		
		private final int pos;
		private final int into;
		
		//물 칸(물 위에 선 장애물 칸 포함) pos에서 낭떠러지 칸 into로 떨어지는 물. 아래 칸이면 아랫변, 옆 칸이면 그쪽 옆변에서 떨어진다
		public Flow( int pos, int into ) {
			super();
			
			this.pos = pos;
			this.into = into;

			PointF p = DungeonTilemap.tileToWorld( pos );
			if (into == pos + 1) {
				pos( p.x + DungeonTilemap.SIZE, p.y, 0, DungeonTilemap.SIZE );
			} else if (into == pos - 1) {
				pos( p.x - 1, p.y, 0, DungeonTilemap.SIZE );
			} else {
				pos( p.x, p.y + DungeonTilemap.SIZE - 1, DungeonTilemap.SIZE, 0 );
			}

			pour(FACTORY, 0.05f);
		}
		
		@Override
		public void update() {
			
			if (!Dungeon.level.wet( pos ) || !Dungeon.level.pit[into]) {
				killAndErase();
				return;
			}

			if (visible = (pos < Dungeon.level.heroFOV.length && Dungeon.level.heroFOV[pos])) {

				super.update();

			}
		}
	}

	//물 칸 pos에서 그 칸에 걸친 구멍으로 떨어지는 물. 칸 안의 x, y, w, h 픽셀 구역에서 떨어지고, 칸이 마르면 멈췄다가 다시 물이 들면 이어진다
	public static class IntoHole extends Emitter {

		private final int pos;

		public IntoHole( int pos, float x, float y, float w, float h ) {
			super();

			this.pos = pos;

			PointF p = DungeonTilemap.tileToWorld( pos );
			pos( p.x + x, p.y + y, w, h );

			pour( FACTORY, 0.1f );
		}

		@Override
		public void update() {
			if (visible = Dungeon.level.water[pos] && pos < Dungeon.level.heroFOV.length && Dungeon.level.heroFOV[pos]) {
				super.update();
			}
		}
	}
}