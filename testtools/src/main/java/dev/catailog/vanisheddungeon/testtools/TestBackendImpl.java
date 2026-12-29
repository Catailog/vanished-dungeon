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

package dev.catailog.vanisheddungeon.testtools;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.TestBackend;
import dev.catailog.vanisheddungeon.TestItems;
import dev.catailog.vanisheddungeon.Rankings;
import dev.catailog.vanisheddungeon.TestMode;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.HeroClass;
import dev.catailog.vanisheddungeon.actors.mobs.debug.SkilledDummy;
import dev.catailog.vanisheddungeon.debug.ModalParade;
import dev.catailog.vanisheddungeon.debug.PretendInstalled;
import dev.catailog.vanisheddungeon.debug.RankingExamples;
import dev.catailog.vanisheddungeon.levels.DevouredKingTrialLevel;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.RegularLevel;
import dev.catailog.vanisheddungeon.levels.EffectGalleryLevel;
import dev.catailog.vanisheddungeon.levels.RoomGallery;
import dev.catailog.vanisheddungeon.levels.TestLevel;
import dev.catailog.vanisheddungeon.levels.TestRoomLevel;
import dev.catailog.vanisheddungeon.levels.TrainingGroundsLevel;
import dev.catailog.vanisheddungeon.ui.Window;
import dev.catailog.vanisheddungeon.windows.WndDebug;
import dev.catailog.vanisheddungeon.windows.WndTitleDebug;

import java.util.EnumMap;
import java.util.List;

public final class TestBackendImpl implements TestBackend {

	public static final boolean ENABLED = Boolean.parseBoolean(
			System.getProperty(TestMode.DEBUG_MODE_PROPERTY, "false").trim());

	private static final int NORMAL_START_DEPTH = 1;
	private static final int NORMAL_START_LEVEL = 1;

	public static final int START_DEPTH = 0;

	//테스트 모드에서 영웅의 시작 레벨. 영웅 선택 화면의 시작 레벨 버튼으로 바꾸지 않았을 때 기본값.
	//1보다 크면 클래스 초기화 직후 Hero.earnExp()로 올림 (경험의 물약과 같은 경로).
	//lvl 필드만 건드리지 않으므로 HT/공격/방어가 제대로 따라 올라감
	public static final int START_LEVEL = 30;

	public static final int START_STRENGTH = 18;

	private boolean forceLevelGenFailure = false;

	private Level.Feeling forcedLevelFeeling = null;

	private boolean grantTestItems = true;

	private boolean unlockAllTalents = true;

	private boolean invincible = false;

	//묘지기가 죽인 적은 전부 시체를 남김. 경험치를 주는 적만 남기는 게 아님.
	//테스트 런은 레벨 30에서 시작해서 초반 몬스터가 경험치를 안 주므로, 이게 없으면 묘지기에게 시체가 안 보임.
	//테스트 모드가 켜져 있으면 기본 켜짐. 던전 안 디버그 메뉴(WndDebug)에서 토글
	private boolean everyKillLeavesCorpse = true;

	private boolean seeEverything = false;

	private boolean trinketsAlwaysProc = false;

	private boolean artifactsAlwaysProc = false;

	//null이면 층이 정한 값을 쓴다
	private Float waterOpacity = null;

	private Integer pickedStartDepth = null;

	private Integer pickedStartLevel = null;

	private final EnumMap<HeroClass, Boolean> heroUnlocks = new EnumMap<>( HeroClass.class );

	@Override
	public boolean enabled(){
		return ENABLED;
	}

	@Override
	public boolean forceLevelGenFailure(){
		return ENABLED && forceLevelGenFailure;
	}

	@Override
	public void forceLevelGenFailure( boolean value ){
		forceLevelGenFailure = value;
	}

	@Override
	public Level.Feeling takeForcedLevelFeeling(){
		Level.Feeling feeling = forcedLevelFeeling;
		forcedLevelFeeling = null;
		return ENABLED ? feeling : null;
	}

	@Override
	public void forceLevelFeeling( Level.Feeling feeling ){
		forcedLevelFeeling = feeling;
	}

	@Override
	public boolean grantTestItems(){
		return ENABLED && grantTestItems;
	}

	@Override
	public void grantTestItems( boolean value ){
		grantTestItems = value;
	}

	@Override
	public void grantItems( Hero hero ){
		TestItems.grant( hero );
	}

	@Override
	public boolean unlockAllTalents(){
		return ENABLED && unlockAllTalents;
	}

	@Override
	public void unlockAllTalents( boolean value ){
		unlockAllTalents = value;
	}

