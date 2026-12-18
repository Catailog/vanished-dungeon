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
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.LockedFloor;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Blacksmith;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Imp;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Wandmaker;
import dev.catailog.vanisheddungeon.debug.ImpFloor;
import dev.catailog.vanisheddungeon.debug.VaultEntry;
import dev.catailog.vanisheddungeon.items.quest.EscapeCrystal;
import dev.catailog.vanisheddungeon.items.quest.Pickaxe;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfTeleportation;
import dev.catailog.vanisheddungeon.levels.ColosseumLevel;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.MiningLevel;
import dev.catailog.vanisheddungeon.levels.VaultLevel;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.InterlevelScene;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.Game;

import java.util.ArrayList;

public class WndDebugQuest extends WndScaffold {

	private static final int BTN_HEIGHT = 20;
	private static final int GAP        = 2;

	private static final int MINE_DEPTH_MIN = 11;
	private static final int MINE_DEPTH_MAX = 14;
	private static final int MINE_BRANCH = 1;
	private static final int RESIDENCE_QUEST_DEPTH = 8;

	private final ArrayList<RedButton> buttons = new ArrayList<>();

	public WndDebugQuest() {
		super();

		addMine( "crystal", Blacksmith.Quest.CRYSTAL, ItemSpriteSheet.ORE );
		addMine( "gnoll", Blacksmith.Quest.GNOLL, ItemSpriteSheet.ORE );
		addMine( "lantern", Blacksmith.Quest.LANTERN, ItemSpriteSheet.QUARTZ_ORE );
		addMine( "rail", Blacksmith.Quest.RAIL, ItemSpriteSheet.QUARTZ_ORE );

		RedButton leave = new RedButton( Messages.get( WndDebugQuest.class, "leave" ) ) {
			@Override
			protected void onClick() {
				hide();
				leaveMine();
			}
		};
		leave.icon( new ItemSprite( ItemSpriteSheet.PICKAXE ) );
		leave.enable( Dungeon.level instanceof MiningLevel );
		buttons.add( leave );

		addResidenceQuest( "residence_keys", Wandmaker.Quest.KEYS, ItemSpriteSheet.WARDEN_KEYS );
		addResidenceQuest( "residence_captain", Wandmaker.Quest.CAPTAIN, ItemSpriteSheet.CAPTAIN_MEDAL );
		addResidenceQuest( "residence_ledger", Wandmaker.Quest.LEDGER, ItemSpriteSheet.FORBIDDEN_LEDGER );

		RedButton colosseum = new RedButton( Messages.get( WndDebugQuest.class, "colosseum" ) ) {
			@Override
			protected void onClick() {
				hide();
				enterColosseum();
			}
		};
		colosseum.icon( new ItemSprite( ItemSpriteSheet.ESCAPE ) );
		colosseum.enable( !(Dungeon.level instanceof ColosseumLevel) );
		buttons.add( colosseum );

		RedButton colosseumBoss = new RedButton( Messages.get( WndDebugQuest.class, "colosseum_boss" ) ) {
			@Override
			protected void onClick() {
				hide();
				skipToColosseumBoss();
			}
		};
		colosseumBoss.icon( new ItemSprite( ItemSpriteSheet.ESCAPE ) );
		colosseumBoss.enable( Dungeon.level instanceof ColosseumLevel
				&& !((ColosseumLevel) Dungeon.level).fighting() );
		buttons.add( colosseumBoss );

		RedButton vault = new RedButton( Messages.get( WndDebugQuest.class, "vault" ) ) {
			@Override
			protected void onClick() {
				hide();
				VaultEntry.enter();
			}
		};
		vault.icon( new ItemSprite( ItemSpriteSheet.ESCAPE ) );
		buttons.add( vault );

		for (RedButton b : buttons) addToBody( b );

		layoutWindow();
	}

	private void addMine( String key, int type, int icon ) {
		RedButton mine = new RedButton( Messages.get( WndDebugQuest.class, key ) ) {
			@Override
			protected void onClick() {
				hide();
				enterMine( type );
			}
		};
		mine.icon( new ItemSprite( icon ) );
		buttons.add( mine );
	}

	private void addResidenceQuest( String key, int type, int icon ) {
		RedButton quest = new RedButton( Messages.get( WndDebugQuest.class, key ) ) {
			@Override
			protected void onClick() {
				hide();
				enterResidenceQuest( type );
			}
		};
		quest.icon( new ItemSprite( icon ) );
		buttons.add( quest );
	}

