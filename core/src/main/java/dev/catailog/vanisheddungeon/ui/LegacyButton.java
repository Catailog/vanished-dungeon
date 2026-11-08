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

package dev.catailog.vanisheddungeon.ui;

import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;
import dev.catailog.vanisheddungeon.Chrome;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.PixelScene;

public class LegacyButton extends Component {

	public static final int WIDTH       = 34;
	public static final int BUTTON_SIZE = 26;

	private static final int CORNER_GAP = 3;

	private static final int BOUGHT     = 0xFFFF44;
	private static final int PRICE_OK   = 0x88FF88;
	private static final int PRICE_DEAR = 0xFF8888;
	private static final int TURNED_OFF = 0x888888;

	private StyledButton button;
	private RenderedTextBlock name;
	private RenderedTextBlock count;
	private Component status;

	public LegacyButton( Image icon, String title, int level, int max, boolean enabled, int nextPrice, int obols, final Runnable onClick ) {
		boolean maxed = nextPrice < 0;
		boolean affordable = !maxed && nextPrice <= obols;
		boolean off = level > 0 && !enabled;

		if (off || (!maxed && !affordable)) {
			icon.brightness( 0.45f );
		} else if (maxed) {
			icon.hardlight( 1.3f, 1.15f, 0.6f );
		}

		Chrome.Type frame = maxed ? Chrome.Type.TOAST : affordable ? Chrome.Type.RED_BUTTON : Chrome.Type.BUTTON_OFF;
		build( frame, icon, title, off ? Messages.get( LegacyButton.class, "off" ) : level + "/" + max,
				off ? TURNED_OFF : maxed ? BOUGHT : 0xFFFFFF, onClick );

		if (maxed) {
			RenderedTextBlock bought = PixelScene.renderTextBlock( Messages.get( LegacyButton.class, "max" ), 6 );
			bought.hardlight( BOUGHT );
			status = bought;
		} else {
			ObolAmount price = new ObolAmount( nextPrice, 6 );
			price.hardlight( affordable ? PRICE_OK : PRICE_DEAR );
			status = price;
		}
		add( status );
	}

	public LegacyButton( Image icon, String title, int level, int max, final Runnable onClick ) {
		build( Chrome.Type.RED_BUTTON, icon, title, level + "/" + max, 0xFFFFFF, onClick );
	}

	private void build( Chrome.Type frame, Image icon, String title, String corner, int cornerColor, final Runnable onClick ) {
		button = new StyledButton( frame, "" ) {
			@Override
			protected void onClick() {
				super.onClick();
				onClick.run();
			}
		};
		button.icon( icon );
		add( button );

		count = PixelScene.renderTextBlock( corner, 6 );
		count.hardlight( cornerColor );
		add( count );

		name = PixelScene.renderTextBlock( title, 6 );
		name.align( RenderedTextBlock.CENTER_ALIGN );
		add( name );
	}

	@Override
	protected void layout() {
		button.setRect( x + (width - BUTTON_SIZE) / 2f, y, BUTTON_SIZE, BUTTON_SIZE );
		PixelScene.align( button );

		count.setPos( button.right() - CORNER_GAP - count.width(), button.bottom() - CORNER_GAP - count.height() );
		PixelScene.align( count );

		name.maxWidth( (int) width );
		name.setPos( x + (width - name.width()) / 2f, button.bottom() + 2 );
		PixelScene.align( name );

		if (status != null) {
			status.setPos( x + (width - status.width()) / 2f, name.bottom() + 1 );
			PixelScene.align( status );
			height = status.bottom() - y;
		} else {
			height = name.bottom() - y;
		}
	}
}
