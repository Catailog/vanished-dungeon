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

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.HoldFast;
import dev.catailog.vanisheddungeon.actors.buffs.Regeneration;
import dev.catailog.vanisheddungeon.actors.buffs.ShieldBuff;
import dev.catailog.vanisheddungeon.actors.hero.Belongings;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.HeroClass;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.actors.hero.WarriorTalents;
import dev.catailog.vanisheddungeon.effects.FloatingText;
import dev.catailog.vanisheddungeon.items.armor.Armor;
import dev.catailog.vanisheddungeon.items.bags.Bag;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import dev.catailog.vanisheddungeon.utils.GLog;
import dev.catailog.vanisheddungeon.windows.WndBag;
import dev.catailog.vanisheddungeon.windows.WndUseItem;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.GameMath;

import java.util.ArrayList;
import java.util.Arrays;

public class BrokenSeal extends Item {

	public static final String AC_AFFIX = "AFFIX";

	//only to be used from the quickslot, for tutorial purposes mostly.
	public static final String AC_INFO = "INFO_WINDOW";

	{
		image = ItemSpriteSheet.SEAL;

		cursedKnown = levelKnown = true;
		unique = true;
		bones = false;

		defaultAction = AC_INFO;
	}

	private Armor.Glyph glyph;

	public boolean canTransferGlyph(){
		if (glyph == null){
			return false;
		}
		if (Dungeon.hero.pointsInTalent(Talent.RUNIC_TRANSFERENCE) == 2){
			return true;
		} else if (Dungeon.hero.pointsInTalent(Talent.RUNIC_TRANSFERENCE) == 1
			&& (Arrays.asList(Armor.Glyph.common).contains(glyph.getClass())
				|| Arrays.asList(Armor.Glyph.uncommon).contains(glyph.getClass()))){
			return true;
		} else {
			return false;
		}
	}

	public Armor.Glyph getGlyph(){
		return glyph;
	}

	public void setGlyph( Armor.Glyph glyph ){
		this.glyph = glyph;
	}

	public int maxShield( int armTier, int armLvl ){
		return Math.round(3 + 2*armTier + Dungeon.hero.pointsInTalent(Talent.IRON_WILL)
				+ WarriorTalents.sealShieldBonus(Dungeon.hero, armLvl));
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return glyph != null ? glyph.glowing() : null;
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions =  super.actions(hero);
		actions.add(AC_AFFIX);
		return actions;
	}

	@Override
	public void execute(Hero hero, String action) {

		super.execute(hero, action);

		if (action.equals(AC_AFFIX)){
			curItem = this;
			GameScene.selectItem(armorSelector);
		} else if (action.equals(AC_INFO)) {
			GameScene.show(new WndUseItem(null, this));
		}
	}

	//outgoing is either the seal itself as an item, or an armor the seal is affixed to
	public void affixToArmor(Armor armor, Item outgoing){
		if (armor != null) {
			if (!armor.cursedKnown){
				GLog.w(Messages.get(BrokenSeal.class, "unknown_armor"));

			} else if (armor.cursed && (getGlyph() == null || !getGlyph().curse())){
				GLog.w(Messages.get(BrokenSeal.class, "cursed_armor"));

			} else {
				if (outgoing == this) {
					detach(Dungeon.hero.belongings.backpack);
				} else if (outgoing instanceof Armor){
					((Armor) outgoing).detachSeal();
				}

				GLog.p(Messages.get(BrokenSeal.class, "affix"));
				Dungeon.hero.sprite.operate(Dungeon.hero.pos);
				Sample.INSTANCE.play(Assets.Sounds.UNLOCK);
				armor.affixSeal(this);
				Dungeon.hero.next();
			}
		}
	}

	@Override
	public String name() {
		return glyph != null ? glyph.name( super.name() ) : super.name();
	}

	@Override
	public String info() {
		String info = super.info();
		if (glyph != null){
			info += "\n\n" + Messages.get(this, "inscribed", glyph.name());
			info += " " + glyph.desc();
		}
		return info;
	}

	@Override
	//scroll of upgrade can be used directly once, same as upgrading armor the seal is affixed to then removing it.
	public boolean isUpgradable() {
		return level() == 0;
	}

	protected static WndBag.ItemSelector armorSelector = new WndBag.ItemSelector() {

		@Override
		public String textPrompt() {
			return  Messages.get(BrokenSeal.class, "prompt");
		}

		@Override
		public Class<?extends Bag> preferredBag(){
			return Belongings.Backpack.class;
		}

		@Override
		public boolean itemSelectable(Item item) {
			return item instanceof Armor;
		}

		@Override
		public void onSelect( Item item ) {
			if (item instanceof Armor) {
				BrokenSeal seal = (BrokenSeal) curItem;
				seal.affixToArmor((Armor)item, seal);
			}
		}
	};

