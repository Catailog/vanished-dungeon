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

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.mobs.CoolingValve;
import dev.catailog.vanisheddungeon.actors.mobs.CoreFlame;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import com.watabou.utils.Point;

public class CoreFlameBossLevel extends ArenaHallBossLevel {

	{
		color1 = 0x5c3d22;
		color2 = 0xc9a86a;
	}

	//아레나 가운데에서 대각선으로 떨어진 냉각 밸브 자리
	private static final int VALVE_OFFSET = 5;

	private static final int MIDDLE_MARGIN = 5;
	private static final int MIDDLE_CHAMFER = 2;

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_CORE_FLAME;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_CORE_FLAME;
	}

	@Override
	public String featuresTex() {
		return Assets.Environment.TERRAIN_FEATURES_CORE_FLAME;
	}

	@Override
	public String raisedTerrainTex() {
		return Assets.Environment.RAISED_TERRAIN_CORE_FLAME;
	}

	@Override
	public boolean regionDecoAltHangsOverChasm() {
		return true;
	}

	@Override
	protected Class<?> textClass() {
		return BreweryLevel.class;
	}

	private int[] valveCells() {
		Point c = ARENA.center();
		int[] cells = new int[4];
		int i = 0;
		for (int dx = -VALVE_OFFSET; dx <= VALVE_OFFSET; dx += 2 * VALVE_OFFSET) {
			for (int dy = -VALVE_OFFSET; dy <= VALVE_OFFSET; dy += 2 * VALVE_OFFSET) {
				cells[i++] = pointToCell( new Point( c.x + dx, c.y + dy ) );
			}
		}
		return cells;
	}

	@Override
	protected void paintArena() {
		super.paintArena();
		fillOctagon( ARENA, MIDDLE_MARGIN, MIDDLE_CHAMFER, Terrain.EMPTY_SP );
		for (int cell : valveCells()) {
			Painter.set( this, cell, Terrain.EMPTY_SP );
		}
	}

	@Override
	public void occupyCell( Char ch ) {
		super.occupyCell( ch );
		if (ch == Dungeon.hero && !fightTriggered && insideArena( ch.pos )) {
			startFight();
		}
	}

	private void startFight() {
		closeArena();

		for (int cell : valveCells()) {
			CoolingValve valve = new CoolingValve();
			valve.pos = cell;
			GameScene.add( valve );
		}

		CoreFlame boss = new CoreFlame();
		boss.state = boss.HUNTING;
		boss.pos = pointToCell( ARENA.center() );
		GameScene.add( boss );
		boss.notice();

		Dungeon.hero.interrupt();
		Dungeon.hero.checkVisibleMobs();

		playBossMusic();
	}
}
