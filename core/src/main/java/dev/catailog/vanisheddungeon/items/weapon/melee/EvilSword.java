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
import dev.catailog.vanisheddungeon.actors.hero.Belongings;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.bags.Bag;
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

	private static final int BASE_STR = 10;

	private int absorbs = 0;

	private int scrollUpgrades = 0;

	{
		image = ItemSpriteSheet.EVIL_SWORD;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 1.1f;

		tier = 1;

		cursed = cursedKnown = true;
		permanentCurse = true;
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
		return t + lvl;
	}

	@Override
	public int max(int lvl) {
		int t = tierForLevel(lvl);
		return 5*(t+1) + lvl*(t+1);
	}

	@Override
	public int STRReq(int lvl) {
		return BASE_STR + 2*absorbs - level() - scrollUpgrades;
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
			damage = Math.round(damage * hexbladePercentDamageMultiplier(hero));
		}
		return damage;
	}

	private int hexbladeFlatDamageBonus(Hero hero){
		int bonus = 0;

		if (hero.hasTalent(Talent.CURSE_SPREAD)){
			bonus += equippedCursedItems(hero, false) * hero.pointsInTalent(Talent.CURSE_SPREAD);
		}

		return bonus;
	}

	private float hexbladePercentDamageMultiplier(Hero hero){
		float bonusPercent = 0f;

		return 1f + bonusPercent;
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
	public boolean isUpgradable() {
		return level() < MAX_LEVEL;
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		if (level() < MAX_LEVEL) actions.add(AC_ABSORB);
		return actions;
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);

		if (action.equals(AC_ABSORB)) {
			if (level() >= MAX_LEVEL) {
				GLog.w(Messages.get(this, "absorb_maxed"));
				return;
			}
			curItem = this;
			GameScene.selectItem(weaponSelector);
		}
	}

	private void absorb(MeleeWeapon fed) {
		if (level() >= MAX_LEVEL) {
			GLog.w(Messages.get(this, "absorb_maxed"));
			return;
		}
		if (fed.tier < nextAbsorbTier()) {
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
		String base = super.statsInfo();
		String tierLine = level() < MAX_LEVEL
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
			return item instanceof MeleeWeapon && item != curItem;
		}

		@Override
		public void onSelect(Item item) {
			if (item instanceof MeleeWeapon && item != curItem) {
				((EvilSword) curItem).absorb((MeleeWeapon) item);
			}
		}
	};

	private static final String ABSORBS = "absorbs";
	private static final String SCROLL_UPGRADES = "scroll_upgrades";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(ABSORBS, absorbs);
		bundle.put(SCROLL_UPGRADES, scrollUpgrades);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		absorbs = bundle.getInt(ABSORBS);
		scrollUpgrades = bundle.getInt(SCROLL_UPGRADES);
		cursed = cursedKnown = true;
		tier = tierForLevel(level());
	}
}
