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

package dev.catailog.vanisheddungeon;

import dev.catailog.vanisheddungeon.messages.Languages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.GameSettings;
import com.watabou.utils.Point;

import java.util.Locale;

public class VDSettings extends GameSettings {
	
	//Version info
	
	public static final String KEY_VERSION      = "version";
	
	public static void version( int value)  {
		put( KEY_VERSION, value );
	}
	
	public static int version() {
		return getInt( KEY_VERSION, 0 );
	}
	
	//Display
	
	public static final String KEY_FULLSCREEN	= "fullscreen"; //used to hide navbars on mobile
	public static final String KEY_LANDSCAPE	= "force_landscape";
	public static final String KEY_ZOOM			= "zoom";
	public static final String KEY_BRIGHTNESS	= "brightness";
	public static final String KEY_GRID 	    = "visual_grid";
	public static final String KEY_CAMERA_FOLLOW= "camera_follow";
	public static final String KEY_SCREEN_SHAKE = "screen_shake";
	public static final String KEY_GAME_SPEED	= "game_speed";
	
	public static void fullscreen( boolean value ) {
		put( KEY_FULLSCREEN, value );
		
		VanishedDungeon.updateSystemUI();
	}
	
	public static boolean fullscreen() {
		return getBoolean( KEY_FULLSCREEN, true );
	}

	public static void landscape( boolean value ){
		put( KEY_LANDSCAPE, value );
		((VanishedDungeon)VanishedDungeon.instance).updateDisplaySize();
	}

	public static boolean landscape(){
		return getBoolean(KEY_LANDSCAPE, false);
	}
	
	public static void zoom( int value ) {
		put( KEY_ZOOM, value );
	}
	
	public static int zoom() {
		return getInt( KEY_ZOOM, 0 );
	}
	
	public static void brightness( int value ) {
		put( KEY_BRIGHTNESS, value );
		GameScene.updateFog();
	}
	
	public static int brightness() {
		return getInt( KEY_BRIGHTNESS, 0, -1, 1 );
	}
	
	public static void visualGrid( int value ){
		put( KEY_GRID, value );
		GameScene.updateMap();
	}
	
	public static int visualGrid() {
		return getInt( KEY_GRID, 0, -1, 2 );
	}

	public static void cameraFollow( int value ){
		put( KEY_CAMERA_FOLLOW, value );
	}

	public static int cameraFollow() {
		return getInt( KEY_CAMERA_FOLLOW, 4, 1, 4 );
	}

	//2가 1배, 3이 1.5배, 4가 2배. 게임 화면에서만 빨라진다
	public static void gameSpeed( int value ){
		put( KEY_GAME_SPEED, value );
	}

	public static int gameSpeed() {
		return getInt( KEY_GAME_SPEED, 2, 2, 4 );
	}

	public static void screenShake( int value ){
		put( KEY_SCREEN_SHAKE, value );
	}

	public static int screenShake() {
		return getInt( KEY_SCREEN_SHAKE, 2, 0, 4 );
	}
	
	//Interface

	public static final String KEY_UI_SIZE 	    = "full_ui";
	public static final String KEY_SCALE		= "scale";
	public static final String KEY_QUICK_PAGES	= "quickslot_pages";
	private static final String KEY_QUICK_PAGE_CUT	= "quickslot_page_cut_";
	public static final String KEY_TRAJECTORY	= "trajectory_always";
	public static final String KEY_CELL_TURNS	= "cell_turns";
	public static final String KEY_PICKUP_THROWN	= "auto_pickup_thrown";
	public static final String KEY_PICKUP_DEW	= "auto_pickup_dew";
	public static final String KEY_PICKUP_GOLD	= "auto_pickup_gold";
	public static final String KEY_PICKUP_SEEDS	= "auto_pickup_seeds";
	public static final String KEY_PICKUP_STONES	= "auto_pickup_stones";
	public static final String KEY_FLIPTOOLBAR	= "flipped_ui";
	public static final String KEY_FLIPTAGS 	= "flip_tags";
	public static final String KEY_BARMODE		= "toolbar_mode";
	public static final String KEY_SLOTWATERSKIN= "quickslot_waterskin";
	public static final String KEY_SYSTEMFONT	= "system_font";
	public static final String KEY_VIBRATION    = "vibration";

	public static final String KEY_GAMES_SORT    = "games_sort";

	//0 = mobile, 1 = mixed (large without inventory in main UI), 2 = large
	public static void interfaceSize( int value ){
		put( KEY_UI_SIZE, value );
	}

