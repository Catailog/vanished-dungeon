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
import dev.catailog.vanisheddungeon.SPDSettings;
import dev.catailog.vanisheddungeon.TestMode;
import dev.catailog.vanisheddungeon.actors.hero.abilities.ArmorAbility;
import dev.catailog.vanisheddungeon.actors.hero.abilities.cleric.AscendedForm;
import dev.catailog.vanisheddungeon.actors.hero.abilities.cleric.PowerOfMany;
import dev.catailog.vanisheddungeon.actors.hero.abilities.cleric.Trinity;
import dev.catailog.vanisheddungeon.actors.hero.abilities.duelist.Challenge;
import dev.catailog.vanisheddungeon.actors.hero.abilities.duelist.ElementalStrike;
import dev.catailog.vanisheddungeon.actors.hero.abilities.duelist.Feint;
import dev.catailog.vanisheddungeon.actors.hero.abilities.huntress.NaturesPower;
import dev.catailog.vanisheddungeon.actors.hero.abilities.huntress.SpectralBlades;
import dev.catailog.vanisheddungeon.actors.hero.abilities.huntress.SpiritHawk;
import dev.catailog.vanisheddungeon.actors.hero.abilities.mage.ElementalBlast;
import dev.catailog.vanisheddungeon.actors.hero.abilities.mage.WarpBeacon;
import dev.catailog.vanisheddungeon.actors.hero.abilities.mage.WildMagic;
import dev.catailog.vanisheddungeon.items.BrokenSeal;
import dev.catailog.vanisheddungeon.items.ClassTool;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.Waterskin;
import dev.catailog.vanisheddungeon.items.armor.ClothArmor;
import dev.catailog.vanisheddungeon.items.artifacts.BookOfTheDead;
import dev.catailog.vanisheddungeon.items.artifacts.CloakOfShadows;
import dev.catailog.vanisheddungeon.items.artifacts.HolyTome;
import dev.catailog.vanisheddungeon.items.bags.VelvetPouch;
import dev.catailog.vanisheddungeon.items.food.Food;
import dev.catailog.vanisheddungeon.items.potions.PotionOfHealing;
import dev.catailog.vanisheddungeon.items.potions.PotionOfLiquidFlame;
import dev.catailog.vanisheddungeon.items.potions.PotionOfMindVision;
import dev.catailog.vanisheddungeon.items.potions.PotionOfPurity;
import dev.catailog.vanisheddungeon.items.potions.PotionOfStrength;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfIdentify;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfLullaby;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfMagicMapping;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfTerror;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfMirrorImage;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfRage;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfRemoveCurse;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfUpgrade;
import dev.catailog.vanisheddungeon.items.wands.WandOfMagicMissile;
import dev.catailog.vanisheddungeon.items.weapon.SpiritBow;
import dev.catailog.vanisheddungeon.items.weapon.melee.Cudgel;
import dev.catailog.vanisheddungeon.items.weapon.melee.Dagger;
import dev.catailog.vanisheddungeon.items.weapon.melee.EvilSword;
import dev.catailog.vanisheddungeon.items.weapon.melee.Gloves;
import dev.catailog.vanisheddungeon.items.weapon.melee.MagesStaff;
import dev.catailog.vanisheddungeon.items.weapon.melee.Rapier;
import dev.catailog.vanisheddungeon.items.weapon.melee.WornShortsword;
import dev.catailog.vanisheddungeon.items.weapon.missiles.ThrowingKnife;
import dev.catailog.vanisheddungeon.items.weapon.missiles.ThrowingSpike;
import dev.catailog.vanisheddungeon.items.weapon.missiles.ThrowingStone;
import dev.catailog.vanisheddungeon.journal.Catalog;
import dev.catailog.vanisheddungeon.messages.Messages;

public enum HeroClass {

	WARRIOR( HeroSubClass.HIGH_KNIGHT, HeroSubClass.SEAL_KNIGHT ),
	MAGE( HeroSubClass.BATTLEMAGE, HeroSubClass.WARLOCK ),
	ROGUE( HeroSubClass.NIGHTWALKER, HeroSubClass.CUTTHROAT ),
	HUNTRESS( HeroSubClass.SNIPER, HeroSubClass.WARDEN ),
	DUELIST( HeroSubClass.CHAMPION, HeroSubClass.MONK ),
	CLERIC( HeroSubClass.PRIEST, HeroSubClass.PALADIN ),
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

			case MAGE:
				initMage( hero );
				break;

			case ROGUE:
				initRogue( hero );
				break;

			case HUNTRESS:
				initHuntress( hero );
				break;

			case DUELIST:
				initDuelist( hero );
				break;

			case CLERIC:
				initCleric( hero );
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

