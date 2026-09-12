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

import dev.catailog.vanisheddungeon.actors.buffs.Combo;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.ui.RedButton;

public class WndCombo extends WndScaffold {

	private static final int WIDTH_P = 120;
	private static final int WIDTH_L = 180;

	private static final int MARGIN  = 2;

	private final Combo combo;

	private RedButton[] moveButtons;

	public WndCombo( Combo combo ){
		super();

		this.combo = combo;

		header( new TextTitle( Messages.titleCase( Messages.get( this, "title" ) ) ) );

		layoutWindow();
	}

	@Override
	protected int fixedWidth() {
		return PixelScene.landscape() ? WIDTH_L : WIDTH_P;
	}

	@Override
	protected float layoutBody( int width ) {
		if (moveButtons == null) {
			Combo.ComboMove[] moves = Combo.ComboMove.values();
			moveButtons = new RedButton[moves.length];
			for (int i = 0; i < moves.length; i++) {
				final Combo.ComboMove move = moves[i];
				String text = "_" + Messages.titleCase( move.title() ) + " " + Messages.get( this, "combo_req", move.comboReq ) + ":_ " + move.desc( combo.getComboCount() );
				RedButton moveBtn = new RedButton( text, 6 ){
					@Override
					protected void onClick() {
						super.onClick();
						hide();
						combo.useMove( move );
					}
				};
				moveBtn.leftJustify = true;
				moveBtn.multiline = true;
				moveBtn.enable( combo.canUseMove( move ) );
				addToBody( moveBtn );
				moveButtons[i] = moveBtn;
			}
		}

		float pos = 0;
		for (RedButton moveBtn : moveButtons) {
			moveBtn.setSize( width, moveBtn.reqHeight() );
			moveBtn.setRect( 0, pos, width, moveBtn.reqHeight() );
			pos = moveBtn.bottom() + MARGIN;
		}
		return pos - MARGIN;
	}

}
