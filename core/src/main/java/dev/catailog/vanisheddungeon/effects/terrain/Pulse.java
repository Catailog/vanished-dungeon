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
import com.watabou.utils.Random;

import java.util.ArrayList;

public class Pulse extends CellEffect {

	public static final class Spec {
		int color;
		float lo, hi = 1;
		float period;
		float spread;
		float gain = 1;
		float lightRadius;
		float lightBase, lightGain;

		public Spec( int color, float period ) {
			this.color = color;
			this.period = period;
		}

		//박자가 칸마다 period * (1 - spread)에서 period * (1 + spread) 사이의 셋 중 하나
		public Spec spread( float spread ) { this.spread = spread; return this; }
		public Spec range( float lo, float hi ) { this.lo = lo; this.hi = hi; return this; }
		public Spec gain( float gain ) { this.gain = gain; return this; }
		public Spec light( float radius, float base, float gain ) {
			lightRadius = radius;
			lightBase = base;
			lightGain = gain;
			return this;
		}
	}

	private final Spec spec;
	private final float period;
	private final Image dots;
	private Light light;

	//픽셀이 모두 같은 밝기로 뛰므로 칸 그림 한 장으로 그린다
	public Pulse( int pos, ArrayList<TileArt.Px> pts, Spec spec ) {
		super( pos );
		this.spec = spec;
		period = spec.period * (1 + spec.spread * (2 * Beats.spread( Beats.pick() ) - 1));
		time = Random.Float( period );
		dots = (Image) add( new Lit( Baked.get( "pulse " + TileArt.key( pts ), () -> {
			SmartTexture tx = Baked.texture( TileArt.SIZE, TileArt.SIZE, false );
			for (TileArt.Px p : pts) tx.bitmap.drawPixel( p.x, p.y, 0xFFFFFFFF );
			return tx;
		} ) ) );
		dots.color( spec.color );
		dots.x = left;
		dots.y = top;
		if (spec.lightRadius > 0 && !pts.isEmpty()) {
			light = addLight( spec.lightRadius, spec.color );
			light.point( left + TileArt.centreX( pts ), top + TileArt.centreY( pts ) );
		}
		tick( 0 );
	}

	@Override
	protected void tick( float dt ) {
		float a = spec.lo + (spec.hi - spec.lo) * wave( time, period );
		dots.alpha( a * spec.gain );
		if (light != null) light.alpha( spec.lightBase + spec.lightGain * a );
	}
}
