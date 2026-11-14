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
import dev.catailog.vanisheddungeon.TestMode;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.InterlevelScene;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.utils.GLog;

import java.util.ArrayList;

public class WndDebugFeeling extends WndScaffold {

	private static final int BTN_HEIGHT = 20;
	private static final int GAP        = 2;

	private final ArrayList<RedButton> buttons = new ArrayList<>();

	public WndDebugFeeling() {
		super();

		header( new TextTitle( Messages.get( WndDebug.class, "feeling" ) ) );

		for (Level.Feeling feeling : Level.Feeling.values()) {
			RedButton button = new RedButton( title( feeling ) ) {
				@Override
				protected void onClick() {
					hide();
					enter( feeling );
				}
			};
			button.icon( Icons.get( feeling ) );
			buttons.add( button );
		}

		for (RedButton b : buttons) addToBody( b );
		layoutWindow();
	}

	static void open() {
		if (!Level.rollsFeeling( Dungeon.depth, Dungeon.branch )) {
			GLog.w( Messages.get( WndDebugFeeling.class, "no_feeling" ) );
			return;
		}
		GameScene.show( new WndDebugFeeling() );
	}

	private static String title( Level.Feeling feeling ) {
		return feeling == Level.Feeling.NONE
				? Messages.get( WndDebugFeeling.class, "none" )
				: Messages.titleCase( feeling.title() );
	}

	private static void enter( Level.Feeling feeling ) {
		if (Dungeon.level.locked) {
			GLog.w( Messages.get( WndDebug.class, "depth_locked" ) );
			return;
		}

		TestMode.forceLevelFeeling( feeling );
		Dungeon.generatedLevels.remove( (Integer) Dungeon.depth );

		GLog.p( Messages.get( WndDebugFeeling.class, "entered", Dungeon.depth, title( feeling ) ) );
		WndDebugQuest.travel( new LevelTransition( Dungeon.level, Dungeon.hero.pos, LevelTransition.Type.REGULAR_EXIT,
				Dungeon.depth, 0, LevelTransition.Type.REGULAR_ENTRANCE ), InterlevelScene.Mode.DESCEND );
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
