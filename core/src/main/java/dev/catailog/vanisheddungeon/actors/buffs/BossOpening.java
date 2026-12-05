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

import dev.catailog.vanisheddungeon.actors.Char;
import com.watabou.utils.Bundle;

//보스가 굳어 영웅이 칠 기회인 동안 보스 버프 줄에 남은 턴을 보여 주는 표시. 그 자체로는 아무 효과가 없다.
//정화 등에 지워지지 않게 중립이고, 굳음은 보스가 쉬는 시간(spend)이 정하므로 그 시간에 맞춰 붙는다
public abstract class BossOpening extends FlavourBuff {

	{
		type = buffType.NEUTRAL;
	}

	//작은 화면의 아이콘은 숫자 대신 지난 만큼 어두워지므로 처음 길이를 기억한다
	private float duration;

	//보스를 쉬게 한 바로 뒤에 부른다. 보스가 다음에 움직이는 때 함께 사라진다
	public static BossOpening mark( Char boss, Class<? extends BossOpening> kind ) {
		BossOpening opening = Buff.affect( boss, kind );
		opening.postpone( boss.cooldown() );
		opening.duration = Math.max( opening.duration, opening.cooldown() );
		return opening;
	}

	@Override
	public buffType iconTextType() {
		return buffType.NEGATIVE;
	}

	@Override
	public float iconFadePercent() {
		return duration <= 0 ? 0 : Math.max( 0, (duration - visualcooldown()) / duration );
	}

	private static final String DURATION = "duration";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( DURATION, duration );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		duration = bundle.getFloat( DURATION );
	}
}
