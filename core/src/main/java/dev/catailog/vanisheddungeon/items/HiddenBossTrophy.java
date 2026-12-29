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
import dev.catailog.vanisheddungeon.actors.mobs.Moirai;
import dev.catailog.vanisheddungeon.actors.mobs.Pandora;
import dev.catailog.vanisheddungeon.actors.mobs.Pangaion;
import dev.catailog.vanisheddungeon.actors.mobs.Sisyphus;
import dev.catailog.vanisheddungeon.actors.mobs.Smintheus;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.GorgonMerchant;
import com.watabou.utils.Reflection;

import java.util.LinkedHashMap;

public abstract class HiddenBossTrophy extends Item {

	{
		unique = true;
	}

	//잡은 보스마다 남는 전리품. 도감에 셋인 모이라이 자매도 처치와 전리품은 하나
	private static final LinkedHashMap<Class<?>, Class<? extends HiddenBossTrophy>> TROPHIES = new LinkedHashMap<>();
	static {
		TROPHIES.put( Iason.class, IasonSeal.class );
		TROPHIES.put( Smintheus.class, SmintheusCrown.class );
		TROPHIES.put( GorgonMerchant.class, GorgonMonocle.class );
		TROPHIES.put( Pangaion.class, PangaionHeartstone.class );
		TROPHIES.put( Moirai.class, MoiraiSpindle.class );
		TROPHIES.put( Sisyphus.class, SisyphusShard.class );
		TROPHIES.put( Pandora.class, PandoraCasket.class );
		TROPHIES.put( Aion.class, PocketWatch.class );
	}

	public static HiddenBossTrophy of( Class<?> boss ) {
		Class<? extends HiddenBossTrophy> trophy = TROPHIES.get( boss );
		return trophy == null ? null : Reflection.newInstance( trophy );
	}

	//처치 기록(Statistics.hiddenBossesSlain)은 보스 클래스의 짧은 이름으로 남는다
	public static Class<?> bossNamed( String id ) {
		for (Class<?> boss : TROPHIES.keySet()) {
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
