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

package dev.catailog.vanisheddungeon.actors.buffs;

import dev.catailog.vanisheddungeon.Challenges;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;

public class LockedFloor extends Buff {

	//충전이 멈춘 동안 남은 시간도 멈출 수 있는 대기
	public interface Held {
		//멈춰야 하는 대기면 이번 턴에 줄어들 만큼을 되돌려 둔다
		void holdTurn();
	}

	//the amount of turns remaining before beneficial passive effects turn off
	//starts at 50 turns normally, 20 with badder bosses
	private float left = Dungeon.isChallenged(Challenges.STRONGER_BOSSES) ? 20 : 50;

	@Override
	public boolean act() {
		spend(TICK);

		if (!Dungeon.level.locked)
			detach();

		if (left >= 1)
			left --;
		else if (Dungeon.level.locked)
			for (Buff b : target.buffs()) if (b instanceof Held) ((Held) b).holdTurn();

		return true;
	}

	public void addTime(float time){
		left += time;
		left = Math.min(left, 50); //cannot build to more than 50
	}

	//보스가 실제로 잃은 체력만큼 늘어남. 막힌 피해는 세지 않음
	public static void onBossHurt( Mob boss, int lost ){
		float perHealth = boss.lockedFloorTimePerHealth( Dungeon.isChallenged( Challenges.STRONGER_BOSSES ) );
		if (lost <= 0 || perHealth <= 0) return;
		LockedFloor lock = Dungeon.hero.buff( LockedFloor.class );
		if (lock != null) lock.addTime( lost * perHealth );
	}

	public void removeTime(float time){
		left -= time; //can go negative!
	}

	public boolean regenOn(){
		return left >= 1;
	}

	private final String LEFT = "left";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put( LEFT, left );
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		left = bundle.getFloat( LEFT );
	}

	@Override
	public int icon() {
		return BuffIndicator.LOCKED_FLOOR;
	}
}
