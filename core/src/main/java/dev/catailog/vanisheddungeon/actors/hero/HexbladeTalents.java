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
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.HasAttacker;
import dev.catailog.vanisheddungeon.actors.buffs.AllyBuff;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.FlavourBuff;
import dev.catailog.vanisheddungeon.actors.buffs.Hunger;
import dev.catailog.vanisheddungeon.actors.buffs.RatForm;
import dev.catailog.vanisheddungeon.actors.buffs.Vertigo;
import dev.catailog.vanisheddungeon.actors.hero.ability.HexbladeAbilities;
import dev.catailog.vanisheddungeon.actors.mobs.CrystalGuardian;
import dev.catailog.vanisheddungeon.actors.mobs.Mimic;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.effects.FloatingText;
import dev.catailog.vanisheddungeon.effects.Lightning;
import dev.catailog.vanisheddungeon.effects.MawBite;
import dev.catailog.vanisheddungeon.effects.Wound;
import dev.catailog.vanisheddungeon.effects.particles.ShadowParticle;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.artifacts.DebtLedger;
import dev.catailog.vanisheddungeon.items.weapon.melee.EvilSword;
import dev.catailog.vanisheddungeon.mechanics.Ballistica;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.concurrent.CopyOnWriteArrayList;

public final class HexbladeTalents {

	private HexbladeTalents(){}

	public static EvilSword sword( Hero hero ){
		return hero.belongings.weapon() instanceof EvilSword ? (EvilSword) hero.belongings.weapon() : null;
	}

	public static boolean swordAttack( Hero hero ){
		return hero.belongings.attackingWeapon() instanceof EvilSword && !RatForm.isRat( hero );
	}

	//사기 방출과 저주의 심판이 쓰는 마검 평균 피해. 강화와 티어로만 정하고 특성 보너스는 넣지 않아 곱연산이 되지 않게 한다
	public static float swordAverage( Hero hero ){
		EvilSword sword = sword( hero );
		return sword == null ? 0f : sword.baseAverageDamage();
	}

	private static boolean isEnemy( Char ch ){
		return ch.isFoe();
	}

	//티르빙의 피해로 치는 마법 피해. Char.dealtBy가 처치를 티르빙의 것으로 바꾸고, 항마 갑옷이 막는다
	public static abstract class SwordMagic implements HasAttacker {
		@Override
		public Char attacker() {
			return Dungeon.hero;
		}
	}
	public static class MaliceBurst extends SwordMagic {}
	public static class KarmaBurst extends SwordMagic {}
	public static class SinTransfer extends SwordMagic {}
	public static class JudgmentBolt extends SwordMagic {}

	public static final float CURSES_PRICE_COOLDOWN = 100f;

	//착용한 무기나 갑옷의 저주가 이번에 발동했을 때. 반지와 유물의 저주는 발동이 없다
	public static void onCurseProc( Hero hero ){
		if (!hero.hasTalent( Talent.CURSES_PRICE ) || hero.buff( CursesPriceCooldown.class ) != null) return;

		float turns = hero.pointsInTalent( Talent.CURSES_PRICE );
		boolean struck = false;
		for (Char ch : Actor.chars().toArray( new Char[0] )){
			if (ch != hero && ch.isAlive() && isEnemy( ch ) && Dungeon.level.adjacent( hero.pos, ch.pos )){
				struck |= Buff.prolong( ch, Vertigo.class, turns ).attached();
			}
		}
		if (struck){
			Buff.affect( hero, CursesPriceCooldown.class, CURSES_PRICE_COOLDOWN );
			TalentAnnounce.show( hero, Talent.CURSES_PRICE );
		}
	}

	public static class CursesPriceCooldown extends FlavourBuff {
		public int icon() { return BuffIndicator.TIME; }
		@Override
		public int talentIcon() { return Talent.CURSES_PRICE.icon(); }
		@Override
		public boolean greyTalentIcon() { return true; }
		public float iconFadePercent() { return Math.max( 0, visualcooldown() / CURSES_PRICE_COOLDOWN ); }
	}

	//처치로 얻은 경험치만 셈. 처치 경험치의 출처는 쓰러진 캐릭터의 클래스이고, 경험치의 물약이나 빚 장부는 아님
	public static void onExpGained( Hero hero, int exp, Class<?> source ){
		if (exp <= 0 || !hero.isAlive()) return;
		if (source == null || !Char.class.isAssignableFrom( source )) return;

		if (hero.hasTalent( Talent.BLOODLETTING )){
			int heal = EvilSword.equippedCursedItems( hero, true ) * hero.pointsInTalent( Talent.BLOODLETTING );
			heal = DebtLedger.Debt.heal( hero, heal );
			if (heal > 0){
				hero.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( heal ), FloatingText.HEALING );
			}
		}

