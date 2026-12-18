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
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Roots;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfTeleportation;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.CellSelector;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.utils.GLog;
import dev.catailog.vanisheddungeon.windows.WndDebug;

import com.watabou.noosa.Game;
import com.watabou.utils.PathFinder;

public final class CellMove {

	private CellMove() {}

	//취소할 때까지 칸을 거듭 고른다
	public static void start() {
		GameScene.selectCell( new CellSelector.Listener() {
			@Override
			public void onSelect( Integer cell ) {
				if (cell == null) return;
				moveTo( cell );
				//고른 직후에는 GameScene.ready()가 기본 고르기로 되돌리므로 그다음에 다시 건다
				Level level = Dungeon.level;
				Game.runOnRenderThread( () -> {
					if (Game.scene() instanceof GameScene && Dungeon.level == level
							&& Dungeon.hero.isAlive() && Dungeon.hero.ready) {
						start();
					}
				} );
			}

			@Override
			public String prompt() {
				return Messages.get( WndDebug.class, "cell_prompt" );
			}
		} );
	}

	private static void moveTo( int cell ) {
		Hero hero = Dungeon.hero;
		int target = landing( Dungeon.level, hero, cell );
		if (target == -1) {
			GLog.w( Messages.get( WndDebug.class, "cell_blocked" ) );
			return;
		}
		if (target != hero.pos) place( target );
	}

	static void place( int cell ) {
		Hero hero = Dungeon.hero;
		//길이 이어졌는지와 전투 중 순간이동 제한을 보지 않으려고 appear()를 바로 쓴다
		Buff.detach( hero, Roots.class );
		ScrollOfTeleportation.appear( hero, cell );
		if (!hero.isAlive()) return;
		hero.interrupt();
		Dungeon.observe();
		GameScene.updateFog();
		hero.checkVisibleMobs();
	}

	//고른 칸에 다른 캐릭터가 있으면 그 둘레에서 영웅과 가장 가까운 빈칸. 설 수 없으면 -1
	static int landing( Level level, Hero hero, int cell ) {
		if (standable( level, hero, cell )) return cell;

		Char there = Actor.findChar( cell );
		if (there == null || there == hero) return -1;
		int best = -1;
		for (int n : PathFinder.NEIGHBOURS8) {
			int c = cell + n;
			if (standable( level, hero, c )
					&& (best == -1 || level.trueDistance( c, hero.pos ) < level.trueDistance( best, hero.pos ))) {
				best = c;
			}
		}
		return best;
	}

	private static boolean standable( Level level, Hero hero, int cell ) {
		if (!level.insideMap( cell ) || !(level.passable[cell] || level.avoid[cell])) return false;
		if (level.pit[cell] && !hero.flying) return false;
		Char there = Actor.findChar( cell );
		return there == null || there == hero;
	}
}
