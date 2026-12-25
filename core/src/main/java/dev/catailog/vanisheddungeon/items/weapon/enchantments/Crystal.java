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
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Regeneration;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.effects.Splash;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.artifacts.DriedRose;
import dev.catailog.vanisheddungeon.items.weapon.Weapon;
import dev.catailog.vanisheddungeon.items.weapon.missiles.MissileWeapon;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.GameMath;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashMap;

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

	//던진 것이 버티는 횟수는 나온 묶음을 따른다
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
		Crystal shared = shared(weapon);
		if (shared.weakened()) return damage;

		if (attacker instanceof Hero) {
			thrownWeapon = weapon instanceof MissileWeapon;
			if (!shared.inThrow || !shared.wornInThrow) {
				//투척 무기의 증강은 버티는 횟수에 이미 들어 있다
				float delay = weapon instanceof MissileWeapon ? 1 : weapon.delayFactor(attacker);
				shared.wear(attacker, delay, hits(source(weapon)));
				shared.wornInThrow = true;
				SetStability.keep((Hero) attacker, weapon, shared);
			}
			Buff.affect(attacker, CrystalRepair.class);
		}

		//0.3f를 바로 곱하면 오차가 올림에 걸려 100의 30%가 31이 된다
		int magicDmg = (int)Math.ceil(damage * 30 / 100f * genericProcChanceMultiplier(attacker));
		defender.damage(magicDmg, by(attacker));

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
		recover(amount);
		Item.updateQuickslot();
	}

	private void recover(float amount){
		if (overheated) {
			durability += amount;
			visualDurability = durability;
			if (durability >= COOLED_AT) {
				overheated = false;
				GLog.p(Messages.get(this, "alert_cooled"));
			}
			return;
		}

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

	@Override
	public ItemSprite.Glowing glowing() {
		if (visualDurability > 50){
			return LIGHT_BLUE;
		} else if (visualDurability > 10){
			return FLAW;
		} else {
			return CRACK;
		}
	}

	//아직 0이 아닌데 0%로, 25에 닿지 않아 과열이 이어지는데 25%로 보이지 않게 내림하되 1%보다 작게 보이지 않는다
	private int shownDurability(){
		return durability <= 0 ? 0 : Math.max(1, (int) durability);
	}

	@Override
	public String desc() {
		return generalDesc() + " " + stateDesc();
	}

	@Override
	public String desc(Weapon weapon) {
		Weapon.Enchantment ofSet = SetStability.of(Dungeon.hero, weapon);
		if (ofSet != null && ofSet != this) return ofSet.desc(weapon);
		return generalDesc() + " " + Messages.get(this, "desc_stability", shownDurability()) + " " + stateDesc();
	}

	private String generalDesc() {
		return super.desc() + " " + Messages.get(this, thrownWeapon ? "desc_thrown" : "desc_melee");
	}

	private String stateDesc() {
		if (overheated){
			return "_" + Messages.get(this, "desc_overheated") + "_";
		} else if (shownDurability() == 100){
			return Messages.get(this, "desc_perfect");
		} else if (shownDurability() > 50){
			return Messages.get(this, "desc_fine");
		} else if (shownDurability() > 10){
			return Messages.get(this, "desc_flawed");
		} else {
			return "_" + Messages.get(this, "desc_cracked") + "_";
		}
	}

	private static final String DURABILITY = "durability";
	private static final String VISUAL_DUR = "visual_dur";
	private static final String THROWN_WEP = "thrown_wep";
	private static final String OVERHEATED = "overheated";
	private static final String HITS_WHEN_OVERHEATED = "hits_when_overheated";

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		durability = bundle.getFloat(DURABILITY);
		visualDurability = bundle.getFloat(VISUAL_DUR);
		thrownWeapon = bundle.getBoolean(THROWN_WEP);
		overheated = bundle.getBoolean(OVERHEATED);
		if (bundle.contains(HITS_WHEN_OVERHEATED)) hitsWhenOverheated = bundle.getFloat(HITS_WHEN_OVERHEATED);
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		bundle.put(DURABILITY, durability);
		bundle.put(VISUAL_DUR, visualDurability);
		bundle.put(THROWN_WEP, thrownWeapon);
		bundle.put(OVERHEATED, overheated);
		bundle.put(HITS_WHEN_OVERHEATED, hitsWhenOverheated);
	}

	//세트는 손과 바닥, 다른 층에 흩어져 있어도 안정도나 폭발 저주의 닳은 정도 하나를 함께 쓴다. 저장하면 하나하나 따로 적히므로, 쓴 적 있는 세트의 것을 영웅이 기억했다가 이어 준다
	public static class SetStability extends Buff {

		{
			revivePersists = true;
		}

		private final HashMap<Long, Weapon.Enchantment> sets = new HashMap<>();

		private static boolean shares(Weapon w) {
			return w instanceof MissileWeapon && ((MissileWeapon) w).sharesWornEnchantment();
		}

		//한 세트가 갈라져 한쪽만 다른 마법 부여를 붙였을 수 있어 종류마다 따로 기억한다
		private static long key(Weapon w) {
			long set = ((MissileWeapon) w).setID;
			return w.enchantment instanceof Crystal ? set : ~set;
		}

		public static Weapon.Enchantment of(Hero hero, Weapon w) {
			SetStability kept = hero == null || !shares(w) ? null : hero.buff(SetStability.class);
			return kept == null ? null : kept.sets.get(key(w));
		}

		public static void join(Hero hero, Weapon w) {
			Weapon.Enchantment ofSet = of(hero, w);
			if (ofSet != null) w.enchantment = ofSet;
		}

		public static void keep(Hero hero, Weapon w, Weapon.Enchantment worn) {
			if (!shares(w) || of(hero, w) == worn) return;
			Buff.affect(hero, SetStability.class).sets.put(key(w), worn);
			for (MissileWeapon held : hero.belongings.getAllItems(MissileWeapon.class)) join(hero, held);
		}

		//새로 붙인 마법 부여는 앞서 닳은 정도를 이어받지 않는다
		public static void renew(Hero hero, Weapon w) {
			if (of(hero, w) != null) keep(hero, w, w.enchantment);
		}

		private static final String SET_IDS = "set_ids";
		private static final String CRYSTALS = "crystals";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			long[] ids = new long[sets.size()];
			ArrayList<Weapon.Enchantment> crystals = new ArrayList<>();
			for (Long id : sets.keySet()) {
				ids[crystals.size()] = id;
				crystals.add(sets.get(id));
			}
			bundle.put(SET_IDS, ids);
			bundle.put(CRYSTALS, crystals);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			long[] ids = bundle.getLongArray(SET_IDS);
			int i = 0;
			sets.clear();
			for (Bundlable crystal : bundle.getCollection(CRYSTALS)) sets.put(ids[i++], (Weapon.Enchantment) crystal);
		}
	}

	public static class CrystalRepair extends Buff {

		private static void mend(Weapon w) {
			if (w != null && w.enchantment instanceof Crystal) {
				((Crystal) w.enchantment).mend(w);
			}
		}

		{
			revivePersists = true;
		}

		@Override
		public boolean act() {
			if (Regeneration.regenOn() && target instanceof Hero) {
				for (Weapon w : ((Hero) target).belongings.getAllItems(Weapon.class)) {
					mend(w);
				}
				for (DriedRose rose : ((Hero) target).belongings.getAllItems(DriedRose.class)) {
					mend(rose.ghostWeapon());
				}
			}

			spend(TICK);
			return true;
		}
	}
}
