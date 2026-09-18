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

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Hunger;
import dev.catailog.vanisheddungeon.actors.buffs.WellFed;
import dev.catailog.vanisheddungeon.actors.hero.Belongings;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.particles.BlastParticle;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.armor.Armor;
import dev.catailog.vanisheddungeon.items.artifacts.Artifact;
import dev.catailog.vanisheddungeon.items.bags.Bag;
import dev.catailog.vanisheddungeon.items.rings.Ring;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.utils.GLog;
import dev.catailog.vanisheddungeon.windows.WndBag;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

public class EvilSword extends MeleeWeapon {

	public static final String AC_ABSORB = "ABSORB";

	public static final int MAX_LEVEL = 15;

	public int maxLevel(){
		if (Dungeon.hero != null && Dungeon.hero.hasTalent(Talent.FIENDISH_TEMPERING)){
			return MAX_LEVEL + Dungeon.hero.pointsInTalent(Talent.FIENDISH_TEMPERING);
		}
		return MAX_LEVEL;
	}

	private static final int BASE_STR = 10;

	private int absorbs = 0;

	private int scrollUpgrades = 0;

	private int removeCurseScrolls = 0;

	public void recordRemoveCurseScrollUse(){
		removeCurseScrolls++;
		updateQuickslot();
	}

	{
		image = ItemSpriteSheet.EVIL_SWORD;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 1.1f;

		tier = 1;

		cursed = cursedKnown = true;
		permanentCurse = true;
		indestructible = true;
		levelKnown = true;
		bones = false;

		autoStatsProps = true;
	}

	public static int tierForLevel(int lvl){
		if (lvl <= 1)  return 1;
		if (lvl <= 3)  return 2;
		if (lvl <= 6)  return 3;
		if (lvl <= 10) return 4;
		return 5;
	}

	public int nextAbsorbTier(){
		return tierForLevel(level() + 1);
	}

	@Override
	public int min(int lvl) {
		int t = tierForLevel(lvl);
		int base = t + lvl;
		if (Dungeon.hero != null && Dungeon.hero.hasTalent(Talent.BLADE_TEMPERING)){
			int scrollsPerPoint = 4 - Dungeon.hero.pointsInTalent(Talent.BLADE_TEMPERING); //3/2/1
			base += removeCurseScrolls / scrollsPerPoint;
		}
		return base;
	}

	@Override
	public int max(int lvl) {
		int t = tierForLevel(lvl);
		return 5*(t+1) + lvl*(t+1);
	}

	@Override
	public int STRReq(int lvl) {
		int req = BASE_STR + 2*absorbs - level() - scrollUpgrades;
		if (Dungeon.hero != null){
			req -= Dungeon.hero.pointsInTalent(Talent.BLADE_ADAPTATION);
		}
		return req;
	}

	@Override
	protected float speedMultiplier(Char owner) {
		float multi = super.speedMultiplier(owner);
		if (owner instanceof Hero){
			Hero hero = (Hero) owner;
			if (hero.hasTalent(Talent.CURSE_RESONANCE)){
				multi *= 1f + curseResonanceBonus(hero);
			}
		}
		return multi;
	}

	public static float curseResonanceBonus(Hero hero){
		if (equippedCursedItems(hero, true) > 0){
			return 0.05f * hero.pointsInTalent(Talent.CURSE_RESONANCE);
		}
		return 0f;
	}

	public static int equippedCursedItems(Hero hero, boolean excludeSelf){
		int count = 0;
		Item[] slots = new Item[]{
				(Item) hero.belongings.weapon(), (Item) hero.belongings.secondWep(),
				hero.belongings.armor(), hero.belongings.artifact(),
				(Item) hero.belongings.misc(), hero.belongings.ring()
		};
		for (Item item : slots){
			if (item == null || !item.cursed) continue;
			if (excludeSelf && item instanceof EvilSword) continue;
			count++;
		}
		return count;
	}

	@Override
	public int damageRoll(Char owner) {
		int damage = super.damageRoll(owner);
		if (owner instanceof Hero){
			Hero hero = (Hero) owner;
			damage += hexbladeFlatDamageBonus(hero);
			float percentMultiplier = hexbladePercentDamageMultiplier(hero);
			System.out.println("hexblade percent damage multiplier: " + percentMultiplier);
			damage = Math.round(damage * percentMultiplier);
		}
		return damage;
	}

