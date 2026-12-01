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
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.GamesInProgress;
import dev.catailog.vanisheddungeon.VDSettings;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.TestMode;
import dev.catailog.vanisheddungeon.effects.BannerSprites;
import dev.catailog.vanisheddungeon.journal.Document;
import dev.catailog.vanisheddungeon.messages.Languages;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.services.updates.AvailableUpdateData;
import dev.catailog.vanisheddungeon.services.updates.Updates;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.ui.ExitButton;
import dev.catailog.vanisheddungeon.ui.IconButton;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.TitleBackground;
import dev.catailog.vanisheddungeon.ui.TitleButton;
import dev.catailog.vanisheddungeon.ui.Window;
import dev.catailog.vanisheddungeon.utils.ContactMail;
import dev.catailog.vanisheddungeon.windows.WndError;
import dev.catailog.vanisheddungeon.windows.WndHardNotification;
import dev.catailog.vanisheddungeon.windows.WndMessage;
import dev.catailog.vanisheddungeon.windows.WndOptions;
import dev.catailog.vanisheddungeon.windows.WndSettings;
import dev.catailog.vanisheddungeon.windows.WndTitledMessage;
import dev.catailog.vanisheddungeon.windows.WndVictoryCongrats;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.ColorMath;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.FileUtils;
import com.watabou.utils.GameMath;
import com.watabou.utils.RectF;


public class TitleScene extends PixelScene {

	private Image title;

	private ColorBlock panel;
	private static final float PANEL_ALPHA = 0.82f;

	private static final int LOGO_TOP = 26;
	private static final int LOGO_HEIGHT = 80;
	private static final int LOGO_WIDTH = 128;

	private TitleButton btnPlay;
	private TitleButton btnSupport;
	private TitleButton btnHistory;
	private TitleButton btnRankings;
	private TitleButton btnJournal;
	private TitleButton btnChanges;
	private TitleButton btnSettings;
	private TitleButton btnAbout;

	private BitmapText version;
	private IconButton btnFeedback;
	private ExitButton btnExit;

	private static boolean checkedTempFiles = false;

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

		boolean wide = landscape();
		float panelWidth = wide ? GameMath.gate(110, w*0.36f, 150) : 0;
		float logoArea = w - panelWidth;

		//화면 픽셀에 딱 맞는 배율만 써서 글자 픽셀 크기가 들쭉날쭉하지 않게 함
		float logoScale = Math.min(wide ? 1.34f : 1f, (logoArea - 8) / LOGO_WIDTH);
		logoScale = Math.max(1, Math.round(logoScale * Camera.main.zoom)) / Camera.main.zoom;
		title.scale.set(logoScale);

		float logoTop = LOGO_TOP * logoScale;
		float logoHeight = LOGO_HEIGHT * logoScale;
		title.x = insets.left + (logoArea - title.width()) / 2f;
		title.y = (wide ? insets.top + (h - logoHeight) / 2f : insets.top + h * 0.07f) - logoTop;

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
		glow.scale.set(logoScale);
		glow.x = title.x + (title.width() - glow.width()) / 2f;
		glow.y = title.y;
		add( glow );

		if (wide) {
			panel = new ColorBlock(panelWidth + insets.right, Camera.main.height, 0xFF060810);
			panel.x = Camera.main.width - panel.width();
			panel.am = PANEL_ALPHA;
			add(panel);
		}

		btnPlay = new TitleButton(Messages.get(this, "start"), Icons.get(Icons.ENTER)){
			@Override
			protected void onClick() {
				if (VDSettings.dungeonIntroSeen()){
					enterDungeon();
					return;
				}
				VDSettings.dungeonIntroSeen(true);
				VanishedDungeon.scene().addToFront(new WndTitledMessage(
						Icons.get(Icons.ENTER),
						Document.INTROS.pageTitle(0),
						Document.INTROS.pageBody(0)){
					@Override
					public void hide() {
						super.hide();
						enterDungeon();
					}
				});
			}
			
			@Override
			protected boolean onLongClick() {
				//making it easier to start runs quickly while debugging
				if (DeviceCompat.isDebug()) {
					GamesInProgress.selectedClass = null;
					GamesInProgress.curSlot = 1;
					VanishedDungeon.switchScene(HeroSelectScene.class);
					return true;
				}
				return super.onLongClick();
			}
		};
		add(btnPlay);

