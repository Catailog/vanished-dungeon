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

import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;

public class WndIconChoice extends WndScaffold {

	public static int BTN_SIZE = 20;

	public interface Chosen {
		void onChosen( int index );
	}

	private final String message;
	private final Image[] icons;
	private final String[] names;
	private final Chosen chosen;
	private boolean keepOpen = false;

	public WndIconChoice( Image headerIcon, String title, String message, Image[] icons, String[] names, Chosen chosen ) {
		super();
		this.message = message;
		this.icons = icons;
		this.names = names;
		this.chosen = chosen;

		header( new IconTitle( headerIcon, title ) );
		layoutWindow();
	}

	//고른 것의 창을 이 창 위에 띄워, 그 창을 닫으면 이 목록으로 돌아온다
	public WndIconChoice keepOpen() {
		keepOpen = true;
		return this;
	}

	@Override
	protected int fixedWidth() {
		return WIDTH_MIN;
	}

	@Override
	protected float layoutBody( int width ) {
		Component body = bodyContent();

		RenderedTextBlock msg = PixelScene.renderTextBlock( message, 6 );
		msg.maxWidth( width );
		msg.setPos( 0, 0 );
		body.add( msg );

		int top = (int)msg.bottom() + 4;
		int perRow = Math.max( 1, (width - 2) / (BTN_SIZE + 4) );
		for (int i = 0; i < icons.length; i++) {
			RedButton button = new ChoiceButton( i );
			body.add( button );

			int column = i % perRow;
			int row = i / perRow;
			int inRow = Math.min( perRow, icons.length - row * perRow );
			int left = 2 + (width - inRow * (BTN_SIZE + 4)) / 2 + column * (BTN_SIZE + 4);
			button.setRect( left, top + row * (BTN_SIZE + 4), BTN_SIZE, BTN_SIZE );
		}
		return top + ((icons.length + perRow - 1) / perRow) * (BTN_SIZE + 4);
	}

	private class ChoiceButton extends RedButton {

		private final int index;

		ChoiceButton( int index ) {
			super( "" );
			this.index = index;
			icon( fit( icons[index] ) );
		}

		private Image fit( Image icon ) {
			float room = BTN_SIZE - 4;
			float longest = Math.max( icon.width(), icon.height() );
			if (longest > room) icon.scale.set( room / longest );
			return icon;
		}

		@Override
		protected void onClick() {
			if (!keepOpen) hide();
			chosen.onChosen( index );
		}

		@Override
		protected String hoverText() {
			return names[index];
		}
	}
}
