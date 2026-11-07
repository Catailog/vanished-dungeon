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
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.particles.PitfallParticle;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.features.Chasm;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.utils.PathFinder;

import java.util.Arrays;
import java.util.HashSet;

public class BreachBomb extends Bomb {

	//무너지는 바닥. 계단, 문, 함정, 연금솥 같은 특수 지형은 남긴다
	private static final HashSet<Integer> FLOORS = new HashSet<>( Arrays.asList( Terrain.EMPTY, Terrain.EMPTY_DECO, Terrain.EMPTY_SP,
			Terrain.GRASS, Terrain.HIGH_GRASS, Terrain.FURROWED_GRASS, Terrain.EMBERS, Terrain.WATER ) );

	{
		image = ItemSpriteSheet.BREACH_BOMB;
	}

	//낭떠러지 함정과 같은 조건: 아래층으로 떨어질 수 없는 층에서는 바닥이 무너지지 않는다
	public static boolean canBreach() {
		return !(Dungeon.bossLevel() || Dungeon.depth > 25 || Dungeon.branch != 0);
	}

	@Override
	public void explode( int cell ) {
		super.explode( cell );
		if (!canBreach()) {
			if (Dungeon.level.heroFOV[cell]) GLog.w( Messages.get( this, "no_pit" ) );
			return;
		}

		boolean heroFell = false;
		for (int i : PathFinder.NEIGHBOURS9) {
			int c = cell + i;
			if (!Dungeon.level.insideMap( c ) || !FLOORS.contains( Dungeon.level.map[c] )) continue;
			Level.set( c, Terrain.CHASM );
			CellEmitter.floor( c ).burst( PitfallParticle.FACTORY8, 12 );

			Char ch = Actor.findChar( c );
			if (ch != null && !ch.flying && !(ch.alignment == Char.Alignment.NEUTRAL && Char.hasProp( ch, Char.Property.IMMOVABLE ))) {
				if (ch == Dungeon.hero) {
					heroFell = true;
				} else {
					Chasm.mobFall( (Mob) ch );
				}
			}

			Heap heap = Dungeon.level.heaps.get( c );
			if (heap != null && heap.type != Heap.Type.FOR_SALE
					&& heap.type != Heap.Type.LOCKED_CHEST && heap.type != Heap.Type.CRYSTAL_CHEST) {
				for (Item item : heap.items) Dungeon.dropToChasm( item );
				heap.sprite.kill();
				GameScene.discard( heap );
				Dungeon.level.heaps.remove( c );
			}
		}
		GameScene.updateMap();
		Dungeon.observe();

		if (heroFell) Chasm.heroFall( Dungeon.hero.pos );
	}

	@Override
	public int value() {
		return quantity * (20 + 30);
	}
}
