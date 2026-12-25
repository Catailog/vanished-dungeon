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

package dev.catailog.vanisheddungeon.items.weapon.missiles;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.PinCushion;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.RogueTalents;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.actors.hero.TalentAnnounce;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.quest.vault.VaultBossElemental;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.bags.Bag;
import dev.catailog.vanisheddungeon.items.bags.MagicalHolster;
import dev.catailog.vanisheddungeon.items.rings.RingOfSharpshooting;
import dev.catailog.vanisheddungeon.items.trinkets.ParchmentScrap;
import dev.catailog.vanisheddungeon.items.trinkets.DoubleSidedAce;
import dev.catailog.vanisheddungeon.items.trinkets.ShardOfOblivion;
import dev.catailog.vanisheddungeon.items.weapon.Weapon;
import dev.catailog.vanisheddungeon.items.weapon.curses.Explosive;
import dev.catailog.vanisheddungeon.items.weapon.enchantments.Crystal;
import dev.catailog.vanisheddungeon.items.weapon.enchantments.Projecting;
import dev.catailog.vanisheddungeon.items.weapon.missiles.darts.Dart;
import dev.catailog.vanisheddungeon.levels.ColosseumLevel;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.sprites.MissileSprite;
import dev.catailog.vanisheddungeon.ui.InventoryPane;
import dev.catailog.vanisheddungeon.ui.QuickSlotButton;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.utils.Callback;
import dev.catailog.vanisheddungeon.windows.WndOptions;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HashMap;

abstract public class MissileWeapon extends Weapon {

	{
		stackable = true;
		quantity = defaultQuantity();
		
		bones = true;

		defaultAction = AC_THROW;
		usesTargeting = true;
	}

	//TODO maybe make this like actor IDs, instead of random? collisions unlikely, but it's messy
	public long setID = new SecureRandom().nextLong();

	//whether or not this instance of the item exists purely to trigger its effect. i.e. no dropping
	public boolean spawnedForEffect = false;
	
	protected boolean sticky = true;
	
	public static final float MAX_DURABILITY = 100;
	protected float durability = MAX_DURABILITY;
	protected float baseUses = 8;
	
	public boolean holster;
	
	//used to reduce durability from the source weapon stack, rather than the one being thrown.
	public MissileWeapon parent;

	//영웅이 던진 뒤 아직 줍지 않은 것. 영웅이 걸어서 그 칸에 들어서면 자동으로 줍는다
	public boolean thrownByHero = false;
	
	public int tier;

	private static final Class<?>[] ROGUE_PROFICIENT = {
			ThrowingKnife.class,
			Shuriken.class,
			Kunai.class,
			ThrowingSickle.class,
			OniRing.class
	};

	public boolean isRogueProficient(){
		for (Class<?> cls : ROGUE_PROFICIENT){
			if (cls == getClass()) return true;
		}
		return false;
	}

	private static final float[] SURPRISE_DAMAGE_FLOOR = { 0.75f, 0.675f, 0.6f, 0.525f, 0.45f };

	protected int usesToID(){
		return 10; //half of a melee weapon
	}
	
	@Override
	public int min() {
		if (Dungeon.hero != null){
			return Math.max(0, min(buffedLvl() + RingOfSharpshooting.levelDamageBonus(Dungeon.hero)));
		} else {
			return Math.max(0 , min( buffedLvl() ));
		}
	}
	
	@Override
	public int min(int lvl) {
		return  2 * tier +                      //base
				lvl;                            //level scaling
	}
	
	@Override
	public int max() {
		if (Dungeon.hero != null){
			return Math.max(0, max( buffedLvl() + RingOfSharpshooting.levelDamageBonus(Dungeon.hero) ));
		} else {
			return Math.max(0 , max( buffedLvl() ));
		}
	}
	
	@Override
	public int max(int lvl) {
		return  5 * tier +                      //base
				tier*lvl;                       //level scaling
	}
	
	public int STRReq(int lvl){
		int req = STRReq(tier, lvl) - 1; //1 less str than normal for their tier
		if (masteryPotionBonus){
			req -= 2;
		}
		return req;
	}

