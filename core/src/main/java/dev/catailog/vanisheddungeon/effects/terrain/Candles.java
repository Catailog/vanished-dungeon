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

import com.watabou.gltextures.SmartTexture;
import com.watabou.noosa.Image;
import com.watabou.noosa.PseudoPixel;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.TreeMap;

//타일 그림에는 촛불 밑동 한 픽셀만 있고 그 위 불꽃 칸은 이 효과가 그린다.
//불꽃 키는 그대로 두고 색만 바꿔 이글거리게 한다
public class Candles extends CellEffect {

	public static final int TIP = 0xF0AA3C;
	public static final int CORE = 0xFFEC96;
	//밝은 속불이 가장 드물고 주황 끝불이 가장 잦다
	private static final int[] FLAME = {CORE, 0xFFD064, TIP, TIP, 0xE88A30};
	private static final int[] SPARK = {0xE27828, 0xBE5C22, 0x96461E};
	private static final int LIGHT = 0xFFBE5A;
	private static final int HALO = 0xFFB450;
	private static final double HALO_RADIUS = 3.3;
	//빛 무리가 퍼지는 칸: 불꽃에서 좌우로 HALO_X, 위로 HALO_Y, 아래로 HALO_Y - 1
	private static final int HALO_X = 3, HALO_Y = 4;

	private static final Beats FLICKER = Beats.of( "candle flame", 0.08f, 0.25f, PixelFire.STEP, 1 );
	//불티는 날아가 사라지는 데 네 단위가 걸리고, 그 뒤 2초에서 6초 쉰다
	private static final int SPARK_STEPS = SPARK.length + 1;
	private static final Beats SPARKS = Beats.of( "candle sparks", 2 + SPARK_STEPS * PixelFire.STEP, 6 + SPARK_STEPS * PixelFire.STEP,
			PixelFire.STEP, 1 );

	private static class Candle {
		int x, base;
		PseudoPixel flame, spark;
		Light light;
		Image halo;
		final Beats.Track flicker = FLICKER.track();
		final Beats.Track sparks = SPARKS.track();
		int sparkStep = -1, side;
	}

	private final ArrayList<Candle> candles = new ArrayList<>();
	private int step = -1;

	public Candles( int pos, ArrayList<TileArt.Px> wicks ) {
		this( pos, wicks, false );
	}

	//halo: 그림에 빛 무리가 없는 촛불(샹들리에)은 불꽃 둘레를 반투명 빛 픽셀로 동그랗게 감싼다
	public Candles( int pos, ArrayList<TileArt.Px> wicks, boolean halo ) {
		super( pos );
		TreeMap<Integer, Integer> bases = new TreeMap<>();
		for (TileArt.Px p : wicks) {
			Integer b = bases.get( p.x );
			bases.put( p.x, b == null ? p.y : Math.max( b, p.y ) );
		}
		time = Random.Float( 10 );
		//빛 무리: 불꽃에서 멀어질수록 옅어지는 둥근 반투명 픽셀. 이웃 촛불과 겹치는 칸은 더하지 않고 가까운 촛불 하나가 맡는다
		TreeMap<Long, float[]> haloCells = new TreeMap<>();
		if (halo) {
			for (int x : bases.keySet()) {
				int fy = bases.get( x ) - 1;
				for (int dy = -HALO_Y; dy < HALO_Y; dy++) {
					for (int dx = -HALO_X; dx <= HALO_X; dx++) {
						double d = Math.hypot( dx, dy * 1.1 );
						if (d < 0.9 || d > HALO_RADIUS) continue;
						float w = (float) (1 - (d - 0.9) / (HALO_RADIUS - 0.9));
						long key = ((long) (fy + dy) << 32) | ((x + dx) & 0xffffffffL);
						float[] cur = haloCells.get( key );
						if (cur == null || cur[0] < w) haloCells.put( key, new float[]{w, x} );
					}
				}
			}
		}
		for (int x : bases.keySet()) {
			Candle c = new Candle();
			c.x = x;
			c.base = bases.get( x );
			c.light = addLight( 5, LIGHT );
			c.light.point( left + x + 0.5f, top + c.base - 0.5f );
			if (halo) {
				//빛 무리 픽셀은 밝기 비율이 정해져 있어 촛불마다 한 장에 굽고, 그 장 전체의 알파로 이글거림을 낸다
				int fy = c.base - 1;
				SmartTexture art = Baked.get( "candle halo " + bases + " " + x, () -> {
					SmartTexture tx = Baked.texture( 2 * HALO_X + 1, 2 * HALO_Y, false );
					for (java.util.Map.Entry<Long, float[]> e : haloCells.entrySet()) {
						if ((int) e.getValue()[1] != x) continue;
						int hx = (int) (e.getKey() & 0xffffffffL), hy = (int) (e.getKey() >> 32);
						//불꽃 칸과 그 바로 아래 촛대 칸은 덮지 않는다
						if (hx == x && hy >= c.base - 1) continue;
						tx.bitmap.drawPixel( hx - x + HALO_X, hy - fy + HALO_Y, 0xFFFFFF00 | Math.round( 255 * e.getValue()[0] ) );
					}
					return tx;
				} );
				c.halo = (Image) add( new Lit( art ) );
				c.halo.color( HALO );
				c.halo.x = left + x - HALO_X;
				c.halo.y = top + fy - HALO_Y;
			}
			c.flame = (PseudoPixel) add( new PseudoPixel( left + x, top + c.base - 1, TIP ) );
			c.spark = (PseudoPixel) add( new PseudoPixel( 0, 0, SPARK[0] ) );
			c.spark.visible = false;
			flame( c, c.flicker.previous() );
			candles.add( c );
		}
		tick( 0 );
	}

	@Override
	protected void tick( float dt ) {
		int now = (int) (time / PixelFire.STEP);
		if (now == step) return;
		float passed = step < 0 ? 0 : (now - step) * PixelFire.STEP;
		step = now;

		for (Candle c : candles) {
			c.flicker.advance( passed );
			int e = c.flicker.latest();
			if (e >= 0) flame( c, e );

			c.sparks.advance( passed );
			int s = c.sparks.latest();
			if (s >= 0 && c.sparkStep < 0) {
				c.sparkStep = 0;
				c.side = c.sparks.index( s, 0, 2 ) == 0 ? -1 : 1;
			}
			if (c.sparkStep >= 0) {
				if (c.sparkStep < SPARK.length) {
					//불꽃 칸 위로 한 칸 띄운 자리에서 시작
					c.spark.x = left + c.x + c.side * (1 + c.sparkStep);
					c.spark.y = top + c.base - 3 - c.sparkStep;
					c.spark.color( SPARK[c.sparkStep] );
					c.spark.visible = true;
					c.sparkStep++;
				} else {
					c.spark.visible = false;
					c.sparkStep = -1;
				}
			}
		}
	}

	private static void flame( Candle c, int event ) {
		int k = c.flicker.index( event, 0, FLAME.length );
		c.flame.color( FLAME[k] );
		float glow = 1f - k / (float) (FLAME.length - 1);
		c.light.alpha( 0.26f + 0.08f * glow );
		if (c.halo != null) c.halo.alpha( 0.22f + 0.12f * glow );
	}
}