	private static final String GLYPH = "glyph";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(GLYPH, glyph);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		glyph = (Armor.Glyph)bundle.get(GLYPH);
	}

	public static class WarriorShield extends ShieldBuff {

		{
			type = buffType.POSITIVE;

			detachesAtZero = false;
			//인장의 보호막은 다른 보호막을 전부 쓴 뒤에 소모됨
			shieldUsePriority = -1;
		}

		private Armor armor;

		private int cooldown = 0;
		private float partialLostShield = 0;
		private int initialShield = 0;

		public static final int COOLDOWN_BASE = 150;

		private int cooldownStart(){
			return WarriorTalents.sealCooldownStart(target);
		}

		private int healedThisTurn = 0;

		@Override
		public int icon() {
			return shielding() > 0 ? BuffIndicator.SEAL_SHIELD : BuffIndicator.NONE;
		}

		@Override
		public void tintIcon(Image icon) {
			icon.resetColor();
		}

		@Override
		public float iconFadePercent() {
			return GameMath.gate(0, 1f - shielding()/(float)Math.max(1, initialShield), 1);
		}

		@Override
		public String iconTextDisplay() {
			return shielding() > 0 ? Integer.toString(shielding()) : "";
		}

		private String talentLines() {
			if (shielding() <= 0 || !(target instanceof Hero)) return "";

			String lines = "";
			int slower = Math.round((1f - WarriorTalents.shieldDecayScale(target, shielding())) * 100);
			if (slower > 0) {
				lines += "\n\n" + Messages.get(this, "desc_unbreakable", slower);
			}
			Armor armor = ((Hero) target).belongings.armor();
			float integration = armor == null ? 0f : WarriorTalents.sealIntegrationBonus((Hero) target, armor.level());
			if (integration > 0f) {
				lines += "\n\n" + Messages.get(this, "desc_integration", Math.round(integration * 10) / 10f);
			}
			int purify = Math.round((WarriorTalents.purifyingSealSpeed(target) - 1f) * 100);
			if (purify > 0) {
				lines += "\n\n" + Messages.get(this, "desc_purify", purify);
			}
			return lines;
		}

		@Override
		public String desc() {
			if (shielding() > 0) {
				return Messages.get(this, "desc_active", shielding(), cooldown) + talentLines();
			} else if (cooldown < 0) {
				return Messages.get(this, "desc_negative_cooldown", cooldown);
			} else {
				return Messages.get(this, "desc_cooldown", cooldown);
			}
		}

		@Override
		public synchronized boolean act() {
			healedThisTurn = 0;

			if (target instanceof Hero) Buff.affect(target, Talent.SealCooldownTracker.class);

			if (cooldown > 0 && Regeneration.regenOn()){
				cooldown--;
			}

			if (target instanceof Hero) WarriorTalents.purifyDebuffs((Hero) target);

			if (shielding() > 0){
				partialLostShield += Math.min(1f, shielding()/20f) * HoldFast.buffDecayFactor(target)
						* WarriorTalents.shieldDecayScale(target, shielding());
				if (partialLostShield >= 1f){
					decShield(1);
					partialLostShield = 0;
				}
			}
			
			if (shielding() <= 0 && maxShield() <= 0 && cooldown == 0){
				detach();
			}
			
			spend(TICK);
			return true;
		}

		public synchronized void activate() {
			incShield(maxShield());
			cooldown = Math.max(0, cooldown+cooldownStart());
			partialLostShield = 0;
			initialShield = maxShield();

			if (target instanceof Hero && ((Hero) target).hasTalent(Talent.SEALS_BLESSING)){
				Buff.affect(target, Talent.SealsBlessingBuff.class, 5f);
			}
		}

		@Override
		public int absorbDamage( int dmg ){
			int before = shielding();
			dmg = super.absorbDamage(dmg);
			int absorbed = before - shielding();
			if (absorbed > 0 && target instanceof Hero){
				recover((Hero) target, absorbed);
			}
			return dmg;
		}

		private void recover( Hero hero, int absorbed ){
			int rank = hero.pointsInTalent(Talent.BARRIER_RECOVERY);
			if (rank == 0 || hero.HP >= hero.HT) return;

			int heal = Math.min(Math.max(1, Math.round(absorbed * 0.1f)), rank - healedThisTurn);
			heal = Math.min(heal, hero.HT - hero.HP);
			if (heal <= 0) return;

			healedThisTurn += heal;
			hero.HP += heal;
			hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), FloatingText.HEALING);
		}

		public boolean coolingDown(){
			return cooldown > 0;
		}

		public int cooldownLeft(){
			return cooldown;
		}

		public void reduceCooldown(float percentage){
			cooldown -= Math.round(cooldownStart()*percentage);
			cooldown = Math.max(cooldown, -COOLDOWN_BASE);
		}

		public void reduceCooldownTurns(int turns){
			cooldown = Math.max(0, cooldown - turns);
		}

		public synchronized void setArmor(Armor arm){
			armor = arm;
		}

		public synchronized int maxShield() {
			//metamorphed iron will logic
			if (((Hero)target).heroClass != HeroClass.WARRIOR && ((Hero) target).hasTalent(Talent.IRON_WILL)){
				return ((Hero) target).pointsInTalent(Talent.IRON_WILL);
			}

			if (armor != null && armor.isEquipped((Hero)target) && armor.checkSeal() != null) {
				return armor.checkSeal().maxShield(armor.tier, armor.level());
			} else {
				return 0;
			}
		}

		public static final String COOLDOWN = "cooldown";
		public static final String PARTIAL_LOST_SHIELD = "partial_lost_shield";
		public static final String INITIAL_SHIELD = "initial_shield";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(COOLDOWN, cooldown);
			bundle.put(PARTIAL_LOST_SHIELD, partialLostShield);
			bundle.put(INITIAL_SHIELD, initialShield);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			if (bundle.contains(COOLDOWN)) {
				cooldown = bundle.getInt(COOLDOWN);
				partialLostShield = bundle.getFloat(PARTIAL_LOST_SHIELD);
				initialShield = bundle.getInt(INITIAL_SHIELD);
			} else if (shielding() > 0) {
				initialShield = shielding();
			}
		}
	}
}
