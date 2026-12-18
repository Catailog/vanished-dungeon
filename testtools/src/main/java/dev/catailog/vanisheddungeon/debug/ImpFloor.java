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

package dev.catailog.vanisheddungeon.debug;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.GamesInProgress;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Imp;
import dev.catailog.vanisheddungeon.effects.TargetedCell;
import dev.catailog.vanisheddungeon.levels.BreweryLevel;
import dev.catailog.vanisheddungeon.levels.CityLevel;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.scenes.DetachedScene;
import com.watabou.utils.PathFinder;

import java.io.IOException;
import java.util.ArrayList;

//임프 방이 있는 본층과 그 방 가운데의 입구 칸. 금고 입구는 도시 층에, 투기장 입구는 양조장 층에만 있다
public final class ImpFloor {

	private static final int DEPTH_MIN = 17;
	private static final int DEPTH_MAX = 19;

	public final int depth;
	public final int entrance;

	private ImpFloor( int depth, int entrance ) {
		this.depth = depth;
		this.entrance = entrance;
	}

	//이미 지은 층에서 찾고, 없으면 영웅이 있는 깊이가 아닌 층 하나를 임프 방이 있게 지어 저장해 둔다
	public static ImpFloor get( boolean colosseum ) {
		if (Dungeon.branch == 0) {
			ImpFloor found = on( Dungeon.level, Dungeon.depth, colosseum );
			if (found != null) return found;
		}
		return DetachedScene.run( () -> elsewhere( colosseum ) );
	}

	private static ImpFloor elsewhere( boolean colosseum ) {
		Level here = Dungeon.level;
		int depth = Dungeon.depth;
		int branch = Dungeon.branch;

		//층을 되살리거나 지으면 지금 깊이, 지도 크기, 조준 표시, 액터 목록이 그 층의 것으로 바뀐다
		Actor.fixTime();
		ArrayList<TargetedCell> targeted = new ArrayList<>( TargetedCell.cells.valueList() );
		try {
			for (int d = DEPTH_MIN; d <= DEPTH_MAX; d++) {
				if (!Dungeon.levelHasBeenGenerated( d, 0 ) || branch == 0 && d == depth) continue;
				ImpFloor found = on( read( d ), d, colosseum );
				if (found != null) return found;
			}
			return build( depthToBuild( depth ), colosseum );
		} finally {
			Dungeon.level = here;
			Dungeon.depth = depth;
			Dungeon.branch = branch;
			PathFinder.setMapSize( here.width(), here.height() );
			TargetedCell.cells.clear();
			for (TargetedCell cell : targeted) TargetedCell.cells.put( cell.pos, cell );
			Actor.clear();
			Actor.init();
		}
	}

	private static ImpFloor on( Level level, int depth, boolean colosseum ) {
		if (!(level instanceof CityLevel) || level instanceof BreweryLevel != colosseum) return null;
		for (LevelTransition t : level.transitions) {
			if (t.type == LevelTransition.Type.BRANCH_EXIT) return new ImpFloor( depth, t.cell() );
		}
		return null;
	}

	private static Level read( int depth ) {
		Dungeon.depth = depth;
		Dungeon.branch = 0;
		try {
			return Dungeon.loadLevel( GamesInProgress.curSlot );
		} catch (IOException e) {
			VanishedDungeon.reportException( e );
			return null;
		}
	}

	private static int depthToBuild( int heroDepth ) {
		int built = -1;
		for (int d = DEPTH_MIN; d <= DEPTH_MAX; d++) {
			if (d == heroDepth) continue;
			if (!Dungeon.levelHasBeenGenerated( d, 0 )) return d;
			if (built < 0) built = d;
		}
		return built;
	}

	//고른 쪽은 이 층에만 쓰고 되돌려, 시험하던 판의 나머지 층은 원래 쪽으로 남는다
	private static ImpFloor build( int depth, boolean colosseum ) {
		Boolean brewery = Dungeon.forcedBrewery;
		//층을 지으면 영웅이 그 층으로 내려간 것으로 셈한다. 가장 깊은 층은 그 층에 도착할 때 다시 세지 않으므로 그대로 둔다
		boolean noKillingSoFar = Statistics.qualifiedForNoKilling;
		boolean noKillingDone = Statistics.completedWithNoKilling;
		boolean bossChallenge = Statistics.qualifiedForBossChallengeBadge;
		Dungeon.forcedBrewery = colosseum;
		Imp.Quest.forceRoom( true );
		try {
			Dungeon.depth = depth;
			Dungeon.branch = 0;
			Level level = Dungeon.newLevel();
			Dungeon.level = level;
			Dungeon.saveLevel( GamesInProgress.curSlot );
			return on( level, depth, colosseum );
		} catch (IOException e) {
			throw new RuntimeException( e );
		} finally {
			Dungeon.forcedBrewery = brewery;
			Imp.Quest.forceRoom( false );
			Statistics.qualifiedForNoKilling = noKillingSoFar;
			Statistics.completedWithNoKilling = noKillingDone;
			Statistics.qualifiedForBossChallengeBadge = bossChallenge;
		}
	}
}
