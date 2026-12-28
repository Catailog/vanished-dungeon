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

package dev.catailog.vanisheddungeon.scenes;

import dev.catailog.vanisheddungeon.effects.Surprise;
import dev.catailog.vanisheddungeon.effects.Wound;
import dev.catailog.vanisheddungeon.actors.blobs.Fire;
import dev.catailog.vanisheddungeon.effects.EffectLook;
import dev.catailog.vanisheddungeon.Legacy;
import dev.catailog.vanisheddungeon.sprites.SpinningMissileSprite;
import dev.catailog.vanisheddungeon.windows.WndTitledMessage;
import dev.catailog.vanisheddungeon.sprites.MissileSprite;
import dev.catailog.vanisheddungeon.effects.MagicMissile;
import dev.catailog.vanisheddungeon.ui.ReplayBar;
import dev.catailog.vanisheddungeon.replay.ReplayStage;
import dev.catailog.vanisheddungeon.replay.Replay;
import dev.catailog.vanisheddungeon.ui.CellTurns;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Badges;
import dev.catailog.vanisheddungeon.Challenges;
import dev.catailog.vanisheddungeon.Chrome;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.GamesInProgress;
import dev.catailog.vanisheddungeon.GhostMode;
import dev.catailog.vanisheddungeon.Rankings;
import dev.catailog.vanisheddungeon.VDAction;
import dev.catailog.vanisheddungeon.VDSettings;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.actors.blobs.Corpse;
import dev.catailog.vanisheddungeon.actors.blobs.Smog;
import dev.catailog.vanisheddungeon.actors.buffs.AscensionChallenge;
import dev.catailog.vanisheddungeon.actors.buffs.ChampionEnemy;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.RogueTalents;
import dev.catailog.vanisheddungeon.actors.mobs.DemonSpawner;
import dev.catailog.vanisheddungeon.actors.mobs.Aion;
import dev.catailog.vanisheddungeon.actors.mobs.Moirai;
import dev.catailog.vanisheddungeon.actors.mobs.Ghoul;
import dev.catailog.vanisheddungeon.actors.mobs.Mimic;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.Sisyphus;
import dev.catailog.vanisheddungeon.actors.mobs.Snake;
import dev.catailog.vanisheddungeon.effects.BannerSprites;
import dev.catailog.vanisheddungeon.effects.BossSlainSword;
import dev.catailog.vanisheddungeon.effects.GameOverTomb;
import dev.catailog.vanisheddungeon.effects.BlobEmitter;
import dev.catailog.vanisheddungeon.effects.CheckedCell;
import dev.catailog.vanisheddungeon.effects.TargetedCell;
import dev.catailog.vanisheddungeon.effects.TargetedCells;
import dev.catailog.vanisheddungeon.effects.EmoIcon;
import dev.catailog.vanisheddungeon.effects.Flare;
import dev.catailog.vanisheddungeon.effects.FloatingText;
import dev.catailog.vanisheddungeon.effects.Ripple;
import dev.catailog.vanisheddungeon.effects.SpellSprite;
import dev.catailog.vanisheddungeon.extras.Extras;
import dev.catailog.vanisheddungeon.items.Ankh;
import dev.catailog.vanisheddungeon.items.FallenHeap;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Honeypot;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.artifacts.DriedRose;
import dev.catailog.vanisheddungeon.items.journal.Guidebook;
import dev.catailog.vanisheddungeon.items.potions.Potion;
import dev.catailog.vanisheddungeon.items.scrolls.InventoryScroll;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfTeleportation;
import dev.catailog.vanisheddungeon.items.scrolls.exotic.ScrollOfMetamorphosis;
import dev.catailog.vanisheddungeon.items.trinkets.DimensionalSundial;
import dev.catailog.vanisheddungeon.items.trinkets.TrinketCatalyst;
import dev.catailog.vanisheddungeon.journal.Bestiary;
import dev.catailog.vanisheddungeon.journal.Document;
import dev.catailog.vanisheddungeon.journal.Journal;
import dev.catailog.vanisheddungeon.journal.Notes;
import dev.catailog.vanisheddungeon.items.trinkets.ThreadOfRegret;
import dev.catailog.vanisheddungeon.levels.traps.ScatteredTrap;
import dev.catailog.vanisheddungeon.levels.traps.Trap;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.plants.Plant;
import dev.catailog.vanisheddungeon.sprites.BurstingSprite;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.DiscardedItemSprite;
import dev.catailog.vanisheddungeon.sprites.HeroSprite;
import dev.catailog.vanisheddungeon.sprites.MobSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.tiles.CustomTilemap;
import dev.catailog.vanisheddungeon.tiles.CarpetLayer;
import dev.catailog.vanisheddungeon.tiles.DungeonTerrainTilemap;
import dev.catailog.vanisheddungeon.tiles.FixturesTilemap;
import dev.catailog.vanisheddungeon.tiles.DungeonTileSheet;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import dev.catailog.vanisheddungeon.tiles.DungeonWallsTilemap;
import dev.catailog.vanisheddungeon.tiles.FogOfWar;
import dev.catailog.vanisheddungeon.tiles.GridTileMap;
import dev.catailog.vanisheddungeon.tiles.RaisedTerrainTilemap;
import dev.catailog.vanisheddungeon.tiles.StandingLayer;
import dev.catailog.vanisheddungeon.tiles.RealWaterLayer;
import dev.catailog.vanisheddungeon.tiles.TerrainFeaturesTilemap;
import dev.catailog.vanisheddungeon.tiles.UnderwaterLayer;
import dev.catailog.vanisheddungeon.tiles.WallBlockingTilemap;
import dev.catailog.vanisheddungeon.tiles.WallOcclusionTilemap;
import dev.catailog.vanisheddungeon.ui.ActionIndicator;
import dev.catailog.vanisheddungeon.ui.AttackIndicator;
import dev.catailog.vanisheddungeon.ui.Banner;
import dev.catailog.vanisheddungeon.ui.BossHealthBar;
import dev.catailog.vanisheddungeon.ui.CharHealthIndicator;
import dev.catailog.vanisheddungeon.ui.GameLog;
import dev.catailog.vanisheddungeon.ui.GhostBar;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.InventoryPane;
import dev.catailog.vanisheddungeon.ui.LootIndicator;
import dev.catailog.vanisheddungeon.ui.MenuPane;
import dev.catailog.vanisheddungeon.ui.QuickSlotButton;
import dev.catailog.vanisheddungeon.ui.ResumeIndicator;
import dev.catailog.vanisheddungeon.ui.RightClickMenu;
import dev.catailog.vanisheddungeon.ui.StatusPane;
import dev.catailog.vanisheddungeon.ui.StyledButton;
import dev.catailog.vanisheddungeon.ui.Tag;
import dev.catailog.vanisheddungeon.ui.TargetHealthIndicator;
import dev.catailog.vanisheddungeon.ui.Toast;
import dev.catailog.vanisheddungeon.ui.TrajectoryPreview;
import dev.catailog.vanisheddungeon.ui.Toolbar;
import dev.catailog.vanisheddungeon.ui.Window;
import dev.catailog.vanisheddungeon.utils.CrashLog;
import dev.catailog.vanisheddungeon.utils.GLog;
import dev.catailog.vanisheddungeon.windows.WndBag;
import dev.catailog.vanisheddungeon.windows.WndGame;
import dev.catailog.vanisheddungeon.windows.WndGameLog;
import dev.catailog.vanisheddungeon.windows.WndHero;
import dev.catailog.vanisheddungeon.windows.WndIconChoice;
import dev.catailog.vanisheddungeon.windows.WndInfoCell;
import dev.catailog.vanisheddungeon.windows.WndInfoHero;
import dev.catailog.vanisheddungeon.windows.WndInfoItem;
import dev.catailog.vanisheddungeon.windows.WndInfoMob;
import dev.catailog.vanisheddungeon.windows.WndInfoPlant;
import dev.catailog.vanisheddungeon.windows.WndInfoTrap;
import dev.catailog.vanisheddungeon.windows.WndResurrect;
import dev.catailog.vanisheddungeon.windows.WndUpgrade;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Blending;
import com.watabou.input.ControllerHandler;
import com.watabou.input.KeyBindings;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Tilemap;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;
import com.watabou.noosa.NoosaScriptNoLighting;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.SkinnedBlock;
import com.watabou.noosa.Visual;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.tweeners.Delayer;
import com.watabou.utils.Callback;
import com.watabou.utils.GameMath;
import com.watabou.utils.PlatformSupport;
import com.watabou.utils.Point;
import com.watabou.utils.PointF;
import com.watabou.utils.RectF;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;

public class GameScene extends PixelScene {

	static GameScene scene;

	private SkinnedBlock water;
	private UnderwaterLayer underwater;
	private SkinnedBlock waterVeil;
	//진짜 물을 따로 까는 층에서 waterVeil 대신 진짜 물이 아닌 물 칸에만 까는 덮개
	private RealWaterLayer otherWaterVeil;
	private RealWaterLayer realWater;
	private DungeonTerrainTilemap tiles;
	private GridTileMap visualGrid;
	private WallOcclusionTilemap occlusion;
	private TerrainFeaturesTilemap.Layers terrainFeatures;
	private RaisedTerrainTilemap raisedTerrain;
	private DungeonWallsTilemap walls;
	private WallBlockingTilemap wallBlocking;
	private FogOfWar fog;
	private HeroSprite hero;

	private MenuPane menu;
	private StatusPane status;

	private BossHealthBar boss;

	private GameLog log;

	private static CellSelector cellSelector;
	
	private Group terrain;
	private CarpetLayer carpets;
	private Group customTiles;
	//카펫 위에 놓인 물건을 그리는 덧그림(CustomTilemap.overCarpets)
	private Group customOverCarpets;
	private FixturesTilemap fixtures;
	private Group customTerrain;
	private Group levelVisuals;
	private Group levelWallVisuals;
	private Group customWalls;
	//턴 스레드가 덧그림을 더하는 동안에도 화면이 훑는다
	private final List<Tilemap> standingTops = new CopyOnWriteArrayList<>();
	private final List<Tilemap> customTilemaps = new CopyOnWriteArrayList<>();
	private Group ripples;
	private Group plants;
	private Group traps;
	private Group heaps;
	private Group mobs;
	private Group floorEmitters;
	private Group emitters;
	//벽 칸에서 나는 것. 벽 뒤로 보내면 안 보인다
	private Group wallEmitters;
	private Group wallFires;
	private DungeonWallsTilemap obstacleTops;
	private Group effects;
	private Group gases;
	private Group spells;
	private Group statuses;
	private Group emoicons;
	private Group overFogEffects;
	private Group checkedCells;
	private TargetedCells targetedCells;
	private Group healthIndicators;

	private InventoryPane inventory;
	private static boolean invVisible = true;

	private Toolbar toolbar;
	private GhostBar ghostBar;
	private final ArrayList<Gizmo> gameOverMenu = new ArrayList<>();
	private Toast prompt;
	//안내 글 줄 아래 끝과 화면 아래의 거리
	private static final int PROMPT_BOTTOM = 37;
	private TrajectoryPreview trajectoryBar;

	private AttackIndicator attack;
	private LootIndicator loot;
	private ActionIndicator action;
	private ResumeIndicator resume;

	{
		inGameScene = true;
	}

