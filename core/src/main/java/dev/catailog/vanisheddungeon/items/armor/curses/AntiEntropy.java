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

package dev.catailog.vanisheddungeon.items.armor.curses;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.blobs.Freezing;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Burning;
import dev.catailog.vanisheddungeon.effects.particles.FlameParticle;
import dev.catailog.vanisheddungeon.items.armor.Armor;
import dev.catailog.vanisheddungeon.items.armor.Armor.Glyph;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSprite.Glowing;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class AntiEntropy extends Glyph {

	private static ItemSprite.Glowing RED = new ItemSprite.Glowing( ItemSprite.Glowing.CURSE );
	
	@Override
	public int proc( Armor armor, Char attacker, Char defender, int damage) {

		float procChance = 1/8f * procChanceMultiplier(defender);
		if ( Random.Float() < procChance ) {
			justProcced = true;

			for (int i : PathFinder.NEIGHBOURS8){
				Freezing.affect(defender.pos+i);
			}

			if (!Dungeon.level.water[defender.pos]) {
				Burning burning = Buff.affect(defender, Burning.class);
				burning.reignite(defender, 4);
				if (burning.attached()) defender.sprite.emitter().burst( FlameParticle.FACTORY, 5 );
			}

		}
		
		return damage;
	}

	@Override
	public Glowing glowing() {
		return RED;
	}

	@Override
	public boolean curse() {
		return true;
	}
}
