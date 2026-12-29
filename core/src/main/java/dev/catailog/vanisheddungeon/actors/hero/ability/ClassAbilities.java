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

package dev.catailog.vanisheddungeon.actors.hero.ability;

import dev.catailog.vanisheddungeon.actors.hero.Hero;

import java.util.ArrayList;

public class ClassAbilities {

	private ClassAbilities() {
	}

	public static ArrayList<ClassAbility> of( Hero hero ) {
		ArrayList<ClassAbility> all = new ArrayList<>();
		switch (hero.heroClass) {
			case GAMBLER:
				GamblerAbilities.addTo( all );
				break;
			case PIRATE:
				PirateAbilities.addTo( all );
				break;
			case HEXBLADE:
				HexbladeAbilities.addTo( all );
				break;
			default:
				break;
		}
		ArrayList<ClassAbility> unlocked = new ArrayList<>();
		for (ClassAbility ability : all) {
			if (ability.unlocked( hero )) unlocked.add( ability );
		}
		return unlocked;
	}
}
