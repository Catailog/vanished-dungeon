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

import dev.catailog.vanisheddungeon.ui.Highlight;
import dev.catailog.vanisheddungeon.ui.IconButton;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Chrome;
import dev.catailog.vanisheddungeon.QuickSlot;
import dev.catailog.vanisheddungeon.VDSettings;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.TestMode;
import dev.catailog.vanisheddungeon.extras.Extras;
import dev.catailog.vanisheddungeon.messages.LanguageNews;
import dev.catailog.vanisheddungeon.messages.Languages;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.services.updates.Updates;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.ui.CheckBox;
import dev.catailog.vanisheddungeon.ui.GameLog;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.OptionSlider;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.ui.SettingPreview;
import dev.catailog.vanisheddungeon.ui.StyledButton;
import dev.catailog.vanisheddungeon.ui.Toolbar;
import dev.catailog.vanisheddungeon.ui.Window;
import com.watabou.input.ControllerHandler;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;
import java.util.function.Supplier;

public class WndSettings extends WndTabbed {

	private static final int WIDTH_P	    = WndScaffold.WIDTH_MIN;
	private static final int WIDTH_L	    = 223;

	private static final int SLIDER_HEIGHT	= 21;
	private static final int BTN_HEIGHT	    = 16;
	private static final float GAP          = 1;

	private DisplayTab  display;
	private UITab       ui;
	private InputTab    input;
	private DataTab     data;
	private AudioTab    audio;
	private LangsTab    langs;

	public static int last_index = 0;

	public WndSettings() {
		super();

		int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;

		display = new DisplayTab();
		display.setSize(width, 0);
		addTab( new IconTab(Icons.get(Icons.DISPLAY)){
			private boolean flashing = false;

			@Override
			public void update() {
				super.update();
				boolean flash = Extras.newDisplaySettings();
				if (flash) {
					icon.hardlight(Extras.newSettingColor());
					icon.am = 1f;
				} else if (flashing) {
					icon.resetColor();
					icon.am = selected ? 1f : 0.6f;
				}
				flashing = flash;
			}

			@Override
			protected void select(boolean value) {
				super.select(value);
				if (value) {
					last_index = 0;
					Extras.displayTabSeen();
				}
			}
		}, display );

		ui = new UITab();
		ui.setSize(width, 0);
		addTab( new IconTab(Icons.get(Icons.PREFS)){
			@Override
			protected void select(boolean value) {
				super.select(value);
				if (value) last_index = 1;
			}
		}, ui );

		if (DeviceCompat.hasHardKeyboard() || ControllerHandler.isControllerConnected()) {
			input = new InputTab();
			input.setSize(width, 0);
			Image icon;
			if (ControllerHandler.controllerActive || !DeviceCompat.hasHardKeyboard()){
				icon = Icons.get(Icons.CONTROLLER);
			} else {
				icon = Icons.get(Icons.KEYBOARD);
			}
			addTab( new IconTab(icon) {
				@Override
				protected void select(boolean value) {
					super.select(value);
					if (value) last_index = 2;
				}
			}, input );
		}

		data = new DataTab();
		data.setSize(width, 0);
		addTab( new IconTab(Icons.get(Icons.DATA)){
			@Override
			protected void select(boolean value) {
				super.select(value);
				if (value) last_index = 3;
			}
		}, data );

		audio = new AudioTab();
		audio.setSize(width, 0);
		addTab( new IconTab(Icons.get(Icons.AUDIO)){
			@Override
			protected void select(boolean value) {
				super.select(value);
				if (value) last_index = 4;
			}
		}, audio );

		langs = new LangsTab();
		langs.setSize(width, 0);

		IconTab langsTab = new IconTab(Icons.get(Icons.LANGS)){
			private boolean flashing = false;

			@Override
			public void update() {
				super.update();
				boolean flash = LanguageNews.tabUnseen();
				if (flash) {
					icon.hardlight(Extras.newSettingColor());
					icon.am = 1f;
				} else if (flashing) {
					icon.resetColor();
					statusColor();
					icon.am = selected ? 1f : 0.6f;
				}
				flashing = flash;
			}

			@Override
			protected void select(boolean value) {
				super.select(value);
				if (value) {
					last_index = 5;
					LanguageNews.seeTab();
				}
			}

			@Override
			protected void createChildren() {
				super.createChildren();
				statusColor();
			}

			private void statusColor() {
				switch(Messages.lang().status()){
					case X_UNFINISH:
						icon.hardlight(1.5f, 0, 0);
						break;
					case __UNREVIEW:
						icon.hardlight(1.5f, 0.75f, 0f);
						break;
				}
			}

		};
		addTab( langsTab, langs );

		//키보드/컨트롤러 없는 기기에선 입력 탭이 안 보임
		int selectIndex = (tabs.size() == 5 && last_index >= 3) ? last_index-1 : last_index;
		layoutTabbed(width, selectIndex);

	}

	private static UITab openInterfaceTab() {
		last_index = 1;
		WndSettings window = new WndSettings();
		GameScene.show(window);
		return window.ui;
	}

	public static void showTrajectory() {
		Highlight.on(openInterfaceTab().chkTrajectory);
	}

	public static void showDewPickUp() {
		openInterfaceTab();
		VanishedDungeon.scene().addToFront(new WndAutoPickUp("dew"));
	}

	public static void showQuickslotPages() {
		UITab tab = openInterfaceTab();
		QuickslotPages pages = tab.quickslotPages != null ? tab.quickslotPages : tab.openToolbarSettings().quickslotPages;
		Highlight.on(pages.slider);
	}

	@Override
	public void hide() {
		super.hide();
		Extras.settingsClosed();
		LanguageNews.closeSettings();
		//아래 장면 리셋은 이 창을 띄운 장면 전체를 무너뜨림(ModalParade 포함)
		//그래서 안 건너뛰면 parade를 넘겨도 이 창에서 못 벗어남
		//창만 시연하는 동안은 제너레이터 리셋이 필요 없으므로, 리셋 호출만 따로 예외 처리하지 않고 통째로 건너뜀
		if (TestMode.wndParade()) return;
		VanishedDungeon.seamlessResetScene(new Game.SceneChangeCallback() {
			@Override
			public void beforeCreate() {
				Game.platform.resetGenerators();
			}
			@Override
			public void afterCreate() {
				//do nothing
			}
		});
	}

