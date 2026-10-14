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

import dev.catailog.vanisheddungeon.TestMode;
import dev.catailog.vanisheddungeon.actors.hero.HeroClass;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.utils.GLog;

import java.util.ArrayList;

public class WndTitleDebugHeroes extends WndScaffold {

	private static final int BTN_HEIGHT = 20;
	private static final int GAP        = 2;

	private final ArrayList<RedButton> buttons = new ArrayList<>();

	public WndTitleDebugHeroes() {
		super();

		for (HeroClass cls : HeroClass.values()) {
			if (!cls.isRetired()) addHeroToggle( cls );
		}
		addHeroReset();

		for (RedButton b : buttons) addToBody( b );

		layoutWindow();
	}

	private String heroLabel( HeroClass cls ) {
		return Messages.get( WndTitleDebugHeroes.class, "hero",
				Messages.titleCase( cls.title() ),
				Messages.get( WndTitleDebugHeroes.class, cls.isUnlocked() ? "hero_unlocked" : "hero_locked" ) );
	}

	private void addHeroToggle( HeroClass cls ) {
		RedButton btn = new RedButton( heroLabel( cls ) ) {
			@Override
			protected void onClick() {
				TestMode.heroUnlocked( cls, !cls.isUnlocked() );
				text( heroLabel( cls ) );
			}
		};
		btn.icon( Icons.get( cls ) );
		buttons.add( btn );
	}

	private void addHeroReset() {
		RedButton btn = new RedButton( Messages.get( WndTitleDebugHeroes.class, "hero_reset" ) ) {
			@Override
			protected void onClick() {
				for (HeroClass cls : HeroClass.values()) TestMode.heroUnlocked( cls, null );
				GLog.i( Messages.get( WndTitleDebug.class, "done" ) );
				hide();
			}
		};
		btn.icon( Icons.get( Icons.REPEAT ) );
		buttons.add( btn );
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
