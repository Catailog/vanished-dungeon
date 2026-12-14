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
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class GlassShine extends CellEffect {

	private static final float PERIOD = 4f;
	//빛줄기가 다음 줄기까지 가는 거리(픽셀). 줄기는 x + y/2가 같은 선을 따라 비스듬하다
	private static final float SPAN = 92f;
	private static final float BAND = 3f;

	public static boolean isColourful( int r, int g, int b ) {
		float max = Math.max( r, Math.max( g, b ) ) / 255f, min = Math.min( r, Math.min( g, b ) ) / 255f;
		float l = (max + min) / 2;
		if (max == min) return false;
		float s = l > 0.5f ? (max - min) / (2 - max - min) : (max - min) / (max + min);
		return s > 0.55f && l > 0.25f && l < 0.85f;
	}

	//유리 전체를 한 장으로 은은하게 밝히고, 지나가는 빛줄기는 미리 구운 띠 그림으로 더한다
	private final Image glass;
	private final Baked.Band band;
	private final Baked.Strip bandA, bandB;
	private final float offset;

	public GlassShine( int pos, ArrayList<TileArt.Px> glass ) {
		super( pos );
		String key = TileArt.key( glass );
		SmartTexture art = Baked.get( "glass " + key, () -> {
			SmartTexture tx = Baked.texture( TileArt.SIZE, TileArt.SIZE, false );
			for (TileArt.Px p : glass) tx.bitmap.drawPixel( p.x, p.y, (p.rgb() << 8) | 0xFF );
			return tx;
		} );
		//빛줄기 자리는 칸 그림 안에서 x + y/2. 반 픽셀 간격으로 구우면 꺾이는 곳이 모두 맞는다
		band = Baked.get( "glass band " + key, () -> new Baked.Band( glass, 0, TileArt.SIZE, (int) (SPAN * 2), 0, 0.5f, true,
				BAND, true, ( p, at ) -> {
					float d = ((p.x + p.y * 0.5f - at) % SPAN + SPAN) % SPAN;
					return Math.min( d, SPAN - d );
				} ) );
		this.glass = (Image) add( new Lit( art ) );
		bandA = (Baked.Strip) add( new Baked.Strip( band.texture ) );
		bandB = (Baked.Strip) add( new Baked.Strip( band.texture ) );
		for (Image i : new Image[]{this.glass, bandA, bandB}) {
			i.x = left;
			i.y = top;
		}
		offset = left + top * 0.5f;
		tick( 0 );
	}

	@Override
	protected void tick( float dt ) {
		//층 전체가 같은 시계를 따라야 이웃한 유리를 줄기가 이어서 훑는다
		float t = Game.timeTotal;
		glass.alpha( 0.18f + 0.06f * (float) Math.sin( 2 * Math.PI * t / PERIOD ) );
		float sweep = (t / PERIOD) * SPAN;
		band.show( bandA, bandB, ((sweep - offset) % SPAN + SPAN) % SPAN, 0.55f );
	}
}
