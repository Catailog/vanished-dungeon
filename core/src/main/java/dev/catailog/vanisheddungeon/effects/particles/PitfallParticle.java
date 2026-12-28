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

import dev.catailog.vanisheddungeon.Assets;

import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Game;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;

//바닥이 가운데부터 벌어지고, 둘레의 조각들이 구멍으로 빨려 들어감
public class PitfallParticle extends DrawnParticle {

	//함께 무너지는 칸들이 한 덩어리로 벌어지고, 잠깐 캄캄한 낭떠러지였다가 도로 닫힌다
	private static final float OPEN = 0.45f, SHUT = 0.75f, LIFE = 1.25f;
	//PIT_HOLE의 한 장면은 3x3칸, 한 칸만 무너질 때 쓰는 PIT_ONE의 한 장면은 한 칸
	private static final int COLS = 8, HOLE_FRAMES = 32, ONE_FRAMES = 24, ACROSS = 3;
	private static final float TOGETHER = 0.1f;

	private static ArrayList<PointF> falling = new ArrayList<>();
	private static float fallingSince;

	private ArrayList<PointF> group;
	private PointF middle;
	private boolean hole;
	//돌가루가 떨어질 자리가 아직 열리지 않음
	private boolean waiting;
	private float waited;
	//돌가루의 자리가 구멍이 된 때. 아직 아니면 음수
	private float openedAt;
	private int col, row;

	//곧 무너질 칸. 아직 바닥이라 구멍 없이 부스러기만 튄다
	public static final Emitter.Factory FACTORY4 = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			((PitfallParticle) emitter.recycle( PitfallParticle.class )).resetRumble( index, x, y );
		}
	};
	//무너지는 칸
	public static final Emitter.Factory FACTORY8 = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			PointF middle = new PointF( emitter.x + emitter.width / 2, emitter.y + emitter.height / 2 );
			((PitfallParticle) emitter.recycle( PitfallParticle.class )).reset( index, x, y, middle );
		}
	};

	private boolean rumble;

	private void resetRumble( int index, float x, float y ) {
		rumble = true;
		hole = waiting = false;
		visible = true;
		texture( Assets.Effects.PARTICLES );
		boolean dust = index % 2 == 0;
		begin( dust ? DUST : SHARD, x, y, Random.Float( 0.45f, 0.8f ) );
		show( dust ? 7 - Random.Int( 3 ) : Random.Int( 5 ) );
		speed.set( Random.Float( -9, 9 ), -Random.Float( 22, 38 ) );
		acc.set( 0, 110 );
	}

	public void reset( int index, float x, float y, PointF middle ) {
		rumble = false;
		this.middle = middle;
		hole = index == 0;
		waiting = !hole;
		waited = 0;
		openedAt = -1;
		visible = hole;
		if (hole) {
			if (Math.abs( Game.timeRunning - fallingSince ) > TOGETHER) {
				falling = new ArrayList<>();
				fallingSince = Game.timeRunning;
			}
			group = falling;
			group.add( middle );
			texture( Assets.Effects.PIT_HOLE );
			begin( 0, middle.x, middle.y, LIFE );
			showHole();
			return;
		}
		group = falling;
		texture( Assets.Effects.PARTICLES );
		begin( SHARD, x, y, Random.Float( 0.5f, 0.9f ) );
		show( Random.Int( 3 ) );
	}

	@Override
	public void update() {
		if (waiting) {
			waited += Game.elapsed;
			if (waited > SHUT) killAndErase();
			else if (openedAt < 0) {
				if (open( x + SIZE / 2f, y + SIZE / 2f )) openedAt = waited + Random.Float( 0.12f );
			} else if (waited > openedAt) {
				waiting = false;
				visible = true;
			}
			return;
		}
		super.update();
		if (rumble) {
			am = Math.min( 1, 4 * (1 - age()) );
			return;
		}
		if (hole) {
			showHole();
			return;
		}
		float q = age();
		speed.set( middle.x - SIZE / 2f - x, middle.y - SIZE / 2f - y );
		speed.scale( 4 * q );
		if (q > 0.35f) show( Math.min( 7, 3 + (int) ((q - 0.35f) * 8) ) );
	}

	private void showHole() {
		float t = lifespan - left;
		int frame = Math.round( opened( t ) ) - 1;
		visible = frame >= 0;
		if (!visible) return;
		findPart();
		//함께 무너지는 칸이 더 있는지는 첫 장면을 그린 뒤에야 알 수도 있음
		texture( sheet() );
		int left = (frame % COLS * across() + col) * SIZE;
		int top = (frame / COLS * across() + row) * SIZE;
		frame( texture.uvRect( left, top, left + SIZE, top + SIZE ) );
	}

	private boolean alone() {
		return group.size() == 1;
	}

	private int across() {
		return alone() ? 1 : ACROSS;
	}

	private String sheet() {
		return alone() ? Assets.Effects.PIT_ONE : Assets.Effects.PIT_HOLE;
	}

	//지금까지 열린 장면의 수
	private float opened( float t ) {
		return Math.min( ease( t / OPEN ), ease( (LIFE - t) / (LIFE - SHUT) ) ) * (alone() ? ONE_FRAMES : HOLE_FRAMES);
	}

	//지금 장면에서 그 자리와 바로 둘레까지 모두 구멍인지
	private boolean open( float px, float py ) {
		int frame = Math.round( opened( waited ) ) - 1;
		if (frame < 0) return false;
		findPart();
		SmartTexture art = TextureCache.get( sheet() );
		int left = frame % COLS * across() * SIZE, top = frame / COLS * across() * SIZE;
		int cx = (int) (col * SIZE + SIZE / 2f + px - middle.x), cy = (int) (row * SIZE + SIZE / 2f + py - middle.y);
		for (int dx = -1; dx <= 1; dx++) {
			for (int dy = -1; dy <= 1; dy++) {
				int tx = cx + dx, ty = cy + dy;
				if (tx < 0 || ty < 0 || tx >= across() * SIZE || ty >= across() * SIZE) return false;
				if (art.getPixel( left + tx, top + ty ) >>> 24 == 0) return false;
			}
		}
		return true;
	}

	//제 칸이 구멍 그림의 어느 칸인지. 이웃 칸이 함께 무너지는 쪽으로 구멍이 이어진다
	private void findPart() {
		if (alone()) {
			col = row = 0;
			return;
		}
		boolean left = false, right = false, up = false, down = false;
		for (PointF p : group) {
			int dx = Math.round( (p.x - middle.x) / SIZE ), dy = Math.round( (p.y - middle.y) / SIZE );
			if (dy == 0) {
				left |= dx == -1;
				right |= dx == 1;
			} else if (dx == 0) {
				up |= dy == -1;
				down |= dy == 1;
			}
		}
		col = left == right ? 1 : left ? 2 : 0;
		row = up == down ? 1 : up ? 2 : 0;
	}

	private static float ease( float q ) {
		q = Math.max( 0, Math.min( 1, q ) );
		return q * q * (3 - 2 * q);
	}
}
