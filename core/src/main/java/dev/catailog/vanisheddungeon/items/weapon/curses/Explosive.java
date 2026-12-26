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

package dev.catailog.vanisheddungeon.items.weapon.curses;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.effects.particles.BlastParticle;
import dev.catailog.vanisheddungeon.effects.particles.SmokeParticle;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.bombs.Bomb;
import dev.catailog.vanisheddungeon.items.weapon.Weapon;
import dev.catailog.vanisheddungeon.items.weapon.enchantments.Crystal;
import dev.catailog.vanisheddungeon.items.weapon.missiles.MissileWeapon;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class Explosive extends Weapon.Enchantment {

	private static ItemSprite.Glowing RED = new ItemSprite.Glowing( ItemSprite.Glowing.CURSE );
	private static ItemSprite.Glowing WARM = new ItemSprite.Glowing( ItemSprite.Glowing.CURSE, 0.5f );
	private static ItemSprite.Glowing HOT = new ItemSprite.Glowing( ItemSprite.Glowing.CURSE, 0.25f );
	private int durability = 100;

	@Override
	public int proc( Weapon weapon, Char attacker, Char defender, int damage ) {

		Weapon source = weapon instanceof MissileWeapon ? ((MissileWeapon) weapon).parent : null;
		if (source != null && source.enchantment != this && source.enchantment instanceof Explosive){
			return source.enchantment.proc( weapon, attacker, defender, damage );
		}

		//average value of 5, or 20 hits to an explosion
		int durToReduce = Math.round(Random.IntRange(0, 10) * procChanceMultiplier(attacker));
		int currentDurability = durability;
		durability -= durToReduce;

		if (currentDurability > 50 && durability <= 50){
			attacker.sprite.showStatus(CharSprite.WARNING, Messages.get(this, "warm"));
			GLog.w(Messages.get(this, "log_warm"));
			attacker.sprite.emitter().burst(SmokeParticle.FACTORY, 4);
			Item.updateQuickslot();
		} else if (currentDurability > 10 && durability <= 10){
			attacker.sprite.showStatus(CharSprite.WARNING, Messages.get(this, "hot"));
			GLog.w(Messages.get(this, "log_hot"));
			attacker.sprite.emitter().burst(BlastParticle.FACTORY, 5);
			Item.updateQuickslot();
		} else if (durability <= 0) {
			justProcced = true;
			//explosion position is the closest adjacent cell to the defender
			// this will be the attacker's position if they are adjacent
			int explosionPos = -1;
			for (int i : PathFinder.NEIGHBOURS8){
				if (!Dungeon.level.solid[defender.pos+i] &&
						(explosionPos == -1 ||
						Dungeon.level.trueDistance(attacker.pos, defender.pos+i) < Dungeon.level.trueDistance(attacker.pos, explosionPos))){
					explosionPos = defender.pos+i;
				}
			}
			if (explosionPos == -1) {
				explosionPos = defender.pos;
			}

			new ExplosiveCurseBomb().explode(explosionPos);

			durability += 100;
			Item.updateQuickslot();

			if (weapon instanceof MissileWeapon){
				//the explosion damages thrown weapons
				((MissileWeapon) weapon).damage(9*((MissileWeapon) weapon).durabilityPerUse());
			}
		}

		if (attacker instanceof Hero) Crystal.SetStability.keep( (Hero) attacker, weapon, this );

		return damage;
	}

	public void merge(Explosive other){
		int diff = 100 - other.durability;
		durability -= diff;
		//this can make durability negative, in which case many explosions can happen in succession.
	}

	public void clear(){
		durability = 100;
	}

	@Override
	public boolean curse() {
		return true;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		if (durability > 50){
			return RED;
		} else if (durability > 10){
			return WARM;
		} else {
			return HOT;
		}
	}

	@Override
	public String desc( Weapon weapon ) {
		Weapon.Enchantment ofSet = Crystal.SetStability.of( Dungeon.hero, weapon );
		return ofSet == null ? desc() : ofSet.desc();
	}

	@Override
	public String desc() {
		String desc = super.desc();
		if (durability > 50){
			desc += " " + Messages.get(this, "desc_cool");
		} else if (durability > 10){
			desc += " " + Messages.get(this, "desc_warm");
		} else {
			desc += " _" + Messages.get(this, "desc_hot") + "_";
		}
		return desc + "\n\n" + new ExplosiveCurseBomb().blastPropsDesc();
	}

	private static final String DURABILITY = "durability";

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		//pre-1.3 saves have no durability
		durability = bundle.contains(DURABILITY) ? bundle.getInt(DURABILITY) : 100;
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		bundle.put(DURABILITY, durability);
	}

	public static class ExplosiveCurseBomb extends Bomb.ConjuredBomb {}

}
