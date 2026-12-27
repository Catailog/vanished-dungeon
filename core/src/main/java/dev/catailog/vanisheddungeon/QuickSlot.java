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

package dev.catailog.vanisheddungeon;

import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.QuickCastSlot;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collection;

public class QuickSlot {

	/**
	 * Slots contain objects which are also in a player's inventory. The one exception to this is when quantity is 0,
	 * which can happen for a stackable item that has been 'used up', these are referred to as placeholders.
	 */

	//설정과 저장은 3칸짜리 페이지로 센다. 넓은 화면은 둘을 묶어 6칸을 한 페이지로 보여 준다
	public static final int PAGE_SIZE = 3;
	public static final int MIN_PAGES = 2;
	public static final int MAX_PAGES = 10;
	public static final int MIN_SIZE = PAGE_SIZE * MIN_PAGES;
	//랭킹의 옛 판은 지금 설정보다 많은 칸을 썼을 수 있어, 칸은 늘 가장 많은 만큼 두고 설정에 없는 페이지는 비워 둔다
	public static final int MAX_SIZE = PAGE_SIZE * MAX_PAGES;

	private Item[] slots = new Item[MAX_SIZE];

	public static int size(){
		return PAGE_SIZE * VDSettings.quickslotPages();
	}


	//direct array interaction methods, everything should build from these methods.
	public void setSlot(int slot, Item item){
		clearItem(item); //we don't want to allow the same item in multiple slots.
		slots[slot] = item;
	}

	public void clearSlot(int slot){
		slots[slot] = null;
	}

	public void reset(){
		slots = new Item[MAX_SIZE];
	}

	public Item getItem(int slot){
		return slots[slot];
	}

	//utility methods, for easier use of the internal array.
	public int getSlot(Item item) {
		for (int i = 0; i < MAX_SIZE; i++) {
			if (getItem(i) == item) {
				return i;
			}
		}
		return -1;
	}

	public Boolean isPlaceholder(int slot){
		return getItem(slot) != null && getItem(slot).quantity() == 0;
	}

	public Boolean isNonePlaceholder(int slot){
		return getItem(slot) != null && getItem(slot).quantity() > 0;
	}

	public void clearItem(Item item){
		if (contains(item)) {
			clearSlot(getSlot(item));
		}
	}

	public boolean contains(Item item){
		return getSlot(item) != -1;
	}

	public void replacePlaceholder(Item item) {
		for (int i = 0; i < MAX_SIZE; i++) {
			if (isPlaceholder(i) && item.isSimilar(getItem(i))) {
				setSlot(i, item);
			}
		}
	}

	public void convertToPlaceholder(Item item){
		
		if (contains(item)) {
			Item placeholder = item.virtual();
			if (placeholder == null) return;
			
			for (int i = 0; i < MAX_SIZE; i++) {
				if (getItem(i) == item) setSlot(i, placeholder);
			}
		}
	}

	public Item randomNonePlaceholder(){

		ArrayList<Item> result = new ArrayList<>();
		for (int i = 0; i < MAX_SIZE; i ++) {
			if (getItem(i) != null && !isPlaceholder(i) && !(getItem(i) instanceof QuickCastSlot)) {
				result.add(getItem(i));
			}
		}
		return Random.element(result);
	}

	private final String PLACEHOLDERS = "placeholders";
	private final String PLACEMENTS = "placements";
	private final String STORED_AT = "quickslots_stored_at";

	/**
	 * Placements array is used as order is preserved while bundling, but exact index is not, so if we
	 * bundle both the placeholders (which preserves their order) and an array telling us where the placeholders are,
	 * we can reconstruct them perfectly.
	 */

	public void storePlaceholders(Bundle bundle){
		ArrayList<Item> placeholders = new ArrayList<>(MAX_SIZE);
		boolean[] placements = new boolean[MAX_SIZE];

		for (int i = 0; i < MAX_SIZE; i++) {
			//주문 표식은 가방에 없어 아이템과 함께 저장되지 않으므로 자리표시와 같이 저장한다
			if (isPlaceholder(i) || getItem(i) instanceof QuickCastSlot) {
				placeholders.add(getItem(i));
				placements[i] = true;
			}
		}
		bundle.put( PLACEHOLDERS, placeholders );
		bundle.put( PLACEMENTS, placements );
		if (usesExtraPages()) bundle.put( STORED_AT, System.currentTimeMillis() );
	}

	public void restorePlaceholders(Bundle bundle){
		Collection<Bundlable> placeholders = bundle.getCollection(PLACEHOLDERS);
		boolean[] placements = bundle.getBooleanArray( PLACEMENTS );

		int i = 0;
		for (Bundlable item : placeholders){
			while (!placements[i]){
				i++;
			}
			setSlot( i, (Item)item );
			i++;
		}

	}

	private boolean usesExtraPages(){
		for (int i = MIN_SIZE; i < MAX_SIZE; i++) {
			if (getItem(i) != null) return true;
		}
		return false;
	}

	public void clearMissingPages(){
		for (int i = size(); i < MAX_SIZE; i++) {
			clearSlot(i);
		}
	}

	//저장한 뒤에 페이지를 줄였다가 다시 늘렸어도 그 페이지는 비어 있어야 한다. 가방의 아이템까지 되살린 뒤에 부른다
	public void clearPagesCutSince(Bundle bundle){
		if (!usesExtraPages()) return;
		clearMissingPages();
		long storedAt = bundle.getLong(STORED_AT);
		for (int i = MIN_SIZE; i < size(); i++) {
			if (storedAt <= VDSettings.quickslotPageCutAt(i / PAGE_SIZE)) clearSlot(i);
		}
	}

}
