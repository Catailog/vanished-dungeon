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

import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.Random;

import java.util.HashMap;

public class CrowdDemons extends CellEffect {

	private static final int S = TileArt.SIZE;
	private static final float STEP = 0.05f;

	//관중석 그림(colosseum 시트의 지역 장식 칸) 안 악마 자리. y는 위 칸이 음수
	//{뿔 x, 뿔 y, ...}, 머리 왼쪽 위 x, y(3x3), 어깨 줄 y와 x 범위
	static final int[][] HORNS = {{1, -2, 5, -2}, {9, -2, 13, -2}, {5, 3, 9, 3}, {12, 3}, {0, 8, 4, 8}, {8, 8, 12, 8}};
	static final int[][] HEAD = {{2, -1}, {10, -1}, {6, 4}, {13, 4}, {1, 9}, {9, 9}};
	static final int[][] SHOULDERS = {{2, 1, 5}, {2, 9, 13}, {7, 5, 9}, {7, 12, 15}, {12, 0, 4}, {12, 8, 12}};
	static final int MID = 0xFF962826;

	private static final float HOP = 0.2f;
	private static final Beats HOPS = Beats.of( "crowd hop", 0, 3, STEP, 0 );
	//두리번: 값 하나로 눈 자리(왼쪽, 가운데, 오른쪽)를 고른다
	static final Beats LOOKS = Beats.of( "crowd look", 1, 2, STEP, 1 );
	//외치는 동안의 박자. 악마마다 셋 중 하나이고 엇갈림은 악마마다 따로다
	static final float[] CHEER_PERIODS = {0.25f, 0.3f, 0.35f};
	private static final float CHEER_TIME = 2f;

	private static float cheerUntil = -1;

	public static void cheer() {
		cheer( CHEER_TIME );
	}

	//이미 더 길게 환호하는 중이면 줄이지 않는다
	public static void cheer( float seconds ) {
		cheerUntil = Math.max( cheerUntil, Game.timeRunning + seconds );
	}

	private final boolean overhangDrawn;
	private final int[] cover = TileArt.cover;
	private final HashMap<Integer, Integer> art = new HashMap<>();
	private final HashMap<Integer, Integer> background = new HashMap<>();
	private final Baked.Own canvas = new Baked.Own( S, 2 * S );

	private final int[] lift = new int[HEAD.length], look = new int[HEAD.length];
	private final float[] hopEnd = new float[HEAD.length];
	private final Beats.Track[] hops = new Beats.Track[HEAD.length], looks = new Beats.Track[HEAD.length];
	private final float[] cheerPeriod = new float[HEAD.length], cheerOffset = new float[HEAD.length];
	private int step = -1;
	private int drawn = -1;

	public CrowdDemons( int pos, int lower, int upper, boolean overhangDrawn ) {
		super( pos );
		this.overhangDrawn = overhangDrawn;
		for (int y = -S; y < S; y++) {
			for (int x = 0; x < S; x++) {
				int c = y < 0 ? TileArt.argb( upper, x, y + S ) : TileArt.argb( lower, x, y );
				art.put( key( x, y ), c );
			}
		}
		for (int d = 0; d < HEAD.length; d++) {
			for (int k : footprint( d )) {
				int x = k % 64, y = k / 64 - 32;
				background.put( k, y < 0 ? TileArt.behindOverhang( pos, x, y ) : rowColour( lower, y ) );
			}
			hops[d] = HOPS.track();
			looks[d] = LOOKS.track();
			look[d] = looks[d].index( looks[d].previous(), 0, 3 ) - 1;
			cheerPeriod[d] = CHEER_PERIODS[Beats.pick()];
			cheerOffset[d] = Random.Float( cheerPeriod[d] );
			hopEnd[d] = -1;
		}
		Image image = new Image( canvas.texture );
		image.x = left;
		image.y = top - S;
		add( image );
		tick( 0 );
	}

	static int key( int x, int y ) {
		return (y + 32) * 64 + x;
	}

	static java.util.ArrayList<Integer> demon( int d ) {
		java.util.ArrayList<Integer> out = new java.util.ArrayList<>();
		for (int i = 0; i < HORNS[d].length; i += 2) out.add( key( HORNS[d][i], HORNS[d][i + 1] ) );
		for (int y = 0; y < 3; y++) for (int x = 0; x < 3; x++) out.add( key( HEAD[d][0] + x, HEAD[d][1] + y ) );
		for (int x = SHOULDERS[d][1]; x <= SHOULDERS[d][2]; x++) out.add( key( x, SHOULDERS[d][0] ) );
		return out;
	}

	static java.util.ArrayList<Integer> footprint( int d ) {
		java.util.ArrayList<Integer> out = new java.util.ArrayList<>();
		for (int k : demon( d )) {
			out.add( k );
			out.add( k - 64 );
		}
		return out;
	}

	//들썩인 악마가 비운 자리를 채울 색: 악마를 뺀 그 줄에서 가장 많은 색
	private int rowColour( int lower, int y ) {
		HashMap<Integer, Integer> count = new HashMap<>();
		java.util.HashSet<Integer> demons = new java.util.HashSet<>();
		for (int d = 0; d < HEAD.length; d++) demons.addAll( demon( d ) );
		int best = 0, bestN = -1;
		for (int x = 0; x < S; x++) {
			if (demons.contains( key( x, y ) )) continue;
			int c = TileArt.argb( lower, x, y );
			int n = count.containsKey( c ) ? count.get( c ) + 1 : 1;
			count.put( c, n );
			if (n > bestN) { bestN = n; best = c; }
		}
		return best;
	}

	@Override
	protected void tick( float dt ) {
		int now = (int) (time / STEP);
		if (now == step) return;
		float passed = step < 0 ? 0 : (now - step) * STEP;
		step = now;
		float t = now * STEP;

		boolean cheering = Game.timeRunning < cheerUntil;

		int state = 0;
		for (int d = 0; d < HEAD.length; d++) {
			if (cheering) {
				lift[d] = (t + cheerOffset[d]) % cheerPeriod[d] < cheerPeriod[d] / 2 ? 1 : 0;
			} else {
				hops[d].advance( passed );
				if (hops[d].latest() >= 0) hopEnd[d] = t + HOP;
				lift[d] = t < hopEnd[d] ? 1 : 0;
				looks[d].advance( passed );
				int e = looks[d].latest();
				if (e >= 0) look[d] = looks[d].index( e, 0, 3 ) - 1;
			}
			state = state * 6 + lift[d] * 3 + look[d] + 1;
		}
		if (state != drawn) {
			drawn = state;
			redraw();
		}
	}

	private void redraw() {
		canvas.clear();
		for (int d = 0; d < HEAD.length; d++) {
			for (int k : footprint( d )) put( k, background.get( k ) );
		}
		for (int d = 0; d < HEAD.length; d++) {
			int dy = -lift[d];
			int eye = key( HEAD[d][0] + 1, HEAD[d][1] + 1 );
			for (int k : demon( d )) put( k + dy * 64, k == eye ? MID : art.get( k ) );
			put( eye + look[d] + dy * 64, art.get( eye ) );
		}
		canvas.upload();
	}

	private void put( int k, int argb ) {
		int x = k % 64, y = k / 64 - 32;
		if (y < 0 ? !overhangDrawn : cover != null && TileArt.opaque( cover[x + y * S] )) return;
		canvas.put( x, y + S, argb );
	}

	@Override
	public void destroy() {
		super.destroy();
		canvas.delete();
	}
}