	@Override
	public void create() {
		
		if (Dungeon.hero == null || Dungeon.level == null){
			VanishedDungeon.switchNoFade(TitleScene.class);
			return;
		}

		CrashLog.stage( "game scene" );
		applySpeed();
		firstFrame = true;

		//유령 모드와 리플레이, 리플레이에서 돌아온 게임 오버 화면에서는 음악을 틀지 않는다
		if (Dungeon.hero.isAlive() && !Dungeon.spectating()) Dungeon.level.playLevelMusic();

		VDSettings.lastClass(Dungeon.hero.heroClass.ordinal());
		
		super.create();
		Camera.main.zoom( GameMath.gate(minZoom, defaultZoom + VDSettings.zoom(), maxZoom));
		Camera.main.edgeScroll.set(1);

		switch (VDSettings.cameraFollow()) {
			case 4: default:    Camera.main.setFollowDeadzone(0);      break;
			case 3:             Camera.main.setFollowDeadzone(0.2f);   break;
			case 2:             Camera.main.setFollowDeadzone(0.5f);   break;
			case 1:             Camera.main.setFollowDeadzone(0.9f);   break;
		}

		RectF insets = getCommonInsets();
		//we want to check if large is the same as blocking here
		float largeInsetTop = Game.platform.getSafeInsets(PlatformSupport.INSET_LRG).scale(1f/defaultZoom).top;

		scene = this;

		terrain = new Group();
		add( terrain );

		DungeonTileSheet.setupVariance(Dungeon.level.map.length, Dungeon.seedCurDepth());
		Dungeon.level.arrangeVariance( DungeonTileSheet.tileVariance );

		//물 밑 바닥이 지형 층의 바닥 그림을 쓰므로 지형 층을 먼저 만든다
		tiles = new DungeonTerrainTilemap();

		water = new SkinnedBlock(
			Dungeon.level.width() * DungeonTilemap.SIZE,
			Dungeon.level.height() * DungeonTilemap.SIZE,
			Dungeon.level.waterTex() ){

			@Override
			protected NoosaScript script() {
				return NoosaScriptNoLighting.get();
			}

			@Override
			public void draw() {
				//water has no alpha component, this improves performance
				Blending.disable();
				super.draw();
				Blending.enable();
			}
		};
		water.autoAdjust = true;
		terrain.add( water );

		//낭떠러지로 떨어지는 물처럼 밑에 바닥이 없는 물은 밑의 불투명한 물이 그대로 보인다
		float waterOpacity = Dungeon.level.waterOpacity();
		if (Dungeon.level.showsUnderSomeLiquid()) {
			underwater = new UnderwaterLayer();
			terrain.add( underwater );
			if (Dungeon.level.realWaterTex() == null) {
				waterVeil = UnderwaterLayer.veil( Dungeon.level );
				if (waterVeil != null) terrain.add( waterVeil );
			} else if (Dungeon.level.commonLiquidOpacity() < 1) {
				otherWaterVeil = new RealWaterLayer( Dungeon.level.waterTex(), Dungeon.level.commonLiquidOpacity(), false );
				terrain.add( otherWaterVeil );
			}
		}

		if (Dungeon.level.realWaterTex() != null) {
			realWater = new RealWaterLayer( Dungeon.level.realWaterTex(), waterOpacity );
			terrain.add( realWater );
		}

		ripples = new Group();
		terrain.add( ripples );

		terrain.add( tiles );

		customTiles = new Group();
		terrain.add(customTiles);

		carpets = new CarpetLayer();
		terrain.add( carpets );

		customOverCarpets = new Group();
		terrain.add( customOverCarpets );

		fixtures = new FixturesTilemap();
		terrain.add( fixtures );

		visualGrid = new GridTileMap();
		terrain.add( visualGrid );

		occlusion = new WallOcclusionTilemap();
		terrain.add( occlusion );

		terrainFeatures = new TerrainFeaturesTilemap.Layers(Dungeon.level.plants, Dungeon.level.traps);
		terrain.add(terrainFeatures);

		customTerrain = new Group();
		terrain.add(customTerrain);

		if (Extras.dungeonEffects()) add( Extras.terrainLayer( false ) );

		levelVisuals = decoration( Dungeon.level::addVisuals );
		add(levelVisuals);

		floorEmitters = new Group();
		add(floorEmitters);

		heaps = new Group();
		add( heaps );
		
		for ( Heap heap : Dungeon.level.heaps.valueList() ) {
			addHeapSprite( heap );
		}

		emitters = new Group();
		effects = new Group();
		healthIndicators = new Group();
		emoicons = new Group();
		overFogEffects = new Group();
		
		raisedTerrain = new RaisedTerrainTilemap();
		boolean behindWalls = !EffectLook.classic();
		if (behindWalls) {
			obstacleTops = new DungeonWallsTilemap( DungeonWallsTilemap.Part.OBSTACLE_TOPS );
			walls = new DungeonWallsTilemap( DungeonWallsTilemap.Part.WALLS );
			standingTops.add( obstacleTops );
			wallEmitters = new Group();
			wallFires = new Group();
		} else {
			obstacleTops = null;
			walls = new DungeonWallsTilemap();
			wallEmitters = wallFires = null;
		}
		gases = new Group();
		standingTops.add( walls );

		mobs = new StandingLayer( raisedTerrain, standingTops );
		add( mobs );

		hero = new HeroSprite();
		hero.place( Dungeon.hero.pos );
		hero.updateArmor();
		mobs.add( hero );
		
		for (Mob mob : Dungeon.level.mobs) {
			addMobSprite( mob );
		}
		
		add( raisedTerrain );

		Group obstacleLights = new Group();
		if (behindWalls) {
			add( obstacleTops );
			//장애물의 불꽃과 빛도 장애물처럼 가스에 가려진다
			if (Extras.dungeonEffects()) add( Extras.obstacleTerrainLayer() );
			add( obstacleLights );
			add( emitters );
			add( gases );
		}

		add(walls);

		customWalls = new Group();
		add(customWalls);

		if (Extras.dungeonEffects()) add( behindWalls ? Extras.wallTerrainLayer() : Extras.terrainLayer( true ) );

		if (!behindWalls) add( obstacleLights );
		levelWallVisuals = decoration( Dungeon.level::addWallVisuals );
		obstacleLights.add( levelWallVisuals );
		add( decoration( Dungeon.level::addVisualsOverWalls ) );

		wallBlocking = new WallBlockingTilemap();
		add (wallBlocking);

		if (behindWalls) {
			add( wallFires );
			add( wallEmitters );
			add( effects );
		} else {
			add( emitters );
			add( effects );
			add( gases );
		}

		for (Blob blob : Dungeon.level.blobs.values()) {
			blob.emitter = null;
			addBlobSprite( blob );
		}


		fog = new FogOfWar( Dungeon.level.width(), Dungeon.level.height() );
		add( fog );

		spells = new Group();
		add( spells );

		add(overFogEffects);

		checkedCells = new Group();
		add(checkedCells);

		targetedCells = new TargetedCells();
		add(targetedCells);
		for (TargetedCell cell : TargetedCell.cells.valueList()){
			cell.reset(cell.pos, cell.time, cell.color);
			targetedCells.add(cell);
		}

		//이전 타일맵에 영향을 줄 수도 있어서 나중에 세팅
		for( CustomTilemap visual : Dungeon.level.customTiles){
			addCustomTile(visual);
		}

		for( CustomTilemap visual : Dungeon.level.customTerrain){
			addCustomTerrain(visual);
		}

		for( CustomTilemap visual : Dungeon.level.customWalls){
			addCustomWall(visual);
		}

		//액터 목록에는 다시 보는 중에도 진짜 판의 것이 있다
		if (!ReplayStage.active()) add( new CellTurns() );

		statuses = new Group();
		add( statuses );
		
		add( healthIndicators );
		//always appears ontop of other health indicators
		add( new TargetHealthIndicator() );
		
		add( emoicons );
		
		add( cellSelector = new CellSelector( tiles ) );

		int uiSize = VDSettings.interfaceSize();

		//display cutouts can obstruct various UI elements, so we need to adjust for that sometimes
		float heroPaneExtraWidth = insets.left;
		float menuBarMaxLeft = uiCamera.width-insets.right-MenuPane.WIDTH;
		int hpBarMaxWidth = StatusPane.SMALL_HP_WIDTH; //default max width
		float[] buffBarRowLimits = new float[9];
		float[] buffBarRowAdjusts = new float[9];

		float screentop = largeInsetTop;
		if (screentop == 0 && uiSize == 0){
			screentop--; //on mobile UI, if we render in fullscreen, clip the top 1px;
		}

		if (largeInsetTop == 0 && insets.top > 0){
				//smaller non-notch cutouts are of varying size and may obstruct various UI elements
				// some are small hole punches, some are huge dynamic islands
				RectF cutout = Game.platform.getDisplayCutout().scale(1f / defaultZoom);
				float hpLeft = insets.left + heroPaneExtraWidth + StatusPane.SMALL_HP_X;
				//if the cutout is positioned to obstruct the hero portrait in the status pane
				if (cutout.top < 30
						&& cutout.left < 20
						&& cutout.right > 12) {
					heroPaneExtraWidth = Math.max(heroPaneExtraWidth, cutout.right-12);
					//make sure we have space to actually move it though
					heroPaneExtraWidth = Math.min(heroPaneExtraWidth, uiCamera.width - PixelScene.MIN_WIDTH_P);
				}
				//if the cutout is positioned to obstruct the menu bar
				else if (cutout.top < 20
						&& cutout.left < menuBarMaxLeft + MenuPane.WIDTH
						&& cutout.right > menuBarMaxLeft) {
					menuBarMaxLeft = Math.min(menuBarMaxLeft, cutout.left - MenuPane.WIDTH);
					//make sure we have space to actually move it though
					menuBarMaxLeft = Math.max(menuBarMaxLeft, PixelScene.MIN_WIDTH_P-MenuPane.WIDTH);
				}
				//if the cutout is positioned to obstruct the HP bar
				//구멍은 화면 맨 위에서 조금 떨어져 뚫린 것이 많아서, 위 끝이 체력바 아래 끝보다 위에 있으면 피한다
				else if (cutout.left < hpLeft + StatusPane.SMALL_HP_WIDTH
						&& cutout.top < screentop + StatusPane.SMALL_HP_Y + StatusPane.SMALL_HP_HEIGHT
						&& cutout.right > hpLeft + 2) {
					hpBarMaxWidth = (int)(cutout.left - hpLeft);
					hpBarMaxWidth = Math.max(hpBarMaxWidth, 21); //cannot go below 21 (30 effective)
				}
				//if the cutout is positioned to obstruct the buff bar
				float buffLeft = insets.left + heroPaneExtraWidth + StatusPane.SMALL_BUFF_X;
				if (cutout.left < buffLeft + 53
						&& cutout.top < StatusPane.SMALL_BUFF_Y + 2
						&& cutout.right > buffLeft + 1
						&& cutout.bottom > StatusPane.SMALL_BUFF_Y + 3) {
					int i = 1;
					int rowTop = StatusPane.SMALL_BUFF_Y + 3;
					//in most cases this just obstructs one row, but dynamic island can block more =S
					while (cutout.bottom > rowTop){
						if (i == 1 || cutout.bottom > rowTop+2 ) { //always shorten first row
							//subtract starting position, add a bit back to allow slight overlap
							buffBarRowLimits[i] = cutout.left - buffLeft + 2;
						} else {
							//if row is only slightly cut off, lower it instead of limiting width
							buffBarRowAdjusts[i] = cutout.bottom - rowTop + 1;
							rowTop += buffBarRowAdjusts[i];
						}
						i++;
						rowTop += 8;
					}
				}
		}

		//메뉴에는 저장하고 나가기와 일지가 있다. 다시 보는 중에는 영웅이 살아 있는 것으로 보인다
		if (!ReplayStage.active()) {
			menu = new MenuPane();
			menu.camera = uiCamera;
			menu.setPos( menuBarMaxLeft, screentop);
			add(menu);
		}

		float extraRight = uiCamera.width - (menuBarMaxLeft + MenuPane.WIDTH);
		if (menu != null && extraRight > 0){
			SkinnedBlock bar = new SkinnedBlock(extraRight, 20, TextureCache.createSolid(0x88000000));
			bar.x = uiCamera.width - extraRight;
			bar.camera = uiCamera;
			add(bar);

			PointerArea blocker = new PointerArea(uiCamera.width - extraRight, 0, extraRight, 20);
			blocker.camera = uiCamera;
			add(blocker);
		}

		//행동하는 단추를 숨기지 않고 아예 만들지 않는다. 단축키는 숨긴 단추에도 듣는다
		if (ReplayStage.active()) {
			createStatus( insets, uiSize, screentop, heroPaneExtraWidth, hpBarMaxWidth, buffBarRowLimits, buffBarRowAdjusts );
			status.lookOnly();
			createBossBar( screentop, buffBarRowLimits, buffBarRowAdjusts );
			createReplayHud( insets );
		} else if (GhostMode.active()) {
			createGhostHud( insets );
		} else {
			createHud( insets, largeInsetTop, uiSize, screentop, heroPaneExtraWidth, hpBarMaxWidth, buffBarRowLimits, buffBarRowAdjusts );
		}

		if (insets.bottom > 0){
			SkinnedBlock bar = new SkinnedBlock(uiCamera.width, insets.bottom, TextureCache.createSolid(0x88000000));
			bar.camera = uiCamera;
			bar.y = uiCamera.height - insets.bottom;
			add(bar);

			PointerArea blocker = new PointerArea(0, uiCamera.height - insets.bottom, uiCamera.width, insets.bottom);
			blocker.camera = uiCamera;
			add(blocker);
		}

		layoutTags();

		if (ReplayStage.active()) ReplayStage.dress();

		if (Dungeon.spectating()) {
			Camera.main.snapTo(hero.center().x, hero.center().y);
			Camera.main.panTo(hero.center(), 2.5f);
			fadeIn();
			if (GhostMode.active()) ready();
			return;
		}

		switch (InterlevelScene.mode) {
			case RESURRECT:
				Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
				ScrollOfTeleportation.appearVFX( Dungeon.hero );
				SpellSprite.show(Dungeon.hero, SpellSprite.ANKH);
				new Flare( 5, 16 ).color( 0xFFFF00, true ).show( hero, 4f ) ;
				break;
			case RETURN:
				if (Dungeon.level.pit[Dungeon.hero.pos] && !Dungeon.hero.flying){
					//delay this so falling into the chasm processes properly
					VanishedDungeon.runOnRenderThread(new Callback() {
						@Override
						public void call() {
							ScrollOfTeleportation.appearVFX(Dungeon.hero);
						}
					});
				} else {
					ScrollOfTeleportation.appearVFX(Dungeon.hero);
				}
				break;
			case DESCEND:
			case FALL:
				break;
		}

		ArrayList<Item> dropped = Dungeon.droppedItems.get( Dungeon.depth );
		if (dropped != null) {
			for (Item item : dropped) {
				int pos = Dungeon.level.randomRespawnCell( null );
				if (pos == -1) pos = Dungeon.level.entrance();
				if (item instanceof Potion) {
					((Potion) item).shatter(pos);
				} else if (item instanceof Plant.Seed && Dungeon.level.plantable(pos)
						&& !Dungeon.isChallenged(Challenges.NO_HERBALISM)) {
					Dungeon.level.plant((Plant.Seed) item, pos);
				} else if (item instanceof Honeypot) {
					Dungeon.level.drop(((Honeypot) item).shatter(null, pos), pos);
				} else if (item instanceof FallenHeap) {
					((FallenHeap) item).land(pos);
				} else {
					Dungeon.level.drop(item, pos);
				}
			}
			Dungeon.droppedItems.remove( Dungeon.depth );
		}
		ThreadOfRegret.deliver();

		Dungeon.hero.next();

		switch (InterlevelScene.mode){
			case FALL: case DESCEND: case CONTINUE:
				Camera.main.snapTo(hero.center().x, hero.center().y - DungeonTilemap.SIZE * (defaultZoom/Camera.main.zoom));
				break;
			case ASCEND:
				Camera.main.snapTo(hero.center().x, hero.center().y + DungeonTilemap.SIZE * (defaultZoom/Camera.main.zoom));
				break;
			default:
				Camera.main.snapTo(hero.center().x, hero.center().y);
		}
		Camera.main.panTo(hero.center(), 2.5f);

		if (InterlevelScene.mode != InterlevelScene.Mode.NONE) {
			if (Dungeon.depth == Statistics.deepestFloor
					&& (InterlevelScene.mode == InterlevelScene.Mode.DESCEND || InterlevelScene.mode == InterlevelScene.Mode.FALL)) {
				GLog.i(Messages.get(this, "descend"), Dungeon.depth);
				Sample.INSTANCE.play(Assets.Sounds.DESCEND);
				
				for (Char ch : Actor.chars()){
					if (ch instanceof DriedRose.GhostHero){
						((DriedRose.GhostHero) ch).sayAppeared();
					}
				}

				int spawnersAbove = Statistics.spawnersAlive;
				if (spawnersAbove > 0 && Dungeon.depth <= 25) {
					for (Mob m : Dungeon.level.mobs) {
						if (m instanceof DemonSpawner && ((DemonSpawner) m).spawnRecorded) {
							spawnersAbove--;
						}
					}

					if (spawnersAbove > 0) {
						if (Dungeon.bossLevel()) {
							GLog.w(GLog.MONSTER | GLog.DUNGEON, Messages.get(this, "spawner_warn_final"));
						} else {
							GLog.w(GLog.MONSTER | GLog.DUNGEON, Messages.get(this, "spawner_warn"));
						}
					}
				}
				
			} else if (InterlevelScene.mode == InterlevelScene.Mode.RESET) {
				GLog.i(Messages.get(this, "warp"));
			} else if (InterlevelScene.mode == InterlevelScene.Mode.RESURRECT) {
				GLog.i(Messages.get(this, "resurrect"), Dungeon.depth);
			} else {
				GLog.i(Messages.get(this, "return"), Dungeon.depth);
			}

			for (String note : arrivalNotes) GLog.p(note);
			arrivalNotes.clear();
			for (Callback effect : arrivalEffects) {
				add( new Delayer( ARRIVAL_EFFECT_DELAY ) {
					@Override
					protected void onComplete() {
						effect.call();
					}
				} );
			}
			arrivalEffects.clear();

			if (RogueTalents.noticesSecret(Dungeon.hero, Dungeon.level)){
				GLog.p(Messages.get(this, "secret_hint"));
			}

			boolean unspentTalents = false;
			for (int i = 1; i <= Dungeon.hero.talents.size(); i++){
				if (Dungeon.hero.talentPointsAvailable(i) > 0){
					unspentTalents = true;
					break;
				}
			}
			if (unspentTalents){
				GLog.newLine();
				GLog.w( GLog.HERO, Messages.get(Dungeon.hero, "unspent") );
				StatusPane.talentBlink = 10f;
				WndHero.lastIdx = 1;
			}

			switch (Dungeon.level.feeling) {
				case CHASM:
					GLog.i(Dungeon.level.feeling.desc());
					Notes.add(Notes.Landmark.CHASM_FLOOR);
					break;
				case WATER:
					GLog.i(Dungeon.level.feeling.desc());
					Notes.add(Notes.Landmark.WATER_FLOOR);
					break;
				case GRASS:
					GLog.i(Dungeon.level.feeling.desc());
					Notes.add(Notes.Landmark.GRASS_FLOOR);
					break;
				case DARK:
					GLog.w(Dungeon.level.feeling.desc());
					Notes.add(Notes.Landmark.DARK_FLOOR);
					break;
				case LARGE:
					GLog.i(Dungeon.level.feeling.desc());
					Notes.add(Notes.Landmark.LARGE_FLOOR);
					break;
				case TRAPS:
					GLog.w(Dungeon.level.feeling.desc());
					Notes.add(Notes.Landmark.TRAPS_FLOOR);
					break;
				case SECRETS:
					GLog.i(Dungeon.level.feeling.desc());
					Notes.add(Notes.Landmark.SECRETS_FLOOR);
					break;
			}

			for (Mob mob : Dungeon.level.mobs) {
				if (!mob.buffs(ChampionEnemy.class).isEmpty()) {
					GLog.w(GLog.MONSTER | GLog.DUNGEON, Messages.get(ChampionEnemy.class, "warn"));
				}
			}

			if (Dungeon.hero.buff(AscensionChallenge.class) != null){
				Dungeon.hero.buff(AscensionChallenge.class).saySwitch();
			}
			Sisyphus.sayNotice();
			Moirai.sayNotice();
			Aion.sayNotice();

			DimensionalSundial.sundialWarned = true;
			if (DimensionalSundial.spawnMultiplierAtCurrentTime() > 1){
				GLog.w(GLog.ITEM | GLog.DUNGEON, Messages.get(DimensionalSundial.class, "warning"));
			} else {
				DimensionalSundial.sundialWarned = false;
			}

			InterlevelScene.mode = InterlevelScene.Mode.NONE;

			//화면만 다시 만들 때는 창이 스스로 되살아난다
			ScrollOfMetamorphosis.Choice choice = Dungeon.hero.buff(ScrollOfMetamorphosis.Choice.class);
			Window choosing = choice == null ? null : choice.window();
			if (choosing != null) addToFront(choosing);
		}

		if (Rankings.INSTANCE.totalNumber > 0 &&
				!Document.ADVENTURERS_GUIDE.isPageRead(Document.GUIDE_DIEING)){
			GameScene.flashForDocument(Document.ADVENTURERS_GUIDE, Document.GUIDE_DIEING);
		}

		TrinketCatalyst cata = Dungeon.hero.belongings.getItem(TrinketCatalyst.class);
		if (cata != null && cata.hasRolledTrinkets()){
			addToFront(new TrinketCatalyst.WndTrinket(cata));
		}

		if (!invVisible) toggleInvPane();
		fadeIn();
		CrashLog.stage( "game scene created" );

		//re-show WndResurrect if needed
		if (!Dungeon.hero.isAlive()){
			//check if hero has an unblessed ankh
			Ankh ankh = null;
			for (Ankh i : Dungeon.hero.belongings.getAllItems(Ankh.class)){
				if (!i.isBlessed()){
					ankh = i;
				}
			}
			if (Statistics.legacyRevivePending && GamesInProgress.gameExists(GamesInProgress.curSlot)) {
				Dungeon.level.playLevelMusic();
				add(WndResurrect.forLegacy());
			} else if (ankh != null && GamesInProgress.gameExists(GamesInProgress.curSlot)) {
				Dungeon.level.playLevelMusic();
				add(new WndResurrect(ankh));
			} else {
				gameOver();
			}
		}

	}
	
