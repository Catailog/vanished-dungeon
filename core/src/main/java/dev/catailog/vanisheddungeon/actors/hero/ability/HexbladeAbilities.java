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

package dev.catailog.vanisheddungeon.actors.hero.ability;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.AbilityCooldown;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Invisibility;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.HexbladeTalents;
import dev.catailog.vanisheddungeon.actors.hero.QuickCast;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.effects.particles.ShadowParticle;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.weapon.melee.EvilSword;
import dev.catailog.vanisheddungeon.mechanics.Ballistica;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.MissileSprite;
import dev.catailog.vanisheddungeon.ui.HeroIcon;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.utils.Callback;

import java.util.ArrayList;

public class HexbladeAbilities {

	private HexbladeAbilities() {
	}

	public static void addTo( ArrayList<ClassAbility> list ) {
		list.add( new Absorb() );
		list.add( new GraftCurse() );
		list.add( new MaliceRelease() );
		list.add( new InescapableBlade() );
		list.add( new MountingKarma() );
		list.add( new FiendishBlood() );
	}

	private static abstract class SwordAbility extends ClassAbility {

		@Override
		public boolean gains() {
			return false;
		}

		@Override
		public boolean hasTool( Hero hero ) {
			return HexbladeTalents.sword( hero ) != null;
		}

		@Override
		public String missingToolText( Hero hero ) {
			return QuickCast.missingToolText( hero, EvilSword.class,
					QuickCast.needToolText( this, Messages.get( EvilSword.class, "name" ) ) );
		}

		//대기 아이콘은 특성 그림 대신 기술 그림을 회색으로 쓴다
		@Override
		public int icon() {
			return -1;
		}
	}

	//마검의 기본 능력. 특성 없이 처음부터 있다
	public static class Absorb extends SwordAbility {

		@Override
		public Talent talent() {
			return null;
		}

		@Override
		public int heroIcon() {
			return HeroIcon.SWORD_ABSORB;
		}

		@Override
		public boolean extraCan( Hero hero ) {
			return HexbladeTalents.sword( hero ).canAbsorbNow();
		}

		@Override
		public String cannotText( Hero hero ) {
			return Messages.get( EvilSword.class, "absorb_maxed" );
		}

		@Override
		public String desc() {
			EvilSword sword = Dungeon.hero == null ? null : HexbladeTalents.sword( Dungeon.hero );
			return sword == null ? super.desc() : super.desc() + "\n\n" + sword.absorbInfo();
		}

		@Override
		public void use( Hero hero ) {
			HexbladeTalents.sword( hero ).execute( hero, EvilSword.AC_ABSORB );
		}
	}

	public static class GraftCurse extends SwordAbility {

		@Override
		public Talent talent() {
			return Talent.CURSE_GRAFT;
		}

		@Override
		public int heroIcon() {
			return HeroIcon.SWORD_GRAFT;
		}

		@Override
		public boolean extraCan( Hero hero ) {
			return HexbladeTalents.sword( hero ).canGraftNow( hero );
		}

		@Override
		public String cannotText( Hero hero ) {
			return Messages.get( this, "cannot" );
		}

		@Override
		public void use( Hero hero ) {
			HexbladeTalents.sword( hero ).execute( hero, EvilSword.AC_GRAFT );
		}
	}

	public static class MaliceRelease extends SwordAbility {

		@Override
		public Talent talent() {
			return Talent.MALICE_RELEASE;
		}

		@Override
		public int heroIcon() {
			return HeroIcon.MALICE_RELEASE;
		}

		@Override
		public String desc() {
			int damage = Dungeon.hero == null ? 0 : HexbladeTalents.maliceDischargeDamage( Dungeon.hero );
			return Messages.get( this, "desc", HexbladeTalents.MALICE_FULL, damage );
		}

		@Override
		public boolean extraCan( Hero hero ) {
			return HexbladeTalents.malice( hero ) >= HexbladeTalents.MALICE_FULL;
		}