	private int hexbladeFlatDamageBonus(Hero hero){
		int bonus = 0;

		if (hero.hasTalent(Talent.CURSE_SPREAD)){
			bonus += curseSpreadBonus(hero);
		}
		if (hero.hasTalent(Talent.MALICE_ABSORPTION)){
			bonus += maliceAbsorptionBonus(hero);
		}

		return bonus;
	}

	public static int curseSpreadBonus(Hero hero){
		return equippedCursedItems(hero, true) * hero.pointsInTalent(Talent.CURSE_SPREAD);
	}

	public static int maliceAbsorptionBonus(Hero hero){
		return equippedCursedItems(hero, true) * hero.pointsInTalent(Talent.MALICE_ABSORPTION);
	}

	private float hexbladePercentDamageMultiplier(Hero hero){
		float bonusPercent = 0f;

		if (hero.hasTalent(Talent.KARMA_TRANSFER)){
			switch (hero.pointsInTalent(Talent.KARMA_TRANSFER)){
				case 2: case 3:
					bonusPercent += 0.3f;
					break;
				case 4:
					bonusPercent += 0.4f;
					break;
				default:
					bonusPercent += 0.2f;
					break;
			}
		}

		if (hero.hasTalent(Talent.BLOOD_PACT)){
			bonusPercent += bloodPactBonus(hero);
		}

		if (hero.hasTalent(Talent.ONENESS_WITH_BLADE)){
			bonusPercent += onenessBonus(hero);
		}

		if (hero.hasTalent(Talent.QUENCHING)){
			Talent.QuenchingStacks quenching = hero.buff(Talent.QuenchingStacks.class);
			int stacks = quenching != null ? quenching.stacks : 0;
			float perTwoStacks, cap;
			switch (hero.pointsInTalent(Talent.QUENCHING)){
				case 2:
					perTwoStacks = 0.002f; cap = 0.10f;
					break;
				case 3:
					perTwoStacks = 0.003f; cap = 0.15f;
					break;
				case 4:
					perTwoStacks = 0.004f; cap = 0.20f;
					break;
				default:
					perTwoStacks = 0.001f; cap = 0.05f;
					break;
			}
			bonusPercent += Math.min((stacks / 2) * perTwoStacks, cap);
		}

		if (hero.hasTalent(Talent.SOUL_HARVEST)){
			Talent.SoulHarvestStacks harvest = hero.buff(Talent.SoulHarvestStacks.class);
			int stacks = harvest != null ? harvest.stacks : 0;
			float perFourStacks, cap;
			switch (hero.pointsInTalent(Talent.SOUL_HARVEST)){
				case 2:
					perFourStacks = 0.002f; cap = 0.10f;
					break;
				case 3:
					perFourStacks = 0.003f; cap = 0.15f;
					break;
				case 4:
					perFourStacks = 0.004f; cap = 0.20f;
					break;
				default:
					perFourStacks = 0.001f; cap = 0.05f;
					break;
			}
			bonusPercent += Math.min((stacks / 4) * perFourStacks, cap);
		}

		if (hero.hasTalent(Talent.BLOOD_SCENT)){
			Char target = hero.attackTarget();
			if (target != null){
				float threshold, bonus;
				switch (hero.pointsInTalent(Talent.BLOOD_SCENT)){
					case 2:
						threshold = 0.4f; bonus = 0.05f;
						break;
					case 3:
						threshold = 0.4f; bonus = 0.1f;
						break;
					case 4:
						threshold = 0.5f; bonus = 0.1f;
						break;
					default:
						threshold = 0.3f; bonus = 0.05f;
						break;
				}
				if (target.HP / (float) target.HT <= threshold){
					bonusPercent += bonus;
				}
			}
		}

		if (hero.hasTalent(Talent.THRILL_OF_CARNAGE)){
			bonusPercent += thrillOfCarnageBonus(hero);
		}

		return 1f + bonusPercent;
	}

