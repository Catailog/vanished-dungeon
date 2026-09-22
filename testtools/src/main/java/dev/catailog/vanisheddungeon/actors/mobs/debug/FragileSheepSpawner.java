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
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.levels.TrainingGroundsLevel;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import com.watabou.utils.Bundle;
import com.watabou.utils.Reflection;

public class FragileSheepSpawner extends Actor {

	private static final Class<? extends FragileSheep>[] SHEEP_CLASSES = new Class[]{
			FragileSheep.class, EliteFragileSheep.class, BossFragileSheep.class
	};

	private int[] positions;

	public FragileSheepSpawner() {}

	public FragileSheepSpawner(int[] positions) {
		this.positions = positions;
	}

	@Override
	protected boolean act() {
		for (int i = 0; i < SHEEP_CLASSES.length; i++) {
			boolean alive = false;
			for (Mob m : Dungeon.level.mobs) {
				if (m.getClass() == SHEEP_CLASSES[i]) {
					alive = true;
					break;
				}
			}

			int pos = positions[i];
			if (!alive && Dungeon.level.passable[pos] && Actor.findChar(pos) == null) {
				FragileSheep sheep = Reflection.newInstance(SHEEP_CLASSES[i]);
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
		if (bundle.contains(POSITIONS)) {
			positions = bundle.getIntArray(POSITIONS);
		} else {
			positions = TrainingGroundsLevel.fragileSheepCells();
		}
	}
}
