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

package dev.catailog.vanisheddungeon.actors.buffs;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.HasAttacker;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;

public class DeathSentenceMark extends Buff implements HasAttacker {

	public static final int TURNS = 5;

	@Override
	public Char attacker() {
		return Dungeon.hero;
	}

	{
		type = buffType.NEGATIVE;
		announced = true;
	}

	public int left = TURNS;
	public int damage = 0;

	@Override
	public boolean act() {
		left--;
		if (left <= 0) {
			if (target.isAlive()) {
				if (Dungeon.level.heroFOV[target.pos]) {
					CellEmitter.center( target.pos ).burst( Speck.factory( Speck.BONE ), 6 );
				}
				int dmg = damage;
				detach();
				target.damage( dmg, this );
			} else {
				detach();
			}
		} else {
			spend( TICK );
		}
		return true;
	}

	@Override
	public int icon() {
		return BuffIndicator.MARK;
	}

	@Override
	public int talentIcon() {
		return Talent.DEATH_SENTENCE.icon();
	}

	@Override
	public String iconTextDisplay() {
		return Integer.toString( left );
	}

	@Override
	public float iconFadePercent() {
		return Math.max( 0, (TURNS - left) / (float)TURNS );
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc", damage, left );
	}

	private static final String LEFT = "left";
	private static final String DAMAGE = "damage";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( LEFT, left );
		bundle.put( DAMAGE, damage );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		left = bundle.getInt( LEFT );
		damage = bundle.getInt( DAMAGE );
	}
}
