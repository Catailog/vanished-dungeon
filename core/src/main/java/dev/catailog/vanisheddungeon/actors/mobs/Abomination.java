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

import dev.catailog.vanisheddungeon.items.artifacts.BookOfTheDead;
import dev.catailog.vanisheddungeon.sprites.AbominationSprite;
import com.watabou.utils.Bundle;

public class Abomination extends DeadMinion {

	{
		spriteClass = AbominationSprite.class;

		HP = HT = 40;
		defenseSkill = 3;
	}

	public int patch = 0;

	@Override
	public void setup( BookOfTheDead book, dev.catailog.vanisheddungeon.actors.hero.Hero hero, int cost ) {
		patch = book.patch;
		super.setup( book, hero, cost );
	}

	@Override
	public void refreshStats( BookOfTheDead book ) {
		patch = book.patch;
		super.refreshStats( book );
	}

	@Override
	protected void applyStats( BookOfTheDead book ) {
		HT = 40 + 10 * level + 5 * patch;
		defenseSkill = 3 + level / 2;
	}

	@Override
	protected int minDamage() {
		return 3 + level + patch / 2;
	}

	@Override
	protected int maxDamage() {
		return 9 + 2 * level + patch;
	}

	@Override
	public boolean isAbomination() {
		return true;
	}

	@Override
	public int attackSkill( dev.catailog.vanisheddungeon.actors.Char target ) {
		return 10 + level;
	}

	private static final String PATCH = "patch";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( PATCH, patch );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		patch = bundle.getInt( PATCH );
	}
}
