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

import dev.catailog.vanisheddungeon.Dungeon;
import com.watabou.gltextures.SmartTexture;
import com.watabou.noosa.Image;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class LampLight extends CellEffect {

	public static final float PERIOD = 4.5f;

	private static final int WINDOW_LOW = 0xFFC460;
	private static final int WINDOW = 0xFFE28C;
	private static final int WINDOW_FLICK = 0xF0963C;
	private static final float FLICK_STEP = 0.15f;

	private static final float LAMP_STEP = 0.2f;
	private static final Beats LAMP = Beats.of( "lamp", LAMP_STEP, LAMP_STEP, LAMP_STEP, 1 );

	private final boolean window;
	private final ArrayList<TileArt.Px> pts;
	//창: 픽셀마다 고른 색을 칸 그림 한 장에 칠하고 전체 밝기만 바꾼다. 등불: 같은 밝기로 덧칠하는 한 장
	private final Image dots;
	private final Baked.Own art;
	private final Light wide, near;
	private final int lowest;
	private final Beats.Track flicker;
	private int step = -1;
	private float jitter;

	public static LampLight window( int pos, ArrayList<TileArt.Px> pts ) {
		return new LampLight( pos, pts, true );
	}

	public static LampLight lamp( int pos, ArrayList<TileArt.Px> pts ) {
		return new LampLight( pos, pts, false );
	}

	private LampLight( int pos, ArrayList<TileArt.Px> pts, boolean window ) {
		super( pos );
		this.window = window;
		this.pts = pts;
		int low = Integer.MIN_VALUE;
		for (TileArt.Px p : pts) low = Math.max( low, p.y );
		lowest = low;
		float cx = left + TileArt.centreX( pts ), cy = top + TileArt.centreY( pts );
		wide = addLight( window ? 22 : 24, window ? 0xFFBE64 : 0xFFC878 );
		wide.point( cx, cy );
		near = addLight( window ? 9 : 8, window ? 0xFFD282 : 0xFFDC96 );
		near.point( cx, cy );
		int s = TileArt.SIZE;
		if (window) {
			art = new Baked.Own( s, 2 * s );
			dots = (Image) add( new Image( art.texture ) );
		} else {
			art = null;
			SmartTexture tx = Baked.get( "lamp " + TileArt.key( pts ), () -> {
				SmartTexture t = Baked.texture( s, 2 * s, false );
				for (TileArt.Px p : pts) t.bitmap.drawPixel( p.x, p.y + s, 0xFFFFFFFF );
				return t;
			} );
			dots = (Image) add( new Lit( tx ) );
			dots.color( 0xFFDC96 );
		}
		dots.x = left;
		dots.y = top - s;
		//창은 픽셀마다 따로 깜박여 픽셀 수만큼 값을 둔다
		flicker = (window ? Beats.of( "lamp window", FLICK_STEP, FLICK_STEP, FLICK_STEP, pts.size() ) : LAMP).track();
		time = Random.Float( PERIOD );
		tick( 0 );
	}

	@Override
	public void update() {
		super.update();
		//꺼진 석등은 창에 불빛이 없다. 불은 싸우는 동안 지형은 그대로 둔 채 켜지고 꺼진다
		if (window && visible && Dungeon.level.isUnlitLantern( pos )) visible = false;
	}

	@Override
	protected void tick( float dt ) {
		float a = 0.8f + 0.2f * (float) Math.sin( 2 * Math.PI * time / PERIOD );
		if (window) {
			int now = (int) (time / FLICK_STEP);
			if (now != step) {
				int e = shape( now, FLICK_STEP );
				art.clear();
				for (int i = 0; i < pts.size(); i++) {
					TileArt.Px p = pts.get( i );
					int base = flicker.value( e, i ) > 0.82f ? WINDOW_FLICK : (p.y == lowest ? WINDOW_LOW : WINDOW);
					art.put( p.x, p.y + TileArt.SIZE, 0xFF000000 | base );
				}
				art.upload();
			}
			dots.brightness( 0.85f + 0.15f * a );
			wide.alpha( 0.32f * a );
			near.alpha( 0.25f * a );
		} else {
			int now = (int) (time / LAMP_STEP);
			if (now != step) {
				jitter = 0.08f * flicker.value( shape( now, LAMP_STEP ), 0 ) - 0.04f;
			}
			a += jitter;
			dots.alpha( 0.25f * a );
			wide.alpha( 0.33f * a );
			near.alpha( 0.25f * a );
		}
	}

	private int shape( int now, float unit ) {
		flicker.advance( step < 0 ? 0 : (now - step) * unit );
		step = now;
		int e = flicker.latest();
		return e >= 0 ? e : flicker.previous();
	}

	@Override
	public void destroy() {
		super.destroy();
		if (art != null) art.delete();
	}
}