	private static class DisplayTab extends Component {

		RenderedTextBlock title;
		ColorBlock sep1;
		CheckBox chkFullscreen;
		CheckBox chkLandscape;
		ColorBlock sep2;
		OptionSlider optBrightness;
		OptionSlider optVisGrid;
		OptionSlider optFollowIntensity;
		OptionSlider optScreenShake;
		ArrayList<Component> extraRows;

		@Override
		protected void createChildren() {
			title = PixelScene.renderTextBlock(Messages.get(this, "title"), 9);
			title.hardlight(TITLE_COLOR);
			add(title);

			sep1 = new ColorBlock(1, 1, 0xFF000000);
			add(sep1);

			String fullscreenText = Messages.get(this, "fullscreen");
			if (DeviceCompat.isAndroid()){
				fullscreenText = Messages.get(this, "hide_navigation");
			} else if (DeviceCompat.isiOS()){
				fullscreenText = Messages.get(this, "hide_gesture");
			}
			chkFullscreen = new CheckBox( fullscreenText ) {
				@Override
				protected void onClick() {
					super.onClick();
					VDSettings.fullscreen(checked());
				}
			};
			if (Game.platform.supportsFullScreen()){
				chkFullscreen.checked(VDSettings.fullscreen());
			} else {
				chkFullscreen.checked(true);
				chkFullscreen.enable(false);
			}
			add(chkFullscreen);

			if (DeviceCompat.isAndroid()) {
				chkLandscape = new CheckBox(Messages.get(this, "landscape")) {
					@Override
					protected void onClick() {
						super.onClick();
						VDSettings.landscape(checked());
					}
				};
				chkLandscape.checked(VDSettings.landscape());
				add(chkLandscape);
			}

			sep2 = new ColorBlock(1, 1, 0xFF000000);
			add(sep2);

			optBrightness = new OptionSlider(Messages.get(this, "brightness"),
					Messages.get(this, "dark"), Messages.get(this, "bright"), -1, 1) {
				@Override
				protected void onChange() {
					VDSettings.brightness(getSelectedValue());
				}
			};
			optBrightness.setSelectedValue(VDSettings.brightness());
			add(optBrightness);

			optVisGrid = new OptionSlider(Messages.get(this, "visual_grid"),
					Messages.get(this, "off"), Messages.get(this, "high"), -1, 2) {
				@Override
				protected void onChange() {
					VDSettings.visualGrid(getSelectedValue());
				}
			};
			optVisGrid.setSelectedValue(VDSettings.visualGrid());
			add(optVisGrid);

			optFollowIntensity = new OptionSlider(Messages.get(this, "camera_follow"),
					Messages.get(this, "low"), Messages.get(this, "high"), 1, 4) {
				@Override
				protected void onChange() {
					VDSettings.cameraFollow(getSelectedValue());
				}
			};
			optFollowIntensity.setSelectedValue(VDSettings.cameraFollow());
			add(optFollowIntensity);

			optScreenShake = new OptionSlider(Messages.get(this, "screenshake"),
					Messages.get(this, "off"), Messages.get(this, "high"), 0, 4) {
				@Override
				protected void onChange() {
					VDSettings.screenShake(getSelectedValue());
				}
			};
			optScreenShake.setSelectedValue(VDSettings.screenShake());
			add(optScreenShake);

			extraRows = Extras.displaySettings();
			for (Component row : extraRows) add(row);

		}

		@Override
		protected void layout() {

			float bottom = y;

			title.setPos((width - title.width())/2, bottom + GAP);
			sep1.size(width, 1);
			sep1.y = title.bottom() + 3*GAP;

			bottom = sep1.y + 1;

			chkFullscreen.setRect(0, bottom + GAP, width, BTN_HEIGHT);
			bottom = chkFullscreen.bottom();

			if (chkLandscape != null) {
				chkLandscape.setRect(0, bottom + GAP, width, BTN_HEIGHT);
				bottom = chkLandscape.bottom();
			}

			sep2.size(width, 1);
			sep2.y = bottom + GAP;
			bottom = sep2.y + 1;

			if (width > 200){
				optBrightness.setRect(0, bottom + GAP, width/2-GAP/2, SLIDER_HEIGHT);
				optVisGrid.setRect(optBrightness.right() + GAP, optBrightness.top(), width/2-GAP/2, SLIDER_HEIGHT);

				optFollowIntensity.setRect(0, optVisGrid.bottom() + GAP, width/2-GAP/2, SLIDER_HEIGHT);
				optScreenShake.setRect(optFollowIntensity.right() + GAP, optFollowIntensity.top(), width/2-GAP/2, SLIDER_HEIGHT);
			} else {
				optBrightness.setRect(0, bottom + GAP, width, SLIDER_HEIGHT);
				optVisGrid.setRect(0, optBrightness.bottom() + GAP, width, SLIDER_HEIGHT);

				optFollowIntensity.setRect(0, optVisGrid.bottom() + GAP, width, SLIDER_HEIGHT);
				optScreenShake.setRect(0, optFollowIntensity.bottom() + GAP, width, SLIDER_HEIGHT);
			}

			height = optScreenShake.bottom();

			height = layoutExtraRows(extraRows, height, width);
		}

	}

	private static float layoutExtraRows(ArrayList<Component> rows, float top, float width) {
		for (Component row : rows) {
			row.setRect(0, top + GAP, width, BTN_HEIGHT);
			top = row.bottom();
			//체크 상자는 긴 글을 스스로 맞춘다
			if (row instanceof StyledButton && !(row instanceof CheckBox)) StyledButton.fitText((StyledButton) row);
		}
		return top;
	}

