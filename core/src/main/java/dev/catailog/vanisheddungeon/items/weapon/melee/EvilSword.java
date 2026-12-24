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
import dev.catailog.vanisheddungeon.actors.HasAttacker;
import dev.catailog.vanisheddungeon.actors.buffs.Hunger;
import dev.catailog.vanisheddungeon.actors.buffs.RatForm;
import dev.catailog.vanisheddungeon.actors.buffs.WellFed;
import dev.catailog.vanisheddungeon.actors.hero.Belongings;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.HeroMastery;
import dev.catailog.vanisheddungeon.actors.hero.HeroSubClass;
import dev.catailog.vanisheddungeon.actors.hero.HexbladeTalents;
import dev.catailog.vanisheddungeon.actors.hero.ability.ClassAbilities;
import dev.catailog.vanisheddungeon.actors.hero.ability.ClassAbility;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.actors.hero.TalentAnnounce;
import dev.catailog.vanisheddungeon.actors.hero.TalentDamage;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.particles.BlastParticle;
import dev.catailog.vanisheddungeon.items.EquipableItem;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.armor.Armor;
import dev.catailog.vanisheddungeon.items.artifacts.Artifact;
import dev.catailog.vanisheddungeon.items.bags.Bag;
import dev.catailog.vanisheddungeon.items.quest.Pickaxe;
import dev.catailog.vanisheddungeon.items.rings.Ring;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfTransmutation;
import dev.catailog.vanisheddungeon.items.weapon.Weapon;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.utils.GLog;
import dev.catailog.vanisheddungeon.windows.WndBag;
import dev.catailog.vanisheddungeon.windows.WndClassAbilities;
import dev.catailog.vanisheddungeon.windows.WndOptions;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

public class EvilSword extends MeleeWeapon implements HasAttacker {

	@Override
	public Char attacker() {
		return Dungeon.hero;
	}

	public static final String AC_ABSORB = "ABSORB";
	public static final String AC_GRAFT = "GRAFT";
	public static final String AC_WHISPER = "WHISPER";

	public static final int MAX_LEVEL = 15;

	public int maxLevel(){
		return MAX_LEVEL;
	}

	private static final int BASE_STR = 10;

	private static final int MAX_TIER = 5;

	private int absorbs = 0;

	private int scrollUpgrades = 0;

	private int removeCurseScrolls = 0;

	public Enchantment detonationCurse;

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

	//티어마다 강화할 수 있는 한도. 이 강화에 다다르면 승급해야 더 강화됨
	public static int tierForLevel(int lvl){
		if (lvl <= 1)  return 1;
		if (lvl <= 3)  return 2;
		if (lvl <= 6)  return 3;
		if (lvl <= 10) return 4;
		return 5;
	}

	public boolean promotionDue(){
		return tier < MAX_TIER && tierForLevel(level() + 1) > tier;
	}

	public int nextAbsorbTier(){
		return promotionDue() ? tier + 1 : tier;
	}

	private boolean canAbsorb(){
		return promotionDue() || level() < maxLevel();
	}

	//감정하지 않은 장비도 실제 강화 수치로 따짐
	private boolean promotes(Item fed){
		//유물은 종류마다 최고 강화 수치가 달라 화면에 보이는 수치로 바꿈
		int level = fed instanceof Artifact ? ((Artifact) fed).shownLevel(fed.level()) : fed.level();
		return edible(fed) && feedTier(fed) >= nextAbsorbTier() && level >= nextAbsorbTier();
	}

	//근접 무기 말고는 마검의 식탐 랭크만큼 먹을 수 있고, 먹을 수 있으면 승급 재료도 된다
	private static boolean edible(Item item){
		if (Pickaxe.neededHere(item)) return false;
		if (item instanceof MeleeWeapon) return true;
		int rank = Dungeon.hero == null ? 0 : Dungeon.hero.pointsInTalent(Talent.BLADES_GLUTTONY);
		if (rank >= 1 && item instanceof Armor) return true;
		if (rank >= 2 && item instanceof Ring) return true;
		if (rank >= 3 && item instanceof Artifact) return true;
		return false;
	}