	public static int interfaceSize(){
		int size = getInt( KEY_UI_SIZE, DeviceCompat.isDesktop() ? 2 : 0 );
		if (size > 0){
			//force mobile UI if there is not enough space for full UI
			float wMin = Game.width / PixelScene.MIN_WIDTH_FULL;
			float hMin = Game.height / PixelScene.MIN_HEIGHT_FULL;
			if (Math.min(wMin, hMin) < 2*Game.density){
				size = 0;
			}
		}
		return size;
	}

	public static void scale( int value ) {
		put( KEY_SCALE, value );
	}

	public static int scale() {
		return getInt( KEY_SCALE, 0 );
	}
	
	public static void quickslotPages( int value ){
		int before = quickslotPages();
		put( KEY_QUICK_PAGES, value );
		for (int page = value; page < before; page++) {
			put( KEY_QUICK_PAGE_CUT + page, System.currentTimeMillis() );
		}
		Dungeon.quickslot.clearMissingPages();
	}

	public static int quickslotPages(){
		return getInt( KEY_QUICK_PAGES, QuickSlot.MIN_PAGES, QuickSlot.MIN_PAGES, QuickSlot.MAX_PAGES );
	}

	public static long quickslotPageCutAt( int page ){
		return getLong( KEY_QUICK_PAGE_CUT + page, 0 );
	}

	public static void trajectoryPreview( boolean value ){ put( KEY_TRAJECTORY, value ); }

	public static boolean trajectoryPreview(){ return getBoolean( KEY_TRAJECTORY, false ); }

	public static void cellTurns( boolean value ){ put( KEY_CELL_TURNS, value ); }

	public static boolean cellTurns(){ return getBoolean( KEY_CELL_TURNS, true ); }

	public static void pickUpThrown( boolean value ){ put( KEY_PICKUP_THROWN, value ); }

	public static boolean pickUpThrown(){ return getBoolean( KEY_PICKUP_THROWN, false ); }

	public static void pickUpDew( boolean value ){ put( KEY_PICKUP_DEW, value ); }

	public static boolean pickUpDew(){ return getBoolean( KEY_PICKUP_DEW, false ); }

	public static void pickUpGold( boolean value ){ put( KEY_PICKUP_GOLD, value ); }

	public static boolean pickUpGold(){ return getBoolean( KEY_PICKUP_GOLD, false ); }

	public static void pickUpSeeds( boolean value ){ put( KEY_PICKUP_SEEDS, value ); }

	public static boolean pickUpSeeds(){ return getBoolean( KEY_PICKUP_SEEDS, false ); }

	public static void pickUpStones( boolean value ){ put( KEY_PICKUP_STONES, value ); }

	public static boolean pickUpStones(){ return getBoolean( KEY_PICKUP_STONES, false ); }

	public static boolean pickUpAny(){
		return pickUpThrown() || pickUpDew() || pickUpGold() || pickUpSeeds() || pickUpStones();
	}
	
	public static void flipToolbar( boolean value) {
		put(KEY_FLIPTOOLBAR, value );
	}
	
	public static boolean flipToolbar(){ return getBoolean(KEY_FLIPTOOLBAR, false); }
	
	public static void flipTags( boolean value) {
		put(KEY_FLIPTAGS, value );
	}
	
	public static boolean flipTags(){ return getBoolean(KEY_FLIPTAGS, false); }
	
	public static void toolbarMode( String value ) {
		put( KEY_BARMODE, value );
	}
	
	public static String toolbarMode() {
		return getString(KEY_BARMODE, PixelScene.landscape() ? "GROUP" : "SPLIT");
	}

	public static void quickslotWaterskin( boolean value ){
		put( KEY_SLOTWATERSKIN, value);
	}

	public static boolean quickslotWaterskin(){
		return getBoolean( KEY_SLOTWATERSKIN, true );
	}

	public static void systemFont(boolean value){
		put(KEY_SYSTEMFONT, value);
	}

	public static boolean systemFont(){
		return getBoolean(KEY_SYSTEMFONT, language() == Languages.KOREAN);
	}

	public static void vibration(boolean value){
		put(KEY_VIBRATION, value);
	}

	public static boolean vibration(){
		return getBoolean(KEY_VIBRATION, true);
	}

	public static String gamesInProgressSort(){
		return getString(KEY_GAMES_SORT, "level");
	}

	public static void gamesInProgressSort(String value){
		put(KEY_GAMES_SORT, value);
	}

	//Game State
	
