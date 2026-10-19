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

import dev.catailog.vanisheddungeon.actors.mobs.Iason;
import dev.catailog.vanisheddungeon.actors.mobs.Pangaion;
import dev.catailog.vanisheddungeon.actors.mobs.Smintheus;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.utils.GLog;

import java.util.ArrayList;

public class WndDebugHiddenBoss extends WndScaffold {

	private static final int BTN_HEIGHT = 20;
	private static final int GAP        = 2;

	private final ArrayList<RedButton> buttons = new ArrayList<>();

	public WndDebugHiddenBoss() {
		super();

		RedButton iason = new RedButton( Messages.get( WndDebugHiddenBoss.class, "iason" ) ) {
			@Override
			protected void onClick() {
				Iason.satisfyCondition();
				GLog.p( Messages.get( WndDebugHiddenBoss.class, "iason_done" ) );
				hide();
			}
		};
		iason.icon( new ItemSprite( ItemSpriteSheet.IASON_SEAL ) );
		buttons.add( iason );

		RedButton smintheus = new RedButton( Messages.get( WndDebugHiddenBoss.class, "smintheus" ) ) {
			@Override
			protected void onClick() {
				if (Smintheus.satisfyCondition()) {
					GLog.p( Messages.get( WndDebugHiddenBoss.class, "smintheus_done" ) );
				} else {
					GLog.w( Messages.get( WndDebugHiddenBoss.class, "smintheus_not_now" ) );
				}
				hide();
			}
		};
		smintheus.icon( new ItemSprite( ItemSpriteSheet.SMINTHEUS_CROWN ) );
		buttons.add( smintheus );

		for (boolean quartz : new boolean[]{ false, true }) {
			String version = quartz ? "pangaion_quartz" : "pangaion_caves";
			RedButton pangaion = new RedButton( Messages.get( WndDebugHiddenBoss.class, version ) ) {
				@Override
				protected void onClick() {
					Pangaion.satisfyCondition( quartz );
					GLog.p( Messages.get( WndDebugHiddenBoss.class, "pangaion_done" ) );
					hide();
				}
			};
			pangaion.icon( new ItemSprite( ItemSpriteSheet.THRACIAN_PICKAXE ) );
			buttons.add( pangaion );
		}

		for (RedButton b : buttons) addToBody( b );

		layoutWindow();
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
