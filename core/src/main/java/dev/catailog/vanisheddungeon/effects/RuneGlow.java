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

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.PseudoPixel;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

//룬 비석 앞면은 비어 있고, 룬은 칸마다 던전 시드로 고른 하나를 여기서 그린다
public class RuneGlow extends Group {

	//원작 주문서 열두 장의 룬. 값은 x | y << 4 | 진한 획 << 8, 비석 칸 왼쪽 위 기준
	private static final int[][] RUNES = {
			{262, 265, 278, 281, 294, 296, 41, 310, 311, 56, 326, 342},
			{265, 22, 281, 294, 295, 297, 310, 312, 313, 326, 73, 342},
			{262, 7, 278, 279, 24, 294, 296, 310, 326, 342},
			{278, 279, 280, 281, 294, 297, 310, 313, 326, 327, 328, 329},
			{261, 265, 278, 280, 295, 311, 326, 328, 341, 345},
			{262, 263, 278, 280, 294, 297, 310, 55, 312, 326, 329, 342, 345},
			{263, 279, 295, 311, 327, 343},
			{261, 263, 265, 277, 279, 281, 294, 295, 296, 311, 327, 343},
			{263, 21, 279, 294, 295, 311, 312, 327, 73, 343},
			{262, 278, 279, 280, 294, 310, 311, 312, 326, 342},
			{263, 264, 278, 281, 38, 41, 311, 312, 326, 329, 342, 345},
			{263, 278, 279, 280, 293, 295, 297, 311, 327, 343},
	};

	private static final int DIM = 0x24567A;
	private static final int BRIGHT = 0xA8EAFF;
	private static final int LIGHT = 0x5AC8F0;

	//빛이 위 획에서 아래 획으로 번지는 시간(줄마다)
	private static final float ROW_DELAY = 0.07f;
	//한 번 숨 쉬는 동안 차오르는 몫. 나머지 동안 천천히 가라앉는다
	private static final float RISE = 0.35f;

	private final int pos;
	private final PseudoPixel[] pixels;
	private final int[] rows;
	private final float[] strength;
	private final Lighting.Light light;
	private final float period;
	private float time;

	public RuneGlow( int pos ) {
		this.pos = pos;

		Random.pushGenerator( Dungeon.seedCurDepth() + pos );
		int[] rune = RUNES[Random.Int( RUNES.length )];
		Random.popGenerator();

		PointF cell = DungeonTilemap.tileToWorld( pos );
		pixels = new PseudoPixel[rune.length];
		rows = new int[rune.length];
		strength = new float[rune.length];
		float cx = 0, cy = 0;
		for (int i = 0; i < rune.length; i++) {
			int x = rune[i] & 15, y = (rune[i] >> 4) & 15;
			rows[i] = y;
			strength[i] = (rune[i] >> 8) != 0 ? 1f : 0.55f;
			pixels[i] = (PseudoPixel) add( new PseudoPixel( cell.x + x, cell.y + y, DIM ) );
			cx += x + 0.5f;
			cy += y + 0.5f;
		}
		light = (Lighting.Light) add( new Lighting.Light( 7, LIGHT ) );
		light.point( cell.x + cx / rune.length, cell.y + cy / rune.length );

		period = 3.2f * Random.Float( 0.85f, 1.15f );
		time = Random.Float( period );
		paint();
	}

	@Override
	public void update() {
		//부서지면 효과도 사라진다
		if (Dungeon.level.map[pos] != Terrain.STATUE_SP) {
			killAndErase();
			return;
		}
		if (pos < Dungeon.level.heroFOV.length && Dungeon.level.heroFOV[pos]) {
			time += Game.elapsed;
			paint();
		}
		super.update();
	}

	private void paint() {
		float peak = 0;
		for (int i = 0; i < pixels.length; i++) {
			float b = breath( time - rows[i] * ROW_DELAY ) * strength[i];
			pixels[i].color( mix( DIM, BRIGHT, b ) );
			peak = Math.max( peak, b );
		}
		light.alpha( 0.04f + 0.16f * peak );
	}

	//빨리 차오르고 천천히 가라앉는 0에서 1 사이 값
	private float breath( float t ) {
		float u = ((t % period) + period) % period / period;
		float k = u < RISE ? u / RISE : 1 - (u - RISE) / (1 - RISE);
		return 0.5f - 0.5f * (float) Math.cos( Math.PI * k );
	}

	private static int mix( int a, int b, float t ) {
		int r = Math.round( ((a >> 16) & 0xFF) + (((b >> 16) & 0xFF) - ((a >> 16) & 0xFF)) * t );
		int g = Math.round( ((a >> 8) & 0xFF) + (((b >> 8) & 0xFF) - ((a >> 8) & 0xFF)) * t );
		int bl = Math.round( (a & 0xFF) + ((b & 0xFF) - (a & 0xFF)) * t );
		return (r << 16) | (g << 8) | bl;
	}
}
