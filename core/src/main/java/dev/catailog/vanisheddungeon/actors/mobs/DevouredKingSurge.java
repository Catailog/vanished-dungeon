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

package dev.catailog.vanisheddungeon.actors.mobs;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.HasAttacker;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.mobs.DevouredKingRules.Order;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.Pushing;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.effects.Splash;
import dev.catailog.vanisheddungeon.effects.particles.FlameParticle;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

//마지막 페이즈에서 요그제바가 부르거나 물리는 말. 영웅의 차례 바로 앞에서 예고해, 예고한 뒤로는 영웅만 움직인다
public class DevouredKingSurge extends Buff {

	{
		actPriority = HERO_PRIO + 1;
	}

	private int rounds = 0;
	private Order last = null;
	private int streak = 0;

	private DevouredKingDecree king() {
		return (DevouredKingDecree) target;
	}

	void start() {
		spendConstant( DevouredKingRules.SURGE_EVERY - LEAD );
	}

	//영웅의 차례보다 이만큼 먼저 깨어 영웅의 차례에 시각을 맞춘다
	private static final float LEAD = 0.5f;
	private static final float RETRY = 0.1f;

	@Override
	public boolean act() {
		Hero hero = Dungeon.hero;
		if (hero.cooldown() > 0) {
			spendConstant( hero.cooldown() );
			return true;
		}
		if (!hero.isAlive() || !king().seesHero() || king().paralysed > 0 || hero.paralysed > 0) {
			spendConstant( RETRY );
			return true;
		}
		announce( hero );
		spendConstant( DevouredKingRules.SURGE_EVERY - LEAD );
		return true;
	}

	private void announce( Hero hero ) {
		king().watchCleanse();
		Order[] orders = { Order.COME, Order.BACK };
		Order first = streak >= DevouredKingRules.SAME_SURGES ? other( last ) : Random.element( orders );
		ArrayList<Integer> cells = layout( hero, first );
		if (cells.isEmpty() && streak < DevouredKingRules.SAME_SURGES) {
			first = other( first );
			cells = layout( hero, first );
		}
		if (cells.isEmpty()) return;

		rounds++;
		streak = first == last ? streak + 1 : 1;
		last = first;

		king().sayLast( first );
		hero.interrupt();
		Buff.affect( target, Eruption.class ).set( first, cells );
	}

	private static Order other( Order order ) {
		return order == Order.COME ? Order.BACK : Order.COME;
	}

	static boolean drags( Char ch ) {
		return !ch.rooted && !ch.flying && !Char.hasProp( ch, Char.Property.IMMOVABLE )
				&& ch.buff( DevouredKingDecree.FreeWill.class ) == null;
	}

	//영웅이 이 칸에 있다가 끌려가 닿는 칸. 곧은 쪽이 막혔으면 그다음으로 가까운 빈 칸이고, 더 나아갈 칸이 없으면 그 자리
	static int dragged( Hero hero, int from, Order order, int king ) {
		if (!drags( hero )) return from;
		int w = Dungeon.level.width();
		int x = from % w, y = from / w;
		int goalX = order == Order.COME ? king % w : 2 * x - king % w;
		int goalY = order == Order.COME ? king / w : 2 * y - king / w;
		int best = from;
		int bestD = square( x - goalX, y - goalY );
		for (int n : PathFinder.NEIGHBOURS8) {
			int cell = from + n;
			if (!free( hero, cell )) continue;
			int d = square( cell % w - goalX, cell / w - goalY );
			if (d < bestD) {
				bestD = d;
				best = cell;
			}
		}
		return best;
	}

	private static int square( int dx, int dy ) {
		return dx * dx + dy * dy;
	}

	private static boolean free( Hero hero, int cell ) {
		if (!Dungeon.level.insideMap( cell ) || !Dungeon.level.passable[cell]) return false;
		Char there = Actor.findChar( cell );
		return there == null || there == hero;
	}

	private ArrayList<Integer> layout( Hero hero, Order order ) {
		int king = target.pos;
		Set<Integer> landings = new HashSet<>();
		landings.add( dragged( hero, hero.pos, order, king ) );
		if (!hero.rooted) {
			for (int n : PathFinder.NEIGHBOURS8) {
				if (free( hero, hero.pos + n )) landings.add( dragged( hero, hero.pos + n, order, king ) );
			}
		}
		int needed = Math.min( DevouredKingRules.SURGE_SAFE, landings.size() );

		int center = dragged( hero, hero.pos, order, king );
		List<Integer> around = new ArrayList<>();
		for (int n : PathFinder.NEIGHBOURS8) {
			if (free( hero, center + n )) around.add( center + n );
		}
		Random.shuffle( around );
		around.add( 0, center );

		ArrayList<Integer> cells = new ArrayList<>();
		int wanted = DevouredKingRules.surgeCells( rounds, DevouredKing.hard() );
		for (int cell : around) {
			if (cells.size() >= wanted) break;
			boolean landing = landings.contains( cell );
			if (landing && landings.size() - 1 < needed) continue;
			if (landing) landings.remove( cell );
			cells.add( cell );
		}
		return cells;
	}

