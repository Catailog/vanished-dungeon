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

import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.HeroClass;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.RegularLevel;
import dev.catailog.vanisheddungeon.ui.Window;

import java.util.List;

public final class TestMode {

	private TestMode(){}

	private static final String BACKEND_CLASS = "dev.catailog.vanisheddungeon.testtools.TestBackendImpl";

	//테스트 도구가 들어 있어도 이 시스템 속성이 "true"일 때만 테스트 모드가 켜진다
	public static final String DEBUG_MODE_PROPERTY = "vd.test.debugMode";

	private static final TestBackend backend = loadBackend();

	private static TestBackend loadBackend(){
		try {
			return (TestBackend) Class.forName( BACKEND_CLASS ).getDeclaredConstructor().newInstance();
		} catch (Throwable e){
			return new TestBackend(){};
		}
	}

	public static final boolean ENABLED = backend.enabled();

	public static boolean forceLevelGenFailure(){ return backend.forceLevelGenFailure(); }
	public static void forceLevelGenFailure( boolean value ){ backend.forceLevelGenFailure( value ); }
	public static Level.Feeling takeForcedLevelFeeling(){ return backend.takeForcedLevelFeeling(); }
	public static void forceLevelFeeling( Level.Feeling feeling ){ backend.forceLevelFeeling( feeling ); }
	public static boolean grantTestItems(){ return backend.grantTestItems(); }
	public static void grantTestItems( boolean value ){ backend.grantTestItems( value ); }
	public static boolean unlockAllTalents(){ return backend.unlockAllTalents(); }
	public static void unlockAllTalents( boolean value ){ backend.unlockAllTalents( value ); }
	public static boolean invincible(){ return backend.invincible(); }
	public static void invincible( boolean value ){ backend.invincible( value ); }
	public static boolean everyKillLeavesCorpse(){ return backend.everyKillLeavesCorpse(); }
	public static void everyKillLeavesCorpse( boolean value ){ backend.everyKillLeavesCorpse( value ); }
	public static boolean seeEverything(){ return backend.seeEverything(); }
	public static void seeEverything( boolean value ){ backend.seeEverything( value ); }
	public static boolean trinketsAlwaysProc(){ return backend.trinketsAlwaysProc(); }
	public static void trinketsAlwaysProc( boolean value ){ backend.trinketsAlwaysProc( value ); }
	public static boolean artifactsAlwaysProc(){ return backend.artifactsAlwaysProc(); }
	public static void artifactsAlwaysProc( boolean value ){ backend.artifactsAlwaysProc( value ); }
	public static Float waterOpacity(){ return backend.waterOpacity(); }
	public static void waterOpacity( Float value ){ backend.waterOpacity( value ); }

	public static boolean wndParade(){ return backend.wndParade(); }

	public static int startDepth(){ return backend.startDepth(); }
	public static int startLevel(){ return backend.startLevel(); }
	public static int startStrength(){ return backend.startStrength(); }

	public static Integer pickedStartDepth(){ return backend.pickedStartDepth(); }
	public static void pickedStartDepth( Integer depth ){ backend.pickedStartDepth( depth ); }
	public static Integer pickedStartLevel(){ return backend.pickedStartLevel(); }
	public static void pickedStartLevel( Integer level ){ backend.pickedStartLevel( level ); }

	public static void grantItems( Hero hero ){ backend.grantItems( hero ); }

	public static Level trainingGroundsLevel(){ return backend.trainingGroundsLevel(); }

	//음수 층은 그 지역의 실제 층 클래스로 만들고, 방 배치만 테스트 도구가 맡는다
	public static Level roomGalleryLevel(){ return backend.roomGalleryLevel(); }
	public static boolean isRoomGallery( Level level ){ return backend.isRoomGallery( level ); }
	public static boolean buildRoomGallery( RegularLevel level ){ return backend.buildRoomGallery( level ); }
	public static int regionDepth( int depth ){ return backend.regionDepth( depth ); }
	public static int regionBranch( int depth, int branch ){ return backend.regionBranch( depth, branch ); }
	public static int lowestDepth(){ return backend.lowestDepth(); }

	public static final int TEST_BRANCH = 9;
	public static Level testRoomLevel(){ return backend.testRoomLevel(); }

	//테스트 도구용 층. 들어갈 때마다 새로 만들어지고 게임에 남는 게 없음
	//그래서 영웅이 가 본 층을 기억하는 쪽은 방문 한 번마다 새 층으로 셈
	public static boolean isTestFloor( Level level ){ return backend.isTestFloor( level ); }

	public static boolean ignoresHeroBaseDefense( Char enemy ){ return backend.ignoresHeroBaseDefense( enemy ); }

	public static Boolean heroUnlocked( HeroClass heroClass ){ return backend.heroUnlocked( heroClass ); }
	public static void heroUnlocked( HeroClass heroClass, Boolean unlocked ){ backend.heroUnlocked( heroClass, unlocked ); }

	public static List<Rankings.Record> exampleRankings(){ return backend.exampleRankings(); }

	public static int installedVersionCode(){ return backend.installedVersionCode(); }

	public static Window debugWindow(){ return backend.debugWindow(); }
	public static Window titleDebugWindow(){ return backend.titleDebugWindow(); }
}
