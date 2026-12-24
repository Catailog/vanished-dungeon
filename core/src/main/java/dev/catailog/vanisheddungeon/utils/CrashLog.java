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

package dev.catailog.vanisheddungeon.utils;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.GamesInProgress;
import dev.catailog.vanisheddungeon.TestMode;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.levels.LevelGenReport;
import dev.catailog.vanisheddungeon.scenes.InterlevelScene;
import dev.catailog.vanisheddungeon.services.updates.Updates;
import com.watabou.noosa.Game;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

//libGDX가 준비되기 전이나 끝난 뒤에도 쓸 수 있게 java.io로만 쓴다.
//처리기는 죽어 가는 스레드에서 돌고 그동안 다른 스레드가 저장을 할 수 있으므로, 게임의 잠금을 잡지 않는다
public final class CrashLog {

	private CrashLog(){}

	static final String CRASH = "crash.txt";
	static final String LAST  = "crash_last.txt";
	static final String STAGE = "continue_stage.txt";
	static final String EXITS = "exits_seen.txt";

	private static final String BUNDLE = "vanished-dungeon-report.zip";

	private static final int HEAD_FRAMES = 60;
	private static final int TAIL_FRAMES = 25;
	private static final int CAUSE_DEPTH = 8;
	private static final int MAX_FILE    = 64 * 1024;

	private static final int NOTE_FRAMES = 12;
	private static final int MAX_NOTES   = 6 * 1024;

	private static final int STUCK_MS = 20000;

	private static final String PAUSED = "paused\n";
	private static final String MEMORY = "memory: ";
	private static final String SLOT = "save slot ";
	private static final String STAGES = "continue stages:";
	private static final String FINISHED = "finished\n";

	private static File dir;
	private static long startTime;

	//메모리가 모자라 죽을 때 처리기가 쓸 몫
	private static byte[] reserve;
	private static final AtomicBoolean crashed = new AtomicBoolean();
	private static final CountDownLatch written = new CountDownLatch( 1 );

	public static synchronized void install( File directory ){
		if (dir != null) return;
		dir = directory;
		startTime = System.currentTimeMillis();
		reserve = new byte[2 * 1024 * 1024];
		try {
			dir.mkdirs();
			//메모리가 없을 때 처음 잇다가 실패하지 않게 미리 한 번 써 둔다
			stack( new ByteArrayOutputStream(), new Throwable( new Throwable() ), 1, 1 );
			collectUnfinishedContinue();
		} catch (Throwable ignored){
		}

		final Thread.UncaughtExceptionHandler original = Thread.getDefaultUncaughtExceptionHandler();
		Thread.setDefaultUncaughtExceptionHandler( new Thread.UncaughtExceptionHandler() {
			@Override
			public void uncaughtException( Thread thread, Throwable throwable ) {
				try {
					record( thread, throwable );
				} catch (Throwable ignored){
				}
				if (original != null) original.uncaughtException( thread, throwable );
				else                  throwable.printStackTrace();
			}
		} );
	}

	private static void record( Thread thread, Throwable throwable ){
		//아래 줄들도 처음 부를 때 메모리를 쓰므로 맨 먼저 놓아준다
		reserve = null;
		if (!crashed.compareAndSet( false, true )) {
			//다른 스레드가 쓰는 중이면 다 쓰기 전에 앱이 끝나지 않게 잠깐 기다린다
			try {
				written.await( 1, TimeUnit.SECONDS );
			} catch (InterruptedException ignored){
			}
			return;
		}
		try (FileOutputStream out = new FileOutputStream( new File( dir, CRASH ) )) {
			line( out, "== Vanished Dungeon crash ==" );
			for (int i = 0; i < 4; i++) {
				try {
					line( out, header( i ) );
				} catch (Throwable ignored){
				}
			}
			try {
				line( out, "thread: " + thread.getName() );
				line( out, "mapping: " + mapping( new Throwable().getStackTrace() ) );
				line( out, "" );
				stack( out, throwable, HEAD_FRAMES, TAIL_FRAMES );
				section( out, STAGES, stages );
				line( out, "" );
			} catch (Throwable ignored){
			}
			for (int i = 0; i < 8; i++) {
				try {
					String s = state( i );
					if (s != null) line( out, s );
				} catch (Throwable ignored){
				}
			}
			try {
				section( out, "errors caught earlier:", notes );
			} catch (Throwable ignored){
			}
			out.getFD().sync();
		} catch (Throwable ignored){
		} finally {
			written.countDown();
		}
	}

