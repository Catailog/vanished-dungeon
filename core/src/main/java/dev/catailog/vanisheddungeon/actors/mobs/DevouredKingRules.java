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

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.function.IntPredicate;

public final class DevouredKingRules {

	private DevouredKingRules() {}

	public static final int PHASES       = 4;
	public static final int YOG_PHASE    = 2;
	public static final int PAIR_PHASE   = 3;

	private static final int HP      = 1300;
	private static final int HARD_HP = 1950;

	//번호가 페이즈이고, 병사 구간은 바로 앞 페이즈의 번호를 쓴다
	private static final int[] ORDER_EVERY         = { 0, 5, 4, 6 };
	private static final int[] SOLDIER_ORDER_EVERY = { 0, 4, 4, 4 };
	private static final int[] SOLDIERS            = { 0, 3, 4, 5 };

	public static final int ORDERS_TO_OPEN = 3;
	public static final int ORDERS_FORGIVEN = 2;

	public static int maxHp( boolean hard ) {
		return hard ? HARD_HP : HP;
	}

	public static int threshold( int max, int phase ) {
		return max * (PHASES - phase) / PHASES;
	}

	public static int orderEvery( int phase, boolean soldiers, boolean hard ) {
		return (soldiers ? SOLDIER_ORDER_EVERY[phase] : ORDER_EVERY[phase]) - (hard ? 1 : 0);
	}

	public static int soldiers( int phase, boolean hard ) {
		return SOLDIERS[phase] + (hard ? 1 : 0);
	}

	public static int openTurns( boolean hard ) {
		return hard ? 2 : 3;
	}

	public static int stiffTurns( boolean hard ) {
		return hard ? 2 : 3;
	}

	public static final int SURGE_EVERY = 4;
	public static final int SURGE_MIN   = 20;
	public static final int SURGE_MAX   = 30;
	//한 걸음 뒤 끌려가 닿는 칸 가운데 비워 두는 수
	public static final int SURGE_SAFE  = 2;
	public static final int SAME_SURGES = 2;
	//홀 가운데에서 이 칸 안을 두 턴에 한 걸음씩 거닒
	public static final int STROLL_REACH = 3;

	private static final int FIRST_SURGE = 3;
	private static final int WIDEST_SURGE = 5;

	public static int surgeCells( int rounds, boolean hard ) {
		return Math.min( WIDEST_SURGE, FIRST_SURGE + rounds ) + (hard ? 1 : 0);
	}

	public static int lastSoldierEvery( boolean hard ) {
		return hard ? 6 : 8;
	}

	public static int lastSoldiersAlive( boolean hard ) {
		return hard ? 3 : 2;
	}

	public enum Order {
		STOP( 1 ), COME( 2 ), BACK( 2 ), WAIT( 1 ), HANDS_OFF( 2 );

		private final int actions;

		Order( int actions ) {
			this.actions = actions;
		}

		boolean isDistance() {
			return this == COME || this == BACK;
		}
	}

	public static final Order[] FIRST_ORDERS = { Order.STOP, Order.COME, Order.BACK };

	public static final int NEAR = 2;
	public static final int FAR  = 3;

	private static final int MAX_WALK = 6;
	private static final int MAX_ACTIONS = 6;

	public static final class Command {

		public final Order order;
		public final boolean yog;

		public Command( Order order, boolean yog ) {
			this.order = order;
			this.yog = yog;
		}

		public String key() {
			return order.name().toLowerCase( Locale.ENGLISH ) + (yog ? "_yog" : "");
		}

		boolean wantsNear() {
			return (order == Order.COME) != yog;
		}

		//요그제바의 명령은 거꾸로 해야 지킨 것이다
		public boolean obeyed( Deeds deeds ) {
			return asSaid( order, deeds.moved, deeds.rested, deeds.struck, deeds.distance ) != yog;
		}
	}

	private static boolean asSaid( Order order, boolean moved, boolean rested, boolean struck, int distance ) {
		switch (order) {
			case STOP:    return !moved;
			case COME:    return distance <= NEAR;
			case BACK:    return distance >= FAR;
			case WAIT:    return rested;
			default:      return !struck;
		}
	}

	public static final class Deeds {
		public boolean moved, rested, struck;
		public int distance;
	}

	public static final class Plan {

		public final List<Command> commands;
		public final int actions;
		public final int king;

		Plan( List<Command> commands, int actions, int king ) {
			this.commands = commands;
			this.actions = actions;
			this.king = king;
		}
	}

