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

package dev.catailog.vanisheddungeon.items.artifacts;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.TestMode;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Blindness;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.RatForm;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.HeroClass;
import dev.catailog.vanisheddungeon.actors.hero.HeroSubClass;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.actors.hero.spells.GuidingLight;
import dev.catailog.vanisheddungeon.items.EquipableItem;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.KindofMisc;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

public class Artifact extends KindofMisc {

	protected Buff passiveBuff;
	protected Buff activeBuff;

	//level is used internally to track upgrades to artifacts, size/logic varies per artifact.
	//already inherited from item superclass
	//exp is used to count progress towards levels for some artifacts
	protected int exp = 0;
	//levelCap is the artifact's maximum level
	protected int levelCap = 0;

	//the current artifact charge
	protected int charge = 0;
	//the build towards next charge, usually rolls over at 1.
	//better to keep charge as an int and use a separate float than casting.
	protected float partialCharge = 0;
	//the maximum charge, varies per artifact, not all artifacts use this.
	protected int chargeCap = 0;

	//used by some artifacts to keep track of duration of effects or cooldowns to use.
	protected int cooldown = 0;

	@Override
	public boolean doEquip( final Hero hero ) {

		if ((hero.belongings.artifact != null && hero.belongings.artifact.getClass() == this.getClass())
				|| (hero.belongings.misc != null && hero.belongings.misc.getClass() == this.getClass())){

			GLog.w( Messages.get(Artifact.class, "cannot_wear_two") );
			return false;

		} else {

			if (super.doEquip( hero )){

				identify();
				return true;

			} else {

				return false;

			}

		}

	}

	//버리기, 던지기, 장착, 해제는 쥐도 되므로(던지기는 Item이 따로 막음) 이때는 알리지 않음
	protected boolean magicBlocked( Hero hero, String action ) {
		if (!RatForm.isRat( hero )) return false;
		if (!action.equals( AC_DROP ) && !action.equals( AC_THROW )
				&& !action.equals( AC_EQUIP ) && !action.equals( AC_UNEQUIP )) {
			RatForm.blocksItems( hero );
		}
		return true;
	}

	public void activate( Char ch ) {
		if (passiveBuff != null){
			if (passiveBuff.target != null) passiveBuff.detach();
			passiveBuff = null;
		}
		passiveBuff = passiveBuff();
		passiveBuff.attachTo(ch);
	}