	private static class QuickslotPages extends Component {

		private final OptionSlider slider;
		private final RenderedTextBlock desc;

		private static String title() {
			return Messages.get(UITab.class, "quickslot_pages", Toolbar.pages());
		}

		QuickslotPages() {
			slider = new OptionSlider(title(),
					Integer.toString(Toolbar.minPages()), Integer.toString(Toolbar.maxPages()),
					Toolbar.minPages(), Toolbar.maxPages()) {
				@Override
				protected void onChange() {
					VDSettings.quickslotPages(getSelectedValue() * Toolbar.pagesAtOnce());
					Toolbar.updatePages();
					title(QuickslotPages.title());
				}
			};
			slider.setSelectedValue(Toolbar.pages());
			add(slider);

			desc = PixelScene.renderTextBlock(Messages.get(UITab.class, "quickslot_pages_desc", Toolbar.pagesAtOnce() * QuickSlot.PAGE_SIZE), 5);
			desc.hardlight(0x888888);
			add(desc);
		}

		@Override
		protected void layout() {
			slider.setRect(x, y, width, SLIDER_HEIGHT);
			desc.maxWidth((int)width);
			desc.setPos(x, slider.bottom() + 1);
			height = desc.bottom() - y;
		}
	}

	private static class UITab extends Component {

		RenderedTextBlock title;

		ColorBlock sep1;
		OptionSlider optUIMode;
		OptionSlider optUIScale;
		OptionSlider optGameSpeed;
		RedButton btnToolbarSettings;
		QuickslotPages quickslotPages;
		CheckBox chkFlipTags;
		ColorBlock sep2;
		CheckBox chkFont;
		CheckBox chkVibrate;
		CheckBox chkTrajectory;
		IconButton infoTrajectory;
		CheckBox chkCellTurns;
		IconButton infoCellTurns;
		RedButton btnAutoPickUp;
		RedButton btnTooltips;
		IconButton infoAutoPickUp;

		@Override
		protected void createChildren() {
			title = PixelScene.renderTextBlock(Messages.get(this, "title"), 9);
			title.hardlight(TITLE_COLOR);
			add(title);

			sep1 = new ColorBlock(1, 1, 0xFF000000);
			add(sep1);

			//add slider for UI size only if device has enough space to support it
			float wMin = Game.width / PixelScene.MIN_WIDTH_FULL;
			float hMin = Game.height / PixelScene.MIN_HEIGHT_FULL;
			if (Math.min(wMin, hMin) >= 2*Game.density){
				optUIMode = new OptionSlider(
						Messages.get(this, "ui_mode"),
						Messages.get(this, "mobile"),
						Messages.get(this, "full"),
						0,
						2
				) {
					@Override
					protected void onChange() {
						VDSettings.interfaceSize(getSelectedValue());
						VanishedDungeon.seamlessResetScene();
					}
				};
				optUIMode.setSelectedValue(VDSettings.interfaceSize());
				add(optUIMode);
			}

			if ((int)Math.ceil(2* Game.density) < PixelScene.maxDefaultZoom) {
				optUIScale = new OptionSlider(Messages.get(this, "scale"),
						(int)Math.ceil(2* Game.density)+ "X",
						PixelScene.maxDefaultZoom + "X",
						(int)Math.ceil(2* Game.density),
						PixelScene.maxDefaultZoom ) {
					@Override
					protected void onChange() {
						if (getSelectedValue() != VDSettings.scale()) {
							VDSettings.scale(getSelectedValue());
							VanishedDungeon.seamlessResetScene();
						}
					}
				};
				optUIScale.setSelectedValue(PixelScene.defaultZoom);
				add(optUIScale);
			}

			optGameSpeed = new OptionSlider(Messages.get(this, "game_speed"),
					Messages.get(this, "speed_normal"), Messages.get(this, "speed_double"), 2, 4) {
				@Override
				protected void onChange() {
					VDSettings.gameSpeed(getSelectedValue());
					if (VanishedDungeon.scene() instanceof GameScene) GameScene.applySpeed();
				}
			};
			optGameSpeed.setSelectedValue(VDSettings.gameSpeed());
			add(optGameSpeed);

			if (VDSettings.interfaceSize() == 0) {
				btnToolbarSettings = new RedButton(Messages.get(this, "toolbar_settings"), 9){
					@Override
					protected void onClick() {
						openToolbarSettings();
					}
				};
				add(btnToolbarSettings);

			} else {

				quickslotPages = new QuickslotPages();
				add(quickslotPages);

				chkFlipTags = new CheckBox(Messages.get(this, "flip_indicators")) {
					@Override
					protected void onClick() {
						super.onClick();
						VDSettings.flipTags(checked());
						GameScene.layoutTags();
					}
				};
				chkFlipTags.checked(VDSettings.flipTags());
				add(chkFlipTags);

			}

			sep2 = new ColorBlock(1, 1, 0xFF000000);
			add(sep2);

			chkFont = new CheckBox(Messages.get(this, "system_font")){
				@Override
				protected void onClick() {
					super.onClick();
					VanishedDungeon.seamlessResetScene(new Game.SceneChangeCallback() {
						@Override
						public void beforeCreate() {
							VDSettings.systemFont(checked());
						}

						@Override
						public void afterCreate() {
							//do nothing
						}
					});
				}
			};
			chkFont.checked(VDSettings.systemFont());
			add(chkFont);

			chkVibrate = new CheckBox(Messages.get(this, "vibration")){
				@Override
				protected void onClick() {
					super.onClick();
					VDSettings.vibration(checked());
					if (checked()){
						Game.vibrate(250);
					}
				}
			};
			chkVibrate.enable(Game.platform.supportsVibration());
			if (chkVibrate.active) {
				chkVibrate.checked(VDSettings.vibration());
			}
			add(chkVibrate);

			chkTrajectory = new CheckBox(Messages.get(this, "trajectory_always")){
				@Override
				protected void onClick() {
					super.onClick();
					VDSettings.trajectoryPreview(checked());
				}
			};
			chkTrajectory.checked(VDSettings.trajectoryPreview());
			add(chkTrajectory);

			infoTrajectory = infoButton("trajectory_always", SettingPreview.TrajectoryScene::new);
			add(infoTrajectory);

			chkCellTurns = new CheckBox(Messages.get(this, "cell_turns")){
				@Override
				protected void onClick() {
					super.onClick();
					VDSettings.cellTurns(checked());
				}
			};
			chkCellTurns.checked(VDSettings.cellTurns());
			add(chkCellTurns);

			infoCellTurns = infoButton("cell_turns", SettingPreview.CellTurnsScene::new);
			add(infoCellTurns);

			btnAutoPickUp = new RedButton(Messages.get(this, "auto_pickup"), 9){
				@Override
				protected void onClick() {
					VanishedDungeon.scene().addToFront(new WndAutoPickUp());
				}
			};
			add(btnAutoPickUp);

			infoAutoPickUp = infoButton("auto_pickup", SettingPreview.AutoPickUpScene::new);
			add(infoAutoPickUp);

			btnTooltips = new RedButton(Messages.get(this, "tooltip_reset"), 9){
				@Override
				protected void onClick() {
					VanishedDungeon.scene().addToFront(new WndOptions(Icons.get(Icons.INFO),
							Messages.get(UITab.this, "tooltip_reset"), Messages.get(UITab.this, "tooltip_reset_desc"),
							Messages.get(UITab.this, "tooltip_reset_yes"), Messages.get(UITab.this, "tooltip_reset_no")) {
						@Override
						protected void onSelect(int index) {
							if (index == 0) VDSettings.forgetCoachMarks();
						}
					});
				}
			};
			add(btnTooltips);
		}

