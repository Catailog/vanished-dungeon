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

package dev.catailog.vanisheddungeon.sprites;

import com.watabou.noosa.Game;
import com.watabou.noosa.Visual;

public class GlowPulse {

	//그림마다 따로 시간을 세면 퀵슬롯과 배낭처럼 다른 때 만든 그림의 박자가 어긋난다.
	//게임 전체 시간으로 세서 주기가 같은 빛은 모두 같은 박자로 맥동한다
	public void update( Visual target, ItemSprite.Glowing glowing ){
		float cycle = Game.timeTotal % (2 * glowing.period);
		float phase = cycle < glowing.period ? cycle : 2 * glowing.period - cycle;

		float value = phase / glowing.period * 0.6f;

		target.rm = target.gm = target.bm = 1 - value;
		target.ra = glowing.red * value;
		target.ga = glowing.green * value;
		target.ba = glowing.blue * value;
	}

}
