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

	private float phase;
	private boolean glowUp;

	public void update( Visual target, ItemSprite.Glowing glowing ){
		if (glowUp && (phase += Game.elapsed) > glowing.period) {

			glowUp = false;
			phase = glowing.period;

		} else if (!glowUp && (phase -= Game.elapsed) < 0) {

			glowUp = true;
			phase = 0;

		}

		float value = phase / glowing.period * 0.6f;

		target.rm = target.gm = target.bm = 1 - value;
		target.ra = glowing.red * value;
		target.ga = glowing.green * value;
		target.ba = glowing.blue * value;
	}

}
