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

import dev.catailog.vanisheddungeon.items.quest.ChitinShard;
import dev.catailog.vanisheddungeon.items.quest.MetalShard;
import dev.catailog.vanisheddungeon.sprites.GoldenHerculesSprite;
import com.watabou.utils.Random;

public class GoldenHercules extends Hercules {

	{
		spriteClass = GoldenHerculesSprite.class;

		HP = HT = 120;

		lootChance = 0f;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 15, 25 );
	}

	@Override
	protected int knockbackDistance() {
		return super.knockbackDistance() + 1;
	}

	@Override
	public void rollToDropLoot() {
		if (outleveled()) return;

		super.rollToDropLoot();

		MetalShard.scatter( ChitinShard.class, 1, pos );
	}
}
