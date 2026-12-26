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

import dev.catailog.vanisheddungeon.Chrome;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.replay.ReplayStage;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import com.watabou.noosa.ui.Component;

//다시 보는 동안 도구 막대 대신 놓인다
public class ReplayBar extends Component {

	private static final int BUTTON_HEIGHT = 20;
	private static final int LABEL_HEIGHT = 9;
	private static final int MAX_WIDTH = 210;
	private static final int GAP = 2;

	private StyledButton back;
	private StyledButton next;
	private StyledButton restart;
	private StyledButton play;
	private StyledButton speed;
	private StyledButton exit;
	private RenderedTextBlock turn;

	private boolean playing = true;
	private float shownSpeed = 1;
	private int shownTurn = -1;

	public ReplayBar() {
		super();
		height = LABEL_HEIGHT + 2 * BUTTON_HEIGHT + GAP;
	}

	private static StyledButton button( String label, Runnable action ) {
		return new StyledButton( Chrome.Type.GREY_BUTTON_TR, label, 9 ) {
			@Override
			protected void onClick() {
				action.run();
			}
		};
	}

	@Override
	protected void createChildren() {
		turn = PixelScene.renderTextBlock( 7 );
		add( turn );
		add( back = button( Messages.get( this, "back" ), ReplayStage::previousTurn ) );
		add( next = button( Messages.get( this, "next" ), ReplayStage::nextTurn ) );
		add( restart = button( Messages.get( this, "restart" ), ReplayStage::restart ) );
		add( play = button( Messages.get( this, "play" ), ReplayStage::togglePause ) );
		play.text( Messages.get( this, "pause" ) );
		add( speed = button( "x1", ReplayStage::nextSpeed ) );
		add( exit = button( Messages.get( this, "exit" ), ReplayStage::leave ) );
	}

	@Override
	protected void layout() {
		float all = Math.min( width, MAX_WIDTH );
		placeRow( all, y + LABEL_HEIGHT, back, play, next );
		placeRow( all, y + LABEL_HEIGHT + BUTTON_HEIGHT + GAP, restart, speed, exit );
		placeTurn();
		height = LABEL_HEIGHT + 2 * BUTTON_HEIGHT + GAP;
	}

	private void placeRow( float all, float top, StyledButton... buttons ) {
		float each = (float) Math.floor( (all - GAP * (buttons.length - 1)) / buttons.length );
		float left = x + (float) Math.floor( (width - all) / 2 );
		for (StyledButton b : buttons) {
			b.setRect( left, top, each, BUTTON_HEIGHT );
			left = b.right() + GAP;
		}
		StyledButton.fitText( buttons );
	}

	private void placeTurn() {
		turn.setPos( x + (width - turn.width()) / 2, y );
		PixelScene.align( turn );
	}

	@Override
	public void update() {
		super.update();
		boolean nowPlaying = !ReplayStage.paused() && !ReplayStage.ended();
		if (nowPlaying != playing) {
			playing = nowPlaying;
			play.text( Messages.get( this, playing ? "pause" : "play" ) );
		}
		back.enable( ReplayStage.canGoBack() );
		next.enable( !ReplayStage.ended() );
		if (ReplayStage.speed() != shownSpeed) {
			shownSpeed = ReplayStage.speed();
			speed.text( "x" + (shownSpeed == (int) shownSpeed ? String.valueOf( (int) shownSpeed ) : String.valueOf( shownSpeed )) );
		}
		if (ReplayStage.turn() != shownTurn) {
			shownTurn = ReplayStage.turn();
			turn.text( Messages.get( this, "turn", shownTurn, ReplayStage.turns() ) );
			placeTurn();
		}
	}
}
