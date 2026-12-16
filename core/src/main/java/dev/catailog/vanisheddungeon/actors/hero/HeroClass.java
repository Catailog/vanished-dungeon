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

package dev.catailog.vanisheddungeon.actors.hero;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Badges;
import dev.catailog.vanisheddungeon.Challenges;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.QuickSlot;
import dev.catailog.vanisheddungeon.VDSettings;
import dev.catailog.vanisheddungeon.TestMode;
import dev.catailog.vanisheddungeon.actors.hero.abilities.ArmorAbility;
import dev.catailog.vanisheddungeon.items.BrokenSeal;
import dev.catailog.vanisheddungeon.items.ClassTool;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.Waterskin;
import dev.catailog.vanisheddungeon.items.armor.ClothArmor;
import dev.catailog.vanisheddungeon.items.artifacts.BookOfTheDead;
import dev.catailog.vanisheddungeon.items.artifacts.CloakOfShadows;
import dev.catailog.vanisheddungeon.items.bags.VelvetPouch;
import dev.catailog.vanisheddungeon.items.food.Food;
import dev.catailog.vanisheddungeon.items.potions.PotionOfHealing;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfIdentify;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfMagicMapping;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfTerror;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfRage;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfRemoveCurse;
import dev.catailog.vanisheddungeon.items.weapon.melee.Dagger;
import dev.catailog.vanisheddungeon.items.weapon.melee.EvilSword;
import dev.catailog.vanisheddungeon.items.weapon.melee.WornShortsword;
import dev.catailog.vanisheddungeon.items.weapon.missiles.ThrowingKnife;
import dev.catailog.vanisheddungeon.items.weapon.missiles.ThrowingStone;
import dev.catailog.vanisheddungeon.journal.Catalog;
import dev.catailog.vanisheddungeon.messages.Messages;

public enum HeroClass {

	WARRIOR( HeroSubClass.HIGH_KNIGHT, HeroSubClass.SEAL_KNIGHT ),
	ROGUE( HeroSubClass.NIGHTWALKER, HeroSubClass.CUTTHROAT ),
	HEXBLADE( HeroSubClass.EXECUTIONER, HeroSubClass.ERODED ),
	GRAVEKEEPER( HeroSubClass.THRALLMASTER, HeroSubClass.MEDIUM ),
	GAMBLER( HeroSubClass.HIGH_ROLLER, HeroSubClass.CARD_SHARP );

	private HeroSubClass[] subClasses;

	HeroClass( HeroSubClass...subClasses ) {
		this.subClasses = subClasses;
	}

	public void initHero( Hero hero ) {

		hero.heroClass = this;
		Talent.initClassTalents(hero);

		Item i = new ClothArmor().identify();
		if (!Challenges.isItemBlocked(i)) hero.belongings.armor = (ClothArmor)i;

		i = new Food();
		if (!Challenges.isItemBlocked(i)) i.collect();

		new VelvetPouch().collect();
		Dungeon.LimitedDrops.VELVET_POUCH.drop();

		Waterskin waterskin = new Waterskin();
		waterskin.collect();

		new ScrollOfIdentify().identify();
		new PotionOfHealing().identify();

		switch (this) {
			case WARRIOR:
				initWarrior( hero );
				break;

			case ROGUE:
				initRogue( hero );
				break;

			case HEXBLADE:
				initHexblade( hero );
				break;

			case GRAVEKEEPER:
				initGravekeeper( hero );
				break;

			case GAMBLER:
				initTalentDraftClass( hero );
				break;
		}

		if (VDSettings.quickslotWaterskin()) {
			for (int s = 0; s < QuickSlot.SIZE; s++) {
				if (Dungeon.quickslot.getItem(s) == null) {
					Dungeon.quickslot.setSlot(s, waterskin);
					break;
				}
			}
		}

	}

	public Badges.Badge masteryBadge() {
		switch (this) {
			case WARRIOR:
				return Badges.Badge.MASTERY_WARRIOR;
			case ROGUE:
				return Badges.Badge.MASTERY_ROGUE;
			case HEXBLADE:
				return Badges.Badge.MASTERY_HEXBLADE;
			case GRAVEKEEPER:
				return Badges.Badge.MASTERY_GRAVEKEEPER;
			case GAMBLER:
				return Badges.Badge.MASTERY_GAMBLER;
		}
		return null;
	}