	public static final String KEY_LAST_CLASS	= "last_class";
	public static final String KEY_CHALLENGES	= "challenges";
	public static final String KEY_CUSTOM_SEED	= "custom_seed";
	public static final String KEY_LAST_DAILY	= "last_daily";
	public static final String KEY_VICTORY_NAGGED= "victory_nagged";
	public static final String KEY_DUNGEON_INTRO = "dungeon_intro";
	public static final String KEY_VAULT_INJURE_WARNS = "vault_injure_warns";
	
	private static final String COACH = "coach_";

	public static void coachMarkSeen( String id, boolean value ) {
		put( COACH + id, value );
	}

	public static boolean coachMarkSeen( String id ) {
		return getBoolean( COACH + id, false );
	}

	public static void forgetCoachMarks() {
		removeAll( COACH );
	}

	public static void dungeonIntroSeen( boolean value ) {
		put( KEY_DUNGEON_INTRO, value );
	}
	
	public static boolean dungeonIntroSeen() {
		return getBoolean( KEY_DUNGEON_INTRO, false );
	}
	
	public static void lastClass( int value ) {
		put( KEY_LAST_CLASS, value );
	}
	
	public static int lastClass() {
		return getInt( KEY_LAST_CLASS, 0, 0, 3 );
	}
	
	public static void challenges( int value ) {
		put( KEY_CHALLENGES, value );
	}
	
	public static int challenges() {
		return getInt( KEY_CHALLENGES, 0, 0, Challenges.MAX_VALUE );
	}

	public static void customSeed( String value ){
		put( KEY_CUSTOM_SEED, value );
	}

	public static String customSeed() {
		return getString( KEY_CUSTOM_SEED, "", 20);
	}

	public static void lastDaily( long value ){
		put( KEY_LAST_DAILY, value );
	}

	public static long lastDaily() {
		return getLong( KEY_LAST_DAILY, 0);
	}

	public static void victoryNagged( boolean value ) {
		put( KEY_VICTORY_NAGGED, value );
	}

	public static boolean victoryNagged() {
		return getBoolean(KEY_VICTORY_NAGGED, false);
	}

	public static void vaultInjureWarns( int value ) {
		put( KEY_VAULT_INJURE_WARNS, value );
	}

	public static int vaultInjureWarns() {
		return getInt(KEY_VAULT_INJURE_WARNS, 0);
	}

	//Input

	public static final String KEY_CONTROLLER_SENS  = "controller_sens";
	public static final String KEY_MOVE_SENS        = "move_sens";

	public static void controllerPointerSensitivity( int value ){
		put( KEY_CONTROLLER_SENS, value );
	}

	public static int controllerPointerSensitivity(){
		return getInt(KEY_CONTROLLER_SENS, 5, 1, 10);
	}

	public static void movementHoldSensitivity( int value ){
		put( KEY_MOVE_SENS, value );
	}

	public static int movementHoldSensitivity(){
		return getInt(KEY_MOVE_SENS, 3, 0, 4);
	}

	public static final String KEY_UPDATES	= "updates";
	public static final String KEY_BETAS	= "betas";
	public static final String KEY_WIFI     = "wifi";
	public static final String KEY_CHANGES_SEEN = "changes_seen";

	//업데이트 내역을 마지막으로 본 판의 버전 코드. 처음 깐 뒤에는 0
	public static void changesSeen(int value){
		put(KEY_CHANGES_SEEN, value);
	}

	public static int changesSeen(){
		return getInt(KEY_CHANGES_SEEN, 0);
	}

	//새 소식 화면에서 마지막으로 본 가장 새 판의 버전 코드. 깔린 판보다 새 판일 수 있다
	public static final String KEY_NEWS_SEEN = "news_seen";

	public static void newsSeen(int value){
		put(KEY_NEWS_SEEN, value);
	}

	public static int newsSeen(){
		return getInt(KEY_NEWS_SEEN, 0);
	}

	public static final String KEY_AUTO_UPDATE_NOTICE = "auto_update_notice";

	public static void autoUpdateNoticeSeen(int value){
		put(KEY_AUTO_UPDATE_NOTICE, value);
	}

	public static int autoUpdateNoticeSeen(){
		return getInt(KEY_AUTO_UPDATE_NOTICE, 0);
	}

	public static void updates(boolean value){
		put(KEY_UPDATES, value);
	}

	public static boolean updates(){
		return getBoolean(KEY_UPDATES, true);
	}

	public static void betas(boolean value){
		put(KEY_BETAS, value);
	}