	//명령을 내리는 순간의 홀. free는 영웅이 들어설 수 있는 칸(왕이 선 칸 포함)이다
	public abstract static class Hall {

		public int width;
		public boolean[] free;
		public int hero, king;
		public boolean mayLinger = true;
		public boolean kingMoves;

		public abstract boolean canHit( int cell, int king );

		public int distance( int a, int b ) {
			return DevouredKingRules.distance( a, b, width );
		}
	}

	public static int distance( int a, int b, int width ) {
		return Math.max( Math.abs( a % width - b % width ), Math.abs( a / width - b / width ) );
	}

	//다가가야 하는 명령은 명령을 내리는 순간 영웅의 자리에서 걸어가는 만큼 준다. 치려면 다가간 뒤 한 번 더 친다
	private static int actions( Hall hall, List<Command> commands, int king ) {
		int n = commands.size() > 1 ? 2 : 1;
		for (Command c : commands) {
			int own = c.order.actions;
			int walk = -1;
			if (c.order.isDistance() && c.wantsNear()) {
				walk = heroSteps( hall, king, cell -> hall.distance( cell, king ) <= NEAR );
			} else if (c.order == Order.HANDS_OFF && c.yog) {
				int steps = heroSteps( hall, king, cell -> hall.canHit( cell, king ) );
				if (steps != -1) walk = steps + 1;
			}
			if (walk != -1) own = Math.max( own, Math.min( MAX_WALK, walk ) );
			n = Math.max( n, own );
		}
		return n;
	}

	private static int heroSteps( Hall hall, int king, IntPredicate goal ) {
		boolean[] free = hall.free.clone();
		free[king] = false;
		free[hall.hero] = true;
		return stepsTo( free, hall.width, hall.hero, goal );
	}

	private static boolean alreadyObeyed( Hall hall, Command c, int king ) {
		return c.order.isDistance() && (hall.distance( hall.hero, king ) <= NEAR) == c.wantsNear();
	}

	private static Plan planAt( Hall hall, List<Command> commands, int king ) {
		boolean trivial = true;
		for (Command c : commands) {
			if (!alreadyObeyed( hall, c, king )) trivial = false;
			boolean lingers = !c.yog && (c.order == Order.STOP || c.order == Order.WAIT);
			if (lingers && !hall.mayLinger) return null;
		}
		if (trivial) return null;

		int least = actions( hall, commands, king );
		int most = commands.size() > 1 ? Math.min( MAX_ACTIONS, least + 1 ) : least;
		for (int n = least; n <= most; n++) {
			if (canBeObeyed( hall, commands, king, n )) return new Plan( commands, n, king );
		}
		return null;
	}

	//이미 지켜져 있거나 멀어서 못 지킬 거리 명령이면 왕이 먼저 자리를 옮긴다
	private static Plan planMoving( Hall hall, Command c ) {
		List<Command> commands = Arrays.asList( c );
		Plan plan = planAt( hall, commands, hall.king );
		if (plan != null || !c.order.isDistance() || !hall.kingMoves) return plan;

		int[] wanted = c.wantsNear() ? new int[]{ NEAR + 2, NEAR + 1 } : new int[]{ 1, NEAR };
		for (int distance : wanted) {
			int best = -1;
			for (int cell = 0; cell < hall.free.length; cell++) {
				if (!hall.free[cell] || cell == hall.hero || hall.distance( cell, hall.hero ) != distance) continue;
				if (best != -1 && hall.distance( cell, hall.king ) >= hall.distance( best, hall.king )) continue;
				if (planAt( hall, commands, cell ) != null) best = cell;
			}
			if (best != -1) return planAt( hall, commands, best );
		}
		return null;
	}

	public static List<Plan> singles( Hall hall, boolean yog, Order... orders ) {
		List<Plan> result = new ArrayList<>();
		for (Order order : orders) {
			Plan plan = planMoving( hall, new Command( order, yog ) );
			if (plan != null) result.add( plan );
		}
		return result;
	}

	//왕의 명령과 요그제바의 명령 한 쌍. 왕의 명령이 고르게 나오도록 왕의 명령마다 묶어 돌려준다
	public static List<List<Plan>> pairs( Hall hall ) {
		EnumMap<Order, List<Plan>> result = new EnumMap<>( Order.class );
		for (Order kings : Order.values()) {
			for (Order yogs : Order.values()) {
				if (kings == yogs) continue;
				Plan plan = planAt( hall, Arrays.asList( new Command( kings, false ), new Command( yogs, true ) ), hall.king );
				if (plan != null) result.computeIfAbsent( kings, k -> new ArrayList<>() ).add( plan );
			}
		}
		return new ArrayList<>( result.values() );
	}

