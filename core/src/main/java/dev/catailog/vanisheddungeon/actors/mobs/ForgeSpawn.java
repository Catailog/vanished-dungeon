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

import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.sprites.ElementalSprite;
import com.watabou.utils.Bundle;

public class ForgeSpawn extends Mob {

	{
		spriteClass = ElementalSprite.NewbornFire.class;

		HP = HT = 1;
		EXP = 0;
		defenseSkill = 8;

		properties.add(Property.BOSS_MINION);
		properties.add(Property.FIERY);

		state = HUNTING;
	}

	private RoyalBlacksmith source;
	private int sourceID;

	public void source( RoyalBlacksmith source ) {
		this.source = source;
		sourceID = source.id();
	}

	@Override
	public int damageRoll() {
		if (source == null) source = (RoyalBlacksmith) Actor.findById( sourceID );
		return source == null ? 1 : Math.max( 1, source.damageRoll()/2 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 14;
	}

	private static final String SOURCE_ID = "source_id";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( SOURCE_ID, sourceID );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		sourceID = bundle.getInt( SOURCE_ID );
	}
}
