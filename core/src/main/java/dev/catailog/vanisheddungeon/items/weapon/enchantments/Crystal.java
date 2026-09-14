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

package dev.catailog.vanisheddungeon.items.weapon.enchantments;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Regeneration;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.effects.Splash;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.weapon.Weapon;
import dev.catailog.vanisheddungeon.items.weapon.missiles.MissileWeapon;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.GameMath;
import com.watabou.utils.Random;

public class Crystal extends Weapon.Enchantment {

	private static ItemSprite.Glowing LIGHT_BLUE = new ItemSprite.Glowing( 0x0088FF );
	private static ItemSprite.Glowing FLAW = new ItemSprite.Glowing( 0x0088FF, 0.5f );
	private static ItemSprite.Glowing CRACK = new ItemSprite.Glowing( 0x0088FF, 0.25f );

	private float durability = 100;

	//used for displaying durability to the player, prevents message spam
	//essentially it has a 'lag' of up to 10 points while self-repairing
	private float visualDurability = 100;

	private boolean thrownWeapon = false;

	@Override
	public int proc(Weapon weapon, Char attacker, Char defender, int damage) {
		if (attacker instanceof Hero) {
			if (weapon instanceof MissileWeapon) {
				setThrownWep(); //투척 무기 내구도에 얹혀 감. 자체 값은 바꾸지 않음
			} else {
				thrownWeapon = false;
				durability -= Random.Float(2, 4) * weapon.delayFactor(attacker);

				float prevHeuristicDur = visualDurability;
				visualDurability = GameMath.gate(durability-10, visualDurability, durability);

				if (prevHeuristicDur > 50 && visualDurability <= 50) {
					GLog.w(Messages.get(this, "alert_flawed"));
				} else if (prevHeuristicDur > 10 && visualDurability <= 10) {
					durability = Math.max(durability, 1);
					visualDurability = Math.max(visualDurability, 1);

					Sample.INSTANCE.play( Assets.Sounds.SHATTER );
					GLog.n(Messages.get(this, "alert_cracked"));
				} else if (visualDurability <= 0) {
					Sample.INSTANCE.play( Assets.Sounds.SHATTER );
					Splash.at(attacker.pos, 0x0088FF, 15);
					if (weapon.isEquipped((Hero) attacker)) {
						weapon.doUnequip((Hero) attacker, false);
					} else {
						weapon.detachAll(((Hero) attacker).belongings.backpack);
					}
					GLog.n(Messages.get(this, "alert_shattered"));
				}
			}

			Buff.affect(attacker, CrystalRepair.class);
		}

		int magicDmg = (int)Math.ceil(damage * 0.25f * genericProcChanceMultiplier(attacker));
		defender.damage(magicDmg, this);

		return damage;
	}

	public void setThrownWep(){
		thrownWeapon = true;
	}

	public void setDurability(float amount){
		durability = visualDurability = amount;
	}

	public void repair(Weapon w, float amount){
		if (w instanceof MissileWeapon){
			amount /= 2;
			if (((MissileWeapon) w).durabilityLeft() < 100) {
				((MissileWeapon) w).repair(amount);
				if (((MissileWeapon) w).durabilityLeft() == 100){
					GLog.p(Messages.get(this, "alert_fixed"));
				}
			}
		} else {

			durability = Math.min(100, durability + amount);
			float prevHeuristicDur = visualDurability;
			visualDurability = Math.max(visualDurability, durability-10);

			if (durability == 100){
				if (visualDurability == 90){
					GLog.p(Messages.get(this, "alert_fixed"));
				}
				visualDurability = 100;
			} else if (prevHeuristicDur < 50 && visualDurability >= 50){
				GLog.p(Messages.get(this, "alert_noflaw"));
			} else if (prevHeuristicDur < 10 && visualDurability >= 10){
				GLog.p(Messages.get(this, "alert_nocrack"));
			}

		}
		Item.updateQuickslot();
	}

	@Override
	public ItemSprite.Glowing glowing() {
		if (visualDurability > 50 || thrownWeapon){
			return LIGHT_BLUE;
		} else if (visualDurability > 10){
			return FLAW;
		} else {
			return CRACK;
		}
	}

	@Override
	public String desc() {
		String desc = super.desc();
		if (thrownWeapon){
			desc += " " + Messages.get(this, "desc_thrown");
		} else if (visualDurability == 100){
			desc += " " + Messages.get(this, "desc_perfect");
		} else if (visualDurability > 50){
			desc += " " + Messages.get(this, "desc_fine");
		} else if (visualDurability > 10){
			desc += " " + Messages.get(this, "desc_flawed");
		} else {
			desc += " _" + Messages.get(this, "desc_cracked") + "_";
		}
		return desc;
	}

	private static final String DURABILITY = "durability";
	private static final String VISUAL_DUR = "visual_dur";
	private static final String THROWN_WEP = "thrown_wep";

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		durability = bundle.getFloat(DURABILITY);
		visualDurability = bundle.getFloat(VISUAL_DUR);
		thrownWeapon = bundle.getBoolean(THROWN_WEP);
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		bundle.put(DURABILITY, durability);
		bundle.put(VISUAL_DUR, visualDurability);
		bundle.put(THROWN_WEP, thrownWeapon);
	}

	public static class CrystalRepair extends Buff {

		{
			revivePersists = true;
		}

		@Override
		public boolean act() {
			if (Regeneration.regenOn() && target instanceof Hero) {
				for (Weapon w : ((Hero) target).belongings.getAllItems(Weapon.class)) {
					if (w.enchantment instanceof Crystal) {
						((Crystal) w.enchantment).repair(w, 0.2f);
					}
				}
			}

			spend(TICK);
			return true;
		}
	}
}
