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
import dev.catailog.vanisheddungeon.VDSettings;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.Legacy;
import dev.catailog.vanisheddungeon.Rankings;
import dev.catailog.vanisheddungeon.TestMode;
import dev.catailog.vanisheddungeon.effects.BannerSprites;
import dev.catailog.vanisheddungeon.extras.Extras;
import dev.catailog.vanisheddungeon.journal.Document;
import dev.catailog.vanisheddungeon.messages.LanguageNews;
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
import dev.catailog.vanisheddungeon.ui.changelist.ChangeLog;
import dev.catailog.vanisheddungeon.utils.ContactMail;
import dev.catailog.vanisheddungeon.utils.CrashLog;
import dev.catailog.vanisheddungeon.windows.WndCrashReport;
import dev.catailog.vanisheddungeon.windows.WndError;
import dev.catailog.vanisheddungeon.windows.WndHardNotification;
import dev.catailog.vanisheddungeon.windows.WndOptions;
import dev.catailog.vanisheddungeon.windows.WndSettings;
import dev.catailog.vanisheddungeon.windows.WndTitledMessage;
import dev.catailog.vanisheddungeon.windows.WndVictoryCongrats;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.ColorMath;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.GameMath;
import com.watabou.utils.RectF;

import java.util.ArrayList;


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

	@Override
	public void create() {
		
		super.create();

		Legacy.saveIfNeeded();
		Rankings.INSTANCE.saveIfNeeded();

		Music.INSTANCE.playTracks(
				new String[]{Assets.Music.THEME_1, Assets.Music.THEME_2},
				new float[]{1, 1},
				false);

		uiCamera.visible = false;
		
		int w = Camera.main.width;
		int h = Camera.main.height;

		RectF insets = getCommonInsets();

		Group background = Extras.titleBackground( w, h );
		add( background != null ? background : new TitleBackground( w, h ) );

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

		final Image glow = new Image( Chrome.themed( Assets.Interfaces.BANNERS ) ){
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

		Icons.rollJournalRune();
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

		Extras.onTitle();

		if (Updates.supportsUpdatePrompts() || Extras.hasStore()) {
			btnSupport = new SupportButton(Messages.get(this, "support"));
			add(btnSupport);
		}

		btnChanges = new ChangesButton(Messages.get(this, "update"));
		add(btnChanges);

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

		ArrayList<TitleButton[]> rows = new ArrayList<>();
		rows.add(new TitleButton[]{btnPlay});
		rows.add(new TitleButton[]{btnJournal, btnRankings});
		rows.add(new TitleButton[]{btnHistory, btnChanges});
		rows.add(new TitleButton[]{btnSettings, btnAbout});
		if (btnSupport != null) rows.add(new TitleButton[]{btnSupport});

		final int BOTTOM_ROOM = 16;

		float listTop = wide ? insets.top + BOTTOM_ROOM : title.y + logoTop + logoHeight + 6;
		float listSpace = insets.top + h - BOTTOM_ROOM - listTop;
		float rowHeight = GameMath.gate(14, (float)Math.floor((listSpace - ROW_GAP*(rows.size()-1)) / rows.size()), wide ? 22 : 20);
		float listHeight = rowHeight*rows.size() + ROW_GAP*(rows.size()-1);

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
		float half = (buttonAreaWidth - ROW_GAP) / 2f;
		float rowY = listTop + spare * (wide ? 0.5f : 0.55f);
		for (TitleButton[] row : rows){
			for (int i = 0; i < row.length; i++){
				float width = row.length == 1 ? buttonAreaWidth : half;
				row[i].setRect(btnAreaLeft + i * (half + ROW_GAP), rowY, width, rowHeight);
			}
			rowY += rowHeight + ROW_GAP;
		}

		//같은 쪽 반 칸끼리 아이콘이 한 줄로 서도록 가장 긴 글에 맞춰 가운데에 놓는다. 칸을 넘쳐 흐르는 글은 셈에서 뺀다
		float[] widest = new float[2];
		for (TitleButton[] row : rows){
			if (row.length < 2) continue;
			for (int i = 0; i < 2; i++){
				if (row[i].textWidth() <= row[i].textRoom()) widest[i] = Math.max(widest[i], row[i].textWidth());
			}
		}
		for (TitleButton[] row : rows){
			for (int i = 0; i < row.length; i++){
				row[i].centerContent(row.length == 1 ? row[i].textWidth() : widest[i]);
			}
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
					VanishedDungeon.scene().addToFront(feedbackFailedWindow());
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

		if (VanishedDungeon.takeSaveInterrupted()) {
			add(new WndHardNotification(Icons.get(Icons.WARNING),
					Messages.get(WndError.class, "title"),
					Messages.get(this, "save_warning"),
					Messages.get(this, "continue"),
					5));
		}

		CrashLog.continueFinished();
		VanishedDungeon.plainVisuals = false;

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

		if (!crashChecked){
			crashChecked = true;
			if (CrashLog.takePending()) addToFront(new WndCrashReport());
		}

		if (!autoUpdateNoticeChecked){
			autoUpdateNoticeChecked = true;
			if (Updates.supportsBackgroundUpdates() && VDSettings.autoUpdateNoticeSeen() < Game.versionCode){
				VDSettings.autoUpdateNoticeSeen(Game.versionCode);
				addToFront(new WndTitledMessage(Icons.get(Icons.WARNING),
						Messages.get(this, "auto_update_title"), Messages.get(this, "auto_update_desc")));
			}
		}

		if (!updatePrompted && Updates.updateAvailable()){
			updatePrompted = true;
			showUpdate();
		}

		if (!showingWindow()) Extras.onTitleIdle();
	}

	private boolean showingWindow() {
		for (Gizmo g : members) {
			if (g instanceof Window) return true;
		}
		return false;
	}

	private static final int ROW_GAP = 2;

	public static Window feedbackFailedWindow(){
		return new WndTitledMessage(Icons.get(Icons.BUG), Messages.get(TitleScene.class, "feedback"),
				Messages.get(TitleScene.class, "feedback_failed", ContactMail.ADDRESS));
	}

	//새 판을 찾으면 게임을 켤 때마다 한 번만 바로 묻는다. 나중에를 골라도 업데이트 단추로 다시 열 수 있다
	private static boolean updatePrompted = false;
	private static boolean autoUpdateNoticeChecked = false;
	private static boolean crashChecked = false;

	private static void showUpdate(){
		AvailableUpdateData update = Updates.updateData();

		VanishedDungeon.scene().addToFront( new WndOptions(
				Icons.get(Icons.UPDATE),
				Messages.get(TitleScene.class, "update"),
				updateDesc(update),
				Messages.get(ChangesButton.class,"update"),
				Messages.get(ChangesButton.class,"later")
		) {
			@Override
			protected void onSelect(int index) {
				if (index != 0) return;
				if (Updates.breaksSaves(update)) {
					confirmSaveBreak(update);
				} else {
					Updates.launchUpdate(update);
				}
			}
		});
	}

	//첫 줄에 새 판을 적고, 릴리스 글이 있으면 그 아래에 둔 뒤 물음으로 끝낸다.
	//Play 인앱 업데이트처럼 판 이름을 주지 않는 곳은 받아 둔 내역에서 같은 버전 코드의 이름을 찾고, 없으면 버전 코드를 쓴다
	private static String updateDesc(AvailableUpdateData update){
		String name = update.versionName;
		if (name == null){
			for (ChangeLog.Version v : ChangeLog.versions()){
				if (v.code == update.versionCode) name = ChangeLog.label(v);
			}
		}
		if (name == null) name = Messages.get(ChangesButton.class, "code_label", update.versionCode);
		String notes = update.desc == null ? "" : update.desc(Messages.lang().code()) + "\n\n";
		return Messages.get(ChangesButton.class, "new_version", name) + "\n\n" + notes + Messages.get(ChangesButton.class, "desc");
	}

	private static void confirmSaveBreak(AvailableUpdateData update){
		VanishedDungeon.scene().addToFront( new WndOptions(
				Icons.get(Icons.WARNING),
				Messages.get(ChangesButton.class,"save_break_title"),
				Messages.get(ChangesButton.class,"save_break_desc"),
				Messages.get(ChangesButton.class,"update"),
				Messages.get(ChangesButton.class,"cancel")
		) {
			@Override
			protected void onSelect(int index) {
				if (index == 0) Updates.launchUpdate(update);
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

		//새 판이 없거나 확인하지 못했으면 그 까닭을 짧게 알린다. 확인하지 못했으면 다시 확인해 둔다
		@Override
		protected void onClick() {
			if (Updates.updateAvailable()){
				showUpdate();
				return;
			}
			String key;
			if (!Updates.supportsUpdatePrompts()){
				key = "not_supported";
			} else if (Updates.upToDate()){
				key = "latest";
			} else if (!VDSettings.updates()){
				key = "checks_off";
			} else {
				key = "check_failed";
				Updates.checkForUpdate();
			}
			VanishedDungeon.scene().addToFront( new WndTitledMessage( Icons.get(Icons.UPDATE),
					Messages.get(TitleScene.class, "update"), Messages.get(ChangesButton.class, key) ) );
		}

	}

	//업데이트를 받은 뒤 처음 켜면 아직 안 본 내역이 있다고 깜빡인다
	private static class HistoryButton extends TitleButton {

		private final boolean unseen;

		public HistoryButton( String label ){
			super(label, Icons.get(Icons.CHANGES));
			int seen = VDSettings.changesSeen();
			if (seen == 0) {
				VDSettings.changesSeen(Game.versionCode);
				LanguageNews.firstInstall();
			}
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
			VanishedDungeon.switchNoFade( Extras.supportScene() );
		}
	}

	private static class SettingsButton extends TitleButton {

		private boolean flashing = false;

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
				return;
			}

			boolean flash = Extras.newDisplaySettings() || LanguageNews.tabUnseen();
			if (flash)          textColor(Extras.newSettingColor());
			else if (flashing)  textColor(0xFFFFFF);
			flashing = flash;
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
