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

import com.badlogic.gdx.graphics.Pixmap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.Random;
import com.watabou.utils.RectF;

import java.util.HashMap;
import java.util.HashSet;

//새 소식 관중 줄 아이콘: 관중석 그림(지붕 칸과 아래 칸을 붙인 것) 위에서 악마들이 게임의 환호(CrowdDemons)와 같이 들썩인다
public class CrowdCheerIcon extends Image {

	private static final int S = TileArt.SIZE;

	private final HashMap<Integer, Integer> art = new HashMap<>();
	private final HashMap<Integer, Integer> background = new HashMap<>();
	private final Baked.Own canvas = new Baked.Own( S, 2 * S );
	private final int[] lift = new int[CrowdDemons.HEAD.length], look = new int[CrowdDemons.HEAD.length];
	private final float[] cheerPeriod = new float[CrowdDemons.HEAD.length], cheerOffset = new float[CrowdDemons.HEAD.length];
	private float time;
	private int drawn = -1;

	//stand는 16x32 관중석 그림을 텍스처로 가진 아이콘이고, 그 그림 칸(잘라 낸 자리)을 그대로 보여 준다
	public CrowdCheerIcon( Image stand ){
		super();
		Pixmap src = stand.texture.bitmap;
		for (int y = -S; y < S; y++) {
			for (int x = 0; x < S; x++) {
				int c = src.getPixel( x, y + S );
				art.put( CrowdDemons.key( x, y ), (c >>> 8) | (c << 24) );
			}
		}
		HashSet<Integer> demons = new HashSet<>();
		for (int d = 0; d < CrowdDemons.HEAD.length; d++) demons.addAll( CrowdDemons.demon( d ) );
		for (int d = 0; d < CrowdDemons.HEAD.length; d++) {
			for (int k : CrowdDemons.footprint( d )) background.put( k, rowColour( k / 64 - 32, demons ) );
			Beats.Track looks = CrowdDemons.LOOKS.track();
			look[d] = looks.index( looks.previous(), 0, 3 ) - 1;
			cheerPeriod[d] = CrowdDemons.CHEER_PERIODS[Beats.pick()];
			cheerOffset[d] = Random.Float( cheerPeriod[d] );
		}
		texture( canvas.texture );
		//들썩이면 뿔이 한 줄 올라가므로 위로 한 줄 더 보여 준다
		RectF f = stand.frame();
		frame( new RectF( f.left, Math.max( 0, f.top - 1f / (2 * S) ), f.right, f.bottom ) );
		redraw();
	}

	//들썩인 악마가 비운 자리를 채울 색: 악마를 뺀 그 줄에서 가장 많은 색
	private int rowColour( int y, HashSet<Integer> demons ) {
		HashMap<Integer, Integer> count = new HashMap<>();
		int best = 0, bestN = -1;
		for (int x = 0; x < S; x++) {
			int k = CrowdDemons.key( x, y );
			if (demons.contains( k )) continue;
			int c = art.get( k );
			int n = count.containsKey( c ) ? count.get( c ) + 1 : 1;
			count.put( c, n );
			if (n > bestN) { bestN = n; best = c; }
		}
		return best;
	}

	@Override
	public void update() {
		super.update();
		time += Game.elapsed;
		int state = 0;
		for (int d = 0; d < lift.length; d++) {
			lift[d] = (time + cheerOffset[d]) % cheerPeriod[d] < cheerPeriod[d] / 2 ? 1 : 0;
			state = state * 2 + lift[d];
		}
		if (state != drawn) redraw();
	}

	private void redraw() {
		int state = 0;
		for (int l : lift) state = state * 2 + l;
		drawn = state;
		canvas.clear();
		for (int k : art.keySet()) put( k, art.get( k ) );
		for (int d = 0; d < lift.length; d++) {
			for (int k : CrowdDemons.footprint( d )) put( k, background.get( k ) );
		}
		for (int d = 0; d < lift.length; d++) {
			int dy = -lift[d];
			int eye = CrowdDemons.key( CrowdDemons.HEAD[d][0] + 1, CrowdDemons.HEAD[d][1] + 1 );
			for (int k : CrowdDemons.demon( d )) put( k + dy * 64, k == eye ? CrowdDemons.MID : art.get( k ) );
			put( eye + look[d] + dy * 64, art.get( eye ) );
		}
		canvas.upload();
	}

	private void put( int k, int argb ) {
		int x = k % 64, y = k / 64 - 32;
		if (y < -S || y >= S) return;
		canvas.put( x, y + S, argb );
	}

	@Override
	public void destroy() {
		super.destroy();
		canvas.delete();
	}
}
