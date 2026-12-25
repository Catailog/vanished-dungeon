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
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.StrawDummySprite;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.items.Item;
import com.watabou.utils.Random;

public class StrawDummy extends Mob {

	private static final int MAX_BRACE = 6;
	private static final int ARMOR_PER_BRACE = 1;

	{
		spriteClass = StrawDummySprite.class;

		HP = HT = 35;
		defenseSkill = 6;

		EXP = 7;
		maxLvl = 14;

		loot = Generator.Category.WEAPON;
		lootChance = 0.2f;

		properties.add( Property.INORGANIC );
		properties.add( Property.PLANT );
	}

	//마지막으로 행동을 마친 칸. 다음 행동을 마쳤을 때 같은 칸이면 버틴 것
	private int bracedCell = -1;

	@Override
	public float lootChance() {
		return super.lootChance() * (float)Math.pow(1/3f, Dungeon.LimitedDrops.DUMMY_WEP.count);
	}

	@Override
	public Item createLoot() {
		Dungeon.LimitedDrops.DUMMY_WEP.count++;
		return super.createLoot();
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 3, 8 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 12;
	}

	@Override
	public int drRoll() {
		Braced braced = buff( Braced.class );
		return super.drRoll() + Random.NormalIntRange( 0, 2 )
				+ (braced == null ? 0 : braced.stacks * ARMOR_PER_BRACE);
	}

	@Override
	protected boolean act() {
		boolean result = super.act();
		if (isAlive()) {
			//밀려나거나 순간이동해도 칸이 바뀌므로 중첩이 사라짐
			if (pos == bracedCell) {
				Buff.affect( this, Braced.class ).brace();
			} else {
				Buff.detach( this, Braced.class );
			}
			bracedCell = pos;
		}
		return result;
	}

	private static final String BRACED_CELL = "braced_cell";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( BRACED_CELL, bracedCell );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		bracedCell = bundle.getInt( BRACED_CELL );
	}

	public static class Braced extends Buff {

		{
			type = buffType.POSITIVE;
		}

		private int stacks = 0;

		private void brace() {
			stacks = Math.min( MAX_BRACE, stacks + 1 );
		}

		@Override
		public int icon() {
			return BuffIndicator.ARMOR;
		}

		@Override
		public String iconTextDisplay() {
			return Integer.toString( stacks );
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", stacks, MAX_BRACE, stacks * ARMOR_PER_BRACE );
		}

		private static final String STACKS = "stacks";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( STACKS, stacks );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			stacks = bundle.getInt( STACKS );
		}
	}
}
