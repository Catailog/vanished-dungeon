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
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

//낭떠러지로 통째로 떨어진 상자나 무덤. 아래층의 떨어진 물건 목록에 실려 갔다가 그 층에서 다시 상자로 놓인다
public class FallenHeap extends Item {

	private Heap.Type type = Heap.Type.CHEST;
	private ArrayList<Item> contents = new ArrayList<>();
	private int fromDepth;

	public FallenHeap() {
	}

	public FallenHeap( Heap heap ) {
		type = heap.type;
		contents.addAll( heap.items );
		fromDepth = heap.keyDepth();
	}

	public static boolean fallsWhole( Heap heap ) {
		return heap.type == Heap.Type.CHEST || heap.type == Heap.Type.LOCKED_CHEST
				|| heap.type == Heap.Type.CRYSTAL_CHEST || heap.type == Heap.Type.TOMB;
	}

	public void land( int pos ) {
		if (contents.isEmpty()) return;
		Heap heap = Dungeon.level.drop( contents.get( 0 ), pos );
		for (int i = 1; i < contents.size(); i++) {
			heap.items.add( contents.get( i ) );
		}
		heap.type = type;
		heap.fromDepth = fromDepth;
		if (heap.sprite != null) heap.sprite.view( heap );
	}

	private static final String TYPE = "type";
	private static final String CONTENTS = "contents";
	private static final String FROM_DEPTH = "from_depth";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( TYPE, type );
		bundle.put( CONTENTS, contents );
		bundle.put( FROM_DEPTH, fromDepth );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		type = bundle.getEnum( TYPE, Heap.Type.class );
		contents = new ArrayList<>();
		for (Bundlable b : bundle.getCollection( CONTENTS )) {
			if (b != null) contents.add( (Item) b );
		}
		fromDepth = bundle.getInt( FROM_DEPTH );
	}
}
