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

package dev.catailog.vanisheddungeon;

import dev.catailog.vanisheddungeon.actors.mobs.Aion;
import dev.catailog.vanisheddungeon.actors.mobs.Antlion;
import dev.catailog.vanisheddungeon.actors.mobs.CoreFlame;
import dev.catailog.vanisheddungeon.actors.mobs.DM300;
import dev.catailog.vanisheddungeon.actors.mobs.DevouredKingDecree;
import dev.catailog.vanisheddungeon.actors.mobs.DwarfKing;
import dev.catailog.vanisheddungeon.actors.mobs.Goo;
import dev.catailog.vanisheddungeon.actors.mobs.Iason;
import dev.catailog.vanisheddungeon.actors.mobs.Moirai;
import dev.catailog.vanisheddungeon.actors.mobs.Pandora;
import dev.catailog.vanisheddungeon.actors.mobs.Pangaion;
import dev.catailog.vanisheddungeon.actors.mobs.Sisyphus;
import dev.catailog.vanisheddungeon.actors.mobs.Shinobi;
import dev.catailog.vanisheddungeon.actors.mobs.Smintheus;
import dev.catailog.vanisheddungeon.actors.mobs.Tengu;
import dev.catailog.vanisheddungeon.actors.mobs.YogDzewa;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.GorgonMerchant;
import dev.catailog.vanisheddungeon.items.Dewdrop;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.messages.Messages;

import java.util.Locale;

public class Challenges {

	//Some of these internal IDs are outdated and don't represent what these challenges do
	public static final int NO_FOOD				= 1;
	public static final int NO_ARMOR			= 2;
	public static final int NO_HEALING			= 4;
	public static final int NO_HERBALISM		= 8;
	public static final int SWARM_INTELLIGENCE	= 16;
	public static final int DARKNESS			= 32;
	public static final int NO_SCROLLS		    = 64;
	public static final int CHAMPION_ENEMIES	= 128;
	public static final int STRONGER_BOSSES 	= 256;

	public static final int MAX_VALUE           = 511;
	public static final int MAX_CHALS           = 9;

	public static final String[] NAME_IDS = {
			"champion_enemies",
			"stronger_bosses",
			"no_food",
			"no_armor",
			"no_healing",
			"no_herbalism",
			"swarm_intelligence",
			"darkness",
			"no_scrolls"
	};

	public static final int[] MASKS = {
			CHAMPION_ENEMIES, STRONGER_BOSSES, NO_FOOD, NO_ARMOR, NO_HEALING, NO_HERBALISM, SWARM_INTELLIGENCE, DARKNESS, NO_SCROLLS
	};

	public static final Class<?>[] STRONGER_BOSS_LIST = {
			Goo.class, Tengu.class, Shinobi.class, DM300.class, Antlion.class, DwarfKing.class, CoreFlame.class, YogDzewa.class, DevouredKingDecree.class,
			Iason.class, Smintheus.class, GorgonMerchant.class, Pangaion.class,
			Moirai.Clotho.class, Moirai.Lachesis.class, Moirai.Atropos.class, Sisyphus.class, Pandora.class, Aion.class
	};

	public static String strongerBossDesc( Class<?> boss ){
		return Messages.get( Challenges.class, "stronger_bosses_" + boss.getSimpleName().toLowerCase( Locale.ENGLISH ) );
	}

	public static int activeChallenges(){
		return activeChallenges(Dungeon.challenges);
	}

	public static int activeChallenges(int mask){
		int chCount = 0;
		for (int ch : Challenges.MASKS){
			if ((mask & ch) != 0) chCount++;
		}
		return chCount;
	}

	//판 밖의 도감에는 영웅이 없으므로 평소 설명을 보인다
	public static String textKey( int challenge, String key, String suffix ){
		return Dungeon.hero != null && Dungeon.isChallenged( challenge ) ? key + suffix : key;
	}

	public static boolean isItemBlocked( Item item ){

		if (Dungeon.isChallenged(NO_HERBALISM) && item instanceof Dewdrop){
			return true;
		}

		return false;

	}

}