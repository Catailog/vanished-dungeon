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
import dev.catailog.vanisheddungeon.actors.mobs.Mimic;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfIdentify;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;

import java.util.ArrayList;
import java.util.Collections;

public class AppraisalBomb extends Bomb {

	public static final int MAX_ITEMS = 3;

	{
		image = ItemSpriteSheet.APPRAISAL_BOMB;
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
		ArrayList<Integer> cells = new ArrayList<>();
		for (int i = 0; i < area.length; i++) {
			if (area[i]) cells.add( i );
		}
		Collections.sort( cells, (a, b) -> Float.compare( Dungeon.level.trueDistance( cell, a ), Dungeon.level.trueDistance( cell, b ) ) );

		int left = MAX_ITEMS;
		for (int i : cells) {
			Char ch = Actor.findChar( i );
			if (ch instanceof Mimic && ch.alignment == Char.Alignment.NEUTRAL) ((Mimic) ch).stopHiding();

			Heap heap = Dungeon.level.heaps.get( i );
			if (heap == null) continue;
			for (Item item : heap.items.toArray( new Item[0] )) {
				if (left == 0) break;
				if (item.isIdentified()) continue;
				ScrollOfIdentify.IDItem( item );
				left--;
			}
			if (Dungeon.level.heroFOV[i]) CellEmitter.get( i ).burst( Speck.factory( Speck.DISCOVER ), 3 );
		}
	}

	@Override
	public int value() {
		return quantity * (20 + 30);
	}
}