	private void createHud( RectF insets, float largeInsetTop, int uiSize, float screentop, float heroPaneExtraWidth, int hpBarMaxWidth,
							float[] buffBarRowLimits, float[] buffBarRowAdjusts ) {
		createStatus( insets, uiSize, screentop, heroPaneExtraWidth, hpBarMaxWidth, buffBarRowLimits, buffBarRowAdjusts );

		if (uiSize < 2 && largeInsetTop != 0) {
			SkinnedBlock bar = new SkinnedBlock(uiCamera.width, largeInsetTop, TextureCache.createSolid(0x88000000));
			bar.camera = uiCamera;
			add(bar);

			PointerArea blocker = new PointerArea(0, 0, uiCamera.width, largeInsetTop);
			blocker.camera = uiCamera;
			add(blocker);
		}

		createBossBar( screentop, buffBarRowLimits, buffBarRowAdjusts );

		resume = new ResumeIndicator();
		resume.camera = uiCamera;
		add( resume );

		action = new ActionIndicator();
		action.camera = uiCamera;
		add( action );

		loot = new LootIndicator();
		loot.camera = uiCamera;
		add( loot );

		attack = new AttackIndicator();
		attack.camera = uiCamera;
		add( attack );

		log = new GameLog();
		log.camera = uiCamera;
		log.newLine();
		add( log );

		if (uiSize > 0){
			bringToFront(status);
		}

		toolbar = new Toolbar();
		toolbar.camera = uiCamera;
		add( toolbar );

		if (uiSize == 2) {
			inventory = new InventoryPane();
			inventory.camera = uiCamera;
			inventory.setPos(uiCamera.width - inventory.width() - insets.right, uiCamera.height - inventory.height() - insets.bottom);
			add(inventory);

			toolbar.setRect( insets.left, uiCamera.height - toolbar.height() - inventory.height() - insets.bottom, uiCamera.width - insets.right, toolbar.height() );
		} else {
			toolbar.setRect( insets.left, uiCamera.height - toolbar.height() - insets.bottom, uiCamera.width - insets.right, toolbar.height() );
		}
	}