	//다음 흡수 안내 글: 식탐을 배웠으면 근접 무기 대신 장비라고 쓴다
	private static String materialKey(String key){
		boolean gear = Dungeon.hero != null && Dungeon.hero.hasTalent(Talent.BLADES_GLUTTONY);
		return gear ? key + "_gear" : key;
	}

	private static int temperingRank(){
		return Dungeon.hero == null ? 0 : Dungeon.hero.pointsInTalent(Talent.BLADE_TEMPERING);
	}

	private int temperedMin(){
		return temperingRank() == 0 ? 0 : removeCurseScrolls;
	}

	private int temperedMax(){
		switch (temperingRank()){
			case 2:  return removeCurseScrolls;
			case 3:  return 2 * removeCurseScrolls;
			default: return 0;
		}
	}

	@Override
	public int min(int lvl) {
		int min = super.min(lvl) + temperedMin();
		return Math.min(min, max(lvl));
	}

	@Override
	public int max(int lvl) {
		int max = super.max(lvl);
		if (Dungeon.hero != null){
			max += 3 * Dungeon.hero.pointsInTalent(Talent.BLADE_ADAPTATION);
		}
		return max + temperedMax();
	}

	//강화와 티어로만 정한 마검 자체의 최소와 최대의 평균. 특성으로 오른 몫은 넣지 않는다
	public float baseAverageDamage(){
		return (super.min(level()) + super.max(level())) / 2f;
	}

	@Override
	public int STRReq(int lvl) {
		int req = BASE_STR + 2*absorbs - level() - scrollUpgrades;
		if (Dungeon.hero != null){
			if (Dungeon.hero.pointsInTalent(Talent.BLADE_ADAPTATION) >= 3) req -= 1;
		}
		return req;
	}

	public static int equippedCursedItems(Hero hero, boolean excludeSelf){
		int count = 0;
		Item[] slots = new Item[]{
				(Item) hero.belongings.weapon(),
				hero.belongings.armor(), hero.belongings.artifact(),
				(Item) hero.belongings.misc(), hero.belongings.ring()
		};
		for (Item item : slots){
			if (item == null || !carriesCurse(item)) continue;
			if (excludeSelf && item instanceof EvilSword) continue;
			count++;
		}
		return count;
	}

	//강화하면 벗을 수 있게 되어도 저주 효과는 남을 수 있음
	private static boolean carriesCurse(Item item) {
		return item.cursed
				|| item instanceof Weapon && ((Weapon) item).hasCurseEnchant()
				|| item instanceof Armor && ((Armor) item).hasCurseGlyph();
	}

	//마검으로 친 타격에 붙는 사검사 특성 보너스. 다른 특성들과 함께 특성 합에 더함:
	//고정값은 검의 굴림에 더하고 퍼센트값은 곱함. 고정 보너스는 소수일 수 있으며
	//타격 피해를 마지막에 한 번 반올림할 때까지 소수로 유지
	public static void damageBonus(Hero hero, Char enemy, TalentDamage bonus){
		if (hero.belongings.attackingWeapon() instanceof EvilSword){
			bonus.addFlat(hexbladeFlatDamageBonus(hero));
			bonus.add(hexbladePercentBonus(hero, enemy));
		}
	}

	private static float hexbladeFlatDamageBonus(Hero hero){
		float bonus = 0f;

		if (hero.hasTalent(Talent.CURSE_SPREAD)){
			bonus += curseSpreadBonus(hero);
		}

		return bonus;
	}

	public static int curseSpreadBonus(Hero hero){
		return equippedCursedItems(hero, true) * hero.pointsInTalent(Talent.CURSE_SPREAD);
	}

