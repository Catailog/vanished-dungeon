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

package dev.catailog.vanisheddungeon.effects.terrain;

import com.watabou.utils.Random;

import java.util.HashMap;

//꾸미기 연출은 칸마다 따로 임의 간격을 굴리지 않는다. 연출마다 박자를 셋만 미리 정해 두고,
//칸(칸 안의 촛불, 관중 하나 등)마다 그중 하나를 고르고 시작 시각만 따로 둔다
public final class Beats {

	public static final int VARIANTS = 3;

	//한 바퀴가 이 정도 길이가 되도록 일어나는 횟수를 정한다. 짧으면 같은 박자가 되풀이되는 게 보인다
	private static final float LOOP = 12f;

	public static int pick() {
		return Random.Int( VARIANTS );
	}

	//칸마다 고르게 흩어진 수(0에서 65535). 곱해서 자르기만 하면 이웃한 칸이 같은 박자가 되어 한 줄이 함께 움직인다
	public static int scatter( int cell ) {
		int h = (cell + 1) * 0x9E3779B1;
		h = (h ^ h >>> 15) * 0x85EBCA6B;
		return (h ^ h >>> 13) & 0xFFFF;
	}

	//박자를 정하는 고정 시드 흐름. 게임의 랜덤 흐름을 건드리지 않는다
	public static java.util.Random seeded( String name, int variant ) {
		return new java.util.Random( name.hashCode() * 1000003L + variant );
	}

	//박자 셋에 고르게 나눈 0에서 1 사이 값(1/6, 1/2, 5/6). 칸마다 주기를 조금씩 다르게 할 때 평균이 가운데로 유지된다
	public static float spread( int variant ) {
		return (variant + 0.5f) / VARIANTS;
	}

	private static final HashMap<String, Beats> cache = new HashMap<>();

	//간격이 min초에서 max초 사이(평균은 가운데)인 박자. 일마다 0에서 1 사이 값을 values개 정해 둔다.
	//step이 0보다 크면 그 단위로 끊어 보는 연출이라, 다음 일도 간격이 지난 뒤 처음 오는 단위에 둔다
	public static Beats of( String name, float min, float max, float step, int values ) {
		String key = name + " " + min + " " + max + " " + step + " " + values;
		Beats b = cache.get( key );
		if (b == null) {
			b = new Beats( name, min, max, step, values );
			cache.put( key, b );
		}
		return b;
	}

	private final int events;
	private final float[] loop;
	private final float[][] at;
	private final float[][][] value;

	private Beats( String name, float min, float max, float step, int values ) {
		float mean = (min + max) / 2;
		events = Math.max( 4, Math.round( LOOP / Math.max( mean, step ) ) );
		at = new float[VARIANTS][events];
		value = new float[VARIANTS][events][values];
		loop = new float[VARIANTS];
		for (int v = 0; v < VARIANTS; v++) {
			java.util.Random r = seeded( name, v );
			float[] gaps = new float[events];
			float sum = 0;
			for (int k = 0; k < events; k++) {
				gaps[k] = min + (max - min) * r.nextFloat();
				sum += gaps[k];
				for (int i = 0; i < values; i++) value[v][k][i] = r.nextFloat();
			}
			//일 수가 적어 셋의 평균이 벌어지지 않게, 간격을 평균이 정확히 mean이 되게 맞춘 뒤 단위로 올린다
			float t = 0;
			for (int k = 0; k < events; k++) {
				t += gaps[k] * events * mean / sum;
				if (step > 0) t = (float) Math.ceil( t / step - 1e-4f ) * step;
				at[v][k] = t;
			}
			//마지막 일이 바퀴 끝이다
			loop[v] = at[v][events - 1];
		}
	}

	public Track track() {
		int v = pick();
		return new Track( v, Random.Float( loop[v] ) );
	}

	public final class Track {

		private final int variant;
		private float time;
		private int next;

		private Track( int variant, float start ) {
			this.variant = variant;
			time = start;
			while (next < events - 1 && at[variant][next] <= time) next++;
		}

		public void advance( float dt ) {
			time += dt;
		}

		//지난 일 하나를 꺼낸다. 없으면 -1. 여럿이 지났으면 부를 때마다 하나씩
		public int poll() {
			if (at[variant][next] > time) return -1;
			int e = next++;
			if (next == events) {
				time -= loop[variant];
				next = 0;
			}
			return e;
		}

		//지난 일을 모두 넘기고 마지막 것만 돌려준다. 없으면 -1. 그 순간의 모양만 정하는 연출이 쓴다
		public int latest() {
			int last = -1;
			for (int e; (e = poll()) >= 0; ) last = e;
			return last;
		}

		//가장 최근에 지난 일
		public int previous() {
			return (next + events - 1) % events;
		}

		public float value( int event, int k ) {
			return value[variant][event][k];
		}

		//값 k를 0에서 n-1 사이 정수로
		public int index( int event, int k, int n ) {
			return Math.min( n - 1, (int) (value( event, k ) * n ) );
		}
	}
}
