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
import dev.catailog.vanisheddungeon.actors.buffs.AionVigil;
import dev.catailog.vanisheddungeon.actors.buffs.AscensionChallenge;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.mobs.Antlion;
import dev.catailog.vanisheddungeon.actors.mobs.DM300;
import dev.catailog.vanisheddungeon.actors.mobs.DwarfKing;
import dev.catailog.vanisheddungeon.actors.mobs.Goo;
import dev.catailog.vanisheddungeon.actors.mobs.CoreFlame;
import dev.catailog.vanisheddungeon.actors.mobs.Shinobi;
import dev.catailog.vanisheddungeon.actors.mobs.Tengu;
import dev.catailog.vanisheddungeon.actors.mobs.YogDzewa;
import dev.catailog.vanisheddungeon.actors.mobs.DevouredKing;
import dev.catailog.vanisheddungeon.actors.mobs.DevouredKingRules;
import dev.catailog.vanisheddungeon.debug.HiddenBossMeeting;
import dev.catailog.vanisheddungeon.items.Amulet;
import dev.catailog.vanisheddungeon.items.ElementalOrb;
import dev.catailog.vanisheddungeon.items.ForgeOrb;
import dev.catailog.vanisheddungeon.levels.DevouredKingLevel;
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

public class WndDebugBoss extends WndScaffold {

	private static final int BTN_HEIGHT = 20;
	private static final int GAP        = 2;

	//route: 10층 분기(시노비 여부), 11-15층 분기(석영 동굴 여부), 20층 분기(노심 화염 여부). null이면 그 분기는 건드리지 않음
	private enum Boss {
		GOO( Goo.class, 5, ItemSpriteSheet.BLOB, null, null, null ),
		TENGU( Tengu.class, 10, ItemSpriteSheet.MASK, false, null, null ),
		SHINOBI( Shinobi.class, 10, ItemSpriteSheet.KUNAI, true, null, null ),
		DM300( DM300.class, 15, ItemSpriteSheet.SHARD, null, false, null ),
		ANTLION( Antlion.class, 15, ItemSpriteSheet.GEO_BOULDER, null, true, null ),
		DWARF_KING( DwarfKing.class, 20, ItemSpriteSheet.CROWN, null, null, false ),
		CORE_FLAME( CoreFlame.class, 20, ItemSpriteSheet.CORE_FLAME_SUPPRESSOR, null, null, true ),
		YOG( YogDzewa.class, 25, ItemSpriteSheet.AMULET, null, null, false ),
		DEVOURED_KING( DevouredKing.class, 25, ItemSpriteSheet.CROWN, null, null, true );

		final Class<?> mob;
		final int depth;
		final int icon;
		final Boolean shinobiRoute;
		final Boolean quartzRoute;
		final Boolean alternateRoute;

		Boss( Class<?> mob, int depth, int icon, Boolean shinobiRoute, Boolean quartzRoute, Boolean alternateRoute ) {
			this.mob = mob;
			this.depth = depth;
			this.icon = icon;
			this.shinobiRoute = shinobiRoute;
			this.quartzRoute = quartzRoute;
			this.alternateRoute = alternateRoute;
		}

		String label() {
			return Messages.get( WndDebugBoss.class, "label", depth, Messages.titleCase( Messages.get( mob, "name" ) ) );
		}
	}

	private final ArrayList<RedButton> buttons = new ArrayList<>();

	public WndDebugBoss() {
		super();

		header( new TextTitle( Messages.get( WndDebug.class, "boss" ) ) );

		for (Boss boss : Boss.values()) {
			RedButton button = new RedButton( boss.label() ) {
				@Override
				protected void onClick() {
					hide();
					if (boss == Boss.DEVOURED_KING) pickStage();
					else                            enter( boss );
				}
			};
			button.icon( new ItemSprite( boss.icon ) );
			buttons.add( button );
		}

		for (boolean king : new boolean[]{ false, true }) {
			RedButton last = new RedButton( lastFloorLabel( king ) ) {
				@Override
				protected void onClick() {
					hide();
					pickAmulet( king );
				}
			};
			last.icon( new ItemSprite( ItemSpriteSheet.AMULET ) );
			buttons.add( last );
		}

		for (RedButton b : buttons) addToBody( b );
		layoutWindow();
	}

	static void setTenthBossRoute( boolean shinobi ) {
		Hero hero = Dungeon.hero;
		ElementalOrb orb = hero.belongings.getItem( ElementalOrb.class );
		if (orb != null) orb.detachAll( hero.belongings.backpack );
		for (ElementalOrb.Element e : ElementalOrb.Element.values()) {
			if (e.isShinobi() == shinobi) Dungeon.tenthBoss = e;
		}
	}

