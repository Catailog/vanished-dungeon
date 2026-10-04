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

public enum HeroMastery {

	//Bundle.getEnum()이 MASTERY 키 없는 세이브에서 여기로 돌아오도록 첫 상수로 둠.
	//HeroSubClass.NONE과 같은 관례
	NONE(HeroIcon.NONE),

	CONDEMNER(HeroIcon.CONDEMNER),
	JUDGE(HeroIcon.JUDGE),

	FIENDISH_BLADE(HeroIcon.FIENDISH_BLADE),
	DEVOURER_BLADE(HeroIcon.DEVOURER_BLADE),

	WEAPONMASTER(HeroIcon.NONE),
	FORTRESS(HeroIcon.NONE),

	UNBROKEN_SEAL(HeroIcon.NONE),
	SHATTERING_SEAL(HeroIcon.NONE),

	SHADE(HeroIcon.NONE),
	VEIL(HeroIcon.NONE),

	STILETTO(HeroIcon.NONE),
	GALE(HeroIcon.NONE),

	LEGION(HeroIcon.NONE),
	ABOMINATION(HeroIcon.NONE),

	SPIRIT(HeroIcon.NONE),
	REAPER(HeroIcon.NONE),

	ALL_IN(HeroIcon.NONE),
	FAVORITE(HeroIcon.NONE),

	DEALER(HeroIcon.NONE),
	SWINDLER(HeroIcon.NONE);

	int icon;

	HeroMastery(int icon){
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

	public HeroSubClass parentSubClass(){
		switch (this){
			case CONDEMNER: case JUDGE:
				return HeroSubClass.EXECUTIONER;
			case FIENDISH_BLADE: case DEVOURER_BLADE:
				return HeroSubClass.ERODED;
			case WEAPONMASTER: case FORTRESS:
				return HeroSubClass.HIGH_KNIGHT;
			case UNBROKEN_SEAL: case SHATTERING_SEAL:
				return HeroSubClass.SEAL_KNIGHT;
			case SHADE: case VEIL:
				return HeroSubClass.NIGHTWALKER;
			case STILETTO: case GALE:
				return HeroSubClass.CUTTHROAT;
			case LEGION: case ABOMINATION:
				return HeroSubClass.THRALLMASTER;
			case SPIRIT: case REAPER:
				return HeroSubClass.MEDIUM;
			case ALL_IN: case FAVORITE:
				return HeroSubClass.HIGH_ROLLER;
			case DEALER: case SWINDLER:
				return HeroSubClass.CARD_SHARP;
			case NONE: default:
				return null;
		}
	}

	public int icon(){
		return icon;
	}

}
