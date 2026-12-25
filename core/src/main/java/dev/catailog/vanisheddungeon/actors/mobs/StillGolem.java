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
import dev.catailog.vanisheddungeon.actors.buffs.Burning;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.StillGolemSprite;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class StillGolem extends Mob {

	{
		spriteClass = StillGolemSprite.class;

		HP = HT = 100;
		defenseSkill = 15;

		EXP = 12;
		maxLvl = 21;

		loot = Generator.Category.STONE;
		lootChance = 0.2f;

		properties.add( Property.INORGANIC );
		properties.add( Property.FIERY );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 18, 26 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 28;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 10 );
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		alongWithBlow( enemy, () -> onSteamHit( enemy ) );
		return damage;
	}

	protected void onSteamHit( Char enemy ) {
		Buff.affect( enemy, Heat.class ).addStack();
	}

	public static class Heat extends Buff {

		private static final int IGNITE_STACKS = 3;

		{
			type = buffType.NEGATIVE;
			announced = true;
		}

		private int stacks = 0;

		//맞은 턴에는 스택이 빠지지 않음. 버프는 몬스터보다 늦게 돌아서 같은 턴의 공격을 먼저 보게 됨
		private boolean hitThisTurn = false;

		//이번 턴에 더 식을 몫과, 한 스택이 되지 못하고 남은 몫
		private float hastened = 0f;
		private float cooled = 0f;

		@Override
		public void hasten( float turns ) {
			hastened += turns;
		}

		public void addStack() {
			stacks++;
			hitThisTurn = true;
			if (stacks >= IGNITE_STACKS) {
				detach();
				Buff.affect( target, Burning.class ).reignite( target );
			}
		}

		@Override
		public boolean act() {
			if (hitThisTurn) {
				hitThisTurn = false;
			} else {
				cooled += 1f + hastened;
				stacks -= (int) cooled;
				cooled -= (int) cooled;
				if (stacks <= 0) {
					detach();
					return true;
				}
			}
			hastened = 0f;
			spend( TICK );
			return true;
		}

		@Override
		public int icon() {
			return BuffIndicator.HEAT;
		}

		@Override
		public String iconTextDisplay() {
			return Integer.toString( stacks );
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", stacks, IGNITE_STACKS );
		}

		private static final String STACKS = "stacks";
		private static final String HIT_THIS_TURN = "hit_this_turn";
		private static final String HASTENED = "hastened";
		private static final String COOLED = "cooled";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( STACKS, stacks );
			bundle.put( HIT_THIS_TURN, hitThisTurn );
			bundle.put( HASTENED, hastened );
			bundle.put( COOLED, cooled );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			stacks = bundle.getInt( STACKS );
			hitThisTurn = bundle.getBoolean( HIT_THIS_TURN );
			hastened = bundle.getFloat( HASTENED );
			cooled = bundle.getFloat( COOLED );
		}
	}
}
