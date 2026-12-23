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

package dev.catailog.vanisheddungeon.items.weapon.melee;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.WarriorTalents;
import dev.catailog.vanisheddungeon.items.weapon.Weapon;
import dev.catailog.vanisheddungeon.messages.Messages;

import java.util.ArrayList;

public class MeleeWeapon extends Weapon {

	public int tier;

	@Override
	public int min(int lvl) {
		return  tier +  //base
				lvl;    //level scaling
	}

	@Override
	public int max(int lvl) {
		return  5*(tier+1) +    //base
				lvl*(tier+1);   //level scaling
	}

	public int STRReq(int lvl){
		int req = STRReq(tier, lvl);
		if (masteryPotionBonus){
			req -= 2;
		}
		return req;
	}

	@Override
	public int min() {
		int min = super.min();
		return min + WarriorTalents.weaponApexBonus(this, min, max());
	}

	@Override
	public int buffedLvl() {
		return super.buffedLvl() + WarriorTalents.weaponLevelBonus(this);
	}

	@Override
	public int damageRoll(Char owner) {
		int damage = augment.damageFactor(super.damageRoll( owner ));

		if (owner instanceof Hero) {
			int exStr = ((Hero)owner).STR() - STRReq();
			if (exStr > 0) {
				damage += Math.round(Hero.heroDamageIntRange( 0, exStr ) * WarriorTalents.overflowingStrengthFactor(owner));
			}
		}
		return damage;
	}
	
	@Override
	public String info() {

		String info = super.info();

		if (levelKnown) {
			info += "\n\n" + Messages.get(MeleeWeapon.class, "stats_known", tier, augment.damageFactor(min()), augment.damageFactor(max()), STRReq());
			if (Dungeon.hero != null) {
				if (STRReq() > Dungeon.hero.STR()) {
					info += " " + Messages.get(Weapon.class, "too_heavy");
				} else if (Dungeon.hero.STR() > STRReq()) {
					info += " " + Messages.get(Weapon.class, "excess_str",
							Math.round((Dungeon.hero.STR() - STRReq()) * WarriorTalents.overflowingStrengthFactor(Dungeon.hero)));
				}
			}
		} else {
			info += "\n\n" + Messages.get(MeleeWeapon.class, "stats_unknown", tier, min(0), max(0), STRReq(0));
			if (Dungeon.hero != null && STRReq(0) > Dungeon.hero.STR()) {
				info += " " + Messages.get(MeleeWeapon.class, "probably_too_heavy");
			}
		}

		String statsInfo = statsInfo();
		if (!statsInfo.equals("")) info += "\n\n" + statsInfo;

		switch (augment) {
			case SPEED:
				info += " " + Messages.get(Weapon.class, "faster");
				break;
			case DAMAGE:
				info += " " + Messages.get(Weapon.class, "stronger");
				break;
			case NONE:
		}

		if (enchantKnown()){
			info += "\n\n" + Messages.capitalize(Messages.get(Weapon.class, "enchanted", enchantment.name()));
			if (enchantHardened) info += " " + Messages.get(Weapon.class, "enchant_hardened");
			info += " " + enchantment.desc(this);
		} else if (enchantHardened){
			info += "\n\n" + Messages.get(Weapon.class, "hardened_no_enchant");
		}

		if (cursed && isEquipped( Dungeon.hero )) {
			info += "\n\n" + Messages.get(Weapon.class, "cursed_worn");
		} else if (cursedKnown && cursed) {
			info += "\n\n" + Messages.get(Weapon.class, "cursed");
		} else if (!isIdentified() && cursedKnown){
			if (enchantment != null && enchantment.curse()) {
				info += "\n\n" + Messages.get(Weapon.class, "weak_cursed");
			} else {
				info += "\n\n" + Messages.get(Weapon.class, "not_cursed");
			}
		}

		return info;
	}
	
	protected boolean autoStatsProps = false;

	public String statsInfo(){
		String manual = Messages.get(this, "stats_desc");
		if (!autoStatsProps) return manual;

		String auto = autoPropsDesc();
		if (auto.isEmpty())   return manual;
		if (manual.isEmpty()) return auto;
		return auto + "\n" + manual;
	}

	protected String autoPropsDesc(){
		ArrayList<String> lines = new ArrayList<>();

		if (DLY <= 0.6f)      lines.add(Messages.get(Weapon.class, "prop_very_fast"));
		else if (DLY < 1f)    lines.add(Messages.get(Weapon.class, "prop_fast"));
		else if (DLY >= 1.4f) lines.add(Messages.get(Weapon.class, "prop_slow"));

		if (RCH >= 3)         lines.add(Messages.get(Weapon.class, "prop_long_reach"));
		else if (RCH == 2)    lines.add(Messages.get(Weapon.class, "prop_reach"));

		if (ACC >= 1.2f)      lines.add(Messages.get(Weapon.class, "prop_accurate"));
		else if (ACC < 1f)    lines.add(Messages.get(Weapon.class, "prop_inaccurate"));

		StringBuilder result = new StringBuilder();
		for (String line : lines){
			if (result.length() > 0) result.append("\n");
			result.append(line);
		}
		return result.toString();
	}

	@Override
	public int value() {
		int price = 20 * tier;
		if (hasGoodEnchant()) {
			price *= 1.5;
		}
		if (cursedKnown && (cursed || hasCurseEnchant())) {
			price /= 2;
		}
		return priceForLevel( price );
	}

}
