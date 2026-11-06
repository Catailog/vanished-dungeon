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
import dev.catailog.vanisheddungeon.TestItems;
import dev.catailog.vanisheddungeon.TestMode;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.HeroMastery;
import dev.catailog.vanisheddungeon.actors.hero.HeroSubClass;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.debug.InspectParade;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.artifacts.Artifact;
import dev.catailog.vanisheddungeon.items.trinkets.Trinket;
import dev.catailog.vanisheddungeon.journal.Document;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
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

	private enum Group {
		ITEMS, TALENTS, PROGRESS, CHECKS;

		String key() {
			return "group_" + name().toLowerCase();
		}
	}

	public WndDebug() {
		super();

		addButton( "depth", Icons.get( Icons.STAIRS ), WndDebug::askDepth );
		addButton( "turns", Icons.get( Icons.SLEEP ), WndDebug::askTurns );
		addButton( "stats", Icons.get( Icons.STATS ), () -> GameScene.show( new WndDebugStats() ) );
		addToggle( "invincible", new ItemSprite( ItemSpriteSheet.ARMOR_PLATE ), TestMode::invincible, TestMode::invincible );
		addToggle( "see_everything", Icons.get( Icons.MAGNIFY ), TestMode::seeEverything, v -> {
			TestMode.seeEverything( v );
			Dungeon.observe();
		} );

		addGroup( Group.ITEMS, new ItemSprite( ItemSpriteSheet.TRINKET_CATA ) );
		addGroup( Group.TALENTS, Icons.get( Icons.TALENT ) );
		addGroup( Group.PROGRESS, new ItemSprite( ItemSpriteSheet.PICKAXE ) );
		addGroup( Group.CHECKS, Icons.get( Icons.CATALOG ) );

		for (RedButton b : buttons) addToBody( b );
		layoutWindow();
	}

	private WndDebug( Group group ) {
		super();

		header( new TextTitle( Messages.get( WndDebug.class, group.key() ) ) );

		switch (group) {
			case ITEMS:
				addButton( "item_level", Icons.get( Icons.PLUS ), WndDebug::selectItemForLevel );
				addButton( "artifact_charge", new ItemSprite( ItemSpriteSheet.ARTIFACT_HOURGLASS ), WndDebug::chargeArtifacts );
				addToggle( "trinkets_always", new ItemSprite( ItemSpriteSheet.TRINKET_CATA ), TestMode::trinketsAlwaysProc, TestMode::trinketsAlwaysProc );
				addToggle( "artifacts_always", new ItemSprite( ItemSpriteSheet.ARTIFACT_TALISMAN ), TestMode::artifactsAlwaysProc, TestMode::artifactsAlwaysProc );
				break;
			case TALENTS:
				addButton( "reset_talents", Icons.get( Icons.TALENT ), WndDebug::askResetTalents );
				addToggle( "unlock_talents", Icons.get( Icons.TALENT ), TestMode::unlockAllTalents, TestMode::unlockAllTalents );
				addToggle( "every_corpse", new ItemSprite( ItemSpriteSheet.ARTIFACT_GRAVE_BOOK ), TestMode::everyKillLeavesCorpse, TestMode::everyKillLeavesCorpse );
				break;
			case PROGRESS:
				addButton( "dungeon", Icons.get( Icons.STAIRS ), () -> GameScene.show( new WndDebugDungeon() ) );
				addButton( "quest", new ItemSprite( ItemSpriteSheet.PICKAXE ), () -> GameScene.show( new WndDebugQuest() ) );
				addButton( "hidden_boss", Icons.get( Icons.SKULL ), () -> GameScene.show( new WndDebugHiddenBoss() ) );
				addButton( "boss", new ItemSprite( ItemSpriteSheet.CROWN ), () -> GameScene.show( new WndDebugBoss() ) );
				addButton( "boss_slain", Icons.get( Icons.BADGES ), GameScene::bossSlain );
				break;
			case CHECKS:
				addButton( "inspect", Icons.get( Icons.CATALOG ), () -> ShatteredPixelDungeon.scene().add( new InspectParade() ) );
				addButton( "reveal_guides", new ItemSprite( ItemSpriteSheet.ALCH_PAGE ), WndDebug::revealGuides );
				addButton( "die", new ItemSprite( ItemSpriteSheet.TOMB ), WndDebug::dieNow );
				addToggle( "levelgen_fail", Icons.get( Icons.SKULL ), TestMode::forceLevelGenFailure, TestMode::forceLevelGenFailure );
				break;
		}

		for (RedButton b : buttons) addToBody( b );
		layoutWindow();
	}

	private void addButton( String key, Image icon, Runnable action ) {
		RedButton button = new RedButton( Messages.get( WndDebug.class, key ) ) {
			@Override
			protected void onClick() {
				hide();
				action.run();
			}
		};
		button.icon( icon );
		buttons.add( button );
	}

	private void addGroup( Group group, Image icon ) {
		addButton( group.key(), icon, () -> GameScene.show( new WndDebug( group ) ) );
	}

	private static void askDepth() {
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

	private static void askTurns() {
		String[] options = new String[PASS_TURNS.length];
		for (int i = 0; i < options.length; i++) {
			options[i] = Messages.get( WndDebug.class, "turns_n", PASS_TURNS[i] );
		}
		GameScene.show( new WndOptions( Icons.get( Icons.SLEEP ),
				Messages.get( WndDebug.class, "turns" ),
				Messages.get( WndDebug.class, "turns_desc" ), options ) {
			@Override
			protected void onSelect( int index ) {
				if (index >= 0) Dungeon.hero.spendAndNext( PASS_TURNS[index] );
			}
		} );
	}

	private static void askResetTalents() {
		GameScene.show( new WndOptions( Icons.get( Icons.TALENT ),
				Messages.get( WndDebug.class, "reset_title" ),
				Messages.get( WndDebug.class, "reset_desc" ),
				Messages.get( WndDebug.class, "reset_yes" ),
				Messages.get( WndDebug.class, "reset_no" ) ) {
			@Override
			protected void onSelect( int index ) {
				if (index == 0) resetTalents();
			}
		} );
	}

	private static void selectItemForLevel() {
		GameScene.selectItem( new WndBag.ItemSelector() {
			@Override
			public String textPrompt() {
				return Messages.get( WndDebug.class, "item_level_prompt" );
			}

			@Override
			public boolean itemSelectable( Item item ) {
				return item.isUpgradable() || item instanceof Trinket || item instanceof Artifact;
			}

			@Override
			public void onSelect( Item item ) {
				if (item != null) askItemLevel( item );
			}
		} );
	}

	private static void chargeArtifacts() {
		for (Item worn : new Item[]{ Dungeon.hero.belongings.artifact, Dungeon.hero.belongings.misc }) {
			if (worn instanceof Artifact) ((Artifact) worn).fillCharge();
		}
		GLog.p( Messages.get( WndDebug.class, "artifact_charge_done" ) );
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

	private static final int ITEM_LEVEL_MIN = -9;
	private static final int ITEM_LEVEL_MAX = 99;

	private static void askItemLevel( Item item ) {
		boolean trinket = item instanceof Trinket;
		boolean artifact = item instanceof Artifact;
		int min = trinket || artifact ? 0 : ITEM_LEVEL_MIN;
		int max = trinket ? Trinket.MAX_LEVEL : artifact ? Artifact.SHOWN_MAX_LEVEL : ITEM_LEVEL_MAX;
		int now = artifact ? ((Artifact) item).shownLevel( item.level() ) : item.level();
		GameScene.show( new WndTextInput(
				Messages.titleCase( item.name() ),
				Messages.get( WndDebug.class, "item_level_desc", min, max ),
				Integer.toString( now ),
				3,
				false,
				Messages.get( WndDebug.class, "item_level_go" ),
				Messages.get( WndDebug.class, "item_level_cancel" ) ) {
			@Override
			public void onSelect( boolean positive, String text ) {
				if (!positive) return;
				int level;
				try {
					level = Integer.parseInt( text.trim() );
				} catch (NumberFormatException e) {
					return;
				}
				Item changed = item;
				if (artifact) {
					Artifact grown = (Artifact) item;
					changed = grown.growTo( Dungeon.hero, grown.levelFromShown( Math.max( min, Math.min( max, level ) ) ) );
				} else {
					item.level( Math.max( min, Math.min( max, level ) ) );
				}
				Dungeon.observe();
				GLog.p( Messages.get( WndDebug.class, "item_level_done", changed.title() ) );
			}
		} );
	}

	private static final int[] PASS_TURNS = { 10, 50, 100, 300 };

	private static void resetTalents() {
		Hero hero = Dungeon.hero;
		hero.subClass = HeroSubClass.NONE;
		hero.mastery = HeroMastery.NONE;
		hero.armorAbility = null;
		hero.talents.clear();
		Talent.initClassTalents( hero );
		TestItems.grantPromotionItems( hero );
		hero.updateHT( false );
		Item.updateQuickslot();
		BuffIndicator.refreshHero();
		GLog.p( Messages.get( WndDebug.class, "reset_done" ) );
	}

	private static void revealGuides() {
		Document.unlock( Document.ADVENTURERS_GUIDE );
		Document.unlock( Document.ALCHEMY_GUIDE );
		GLog.p( Messages.get( WndDebug.class, "reveal_guides_done",
				Document.ADVENTURERS_GUIDE.title(), Document.ALCHEMY_GUIDE.title() ) );
	}

	private static void dieNow() {
		Hero hero = Dungeon.hero;
		hero.curAction = null;
		hero.HP = 0;
		Actor.fixTime();
		hero.destroy();
		hero.sprite.die();
		Hero.reallyDie( WndDebug.class );
	}

	private static void warpToDepth( String text ) {
		int target;
		try {
			target = Math.max( -7, Integer.parseInt( text.trim() ) );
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