		private ToolbarSettings openToolbarSettings() {
			ToolbarSettings window = new ToolbarSettings();
			VanishedDungeon.scene().addToFront(window);
			return window;
		}

		private class ToolbarSettings extends Window {

		RenderedTextBlock barDesc;
		RedButton btnSplit; RedButton btnGrouped; RedButton btnCentered;
		QuickslotPages quickslotPages;
		CheckBox chkFlipToolbar;
		CheckBox chkFlipTags;

		{
			barDesc = PixelScene.renderTextBlock(Messages.get(WndSettings.UITab.this, "mode"), 9);
			add(barDesc);

			btnSplit = new RedButton(Messages.get(WndSettings.UITab.this, "split")) {
				@Override
				protected void onClick() {
					textColor(TITLE_COLOR);
					btnGrouped.textColor(WHITE);
					btnCentered.textColor(WHITE);
					VDSettings.toolbarMode(Toolbar.Mode.SPLIT.name());
					Toolbar.updateLayout();
				}
			};
			if (VDSettings.toolbarMode().equals(Toolbar.Mode.SPLIT.name())) {
				btnSplit.textColor(TITLE_COLOR);
			}
			add(btnSplit);

			btnGrouped = new RedButton(Messages.get(WndSettings.UITab.this, "group")) {
				@Override
				protected void onClick() {
					btnSplit.textColor(WHITE);
					textColor(TITLE_COLOR);
					btnCentered.textColor(WHITE);
					VDSettings.toolbarMode(Toolbar.Mode.GROUP.name());
					Toolbar.updateLayout();
				}
			};
			if (VDSettings.toolbarMode().equals(Toolbar.Mode.GROUP.name())) {
				btnGrouped.textColor(TITLE_COLOR);
			}
			add(btnGrouped);

			btnCentered = new RedButton(Messages.get(WndSettings.UITab.this, "center")) {
				@Override
				protected void onClick() {
					btnSplit.textColor(WHITE);
					btnGrouped.textColor(WHITE);
					textColor(TITLE_COLOR);
					VDSettings.toolbarMode(Toolbar.Mode.CENTER.name());
					Toolbar.updateLayout();
				}
			};
			if (VDSettings.toolbarMode().equals(Toolbar.Mode.CENTER.name())) {
				btnCentered.textColor(TITLE_COLOR);
			}
			add(btnCentered);

			quickslotPages = new QuickslotPages();
			add(quickslotPages);

			chkFlipToolbar = new CheckBox(Messages.get(WndSettings.UITab.this, "flip_toolbar")) {
				@Override
				protected void onClick() {
					super.onClick();
					VDSettings.flipToolbar(checked());
					Toolbar.updateLayout();
				}
			};
			chkFlipToolbar.checked(VDSettings.flipToolbar());
			add(chkFlipToolbar);

			chkFlipTags = new CheckBox(Messages.get(WndSettings.UITab.this, "flip_indicators")){
				@Override
				protected void onClick() {
					super.onClick();
					VDSettings.flipTags(checked());
					GameScene.layoutTags();
				}
			};
			chkFlipTags.checked(VDSettings.flipTags());
			add(chkFlipTags);

			//layout
			resize(PixelScene.landscape() ? WIDTH_L : WIDTH_P, 0);

			barDesc.setPos((width - barDesc.width()) / 2f, GAP);
			PixelScene.align(barDesc);

			int btnWidth = (int) (width - 2 * GAP) / 3;
			btnSplit.setRect(0, barDesc.bottom() + GAP, btnWidth, BTN_HEIGHT-2);
			btnGrouped.setRect(btnSplit.right() + GAP, btnSplit.top(), btnWidth, BTN_HEIGHT-2);
			btnCentered.setRect(btnGrouped.right() + GAP, btnSplit.top(), btnWidth, BTN_HEIGHT-2);
			StyledButton.fitText(btnSplit, btnGrouped, btnCentered);

			quickslotPages.setRect(0, btnGrouped.bottom() + GAP, width, 0);

			if (width > 200) {
				chkFlipToolbar.setRect(0, quickslotPages.bottom() + GAP, width / 2 - 1, BTN_HEIGHT);
				chkFlipTags.setRect(chkFlipToolbar.right() + GAP, chkFlipToolbar.top(), width / 2 - 1, BTN_HEIGHT);
			} else {
				chkFlipToolbar.setRect(0, quickslotPages.bottom() + GAP, width, BTN_HEIGHT);
				chkFlipTags.setRect(0, chkFlipToolbar.bottom() + GAP, width, BTN_HEIGHT);
			}

			resize(width, (int)chkFlipTags.bottom());

		}

		}