	private void createStatus( RectF insets, int uiSize, float screentop, float heroPaneExtraWidth, int hpBarMaxWidth,
							float[] buffBarRowLimits, float[] buffBarRowAdjusts ) {
		status = new StatusPane( VDSettings.interfaceSize() > 0 );
		status.camera = uiCamera;
		StatusPane.heroPaneExtraWidth = heroPaneExtraWidth;
		StatusPane.hpBarMaxWidth = hpBarMaxWidth;
		StatusPane.buffBarRowMaxWidths = buffBarRowLimits;
		StatusPane.buffBarRowAdjusts = buffBarRowAdjusts;
		status.setRect(insets.left, uiSize > 0 ? uiCamera.height-39-insets.bottom : screentop, uiCamera.width - insets.left - insets.right, 0 );
		add(status);
	}

	private void createBossBar( float screentop, float[] buffBarRowLimits, float[] buffBarRowAdjusts ) {
		boss = new BossHealthBar();
		boss.camera = uiCamera;
		boss.setPos( (uiCamera.width - boss.width())/2, screentop + (landscape() ? 7 : 26));
		if (buffBarRowLimits[2] != 0){
			//if we potentially have a 3rd buff bar row, lower by 7px
			boss.setPos(boss.left(), boss.top() + 7);
		} else if (buffBarRowAdjusts[2] != 0){
			//
			boss.setPos(boss.left(), boss.top() + buffBarRowAdjusts[2]);
		}
		add(boss);
	}

	private void createReplayHud( RectF insets ) {
		float width = uiCamera.width - insets.left - insets.right;

		ReplayBar bar = new ReplayBar();
		bar.camera = uiCamera;
		bar.setRect( insets.left, uiCamera.height - bar.height() - insets.bottom - 1, width, bar.height() );
		add( bar );

		//큰 화면 배치에서는 상태창이 아래에 있다
		if (VDSettings.interfaceSize() > 0) status.setPos( status.left(), bar.top() - 2 - 39 );

		log = new GameLog();
		log.camera = uiCamera;
		log.setRect( insets.left, (VDSettings.interfaceSize() > 0 ? status.top() : bar.top()) - 2, width, 0 );
		add( log );
	}

	private void createGhostHud( RectF insets ) {
		float width = uiCamera.width - insets.left - insets.right;

		GhostBar bar = ghostBar = new GhostBar();
		bar.camera = uiCamera;
		bar.setRect( insets.left, uiCamera.height - bar.height() - insets.bottom - 1, width, bar.height() );
		add( bar );

		log = new GameLog();
		log.camera = uiCamera;
		log.setRect( insets.left, bar.top() - 2, width, 0 );
		add( log );
	}

	private static Group decoration( Supplier<Group> source ) {
		if (!VanishedDungeon.plainVisuals) return source.get();
		try {
			Group group = source.get();
			group.active = group.visible = false;
			return group;
		} catch (Exception e) {
			VanishedDungeon.reportException( e );
			return new Group();
		}
	}

	public void destroy() {
		
		//tell the actor thread to finish, then wait for it to complete any actions it may be doing.
		if (!waitForActorThread( 4500, true )){
			Throwable t = new Throwable();
			t.setStackTrace(actorThread.getStackTrace());
			throw new RuntimeException("timeout waiting for actor thread! ", t);
		}

		Emitter.freezeEmitters = false;
		
		scene = null;
		Badges.saveGlobal();
		Journal.saveGlobal();
		
		super.destroy();
	}
	
	public static void endActorThread(){
		if (actorThread != null && actorThread.isAlive()){
			Actor.keepActorThreadAlive = false;
			actorThread.interrupt();
		}
	}

	public boolean waitForActorThread(int msToWait, boolean interrupt){
		if (actorThread == null || !actorThread.isAlive()) {
			return true;
		}
		synchronized (actorThread) {
			if (interrupt) actorThread.interrupt();
			try {
				actorThread.wait(msToWait);
			} catch (InterruptedException e) {
				VanishedDungeon.reportException(e);
			}
			return !Actor.processing();
		}
	}
	
	@Override
	public synchronized void onPause() {
		if (!Dungeon.hero.ready) waitForActorThread(500, false);
		Dungeon.trySaveAll();
		Badges.saveGlobal();
		Journal.saveGlobal();
		Extras.onLeaveGame();
	}

	private static Thread actorThread;
	
	//sometimes UI changes can be prompted by the actor thread.
	// We queue any removed element destruction, rather than destroying them in the actor thread.
	private ArrayList<Gizmo> toDestroy = new ArrayList<>();

	//the actor thread processes at a maximum of 60 times a second
	//this caps the speed of resting for higher refresh rate displays
	private float notifyDelay = 1/60f;

	public static boolean updateItemDisplays = false;

	public static boolean tagDisappeared = false;
	public static boolean updateTags = false;

	private static float waterOfs = 0;

	private boolean firstFrame;

	@Override
	public synchronized void update() {
		lastOffset = null;

		if (updateItemDisplays){
			updateItemDisplays = false;
			if (toolbar != null) QuickSlotButton.refresh();
			InventoryPane.refresh();
		}

		if (Dungeon.hero == null || scene == null) {
			return;
		}

		super.update();
		GhostMode.update();
		ReplayStage.update();
		warnFailedSave();

		if (firstFrame) {
			firstFrame = false;
			CrashLog.stage( "first frame" );
		}
		if (Dungeon.hero.ready || !Dungeon.hero.isAlive()) CrashLog.continueFinished();

		if (notifyDelay > 0) notifyDelay -= Game.elapsed;

		if (!Emitter.freezeEmitters) {
			waterOfs -= 5 * Game.elapsed;
			water.offsetTo( 0, waterOfs );
			waterOfs = water.offsetY(); //re-assign to account for auto adjust
		}
		float waterY = waterOfs + Dungeon.level.waterDrift();
		water.offsetTo( 0, waterY );
		if (waterVeil != null) waterVeil.offsetTo( 0, waterY );
		if (otherWaterVeil != null) otherWaterVeil.offsetTo( waterY );
		if (realWater != null) realWater.offsetTo( waterY );

		if (!Actor.processing() && Dungeon.hero.isAlive() && !ReplayStage.active()) {
			if (actorThread == null || !actorThread.isAlive()) {
				
				actorThread = new Thread() {
					@Override
					public void run() {
						Actor.process();
					}
				};

				//if cpu cores are limited, game should prefer drawing the current frame
				if (Runtime.getRuntime().availableProcessors() == 1) {
					actorThread.setPriority(Thread.NORM_PRIORITY - 1);
				}
				actorThread.setName("SHPD Actor Thread");
				Thread.currentThread().setName("SHPD Render Thread");
				Actor.keepActorThreadAlive = true;
				actorThread.start();
			} else if (notifyDelay <= 0f) {
				notifyDelay += 1/60f;
				synchronized (actorThread) {
					actorThread.notify();
				}
			}
		}

		if (Dungeon.hero.ready && Dungeon.hero.paralysed == 0 && !ReplayStage.active()) {
			log.newLine();
		}

		if (toolbar == null) {
			//유령에게는 표식 단추가 없다
		} else if (updateTags){
			tagAttack = attack.active;
			tagLoot = loot.visible;
			tagAction = action.visible;
			tagResume = resume.visible;

			layoutTags();

		} else if (tagAttack != attack.active ||
				tagLoot != loot.visible ||
				tagAction != action.visible ||
				tagResume != resume.visible) {

			boolean tagAppearing = (attack.active && !tagAttack) ||
									(loot.visible && !tagLoot) ||
									(action.visible && !tagAction) ||
									(resume.visible && !tagResume);

			tagAttack = attack.active;
			tagLoot = loot.visible;
			tagAction = action.visible;
			tagResume = resume.visible;

			//if a new tag appears, re-layout tags immediately
			//otherwise, wait until the hero acts, so as to not suddenly change their position
			if (tagAppearing)   layoutTags();
			else                tagDisappeared = true;

		}

		cellSelector.enable(Dungeon.hero.ready && !ReplayStage.active());

		if (!toDestroy.isEmpty()) {
			for (Gizmo g : toDestroy) {
				g.destroy();
			}
			toDestroy.clear();
		}
	}

	private static Point lastOffset = null;

	@Override
	public synchronized Gizmo erase (Gizmo g) {
		Gizmo result = super.erase(g);
		if (result instanceof Window){
			lastOffset = ((Window) result).getOffset();
		}
		return result;
	}

	private boolean tagAttack    = false;
	private boolean tagLoot      = false;
	private boolean tagAction    = false;
	private boolean tagResume    = false;

	public static void layoutTags() {

		updateTags = false;

		if (scene == null || scene.toolbar == null) return;

		//move the camera center up a bit if we're on full UI and it is taking up lots of space
		if (scene.inventory != null && scene.inventory.visible
				&& (uiCamera.width < 460 && uiCamera.height < 300)){
			Camera.main.setCenterOffset(0, Math.min(300-uiCamera.height, 460-uiCamera.width) / Camera.main.zoom);
		} else {
			Camera.main.setCenterOffset(0, 0);
		}
		//Camera.main.panTo(Dungeon.hero.sprite.center(), 5f);

		//adjust spacing for elements based on display cutouts
		// We use ALL here as some elements can be a fair but up the side of the screen
		RectF insets = Game.platform.getSafeInsets( PlatformSupport.INSET_ALL );
		insets = insets.scale(1f / uiCamera.zoom);

		boolean tagsOnLeft = VDSettings.flipTags();
		float tagWidth = Tag.SIZE + (tagsOnLeft ? insets.left : insets.right);
		float tagLeft = tagsOnLeft ? 0 : uiCamera.width - tagWidth;

		float y = VDSettings.interfaceSize() == 0 ? scene.toolbar.top()-2 : scene.status.top()-2;
		if (VDSettings.interfaceSize() == 0){
			if (tagsOnLeft) {
				scene.log.setRect(tagWidth, y, uiCamera.width - tagWidth - insets.right, 0);
			} else {
				scene.log.setRect(insets.left, y, uiCamera.width - tagWidth - insets.left, 0);
			}
		} else {
			if (tagsOnLeft) {
				scene.log.setRect(tagWidth, y, 160 - tagWidth, 0);
			} else {
				scene.log.setRect(insets.left, y, 160 - insets.left, 0);
			}
		}

		float pos = scene.toolbar.top();
		if (tagsOnLeft && VDSettings.interfaceSize() > 0){
			pos = scene.status.top();
		}

		if (scene.tagAttack){
			scene.attack.setRect( tagLeft, pos - Tag.SIZE, tagWidth, Tag.SIZE );
			scene.attack.flip(tagsOnLeft);
			pos = scene.attack.top();
		}

		if (scene.tagLoot) {
			scene.loot.setRect( tagLeft, pos - Tag.SIZE, tagWidth, Tag.SIZE );
			scene.loot.flip(tagsOnLeft);
			pos = scene.loot.top();
		}

		if (scene.tagAction) {
			scene.action.setRect( tagLeft, pos - Tag.SIZE, tagWidth, Tag.SIZE );
			scene.action.flip(tagsOnLeft);
			pos = scene.action.top();
		}

		if (scene.tagResume) {
			scene.resume.setRect( tagLeft, pos - Tag.SIZE, tagWidth, Tag.SIZE );
			scene.resume.flip(tagsOnLeft);
		}
	}
	
	@Override
	protected void onBackPressed() {
		if (ReplayStage.active()) {
			ReplayStage.leave();
		} else if (!gameOverMenu.isEmpty() && GhostMode.active()) {
			toggleGameOverMenu();
		} else if (!cancel()) {
			add( new WndGame() );
		}
	}

