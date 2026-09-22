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

package dev.catailog.vanisheddungeon.actors.mobs.debug;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.NPC;
import dev.catailog.vanisheddungeon.sprites.SheepSprite;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

//TestMode.startDepth()==0의 TrainingGroundsLevel 공용 베이스. 영웅이 부딪쳐 즉시 효과를 받는,
//움직이지 않고 끝없이 재사용되는 우물. 각 효과는 하위 클래스 참고.
//IMMOVABLE/STATIC에 모든 버프를 거부하는 것은 TrainingDummy와 같음.
//이게 없으면 공포 주문서의 Terror 버프 같은 게 붙어서 우물이 다른 훈련 몹에게 도망감
public abstract class WellDummy extends NPC {

	{
		spriteClass = SheepSprite.class;

		state = PASSIVE;

		properties.add(Property.IMMOVABLE);
		properties.add(Property.STATIC);
	}

	@Override
	public boolean add(Buff buff) {
		return false;
	}

	protected abstract void applyEffect(Hero hero);

	@Override
	public boolean interact(Char c) {
		if (c == Dungeon.hero) {
			applyEffect(Dungeon.hero);
			Sample.INSTANCE.play(Assets.Sounds.DRINK, 1, Random.Float(0.91f, 1.1f));
			Dungeon.hero.spendAndNext(1f);
		}
		return true;
	}
}
