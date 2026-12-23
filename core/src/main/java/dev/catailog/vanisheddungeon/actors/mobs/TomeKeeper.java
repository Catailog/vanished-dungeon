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

package dev.catailog.vanisheddungeon.actors.mobs;

import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.actors.buffs.Burning;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Wandmaker;
import dev.catailog.vanisheddungeon.items.quest.ForbiddenLedger;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.TomeKeeperSprite;
import dev.catailog.vanisheddungeon.utils.GLog;

public class TomeKeeper extends DriftingTome {

	private static final int QUEST_SCORE = 2000;

	{
		spriteClass = TomeKeeperSprite.class;

		HP = HT = 50;
		defenseSkill = 14;

		EXP = 9;
		maxLvl = 20;

		lootChance = 0;

		item = new ForbiddenLedger();

		properties.add( Property.ELITE );
	}

	@Override
	protected void announceBurnedItem() {
		if (item instanceof ForbiddenLedger) {
			Wandmaker.Quest.burnLedger();
			GLog.n( GLog.MONSTER | GLog.ITEM, Messages.get( this, "ledger_burned" ) );
		} else {
			super.announceBurnedItem();
		}
	}

	@Override
	protected void onGone() {
		if (item instanceof ForbiddenLedger) dropHeldItem();
	}

	@Override
	protected void dropHeldItem() {
		if (item instanceof ForbiddenLedger && buff( Burning.class ) == null) {
			Statistics.questScores[1] += QUEST_SCORE;
		}
		super.dropHeldItem();
	}
}
