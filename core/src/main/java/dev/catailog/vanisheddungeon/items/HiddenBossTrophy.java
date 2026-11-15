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

package dev.catailog.vanisheddungeon.items;

import dev.catailog.vanisheddungeon.actors.mobs.Aion;
import dev.catailog.vanisheddungeon.actors.mobs.Iason;
import dev.catailog.vanisheddungeon.actors.mobs.Pangaion;
import dev.catailog.vanisheddungeon.actors.mobs.Smintheus;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.GorgonMerchant;
import dev.catailog.vanisheddungeon.journal.Bestiary;

public abstract class HiddenBossTrophy extends Item {

	{
		unique = true;
	}

	public static HiddenBossTrophy of( Class<?> boss ) {
		if (boss == Iason.class)          return new IasonSeal();
		if (boss == Smintheus.class)      return new SmintheusCrown();
		if (boss == GorgonMerchant.class) return new GorgonMonocle();
		if (boss == Pangaion.class)       return new PangaionHeartstone();
		if (boss == Aion.class)           return new PocketWatch();
		return null;
	}

	//처치 기록(Statistics.hiddenBossesSlain)은 보스 클래스의 짧은 이름으로 남는다
	public static Class<?> bossNamed( String id ) {
		for (Class<?> boss : Bestiary.HIDDEN_BOSSES.entities()) {
			if (boss.getSimpleName().equals( id )) return boss;
		}
		return null;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}
}
