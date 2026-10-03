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

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.sprites.AionAfterimageSprite;

public class AionAfterimage extends Mob {

	{
		spriteClass = AionAfterimageSprite.class;

		HP = HT = 1;
		EXP = 0;
		defenseSkill = 0;

		state = PASSIVE;
		alignment = Alignment.NEUTRAL;

		properties.add( Property.IMMOVABLE );
		properties.add( Property.INORGANIC );
	}

	void vanish() {
		destroy();
		if (sprite != null) sprite.killAndErase();
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (src == Dungeon.hero) Aion.onAfterimageHit();
	}

	@Override
	protected boolean act() {
		//끝난 시전의 잔재. 세이브를 불러온 뒤 같은 때 생김
		if (!Aion.afterimagesWanted()) {
			vanish();
			return true;
		}
		spend( TICK );
		return true;
	}

	@Override
	public boolean interruptsHero() {
		return false;
	}

	@Override
	public boolean add( Buff buff ) {
		return false;
	}
}
