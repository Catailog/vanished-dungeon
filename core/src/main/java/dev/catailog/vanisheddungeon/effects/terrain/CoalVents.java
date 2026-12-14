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

//숯 구멍마다 박자가 다르게 숯이 밝아졌다 어두워지고, 가끔 구멍 하나에서 불티가 오른다
public class CoalVents extends CellEffect {

	private static final int GLOW = 0xFF963C;
	private static final float PERIOD = 3f;
	//구멍마다 주기가 0.87배, 1배, 1.13배 중 하나
	private static final float SPREAD = 0.2f;
	private static final float GAIN = 0.45f;
	private static final int[] SPARK = {0xFFE28C, 0xFFE28C, 0xF6A83C, 0xD66022};
	//불티마다: 구멍, 구멍 윗줄에서 오를 열
	private static final Beats SPARKS = Beats.of( "coal vent sparks", 0.6f, 2.4f, PixelFire.STEP, 2 );

	private static class Vent {
		Image glow;
		Light light;
		float period, phase;
		int top;
		final ArrayList<Integer> topXs = new ArrayList<>();
	}

	private final ArrayList<Vent> vents = new ArrayList<>();
	private final PseudoPixel spark;
	private final Beats.Track sparks = SPARKS.track();
	private int step = -1, sparkStep = -1, sparkX, sparkY;

	//coal: 숯 픽셀. 구멍이 아래 칸까지 이어지면 y가 16 이상이다
	public CoalVents( int pos, ArrayList<TileArt.Px> coal ) {
		super( pos );
		for (ArrayList<TileArt.Px> group : clusters( coal )) {
			Vent v = new Vent();
			int k = vents.size();
			v.period = PERIOD * (1 + SPREAD * (2 * Beats.spread( k % Beats.VARIANTS ) - 1));
			v.phase = Random.Float( v.period );
			SmartTexture art = Baked.get( "coal vent " + TileArt.key( group ), () -> {
				SmartTexture tx = Baked.texture( TileArt.SIZE, 2 * TileArt.SIZE, false );
				for (TileArt.Px p : group) tx.bitmap.drawPixel( p.x, p.y, 0xFFFFFFFF );
				return tx;
			} );
			v.glow = (Image) add( new Lit( art ) );
			v.glow.color( GLOW );
			v.glow.x = left;
			v.glow.y = top;
			v.light = addLight( 5, GLOW );
			v.light.point( left + TileArt.centreX( group ), top + TileArt.centreY( group ) );
			v.top = Integer.MAX_VALUE;
			for (TileArt.Px p : group) v.top = Math.min( v.top, p.y );
			for (TileArt.Px p : group) if (p.y == v.top) v.topXs.add( p.x );
			vents.add( v );
		}
		spark = (PseudoPixel) add( new PseudoPixel( 0, 0, SPARK[0] ) );
		spark.visible = false;
		time = Random.Float( 10 );
		tick( 0 );
	}

	private static ArrayList<ArrayList<TileArt.Px>> clusters( ArrayList<TileArt.Px> pts ) {
		ArrayList<ArrayList<TileArt.Px>> out = new ArrayList<>();
		for (TileArt.Px p : pts) {
			ArrayList<TileArt.Px> home = null;
			for (ArrayList<TileArt.Px> g : out) {
				for (TileArt.Px q : g) {
					if (Math.abs( p.x - q.x ) <= 1 && Math.abs( p.y - q.y ) <= 1) {
						home = g;
						break;
					}
				}
				if (home != null) break;
			}
			if (home == null) out.add( home = new ArrayList<>() );
			home.add( p );
		}
		return out;
	}

	@Override
	protected void tick( float dt ) {
		for (Vent v : vents) {
			float a = wave( time + v.phase, v.period );
			v.glow.alpha( GAIN * a );
			v.light.alpha( 0.08f + 0.08f * a );
		}

		int now = (int) (time / PixelFire.STEP);
		if (now == step) return;
		float passed = step < 0 ? 0 : (now - step) * PixelFire.STEP;
		step = now;
		sparks.advance( passed );
		int e = sparks.latest();
		if (e >= 0 && sparkStep < 0 && !vents.isEmpty()) {
			Vent v = vents.get( sparks.index( e, 0, vents.size() ) );
			sparkX = v.topXs.get( sparks.index( e, 1, v.topXs.size() ) );
			sparkY = v.top - 1;
			sparkStep = 0;
		}
		if (sparkStep >= 0) {
			if (sparkStep < SPARK.length) {
				spark.x = left + sparkX;
				spark.y = top + sparkY - sparkStep;
				spark.color( SPARK[sparkStep] );
				spark.visible = true;
				sparkStep++;
			} else {
				spark.visible = false;
				sparkStep = -1;
			}
		}
	}
}