	public static float thrillOfCarnageBonus(Hero hero){
		int reqCount;
		float bonus;
		switch (hero.pointsInTalent(Talent.THRILL_OF_CARNAGE)){
			case 2:
				reqCount = 3; bonus = 0.05f;
				break;
			case 3:
				reqCount = 3; bonus = 0.1f;
				break;
			case 4:
				reqCount = 2; bonus = 0.1f;
				break;
			default:
				reqCount = 4; bonus = 0.05f;
				break;
		}
		return hero.visibleEnemies() >= reqCount ? bonus : 0f;
	}

	public static float bloodPactBonus(Hero hero){
		float hpPct = hero.HP / (float) hero.HT;
		float highBonus, midPenalty, lowPenalty;
		switch (hero.pointsInTalent(Talent.BLOOD_PACT)){
			case 2:
				highBonus = 0.2f; midPenalty = 0.1f; lowPenalty = 0.2f;
				break;
			case 3:
				highBonus = 0.3f; midPenalty = 0f; lowPenalty = 0.1f;
				break;
			default:
				highBonus = 0.1f; midPenalty = 0.2f; lowPenalty = 0.4f;
				break;
		}
		if (hpPct >= 0.75f){
			return highBonus;
		} else if (hpPct <= 0.25f){
			return -(midPenalty + lowPenalty);
		} else if (hpPct <= 0.5f){
			return -midPenalty;
		}
		return 0f;
	}

	public static float onenessBonus(Hero hero){
		Hunger hunger = hero.buff(Hunger.class);
		boolean starving = hunger != null && hunger.isStarving();
		boolean hungry = hunger != null && !starving && hunger.hunger() >= Hunger.HUNGRY;
		boolean wellfed = hero.buff(WellFed.class) != null;

		float wellfedPct, neutralPct, hungryPct, starvingPct;
		switch (hero.pointsInTalent(Talent.ONENESS_WITH_BLADE)){
			case 2:
				wellfedPct = 0.2f; neutralPct = 0f; hungryPct = -0.05f; starvingPct = -0.15f;
				break;
			case 3:
				wellfedPct = 0.3f; neutralPct = 0f; hungryPct = 0f; starvingPct = -0.1f;
				break;
			case 4:
				wellfedPct = 0.4f; neutralPct = 0.1f; hungryPct = 0.1f; starvingPct = -0.1f;
				break;
			default:
				wellfedPct = 0.2f; neutralPct = 0f; hungryPct = -0.1f; starvingPct = -0.2f;
				break;
		}

		if (wellfed) return wellfedPct;
		else if (starving) return starvingPct;
		else if (hungry) return hungryPct;
		else return neutralPct;
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		damage = super.proc(attacker, defender, damage);

		if (attacker instanceof Hero && defender.isAlive()){
			Hero hero = (Hero) attacker;
			if (hero.hasTalent(Talent.CURSE_DETONATION)){
				//특성 설명이 단순한 flavour proc이 아니라 검에 실제 저주가 붙는다고 약속함.
				//저주를 항상 하나 붙여 두어서 일반 enchant() 흐름으로 그 저주 고유 효과도 발동하게 함
				if (!hasCurseEnchant()){
					enchant(Enchantment.randomCurse());
				}
				if (enchantment != null && enchantment.justProcced){
					int rank = hero.pointsInTalent(Talent.CURSE_DETONATION);
					float pct = rank <= 2 ? 0.25f : 0.5f;
					int splashDamage = Math.round(damage * pct);
					if (rank == 1){
						defender.damage(splashDamage, this);
					} else {
						int radius = rank <= 3 ? 1 : 2;
						Sample.INSTANCE.play(Assets.Sounds.BLAST);
						if (Dungeon.level.heroFOV[defender.pos]){
							CellEmitter.center(defender.pos).burst(BlastParticle.FACTORY, 15);
						}
						for (Char ch : Actor.chars()){
							if (ch.alignment == Char.Alignment.ENEMY && Dungeon.level.distance(defender.pos, ch.pos) <= radius){
								ch.damage(splashDamage, this);
								if (Dungeon.level.heroFOV[ch.pos]){
									CellEmitter.get(ch.pos).burst(BlastParticle.FACTORY, 5);
								}
							}
						}
					}
					enchant(Enchantment.randomCurse());
					GLog.w(Messages.get(this, "curse_detonation_proc"));
				}
			}
		}

		return damage;
	}

	@Override
	public void level(int value) {
		super.level(value);
		tier = tierForLevel(value);
	}

