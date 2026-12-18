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
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.actors.mobs.Aion;
import dev.catailog.vanisheddungeon.actors.mobs.Iason;
import dev.catailog.vanisheddungeon.actors.mobs.Pangaion;
import dev.catailog.vanisheddungeon.actors.mobs.Sisyphus;
import dev.catailog.vanisheddungeon.actors.mobs.Smintheus;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.GorgonMerchant;
import dev.catailog.vanisheddungeon.debug.HiddenBossMeeting;
import dev.catailog.vanisheddungeon.items.Amulet;
import dev.catailog.vanisheddungeon.levels.CityLevel;
import dev.catailog.vanisheddungeon.levels.FateSteles;
import dev.catailog.vanisheddungeon.levels.LastLevel;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.InterlevelScene;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.utils.GLog;

import java.util.ArrayList;

public class WndDebugHiddenBoss extends WndScaffold {

	private static final int BTN_HEIGHT = 20;
	private static final int GAP        = 2;

	private static final int AION_DEPTH = 26;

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

		addMeeting( "iason", HiddenBossMeeting.Boss.IASON, ItemSpriteSheet.IASON_SEAL );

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

		addMeeting( "smintheus", HiddenBossMeeting.Boss.SMINTHEUS, ItemSpriteSheet.SMINTHEUS_CROWN );

		RedButton gorgon = new RedButton( Messages.get( WndDebugHiddenBoss.class, "gorgon" ) ) {
			@Override
			protected void onClick() {
				hide();
				meetGorgon();
			}
		};
		gorgon.icon( new ItemSprite( ItemSpriteSheet.GORGON_MONOCLE ) );
		buttons.add( gorgon );

