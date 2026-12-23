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
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.armor.Armor;
import dev.catailog.vanisheddungeon.items.rings.Ring;
import dev.catailog.vanisheddungeon.items.wands.Wand;
import dev.catailog.vanisheddungeon.items.weapon.Weapon;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Random;

import java.util.IdentityHashMap;
import java.util.Map;

public class DoubleSidedAce extends Trinket {

	{
		image = ItemSpriteSheet.DOUBLE_ACE;
	}

	@Override
	protected int upgradeEnergyCost() {
		//6 -> 10(16) -> 15(31) -> 20(51)
		return 10+5*level();
	}

	@Override
	public String statsDesc() {
		if (isIdentified()){
			return Messages.get(this, "stats_desc",
					Messages.decimalFormat("#.##", 100*swingChance(buffedLvl())),
					Messages.decimalFormat("#.#", 100*upChance(buffedLvl())));
		} else {
			return Messages.get(this, "typical_stats_desc",
					Messages.decimalFormat("#.##", 100*swingChance(0)),
					Messages.decimalFormat("#.#", 100*upChance(0)));
		}
	}

	public static float swingChance( int level ){
		if (level < 0){
			return 0f;
		} else {
			return 0.25f + 0.25f*level;
		}
	}

	public static float upChance( int level ){
		return 0.5f + 0.1f*Math.max(0, level)/MAX_LEVEL;
	}

	//던전에 장비를 처음 놓는 동안 0 초과: 층 생성, 쓰러뜨린 적의 전리품 드롭,
	//부유함의 반지 추가 드롭. 그 밖의 때(변환, 줍기, 버리기)에 만든 장비는 그대로 둠
	private static int placing = 0;

	public static void placing( Runnable placement ){
		placing++;
		try {
			placement.run();
		} finally {
			placing--;
		}
	}

	private static final long SEED_SALT = 5381L;
	//층을 만드는 동안 0 이상
	private static int floorSwings = -1;
	//상자, 열쇠, 자리가 강화 수치와 저주를 보고 정해지므로, 층을 다 만든 뒤에 바꾼다
	private static final IdentityHashMap<Item, Integer> floorChanges = new IdentityHashMap<>();
	private static final IdentityHashMap<Item, Boolean> uncursed = new IdentityHashMap<>();

	public static void placingFloor( Runnable placement ){
		floorSwings = 0;
		try {
			placing(placement);
			for (Map.Entry<Item, Integer> change : floorChanges.entrySet()){
				Item item = change.getKey();
				boolean keepsUncursed = uncursed.containsKey(item) || (item.cursedKnown && !item.cursed);
				change(item, change.getValue());
				if (keepsUncursed) item.cursed = false;
			}
		} finally {
			floorSwings = -1;
			floorChanges.clear();
			uncursed.clear();
		}
	}

	//저주를 벗겨 놓되 그 사실을 알리지 않는 장비
	public static void keepUncursed( Item item ){
		if (floorSwings >= 0) uncursed.put(item, true);
	}

	//층의 난수를 하나라도 쓰면 가면을 지녔을 때 같은 시드의 층이 달라진다
	private static long nextSeed(){
		return floorSwings < 0 ? Random.Long() : Dungeon.seedCurDepth() + SEED_SALT * ++floorSwings;
	}

	private static int exempt = 0;

	public static void beginExempt(){
		exempt++;
	}

	public static void endExempt(){
		exempt--;
	}

	public static void swing( Item item ){
		if (placing == 0 || exempt > 0) return;
		if (!(item instanceof Weapon || item instanceof Armor || item instanceof Ring || item instanceof Wand)) return;
		int level = trinketLevel(DoubleSidedAce.class);
		if (level < 0) return;

		int change = 0;
		Random.pushGenerator(nextSeed());
		try {
			if (Random.Float() < procChance(swingChance(level))){
				change = Random.Float() < upChance(level) ? 1 : -1;
			}
		} finally {
			Random.popGenerator();
		}
		if (floorSwings >= 0) floorChanges.put(item, change);
		else change(item, change);
	}

	private static void change( Item item, int change ){
		if (change == 0) return;
		item.level(item.level() + change);
		if (change < 0) item.cursed = true;
		else if (item instanceof Wand) ((Wand) item).curCharges++;
	}

}
