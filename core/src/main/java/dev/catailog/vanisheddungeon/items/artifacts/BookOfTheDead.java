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
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.HasAttacker;
import dev.catailog.vanisheddungeon.actors.buffs.RatForm;
import dev.catailog.vanisheddungeon.actors.hero.GravekeeperTalents;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.actors.hero.gravekeeper.BookSpell;
import dev.catailog.vanisheddungeon.items.rings.RingOfEnergy;
import dev.catailog.vanisheddungeon.journal.Catalog;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.utils.GLog;
import dev.catailog.vanisheddungeon.windows.WndBookSpells;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

public class BookOfTheDead extends Artifact implements HasAttacker {

	@Override
	public Char attacker() {
		return Dungeon.hero;
	}

	public static final int BASE_CAP = 8;

	public static final float TURNS_PER_USAGE = 25f;

	{
		image = ItemSpriteSheet.ARTIFACT_GRAVE_BOOK;

		exp = 0;
		levelCap = 10;

		charge = BASE_CAP;
		partialCharge = 0;
		chargeCap = BASE_CAP;

		defaultAction = AC_CAST;

		unique = true;
		indestructible = true;
		bones = false;
	}

	public static final String AC_CAST = "CAST";

	public int temper = 0;
	public int patch = 0;
	public int offering = 0;
	public int spirit = 0;
	public int levy = 0;
	public int cloak = 0;
	public boolean autoGather = false;

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		if (isEquipped( hero ) && (!cursed || curseNullified()) && !RatForm.isRat(hero)) {
			actions.add( AC_CAST );
		}
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {

		super.execute( hero, action );

		if (action.equals( AC_CAST ) && !RatForm.blocksItems( hero )) {

			if (!isEquipped( hero )) GLog.w( Messages.get( Artifact.class, "need_to_equip" ) );
			else if (cursed && !curseNullified()) GLog.w( Messages.get( this, "cursed" ) );
			else GameScene.show( new WndBookSpells( this, hero, false ) );

		}
	}

	public boolean canCast( Hero hero, BookSpell spell ) {
		return cannotText( hero, spell ) == null;
	}

	public String cannotText( Hero hero, BookSpell spell ) {
		String why = RatForm.blockText( hero );
		if (why != null) return why;
		if (!isEquipped( hero )) return Messages.get( this, "not_worn", spell.name() );
		if (cursed && !curseNullified()) return Messages.get( this, "cursed" );
		why = spell.cannotText( hero );
		if (why == null && charge < spell.usageNeeded( hero )) {
			why = Messages.get( this, "no_charge", spell.name(), spell.usageNeeded( hero ), charge );
		}
		return why;
	}

	public int usage() {
		return charge;
	}

	public int capacity() {
		return chargeCap;
	}

	public int computeCap() {
		return computeCap( Dungeon.hero );
	}

	private int computeCap( Hero hero ) {
		return BASE_CAP + level() + GravekeeperTalents.thickeningBonus( hero )
				+ GravekeeperTalents.cloakCapBonus( hero, this );
	}

	public void updateCap() {
		updateCap( Dungeon.hero );
	}

	//불러올 때는 Dungeon.hero가 아직 비어 있어서 불러오는 영웅을 직접 받음
	public void updateCap( Hero hero ) {
		chargeCap = computeCap( hero );
		//쥐인 동안은 특성이 꺼져 상한이 낮아지지만, 잠깐이라 이미 모은 충전량은 남긴다
		if (hero != null && RatForm.isRat( hero )) chargeCap = Math.max( chargeCap, charge );
		if (charge > chargeCap) charge = chargeCap;
	}

	public void spendUsage( int amount ) {
		charge = Math.max( 0, charge - amount );
		updateQuickslot();
		GravekeeperTalents.refreshSight( Dungeon.hero );
	}

	public int gain( int amount ) {
		updateCap();
		int before = charge;
		charge = Math.min( chargeCap, charge + amount );
		if (charge >= chargeCap) partialCharge = 0;
		updateQuickslot();
		GravekeeperTalents.refreshSight( Dungeon.hero );
		return charge - before;
	}