		addMeeting( "gorgon", HiddenBossMeeting.Boss.GORGON, ItemSpriteSheet.GORGON_MONOCLE );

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
			pangaion.icon( new ItemSprite( ItemSpriteSheet.PANGAION_HEARTSTONE ) );
			buttons.add( pangaion );
		}
		addMeeting( "pangaion_caves", HiddenBossMeeting.Boss.PANGAION_CAVES, ItemSpriteSheet.PANGAION_HEARTSTONE );
		addMeeting( "pangaion_quartz", HiddenBossMeeting.Boss.PANGAION_QUARTZ, ItemSpriteSheet.PANGAION_HEARTSTONE );

		RedButton moirai = new RedButton( Messages.get( WndDebugHiddenBoss.class, "moirai" ) ) {
			@Override
			protected void onClick() {
				hide();
				fulfilFate();
			}
		};
		moirai.icon( new ItemSprite( ItemSpriteSheet.MOIRAI_SPINDLE ) );
		buttons.add( moirai );

		RedButton moiraiFloor = new RedButton( Messages.get( WndDebugHiddenBoss.class, "moirai_floor" ) ) {
			@Override
			protected void onClick() {
				hide();
				goFateFloor();
			}
		};
		moiraiFloor.icon( new ItemSprite( ItemSpriteSheet.MOIRAI_SPINDLE ) );
		buttons.add( moiraiFloor );

		addMeeting( "moirai", HiddenBossMeeting.Boss.MOIRAI, ItemSpriteSheet.MOIRAI_SPINDLE );

		RedButton sisyphus = new RedButton( Messages.get( WndDebugHiddenBoss.class, "sisyphus" ) ) {
			@Override
			protected void onClick() {
				Sisyphus.satisfyCondition();
				GLog.p( Messages.get( WndDebugHiddenBoss.class, "sisyphus_done" ) );
				hide();
			}
		};
		sisyphus.icon( new ItemSprite( ItemSpriteSheet.SISYPHUS_SHARD ) );
		buttons.add( sisyphus );

		addMeeting( "sisyphus", HiddenBossMeeting.Boss.SISYPHUS, ItemSpriteSheet.SISYPHUS_SHARD );

		RedButton aion = new RedButton( Messages.get( WndDebugHiddenBoss.class, "aion" ) ) {
			@Override
			protected void onClick() {
				hide();
				meetAion();
			}
		};
		aion.icon( new ItemSprite( ItemSpriteSheet.POCKET_WATCH ) );
		buttons.add( aion );

		addMeeting( "aion", HiddenBossMeeting.Boss.AION, ItemSpriteSheet.POCKET_WATCH );

		for (RedButton b : buttons) addToBody( b );

		layoutWindow();
	}

	private void addMeeting( String key, HiddenBossMeeting.Boss boss, int icon ) {
		RedButton button = new RedButton( Messages.get( WndDebugHiddenBoss.class, key + "_meet" ) ) {
			@Override
			protected void onClick() {
				hide();
				if (boss == HiddenBossMeeting.Boss.AION) {
					pickLastFloor();
				} else {
					HiddenBossMeeting.go( boss );
				}
			}
		};
		button.icon( new ItemSprite( icon ) );
		buttons.add( button );
	}

	private static void pickLastFloor() {
		GameScene.show( new WndOptions(
				Messages.get( WndDebugHiddenBoss.class, "aion_meet" ),
				Messages.get( WndDebugHiddenBoss.class, "aion_floor" ),
				Messages.get( WndDebugHiddenBoss.class, "aion_after_yog" ),
				Messages.get( WndDebugHiddenBoss.class, "aion_after_king" ) ) {
			@Override
			protected void onSelect( int index ) {
				if (index == 1) HiddenBossMeeting.goAionBelowKing();
				else            HiddenBossMeeting.go( HiddenBossMeeting.Boss.AION );
			}
		} );
	}

	private static void meetGorgon() {
		if (!GorgonMerchant.satisfyCondition()) {
			GLog.w( Messages.get( WndDebugHiddenBoss.class, "gorgon_not_now" ) );
			return;
		}

		int floor = GorgonMerchant.gorgonFloor();
		//전에 만든 층은 상인이 이미 도망갔거나 쓰러졌을 수 있으므로 새로 만듦
		Dungeon.generatedLevels.remove( (Integer) floor );

		GLog.p( Messages.get( WndDebugHiddenBoss.class, "gorgon_done", floor ) );
		WndDebugQuest.travel( new LevelTransition( Dungeon.level, Dungeon.hero.pos, LevelTransition.Type.REGULAR_EXIT,
				floor, 0, LevelTransition.Type.REGULAR_ENTRANCE ), InterlevelScene.Mode.DESCEND );
	}

	private static void fulfilFate() {
		Statistics.moiraiDone = false;
		if (!(Dungeon.level instanceof CityLevel) || ((CityLevel) Dungeon.level).fateKept().length == 0) {
			GLog.w( Messages.get( WndDebugHiddenBoss.class, "moirai_not_here", FateSteles.floor() ) );
			return;
		}
		Amulet.beginAscension( Dungeon.hero );
		if (!((CityLevel) Dungeon.level).fulfilFate()) {
			GLog.w( Messages.get( WndDebugHiddenBoss.class, "moirai_broken" ) );
		} else {
			GLog.p( Messages.get( WndDebugHiddenBoss.class, "moirai_done" ) );
		}
	}

	private static void goFateFloor() {
		int floor = FateSteles.floor();
		if (floor < 0) {
			GLog.w( Messages.get( WndDebugHiddenBoss.class, "moirai_brewery" ) );
			return;
		}
		Statistics.moiraiDone = false;
		Amulet.beginAscension( Dungeon.hero );
		GLog.p( Messages.get( WndDebugHiddenBoss.class, "moirai_floor_done", floor ) );
		if (Dungeon.depth == floor && Dungeon.branch == 0) return;
		WndDebugQuest.travel( new LevelTransition( Dungeon.level, Dungeon.hero.pos, LevelTransition.Type.REGULAR_EXIT,
				floor, 0, LevelTransition.Type.REGULAR_ENTRANCE ), InterlevelScene.Mode.DESCEND );
	}

	private static void meetAion() {
		Aion.satisfyCondition();
		GLog.p( Messages.get( WndDebugHiddenBoss.class, "aion_done" ) );

		if (Dungeon.level instanceof LastLevel) return;
		WndDebugQuest.travel( new LevelTransition( Dungeon.level, Dungeon.hero.pos, LevelTransition.Type.REGULAR_EXIT,
				AION_DEPTH, 0, LevelTransition.Type.REGULAR_ENTRANCE ), InterlevelScene.Mode.DESCEND );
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
