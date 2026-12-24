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

import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;

import java.io.IOException;
import java.util.Collection;
import java.util.HashSet;

//화면에 나오지 않는 기록. 다른 기능이 이 기록으로 열리거나 보상을 준다
public class Badges {

	public enum Badge {
		FIRST_CLEAR,  //첫 탈출 보상
		VICTORY,      //시드 고정과 일일 도전 해금
		BOSS_SLAIN_1  //뱀의 회피 도움말을 그만 띄움
	}

	private static HashSet<Badge> global;

	private static boolean saveNeeded = false;

	public static final String BADGES_FILE	= "badges.dat";
	private static final String BADGES		= "badges";

	public static HashSet<Badge> restore( Bundle bundle ) {
		HashSet<Badge> badges = new HashSet<>();
		if (bundle == null) return badges;

		String[] names = bundle.getStringArray( BADGES );
		if (names == null) return badges;

		for (String name : names) {
			Badge badge = byName( name );
			if (badge != null) badges.add( badge );
		}
		return badges;
	}

	//예전 버전의 저장 파일과 계정에는 지금 없는 배지 이름이 남아 있어 없으면 null
	public static Badge byName( String name ) {
		for (Badge badge : Badge.values()) {
			if (badge.name().equals( name )) return badge;
		}
		return null;
	}

	public static void store( Bundle bundle, HashSet<Badge> badges ) {
		String[] names = new String[badges.size()];
		int count = 0;
		for (Badge badge : badges) {
			names[count++] = badge.name();
		}
		bundle.put( BADGES, names );
	}

	public static void loadGlobal() {
		if (global == null) {
			try {
				Bundle bundle = FileUtils.recordsFromFile( BADGES_FILE );
				global = restore( bundle );

			} catch (IOException e) {
				global = new HashSet<>();
			}
		}
	}

	public static void saveGlobal(){
		saveGlobal(false);
	}

	public static synchronized void saveGlobal(boolean force) {
		if (saveNeeded || force) {
			//쓰는 동안 턴 스레드에서 얻은 배지가 다시 올릴 수 있게 먼저 내린다
			saveNeeded = false;

			Bundle bundle = new Bundle();
			store( bundle, global );

			try {
				FileUtils.bundleToFile(BADGES_FILE, bundle);
			} catch (IOException e) {
				saveNeeded = true;
				VanishedDungeon.reportException(e);
			}
		}
	}

	public static void validateBossSlain() {
		if (Dungeon.depth == 5) unlock( Badge.BOSS_SLAIN_1 );
	}

	public static void validateVictory() {
		unlock( Badge.VICTORY );
	}

	public static void validateFirstClear() {
		boolean first = !isUnlocked( Badge.FIRST_CLEAR );
		unlock( Badge.FIRST_CLEAR );
		if (first && isUnlocked( Badge.FIRST_CLEAR )) {
			Legacy.earnBadgeReward( Legacy.FIRST_CLEAR, Legacy.FIRST_CLEAR_REWARD );
			GLog.p( GLog.HERO, Legacy.paysObols()
					? Messages.get( Legacy.class, "first_clear", Legacy.FIRST_CLEAR_REWARD )
					: Messages.get( Badges.class, "first_escape" ) );
		}
	}

	public static boolean isUnlocked( Badge badge ) {
		return global.contains( badge );
	}

	public static HashSet<Badge> allUnlocked(){
		loadGlobal();
		return new HashSet<>(global);
	}

	private static synchronized void unlock( Badge badge ){
		if (!isUnlocked(badge) && Dungeon.customSeedText.isEmpty()){
			global.add( badge );
			saveNeeded = true;
		}
	}

	//다른 곳에서 이미 얻은 배지라 지금 판이 시드 판인지는 따지지 않는다
	public static synchronized void addGlobal( Collection<Badge> badges ){
		loadGlobal();
		if (global.addAll( badges )) saveNeeded = true;
	}
}