	private static float hexbladePercentBonus(Hero hero, Char target){
		float bonusPercent = 0f;

		bonusPercent += HexbladeTalents.maliceAbsorptionBonus(hero);
		bonusPercent += quenchingBonus(hero);
		bonusPercent += soulHarvestBonus(hero);

		if (hero.hasTalent(Talent.BLOOD_SCENT)){
			if (target != null){
				int thresholdPercent;
				float bonus;
				switch (hero.pointsInTalent(Talent.BLOOD_SCENT)){
					case 2:
						thresholdPercent = 40; bonus = 0.15f;
						break;
					case 3:
						thresholdPercent = 40; bonus = 0.2f;
						break;
					case 4:
						thresholdPercent = 50; bonus = 0.25f;
						break;
					default:
						thresholdPercent = 30; bonus = 0.1f;
						break;
				}
				if (target.HP * 100 <= target.HT * thresholdPercent){
					bonusPercent += bonus;
				}
			}
		}

		return bonusPercent;
	}

	public static float quenchingBonus(Hero hero){
		Talent.QuenchingStacks quenching = hero.buff(Talent.QuenchingStacks.class);
		int rank = hero.pointsInTalent(Talent.QUENCHING);
		return quenching == null ? 0f : Math.min((quenching.stacks / 2) * 0.0015f * rank, 0.075f * rank);
	}

	public static float soulHarvestBonus(Hero hero){
		Talent.SoulHarvestStacks harvest = hero.buff(Talent.SoulHarvestStacks.class);
		int rank = hero.pointsInTalent(Talent.SOUL_HARVEST);
		return harvest == null ? 0f : Math.min((harvest.stacks / 4) * 0.001f * rank, 0.05f * rank);
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		damage = super.proc(attacker, defender, damage);

		if (attacker instanceof Hero && defender.isAlive() && !RatForm.isRat(attacker)){
			Hero hero = (Hero) attacker;
			if (hero.hasTalent(Talent.CURSE_DETONATION)){
				if (detonationCurse == null){
					detonationCurse = rollDetonationCurse();
					return damage;
				}
				detonationCurse.justProcced = false;
				damage = detonationCurse.changeDamage(this, attacker, defender, damage);
				damage = detonationCurse.proc(this, attacker, defender, damage);
				if (detonationCurse.justProcced){
					HexbladeTalents.onCurseProc(hero);
					TalentAnnounce.show(hero, Talent.CURSE_DETONATION);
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
					detonationCurse = rollDetonationCurse();
					GLog.w(Messages.get(this, "curse_detonation_proc"));
				}
			}
		}

		return damage;
	}

	//저주 폭발의 저주는 흡수한 저주(enchantment)와 따로 발동하고 따로 바뀐다.
	//옮기기와 흡수는 이 저주를 건드리지 않는다. 두 저주가 같은 종류가 되지 않고 방금 터진 저주가 또 나오지 않게 고른다
	@SuppressWarnings("unchecked")
	private Enchantment rollDetonationCurse(){
		ArrayList<Class<? extends Enchantment>> skipped = new ArrayList<>();
		if (hasCurseEnchant()) skipped.add(enchantment.getClass());
		if (detonationCurse != null) skipped.add(detonationCurse.getClass());
		return Enchantment.randomCurse(skipped.toArray(new Class[0]));
	}

	@Override
	public String info() {
		String info = super.info();
		if (detonationCurse != null && Dungeon.hero != null && Dungeon.hero.hasTalent(Talent.CURSE_DETONATION)){
			info += "\n\n" + Messages.get(this, "detonation_curse", detonationCurse.name()) + " " + detonationCurse.desc();
		}
		return info;
	}

	//weapon()이 이 값을 물으므로 isEquipped() 대신 필드로 직접 비교한다
	@Override
	public boolean keptThroughLostInventory() {
		return super.keptThroughLostInventory() || (Dungeon.hero != null && Dungeon.hero.belongings.weapon == this);
	}

	public int upgradedSTRReq() {
		return STRReq() - 1;
	}

	//강화의 주문서는 강화 수치 대신 힘 요구량만 줄임
	@Override
	public Item upgrade(boolean enchant) {
		scrollUpgrades++;
		updateQuickslot();
		return this;
	}

