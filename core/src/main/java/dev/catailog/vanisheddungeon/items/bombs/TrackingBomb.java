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
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.FlavourBuff;
import dev.catailog.vanisheddungeon.actors.buffs.Invisibility;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;

public class TrackingBomb extends Bomb {

	@Override
	protected boolean breaksObstacles() {
		return false;
	}


	{
		image = ItemSpriteSheet.TRACKING_BOMB;
	}

	@Override
	public boolean explodesDestructively() {
		return false;
	}

	@Override
	protected int explosionRange() {
		return 2;
	}

	@Override
	public void explode( int cell ) {
		super.explode( cell );
		boolean[] area = effectArea( cell );
		for (int i = 0; i < area.length; i++) {
			Char ch;
			if (area[i] && (ch = Actor.findChar( i )) != null && ch != Dungeon.hero && ch.isAlive()) {
				Buff.detach( ch, Invisibility.class );
				Buff.prolong( ch, Tracked.class, Tracked.DURATION );
			}
		}
		Dungeon.observe();
	}

	@Override
	public int value() {
		return quantity * (20 + 30);
	}

	public static class Tracked extends FlavourBuff {

		public static final float DURATION = 300f;

		{
			type = buffType.NEGATIVE;
			immunities.add( Invisibility.class );
		}

		@Override
		public int icon() {
			return BuffIndicator.MARK;
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", dispTurns() );
		}
	}
}
