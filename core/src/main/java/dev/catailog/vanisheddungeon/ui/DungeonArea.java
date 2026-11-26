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

package dev.catailog.vanisheddungeon.ui;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.journal.Document;
import dev.catailog.vanisheddungeon.levels.BreweryLevel;
import dev.catailog.vanisheddungeon.levels.CavesLevel;
import dev.catailog.vanisheddungeon.levels.CityLevel;
import dev.catailog.vanisheddungeon.levels.ForgeLevel;
import dev.catailog.vanisheddungeon.levels.HallsLevel;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.PrisonLevel;
import dev.catailog.vanisheddungeon.levels.QuartzCavesLevel;
import dev.catailog.vanisheddungeon.levels.RegularLevel;
import dev.catailog.vanisheddungeon.levels.ResidenceLevel;
import dev.catailog.vanisheddungeon.levels.SewerLevel;

//탈출할 때 지나는 던전. 일반 층의 클래스로 알아본다
public enum DungeonArea {

	SEWERS( SewerLevel.class, "Sewers", Assets.Splashes.SEWERS ),
	PRISON( PrisonLevel.class, "Prison", Assets.Splashes.PRISON ),
	RESIDENCE( ResidenceLevel.class, "Residence", Assets.Splashes.RESIDENCE ),
	CAVES( CavesLevel.class, "Caves", Assets.Splashes.CAVES ),
	QUARTZ_CAVES( QuartzCavesLevel.class, "Quartz_Caves", Assets.Splashes.QUARTZ_CAVES ),
	CITY( CityLevel.class, "City", Assets.Splashes.CITY ),
	BREWERY( BreweryLevel.class, "Brewery", Assets.Splashes.BREWERY ),
	HALLS( HallsLevel.class, "Halls", Assets.Splashes.HALLS ),
	FORGE( ForgeLevel.class, "Forge", Assets.Splashes.FORGE );

	public final Class<? extends RegularLevel> levelClass;
	public final String introPage;
	public final String splash;

	DungeonArea( Class<? extends RegularLevel> levelClass, String introPage, String splash ) {
		this.levelClass = levelClass;
		this.introPage = introPage;
		this.splash = splash;
	}

	public String title() {
		return Document.INTROS.pageTitle( introPage );
	}

	//층을 짓기 전에도 Dungeon.newLevel과 같은 분기로 그 깊이의 던전을 고른다. 0층과 25층 이후는 원작처럼 전당이다
	public static DungeonArea at( int depth ) {
		switch ((int) Math.ceil( depth / 5f )) {
			case 1:
				return SEWERS;
			case 2:
				return Dungeon.wardenResidence() ? RESIDENCE : PRISON;
			case 3:
				return Dungeon.quartzCaves() ? QUARTZ_CAVES : CAVES;
			case 4:
				return Dungeon.brewery() ? BREWERY : CITY;
			default:
				return depth > 20 && depth < 25 && Dungeon.twentiethBoss != null && Dungeon.twentiethBoss.isAlternateBoss()
						? FORGE : HALLS;
		}
	}

	public static DungeonArea of( Level level ) {
		if (level == null) return null;
		for (DungeonArea d : values()) {
			if (d.levelClass == level.getClass()) return d;
		}
		return null;
	}
}
