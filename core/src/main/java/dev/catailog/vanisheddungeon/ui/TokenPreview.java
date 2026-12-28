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

package dev.catailog.vanisheddungeon.ui;

import dev.catailog.vanisheddungeon.Chrome;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.actors.blobs.Foliage;
import dev.catailog.vanisheddungeon.actors.blobs.Freezing;
import dev.catailog.vanisheddungeon.actors.hero.HeroClass;
import dev.catailog.vanisheddungeon.actors.hero.HeroMastery;
import dev.catailog.vanisheddungeon.effects.AscendSign;
import dev.catailog.vanisheddungeon.effects.BlobEmitter;
import dev.catailog.vanisheddungeon.effects.EffectLook;
import dev.catailog.vanisheddungeon.effects.GasPuffs;
import dev.catailog.vanisheddungeon.effects.Lightning;
import dev.catailog.vanisheddungeon.effects.MarkStrip;
import dev.catailog.vanisheddungeon.effects.particles.LeafParticle;
import dev.catailog.vanisheddungeon.effects.particles.SparkParticle;
import dev.catailog.vanisheddungeon.extras.Borders;
import dev.catailog.vanisheddungeon.extras.Extras;
import dev.catailog.vanisheddungeon.items.KingsCrown;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.RegularLevel;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.TitleDungeonMap;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.services.purchases.Purchases;
import dev.catailog.vanisheddungeon.sprites.DM100Sprite;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import dev.catailog.vanisheddungeon.windows.WndEffectLook;
import dev.catailog.vanisheddungeon.windows.WndWindowBorder;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Image;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Supplier;

//훈장이 여는 꾸미기를 게임이 그리는 그대로 미리 보여 준다.
//던전 연출은 던전마다 대표 장면 하나씩을 연출을 켠 작은 지도로 돌려 가며, 창 테두리는 네 테두리로 그린 작은 창으로,
//타이틀 배경은 원정 훈장 아이콘과 같은 던전을 훑어서 보여 준다
public class TokenPreview extends Component {

	//던전 연출 미리보기 지도: 고르기 창의 작은 그림과 같은 3x2칸을 두 배로
	private static final int MAP_W = TitleDungeonMap.THUMB_COLS * DungeonTilemap.SIZE * 2;
	private static final int MAP_H = TitleDungeonMap.THUMB_ROWS * DungeonTilemap.SIZE * 2;
	private static final long THUMB_VARIANCE_SEED = 0;

	private static final int BORDER_H = 20;
	private static final int BORDER_GAP = 3;
	private static final int TITLE_PAN_SPEED = 6;

	//던전 연출의 종류마다 대표 장면 하나
	private enum Scene {
		OBSTACLE( DungeonArea.RESIDENCE, level -> floorRow( level, Terrain.REGION_DECO_ALT, Terrain.EMPTY, Terrain.EMPTY ) ),
		GAS( GasScene::new ),
		GRASS( GrassScene::new ),
		FROST( () -> new BlobScene( new Freezing(), Terrain.EMPTY ) ),
		TORCH( DungeonArea.PRISON, level -> {
			Painter.set( level, 1, 1, Terrain.WALL_DECO );
			floorRow( level, Terrain.EMPTY, Terrain.EMPTY, Terrain.EMPTY );
		} ),
		GARDEN( () -> new BlobScene( new Foliage(), Terrain.GRASS ) ),
		ELECTRIC( ElectricScene::new ),
		CROWN( CrownScene::new ),
		GLASS( DungeonArea.HALLS, level -> {
			Painter.fill( level, 1, 1, TitleDungeonMap.THUMB_COLS, 1, Terrain.WALL_DECO );
			floorRow( level, Terrain.EMPTY, Terrain.EMPTY, Terrain.EMPTY );
		} ),
		MARKS( MarksScene::new );

		private final Supplier<LevelPan> pan;

		Scene( DungeonArea area, Consumer<RegularLevel> paint ) {
			this( () -> new LevelPan( TitleDungeonMap.small( area.levelClass, area.depth,
					TitleDungeonMap.THUMB_COLS, TitleDungeonMap.THUMB_ROWS, level -> {
						Painter.set( level, TitleDungeonMap.THUMB_COLS, 1, Terrain.WALL_DECO );
						paint.accept( level );
					} ), area.depth, THUMB_VARIANCE_SEED, true, 0.5f, 0 ) );
		}

		Scene( Supplier<LevelPan> pan ) {
			this.pan = pan;
		}

