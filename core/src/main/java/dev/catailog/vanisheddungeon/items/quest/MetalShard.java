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

package dev.catailog.vanisheddungeon.items.quest;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.levels.features.Chasm;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

public class MetalShard extends Item {
	
	{
		image = ItemSpriteSheet.SHARD;
		stackable = true;
	}
	
	@Override
	public boolean isUpgradable() {
		return false;
	}
	
	@Override
	public boolean isIdentified() {
		return true;
	}
	
	@Override
	public int value() {
		return quantity * 50;
	}

	@Override
	public int energyVal() {
		return quantity * 3;
	}

	//보스가 남기는 양: 2개 60%, 3개 30%, 4개 10%. 평균 2.5개
	public static int bossDropAmount() {
		return Random.chances( new float[]{0, 0, 6, 3, 1} );
	}

	public static void scatter( Class<? extends MetalShard> type, int amount, int pos ) {
		ArrayList<Integer> cells = new ArrayList<>();
		for (int i : PathFinder.NEIGHBOURS8) {
			if (Dungeon.level.passable[pos + i]) cells.add( pos + i );
		}
		//낭떠러지 한가운데로 떨어졌으면 둘레에 바닥이 없다
		if (cells.isEmpty()) {
			int ground = Chasm.nearestGround( pos );
			cells.add( ground == -1 ? pos : ground );
		}
		for (int i = 0; i < amount; i++){
			Mob.dropLoot( Reflection.newInstance( type ), Random.element( cells ) ).sprite.drop( pos );
		}
	}
}
