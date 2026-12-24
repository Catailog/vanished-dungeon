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

package dev.catailog.vanisheddungeon.items.trinkets;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashSet;

public class ThreadOfRegret extends Trinket {

	{
		image = ItemSpriteSheet.REGRET_THREAD;
	}

	@Override
	protected int upgradeEnergyCost() {
		//6 -> 10(16) -> 15(31) -> 20(51)
		return 10+5*level();
	}

	@Override
	public String statsDesc() {
		if (isIdentified()){
			return Messages.get(this, "stats_desc", Messages.decimalFormat("#.##", 100*followChance(buffedLvl())));
		} else {
			return Messages.get(this, "typical_stats_desc", Messages.decimalFormat("#.##", 100*followChance(0)));
		}
	}

	public static float followChance( int level ){
		if (level < 0){
			return 0f;
		} else {
			return Math.min( 1f, 0.25f + 0.25f*level );
		}
	}

	private final HashSet<Integer> leftFloors = new HashSet<>();

	private Item following = null;
	private int followingDepth = -1;

	private static final long SEED_SALT = 3389L;

	//영웅이 떠나는 층에 아직 있고 저장 전일 때 호출
	public static void onLeaveFloor( int destDepth ){
		if (Dungeon.hero == null || destDepth <= Dungeon.depth) return;
		ThreadOfRegret thread = Dungeon.hero.belongings.getItem(ThreadOfRegret.class);
		if (thread == null || thread.following != null || !firstTimeOn(Dungeon.level, thread.leftFloors)) return;

		ArrayList<Heap> heaps = new ArrayList<>();
		ArrayList<Item> items = new ArrayList<>();
		for (Heap heap : Dungeon.level.heaps.valueList()){
			if (heap.type != Heap.Type.HEAP) continue;
			for (Item item : heap.items){
				if (item.staysOnFloor()) continue;
				heaps.add(heap);
				items.add(item);
			}
		}
		if (items.isEmpty()) return;

		int picked;
		Random.pushGenerator(floorSeed(Dungeon.level, SEED_SALT));
		try {
			if (Random.Float() >= procChance(followChance(thread.buffedLvl()))) return;
			picked = Random.Int(items.size());
		} finally {
			Random.popGenerator();
		}

		//옛 층은 이미 화면에 없으므로 스프라이트는 건드리지 않고 heap만 바꿈
		Heap heap = heaps.get(picked);
		Item item = items.get(picked);
		heap.items.remove(item);
		if (heap.items.isEmpty()) Dungeon.level.heaps.remove(heap.pos);

		thread.following = item;
		thread.followingDepth = destDepth;
	}

	public static void deliver(){
		if (Dungeon.hero == null) return;
		ThreadOfRegret thread = Dungeon.hero.belongings.getItem(ThreadOfRegret.class);
		if (thread == null || thread.following == null || Dungeon.depth != thread.followingDepth) return;

		Item item = thread.following;
		thread.following = null;
		thread.followingDepth = -1;
		Dungeon.level.drop(item, Dungeon.hero.pos);
		GLog.p(Messages.get(ThreadOfRegret.class, "followed", item.title()));
	}

	private static final String LEFT_FLOORS     = "left_floors";
	private static final String FOLLOWING       = "following";
	private static final String FOLLOWING_DEPTH = "following_depth";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		int[] floors = new int[leftFloors.size()];
		int i = 0;
		for (int floor : leftFloors) floors[i++] = floor;
		bundle.put(LEFT_FLOORS, floors);
		if (following != null){
			bundle.put(FOLLOWING, following);
			bundle.put(FOLLOWING_DEPTH, followingDepth);
		}
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		leftFloors.clear();
		if (bundle.contains(LEFT_FLOORS)){
			for (int floor : bundle.getIntArray(LEFT_FLOORS)) leftFloors.add(floor);
		}
		if (bundle.contains(FOLLOWING)){
			following = (Item) bundle.get(FOLLOWING);
			followingDepth = bundle.getInt(FOLLOWING_DEPTH);
		}
	}

}
