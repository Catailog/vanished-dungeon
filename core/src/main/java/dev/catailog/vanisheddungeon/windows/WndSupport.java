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

import dev.catailog.vanisheddungeon.ShatteredPixelDungeon;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.ui.RedButton;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;

public class WndSupport extends WndTitledMessage {

	private static final int WIDTH_P = 120;
	private static final int WIDTH_L = 200;

	public WndSupport( Image icon, String title, String message, String[] linkLabels, String[] linkUrls ) {
		super( new IconTitle( icon, title ), message, false );

		Component[] buttons = new Component[linkLabels.length + 1];
		for (int i = 0; i < linkLabels.length; i++) {
			final String url = linkUrls[i];
			buttons[i] = new RedButton( linkLabels[i] ) {
				@Override
				protected void onClick() {
					super.onClick();
					ShatteredPixelDungeon.platform.openURI( url );
				}
			};
		}
		buttons[linkLabels.length] = new RedButton( Messages.get( WndSupport.class, "close" ) ) {
			@Override
			protected void onClick() {
				super.onClick();
				hide();
			}
		};

		footer( new ButtonColumn( 18, 2, buttons ) );
		layoutWindow();
	}

	@Override
	protected int fixedWidth() {
		return PixelScene.landscape() ? WIDTH_L : WIDTH_P;
	}
}
