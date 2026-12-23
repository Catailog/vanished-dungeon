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

package dev.catailog.vanisheddungeon.items.quest;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Blacksmith;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.weapon.melee.MeleeWeapon;
import dev.catailog.vanisheddungeon.levels.MiningLevel;
import dev.catailog.vanisheddungeon.levels.PangaionLevel;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

public class Pickaxe extends MeleeWeapon {

	public boolean keptSinceReturned = false;
	
	{
		image = ItemSpriteSheet.PICKAXE;

		levelKnown = true;
		
		unique = true;
		bones = false;

		tier = 2;
	}

	@Override
	public int STRReq(int lvl) {
		return super.STRReq(lvl) + 2; //힘 요구량은 3티어, 피해 스탯은 2티어
	}

	//광산은 곡괭이를 지녀야 나갈 수 있고, 판가이온은 곡괭이로만 싸울 수 있다
	public static boolean neededHere( Item item ) {
		return item instanceof Pickaxe && (Dungeon.level instanceof MiningLevel || Dungeon.level instanceof PangaionLevel);
	}

	//퀘스트를 끝낸 뒤에 지닌 것은 되산 것이라 보통 무기다
	@Override
	public boolean staysOnFloor() {
		return super.staysOnFloor() || !Blacksmith.Quest.completed();
	}

	@Override
	protected void onDetach() {
		keptSinceReturned = false;
	}

	//장착은 가방에서 떼어 손으로 옮기는 것이라 지니고 있던 기록을 끊지 않음
	@Override
	public boolean doEquip( Hero hero ) {
		boolean kept = keptSinceReturned;
		boolean equipped = super.doEquip( hero );
		keptSinceReturned = kept;
		return equipped;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		if (Dungeon.level instanceof MiningLevel){
			actions.remove(AC_DROP);
			actions.remove(AC_THROW);
		}
		return actions;
	}

	@Override
	public boolean keptThroughLostInventory() {
		//pickaxe is always kept when it's needed for the mining level
		return super.keptThroughLostInventory() || Dungeon.level instanceof MiningLevel;
	}
	private static final String KEPT_SINCE_RETURNED = "kept_since_returned";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( KEPT_SINCE_RETURNED, keptSinceReturned );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		keptSinceReturned = bundle.getBoolean( KEPT_SINCE_RETURNED );
	}

}
