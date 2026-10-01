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

import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.sprites.SheepSprite;

public class AttackingDummy extends Mob {

	{
		spriteClass = SheepSprite.class;

		HP = HT = 99999;
		EXP = 0;

		state = HUNTING;

		properties.add(Property.IMMOVABLE);
		properties.add(Property.STATIC);
	}

	@Override
	protected boolean act() {
		HP = HT;
		return super.act();
	}

	@Override
	public int damageRoll() {
		return 10;
	}

	@Override
	public int attackSkill(Char target) {
		return INFINITE_ACCURACY;
	}

	@Override
	protected boolean getCloser(int target) {
		return false;
	}

	@Override
	public void beckon(int cell) {
	}

	@Override
	public boolean reset() {
		return true;
	}

	@Override
	public boolean interruptsHero() {
		return false;
	}

}
