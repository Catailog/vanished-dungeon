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
import com.watabou.noosa.particles.PixelParticle;
import dev.catailog.vanisheddungeon.effects.particles.DropParticle;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Visual;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.PointF;

import java.util.HashMap;

public class Splash {
	
	//곡괭이로 깬 바위가 부서지는 모습과 소리
	public static void boulder( int cell ) {
		at( cell, 0x555555, 5 );
		Sample.INSTANCE.play( Assets.Sounds.MINE, 0.6f );
	}

	public static void at( int cell, final int color, int n ) {
		if (n > 0) at( GameScene.emitterAt( cell ), DungeonTilemap.tileCenterToWorld( cell ), color, n );
	}
	
	public static void at( PointF p, final int color, int n ) {
		if (n > 0) at( GameScene.emitter(), p, color, n );
	}

	private static void at( Emitter emitter, PointF p, final int color, int n ) {
		if (emitter == null) return;
		emitter.pos( p );

		if (!FACTORIES.containsKey(color)){
			FACTORIES.put(color, new SplashFactory());
		}
		SplashFactory fact = FACTORIES.get(color);
		fact.color = color;
		fact.dir = 0;
		fact.cone = PointF.PI2;
		emitter.burst( fact, n );
	}
	
	public static void at( PointF p, final float dir, final float cone, final int color, int n ) {
		
		if (n <= 0) {
			return;
		}
		
		Emitter emitter = GameScene.emitter();
		if (emitter == null) return;
		emitter.pos( p );

		if (!FACTORIES.containsKey(color)){
			FACTORIES.put(color, new SplashFactory());
		}
		SplashFactory fact = FACTORIES.get(color);fact.color = color;
		fact.dir = dir;
		fact.cone = cone;
		emitter.burst( fact, n );
	}

	public static void around(Visual v, final int color, int n ) {
		if (n <= 0) {
			return;
		}

		Emitter emitter = GameScene.emitter();
		if (emitter == null) return;
		emitter.pos( v );

		if (!FACTORIES.containsKey(color)){
			FACTORIES.put(color, new SplashFactory());
		}
		SplashFactory fact = FACTORIES.get(color);
		fact.color = color;
		fact.dir = 0;
		fact.cone = PointF.PI2;
		emitter.burst( fact, n );
	}

	public static void at( PointF p, final float dir, final float cone, final int color, int n, float interval ) {

		if (n <= 0) {
			return;
		}

		Emitter emitter = GameScene.emitter();
		if (emitter == null) return;
		emitter.pos( p );

		if (!FACTORIES.containsKey(color)){
			FACTORIES.put(color, new SplashFactory());
		}
		SplashFactory fact = FACTORIES.get(color);
		fact.color = color;
		fact.dir = dir;
		fact.cone = cone;
		emitter.start( fact, interval, n );
	}

	//each color has its own factory, let's multiple splash effects occur at once
	private static final HashMap<Integer, SplashFactory> FACTORIES = new HashMap<>();

	//예전 모습. 사방으로 퍼지는 것은 위로 솟았다 떨어짐
	private static void fountain( Emitter emitter, float x, float y, int color, float dir, float cone ) {
		if (cone >= PointF.PI2) {
			dir = -PointF.PI / 2;
			cone = PointF.PI;
		}
		PixelParticle p = (PixelParticle) emitter.recycle( PixelParticle.Shrinking.class );
		p.reset( x, y, color, 4, Random.Float( 0.5f, 1.0f ) );
		p.speed.polar( Random.Float( dir - cone / 2, dir + cone / 2 ), Random.Float( 40, 80 ) );
		p.acc.set( 0, +100 );
	}

	static Emitter.Factory fountain( int color ) {
		SplashFactory fountain = new SplashFactory();
		fountain.color = color;
		fountain.cone = PointF.PI2;
		return fountain;
	}

	private static class SplashFactory extends Emitter.Factory {

		public int color;
		public float dir;
		public float cone;
		
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			if (EffectLook.classic()) {
				fountain( emitter, x, y, color, dir, cone );
				return;
			}
			DropParticle p = (DropParticle) emitter.recycle( DropParticle.class );
			
			p.splash( color, x, y, dir, cone, 40, 85 );
		}
	}
}
