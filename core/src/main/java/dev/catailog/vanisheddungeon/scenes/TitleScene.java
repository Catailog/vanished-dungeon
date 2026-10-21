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
import dev.catailog.vanisheddungeon.Badges;
import dev.catailog.vanisheddungeon.Chrome;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.GamesInProgress;
import dev.catailog.vanisheddungeon.SPDSettings;
import dev.catailog.vanisheddungeon.ShatteredPixelDungeon;
import dev.catailog.vanisheddungeon.TestMode;
import dev.catailog.vanisheddungeon.effects.BannerSprites;
import dev.catailog.vanisheddungeon.messages.Languages;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.services.updates.AvailableUpdateData;
import dev.catailog.vanisheddungeon.services.updates.Updates;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.ui.ExitButton;
import dev.catailog.vanisheddungeon.ui.IconButton;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.StyledButton;
import dev.catailog.vanisheddungeon.ui.TitleBackground;
import dev.catailog.vanisheddungeon.ui.Window;
import dev.catailog.vanisheddungeon.utils.ContactMail;
import dev.catailog.vanisheddungeon.windows.WndLegacy;
import dev.catailog.vanisheddungeon.windows.WndMessage;
import dev.catailog.vanisheddungeon.windows.WndOptions;
import dev.catailog.vanisheddungeon.windows.WndSettings;
import dev.catailog.vanisheddungeon.windows.WndVictoryCongrats;
import com.watabou.glwrap.Blending;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.tweeners.Tweener;
import com.watabou.utils.ColorMath;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.GameMath;
import com.watabou.utils.RectF;

import java.util.Date;

public class TitleScene extends PixelScene {

	private Image title;

	private StyledButton btnPlay;
	private StyledButton btnLegacy;
	private StyledButton btnSupport;
	private StyledButton btnRankings;
	private StyledButton btnJournal;
	private StyledButton btnChanges;
	private StyledButton btnSettings;
	private StyledButton btnAbout;

	private BitmapText version;
	private IconButton btnFade;
	private IconButton btnFeedback;
	private ExitButton btnExit;

	@Override
	public void create() {
		
		super.create();

		Music.INSTANCE.playTracks(
				new String[]{Assets.Music.THEME_1, Assets.Music.THEME_2},
				new float[]{1, 1},
				false);

		uiCamera.visible = false;
		
		int w = Camera.main.width;
		int h = Camera.main.height;

		RectF insets = getCommonInsets();

		TitleBackground BG = new TitleBackground( w, h );
		add( BG );

		w -= insets.left + insets.right;
		h -= insets.top + insets.bottom;

		title = BannerSprites.get( landscape() ? BannerSprites.Type.TITLE_LAND : BannerSprites.Type.TITLE_PORT);
		add( title );

		float topRegion = Math.max(title.height - 6, h*0.45f);

		title.x = insets.left + (w - title.width()) / 2f;
		title.y = insets.top + 2 + (topRegion - title.height()) / 2f;

		align(title);

		final Image glow = new Image( Assets.Interfaces.BANNERS ){
			private float time = 0;
			@Override
			public void update() {
				super.update();
				am = Math.max( 0f, (float)Math.sin( time += Game.elapsed ) );
				am = Math.min( am, title.am );
			}
			@Override
			public void draw() {
				Blending.setLightMode();
				super.draw();
				Blending.setNormalMode();
			}
		};
		glow.frame( BannerSprites.get( BannerSprites.Type.TITLE_GLOW ).frame() );
		glow.x = title.x + (title.width() - glow.width()) / 2f;
		glow.y = title.y;
		add( glow );

		final Chrome.Type GREY_TR = Chrome.Type.GREY_BUTTON_TR;
		
		btnPlay = new StyledButton(GREY_TR, Messages.get(this, "enter")){
			@Override
			protected void onClick() {
				if (GamesInProgress.checkAll().size() == 0){
					GamesInProgress.selectedClass = null;
					GamesInProgress.curSlot = 1;
					ShatteredPixelDungeon.switchScene(HeroSelectScene.class);
				} else {
					ShatteredPixelDungeon.switchNoFade( StartScene.class );
				}
			}
			
			@Override
			protected boolean onLongClick() {
				//making it easier to start runs quickly while debugging
				if (DeviceCompat.isDebug()) {
					GamesInProgress.selectedClass = null;
					GamesInProgress.curSlot = 1;
					ShatteredPixelDungeon.switchScene(HeroSelectScene.class);
					return true;
				}
				return super.onLongClick();
			}
		};
		btnPlay.icon(Icons.get(Icons.ENTER));
		add(btnPlay);

		btnLegacy = new StyledButton(GREY_TR, Messages.get(this, "legacy")){
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.scene().add(new WndLegacy());
			}
		};
		btnLegacy.icon(Icons.get(Icons.OBOL));
		btnLegacy.textColor(Window.TITLE_COLOR);
		add(btnLegacy);