		String title() {
			return Messages.get( TokenPreview.class, "scene_" + name().toLowerCase( Locale.ENGLISH ) );
		}
	}

	//하수도 바닥에 깔린 독가스
	private static class GasScene extends LevelPan {

		private final Level level;

		GasScene() {
			this( TitleDungeonMap.small( DungeonArea.SEWERS.levelClass, DungeonArea.SEWERS.depth,
					TitleDungeonMap.THUMB_COLS, TitleDungeonMap.THUMB_ROWS,
					floor -> Painter.fill( floor, 1, 1, TitleDungeonMap.THUMB_COLS, TitleDungeonMap.THUMB_ROWS, Terrain.EMPTY ) ) );
		}

		private GasScene( Level level ) {
			super( level, DungeonArea.SEWERS.depth, THUMB_VARIANCE_SEED, true, 0.5f, 0 );
			this.level = level;
		}

		@Override
		protected void built( LevelView map ) {
			map.air().add( GasPuffs.sample( WndEffectLook.toxicGas( level ), level, GasPuffs.Gas.TOXIC ) );
		}
	}

	//바닥 전체에 깔린 것에서 입자가 나온다
	private static class BlobScene extends LevelPan {

		private final Level level;
		private final Blob blob;
		private final int floor;

		BlobScene( Blob blob, int floor ) {
			this( blob, floor, wide( DungeonArea.SEWERS, floor ) );
		}

		private BlobScene( Blob blob, int floor, Level level ) {
			super( level, DungeonArea.SEWERS.depth, THUMB_VARIANCE_SEED, true, WIDE_ZOOM, 0 );
			this.level = level;
			this.blob = blob;
			this.floor = floor;
		}

		@Override
		protected void built( LevelView map ) {
			blob.cur = new int[level.length()];
			for (int cell = 0; cell < blob.cur.length; cell++) {
				if (level.map[cell] == floor) blob.volume += blob.cur[cell] = 1;
			}
			map.air().add( new BlobEmitter( blob ) );
		}
	}

	//머리 위나 옆이 잘리지 않게 다른 장면보다 넓게 본다
	private static final int WIDE_COLS = 5, WIDE_ROWS = 3;
	private static final float WIDE_ZOOM = 0.75f;
	//맨 아랫줄은 발이 아래쪽 벽에 가려 그 윗줄에 선다
	private static final int STAGE = WIDE_ROWS - 2;

	private static Level wide( DungeonArea area, int floor ) {
		return TitleDungeonMap.small( area.levelClass, area.depth, WIDE_COLS, WIDE_ROWS,
				level -> Painter.fill( level, 1, 2, WIDE_COLS, WIDE_ROWS - 1, floor ) );
	}

	//영웅이 같은 동작을 되풀이한다
	private abstract static class HeroScene extends LevelPan {

		protected final Level level;
		private final float each;

		protected LevelView map;
		protected SettingPreview.HeroLook hero;

		HeroScene( DungeonArea area, int floor, float each ) {
			this( area, wide( area, floor ), each );
		}

		private HeroScene( DungeonArea area, Level level, float each ) {
			super( level, area.depth, THUMB_VARIANCE_SEED, true, WIDE_ZOOM, 0 );
			this.level = level;
			this.each = each;
		}

		@Override
		protected void built( LevelView map ) {
			this.map = map;
			hero = new SettingPreview.HeroLook();
			map.things().add( hero );
			stage();
			restart();
			map.add( new Gizmo() {
				private float time;

				@Override
				public void update() {
					time += Game.elapsed;
					if (time >= each) {
						time -= each;
						restart();
					}
					play( time );
				}
			} );
		}

		protected void stage() {}

		protected void restart() {}

		protected void play( float time ) {}

		protected void centreHero() {
			Camera view = map.camera;
			hero.x = view.scroll.x + (view.width - hero.width()) / 2f;
			hero.y = view.scroll.y + view.height - hero.height() - 5;
		}

		protected void burst( PointF at, float around, Emitter.Factory factory, int quantity ) {
			Emitter emitter = new Emitter();
			emitter.pos( at.x - around, at.y - around, around * 2, around * 2 );
			map.air().add( emitter );
			emitter.burst( factory, quantity );
		}
	}

	//영웅이 높은 풀을 헤치고 지나갈 때마다 풀잎이 날리고 밟힌 풀이 남는다
	private static class GrassScene extends HeroScene {

		private static final float START = -1.5f;
		private static final float STEP = 0.3f;

