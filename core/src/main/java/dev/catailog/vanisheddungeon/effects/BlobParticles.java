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

import dev.catailog.vanisheddungeon.effects.particles.SparkParticle;
import dev.catailog.vanisheddungeon.effects.particles.FlameParticle;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.blobs.Blob;

//바닥에 깔려 있는 동안 칸마다 뿌리는 입자. BlobEmitter가 하나씩 뿌리는 것과 모습이 같다
public class BlobParticles extends CellParticles {

	private static final int COUNT = 60;

	private final BlobEmitter emitter;
	private final Blob blob;

	//interval초마다 하나씩
	public static void fill( BlobEmitter emitter, Blob blob, Grain grain, float interval ) {
		if (!EffectLook.classic()) emitter.add( new BlobParticles( emitter, blob, grain, interval ) );
		else if (grain == Grain.FLAME) emitter.pour( FlameParticle.FACTORY, interval );
		else if (grain == Grain.SPARK) emitter.pour( SparkParticle.FACTORY, interval );
	}

	//곧 감전될 칸의 빛점
	public static void charge( BlobEmitter emitter, Blob blob, float interval ) {
		emitter.add( new BlobParticles( emitter, blob, Grain.CHARGE, interval ) );
	}

	private BlobParticles( BlobEmitter emitter, Blob blob, Grain grain, float interval ) {
		super( grain, COUNT, COUNT * interval, true );
		this.emitter = emitter;
		this.blob = blob;
	}

	@Override
	public void update() {
		super.update();
		//다 사라진 채 저장된 것은 불러오면 칸이 없음
		if (blob.cur == null || Dungeon.level.length() != blob.cur.length) return;
		for (int cell = 0; cell < Dungeon.level.length(); cell++) {
			pour( cell, blob.volume > 0 && blob.cur[cell] > 0 && emitter.shows( cell ) && (Dungeon.level.heroFOV[cell] || blob.alwaysVisible) );
		}
	}
}