		if (hero.hasTalent( Talent.REFINED_MALICE )){
			int rank = hero.pointsInTalent( Talent.REFINED_MALICE );
			int gain = REFINED_MALICE_GAIN[rank - 1];
			int cap = REFINED_MALICE_CAP[rank - 1];
			dev.catailog.vanisheddungeon.actors.buffs.Barrier b = Buff.affect( hero, dev.catailog.vanisheddungeon.actors.buffs.Barrier.class );
			b.setShield( Math.max( b.shielding(), Math.min( b.shielding() + gain, cap ) ) );
		}
	}

	private static final int[] REFINED_MALICE_GAIN = {3, 5, 8};
	private static final int[] REFINED_MALICE_CAP = {9, 15, 24};

	public static final int MALICE_FULL = 100;
	public static final int MALICE_PER_HIT = 10;
	private static final float[] MALICE_DISCHARGE_POWER = {1.5f, 2f, 2.5f};

	public static int maliceDischargeDamage( Hero hero ){
		int rank = Math.max( 1, hero.pointsInTalent( Talent.MALICE_RELEASE ) );
		return Math.round( swordAverage( hero ) * MALICE_DISCHARGE_POWER[rank - 1] );
	}

	public static int malice( Hero hero ){
		MaliceGauge gauge = hero.buff( MaliceGauge.class );
		return gauge == null ? 0 : gauge.charge;
	}

	public static class MaliceGauge extends Buff {
		{ type = buffType.POSITIVE; revivePersists = true; }

		public int charge = 0;

		public void add( int amount ){
			charge = Math.min( MALICE_FULL, charge + amount );
		}

		@Override
		public boolean act() {
			//쥐로 변했거나 투기장에 있어 특성이 꺼진 동안에도 쌓은 사기는 남아야 함
			if (((Hero) target).learnedPoints( Talent.MALICE_RELEASE ) == 0) detach();
			else spend( TICK );
			return true;
		}

		@Override
		public int icon() {
			return ((Hero) target).hasTalent( Talent.MALICE_RELEASE ) ? BuffIndicator.UPGRADE : BuffIndicator.NONE;
		}
		@Override
		public int talentIcon() { return Talent.MALICE_RELEASE.icon(); }
		@Override
		public String iconTextDisplay() { return Integer.toString( charge ); }
		@Override
		public float iconFadePercent() { return 1f - charge / (float) MALICE_FULL; }
		@Override
		public String desc() {
			return Messages.get( this, charge >= MALICE_FULL ? "desc_full" : "desc", charge, MALICE_FULL,
					maliceDischargeDamage( (Hero) target ) );
		}

		private static final String CHARGE = "charge";
		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( CHARGE, charge );
		}
		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			charge = bundle.getInt( CHARGE );
		}
	}

	public static void dischargeMalice( Hero hero ){
		MaliceGauge gauge = hero.buff( MaliceGauge.class );
		if (gauge != null) gauge.charge = 0;

		int damage = maliceDischargeDamage( hero );
		hero.sprite.centerEmitter().burst( ShadowParticle.UP, 12 );
		Sample.INSTANCE.play( Assets.Sounds.CURSED );
		Item.updateQuickslot();
		for (Char ch : Actor.chars().toArray( new Char[0] )){
			if (ch != hero && ch.isAlive() && ch.alignment == Char.Alignment.ENEMY && Dungeon.level.adjacent( hero.pos, ch.pos )){
				ch.damage( damage, new MaliceBurst() );
				if (ch.sprite != null) ch.sprite.centerEmitter().burst( ShadowParticle.CURSE, 6 );
			}
		}
		TalentAnnounce.show( hero, Talent.MALICE_RELEASE );
	}

	private static final float[] MALICE_ABSORPTION_PER_ITEM = {0.04f, 0.06f, 0.08f};

	public static float maliceAbsorptionBonus( Hero hero ){
		int rank = hero.pointsInTalent( Talent.MALICE_ABSORPTION );
		if (rank == 0) return 0f;
		return EvilSword.equippedCursedItems( hero, true ) * MALICE_ABSORPTION_PER_ITEM[rank - 1];
	}

	//심안의 물약처럼 완전히 숨은 적(투명망토)도 드러낸다
	public static boolean bladesEyeSees( Hero hero, Char ch ){
		int range = bladesEyeRange( hero );
		return range > 0 && Dungeon.level != null && Dungeon.level.distance( hero.pos, ch.pos ) <= range;
	}

	public static int bladesEyeRange( Hero hero ){
		int rank = hero.pointsInTalent( Talent.BLADES_EYE );
		return rank == 0 ? 0 : rank + 1;
	}

	private static final float[] UNLEASHED_CHANCE = {0.25f, 0.40f, 0.55f};
	public static final int UNLEASHED_RANGE = 2;

	public static void onTurnAction( Hero hero ){
		if (!hero.hasTalent( Talent.UNLEASHED_BLADE ) || !hero.isAlive() || !swordAttack( hero )) return;
		if (Random.Float() >= UNLEASHED_CHANCE[hero.pointsInTalent( Talent.UNLEASHED_BLADE ) - 1]) return;

		ArrayList<Char> targets = unleashedTargets( hero );
		if (targets.isEmpty()) return;

		Char target = Random.element( targets );
		TalentAnnounce.show( hero, Talent.UNLEASHED_BLADE );
		if (target.sprite != null){
			target.sprite.centerEmitter().burst( ShadowParticle.CURSE, 8 );
			Wound.hit( target );
		}
		hero.attack( target );
		if (hero.buff( Talent.BladesWrathExtraAttack.class ) != null) Buff.affect( hero, ExtraSwing.class );
	}

	//마검의 분노가 부른 재공격을 꺼낸다. 대상이 그 사이 쓰러지거나 사라졌으면 버린다
	public static boolean takeExtraAttack( Hero hero, Char target ){
		Talent.BladesWrathExtraAttack extra = hero.buff( Talent.BladesWrathExtraAttack.class );
		if (extra == null) return false;
		extra.detach();
		return hero.isAlive() && target != null && target.isAlive()
				&& target.id() == extra.object && Actor.chars().contains( target );
	}

	//재공격마다 휘두르고, 재공격이 부른 재공격까지 끝나면 done을 부른다
	public static void swingAgain( final Hero hero, final Char target, final Callback done ){
		if (!takeExtraAttack( hero, target )){
			done.call();
			return;
		}
		hero.sprite.attack( target.pos, new Callback() {
			@Override
			public void call() {
				hero.attack( target );
				swingAgain( hero, target, done );
			}
		} );
	}

	//턴을 쓰는 재공격. 플레이어가 하던 행동보다 먼저 한다. 던져서 맞혔거나 닿지 않으면 마검을 던지고,
	//대상이 사라졌거나 보이지 않거나 던질 길이 막혔으면 버린다. 시작했으면 true
	public static boolean strikeReserved( Hero hero ){
		Talent.BladesWrathReservedAttack reserved = hero.buff( Talent.BladesWrathReservedAttack.class );
		if (reserved == null) return false;

		Actor found = Actor.findById( reserved.object );
		if (found instanceof Char){
			Char target = (Char) found;
			EvilSword sword = swordAttack( hero ) ? sword( hero ) : null;
			if (target.isAlive() && target.alignment != Char.Alignment.ALLY
					&& target.invisible <= 0 && hero.fieldOfView[target.pos]){
				if (!reserved.thrown && hero.canAttack( target )){
					reserved.detach();
					hero.interrupt();
					hero.curAction = new HeroAction.Attack( target );
					//눌러서 고른 행동처럼 차례를 놓아야 한다. 안 놓으면 멈춘 액터 스레드를 GameScene이 깨우지 못한다
					hero.next();
					return true;
				}
				if (sword != null && new Ballistica( hero.pos, target.pos, Ballistica.PROJECTILE ).collisionPos == target.pos){
					hero.interrupt();
					new HexbladeAbilities.InescapableBlade().throwAgain( hero, sword, target );
					return true;
				}
			}
		}
		reserved.detach();
		return false;
	}

	//시간을 쓰는 도중처럼 휘두름이 끝나기를 기다릴 수 없는 곳에서 나온 재공격. 다른 것이 움직이기 전에 휘두른다
	public static class ExtraSwing extends Buff {

		{
			actPriority = VFX_PRIO;
		}

		@Override
		public boolean act() {
			detach();
			Talent.BladesWrathExtraAttack extra = target.buff( Talent.BladesWrathExtraAttack.class );
			Actor enemy = extra == null ? null : Actor.findById( extra.object );
			if (!(enemy instanceof Char)) {
				if (extra != null) extra.detach();
				return true;
			}
			swingAgain( (Hero) target, (Char) enemy, new Callback() {
				@Override
				public void call() {
					next();
				}
			} );
			return false;
		}
	}

	//체력바가 있는 대상은 아군, 중립, 상점 주인까지 모두. 벽 너머도 벤다
	public static ArrayList<Char> unleashedTargets( Hero hero ){
		ArrayList<Char> targets = new ArrayList<>();
		for (Char ch : Actor.chars()){
			if (ch != hero && ch.isAlive() && !Char.hasProp( ch, Char.Property.OBJECT )
					&& Dungeon.level.distance( hero.pos, ch.pos ) <= UNLEASHED_RANGE){
				targets.add( ch );
			}
		}
		return targets;
	}

	private static final int[] DEVOURING_MAW_PERCENT = {3, 5, 7, 10};
	private static final float[] NOTHING_WASTED_SHARE = {0.25f, 0.30f, 0.35f, 0.40f};
	private static final float[] NOTHING_WASTED_CAP = {0.03f, 0.04f, 0.05f, 0.06f};

	//Char.attack이 마검 타격의 피해를 준 뒤 부른다. wasEnemy는 맞기 전의 적 여부
	public static void afterSwordHit( Hero hero, Char enemy, boolean wasEnemy ){
		if (!swordAttack( hero )) return;

		gatherMalice( hero );

		if (enemy.isAlive()){
			if (hero.hasTalent( Talent.CONDEMNATION_BRAND ) && isEnemy( enemy )){
				CondemnationBrand curse = Buff.prolong( enemy, CondemnationBrand.class, CondemnationBrand.DURATION );
				curse.stacks = Math.min( CondemnationBrand.MAX_STACKS, curse.stacks + 1 );
			}
			if (hero.hasTalent( Talent.DEVOURING_MAW ) && wasEnemy && !Char.isBoss( enemy )
					&& !(enemy instanceof CrystalGuardian && ((CrystalGuardian) enemy).recovering())
					&& enemy.HP * 100 <= enemy.HT * DEVOURING_MAW_PERCENT[hero.pointsInTalent( Talent.DEVOURING_MAW ) - 1]){
				enemy.lastOverkill = 0;
				enemy.HP = 0;
				MawBite.bite( enemy );
				//수정 수호자는 죽지 않고 쓰러져 회복한다. 다른 적에게도 isAlive()를 물으면 놀 병정이 분노해 버틴다
				if (!(enemy instanceof CrystalGuardian) || !enemy.isAlive()) enemy.die( hero );
				TalentAnnounce.show( hero, Talent.DEVOURING_MAW );
			}
		}

		if (enemy.isSlain() && wasEnemy){
			onSwordKill( hero, enemy );
		}
	}

	private static void gatherMalice( Hero hero ){
		if (!hero.hasTalent( Talent.MALICE_RELEASE )) return;
		Buff.affect( hero, MaliceGauge.class ).add( MALICE_PER_HIT );
		Item.updateQuickslot();
	}

	//사기 방출, 업보, 죄의 전가, 저주의 심판 같은 마검의 마법 피해로 처치한 것도 마검 처치다
	public static void onSwordMagicKill( Char enemy ){
		Hero hero = Dungeon.hero;
		if (hero != null && hero.isAlive()) onSwordKill( hero, enemy );
	}

	private static void onSwordKill( Hero hero, Char enemy ){
		boolean gives = !(enemy instanceof Mob) || ((Mob) enemy).countsForTalentStacks();
		if (hero.hasTalent( Talent.NOTHING_WASTED ) && hero.isAlive() && gives){
			int rank = hero.pointsInTalent( Talent.NOTHING_WASTED );
			int heal = Math.round( Math.min( enemy.lastOverkill * NOTHING_WASTED_SHARE[rank - 1], hero.HT * NOTHING_WASTED_CAP[rank - 1] ) );
			heal = DebtLedger.Debt.heal( hero, heal );
			if (heal > 0){
				hero.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( heal ), FloatingText.HEALING );
			}
		}

		if (hero.hasTalent( Talent.SOUL_HARVEST ) && gives){
			int stacksGained = enemy instanceof Mob ? ((Mob) enemy).talentStackValue() : 1;
			Buff.affect( hero, Talent.SoulHarvestStacks.class ).add( stacksGained );
		}
	}

	public static boolean wasEnemy( Char enemy ){
		return enemy.isFoe()
				|| (enemy instanceof Mimic && enemy.alignment == Char.Alignment.NEUTRAL);
	}

	private static final float[] CONDEMNATION_BRAND_PER_STACK = {0.04f, 0.05f, 0.06f, 0.07f};

	public static float condemnationBrandBonus( Char target ){
		CondemnationBrand curse = target.buff( CondemnationBrand.class );
		Hero hero = Dungeon.hero;
		if (curse == null || hero == null || !hero.hasTalent( Talent.CONDEMNATION_BRAND )) return 0f;
		return curse.stacks * CONDEMNATION_BRAND_PER_STACK[hero.pointsInTalent( Talent.CONDEMNATION_BRAND ) - 1];
	}

	//티르빙의 공격은 특성 합(TalentDamage)에 더하므로 여기서 다시 곱하지 않는다
	public static float incomingFactor( Char target, Object src ){
		if (src instanceof Hero) return 1f;
		return 1f + condemnationBrandBonus( target );
	}

	public static class CondemnationBrand extends FlavourBuff {
		{ type = buffType.NEGATIVE; announced = true; }

		public static final float DURATION = 3f;
		public static final int MAX_STACKS = 3;

		public int stacks = 0;

		@Override
		public int icon() { return BuffIndicator.HEX; }
		@Override
		public int talentIcon() { return Talent.CONDEMNATION_BRAND.icon(); }
		@Override
		public String iconTextDisplay() { return Integer.toString( stacks ); }
		@Override
		public float iconFadePercent() { return Math.max( 0, (DURATION - visualcooldown()) / DURATION ); }
		@Override
		public String desc() {
			return Messages.get( this, "desc", stacks, MAX_STACKS, Math.round( condemnationBrandBonus( target ) * 100 ), dispTurns() );
		}

		private static final String STACKS = "stacks";
		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( STACKS, stacks );
		}
		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			stacks = bundle.getInt( STACKS );
		}
	}

	public static final float KARMA_DURATION = 5f;
	public static final float KARMA_COOLDOWN = 200f;
	private static final float[] KARMA_SHARE = {0.5f, 0.65f, 0.8f, 1f};

	public static float karmaShare( Hero hero ){
		return KARMA_SHARE[Math.max( 1, hero.pointsInTalent( Talent.MOUNTING_KARMA ) ) - 1];
	}

	public static void markKarma( Char target ){
		Karma karma = target.buff( Karma.class );
		if (karma == null){
			karma = Buff.affect( target, Karma.class, KARMA_DURATION );
		} else {
			Buff.prolong( target, Karma.class, KARMA_DURATION );
		}
		karma.share = karmaShare( Dungeon.hero );
		if (karma.attached() && target.sprite != null) target.sprite.centerEmitter().burst( ShadowParticle.CURSE, 8 );
	}

	//터지는 업보 자신은 세지 않는다
	public static void onDamaged( Char target, int damage, Object src ){
		if (damage <= 0 || src instanceof KarmaBurst) return;
		Karma karma = target.buff( Karma.class );
		if (karma != null) karma.stored += damage;
	}

	public static class Karma extends FlavourBuff {
		{ type = buffType.NEGATIVE; announced = true; }

		public int stored = 0;

		//특성이 꺼진 동안 끝나도 줄지 않게 새길 때 정해 둔다. -1이면 적어 두지 않은 옛 세이브
		private float share = -1f;

		private float share() {
			if (share != -1f) return share;
			return Dungeon.hero == null ? 0f : karmaShare( Dungeon.hero );
		}

		@Override
		public boolean act() {
			burst();
			return super.act();
		}

		private void burst(){
			int damage = Math.round( stored * share() );
			stored = 0;
			if (damage > 0 && target.isAlive()){
				if (target.sprite != null) target.sprite.centerEmitter().burst( ShadowParticle.UP, 10 );
				target.damage( damage, new KarmaBurst() );
			}
		}

		@Override
		public int icon() { return BuffIndicator.HEX; }
		@Override
		public int talentIcon() { return Talent.MOUNTING_KARMA.icon(); }
		@Override
		public String iconTextDisplay() { return Integer.toString( stored ); }
		@Override
		public float iconFadePercent() { return Math.max( 0, (KARMA_DURATION - visualcooldown()) / KARMA_DURATION ); }
		@Override
		public String desc() {
			return Messages.get( this, "desc", stored, Math.round( share() * 100 ), dispTurns() );
		}

		private static final String STORED = "stored";
		private static final String SHARE = "share";
		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( STORED, stored );
			bundle.put( SHARE, share );
		}
		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			stored = bundle.getInt( STORED );
			share = bundle.contains( SHARE ) ? bundle.getFloat( SHARE ) : -1f;
		}
	}

	//저주의 심판이 쓰는 "티르빙이 마지막으로 공격한 적". 빗나간 공격도 센다
	public static void onHeroAttacks( Hero hero, Char enemy ){
		if (enemy == null || enemy == hero) return;
		LastStruck last = Buff.affect( hero, LastStruck.class );
		if (last.object != enemy.id()) {
			Actor previous = Actor.findById( last.object );
			if (previous instanceof Char) Buff.detach( (Char) previous, JudgmentMark.class );
			last.object = enemy.id();
		}
		if (hero.hasTalent( Talent.CURSED_JUDGMENT ) && isEnemy( enemy )){
			Buff.affect( enemy, JudgmentMark.class );
		}
	}

	public static Char lastStruck( Hero hero ){
		LastStruck last = hero.buff( LastStruck.class );
		if (last == null) return null;
		Actor actor = Actor.findById( last.object );
		return actor instanceof Char && ((Char) actor).isAlive() ? (Char) actor : null;
	}

	public static class LastStruck extends Buff {
		{ revivePersists = true; }

		public int object = -1;

		private static final String OBJECT = "object";
		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( OBJECT, object );
		}
		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			object = bundle.getInt( OBJECT );
		}
	}

	private static final float[] TRANSFERRED_SIN_SHARE = {0.5f, 0.65f, 0.8f, 1f};
	private static final float[] BLADES_WILL_COOLDOWN = {200f, 150f, 100f};

	public static float bladesWillCooldown( Hero hero ){
		return BLADES_WILL_COOLDOWN[Math.max( 1, hero.pointsInTalent( Talent.BLADES_WILL ) ) - 1];
	}

	private static final float[] TRANSFERRED_SIN_COOLDOWN = {400f, 350f, 300f, 250f};

	public static float transferredSinCooldown( Hero hero ){
		return TRANSFERRED_SIN_COOLDOWN[Math.max( 1, hero.pointsInTalent( Talent.TRANSFERRED_SIN ) ) - 1];
	}

	public static int transferSin( Hero hero, int damage, Object src ){
		if (src instanceof Hunger || !hero.hasTalent( Talent.TRANSFERRED_SIN )
				|| hero.buff( TransferredSinCooldown.class ) != null) return damage;
		int survivable = hero.healthWithShields() - 1;
		if (damage <= survivable) return damage;

		//적이 직접 친 공격만 출처가 그 적이다. 몹의 마법 탄환, 함정, 가스는 출처가 캐릭터가 아니라 버티기만 한다
		if (src instanceof Char && src != hero && ((Char) src).isAlive()){
			Char receiver = (Char) src;
			int passed = Math.round( (damage - survivable) * TRANSFERRED_SIN_SHARE[hero.pointsInTalent( Talent.TRANSFERRED_SIN ) - 1] );
			if (passed > 0){
				receiver.damage( passed, new SinTransfer() );
				if (receiver.sprite != null) receiver.sprite.centerEmitter().burst( ShadowParticle.CURSE, 10 );
			}
		}
		Buff.affect( hero, TransferredSinCooldown.class, transferredSinCooldown( hero ) );
		TalentAnnounce.show( hero, Talent.TRANSFERRED_SIN );
		return Math.max( 0, survivable );
	}

	public static class TransferredSinCooldown extends FlavourBuff {
		public int icon() { return BuffIndicator.TIME; }
		@Override
		public int talentIcon() { return Talent.TRANSFERRED_SIN.icon(); }
		@Override
		public boolean greyTalentIcon() { return true; }
		public float iconFadePercent() { return Math.max( 0, visualcooldown() / transferredSinCooldown( (Hero) target ) ); }
	}

	private static final float[] ABSOLUTION_CHANCE = {0.10f, 0.15f, 0.20f, 0.25f};

	//사면하면 이번 타격의 피해는 주지 않는다
	public static boolean absolve( Hero hero, Char enemy, int damage ){
		if (!hero.hasTalent( Talent.ABSOLUTION ) || !swordAttack( hero )) return false;
		if (!(enemy instanceof Mob) || !isEnemy( enemy )
				|| Char.isBoss( enemy ) || Char.hasProp( enemy, Char.Property.ELITE )) return false;
		if (damage < enemy.HP + enemy.shielding() || enemy.isImmune( Absolved.class )) return false;
		if (Random.Float() >= ABSOLUTION_CHANCE[hero.pointsInTalent( Talent.ABSOLUTION ) - 1]) return false;

		Mob mob = (Mob) enemy;
		mob.HP = Math.max( 1, Math.round( mob.HT * Absolved.START_HEALTH ) );
		AllyBuff.affectAndLoot( mob, hero, Absolved.class );
		if (mob.buff( Absolved.class ) == null) return false;
		onCharDied( mob );
		if (mob.sprite != null){
			mob.sprite.showStatus( CharSprite.POSITIVE, Messages.get( HexbladeTalents.class, "absolved" ) );
		}
		TalentAnnounce.show( hero, Talent.ABSOLUTION );
		gatherMalice( hero );
		return true;
	}

	public static class Absolved extends AllyBuff {
		{ type = buffType.POSITIVE; announced = true; }

		public static final float START_HEALTH = 0.5f;
		public static final float DECAY = 0.05f;

		private float buildToDamage = 0f;

		@Override
		public boolean act() {
			buildToDamage += target.HT * DECAY;
			int damage = (int) buildToDamage;
			buildToDamage -= damage;
			if (damage > 0) target.damage( damage, this );
			spend( TICK );
			return true;
		}

		@Override
		public void fx( boolean on ) {
			if (on) target.sprite.add( CharSprite.State.DARKENED );
			else if (target.invisible == 0) target.sprite.remove( CharSprite.State.DARKENED );
		}

		@Override
		public int icon() { return BuffIndicator.CORRUPT; }
		@Override
		public int talentIcon() { return Talent.ABSOLUTION.icon(); }
		@Override
		public String desc() {
			return Messages.get( this, "desc", Math.round( DECAY * 100 ) );
		}

		private static final String BUILD = "build";
		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( BUILD, buildToDamage );
		}
		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			buildToDamage = bundle.getFloat( BUILD );
		}
	}

	private static final float[] CURSED_JUDGMENT_POWER = {0.15f, 0.20f, 0.25f, 0.35f};

	public static int cursedJudgmentDamage( Hero hero ){
		int rank = Math.max( 1, hero.pointsInTalent( Talent.CURSED_JUDGMENT ) );
		return Math.round( swordAverage( hero ) * CURSED_JUDGMENT_POWER[rank - 1] );
	}

	public static void onHeroEvaded( Hero hero, Char attacker ){
		if (!hero.hasTalent( Talent.CURSED_JUDGMENT ) || !attacker.isAlive() || lastStruck( hero ) != attacker) return;

		int damage = cursedJudgmentDamage( hero );
		if (damage <= 0) return;
		if (attacker.sprite != null && attacker.sprite.parent != null){
			PointF sky = attacker.sprite.center();
			sky.y -= 40;
			attacker.sprite.parent.addToFront( new Lightning( sky, attacker.sprite.center(), null ) );
		}
		Sample.INSTANCE.play( Assets.Sounds.LIGHTNING );
		attacker.damage( damage, new JudgmentBolt() );
		TalentAnnounce.show( hero, Talent.CURSED_JUDGMENT );
	}

	public static class JudgmentMark extends Buff {
		{ type = buffType.NEGATIVE; }

		@Override
		public boolean act() {
			Hero hero = Dungeon.hero;
			if (hero == null || !hero.hasTalent( Talent.CURSED_JUDGMENT ) || lastStruck( hero ) != target) detach();
			else spend( TICK );
			return true;
		}

		@Override
		public int icon() { return BuffIndicator.MARK; }
		@Override
		public int talentIcon() { return Talent.CURSED_JUDGMENT.icon(); }
		@Override
		public String desc() {
			Hero hero = Dungeon.hero;
			return Messages.get( this, "desc", hero == null ? 0 : cursedJudgmentDamage( hero ) );
		}
	}

	private static final float[] DEFERRED_LIMIT = {0.25f, 0.20f, 0.20f, 0.15f};
	private static final int[] DEFERRED_TURNS = {3, 3, 5, 5};

	public static int deferJudgment( Hero hero, int damage, Object src ){
		if (src instanceof Hunger || src instanceof DeferredJudgment || !hero.hasTalent( Talent.DEFERRED_JUDGMENT )) return damage;
		int rank = hero.pointsInTalent( Talent.DEFERRED_JUDGMENT );
		int limit = Math.round( hero.HT * DEFERRED_LIMIT[rank - 1] );
		if (damage <= limit) return damage;

		DeferredJudgment judgment = Buff.affect( hero, DeferredJudgment.class );
		if (!judgment.attached()) return damage;
		judgment.add( damage - limit, DEFERRED_TURNS[rank - 1], deferredSource( src ) );
		TalentAnnounce.show( hero, Talent.DEFERRED_JUDGMENT );
		return limit;
	}

	//피해를 준 것이 캐릭터가 아니면(폭탄, 광선 등) 보스전 중에는 그 보스의 몫으로 친다
	private static int deferredSource( Object src ){
		if (src instanceof Char) return ((Char) src).id();
		if (Dungeon.level != null && Dungeon.level.locked){
			for (Mob mob : Dungeon.level.mobs){
				if (mob.isAlive() && Char.isBoss( mob )) return mob.id();
			}
		}
		return -1;
	}

	public static void onCharDied( Char ch ){
		Hero hero = Dungeon.hero;
		if (hero != null && ch != hero){
			DeferredJudgment deferred = hero.buff( DeferredJudgment.class );
			if (deferred != null) deferred.forgive( ch.id() );
		}
	}

	public static class DeferredJudgment extends Buff implements Buff.DelayedDamage {
		{ type = buffType.NEGATIVE; announced = true; }

		//몫마다 {남은 피해, 남은 턴, 피해를 준 것의 id}
		//버프 줄이 남은 피해를 세는 동안에도 턴 스레드가 넣고 뺀다
		private final CopyOnWriteArrayList<int[]> shares = new CopyOnWriteArrayList<>();

		public void add( int damage, int turns, int source ){
			//첫 몫은 맞은 다음 턴에 받는다. attachTo()는 세이브를 불러올 때도 불려 거기서 미루면 안 됨
			if (shares.isEmpty()) spend( TICK );
			shares.add( new int[]{damage, turns, source} );
		}

		public void forgive( int source ){
			if (source < 0) return;
			for (int[] share : shares.toArray( new int[0][] )){
				if (share[2] == source) shares.remove( share );
			}
			if (shares.isEmpty()) detach();
		}

		public int pending(){
			int sum = 0;
			for (int[] share : shares) sum += share[0];
			return sum;
		}

		@Override
		public boolean act() {
			int damage = 0;
			for (int[] share : shares.toArray( new int[0][] )){
				int part = (int) Math.ceil( share[0] / (float) share[1] );
				damage += part;
				share[0] -= part;
				share[1]--;
				if (share[0] <= 0 || share[1] <= 0) shares.remove( share );
			}
			if (shares.isEmpty()) detach();
			else spend( TICK );
			if (damage > 0 && target.isAlive()){
				target.damage( damage, this );
				if (!target.isAlive() && target == Dungeon.hero){
					Dungeon.fail( this );
					dev.catailog.vanisheddungeon.utils.GLog.n( Messages.get( this, "ondeath" ) );
				}
			}
			return true;
		}

		@Override
		public int icon() { return BuffIndicator.DEFERRED; }
		@Override
		public int talentIcon() { return Talent.DEFERRED_JUDGMENT.icon(); }
		@Override
		public String iconTextDisplay() { return Integer.toString( pending() ); }
		@Override
		public String desc() {
			return Messages.get( this, "desc", pending() );
		}

		@Override
		public int totalIncomingDMG() {
			return pending();
		}

		private static final String SHARES = "shares";
		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			int[][] now = shares.toArray( new int[0][] );
			int[] flat = new int[now.length * 3];
			for (int i = 0; i < now.length; i++){
				System.arraycopy( now[i], 0, flat, i * 3, 3 );
			}
			bundle.put( SHARES, flat );
		}
		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			shares.clear();
			int[] flat = bundle.getIntArray( SHARES );
			for (int i = 0; i + 2 < flat.length; i += 3){
				shares.add( new int[]{flat[i], flat[i + 1], flat[i + 2]} );
			}
		}
	}

	private static final float[] ONE_FLESH_PER_LEVEL = {0.5f, 1f, 1.5f, 2f};

	public static int oneFleshHealth( Hero hero ){
		int rank = hero.pointsInTalent( Talent.ONE_FLESH );
		EvilSword sword = sword( hero );
		if (rank == 0 || sword == null) return 0;
		return Math.round( sword.level() * ONE_FLESH_PER_LEVEL[rank - 1] );
	}

	private static final float[] INESCAPABLE_POWER = {1.5f, 2f, 2.5f, 3f};
	public static final float INESCAPABLE_COOLDOWN = 100f;

	public static float inescapablePower( Hero hero ){
		return INESCAPABLE_POWER[Math.max( 1, hero.pointsInTalent( Talent.INESCAPABLE_BLADE ) ) - 1];
	}

	private static final int[] FIENDISH_BLOOD_TURNS = {3, 4, 5, 6};
	public static final float FIENDISH_BLOOD_COOLDOWN = 200f;

	public static int fiendishBloodTurns( Hero hero ){
		return FIENDISH_BLOOD_TURNS[Math.max( 1, hero.pointsInTalent( Talent.FIENDISH_BLOOD ) ) - 1];
	}

	//흉검의 피가 흐르는 동안 마검 공격은 같은 대상을 한 번 더 벤다. 첫 공격에 쓰러졌으면 벨 것이 없다
	public static boolean strikesTwice( Hero hero, Char target ){
		return hero.isAlive() && hero.buff( FiendishBlood.class ) != null && swordAttack( hero )
				&& target != null && target.isAlive();
	}

	public static class FiendishBlood extends FlavourBuff {
		{ type = buffType.POSITIVE; announced = true; }

		@Override
		public int icon() { return BuffIndicator.FURY; }
		@Override
		public int talentIcon() { return Talent.FIENDISH_BLOOD.icon(); }
		@Override
		public float iconFadePercent() {
			float total = Dungeon.hero == null ? 1f : fiendishBloodTurns( Dungeon.hero );
			return Math.max( 0, (total - visualcooldown()) / total );
		}
		@Override
		public void fx( boolean on ) {
			if (on) target.sprite.add( CharSprite.State.BLOOD_PULSE );
			else target.sprite.remove( CharSprite.State.BLOOD_PULSE );
		}
		@Override
		public String desc() {
			return Messages.get( this, "desc", dispTurns() );
		}
	}

	public static void damageBonus( Hero hero, Char enemy, TalentDamage bonus ){
		if (enemy != null) bonus.add( condemnationBrandBonus( enemy ) );
	}
}
