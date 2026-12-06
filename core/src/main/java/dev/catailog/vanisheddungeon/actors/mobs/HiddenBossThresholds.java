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

import com.watabou.utils.Bundle;

public class HiddenBossThresholds {

	private static final int[] PHASE_FLOORS = { 60, 30 };
	private static final int[][] THRESHOLDS = { { 85, 75, 65 }, { 55, 45, 35 }, { 25, 15, 5 } };
	public static final int PER_PHASE = 3;

	private int phase = 1;
	//슬롯 = (페이즈 - 1) * 3 + 페이즈 내 기준선 순번
	private boolean[] spent = new boolean[THRESHOLDS.length * PER_PHASE];

	//그 페이즈가 맡은 체력의 아래 끝과 위 끝
	public static int phaseFloor( int phase, int ht ) {
		return phase > PHASE_FLOORS.length ? 0 : PHASE_FLOORS[phase - 1] * ht / 100;
	}

	public static int phaseTop( int phase, int ht ) {
		return phase == 1 ? ht : phaseFloor( phase - 1, ht );
	}

	public int phase() {
		return phase;
	}

	public boolean spent( int slot ) {
		return spent[slot];
	}

	//주어진 체력보다 낮은 문턱 중 가장 높은 것(체력값). 체력이 모든 문턱 아래면 -1
	//한 번 맞아도 체력이 그 문턱을 넘지 못함(cappedDamage 참조). 그래서 모든 문턱에 정확히 닿아
	//패턴이 시전되고, 아무리 세게 맞아도 건너뛰지 않음
	public static int nextThresholdHp( int hp, int ht ) {
		int best = -1;
		for (int[] phaseThresholds : THRESHOLDS) {
			for (int percent : phaseThresholds) {
				int at = percent * ht / 100;
				if (at < hp && at > best) best = at;
			}
		}
		return best;
	}

	public static int cappedDamage( int hp, int ht, int dmg ) {
		int floor = nextThresholdHp( hp, ht );
		return floor < 0 ? dmg : Math.min( dmg, hp - floor );
	}

	//페이즈를 앞으로 진행(보스가 아무리 회복해도 되돌리지 않음)
	//체력이 다시 위로 오른 문턱은 재시전 가능하게 되돌림
	//이번에 시전할 이 페이즈의 문턱 번호를 반환. 첫째는 0, 없으면 -1
	//한 번에 여러 문턱을 넘으면 가장 깊은 것만 시전하고 전부 소진 처리
	//보스가 시전할 수 없는 상태면 아무것도 소진하지 않아 나중에 시전됨
	public int update( int hp, int ht, boolean mayCast ) {
		int reached = hp * 100 <= PHASE_FLOORS[1] * ht ? 3 : hp * 100 <= PHASE_FLOORS[0] * ht ? 2 : 1;
		if (reached > phase) phase = reached;

		int[] thresholds = THRESHOLDS[phase - 1];
		int deepest = -1;
		for (int i = 0; i < thresholds.length; i++) {
			int slot = (phase - 1) * PER_PHASE + i;
			if (hp * 100 > thresholds[i] * ht) {
				spent[slot] = false;
			} else if (!spent[slot]) {
				deepest = i;
			}
		}
		if (deepest < 0 || !mayCast) return -1;

		for (int i = 0; i <= deepest; i++) spent[(phase - 1) * PER_PHASE + i] = true;
		return deepest;
	}

	private static final String PHASE = "phase";
	private static final String SPENT = "spent";

	public void storeInBundle( Bundle bundle ) {
		bundle.put( PHASE, phase );
		bundle.put( SPENT, spent );
	}

	public void restoreFromBundle( Bundle bundle ) {
		phase = Math.max( 1, bundle.getInt( PHASE ) );
		boolean[] storedSpent = bundle.getBooleanArray( SPENT );
		if (storedSpent != null && storedSpent.length == spent.length) spent = storedSpent;
	}
}
