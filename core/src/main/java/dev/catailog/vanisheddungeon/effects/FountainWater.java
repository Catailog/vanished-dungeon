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

//도시 돌 분수대의 물: 물줄기는 아래로 흘러내리고 물받이 수면은 가운데서 바깥으로 잔물결이 퍼진다
public class FountainWater extends Group {

	//분수대 그림의 물 픽셀. 값은 x | (y + 8) << 4 | 고인 물 << 9, y는 분수대 칸 위쪽 기준(위 칸은 음수)
	private static final int[] WATER = {
			70, 71, 72, 73, 100, 107, 116, 123, 132, 139, 147, 156, 163, 172, 179, 692, 693, 694, 697, 698, 699, 188,
			707, 708, 709, 710, 713, 714, 715, 716, 723, 724, 725, 726, 727, 728, 729, 730, 731, 732
	};

	private static final int STREAM_DARK = 0x4A90B8;
	private static final int STREAM_LIGHT = 0xD0F0FC;
	private static final int POOL_DARK = 0x2E6A90;
	private static final int POOL_LIGHT = 0x5C9EC6;

	//물줄기가 한 줄 내려가는 데 걸리는 시간
	private static final float FLOW = 0.09f;
	//잔물결 한 번이 퍼지는 시간
	private static final float RIPPLE = 1.4f;
	private static final float POOL_CENTRE_X = 8f, POOL_CENTRE_Y = 2.5f;

	private final int pos;
	private final PseudoPixel[] pixels = new PseudoPixel[WATER.length];
	private float time;

	public FountainWater( int pos ) {
		this.pos = pos;
		PointF cell = DungeonTilemap.tileToWorld( pos );
		for (int i = 0; i < WATER.length; i++) {
			int x = WATER[i] & 15, y = ((WATER[i] >> 4) & 31) - 8;
			pixels[i] = (PseudoPixel) add( new PseudoPixel( cell.x + x, cell.y + y, STREAM_DARK ) );
		}
		time = Random.Float( RIPPLE );
		paint();
	}

	@Override
	public void update() {
		//부서지면 효과도 사라진다
		if (Dungeon.level.map[pos] != Terrain.REGION_DECO) {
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
		for (int i = 0; i < WATER.length; i++) {
			int x = WATER[i] & 15, y = ((WATER[i] >> 4) & 31) - 8;
			if ((WATER[i] >> 9) == 0) {
				//밝은 물방울 띠가 FLOW마다 한 줄씩 내려간다
				float u = frac( time / (FLOW * 4) - y / 4f );
				pixels[i].color( mix( STREAM_DARK, STREAM_LIGHT, u < 0.5f ? 1 - u * 2 : 0 ) );
			} else {
				float d = (float) Math.hypot( (x + 0.5f - POOL_CENTRE_X) / 2.6f, y + 0.5f - POOL_CENTRE_Y );
				float u = frac( time / RIPPLE - d / 3f );
				pixels[i].color( mix( POOL_DARK, POOL_LIGHT, 0.5f - 0.5f * (float) Math.cos( 2 * Math.PI * u ) ) );
			}
		}
	}

	private static float frac( float v ) {
		return v - (float) Math.floor( v );
	}

	private static int mix( int a, int b, float t ) {
		int r = Math.round( ((a >> 16) & 0xFF) + (((b >> 16) & 0xFF) - ((a >> 16) & 0xFF)) * t );
		int g = Math.round( ((a >> 8) & 0xFF) + (((b >> 8) & 0xFF) - ((a >> 8) & 0xFF)) * t );
		int bl = Math.round( (a & 0xFF) + ((b & 0xFF) - (a & 0xFF)) * t );
		return (r << 16) | (g << 8) | bl;
	}
}