		btnRankings = new TitleButton(Messages.get(this, "rankings"), Icons.get(Icons.RANKINGS)){
			@Override
			protected void onClick() {
				VanishedDungeon.switchNoFade( RankingsScene.class );
			}
		};
		add(btnRankings);
		Dungeon.daily = Dungeon.dailyReplay = false;

		btnJournal = new TitleButton(Messages.get(this, "journal"), Icons.get(Icons.JOURNAL)){
			@Override
			protected void onClick() {
				VanishedDungeon.switchNoFade( JournalScene.class );
			}
		};
		add(btnJournal);

		if (Updates.supportsUpdatePrompts()) {
			btnSupport = new SupportButton(Messages.get(this, "support"));
			add(btnSupport);

			btnChanges = new ChangesButton(Messages.get(this, "update"));
			btnChanges.visible = false;
			add(btnChanges);
		}

		btnSettings = new SettingsButton(Messages.get(this, "settings"));
		add(btnSettings);

		btnAbout = new TitleButton(Messages.get(this, "about"), Icons.get(Icons.ABOUT)){
			@Override
			protected void onClick() {
				VanishedDungeon.switchScene( AboutScene.class );
			}
		};
		add(btnAbout);

		btnHistory = new HistoryButton(Messages.get(this, "changelog"));
		add(btnHistory);

		TitleButton[] rows = btnSupport != null
				? new TitleButton[]{btnPlay, btnSupport, btnJournal, btnRankings, btnHistory, btnSettings, btnAbout}
				: new TitleButton[]{btnPlay, btnJournal, btnRankings, btnHistory, btnSettings, btnAbout};

		final int ROW_GAP = 2;
		final int BOTTOM_ROOM = 16;

		float listTop = wide ? insets.top + BOTTOM_ROOM : title.y + logoTop + logoHeight + 6;
		float listSpace = insets.top + h - BOTTOM_ROOM - listTop;
		float rowHeight = GameMath.gate(14, (float)Math.floor((listSpace - ROW_GAP*(rows.length-1)) / rows.length), wide ? 22 : 20);
		float listHeight = rowHeight*rows.length + ROW_GAP*(rows.length-1);

		float buttonAreaWidth = wide ? panelWidth - 12 : Math.min(w - 14, 122);
		float btnAreaLeft = wide
				? insets.left + logoArea + (panelWidth - buttonAreaWidth) / 2f
				: insets.left + (w - buttonAreaWidth) / 2f;

		float spare = Math.max(0, listSpace - listHeight);
		if (!wide) {
			title.y += spare * 0.4f;
			align(title);
			glow.y = title.y;
		}
		float widestText = 0;
		for (TitleButton row : rows){
			widestText = Math.max(widestText, row.textWidth());
		}

		float rowY = listTop + spare * (wide ? 0.5f : 0.55f);
		for (TitleButton row : rows){
			row.setRect(btnAreaLeft, rowY, buttonAreaWidth, rowHeight);
			row.centerContent(widestText);
			rowY += rowHeight + ROW_GAP;
		}
		if (btnChanges != null){
			float half = (buttonAreaWidth - ROW_GAP) / 2f;
			btnChanges.setRect(btnAreaLeft + half + ROW_GAP, btnSupport.top(), half, btnSupport.height());
			btnChanges.centerContent(btnChanges.textWidth());
		}

		version = new BitmapText( "v" + Game.version, pixelFont);
		version.measure();
		version.hardlight( 0x888888 );
		version.x = insets.left + w - version.width() - (DeviceCompat.isDesktop() ? 4 : 8);
		version.y = insets.top + h - version.height() - (DeviceCompat.isDesktop() ? 2 : 4);
		add( version );

		if (DeviceCompat.isDesktop()) {
			btnExit = new ExitButton();
			btnExit.setPos( w - btnExit.width(), 0 );
			add( btnExit );
		}

