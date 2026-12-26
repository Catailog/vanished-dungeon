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
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.journal.Catalog;
import dev.catailog.vanisheddungeon.utils.DungeonSeed;
import com.watabou.noosa.Game;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

//고른 아이템을 한 판에서 모두 가질 수 있는 시드가 나올 때까지 시드를 순서대로 지어 본다
public final class SeedSearch extends Rehearsal {

	private static final int MAX_BROKEN = 3;
	//앱이 뒤로 내려가 화면이 멈추면 찾기도 쉰다
	private static final long AWAY_NANOS = 2_000_000_000L;

	private static final Catalog[] CHOOSABLE = { Catalog.MELEE_WEAPONS, Catalog.ARMOR, Catalog.THROWN_WEAPONS,
			Catalog.WANDS, Catalog.RINGS, Catalog.ARTIFACTS, Catalog.TRINKETS };

	private final List<Predicate<Found>> wanted = new ArrayList<>();
	private final int limit;

	private volatile long seed;
	private volatile int seen;
	private volatile boolean over;
	private volatile long watchedAt = System.nanoTime();

	private volatile String code;
	private List<Found> found;

	public SeedSearch( Collection<Class<?>> items, HeroClass hero, int challenges, long from ) {
		this( items, hero, challenges, from, Integer.MAX_VALUE );
	}

	public SeedSearch( Collection<Class<?>> items, HeroClass hero, int challenges, long from, int limit ) {
		super( hero, challenges );
		for (Class<?> item : items) wanted.add( one -> one.item.getClass() == item );
		seed = from;
		this.limit = limit;
		start( "seed search" );
	}

	//도감의 묶음마다, 던전에서 나올 수 있는 것만
	public static Map<Catalog, List<Class<?>>> choices() {
		Map<Catalog, List<Class<?>>> all = new LinkedHashMap<>();
		for (Catalog catalog : CHOOSABLE) {
			List<Class<?>> items = new ArrayList<>();
			for (Class<?> item : catalog.items()) if (Generator.generates( item )) items.add( item );
			all.put( catalog, items );
		}
		return all;
	}

	@Override
	void build() {
		int broken = 0;
		try {
			while (!stopped && seen < limit) {
				waitWhileAway();
				try {
					List<Found> chosen = look( seed );
					if (chosen != null) {
						found = chosen;
						code = DungeonSeed.convertToCode( seed );
						return;
					}
				} catch (RuntimeException e) {
					if (++broken >= MAX_BROKEN) throw e;
					Game.reportException( e );
				}
				if (stopped) return;
				seen++;
				seed = after( seed );
			}
		} finally {
			over = true;
		}
	}

	private List<Found> look( long seed ) {
		descent.begin( seed );
		List<Found> met = new ArrayList<>();
		for (int depth = 1; depth <= Descent.LAST_FLOOR && !stopped; depth++) {
			boolean useful = false;
			for (Found one : descent.next().found) {
				for (Predicate<Found> want : wanted) {
					if (!want.test( one )) continue;
					met.add( one );
					useful = true;
					break;
				}
			}
			List<Found> chosen = useful ? Found.together( wanted, met ) : null;
			if (chosen != null) return chosen;
		}
		return null;
	}

	private void waitWhileAway() {
		while (!stopped && System.nanoTime() - watchedAt > AWAY_NANOS) {
			try {
				Thread.sleep( 100 );
			} catch (InterruptedException e) {
				return;
			}
		}
	}

	//지금까지 본 시드 수. 화면이 살아 있는 동안 계속 불러야 찾기가 이어진다
	public int seen() {
		watchedAt = System.nanoTime();
		return seen;
	}

	//지금 보고 있는 시드. 멈췄으면 아직 다 보지 않은 첫 시드, 찾았으면 그 시드
	public long seed() {
		return seed;
	}

	public static long after( long seed ) {
		return (seed + 1) % DungeonSeed.TOTAL_SEEDS;
	}

	//찾았거나, 정한 만큼 봤거나, 그만두었는지
	public boolean over() {
		return over;
	}

	//찾은 시드. 없으면 null
	public String code() {
		return code;
	}

	//찾은 시드에서 고른 아이템이 있는 곳. 고른 순서대로
	public List<Found> found() {
		return code == null ? new ArrayList<>() : new ArrayList<>( found );
	}
}
