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

import com.watabou.noosa.Image;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.TreeMap;

public class PixelFire extends CellEffect {

	//게임의 불꽃 스프라이트처럼 1초에 약 7번 모양이 바뀐다
	public static final float STEP = 0.15f;
	private static final float HZ = 1f;
	private static final int[] FIRE = {0x963218, 0xD66022, 0xF6A83C, 0xFFE28C};
	private static final int LIGHT = 0xFF963C;
	//모양이 바뀔 때마다: 열(x)마다 높이 흔들림 16개, 불티가 튈지, 불티 열, 불티 높이
	private static final int COLUMNS = TileArt.SIZE;
	private static final Beats SHAPES = Beats.of( "pixel fire", STEP, STEP, STEP, COLUMNS + 3 );

	//불 픽셀은 칸 그림 한 장에 칠해 0.15초마다 다시 올린다
	private final HashSet<Integer> area = new HashSet<>();
	private final ArrayList<TileArt.Px> pts;
	private final Baked.Own art = new Baked.Own( TileArt.SIZE, TileArt.SIZE );
	private final TreeMap<Integer, Integer> columnTop = new TreeMap<>();
	private final int dark;
	private final int baseY, maxHeight, seed;
	private final int[] coreColumns;
	private final float midX;
	private final Light light;
	private final Beats.Track shapes = SHAPES.track();
	private int step = -1;

	//area: 불이 그려질 수 있는 픽셀(불구덩이 색인 곳), baseY: 불꽃 밑동 줄
	public PixelFire( int pos, ArrayList<TileArt.Px> pts, int baseY, int maxHeight, int[] coreColumns, int seed ) {
		super( pos );
		this.baseY = baseY;
		this.maxHeight = maxHeight;
		this.coreColumns = coreColumns;
		this.seed = seed;
		this.pts = pts;
		int darkest = pts.get( 0 ).rgb();
		for (TileArt.Px p : pts) {
			if (sum( p.rgb() ) < sum( darkest )) darkest = p.rgb();
			area.add( key( p.x, p.y ) );
			Integer highest = columnTop.get( p.x );
			columnTop.put( p.x, highest == null ? p.y : Math.min( highest, p.y ) );
		}
		dark = darkest;
		midX = (columnTop.firstKey() + columnTop.lastKey()) / 2f;
		Image image = (Image) add( new Image( art.texture ) );
		image.x = left;
		image.y = top;
		light = addLight( 11, LIGHT );
		light.point( left + midX + 0.5f, top + baseY - 1 );
		time = Random.Float( 10 );
		tick( 0 );
	}

	private static int key( int x, int y ) {
		return (y + 32) * 64 + x;
	}

	private static int sum( int rgb ) {
		return ((rgb >> 16) & 0xFF) + ((rgb >> 8) & 0xFF) + (rgb & 0xFF);
	}

	@Override
	protected void tick( float dt ) {
		int now = (int) (time / STEP);
		if (now == step) return;
		shapes.advance( step < 0 ? 0 : (now - step) * STEP );
		step = now;
		float t = now * STEP;
		int e = shapes.latest();
		if (e < 0) e = shapes.previous();

		art.clear();
		for (TileArt.Px p : pts) art.put( p.x, p.y, 0xFF000000 | dark );

		int tallest = 0;
		int columns = columnTop.size();
		for (int x : columnTop.keySet()) {
			float centre = 1 - Math.abs( x - midX ) / (columns / 2f + 0.5f);
			float hn = noise( seed + x * 13, t, HZ ) * 0.7f + shapes.value( e, x ) * 0.3f;
			int h = Math.max( 1, Math.round( (0.35f + 0.65f * centre) * maxHeight * (0.55f + 0.6f * hn) ) );
			tallest = Math.max( tallest, h );
			for (int j = 0; j < h; j++) {
				if (!area.contains( key( x, baseY - j ) )) break;
				float frac = j / (float) Math.max( 1, h );
				int c;
				if (isCore( x ) && frac < 0.45f) c = FIRE[3];
				else if (frac < 0.6f) c = FIRE[2];
				else if (frac < 0.85f) c = FIRE[1];
				else c = FIRE[0];
				art.put( x, baseY - j, 0xFF000000 | c );
			}
		}

		if (shapes.value( e, COLUMNS ) > 0.7f) {
			int sx = column( shapes.index( e, COLUMNS + 1, columnTop.size() ) );
			int sy = baseY - maxHeight - shapes.index( e, COLUMNS + 2, 2 );
			if (area.contains( key( sx, sy ) )) art.put( sx, sy, 0xFF000000 | FIRE[3] );
		}
		art.upload();
		light.alpha( 0.18f + 0.05f * tallest );
	}

	private boolean isCore( int x ) {
		for (int c : coreColumns) if (c == x) return true;
		return false;
	}

	private int column( int k ) {
		for (int x : columnTop.keySet()) if (k-- == 0) return x;
		return columnTop.firstKey();
	}

	@Override
	public void destroy() {
		super.destroy();
		art.delete();
	}
}