		private IconButton infoButton(String key, Supplier<SettingPreview> scene){
			return new IconButton(Icons.get(Icons.INFO)){
				@Override
				protected void onClick() {
					super.onClick();
					VanishedDungeon.scene().add(new WndPreviewMessage(Icons.get(Icons.INFO),
							Messages.get(UITab.this, key), Messages.get(UITab.this, key + "_desc"), scene.get()));
				}
			};
		}

		@Override
		protected void layout() {
			title.setPos((width - title.width())/2, y + GAP);
			sep1.size(width, 1);
			sep1.y = title.bottom() + 3*GAP;

			height = sep1.y + 1;

			ArrayList<OptionSlider> sliders = new ArrayList<>();
			if (optUIMode != null) sliders.add(optUIMode);
			if (optUIScale != null) sliders.add(optUIScale);
			sliders.add(optGameSpeed);
			//낮은 가로 화면에서 창이 넘치지 않도록 한 줄에 둘씩 놓는다
			for (int i = 0; i < sliders.size(); i++) {
				OptionSlider slider = sliders.get(i);
				if (width <= 200 || i == sliders.size()-1 && i % 2 == 0) {
					slider.setRect(0, height + GAP, width, SLIDER_HEIGHT);
				} else if (i % 2 == 0) {
					slider.setRect(0, height + GAP, width/2-1, SLIDER_HEIGHT);
					continue;
				} else {
					slider.setRect(width/2+1, height + GAP, width/2-1, SLIDER_HEIGHT);
				}
				height = slider.bottom();
			}

			if (btnToolbarSettings != null) {
				btnToolbarSettings.setRect(0, height + GAP, width, BTN_HEIGHT);
				height = btnToolbarSettings.bottom();
			} else {
				quickslotPages.setRect(0, height + GAP, width, 0);
				height = quickslotPages.bottom();
				chkFlipTags.setRect(0, height + GAP, width, BTN_HEIGHT);
				height = chkFlipTags.bottom();
			}

			sep2.size(width, 1);
			sep2.y = height + GAP;

			if (width > 200) {
				chkFont.setRect(0, sep2.y + 1 + GAP, width/2-1, BTN_HEIGHT);
				chkVibrate.setRect(chkFont.right()+2, chkFont.top(), width/2-1, BTN_HEIGHT);
				height = chkVibrate.bottom();

			} else {
				chkFont.setRect(0, sep2.y + 1 + GAP, width, BTN_HEIGHT);
				chkVibrate.setRect(0, chkFont.bottom() + GAP, width, BTN_HEIGHT);
				height = chkVibrate.bottom();
			}
			chkTrajectory.setRect(0, height + GAP, width - 16, BTN_HEIGHT);
			infoTrajectory.setRect(chkTrajectory.right(), chkTrajectory.top(), 16, BTN_HEIGHT);
			height = chkTrajectory.bottom();
			chkCellTurns.setRect(0, height + GAP, width - 16, BTN_HEIGHT);
			infoCellTurns.setRect(chkCellTurns.right(), chkCellTurns.top(), 16, BTN_HEIGHT);
			height = chkCellTurns.bottom();
			boolean wide = width > 200;
			btnAutoPickUp.setRect(0, height + GAP, (wide ? width/2 - 1 : width) - 16, BTN_HEIGHT);
			infoAutoPickUp.setRect(btnAutoPickUp.right(), btnAutoPickUp.top(), 16, BTN_HEIGHT);
			height = btnAutoPickUp.bottom();
			if (wide) btnTooltips.setRect(infoAutoPickUp.right() + 2, btnAutoPickUp.top(), width/2 - 1, BTN_HEIGHT);
			else btnTooltips.setRect(0, height + GAP, width, BTN_HEIGHT);
			height = btnTooltips.bottom();
		}

	}

	private static class InputTab extends Component{

		RenderedTextBlock title;
		ColorBlock sep1;

		RedButton btnKeyBindings;
		RedButton btnControllerBindings;

		ColorBlock sep2;

		OptionSlider optControlSens;
		OptionSlider optHoldMoveSens;

		@Override
		protected void createChildren() {
			title = PixelScene.renderTextBlock(Messages.get(this, "title"), 9);
			title.hardlight(TITLE_COLOR);
			add(title);

			sep1 = new ColorBlock(1, 1, 0xFF000000);
			add(sep1);

			if (DeviceCompat.hasHardKeyboard()){

				btnKeyBindings = new RedButton(Messages.get(this, "key_bindings")){
					@Override
					protected void onClick() {
						super.onClick();
						VanishedDungeon.scene().addToFront(new WndKeyBindings(false));
					}
				};

				add(btnKeyBindings);
			}

			if (ControllerHandler.isControllerConnected()){
				btnControllerBindings = new RedButton(Messages.get(this, "controller_bindings")){
					@Override
					protected void onClick() {
						super.onClick();
						VanishedDungeon.scene().addToFront(new WndKeyBindings(true));
					}
				};

				add(btnControllerBindings);
			}

			sep2 = new ColorBlock(1, 1, 0xFF000000);
			add(sep2);


			optControlSens = new OptionSlider(
					Messages.get(this, "controller_sensitivity"),
					"1",
					"10",
					1,
					10
			) {
				@Override
				protected void onChange() {
					VDSettings.controllerPointerSensitivity(getSelectedValue());
				}
			};
			optControlSens.setSelectedValue(VDSettings.controllerPointerSensitivity());
			add(optControlSens);

			optHoldMoveSens = new OptionSlider(
					Messages.get(this, "movement_sensitivity"),
					Messages.get(this, "off"),
					Messages.get(this, "high"),
					0,
					4
			) {
				@Override
				protected void onChange() {
					VDSettings.movementHoldSensitivity(getSelectedValue());
				}
			};
			optHoldMoveSens.setSelectedValue(VDSettings.movementHoldSensitivity());
			add(optHoldMoveSens);
		}

