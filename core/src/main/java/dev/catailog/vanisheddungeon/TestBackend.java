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
import com.watabou.noosa.Game;

import java.util.Collections;
import java.util.List;

/**
 * 게임 코어가 개발자 테스트 도구에 요구하는 모든 것. 도구 본체는 별도 :testtools 모듈에 있고
 * 로컬 데스크탑 디버그 실행의 클래스패스에만 올라감. {@link TestMode}가 클래스 이름으로 구현을 찾고,
 * 없으면(릴리스 빌드, 안드로이드, iOS) 이 인터페이스의 기본값을 씀. 모든 기능이 꺼져 있고 보여 줄 것이 없음.
 *
 * 그래서 여기 기본값은 배포 빌드의 동작이므로 항상 꺼짐 쪽 답이어야 함.
 */
public interface TestBackend {

	default boolean enabled(){ return false; }

	default boolean forceLevelGenFailure(){ return false; }
	default void forceLevelGenFailure( boolean value ){}
	//한 번 꺼내면 지워진다. 다음에 분위기를 굴리는 층 하나에만 쓴다
	default Level.Feeling takeForcedLevelFeeling(){ return null; }
	default void forceLevelFeeling( Level.Feeling feeling ){}
	default boolean grantTestItems(){ return false; }
	default void grantTestItems( boolean value ){}
	default boolean unlockAllTalents(){ return false; }
	default void unlockAllTalents( boolean value ){}
	default boolean invincible(){ return false; }
	default void invincible( boolean value ){}
	default boolean everyKillLeavesCorpse(){ return false; }
	default void everyKillLeavesCorpse( boolean value ){}
	default boolean seeEverything(){ return false; }
	default void seeEverything( boolean value ){}
	default boolean trinketsAlwaysProc(){ return false; }
	default void trinketsAlwaysProc( boolean value ){}
	default boolean artifactsAlwaysProc(){ return false; }
	default void artifactsAlwaysProc( boolean value ){}
	default Float waterOpacity(){ return null; }
	default void waterOpacity( Float value ){}

	default boolean wndParade(){ return false; }

	default int startDepth(){ return 1; }
	default int startLevel(){ return 1; }
	default int startStrength(){ return 0; }

	default Integer pickedStartDepth(){ return null; }
	default void pickedStartDepth( Integer depth ){}
	default Integer pickedStartLevel(){ return null; }
	default void pickedStartLevel( Integer level ){}

	default void grantItems( Hero hero ){}

	default Level trainingGroundsLevel(){ return null; }

	default Level roomGalleryLevel(){ return null; }
	default boolean isRoomGallery( Level level ){ return false; }
	default boolean buildRoomGallery( RegularLevel level ){ return false; }
	default int regionDepth( int depth ){ return depth; }
	default int regionBranch( int depth, int branch ){ return branch; }
	default int lowestDepth(){ return 1; }

	default Level testRoomLevel(){ return null; }

	default boolean isTestFloor( Level level ){ return false; }

	default boolean ignoresHeroBaseDefense( Char enemy ){ return false; }

	default Boolean heroUnlocked( HeroClass heroClass ){ return null; }
	default void heroUnlocked( HeroClass heroClass, Boolean unlocked ){}

	//저장된 기록과 따로 순위표에 얹어 보이는 기록
	default List<Rankings.Record> exampleRankings(){ return Collections.emptyList(); }

	//새 소식 화면이 깔린 판으로 여기는 버전 코드
	default int installedVersionCode(){ return Game.versionCode; }

	default Window debugWindow(){ return null; }
	default Window titleDebugWindow(){ return null; }
}
