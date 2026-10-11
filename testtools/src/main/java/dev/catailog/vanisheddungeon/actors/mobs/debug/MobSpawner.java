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

package dev.catailog.vanisheddungeon.actors.mobs.debug;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.blobs.Corpse;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import com.watabou.utils.Bundle;
import com.watabou.utils.Reflection;

public class MobSpawner extends Actor {

	private Class<?>[] kinds;
	private int[] cells;
	private int[] spawned;

	public MobSpawner() {}

	public MobSpawner( Class<?>[] kinds, int[] cells ) {
		this.kinds = kinds;
		this.cells = cells;
		this.spawned = new int[cells.length];
	}

	public MobSpawner( Class<? extends Mob> kind, int[] cells ) {
		this( repeat( kind, cells.length ), cells );
	}

	private static Class<?>[] repeat( Class<?> kind, int times ) {
		Class<?>[] kinds = new Class<?>[times];
		for (int i = 0; i < times; i++) kinds[i] = kind;
		return kinds;
	}

	//만드는 중인 레벨에 슬롯마다 몹을 세워서 영웅이 도착하자마자 서 있게 함
	//(층의 대상은 영웅이 도착할 때 정해지고, 이 스포너가 처음 움직이기 전임)
	public MobSpawner populate( Level level ) {
		for (int i = 0; i < cells.length; i++) {
			Mob mob = (Mob) Reflection.newInstance( kinds[i] );
			if (mob == null) continue;
			mob.pos = cells[i];
			level.mobs.add( mob );
			spawned[i] = mob.id();
		}
		return this;
	}

	@Override
	protected boolean act() {
		for (int i = 0; i < cells.length; i++) {
			Actor current = spawned[i] == 0 ? null : Actor.findById( spawned[i] );
			if (current instanceof Mob && ((Mob) current).isAlive()) continue;

			int cell = cells[i];
			if (kinds[i] == null || !Dungeon.level.passable[cell] || Actor.findChar( cell ) != null) continue;
			if (leftBehind( kinds[i], cell )) continue;
			Mob mob = (Mob) Reflection.newInstance( kinds[i] );
			if (mob == null) continue;
			mob.pos = cell;
			GameScene.add( mob );
			Dungeon.level.occupyCell( mob );
			spawned[i] = mob.id();
		}

		spend( TICK );
		return true;
	}

	private static boolean leftBehind( Class<?> kind, int cell ) {
		if (CorpseDummy.class.isAssignableFrom( kind )) return Corpse.hasAt( cell );
		if (LootDummy.class.isAssignableFrom( kind )) return Dungeon.level.heaps.get( cell ) != null;
		return false;
	}

	private static final String KINDS = "kinds";
	private static final String CELLS = "cells";
	private static final String SPAWNED = "spawned";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( KINDS, kinds );
		bundle.put( CELLS, cells );
		bundle.put( SPAWNED, spawned );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		kinds = bundle.getClassArray( KINDS );
		cells = bundle.getIntArray( CELLS );
		spawned = bundle.getIntArray( SPAWNED );
	}
}