		@Override
		protected void layout() {
			title.setPos((width - title.width())/2, y + GAP);
			sep1.size(width, 1);
			sep1.y = title.bottom() + 3*GAP;

			height = sep1.y+1;

			if (width > 200 && btnKeyBindings != null && btnControllerBindings != null){
				btnKeyBindings.setRect(0, height + GAP, width/2-1, BTN_HEIGHT);
				btnControllerBindings.setRect(width/2+1, height + GAP, width/2-1, BTN_HEIGHT);
				height = btnControllerBindings.bottom();
			} else {
				if (btnKeyBindings != null) {
					btnKeyBindings.setRect(0, height + GAP, width, BTN_HEIGHT);
					height = btnKeyBindings.bottom();
				}

				if (btnControllerBindings != null) {
					btnControllerBindings.setRect(0, height + GAP, width, BTN_HEIGHT);
					height = btnControllerBindings.bottom();
				}
			}

			sep2.size(width, 1);
			sep2.y = height+ GAP;

			if (width > 200){
				optControlSens.setRect(0, sep2.y + 1 + GAP, width/2-1, SLIDER_HEIGHT);
				optHoldMoveSens.setRect(width/2 + 1, optControlSens.top(), width/2 -1, SLIDER_HEIGHT);
			} else {
				optControlSens.setRect(0, sep2.y + 1 + GAP, width, SLIDER_HEIGHT);
				optHoldMoveSens.setRect(0, optControlSens.bottom() + GAP, width, SLIDER_HEIGHT);
			}

			height = optHoldMoveSens.bottom();

		}
	}

	private static class DataTab extends Component{

		RenderedTextBlock title;
		ColorBlock sep1;
		CheckBox chkUpdates;
		CheckBox chkBetas;
		CheckBox chkWifi;
		ArrayList<Component> extraRows;

		@Override
		protected void createChildren() {
			title = PixelScene.renderTextBlock(Messages.get(this, "title"), 9);
			title.hardlight(TITLE_COLOR);
			add(title);

			sep1 = new ColorBlock(1, 1, 0xFF000000);
			add(sep1);

			if (Updates.supportsUpdates() && Updates.supportsUpdatePrompts()) {
				chkUpdates = new CheckBox(Messages.get(this, "updates")) {
					@Override
					protected void onClick() {
						super.onClick();
						VDSettings.updates(checked());
						Updates.clearUpdate();
					}
				};
				chkUpdates.checked(VDSettings.updates());
				add(chkUpdates);

				if (Updates.supportsBetaChannel()){
					chkBetas = new CheckBox(Messages.get(this, "betas")) {
						@Override
						protected void onClick() {
							super.onClick();
							VDSettings.betas(checked());
							Updates.clearUpdate();
						}
					};
					chkBetas.checked(VDSettings.betas());
					add(chkBetas);
				}
			}

			if (!DeviceCompat.isDesktop()){
				chkWifi = new CheckBox(Messages.get(this, "wifi")){
					@Override
					protected void onClick() {
						super.onClick();
						VDSettings.WiFi(checked());
					}
				};
				chkWifi.checked(VDSettings.WiFi());
				add(chkWifi);
			}

			extraRows = Extras.connectionSettings();
			for (Component row : extraRows) add(row);
		}

		@Override
		protected void layout() {
			title.setPos((width - title.width())/2, y + GAP);
			sep1.size(width, 1);
			sep1.y = title.bottom() + 3*GAP;

			float pos = sep1.y + 1 + GAP;
			if (chkUpdates != null) {
				chkUpdates.setRect(0, pos, width, BTN_HEIGHT);
				pos = chkUpdates.bottom();
			}

			if (chkBetas != null){
				chkBetas.setRect(0, pos + GAP, width, BTN_HEIGHT);
				pos = chkBetas.bottom();
			}

			if (chkWifi != null){
				chkWifi.setRect(0, pos + GAP, width, BTN_HEIGHT);
				pos = chkWifi.bottom();
			}

			pos = layoutExtraRows(extraRows, pos, width);

			height = pos;

		}
	}

	private static class AudioTab extends Component {

		RenderedTextBlock title;
		ColorBlock sep1;
		OptionSlider optMusic;
		CheckBox chkMusicMute;
		ColorBlock sep2;
		OptionSlider optSFX;
		CheckBox chkMuteSFX;
		ColorBlock sep3;
		CheckBox chkIgnoreSilent;
		CheckBox chkMusicBG;

