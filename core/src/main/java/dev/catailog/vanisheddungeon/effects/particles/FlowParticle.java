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

import dev.catailog.vanisheddungeon.effects.EffectLook;
import dev.catailog.vanisheddungeon.effects.Waterfall;
import dev.catailog.vanisheddungeon.tiles.DrawnLiquid;
import com.watabou.utils.ColorMath;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.Emitter.Factory;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

public class FlowParticle extends DrawnParticle {

	public static final Emitter.Factory FACTORY = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			((FlowParticle) emitter.recycle( FlowParticle.class )).reset( x, y, ColorMath.random( 0xF0FAFF, 0x9CC8DC ) );
		}
	};

	//떨어지며 길어지다가 깊은 곳에서 옅어지는 물줄기 한 가닥
	public void reset( float x, float y, int color ) {
		begin( STREAK, x, y + 1, Random.Float( 0.45f, 0.6f ) );
		hardlight( color );
		angle = 90;
		show( 0 );
		speed.y = 10;
		acc.y = 45;
		am = 0;
	}

	@Override
	public void update() {
		super.update();
		float p = age();
		show( Math.min( 3, (int) (p * 6) ) );
		am = 0.75f * Math.min( 1, Math.min( p * 8, 1.6f * (1 - p) ) );
	}

	public static class Flow extends Emitter {
		
		private final int pos;
		private final int into;
		
		//물 칸(물 위에 선 장애물 칸 포함) pos에서 낭떠러지 칸 into로 떨어지는 물. 아래 칸이면 아랫변, 옆 칸이면 그쪽 옆변에서 떨어진다. 위 칸이면 물줄기가 물에 가려 새 모습의 물보라만 보인다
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

			if (EffectLook.classic()) pour(FACTORY, 0.05f);
			else add( new Waterfall( pos, into ) );
		}
		
		@Override
		public void update() {
			
			if (!Dungeon.level.wet( pos ) || !Dungeon.level.opensToChasm( into )) {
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

			pour( EffectLook.classic() ? FACTORY : new Factory() {
				@Override
				public void emit( Emitter emitter, int index, float x, float y ) {
					int water = Waterfall.waterColor( DrawnLiquid.tex( pos ) );
					((FlowParticle) emitter.recycle( FlowParticle.class )).reset( x, y, ColorMath.interpolate( water, 0xFFFFFF, Random.Float( 0.35f, 0.8f ) ) );
				}
			}, 0.1f );
		}

		@Override
		public void update() {
			if (visible = Dungeon.level.water[pos] && pos < Dungeon.level.heroFOV.length && Dungeon.level.heroFOV[pos]) {
				super.update();
			}
		}
	}
}