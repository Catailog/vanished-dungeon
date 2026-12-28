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

import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

//검은 기운 가닥. 가는 쪽으로 밑동이 앞서고 끝이 뒤로 끌림
public class ShadowParticle extends DrawnParticle {

	public static final Emitter.Factory MISSILE = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			((ShadowParticle) emitter.recycle( ShadowParticle.class )).reset( x, y );
		}
	};

	public static final Emitter.Factory CURSE = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			((ShadowParticle) emitter.recycle( ShadowParticle.class )).resetCurse( index, x, y );
		}
	};

	public static final Emitter.Factory UP = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			((ShadowParticle) emitter.recycle( ShadowParticle.class )).resetUp( x, y );
		}
	};

	//칸 가운데로 모여드는 보랏빛과 피어오르는 그림자
	public static final Emitter.Factory GATHER = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			ShadowParticle p = (ShadowParticle) emitter.recycle( ShadowParticle.class );
			if (index % 3 == 2) p.resetUp( x, y );
			else p.resetIn( emitter.x + emitter.width / 2, emitter.y + emitter.height / 2, index );
		}
	};

	private void resetIn( float x, float y, int index ) {
		float direction = index * 2.4f, life = 0.55f, far = 13;
		begin( ORB, x + far * (float) Math.cos( direction ), y + far * (float) Math.sin( direction ), life );
		speed.polar( direction, -far / life );
	}

	private void drift( float x, float y, float life, float direction, float pace ) {
		begin( WISP, x, y, life );
		speed.polar( direction, pace );
		angle = direction / PointF.G2R - 90;
		update();
	}

	//나온 곳에서 끝까지 꼬리가 되돌아가 겹치지 않을 만큼 빠름
	public void resetOut( float x, float y, float direction, float pace ) {
		drift( x, y, 0.9f, direction, pace );
	}

	public void reset( float x, float y ) {
		drift( x, y, 0.5f, Random.Float( PointF.PI2 ), 5 );
	}

	//한 점에서 여러 방향으로 고르게 풀려 나감
	public void resetCurse( int index, float x, float y ) {
		drift( x, y, 0.9f, PointF.PI2 * (index + Random.Float( 0.8f )) / 6, Random.Float( 14, 24 ) );
	}

	public void resetUp( float x, float y ) {
		drift( x, y, 1f, -PointF.PI / 2 + Random.Float( -0.2f, 0.2f ), Random.Float( 22, 32 ) );
	}

	@Override
	public void update() {
		super.update();
		showAge();
		am = Math.max( 0, Math.min( 1, Math.min( 5 * age(), 2 * (1 - age()) ) ) );
	}
}
