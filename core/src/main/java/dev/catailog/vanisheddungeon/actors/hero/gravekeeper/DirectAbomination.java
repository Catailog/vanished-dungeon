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
import dev.catailog.vanisheddungeon.actors.hero.GravekeeperTalents;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.actors.mobs.Abomination;
import dev.catailog.vanisheddungeon.items.artifacts.BookOfTheDead;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.HeroIcon;

public class DirectAbomination extends TargetedBookSpell {

	public static final DirectAbomination INSTANCE = new DirectAbomination();

	@Override
	public int icon() {
		return HeroIcon.DIRECT_ABOMINATION;
	}

	@Override
	public int usageCost( Hero hero ) {
		return 0;
	}

	@Override
	public String cannotText( Hero hero ) {
		String why = unlearnedText( hero, Talent.STITCHED_BODY );
		if (why != null) return why;
		return GravekeeperTalents.abomination() == null ? Messages.get( HookedHand.class, "no_abomination" ) : null;
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc" ) + "\n\n" + costText( Dungeon.hero );
	}

	@Override
	protected void onTargetSelected( BookOfTheDead book, Hero hero, Integer target ) {
		Abomination abomination = GravekeeperTalents.abomination();
		if (target == null || abomination == null) return;
		abomination.directTo( target );
		hero.next();
	}
}
