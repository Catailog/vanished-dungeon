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

import com.badlogic.gdx.utils.IntSet;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Blending;
import com.watabou.glwrap.Quad;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.NoosaScript;
import com.watabou.noosa.Visual;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;

import java.nio.Buffer;
import java.nio.FloatBuffer;
import java.util.ArrayList;

//전기. 튀는 빛점이거나 가는 두 가닥이 꺾이며 뻗는 줄기. 바닥 픽셀에 맞춰 한 점씩 그리고 자꾸 모양을 바꾼다
public class SparkParticle extends Visual {

	private static final float REDRAW = 0.05f;
	private static final int CORE = 0xEBFAFF, GLOW = 0x4099FF;
	//줄기가 휘는 정도. 푸른 가닥이 더 크게 휜다
	private static final float WHITE_BEND = 0.26f, BLUE_BEND = 0.34f, LONG = 40, FALL = 50;

	private static final IntSet white = new IntSet(), blue = new IntSet();

	private FloatBuffer core, halo;
	private int cores, halos;
	private float left, life, redraw;
	private PointF from, to;
	//push는 튀어나가는 속도, drift는 지금까지 나간 거리. 바닥 픽셀에 맞춰 그리려고 speed 대신 씀
	private final PointF push = new PointF(), drift = new PointF();
	private float fall;

	//연달아 나온 것끼리 한쪽으로 몰리지 않고 둘레로 고르게 흩어지는 각도
	private static final float SPREAD = 2.4f;

