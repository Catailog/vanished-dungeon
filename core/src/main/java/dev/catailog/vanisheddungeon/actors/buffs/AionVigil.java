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

package dev.catailog.vanisheddungeon.actors.buffs;

import dev.catailog.vanisheddungeon.Legacy;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.actors.mobs.Aion;
import dev.catailog.vanisheddungeon.levels.LastLevel;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.utils.Bundle;

public class AionVigil extends Buff {

	public static final int CALL_TURN = 1000;
	private static final int CHIMES = 3;

	{
		type = buffType.NEUTRAL;
		revivePersists = true;
	}

	private int turns = 0;

	public static int callTurn() {
		return CALL_TURN - Legacy.Upgrade.AION_TURNS.value( Legacy.active( Legacy.Upgrade.AION_TURNS ) );
	}

	public void callNextTurn() {
		turns = callTurn() - 1;
	}

	@Override
	public boolean act() {
		spend( TICK );

		if (Statistics.aionDone) {
			detach();
			return true;
		}

		if (!(Dungeon.level instanceof LastLevel)) {
			turns = 0;
			return true;
		}

		if (Aion.fightActive()) return true;

		turns++;
		for (int i = 1; i <= CHIMES; i++) {
			if (turns == callTurn() * i / (CHIMES + 1)) {
				GLog.w( GLog.MONSTER, Messages.get( this, "chime_" + i ) );
			}
		}

		if (turns >= callTurn()) {
			turns = 0;
			Aion.begin();
		}
		return true;
	}

	private static final String TURNS = "turns";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( TURNS, turns );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		turns = bundle.getInt( TURNS );
	}
}