		btnFeedback = new IconButton( Icons.get( Icons.BUG ) ) {
			@Override
			protected void onClick() {
				String body = Messages.get(TitleScene.class, "feedback_body") + "\n\n\n\nv" + Game.version;
				if (!VanishedDungeon.platform.openURI(ContactMail.composeUrl("[VD][Feedback] v" + Game.version, body))) {
					ContactMail.copyToClipboard(ContactMail.ADDRESS);
					VanishedDungeon.scene().addToFront(new WndMessage(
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
					VanishedDungeon.scene().add( TestMode.titleDebugWindow() );
				}
			};
			btnDebug.setRect( btnFeedback.right(), insets.top, 16, 16 );
			add( btnDebug );
		}

		if (!checkedTempFiles) {
			checkedTempFiles = true;
			if (FileUtils.cleanTempFiles()) {
				add(new WndHardNotification(Icons.get(Icons.WARNING),
						Messages.get(WndError.class, "title"),
						Messages.get(this, "save_warning"),
						Messages.get(this, "continue"),
						5));
			}
		}

		Badges.loadGlobal();
		//if (Badges.isUnlocked(Badges.Badge.VICTORY) && !VDSettings.victoryNagged()) {
		//	VDSettings.victoryNagged(true);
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

		if (!updatePrompted && Updates.updateAvailable()){
			updatePrompted = true;
			showUpdate();
		}
	}

	//새 판을 찾으면 게임을 켤 때마다 한 번만 바로 묻는다. 나중에를 골라도 업데이트 단추로 다시 열 수 있다
	private static boolean updatePrompted = false;

	private static void showUpdate(){
		AvailableUpdateData update = Updates.updateData();

		VanishedDungeon.scene().addToFront( new WndOptions(
				Icons.get(Icons.UPDATE),
				update.versionName == null ? Messages.get(ChangesButton.class,"title") : Messages.get(ChangesButton.class,"versioned_title", update.versionName),
				update.desc == null ? Messages.get(ChangesButton.class,"desc") : update.desc(Messages.lang().code()),
				Messages.get(ChangesButton.class,"update"),
				Messages.get(ChangesButton.class,"later")
		) {
			@Override
			protected void onSelect(int index) {
				if (index == 0) Updates.launchUpdate(Updates.updateData());
			}
		});
	}

	private static void enterDungeon(){
		if (GamesInProgress.checkAll().size() == 0){
			GamesInProgress.selectedClass = null;
			GamesInProgress.curSlot = 1;
			VanishedDungeon.switchScene(HeroSelectScene.class);
		} else {
			VanishedDungeon.switchNoFade( StartScene.class );
		}
	}

	private static class ChangesButton extends TitleButton {

		public ChangesButton( String label ){
			super(label, Icons.get(Icons.UPDATE));
			if (VDSettings.updates()) Updates.checkForUpdate();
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
			showUpdate();
		}

	}

	//업데이트를 받은 뒤 처음 켜면 아직 안 본 내역이 있다고 깜빡인다
	private static class HistoryButton extends TitleButton {

		private final boolean unseen;

		public HistoryButton( String label ){
			super(label, Icons.get(Icons.CHANGES));
			int seen = VDSettings.changesSeen();
			if (seen == 0) VDSettings.changesSeen(Game.versionCode);
			unseen = seen != 0 && seen < Game.versionCode;
		}

		@Override
		public void update() {
			super.update();
			if (unseen && VDSettings.changesSeen() < Game.versionCode){
				textColor(ColorMath.interpolate( 0xFFFFFF, Window.SHPX_COLOR, 0.5f + (float)Math.sin(Game.timeTotal*5)/2f));
			}
		}

		@Override
		protected void onClick() {
			VDSettings.changesSeen(Game.versionCode);
			ChangesScene.enter();
		}
	}

	private static class SupportButton extends TitleButton {

		public SupportButton( String label ){
			super(label, Icons.get(Icons.SUPPORT));
		}

		@Override
		protected void onClick() {
			VanishedDungeon.switchNoFade( SupporterScene.class );
		}
	}

	private static class SettingsButton extends TitleButton {

		public SettingsButton( String label ){
			super(label, Icons.get(Icons.PREFS));
			if (Messages.lang().status() == Languages.Status.X_UNFINISH){
				icon(Icons.get(Icons.LANGS));
				icon().hardlight(1.5f, 0, 0);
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
			VanishedDungeon.scene().add(new WndSettings());
		}
	}
}
