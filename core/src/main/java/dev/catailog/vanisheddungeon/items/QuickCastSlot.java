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

package dev.catailog.vanisheddungeon.items;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.QuickSlot;
import dev.catailog.vanisheddungeon.actors.buffs.RatForm;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.QuickCast;
import dev.catailog.vanisheddungeon.ui.QuickSlotButton;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

//퀵슬롯 칸에만 있고 가방에는 들어가지 않는다. 저장은 QuickSlot이 칸 위치와 함께 한다
public class QuickCastSlot extends Item {

	public static final String AC_CAST = "CAST";

	{
		defaultAction = AC_CAST;
		stackable = false;
		unique = true;
		bones = false;
	}

	private QuickCast cast;

	public QuickCast cast() {
		return cast;
	}

	//지금 누르면 나가는 주문
	public QuickCast shown() {
		return cast == null || Dungeon.hero == null ? cast : cast.current( Dungeon.hero );
	}

	public boolean ready( Hero hero ) {
		return cast != null && cast.current( hero ).ready( hero );
	}

	public static int slotOf( QuickCast cast ) {
		for (int i = 0; i < QuickSlot.MAX_SIZE; i++) {
			Item item = Dungeon.quickslot.getItem( i );
			if (item instanceof QuickCastSlot && QuickCast.same( ((QuickCastSlot) item).cast, cast )) return i;
		}
		return -1;
	}

	//칸 왼쪽 위의 대기 턴과 쓴 횟수는 퀵슬롯을 다시 그릴 때만 바뀌므로, 주문이 올라 있으면 영웅 턴마다 다시 그린다
	public static void refreshShown() {
		for (int i = 0; i < QuickSlot.MAX_SIZE; i++) {
			if (Dungeon.quickslot.getItem( i ) instanceof QuickCastSlot) {
				updateQuickslot();
				return;
			}
		}
	}

	public static void put( QuickCast cast, int slot ) {
		int old = slotOf( cast );
		if (old != -1) Dungeon.quickslot.clearSlot( old );
		QuickCastSlot item = new QuickCastSlot();
		item.cast = cast;
		item.usesTargeting = cast.aims();
		QuickSlotButton.set( slot, item );
	}

	@Override
	public String name() {
		return cast == null ? "" : shown().name();
	}

	@Override
	public String desc() {
		return cast == null ? "" : shown().desc();
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = new ArrayList<>();
		actions.add( AC_CAST );
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		if (action.equals( AC_CAST ) && cast != null && !RatForm.blocksItems( hero )) cast.quickCast( hero );
	}

	//퀵슬롯 칸 왼쪽 위(완드 충전과 같은 자리)에 남은 대기 턴이나 쓴 횟수
	@Override
	public String status() {
		return cast == null || Dungeon.hero == null ? null : shown().badge( Dungeon.hero );
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public int value() {
		return 0;
	}

	//주문은 배낭에 든 것이 아니라 배낭을 잃어도 쓸 수 있다
	@Override
	public boolean keptThroughLostInventory() {
		return true;
	}

	private static final String CAST = "cast";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		if (cast != null) bundle.put( CAST, cast.getClass() );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		if (bundle.contains( CAST )) cast = QuickCast.find( bundle.getClass( CAST ) );
		usesTargeting = cast != null && cast.aims();
	}
}
