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

package dev.catailog.vanisheddungeon.levels.rooms.special;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.utils.Reflection;

//제단의 곡옥, 오브는 지녀야 보스층으로 내려갈 수 있어서, 가방과 그 층 어디에도 없으면 새로 놓아 막히지 않게 한다
final class AltarOrb {

	private AltarOrb() {}

	static void restore( Level level, int altar, Class<? extends Item> orb, boolean announce ) {
		if (altar < 0 || altar >= level.length()) {
			return;
		}
		//getItem은 부활 뒤 가방을 잃은 동안 찾지 못해서, 가방을 되찾으면 둘이 된다
		if (Dungeon.hero != null) {
			for (Item i : Dungeon.hero.belongings) {
				if (orb.isInstance( i )) {
					return;
				}
			}
		}
		for (Heap h : level.heaps.valueList()) {
			for (Item i : h.items) {
				if (orb.isInstance( i )) {
					return;
				}
			}
		}

		int pos = level.solid[altar] ? level.entrance() : altar;
		level.drop( Reflection.newInstance( orb ), pos );

		if (announce) {
			GLog.i( GLog.ITEM | GLog.DUNGEON, Messages.get( orb, "returned" ) );
			if (level.heroFOV[pos]) {
				CellEmitter.center( pos ).burst( Speck.factory( Speck.LIGHT ), 6 );
			}
		}
	}
}