		private int trampled;

		GrassScene() {
			super( DungeonArea.SEWERS, Terrain.HIGH_GRASS, 3.6f );
		}

		@Override
		protected void stage() {
			hero.show( hero.run );
		}

		@Override
		protected void restart() {
			for (int col = 0; col < trampled; col++) terrain( col, Terrain.HIGH_GRASS );
			trampled = 0;
		}

		@Override
		protected void play( float time ) {
			float col = START + time / STEP;
			hero.standAt( col, STAGE );
			if (trampled < WIDE_COLS && col >= trampled - 0.5f) {
				float half = DungeonTilemap.SIZE / 2f;
				burst( new PointF( (trampled + 1) * DungeonTilemap.SIZE + half, (STAGE + 1) * DungeonTilemap.SIZE + half ), half,
						LeafParticle.LEVEL_SPECIFIC, 4 );
				terrain( trampled++, Terrain.GRASS );
			}
		}

		private void terrain( int col, int terrain ) {
			int cell = 1 + col + (STAGE + 1) * level.width();
			level.map[cell] = terrain;
			map.refresh( cell );
		}
	}

	//DM-100이 영웅을 전기로 쏜다
	private static class ElectricScene extends HeroScene {

		private static final float ZAP = 0.8f;
		private static final int SPARKS = 12;

		private DM100Sprite shooter;
		private boolean zapped;

		ElectricScene() {
			super( DungeonArea.PRISON, Terrain.EMPTY, 2.6f );
		}

		@Override
		protected void stage() {
			hero.standAt( 0, STAGE );
			shooter = new DM100Sprite();
			shooter.flipHorizontal = true;
			shooter.x = 4.5f * DungeonTilemap.SIZE - shooter.width() / 2f;
			shooter.y = hero.y + hero.height() - shooter.height();
			map.things().add( shooter );
		}

		@Override
		protected void restart() {
			zapped = false;
		}

		@Override
		protected void play( float time ) {
			if (time < ZAP || zapped) return;
			zapped = true;
			shooter.fire();
			map.add( new Lightning.Arc( shooter.eye(), hero.center() ) );
			burst( hero.center(), 0, SparkParticle.FACTORY, SPARKS );
		}
	}

	//왕관이 내려와 씌워지고 고른 각성의 문양이 떠오른다
	private static class CrownScene extends HeroScene {

		CrownScene() {
			super( DungeonArea.CITY, Terrain.EMPTY, 3.6f );
		}

		@Override
		protected void stage() {
			centreHero();
		}

		@Override
		protected void restart() {
			HeroClass look = Dungeon.hero != null ? Dungeon.hero.heroClass : HeroClass.WARRIOR;
			for (HeroMastery way : HeroMastery.values()) {
				if (way.parentSubClass() != look.subClasses()[0]) continue;
				map.air().add( new AscendSign( hero, new KingsCrown(), AscendSign.Wear.CROWN, way ) );
				return;
			}
		}
	}

	//영웅 머리 위에 시야의 그림이 되풀이해 떠오른다
	private static class MarksScene extends HeroScene {

		private static final MarkStrip SHOWN = MarkStrip.VISION;

		private Image mark;

		MarksScene() {
			super( DungeonArea.SEWERS, Terrain.EMPTY, 1.8f );
		}

		@Override
		protected void stage() {
			centreHero();
			mark = new Image();
			SHOWN.start( mark );
			mark.x = hero.x + (hero.width() - mark.width) / 2f;
			mark.y = hero.y - mark.height;
			map.add( mark );
		}

		@Override
		protected void play( float time ) {
			mark.alpha( 1 );
			mark.visible = SHOWN.show( mark, time );
		}
	}

	private static void floorRow( Level level, int... terrains ) {
		for (int i = 0; i < terrains.length; i++) Painter.set( level, 1 + i, TitleDungeonMap.THUMB_ROWS, terrains[i] );
	}

	private int scene;
	private StyledButton previous, next;
	private RenderedTextBlock sceneName;

	private ColorBlock edge;
	private LevelPan pan;
	private NinePatch[] borders;
	private RenderedTextBlock[] borderNames;

	//원정 훈장이 보여 주는 던전은 고른 타이틀 배경, 없으면 하수도다.
	//지원 화면을 열 때마다 짓지 않게 앱이 켜져 있는 동안 지은 지도를 둔다
	private static DungeonArea titleDungeon;
	private static Level titleLevel;
	private static long titleVarianceSeed;

