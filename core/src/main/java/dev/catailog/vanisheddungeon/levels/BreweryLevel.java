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
import dev.catailog.vanisheddungeon.tiles.custom.Carpet;

import java.util.ArrayList;

public class BreweryLevel extends CityLevel {

	{
		color1 = 0x5c3d22;
		color2 = 0xc9a86a;
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_BREWERY;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_BREWERY;
	}

	@Override
	public String featuresTex() {
		return Assets.Environment.TERRAIN_FEATURES_BREWERY;
	}

	@Override
	public String raisedTerrainTex() {
		return Assets.Environment.RAISED_TERRAIN_BREWERY;
	}

	@Override
	protected boolean build() {
		if (!super.build()) return false;
		//양탄자와 그 위의 계단, 석상, 받침대 그림은 도시 바닥에 맞춘 것이라, 이 층에서는 걷어 내고 바닥 시트의 그림을 보임
		customTiles.removeIf( tile -> tile instanceof Carpet );
		return true;
	}

	@Override
	protected ArrayList<Class<? extends Mob>> mobRotation() {
		return MobSpawner.getBreweryMobRotation( Dungeon.depth );
	}

	@Override
	public boolean regionDecoAltHangsOverChasm() {
		return true;
	}

	@Override
	protected boolean hasCityEffects() {
		return false;
	}

	@Override
	protected int regionDecoAltFloor() {
		return Terrain.CHASM;
	}
}
