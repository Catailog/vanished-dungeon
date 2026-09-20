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

package dev.catailog.vanisheddungeon.actors.mobs.npcs;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.weapon.melee.MeleeWeapon;
import com.watabou.utils.BArray;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class GorgonMerchant extends Shopkeeper {

	private static final int[] CANDIDATE_FLOORS = {6, 11, 16};

	//이번 판에서 어느 지역 경계 층의 상점 주인이 남을지 정함. 첫 후보 층 기준 시드라
	//따로 저장하지 않아도 판 내내 같음. 던전 시드가 같으면 항상 같은 선택.
	public static int gorgonFloor(){
		Random.pushGenerator(Dungeon.seedForDepth(CANDIDATE_FLOORS[0], 0));
			int floor = CANDIDATE_FLOORS[Random.Int(CANDIDATE_FLOORS.length)];
		Random.popGenerator();
		return floor;
	}

	private static final int STOCK_SIZE = 20;
	private static final int SHOP_RADIUS = 4;

	//이 상점 주인이 파는 것을 티어 5 무기 20개로 교체. 여러 번 불러도 안전함.
	//같은 시드로 같은 칸을 다시 굴리므로 호출이 반복돼도(예: 영웅이 이 층에 있는 동안
	//층 전환마다) 흔들리지 않고 같은 결과가 나옴.
	public static void convertToGorgonStock(Shopkeeper keeper){
		PathFinder.buildDistanceMap(keeper.pos, BArray.not(Dungeon.level.solid, null), SHOP_RADIUS);

		ArrayList<Integer> saleCells = new ArrayList<>();
		for (int i = 0; i < Dungeon.level.length(); i++){
			if (PathFinder.distance[i] < Integer.MAX_VALUE){
				Heap heap = Dungeon.level.heaps.get(i);
				if (heap != null && heap.type == Heap.Type.FOR_SALE){
					saleCells.add(i);
					heap.destroy();
				}
			}
		}
		for (int i = 0; i < Dungeon.level.length() && saleCells.size() < STOCK_SIZE; i++){
			if (i != keeper.pos
					&& PathFinder.distance[i] < Integer.MAX_VALUE
					&& Dungeon.level.passable[i]
					&& Dungeon.level.heaps.get(i) == null
					&& Actor.findChar(i) == null){
				saleCells.add(i);
			}
		}

		Random.pushGenerator(Dungeon.seedCurDepth());
			for (int cell : saleCells){
				MeleeWeapon weapon = (MeleeWeapon) Generator.random(Generator.wepTiers[4]);
				weapon.enchant(null);
				weapon.cursed = false;
				weapon.level(0);
				weapon.identify(false);
				Dungeon.level.drop(weapon, cell).type = Heap.Type.FOR_SALE;
			}
		Random.popGenerator();
	}
}