		@Override
		public String cannotText( Hero hero ) {
			return Messages.get( this, "cannot", HexbladeTalents.malice( hero ), HexbladeTalents.MALICE_FULL );
		}

		@Override
		public String badge( Hero hero ) {
			return unlocked( hero ) ? HexbladeTalents.malice( hero ) + "/" + HexbladeTalents.MALICE_FULL : null;
		}

		@Override
		public void use( Hero hero ) {
			hero.sprite.operate( hero.pos );
			HexbladeTalents.dischargeMalice( hero );
			Invisibility.dispel();
			finish( hero, 1f );
		}
	}

	public static class InescapableBlade extends SwordAbility {

		@Override
		public Talent talent() {
			return Talent.INESCAPABLE_BLADE;
		}

		@Override
		public int heroIcon() {
			return HeroIcon.INESCAPABLE_BLADE;
		}

		@Override
		public boolean aims() {
			return true;
		}

		@Override
		protected boolean flies() {
			return true;
		}

		@Override
		protected Ballistica trajectory( Hero hero, int target ) {
			return new Ballistica( hero.pos, target, Ballistica.PROJECTILE );
		}

		@Override
		public float cooldown( Hero hero ) {
			return HexbladeTalents.INESCAPABLE_COOLDOWN;
		}

		@Override
		public String desc() {
			float power = Dungeon.hero == null ? 1.5f : HexbladeTalents.inescapablePower( Dungeon.hero );
			return Messages.get( this, "desc", Math.round( power * 100 ), Math.round( HexbladeTalents.INESCAPABLE_COOLDOWN ) );
		}

		@Override
		public void use( final Hero hero ) {
			selectCell( hero, new CellCallback() {
				@Override
				public void onCell( Integer cell ) {
					if (cell == null || cell == hero.pos) return;
					final EvilSword sword = HexbladeTalents.sword( hero );
					if (sword == null) return;

					int hit = new Ballistica( hero.pos, cell, Ballistica.PROJECTILE ).collisionPos;
					final Char target = Actor.findChar( hit );
					if (target == null || target == hero || target.alignment == Char.Alignment.ALLY) {
						GLog.w( Messages.get( InescapableBlade.this, "rejected" ) );
						return;
					}

					hurl( hero, sword, target, true );
				}
			} );
		}

		//지난 차례에 미뤄 둔 재공격. 미뤄 둔 것은 맞힐 때 지우므로 날아가는 도중에 저장해도 남는다
		public void throwAgain( Hero hero, EvilSword sword, Char target ) {
			hurl( hero, sword, target, false );
		}

		private void hurl( final Hero hero, final EvilSword sword, final Char target, final boolean first ) {
			hero.busy();
			hero.sprite.zap( target.pos );
			final int landed = target.pos;
			((MissileSprite) hero.sprite.parent.recycle( MissileSprite.class )).reset( hero.sprite, target.sprite, sword, new Callback() {
				@Override
				public void call() {
					if (first) land( hero, target );
					else       landAgain( hero, target );
					flyBack( hero, sword, target, landed );
				}
			} );
		}

		public void land( Hero hero, Char target ) {
			hero.attack( target, HexbladeTalents.inescapablePower( hero ), 0f, 1f );
			throwNextTimeToo( hero );
			Invisibility.dispel();
			AbilityCooldown.start( hero, this, cooldown( hero ) );
			Item.updateQuickslot();
			Buff.affect( hero, BladeAway.class );
		}

		public void landAgain( Hero hero, Char target ) {
			Buff.detach( hero, Talent.BladesWrathReservedAttack.class );
			hero.attack( target );
			throwNextTimeToo( hero );
			Invisibility.dispel();
			Buff.affect( hero, BladeAway.class );
		}

		private void throwNextTimeToo( Hero hero ) {
			Talent.BladesWrathReservedAttack reserved = hero.buff( Talent.BladesWrathReservedAttack.class );
			if (reserved != null) reserved.thrown = true;
		}

