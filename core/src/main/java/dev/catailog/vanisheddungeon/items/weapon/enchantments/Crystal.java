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

	private static final float COOLED_AT = 25;

	private static final int BASE_HITS = 20;
	private static final int HITS_PER_LEVEL = 2;
	private static final int HITS_PER_USE = 4;
	private static final int MAX_HITS = 40;

	//가득 찬 상태에서 과열될 때까지 평균 몇 번 맞히는가. 닳는 양과 회복하는 양이 모두 이것에 반비례한다
	private static float hits(Weapon weapon){
		if (weapon instanceof MissileWeapon){
			return Math.min(MAX_HITS, HITS_PER_USE * Math.max(1, Math.round(((MissileWeapon) weapon).usesBeforeBreaking())));
		}
		return Math.min(MAX_HITS, BASE_HITS + HITS_PER_LEVEL * Math.max(0, weapon.level()));
	}

	//과열이 이어지는 턴은 시작할 때 정해진다. 도중에 강화하거나 반지를 바꿔도 달라지지 않는다
	private float hitsWhenOverheated = BASE_HITS;

	private boolean overheated = false;

	public boolean overheated(){
		return overheated;
	}

	public float durability(){
		return durability;
	}

	//던진 것은 스스로 닳지 않고, 나온 묶음의 내구도를 함께 쓴다
	private static Weapon source(Weapon weapon){
		if (weapon instanceof MissileWeapon && ((MissileWeapon) weapon).parent != null
				&& ((MissileWeapon) weapon).parent.enchantment instanceof Crystal){
			return ((MissileWeapon) weapon).parent;
		}
		return weapon;
	}

	private Crystal shared(Weapon weapon){
		Weapon source = source(weapon);
		return source == weapon ? this : (Crystal) source.enchantment;
	}

	@Override
	public int changeDamage(Weapon weapon, Char attacker, Char defender, int damage) {
		return shared(weapon).weakened() ? Math.round(damage * 0.5f) : damage;
	}

	//한 번 던져 여럿을 때리는 무기는 그 한 번 동안 한 번만 닳고, 과열도 던질 때의 상태를 따른다
	private boolean inThrow = false;
	private boolean wornInThrow = false;
	private boolean overheatedAtThrow = false;

	private boolean weakened(){
		return inThrow ? overheatedAtThrow : overheated;
	}

	public static void duringOneThrow(Weapon weapon, Runnable hits){
		if (!(weapon.enchantment instanceof Crystal)) {
			hits.run();
			return;
		}
		Crystal shared = ((Crystal) weapon.enchantment).shared(weapon);
		shared.inThrow = true;
		shared.wornInThrow = false;
		shared.overheatedAtThrow = shared.overheated;
		try {
			hits.run();
		} finally {
			shared.inThrow = false;
		}
	}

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
					GLog.w(Messages.get(this, "alert_cracked"));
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

	private void wear(Char attacker, float delay, float hits){
		durability -= Random.Float(10/3f, 20/3f) * delay * BASE_HITS / hits;

		float prevHeuristicDur = visualDurability;
		visualDurability = GameMath.gate(durability-10, visualDurability, durability);

		if (prevHeuristicDur > 50 && visualDurability <= 50) {
			GLog.w(Messages.get(this, "alert_flawed"));
		} else if (prevHeuristicDur > 10 && visualDurability <= 10) {
			durability = Math.max(durability, 1);
			visualDurability = Math.max(visualDurability, 1);

			Sample.INSTANCE.play( Assets.Sounds.BURNING );
			GLog.w(Messages.get(this, "alert_cracked"));
		} else if (visualDurability <= 0) {
			overheated = true;
			hitsWhenOverheated = hits;
			durability = visualDurability = 0;
			Sample.INSTANCE.play( Assets.Sounds.BURNING );
			Splash.at(attacker.pos, 0x0088FF, 15);
			GLog.n(Messages.get(this, "alert_overheated"));
		}
	}

	//아직 붙이지 않은 마법 부여도 고르는 창에서는 붙일 무기에 맞게 설명한다
	public static void describeFor(Weapon weapon, Weapon.Enchantment... offers){
		for (Weapon.Enchantment offer : offers){
			if (offer instanceof Crystal) ((Crystal) offer).thrownWeapon = weapon instanceof MissileWeapon;
		}
	}

	public void setThrownWep(){
		thrownWeapon = true;
	}

	public void setDurability(float amount){
		durability = visualDurability = amount;
	}

	public void clear(){
		setDurability(100);
		overheated = false;
	}

	public void merge(Crystal other){
		if (other.overheated){
			hitsWhenOverheated = overheated ? Math.max(hitsWhenOverheated, other.hitsWhenOverheated) : other.hitsWhenOverheated;
		}
		durability = Math.min(durability, other.durability);
		visualDurability = Math.min(visualDurability, other.visualDurability);
		overheated = overheated || other.overheated;
	}

	private void mend(Weapon w){
		if (overheated) repair(w, 0.2f * BASE_HITS / hitsWhenOverheated);
		else            repair(w, 0.1f * BASE_HITS / hits(w));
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
