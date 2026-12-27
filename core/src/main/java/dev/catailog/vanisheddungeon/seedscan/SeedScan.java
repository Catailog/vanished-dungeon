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

package dev.catailog.vanisheddungeon.seedscan;

import dev.catailog.vanisheddungeon.actors.hero.HeroClass;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

//시드의 던전을 한 층씩 지어 읽어 낸다
public final class SeedScan extends Rehearsal {

	private final long seed;
	private final Queue<Floor> built = new ConcurrentLinkedQueue<>();

	public SeedScan( long seed, HeroClass hero, int challenges, boolean otherBoss ) {
		super( hero, challenges );
		this.seed = seed;
		descent.otherBoss = otherBoss;
		start( "seed scan" );
	}

	@Override
	void build() {
		descent.begin( seed );
		for (int depth = 1; depth <= Descent.LAST_FLOOR && !stopped; depth++) built.add( descent.next() );
	}

	//먼저 지은 층부터. 아직 없으면 null
	public Floor poll() {
		return built.poll();
	}
}
