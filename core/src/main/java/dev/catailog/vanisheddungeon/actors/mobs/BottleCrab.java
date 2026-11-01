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

import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.items.potions.Potion;
import dev.catailog.vanisheddungeon.items.potions.PotionOfFrost;
import dev.catailog.vanisheddungeon.items.potions.PotionOfLevitation;
import dev.catailog.vanisheddungeon.items.potions.PotionOfLiquidFlame;
import dev.catailog.vanisheddungeon.items.potions.PotionOfToxicGas;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.BottleCrabSprite;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

public class BottleCrab extends Mob {

	@SuppressWarnings("unchecked")
	private static final Class<? extends Potion>[] POTIONS = new Class[]{
			PotionOfFrost.class, PotionOfLiquidFlame.class, PotionOfToxicGas.class, PotionOfLevitation.class
	};

	{
		spriteClass = BottleCrabSprite.class;

		HP = HT = 55;
		defenseSkill = 20;

		EXP = 10;
		maxLvl = 20;
	}

	//초기화 때 뽑아야 층이 만들어질 때 나온 개체의 물약이 시드를 따름
	private Class<? extends Potion> potionClass = pickPotion();
	private transient Potion potion;

	protected Class<? extends Potion>[] potions() {
		return POTIONS;
	}

	private Class<? extends Potion> pickPotion() {
		Class<? extends Potion>[] pool = potions();
		return pool[Random.Int( pool.length )];
	}

	private Potion potion() {
		if (potion == null) potion = Reflection.newInstance( potionClass );
		return potion;
	}

	public int spriteRow() {
		return potion().colorIndex();
	}

	//조사 창과 체력바 머리처럼 몹과 이어지지 않은 그림도 이 개체의 병 색으로 그림
	@Override
	public CharSprite sprite() {
		BottleCrabSprite sprite = (BottleCrabSprite) super.sprite();
		sprite.useRow( spriteRow() );
		sprite.idle();
		return sprite;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 15, 21 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 25;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 5 );
	}

	@Override
	public void die( Object cause ) {
		super.die( cause );
		potion().shatter( pos );
	}

	@Override
	public String description() {
		return Messages.get( this, "desc", potion().name() );
	}

	private static final String POTION = "potion";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( POTION, potionClass );
	}

	@Override
	@SuppressWarnings("unchecked")
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		potionClass = bundle.getClass( POTION );
		potion = null;
	}
}
