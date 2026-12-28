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

import dev.catailog.vanisheddungeon.ui.CellIcon;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Burning;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Imp;
import dev.catailog.vanisheddungeon.effects.BlobEmitter;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.particles.ElmoParticle;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.plants.Plant;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.Arrays;

//contains both blob logic and logic for seeding itself
public class VaultFlameTraps extends Blob {

	{
		harmful = true;
	}

	public int[] afterTriggerCooldowns;
	public int[] curCooldowns;
	public int[] triggersAfterCooldown;

	//always gives a warning, via the blob

	@Override
	public boolean act() {
		super.act();

		if (afterTriggerCooldowns != null) {
			for (int i = 0; i < afterTriggerCooldowns.length; i++) {
				if (afterTriggerCooldowns[i] > -1) {
					if (curCooldowns[i] <= 0) {
						curCooldowns[i] = afterTriggerCooldowns[i];
					}
					curCooldowns[i]--;
					if (curCooldowns[i] <= 0) {
						seed(Dungeon.level, i, triggersAfterCooldown[i]);
					}
				}
			}
		}

		return true;
	}

	//flame traps will collectively play a SFX at most every 80 ms
	private static long SFXLastPlayed = 0;

	@Override
	protected void evolve() {
		int cell;

		boolean playSfx = false;
		for (int i = area.left; i < area.right; i++) {
			for (int j = area.top; j < area.bottom; j++) {
				cell = i + j* Dungeon.level.width();
				if (cur[cell] > 0) {

					Char ch = Actor.findChar( cell );
					if (ch != null && !ch.isImmune(getClass())) {
						if (ch == Dungeon.hero) {
							Sample.INSTANCE.play(Assets.Sounds.BURNING);
							SFXLastPlayed = VanishedDungeon.realTime;
							if (Imp.Quest.hazardFreebies > 0){
								Imp.Quest.hazardFreebies--;
							} else {
								Statistics.questScores[3] -= 100;
							}
						}

						if (!ch.isImmune(Fire.class)) {
							Buff.affect( ch, Burning.class ).reignite( ch, 4 );
						}

						Heap heap = Dungeon.level.heaps.get( cell );
						if (heap != null) {
							heap.burn();
						}

						Plant plant = Dungeon.level.plants.get( cell );
						if (plant != null){
							plant.wither();
						}

					}

					if (Dungeon.level.heroFOV[cell]) {
						CellEmitter.get(cell).start(ElmoParticle.FACTORY, 0.02f, 10);
						playSfx = true;
					}

					off[cell] = cur[cell] - 1;
					volume += off[cell];
				} else {
					off[cell] = 0;
				}
			}
		}

		if (playSfx && SFXLastPlayed +80 < VanishedDungeon.realTime) {
			Sample.INSTANCE.play(Assets.Sounds.BURNING, 0.5f);
			SFXLastPlayed = VanishedDungeon.realTime;
		}
	}

	public void seed(Level level, int cell, int amount ) {
		super.seed(level, cell, amount);
		if (afterTriggerCooldowns == null) {
			afterTriggerCooldowns = new int[level.length()];
			Arrays.fill(afterTriggerCooldowns, -1);
		}
		if (curCooldowns == null){
			curCooldowns = new int[level.length()];
		}
		if (triggersAfterCooldown == null){
			triggersAfterCooldown = new int[level.length()];
		}
	}

	private static final String AFTER_TRIGGER_CDS	= "after_trigger_cds";
	private static final String CUR_COOLDOWNS	    = "cur_cooldowns";
	private static final String TRIGGERS	        = "triggers";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		if (afterTriggerCooldowns != null) {
			bundle.put(AFTER_TRIGGER_CDS, afterTriggerCooldowns);
			bundle.put(CUR_COOLDOWNS, curCooldowns);
			bundle.put(TRIGGERS, triggersAfterCooldown);
		}
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains(AFTER_TRIGGER_CDS)){
			afterTriggerCooldowns = bundle.getIntArray(AFTER_TRIGGER_CDS);
			curCooldowns = bundle.getIntArray(CUR_COOLDOWNS);
			triggersAfterCooldown = bundle.getIntArray(TRIGGERS);
		}
	}

	@Override
	public void use( BlobEmitter emitter ) {
		super.use( emitter );
		emitter.bound.set(0.4f, 0.4f, 0.6f, 0.6f);
		emitter.pour( ElmoParticle.FACTORY, 0.3f );
	}

	@Override
	public int cellIcon() {
		return CellIcon.GREEN_FLAME;
	}

	@Override
	public String tileDesc() {
		return Messages.get(this, "desc");
	}

	@Override
	public String tileName() {
		return Messages.get(this, "name");
	}

}
