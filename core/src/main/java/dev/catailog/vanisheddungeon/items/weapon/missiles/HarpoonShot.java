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

package dev.catailog.vanisheddungeon.items.weapon.missiles;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.RaiderTalents;
import dev.catailog.vanisheddungeon.items.rings.RingOfSharpshooting;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;

//미늘 작살의 한 발. 쏠 때와 뽑을 때 저마다 하나씩 만들어 쓰고, 소지품이 되지 않는다
public class HarpoonShot extends MissileWeapon {

	{
		image = ItemSpriteSheet.BARBED_HARPOON;
		hitSound = Assets.Sounds.HIT_STAB;
		hitSoundPitch = 1f;

		tier = 1;
		quantity = 1;
		sticky = false;
		spawnedForEffect = true;
		levelKnown = true;
		cursedKnown = true;
	}

	//작살 피해에 곱하는 비율
	public float power = 1f;
	//꽂힌 작살을 뽑는 피해. 빗나가지 않는다
	public boolean pulling = false;
	//뽑는 피해가 아니어도 빗나가지 않는다
	public boolean sure = false;
	//꽂혀 있어도 다른 작살을 막지 않는다
	public boolean second = false;

	public static HarpoonShot of( float power, boolean pulling ) {
		HarpoonShot shot = new HarpoonShot();
		shot.power = power;
		shot.pulling = pulling;
		return shot;
	}

	public static HarpoonShot sure( float power ) {
		HarpoonShot shot = of( power, false );
		shot.sure = true;
		return shot;
	}

	//작살 피해 한 번. 출혈처럼 타격이 아닌 효과가 이 값을 기준으로 삼는다
	public static int roll( Hero hero ) {
		HarpoonShot shot = new HarpoonShot();
		return Hero.heroDamageIntRange( shot.min(), shot.max() );
	}

	@Override
	public int min() {
		Hero hero = Dungeon.hero;
		if (hero == null) return 1;
		return Math.max( 0, 1 + hero.lvl / 5 + RingOfSharpshooting.levelDamageBonus( hero ) ) + RaiderTalents.trophyDamage( hero );
	}

	@Override
	public int max() {
		Hero hero = Dungeon.hero;
		if (hero == null) return 6;
		return Math.max( 0, 6 + (int) (hero.lvl / 2.5f) + 2 * RingOfSharpshooting.levelDamageBonus( hero ) ) + RaiderTalents.trophyDamage( hero );
	}

	@Override
	public int STRReq( int lvl ) {
		return 10;
	}

	@Override
	public int damageRoll( Char owner ) {
		if (!(owner instanceof Hero)) return 0;
		return Math.round( roll( (Hero) owner ) * power );
	}

	@Override
	public float accuracyFactor( Char owner, Char target ) {
		return pulling || sure ? Char.INFINITE_ACCURACY : super.accuracyFactor( owner, target );
	}
}