	private static String header( int i ){
		switch (i){
			case 0:
				return "version: " + Game.version + " (" + Game.versionCode + ")";
			case 1:
				return "platform: " + LevelGenReport.platform() + (TestMode.ENABLED ? ", test mode" : "");
			case 2:
				return "update service: " + (Updates.service == null ? "none" : Updates.service.getClass().getName());
			default:
				long now = System.currentTimeMillis();
				return "time: " + now + ", " + (now - startTime) / 1000 + "s after launch";
		}
	}

	private static String state( int i ){
		Hero h = Dungeon.hero;
		switch (i){
			case 0:
				return "scene: " + (Game.instance == null || Game.scene() == null ? "none" : Game.scene().getClass().getName())
						+ (Game.instance != null && Game.switchingScene() ? ", switching" : "")
						+ ", interlevel mode " + InterlevelScene.mode;
			case 1:
				return "floor: depth " + Dungeon.depth + ", branch " + Dungeon.branch + ", "
						+ (Dungeon.level == null ? "no level" : Dungeon.level.getClass().getName() + ", feeling " + Dungeon.level.feeling);
			case 2:
				return "seed: " + DungeonSeed.convertToCode( Dungeon.seed );
			case 3:
				return SLOT + GamesInProgress.curSlot + ", started in version code " + Dungeon.initialVersion + ", last saved in " + Dungeon.version;
			case 4:
				return "challenges: " + LevelGenReport.challenges();
			case 5:
				return h == null ? "hero: none" : "hero: " + h.heroClass + " / " + h.subClass + " / " + h.mastery + " / "
						+ (h.armorAbility == null ? "none" : h.armorAbility.getClass().getSimpleName())
						+ ", lvl " + h.lvl + ", HP " + h.HP + "/" + h.HT + ", cell " + h.pos;
			case 6:
				return h == null ? null : "hero ready: " + h.ready + ", paralysed " + h.paralysed
						+ ", action " + (h.curAction == null ? "none" : h.curAction.getClass().getName());
			default:
				Runtime r = Runtime.getRuntime();
				return MEMORY + (r.totalMemory() - r.freeMemory()) / (1024 * 1024) + " MB used of "
						+ r.maxMemory() / (1024 * 1024) + " MB";
		}
	}

	private static void line( OutputStream out, String s ) throws IOException {
		out.write( (s + "\n").getBytes( "UTF-8" ) );
	}

	private static void section( OutputStream out, String title, String text ) throws IOException {
		if (text.isEmpty()) return;
		line( out, "" );
		line( out, title );
		out.write( text.getBytes( "UTF-8" ) );
	}

	private static void stack( OutputStream out, Throwable t, int head, int tail ) throws IOException {
		for (int depth = 0; t != null && depth < CAUSE_DEPTH; depth++) {
			String name;
			try {
				name = t.toString();
			} catch (Throwable e){
				name = t.getClass().getName();
			}
			line( out, (depth == 0 ? "" : "Caused by: ") + name );
			frames( out, t.getStackTrace(), head, tail );
			t = t.getCause();
		}
	}

	//줄이는 빌드는 파일 이름 자리에 긴 매핑 번호를 넣는다. 번호는 머리에 한 번만 적고 줄에서는 뺀다
	private static final String R8_FILE = "r8-map-id-";

	private static String frame( StackTraceElement e ){
		String s = e.toString();
		String file = e.getFileName();
		return file != null && file.startsWith( R8_FILE ) ? s.replace( file, "r8" ) : s;
	}

	private static String mapping( StackTraceElement[] st ){
		for (StackTraceElement e : st) {
			String file = e.getFileName();
			if (file != null && file.startsWith( R8_FILE )) return file.substring( R8_FILE.length() );
		}
		return "none";
	}

	private static void frames( OutputStream out, StackTraceElement[] st, int head, int tail ) throws IOException {
		for (int i = 0; i < st.length; i++) {
			if (i == head && st.length > head + tail) {
				i = st.length - tail;
				line( out, "  ... " + (i - head) + " more" );
				if (tail == 0) return;
			}
			line( out, "  at " + frame( st[i] ) );
		}
	}

