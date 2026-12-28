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
import dev.catailog.vanisheddungeon.GamesInProgress;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.TestMode;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.replay.ReplayStage;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.HeroSelectScene;
import dev.catailog.vanisheddungeon.scenes.InterlevelScene;
import dev.catailog.vanisheddungeon.scenes.RankingsScene;
import dev.catailog.vanisheddungeon.scenes.TitleScene;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.RedButton;
import com.watabou.noosa.Game;

import java.util.ArrayList;

public class WndGame extends WndScaffold {

	private static final int BTN_HEIGHT = 20;
	private static final int GAP        = 2;

	private final ArrayList<RedButton> buttons = new ArrayList<>();
	private RedButton replay;

	public WndGame() {
		super();

		if (TestMode.ENABLED && Dungeon.hero != null && Dungeon.hero.isAlive()) {
			RedButton debug = new RedButton( Messages.get( WndGame.class, "debug" ) ) {
				@Override
				protected void onClick() {
					hide();
					GameScene.show( TestMode.debugWindow() );
				}
			};
			debug.icon( Icons.get( Icons.WARNING ) );
			buttons.add( debug );
		}

		RedButton settings = new RedButton( Messages.get( WndGame.class, "settings" ) ) {
			@Override
			protected void onClick() {
				hide();
				GameScene.show( new WndSettings() );
			}
		};
		settings.icon( Icons.get( Icons.PREFS ) );
		buttons.add( settings );

		RedButton log = new RedButton( Messages.get( WndGame.class, "log" ) ) {
			@Override
			protected void onClick() {
				hide();
				GameScene.show( new WndGameLog() );
			}
		};
		log.icon( Icons.get( Icons.JOURNAL ) );
		buttons.add( log );

		if (Dungeon.hero != null && Dungeon.hero.isAlive()) {
			replay = new RedButton( Messages.get( GameScene.class, "replay" ) ) {
				@Override
				protected void onClick() {
					hide();
					ReplayStage.enter();
				}
			};
			replay.icon( Icons.get( Icons.REPLAY ) );
			replay.enable( ReplayStage.canEnter() );
			buttons.add( replay );
		}

		if (Dungeon.challenges > 0) {
			RedButton challenges = new RedButton( Messages.get( WndGame.class, "challenges" ) ) {
				@Override
				protected void onClick() {
					hide();
					GameScene.show( new WndChallenges( Dungeon.challenges, false ) );
				}
			};
			challenges.icon( Icons.get( Icons.CHALLENGE_COLOR ) );
			buttons.add( challenges );
		}

		if (Dungeon.hero == null || !Dungeon.hero.isAlive()) {

			RedButton start = new RedButton( Messages.get( WndGame.class, "start" ) ) {
				@Override
				protected void onClick() {
					GamesInProgress.selectedClass = Dungeon.hero.heroClass;
					GamesInProgress.curSlot = GamesInProgress.firstEmpty();
					VanishedDungeon.switchScene( HeroSelectScene.class );
				}
			};
			start.icon( Icons.get( Icons.ENTER ) );
			start.textColor( TITLE_COLOR );
			buttons.add( start );

			RedButton rankings = new RedButton( Messages.get( WndGame.class, "rankings" ) ) {
				@Override
				protected void onClick() {
					InterlevelScene.mode = InterlevelScene.Mode.DESCEND;
					Game.switchScene( RankingsScene.class );
				}
			};
			rankings.icon( Icons.get( Icons.RANKINGS ) );
			buttons.add( rankings );
		}

		RedButton menu = new RedButton( Messages.get( WndGame.class, "menu" ) ) {
			@Override
			protected void onClick() {
				if (Dungeon.trySaveAll()) {
					Game.switchScene( TitleScene.class );
				} else {
					Dungeon.saveFailed = false;
					hide();
					GameScene.show( leaveUnsaved() );
				}
			}
		};
		menu.icon( Icons.get( Icons.DISPLAY ) );
		buttons.add( menu );

		for (RedButton b : buttons) addToBody( b );

		layoutWindow();
	}

	//꺼진 단추는 스스로 update되지 않으므로 창이 켜 준다
	@Override
	public synchronized void update() {
		super.update();
		if (replay != null && replay.active != ReplayStage.canEnter()) replay.enable( !replay.active );
	}

	private static WndOptions leaveUnsaved() {
		return new WndOptions( Icons.get( Icons.WARNING ), Messages.get( WndGame.class, "menu" ), Messages.get( WndGame.class, "save_failed" ),
				Messages.get( WndGame.class, "menu" ), Messages.get( WndGame.class, "return" ) ) {
			@Override
			protected void onSelect( int index ) {
				if (index == 0) Game.switchScene( TitleScene.class );
			}
		};
	}

	@Override
	protected int fixedWidth() {
		return WIDTH_MIN;
	}

	@Override
	protected float layoutBody( int width ) {
		float y = 0;
		for (int i = 0; i < buttons.size(); i++) {
			if (i > 0) y += GAP;
			buttons.get( i ).setRect( 0, y, width, BTN_HEIGHT );
			y += BTN_HEIGHT;
		}
		return y;
	}
}
