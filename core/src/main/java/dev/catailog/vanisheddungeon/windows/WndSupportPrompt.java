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

import dev.catailog.vanisheddungeon.SPDSettings;
import dev.catailog.vanisheddungeon.ShatteredPixelDungeon;
import dev.catailog.vanisheddungeon.messages.Languages;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.scenes.SupporterScene;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.RedButton;

public class WndSupportPrompt extends WndTitledMessage {

	protected static final int WIDTH_P = 120;
	protected static final int WIDTH_L = 200;

	public WndSupportPrompt() {
		super( new IconTitle( Icons.get( Icons.SHPX ), Messages.get( WndSupportPrompt.class, "title" ) ),
				buildMessage(), false );

		RedButton link = new RedButton( Messages.get( SupporterScene.class, "supporter_link" ) ) {
			@Override
			protected void onClick() {
				super.onClick();
				String url = "https://www.patreon.com/ShatteredPixel";
				//tracking codes, so that the website knows where this pageview came from
				url += "?utm_source=shatteredpd";
				url += "&utm_medium=supporter_prompt";
				url += "&utm_campaign=ingame_link";
				ShatteredPixelDungeon.platform.openURI( url );
				SPDSettings.supportNagged( true );
				WndSupportPrompt.super.hide();
			}
		};

		RedButton close = new RedButton( Messages.get( this, "close" ) ) {
			@Override
			protected void onClick() {
				super.onClick();
				SPDSettings.supportNagged( true );
				WndSupportPrompt.super.hide();
			}
		};

		footer( new ButtonColumn( 18, 2, link, close ) );
		layoutWindow();
	}

	private static String buildMessage() {
		String message = Messages.get( WndSupportPrompt.class, "intro" );
		message += "\n\n" + Messages.get( SupporterScene.class, "patreon_msg" );
		if (Messages.lang() != Languages.ENGLISH) {
			message += "\n" + Messages.get( SupporterScene.class, "patreon_english" );
		}
		message += "\n- Evan";
		return message;
	}

	@Override
	protected int fixedWidth() {
		return PixelScene.landscape() ? WIDTH_L : WIDTH_P;
	}

	@Override
	public void hide() {
		//do nothing, have to close via the close button
	}
}