	//나온 자리에서 바깥으로 튀어나가는 전기
	public static final Emitter.Factory FACTORY = new Emitter.Factory() {
		private float turn;

		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			SparkParticle p = (SparkParticle) emitter.recycle( SparkParticle.class );
			if (index == 0) turn = Random.Float( PointF.PI2 );
			PointF way = new PointF().polar( turn + index * SPREAD + Random.Float( -0.4f, 0.4f ), 1 );
			if (index % 3 == 0) {
				float tip = Random.Float( 12, 18 );
				p.bolt( new PointF( x + way.x * 3, y + way.y * 3 ), new PointF( x + way.x * tip, y + way.y * tip ), Random.Float( 0.15f, 0.25f ) );
				p.push.set( way ).scale( 30 );
			} else {
				p.dot( x, y, Random.Float( 0.4f, 0.7f ) );
				p.push.set( way ).scale( Random.Float( 35, 60 ) );
				p.push.y -= 12;
				p.fall = FALL;
			}
		}
	};

	//몸이나 바닥에 머무는 전기
	public static final Emitter.Factory STATIC = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			SparkParticle p = (SparkParticle) emitter.recycle( SparkParticle.class );
			if (Random.Int( 3 ) == 0) {
				PointF reach = new PointF().polar( Random.Float( PointF.PI2 ), Random.Float( 5, 9 ) );
				p.bolt( new PointF( x - reach.x, y - reach.y ), new PointF( x + reach.x, y + reach.y ), Random.Float( 0.12f, 0.25f ) );
			} else p.dot( x, y, Random.Float( 0.2f, 0.45f ) );
		}
	};

	//줄기 없이 빛점만. 어느 칸인지 가려야 하는 곳에 쓴다
	public static final Emitter.Factory DOTS = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			SparkParticle p = (SparkParticle) emitter.recycle( SparkParticle.class );
			p.dot( x, y, Random.Float( 0.2f, 0.45f ) );
			p.push.polar( Random.Float( PointF.PI2 ), 12 );
		}
	};

	public SparkParticle() {
		super( 0, 0, 0, 0 );
	}

	public void bolt( PointF from, PointF to, float life ) {
		begin( from, to, life );
	}

	private void dot( float x, float y, float life ) {
		begin( new PointF( x, y ), null, life );
	}

	private void begin( PointF from, PointF to, float life ) {
		revive();
		this.from = from;
		this.to = to;
		this.left = this.life = life;
		x = y = 0;
		push.set( 0 );
		drift.set( 0 );
		fall = 0;
		redraw();
	}

	public void resetAttracting( float x, float y, Visual attracting ) {
		dot( x, y, Random.Float( 0.2f, 0.35f ) );
		push.set( attracting.x + attracting.width / 2f - x, attracting.y + attracting.height / 2f - y );
		push.normalize().scale( DungeonTilemap.SIZE * 3f );
	}

	@Override
	public void update() {
		super.update();
		push.y += fall * Game.elapsed;
		drift.offset( push.x * Game.elapsed, push.y * Game.elapsed );
		x = Math.round( drift.x );
		y = Math.round( drift.y );
		if ((left -= Game.elapsed) <= 0) kill();
		else if ((redraw -= Game.elapsed) <= 0) redraw();
	}

	//번개 줄기(Lightning)는 턴 스레드에서도 만들어지는데 white와 blue는 모든 입자가 함께 쓴다
	private void redraw() {
		synchronized (white) {
			redraw = REDRAW;
			white.clear();
			blue.clear();
			if (to == null) {
				blot();
			} else {
				path( white, WHITE_BEND );
				path( blue, BLUE_BEND );
			}
			core = room( core, white.size );
			cores = fill( core, white, null );
			halo = room( halo, blue.size );
			halos = fill( halo, blue, white );
		}
	}

	private void blot() {
		int size = fall > 0 ? Random.IntRange( 2, 3 ) : Random.Int( 4 ), left = Math.round( from.x ) - size / 2, top = Math.round( from.y ) - size / 2;
		for (int i = 0; i < size; i++) {
			int tall = Math.max( 1, size - Random.Int( 2 ) );
			for (int j = 0; j < tall; j++) {
				int x = left + i, y = top + j;
				white.add( key( x, y ) );
				blue.addAll( key( x + 1, y ), key( x - 1, y ), key( x, y + 1 ), key( x, y - 1 ) );
			}
		}
	}

	//가운데를 옆으로 밀며 거듭 나눠 꺾인 길을 만듦
	private void path( IntSet out, float bend ) {
		if (PointF.distance( from, to ) > LONG) bend *= 0.7f;
		ArrayList<PointF> points = new ArrayList<>();
		points.add( from );
		points.add( to );
		while (points.size() <= 64 && PointF.distance( points.get( 0 ), points.get( 1 ) ) > 5) {
			ArrayList<PointF> next = new ArrayList<>();
			for (int i = 0; i + 1 < points.size(); i++) {
				PointF p = points.get( i ), q = points.get( i + 1 );
				float off = Random.Float( -bend, bend );
				next.add( p );
				next.add( new PointF( (p.x + q.x) / 2 - (q.y - p.y) * off, (p.y + q.y) / 2 + (q.x - p.x) * off ) );
			}
			next.add( to );
			points = next;
		}
		for (int i = 0; i + 1 < points.size(); i++) {
			PointF p = points.get( i ), q = points.get( i + 1 );
			int steps = Math.max( 1, Math.round( Math.max( Math.abs( q.x - p.x ), Math.abs( q.y - p.y ) ) ) );
			for (int s = 0; s <= steps; s++) out.add( key( Math.round( p.x + (q.x - p.x) * s / steps ), Math.round( p.y + (q.y - p.y) * s / steps ) ) );
		}
	}

	private static final int HALF = 1 << 15;

	private static int key( int x, int y ) {
		return (x + HALF) << 16 | (y + HALF);
	}

	private static FloatBuffer room( FloatBuffer buffer, int dots ) {
		int room = Math.max( 16, Integer.highestOneBit( Math.max( 1, dots ) ) * 2 );
		return buffer == null || buffer.capacity() < room * 16 ? Quad.createSet( room ) : buffer;
	}

	private static int fill( FloatBuffer out, IntSet dots, IntSet except ) {
		((Buffer) out).clear();
		int count = 0;
		IntSet.IntSetIterator all = dots.iterator();
		while (all.hasNext) {
			int key = all.next();
			if (except != null && except.contains( key )) continue;
			float l = (key >>> 16) - HALF, t = (key & 0xFFFF) - HALF;
			out.put( l ).put( t ).put( 0 ).put( 0 ).put( l + 1 ).put( t ).put( 1 ).put( 0 );
			out.put( l + 1 ).put( t + 1 ).put( 1 ).put( 1 ).put( l ).put( t + 1 ).put( 0 ).put( 1 );
			count++;
		}
		return count;
	}

	//점의 자리를 던전 좌표로 적어 두어 width와 height로는 화면 안인지 알 수 없음
	@Override
	public boolean isVisible() {
		if (!visible) return false;
		Camera c = camera();
		if (c == null) return false;
		PointF end = to == null ? from : to;
		float edge = DungeonTilemap.SIZE;
		return Math.max( from.x, end.x ) + x + edge > c.scroll.x && Math.min( from.x, end.x ) + x - edge < c.scroll.x + c.width
				&& Math.max( from.y, end.y ) + y + edge > c.scroll.y && Math.min( from.y, end.y ) + y - edge < c.scroll.y + c.height;
	}

	@Override
	public void draw() {
		super.draw();
		NoosaScript script = NoosaScript.get();
		TextureCache.createSolid( 0xFFFFFFFF ).bind();
		script.camera( camera() );
		script.uModel.valueM4( matrix );
		float fade = Math.min( 1, 2 * left / life );
		Blending.setLightMode();
		light( script, GLOW, (to == null ? 0.55f : 0.8f) * fade );
		script.drawQuadSet( halo, halos );
		light( script, CORE, fade );
		script.drawQuadSet( core, cores );
		Blending.setNormalMode();
	}

	private static void light( NoosaScript script, int color, float alpha ) {
		script.lighting( (color >> 16) / 255f, (color >> 8 & 0xFF) / 255f, (color & 0xFF) / 255f, alpha, 0, 0, 0, 0 );
	}
}
