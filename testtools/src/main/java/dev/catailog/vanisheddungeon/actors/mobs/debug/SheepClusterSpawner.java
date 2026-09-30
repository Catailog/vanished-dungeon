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

package dev.catailog.vanisheddungeon.actors.mobs.debug;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.levels.TrainingGroundsLevel;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import com.watabou.utils.Bundle;

public class SheepClusterSpawner extends Actor {

	private int[] positions;

	public SheepClusterSpawner() {}

	public SheepClusterSpawner(int[] positions) {
		this.positions = positions;
	}

	@Override
	protected boolean act() {
		for (int pos : positions) {
			if (Dungeon.level.passable[pos] && Actor.findChar(pos) == null) {
				FragileSheep sheep = new FragileSheep();
				sheep.pos = pos;
				GameScene.add(sheep);
				Dungeon.level.occupyCell(sheep);
			}
		}

		spend(TICK);
		return true;
	}

	private static final String POSITIONS = "positions";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(POSITIONS, positions);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		positions = bundle.contains(POSITIONS) ? bundle.getIntArray(POSITIONS) : TrainingGroundsLevel.sheepClusterCells();
	}
}