	//수정 마법 부여가 붙은 것은 부서지지 않고, 내구도 대신 마법 부여가 닳는다. 한 번 쓰고 벗겨지는 특수 다트는 예외다
	public boolean wearsCrystal(){
		return enchantment instanceof Crystal && !(this instanceof Dart);
	}

	//맞힐 때마다 닳는 마법 부여는 세트 전체가 하나를 함께 쓴다. 다트는 세트가 없다
	public boolean sharesWornEnchantment(){
		return (enchantment instanceof Crystal || enchantment instanceof Explosive) && !(this instanceof Dart);
	}

	//use the parent item if this has been thrown from a parent
	public int buffedLvl(){
		if (parent != null) {
			return parent.buffedLvl();
		} else {
			return super.buffedLvl();
		}
	}

	public Item upgrade( boolean enchant ) {
		if (!bundleRestoring) {
			durability = MAX_DURABILITY;
			extraThrownLeft = false;
			quantity = defaultQuantity();
			UpgradedSetTracker.useUp(Dungeon.hero, this);
		}
		//thrown weapons don't get curse weakened
		boolean wasCursed = cursed;
		super.upgrade( enchant );
		if (wasCursed && hasCurseEnchant()){
			cursed = wasCursed;
		}
		if (!bundleRestoring) UpgradedSetTracker.keep(Dungeon.hero, this);
		return this;
	}

	@Override
	public Weapon enchant( Enchantment ench ) {
		Class<?> before = enchantClass();
		super.enchant( ench );
		if (ench instanceof Crystal) ((Crystal) ench).setThrownWep();
		if (!bundleRestoring) {
			//던져 둔 것은 부여가 달라져 이제 다른 아이템이다
			if (enchantClass() != before) extraThrownLeft = false;
			Crystal.SetStability.renew(Dungeon.hero, this);
			UpgradedSetTracker.keep(Dungeon.hero, this);
		}
		return this;
	}
	
	@Override
	public Item degrade() {
		super.degrade();
		if (!bundleRestoring) UpgradedSetTracker.keep(Dungeon.hero, this);
		return this;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.remove( AC_EQUIP );
		return actions;
	}
	
	@Override
	public boolean collect(Bag container) {
		if (container instanceof MagicalHolster) holster = true;
		Crystal.SetStability.join(Dungeon.hero, this);
		if (!super.collect(container)) return false;
		thrownByHero = false;
		return true;
	}

	public boolean isSimilar( Item item ) {
		return trueLevel() == item.trueLevel() && getClass() == item.getClass() && setID == (((MissileWeapon) item).setID)
				&& (enchantClass() == ((MissileWeapon) item).enchantClass()
					|| enchantUnknown || ((MissileWeapon) item).enchantUnknown);
	}

	//1.0.6까지의 세이브는 퀵슬롯의 빈 자리에 마법 부여를 적지 않았다. 그런 자리는 부여를 가리지 않아야 던져 둔 것이 돌아온다
	private boolean enchantUnknown = false;

	//같은 묶음에서 나왔어도 마법 부여가 다르면 다른 아이템이다
	private Class<?> enchantClass() {
		return enchantment == null ? null : enchantment.getClass();
	}
	
	@Override
	public int throwPos(Hero user, int dst) {

		int projecting = 0;
		if (hasEnchant(Projecting.class, user)){
			projecting += 4;
		}

		if (projecting > 0
				&& (Dungeon.level.passable[dst] || Dungeon.level.avoid[dst] || Actor.findChar(dst) != null)
				&& Dungeon.level.distance(user.pos, dst) <= Math.round(projecting * Enchantment.genericProcChanceMultiplier(user))){
			return dst;
		} else {
			return super.throwPos(user, dst);
		}
	}

	@Override
	public float accuracyFactor(Char owner, Char target) {
		float accFactor = super.accuracyFactor(owner, target);

		accFactor *= adjacentAccFactor(owner, target);

		return accFactor;
	}

	protected float adjacentAccFactor(Char owner, Char target){
		if (Dungeon.level.adjacent( owner.pos, target.pos )) {
			return 0.5f;
		} else {
			return 1.5f;
		}
	}

