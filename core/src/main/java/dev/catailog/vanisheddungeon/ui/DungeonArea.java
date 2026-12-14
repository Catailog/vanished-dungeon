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
import dev.catailog.vanisheddungeon.journal.Journal;
import dev.catailog.vanisheddungeon.journal.VisitedDungeons;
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
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.TitleDungeonMap;

//타이틀 화면 뒤에 그릴 수 있는 던전. 그 던전의 층 클래스로 지도를 짓고 그리므로 방, 타일, 물, 연출이 게임과 같다
public enum DungeonArea {

	SEWERS( SewerLevel.class, 3, "Sewers", Assets.Splashes.SEWERS, Terrain.REGION_DECO ),
	PRISON( PrisonLevel.class, 7, "Prison", Assets.Splashes.PRISON, Terrain.STATUE ),
	RESIDENCE( ResidenceLevel.class, 7, "Residence", Assets.Splashes.RESIDENCE, Terrain.REGION_DECO ),
	CAVES( CavesLevel.class, 12, "Caves", Assets.Splashes.CAVES, Terrain.REGION_DECO ),
	QUARTZ_CAVES( QuartzCavesLevel.class, 12, "Quartz_Caves", Assets.Splashes.QUARTZ_CAVES, Terrain.STATUE ),
	CITY( CityLevel.class, 17, "City", Assets.Splashes.CITY, Terrain.STATUE ),
	BREWERY( BreweryLevel.class, 17, "Brewery", Assets.Splashes.BREWERY, Terrain.REGION_DECO ),
	HALLS( HallsLevel.class, 22, "Halls", Assets.Splashes.HALLS, Terrain.REGION_DECO ),
	FORGE( ForgeLevel.class, 22, "Forge", Assets.Splashes.FORGE, Terrain.REGION_DECO );

	public final Class<? extends RegularLevel> levelClass;
	//방 확률, 타일 그림, 지형 꾸미기 줄이 깊이로 정해지므로 그 던전의 일반 층 깊이로 짓고 그린다
	public final int depth;
	public final String introPage;
	public final String splash;
	public final int thumbObstacle;

	DungeonArea( Class<? extends RegularLevel> levelClass, int depth, String introPage, String splash, int thumbObstacle ) {
		this.levelClass = levelClass;
		this.depth = depth;
		this.introPage = introPage;
		this.splash = splash;
		this.thumbObstacle = thumbObstacle;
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

	public Level thumbnail() {
		return TitleDungeonMap.thumbnail( levelClass, depth, thumbObstacle );
	}

	public boolean visited() {
		Journal.loadGlobal();
		return VisitedDungeons.contains( this );
	}

	public static DungeonArea of( Level level ) {
		if (level == null) return null;
		for (DungeonArea d : values()) {
			if (d.levelClass == level.getClass()) return d;
		}
		return null;
	}
}
