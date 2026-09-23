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
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.MobSpawner;
import dev.catailog.vanisheddungeon.messages.Messages;

import java.util.ArrayList;

public class QuartzCavesLevel extends CavesLevel {

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_QUARTZ_CAVES;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_QUARTZ_CAVES;
	}

	@Override
	public String featuresTex() {
		return Assets.Environment.TERRAIN_FEATURES_QUARTZ_CAVES;
	}

	@Override
	protected ArrayList<Class<?extends Mob>> mobRotation() {
		return MobSpawner.getMobRotation(Dungeon.depth, MobSpawner.QUARTZ_CAVES_SUBSTITUTES);
	}

	@Override
	public String tileName( int tile ) {
		switch (tile) {
			case Terrain.GRASS:
				return Messages.get(QuartzCavesLevel.class, "grass_name");
			case Terrain.HIGH_GRASS:
				return Messages.get(QuartzCavesLevel.class, "high_grass_name");
			default:
				return super.tileName( tile );
		}
	}

	@Override
	public String tileDesc( int tile ) {
		switch (tile) {
			case Terrain.HIGH_GRASS:
				return Messages.get(QuartzCavesLevel.class, "high_grass_desc");
			case Terrain.WALL_DECO:
				return Messages.get(QuartzCavesLevel.class, "wall_deco_desc");
			default:
				return super.tileDesc( tile );
		}
	}
}
