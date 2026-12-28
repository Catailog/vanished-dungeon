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

import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import dev.catailog.vanisheddungeon.Dungeon;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

//터지는 불꽃. 먼저 가운데가 번쩍이고, 불꽃과 검은 연기가 사방으로 퍼짐
public class BlastParticle extends DrawnParticle {

	private static final int FLASHES = 3;

	public static final Emitter.Factory FACTORY = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			((BlastParticle) emitter.recycle( BlastParticle.class )).reset( index, x, y );
		}
	};

	//여러 칸을 덮는 큰 폭발. 칸마다 따로 터뜨리면 섬광이 바둑판처럼 보이므로 가운데에서 한 덩어리로 번진다
	public static Emitter.Factory wide( final boolean[] area ) {
		return new Emitter.Factory() {
			@Override
			public void emit( Emitter emitter, int index, float x, float y ) {
				int cell = DungeonTilemap.worldToTile( x, y, Dungeon.level.width() );
				if (cell < 0 || cell >= area.length || !area[cell]) return;
				PointF out = new PointF( x - emitter.x - emitter.width / 2, y - emitter.y - emitter.height / 2 );
				((BlastParticle) emitter.recycle( BlastParticle.class )).resetWide( index, x, y, out );
			}
		};
	}

	private static final int WIDE_FLASHES = 24;

	private void resetWide( int index, float x, float y, PointF out ) {
		if (index < WIDE_FLASHES) {
			//가운데로 모아 이어진 덩어리로 보이게 함
			begin( PUFF, x - out.x * 0.45f, y - out.y * 0.45f, Random.Float( 0.14f, 0.2f ) );
			hardlight( index % 3 == 0 ? 0xFFFAE0 : index % 3 == 1 ? 0xFFD678 : 0xFF9A3C );
			show( 4 + Random.Int( 2 ) );
			speed.set( out ).scale( 1.6f );
		} else {
			reset( index, x - out.x * 0.3f, y - out.y * 0.3f );
			speed.offset( out.x * 1.8f, out.y * 1.8f );
		}
	}

	public void reset( int index, float x, float y ) {
		if (index < FLASHES) {
			begin( PUFF, x + Random.Float( -3, 3 ), y + Random.Float( -3, 3 ), 0.18f );
			hardlight( index == 0 ? 0xFFFAE0 : 0xFFD678 );
			show( 4 );
		} else if (index % 4 == 0) {
			begin( PUFF, x, y, Random.Float( 0.7f, 1f ) );
			hardlight( SmokeParticle.COLOR );
			scatter( 10, 34 );
			showAge();
		} else {
			begin( FIRE + Random.Int( 4 ), x, y, Random.Float( 0.4f, 0.7f ) );
			scatter( 35, 95 );
			showAge();
		}
	}

	@Override
	public void update() {
		super.update();
		drag( 0.04f );
		if (lifespan > 0.2f) showAge();
	}
}
