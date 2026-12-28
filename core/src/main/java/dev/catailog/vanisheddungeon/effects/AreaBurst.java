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

package dev.catailog.vanisheddungeon.effects;

import dev.catailog.vanisheddungeon.effects.particles.ShadowParticle;
import dev.catailog.vanisheddungeon.effects.particles.SparkParticle;
import dev.catailog.vanisheddungeon.effects.particles.FlameParticle;
import com.watabou.noosa.particles.Emitter;
import dev.catailog.vanisheddungeon.replay.Replay;
import dev.catailog.vanisheddungeon.scenes.GameScene;

import java.util.List;

//싸움터를 뒤덮는 공격
public class AreaBurst extends CellParticles {

	private static final int COUNT = 8, OLD_COUNT = 6;
	//한 장면에 다 터지지 않고 조금씩 어긋남
	private static final float SPREAD = 0.15f;

	public static void show( int[] cells, Grain grain ) {
		if (cells.length == 0) return;
		Replay.effect( () -> play( cells, grain ) );
		play( cells, grain );
	}

	private static void play( int[] cells, Grain grain ) {
		Emitter.Factory old = !EffectLook.classic() ? null
				: grain == Grain.FLAME ? FlameParticle.FACTORY
				: grain == Grain.SPARK ? SparkParticle.FACTORY
				: grain == Grain.SHADOW ? ShadowParticle.CURSE : null;
		if (old == null) GameScene.effect( new AreaBurst( cells, grain ) );
		else for (int cell : cells) CellEmitter.get( cell ).burst( old, OLD_COUNT );
	}

	public static void show( List<Integer> cells, Grain grain ) {
		int[] array = new int[cells.size()];
		for (int i = 0; i < array.length; i++) array[i] = cells.get( i );
		show( array, grain );
	}

	private AreaBurst( int[] cells, Grain grain ) {
		super( grain, COUNT, SPREAD, false );
		for (int cell : cells) pour( cell, true );
	}

	@Override
	public void update() {
		super.update();
		if (time > SPREAD + grain.last()) {
			killAndErase();
			destroy();
		}
	}
}
