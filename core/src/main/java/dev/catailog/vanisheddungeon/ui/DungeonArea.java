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
import dev.catailog.vanisheddungeon.messages.Messages;

import java.util.Locale;

//탈출할 때 지나는 던전. 일반 층의 클래스로 알아본다
public enum DungeonArea {

	SEWERS( SewerLevel.class, "Sewers" ),
	PRISON( PrisonLevel.class, "Prison" ),
	RESIDENCE( ResidenceLevel.class, null ),
	CAVES( CavesLevel.class, "Caves" ),
	QUARTZ_CAVES( QuartzCavesLevel.class, null ),
	CITY( CityLevel.class, "City" ),
	BREWERY( BreweryLevel.class, null ),
	HALLS( HallsLevel.class, "Halls" ),
	FORGE( ForgeLevel.class, null );

	public final Class<? extends RegularLevel> levelClass;
	//다섯 기본 던전은 지역 소개 쪽의 이름을 그대로 쓴다
	public final String introPage;

	DungeonArea( Class<? extends RegularLevel> levelClass, String introPage ) {
		this.levelClass = levelClass;
		this.introPage = introPage;
	}

	public String title() {
		return introPage != null ? Document.INTROS.pageTitle( introPage ) : Messages.get( DungeonArea.class, name().toLowerCase( Locale.ENGLISH ) );
	}

	public static DungeonArea of( Level level ) {
		if (level == null) return null;
		for (DungeonArea d : values()) {
			if (d.levelClass == level.getClass()) return d;
		}
		return null;
	}
}
