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

public class FlaskLiquid extends CellEffect {

	private static final float WAVE_PERIOD = 2.5f;
	private static final int SHINE = 0x78FF8C;
	private static final int BUBBLE = 0xE6FFE6;
	private static final int LIGHT = 0x5ADC6E;
	private static final float BUBBLE_LIFE = 0.7f;
	private static final float BUBBLE_SPEED = 14f;
	//거품 자리 하나마다: 거품이 떠오르는 동안과 그 뒤 0초에서 2.5초 쉬는 동안을 더한 간격
	private static final Beats BUBBLES = Beats.of( "flask bubbles", BUBBLE_LIFE, BUBBLE_LIFE + 2.5f, 0, 1 );
	//물결은 맨 아래 줄에서 맨 윗줄보다 이만큼 더 올라가 사라진다
	private static final int WAVE_EXTRA = 4;

	private final ArrayList<TileArt.Px> liquid;
	//액체 전체를 한 장으로 은은하게 밝히고, 위로 지나가는 물결은 미리 구운 띠 그림으로 더한다
	private final Image dots;
	private final Baked.Band band;
	private final Baked.Strip bandA, bandB;
	private final Glow[] bubbles = new Glow[4];
	private final float[] bubbleAge = new float[4];
	private final int[] bubbleX = new int[4];
	private final Beats.Track[] bubbleBeats = new Beats.Track[4];
	private final int y0, y1;
	private final Light light;

	public FlaskLiquid( int pos, ArrayList<TileArt.Px> liquid ) {
		super( pos );
		this.liquid = liquid;
		int lo = Integer.MAX_VALUE, hi = Integer.MIN_VALUE;
		for (TileArt.Px p : liquid) {
			lo = Math.min( lo, p.y );
			hi = Math.max( hi, p.y );
		}
		y0 = lo;
		y1 = hi;
		int s = TileArt.SIZE;
		String key = TileArt.key( liquid );
		SmartTexture art = Baked.get( "flask " + key, () -> {
			SmartTexture tx = Baked.texture( s, 2 * s, false );
			for (TileArt.Px p : liquid) tx.bitmap.drawPixel( p.x, p.y + s, 0xFFFFFFFF );
			return tx;
		} );
		//물결 자리는 줄(y). 한 줄 간격으로 구우면 꺾이는 곳이 모두 맞는다
		band = Baked.get( "flask band " + key, () -> new Baked.Band( liquid, s, 2 * s, y1 - y0 + 6, y0 - WAVE_EXTRA, 1, false,
				2, false, ( p, at ) -> Math.abs( p.y - at ) ) );
		dots = (Image) add( new Lit( art ) );
		bandA = (Baked.Strip) add( new Baked.Strip( band.texture ) );
		bandB = (Baked.Strip) add( new Baked.Strip( band.texture ) );
		for (Image i : new Image[]{dots, bandA, bandB}) {
			i.color( SHINE );
			i.x = left;
			i.y = top - s;
		}
		light = addLight( 13, LIGHT );
		light.point( left + TileArt.centreX( liquid ), top + TileArt.centreY( liquid ) );
		for (int i = 0; i < bubbles.length; i++) {
			bubbles[i] = (Glow) add( new Glow( 0, 0, BUBBLE ) );
			bubbleBeats[i] = BUBBLES.track();
			bubbleAge[i] = BUBBLE_LIFE;
		}
		time = Random.Float( 10 );
		tick( 0 );
	}

	@Override
	protected void tick( float dt ) {
		float wave = y1 - (time % WAVE_PERIOD) / WAVE_PERIOD * (y1 - y0 + WAVE_EXTRA);
		dots.alpha( 0.18f );
		band.show( bandA, bandB, wave, 0.35f );
		light.alpha( 0.18f + 0.06f * (float) Math.sin( 2 * Math.PI * time / 3f ) );

		for (int i = 0; i < bubbles.length; i++) {
			bubbleAge[i] += dt;
			bubbleBeats[i].advance( dt );
			int e = bubbleBeats[i].latest();
			if (e >= 0) {
				bubbleAge[i] = 0;
				bubbleX[i] = liquid.get( bubbleBeats[i].index( e, 0, liquid.size() ) ).x;
			}
			float by = y1 - (int) (bubbleAge[i] * BUBBLE_SPEED);
			if (bubbleAge[i] >= BUBBLE_LIFE || by < y0) {
				bubbles[i].visible = false;
				continue;
			}
			bubbles[i].visible = true;
			bubbles[i].x = left + bubbleX[i];
			bubbles[i].y = top + by;
			bubbles[i].alpha( 0.8f );
		}
	}
}
