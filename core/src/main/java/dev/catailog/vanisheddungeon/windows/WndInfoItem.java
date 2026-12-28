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

package dev.catailog.vanisheddungeon.windows;

import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.ItemSlot;
import dev.catailog.vanisheddungeon.ui.RedButton;

public class WndInfoItem extends WndTitledMessage {

	//only one WndInfoItem can appear at a time
	private static WndInfoItem INSTANCE;

	public WndInfoItem( Heap heap ) {
		this( heap, true );
	}

	public WndInfoItem( Heap heap, CellNotes notes ) {
		this( heap.type == Heap.Type.HEAP ? heap.peek() : null, heap, notes, true );
	}

	protected WndInfoItem( Heap heap, boolean layOut ) {
		this( heap.type == Heap.Type.HEAP ? heap.peek() : null, heap, null, layOut );
	}

	private WndInfoItem( Item peeked, Heap heap, CellNotes notes, boolean layOut ) {
		this( peeked != null ? titleFor( peeked ) : titleFor( heap ),
				peeked != null ? peeked.info() : heap.info(), notes, layOut );
	}

	public WndInfoItem( Item item ) {
		this( item, true );
	}

	public WndInfoItem( Item item, CellNotes notes ) {
		this( titleFor( item ), item.info(), notes, true );
	}

	protected WndInfoItem( Item item, boolean layOut ) {
		this( titleFor( item ), item.info(), layOut );
	}

	protected final void confirmCancelFooter( final Runnable onConfirm ) {
		RedButton btnConfirm = new RedButton( Messages.get( WndSadGhost.class, "confirm" ) ) {
			@Override
			protected void onClick() {
				hide();
				onConfirm.run();
			}
		};
		RedButton btnCancel = new RedButton( Messages.get( WndSadGhost.class, "cancel" ) ) {
			@Override
			protected void onClick() {
				hide();
			}
		};
		footer( new ButtonRow( 16, 2, btnConfirm, btnCancel ), 16 );
	}

	protected WndInfoItem( IconTitle title, String info ) {
		this( title, info, true );
	}

	protected WndInfoItem( IconTitle title, String info, boolean layOut ) {
		this( title, info, null, layOut );
	}

	private WndInfoItem( IconTitle title, String info, CellNotes notes, boolean layOut ) {
		super( title, info, notes, false );

		if (INSTANCE != null) {
			INSTANCE.hide();
		}
		INSTANCE = this;

		if (layOut) layoutWindow();
	}

	//화면을 새로 만들 때는 hide()를 거치지 않는다. 남겨 두면 다음 창이 없어진 창의 hide()를 불러 판매 가방 같은 것이 열린다
	@Override
	public void destroy() {
		super.destroy();
		if (INSTANCE == this) {
			INSTANCE = null;
		}
	}

	private static IconTitle titleFor( Item item ) {
		int color = TITLE_COLOR;
		if (item.levelKnown && item.level() > 0) {
			color = ItemSlot.UPGRADED;
		} else if (item.levelKnown && item.level() < 0) {
			color = ItemSlot.DEGRADED;
		}
		IconTitle title = new IconTitle( item );
		title.color( color );
		return title;
	}

	private static IconTitle titleFor( Heap heap ) {
		IconTitle title = new IconTitle( heap );
		title.color( TITLE_COLOR );
		return title;
	}
}
