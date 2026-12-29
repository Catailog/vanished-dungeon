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

package dev.catailog.vanisheddungeon.items;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.hero.PirateTalents;
import dev.catailog.vanisheddungeon.items.weapon.missiles.HarpoonShot;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;

//해적의 전용 무기. 쏘고 당기는 것은 모두 주문(PirateAbilities)으로 한다
public class BarbedHarpoon extends ClassTool {

	{
		image = ItemSpriteSheet.TOOL_HARPOON_GUN;
	}

	@Override
	public String name() {
		return Messages.get( this, "name" ) + (level() > 0 ? " +" + level() : "");
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc" );
	}

	@Override
	public String info() {
		String info = super.info();
		if (Dungeon.hero == null) return info;
		HarpoonShot shot = new HarpoonShot();
		return info + "\n\n" + Messages.get( this, "stats", shot.min(), shot.max(), Math.round( PirateTalents.slipCooldown( Dungeon.hero ) ) ) + PirateTalents.ropeSlowText( Dungeon.hero );
	}
}
