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

import com.badlogic.gdx.graphics.Pixmap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Matrix;
import com.watabou.glwrap.Quad;
import com.watabou.glwrap.Texture;
import com.watabou.glwrap.Vertexbuffer;
import com.watabou.noosa.Camera;
import com.watabou.noosa.NoosaScript;

import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.Arrays;

//몸의 뒤와 앞에 나눠 찍는 픽셀. 색을 모은 텍스처 한 장으로 한 층을 한 번에 그림
public class PixelLayers {

	public static final int SIZE   = 64;
	//발 가운데의 열과 발바닥 바로 아래 줄
	public static final int MIDDLE = 33;
	public static final int GROUND = 52;

	private static final int MAX_INKS = 64;
	private static final int ALPHAS   = 8;

	private static final ArrayList<Integer> INKS = new ArrayList<>();

	public static synchronized int ink( int rgb ) {
		int at = INKS.indexOf( rgb );
		if (at >= 0) return at;
		if (INKS.size() == MAX_INKS) throw new IllegalStateException( "too many inks" );
		INKS.add( rgb );
		return INKS.size() - 1;
	}

	//0은 빈 칸, 아니면 1 + 잉크 + 투명도 단계 * MAX_INKS
	private final int[][] layers = new int[2][SIZE * SIZE];
	private final int[] quads = new int[2];
	private final Vertexbuffer[] buffers = new Vertexbuffer[2];
	private final boolean[] stale = new boolean[2];
	private final float[] matrix = new float[16];

	public void clear() {
		for (int[] layer : layers) Arrays.fill( layer, 0 );
		Arrays.fill( stale, true );
	}

	public static int round( double v ) {
		return (int) Math.rint( v );
	}

	//x는 가운데에서, height는 바닥에서 잰 픽셀. depth는 보는 쪽으로 나온 깊이
	public static double column( double x ) {
		return MIDDLE + x;
	}

	public static double row( double height, double depth ) {
		return GROUND - 1 - height + depth * 0.4;
	}

	public void put( double column, double row, int ink, boolean front ) {
		put( column, row, ink, front, 1 );
	}

	public void put( double column, double row, int ink, boolean front, double alpha ) {
		int x = round( column ), y = round( row );
		int level = Math.min( ALPHAS, round( alpha * ALPHAS ) ) - 1;
		if (level < 0 || x < 0 || y < 0 || x >= SIZE || y >= SIZE) return;
		layers[front ? 1 : 0][y * SIZE + x] = 1 + ink + level * MAX_INKS;
	}

	public boolean filled( int column, int row, boolean front ) {
		return column >= 0 && row >= 0 && column < SIZE && row < SIZE && layers[front ? 1 : 0][row * SIZE + column] != 0;
	}

	public int argb( int column, int row, boolean front ) {
		int value = layers[front ? 1 : 0][row * SIZE + column] - 1;
		return value < 0 ? 0 : (255 * (value / MAX_INKS + 1) / ALPHAS) << 24 | INKS.get( value % MAX_INKS );
	}

	public void draw( boolean front, float x, float y, float alpha, Camera camera ) {
		int side = front ? 1 : 0;
		if (stale[side]) build( side );
		if (quads[side] == 0) return;

		NoosaScript script = NoosaScript.get();
		palette().bind();
		script.camera( camera );
		Matrix.setIdentity( matrix );
		Matrix.translate( matrix, x, y );
		script.uModel.valueM4( matrix );
		script.lighting( 1, 1, 1, alpha, 0, 0, 0, 0 );
		script.drawQuadSet( buffers[side], quads[side], 0 );
	}

	private void build( int side ) {
		stale[side] = false;
		int[] layer = layers[side];
		float[] quad = new float[16];
		int count = 0;
		for (int pass = 0; pass < 2; pass++) {
			FloatBuffer vertices = pass == 0 ? null : Quad.createSet( count );
			if (pass == 1 && count == 0) break;
			for (int y = 0; y < SIZE; y++) {
				for (int x = 0, end; x < SIZE; x = end) {
					int value = layer[y * SIZE + x];
					end = x + 1;
					while (end < SIZE && layer[y * SIZE + end] == value) end++;
					if (value == 0) continue;
					if (pass == 0) {
						count++;
						continue;
					}
					float u = ((value - 1) % MAX_INKS + 0.5f) / MAX_INKS, v = ((value - 1) / MAX_INKS + 0.5f) / ALPHAS;
					Quad.fill( quad, x, end, y, y + 1, u, u, v, v );
					vertices.put( quad );
				}
			}
			if (pass == 1) {
				if (buffers[side] == null) buffers[side] = new Vertexbuffer( vertices );
				else buffers[side].updateVertices( vertices );
			}
		}
		quads[side] = count;
	}

	private static SmartTexture palette() {
		Object key = PixelLayers.class;
		if (!TextureCache.contains( key )) {
			SmartTexture tx = TextureCache.create( key, MAX_INKS, ALPHAS );
			tx.filter( Texture.NEAREST, Texture.NEAREST );
			Pixmap pm = tx.bitmap;
			pm.setBlending( Pixmap.Blending.None );
			for (int i = 0; i < INKS.size(); i++) {
				for (int a = 0; a < ALPHAS; a++) pm.drawPixel( i, a, INKS.get( i ) << 8 | 255 * (a + 1) / ALPHAS );
			}
			tx.bitmap( pm );
		}
		return TextureCache.get( key );
	}

	public void destroy() {
		for (int i = 0; i < 2; i++) {
			if (buffers[i] != null) buffers[i].delete();
			buffers[i] = null;
			stale[i] = true;
		}
	}
}
