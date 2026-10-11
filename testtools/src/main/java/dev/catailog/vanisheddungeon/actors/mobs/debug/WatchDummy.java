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

import dev.catailog.vanisheddungeon.sprites.ScorpioSprite;

public class WatchDummy extends TargetDummy {

	private static final int AWAKE_TURNS = 10;

	private int awake = 0;

	{
		spriteClass = ScorpioSprite.class;

		HUNTING = new Hunting() {
			@Override
			public boolean act( boolean enemyInFOV, boolean justAlerted ) {
				enemySeen = enemyInFOV;
				spend( TICK );
				return true;
			}
		};
		state = SLEEPING;
	}

	@Override
	protected AiState homeState() {
		return null;
	}

	@Override
	protected boolean act() {
		if (state == SLEEPING) {
			awake = 0;
		} else if (++awake >= AWAKE_TURNS && paralysed <= 0) {
			awake = 0;
			state = SLEEPING;
		}
		return super.act();
	}

	@Override
	public void beckon( int cell ) {
		notice();
		if (state != HUNTING) state = WANDERING;
		target = cell;
	}
}
