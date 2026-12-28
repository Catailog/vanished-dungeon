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

package dev.catailog.vanisheddungeon.actors.blobs;

import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Chill;
import dev.catailog.vanisheddungeon.actors.buffs.Frost;
import dev.catailog.vanisheddungeon.effects.BlobEmitter;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.particles.SnowParticle;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.levels.rooms.special.MagicalFireRoom;
import dev.catailog.vanisheddungeon.messages.Messages;

public class Freezing extends Blob {

	{
		harmful = true;
	}
	
	@Override
	protected void evolve() {
		
		int cell;
		
		Fire fire = (Fire)Dungeon.level.blobs.get( Fire.class );
		
		for (int i = area.left-1; i <= area.right; i++) {
			for (int j = area.top-1; j <= area.bottom; j++) {
				cell = i + j*Dungeon.level.width();
				if (cur[cell] > 0) {
					
					if (fire != null && fire.volume > 0 && fire.cur[cell] > 0){
						fire.clear(cell);
						off[cell] = cur[cell] = 0;
						continue;
					}
					
					Freezing.freeze(cell);
					
					off[cell] = cur[cell] - 1;
					volume += off[cell];
				} else {
					off[cell] = 0;
				}
			}
		}
	}
	
	//냉기, 눈보라, 냉각 안개 가운데 하나라도 덮은 칸. 노심 화염의 불길과 폭발이 닿지 않는다
	public static boolean coldAt( int cell ) {
		return Blob.volumeAt( cell, Freezing.class ) > 0
				|| Blob.volumeAt( cell, Blizzard.class ) > 0
				|| Blob.volumeAt( cell, CoolingMist.class ) > 0;
	}

	public static void freeze( int cell ){
		Char ch = Actor.findChar( cell );
		if (ch != null && !ch.isImmune(Freezing.class)) chill( ch );
		freezeHeap( cell );
	}

	//맞아서 걸리는 냉기. 바닥에 깔린 냉기가 아니라서 정화의 막으로 막지 못한다
	public static void freezeStruck( Char ch ){
		chill( ch );
		freezeHeap( ch.pos );
	}

	private static void freezeHeap( int cell ){
		Heap heap = Dungeon.level.heaps.get( cell );
		if (heap != null) heap.freeze();
	}

	private static void chill( Char ch ){
		if (ch.buff(Frost.class) != null){
			Buff.affect(ch, Frost.class, 2f);
		} else {
			Chill chill = ch.buff(Chill.class);
			float turnsToAdd = ch.touchesWater() ? 5f : 3f;
			if (chill != null){
				float chillToCap = Chill.DURATION - chill.cooldown();
				chillToCap /= ch.resist(Chill.class); //account for resistance to chill
				turnsToAdd = Math.min(turnsToAdd, chillToCap);
			}
			if (turnsToAdd > 0f) {
				Buff.affect(ch, Chill.class, turnsToAdd);
			}
			if (chill != null
					&& chill.cooldown() >= Chill.DURATION &&
					!ch.isImmune(Frost.class)){
				Buff.affect(ch, Frost.class, Frost.DURATION);
			}
		}
	}
	
	@Override
	public void use( BlobEmitter emitter ) {
		super.use( emitter );
		emitter.start( SnowParticle.FACTORY, 0.05f, 0 );
	}
	
	@Override
	public int tileIcon() {
		return BuffIndicator.FROST;
	}

	@Override
	public String tileDesc() {
		return Messages.get(this, "desc");
	}
	
	//legacy functionality from before this was a proper blob. Returns true if this cell is visible
	public static boolean affect( int cell ) {
		
		Char ch = Actor.findChar( cell );
		if (ch != null && !ch.isImmune(Freezing.class)) {
			if (ch.touchesWater()){
				Buff.prolong(ch, Frost.class, Frost.DURATION * 3);
			} else {
				Buff.prolong(ch, Frost.class, Frost.DURATION);
			}
		}

		Fire fire = (Fire) Dungeon.level.blobs.get(Fire.class);
		if (fire != null && fire.volume > 0) {
			fire.clear( cell );
		}

		MagicalFireRoom.EternalFire eternalFire = (MagicalFireRoom.EternalFire)Dungeon.level.blobs.get(MagicalFireRoom.EternalFire.class);
		if (eternalFire != null && eternalFire.volume > 0) {
			eternalFire.clear( cell );
		}
		
		Heap heap = Dungeon.level.heaps.get( cell );
		if (heap != null) {
			heap.freeze();
		}
		
		if (Dungeon.level.heroFOV[cell]) {
			CellEmitter.get( cell ).start( SnowParticle.FACTORY, 0.2f, 6 );
			return true;
		} else {
			return false;
		}
	}
}