		private void flyBack( final Hero hero, final EvilSword sword, final Char target, int from ) {
			((MissileSprite) hero.sprite.parent.recycle( MissileSprite.class )).reset( from, hero.sprite, sword, new Callback() {
				@Override
				public void call() {
					if (!caught( hero, target )) hurl( hero, sword, target, false );
				}
			} );
		}

		//마검을 잡았을 때 행동이 끝났는지. 재공격이 나왔으면 끝나지 않고 다시 던진다
		public boolean caught( Hero hero, Char target ) {
			if (HexbladeTalents.takeExtraAttack( hero, target )) return false;
			Buff.detach( hero, BladeAway.class );
			hero.spendAndNext( 1f );
			return true;
		}
	}

	//맞힌 뒤 마검을 다시 잡아 턴을 쓸 때까지 붙어 있다. 그 사이에는 영웅의 차례가 끝나지 않아 움직이지 않으므로,
	//움직이는 것은 도중에 저장한 게임을 이어 할 때뿐이고 그때 쓰지 못한 턴을 쓴다
	public static class BladeAway extends Buff {

		{
			actPriority = VFX_PRIO;
		}

		@Override
		public boolean act() {
			detach();
			Buff.detach( target, Talent.BladesWrathExtraAttack.class );
			((Hero) target).spend( 1f );
			return true;
		}
	}

	public static class MountingKarma extends SwordAbility {

		@Override
		public Talent talent() {
			return Talent.MOUNTING_KARMA;
		}

		@Override
		public int heroIcon() {
			return HeroIcon.MOUNTING_KARMA;
		}

		@Override
		public float cooldown( Hero hero ) {
			return HexbladeTalents.KARMA_COOLDOWN;
		}

		@Override
		public String desc() {
			int share = Dungeon.hero == null ? 50 : Math.round( HexbladeTalents.karmaShare( Dungeon.hero ) * 100 );
			return Messages.get( this, "desc", Math.round( HexbladeTalents.KARMA_DURATION ), share,
					Math.round( HexbladeTalents.KARMA_COOLDOWN ) );
		}

		@Override
		public void use( final Hero hero ) {
			selectCell( hero, new CellCallback() {
				@Override
				public void onCell( Integer cell ) {
					if (cell == null) return;
					Char target = cell >= 0 && cell < Dungeon.level.length() && Dungeon.level.heroFOV[cell] ? Actor.findChar( cell ) : null;
					if (target == null || target == hero || !target.isFoe()) {
						GLog.w( Messages.get( MountingKarma.this, "rejected" ) );
						return;
					}
					HexbladeTalents.markKarma( target );
					hero.sprite.zap( cell );
					finish( hero, 0f );
				}
			} );
		}
	}
	public static class FiendishBlood extends SwordAbility {

		@Override
		public Talent talent() {
			return Talent.FIENDISH_BLOOD;
		}

		@Override
		public int heroIcon() {
			return HeroIcon.FIENDISH_BLOOD;
		}

		@Override
		public float cooldown( Hero hero ) {
			return HexbladeTalents.FIENDISH_BLOOD_COOLDOWN;
		}

		@Override
		public String desc() {
			int turns = Dungeon.hero == null ? 3 : HexbladeTalents.fiendishBloodTurns( Dungeon.hero );
			return Messages.get( this, "desc", turns, Math.round( HexbladeTalents.FIENDISH_BLOOD_COOLDOWN ) );
		}

		@Override
		public void use( Hero hero ) {
			hero.sprite.operate( hero.pos );
			Buff.affect( hero, HexbladeTalents.FiendishBlood.class, HexbladeTalents.fiendishBloodTurns( hero ) );
			hero.sprite.centerEmitter().burst( ShadowParticle.CURSE, 10 );
			finish( hero, 1f );
		}
	}
}