	private static final int MOVED = 1, RESTED = 2, STRUCK = 4;

	public static boolean canBeObeyed( Hall hall, List<Command> commands, int king, int actions ) {
		return !obeyingActions( hall, commands, king, actions ).isEmpty();
	}

	public static final int REST = -1, STRIKE = -2;

	//지키는 길 하나: 들어설 칸, REST, STRIKE. 없으면 빈 목록
	public static List<Integer> obeyingActions( Hall hall, List<Command> commands, int king, int actions ) {
		int cells = hall.free.length;
		List<Integer> layer = new ArrayList<>();
		layer.add( hall.hero * 8 );
		int[][] came = new int[actions + 1][];
		for (int n = 0; n < actions; n++) {
			came[n + 1] = new int[cells * 8];
			Arrays.fill( came[n + 1], -1 );
			List<Integer> next = new ArrayList<>();
			for (int state : layer) {
				int cell = state / 8, flags = state % 8;
				reach( came[n + 1], next, state, cell * 8 + (flags | RESTED) );
				if (hall.canHit( cell, king )) reach( came[n + 1], next, state, cell * 8 + (flags | STRUCK) );
				int x = cell % hall.width, y = cell / hall.width;
				for (int dy = -1; dy <= 1; dy++) {
					for (int dx = -1; dx <= 1; dx++) {
						int nx = x + dx, ny = y + dy;
						if ((dx == 0 && dy == 0) || nx < 0 || ny < 0 || nx >= hall.width || ny >= cells / hall.width) continue;
						int to = nx + ny * hall.width;
						if (hall.free[to] && to != king) reach( came[n + 1], next, state, to * 8 + (flags | MOVED) );
					}
				}
			}
			layer = next;
		}

		for (int state : layer) {
			int flags = state % 8;
			boolean all = true;
			for (Command c : commands) {
				all &= asSaid( c.order, (flags & MOVED) != 0, (flags & RESTED) != 0, (flags & STRUCK) != 0,
						hall.distance( state / 8, king ) ) != c.yog;
			}
			if (!all) continue;

			ArrayDeque<Integer> path = new ArrayDeque<>();
			for (int n = actions, s = state; n > 0; n--) {
				int before = came[n][s];
				if (before / 8 != s / 8)                       path.addFirst( s / 8 );
				else if (((s & ~before) & STRUCK) != 0)        path.addFirst( STRIKE );
				else if ((s & RESTED) != 0)                    path.addFirst( REST );
				else                                           path.addFirst( STRIKE );
				s = before;
			}
			return new ArrayList<>( path );
		}
		return new ArrayList<>();
	}

	private static void reach( int[] came, List<Integer> next, int from, int to ) {
		if (came[to] != -1) return;
		came[to] = from;
		next.add( to );
	}

	public static int stepsTo( boolean[] free, int width, int from, IntPredicate goal ) {
		int[] before = new int[free.length];
		int found = search( free, width, from, goal, before );
		int n = 0;
		for (int cell = found; cell != -1 && cell != from; cell = before[cell]) n++;
		return found == -1 ? -1 : n;
	}

	public static int nextStep( boolean[] free, int width, int from, IntPredicate goal ) {
		int[] before = new int[free.length];
		int cell = search( free, width, from, goal, before );
		if (cell == -1 || cell == from) return -1;
		while (before[cell] != from) cell = before[cell];
		return cell;
	}

	private static int search( boolean[] free, int width, int from, IntPredicate goal, int[] before ) {
		Arrays.fill( before, -1 );
		before[from] = from;
		ArrayDeque<Integer> queue = new ArrayDeque<>();
		queue.add( from );
		while (!queue.isEmpty()) {
			int cell = queue.poll();
			if (goal.test( cell )) return cell;
			for (int dy = -1; dy <= 1; dy++) {
				for (int dx = -1; dx <= 1; dx++) {
					int x = cell % width + dx, y = cell / width + dy;
					if (x < 0 || y < 0 || x >= width || y >= free.length / width) continue;
					int next = x + y * width;
					if (!free[next] || before[next] != -1) continue;
					before[next] = cell;
					queue.add( next );
				}
			}
		}
		return -1;
	}
}
