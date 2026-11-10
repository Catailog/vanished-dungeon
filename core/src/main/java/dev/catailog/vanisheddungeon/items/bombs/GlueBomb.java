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

import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.actors.blobs.Glue;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Roots;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;

public class GlueBomb extends Bomb {

	@Override
	protected boolean breaksObstacles() {
		return false;
	}


	{
		image = ItemSpriteSheet.GLUE_BOMB;
	}

	public static final int GLUE_TURNS = 5;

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
				GameScene.add( Blob.seed( i, GLUE_TURNS, Glue.class ) );
				Char ch = Actor.findChar(i);
				if (ch != null && ch.isAlive()){
					Buff.prolong( ch, Roots.class, Roots.DURATION );
				}
			}
		}
	}

	@Override
	public int value() {
		//prices of ingredients
		return quantity * (20 + 30);
	}
}
