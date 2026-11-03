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
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.particles.FlameParticle;
import dev.catailog.vanisheddungeon.sprites.CoreEmberSprite;
import com.watabou.utils.Bundle;

//노심 화염이 떼어 낸 불씨. 영웅과 싸우지 않고 정해진 냉각 밸브로만 가서, 옆에 닿으면 밸브를 망가뜨리고 사라짐
public class CoreEmber extends Mob {

	{
		spriteClass = CoreEmberSprite.class;

		HP = HT = 12;
		defenseSkill = 5;
		EXP = 0;
		maxLvl = -2;

		state = HUNTING;
		//같은 턴이면 보스보다 먼저 움직임. 마지막 불씨가 사라진 턴을 보스가 바로 알아야 폭발까지 남은 턴이 매번 같음
		actPriority = MOB_PRIO + 1;

		properties.add( Property.FIERY );
	}

	private int valvePos = -1;

	public void aimAt( int valve ) {
		valvePos = valve;
	}

	private CoolingValve valve() {
		for (Mob m : Dungeon.level.mobs) {
			if (m instanceof CoolingValve && m.pos == valvePos) return (CoolingValve) m;
		}
		return null;
	}

	@Override
	protected boolean act() {
		if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()) {
			fieldOfView = new boolean[Dungeon.level.length()];
		}
		Dungeon.level.updateFieldOfView( this, fieldOfView );

		if (paralysed > 0) {
			spend( TICK );
			return true;
		}

		CoolingValve valve = valve();
		if (valve == null || valve.jammed()) {
			vanish();
			return true;
		}
		if (Dungeon.level.adjacent( pos, valve.pos )) {
			valve.jam();
			if (Dungeon.level.heroFOV[valve.pos]) CellEmitter.get( valve.pos ).burst( FlameParticle.FACTORY, 10 );
			vanish();
			return true;
		}

		int from = pos;
		if (getCloser( valve.pos )) {
			spend( 1 / speed() );
			return moveSprite( from, pos );
		}
		spend( TICK );
		return true;
	}

	//죽은 것으로 치지 않고 치움. 죽음으로 치우면 시야 밖에서 "멀리서 무언가 죽는 소리"가 뜸
	public void vanish() {
		destroy();
		if (sprite != null) sprite.killAndErase();
	}

	@Override
	public float spawningWeight() {
		return 0;
	}

	@Override
	public boolean reset() {
		return true;
	}

	private static final String VALVE_POS = "valve_pos";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( VALVE_POS, valvePos );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		valvePos = bundle.getInt( VALVE_POS );
	}
}
