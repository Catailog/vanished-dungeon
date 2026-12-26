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
import dev.catailog.vanisheddungeon.GhostMode;
import dev.catailog.vanisheddungeon.VDAction;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.CellSelector;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import com.watabou.input.GameAction;
import com.watabou.noosa.ui.Component;

//유령 모드에서 도구 막대 대신 놓인다. 유령이 할 수 있는 것만 단추로 둔다
public class GhostBar extends Component {

	private static final int BUTTON_HEIGHT = 20;
	private static final int MAX_WIDTH = 210;
	private static final int GAP = 2;

	private StyledButton up;
	private StyledButton examine;
	private StyledButton down;
	private StyledButton menu;

	private boolean examining = false;

	public GhostBar() {
		super();
		height = 2 * BUTTON_HEIGHT + GAP;
	}

	@Override
	protected void createChildren() {
		up = new StyledButton( Chrome.Type.GREY_BUTTON_TR, Messages.get( this, "up" ), 9 ) {
			@Override
			protected void onClick() {
				GhostMode.goUp();
			}
		};
		up.icon( Icons.get( Icons.STAIRS ) );
		up.enable( GhostMode.canGoUp() );
		add( up );

		examine = new StyledButton( Chrome.Type.GREY_BUTTON_TR, Messages.get( this, "examine" ), 9 ) {
			@Override
			protected void onClick() {
				boolean wasExamining = examining;
				GameScene.cancel();
				if (!wasExamining) {
					examining = true;
					GameScene.selectCell( examiner );
				}
			}

			@Override
			public GameAction keyAction() {
				return VDAction.EXAMINE;
			}
		};
		examine.icon( Icons.get( Icons.MAGNIFY ) );
		add( examine );

		down = new StyledButton( Chrome.Type.GREY_BUTTON_TR, Messages.get( this, "down" ), 9 ) {
			@Override
			protected void onClick() {
				GhostMode.goDown();
			}
		};
		down.icon( Icons.get( Icons.STAIRS ) );
		down.enable( GhostMode.canGoDown() );
		add( down );

		menu = new StyledButton( Chrome.Type.GREY_BUTTON_TR, Messages.get( this, "menu" ), 9 ) {
			@Override
			protected void onClick() {
				GameScene.toggleGameOverMenu();
			}
		};
		menu.icon( Icons.get( Icons.SKULL ) );
		add( menu );
	}

	@Override
	protected void layout() {
		float all = Math.min( width, MAX_WIDTH );
		float each = (float) Math.floor( (all - GAP) / 2 );
		float left = x + (float) Math.floor( (width - all) / 2 );
		StyledButton[] buttons = { up, down, examine, menu };
		for (int i = 0; i < buttons.length; i++) {
			buttons[i].setRect( left + (i % 2) * (each + GAP), y + (i / 2) * (BUTTON_HEIGHT + GAP), each, BUTTON_HEIGHT );
		}
		StyledButton.fitText( buttons );
		height = 2 * BUTTON_HEIGHT + GAP;
	}

	private final CellSelector.Listener examiner = new CellSelector.Listener() {
		@Override
		public void onSelect( Integer cell ) {
			examining = false;
			GameScene.examineCell( cell );
		}

		@Override
		public String prompt() {
			return Messages.get( GhostBar.class, "examine_prompt" );
		}
	};
}