	@Override
	public boolean invincible(){
		return ENABLED && invincible;
	}

	@Override
	public void invincible( boolean value ){
		invincible = value;
	}

	@Override
	public boolean everyKillLeavesCorpse(){
		return ENABLED && everyKillLeavesCorpse;
	}

	@Override
	public void everyKillLeavesCorpse( boolean value ){
		everyKillLeavesCorpse = value;
	}

	@Override
	public boolean seeEverything(){
		return ENABLED && seeEverything;
	}

	@Override
	public void seeEverything( boolean value ){
		seeEverything = value;
	}

	@Override
	public boolean trinketsAlwaysProc(){
		return ENABLED && trinketsAlwaysProc;
	}

	@Override
	public void trinketsAlwaysProc( boolean value ){
		trinketsAlwaysProc = value;
	}

	@Override
	public boolean artifactsAlwaysProc(){
		return ENABLED && artifactsAlwaysProc;
	}

	@Override
	public void artifactsAlwaysProc( boolean value ){
		artifactsAlwaysProc = value;
	}

	@Override
	public Float waterOpacity(){
		return ENABLED ? waterOpacity : null;
	}

	@Override
	public void waterOpacity( Float value ){
		waterOpacity = value;
	}

	@Override
	public boolean wndParade(){
		return ENABLED && ModalParade.isRunning();
	}

	@Override
	public int startDepth(){
		if (pickedStartDepth != null) return pickedStartDepth;
		return ENABLED ? START_DEPTH : NORMAL_START_DEPTH;
	}

	@Override
	public Integer pickedStartDepth(){
		return pickedStartDepth;
	}

	@Override
	public void pickedStartDepth( Integer depth ){
		pickedStartDepth = depth;
	}

	@Override
	public int startLevel(){
		if (pickedStartLevel != null) return pickedStartLevel;
		return ENABLED ? Math.max(1, Math.min(Hero.MAX_LEVEL, START_LEVEL)) : NORMAL_START_LEVEL;
	}

	@Override
	public int startStrength(){
		return ENABLED ? START_STRENGTH : 0;
	}

	@Override
	public Integer pickedStartLevel(){
		return pickedStartLevel;
	}

	@Override
	public void pickedStartLevel( Integer level ){
		pickedStartLevel = level;
	}

	@Override
	public Level trainingGroundsLevel(){
		return new TrainingGroundsLevel();
	}

	@Override
	public Level roomGalleryLevel(){
		return Dungeon.depth == EffectGalleryLevel.DEPTH ? new EffectGalleryLevel() : RoomGallery.newLevel( Dungeon.depth );
	}

	@Override
	public boolean isRoomGallery( Level level ){
		return RoomGallery.isGallery( level );
	}

	@Override
	public boolean buildRoomGallery( RegularLevel level ){
		return new RoomGallery().build( level );
	}

	@Override
	public int regionDepth( int depth ){
		return RoomGallery.regionDepth( depth );
	}

	@Override
	public int regionBranch( int depth, int branch ){
		return RoomGallery.regionBranch( depth, branch );
	}

	@Override
	public int lowestDepth(){
		return EffectGalleryLevel.DEPTH;
	}

	@Override
	public Level testRoomLevel(){
		Level trial = DevouredKingTrialLevel.takeBelow();
		if (trial == null) trial = DevouredKingTrialLevel.takePlanned();
		return trial != null ? trial : new TestRoomLevel();
	}

	@Override
	public boolean isTestFloor( Level level ){
		return level instanceof TestLevel || level instanceof DevouredKingTrialLevel || RoomGallery.isGallery( level );
	}

	@Override
	public boolean ignoresHeroBaseDefense( Char enemy ){
		return enemy instanceof SkilledDummy;
	}

	@Override
	public Boolean heroUnlocked( HeroClass heroClass ){
		return ENABLED ? heroUnlocks.get( heroClass ) : null;
	}

	@Override
	public void heroUnlocked( HeroClass heroClass, Boolean unlocked ){
		if (!ENABLED) return;
		if (unlocked == null) heroUnlocks.remove( heroClass );
		else                  heroUnlocks.put( heroClass, unlocked );
	}

	@Override
	public List<Rankings.Record> exampleRankings(){
		return RankingExamples.shown();
	}

	@Override
	public int installedVersionCode(){
		return PretendInstalled.code();
	}

	@Override
	public Window debugWindow(){
		return new WndDebug();
	}

	@Override
	public Window titleDebugWindow(){
		return new WndTitleDebug();
	}
}