		btnRankings = new StyledButton(GREY_TR,Messages.get(this, "rankings")){
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.switchNoFade( RankingsScene.class );
			}
		};
		btnRankings.icon(Icons.get(Icons.RANKINGS));
		add(btnRankings);
		Dungeon.daily = Dungeon.dailyReplay = false;

		btnJournal = new StyledButton(GREY_TR, Messages.get(this, "journal")){
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.switchNoFade( JournalScene.class );
			}
		};
		btnJournal.icon(Icons.get(Icons.JOURNAL));
		add(btnJournal);

		if (Updates.supportsUpdatePrompts()) {
			btnSupport = new SupportButton(GREY_TR, Messages.get(this, "support"));
			add(btnSupport);

			btnChanges = new ChangesButton(GREY_TR, Messages.get(this, "update"));
			btnChanges.icon(Icons.get(Icons.CHANGES));
			btnChanges.visible = false;
			add(btnChanges);
		}

		btnSettings = new SettingsButton(GREY_TR, Messages.get(this, "settings"));
		add(btnSettings);

		btnAbout = new StyledButton(GREY_TR, Messages.get(this, "about")){
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.switchScene( AboutScene.class );
			}
		};
		btnAbout.icon(Icons.get(Icons.VD));
		add(btnAbout);
		
		final int BTN_HEIGHT = 20;
		int GAP = (int)(h - topRegion - ((landscape() ? 3 : 4) + (btnSupport != null ? 1 : 0))*BTN_HEIGHT)/3;
		GAP /= landscape() ? 3 : 5;
		GAP = Math.max(GAP, 2);

		float buttonAreaWidth = landscape() ? PixelScene.MIN_WIDTH_L-6 : PixelScene.MIN_WIDTH_P-2;
		float btnAreaLeft = insets.left + (w - buttonAreaWidth) / 2f;
		float half = (buttonAreaWidth/2)-1;
		if (landscape()) {
			btnPlay.setRect(btnAreaLeft, insets.top + topRegion+GAP, half, BTN_HEIGHT);
			align(btnPlay);
			btnLegacy.setRect(btnPlay.right()+2, btnPlay.top(), half, BTN_HEIGHT);
		} else {
			btnPlay.setRect(btnAreaLeft, insets.top + topRegion+GAP, buttonAreaWidth, BTN_HEIGHT);
			align(btnPlay);
			btnLegacy.setRect(btnPlay.left(), btnPlay.bottom()+GAP, buttonAreaWidth, BTN_HEIGHT);
		}
		float nextRow = btnLegacy.bottom()+GAP;
		if (btnSupport != null) {
			btnSupport.setRect(btnAreaLeft, nextRow, buttonAreaWidth, BTN_HEIGHT);
			btnChanges.setRect(btnAreaLeft+half+2, nextRow, half, BTN_HEIGHT);
			nextRow = btnSupport.bottom()+GAP;
		}
		btnRankings.setRect(btnAreaLeft, nextRow, half, BTN_HEIGHT);
		btnJournal.setRect(btnRankings.right()+2, btnRankings.top(), half, BTN_HEIGHT);
		btnSettings.setRect(btnRankings.left(), btnRankings.bottom()+GAP, half, BTN_HEIGHT);
		btnAbout.setRect(btnSettings.right()+2, btnSettings.top(), half, BTN_HEIGHT);

		version = new BitmapText( "v" + Game.version, pixelFont);
		version.measure();
		version.hardlight( 0x888888 );
		version.x = insets.left + w - version.width() - (DeviceCompat.isDesktop() ? 4 : 8);
		version.y = insets.top + h - version.height() - (DeviceCompat.isDesktop() ? 2 : 4);
		add( version );

		btnFade = new IconButton(Icons.CHEVRON.get()){
			@Override
			protected void onClick() {
				enable(false);
				parent.add(new Tweener(parent, 0.5f) {
					@Override
					protected void updateValues(float progress) {
						if (!btnFade.active) {
							uiAlpha = 1 - progress;
							updateFade();
						}
					}
				});
			}
		};
		btnFade.icon().originToCenter();
		btnFade.icon().angle = 180f;
		btnFade.setRect(btnAreaLeft + (buttonAreaWidth-16)/2, camera.main.height - 16 - insets.bottom, 16, 16);
		add(btnFade);

		PointerArea fadeResetter = new PointerArea(0, 0, Camera.main.width, Camera.main.height){
			@Override
			public boolean onSignal(PointerEvent event) {
				if (event != null && event.type == PointerEvent.Type.UP && !btnPlay.active){
					parent.add(new Tweener(parent, 0.5f) {
						@Override
						protected void updateValues(float progress) {
							uiAlpha = progress;
							updateFade();
							if (progress >= 1){
								btnFade.enable(true);
							}
						}
					});
				}
				return false;
			}
		};
		add(fadeResetter);

		if (DeviceCompat.isDesktop()) {
			btnExit = new ExitButton();
			btnExit.setPos( w - btnExit.width(), 0 );
			add( btnExit );
		}

		btnFeedback = new IconButton( Icons.get( Icons.BUG ) ) {
			@Override
			protected void onClick() {
				String body = Messages.get(TitleScene.class, "feedback_body") + "\n\n\n\nv" + Game.version;
				if (!ShatteredPixelDungeon.platform.openURI(ContactMail.composeUrl("[VD][Feedback] v" + Game.version, body))) {
					ContactMail.copyToClipboard(ContactMail.ADDRESS);
					ShatteredPixelDungeon.scene().addToFront(new WndMessage(
							Messages.get(TitleScene.class, "feedback_failed", ContactMail.ADDRESS)));
				}
			}

			@Override
			protected String hoverText() {
				return Messages.get(TitleScene.class, "feedback");
			}
		};
		btnFeedback.setRect( insets.left, insets.top, 20, 20 );
		add( btnFeedback );

		if (TestMode.ENABLED) {
			IconButton btnDebug = new IconButton( Icons.get( Icons.WARNING ) ) {
				@Override
				protected void onClick() {
					ShatteredPixelDungeon.scene().add( TestMode.titleDebugWindow() );
				}
			};
			btnDebug.setRect( btnFeedback.right(), insets.top, 16, 16 );
			add( btnDebug );
		}

		Badges.loadGlobal();
		//if (Badges.isUnlocked(Badges.Badge.VICTORY) && !SPDSettings.victoryNagged()) {
		//	SPDSettings.victoryNagged(true);
		//	add(new WndVictoryCongrats());
		//}

		fadeIn();
	}

	@Override
	public void update() {
		super.update();

		if (btnChanges != null && !btnChanges.visible && Updates.updateAvailable()){
			btnChanges.visible = true;
			btnSupport.setSize(btnChanges.width(), btnSupport.height());
		}
	}

	private float uiAlpha;

	public void updateFade() {
		float alpha = GameMath.gate(0f, uiAlpha, 1f);

		title.am = alpha;

		btnPlay.enable(alpha != 0);
		btnLegacy.enable(alpha != 0);
		btnRankings.enable(alpha != 0);
		btnJournal.enable(alpha != 0);
		btnSettings.enable(alpha != 0);
		btnAbout.enable(alpha != 0);

		btnPlay.alpha(alpha);
		btnLegacy.alpha(alpha);
		btnRankings.alpha(alpha);
		btnJournal.alpha(alpha);
		btnSettings.alpha(alpha);
		btnAbout.alpha(alpha);

		version.alpha(alpha);
		btnFade.icon().alpha(alpha);
		btnFeedback.enable(alpha != 0);
		if (btnSupport != null){
			btnSupport.enable(alpha != 0);
			btnSupport.alpha(alpha);
			btnChanges.enable(alpha != 0);
			btnChanges.alpha(alpha);
		}
		btnFeedback.icon().alpha(alpha);
		if (btnExit != null){
			btnExit.enable(alpha != 0);
			btnExit.icon().alpha(alpha);
		}

	}

	private static class ChangesButton extends StyledButton {

		public ChangesButton( Chrome.Type type, String label ){
			super(type, label);
			if (SPDSettings.updates()) Updates.checkForUpdate();
		}

		boolean updateShown = false;

		@Override
		public void update() {
			super.update();

			if (!updateShown && Updates.updateAvailable()){
				updateShown = true;
				text(Messages.get(TitleScene.class, "update"));
			}

			if (updateShown){
				textColor(ColorMath.interpolate( 0xFFFFFF, Window.SHPX_COLOR, 0.5f + (float)Math.sin(Game.timeTotal*5)/2f));
			}
		}

		@Override
		protected void onClick() {
			AvailableUpdateData update = Updates.updateData();

			ShatteredPixelDungeon.scene().addToFront( new WndOptions(
					Icons.get(Icons.CHANGES),
					update.versionName == null ? Messages.get(this,"title") : Messages.get(this,"versioned_title", update.versionName),
					update.desc == null ? Messages.get(this,"desc") : update.desc(Messages.lang().code()),
					Messages.get(this,"update")
			) {
				@Override
				protected void onSelect(int index) {
					Updates.launchUpdate(Updates.updateData());
				}
			});
		}

	}

	private static class SupportButton extends StyledButton {

		public SupportButton( Chrome.Type type, String label ){
			super(type, label);
			icon(Icons.get(Icons.GOLD));
			textColor(Window.TITLE_COLOR);
		}

		@Override
		protected void onClick() {
			ShatteredPixelDungeon.switchNoFade( SupporterScene.class );
		}
	}

	private static class SettingsButton extends StyledButton {

		public SettingsButton( Chrome.Type type, String label ){
			super(type, label);
			if (Messages.lang().status() == Languages.Status.X_UNFINISH){
				icon(Icons.get(Icons.LANGS));
				icon.hardlight(1.5f, 0, 0);
			} else {
				icon(Icons.get(Icons.PREFS));
			}
		}

		@Override
		public void update() {
			super.update();

			if (Messages.lang().status() == Languages.Status.X_UNFINISH){
				textColor(ColorMath.interpolate( 0xFFFFFF, CharSprite.NEGATIVE, 0.5f + (float)Math.sin(Game.timeTotal*5)/2f));
			}
		}

		@Override
		protected void onClick() {
			if (Messages.lang().status() == Languages.Status.X_UNFINISH){
				WndSettings.last_index = 5;
			}
			ShatteredPixelDungeon.scene().add(new WndSettings());
		}
	}
}
