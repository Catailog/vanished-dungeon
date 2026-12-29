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

package dev.catailog.vanisheddungeon.actors.hero;

import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.HeroIcon;

public enum HeroSubClass {

	NONE(HeroIcon.NONE),

	EXECUTIONER(HeroIcon.EXECUTIONER),
	ERODED(HeroIcon.ERODED),

	HIGH_KNIGHT(HeroIcon.HIGH_KNIGHT),
	SEAL_KNIGHT(HeroIcon.SEAL_KNIGHT),

	NIGHTWALKER(HeroIcon.NIGHTWALKER),
	CUTTHROAT(HeroIcon.CUTTHROAT),

	THRALLMASTER(HeroIcon.THRALLMASTER),
	MEDIUM(HeroIcon.MEDIUM),

	HIGH_ROLLER(HeroIcon.HIGH_ROLLER),
	CARD_SHARP(HeroIcon.CARD_SHARP),

	HARPOONER(HeroIcon.HARPOONER),
	RAIDER(HeroIcon.RAIDER);

	int icon;

	HeroSubClass(int icon){
		this.icon = icon;
	}
	
	public String title() {
		return Messages.get(this, name());
	}

	public String shortDesc() {
		return Messages.get(this, name()+"_short_desc");
	}

	public String desc() {
		return Messages.get(this, name() + "_desc");
	}

	public int icon(){
		return icon;
	}

}