	public void addCustomTile( CustomTilemap visual){
		if (visual.inCarpetLayer()) {
			carpets.rebuild();
			if (underwater != null) underwater.rebuildCarpets();
			return;
		}
		Tilemap t = visual.create();
		(visual.overCarpets() ? customOverCarpets : customTiles).add( t );
		customTilemaps.add( t );
		if (underwater != null) {
			Tilemap sub = underwater.addArt( visual );
			if (sub != null) customTilemaps.add( sub );
		}
	}

	public void addCustomTerrain( CustomTilemap visual){
		Tilemap t = visual.create();
		customTerrain.add( t );
		customTilemaps.add( t );
	}

	public void addCustomWall( CustomTilemap visual){
		Tilemap t = visual.create();
		customWalls.add( t );
		standingTops.add( t );
		customTilemaps.add( t );
	}

	private void addHeapSprite( Heap heap ) {
		ItemSprite sprite = heap.sprite = (ItemSprite)heaps.recycle( ItemSprite.class );
		sprite.revive();
		sprite.link( heap );
		heaps.add( sprite );
	}
	
	private void addDiscardedSprite( Heap heap ) {
		heap.sprite = (DiscardedItemSprite)heaps.recycle( DiscardedItemSprite.class );
		heap.sprite.revive();
		heap.sprite.link( heap );
		heaps.add( heap.sprite );
	}
	
	private void addBlobSprite( final Blob gas ) {
		if (gas.emitter == null) {
			(gas.underfoot() ? floorEmitters : gases).add( new BlobEmitter( gas ) );
			//책장처럼 벽으로 서 있는 것이 타는 불은 벽 앞에 보여야 한다
			if (wallFires != null && gas instanceof Fire && !gas.underfoot()) wallFires.add( new BlobEmitter( gas, true ) );
		}
	}
	
	private synchronized void addMobSprite( Mob mob ) {
		CharSprite sprite = mob.sprite();
		sprite.visible = sprite.visibleOutOfFFOV || mob.visibleToHero();
		mobs.add( sprite );
		sprite.link( mob );
		sortMobSprites();
	}

	public static MobSprite addCorpseBody( Class<? extends MobSprite> sprite, int cell ) {
		if (scene == null) return null;
		MobSprite body;
		synchronized (scene) {
			body = Reflection.newInstance( sprite );
			scene.mobs.add( body.lieOn( cell ) );
		}
		sortMobSprites();
		return body;
	}

	public static void addBurstingBody( Mob mob, int cell ) {
		if (scene == null) return;
		synchronized (scene) {
			BurstingSprite body = (BurstingSprite) mob.sprite();
			mob.sprite = body;
			scene.mobs.add( body );
			body.linkVisuals( mob );
			body.place( cell );
			body.prime( cell );
		}
	}

	//ensures that mob sprites are drawn from top to bottom, in case of overlap
	public static void sortMobSprites(){
		if (scene != null){
			synchronized (scene) {
				scene.mobs.sort(new Comparator() {
					@Override
					public int compare(Object a, Object b) {
						boolean aLying = a instanceof MobSprite && ((MobSprite) a).lying();
						boolean bLying = b instanceof MobSprite && ((MobSprite) b).lying();
						//벤 자국과 기습 표시는 유닛의 아래 끝보다 높이 있어도 유닛 앞에 그림
						boolean aMark = a instanceof Wound || a instanceof Surprise;
						boolean bMark = b instanceof Wound || b instanceof Surprise;
						if (aMark != bMark && a instanceof Visual && b instanceof Visual) return aMark ? 1 : -1;
						//elements that aren't visual go to the end of the list
						if (aLying != bLying && a instanceof Visual && b instanceof Visual) {
							return aLying ? -1 : 1;
						} else if (a instanceof Visual && b instanceof Visual) {
							return (int) Math.signum((((Visual) a).y + ((Visual) a).height())
									- (((Visual) b).y + ((Visual) b).height()));
						} else if (a instanceof Visual){
							return -1;
						} else if (b instanceof Visual){
							return 1;
						} else {
							return 0;
						}
					}
				});
			}
		}
	}
	
	private synchronized void prompt( String text ) {
		
		if (prompt != null) {
			prompt.killAndErase();
			toDestroy.add(prompt);
			prompt = null;
			trajectoryBar = null;
		}
		TrajectoryPreview.clearPreview();

		if (text != null) {
			trajectoryBar = TrajectoryPreview.supports( cellSelector.listener ) ? new TrajectoryPreview( cellSelector.listener ) : null;
			prompt = new Toast( text, trajectoryBar ) {
				@Override
				protected void onClose() {
					cancel();
				}
			};
			prompt.camera = uiCamera;
			prompt.maxWidth( uiCamera.width - 4 );
			//여러 줄이 되면 위로 늘어나게 아래 끝을 맞춘다
			prompt.setPos( (uiCamera.width - prompt.width()) / 2, uiCamera.height - PROMPT_BOTTOM - prompt.height() );

			if (inventory != null && inventory.visible && prompt.right() > inventory.left() - 10){
				prompt.setPos(inventory.left() - prompt.width() - 10, prompt.top());
			}

			add( prompt );
		}
	}

	public static void refreshTrajectoryBar() {
		if (scene != null && scene.trajectoryBar != null) scene.trajectoryBar.refresh();
	}
	
	private void showBanner( Banner banner ) {
		banner.camera = uiCamera;

		float offset = Camera.main.centerOffset.y;
		banner.x = align( uiCamera, (uiCamera.width - banner.width) / 2 );
		banner.y = align( uiCamera, (uiCamera.height - banner.height) / 2 - 32 - offset );

		addToFront( banner );
	}
	
	// -------------------------------------------------------
	
	public static void add( Blob gas ) {
		Actor.add( gas );
		if (scene != null) {
			scene.addBlobSprite( gas );
		}
	}
	
	public static void add( Heap heap ) {
		if (scene != null) {
			//heaps that aren't added as part of levelgen don't count for exploration bonus
			heap.autoExplored = true;
			scene.addHeapSprite( heap );
		}
	}
	
	public static void discard( Heap heap ) {
		if (scene != null) {
			scene.addDiscardedSprite( heap );
		}
	}
	
	public static void add( Mob mob ) {
		add( mob, 0);
	}

	//액터 목록에 넣지 않고 그림만 세운다. 화면이 없으면 false
	public static boolean showMob( Mob mob ) {
		if (scene == null) return false;
		scene.addMobSprite( mob );
		return true;
	}

	public static void showHeap( Heap heap ) {
		if (scene != null) scene.addHeapSprite( heap );
	}

	public static void showBlob( Blob blob ) {
		if (scene != null) scene.addBlobSprite( blob );
	}

	public static void bolt( int type, PointF from, PointF to ) {
		if (scene != null) ((MagicMissile) scene.effects.recycle( MagicMissile.class )).reset( type, from, to, null );
	}

	public static void missile( PointF from, PointF to, Item item ) {
		if (scene != null) ((MissileSprite) scene.effects.recycle( MissileSprite.class )).reset( from.clone(), to.clone(), item, null );
	}

	public static void spinning( Class<? extends SpinningMissileSprite> type, PointF from, PointF to ) {
		if (scene != null) type.cast( scene.effects.recycle( type ) ).reset( from.clone(), to.clone(), null );
	}

	public static void effectGroup( Group effect ) {
		if (scene != null) scene.effects.add( effect );
	}

	public static void addSprite( Mob mob ) {
		scene.addMobSprite( mob );
	}
	
	public static void add( Mob mob, float delay ) {
		Dungeon.level.mobs.add( mob );
		//mobs added on partial turns wait until next full turn to act
		delay = (float)Math.ceil(Actor.now() + delay) - Actor.now();
		if (scene != null) {
			scene.addMobSprite(mob);
			Actor.addDelayed(mob, delay);
			mob.spendToWhole();
		}
	}
	
	public static void add( EmoIcon icon ) {
		scene.emoicons.add( icon );
	}
	
	public static void add( CharHealthIndicator indicator ){
		if (scene != null) scene.healthIndicators.add(indicator);
	}
	
	public static void add( CustomTilemap t, boolean wall ){
		if (scene == null) return;
		if (wall){
			scene.addCustomWall(t);
		} else {
			scene.addCustomTile(t);
		}
	}
	
	public static TerrainFeaturesTilemap.Layers terrainFeatures() {
		return scene == null ? null : scene.terrainFeatures;
	}

	public static RaisedTerrainTilemap raisedTerrain() {
		return scene == null ? null : scene.raisedTerrain;
	}

	public static Group terrain() {
		return scene == null ? null : scene.terrain;
	}

	//없으면 walls()가 장애물 윗부분까지 그린다
	public static DungeonWallsTilemap obstacleTops() {
		return scene == null ? null : scene.obstacleTops;
	}

	public static DungeonWallsTilemap walls() {
		return scene == null ? null : scene.walls;
	}

	public static void effect( Visual effect ) {
		if (scene != null) scene.effects.add( effect );
	}

	//캐릭터 그림을 효과 층 맨 위로 올림. 되돌릴 때는 returnToMobs
	public static void liftOverEffects( CharSprite sprite ) {
		if (scene != null) scene.effects.addToFront( sprite );
	}

	public static void returnToMobs( CharSprite sprite ) {
		if (scene == null || sprite.parent != scene.effects) return;
		scene.mobs.add( sprite );
		sortMobSprites();
	}

	public static void effectOverFog( Gizmo effect ) {
		if (scene != null) scene.overFogEffects.add( effect );
	}

	public static CheckedCell checkedCell( int pos, int source ){
		if (scene != null) {
			CheckedCell check = (CheckedCell) scene.checkedCells.recycle(CheckedCell.class);
			check.reset(pos, source);
			return check;
		} else {
			return null;
		}
	}

	//불러오면 취소되는 시전의 예고 칸
	public static void castTargetedCell(int pos, float delay){
		castTargetedCell(pos, delay, TargetedCell.DANGER);
	}

	public static void castTargetedCell(int pos, float delay, int color){
		TargetedCell cell = targetedCell(pos, delay, color);
		if (cell != null) cell.endsOnLoad = true;
	}

	public static TargetedCell targetedCell(int pos, float delay){
		return targetedCell(pos, delay, TargetedCell.DANGER);
	}

	public static TargetedCell targetedCell(int pos, float delay, int color){
		if (scene != null) {
			//영웅의 차례가 오기 전에 끝나는 짧은 예고는 장면에 남지 않으므로 뜨는 때도 적는다
			Replay.effect( () -> targetedCell( pos, delay, color ) );
			TargetedCell cell;
			synchronized (TargetedCell.cells) {
				if (TargetedCell.cells.containsKey(pos)) {
					cell = TargetedCell.cells.get(pos);
					cell.reset(pos, Actor.now()+delay, color);
					return cell;
				}
			}
			cell = (TargetedCell) scene.targetedCells.recycle(TargetedCell.class);
			cell.reset(pos, Actor.now()+delay, color);
			return cell;
		} else {
			return null;
		}
	}
	
	public static Ripple ripple( int pos ) {
		if (scene != null) {
			Ripple ripple = (Ripple) scene.ripples.recycle(Ripple.class);
			ripple.reset(pos);
			return ripple;
		} else {
			return null;
		}
	}
	
	public static synchronized SpellSprite spellSprite() {
		if (scene == null) return null;
		return (SpellSprite)scene.spells.recycle( SpellSprite.class );
	}
	
	//한 번 뿌리고 끝나는 입자만 기록한다. 계속 나는 것은 상태 이상처럼 그 주인이 다시 만든다
	public static class Sparks extends Emitter {

		protected Emitter another() {
			return emitter();
		}

		@Override
		public void startDelayed( Factory factory, float interval, int quantity, float delay ) {
			super.startDelayed( factory, interval, quantity, delay );
			if (quantity <= 0) return;
			float left = target == null ? x : fillTarget ? target.x : target.x + x;
			float top = target == null ? y : fillTarget ? target.y : target.y + y;
			float w = target != null && fillTarget ? target.width() : width;
			float h = target != null && fillTarget ? target.height() : height;
			Replay.spark( () -> {
				Emitter emitter = another();
				if (emitter == null) return;
				emitter.pos( left, top, w, h );
				emitter.start( factory, interval, quantity );
			} );
		}
	}