	@Override
	public Item upgrade() {
		scrollUpgrades++;
		updateQuickslot();
		return this;
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		if (level() < maxLevel()) actions.add(AC_ABSORB);
		return actions;
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);

		if (action.equals(AC_ABSORB)) {
			if (level() >= maxLevel()) {
				GLog.w(Messages.get(this, "absorb_maxed"));
				return;
			}
			curItem = this;
			GameScene.selectItem(weaponSelector);
		}
	}

	private static int feedTier(Item fed){
		if (fed instanceof MeleeWeapon) return ((MeleeWeapon) fed).tier;
		if (fed instanceof Armor) return ((Armor) fed).tier;
		if (fed instanceof Ring) return 3;
		if (fed instanceof Artifact) return 5;
		return 0;
	}

	private void absorb(Item fed) {
		if (level() >= maxLevel()) {
			GLog.w(Messages.get(this, "absorb_maxed"));
			return;
		}
		if (feedTier(fed) < nextAbsorbTier()) {
			GLog.w(Messages.get(this, "absorb_low_tier", nextAbsorbTier()));
			return;
		}

		String fedName = fed.name();
		fed.detach(Dungeon.hero.belongings.backpack);

		absorbs++;
		level(level() + 1);

		Dungeon.hero.sprite.operate(Dungeon.hero.pos);
		Sample.INSTANCE.play(Assets.Sounds.UNLOCK);
		GLog.p(Messages.get(this, "absorb_done", fedName));

		updateQuickslot();
		Dungeon.hero.spendAndNext(Actor.TICK);
	}

	@Override
	public String statsInfo() {
		String curseLine = (Dungeon.hero != null && Dungeon.hero.hasTalent(Talent.BLADE_TEMPERING))
				? Messages.get(this, "remove_curse_enabled", removeCurseScrolls)
				: Messages.get(this, "remove_curse_blocked");
		String manual = Messages.get(this, "stats_desc", curseLine);
		String auto = autoPropsDesc();
		String base = auto.isEmpty() ? manual : auto + "\n" + manual;

		String tierLine = level() < maxLevel()
				? Messages.get(this, "req_tier", nextAbsorbTier())
				: Messages.get(this, "req_tier_max");
		return base.isEmpty() ? tierLine : base + "\n" + tierLine;
	}

	private static final ItemSprite.Glowing RED = new ItemSprite.Glowing( 0xBB1111 );

	@Override
	public ItemSprite.Glowing glowing() {
		return RED;
	}

	protected static WndBag.ItemSelector weaponSelector = new WndBag.ItemSelector() {

		@Override
		public String textPrompt() {
			return Messages.get(EvilSword.class, "absorb_prompt");
		}

		@Override
		public Class<? extends Bag> preferredBag() {
			return Belongings.Backpack.class;
		}

		@Override
		public boolean itemSelectable(Item item) {
			if (item == curItem) return false;
			if (item instanceof MeleeWeapon) return true;

			int rank = Dungeon.hero.pointsInTalent(Talent.BLADES_GLUTTONY);
			if (rank >= 1 && item instanceof Armor) return true;
			if (rank >= 2 && item instanceof Ring) return true;
			if (rank >= 3 && item instanceof Artifact) return true;
			return false;
		}

		@Override
		public void onSelect(Item item) {
			if (item != null && item != curItem) {
				((EvilSword) curItem).absorb(item);
			}
		}
	};

	private static final String ABSORBS = "absorbs";
	private static final String SCROLL_UPGRADES = "scroll_upgrades";
	private static final String REMOVE_CURSE_SCROLLS = "remove_curse_scrolls";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(ABSORBS, absorbs);
		bundle.put(SCROLL_UPGRADES, scrollUpgrades);
		bundle.put(REMOVE_CURSE_SCROLLS, removeCurseScrolls);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		absorbs = bundle.getInt(ABSORBS);
		scrollUpgrades = bundle.getInt(SCROLL_UPGRADES);
		removeCurseScrolls = bundle.getInt(REMOVE_CURSE_SCROLLS);
		//저주는 옛 세이브에 뭐가 들어 있든 풀 수 없음
		cursed = cursedKnown = true;
		tier = tierForLevel(level());
	}
}