	private static void initWarrior( Hero hero ) {
		(hero.belongings.weapon = new WornShortsword()).identify();
		ThrowingStone stones = new ThrowingStone();
		stones.identify().collect();

		Dungeon.quickslot.setSlot(0, stones);

		if (hero.belongings.armor != null){
			hero.belongings.armor.affixSeal(new BrokenSeal());
			Catalog.setSeen(BrokenSeal.class); //as it's not added to the inventory
		}

		new ScrollOfRage().identify();
	}

	private static void initRogue( Hero hero ) {
		(hero.belongings.weapon = new Dagger()).identify();

		CloakOfShadows cloak = new CloakOfShadows();
		(hero.belongings.artifact = cloak).identify();
		hero.belongings.artifact.activate( hero );

		ThrowingKnife knives = new ThrowingKnife();
		knives.identify().collect();

		Dungeon.quickslot.setSlot(0, cloak);
		Dungeon.quickslot.setSlot(1, knives);

		new ScrollOfMagicMapping().identify();
	}

	private static void initHexblade( Hero hero ) {

		(hero.belongings.weapon = new EvilSword()).identify();
		hero.belongings.weapon.activate(hero);

		WornShortsword shortsword = new WornShortsword();
		shortsword.identify().collect();

		new ScrollOfRemoveCurse().identify();
	}

	private static void initGravekeeper( Hero hero ) {

		(hero.belongings.weapon = new WornShortsword()).identify();
		hero.belongings.weapon.activate(hero);

		BookOfTheDead book = new BookOfTheDead();
		(hero.belongings.artifact = book).identify();
		hero.belongings.artifact.activate( hero );

		Dungeon.quickslot.setSlot(0, book);

		new ScrollOfTerror().identify();
	}

	private static void initTalentDraftClass( Hero hero ) {

		(hero.belongings.weapon = new WornShortsword()).identify();
		hero.belongings.weapon.activate(hero);

		ClassTool tool = new ClassTool();
		tool.identify().collect();
		Dungeon.quickslot.setSlot(0, tool);
	}

	public String title() {
		return Messages.get(HeroClass.class, name());
	}

	public String heroName() {
		return Messages.get(HeroClass.class, name()+"_name");
	}

	public String desc(){
		return Messages.get(HeroClass.class, name()+"_desc");
	}

	public String shortDesc(){
		return Messages.get(HeroClass.class, name()+"_desc_short");
	}

	public String look(){
		return Messages.get(HeroClass.class, name()+"_look");
	}

	public HeroSubClass[] subClasses() {
		return subClasses;
	}

	public ArmorAbility[] armorAbilities(){
		return new ArmorAbility[0];
	}

	public HeroMastery[] masteries(){
		switch (this) {
			case WARRIOR:
				return new HeroMastery[]{ HeroMastery.WEAPONMASTER, HeroMastery.FORTRESS,
						HeroMastery.UNBROKEN_SEAL, HeroMastery.SHATTERING_SEAL };
			case ROGUE:
				return new HeroMastery[]{ HeroMastery.SHADE, HeroMastery.VEIL,
						HeroMastery.STILETTO, HeroMastery.GALE };
			case HEXBLADE:
				return new HeroMastery[]{ HeroMastery.CONDEMNER, HeroMastery.JUDGE,
						HeroMastery.FIENDISH_BLADE, HeroMastery.DEVOURER_BLADE };
			case GRAVEKEEPER:
				return new HeroMastery[]{ HeroMastery.LEGION, HeroMastery.ABOMINATION,
						HeroMastery.SPIRIT, HeroMastery.REAPER };
			case GAMBLER:
				return new HeroMastery[]{ HeroMastery.ALL_IN, HeroMastery.FAVORITE,
						HeroMastery.DEALER, HeroMastery.SWINDLER };
			default:
				return new HeroMastery[0];
		}
	}

	public String spritesheet() {
		switch (this) {
			case WARRIOR: default:
				return Assets.Sprites.WARRIOR;
			case ROGUE:
				return Assets.Sprites.ROGUE;
			case HEXBLADE:
				return Assets.Sprites.HEXBLADE;
			case GRAVEKEEPER:
				return Assets.Sprites.GRAVEKEEPER;
			case GAMBLER:
				return Assets.Sprites.GAMBLER;
		}
	}

	//영웅은 처음부터 모두 열려 있다. 테스트 모드에서는 손으로 잠그거나 열 수 있다
	public boolean isUnlocked(){
		Boolean forced = TestMode.heroUnlocked( this );
		return forced == null || forced;
	}

}
