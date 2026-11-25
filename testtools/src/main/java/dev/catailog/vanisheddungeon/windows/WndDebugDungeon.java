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
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Blacksmith;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Ghost;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Imp;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Wandmaker;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.InterlevelScene;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.utils.GLog;

import java.util.ArrayList;

public class WndDebugDungeon extends WndScaffold {

	private static final int BTN_HEIGHT = 20;
	private static final int GAP        = 2;
	private static final int REGION_FLOORS = 5;

	//갈리는 구간에서 고를 쪽. null이면 그 분기는 건드리지 않음
	enum Region {
		SEWERS( 1, null, null, null, null ),
		PRISON( 6, false, null, null, null ),
		RESIDENCE( 6, true, null, null, null ),
		CAVES( 11, null, false, null, null ),
		QUARTZ_CAVES( 11, null, true, null, null ),
		CITY( 16, null, null, false, null ),
		BREWERY( 16, null, null, true, null ),
		HALLS( 21, null, null, null, false ),
		FURNACE( 21, null, null, null, true );

		final int depth;
		final Boolean residence;
		final Boolean quartz;
		final Boolean brewery;
		final Boolean blacksmith;

		Region( int depth, Boolean residence, Boolean quartz, Boolean brewery, Boolean blacksmith ) {
			this.depth = depth;
			this.residence = residence;
			this.quartz = quartz;
			this.brewery = brewery;
			this.blacksmith = blacksmith;
		}

		String title() {
			return Messages.get( WndDebugDungeon.class, name().toLowerCase() );
		}
	}

	private final ArrayList<RedButton> buttons = new ArrayList<>();

	public WndDebugDungeon() {
		super();

		header( new TextTitle( Messages.get( WndDebug.class, "dungeon" ) ) );

		for (Region region : Region.values()) {
			RedButton button = new RedButton( Messages.get( WndDebugBoss.class, "label", region.depth, region.title() ) ) {
				@Override
				protected void onClick() {
					hide();
					enter( region );
				}
			};
			button.icon( Icons.get( Icons.STAIRS ) );
			buttons.add( button );
		}

		for (RedButton b : buttons) addToBody( b );
		layoutWindow();
	}

	private static void enter( Region region ) {
		if (Dungeon.level.locked) {
			GLog.w( Messages.get( WndDebug.class, "depth_locked" ) );
			return;
		}

		prepare( region );

		GLog.p( Messages.get( WndDebugDungeon.class, "entered", region.title() ) );
		WndDebugQuest.travel( new LevelTransition( Dungeon.level, Dungeon.hero.pos, LevelTransition.Type.REGULAR_EXIT,
				region.depth, 0, LevelTransition.Type.REGULAR_ENTRANCE ), InterlevelScene.Mode.DESCEND );
	}

	//구간의 층을 처음 내려가는 것처럼 만든다. 퀘스트를 그대로 두면 다른 쪽 던전에서 정해진 퀘스트가 새 층에 섞인다
	static void prepare( Region region ) {
		if (region.residence != null) Dungeon.forcedWardenResidence = region.residence;
		if (region.brewery != null) Dungeon.forcedBrewery = region.brewery;
		if (region.quartz != null) Dungeon.forcedQuartzCaves = region.quartz;
		if (region.blacksmith != null) WndDebugBoss.setTwentiethBossRoute( region.blacksmith );

		for (int depth = region.depth; depth < region.depth + REGION_FLOORS; depth++) {
			Dungeon.generatedLevels.remove( (Integer) depth );
		}

		switch (region) {
			case SEWERS:
				Ghost.Quest.reset();
				break;
			case PRISON: case RESIDENCE:
				Wandmaker.Quest.reset();
				break;
			case CAVES: case QUARTZ_CAVES:
				Blacksmith.Quest.reset();
				break;
			case CITY: case BREWERY:
				Imp.Quest.reset();
				break;
			default:
				break;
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
