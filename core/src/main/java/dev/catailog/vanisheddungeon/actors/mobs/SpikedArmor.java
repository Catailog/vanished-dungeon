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

package dev.catailog.vanisheddungeon.actors.mobs;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.AscensionChallenge;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.EmptyArmorSprite;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.utils.Random;

public class SpikedArmor extends EmptyArmor {

	{
		spriteClass = EmptyArmorSprite.Spiked.class;

		HP = HT = 28;
		defenseSkill = 10;

		EXP = 7;
		maxLvl = 12;
	}

	@Override
	protected boolean spiked() {
		return true;
	}

	@Override
	protected void onKicked() {
		GLog.n( GLog.MONSTER | GLog.HERO, Messages.get( this, "pricked" ) );
		//걷어차인 갑옷은 맵에 없어서 attack()을 못 쓰므로 방어구 계산만 일반 공격과 같게 함
		int damage = Math.round( damageRoll() * AscensionChallenge.statModifier( this ) );
		int blocked = Math.round( Dungeon.hero.drRoll() * AscensionChallenge.statModifier( Dungeon.hero ) );
		Dungeon.hero.damage( Math.max( damage - blocked, 0 ), this );
		if (!Dungeon.hero.isAlive()) {
			Dungeon.fail( this );
			GLog.n( GLog.MONSTER | GLog.HERO, Messages.get( this, "ondeath" ) );
		}
	}

	@Override
	public float lootChance() {
		return 1f;
	}

	@Override
	public Item createLoot() {
		return Generator.randomUsingDefaults( Generator.Category.ARMOR );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 3, 10 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 13;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 1 );
	}
}