	public static boolean betas(){
		return getBoolean(KEY_BETAS, Game.version.contains("BETA") || Game.version.contains("RC"));
	}

	public static void WiFi(boolean value){
		put(KEY_WIFI, value);
	}

	public static boolean WiFi(){
		return getBoolean(KEY_WIFI, true);
	}

	public static final String KEY_MUSIC		= "music";
	public static final String KEY_MUSIC_VOL    = "music_vol";
	public static final String KEY_SOUND_FX		= "soundfx";
	public static final String KEY_SFX_VOL      = "sfx_vol";
	public static final String KEY_IGNORE_SILENT= "ignore_silent";
	public static final String KEY_MUSIC_BG     = "music_bg";
	
	public static void music( boolean value ) {
		Music.INSTANCE.enable( value );
		put( KEY_MUSIC, value );
	}
	
	public static boolean music() {
		return getBoolean( KEY_MUSIC, true );
	}
	
	public static void musicVol( int value ){
		Music.INSTANCE.volume(value*value/100f);
		put( KEY_MUSIC_VOL, value );
	}
	
	public static int musicVol(){
		return getInt( KEY_MUSIC_VOL, 10, 0, 10 );
	}
	
	public static void soundFx( boolean value ) {
		Sample.INSTANCE.enable( value );
		put( KEY_SOUND_FX, value );
	}
	
	public static boolean soundFx() {
		return getBoolean( KEY_SOUND_FX, true );
	}
	
	public static void SFXVol( int value ) {
		Sample.INSTANCE.volume(value*value/100f);
		put( KEY_SFX_VOL, value );
	}
	
	public static int SFXVol() {
		return getInt( KEY_SFX_VOL, 10, 0, 10 );
	}

	public static void ignoreSilentMode( boolean value ){
		put( KEY_IGNORE_SILENT, value);
		Game.platform.setHonorSilentSwitch(!value);
	}

	public static boolean ignoreSilentMode(){
		return getBoolean( KEY_IGNORE_SILENT, false);
	}

	public static void playMusicInBackground( boolean value ){
		put( KEY_MUSIC_BG, value);
	}

	public static boolean playMusicInBackground(){
		return getBoolean( KEY_MUSIC_BG, true);
	}
	
	//Languages
	
	public static final String KEY_LANG         = "language";
	
	public static void language(Languages lang) {
		put( KEY_LANG, lang.code());
	}
	
	public static Languages language() {
		String code = getString(KEY_LANG, null);
		if (code == null){
			return Languages.matchLocale(Locale.getDefault());
		} else {
			return Languages.matchCode(code);
		}
	}

	public static final String KEY_LANG_TAB_SEEN = "language_tab_seen";
	public static final String KEY_LANG_SEEN     = "language_seen";

	//언어 탭과 언어 단추에서 마지막으로 확인한 새 언어의 버전 코드(Languages.since)
	public static void languageTabSeen(int value){
		put( KEY_LANG_TAB_SEEN, value );
	}

	public static int languageTabSeen(){
		return getInt( KEY_LANG_TAB_SEEN, 0 );
	}

	public static void languageSeen(int value){
		put( KEY_LANG_SEEN, value );
	}

	public static int languageSeen(){
		return getInt( KEY_LANG_SEEN, 0 );
	}

	//Window management (desktop only atm)
	
	public static final String KEY_WINDOW_WIDTH     = "window_width";
	public static final String KEY_WINDOW_HEIGHT    = "window_height";
	public static final String KEY_WINDOW_MAXIMIZED = "window_maximized";
	public static final String KEY_FULLSCREEN_MONITOR = "fullscreen_monitor";

	public static void windowResolution( Point p ){
		put(KEY_WINDOW_WIDTH, p.x);
		put(KEY_WINDOW_HEIGHT, p.y);
	}
	
	public static Point windowResolution(){
		return new Point(
				getInt( KEY_WINDOW_WIDTH, 800, 720, Integer.MAX_VALUE ),
				getInt( KEY_WINDOW_HEIGHT, 600, 400, Integer.MAX_VALUE )
		);
	}
	
	public static void windowMaximized( boolean value ){
		put( KEY_WINDOW_MAXIMIZED, value );
	}
	
	public static boolean windowMaximized(){
		return getBoolean( KEY_WINDOW_MAXIMIZED, false );
	}

	public static void fulLScreenMonitor( int value ){
		put( KEY_FULLSCREEN_MONITOR, value);
	}

	public static int fulLScreenMonitor(){
		return getInt( KEY_FULLSCREEN_MONITOR, 0 );
	}
}