		@Override
		protected void createChildren() {
			title = PixelScene.renderTextBlock(Messages.get(this, "title"), 9);
			title.hardlight(TITLE_COLOR);
			add(title);

			sep1 = new ColorBlock(1, 1, 0xFF000000);
			add(sep1);

			optMusic = new OptionSlider(Messages.get(this, "music_vol"), "0", "10", 0, 10) {
				@Override
				protected void onChange() {
					VDSettings.musicVol(getSelectedValue());
				}
			};
			optMusic.setSelectedValue(VDSettings.musicVol());
			add(optMusic);

			chkMusicMute = new CheckBox(Messages.get(this, "music_mute")){
				@Override
				protected void onClick() {
					super.onClick();
					VDSettings.music(!checked());
				}
			};
			chkMusicMute.checked(!VDSettings.music());
			add(chkMusicMute);

			sep2 = new ColorBlock(1, 1, 0xFF000000);
			add(sep2);

			optSFX = new OptionSlider(Messages.get(this, "sfx_vol"), "0", "10", 0, 10) {
				@Override
				protected void onChange() {
					VDSettings.SFXVol(getSelectedValue());
					if (Random.Int(100) == 0){
						Sample.INSTANCE.play(Assets.Sounds.MIMIC);
					} else {
						Sample.INSTANCE.play(Random.oneOf(Assets.Sounds.GOLD,
								Assets.Sounds.HIT,
								Assets.Sounds.ITEM,
								Assets.Sounds.SHATTER,
								Assets.Sounds.EVOKE,
								Assets.Sounds.SECRET));
					}
				}
			};
			optSFX.setSelectedValue(VDSettings.SFXVol());
			add(optSFX);

			chkMuteSFX = new CheckBox( Messages.get(this, "sfx_mute") ) {
				@Override
				protected void onClick() {
					super.onClick();
					VDSettings.soundFx(!checked());
					Sample.INSTANCE.play( Assets.Sounds.CLICK );
				}
			};
			chkMuteSFX.checked(!VDSettings.soundFx());
			add( chkMuteSFX );

			if (DeviceCompat.isiOS()){

				sep3 = new ColorBlock(1, 1, 0xFF000000);
				add(sep3);

				chkIgnoreSilent = new CheckBox( Messages.get(this, "ignore_silent") ){
					@Override
					protected void onClick() {
						super.onClick();
						VDSettings.ignoreSilentMode(checked());
					}
				};
				chkIgnoreSilent.checked(VDSettings.ignoreSilentMode());
				add(chkIgnoreSilent);

			} else if (DeviceCompat.isDesktop()){

				sep3 = new ColorBlock(1, 1, 0xFF000000);
				add(sep3);

				chkMusicBG = new CheckBox( Messages.get(this, "music_bg") ){
					@Override
					protected void onClick() {
						super.onClick();
						VDSettings.playMusicInBackground(checked());
					}
				};
				chkMusicBG.checked(VDSettings.playMusicInBackground());
				add(chkMusicBG);
			}
		}

		@Override
		protected void layout() {
			title.setPos((width - title.width())/2, y + GAP);
			sep1.size(width, 1);
			sep1.y = title.bottom() + 3*GAP;

			if (width > 200) {
				optMusic.setRect(0, sep1.y + 1 + GAP, width/2-1, SLIDER_HEIGHT);
				chkMusicMute.setRect(0, optMusic.bottom() + GAP, width/2-1, BTN_HEIGHT);

				sep2.size(width, 1);
				sep2.y = sep1.y; //just have them overlap

				optSFX.setRect(optMusic.right()+2, sep2.y + 1 + GAP, width/2-1, SLIDER_HEIGHT);
				chkMuteSFX.setRect(chkMusicMute.right()+2, optSFX.bottom() + GAP, width/2-1, BTN_HEIGHT);

			} else {
				optMusic.setRect(0, sep1.y + 1 + GAP, width, SLIDER_HEIGHT);
				chkMusicMute.setRect(0, optMusic.bottom() + GAP, width, BTN_HEIGHT);

				sep2.size(width, 1);
				sep2.y = chkMusicMute.bottom() + GAP;

				optSFX.setRect(0, sep2.y + 1 + GAP, width, SLIDER_HEIGHT);
				chkMuteSFX.setRect(0, optSFX.bottom() + GAP, width, BTN_HEIGHT);
			}

			height = chkMuteSFX.bottom();

			if (chkIgnoreSilent != null){
				sep3.size(width, 1);
				sep3.y = chkMuteSFX.bottom() + GAP;

				chkIgnoreSilent.setRect(0, sep3.y + 1 + GAP, width, BTN_HEIGHT);
				height = chkIgnoreSilent.bottom();
			} else if (chkMusicBG != null){
				sep3.size(width, 1);
				sep3.y = chkMuteSFX.bottom() + GAP;

				chkMusicBG.setRect(0, sep3.y + 1 + GAP, width, BTN_HEIGHT);
				height = chkMusicBG.bottom();
			}
		}

	}

	private static class LangsTab extends Component{

		final static int COLS_P = 3;
		final static int COLS_L = 6;

		final static int BTN_HEIGHT = 11;

		RenderedTextBlock title;
		ColorBlock sep1;
		RenderedTextBlock txtLangInfo;
		ColorBlock sep2;
		RedButton[] lanBtns;
		ColorBlock sep3;
		RenderedTextBlock txtTranifex;
		RedButton btnCredits;

