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

import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.HeroAction;
import dev.catailog.vanisheddungeon.actors.mobs.Mimic;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.effects.TargetedCell;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.levels.traps.Trap;
import dev.catailog.vanisheddungeon.replay.ReplayStage;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.InterlevelScene;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * 쓰러진 영웅이 유령이 되어 멈춘 던전을 둘러본다.
 * 영웅은 쓰러진 채(체력 0)라서 턴이 돌지 않고, 살아 있어야 하는 행동은 모두 저절로 막힌다.
 * 걷기와 층 옮기기는 턴을 거치지 않고 여기서만 한다. 층은 메모리에만 두고 파일에 쓰지 않는다.
 */
public final class GhostMode {

	private GhostMode() {}

	private static final int LAST_FLOOR = 26;

	private static class Floor {
		final Level level;
		final ArrayList<TargetedCell> warnings;

		Floor( Level level ) {
			this.level = level;
			warnings = new ArrayList<>( TargetedCell.cells.valueList() );
		}
	}

	private static volatile boolean active = false;

	private static final HashMap<Integer, Floor> floors = new HashMap<>();

	private static int destDepth;
	private static int destBranch;
	private static LevelTransition.Type arrival;

	//유령인 채로 리플레이를 보는 동안에는 유령이 아닌 것으로 친다. 끝나면 보던 자리로 돌아온다
	public static boolean active() {
		return active && !ReplayStage.active();
	}

	public static int destDepth() {
		return destDepth;
	}

	//앞 화면이 닫히며 턴 스레드가 하던 일(순위 기록)을 마친 뒤에 시작한다
	public static void enter() {
		Game.switchScene( GameScene.class, new Game.SceneChangeCallback() {
			@Override
			public void beforeCreate() {
				start();
			}

			@Override
			public void afterCreate() {
			}
		} );
	}

	public static void start() {
		if (active || Dungeon.hero == null || Dungeon.hero.isAlive()) return;
		active = true;
		floors.clear();
		Music.INSTANCE.end();
		Actor.fixTime();
		settle( Dungeon.level, Dungeon.hero.pos );
	}

	public static void leave() {
		if (!active) return;
		active = false;
		floors.clear();
		GameScene.forgetArrival();
		if (InterlevelScene.mode == InterlevelScene.Mode.GHOST) InterlevelScene.mode = InterlevelScene.Mode.NONE;
	}

	// *** 층 옮기기 ***

	//0층은 숨겨진 보스의 자리라 미리 보여 주지 않는다
	private static boolean onTheMainWay( int depth ) {
		return depth >= 1 && depth <= LAST_FLOOR;
	}

	//곁길에서는 그 깊이의 본 층으로 올라간다
	private static int above() {
		return Dungeon.branch == 0 ? Dungeon.depth - 1 : Dungeon.depth;
	}

	private static int below() {
		return Dungeon.branch == 0 || Dungeon.depth < 1 ? Math.max( Dungeon.depth + 1, 1 ) : -1;
	}

	public static boolean canGoUp() {
		return onTheMainWay( above() );
	}

	public static boolean canGoDown() {
		return onTheMainWay( below() );
	}

	public static void goUp() {
		go( above(), 0, Dungeon.branch == 0 ? LevelTransition.Type.REGULAR_EXIT : LevelTransition.Type.BRANCH_EXIT );
	}

	public static void goDown() {
		go( below(), 0, LevelTransition.Type.REGULAR_ENTRANCE );
	}

	private static void go( int depth, int branch, LevelTransition.Type type ) {
		//곁길의 계단은 퀘스트처럼 누구나 볼 수 있는 곳에만 놓인다. 숨겨진 보스에게 가는 계단은 층에 없다
		if (branch == 0 && !onTheMainWay( depth )) return;
		destDepth = depth;
		destBranch = branch;
		arrival = type;
		InterlevelScene.mode = InterlevelScene.Mode.GHOST;
		Game.switchScene( InterlevelScene.class );
	}

	//Dungeon.switchLevel을 거치지 않는다. 그 안의 도착 처리는 모두 판이 이어질 때의 것이다
	public static void travel() throws IOException {
		//떠난 층의 남은 턴 표시가 다시 왔을 때도 그대로이게 시각을 0 근처로 당겨 둔다
		Actor.fixTime();
		floors.put( key( Dungeon.depth, Dungeon.branch ), new Floor( Dungeon.level ) );

		Dungeon.depth = destDepth;
		Dungeon.branch = destBranch;

		Floor seen = floors.get( key( destDepth, destBranch ) );
		TargetedCell.cells.clear();
		Level level;
		if (seen != null) {
			level = seen.level;
			for (TargetedCell cell : seen.warnings) TargetedCell.cells.put( cell.pos, cell );
		} else {
			level = loadOrBuild();
		}
		settle( level, arrivalCell( level, arrival ) );
	}

