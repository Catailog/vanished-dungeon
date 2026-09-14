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
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.debug.DodgeDummy;
import dev.catailog.vanisheddungeon.actors.mobs.debug.NormalDummy;
import dev.catailog.vanisheddungeon.actors.mobs.debug.SurprisedDummy;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.levels.traps.AlarmTrap;
import dev.catailog.vanisheddungeon.levels.traps.BlazingTrap;
import dev.catailog.vanisheddungeon.levels.traps.BurningTrap;
import dev.catailog.vanisheddungeon.levels.traps.ChillingTrap;
import dev.catailog.vanisheddungeon.levels.traps.ConfusionTrap;
import dev.catailog.vanisheddungeon.levels.traps.CorrosionTrap;
import dev.catailog.vanisheddungeon.levels.traps.CursingTrap;
import dev.catailog.vanisheddungeon.levels.traps.DisarmingTrap;
import dev.catailog.vanisheddungeon.levels.traps.DisintegrationTrap;
import dev.catailog.vanisheddungeon.levels.traps.DistortionTrap;
import dev.catailog.vanisheddungeon.levels.traps.ExplosiveTrap;
import dev.catailog.vanisheddungeon.levels.traps.FlashingTrap;
import dev.catailog.vanisheddungeon.levels.traps.FlockTrap;
import dev.catailog.vanisheddungeon.levels.traps.FrostTrap;
import dev.catailog.vanisheddungeon.levels.traps.GatewayTrap;
import dev.catailog.vanisheddungeon.levels.traps.GeyserTrap;
import dev.catailog.vanisheddungeon.levels.traps.GnollRockfallTrap;
import dev.catailog.vanisheddungeon.levels.traps.GrimTrap;
import dev.catailog.vanisheddungeon.levels.traps.GrippingTrap;
import dev.catailog.vanisheddungeon.levels.traps.GuardianTrap;
import dev.catailog.vanisheddungeon.levels.traps.OozeTrap;
import dev.catailog.vanisheddungeon.levels.traps.PitfallTrap;
import dev.catailog.vanisheddungeon.levels.traps.PoisonDartTrap;
import dev.catailog.vanisheddungeon.levels.traps.RockfallTrap;
import dev.catailog.vanisheddungeon.levels.traps.ShockingTrap;
import dev.catailog.vanisheddungeon.levels.traps.StormTrap;
import dev.catailog.vanisheddungeon.levels.traps.SummoningTrap;
import dev.catailog.vanisheddungeon.levels.traps.TeleportationTrap;
import dev.catailog.vanisheddungeon.levels.traps.TenguDartTrap;
import dev.catailog.vanisheddungeon.levels.traps.ToxicTrap;
import dev.catailog.vanisheddungeon.levels.traps.Trap;
import dev.catailog.vanisheddungeon.levels.traps.WarpingTrap;
import dev.catailog.vanisheddungeon.levels.traps.WeakeningTrap;
import dev.catailog.vanisheddungeon.levels.traps.WornDartTrap;
import com.watabou.utils.Reflection;

public class TrainingGroundsLevel extends Level {

	@SuppressWarnings("unchecked")
	private static final Class<? extends Trap>[] ALL_TRAPS = new Class[]{
			AlarmTrap.class, BlazingTrap.class, BurningTrap.class, ChillingTrap.class,
			ConfusionTrap.class, CorrosionTrap.class, CursingTrap.class, DisarmingTrap.class,
			DisintegrationTrap.class, DistortionTrap.class, ExplosiveTrap.class, FlashingTrap.class,
			FlockTrap.class, FrostTrap.class, GatewayTrap.class, GeyserTrap.class,
			GnollRockfallTrap.class, GrimTrap.class, GrippingTrap.class, GuardianTrap.class,
			OozeTrap.class, PitfallTrap.class, PoisonDartTrap.class, RockfallTrap.class,
			ShockingTrap.class, StormTrap.class, SummoningTrap.class, TeleportationTrap.class,
			TenguDartTrap.class, ToxicTrap.class, WarpingTrap.class, WeakeningTrap.class,
			WornDartTrap.class
	};

	private static final int TRAPS_PER_GROUP = 3;
	private static final int GROUPS_PER_ROW = 6;
	private static final int TRAP_GRID_TOP = 5;
	private static final int TRAP_GRID_LEFT = 1;

	private static final int TRAP_GRID_ROWS =
			(int)Math.ceil(ALL_TRAPS.length / (float)GROUPS_PER_ROW);
	private static final int TRAP_GRID_WIDTH =
			GROUPS_PER_ROW*(TRAPS_PER_GROUP+1) - 1;
	private static final int TRAP_GRID_HEIGHT =
			TRAP_GRID_ROWS*2 - 1;

	private static final int W = TRAP_GRID_LEFT*2 + TRAP_GRID_WIDTH;
	private static final int H = TRAP_GRID_TOP + TRAP_GRID_HEIGHT + 3;

	{
		color1 = 0x534f3e;
		color2 = 0xb9d661;
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_SEWERS;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_SEWERS;
	}

	@Override
	protected boolean build() {

		setSize(W, H);

		for (int i = 1; i < H - 1; i++) {
			for (int j = 1; j < W - 1; j++) {
				map[i * width() + j] = Terrain.EMPTY;
			}
		}

		int entrance = (H - 2) * width() + W / 2;
		transitions.add(new LevelTransition(this, entrance, LevelTransition.Type.REGULAR_ENTRANCE));
		map[entrance] = Terrain.ENTRANCE;

		layoutTraps();

		return true;
	}

	private void layoutTraps() {
		for (int i = 0; i < ALL_TRAPS.length; i++) {
			int groupRow = i / GROUPS_PER_ROW;
			int groupCol = i % GROUPS_PER_ROW;
			int row = TRAP_GRID_TOP + groupRow*2;
			int col = TRAP_GRID_LEFT + groupCol*(TRAPS_PER_GROUP+1);

			for (int k = 0; k < TRAPS_PER_GROUP; k++) {
				int cell = row*width() + col + k;
				map[cell] = Terrain.TRAP;
				setTrap( Reflection.newInstance(ALL_TRAPS[i]).reveal(), cell );
			}
		}
	}

	@Override
	protected void createMobs() {
		int row = 3 * width();
		int[] cells = {
				row + W/2 - 6,
				row + W/2,
				row + W/2 + 6
		};

		Mob[] dummies = {new NormalDummy(), new DodgeDummy(), new SurprisedDummy()};
		for (int i = 0; i < dummies.length; i++) {
			dummies[i].pos = cells[i];
			mobs.add(dummies[i]);
		}
	}

	@Override
	protected void createItems() {
	}

	@Override
	public Mob createMob() {
		return null;
	}

	@Override
	public Actor addRespawner() {
		return null;
	}

	@Override
	public int randomRespawnCell( Char ch ) {
		return entrance();
	}

}
