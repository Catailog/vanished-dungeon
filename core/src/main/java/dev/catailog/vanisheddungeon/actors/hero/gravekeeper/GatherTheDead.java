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

package dev.catailog.vanisheddungeon.actors.hero.gravekeeper;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.blobs.Corpse;
import dev.catailog.vanisheddungeon.actors.hero.GravekeeperTalents;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.items.artifacts.BookOfTheDead;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.HeroIcon;
import dev.catailog.vanisheddungeon.utils.GLog;

public class GatherTheDead extends TargetedBookSpell {

	public static final GatherTheDead INSTANCE = new GatherTheDead();

	@Override
	public int icon() {
		return HeroIcon.GATHER_THE_DEAD;
	}

	@Override
	public int usageCost( Hero hero ) {
		return 0;
	}

	@Override
	public String desc() {
		int range = GravekeeperTalents.gatherRange( Dungeon.hero );
		String text = range <= 0 ? Messages.get( this, "desc_underfoot" ) : Messages.get( this, "desc", range );
		return text + "\n\n" + costText( Dungeon.hero );
	}

	@Override
	protected void onTargetSelected( BookOfTheDead book, Hero hero, Integer target ) {
		if (target == null) return;

		if (Dungeon.level.distance( hero.pos, target ) > GravekeeperTalents.gatherRange( hero )) {
			GLog.w( Messages.get( this, "too_far" ) );
			return;
		}

		if (!Corpse.hasAt( target )) {
			GLog.w( Messages.get( this, "no_corpse" ) );
			return;
		}

		GravekeeperTalents.gather( hero, target );
	}
}