	@Override
	public void doThrow(Hero hero) {
		parent = null; //reset parent before throwing, just in case
		if (((levelKnown && level() > 0) || hasGoodEnchant() || masteryPotionBonus || enchantHardened)
				&& !extraThrownLeft && quantity() == 1 && durabilityLeft() <= durabilityPerUse()){
			GameScene.show(new WndOptions(new ItemSprite(this), Messages.titleCase(title()),
					Messages.get(MissileWeapon.class, "break_upgraded_warn_desc"),
					Messages.get(MissileWeapon.class, "break_upgraded_warn_yes"),
					Messages.get(MissileWeapon.class, "break_upgraded_warn_no")){
				@Override
				protected void onSelect(int index) {
					if (index == 0){
						MissileWeapon.super.doThrow(hero);
					} else {
						QuickSlotButton.cancel();
						InventoryPane.cancelTargeting();
					}
				}

				@Override
				public void onBackPressed() {
					super.onBackPressed();
					QuickSlotButton.cancel();
					InventoryPane.cancelTargeting();
				}
			});

		} else {
			super.doThrow(hero);
		}
	}

	private boolean returning = false;

	private void returnToHand( int from ){
		parent = null;
		returning = false;

		final Hero hero = curUser;
		MissileSprite flight = (MissileSprite) hero.sprite.parent.recycle( MissileSprite.class );
		Returning back = Buff.append( hero, Returning.class );
		back.weapon = this;
		back.flight = flight;
		flight.reset( from, hero.sprite, this, back::arrive );
	}

	//날아오는 무기는 가방에도 바닥에도 없다. 그사이 층을 옮기거나 저장해도 잃지 않게 영웅이 들고 있는다
	public static class Returning extends Buff {

		{
			revivePersists = true;
		}

		private MissileWeapon weapon;
		//화면이 바뀌면 그림이 치워져 도착을 알리지 못한다
		private MissileSprite flight;

		private void arrive() {
			MissileWeapon landed;
			//도착은 그리는 스레드가, 치워진 그림은 턴 스레드가 알아챈다
			synchronized (this) {
				landed = weapon;
				weapon = null;
			}
			//무기 없이 저장된 버프도 떨어져야 한다. 붙은 채로는 턴을 쓰지 않아 게임이 멈춘다
			if (target != null) detach();
			if (landed == null) return;
			if (!landed.collect()) {
				Dungeon.level.drop( landed, Dungeon.hero.pos ).sprite.drop();
			}
		}

		//버프와 소지품을 따로 맡길 때 무기가 두 벌이 되지 않게, 날아오던 것을 먼저 손에 쥔다
		public static void landAll( Hero hero ) {
			for (Returning back : hero.buffs( Returning.class )) back.arrive();
		}

		@Override
		public boolean act() {
			if (flight == null || !flight.exists || flight.parent == null) arrive();
			else spend( TICK );
			return true;
		}

