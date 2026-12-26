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

package dev.catailog.vanisheddungeon.seedscan;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.hero.HeroClass;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.journal.DocumentPage;
import dev.catailog.vanisheddungeon.journal.Journal;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.utils.DungeonSeed;

//게임이 새 판을 열고 계단을 내려가듯 1층부터 차례로 짓는다. 앞 층에서 뽑은 것이 뒤 층에 이어지므로 건너뛸 수 없다.
//판의 상태를 그대로 덮어쓰므로, 게임 안에서는 SeedScan으로만 부른다
public final class Descent {

	public static final int LAST_FLOOR = 26;

	public HeroClass hero = HeroClass.WARRIOR;
	public int challenges = 0;

	private int depth;

	public void begin( long seed ) {
		Journal.rehearse();
		Dungeon.daily = Dungeon.dailyReplay = false;
		Dungeon.seed = seed;
		Dungeon.customSeedText = DungeonSeed.convertToCode( seed );
		Dungeon.newRun( challenges, hero );
		//곡옥과 오브를 잠든 채로 들고 내려간 것과 같다
		Dungeon.tenthBoss = null;
		Dungeon.twentiethBoss = null;
		depth = 0;
	}

	public Floor next() {
		Dungeon.depth = ++depth;
		Dungeon.branch = 0;
		Dungeon.level = Dungeon.newLevel();
		Floor floor = new Floor( Dungeon.level );
		takePages( Dungeon.level );
		return floor;
	}

	//플레이어가 지금까지 찾은 문서에서 시작해, 층에 놓인 쪽을 모두 줍는 것으로 친다
	private static void takePages( Level level ) {
		for (Heap heap : level.heaps.valueList()) {
			for (Item item : heap.items) {
				if (item instanceof DocumentPage) ((DocumentPage) item).document().findPage( ((DocumentPage) item).page() );
			}
		}
	}
}
