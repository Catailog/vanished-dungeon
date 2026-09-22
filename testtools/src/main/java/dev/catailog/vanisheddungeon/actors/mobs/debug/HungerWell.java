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

package dev.catailog.vanisheddungeon.actors.mobs.debug;

import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Hunger;
import dev.catailog.vanisheddungeon.actors.buffs.WellFed;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.messages.Messages;
import com.watabou.utils.Bundle;

public class HungerWell extends WellDummy {

	public enum Stage {
		WELL_FED, NORMAL, HUNGRY, STARVING
	}

	private Stage stage = Stage.NORMAL;

	public HungerWell() {}

	public HungerWell(Stage stage) {
		this.stage = stage;
	}

	@Override
	protected void applyEffect(Hero hero) {
		WellFed wellFed = hero.buff(WellFed.class);
		if (wellFed != null) wellFed.detach();

		float target;
		switch (stage) {
			case WELL_FED:
				Buff.affect(hero, WellFed.class).reset();
				target = 0;
				break;
			case HUNGRY:
				target = Hunger.HUNGRY;
				break;
			case STARVING:
				target = Hunger.STARVING;
				break;
			case NORMAL:
			default:
				target = 0;
				break;
		}

		Hunger hunger = Buff.affect(hero, Hunger.class);
		hunger.affectHunger(hunger.hunger() - target, true);
	}

	private String stageKeySuffix() {
		switch (stage) {
			case WELL_FED: return "wellfed";
			case HUNGRY:   return "hungry";
			case STARVING: return "starving";
			case NORMAL:
			default:       return "normal";
		}
	}

	@Override
	public String name() {
		return Messages.get(this, "name_" + stageKeySuffix());
	}

	@Override
	public String description() {
		return Messages.get(this, "desc_" + stageKeySuffix());
	}

	private static final String STAGE = "stage";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(STAGE, stage.toString());
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		stage = Stage.valueOf(bundle.getString(STAGE));
	}
}