	public static void setTwentiethBossRoute( boolean alternate ) {
		Hero hero = Dungeon.hero;
		ForgeOrb orb = hero.belongings.getItem( ForgeOrb.class );
		if (orb != null) orb.detachAll( hero.belongings.backpack );
		for (ForgeOrb.Element e : ForgeOrb.Element.values()) {
			if (e.isAlternateBoss() == alternate) Dungeon.twentiethBoss = e;
		}
	}

	//페이즈와 병사 구간이 번갈아 온다
	private static void pickStage() {
		String[] stages = new String[DevouredKingRules.PHASES * 2 - 1];
		for (int i = 0; i < stages.length; i++) {
			stages[i] = Messages.get( WndDebugBoss.class, i % 2 == 0 ? "trial_phase" : "trial_soldiers", i / 2 + 1 );
		}
		GameScene.show( new WndOptions(
				Boss.DEVOURED_KING.label(),
				Messages.get( WndDebugBoss.class, "trial_stage" ),
				stages ) {
			@Override
			protected void onSelect( int index ) {
				plannedPhase = index / 2 + 1;
				plannedSoldiers = index % 2 == 1;
				Buff.affect( Dungeon.hero, StagePlan.class );
				enter( Boss.DEVOURED_KING );
			}
		} );
	}

	private static int plannedPhase;
	private static boolean plannedSoldiers;

	//층은 도착해야 생기므로, 싸움을 시작할 구간은 도착해서 건다
	public static class StagePlan extends Buff {

		@Override
		public boolean act() {
			if (!(Dungeon.level instanceof DevouredKingLevel)) {
				spend( TICK );
				return true;
			}
			((DevouredKingLevel) Dungeon.level).startAt( plannedPhase, plannedSoldiers );
			detach();
			return true;
		}
	}

	private static final int LAST_DEPTH = 26;

	private static String lastFloorLabel( boolean king ) {
		return Messages.get( WndDebugBoss.class, king ? "last_king" : "last_yog" );
	}

	private static void pickAmulet( boolean king ) {
		GameScene.show( new WndOptions(
				lastFloorLabel( king ),
				Messages.get( WndDebugBoss.class, "last_amulet" ),
				Messages.get( WndDebugBoss.class, "last_before" ),
				Messages.get( WndDebugBoss.class, "last_after" ) ) {
			@Override
			protected void onSelect( int index ) {
				enterLastFloor( king, index == 1 );
			}
		} );
	}

	private static void enterLastFloor( boolean king, boolean amulet ) {
		Hero hero = Dungeon.hero;
		Amulet held = hero.belongings.getItem( Amulet.class );
		if (held != null) held.detachAll( hero.belongings.backpack );
		if (amulet) {
			Amulet.beginAscension( hero );
			Buff.affect( hero, AmuletDelivery.class );
		} else {
			Statistics.amuletObtained = false;
			Buff.detach( hero, AscensionChallenge.class );
			Buff.detach( hero, AionVigil.class );
		}
		setTwentiethBossRoute( king );
		Dungeon.generatedLevels.remove( (Integer) LAST_DEPTH );

		WndDebugQuest.travel( new LevelTransition( Dungeon.level, hero.pos, LevelTransition.Type.REGULAR_EXIT,
				LAST_DEPTH, 0, LevelTransition.Type.REGULAR_ENTRANCE ), InterlevelScene.Mode.DESCEND );
	}

	//층은 도착해야 생기므로, 그 층에 놓인 부적은 도착해서 집는다
	public static class AmuletDelivery extends Buff {

		@Override
		public boolean act() {
			if (!(Dungeon.level instanceof LastLevel)) {
				spend( TICK );
				return true;
			}
			HiddenBossMeeting.giveAmulet();
			detach();
			return true;
		}
	}

	private static void enter( Boss boss ) {
		Hero hero = Dungeon.hero;
		if (boss.shinobiRoute != null) setTenthBossRoute( boss.shinobiRoute );
		if (boss.quartzRoute != null) Dungeon.forcedQuartzCaves = boss.quartzRoute;
		if (boss.alternateRoute != null) setTwentiethBossRoute( boss.alternateRoute );
		//전에 만든 보스층은 그때 정한 분기와 보스 상태를 따르므로 새로 만듦
		Dungeon.generatedLevels.remove( (Integer) boss.depth );

		GLog.p( Messages.get( WndDebugBoss.class, "entered", boss.label() ) );
		WndDebugQuest.travel( new LevelTransition( Dungeon.level, hero.pos, LevelTransition.Type.REGULAR_EXIT,
				boss.depth, 0, LevelTransition.Type.REGULAR_ENTRANCE ), InterlevelScene.Mode.DESCEND );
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
