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

package dev.catailog.vanisheddungeon.actors.blobs;

import dev.catailog.vanisheddungeon.ui.CellIcon;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.FlavourBuff;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.effects.BlobEmitter;
import dev.catailog.vanisheddungeon.effects.GasPuffs;
import dev.catailog.vanisheddungeon.messages.Messages;
import com.watabou.utils.Bundle;

public class BewilderGas extends Blob {

	@Override
	protected void evolve() {
		super.evolve();

		Char ch;
		int cell;

		for (int i = area.left; i < area.right; i++){
			for (int j = area.top; j < area.bottom; j++){
				cell = i + j*Dungeon.level.width();
				if (cur[cell] > 0 && (ch = Actor.findChar( cell )) != null && !ch.isImmune(getClass())) {
					affect( ch );
				}
			}
		}
	}

	private void affect( Char ch ) {
		if (!(ch instanceof Hero)) Buff.prolong( ch, Bewildered.class, Bewildered.DURATION );
	}

	public static boolean spares( Char attacker, Char target ) {
		if (target != Dungeon.hero) return false;
		Bewildered b = attacker.buff( Bewildered.class );
		return b != null && !b.provoked;
	}

	public static void onHitByHero( Char target ) {
		Bewildered b = target.buff( Bewildered.class );
		if (b != null) b.provoked = true;
	}

	@Override
	public void use( BlobEmitter emitter ) {
		super.use( emitter );
		GasPuffs.fill( emitter, this, GasPuffs.Gas.BEWILDER );
	}

	@Override
	public int cellIcon() {
		return CellIcon.BEWILDER;
	}

	@Override
	public String tileDesc() {
		return Messages.get(this, "desc");
	}

	public static class Bewildered extends FlavourBuff {

		public static final float DURATION = 2f;

		{
			type = buffType.NEGATIVE;
		}

		public boolean provoked = false;

		private static final String PROVOKED = "provoked";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( PROVOKED, provoked );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			provoked = bundle.getBoolean( PROVOKED );
		}
	}
}