		if (SPDSettings.quickslotWaterskin()) {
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
			case MAGE:
				return Badges.Badge.MASTERY_MAGE;
			case ROGUE:
				return Badges.Badge.MASTERY_ROGUE;
			case HUNTRESS:
				return Badges.Badge.MASTERY_HUNTRESS;
			case DUELIST:
				return Badges.Badge.MASTERY_DUELIST;
			case CLERIC:
				return Badges.Badge.MASTERY_CLERIC;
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

	private static void initMage( Hero hero ) {
		MagesStaff staff;

		staff = new MagesStaff(new WandOfMagicMissile());

		(hero.belongings.weapon = staff).identify();
		hero.belongings.weapon.activate(hero);

		Dungeon.quickslot.setSlot(0, staff);

		new ScrollOfUpgrade().identify();
		new PotionOfLiquidFlame().identify();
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

	private static void initHuntress( Hero hero ) {

		(hero.belongings.weapon = new Gloves()).identify();
		SpiritBow bow = new SpiritBow();
		bow.identify().collect();

		Dungeon.quickslot.setSlot(0, bow);

		new PotionOfMindVision().identify();
		new ScrollOfLullaby().identify();
	}

	private static void initDuelist( Hero hero ) {

		(hero.belongings.weapon = new Rapier()).identify();
		hero.belongings.weapon.activate(hero);

		ThrowingSpike spikes = new ThrowingSpike();
		spikes.quantity(2).identify().collect(); //set quantity is 3, but Duelist starts with 2

		Dungeon.quickslot.setSlot(0, hero.belongings.weapon);
		Dungeon.quickslot.setSlot(1, spikes);

		new PotionOfStrength().identify();
		new ScrollOfMirrorImage().identify();
	}

	private static void initCleric( Hero hero ) {

		(hero.belongings.weapon = new Cudgel()).identify();
		hero.belongings.weapon.activate(hero);

		HolyTome tome = new HolyTome();
		(hero.belongings.artifact = tome).identify();
		hero.belongings.artifact.activate( hero );

		Dungeon.quickslot.setSlot(0, tome);

		new PotionOfPurity().identify();
		new ScrollOfRemoveCurse().identify();
	}

	private static void initHexblade( Hero hero ) {

		(hero.belongings.weapon = new EvilSword()).identify();
		hero.belongings.weapon.activate(hero);

		Dungeon.quickslot.setSlot(0, hero.belongings.weapon);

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
		Dungeon.quickslot.setSlot(1, hero.belongings.weapon);

		new ScrollOfTerror().identify();
	}

	private static void initTalentDraftClass( Hero hero ) {

		(hero.belongings.weapon = new WornShortsword()).identify();
		hero.belongings.weapon.activate(hero);

		Dungeon.quickslot.setSlot(0, hero.belongings.weapon);

		ClassTool tool = new ClassTool();
		tool.identify().collect();
		Dungeon.quickslot.setSlot(1, tool);
	}

	public String title() {
		return Messages.get(HeroClass.class, name());
	}

	public boolean hasHeroName() {
		switch (this) {
			case MAGE: case HUNTRESS: case DUELIST: case CLERIC:
				return false;
			default:
				return true;
		}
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

	public HeroSubClass[] subClasses() {
		return subClasses;
	}

	public ArmorAbility[] armorAbilities(){
		switch (this) {
			case MAGE:
				return new ArmorAbility[]{new ElementalBlast(), new WildMagic(), new WarpBeacon()};
			case HUNTRESS:
				return new ArmorAbility[]{new SpectralBlades(), new NaturesPower(), new SpiritHawk()};
			case DUELIST:
				return new ArmorAbility[]{new Challenge(), new ElementalStrike(), new Feint()};
			case CLERIC:
				return new ArmorAbility[]{new AscendedForm(), new Trinity(), new PowerOfMany()};
			case WARRIOR: case ROGUE: case HEXBLADE: case GRAVEKEEPER:
			case GAMBLER:
			default:
				return new ArmorAbility[0];
		}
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
			case MAGE:
				return Assets.Sprites.MAGE;
			case ROGUE:
				return Assets.Sprites.ROGUE;
			case HUNTRESS:
				return Assets.Sprites.HUNTRESS;
			case DUELIST:
				return Assets.Sprites.DUELIST;
			case CLERIC:
				return Assets.Sprites.CLERIC;
			case HEXBLADE:
				return Assets.Sprites.HEXBLADE;
			case GRAVEKEEPER:
				return Assets.Sprites.GRAVEKEEPER;
			case GAMBLER:
				return Assets.Sprites.GAMBLER;
		}
	}

	public String splashArt(){
		switch (this) {
			case WARRIOR: default:
				return Assets.Splashes.WARRIOR;
			case ROGUE:
				return Assets.Splashes.ROGUE;
			case MAGE:
			case HUNTRESS:
			case DUELIST:
			case CLERIC:
				return null;
			case HEXBLADE:
				return null;
			case GRAVEKEEPER:
				return null;
			case GAMBLER:
				return null;
		}
	}
	
	public boolean isPlayable(){
		switch (this){
			case WARRIOR: case ROGUE: case HEXBLADE: case GRAVEKEEPER: case GAMBLER:
				return true;
			default:
				return false;
		}
	}

	public boolean isRetired(){
		switch (this){
			case MAGE: case HUNTRESS: case DUELIST: case CLERIC:
				return true;
			default:
				return false;
		}
	}

	//이 영웅을 해금하는 배지. 처음부터 열려 있거나 아직 해금 불가면 null.
	//다른 영웅을 해금 가능하게 하려면 여기와 isPlayable()에 추가
	public Badges.Badge unlockBadge(){
		switch (this){
			case ROGUE:
				return Badges.Badge.HERO_UNLOCK_ROGUE;
			case HEXBLADE:
				return Badges.Badge.HERO_UNLOCK_HEXBLADE;
			case GRAVEKEEPER:
				return Badges.Badge.HERO_UNLOCK_GRAVEKEEPER;
			case GAMBLER:
				return Badges.Badge.HERO_UNLOCK_GAMBLER;
			default:
				return null;
		}
	}

	public boolean isUnlocked(){
		Boolean forced = TestMode.heroUnlocked( this );
		if (forced != null) return forced;

		if (!isPlayable()) return false;

		Badges.Badge badge = unlockBadge();
		return badge == null || Badges.isUnlocked( badge );
	}

	public boolean isListed(){
		return isPlayable() || isUnlocked();
	}

	public String unlockMsg() {
		return shortDesc() + "\n\n" + Messages.get(HeroClass.class, name()+"_unlock");
	}

}