	private static Level loadOrBuild() throws IOException {
		Bundle statistics = new Bundle();
		Statistics.storeInBundle( statistics );
		try {
			return InterlevelScene.savedOrNewLevel();
		} finally {
			Statistics.restoreFromBundle( statistics );
			GameScene.forgetArrival();
		}
	}

	private static int key( int depth, int branch ) {
		return depth + 1000*branch;
	}

	private static void settle( Level level, int pos ) {
		Hero hero = Dungeon.hero;
		PathFinder.setMapSize( level.width(), level.height() );
		Dungeon.level = level;
		hero.pos = pos;
		hero.fieldOfView = level.heroFOV;
		hero.curAction = hero.lastAction = null;
		hero.ready = true;

		Actor.clear();
		Actor.init();

		reveal( level );
		Dungeon.observe();
	}

	private static void reveal( Level level ) {
		for (int i = 0; i < level.length(); i++) {
			if ((Terrain.flags[level.map[i]] & Terrain.SECRET) != 0) level.discover( i );
		}
		for (Trap trap : level.traps.valueList()) {
			if (!trap.visible) trap.reveal();
		}
		for (Heap heap : level.heaps.valueList()) name( heap.items );
		for (Mob mob : level.mobs) {
			if (!(mob instanceof Mimic)) continue;
			if (mob.alignment == Char.Alignment.NEUTRAL) mob.alignment = Char.Alignment.ENEMY;
			if (((Mimic) mob).items != null) name( ((Mimic) mob).items );
		}
	}

	private static void name( Iterable<Item> items ) {
		for (Item item : items) item.identify( false );
	}

	//싸우는 동안 계단을 비우거나 막아 두는 보스층이 있어, 계단에 설 수 없으면 가장 가까운 칸에 선다
	private static int arrivalCell( Level level, LevelTransition.Type type ) {
		LevelTransition stairs = level.getTransition( type );
		int wanted = stairs != null ? level.arrivalCell( stairs ) : level.length()/2 + level.width()/2;
		if (walkable( level, wanted )) return wanted;
		int nearest = wanted;
		float distance = Float.MAX_VALUE;
		for (int i = 0; i < level.length(); i++) {
			if (walkable( level, i ) && level.trueDistance( wanted, i ) < distance) {
				nearest = i;
				distance = level.trueDistance( wanted, i );
			}
		}
		return nearest;
	}

	// *** 걷기 ***

	public static boolean walkable( Level level, int cell ) {
		return cell >= 0 && cell < level.length() && level.insideMap( cell )
				&& (level.passable[cell] || level.avoid[cell] || level.pit[cell] || closedWay( level.map[cell] ));
	}

	private static boolean closedWay( int terrain ) {
		switch (terrain) {
			case Terrain.DOOR: case Terrain.LOCKED_DOOR: case Terrain.HERO_LKD_DR: case Terrain.CRYSTAL_DOOR:
			case Terrain.LOCKED_EXIT: case Terrain.BARRICADE:
				return true;
			default:
				return false;
		}
	}

	public static void walkTo( int cell ) {
		Hero hero = Dungeon.hero;
		LevelTransition stairs = Dungeon.level.getTransition( cell );
		if (stairs != null) {
			hero.curAction = new HeroAction.LvlTransition( walkable( Dungeon.level, cell ) ? cell : stairs.cell() );
		} else {
			hero.curAction = new HeroAction.Move( cell );
		}
	}

	//화면이 프레임마다 부른다
	public static void update() {
		if (!active()) return;
		Hero hero = Dungeon.hero;
		if (hero.sprite == null || hero.sprite.isMoving) return;

		HeroAction action = hero.curAction;
		if (action != null && hero.pos != action.dst) {
			int step = nextStep( hero.pos, action.dst );
			if (step != -1) {
				hero.ready = false;
				int from = hero.pos;
				hero.pos = step;
				hero.sprite.move( from, step );
				return;
			}
			action = null;
		}

		hero.curAction = null;
		if (!hero.ready) {
			hero.ready = true;
			hero.sprite.idle();
		}
		if (action instanceof HeroAction.LvlTransition) {
			LevelTransition stairs = Dungeon.level.getTransition( action.dst );
			if (stairs != null) go( stairs.destDepth, stairs.destBranch, stairs.destType );
		}
	}

	private static int nextStep( int from, int to ) {
		Level level = Dungeon.level;
		boolean[] open = new boolean[level.length()];
		for (int i = 0; i < open.length; i++) open[i] = walkable( level, i );
		return open[to] ? PathFinder.getStep( from, to, open ) : -1;
	}
}
