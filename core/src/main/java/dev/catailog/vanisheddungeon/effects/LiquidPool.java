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

import com.watabou.noosa.Game;
import com.watabou.utils.RectF;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.effects.particles.DrawnParticle;

import java.util.Arrays;

//바닥에 고인 끈끈이. 이웃한 칸끼리 한 웅덩이로 이어지고, 군데군데 방울이 올라왔다 터진다
//바닥에 고인 액체. 끈끈이와 약액이 모양을 함께 쓰고 색과 비치는 정도만 다르다
public class LiquidPool extends CellSheet {

	private static final float FRAME_TIME = 0.12f, ALPHA = 0.5f, FADE = 0.4f;
	private static final int TILE = DrawnParticle.SIZE, HALF = TILE / 2, SHEET_TOP = DrawnParticle.GLUE * TILE;
	private static final int ALONE = 0, BESIDE = 1, STACKED = 2, INNER = 3, FULL = 4, BUBBLE = 5, BUBBLES = 3;
	//방울이 한 번 올라왔다 터지는 데 두 장면씩, 나머지 시간은 잔잔함
	private static final int BUBBLE_CYCLE = 24;
	private static final int FLOW_FRAMES = 8, FLOW_TICKS = 3;

	private final Blob liquid;
	private final float density;
	private final boolean bubbling;
	//장면마다 한 벌. 끈끈이는 한 장면뿐
	private final RectF[][][][] corners;
	private final RectF[] bubbles = new RectF[BUBBLES];
	private int[] shown = new int[0];
	private boolean[] pool;

	public static LiquidPool glue( Blob glue ) {
		return new LiquidPool( glue, Assets.Effects.PARTICLES, DrawnParticle.GLUE_POOL, 1, ALPHA );
	}

	//예전 모습에서는 무늬가 흐르지 않는다
	public static LiquidPool reagent( Blob reagent ) {
		return new LiquidPool( reagent, Assets.Effects.REAGENT_POOL, 0, EffectLook.classic() ? 1 : FLOW_FRAMES, 0.5f );
	}

	private LiquidPool( Blob liquid, String sheet, int row, int frames, float density ) {
		super( sheet, FRAME_TIME );
		this.liquid = liquid;
		this.density = density;
		bubbling = sheet.equals( Assets.Effects.PARTICLES );
		corners = new RectF[frames][FULL + 1][DrawnParticle.FRAMES][4];
		for (int f = 0; f < frames; f++) {
			for (int look = 0; look <= FULL; look++) {
				for (int i = 0; i < DrawnParticle.FRAMES; i++) {
					for (int c = 0; c < 4; c++) corners[f][look][i][c] = pixels( i * TILE + c % 2 * HALF, (row + f * (FULL + 1) + look) * TILE + c / 2 * HALF, HALF );
				}
			}
		}
		if (bubbling) for (int i = 0; i < BUBBLES; i++) bubbles[i] = pixels( (BUBBLE + i) * TILE, SHEET_TOP, TILE );
		alpha( 0 );
	}

	@Override
	public void update() {
		super.update();
		float step = Game.elapsed / FADE * density;
		am = liquid.volume > 0 ? Math.min( density, am + step ) : Math.max( 0, am - step );
	}

	@Override
	protected int pieces() {
		return 5;
	}

	//마른 뒤에는 마지막 모습 그대로 옅어짐
	@Override
	protected int[] cells() {
		if (liquid.volume <= 0) return am > 0 ? shown : new int[0];
		pool = new boolean[liquid.cur.length];
		int[] cells = new int[pool.length];
		int count = 0;
		for (int cell = 0; cell < cells.length; cell++) {
			pool[cell] = liquid.cur[cell] > 0;
			if (pool[cell] && Dungeon.level.heroFOV[cell]) cells[count++] = cell;
		}
		return shown = Arrays.copyOf( cells, count );
	}

	@Override
	protected void put( int cell, int tick ) {
		int w = Dungeon.level.width(), left = cell % w * TILE, top = cell / w * TILE;
		//무늬가 가로 네 칸, 세로 두 칸에 걸쳐 이어짐
		int piece = cell % w % 4 + cell / w % 2 * 4;
		for (int c = 0; c < 4; c++) {
			int x = c % 2 == 0 ? -1 : 1, y = c / 2 == 0 ? -w : w;
			boolean beside = pool[cell + x], stacked = pool[cell + y];
			int look = beside && stacked ? pool[cell + x + y] ? FULL : INNER : beside ? BESIDE : stacked ? STACKED : ALONE;
			put( corners[tick / FLOW_TICKS % corners.length][look][piece][c], left + c % 2 * HALF, top + c / 2 * HALF, HALF, false );
		}
		int age = (tick + cell * 7) % BUBBLE_CYCLE / 2;
		if (bubbling && age < BUBBLES) put( bubbles[age], left + aside( cell * 5 % 7 - 3, cell, 1 ), top + aside( cell * 3 % 7 - 3, cell, w ), TILE, false );
	}

	//가장자리에서는 방울이 웅덩이 밖으로 나가지 않게 함
	private int aside( int shift, int cell, int step ) {
		return pool[shift < 0 ? cell - step : cell + step] ? shift : 0;
	}
}
