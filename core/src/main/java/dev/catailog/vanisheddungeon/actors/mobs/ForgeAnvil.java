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

import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.sprites.ForgeAnvilSprite;
import com.watabou.utils.Bundle;

public class ForgeAnvil extends Mob {

	{
		spriteClass = ForgeAnvilSprite.class;

		HP = HT = 999;
		EXP = 0;
		defenseSkill = 0;

		state = PASSIVE;

		properties.add(Property.IMMOVABLE);
		properties.add(Property.STATIC);
		//RoyalBlacksmith와 맞춤. 뿜어내는 대장간 가스에 자기가 다치면 안 됨
		properties.add(Property.FIERY);
	}

	private RoyalBlacksmith source;
	private int sourceID;

	public void source( RoyalBlacksmith source ) {
		this.source = source;
		sourceID = source.id();
	}

	@Override
	protected boolean act() {
		HP = HT;
		return super.act();
	}

	//RoyalBlacksmith.isInvulnerable()의 반대. 대장장이가 유효한 표적일 때마다 무적이라
	//둘 중 정확히 하나만 표적이 됨. source가 아직 안 정해졌으면 기본은 무적
	//(실제로는 없는 경우. 생성 즉시 source()가 설정됨, ForgeBossLevel.startFight() 참조)
	@Override
	public boolean isInvulnerable( Class effect ) {
		if (source == null) source = (RoyalBlacksmith) Actor.findById( sourceID );
		return source == null || !source.anvilVulnerable() || super.isInvulnerable( effect );
	}

	@Override
	public void damage( int dmg, Object src ) {
		//super.damage()가 이 몹의 겉보기 체력을 깎기 전에 여기서도 상한을 적용. 안 하면
		//피해 숫자와 체력바에는 상한 없는 값이 뜨는데 실제 공유 풀은 상한값만 받음
		if (source == null) source = (RoyalBlacksmith) Actor.findById( sourceID );
		if (source != null) dmg = source.capIncomingDamage( dmg );
		super.damage( dmg, src );
		if (isInvulnerable( src.getClass() )) return;
		if (source != null) source.damage( dmg, new RoyalBlacksmith.AnvilDamager( src ) );
	}

	@Override
	public int damageRoll() {
		return 0;
	}

	@Override
	public int attackSkill( Char target ) {
		return 0;
	}

	@Override
	public int drRoll() {
		return 0;
	}

	@Override
	public boolean reset() {
		return true;
	}

	private static final String SOURCE_ID = "source_id";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( SOURCE_ID, sourceID );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		sourceID = bundle.getInt( SOURCE_ID );
	}
}
