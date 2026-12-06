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

import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.PseudoPixel;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

//타일 그림의 룬 비석 앞면은 비어 있고, 비석마다 다른 룬은 여기서 그린다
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

	public static final int COUNT = RUNES.length;

	//어두운 획, 밝은 획, 둘레 조명
	public static final int[] COLORS = { 0x24567A, 0xA8EAFF, 0x5AC8F0 };

	//빛이 위 획에서 아래 획으로 번지는 시간(줄마다)
	private static final float ROW_DELAY = 0.07f;
	//숨 한 번의 길이. 비석마다 셋 중 하나
	private static final float[] PERIODS = { 2.78f, 3.2f, 3.62f };
	//한 번 숨 쉬는 동안 차오르는 몫. 나머지 동안 천천히 가라앉는다
	private static final float RISE = 0.35f;
	private static final float FLASH_TIME = 1f;

	private static final float RADIUS = 7, STRONG_RADIUS = 12;
	//색이 다른 비석은 가라앉아도 이만큼은 남아 색이 보임
	private static final float STRONG_LEAST = 0.35f;

	private final Level level;
	private final int pos;
	private final PseudoPixel[] pixels;
	private final int[] rows;
	private final float[] strength;
	private final PointF center;
	private Lighting.Light light;
	private int[] colors;
	private boolean strong;
	private final float period;
	private float time;
	private float flash = 0;

	public RuneGlow( Level level, int pos ) {
		this.level = level;
		this.pos = pos;

		colors = level.runeColors( pos );
		int[] rune = RUNES[level.runeAt( pos )];
		PointF cell = DungeonTilemap.tileToWorld( pos );
		pixels = new PseudoPixel[rune.length];
		rows = new int[rune.length];
		strength = new float[rune.length];
		float cx = 0, cy = 0;
		for (int i = 0; i < rune.length; i++) {
			int x = rune[i] & 15, y = (rune[i] >> 4) & 15;
			rows[i] = y;
			strength[i] = (rune[i] >> 8) != 0 ? 1f : 0.55f;
			pixels[i] = (PseudoPixel) add( new PseudoPixel( cell.x + x, cell.y + y, colors[0] ) );
			cx += x + 0.5f;
			cy += y + 0.5f;
		}
		center = new PointF( cell.x + cx / rune.length, cell.y + cy / rune.length );
		shine();

		period = PERIODS[Random.Int( PERIODS.length )];
		time = Random.Float( period );
		paint();
	}

	private void shine() {
		if (light != null) light.killAndErase();
		strong = colors != COLORS;
		light = (Lighting.Light) add( new Lighting.Light( strong ? STRONG_RADIUS : RADIUS, colors[2] ) );
		light.point( center.x, center.y );
	}

	public void flash() {
		flash = FLASH_TIME;
	}

	@Override
	public void update() {
		//부서지면 효과도 사라진다
		if (!level.runeStele( pos )) {
			killAndErase();
			return;
		}
		if (pos < level.heroFOV.length && level.heroFOV[pos]) {
			time += Game.elapsed;
			flash = Math.max( 0, flash - Game.elapsed );
			paint();
		}
		super.update();
	}

	private void paint() {
		int[] now = level.runeColors( pos );
		if (now != colors) {
			colors = now;
			shine();
		}
		float peak = 0;
		float flashed = flash / FLASH_TIME;
		for (int i = 0; i < pixels.length; i++) {
			float breath = breath( time - rows[i] * ROW_DELAY );
			if (strong) breath = STRONG_LEAST + (1 - STRONG_LEAST) * breath;
			float b = Math.max( flashed, breath * strength[i] );
			pixels[i].color( mix( colors[0], colors[1], b ) );
			peak = Math.max( peak, b );
		}
		light.alpha( (strong ? 0.04f + 0.32f * peak : 0.04f + 0.16f * peak) + 0.4f * flashed );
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
