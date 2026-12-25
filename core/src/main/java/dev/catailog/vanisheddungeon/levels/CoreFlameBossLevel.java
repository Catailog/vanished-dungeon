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
import dev.catailog.vanisheddungeon.actors.CellSharing;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.actors.blobs.FloorHeat;
import dev.catailog.vanisheddungeon.actors.blobs.ScatteredFlame;
import dev.catailog.vanisheddungeon.actors.buffs.Burning;
import dev.catailog.vanisheddungeon.actors.mobs.CoolingValve;
import dev.catailog.vanisheddungeon.actors.mobs.CoreFlame;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.tiles.custom.HotFloor;
import com.watabou.utils.Bundle;
import com.watabou.utils.Point;

public class CoreFlameBossLevel extends ArenaHallBossLevel {

	@Override
	protected boolean breaksDespiteBoss( int cell ) {
		return map[cell] == Terrain.STATUE;
	}

	{
		color1 = 0x528c32;
		color2 = 0x7eb642;
	}

	//아레나 가운데에서 대각선으로 떨어진 냉각 밸브 자리
	private static final int VALVE_OFFSET = 5;

	private static final int MIDDLE_MARGIN = 5;
	private static final int MIDDLE_CHAMFER = 2;

	//1페이즈 불씨 자리도 데워진 칸이 되는지. 거짓이면 원래 불처럼 불꽃 입자로 보이고 불을 붙인다
	private static final boolean SCATTERED_FLAME_HEATS = false;

	@Override
	public boolean heats( Class<? extends Blob> fire ) {
		return fire == FloorHeat.class || (SCATTERED_FLAME_HEATS && fire == ScatteredFlame.class);
	}

	//불붙음을 출처로 피해를 줘 저항, 면역, 죽음 기록은 불붙음과 같지만 불붙음 상태는 걸지 않는다.
	//서 있는 차례마다 불붙음 한 번이 다 타는 동안의 피해의 절반(방어구로 줄지 않음)
	@Override
	public void heat( Char ch ) {
		if (ch.flying || water[ch.pos] || ch.isImmune( Burning.class )) return;
		ch.damage( Burning.fullDamage() / 2, new Burning() );
	}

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
	protected boolean build() {
		if (!super.build()) return false;
		HotFloor.cover( this );
		return true;
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		HotFloor.cover( this );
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
		CellSharing.makeRoom( boss.pos );
		GameScene.add( boss );
		boss.notice();

		Dungeon.hero.interrupt();
		Dungeon.hero.checkVisibleMobs();

		playBossMusic();
	}
}