	private static void enterResidenceQuest( int type ) {
		WndDebugDungeon.prepare( WndDebugDungeon.Region.RESIDENCE );
		Wandmaker.Quest.forceNext( type );

		GLog.p( Messages.get( WndDebugQuest.class, "residence_entered" ) );
		travel( new LevelTransition( Dungeon.level, Dungeon.hero.pos, LevelTransition.Type.REGULAR_EXIT,
				RESIDENCE_QUEST_DEPTH, 0, LevelTransition.Type.REGULAR_ENTRANCE ), InterlevelScene.Mode.DESCEND );
	}

	private static void enterMine( int type ) {
		Blacksmith.Quest.startAs( type );
		//석영 광산은 석영 동굴에만, 다른 광산은 동굴에만 있다
		if (Blacksmith.Quest.quartz() != Dungeon.quartzCaves()) {
			WndDebugDungeon.prepare( Blacksmith.Quest.quartz()
					? WndDebugDungeon.Region.QUARTZ_CAVES : WndDebugDungeon.Region.CAVES );
			Blacksmith.Quest.startAs( type );
		}

		Hero hero = Dungeon.hero;
		Buff.affect( hero, PickaxeDelivery.class );

		int depth = Dungeon.depth >= MINE_DEPTH_MIN && Dungeon.depth <= MINE_DEPTH_MAX ? Dungeon.depth : MINE_DEPTH_MAX;
		//전에 만든 광산은 그때 만든 퀘스트에 속함
		Dungeon.generatedLevels.remove( (Integer) (depth + 1000 * MINE_BRANCH) );

		GLog.p( Messages.get( WndDebugQuest.class, "entered" ) );
		travel( new LevelTransition( Dungeon.level, hero.pos, LevelTransition.Type.BRANCH_EXIT,
				depth, MINE_BRANCH, LevelTransition.Type.BRANCH_ENTRANCE ), InterlevelScene.Mode.DESCEND );
	}

	private static void leaveMine() {
		if (!(Dungeon.level instanceof MiningLevel)) {
			GLog.w( Messages.get( WndDebugQuest.class, "leave_not_mine" ) );
			return;
		}
		travel( new LevelTransition( Dungeon.level, Dungeon.hero.pos, LevelTransition.Type.BRANCH_ENTRANCE,
				Dungeon.depth, 0, LevelTransition.Type.BRANCH_EXIT ), InterlevelScene.Mode.ASCEND );
	}

	public static class PickaxeDelivery extends Buff {

		@Override
		public boolean act() {
			if (!(Dungeon.level instanceof MiningLevel)) {
				spend( TICK );
				return true;
			}

			Hero hero = (Hero) target;
			if (hero.belongings.getItem( Pickaxe.class ) == null) {
				Pickaxe pick = new Pickaxe();
				pick.identify( false );
				if (!pick.collect()) Dungeon.level.drop( pick, hero.pos ).sprite.drop();
			}
			detach();
			return true;
		}
	}

	private static void enterColosseum() {
		//두 곳 모두 영웅의 소지품을 이미 탈출 수정에 맡아 두고 있다
		if (Dungeon.level instanceof VaultLevel || Dungeon.level instanceof ColosseumLevel) {
			GLog.w( Messages.get( WndDebugQuest.class, "colosseum_blocked" ) );
			return;
		}

		Hero hero = Dungeon.hero;
		ImpFloor impFloor = ImpFloor.get( true );
		Imp.Quest.start( true );
		ColosseumLevel.prepareHero( hero );
		hero.belongings.getItem( EscapeCrystal.class ).storeReturn( impFloor.depth, impFloor.entrance );
		if (TestMode.grantTestItems()) TestMode.grantItems( hero );
		GLog.p( Messages.get( WndDebugQuest.class, "colosseum_entered", impFloor.depth ) );
		releaseLock();
		ColosseumLevel.travelIn();
	}

	private static void skipToColosseumBoss() {
		ColosseumLevel colosseum = (ColosseumLevel) Dungeon.level;
		colosseum.openBossArena();
		ScrollOfTeleportation.appear( Dungeon.hero, colosseum.bossDoorstep() );
		Dungeon.observe();
	}

	public static void travel( LevelTransition transition, InterlevelScene.Mode mode ) {
		releaseLock();
		Level.beforeTransition();
		InterlevelScene.curTransition = transition;
		InterlevelScene.mode = mode;
		Game.switchScene( InterlevelScene.class );
	}

	//보스와 싸우는 중에도 떠날 수 있게 잠금을 걷어 낸다. 층의 unseal()은 부르지 않는다: 보스층마다 문을 열거나 음악을 끄는데, 음악은 도착한 층의 곡까지 끈다
	private static void releaseLock() {
		Dungeon.level.locked = false;
		Buff.detach( Dungeon.hero, LockedFloor.class );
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
