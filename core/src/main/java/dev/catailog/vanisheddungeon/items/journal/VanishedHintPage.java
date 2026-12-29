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
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;

public class VanishedHintPage {

	public static DocumentPage pageForDoc( Document doc ){
		switch (doc){
			case AION_HINTS:                       return new VanishedHintPage.Aion();
			case IASON_HINTS:                      return new VanishedHintPage.Iason();
			case SMINTHEUS_HINTS:                  return new VanishedHintPage.Smintheus();
			case PANGAION_HINTS:                   return new VanishedHintPage.Pangaion();
			case SISYPHUS_HINTS:                   return new VanishedHintPage.Sisyphus();
			case MOIRAI_HINTS:                     return new VanishedHintPage.Moirai();
			case PANDORA_HINTS:                    return new VanishedHintPage.Pandora();
			case GORGON_MERCHANT_HINTS: default:   return new VanishedHintPage.Gorgon();
		}
	}

	public static class Gorgon extends DocumentPage {
		{
			image = ItemSpriteSheet.HALLS_PAGE;
		}

		@Override
		public Document document() {
			return Document.GORGON_MERCHANT_HINTS;
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", document().pageTitle(page()));
		}
	}

	public static class Aion extends DocumentPage {
		{
			image = ItemSpriteSheet.HALLS_PAGE;
		}

		@Override
		public Document document() {
			return Document.AION_HINTS;
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", document().pageTitle(page()));
		}
	}

	public static class Iason extends DocumentPage {
		{
			image = ItemSpriteSheet.HALLS_PAGE;
		}

		@Override
		public Document document() {
			return Document.IASON_HINTS;
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", document().pageTitle(page()));
		}
	}

	public static class Smintheus extends DocumentPage {
		{
			image = ItemSpriteSheet.HALLS_PAGE;
		}

		@Override
		public Document document() {
			return Document.SMINTHEUS_HINTS;
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", document().pageTitle(page()));
		}
	}

	public static class Pangaion extends DocumentPage {
		{
			image = ItemSpriteSheet.HALLS_PAGE;
		}

		@Override
		public Document document() {
			return Document.PANGAION_HINTS;
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", document().pageTitle(page()));
		}
	}

	public static class Sisyphus extends DocumentPage {
		{
			image = ItemSpriteSheet.HALLS_PAGE;
		}

		@Override
		public Document document() {
			return Document.SISYPHUS_HINTS;
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", document().pageTitle(page()));
		}
	}

	public static class Moirai extends DocumentPage {
		{
			image = ItemSpriteSheet.HALLS_PAGE;
		}

		@Override
		public Document document() {
			return Document.MOIRAI_HINTS;
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", document().pageTitle(page()));
		}
	}
	public static class Pandora extends DocumentPage {
		{
			image = ItemSpriteSheet.HALLS_PAGE;
		}

		@Override
		public Document document() {
			return Document.PANDORA_HINTS;
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", document().pageTitle(page()));
		}
	}

}
