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
import dev.catailog.vanisheddungeon.TestItems;
import dev.catailog.vanisheddungeon.TestMode;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.LostInventory;
import dev.catailog.vanisheddungeon.actors.buffs.RatForm;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.HeroMastery;
import dev.catailog.vanisheddungeon.actors.hero.HeroSubClass;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.debug.BossVictory;
import dev.catailog.vanisheddungeon.debug.CellMove;
import dev.catailog.vanisheddungeon.debug.InspectParade;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.bombs.BreachBomb;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.LostBackpack;
import dev.catailog.vanisheddungeon.items.artifacts.Artifact;
import dev.catailog.vanisheddungeon.items.trinkets.Trinket;
import dev.catailog.vanisheddungeon.journal.Document;
import dev.catailog.vanisheddungeon.levels.EffectGalleryLevel;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.InterlevelScene;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.tiles.CustomTilemap;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.utils.GLog;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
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
		addButton( "cell", Icons.get( Icons.TARGET ), CellMove::start );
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
				addButton( "sword_kit", new ItemSprite( ItemSpriteSheet.EVIL_SWORD ), WndDebug::grantSwordKit );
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
				addButton( "feeling", Icons.get( Level.Feeling.SECRETS ), WndDebugFeeling::open );
				addButton( "quest", new ItemSprite( ItemSpriteSheet.PICKAXE ), () -> GameScene.show( new WndDebugQuest() ) );
				addButton( "hidden_boss", Icons.get( Icons.SKULL ), () -> GameScene.show( new WndDebugHiddenBoss() ) );
				addButton( "boss", new ItemSprite( ItemSpriteSheet.CROWN ), () -> GameScene.show( new WndDebugBoss() ) );
				addButton( "boss_win", new ItemSprite( ItemSpriteSheet.GREATSWORD ), BossVictory::winNow );
				addButton( "boss_slain", Icons.get( Icons.BADGES ), GameScene::bossSlain );
				break;
			case CHECKS:
				addButton( "effects", Icons.get( Icons.DISPLAY ), WndDebug::visitEffectGallery );
				addButton( "inspect", Icons.get( Icons.CATALOG ), () -> VanishedDungeon.scene().add( new InspectParade() ) );
				addButton( "terrain_stage", Icons.get( Icons.MAGNIFY ), WndDebug::layTerrainStage );
				addButton( "breach_stage", new ItemSprite( ItemSpriteSheet.BREACH_BOMB ), WndDebug::layBreachStage );
				addButton( "water_opacity", new ItemSprite( ItemSpriteSheet.DEWDROP ), WndDebug::cycleWaterOpacity );
				addButton( "reveal_guides", new ItemSprite( ItemSpriteSheet.ALCH_PAGE ), WndDebug::revealGuides );
				addButton( "die", new ItemSprite( ItemSpriteSheet.TOMB ), WndDebug::dieNow );
				addButton( "rat_form", new ItemSprite( ItemSpriteSheet.RAT_SKULL ), WndDebug::turnIntoRat );
				addButton( "lose_pack", new ItemSprite( ItemSpriteSheet.BACKPACK ), WndDebug::losePack );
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

	private static void grantSwordKit() {
		TestItems.grantSwordPromotionKit( Dungeon.hero );
		Item.updateQuickslot();
		GLog.p( Messages.get( WndDebug.class, "sword_kit_done" ) );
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

	private static final int STAGE_W = 11, STAGE_H = 10;

	//영웅 위쪽 11x10 칸에 그 층 타일 시트의 장식 지형을 줄지어 깐다. 장애물 넷은 바닥, 특수 바닥, 그 밖의 밑 바닥(장식 바닥,
	//물, 매다는 장애물이 있는 층은 낭떠러지) 위에 한 줄씩 놓아 밑 바닥이 따로 그려지는지 보이게 하고, 지역 장식 대체 칸은 한 줄을 더 깔아
	//칸마다 고르는 그림(석영 계열의 표지판)이 모두 나오게 한다. 특수 바닥 줄 아래에는 물이 특수 바닥, 일반과 특수 바닥 반반,
	//장식 바닥, 불씨(물이 덮어써 바닥만 남는다) 위에 고이고, 그 아래 줄 끝에는 높은 풀과 불씨 위에 장애물을 놓는다
	//(높은 풀은 밟힌 풀이 되어 장애물 둘레로 보인다). 맨 아래 줄은 불씨, 장식 바닥, 받침대다
	private static void layTerrainStage() {
		Level level = Dungeon.level;
		int f = Terrain.EMPTY, sp = Terrain.EMPTY_SP;
		int st = Terrain.STATUE, ss = Terrain.STATUE_SP, rd = Terrain.REGION_DECO, ra = Terrain.REGION_DECO_ALT;
		//낭떠러지 위에 매다는 장애물이 있는 층만 지역 장식 대체를 낭떠러지 위에 놓는다
		int raUnder = level.defaultFloor( ra ) == Terrain.CHASM ? Terrain.CHASM : Terrain.EMPTY_DECO;
		//칸마다 {밑 바닥, 그 위에 놓을 것(밑 바닥과 같으면 그대로)}
		int[][][] rows = {
				cells( f, Terrain.WALL, Terrain.WALL_DECO, Terrain.WALL_DECO, Terrain.WALL, Terrain.BOOKSHELF, Terrain.BOOKSHELF,
						Terrain.WALL, Terrain.WALL_DECO, Terrain.WALL, Terrain.WALL, Terrain.WALL ),
				cells( f ),
				cells( f, st, f, ss, f, rd, f, ra, f, Terrain.ALCHEMY, f, f ),
				cells( f ),
				cells( sp, st, sp, ss, sp, rd, sp, ra, sp, sp, sp, sp ),
				{ {f, f}, {sp, Terrain.WATER}, {sp, Terrain.WATER}, {f, f}, {sp, Terrain.WATER}, {f, Terrain.WATER},
						{f, f}, {Terrain.EMPTY_DECO, Terrain.WATER}, {Terrain.EMPTY_DECO, Terrain.WATER}, {f, f}, {Terrain.EMBERS, Terrain.WATER} },
				{ {Terrain.EMPTY_DECO, st}, {f, f}, {Terrain.EMPTY_DECO, ss}, {f, f}, {Terrain.WATER, rd}, {Terrain.WATER, Terrain.WATER},
						{raUnder, ra}, {f, f}, {Terrain.HIGH_GRASS, st}, {Terrain.GRASS, Terrain.GRASS}, {Terrain.EMBERS, rd} },
				cells( f ),
				cells( f, ra, f, ra, f, ra, f, ra, f, ra, f, ra ),
				cells( f, Terrain.EMBERS, Terrain.EMBERS, Terrain.EMBERS, Terrain.EMPTY_DECO, Terrain.EMPTY_DECO, Terrain.EMPTY_DECO,
						Terrain.PEDESTAL, f, f, f, f ),
		};
		layStage( rows );
	}

	//발파 폭탄 시험장: 벽에 붙은 바닥, 물가, 특수 바닥, 장식 바닥, 풀, 장애물, 낭떠러지 옆, 벽 기둥 사이를 무너뜨려 보게 깔고
	//발파 폭탄 10개를 준다. 아래층이 있는 일반 층에서만 무너진다(0층 훈련장, 보스층, 퀘스트 층은 안 됨)
	private static void layBreachStage() {
		int f = Terrain.EMPTY, sp = Terrain.EMPTY_SP, w = Terrain.WATER, ch = Terrain.CHASM, g = Terrain.GRASS;
		int d = Terrain.EMPTY_DECO, st = Terrain.STATUE, wl = Terrain.WALL;
		int[][][] rows = {
				cells( f, wl, wl, wl, wl, wl, wl, wl, wl, wl, wl, wl ),
				cells( f, f, f, f, w, w, f, sp, sp, f, f, f ),
				cells( f, f, f, f, w, w, f, sp, sp, f, st, f ),
				cells( f, f, ch, ch, f, f, f, f, f, f, f, f ),
				cells( f, f, ch, ch, f, g, g, f, d, d, f, f ),
				cells( f, f, f, f, f, g, g, f, d, d, f, f ),
				cells( f, wl, f, wl, f, f, f, f, f, wl, f, wl ),
				cells( f ),
				cells( f ),
				cells( f ),
		};
		layStage( rows );
		BreachBomb bombs = new BreachBomb();
		bombs.quantity( 10 ).collect( Dungeon.hero.belongings.backpack );
		if (!BreachBomb.canBreach()) GLog.w( Messages.get( WndDebug.class, "breach_stage_no_pit" ) );
	}

	private static void layStage( int[][][] rows ) {
		Level level = Dungeon.level;
		int w = level.width(), h = level.height();
		int heroX = Dungeon.hero.pos % w, heroY = Dungeon.hero.pos / w;
		int left = Math.max( 1, Math.min( w - STAGE_W - 1, heroX - STAGE_W / 2 ) );
		int top = Math.max( 2, Math.min( h - STAGE_H - 2, heroY - STAGE_H + 1 ) );
		int f = Terrain.EMPTY;
		for (int y = -1; y <= STAGE_H; y++) {
			for (int x = -1; x <= STAGE_W; x++) {
				int c = (top + y) * w + left + x;
				if (c < 0 || c >= level.length()) continue;
				boolean inside = y >= 0 && y < STAGE_H && x >= 0 && x < STAGE_W;
				int[] spot = inside ? rows[y][x] : new int[]{f, y == -1 ? Terrain.WALL : f};
				//밑 바닥을 기억하게 Painter로 두 번 놓는다. 그 층에 없는 장애물(석영 계열의 석상, 지역 장식) 자리는 밑 바닥만 깐다
				Painter.set( level, c, spot[0] );
				Painter.set( level, c, level.placesObstacle( spot[1] ) ? spot[1] : spot[0] );
				level.plants.remove( c );
				level.traps.remove( c );
				Heap heap = level.heaps.get( c );
				if (heap != null) heap.destroy();
				Char ch = Actor.findChar( c );
				if (ch instanceof Mob) ((Mob) ch).destroy();
			}
		}
		//무대에 걸친 카펫 같은 덧그린 타일은 무대를 가리므로 뺀다
		for (List<CustomTilemap> list : Arrays.asList( level.customTiles, level.customWalls )) {
			list.removeIf( t -> t.tileX <= left + STAGE_W && t.tileX + t.tileW >= left - 1
					&& t.tileY <= top + STAGE_H && t.tileY + t.tileH >= top - 1 );
		}
		level.buildFlagMaps();
		level.cleanWalls();
		Dungeon.hero.pos = (top + STAGE_H - 1) * w + left + STAGE_W / 2;
		//벽 가림 타일과 층 연출은 화면을 만들 때 정해지므로 화면을 새로 만든다
		VanishedDungeon.switchNoFade( GameScene.class );
	}

	//밑 바닥 하나 위에 지형들을 놓은 한 줄. 지형을 하나도 주지 않으면 밑 바닥만 깐다
	private static int[][] cells( int under, int... terrains ) {
		int[][] row = new int[STAGE_W][];
		for (int x = 0; x < STAGE_W; x++) {
			int t = terrains.length == 0 ? under : terrains[x];
			row[x] = new int[]{under, t};
		}
		return row;
	}

	//옅게, 중간, 진하게, 불투명 순으로 돌린다
	private static final float[] WATER_OPACITIES = { 0.45f, Level.WATER_OPACITY, 0.8f, 1f };

	private static void cycleWaterOpacity() {
		Float forced = TestMode.waterOpacity();
		float now = forced != null ? forced : Level.WATER_OPACITY;
		int i = 0;
		while (i < WATER_OPACITIES.length - 1 && WATER_OPACITIES[i] != now) i++;
		float next = WATER_OPACITIES[(i + 1) % WATER_OPACITIES.length];
		TestMode.waterOpacity( next );
		GLog.p( Messages.get( WndDebug.class, "water_opacity_now", Math.round( next * 100 ) ) );
		//물 밑 층은 화면을 만들 때 깔린다
		VanishedDungeon.switchNoFade( GameScene.class );
	}

	private static void revealGuides() {
		Document.unlock( Document.ADVENTURERS_GUIDE );
		Document.unlock( Document.ALCHEMY_GUIDE );
		GLog.p( Messages.get( WndDebug.class, "reveal_guides_done",
				Document.ADVENTURERS_GUIDE.title(), Document.ALCHEMY_GUIDE.title() ) );
	}

	private static final int RAT_TURNS = 30;

	private static void turnIntoRat() {
		RatForm.affect( Dungeon.hero, RAT_TURNS, 0f );
		GLog.p( Messages.get( WndDebug.class, "rat_form_done", RAT_TURNS ) );
	}

	//되살아날 때(Hero.resurrect, InterlevelScene)와 같게 배낭은 발밑에 떨어진다
	private static void losePack() {
		Hero hero = Dungeon.hero;
		if (hero.belongings.lostInventory()) {
			GLog.w( Messages.get( WndDebug.class, "lose_pack_already" ) );
			return;
		}
		Buff.affect( hero, LostInventory.class );
		Dungeon.level.drop( new LostBackpack(), hero.pos ).sprite.drop();
		Item.updateQuickslot();
		GLog.p( Messages.get( WndDebug.class, "lose_pack_done" ) );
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

	private static void visitEffectGallery() {
		if (Dungeon.depth == EffectGalleryLevel.DEPTH && Dungeon.branch == 0) return;
		WndDebugQuest.travel( new LevelTransition( Dungeon.level, Dungeon.hero.pos, LevelTransition.Type.REGULAR_ENTRANCE,
				EffectGalleryLevel.DEPTH, 0, LevelTransition.Type.REGULAR_EXIT ), InterlevelScene.Mode.ASCEND );
	}

	private static void warpToDepth( String text ) {
		int target;
		try {
			target = Math.max( TestMode.lowestDepth(), Integer.parseInt( text.trim() ) );
		} catch (NumberFormatException e) {
			return;
		}

		if (target == Dungeon.depth && Dungeon.branch == 0) return;

		//층의 계단 검사(보스층 잠금, 곡옥과 오브, 퀘스트 갈림길)를 거치지 않고 바로 옮긴다
		boolean down = target >= Dungeon.depth;
		WndDebugQuest.travel( new LevelTransition(
				Dungeon.level,
				Dungeon.hero.pos,
				down ? LevelTransition.Type.REGULAR_EXIT : LevelTransition.Type.REGULAR_ENTRANCE,
				target,
				0,
				null ), down ? InterlevelScene.Mode.DESCEND : InterlevelScene.Mode.ASCEND );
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