	public TokenPreview( int token ) {
		super();

		if (token == Purchases.TOKEN_BORDERS) {
			borders = new NinePatch[Borders.BORDERS];
			borderNames = new RenderedTextBlock[Borders.BORDERS];
			for (int i = 0; i < Borders.BORDERS; i++) {
				borders[i] = Borders.window( i + 1 );
				add( borders[i] );
				borderNames[i] = PixelScene.renderTextBlock( WndWindowBorder.name( i + 1 ), 6 );
				borderNames[i].align( RenderedTextBlock.CENTER_ALIGN );
				add( borderNames[i] );
			}
			return;
		}

		edge = new ColorBlock( 1, 1, 0xFF000000 );
		add( edge );
		if (token == Purchases.TOKEN_EFFECTS) {
			previous = arrow( -1 );
			next = arrow( 1 );
			sceneName = PixelScene.renderTextBlock( 6 );
			add( sceneName );
			show( 0 );
			return;
		} else {
			pan = titlePan( 1f, TITLE_PAN_SPEED );
		}
		if (pan != null) add( pan );
	}

	//효과 버전 설정과 상관없이 새 효과를 보여 준다
	@Override
	public synchronized void update() {
		boolean classic = EffectLook.classic();
		EffectLook.show( false );
		try {
			super.update();
		} finally {
			EffectLook.show( classic );
		}
	}

	private StyledButton arrow( int step ) {
		StyledButton button = new StyledButton( Chrome.Type.BLANK, "" ) {
			@Override
			protected void onClick() {
				show( scene + step );
				TokenPreview.this.layout();
			}
		};
		Image icon = Icons.get( Icons.ARROW_HEAD );
		icon.flipHorizontal = step < 0;
		icon.frame( icon.frame() );
		button.icon( icon );
		add( button );
		return button;
	}

	private void show( int index ) {
		Scene[] scenes = Scene.values();
		scene = Math.floorMod( index, scenes.length );
		if (pan != null) {
			pan.killAndErase();
			pan.destroy();
		}
		pan = scenes[scene].pan.get();
		add( pan );
		sceneName.text( scenes[scene].title() + " " + (scene + 1) + "/" + scenes.length );
	}

	//지도를 지을 수 없으면 null
	public static LevelPan titlePan( float mapPixelsPerUiPixel, float panSpeed ) {
		DungeonArea dungeon = Extras.chosenTitleDungeon();
		if (dungeon == null) dungeon = DungeonArea.SEWERS;
		if (dungeon != titleDungeon) {
			//꾸미기라 시드 없이 짓는다
			titleDungeon = dungeon;
			titleLevel = TitleDungeonMap.create( dungeon.levelClass, dungeon.depth );
			titleVarianceSeed = Random.Long();
		}
		if (titleLevel == null) return null;
		return new LevelPan( titleLevel, dungeon.depth, titleVarianceSeed, false, mapPixelsPerUiPixel, panSpeed );
	}

	@Override
	protected void layout() {
		if (borders != null) {
			float cellW = (width - (Borders.BORDERS - 1) * BORDER_GAP) / Borders.BORDERS;
			float bottom = y;
			for (int i = 0; i < Borders.BORDERS; i++) {
				float cx = x + i * (cellW + BORDER_GAP);
				borders[i].x = cx;
				borders[i].y = y;
				borders[i].size( cellW, BORDER_H );
				PixelScene.align( borders[i] );
				borderNames[i].maxWidth( (int) cellW + BORDER_GAP );
				borderNames[i].setPos( cx + (cellW - borderNames[i].width()) / 2f, y + BORDER_H + 2 );
				PixelScene.align( borderNames[i] );
				bottom = Math.max( bottom, borderNames[i].bottom() );
			}
			height = bottom - y;
			return;
		}

		float left = x + (width - MAP_W) / 2f;
		edge.size( MAP_W + 2, MAP_H + 2 );
		edge.x = left - 1;
		edge.y = y;
		PixelScene.align( edge );
		if (pan != null) pan.setRect( edge.x + 1, edge.y + 1, MAP_W, MAP_H );
		height = MAP_H + 2;
		if (sceneName != null) {
			float side = edge.x - x;
			previous.setRect( x, y, side, height );
			next.setRect( edge.x + edge.width(), y, side, height );
			sceneName.setPos( x + (width - sceneName.width()) / 2f, y + height + 2 );
			PixelScene.align( sceneName );
			height = sceneName.bottom() - y;
		}
	}
}