	//잡아서 넘어간 예외(못 읽은 세이브 값 등)가 나중의 튕김을 부를 수 있어 최근 것을 남겨 둔다
	private static volatile String notes = "";

	public static void note( Throwable t ){
		try {
			ByteArrayOutputStream out = new ByteArrayOutputStream();
			stack( out, t, NOTE_FRAMES, 0 );
			String all = notes + out.toString( "UTF-8" );
			notes = all.length() > MAX_NOTES ? all.substring( all.length() - MAX_NOTES ) : all;
		} catch (Throwable ignored){
		}
	}

	//이어하기 단계. 영웅의 첫 차례가 오면 파일을 지우고, 다음에 켤 때 파일이 남아 있으면 그 사이에 꺼졌거나 멈춘 것이다
	private static volatile String stages = "";
	private static boolean continuing = false;
	private static boolean stuck = false;
	private static boolean away = false;
	private static long activeSince;

	public static synchronized void continueStarted( int slot, String game ){
		stages = "";
		continuing = true;
		stuck = false;
		activeSince = System.currentTimeMillis();
		stage( "continue, version " + Game.version + " (" + Game.versionCode + "), " + SLOT + slot + ", " + game );
	}

	public static synchronized void stage( String name ){
		if (!continuing) return;
		append( (System.currentTimeMillis() - activeSince) + "ms " + name + "\n" );
		//내려가 있는 동안에도 층은 계속 읽는다. 끝이 PAUSED가 아니면 튕긴 것으로 여겨진다
		if (away && !stuck) append( PAUSED );
	}

	public static synchronized void continueFinished(){
		if (!continuing) return;
		stages += FINISHED;
		continuing = false;
		if (dir != null) new File( dir, STAGE ).delete();
	}

	public static synchronized void paused(){
		away = true;
		if (!continuing || stuck || crashed.get()) return;
		stuck = System.currentTimeMillis() - activeSince > STUCK_MS;
		if (stuck) {
			stage( "left while still loading" );
			append( gameThreads() );
		} else {
			append( PAUSED );
		}
	}

	public static synchronized void resumed(){
		away = false;
		if (!continuing || stuck) return;
		activeSince = System.currentTimeMillis();
		append( "resumed\n" );
	}

	private static void append( String text ){
		boolean first = stages.isEmpty();
		stages += text;
		if (dir == null) return;
		try (FileOutputStream out = new FileOutputStream( new File( dir, STAGE ), !first )) {
			out.write( text.getBytes( "UTF-8" ) );
		} catch (Throwable ignored){
		}
	}

	private static String gameThreads(){
		try {
			ByteArrayOutputStream out = new ByteArrayOutputStream();
			for (Map.Entry<Thread, StackTraceElement[]> e : Thread.getAllStackTraces().entrySet()) {
				if (e.getKey() == Thread.currentThread() || !runsGame( e.getValue() )) continue;
				line( out, "thread: " + e.getKey().getName() );
				frames( out, e.getValue(), HEAD_FRAMES, 0 );
			}
			return out.toString( "UTF-8" );
		} catch (Throwable e){
			return "";
		}
	}

	private static boolean runsGame( StackTraceElement[] st ){
		for (StackTraceElement f : st) {
			if (f.getClassName().startsWith( "dev.catailog." ) || f.getClassName().startsWith( "com.watabou." )) return true;
		}
		return false;
	}

	private static void collectUnfinishedContinue() throws IOException {
		File stage = new File( dir, STAGE );
		if (!stage.exists()) return;
		String text = read( stage );
		File crash = new File( dir, CRASH );
		if (!crash.exists() && !text.isEmpty() && !text.endsWith( PAUSED )) {
			try (FileOutputStream out = new FileOutputStream( crash )) {
				line( out, "== Vanished Dungeon closed while continuing a game ==" );
				line( out, "no exception was recorded" );
				section( out, STAGES, text );
			}
		}
		stage.delete();
	}

	//이 시각 뒤의 종료만 새로 알린다. 아직 본 적이 없으면 -1
	public static long exitsSeen(){
		try {
			return Long.parseLong( read( new File( dir, EXITS ) ).trim() );
		} catch (Throwable e){
			return -1;
		}
	}

