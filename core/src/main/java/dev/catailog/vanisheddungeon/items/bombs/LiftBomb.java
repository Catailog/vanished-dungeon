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

package dev.catailog.vanisheddungeon.items.bombs;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Bleeding;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Cripple;
import dev.catailog.vanisheddungeon.actors.buffs.Levitation;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;

public class LiftBomb extends Bomb {

	@Override
	protected boolean breaksObstacles() {
		return false;
	}


	{
		image = ItemSpriteSheet.LIFT_BOMB;
	}

	public static final float LIFT_TURNS = 5f;

	@Override
	public boolean explodesDestructively() {
		return false;
	}

	@Override
	protected int explosionRange() {
		return 2;
	}

	@Override
	public void explode(int cell) {
		super.explode(cell);
		boolean[] area = effectArea( cell );
		for (int i = 0; i < area.length; i++) {
			if (area[i]) {
				Char ch = Actor.findChar(i);
				//원래 나는 대상은 띄우지 않는다. 부유가 끝날 때 나는 능력까지 꺼 버리기 때문
				if (ch != null && ch.isAlive() && !ch.flying){
					Buff.prolong( ch, Levitation.class, LIFT_TURNS );
					if (!(ch instanceof Hero)){
						Buff.affect( ch, Landing.class );
					}
				}
			}
		}
	}

	public static float landingBleed(){
		return 1 + Dungeon.scalingDepth()/2f;
	}

	public static class Landing extends Buff {

		{
			//같은 턴에 부유가 먼저 풀린 뒤에 확인해서, 내려온 그 턴에 걸리게 함
			actPriority = BUFF_PRIO - 1;
		}

		@Override
		public boolean act() {
			if (target.buff(Levitation.class) == null){
				Buff.affect( target, Bleeding.class ).set( landingBleed() );
				Buff.prolong( target, Cripple.class, Cripple.DURATION );
				detach();
				return true;
			}
			spend( TICK );
			return true;
		}
	}

	@Override
	public int value() {
		//prices of ingredients
		return quantity * (20 + 30);
	}
}
