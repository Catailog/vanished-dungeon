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
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.sprites.RatSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class WanderingDummy extends TargetDummy {

	private static final int ROAM = 2;

	private int home = -1;

	{
		spriteClass = RatSprite.class;

		WANDERING = new Wandering() {
			@Override
			protected int randomDestination() {
				for (int tries = 0; tries < 20; tries++) {
					int cell = home + Random.IntRange( -ROAM, ROAM ) + Random.IntRange( -ROAM, ROAM ) * Dungeon.level.width();
					if (cell >= 0 && cell < Dungeon.level.length() && Dungeon.level.passable[cell]
							&& Dungeon.level.traps.get( cell ) == null && Actor.findChar( cell ) == null
							&& Dungeon.level.distance( cell, home ) <= ROAM) {
						return cell;
					}
				}
				return home;
			}
		};
		state = WANDERING;
	}

	@Override
	protected void onAdd() {
		super.onAdd();
		if (home == -1) home = pos;
	}

	@Override
	protected Char chooseEnemy() {
		return null;
	}

	@Override
	public void beckon( int cell ) {
		target = cell;
	}

	@Override
	protected boolean act() {
		if (state != WANDERING && paralysed <= 0) state = WANDERING;
		return super.act();
	}

	private static final String HOME = "home";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( HOME, home );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		home = bundle.getInt( HOME );
	}
}
