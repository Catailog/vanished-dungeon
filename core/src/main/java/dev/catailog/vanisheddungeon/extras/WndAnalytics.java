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

package dev.catailog.vanisheddungeon.extras;

import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.services.analytics.Analytics;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.windows.ButtonColumn;
import dev.catailog.vanisheddungeon.windows.IconTitle;
import dev.catailog.vanisheddungeon.windows.WndTitledMessage;

//플레이 기록과 튕김을 보낼지 묻는 창. 처음 한 번은 타이틀에서 저절로 뜨고, 그 뒤로는 설정에서 연다
public class WndAnalytics extends WndTitledMessage {

	private static final int WIDTH_L = 200;

	private final Runnable onAnswer;

	public WndAnalytics() {
		this( () -> {} );
	}

	public WndAnalytics( Runnable onAnswer ) {
		super( new IconTitle( Icons.get( Icons.DATA ), Messages.get( WndAnalytics.class, "title" ) ),
				Messages.get( WndAnalytics.class, "desc" ), false );
		this.onAnswer = onAnswer;

		footer( new ButtonColumn( 18, 2,
				button( "send", () -> answer( true ) ),
				button( "dont_send", () -> answer( false ) ),
				button( "privacy", () -> VanishedDungeon.platform.openURI( WndCloud.PRIVACY ) ) ) );
		layoutWindow();
	}

	private static RedButton button( String key, Runnable action ) {
		return new RedButton( Messages.get( WndAnalytics.class, key ) ) {
			@Override
			protected void onClick() {
				super.onClick();
				action.run();
			}
		};
	}

	private void answer( boolean given ) {
		Analytics.consent( given );
		onAnswer.run();
		hide();
	}

	//답하지 않고 닫으면 보내지 않는다. 한 번만 묻기로 했으므로 다시 묻지 않는다
	@Override
	public void onBackPressed() {
		if (Analytics.asking()) answer( false );
		else                    super.onBackPressed();
	}

	@Override
	protected int fixedWidth() {
		return PixelScene.landscape() ? WIDTH_L : WIDTH_MIN;
	}
}
