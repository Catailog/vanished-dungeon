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

import dev.catailog.vanisheddungeon.messages.Messages;
import com.watabou.utils.Bundle;

//BossOpening과 같은 표시지만, 보스가 시간이 아니라 자기 차례 수로 세는 구간에 쓴다.
//남은 차례는 보스의 셈을 그대로 읽고, 붙이고 떼는 것도 보스가 한다
public abstract class BossOpeningCount extends Buff {

	{
		type = buffType.NEUTRAL;
	}

	//작은 화면의 아이콘은 숫자 대신 지난 만큼 어두워지므로 처음 길이를 기억한다
	private int total;

	protected abstract int left();

	public void start( int total ) {
		this.total = Math.max( this.total, total );
	}

	@Override
	public String iconTextDisplay() {
		return Integer.toString( left() );
	}

	@Override
	public buffType iconTextType() {
		return buffType.NEGATIVE;
	}

	@Override
	public float iconFadePercent() {
		return total <= 0 ? 0 : Math.max( 0, (total - left()) / (float) total );
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc", dispTurns( left() ) );
	}

	private static final String TOTAL = "total";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( TOTAL, total );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		total = bundle.getInt( TOTAL );
	}
}
