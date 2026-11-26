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

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.ui.InventoryPane;
import dev.catailog.vanisheddungeon.ui.ItemJournalButton;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.ui.Window;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

public class WndUseItem extends WndInfoItem {

	private static final float BUTTON_HEIGHT = 16;

	public Window owner;
	public Item item;

	public WndUseItem( final Window owner, final Item item ) {

		super( item, false );

		this.owner = owner;
		this.item = item;

		if (Dungeon.hero.isAlive() && Dungeon.hero.belongings.contains( item )) {

			final ArrayList<RedButton> buttons = new ArrayList<>();
			for (final String action : item.actions( Dungeon.hero )) {

				RedButton btn = new RedButton( item.actionName( action, Dungeon.hero ), 8 ) {
					@Override
					protected void onClick() {
						hide();
						if (owner != null && owner.parent != null) owner.hide();
						if (Dungeon.hero.isAlive() && Dungeon.hero.belongings.contains( item )) {
							item.execute( Dungeon.hero, action );
						}
						Item.updateQuickslot();
						if (action.equals( item.defaultAction() ) && item.usesTargeting && owner == null) {
							InventoryPane.useTargeting();
						}
					}
				};
				btn.setSize( btn.reqWidth(), BUTTON_HEIGHT );
				if (action.equals( item.defaultAction() )) {
					btn.textColor( TITLE_COLOR );
				}
				buttons.add( btn );
			}

			Component foot = new Component() {
				@Override
				protected void layout() {
					height = layoutButtons( buttons, this.x, this.y, this.width );
				}
			};
			for (RedButton b : buttons) foot.add( b );
			footer( foot );
		}

		layoutWindow();

		ItemJournalButton journal = new ItemJournalButton( item, this );
		journal.setRect( width - closeInset() - 16, 0, 16, 16 );
		add( journal );
	}

	@Override
	protected int headerRightInset() {
		return 16;
	}

	private static float layoutButtons( ArrayList<RedButton> buttons, float x0, float y0, float width ) {
		ArrayList<RedButton> queue = new ArrayList<>( buttons );
		ArrayList<RedButton> curRow = new ArrayList<>();
		float widthLeftThisRow = width;
		float y = y0;

		while (!queue.isEmpty()) {
			RedButton btn = queue.get( 0 );
			btn.setSize( btn.reqWidth(), BUTTON_HEIGHT );

			widthLeftThisRow -= btn.width();
			if (curRow.isEmpty()) {
				curRow.add( btn );
				queue.remove( btn );
			} else {
				widthLeftThisRow -= 1;
				if (widthLeftThisRow >= 0) {
					curRow.add( btn );
					queue.remove( btn );
				}
			}

			if (queue.isEmpty() || widthLeftThisRow <= 0 || curRow.size() >= 3) {

				widthLeftThisRow = width - (curRow.size() - 1);
				for (RedButton b : curRow) {
					widthLeftThisRow -= b.width();
				}

				while (widthLeftThisRow > 0) {

					ArrayList<RedButton> shortest = new ArrayList<>();
					RedButton secondShortest = null;

					for (RedButton b : curRow) {
						if (shortest.isEmpty()) {
							shortest.add( b );
						} else {
							if (b.width() < shortest.get( 0 ).width()) {
								secondShortest = shortest.get( 0 );
								shortest.clear();
								shortest.add( b );
							} else if (b.width() == shortest.get( 0 ).width()) {
								shortest.add( b );
							} else if (secondShortest == null || secondShortest.width() > b.width()) {
								secondShortest = b;
							}
						}
					}

					float widthToGrow;
					if (secondShortest == null) {
						widthToGrow = widthLeftThisRow / shortest.size();
						widthLeftThisRow = 0;
					} else {
						widthToGrow = secondShortest.width() - shortest.get( 0 ).width();
						if ((widthToGrow * shortest.size()) >= widthLeftThisRow) {
							widthToGrow = widthLeftThisRow / shortest.size();
							widthLeftThisRow = 0;
						} else {
							widthLeftThisRow -= widthToGrow * shortest.size();
						}
					}

					for (RedButton toGrow : shortest) {
						toGrow.setRect( 0, 0, toGrow.width() + widthToGrow, toGrow.height() );
					}
				}

				float x = x0;
				for (RedButton b : curRow) {
					b.setRect( x, y, b.width(), b.height() );
					x += b.width() + 1;
				}

				y += BUTTON_HEIGHT + 1;
				widthLeftThisRow = width;
				curRow.clear();
			}
		}

		return (y - 1) - y0;
	}
}
