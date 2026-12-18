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

package dev.catailog.vanisheddungeon.levels;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.TestMode;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.windows.WndDebugBoss;

import java.util.ArrayList;

//디버그 창이 고른 구간부터 싸우는 시험 갈래의 25층. 들어온 계단은 본 던전 24층으로 이어진다
public class DevouredKingTrialLevel extends DevouredKingLevel {

	public static final int DEPTH = 25;
	private static final int ABOVE = DEPTH - 1;
	private static final Integer GENERATED = DEPTH + 1000 * TestMode.TEST_BRANCH;
	private static final Integer BELOW_GENERATED = GENERATED + 1;

	private static boolean planned = false;
	private static int plannedPhase;
	private static boolean plannedSoldiers;

	public static void plan( int phase, boolean soldiers ) {
		planned = true;
		plannedPhase = phase;
		plannedSoldiers = soldiers;
		Dungeon.generatedLevels.remove( GENERATED );
		Dungeon.generatedLevels.remove( BELOW_GENERATED );
	}

	//디버그 창에서 고른 싸움이 없으면 null
	public static DevouredKingTrialLevel takePlanned() {
		if (!planned) return null;
		planned = false;
		DevouredKingTrialLevel level = new DevouredKingTrialLevel();
		level.startAt( plannedPhase, plannedSoldiers );
		//테스트 층은 새 층으로 세지 않아, 직접 적어 두어야 돌아올 때 저장된 층을 연다
		Dungeon.generatedLevels.add( GENERATED );
		return level;
	}

	private static boolean goingBelow = false;

	//다음에 여는 시험 갈래의 26층을 새로 짓는다
	public static void planBelow() {
		goingBelow = true;
		Dungeon.generatedLevels.remove( BELOW_GENERATED );
	}

	//싸움터의 문으로 내려가는 길이 아니면 null
	public static Level takeBelow() {
		if (!goingBelow) return null;
		goingBelow = false;
		return Dungeon.depth == DEPTH + 1 ? new DevouredKingLastTrialLevel() : null;
	}

	@Override
	protected boolean build() {
		if (!super.build()) return false;
		LevelTransition entrance = getTransition( LevelTransition.Type.REGULAR_ENTRANCE );
		entrance.destDepth = ABOVE;
		entrance.destBranch = 0;
		entrance.destType = LevelTransition.Type.REGULAR_EXIT;
		return true;
	}

	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ) {
		if (!locked && transition.type == LevelTransition.Type.REGULAR_ENTRANCE) {
			if (Dungeon.twentiethBoss == null && !Dungeon.levelHasBeenGenerated( ABOVE, 0 )) {
				WndDebugBoss.setTwentiethBossRoute( true );
			}
			Buff.affect( hero, WayBack.class );
		}
		goingBelow = !locked && transition.type == LevelTransition.Type.REGULAR_EXIT
				&& !Dungeon.levelHasBeenGenerated( DEPTH + 1, TestMode.TEST_BRANCH );
		return super.activateTransition( hero, transition );
	}

	//위층은 도착한 뒤에야 열리므로, 그 층에서 내려가는 계단을 시험 싸움터로 돌린다
	public static class WayBack extends Buff {

		{
			//영웅이 도착하자마자 계단을 밟기 전
			actPriority = HERO_PRIO + 1;
		}

		@Override
		public boolean act() {
			if (Dungeon.level instanceof DevouredKingTrialLevel) {
				spend( TICK );
				return true;
			}
			if (Dungeon.depth == ABOVE && Dungeon.branch == 0) {
				LevelTransition exit = Dungeon.level.getTransition( LevelTransition.Type.REGULAR_EXIT );
				if (exit.type == LevelTransition.Type.REGULAR_EXIT) exit.destBranch = TestMode.TEST_BRANCH;
			}
			detach();
			return true;
		}
	}

	//싸우다 쓰러져 되살아날 때 이 층을 새로 짓기 바로 앞에 불린다
	@Override
	public ArrayList<Item> getItemsToPreserveFromSealedResurrect() {
		plan( startPhase(), startsWithSoldiers() );
		return super.getItemsToPreserveFromSealedResurrect();
	}
}
