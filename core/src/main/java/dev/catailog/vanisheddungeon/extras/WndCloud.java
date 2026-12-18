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
import dev.catailog.vanisheddungeon.scenes.StartScene;
import dev.catailog.vanisheddungeon.services.cloud.Cloud;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.windows.ButtonColumn;
import dev.catailog.vanisheddungeon.windows.IconTitle;
import dev.catailog.vanisheddungeon.windows.WndTitledMessage;
import com.watabou.noosa.Game;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

//기록을 Google 계정과 맞추는 연결을 켜고 끄는 창
public class WndCloud extends WndTitledMessage {

	private static final int WIDTH_L = 200;
	private static final float CHECK_INTERVAL = 0.25f;

	static final String PRIVACY = "https://vanished-dungeon.catailog.dev/privacy/";

	private final String shown;
	private final boolean asking, onServer;
	private float sinceCheck = 0;

	public WndCloud() {
		this( status() );
	}

	private WndCloud( String status ) {
		super( new IconTitle( Icons.get( Icons.DATA ), Messages.get( WndCloud.class, "title" ) ), text( status ), false );
		shown = status;
		asking = Cloud.confirming();
		onServer = Cloud.onServer();

		ArrayList<Component> buttons = new ArrayList<>();
		if (asking) {
			buttons.add( button( "connect", Cloud::confirm ) );
			buttons.add( button( "cancel", this::onBackPressed ) );
		} else {
			if (Cloud.needsConnecting())    buttons.add( button( "connect", Cloud::connect ) );
			if (Cloud.canSaveNow())         buttons.add( button( "save_now", Cloud::saveNow ) );
			if (Cloud.connected())          buttons.add( button( "disconnect", Cloud::disconnect ) );
			buttons.add( button( "privacy", () -> VanishedDungeon.platform.openURI( PRIVACY ) ) );
		}

		footer( new ButtonColumn( 18, 2, buttons.toArray( new Component[0] ) ) );
		layoutWindow();
	}

	private static String text( String status ) {
		if (!Cloud.confirming()) {
			String text = Messages.get( WndCloud.class, "desc" ) + "\n\n" + status;
			return Cloud.unsaved() ? text + "\n" + Messages.get( WndCloud.class, "unsaved" ) : text;
		}
		String text = Messages.get( WndCloud.class, "totals", Cloud.confirmTotals() ) + "\n\n" + Messages.get( WndCloud.class, "confirm_" + Cloud.confirmKind() );
		return Cloud.confirmResetsLegacy() ? text + "\n\n" + Messages.get( WndCloud.class, "reset" ) : text;
	}

	private static String status() {
		String state = Cloud.confirming() ? "" : Messages.get( WndCloud.class, Cloud.state() );
		String code = Cloud.errorCode();
		if (code != null) state += " " + Messages.get( WndCloud.class, "error_code", code );
		String status = Messages.get( WndCloud.class, "state", state );
		if (!Cloud.connected()) return status;
		return status + "\n" + (Cloud.savedAt() == 0 ? Messages.get( WndCloud.class, "never_saved" )
				: Messages.get( WndCloud.class, "last_saved", StartScene.timeAgo( Cloud.savedAt() ) ));
	}

	private static RedButton button( String key, Runnable action ) {
		return new RedButton( Messages.get( WndCloud.class, key ) ) {
			@Override
			protected void onClick() {
				super.onClick();
				action.run();
			}
		};
	}

	//답하지 않고 닫는 것은 취소한 것으로 본다. 아니면 닫자마자 다시 뜬다
	@Override
	public void onBackPressed() {
		if (asking) Cloud.cancel();
		super.onBackPressed();
	}

	//상태마다 글과 단추가 달라 창을 새로 만든다
	@Override
	public synchronized void update() {
		super.update();
		sinceCheck += Game.elapsed;
		if (!alive || sinceCheck < CHECK_INTERVAL) return;
		sinceCheck = 0;
		if (onServer != Cloud.onServer() || !shown.equals( status() )) {
			hide();
			VanishedDungeon.scene().addToFront( new WndCloud() );
		}
	}

	@Override
	protected int fixedWidth() {
		return PixelScene.landscape() ? WIDTH_L : WIDTH_MIN;
	}
}