		private static final String WEAPON = "weapon";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( WEAPON, weapon );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			weapon = (MissileWeapon) bundle.get( WEAPON );
		}
	}

	//다음 적까지 튕겨 가는 동안에도 나온 묶음의 마법 부여가 닳아야 한다
	private void decrementDurabilityMidBounce(){
		MissileWeapon source = parent;
		decrementDurability();
		if (sharesWornEnchantment()) parent = source;
	}

	private Char ricochetNext = null;
	private int ricochetFrom = -1;

	@Override
	public void cast( Hero user, int dst ) {
		ColosseumLevel.challengeFailed( ColosseumLevel.Bet.NO_THROWN );
		super.cast( user, dst );
	}

	@Override
	protected void onThrow( int cell ) {
		thrownByHero = true;
		Char enemy = Actor.findChar( cell );
		returning = RogueTalents.returnThrow( curUser, this );
		if (enemy == null || enemy == curUser) {
			parent = null;

			if (!spawnedForEffect) {
				if (returning) returnToHand( cell );
				else           super.onThrow( cell );
			}
		} else {
			if (!curUser.shoot( enemy, this )) {
				rangedMiss( cell );
			} else {

				Char bounceTo = enemy.isSlain() ? RogueTalents.ricochetTarget( curUser, this, enemy ) : null;
				if (bounceTo != null && !spawnedForEffect) {
					decrementDurabilityMidBounce();
					if (durability > 0) {
						ricochetNext = bounceTo;
						ricochetFrom = enemy.pos;
					}
				} else {
					rangedHit( enemy, cell );
				}

			}
		}
	}

	@Override
	protected void afterThrow( final Callback done ) {
		if (ricochetNext == null) {
			done.call();
			return;
		}

		final Char next = ricochetNext;
		final int from = ricochetFrom;
		ricochetNext = null;
		TalentAnnounce.show( curUser, Talent.CAROM );

		((MissileSprite) curUser.sprite.parent.recycle( MissileSprite.class )).
				reset( from, next.sprite, this, new Callback() {
					@Override
					public void call() {
						if (!next.isAlive()) {
							rangedMiss( next.pos );
							done.call();
							return;
						}

						boolean bounceOn = false;
						if (!curUser.shoot( next, MissileWeapon.this )) {
							rangedMiss( next.pos );
						} else {
							Char another = next.isSlain() ? RogueTalents.ricochetTarget( curUser, MissileWeapon.this, next ) : null;
							if (another != null) {
								decrementDurabilityMidBounce();
								if (durability > 0) {
									ricochetNext = another;
									ricochetFrom = next.pos;
									bounceOn = true;
								}
							} else {
								rangedHit( next, next.pos );
							}
						}

						if (bounceOn) afterThrow( done );
						else          done.call();
					}
				} );
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		if ((cursed || hasCurseEnchant()) && !cursedKnown){
			GLog.n(Messages.get(this, "curse_discover"));
		}
		revealCurse();
		if (parent != null) parent.revealCurse();

		int result = super.proc(attacker, defender, damage);

		//handle ID progress over parent/child
		if (parent != null && parent.usesLeftToID > usesLeftToID){
			float diff = parent.usesLeftToID - usesLeftToID;
			parent.usesLeftToID -= diff;
			parent.availableUsesToID -= diff;
			if (usesLeftToID <= 0) {
				if (ShardOfOblivion.passiveIDDisabled()){
					parent.setIDReady();
				} else {
					parent.identify();
				}
			}
		} else if (parent != null && isIdentified() && !parent.isIdentified()){
			parent.identify();
		}

		if (attacker == Dungeon.hero && !isIdentified() && ShardOfOblivion.passiveIDDisabled()){
			Buff.prolong(Dungeon.hero, ShardOfOblivion.ThrownUseTracker.class, 50f);
		}

		return result;
	}

	@Override
	public Item virtual() {
		Item item = super.virtual();

		((MissileWeapon)item).setID = setID;
		((MissileWeapon)item).enchantment = enchantment;

		return item;
	}

	public int defaultQuantity(){
		return 3;
	}

	//mainly used to track warnings relating to throwing the last upgraded one, not super accurate
	public boolean extraThrownLeft = false;

	@Override
	public Item random() {
		//+0: 75% (3/4)
		//+1: 20% (4/20)
		//+2: 5%  (1/20)
		int n = 0;
		if (Random.Int(4) == 0) {
			n++;
			if (Random.Int(5) == 0) {
				n++;
			}
		}
		level(n);

		//we use a separate RNG here so that variance due to things like parchment scrap
		//does not affect levelgen
		Random.pushGenerator(Random.Long());

			//30% chance to be cursed
			//10% chance to be enchanted
			float effectRoll = Random.Float();
			if (effectRoll < 0.3f * ParchmentScrap.curseChanceMultiplier()) {
				enchant(Enchantment.randomCurse());
				cursed = true;
			} else if (effectRoll >= 1f - (0.1f * ParchmentScrap.enchantChanceMultiplier())){
				enchant();
			}

		Random.popGenerator();

		DoubleSidedAce.swing(this);

		return this;
	}

	public String status() {
		//show quantity even when it is 1
		return Integer.toString( quantity );
	}
	
	@Override
	public float castDelay(Char user, int cell) {
		if (Actor.findChar(cell) != null && Actor.findChar(cell) != user){
			return delayFactor( user );
		} else {
			return super.castDelay(user, cell);
		}
	}
	
	protected void rangedHit( Char enemy, int cell ){
		decrementDurability();
		if (durability > 0 && !spawnedForEffect){
			if (returning){
				returnToHand( cell );
				return;
			}
			//attempt to stick the missile weapon to the enemy, just drop it if we can't.
			//ALL projectiles stick to the vault boss elemental, as it has custom logic for it
			boolean doesStick = sticky || enemy instanceof VaultBossElemental;
			if (doesStick && enemy != null && enemy.isActive() && enemy.alignment != Char.Alignment.ALLY){
				PinCushion p = Buff.affect(enemy, PinCushion.class);
				if (p.target == enemy){
					p.stick(this);
					return;
				}
			}
			Dungeon.level.drop( this, cell ).sprite.drop();
		}
	}
	
	protected void rangedMiss( int cell ) {
		parent = null;
		if (!spawnedForEffect) {
			if (returning) returnToHand( cell );
			else           super.onThrow(cell);
		}
	}

	public float durabilityLeft(){
		return durability;
	}

	public void repair( float amount ){
		durability += amount;
		durability = Math.min(durability, MAX_DURABILITY);
	}

	public void damage( float amount ){
		durability -= amount;
		durability = Math.max(durability, 1); //cannot break from doing this
	}

	public final float durabilityPerUse(){
		return durabilityPerUse(level());
	}

	//classes that add steps onto durabilityPerUse can turn rounding off, to do their own rounding after more logic
	protected boolean useRoundingInDurabilityCalc = true;

	public float usesBeforeBreaking(){
		return usesBeforeBreaking(level());
	}

	private float usesBeforeBreaking( int level ){
		float usages = baseUses * (float)(Math.pow(1.5f, level));

		if (holster) {
			usages *= MagicalHolster.HOLSTER_DURABILITY_FACTOR;
		}

		//+50% durability on speed aug, -33% durability on damage aug
		usages /= augment.delayFactor(1f);

		if (Dungeon.hero != null) usages *= RingOfSharpshooting.durabilityMultiplier( Dungeon.hero );

		return usages;
	}

	public float durabilityPerUse( int level ){
		if (wearsCrystal()) return 0;

		float usages = usesBeforeBreaking(level);

		//at 100 uses, items just last forever.
		if (usages >= 100f) return 0;

		if (useRoundingInDurabilityCalc){
			usages = Math.round(usages);
			//add a tiny amount to account for rounding error for calculations like 1/3
			return (MAX_DURABILITY/usages) + 0.001f;
		} else {
			//rounding can be disabled for classes that override durability per use
			return MAX_DURABILITY/usages;
		}
	}
	
	protected void decrementDurability(){
		//if this weapon was thrown from a source stack, degrade that stack.
		//unless a weapon is about to break, then break the one being thrown
		if (parent != null){
			if (parent.durability <= parent.durabilityPerUse()){
				durability = 0;
				parent.durability = MAX_DURABILITY;
				parent.extraThrownLeft = false;
				if (parent.durabilityPerUse() < 100f) {
					GLog.n(Messages.get(this, "has_broken"));
				}
			} else {
				parent.durability -= parent.durabilityPerUse();
				if (parent.durability > 0 && parent.durability <= parent.durabilityPerUse()){
					GLog.w(Messages.get(this, "about_to_break"));
				}
			}
			parent = null;
		} else {
			durability -= durabilityPerUse();
			if (durability > 0 && durability <= durabilityPerUse()){
				GLog.w(Messages.get(this, "about_to_break"));
			} else if (durabilityPerUse() < 100f && durability <= 0){
				GLog.n(Messages.get(this, "has_broken"));
			}
		}
	}
	
	@Override
	protected int rollFloor(Hero hero) {
		Char enemy = hero.attackTarget();
		if (isRogueProficient() && enemy instanceof Mob && ((Mob) enemy).surprisedBy(hero)) {
			return min() + Math.round((max() - min()) * SURPRISE_DAMAGE_FLOOR[tier - 1]);
		}
		return super.rollFloor(hero);
	}

	@Override
	public int damageRoll(Char owner) {
		int damage = augment.damageFactor(super.damageRoll( owner ));
		
		if (owner instanceof Hero) {
			int exStr = ((Hero)owner).STR() - STRReq();
			if (exStr > 0) {
				damage += Hero.heroDamageIntRange( 0, exStr );
			}
		}
		
		return damage;
	}
	
	@Override
	public void reset() {
		super.reset();
		durability = MAX_DURABILITY;
	}
	
	@Override
	public Item merge(Item other) {
		super.merge(other);
		if (isSimilar(other)) {
			extraThrownLeft = false;

			if (wearsCrystal() && ((MissileWeapon) other).wearsCrystal()) {
				((Crystal) enchantment).merge((Crystal) ((MissileWeapon) other).enchantment);
				durability = Math.min(durability, ((MissileWeapon) other).durability);
			} else {
				durability += ((MissileWeapon)other).durability;
				durability -= MAX_DURABILITY;
			}
			while (durability <= 0){
				quantity -= 1;
				durability += MAX_DURABILITY;
			}

			//hashcode check is for pre-3.2 saves, 0 check is for darts
			if (quantity > defaultQuantity() && setID != 0 && setID != getClass().getSimpleName().hashCode()){
				quantity = defaultQuantity();
				durability = MAX_DURABILITY;
			}

			levelKnown = levelKnown || other.levelKnown;
			//어느 한쪽이라도 어떤 저주인지 드러나 있었으면 합친 것도 드러난다
			boolean curseTypeKnown = cursedKnown && !curseTypeHidden || other.cursedKnown && !((Weapon) other).curseTypeHidden;
			cursedKnown = cursedKnown || other.cursedKnown;
			curseTypeHidden = cursedKnown && !curseTypeKnown;
			if (((Weapon)other).readyToIdentify()){
				setIDReady();
			}

			masteryPotionBonus = masteryPotionBonus || ((MissileWeapon) other).masteryPotionBonus;
			enchantHardened = enchantHardened || ((MissileWeapon) other).enchantHardened;

			if (!curseInfusionBonus && ((MissileWeapon) other).curseInfusionBonus){
				curseInfusionBonus = true;
				cursed = cursed || other.cursed;
			}

			//special case for explosive, as it tracks a variable
			if (((MissileWeapon) other).enchantment instanceof Explosive
				&& enchantment instanceof Explosive && enchantment != ((MissileWeapon) other).enchantment){
				((Explosive) enchantment).merge((Explosive) ((MissileWeapon) other).enchantment);
			}
		}
		return this;
	}
	
	@Override
	public Item split(int amount) {
		bundleRestoring = true;
		Item split = super.split(amount);
		bundleRestoring = false;

		//unless the thrown weapon will break, split off a max durability item and
		//have it reduce the durability of the main stack. Cleaner to the player this way
		if (split != null){
			MissileWeapon m = (MissileWeapon)split;
			m.durability = MAX_DURABILITY;
			m.parent = this;
			extraThrownLeft = m.extraThrownLeft = true;

			if (sharesWornEnchantment()){
				m.enchantment = enchantment;
			} else if (m.enchantment instanceof Explosive){
				//다트의 저주는 나온 묶음에서만 닳는다
				((Explosive) m.enchantment).clear();
			} else if (m.enchantment instanceof Crystal){
				((Crystal) m.enchantment).clear();
			}
		}
		
		return split;
	}
	
	@Override
	public boolean doPickUp(Hero hero, int pos) {
		parent = null;
		if (!UpgradedSetTracker.pickupValid(hero, this)){
			Sample.INSTANCE.play( Assets.Sounds.ITEM );
			hero.spendAndNext( pickupDelay() );
			GLog.n(Messages.get(this, "dust"));
			quantity(0);
			return true;
		} else {
			extraThrownLeft = false;
			return super.doPickUp(hero, pos);
		}
	}
	
	@Override
	public boolean isIdentified() {
		return levelKnown && cursedKnown;
	}
	
	@Override
	public String info() {

		String info = super.info();

		if (levelKnown) {
			info += "\n\n" + Messages.get(MissileWeapon.class, "stats_known", tier, augment.damageFactor(min()), augment.damageFactor(max()), STRReq());
			if (Dungeon.hero != null) {
				if (STRReq() > Dungeon.hero.STR()) {
					info += " " + Messages.get(Weapon.class, "too_heavy");
				} else if (Dungeon.hero.STR() > STRReq()) {
					info += " " + Messages.get(Weapon.class, "excess_str", Dungeon.hero.STR() - STRReq());
				}
			}
		} else {
			info += "\n\n" + Messages.get(MissileWeapon.class, "stats_unknown", tier, min(0), max(0), STRReq(0));
			if (Dungeon.hero != null && STRReq(0) > Dungeon.hero.STR()) {
				info += " " + Messages.get(MissileWeapon.class, "probably_too_heavy");
			}
		}

		if (isRogueProficient()){
			info += "\n\n" + Messages.get(MissileWeapon.class, "rogue_proficient");
		}

		if (enchantKnown()){
			info += "\n\n" + Messages.capitalize(Messages.get(Weapon.class, "enchanted", enchantment.name()));
			if (enchantHardened) info += " " + Messages.get(Weapon.class, "enchant_hardened");
			info += " " + enchantment.desc(this);
		} else if (enchantHardened){
			info += "\n\n" + Messages.get(Weapon.class, "hardened_no_enchant");
		}

		if (cursedKnown && cursed) {
			info += "\n\n" + Messages.get(Weapon.class, "cursed");
		} else if (!isIdentified() && cursedKnown){
			info += "\n\n" + Messages.get(Weapon.class, "not_cursed");
		}

		info += "\n\n";
		String statsInfo = statsInfo();
		if (!statsInfo.equals("")) info += statsInfo + " ";
		info += Messages.get(MissileWeapon.class, "distance");

		switch (augment) {
			case SPEED:
				info += " " + Messages.get(Weapon.class, "faster");
				break;
			case DAMAGE:
				info += " " + Messages.get(Weapon.class, "stronger");
				break;
			case NONE:
		}

		if (wearsCrystal()) return info;

		if (levelKnown) {
			if (durabilityPerUse() > 0) {
				info += "\n\n" + Messages.get(this, "uses_left",
						(int) Math.ceil(durability / durabilityPerUse()),
						(int) Math.ceil(MAX_DURABILITY / durabilityPerUse()));
			} else {
				info += "\n\n" + Messages.get(this, "unlimited_uses");
			}
		}  else {
			if (durabilityPerUse(0) > 0) {
				info += "\n\n" + Messages.get(this, "unknown_uses", (int) Math.ceil(MAX_DURABILITY / durabilityPerUse(0)));
			} else {
				info += "\n\n" + Messages.get(this, "unlimited_uses");
			}
		}
		
		return info;
	}

	public String statsInfo(){
		return Messages.get(this, "stats_desc");
	}
	
	@Override
	public int value() {
		int price = 5 * tier * quantity;
		if (hasGoodEnchant()) {
			price *= 1.5;
		}
		if (cursedKnown && (cursed || hasCurseEnchant())) {
			price /= 2;
		}
		return priceForLevel( price );
	}

	private static final String SET_ID = "set_id";

	private static final String SPAWNED = "spawned";
	private static final String DURABILITY = "durability";
	private static final String EXTRA_LEFT = "extra_left";
	private static final String THROWN_BY_HERO = "thrown_by_hero";
	private static final String ENCHANT_NOTED = "enchant_noted";
	
	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(SET_ID, setID);
		bundle.put(SPAWNED, spawnedForEffect);
		bundle.put(DURABILITY, durability);
		bundle.put(EXTRA_LEFT, extraThrownLeft);
		bundle.put(THROWN_BY_HERO, thrownByHero);
		if (quantity == 0 && !enchantUnknown) bundle.put(ENCHANT_NOTED, true);
	}
	
	private static boolean bundleRestoring = false;
	
	@Override
	public void restoreFromBundle(Bundle bundle) {
		bundleRestoring = true;
		super.restoreFromBundle(bundle);
		bundleRestoring = false;

		//1.0.6까지의 세이브는 던져서 맞히기 전의 묶음에 이 표시를 남기지 않았다
		if (enchantment instanceof Crystal) ((Crystal) enchantment).setThrownWep();

		if (bundle.contains(SET_ID)){
			setID = bundle.getLong(SET_ID);
		//pre v3.2.0 logic
		} else {
			//if we have a higher than 0 level, assume that this was a solitary thrown wep upgrade
			//turn it into a set of full quantity
			if (level() > 0){
				//set ID will be a random long
				quantity = defaultQuantity();

			//otherwise treat all currently spawned thrown weapons of the same class as if they are part of the same set
			//darts already do this though and need no conversion
			} else if (!(this instanceof Dart)){
				levelKnown = cursedKnown = true;
				setID = getClass().getSimpleName().hashCode();
			}
		}

		spawnedForEffect = bundle.getBoolean(SPAWNED);
		durability = bundle.getFloat(DURABILITY);
		extraThrownLeft = bundle.getBoolean(EXTRA_LEFT);
		thrownByHero = bundle.getBoolean(THROWN_BY_HERO);
		enchantUnknown = quantity == 0 && enchantment == null && !bundle.contains(ENCHANT_NOTED);
	}

	public static class PlaceHolder extends MissileWeapon {

		{
			image = ItemSpriteSheet.MISSILE_HOLDER;
		}

		@Override
		public boolean isSimilar(Item item) {
			//yes, even though it uses a dart outline
			return item instanceof MissileWeapon && !(item instanceof Dart);
		}

		@Override
		public String status() {
			return null;
		}

		@Override
		public String info() {
			return "";
		}
	}

	//also used by liquid metal crafting to track when a set is consumed
	public static class UpgradedSetTracker extends Buff {

		{
			revivePersists = true;
		}

		public HashMap<Long, Integer> levelThresholds = new HashMap<>();

		public static boolean pickupValid(Hero h, MissileWeapon w){
			UpgradedSetTracker tracker = h.buff(UpgradedSetTracker.class);
			if (tracker == null) return true;
			if (tracker.levelThresholds.containsKey(usedUpKey(w))) return false;
			Integer threshold = tracker.levelThresholds.get(w.setID);
			return threshold == null || w.trueLevel() >= threshold;
		}

		//마법 부여가 다르면 다른 아이템이므로, 묶음 번호에 마법 부여와 강화 수치를 섞어 적는다.
		//1.0.6까지의 세이브는 묶음 번호 그대로 최소 강화 수치를 적었고, 그 기록도 계속 따른다
		private static long usedUpKey(MissileWeapon w){
			String enchant = w.enchantment == null ? "" : w.enchantment.getClass().getSimpleName();
			return (w.setID ^ enchant.hashCode()) * 0x9E3779B97F4A7C15L + w.trueLevel();
		}

		//강화하거나 없애기 전에 부른다. 바닥에 남아 있는 같은 것은 주우면 가루가 된다
		public static void useUp(Hero h, MissileWeapon w){
			for (Item held : h.belongings){
				//똑같은 것을 다른 칸에도 들고 있으면, 그 칸을 던졌다 주울 수 있어야 한다
				if (held != w && held instanceof MissileWeapon && w.isSimilar(held)) return;
			}
			Buff.affect(h, UpgradedSetTracker.class).levelThresholds.put(usedUpKey(w), Integer.MAX_VALUE);
		}

		//없앤 것과 똑같아진 것을 들고 있으면, 그것까지 가루가 되지 않게 기록을 지운다
		public static void keep(Hero h, MissileWeapon w){
			UpgradedSetTracker tracker = h == null ? null : h.buff(UpgradedSetTracker.class);
			if (tracker == null) return;
			tracker.levelThresholds.remove(usedUpKey(w));
			Integer threshold = tracker.levelThresholds.get(w.setID);
			if (threshold != null && threshold > w.trueLevel()) tracker.levelThresholds.put(w.setID, w.trueLevel());
		}

		public static final String SET_IDS = "set_ids";
		public static final String SET_LEVELS = "set_levels";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			long[] IDs = new long[levelThresholds.size()];
			int[] levels = new int[levelThresholds.size()];
			int i = 0;
			for (Long ID : levelThresholds.keySet()){
				IDs[i] = ID;
				levels[i] = levelThresholds.get(ID);
				i++;
			}
			bundle.put(SET_IDS, IDs);
			bundle.put(SET_LEVELS, levels);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			long[] IDs = bundle.getLongArray(SET_IDS);
			int[] levels = bundle.getIntArray(SET_LEVELS);
			levelThresholds.clear();
			for (int i = 0; i <IDs.length; i++){
				levelThresholds.put(IDs[i], levels[i]);
			}
		}
	}
}