		@Override
		protected void createChildren() {
			title = PixelScene.renderTextBlock(Messages.get(this, "title"), 9);
			title.hardlight(TITLE_COLOR);
			add(title);

			sep1 = new ColorBlock(1, 1, 0xFF000000);
			add(sep1);

			final ArrayList<Languages> langs = new ArrayList<>(Arrays.asList(Languages.values()));

			Languages nativeLang = Languages.matchLocale(Locale.getDefault());
			if (langs.contains(nativeLang)) {
				langs.remove(nativeLang);
				//move the native language to the top.
				langs.add(0, nativeLang);
			}

			final Languages currLang = Messages.lang();

			txtLangInfo = PixelScene.renderTextBlock(6);
			String info = "_" + Messages.titleCase(currLang.nativeName()) + "_ - ";
			if (currLang == Languages.KOREAN) info += Messages.get(this, "original");
			else if (currLang == Languages.ENGLISH) info += Messages.get(this, "translated");
			else if (currLang.status() == Languages.Status.O_COMPLETE) info += Messages.get(this, "completed");
			else if (currLang.status() == Languages.Status.__UNREVIEW) info += Messages.get(this, "unreviewed");
			else if (currLang.status() == Languages.Status.X_UNFINISH) info += Messages.get(this, "unfinished");
			info += "\n\n" + Messages.get(this, "report");
			txtLangInfo.text(info);

			if (currLang.status() == Languages.Status.__UNREVIEW) txtLangInfo.setHightlighting(true, CharSprite.WARNING);
			else if (currLang.status() == Languages.Status.X_UNFINISH) txtLangInfo.setHightlighting(true, CharSprite.NEGATIVE);
			add(txtLangInfo);

			sep2 = new ColorBlock(1, 1, 0xFF000000);
			add(sep2);

			lanBtns = new RedButton[langs.size()];
			for (int i = 0; i < langs.size(); i++){
				final int langIndex = i;
				RedButton btn = new RedButton(Messages.titleCase(langs.get(i).nativeName()), 6){
					@Override
					public void update() {
						super.update();
						if (LanguageNews.unseen(langs.get(langIndex))) textColor(Extras.newSettingColor());
					}

					@Override
					protected void onClick() {
						super.onClick();
						LanguageNews.see(langs.get(langIndex));
						Messages.setup(langs.get(langIndex));
						VanishedDungeon.seamlessResetScene(new Game.SceneChangeCallback() {
							@Override
							public void beforeCreate() {
								VDSettings.language(langs.get(langIndex));
								GameLog.wipe();
								Game.platform.resetGenerators();
							}
							@Override
							public void afterCreate() {
								//do nothing
							}
						});
					}
				};
				if (currLang == langs.get(i)){
					btn.textColor(TITLE_COLOR);
				} else {
					switch (langs.get(i).status()) {
						case X_UNFINISH:
							btn.textColor(0x888888);
							break;
						case __UNREVIEW:
							btn.textColor(0xBBBBBB);
							break;
					}
				}
				lanBtns[i] = btn;
				add(btn);
			}

			sep3 = new ColorBlock(1, 1, 0xFF000000);
			add(sep3);

			//영어는 원작 영어 원문을, 한국어는 원작 자원봉사 번역을 일부 가져왔다
			txtTranifex = PixelScene.renderTextBlock(5);
			txtTranifex.text(Messages.get(this, currLang == Languages.ENGLISH ? "spd_source" : "transifex"));
			add(txtTranifex);

			if (currLang != Languages.ENGLISH) {
				String credText = Messages.titleCase(Messages.get(this, "credits"));
				btnCredits = new RedButton(credText, credText.length() > 9 ? 6 : 9) {
					@Override
					protected void onClick() {
						super.onClick();
						String[] reviewers = currLang.reviewers();
						String[] translators = currLang.translators();

						int totalCredits = 2*reviewers.length + translators.length;
						int totalTokens = 2*totalCredits; //for spaces

						//additional space for titles, and newline chars
						if (reviewers.length > 0) totalTokens+=6;
						totalTokens +=4;

						String[] entries = new String[totalTokens];
						int index = 0;
						if (reviewers.length > 0){
							entries[0] = "_";
							entries[1] = Messages.titleCase(Messages.get(LangsTab.this, "reviewers"));
							entries[2] = "_";
							entries[3] = "\n";
							index = 4;
							for (int i = 0; i < reviewers.length; i++){
								entries[index] = reviewers[i];
								if (i < reviewers.length-1) entries[index] += ", ";
								entries[index+1] = " ";
								index += 2;
							}
							entries[index] = "\n";
							entries[index+1] = "\n";
							index += 2;
						}

						entries[index] = "_";
						entries[index+1] = Messages.titleCase(Messages.get(LangsTab.this, "translators"));
						entries[index+2] = "_";
						entries[index+3] = "\n";
						index += 4;

						//reviewers are also shown as translators
						for (int i = 0; i < reviewers.length; i++){
							entries[index] = reviewers[i];
							if (i < reviewers.length-1 || translators.length > 0) entries[index] += ", ";
							entries[index+1] = " ";
							index += 2;
						}

						for (int i = 0; i < translators.length; i++){
							entries[index] = translators[i];
							if (i < translators.length-1) entries[index] += ", ";
							entries[index+1] = " ";
							index += 2;
						}

						Window credits = new Window(0, 0, Chrome.get(Chrome.Type.TOAST)){
							@Override
							protected boolean hasCloseButton() {
								return false;
							}
						};

						int w = PixelScene.landscape() ? 120 : 80;
						if (totalCredits >= 25) w *= 1.5f;

						RenderedTextBlock title = PixelScene.renderTextBlock(9);
						title.text(Messages.titleCase(Messages.get(LangsTab.this, "credits")), w);
						title.hardlight(TITLE_COLOR);
						title.setPos((w - title.width()) / 2, 0);
						credits.add(title);

						RenderedTextBlock text = PixelScene.renderTextBlock(7);
						text.maxWidth(w);
						text.tokens(entries);

						text.setPos(0, title.bottom() + 4);
						credits.add(text);

						credits.resize(w, (int) text.bottom() + 2);
						VanishedDungeon.scene().addToFront(credits);
					}
				};
				add(btnCredits);
			}

		}

		@Override
		protected void layout() {
			title.setPos((width - title.width())/2, y + GAP);
			sep1.size(width, 1);
			sep1.y = title.bottom() + 3*GAP;

			txtLangInfo.setPos(0, sep1.y + 1 + GAP);
			txtLangInfo.maxWidth((int)width);

			y = txtLangInfo.bottom() + 2*GAP;
			int x = 0;

			sep2.size(width, 1);
			sep2.y = y;
			y += 2;

			int cols = PixelScene.landscape() ? COLS_L : COLS_P;
			int btnWidth = (int)Math.floor((width - (cols-1)) / cols);
			for (RedButton btn : lanBtns){
				btn.setRect(x, y, btnWidth, BTN_HEIGHT);
				btn.setPos(x, y);
				x += btnWidth+1;
				if (x + btnWidth > width){
					x = 0;
					y += BTN_HEIGHT+1;
				}
			}
			if (x > 0){
				y += BTN_HEIGHT+1;
			}

			sep3.size(width, 1);
			sep3.y = y;
			y += 2;

			if (btnCredits != null){
				btnCredits.setSize(btnCredits.reqWidth() + 2, 16);
				btnCredits.setPos(width - btnCredits.width(), y);

				txtTranifex.setPos(0, y);
				txtTranifex.maxWidth((int)btnCredits.left());

				height = Math.max(btnCredits.bottom(), txtTranifex.bottom());
			} else {
				txtTranifex.setPos(0, y);
				txtTranifex.maxWidth((int)width);

				height = txtTranifex.bottom();
			}

		}
	}
}
