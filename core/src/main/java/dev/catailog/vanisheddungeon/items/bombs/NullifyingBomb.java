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
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.actors.buffs.BlobImmunity;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.ChampionEnemy;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;

public class NullifyingBomb extends Bomb {

	{
		image = ItemSpriteSheet.NULLIFYING_BOMB;
	}

	@Override
	public boolean explodesDestructively() {
		return false;
	}

	@Override
	protected int explosionRange() {
		return 2;
	}

	//강화 개체의 강화도 이로운 효과로 분류되지만 벗기지 않는다
	@Override
	public void explode( int cell ) {
		super.explode( cell );
		boolean[] area = effectArea( cell );
		for (int i = 0; i < area.length; i++) {
			if (!area[i]) continue;
			for (Class<?> c : new BlobImmunity().immunities()) {
				Blob b = Dungeon.level.blobs.get( c );
				if (b != null && b.volume > 0) b.clear( i );
			}
			Char ch = Actor.findChar( i );
			if (ch != null && ch.alignment == Char.Alignment.ENEMY) {
				boolean alive = ch.isAlive();
				for (Buff buff : ch.buffs()) {
					if (buff.type == Buff.buffType.POSITIVE && !(buff instanceof ChampionEnemy)) buff.detach();
				}
				//분노로 버티던 놀 병정
				if (alive && !ch.isAlive()) ch.die( this );
			}
			if (Dungeon.level.heroFOV[i]) CellEmitter.get( i ).burst( Speck.factory( Speck.DISCOVER ), 2 );
		}
	}

	@Override
	public int value() {
		return quantity * (20 + 30);
	}
}
