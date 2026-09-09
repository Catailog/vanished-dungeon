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
import dev.catailog.vanisheddungeon.ui.IconButton;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import com.watabou.noosa.Image;

public class WndOptions extends WndScaffold {

	protected static final int WIDTH_P = 120;
	protected static final int WIDTH_L = 144;

	protected static final int MARGIN        = 2;
	protected static final int BUTTON_HEIGHT = 18;

	private final String plainTitle;
	private final String message;
	private final String[] options;

	private RenderedTextBlock titleText;
	private RenderedTextBlock msgText;
	protected RedButton[] optButtons;
	protected IconButton[] optInfoButtons;

	public WndOptions( Image icon, String title, String message, String... options ) {
		super();
		this.plainTitle = null;
		this.message = message;
		this.options = options;
		if (title != null) header( new IconTitle( icon, title ) );
		layoutWindow();
	}

	public WndOptions( String title, String message, String... options ) {
		super();
		this.plainTitle = title;
		this.message = message;
		this.options = options;
		layoutWindow();
	}

	@Override
	protected int fixedWidth() {
		return PixelScene.landscape() ? WIDTH_L : WIDTH_P;
	}

	private void buildOptionButtons() {
		if (optButtons != null) return;
		optButtons = new RedButton[options.length];
		optInfoButtons = new IconButton[options.length];
		for (int i = 0; i < options.length; i++) {
			final int index = i;
			RedButton btn = new RedButton( options[i] ) {
				@Override
				protected void onClick() {
					hide();
					onSelect( index );
				}
			};
			if (hasIcon( i )) btn.icon( getIcon( i ) );
			btn.multiline = true;
			btn.enable( enabled( i ) );
			addToBody( btn );
			optButtons[i] = btn;

			if (hasInfo( i )) {
				IconButton info = new IconButton( Icons.get( Icons.INFO ) ) {
					@Override
					protected void onClick() {
						onInfo( index );
					}
				};
				addToBody( info );
				optInfoButtons[i] = info;
			}
		}
	}

	@Override
	protected float layoutBody( int width ) {
		buildOptionButtons();

		float pos = 0;
		if (plainTitle != null) {
			if (titleText == null) {
				titleText = PixelScene.renderTextBlock( plainTitle, 9 );
				titleText.hardlight( TITLE_COLOR );
				addToBody( titleText );
			}
			titleText.maxWidth( width );
			titleText.setPos( 0, 0 );
			pos = titleText.bottom() + 2 * MARGIN;
		}

		if (msgText == null) {
			msgText = PixelScene.renderTextBlock( 6 );
			addToBody( msgText );
		}
		msgText.text( message == null ? "" : message, width );
		msgText.setPos( 0, pos );
		pos = msgText.bottom() + 2 * MARGIN;

		return layoutOptions( width, pos ) - MARGIN;
	}

	protected float layoutOptions( int width, float pos ) {
		for (int i = 0; i < optButtons.length; i++) {
			RedButton btn = optButtons[i];
			if (optInfoButtons[i] == null) {
				btn.setRect( 0, pos, width, BUTTON_HEIGHT );
			} else {
				btn.setRect( 0, pos, width - BUTTON_HEIGHT, BUTTON_HEIGHT );
				optInfoButtons[i].setRect( width - BUTTON_HEIGHT, pos, BUTTON_HEIGHT, BUTTON_HEIGHT );
			}
			pos += BUTTON_HEIGHT + MARGIN;
		}
		return pos;
	}

	protected boolean enabled( int index ) {
		return true;
	}

	protected void onSelect( int index ) {}

	protected boolean hasInfo( int index ) {
		return false;
	}

	protected void onInfo( int index ) {}

	protected boolean hasIcon( int index ) {
		return false;
	}

	protected Image getIcon( int index ) {
		return null;
	}
}