	@Override
	public boolean doUnequip( Hero hero, boolean collect, boolean single ) {
		if (super.doUnequip( hero, collect, single )) {

			if (passiveBuff != null) {
				if (passiveBuff.target != null) passiveBuff.detach();
				passiveBuff = null;
			}

			return true;

		} else {

			return false;

		}
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	public static final int SHOWN_MAX_LEVEL = 10;

	public int shownLevel( int level ){
		return Math.round( (level*SHOWN_MAX_LEVEL)/(float)levelCap );
	}

	public int levelFromShown( int shown ){
		return Math.round( (shown*levelCap)/(float)SHOWN_MAX_LEVEL );
	}

	public int levelFromShownRoundedUp( int shown ){
		return (shown*levelCap + SHOWN_MAX_LEVEL - 1) / SHOWN_MAX_LEVEL;
	}

	@Override
	public int visiblyUpgraded() {
		return levelKnown ? shownLevel( level() ) : 0;
	}

	@Override
	public int buffedVisiblyUpgraded() {
		return visiblyUpgraded();
	}

	@Override
	public int buffedLvl() {
		//level isn't affected by buffs/debuffs
		return level();
	}

	public int levelCap() {
		return levelCap;
	}

	public static float procChance( float chance ){
		return procChance( chance, TestMode.artifactsAlwaysProc() );
	}

	public static float procChance( float chance, boolean always ){
		return always && chance > 0 ? 1f : chance;
	}

	public void fillCharge() {
		charge = chargeCap;
		partialCharge = 0;
		cooldown = 0;
		updateQuickslot();
	}

	//테스트 도구용. 이 유물을 플레이 중 주어진 레벨까지 자란 것처럼 만듦
	//올리는 건 플레이 중과 같은 upgrade(). 플레이에서 유물이 내려가는 일은 없어서
	//내릴 땐 새 유물을 키워 영웅 슬롯이나 가방의 기존 유물 자리를 대체함
	//기존 유물이 간직하던 것(소환한 유령, 씨앗, 설정한 신호기)은 사라짐
	public Artifact growTo( Hero hero, int target ) {
		target = Math.max( 0, Math.min( levelCap, target ) );

		Artifact grown = this;
		if (target < level()) {
			grown = Reflection.newInstance( getClass() );
			grown.cursed = cursed;
			grown.cursedKnown = cursedKnown;
			grown.levelKnown = levelKnown;
			replaceWith( hero, grown );
		}
		if (grown.level() < target) {
			grown.grantLevels( target - grown.level() );
		}
		grown.updateQuickslot();
		return grown;
	}

	private void replaceWith( Hero hero, Artifact other ) {
		int quickslot = Dungeon.quickslot.getSlot( this );
		if (hero.belongings.artifact == this || hero.belongings.misc == this) {
			if (passiveBuff != null && passiveBuff.target != null) passiveBuff.detach();
			if (activeBuff != null && activeBuff.target != null) activeBuff.detach();
			passiveBuff = activeBuff = null;
			if (hero.belongings.artifact == this) hero.belongings.artifact = other;
			else                                  hero.belongings.misc = other;
			other.activate( hero );
		} else {
			int index = hero.belongings.backpack.items.indexOf( this );
			if (index != -1) hero.belongings.backpack.items.set( index, other );
		}
		if (quickslot != -1) Dungeon.quickslot.setSlot( quickslot, other );
	}

	//쌓은 것 없이 강화 수치만 받는 길(변환, 보상 유물, 테스트 도구)은 모두 여기를 거친다
	//쌓은 값으로 힘이 정해지는 유물은 덮어써서 받은 강화 수치만큼 쌓인 값을 채운다
	protected void grantLevels( int levels ){
		upgrade( levels );
	}

	public void transferUpgrade(int transferLvl) {
		grantLevels(levelFromShown(transferLvl));
	}

	//변환의 주문서: 보이는 강화 수치가 줄지 않게 올림
	public void transferUpgradeRoundedUp( int shown ){
		grantLevels( levelFromShownRoundedUp( shown ) );
	}

	public void resetForTrinity(int visibleLevel){
		level(levelFromShown(visibleLevel));
		exp = Integer.MIN_VALUE; //ensures no levelling
		charge = chargeCap;
		cooldown = 0;
	}

	public static void artifactProc(Char target, int artifLevel, int chargesUsed){
		if (Dungeon.hero.subClass == HeroSubClass.PRIEST && target.buff(GuidingLight.Illuminated.class) != null) {
			target.buff(GuidingLight.Illuminated.class).detach();
			target.damage(5+Dungeon.hero.lvl, GuidingLight.INSTANCE);
		}

		if (target.alignment != Char.Alignment.ALLY
				&& Dungeon.hero.heroClass != HeroClass.CLERIC
				&& Dungeon.hero.hasTalent(Talent.SEARING_LIGHT)
				&& Dungeon.hero.buff(Talent.SearingLightCooldown.class) == null){
			Buff.affect(target, GuidingLight.Illuminated.class);
			Buff.affect(Dungeon.hero, Talent.SearingLightCooldown.class, 20f);
		}

		if (target.alignment != Char.Alignment.ALLY
				&& Dungeon.hero.heroClass != HeroClass.CLERIC
				&& Dungeon.hero.hasTalent(Talent.SUNRAY)){
			// 15/25% chance
			if (Random.Int(20) < 1 + 2*Dungeon.hero.pointsInTalent(Talent.SUNRAY)){
				Buff.prolong(target, Blindness.class, 4f);
			}
		}
	}

	@Override
	public String info() {
		if (cursed && cursedKnown && !isEquipped( Dungeon.hero )) {
			return super.info() + "\n\n" + Messages.get(Artifact.class, "curse_known");
			
		} else if (!isIdentified() && cursedKnown && !isEquipped( Dungeon.hero)) {
			return super.info() + "\n\n" + Messages.get(Artifact.class, "not_cursed");
		} else if (cursed && curseNullified()) {
			return super.info() + "\n\n" + Messages.get(EquipableItem.class, "curse_liberated");

		} else {
			return super.info();
			
		}
	}

	@Override
	public String status() {
		
		if (!isIdentified() || (cursed && !curseNullified())){
			return null;
		}

		//display the current cooldown
		if (cooldown != 0)
			return Messages.format( "%d", cooldown );

		//display as percent
		if (chargeCap == 100)
			return Messages.format( "%d%%", charge );

		//display as #/#
		if (chargeCap > 0)
			return Messages.format( "%d/%d", charge, chargeCap );

		//if there's no cap -
		//- but there is charge anyway, display that charge
		if (charge != 0)
			return Messages.format( "%d", charge );

		//otherwise, if there's no charge, return null.
		return null;
	}

	@Override
	public Item random() {
		//always +0
		
		//30% chance to be cursed
		if (Random.Float() < 0.3f) {
			cursed = true;
		}
		return this;
	}

	@Override
	public int value() {
		int price = 100;
		if (level() > 0)
			price += 20*visiblyUpgraded();
		if (cursed && cursedKnown) {
			price /= 2;
		}
		if (price < 1) {
			price = 1;
		}
		return price;
	}


	protected ArtifactBuff passiveBuff() {
		return null;
	}

	protected ArtifactBuff activeBuff() {return null; }
	
	public void charge(Hero target, float amount){
		//do nothing by default;
	}

	public class ArtifactBuff extends Buff {

		@Override
		public boolean attachTo( Char target ) {
			if (super.attachTo( target )) {
				//if we're loading in and the hero has partially spent a turn, delay for 1 turn
				if (target instanceof Hero && Dungeon.hero == null && cooldown() == 0 && target.cooldown() > 0) {
					spend(TICK);
				}
				return true;
			}
			return false;
		}

		public int itemLevel() {
			return level();
		}

		public boolean isCursed() {
			return !RatForm.isRat(target) && cursed && !curseNullified();
		}

		public void charge(Hero target, float amount){
			Artifact.this.charge(target, amount);
		}

	}
	
	private static final String EXP = "exp";
	private static final String CHARGE = "charge";
	private static final String PARTIALCHARGE = "partialcharge";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put( EXP , exp );
		bundle.put( CHARGE , charge );
		bundle.put( PARTIALCHARGE , partialCharge );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		exp = bundle.getInt( EXP );
		if (chargeCap > 0)  charge = Math.min( chargeCap, bundle.getInt( CHARGE ));
		else                charge = bundle.getInt( CHARGE );
		partialCharge = bundle.getFloat( PARTIALCHARGE );
	}
}
