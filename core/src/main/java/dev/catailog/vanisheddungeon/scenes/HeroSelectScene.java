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

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.effects.Flare;
import dev.catailog.vanisheddungeon.effects.Speck;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.tweeners.Tweener;
import dev.catailog.vanisheddungeon.Badges;
import dev.catailog.vanisheddungeon.Challenges;
import dev.catailog.vanisheddungeon.Chrome;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.GamesInProgress;
import dev.catailog.vanisheddungeon.Legacy;
import dev.catailog.vanisheddungeon.VDSettings;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.TestMode;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.HeroClass;
import dev.catailog.vanisheddungeon.journal.Journal;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.HeroSprite;
import dev.catailog.vanisheddungeon.ui.ActionIndicator;
import dev.catailog.vanisheddungeon.ui.CheckBox;
import dev.catailog.vanisheddungeon.ui.ExitButton;
import dev.catailog.vanisheddungeon.ui.IconButton;
import dev.catailog.vanisheddungeon.ui.LegacyIconButton;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.OptionSlider;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.ui.StyledButton;
import dev.catailog.vanisheddungeon.ui.TitleBackground;
import dev.catailog.vanisheddungeon.ui.TitleButton;
import dev.catailog.vanisheddungeon.ui.Window;
import dev.catailog.vanisheddungeon.utils.DungeonSeed;
import dev.catailog.vanisheddungeon.windows.ButtonRow;
import dev.catailog.vanisheddungeon.windows.IconTitle;
import dev.catailog.vanisheddungeon.windows.WndChallenges;
import dev.catailog.vanisheddungeon.windows.WndHeroInfo;
import dev.catailog.vanisheddungeon.windows.WndHeroUnlock;
import dev.catailog.vanisheddungeon.windows.WndKeyBindings;
import dev.catailog.vanisheddungeon.windows.PaddedScroll;
import dev.catailog.vanisheddungeon.windows.WndOptions;
import dev.catailog.vanisheddungeon.windows.WndScaffold;
import dev.catailog.vanisheddungeon.windows.WndSeedScan;
import dev.catailog.vanisheddungeon.windows.WndSeedSearch;
import dev.catailog.vanisheddungeon.windows.WndTextInput;
import dev.catailog.vanisheddungeon.windows.WndTitledMessage;
import dev.catailog.vanisheddungeon.windows.WndVictoryCongrats;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.GameMath;
import com.watabou.utils.PlatformSupport;
import com.watabou.utils.Random;
import com.watabou.utils.RectF;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class HeroSelectScene extends PixelScene {

	private IconTitle title;
	private ArrayList<HeroBtn> heroBtns = new ArrayList<>();
	private HeroGrid heroGrid;
	private Image heroArt;
	private Group unlockGlow;
	private RenderedTextBlock heroName;
	private RenderedTextBlock heroDesc;
	private TitleButton startBtn;
	private IconButton infoButton;
	private IconButton btnOptions;
	private IconButton btnLegacy;
	private GameOptions optionsPane;
	private IconButton btnExit;

	private RectF insets;

	private float panelWidth;

	private static final int ROW_HEIGHT = 22;
	private static final int ROW_GAP = 2;
	private static final int STRIP_WIDTH = 23;
	private static final int STRIP_HEIGHT = 24;
	private static final int SMALL_BUTTON = 20;
	private static final int ICON_BUTTON_WIDTH = LegacyIconButton.WIDTH;
	private static final int ART_GAP = 8;

	private static boolean heroWasRandomized = true;
	private static boolean chalWasRandomized = false;

	@Override
	public void create() {
		super.create();

		Dungeon.hero = null;

		Badges.loadGlobal();
		Journal.loadGlobal();

		insets = Game.platform.getSafeInsets(PlatformSupport.INSET_BLK).scale(1f/defaultZoom);

		float w = (Camera.main.width - insets.left - insets.right);
		float h = (Camera.main.height - insets.top - insets.bottom);

		add(new TitleBackground(Camera.main.width, Camera.main.height));

		boolean wide = landscape();
		panelWidth = wide ? GameMath.gate(110, w*0.36f, 150) : 0;
		if (wide){
			ColorBlock panel = new ColorBlock(panelWidth + insets.right, Camera.main.height, 0xFF060810);
			panel.x = Camera.main.width - panel.width();
			panel.am = 0.82f;
			add(panel);
		}

		unlockGlow = new Group();
		add(unlockGlow);
		heroArt = new Image();
		heroArt.visible = false;
		add(heroArt);

		title = new IconTitle(Icons.get(Icons.HERO_SELECT), Messages.get(this, "title"));
		add(title);

		startBtn = new TitleButton(Messages.titleCase(Messages.get(this, "enter")), Icons.get(Icons.ENTER)){
			@Override
			protected void onClick() {
				super.onClick();

				if (GamesInProgress.selectedClass == null) return;

				Dungeon.hero = null;
				Dungeon.daily = Dungeon.dailyReplay = false;
				Dungeon.initSeed();
				ActionIndicator.clearAction();
				InterlevelScene.mode = InterlevelScene.Mode.DESCEND;

				Game.switchScene( InterlevelScene.class );
			}
		};
		add(startBtn);
		startBtn.visible = startBtn.active = false;

		infoButton = new IconButton(Icons.get(Icons.INFO)){
			@Override
			protected void onClick() {
				super.onClick();
				HeroClass cls = GamesInProgress.selectedClass;
				if (cls != null) {
					Window info = new WndHeroInfo(GamesInProgress.selectedClass);
					VanishedDungeon.scene().addToFront(info);
				}
			}

			@Override
			protected String hoverText() {
				return Messages.titleCase(Messages.get(WndKeyBindings.class, "hero_info"));
			}
		};
		infoButton.visible = infoButton.active = false;
		infoButton.setSize(20, 21);
		add(infoButton);

		//펼친 옵션 창이 영웅 이름과 설명 위에 그려지도록 옵션 창보다 먼저 넣는다
		heroName = renderTextBlock(wide ? 10 : 9);
		add(heroName);
		heroDesc = renderTextBlock(6);
		heroDesc.align(RenderedTextBlock.CENTER_ALIGN);
		add(heroDesc);

		Component heroList = new Component();
		for (HeroClass cl : HeroClass.values()){
			HeroBtn button = new HeroBtn(cl);
			heroList.add(button);
			heroBtns.add(button);
		}
		//버튼 뒤에 만들어서, 드래그 스크롤이 버튼보다 먼저 누름을 받게 함
		heroGrid = new HeroGrid(heroList);
		add(heroGrid);

		optionsPane = new GameOptions();
		optionsPane.visible = optionsPane.active = false;
		optionsPane.layout();
		add(optionsPane);

		btnOptions = new IconButton(Icons.get(Icons.PREFS)){
			@Override
			protected void onClick() {
				super.onClick();
				optionsPane.visible = !optionsPane.visible;
				optionsPane.active = !optionsPane.active;
			}

			@Override
			protected void onPointerUp() {
				updateOptionsColor();
			}

			@Override
			protected String hoverText() {
				return Messages.get(HeroSelectScene.class, "options");
			}
		};
		updateOptionsColor();
		btnOptions.visible = false;

		add(btnOptions);

		btnLegacy = new LegacyIconButton();
		btnLegacy.visible = btnLegacy.active = false;
		add(btnLegacy);

		if (!Badges.isUnlocked(Badges.Badge.VICTORY) && !DeviceCompat.isDebug()){
			Dungeon.challenges = 0;
			VDSettings.challenges(0);
			VDSettings.customSeed("");
		}

		if (wide){
			float listWidth = panelWidth - 12;
			float listLeft = insets.left + w - panelWidth + 6;
			float top = insets.top + 18;

			title.setSize(listWidth, 0);
			title.setPos(listLeft + (listWidth - title.reqWidth()) / 2f, insets.top + 10 - title.height() / 2f);
			align(title);

			startBtn.setRect(listLeft, insets.top + h - 6 - ROW_HEIGHT - 2, listWidth, ROW_HEIGHT + 2);

			heroGrid.arrangeList((int)listWidth, startBtn.top() - 6 - top);
			heroGrid.setPos(listLeft, top);
			align(heroGrid);
		} else {
			float stripLeft = insets.left + 6;
			startBtn.setRect(stripLeft, insets.top + h - 6 - ROW_HEIGHT - 2, w - 12, ROW_HEIGHT + 2);

			heroGrid.arrangeStrip(w - 12);
			heroGrid.setPos(insets.left + (w - heroGrid.width()) / 2f, startBtn.top() - ROW_GAP - heroGrid.height());
			align(heroGrid);

			title.visible = false;
		}

		startBtn.centerContent(startBtn.textWidth());

		float extrasY = wide ? insets.top + h - 4 - SMALL_BUTTON : heroGrid.top() - ROW_GAP - SMALL_BUTTON;
		btnOptions.setRect(insets.left + 4, extrasY, ICON_BUTTON_WIDTH, SMALL_BUTTON);
		align(btnOptions);
		optionsPane.setPos(btnOptions.left(), btnOptions.top() - optionsPane.height() - 2);
		align(optionsPane);
		btnOptions.visible = btnOptions.active = true;
		btnLegacy.visible = btnLegacy.active = true;
		btnLegacy.setRect(btnOptions.right(), extrasY, ICON_BUTTON_WIDTH, SMALL_BUTTON);
		align(btnLegacy);

		btnExit = new ExitButton();
		int ofs = PixelScene.landscape() ? 0 : 4;
		btnExit.setPos( Camera.main.width - btnExit.width() - ofs, ofs );
		add( btnExit );

		if (GamesInProgress.selectedClass == null || !GamesInProgress.selectedClass.isUnlocked()){
			for (HeroBtn button : heroBtns){
				if (button.cl.isUnlocked()){
					GamesInProgress.selectedClass = button.cl;
					break;
				}
			}
		}
		if (GamesInProgress.selectedClass != null){
			setSelectedHero(GamesInProgress.selectedClass);
		}
		for (HeroClass cl : HeroClass.values()){
			if (!Legacy.revealHero(cl)) continue;
			setSelectedHero(cl);
			celebrateUnlock();
			break;
		}

		//if (Badges.isUnlocked(Badges.Badge.VICTORY) && !VDSettings.victoryNagged()) {
		//	VDSettings.victoryNagged(true);
		//	add(new WndVictoryCongrats());
		//}

		fadeIn();

	}

	//시드를 적는 사이 화면을 돌렸으면 창을 연 화면이 아니라 지금 화면을 칠해야 한다
	private static void showSeedSetting(){
		if (!(VanishedDungeon.scene() instanceof HeroSelectScene)) return;
		HeroSelectScene scene = (HeroSelectScene) VanishedDungeon.scene();
		scene.optionsPane.colorSeedButton();
		scene.updateOptionsColor();
	}

	private void updateOptionsColor(){
		if (!VDSettings.customSeed().isEmpty()){
			btnOptions.icon().hardlight(1f, 1.5f, 0.67f);
		} else if (VDSettings.challenges() != 0){
			btnOptions.icon().hardlight(2f, 1.33f, 0.5f);
		} else {
			btnOptions.icon().resetColor();
		}
	}

	//어둡던 영웅이 밝아지며 뒤에서 빛줄기가 퍼지고 별이 튄다
	private void celebrateUnlock(){
		Sample.INSTANCE.play(Assets.Sounds.MASTERY);

		float reach = heroArt.height() * 1.1f;
		new Flare(8, reach).color(Window.TITLE_COLOR, true).show(unlockGlow, heroArt.center(), 3f).angularSpeed = 30;

		Emitter stars = new Emitter();
		stars.pos(heroArt.x, heroArt.y, heroArt.width(), heroArt.height());
		add(stars);
		stars.burst(Speck.factory(Speck.STAR), 24);

		add(new Tweener(heroArt, 0.8f){
			@Override
			protected void updateValues( float progress ){
				heroArt.brightness(progress);
			}
		});
	}

	private void setSelectedHero(HeroClass cl){
		GamesInProgress.selectedClass = cl;
		GamesInProgress.randomizedClass = false;

		float w = Camera.main.width - insets.left - insets.right;
		float h = Camera.main.height - insets.top - insets.bottom;
		float stageWidth = w - panelWidth;
		boolean wide = landscape();

		heroName.text(Messages.titleCase(cl.title()));
		heroName.hardlight(Window.TITLE_COLOR);
		heroDesc.text(cl.shortDesc());
		heroDesc.maxWidth((int)Math.min(stageWidth - 24, 220));

		float stageBottom = wide ? insets.top + h - SMALL_BUTTON - 6 : btnOptions.top() - 4;
		float stageTop = insets.top + (wide ? 6 : 8);
		float textHeight = heroName.height() + 3 + heroDesc.height();
		float artScale = GameMath.gate(2, (float)Math.floor((stageBottom - stageTop - textHeight - 6) / HeroSprite.FRAME_HEIGHT), 6);

		heroArt.texture(cl.spritesheet());
		heroArt.frame(HeroSprite.frame(heroArt.texture, HeroSprite.DEFAULT_TIER, 0));
		heroArt.scale.set(artScale);
		heroArt.visible = true;

		float total = heroArt.height() + ART_GAP + textHeight;
		float y = stageTop + Math.max(0, (stageBottom - stageTop - total) / 2f);

		heroArt.x = insets.left + (stageWidth - heroArt.width()) / 2f;
		heroArt.y = y;
		align(heroArt);
		y += heroArt.height() + ART_GAP;

		heroName.setPos(insets.left + (stageWidth - heroName.width() - infoButton.width()) / 2f, y);
		align(heroName);
		infoButton.visible = infoButton.active = true;
		infoButton.setPos(heroName.right(), heroName.top() + (heroName.height() - infoButton.height()) / 2f);
		align(infoButton);
		y += heroName.height() + 3;

		heroDesc.setPos(insets.left + (stageWidth - heroDesc.width()) / 2f, y);
		align(heroDesc);

		startBtn.visible = startBtn.active = true;
		for (HeroBtn button : heroBtns){
			button.selected(button.cl == cl);
		}
		heroGrid.reveal(cl);

		updateOptionsColor();
	}

	@Override
	protected void onBackPressed() {
		if (btnExit.active){
			VanishedDungeon.switchScene(TitleScene.class);
		} else {
			super.onBackPressed();
		}
	}

	public static Image heroIcon( HeroClass cl ){
		Image ic = new Image(cl.spritesheet());
		ic.frame(HeroSprite.frame(ic.texture, HeroSprite.DEFAULT_TIER, 0));
		return ic;
	}

	private class HeroBtn extends TitleButton {

		private HeroClass cl;

		private static final int LOCKED_COLOR = 0x777777;

		HeroBtn ( HeroClass cl ){
			super(landscape() ? Messages.titleCase(cl.title()) : "", heroIcon(cl));
			this.cl = cl;
			if (!cl.isUnlocked()) textColor(LOCKED_COLOR);
		}

		@Override
		public void update() {
			super.update();
			if (cl != GamesInProgress.selectedClass){
				icon().brightness(cl.isUnlocked() ? 0.6f : 0.3f);
			} else {
				icon().brightness(1f);
			}
		}

		@Override
		protected void onClick() {
			super.onClick();

			if( !cl.isUnlocked() ){
				VanishedDungeon.scene().addToFront( new WndHeroUnlock( cl, () -> {
					textColor(Window.WHITE);
					setSelectedHero( cl );
					celebrateUnlock();
				} ) );
			} else if (GamesInProgress.selectedClass == cl) {
				VanishedDungeon.scene().addToFront(new WndHeroInfo(cl));
			} else {
				setSelectedHero(cl);
			}
		}
	}

	private class HeroGrid extends PaddedScroll {

		private static final int BAR_SIZE = 4;
		private static final int BAR_GAP = 1;
		private ColorBlock track;

		HeroGrid( Component buttons ){
			super(buttons);
			horizontal = !landscape();
			track = new ColorBlock(1, 1, 0xFF202020);
			addToBack(track);
		}

		@Override
		public void update() {
			super.update();
			thumb.am = 1f;
			if (horizontal) {
				thumb.y = bottom() - 3;
			} else {
				thumb.x = right() - 3;
			}
		}

		@Override
		protected void layout() {
			super.layout();
			if (track != null){
				track.visible = thumb.visible;
				if (horizontal) {
					track.size(width, BAR_SIZE);
					track.x = x;
					track.y = bottom() - BAR_SIZE;
				} else {
					track.size(BAR_SIZE, height);
					track.x = right() - BAR_SIZE;
					track.y = y;
				}
			}
		}

		void arrangeList( int listWidth, float maxHeight ){
			int count = heroBtns.size();
			int total = count*ROW_HEIGHT + (count-1)*ROW_GAP;
			int btnWidth = total > maxHeight ? listWidth - BAR_SIZE - BAR_GAP : listWidth;
			for (int i = 0; i < count; i++){
				HeroBtn button = heroBtns.get(i);
				button.setRect(0, i*(ROW_HEIGHT + ROW_GAP), btnWidth, ROW_HEIGHT);
				align(button);
			}
			content.setSize(btnWidth, total);
			setSize(listWidth, Math.min(total, (int)maxHeight));
		}

		void arrangeStrip( float maxWidth ){
			int count = heroBtns.size();
			int total = count*STRIP_WIDTH + (count-1)*ROW_GAP;
			for (int i = 0; i < count; i++){
				HeroBtn button = heroBtns.get(i);
				button.setRect(i*(STRIP_WIDTH + ROW_GAP), 0, STRIP_WIDTH, STRIP_HEIGHT);
				align(button);
			}
			content.setSize(total, STRIP_HEIGHT);
			if (total > maxWidth){
				setSize((int)maxWidth, STRIP_HEIGHT + BAR_GAP + BAR_SIZE);
			} else {
				setSize(total, STRIP_HEIGHT);
			}
		}

		void reveal( HeroClass cl ){
			for (HeroBtn button : heroBtns){
				if (button.cl != cl) continue;
				if (horizontal) {
					float scrollX = content.camera.scroll.x;
					if (button.left() < scrollX){
						scrollTo(button.left(), 0);
					} else if (button.right() > scrollX + width){
						scrollTo(button.right() - width, 0);
					}
				} else {
					float scrollY = content.camera.scroll.y;
					if (button.top() < scrollY){
						scrollTo(0, button.top());
					} else if (button.bottom() > scrollY + height){
						scrollTo(0, button.bottom() - height);
					}
				}
			}
		}

	}

	private class GameOptions extends Component {

		private NinePatch bg;

		private ArrayList<StyledButton> buttons;
		private ArrayList<ColorBlock> spacers;

		protected StyledButton challengeButton;
		private StyledButton seedButton;

		private void colorSeedButton() {
			if (VDSettings.customSeed().isEmpty()) seedButton.icon().resetColor();
			else                                   seedButton.icon().hardlight(1f, 1.5f, 0.67f);
		}

		@Override
		protected void createChildren() {

			bg = Chrome.get(Chrome.Type.WINDOW);
			add(bg);

			buttons = new ArrayList<>();
			spacers = new ArrayList<>();

			if (TestMode.ENABLED) {
				StyledButton startDepthButton = new StyledButton(Chrome.Type.BLANK, Messages.get(HeroSelectScene.class, "start_depth"), 6){
					@Override
					protected void onClick() {
						VanishedDungeon.scene().addToFront( new WndTextInput(
								Messages.get(HeroSelectScene.class, "start_depth_title"),
								Messages.get(HeroSelectScene.class, "start_depth_desc"),
								Integer.toString(TestMode.startDepth()),
								3,
								false,
								Messages.get(HeroSelectScene.class, "start_depth_set"),
								Messages.get(HeroSelectScene.class, "start_depth_clear"),
								true){
							@Override
							public void onSelect(boolean positive, String text) {
								if (positive) {
									try {
										TestMode.pickedStartDepth( Math.max(TestMode.lowestDepth(), Integer.parseInt(text.trim())) );
									} catch (NumberFormatException e) {
									}
								} else {
									TestMode.pickedStartDepth( null );
								}
							}
						});
					}
				};
				startDepthButton.leftJustify = true;
				startDepthButton.icon(Icons.get(Icons.WARNING));
				add(startDepthButton);
				buttons.add(startDepthButton);

				StyledButton startLevelButton = new StyledButton(Chrome.Type.BLANK, Messages.get(HeroSelectScene.class, "start_level"), 6){
					@Override
					protected void onClick() {
						VanishedDungeon.scene().addToFront( new WndTextInput(
								Messages.get(HeroSelectScene.class, "start_level_title"),
								Messages.get(HeroSelectScene.class, "start_level_desc"),
								Integer.toString(TestMode.startLevel()),
								2,
								false,
								Messages.get(HeroSelectScene.class, "start_level_set"),
								Messages.get(HeroSelectScene.class, "start_level_clear"),
								true){
							@Override
							public void onSelect(boolean positive, String text) {
								if (positive) {
									try {
										int lvl = Integer.parseInt(text.trim());
										TestMode.pickedStartLevel( Math.max(1, Math.min(Hero.MAX_LEVEL, lvl)) );
									} catch (NumberFormatException e) {
									}
								} else {
									TestMode.pickedStartLevel( null );
								}
							}
						});
					}
				};
				startLevelButton.leftJustify = true;
				startLevelButton.icon(Icons.get(Icons.WARNING));
				add(startLevelButton);
				buttons.add(startLevelButton);

				StyledButton grantItemsButton = new StyledButton(Chrome.Type.BLANK, Messages.get(HeroSelectScene.class, "grant_items"), 6){
					@Override
					protected void onClick() {
						TestMode.grantTestItems( !TestMode.grantTestItems() );
						icon(Icons.get(TestMode.grantTestItems() ? Icons.CHECKED : Icons.UNCHECKED));
					}
				};
				grantItemsButton.leftJustify = true;
				grantItemsButton.icon(Icons.get(TestMode.grantTestItems() ? Icons.CHECKED : Icons.UNCHECKED));
				add(grantItemsButton);
				buttons.add(grantItemsButton);
			}

			seedButton = new StyledButton(Chrome.Type.BLANK, Messages.get(HeroSelectScene.class, "custom_seed"), 6){
				@Override
				protected void onClick() {
					if (!Badges.isUnlocked(Badges.Badge.VICTORY) && !DeviceCompat.isDebug()){
						VanishedDungeon.scene().addToFront( new WndTitledMessage(
								Icons.get(Icons.SEED),
								Messages.get(HeroSelectScene.class, "custom_seed"),
								Messages.get(HeroSelectScene.class, "custom_seed_nowin"))
						);
						return;
					}

					VanishedDungeon.scene().addToFront( seedInput( VDSettings.customSeed() ) );
				}
			};
			seedButton.leftJustify = true;
			seedButton.icon(Icons.get(Icons.SEED));
			colorSeedButton();
			buttons.add(seedButton);
			add(seedButton);

			StyledButton dailyButton = new StyledButton(Chrome.Type.BLANK, Messages.get(HeroSelectScene.class, "daily"), 6){

				private static final long SECOND = 1000;
				private static final long MINUTE = 60 * SECOND;
				private static final long HOUR = 60 * MINUTE;
				private static final long DAY = 24 * HOUR;

				@Override
				protected void onClick() {
					super.onClick();

					if (!Badges.isUnlocked(Badges.Badge.VICTORY) && !DeviceCompat.isDebug()){
						VanishedDungeon.scene().addToFront( new WndTitledMessage(
								Icons.get(Icons.CALENDAR),
								Messages.get(HeroSelectScene.class, "daily"),
								Messages.get(HeroSelectScene.class, "daily_nowin"))
						);
						return;
					}

					long diff = (VDSettings.lastDaily() + DAY) - Game.realTime;
					if (diff > 24*HOUR){
						VanishedDungeon.scene().addToFront(dailyUnavailableWindow((diff / DAY)+1));
						return;
					}

					for (GamesInProgress.Info game : GamesInProgress.checkAll()){
						if (game.daily){
							VanishedDungeon.scene().addToFront(dailyExistingWindow());
							return;
						}
					}

					Image icon = Icons.get(Icons.CALENDAR);
					if (diff <= 0)  icon.hardlight(0.5f, 1f, 2f);
					else            icon.hardlight(1f, 0.5f, 2f);
					VanishedDungeon.scene().addToFront(new WndOptions(
							icon,
							Messages.get(HeroSelectScene.class, "daily"),
							diff > 0 ?
								Messages.get(HeroSelectScene.class, "daily_repeat") :
								Messages.get(HeroSelectScene.class, "daily_desc"),
							Messages.get(HeroSelectScene.class, "daily_yes"),
							Messages.get(HeroSelectScene.class, "daily_no")){
						@Override
						protected void onSelect(int index) {
							if (index == 0){
								if (diff <= 0) {
									long time = Game.realTime - (Game.realTime % DAY);

									//earliest possible daily for v3.0.1 is Mar 01 2025
									//which is 20,148 days days after Jan 1 1970
									time = Math.max(time, 20_148 * DAY);

									VDSettings.lastDaily(time);
									Dungeon.dailyReplay = false;
								} else {
									Dungeon.dailyReplay = true;
								}

								Dungeon.hero = null;
								Dungeon.daily = true;
								Dungeon.initSeed();
								ActionIndicator.clearAction();
								InterlevelScene.mode = InterlevelScene.Mode.DESCEND;

								Game.switchScene( InterlevelScene.class );
							}
						}
					});
				}

				private long timeToUpdate = 0;

				private final SimpleDateFormat dateFormat = new SimpleDateFormat("HH:mm:ss", Locale.ROOT);
				{
					dateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
				}

				@Override
				public void update() {
					super.update();

					if (Game.realTime > timeToUpdate && visible){
						long diff = (VDSettings.lastDaily() + DAY) - Game.realTime;

						if (diff > 0){
							if (diff > 30*HOUR){
								text("30:00:00+");
							} else {
								text(dateFormat.format(new Date(diff)));
							}
							timeToUpdate = Game.realTime + SECOND;
						} else {
							text(Messages.get(HeroSelectScene.class, "daily"));
							timeToUpdate = Long.MAX_VALUE;
						}
					}

				}
			};
			dailyButton.leftJustify = true;
			dailyButton.icon(Icons.get(Icons.CALENDAR));
			add(dailyButton);
			buttons.add(dailyButton);

			challengeButton = new StyledButton(Chrome.Type.BLANK, Messages.get(WndChallenges.class, "title"), 6){
				@Override
				protected void onClick() {
					if (!Badges.isUnlocked(Badges.Badge.VICTORY) && !DeviceCompat.isDebug()){
						VanishedDungeon.scene().addToFront( new WndTitledMessage(
								Icons.get(Icons.CHALLENGE_GREY),
								Messages.get(WndChallenges.class, "title"),
								Messages.get(HeroSelectScene.class, "challenges_nowin")
						));
						return;
					}

					VanishedDungeon.scene().addToFront(new WndChallenges(VDSettings.challenges(), true) {
						public void onBackPressed() {
							super.onBackPressed();
							icon(Icons.get(VDSettings.challenges() > 0 ? Icons.CHALLENGE_COLOR : Icons.CHALLENGE_GREY));
							updateOptionsColor();
						}
					} );
				}
			};
			challengeButton.leftJustify = true;
			challengeButton.icon(Icons.get(VDSettings.challenges() > 0 ? Icons.CHALLENGE_COLOR : Icons.CHALLENGE_GREY));
			add(challengeButton);
			buttons.add(challengeButton);

			int unlockedCount = 0;
			for (HeroClass cls : HeroClass.values()){
				if (cls.isUnlocked()) unlockedCount++;
			}

			if (unlockedCount >= 2) {
				StyledButton randomButton = new StyledButton(Chrome.Type.BLANK, Messages.get(HeroSelectScene.class, "randomize"), 6) {
					@Override
					protected void onClick() {

						if (Badges.isUnlocked(Badges.Badge.VICTORY) || DeviceCompat.isDebug()){
							VanishedDungeon.scene().addToFront(new WndRandomize());
						} else {

							HeroClass randomCls;
							do {
								randomCls = Random.oneOf(HeroClass.values());
							} while (!randomCls.isUnlocked());
							setSelectedHero(randomCls);
							GamesInProgress.randomizedClass = true;
						}
					}
				};
				randomButton.leftJustify = true;
				randomButton.icon(Icons.SHUFFLE.get());
				buttons.add(randomButton);
				add(randomButton);
			}

			for (int i = 1; i < buttons.size(); i++){
				ColorBlock spc = new ColorBlock(1, 1, 0xFF000000);
				add(spc);
				spacers.add(spc);
			}
		}

		private class WndRandomize extends WndScaffold {

			CheckBox chkHero;
			CheckBox chkChals;
			OptionSlider optChals;

			public WndRandomize(){
				super();

				chkHero = new CheckBox(Messages.get(HeroSelectScene.class, "randomize_hero")){
					@Override
					public void checked(boolean value) {
						super.checked(value);
						heroWasRandomized = value;
					}
				};
				chkHero.checked(heroWasRandomized);

				chkChals = new CheckBox(Messages.get(HeroSelectScene.class, "randomize_chals")){
					@Override
					public void checked(boolean value) {
						super.checked(value);
						optChals.enable(value);
						chalWasRandomized = value;
					}
				};

				int max = Challenges.MAX_CHALS;
				optChals = new OptionSlider(Messages.get(HeroSelectScene.class, "randomize_chals_title"), "0", Integer.toString(max), 0, max) {
					@Override
					protected void onChange() {
						//do nothing immediately
					}
				};
				optChals.enable(false);
				optChals.setSelectedValue(Challenges.activeChallenges(VDSettings.challenges()));

				chkChals.checked(chalWasRandomized);

				RedButton btnConfirm = new RedButton(Messages.get(HeroSelectScene.class, "randomize_confirm")){
					@Override
					protected void onClick() {
						super.onClick();
						hide();

						if (chkChals.checked()){
							int chals = optChals.getSelectedValue();
							ArrayList<Integer> chalMasks = new ArrayList<>();
							for (int i = 0; i < Challenges.MAX_CHALS; i++){
								chalMasks.add((int)Math.pow(2, i));
							}
							Random.shuffle(chalMasks);
							int mask = 0;
							for (int i = 0; i < chals; i++){
								mask += chalMasks.remove(0);
							}
							VDSettings.challenges(mask);
							challengeButton.icon(Icons.get(VDSettings.challenges() > 0 ? Icons.CHALLENGE_COLOR : Icons.CHALLENGE_GREY));
							VanishedDungeon.scene().addToFront(new WndChallenges(mask, false));
						}

						if (chkHero.checked()){
							HeroClass randomCls;
							do {
								randomCls = Random.oneOf(HeroClass.values());
							} while (!randomCls.isUnlocked());
							setSelectedHero(randomCls);
							GamesInProgress.randomizedClass = true;
						} else {
							setSelectedHero(GamesInProgress.selectedClass);
						}
					}
				};

				RedButton btnCancel = new RedButton(Messages.get(HeroSelectScene.class, "randomize_cancel")){
					@Override
					protected void onClick() {
						super.onClick();
						hide();
					}
				};

				footer( new ButtonRow(16, 1, btnConfirm, btnCancel), 16 );

				layoutWindow();

			}

			@Override
			protected int fixedWidth() {
				return WIDTH_MIN;
			}

			@Override
			protected float layoutBody(int width) {
				chkHero.setRect(0, 0, width, 16);
				addToBody(chkHero);

				chkChals.setRect(0, 20, width, 16);
				addToBody(chkChals);

				optChals.setRect(0, 38, width, 22);
				addToBody(optChals);

				return optChals.bottom();
			}

		}

		@Override
		protected void layout() {
			super.layout();

			bg.x = x;
			bg.y = y;

			int width = 0;
			for (StyledButton btn : buttons){
				if (width < btn.reqWidth()) width = (int)btn.reqWidth();
			}
			width += bg.marginHor();

			int top = (int)y + bg.marginTop() - 1;
			int i = 0;
			for (StyledButton btn : buttons){
				btn.setRect(x+bg.marginLeft(), top, width - bg.marginHor(), 16);
				top = (int)btn.bottom();
				if (i < spacers.size()) {
					spacers.get(i).size(btn.width(), 1);
					spacers.get(i).x = btn.left();
					spacers.get(i).y = PixelScene.align(btn.bottom()-0.5f);
					i++;
				}
			}

			this.width = width;
			this.height = top+bg.marginBottom()-y-1;
			bg.size(this.width, this.height);

		}

		private void alpha( float value ){
			bg.alpha(value);

			for (StyledButton btn : buttons){
				btn.alpha(value);
			}

			for (ColorBlock spc : spacers){
				spc.alpha(value);
			}
		}
	}


	public static Window seedInput( String existingText ){
		return new WndTextInput(Messages.get(HeroSelectScene.class, "custom_seed_title"),
				Messages.get(HeroSelectScene.class, "custom_seed_desc"),
				existingText,
				20,
				false,
				Messages.get(WndTextInput.class, "confirm"),
				Messages.get(HeroSelectScene.class, "custom_seed_clear"),
				true,
				new WndTextInput.Extra(Messages.get(HeroSelectScene.class, "scan_seed"), Icons.MAGNIFY, true),
				new WndTextInput.Extra(Messages.get(HeroSelectScene.class, "find_seed"), Icons.SEED, false)){
			@Override
			public void onSelect(boolean positive, String text) {
				text = DungeonSeed.formatText(text);
				long seed = DungeonSeed.convertFromText(text);

				if (positive && seed != -1){

					for (GamesInProgress.Info info : GamesInProgress.checkAll()){
						if (info.customSeed.isEmpty() && info.seed == seed){
							VDSettings.customSeed("");
							showSeedSetting();
							VanishedDungeon.scene().addToFront(seedDuplicateWindow());
							return;
						}
					}

					VDSettings.customSeed(text);
				} else {
					VDSettings.customSeed("");
				}
				showSeedSetting();
			}

			@Override
			public void onExtra(int index, String text) {
				text = DungeonSeed.formatText(text);
				HeroClass hero = GamesInProgress.selectedClass != null ? GamesInProgress.selectedClass : HeroClass.WARRIOR;
				VanishedDungeon.scene().addToFront(index == 0 ? new WndSeedScan(text, hero, VDSettings.challenges())
						: new WndSeedSearch(text, hero, VDSettings.challenges()));
			}
		};
	}

	public static Window seedDuplicateWindow(){
		return new WndTitledMessage(Icons.get(Icons.SEED), Messages.get(HeroSelectScene.class, "custom_seed"),
				Messages.get(HeroSelectScene.class, "custom_seed_duplicate"));
	}

	public static Window dailyUnavailableWindow( long days ){
		return new WndTitledMessage(Icons.get(Icons.CALENDAR), Messages.get(HeroSelectScene.class, "daily"),
				Messages.get(HeroSelectScene.class, "daily_unavailable_long", days));
	}

	public static Window dailyExistingWindow(){
		return new WndTitledMessage(Icons.get(Icons.CALENDAR), Messages.get(HeroSelectScene.class, "daily"),
				Messages.get(HeroSelectScene.class, "daily_existing"));
	}
}
