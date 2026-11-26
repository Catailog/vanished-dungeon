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

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Imp;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.levels.ColosseumLevel;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.ImpSprite;
import dev.catailog.vanisheddungeon.ui.ItemButton;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

public class WndColosseumPrize extends WndScaffold {

	private static final int BTN_SIZE = 28;
	private static final int BTN_GAP  = 4;

	private final ArrayList<Item> prizes;

	private RenderedTextBlock message;
	private CenteredRow buttonRow;

	public WndColosseumPrize( ArrayList<Item> prizes ) {
		super();
		this.prizes = prizes;

		header( new IconTitle( new ImpSprite(), Messages.titleCase( Messages.get( Imp.class, "name" ) ) ) );

		layoutWindow();
	}

	@Override
	protected int fixedWidth() {
		return WIDTH_MIN;
	}

	@Override
	protected float layoutBody( int width ) {
		if (message == null) {
			message = PixelScene.renderTextBlock( Messages.get( this, "prompt" ), 6 );
			addToBody( message );
		}
		message.maxWidth( width );
		message.setPos( 0, 0 );

		if (buttonRow == null) {
			ItemButton[] buttons = new ItemButton[prizes.size()];
			for (int i = 0; i < buttons.length; i++) {
				ItemButton btn = new ItemButton() {
					@Override
					protected void onClick() {
						GameScene.show( new PrizeWindow( item() ) );
					}
				};
				btn.item( prizes.get( i ) );
				buttons[i] = btn;
			}
			buttonRow = new CenteredRow( BTN_SIZE, BTN_GAP, buttons );
			addToBody( buttonRow );
		}

		buttonRow.setRect( 0, message.bottom() + BTN_GAP, width, 0 );

		return buttonRow.bottom();
	}

	@Override
	public void onBackPressed() {
	}

	@Override
	protected boolean hasCloseButton() {
		return false;
	}

	private class PrizeWindow extends WndInfoItem {

		public PrizeWindow( Item item ) {
			super( item, false );
			confirmCancelFooter( () -> {
				Sample.INSTANCE.play( Assets.Sounds.EVOKE );
				Item.evoke( Dungeon.hero );
				if (Dungeon.level instanceof ColosseumLevel) {
					((ColosseumLevel) Dungeon.level).prizeTaken( item );
				}
				WndColosseumPrize.this.hide();
			} );
			layoutWindow();
		}
	}
}
