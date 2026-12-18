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
import dev.catailog.vanisheddungeon.actors.buffs.AscensionChallenge;
import dev.catailog.vanisheddungeon.actors.buffs.LostInventory;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Imp;
import dev.catailog.vanisheddungeon.levels.ColosseumLevel;
import dev.catailog.vanisheddungeon.levels.VaultLevel;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.InterlevelScene;
import dev.catailog.vanisheddungeon.utils.GLog;
import dev.catailog.vanisheddungeon.windows.WndDebugQuest;
import com.watabou.utils.Random;

//임프에게 금고 퀘스트를 받고 금고 입구로 내려간 것과 같게 한다. 금고는 들어갈 때마다 한 층이고 깊이에 따라 달라지는 것이 없다
public final class VaultEntry {

	private VaultEntry() {}

	private static final int BRANCH = 1;

	public static void enter() {
		Hero hero = Dungeon.hero;
		//실제 금고 입구도 이때는 들여보내지 않는다. 투기장은 소지품을 따로 맡아 두고 있다
		if (hero.buff( AscensionChallenge.class ) != null || hero.buff( LostInventory.class ) != null
				|| Dungeon.level instanceof ColosseumLevel) {
			GLog.w( Messages.get( VaultEntry.class, "blocked" ) );
			return;
		}

		//금고에서 나오면 같은 깊이의 본층으로 돌아온다
		int depth = ImpFloor.get( false ).depth;
		Random.pushGenerator( Dungeon.seedForDepth( depth, BRANCH ) );
		try {
			Imp.Quest.start( false );
		} finally {
			Random.popGenerator();
		}
		VaultLevel.prepareHero( hero );
		//전에 들어간 금고는 그때의 퀘스트에 속함
		Dungeon.generatedLevels.remove( (Integer) (depth + 1000 * BRANCH) );

		GLog.p( Messages.get( VaultEntry.class, "entered", depth ) );
		WndDebugQuest.travel( new LevelTransition( Dungeon.level, hero.pos, LevelTransition.Type.BRANCH_EXIT,
				depth, BRANCH, LevelTransition.Type.BRANCH_ENTRANCE ), InterlevelScene.Mode.DESCEND );
	}
}
