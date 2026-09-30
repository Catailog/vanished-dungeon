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

import com.watabou.noosa.Image;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.ShatteredPixelDungeon;
import dev.catailog.vanisheddungeon.TestMode;
import dev.catailog.vanisheddungeon.debug.InspectParade;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.utils.GLog;

import java.util.ArrayList;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class WndDebug extends WndScaffold {

	private static final int BTN_HEIGHT = 20;
	private static final int GAP        = 2;

	private final ArrayList<RedButton> buttons = new ArrayList<>();

	public WndDebug() {
		super();

		RedButton depth = new RedButton( Messages.get( WndDebug.class, "depth" ) ) {
			@Override
			protected void onClick() {
				hide();
				GameScene.show( new WndTextInput(
						Messages.get( WndDebug.class, "depth_title" ),
						Messages.get( WndDebug.class, "depth_desc" ),
						Integer.toString( Dungeon.depth ),
						2,
						false,
						Messages.get( WndDebug.class, "depth_go" ),
						Messages.get( WndDebug.class, "depth_cancel" ) ) {
					@Override
					public void onSelect( boolean positive, String text ) {
						if (positive) warpToDepth( text );
					}
				} );
			}
		};
		depth.icon( Icons.get( Icons.STAIRS ) );
		buttons.add( depth );

		RedButton stats = new RedButton( Messages.get( WndDebug.class, "stats" ) ) {
			@Override
			protected void onClick() {
				hide();
				GameScene.show( new WndDebugStats() );
			}
		};
		stats.icon( Icons.get( Icons.STATS ) );
		buttons.add( stats );

		RedButton inspect = new RedButton( Messages.get( WndDebug.class, "inspect" ) ) {
			@Override
			protected void onClick() {
				hide();
				ShatteredPixelDungeon.scene().add( new InspectParade() );
			}
		};
		inspect.icon( Icons.get( Icons.CATALOG ) );
		buttons.add( inspect );


		addToggle( "invincible", new ItemSprite( ItemSpriteSheet.ARMOR_PLATE ), TestMode::invincible, TestMode::invincible );
		addToggle( "unlock_talents", Icons.get( Icons.TALENT ), TestMode::unlockAllTalents, TestMode::unlockAllTalents );
		addToggle( "levelgen_fail", Icons.get( Icons.SKULL ), TestMode::forceLevelGenFailure, TestMode::forceLevelGenFailure );

		for (RedButton b : buttons) addToBody( b );

		layoutWindow();
	}

	private void addToggle( String key, Image icon, BooleanSupplier get, Consumer<Boolean> set ) {
		RedButton toggle = new RedButton( Messages.get( WndDebug.class, key ) ) {
			@Override
			protected void onClick() {
				set.accept( !get.getAsBoolean() );
				icon().alpha( toggleAlpha( get.getAsBoolean() ) );
			}
		};
		icon.alpha( toggleAlpha( get.getAsBoolean() ) );
		toggle.icon( icon );
		buttons.add( toggle );
	}

	private static float toggleAlpha( boolean on ) {
		return on ? 1f : 0.3f;
	}

	private static void warpToDepth( String text ) {
		int target;
		try {
			target = Math.max( -10, Integer.parseInt( text.trim() ) );
		} catch (NumberFormatException e) {
			return;
		}

		if (target == Dungeon.depth) return;

		LevelTransition transition = new LevelTransition(
				Dungeon.level,
				Dungeon.hero.pos,
				target > Dungeon.depth ? LevelTransition.Type.REGULAR_EXIT : LevelTransition.Type.REGULAR_ENTRANCE,
				target,
				0,
				null );

		if (!Dungeon.level.activateTransition( Dungeon.hero, transition )) {
			GLog.w( Messages.get( WndDebug.class, "depth_locked" ) );
		}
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