	public static class FloorSparks extends Sparks {
		@Override
		protected Emitter another() {
			return floorEmitter();
		}
	}

	public static synchronized Emitter emitter() {
		if (scene != null) {
			Emitter emitter = (Emitter)scene.emitters.recycle( Sparks.class );
			emitter.revive();
			return emitter;
		} else {
			return null;
		}
	}

	public static class WallSparks extends Sparks {
		@Override
		protected Emitter another() {
			return emitter( true );
		}
	}

	public static boolean inWall( int cell ) {
		return cell >= 0 && cell < Dungeon.level.length() && DungeonTileSheet.wallStitcheable( Dungeon.level.map[cell] );
	}

	public static Emitter emitterAt( int cell ) {
		return emitter( inWall( cell ) );
	}

	private static synchronized Emitter emitter( boolean onWall ) {
		if (!onWall || scene == null || scene.wallEmitters == null) return emitter();
		Emitter emitter = (Emitter) scene.wallEmitters.recycle( WallSparks.class );
		emitter.revive();
		return emitter;
	}

	public static synchronized Emitter floorEmitter() {
		if (scene != null) {
			Emitter emitter = (Emitter)scene.floorEmitters.recycle( FloorSparks.class );
			emitter.revive();
			return emitter;
		} else {
			return null;
		}
	}
	
	public static FloatingText status() {
		return scene != null ? (FloatingText)scene.statuses.recycle( FloatingText.class ) : null;
	}
	
	public static void pickUp( Item item, int pos ) {
		if (scene != null && scene.toolbar != null) scene.toolbar.pickup( item, pos );
	}

	public static void pickUpJournal( Item item, int pos ) {
		if (scene != null && scene.menu != null) scene.menu.pickup( item, pos );
	}

	private static void warnFailedSave() {
		if (!Dungeon.saveFailed) return;
		Dungeon.saveFailed = false;
		GLog.w( GLog.DUNGEON, Messages.get( GameScene.class, "save_failed" ) );
	}

	//층에 들어서는 처리는 이 화면이 만들어지기 전에 돌아서, 모아 두었다가 내려왔다는 메시지 다음에 보여 줌
	private static final ArrayList<String> arrivalNotes = new ArrayList<>();
	private static final ArrayList<Callback> arrivalEffects = new ArrayList<>();
	//화면이 어둠에서 밝아지는 동안 연출이 묻히지 않게 조금 늦게 띄운다
	private static final float ARRIVAL_EFFECT_DELAY = 0.5f;

	public static void noteOnArrival( String text ) {
		arrivalNotes.add( text );
	}

	public static void forgetArrival() {
		arrivalNotes.clear();
		arrivalEffects.clear();
	}

	public static void effectOnArrival( Callback effect ) {
		arrivalEffects.add( effect );
	}

	public static void flashForDocument( Document doc, String page ){
		if (scene != null) {
			if (doc == Document.ADVENTURERS_GUIDE){
				if (!page.equals(Document.GUIDE_INTRO)) {
					if (VDSettings.interfaceSize() == 0) {
						GLog.p(GLog.ITEM, Messages.get(Guidebook.class, "hint_mobile"));
					} else {
						GLog.p(GLog.ITEM, Messages.get(Guidebook.class, "hint_desktop", KeyBindings.getKeyName(KeyBindings.getFirstKeyForAction(VDAction.JOURNAL, ControllerHandler.isControllerConnected()))));
					}
				}
				Dungeon.hero.sprite.showStatus(CharSprite.POSITIVE, Messages.get(Guidebook.class, "hint_status"));
			}
			scene.menu.flashForPage( doc, page );
		}
	}

	public static void updateKeyDisplay(){
		if (scene != null && scene.menu != null) scene.menu.updateKeys();
	}

	public static void showlevelUpStars(){
		if (scene != null && scene.status != null) scene.status.showStarParticles();
	}

	public static void updateAvatar(){
		if (scene != null && scene.status != null) scene.status.updateAvatar();
	}

	public static void resetMap() {
		if (scene != null) {
			scene.tiles.map(Dungeon.level.map, Dungeon.level.width() );
			scene.carpets.rebuild();
			if (scene.underwater != null) scene.underwater.remap();
			scene.fixtures.map(Dungeon.level.map, Dungeon.level.width() );
			scene.visualGrid.map(Dungeon.level.map, Dungeon.level.width() );
			scene.occlusion.map(Dungeon.level.map, Dungeon.level.width() );
			scene.terrainFeatures.map(Dungeon.level.map, Dungeon.level.width() );
			scene.raisedTerrain.map(Dungeon.level.map, Dungeon.level.width() );
			scene.walls.map(Dungeon.level.map, Dungeon.level.width() );
			if (scene.obstacleTops != null) scene.obstacleTops.map(Dungeon.level.map, Dungeon.level.width() );
		}
		updateFog();
	}

	public static int terrainVisual( int cell ) {
		return scene != null && scene.tiles != null ? scene.tiles.visualAt( cell ) : -1;
	}

	public static int wallVisual( int cell ) {
		if (scene == null || scene.walls == null) return -1;
		int top = scene.obstacleTops != null ? scene.obstacleTops.visualAt( cell ) : -1;
		return top != -1 ? top : scene.walls.visualAt( cell );
	}

	//updates the whole map
	public static void updateMap() {
		if (scene != null) {
			scene.tiles.updateMap();
			scene.carpets.updateMap();
			if (scene.underwater != null) scene.underwater.updateMap();
			scene.fixtures.updateMap();
			if (scene.otherWaterVeil != null) scene.otherWaterVeil.updateMap();
			if (scene.realWater != null) scene.realWater.updateMap();
			scene.visualGrid.updateMap();
			scene.occlusion.updateMap();
			scene.terrainFeatures.updateMap();
			scene.raisedTerrain.updateMap();
			scene.walls.updateMap();
			if (scene.obstacleTops != null) scene.obstacleTops.updateMap();
			for (Tilemap cust : scene.customTilemaps){
				cust.updateMap();
			}
			for (int i = 0; i < Dungeon.level.length(); i++){
				Dungeon.level.refreshVisuals( i );
			}
			updateFog();
		}
	}
	
	public static void updateMap( int cell ) {
		if (scene != null) {
			scene.tiles.updateMapCell( cell );
			scene.carpets.updateMapCell( cell );
			if (scene.underwater != null) scene.underwater.updateMapCell( cell );
			scene.fixtures.updateMapCell( cell );
			if (scene.otherWaterVeil != null) scene.otherWaterVeil.updateMap();
			if (scene.realWater != null) scene.realWater.updateMap();
			scene.visualGrid.updateMapCell( cell );
			scene.occlusion.updateMapCell( cell );
			scene.terrainFeatures.updateMapCell( cell );
			scene.raisedTerrain.updateMapCell( cell );
			scene.walls.updateMapCell( cell );
			if (scene.obstacleTops != null) scene.obstacleTops.updateMapCell( cell );
			for (Tilemap cust : scene.customTilemaps){
				cust.updateMapCell( cell );
			}
			//update adjacent cells too
			updateFog( cell, 1 );
			Dungeon.level.refreshVisuals( cell );
		}
	}

	public static void plantSeed( int cell ) {
		if (scene != null) {
			scene.terrainFeatures.growPlant( cell );
		}
	}

	public static void fadeTrap( Trap trap ) {
		if (scene != null) {
			scene.terrainFeatures.fadeTrap( trap );
		}
	}

	public static void discoverTile( int pos, int oldValue ) {
		if (scene != null) {
			scene.tiles.discover( pos, oldValue );
		}
	}
	
	public static void show( Window wnd ) {
		if (scene != null) {
			cancel();

			//If a window is already present (or was just present)
			// then inherit the offset it had
			if (scene.inventory != null && scene.inventory.visible){
				Point offsetToInherit = null;
				for (Gizmo g : scene.members){
					if (g instanceof Window) offsetToInherit = ((Window) g).getOffset();
				}
				if (lastOffset != null) {
					offsetToInherit = lastOffset;
				}
				if (offsetToInherit != null && !offsetToInherit.isZero()) {
					wnd.offset(offsetToInherit);
					wnd.boundOffsetWithMargin(3);
				}
			}

			scene.addToFront(wnd);
		}
	}

	public static boolean showingWindow(){
		if (scene == null) return false;

		for (Gizmo g : scene.members){
			if (g instanceof Window) return true;
		}

		return false;
	}

	public static boolean interfaceBlockingHero(){
		if (scene == null) return false;

		if (showingWindow()) return true;

		if (scene.inventory != null && scene.inventory.isSelecting()){
			return true;
		}

		return false;
	}

	public static boolean invPaneShown(){
		return scene != null && scene.inventory != null && scene.inventory.visible;
	}

	public static void toggleInvPane(){
		if (scene != null && scene.inventory != null){
			if (scene.inventory.visible){
				scene.inventory.visible = scene.inventory.active = invVisible = false;
				scene.toolbar.setPos(scene.toolbar.left(), uiCamera.height-scene.toolbar.height());
			} else {
				scene.inventory.visible = scene.inventory.active = invVisible = true;
				scene.toolbar.setPos(scene.toolbar.left(), scene.inventory.top()-scene.toolbar.height());
			}
			layoutTags();
		}
	}

	public static void centerNextWndOnInvPane(){
		if (scene != null && scene.inventory != null && scene.inventory.visible){
			lastOffset = new Point((int)scene.inventory.centerX() - uiCamera.width/2,
					(int)scene.inventory.centerY() - uiCamera.height/2);
		}
	}

	public static void updateFog(){
		if (scene != null) {
			scene.fog.updateFog();
			scene.wallBlocking.updateMap();
		}
	}

	public static void updateFog(int x, int y, int w, int h){
		if (scene != null) {
			scene.fog.updateFogArea(x, y, w, h);
			scene.wallBlocking.updateArea(x, y, w, h);
		}
	}
	
	public static void updateFog( int cell, int radius ){
		if (scene != null) {
			scene.fog.updateFog( cell, radius );
			scene.wallBlocking.updateArea( cell, radius );
		}
	}
	
