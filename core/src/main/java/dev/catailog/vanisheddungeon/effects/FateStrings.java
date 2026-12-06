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

import dev.catailog.vanisheddungeon.actors.mobs.Moirai;
import dev.catailog.vanisheddungeon.levels.MoiraiLevel;
import com.watabou.noosa.Game;
import com.watabou.utils.PointF;

import java.util.ArrayList;

//걸린 실을 비석에서 벽까지 줄째로 그림. 장애물과 캐릭터 위를 그대로 지나가고 보이는 칸만 그림
public class FateStrings extends Strokes {

	private static final float FLASH_TIME = 0.4f;

	private final MoiraiLevel level;
	private float flash = 0;

	private int[][] known = null;
	private final ArrayList<ArrayList<Integer>> cells = new ArrayList<>();

	public FateStrings( MoiraiLevel level ) {
		this.level = level;
	}

	public void flash() {
		flash = FLASH_TIME;
	}

	@Override
	public void update() {
		super.update();
		flash = Math.max( 0, flash - Game.elapsed );
	}

	@Override
	public void draw() {
		super.draw();
		int[][] strings = level.strings();
		if (strings == null) return;
		if (strings != known) {
			known = strings;
			cells.clear();
			for (int[] s : strings) cells.add( s == null ? null : Moirai.line( s[0], s[1] ) );
		}
		for (int i = 0; i < strings.length; i++) {
			if (strings[i] == null) continue;
			for (int cell : cells.get( i )) {
				if (!level.heroFOV[cell]) continue;
				PointF[] ends = StringArt.share( strings[i][0], strings[i][1], cell );
				if (ends == null) continue;
				for (int layer = 0; layer < StringArt.THICKNESS.length; layer++) {
					stroke( ends[0].x, ends[0].y, ends[1].x - ends[0].x, ends[1].y - ends[0].y, StringArt.THICKNESS[layer], flash > 0 ? 0xFFFFFF : StringArt.color( i, layer ), 1 );
				}
			}
		}
	}
}
