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

import dev.catailog.vanisheddungeon.tiles.DungeonTileSheet;
import com.watabou.gltextures.SmartTexture;
import com.watabou.noosa.Image;
import com.watabou.utils.Random;
import com.watabou.utils.RectF;

import java.util.ArrayList;

//불씨 픽셀마다 박자가 다르게 주황을 더했다 빼는 맥동을 그림 여러 장에 구워 둔다. 빛은 내지 않는다.
//박자 배치는 그림마다 박자 셋(Beats)을 구워 칸마다 하나를 고르고, 시작 시각도 칸마다 달라 이웃 칸이 같이 뛰지 않는다
public class Embers extends CellEffect {

	private static final float PERIOD = 4f;
	private static final int HEAT = 0xFF7832;
	private static final float HEAT_GAIN = 0.45f;

	private static final int FRAMES = 80;

	//바닥 그림이 원래 불그스름한 층(콜로세움 모래 등)에서 바닥까지 불씨로 잡지 않도록 진한 빨강과 주황만
	public static boolean isEmber( int r, int g, int b ) {
		return r >= 90 && r - Math.max( g, b ) >= 80;
	}

	private static final class Bake {
		SmartTexture texture;
		RectF[] frames;
	}

	public static Embers at( int pos, int visual ) {
		int variant = Beats.pick();
		Bake b = Baked.get( "embers " + visual + " " + variant, () -> bake( visual, variant ) );
		return b.texture == null ? null : new Embers( pos, b );
	}

	private final Bake bake;
	private final Image image;
	private int frame = -1;

	private Embers( int pos, Bake bake ) {
		super( pos );
		this.bake = bake;
		image = (Image) add( new Image( bake.texture ) );
		image.x = left;
		image.y = top;
		time = Random.Float( PERIOD );
		tick( 0 );
	}

	@Override
	protected void tick( float dt ) {
		int f = Math.min( FRAMES - 1, (int) ((time % PERIOD) / PERIOD * FRAMES) );
		if (f != frame) {
			frame = f;
			image.frame( bake.frames[f] );
		}
	}

	//프레임마다 16x16 한 장. 불씨 픽셀은 그림 색에 그 순간의 주황을 더한 불투명한 색이고 나머지는 비운다
	private static Bake bake( int visual, int variant ) {
		Bake b = new Bake();
		ArrayList<TileArt.Px> pts = new ArrayList<>();
		for (TileArt.Px p : TileArt.pick( visual, -1, Embers::isEmber )) {
			if (p.argb != TileArt.argb( DungeonTileSheet.FLOOR, p.x, p.y )) pts.add( p );
		}
		if (pts.isEmpty()) return b;

		java.util.Random seeded = Beats.seeded( "embers " + visual, variant );
		float[] phase = new float[pts.size()];
		for (int i = 0; i < phase.length; i++) phase[i] = seeded.nextFloat() * PERIOD;
		int s = TileArt.SIZE;
		b.texture = Baked.texture( s, s * FRAMES, false );
		b.frames = new RectF[FRAMES];
		for (int f = 0; f < FRAMES; f++) {
			float t = (f + 0.5f) * PERIOD / FRAMES;
			for (int i = 0; i < phase.length; i++) {
				TileArt.Px p = pts.get( i );
				float a = HEAT_GAIN * wave( t + phase[i], PERIOD );
				int r = add( p.r(), HEAT >> 16, a ), g = add( p.g(), (HEAT >> 8) & 0xFF, a ), bl = add( p.b(), HEAT & 0xFF, a );
				b.texture.bitmap.drawPixel( p.x, f * s + p.y, (r << 24) | (g << 16) | (bl << 8) | 0xFF );
			}
			b.frames[f] = b.texture.uvRect( 0, f * s, s, (f + 1) * s );
		}
		return b;
	}

	private static int add( int base, int heat, float a ) {
		return Math.min( 255, Math.round( base + heat * a ) );
	}
}