	//든 마검은 떨어뜨리거나 던지거나 벗지 못하고, 흡수와 저주 옮기기도 기술 창 안에서 한다
	@Override
	public String defaultAction() {
		return Dungeon.hero != null && isEquipped(Dungeon.hero) ? AC_WHISPER : super.defaultAction();
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		if (!isEquipped(hero)) return super.actions(hero);
		ArrayList<String> actions = new ArrayList<>();
		actions.add(AC_WHISPER);
		return actions;
	}

	public boolean canAbsorbNow() {
		return canAbsorb();
	}

	public boolean canGraftNow(Hero hero) {
		return canGraft(hero);
	}

	public boolean graftLearned(Hero hero) {
		return hero.hasTalent(Talent.CURSE_GRAFT);
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);

		if (action.equals(AC_WHISPER)) {
			ArrayList<ClassAbility> abilities = ClassAbilities.of(hero);
			if (!RatForm.blocksItems(hero)) {
				GameScene.show(new WndClassAbilities(this, hero, abilities, false));
			}

		} else if (action.equals(AC_ABSORB)) {
			if (!canAbsorb()) {
				GLog.w(Messages.get(this, "absorb_maxed"));
				return;
			}
			curItem = this;
			GameScene.selectItem(weaponSelector);

		} else if (action.equals(AC_GRAFT) && canGraft(hero)) {
			curItem = this;
			GameScene.selectItem(graftSelector);
		}
	}

	//착용한 장비는 가방에 없어서 흡수해도 사라지지 않음
	private static boolean inBackpack(Item item) {
		return Dungeon.hero.belongings.backpack.contains(item);
	}

	private static int feedTier(Item fed){
		if (fed instanceof MeleeWeapon) return ((MeleeWeapon) fed).tier;
		if (fed instanceof Armor) return ((Armor) fed).tier;
		if (fed instanceof Ring) return 3;
		if (fed instanceof Artifact) return 5;
		return 0;
	}

	private void feed(Item fed) {
		boolean promotion = promotionDue();
		if (!canAbsorb()) {
			GLog.w(Messages.get(this, "absorb_maxed"));
		} else if (!inBackpack(fed)) {
			GLog.w(Messages.get(this, "absorb_worn"));
		} else if (promotion && !promotes(fed)) {
			GLog.w(Messages.get(this, materialKey("promote_low"), nextAbsorbTier()));
		} else if (!promotion && feedTier(fed) < nextAbsorbTier()) {
			GLog.w(Messages.get(this, materialKey("absorb_low_tier"), nextAbsorbTier()));

		//저주 여부를 모르는 장비도 물어야, 묻는 것만으로 저주가 드러나지 않음
		} else if (hasCurseEnchant() && (!fed.cursedKnown || carriesCurse(fed))) {
			confirm("absorb_replace", fed.name(), () -> absorb(fed));
		} else {
			absorb(fed);
		}
	}

	private void confirm(String key, String itemName, Runnable onYes) {
		GameScene.show(new WndOptions(new ItemSprite(this),
				Messages.titleCase(name()),
				Messages.get(EvilSword.class, key, itemName, enchantment.name()),
				Messages.get(EvilSword.class, "confirm_yes"),
				Messages.get(EvilSword.class, "confirm_no")) {
			@Override
			protected void onSelect(int index) {
				if (index == 0) onYes.run();
			}
		});
	}

	private void takeCurse(Item fed) {
		if (!carriesCurse(fed)) return;
		boolean sameKind = fed instanceof Weapon && ((Weapon) fed).hasCurseEnchant();
		enchant(sameKind ? ((Weapon) fed).enchantment : Enchantment.randomCurse());
		if (detonationCurse != null && detonationCurse.getClass() == enchantment.getClass()){
			detonationCurse = rollDetonationCurse();
		}
		GLog.i(Messages.get(this, "curse_taken", enchantment.name()));
	}

	private boolean canGraft(Hero hero) {
		return hero.hasTalent(Talent.CURSE_GRAFT) && hasCurseEnchant();
	}

	private static boolean graftable(Item item) {
		if (item instanceof EvilSword) return false;
		if (item instanceof Weapon) return item.isUpgradable();
		if (item instanceof Armor) return true;
		return (item instanceof Ring || item instanceof Artifact)
				&& Dungeon.hero.pointsInTalent(Talent.CURSE_GRAFT) >= 2
				&& !(item.cursedKnown && item.cursed);
	}

	private void chooseGraft(Item target) {
		boolean replaces = target instanceof Weapon && ((Weapon) target).enchantKnown()
				|| target instanceof Armor && ((Armor) target).glyph != null
					&& (target.cursedKnown || !((Armor) target).hasCurseGlyph());
		if (replaces) confirm("graft_replace", target.name(), () -> graft(target));
		else          graft(target);
	}

	private void graft(Item target) {
		target.cursed = true;
		target.revealCurse();
		if (target instanceof Weapon) {
			((Weapon) target).enchant(enchantment);
		} else if (target instanceof Armor) {
			((Armor) target).inscribe(Armor.Glyph.randomCurse());
		}
		enchant(null);

		Hero hero = Dungeon.hero;
		hero.updateHT(false); //완력의 반지처럼 저주에 따라 최대 체력이 바뀌는 장비
		EquipableItem.equipCursed(hero);
		hero.sprite.operate(hero.pos);
		GLog.i(Messages.get(this, "graft_done", target.name()));
		updateQuickslot();
		hero.spendAndNext(Actor.TICK);
	}

	private void absorb(Item fed) {
		boolean promotion = promotionDue();
		String fedName = fed.name();
		fed.detach(Dungeon.hero.belongings.backpack);
		ScrollOfTransmutation.releaseContents(fed);

		if (promotion) {
			tier++;
		} else {
			absorbs++;
			level(level() + 1);
		}

		Dungeon.hero.sprite.operate(Dungeon.hero.pos);
		Sample.INSTANCE.play(Assets.Sounds.UNLOCK);
		GLog.p(promotion ? Messages.get(this, "promote_done", fedName, tier) : Messages.get(this, "absorb_done", fedName));

		takeCurse(fed);

		//한 몸은 강화 수치에 따라 최대 체력을 올린다
		Dungeon.hero.updateHT(true);
		updateQuickslot();
		Dungeon.hero.spendAndNext(Actor.TICK);
	}

	//다음 흡수 조건. 마검 설명과 흡수 주문 설명이 함께 쓴다
	public String absorbInfo() {
		if (promotionDue())     return Messages.get(this, materialKey("req_promote"), nextAbsorbTier());
		else if (canAbsorb())   return Messages.get(this, materialKey("req_tier"), nextAbsorbTier());
		else                    return Messages.get(this, "req_tier_max");
	}

	//흡수 안내는 목록 위의 문장이고 더 흡수할 수 없으면 뺀다. 주문서로 오른 피해는 마검 단련 특성 설명이 말하므로 여기는 읽은 수만 보인다
	@Override
	public String statsInfo() {
		String info = (canAbsorb() ? Messages.get(this, "absorb_effect") + "\n" : "") + absorbInfo()
				+ "\n" + Messages.get(this, "stats_desc", scrollUpgrades);
		if (temperingRank() > 0) {
			info += "\n" + Messages.get(this, "remove_curse_desc", removeCurseScrolls);
		}

		String auto = autoPropsDesc();
		return auto.isEmpty() ? info : auto + "\n" + info;
	}

	private static final ItemSprite.Glowing RED = new ItemSprite.Glowing( 0xBB1111 );
	private static final ItemSprite.Glowing PURPLE = new ItemSprite.Glowing( 0x8811CC );

	@Override
	public ItemSprite.Glowing glowing() {
		Hero hero = Dungeon.hero;
		return hero != null && (hero.subClass == HeroSubClass.ERODED || fiendish()) ? PURPLE : RED;
	}

	//흉검으로 각성 심화하면 마검은 보라색 칼날의 흉검이 된다
	protected boolean fiendish(){
		return Dungeon.hero != null && Dungeon.hero.mastery == HeroMastery.FIENDISH_BLADE;
	}

	//도감에 흉검 칸을 따로 두기 위한 것이다. 게임 안에서 만들어지지 않고, 흉검은 늘 마검이 모습을 바꾼 것이다
	public static class Fiendish extends EvilSword {
		@Override
		protected boolean fiendish(){
			return true;
		}
	}

	@Override
	public int image() {
		return fiendish() ? ItemSpriteSheet.FIENDISH_SWORD : super.image();
	}

	@Override
	public String name() {
		if (!fiendish()) return super.name();
		String name = Messages.get(this, "name_fiendish");
		return enchantKnown() ? enchantment.name(name) : name;
	}

	protected static WndBag.ItemSelector weaponSelector = new WndBag.ItemSelector() {

		@Override
		public String textPrompt() {
			EvilSword sword = (EvilSword) curItem;
			return sword.promotionDue()
					? Messages.get(EvilSword.class, materialKey("promote_prompt"), sword.nextAbsorbTier())
					: Messages.get(EvilSword.class, materialKey("absorb_prompt"), sword.level() + 1, sword.nextAbsorbTier());
		}

		@Override
		public Class<? extends Bag> preferredBag() {
			return Belongings.Backpack.class;
		}

		@Override
		public boolean itemSelectable(Item item) {
			return item != curItem && inBackpack(item) && edible(item);
		}

		@Override
		public void onSelect(Item item) {
			if (item != null && item != curItem) {
				((EvilSword) curItem).feed(item);
			}
		}
	};

	protected static WndBag.ItemSelector graftSelector = new WndBag.ItemSelector() {

		@Override
		public String textPrompt() {
			return Messages.get(EvilSword.class, "graft_prompt");
		}

		@Override
		public Class<? extends Bag> preferredBag() {
			return Belongings.Backpack.class;
		}

		@Override
		public boolean itemSelectable(Item item) {
			return graftable(item);
		}

		@Override
		public void onSelect(Item item) {
			if (item != null) ((EvilSword) curItem).chooseGraft(item);
		}
	};

	//먹이지 않고 가지고 시작하는 강화 수치
	protected int startLevel() {
		return 0;
	}

	private static final String TIER = "tier";
	private static final String ABSORBS = "absorbs";
	private static final String SCROLL_UPGRADES = "scroll_upgrades";
	private static final String REMOVE_CURSE_SCROLLS = "remove_curse_scrolls";
	private static final String DETONATION_CURSE = "detonation_curse";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(TIER, tier);
		bundle.put(DETONATION_CURSE, detonationCurse);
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
		detonationCurse = (Enchantment) bundle.get(DETONATION_CURSE);
		//저주는 옛 세이브에 뭐가 들어 있든 풀 수 없고, 어떤 저주인지도 늘 보여야 함
		cursed = cursedKnown = true;
		curseTypeHidden = false;
		//Item은 저장된 수치만큼 upgrade()를 불러 수치를 되살리는데, 마검의 upgrade()는 수치를 올리지 않는다.
		//수치는 무기를 먹일 때만 오르므로 먹인 횟수로 맞춘다. 이 때문에 수치를 잃고 저장된 세이브도 되살아난다
		level(startLevel() + absorbs);
		//저주가 깃든 마검에 쓴 마법 융합이 강화 수치를 올리던 세이브: 더 오른 만큼 힘 요구량을 줄여 되살림
		scrollUpgrades += Math.max(0, bundle.getInt(LEVEL) - trueLevel());
		//티어를 따로 저장하지 않던 세이브는 강화 수치에 따라 티어가 정해져 있었음
		tier = bundle.contains(TIER) ? bundle.getInt(TIER) : tierForLevel(level());
		tier = Math.max(1, Math.min(MAX_TIER, tier));
	}
}
