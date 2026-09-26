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

import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.sprites.EmberMinionSprite;
import com.watabou.utils.Random;

public class EmberMinion extends Mob {

	{
		spriteClass = EmberMinionSprite.class;

		HP = HT = 70;
		defenseSkill = 24;

		HP = 56;

		EXP = 0;
		maxLvl = -5;

		state = WANDERING;

		properties.add(Property.DEMONIC);
		properties.add(Property.FIERY);
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 20, 30 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 36;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 10);
	}

	@Override
	public boolean countsForTalentStacks() {
		return false;
	}

	@Override
	public float spawningWeight() {
		return 0;
	}
}