	private static final String ROUNDS = "rounds";
	private static final String LAST = "last";
	private static final String STREAK = "streak";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( ROUNDS, rounds );
		if (last != null) bundle.put( LAST, last );
		bundle.put( STREAK, streak );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		rounds = bundle.getInt( ROUNDS );
		last = bundle.contains( LAST ) ? bundle.getEnum( LAST, Order.class ) : null;
		streak = bundle.getInt( STREAK );
	}

	//영웅이 한 번 움직인 바로 뒤, 몹보다 먼저 영웅을 끌고 용암이 솟구친다
	public static class Eruption extends Buff implements Hero.Doom, HasAttacker {

		@Override
		public Char attacker() {
			return target;
		}

		private static final float SLIDE_TIME = 0.4f;

		private static final int LAVA = 0xFFFF6A1F;
		private static final int GLOW = 0xFFFFC24D;

		{
			actPriority = MOB_PRIO + 1;
		}

		private Order order;
		private int[] cells;
		private boolean dragged = false;
		private final ArrayList<Emitter> embers = new ArrayList<>();

		void set( Order order, List<Integer> cells ) {
			this.order = order;
			this.cells = new int[cells.size()];
			for (int i = 0; i < this.cells.length; i++) {
				this.cells[i] = cells.get( i );
				GameScene.targetedCell( this.cells[i], cooldown() );
			}
			fx( true );
		}

		@Override
		public boolean act() {
			Hero hero = Dungeon.hero;
			DevouredKingDecree king = (DevouredKingDecree) target;
			if (!king.seesHero()) {
				GLog.i( Messages.get( DevouredKingDecree.class, "lost_sight" ) );
				detach();
				return true;
			}
			if (!dragged) {
				dragged = true;
				king.watchCleanse();
				int to = DevouredKingSurge.dragged( hero, hero.pos, order, king.pos );
				DevouredKingDecree.FreeWill clear = hero.buff( DevouredKingDecree.FreeWill.class );
				if (clear != null) clear.use( 1 );
				if (to != hero.pos) Pushing.slide( hero, to, SLIDE_TIME );
				return true;
			}
			erupt( hero );
			detach();
			return true;
		}

		private void erupt( Hero hero ) {
			Sample.INSTANCE.play( Assets.Sounds.BURNING );
			PixelScene.shake( 1, 0.3f );
			for (int cell : cells) {
				if (Dungeon.level.heroFOV[cell]) spurt( cell );
				Char ch = Actor.findChar( cell );
				if (ch == null || ch == target) continue;
				if (ch == hero) GLog.n( GLog.MONSTER | GLog.HERO, Messages.get( this, "hurt" ) );
				ch.damage( Random.NormalIntRange( DevouredKingRules.SURGE_MIN, DevouredKingRules.SURGE_MAX ), this );
			}
		}

		static void spurt( int cell ) {
			PointF from = DungeonTilemap.tileCenterToWorld( cell );
			from.y += DungeonTilemap.SIZE * 0.4f;
			Splash.at( from, -PointF.PI / 2, PointF.PI / 5, LAVA, 16 );
			Splash.at( from, -PointF.PI / 2, PointF.PI / 8, GLOW, 8 );
			CellEmitter.bottom( cell ).burst( FlameParticle.FACTORY, 6 );
			CellEmitter.center( cell ).burst( Speck.factory( Speck.STEAM ), 2 );
		}

		@Override
		public void onDeath() {
			Dungeon.fail( target );
			GLog.n( GLog.MONSTER | GLog.HERO, Messages.get( this, "ondeath" ) );
		}

		@Override
		public void fx( boolean on ) {
			if (on && cells != null && embers.isEmpty()) {
				for (int cell : cells) {
					Emitter e = CellEmitter.bottom( cell );
					e.pour( FlameParticle.FACTORY, 0.15f );
					embers.add( e );
				}
			} else if (!on) {
				for (Emitter e : embers) e.on = false;
				embers.clear();
			}
		}

		private static final String ORDER = "order";
		private static final String CELLS = "cells";
		private static final String DRAGGED = "dragged";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( ORDER, order );
			bundle.put( CELLS, cells );
			bundle.put( DRAGGED, dragged );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			order = bundle.getEnum( ORDER, Order.class );
			cells = bundle.getIntArray( CELLS );
			dragged = bundle.getBoolean( DRAGGED );
		}
	}
}