	private int corpsesToGrow() {
		return (level() + 1) * 3;
	}

	@Override
	public String desc() {
		String desc = super.desc();
		if (level() < levelCap) {
			desc += "\n\n" + Messages.get( this, "desc_growth", corpsesToGrow(), level() + 1, exp );
		}
		if (Dungeon.hero != null && Dungeon.hero.hasTalent( Talent.SOUL_LEVY ) && GravekeeperTalents.levyKills() > 1) {
			desc += "\n\n" + Messages.get( this, "desc_levy", GravekeeperTalents.levyKills(), GravekeeperTalents.levyGain(), levy );
		}
		return desc;
	}

	public void gatherCorpse( int amount, boolean natural ) {
		gain( amount );

		if (natural) {
			exp++;
			if (level() < levelCap && exp >= corpsesToGrow()) {
				exp -= corpsesToGrow();
				level( level() + 1 );
				Catalog.countUse( getClass() );
				updateCap();
				GLog.p( Messages.get( this, "levelup" ) );
			}
		}
		updateQuickslot();
	}

	@Override
	protected ArtifactBuff passiveBuff() {
		return new BookRecharge();
	}

	@Override
	public void charge( Hero target, float amount ) {
		if ((cursed && !curseNullified()) || RatForm.isRat(target)) return;

		if (charge < chargeCap) {
			partialCharge += amount / TURNS_PER_USAGE;
			while (partialCharge >= 1f) {
				charge++;
				partialCharge--;
			}
			if (charge >= chargeCap) {
				partialCharge = 0;
				charge = chargeCap;
			}
			updateQuickslot();
		}
	}

	private static final String TEMPER = "temper";
	private static final String PATCH = "patch";
	private static final String OFFERING = "offering";
	private static final String SPIRIT = "spirit";
	private static final String LEVY = "levy";
	private static final String CLOAK = "cloak";
	private static final String AUTO_GATHER = "auto_gather";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( TEMPER, temper );
		bundle.put( PATCH, patch );
		bundle.put( OFFERING, offering );
		bundle.put( SPIRIT, spirit );
		bundle.put( LEVY, levy );
		bundle.put( CLOAK, cloak );
		bundle.put( AUTO_GATHER, autoGather );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		temper = bundle.getInt( TEMPER );
		patch = bundle.getInt( PATCH );
		offering = bundle.getInt( OFFERING );
		spirit = bundle.getInt( SPIRIT );
		levy = bundle.getInt( LEVY );
		cloak = bundle.getInt( CLOAK );
		autoGather = bundle.getBoolean( AUTO_GATHER );
		//상한은 영웅 특성에 따라 달라서 여기서는 저장된 충전량을 그대로 두고,
		//영웅이 소지품까지 다 불러온 뒤 Hero.restoreFromBundle에서 상한을 맞춤
		chargeCap = BASE_CAP + level();
		charge = bundle.getInt( "charge" );
	}

	public class BookRecharge extends ArtifactBuff {

		@Override
		public boolean act() {
			updateCap();

			if (autoGather && target instanceof Hero && target.isAlive() && (!cursed || curseNullified())
					&& !RatForm.isRat(target)) {
				GravekeeperTalents.autoGather( (Hero) target );
			}

			if (charge < chargeCap && works( target )) {
				if (recharges( target )) {
					float speed = 1f + (RingOfEnergy.artifactChargeMultiplier( target ) - 1f)
							+ GravekeeperTalents.rechargeBonus( (Hero) target, BookOfTheDead.this );
					partialCharge += speed / TURNS_PER_USAGE;
				}

				while (partialCharge >= 1) {
					charge++;
					partialCharge -= 1;
					if (charge >= chargeCap) {
						partialCharge = 0;
						charge = chargeCap;
					}
				}
			} else {
				partialCharge = 0;
			}

			updateQuickslot();
			//영혼 시야가 주는 시야는 책의 usage를 따라가는데, 영웅이 대기만 해도 usage가 변함
			GravekeeperTalents.refreshSight( (Hero) target );

			spend( TICK );

			return true;
		}
	}
}
