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

package dev.catailog.vanisheddungeon.items.journal;

import dev.catailog.vanisheddungeon.journal.Document;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;

public class RegionLorePage {

	public static DocumentPage pageForDoc( Document doc ){
		switch (doc){
			case SEWERS_GUARD: default:     return new RegionLorePage.Sewers();
			case PRISON_WARDEN:             return new RegionLorePage.Prison();
			case CAVES_EXPLORER:            return new RegionLorePage.Caves();
			case CITY_WARLOCK:              return new RegionLorePage.City();
			case HALLS_KING:                return new RegionLorePage.Halls();
			case RESIDENCE_WARDEN:          return new RegionLorePage.Residence();
			case QUARTZ_GEMCUTTER:          return new RegionLorePage.QuartzCaves();
			case BREWERY_DISTILLER:         return new RegionLorePage.Brewery();
			case FORGE_STOKER:              return new RegionLorePage.Forge();
		}
	}

	public static class Sewers extends DocumentPage {
		{
			image = ItemSpriteSheet.SEWER_PAGE;
		}

		@Override
		public Document document() {
			return Document.SEWERS_GUARD;
		}
	}

	public static class Prison extends DocumentPage {
		{
			image = ItemSpriteSheet.PRISON_PAGE;
		}

		@Override
		public Document document() {
			return Document.PRISON_WARDEN;
		}
	}

	public static class Caves extends DocumentPage {
		{
			image = ItemSpriteSheet.CAVES_PAGE;
		}

		@Override
		public Document document() {
			return Document.CAVES_EXPLORER;
		}
	}

	public static class City extends DocumentPage {
		{
			image = ItemSpriteSheet.CITY_PAGE;
		}

		@Override
		public Document document() {
			return Document.CITY_WARLOCK;
		}
	}

	public static class Halls extends DocumentPage {
		{
			image = ItemSpriteSheet.HALLS_PAGE;
		}

		@Override
		public Document document() {
			return Document.HALLS_KING;
		}
	}

	public static class Residence extends DocumentPage {
		{
			image = ItemSpriteSheet.RESIDENCE_PAGE;
		}

		@Override
		public Document document() {
			return Document.RESIDENCE_WARDEN;
		}
	}

	public static class QuartzCaves extends DocumentPage {
		{
			image = ItemSpriteSheet.QUARTZ_PAGE;
		}

		@Override
		public Document document() {
			return Document.QUARTZ_GEMCUTTER;
		}
	}

	public static class Brewery extends DocumentPage {
		{
			image = ItemSpriteSheet.BREWERY_PAGE;
		}

		@Override
		public Document document() {
			return Document.BREWERY_DISTILLER;
		}
	}

	public static class Forge extends DocumentPage {
		{
			image = ItemSpriteSheet.FORGE_PAGE;
		}

		@Override
		public Document document() {
			return Document.FORGE_STOKER;
		}
	}

}