	public static void afterObserve() {
		if (scene != null) {
			for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
				if (mob.sprite != null) {
					if (mob instanceof Mimic && mob.state == mob.PASSIVE && ((Mimic) mob).stealthy() && Dungeon.level.visited[mob.pos]){
						//mimics stay visible in fog of war after being first seen
						mob.sprite.visible = true;
					} else {
						mob.sprite.visible = mob.sprite.visibleOutOfFFOV || mob.visibleToHero();
					}
					mob.sprite.dimForCover( Smog.covers( mob ) && !Smog.hides( mob ) );
				}
				if (mob instanceof Ghoul){
					for (Ghoul.GhoulLifeLink link : mob.buffs(Ghoul.GhoulLifeLink.class)){
						link.updateVisibility();
					}
				}
			}
		}
	}

	public static void flash( int color ) {
		flash( color, true);
	}

	public static void flash( int color, boolean lightmode ) {
		if (scene != null) {
			Replay.effect( () -> flash( color, lightmode ) );
			//don't want to do this on the actor thread
			VanishedDungeon.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					//greater than 0 to account for negative values (which have the first bit set to 1)
					if (scene != null) {
						if (color > 0 && color < 0x01000000) {
							scene.fadeIn(0xFF000000 | color, lightmode);
						} else {
							scene.fadeIn(color, lightmode);
						}
					}
				}
			});
		}
	}

	public static void applySpeed() {
		Game.timeScale = ReplayStage.active() ? ReplayStage.speed() : VDSettings.gameSpeed() / 2f;
	}

	public static void gameOver() {
		if (scene == null) return;

		Extras.onRunEnded();

		float fade = 2f;
		Banner gameOver = new Banner( BannerSprites.get( BannerSprites.Type.GAME_OVER ) );
		gameOver.show( 0x000000, fade );
		scene.showBanner( gameOver );

		//영웅 선택 화면은 음악을 새로 틀지 않아, 끊지 않으면 보스 음악이 새 판을 시작할 때까지 이어진다.
		//다 줄기 전에 타이틀로 나가면 거기서 튼 음악까지 끄지 않게 이 화면에 남아 있을 때만 끈다
		Music.INSTANCE.fadeOut( fade, () -> {
			if (Game.scene() instanceof GameScene) Music.INSTANCE.end();
		} );

		//배너 뒤에 추가해서 배너 앞에 그려짐. 배너가 다 나타난 뒤에 떨어짐
		GameOverTomb tomb = new GameOverTomb( gameOver, fade );
		scene.addToFront( tomb );
		scene.addGameOverButtons( tomb, GhostMode::enter );
	}

	/** 유령 모드에서 게임 오버 화면을 다시 띄우거나 치운다 */
	public static void toggleGameOverMenu() {
		if (scene == null) return;
		if (!scene.gameOverMenu.isEmpty()) {
			for (Gizmo g : scene.gameOverMenu) {
				g.killAndErase();
				g.destroy();
			}
			scene.gameOverMenu.clear();
			return;
		}
		Banner gameOver = new Banner( BannerSprites.get( BannerSprites.Type.GAME_OVER ) );
		gameOver.show( 0x000000, 0 );
		scene.showBanner( gameOver );
		GameOverTomb tomb = new GameOverTomb( gameOver, 0 ).laid();
		scene.addToFront( tomb );
		scene.gameOverMenu.add( gameOver );
		scene.gameOverMenu.add( tomb );
		scene.addGameOverButtons( tomb, GameScene::toggleGameOverMenu );
	}

	private void addGameOverButtons( GameOverTomb tomb, Runnable haunt ) {
		//쓰러진 화면을 떠나면 이번 판 기록을 다시 볼 수 없으므로 기록 단추를 바로 둔다
		StyledButton ghost = gameOverButton( tomb, Messages.get(GameScene.class, "ghost_mode"), Icons.get(Icons.GHOST_MODE), haunt );
		StyledButton log = gameOverButton( tomb, Messages.get(WndGame.class, "log"), Icons.get(Icons.JOURNAL), () -> GameScene.show(new WndGameLog()) );
		StyledButton menu = gameOverButton( tomb, Messages.get(WndGame.class, "menu"), Icons.get(Icons.EXIT), () -> Game.switchScene(TitleScene.class) );

		float offset = Camera.main.centerOffset.y;
		//큰 화면 배치에서는 도구 막대가 오른쪽에 있어 가운데 단추와 만나지 않는다
		float lowest = ghostBar != null ? ghostBar.top() : VDSettings.interfaceSize() == 0 ? toolbar.top() : uiCamera.height;
		ArrayList<StyledButton> all = new ArrayList<>( Arrays.asList( ghost, log, menu ) );
		if (Replay.available()) {
			all.add( 0, gameOverButton( tomb, Messages.get(GameScene.class, "replay"), Icons.get(Icons.REPLAY), ReplayStage::enter ) );
		}
		StyledButton[] buttons = all.toArray( new StyledButton[0] );
		float width = 0;
		for (StyledButton b : buttons) width = Math.max( width, b.width() );
		int columns = gameOverColumns( buttons.length, uiCamera.width, uiCamera.height, width, menu.height(), offset, lowest );
		int rows = (buttons.length + columns - 1) / columns;
		float top = align(uiCamera, gameOverButtonsTop( rows, uiCamera.height, menu.height(), offset, lowest ));
		float left = align(uiCamera, (uiCamera.width - columns*width - (columns-1)*GAME_OVER_GAP) / 2);
		for (int i = 0; i < buttons.length; i++) {
			buttons[i].setRect( left + (i % columns)*(width + GAME_OVER_GAP), top + (i / columns)*(menu.height() + GAME_OVER_GAP),
					width, menu.height() );
			addToFront( buttons[i] );
			gameOverMenu.add( buttons[i] );
		}
	}

	private static final int GAME_OVER_GAP = 2;
	private static final float GAME_OVER_BUTTON_FADE = 0.5f;

	private static float gameOverButtonsHeight( int rows, float buttonHeight ) {
		return rows * buttonHeight + (rows - 1) * GAME_OVER_GAP;
	}

	private static float gameOverButtonsMiddle( float screenHeight, float buttonHeight, float offset ) {
		return (screenHeight - buttonHeight) / 2 + 8 - offset;
	}

	//낮은 화면에서 한 줄로 쌓으면 게임 오버 글자를 덮으므로 두 줄로 나눈다
	static int gameOverColumns( int buttons, float screenWidth, float screenHeight, float buttonWidth, float buttonHeight, float offset, float toolbarTop ) {
		boolean fits = gameOverButtonsMiddle( screenHeight, buttonHeight, offset ) + gameOverButtonsHeight( buttons, buttonHeight ) <= toolbarTop;
		return fits || 2*buttonWidth + GAME_OVER_GAP > screenWidth ? 1 : 2;
	}

	//낮은 화면에서는 마지막 단추가 도구 막대에 닿지 않게 올린다
	static float gameOverButtonsTop( int rows, float screenHeight, float buttonHeight, float offset, float toolbarTop ) {
		return Math.min( gameOverButtonsMiddle( screenHeight, buttonHeight, offset ), toolbarTop - gameOverButtonsHeight( rows, buttonHeight ) );
	}

	private static StyledButton gameOverButton( GameOverTomb tomb, String label, Image icon, Runnable action ) {
		StyledButton b = new StyledButton(Chrome.Type.GREY_BUTTON_TR, label, 9){
			@Override
			protected void onClick() {
				action.run();
			}

			private float shown = 0;

			//다 나타나기 전에는 누를 수 없다. 쓰러지며 화면을 누르던 손이 단추를 누르게 된다
			@Override
			public void update() {
				if (tomb.settled()) shown = Math.min( 1, shown + Game.elapsed / GAME_OVER_BUTTON_FADE );
				alpha(shown);
				super.update();
				hotArea.active = shown >= 1;
			}
		};
		b.icon(icon);
		b.alpha(0);
		b.camera = uiCamera;
		b.setSize(Math.max(80, b.reqWidth()), 20);
		return b;
	}
	
	public static void bossSlain() {
		Legacy.onFloorBossSlain();
		if (Dungeon.hero.isAlive()) {
			Banner bossSlain = new Banner( BannerSprites.get( BannerSprites.Type.BOSS_SLAIN ) );
			bossSlain.show( 0xFFFFFF, 0.3f, 2.8f );
			bossSlain.camera = uiCamera;

			//먼저 추가해서 배너 뒤에 그려짐. 땅에 닿을 때 보스 소리를 재생
			scene.addToFront( new BossSlainSword( bossSlain ) );
			scene.showBanner( bossSlain );
		}
	}
	
	public static void handleCell( int cell ) {
		cellSelector.select( cell, PointerEvent.LEFT );
	}
	
	public static void selectCell( CellSelector.Listener listener ) {
		if (cellSelector == null) return;
		if (cellSelector.listener != null && cellSelector.listener != defaultCellListener){
			cellSelector.listener.onSelect(null);
		}
		cellSelector.listener = listener;
		cellSelector.enabled = Dungeon.hero.ready;
		if (scene != null) {
			scene.prompt(listener.prompt());
		}
	}
	
	private static CellSelector.Listener nextListener;
	private static Hero nextChooser;

	//영웅이 하던 행동이 끝날 때마다 고르던 것이 취소되므로, 행동 도중에 새로 고르게 할 때는 그 행동이 끝난 뒤에 고르게 한다
	public static void selectCellWhenReady( CellSelector.Listener listener ) {
		nextListener = listener;
		nextChooser = Dungeon.hero;
	}

	private static void openNextSelection() {
		if (nextListener == null) return;
		if (nextChooser != Dungeon.hero || !nextChooser.isAlive()) {
			nextListener = null;
			nextChooser = null;
		} else if (nextChooser.ready) {
			CellSelector.Listener listener = nextListener;
			nextListener = null;
			nextChooser = null;
			selectCell( listener );
		}
	}

	public static boolean awaitingChoice() {
		return showingWindow() || awaitingCell();
	}

	public static boolean awaitingCell() {
		return cellSelector != null && cellSelector.listener != null && cellSelector.listener != defaultCellListener;
	}

	public static boolean cancelCellSelector() {
		if (cellSelector != null && cellSelector.listener != null && cellSelector.listener != defaultCellListener) {
			cellSelector.resetKeyHold();
			cellSelector.cancel();
			return true;
		} else {
			return false;
		}
	}
	
	public static WndBag selectItem( WndBag.ItemSelector listener ) {
		cancel();

		return scene != null ? openSelection( listener ) : null;
	}

	private static WndBag openSelection( WndBag.ItemSelector listener ) {
		//TODO can the inventory pane work in these cases? bad to fallback to mobile window
		if (scene.inventory != null && scene.inventory.visible && !showingWindow()){
			scene.inventory.setSelector(listener);
			return null;
		} else {
			WndBag wnd = WndBag.getBag( listener );
			show(wnd);
			return wnd;
		}
	}

	//logic for preserving inventory selection windows on scene reset (e.g. via auto-rotate)
	private static WndBag.ItemSelector savedSelector;
	private static CellSelector.Listener savedCellListener;

	@Override
	public synchronized void saveWindows() {
		if (members == null) return;

		super.saveWindows();
		savedCellListener = cellSelector != null && cellSelector.listener != defaultCellListener ? cellSelector.listener : null;
		if (scene != null && scene.inventory != null && scene.inventory.getSelector() != null){
			savedSelector = scene.inventory.getSelector();
		} else {
			for (Gizmo g : members.toArray(new Gizmo[0])){
				if (g instanceof WndBag){
					savedSelector = ((WndBag) g).getSelector();
				//also keeps selector active over inventory scroll cancel and upgrade window
				} else if (g instanceof InventoryScroll.WndConfirmCancel){
					savedSelector = ((InventoryScroll.WndConfirmCancel) g).getItemSelector();
				} else if (g instanceof WndUpgrade){
					savedSelector = ((WndUpgrade) g).getItemSelector();
				}
			}
		}
	}

	@Override
	public synchronized void restoreWindows() {
		super.restoreWindows();
		if (savedSelector != null){
			openSelection(savedSelector);
			savedSelector = null;
		}
		//칸을 고르던 일은 취소로 끝낸다. 알리지 않으면 모르고 써서 이미 가방에서 빠진 소모품만 사라진다
		if (savedCellListener != null){
			CellSelector.Listener listener = savedCellListener;
			savedCellListener = null;
			listener.onSelect(null);
		}
	}

	public static boolean cancel() {
		resetKeyHold();
		if (Dungeon.hero != null && (Dungeon.hero.curAction != null || Dungeon.hero.resting)) {
			
			Dungeon.hero.curAction = null;
			Dungeon.hero.resting = false;
			return true;
			
		} else {
			
			return cancelCellSelector();
			
		}
	}
	
	public static void ready() {
		selectCell( defaultCellListener );
		QuickSlotButton.cancel();
		InventoryPane.cancelTargeting();
		if (scene != null && scene.toolbar != null) scene.toolbar.examining = false;
		if (tagDisappeared) {
			tagDisappeared = false;
			updateTags = true;
		}
		//영웅의 차례는 액터 스레드에서 오고, 안내 글은 화면 스레드에서 만들어야 한다
		if (nextListener != null) Game.runOnRenderThread( GameScene::openNextSelection );
	}
	
	public static void checkKeyHold(){
		if (cellSelector != null && !ReplayStage.active()) cellSelector.processKeyHold();
	}

	public static void resetKeyHold(){
		if (cellSelector != null) cellSelector.resetKeyHold();
	}

	public static void examineCell( Integer cell ) {
		if (cell == null
				|| cell < 0
				|| cell > Dungeon.level.length()
				|| (!Dungeon.level.visited[cell] && !Dungeon.level.mapped[cell])) {
			return;
		}

		ArrayList<Object> objects = getObjectsAtCell(cell);

		if (objects.isEmpty()) {
			if (WndInfoCell.examinable(cell)) GameScene.show(new WndInfoCell(cell));
		} else {
			examineObjects(cell, objects);
		}
	}

	private static Mob coveringMob( int cell ){
		for (Mob m : Dungeon.level.mobs){
			if (m.covers( cell )) return m;
		}
		return null;
	}

	private static ArrayList<Object> getObjectsAtCell( int cell ){
		ArrayList<Object> objects = new ArrayList<>();

		//유령은 다른 것과 한 칸에 겹쳐 서므로 유령 대신 그것을 보여 준다
		if (cell == Dungeon.hero.pos && !GhostMode.active()) {
			objects.add(Dungeon.hero);

		} else {
			Mob mob = (Mob) Actor.findChar(cell);
			if (mob == null) mob = coveringMob( cell );
			if (mob != null && (mob.visibleToHero() || Char.hasProp(mob, Char.Property.OBJECT))) objects.add(mob);
		}

		Heap heap = Dungeon.level.heaps.get(cell);
		if (heap != null && heap.seen) objects.add(heap);

		Plant plant = Dungeon.level.plants.get( cell );
		if (plant != null) objects.add(plant);

		Trap trap = Dungeon.level.groundTrap( cell );
		if (trap != null && trap.visible) objects.add(trap);

		ScatteredTrap lying = ScatteredTrap.at( Dungeon.level, cell );
		if (lying != null && lying.drawn()) objects.add(lying);

		if (MobSprite.bodyVisible(cell)) {
			objects.addAll(Corpse.pileAt(cell));
			for (Blob blob : Dungeon.level.blobs.values()) {
				if (blob.volume > 0) objects.addAll(blob.lyingAll(cell));
			}
		}

		return objects;
	}

	private static ArrayList<String> getObjectNames( ArrayList<Object> objects ){
		ArrayList<String> names = new ArrayList<>();
		for (Object obj : objects){
			String name = objectName(obj);
			if (name != null) names.add(name);
		}
		return names;
	}

	private static String objectName( Object obj ){
		if (obj instanceof Hero)        return ((Hero) obj).name().toUpperCase(Locale.ENGLISH);
		else if (obj instanceof Mob)    return Messages.titleCase( ((Mob)obj).name() );
		else if (obj instanceof Heap)   return Messages.titleCase( ((Heap)obj).title() );
		else if (obj instanceof Plant)  return Messages.titleCase( ((Plant) obj).name() );
		else if (obj instanceof Trap)   return Messages.titleCase( ((Trap) obj).name() );
		else if (obj instanceof Blob.Lying) return Messages.titleCase( ((Blob.Lying) obj).name() );
		return null;
	}

	//겹친 함정도 칸에 그려진 맨 위 함정이 아니라 저마다 제 그림으로 보인다
	private static Image objectImage( Object obj ){
		if (obj instanceof Hero)        return HeroSprite.avatar((Hero) obj);
		else if (obj instanceof Mob)    return ((Mob) obj).sprite();
		else if (obj instanceof Heap)   return new ItemSprite((Heap) obj);
		else if (obj instanceof Plant)  return TerrainFeaturesTilemap.getPlantVisual((Plant) obj);
		else if (obj instanceof Trap)   return TerrainFeaturesTilemap.getTrapVisual((Trap) obj);
		else if (obj instanceof Blob.Lying) return ((Blob.Lying) obj).look();
		return null;
	}

	private static Image objectIcon( Object obj, int cell ){
		Image image = objectImage( obj );
		if (image == null || obj instanceof Heap || image instanceof ItemSprite) return image;
		if (image instanceof CharSprite) return ((CharSprite) image).onCell( cell );
		return WndInfoCell.onCell( cell, image, obj instanceof Hero ? CharSprite.STANDING_RAISE : 0 );
	}

	//유령은 닫힌 상자와 미믹이 품은 것까지 본다. 다른 적이 떨어뜨릴 것은 알려 주지 않는다
	private static Collection<Item> contentsForGhost( Object obj ){
		if (GhostMode.active()) {
			if (obj instanceof Heap && ((Heap) obj).type != Heap.Type.HEAP && ((Heap) obj).type != Heap.Type.FOR_SALE) return ((Heap) obj).items;
			if (obj instanceof Mimic && ((Mimic) obj).items != null) return ((Mimic) obj).items;
		}
		return Collections.emptyList();
	}

	private static void examineObjects( int cell, ArrayList<Object> objects ){
		ArrayList<Image> icons = new ArrayList<>();
		ArrayList<String> names = new ArrayList<>();
		ArrayList<Runnable> opens = new ArrayList<>();
		HashMap<Integer, Blob.Lying> lying = new HashMap<>();

		for (Object obj : objects){
			if (obj instanceof Heap){
				Heap h = (Heap) obj;
				if (h.type == Heap.Type.HEAP){
					for (Item item : h.items){
						icons.add(new ItemSprite(item));
						names.add(Messages.titleCase(item.title()));
						opens.add(() -> GameScene.show(new WndInfoItem(item, WndInfoCell.notes( cell ))));
					}
				} else {
					icons.add(objectImage(h));
					names.add(objectName(h));
					opens.add(() -> GameScene.show(new WndInfoItem(h, WndInfoCell.notes( cell ))));
				}
			} else {
				if (obj instanceof Blob.Lying) lying.put(icons.size(), (Blob.Lying) obj);
				icons.add(objectIcon(obj, cell));
				names.add(objectName(obj));
				opens.add(() -> examineObject(obj, cell));
			}
			for (Item item : contentsForGhost(obj)){
				icons.add(new ItemSprite(item));
				names.add(Messages.titleCase(item.title()));
				opens.add(() -> GameScene.show(new WndInfoItem(item)));
			}
		}

		if (opens.size() == 1){
			opens.get(0).run();
			return;
		}

		int[] turnsLeft = new int[icons.size()];
		int[] turnsMax = new int[icons.size()];
		Arrays.fill(turnsLeft, -1);
		for (int i : lying.keySet()){
			turnsLeft[i] = lying.get(i).turnsLeft();
			turnsMax[i] = lying.get(i).turnsMax();
		}

		GameScene.show(new WndIconChoice(Icons.get(Icons.INFO),
				Messages.get(GameScene.class, "choose_examine"),
				Messages.get(GameScene.class, "multiple_examine"),
				icons.toArray(new Image[0]),
				names.toArray(new String[0]),
				turnsLeft, turnsMax,
				index -> opens.get(index).run()).keepOpen());
	}

	public static void examineObject(Object o, int cell){
		if (o == Dungeon.hero){
			GameScene.show( new WndInfoHero( Dungeon.hero, objectIcon( o, cell ), WndInfoCell.notes( cell ) ) );
		} else if ( o instanceof Mob && ((Mob) o).isActive() ){
			GameScene.show(new WndInfoMob((Mob) o, objectIcon( o, cell ), WndInfoCell.notes( cell )));
			if (o instanceof Snake && !Document.ADVENTURERS_GUIDE.isPageRead(Document.GUIDE_SURPRISE_ATKS)){
				GameScene.flashForDocument(Document.ADVENTURERS_GUIDE, Document.GUIDE_SURPRISE_ATKS);
			}
		} else if ( o instanceof Heap && !((Heap) o).isEmpty() ){
			ArrayList<Object> heapOnly = new ArrayList<>();
			heapOnly.add(o);
			examineObjects(((Heap) o).pos, heapOnly);
		} else if ( o instanceof Plant ){
			GameScene.show( new WndInfoPlant( objectIcon( o, cell ), (Plant) o, WndInfoCell.notes( cell ) ) );
			//plants can be harmful to trample, so let the player ID just by examine
			Bestiary.setSeen(o.getClass());
		} else if ( o instanceof Trap ){
			GameScene.show( new WndInfoTrap( objectIcon( o, cell ), (Trap) o, WndInfoCell.notes( cell ) ));
			//traps are often harmful to trigger, so let the player ID just by examine
			Bestiary.setSeen(o.getClass());
		} else if ( o instanceof Blob.Lying ){
			Blob.Lying lying = (Blob.Lying) o;
			GameScene.show( new WndInfoCell( objectIcon( o, cell ), Messages.titleCase(lying.name()), lying.desc(), WndInfoCell.notes( cell ), lying.turnsBuff() ));
		} else {
			GameScene.show( unknownObjectWindow() );
		}
	}

	
	private static final CellSelector.Listener defaultCellListener = new CellSelector.Listener() {
		@Override
		public void onSelect( Integer cell ) {
			if (Dungeon.hero.handle( cell )) {
				Dungeon.hero.next();
			}
		}

		@Override
		public void onRightClick(Integer cell) {
			if (cell == null
					|| cell < 0
					|| cell > Dungeon.level.length()
					|| (!Dungeon.level.visited[cell] && !Dungeon.level.mapped[cell])) {
				return;
			}

			ArrayList<Object> objects = getObjectsAtCell(cell);
			if (objects.isEmpty() && !WndInfoCell.examinable(cell)) return;
			ArrayList<String> textLines = getObjectNames(objects);

			//determine title and image
			String title = null;
			Image image = null;
			if (objects.isEmpty()) {
				title = WndInfoCell.cellName(cell);
				image = WndInfoCell.cellImage(cell);
			} else if (objects.size() > 1){
				title = Messages.get(GameScene.class, "multiple");
				image = Icons.get(Icons.INFO);
			} else {
				title = textLines.remove(0);
				image = objectImage(objects.get(0));
			}

			//determine first text line
			if (objects.isEmpty() || GhostMode.active()) {
				textLines.add(0, Messages.get(GameScene.class, "go_here"));
			} else if (objects.get(0) instanceof Hero) {
				textLines.add(0, Messages.get(GameScene.class, "cancel"));
			} else if (objects.get(0) instanceof Mob) {
				if (((Mob) objects.get(0)).alignment != Char.Alignment.ENEMY) {
					textLines.add(0, Messages.get(GameScene.class, "interact"));
				} else {
					textLines.add(0, Messages.get(GameScene.class, "attack"));
				}
			} else if (objects.get(0) instanceof Heap) {
				switch (((Heap) objects.get(0)).type) {
					case HEAP:
						textLines.add(0, Messages.get(GameScene.class, "pick_up"));
						break;
					case FOR_SALE:
						textLines.add(0, Messages.get(GameScene.class, "purchase"));
						break;
					default:
						textLines.add(0, Messages.get(GameScene.class, "interact"));
						break;
				}
			} else if (objects.get(0) instanceof Plant || objects.get(0) instanceof ScatteredTrap) {
				textLines.add(0, Messages.get(GameScene.class, "trample"));
			} else if (objects.get(0) instanceof Trap) {
				textLines.add(0, Messages.get(GameScene.class, "interact"));
			} else if (objects.get(0) instanceof Blob.Lying) {
				textLines.add(0, Messages.get(GameScene.class, "go_here"));
			}

			//final text formatting
			if (objects.size() > 1){
				textLines.add(0, "_" + textLines.remove(0) + ":_ " + textLines.get(0));
				for (int i = 1; i < textLines.size(); i++){
					textLines.add(i, "_" + Messages.get(GameScene.class, "examine") + ":_ " + textLines.remove(i));
				}
			} else {
				textLines.add(0, "_" + textLines.remove(0) + "_");
				textLines.add(1, "_" + Messages.get(GameScene.class, "examine") + "_");
			}

			RightClickMenu menu = new RightClickMenu(image,
					title,
					textLines.toArray(new String[0])){
				@Override
				public void onSelect(int index) {
					if (index == 0){
						handleCell(cell);
					} else {
						if (objects.size() == 0){
							GameScene.show(new WndInfoCell(cell));
						} else {
							examineObject(objects.get(index-1), cell);
						}
					}
				}
			};
			menu.openAtPointer(scene);

		}

		@Override
		public String prompt() {
			return null;
		}
	};

	public static Window unknownObjectWindow() {
		return new WndTitledMessage( Icons.get( Icons.BUG ), Messages.get( GameScene.class, "dont_know_title" ),
				Messages.get( GameScene.class, "dont_know" ) );
	}
}
