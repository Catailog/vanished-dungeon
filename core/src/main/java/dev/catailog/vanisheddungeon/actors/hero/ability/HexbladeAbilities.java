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
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Invisibility;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.HexbladeTalents;
import dev.catailog.vanisheddungeon.actors.hero.QuickCast;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.effects.particles.ShadowParticle;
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

					hero.busy();
					hero.sprite.zap( target.pos );
					final int landed = target.pos;
					((MissileSprite) hero.sprite.parent.recycle( MissileSprite.class )).reset( hero.sprite, target.sprite, sword, new Callback() {
						@Override
						public void call() {
							land( hero, target );
							flyBack( hero, sword, landed );
						}
					} );
				}
			} );
		}

		public void land( Hero hero, Char target ) {
			hero.attack( target, HexbladeTalents.inescapablePower( hero ), 0f, 1f );
			Invisibility.dispel();
		}

		//되돌아온 마검을 잡을 때 행동이 끝나므로, 날아갔다 돌아오는 동안 다른 행동이 끼어들지 않는다
		private void flyBack( final Hero hero, EvilSword sword, int from ) {
			((MissileSprite) hero.sprite.parent.recycle( MissileSprite.class )).reset( from, hero.sprite, sword, new Callback() {
				@Override
				public void call() {
					caught( hero );
				}
			} );
		}

		public void caught( Hero hero ) {
			finish( hero, 1f );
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
					if (target == null || target == hero || target.alignment != Char.Alignment.ENEMY) {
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