	//운영 체제가 남긴 지난 종료의 까닭. 튕김 기록이 있으면 거기에 붙이고, 없으면 알릴 만한 종료일 때만 기록을 만든다
	public static synchronized void systemExits( long newest, boolean unexpected, String text ){
		if (dir == null) return;
		try {
			try (FileOutputStream out = new FileOutputStream( new File( dir, EXITS ) )) {
				out.write( Long.toString( newest ).getBytes( "UTF-8" ) );
			}
			File crash = new File( dir, CRASH );
			boolean recorded = crash.exists();
			if (!recorded && !unexpected) return;
			try (FileOutputStream out = new FileOutputStream( crash, true )) {
				if (!recorded) {
					line( out, "== Vanished Dungeon was closed by the system ==" );
					line( out, "no exception was recorded" );
				}
				section( out, "system exit records:", text );
			}
		} catch (Throwable ignored){
		}
	}

	//지난번에 꺼진 기록이 있으면 참. 한 번만 알리도록 기록의 이름을 바꿔 두고, 내용은 last로 읽는다
	public static synchronized boolean takePending(){
		if (dir == null) return false;
		try {
			File crash = new File( dir, CRASH );
			if (!crash.exists()) return false;
			File last = new File( dir, LAST );
			last.delete();
			return crash.renameTo( last ) && last.length() > 0;
		} catch (Throwable e){
			return false;
		}
	}

	public static String last( boolean includeDevice ){
		try {
			String text = read( new File( dir, LAST ) );
			if (includeDevice) {
				return text + "\n-- device details (opt-in) --\n" + LevelGenReport.deviceDetails();
			}
			StringBuilder b = new StringBuilder();
			for (String s : text.split( "\n" )) {
				if (!s.startsWith( MEMORY )) b.append( s ).append( '\n' );
			}
			return b.toString();
		} catch (Throwable e){
			Game.reportException( e );
			return "";
		}
	}

	//마지막 기록이 남은 게임의 슬롯. 게임 밖에서 꺼졌으면 0
	public static int lastSlot(){
		Matcher m = Pattern.compile( "(?m)^(?:" + SLOT + "|.*, " + SLOT + ")([0-9]+)" ).matcher( last( false ) );
		return m.find() ? Integer.parseInt( m.group( 1 ) ) : 0;
	}

	public static boolean lastWhileContinuing(){
		String text = last( false );
		int from = text.indexOf( "\n" + STAGES + "\n" );
		return from >= 0 && !text.substring( from ).contains( "\n" + FINISHED );
	}

	//보고와 그 폴더의 저장 파일을 한 묶음으로 만든다
	public static File bundle( String gameFolder, boolean includeDevice ) throws IOException {
		File zip = new File( dir, BUNDLE );
		try (ZipOutputStream out = new ZipOutputStream( new FileOutputStream( zip ) )) {
			out.putNextEntry( new ZipEntry( "report.txt" ) );
			out.write( last( includeDevice ).getBytes( "UTF-8" ) );
			out.closeEntry();
			for (File f : saveFiles( gameFolder )) {
				out.putNextEntry( new ZipEntry( f.getParentFile().getName() + "/" + f.getName() ) );
				try (FileInputStream in = new FileInputStream( f )) {
					byte[] buffer = new byte[8192];
					for (int n; (n = in.read( buffer )) > 0; ) out.write( buffer, 0, n );
				}
				out.closeEntry();
			}
		}
		return zip;
	}

	public static File[] saveFiles( String gameFolder ){
		File[] files = new File( dir, gameFolder ).listFiles();
		return files == null ? new File[0] : files;
	}

	private static String read( File file ) throws IOException {
		try (FileInputStream in = new FileInputStream( file )) {
			byte[] data = new byte[(int) Math.min( file.length(), MAX_FILE )];
			int n = 0;
			for (int r; n < data.length && (r = in.read( data, n, data.length - n )) > 0; ) n += r;
			return new String( data, 0, n, "UTF-8" );
		}
	}

	//좁은 창과 알림 상자에서 읽히도록 패키지와 파일 이름을 줄인다
	public static String shorten( String report ){
		return report.replaceAll( "\\(.*:([0-9]*)\\)", "($1)" )
				.replace( "dev.catailog.vanisheddungeon.", "" )
				.replace( "com.watabou.", "" )
				.replace( "com.badlogic.gdx.", "" )
				.replace( "\t", "  " );
	}
}
