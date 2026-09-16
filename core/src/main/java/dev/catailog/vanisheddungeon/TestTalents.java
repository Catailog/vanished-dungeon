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

package dev.catailog.vanisheddungeon;

import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.HeroClass;
import dev.catailog.vanisheddungeon.actors.hero.HeroMastery;
import dev.catailog.vanisheddungeon.actors.hero.HeroSubClass;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.actors.hero.abilities.ArmorAbility;

public final class TestTalents {

	private TestTalents(){}

	public static void unlockAll( Hero hero ) {
		for (HeroSubClass sub : hero.heroClass.subClasses()) {
			Talent.initSubclassTalents( sub, hero.talents );
		}

		if (hero.heroClass == HeroClass.HEXBLADE) {
			for (HeroMastery mastery : HeroMastery.values()) {
				if (mastery != HeroMastery.NONE) {
					Talent.initMasteryTalents( mastery, hero.talents );
				}
			}
		} else {
			for (ArmorAbility ability : hero.heroClass.armorAbilities()) {
				Talent.initArmorTalents( ability, hero.talents );
			}
		}
	}
}
