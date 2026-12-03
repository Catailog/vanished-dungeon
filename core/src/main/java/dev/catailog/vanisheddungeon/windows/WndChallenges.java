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

import dev.catailog.vanisheddungeon.Challenges;
import dev.catailog.vanisheddungeon.VDSettings;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.CheckBox;
import dev.catailog.vanisheddungeon.ui.IconButton;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.Window;

import java.util.ArrayList;

public class WndChallenges extends WndScaffold {

	private static final int BTN_HEIGHT = 16;
	private static final int GAP        = 1;

	private final boolean editable;
	private final ArrayList<CheckBox> boxes = new ArrayList<>();

	private IconButton[] infoButtons;

	public WndChallenges( int checked, boolean editable ) {
		super();
		this.editable = editable;

		header( new IconTitle( Icons.get( Icons.CHALLENGE_COLOR ), Messages.get( WndChallenges.class, "title" ) ) );

		infoButtons = new IconButton[Challenges.NAME_IDS.length];
		for (int i = 0; i < Challenges.NAME_IDS.length; i++) {

			final int index = i;

			CheckBox cb = new CheckBox( Messages.titleCase( Messages.get( Challenges.class, Challenges.NAME_IDS[i] ) ) );
			cb.checked( (checked & Challenges.MASKS[i]) != 0 );
			cb.active = editable;
			addToBody( cb );
			boxes.add( cb );

			IconButton info = new IconButton( Icons.get( Icons.INFO ) ) {
				@Override
				protected void onClick() {
					super.onClick();
					VanishedDungeon.scene().add( infoWindow( index ) );
				}
			};
			addToBody( info );
			infoButtons[i] = info;
		}

		layoutWindow();
	}

	public static Window infoWindow( int index ) {
		if (Challenges.MASKS[index] == Challenges.STRONGER_BOSSES) {
			return new WndStrongerBosses();
		}
		return new WndTitledMessage( Icons.get( Icons.CHALLENGE_COLOR ),
				Messages.titleCase( Messages.get( Challenges.class, Challenges.NAME_IDS[index] ) ),
				Messages.get( Challenges.class, Challenges.NAME_IDS[index] + "_desc" ) );
	}

	@Override
	protected int fixedWidth() {
		return WIDTH_MIN;
	}

	@Override
	protected float layoutBody( int width ) {
		float pos = 0;
		for (int i = 0; i < boxes.size(); i++) {
			if (i > 0) pos += GAP;
			CheckBox cb = boxes.get( i );
			cb.setRect( 0, pos, width - 16, BTN_HEIGHT );
			infoButtons[i].setRect( cb.right(), pos, 16, BTN_HEIGHT );
			pos = cb.bottom();
		}
		return pos;
	}

	@Override
	public void onBackPressed() {

		if (editable) {
			int value = 0;
			for (int i = 0; i < boxes.size(); i++) {
				if (boxes.get( i ).checked()) {
					value |= Challenges.MASKS[i];
				}
			}
			VDSettings.challenges( value );
		}

		super.onBackPressed();
	}
}
