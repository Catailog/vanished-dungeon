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
import dev.catailog.vanisheddungeon.actors.buffs.RatForm;
import dev.catailog.vanisheddungeon.actors.hero.GamblerTalents;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.rings.RingOfEnergy;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfTeleportation;
import dev.catailog.vanisheddungeon.journal.Catalog;
import dev.catailog.vanisheddungeon.levels.FightZone;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.utils.Random;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;

public class RewindConch extends Artifact {

	{
		image = ItemSpriteSheet.ARTIFACT_CONCH;

		levelCap = 5;

		charge = 1;
		partialCharge = 0;
		chargeCap = 1;

		defaultAction = AC_REWIND;
	}

	public static final String AC_REWIND = "REWIND";

	public static final int REWIND_TURNS = 5;
	private static final float TURNS_PER_CHARGE = 150f;

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		if (isEquipped( hero ) && (!cursed || curseNullified()) && !RatForm.isRat(hero)) {
			actions.add(AC_REWIND);
		}
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute(hero, action);

		if (magicBlocked( hero, action )) return;

		if (action.equals(AC_REWIND)){
			conchMemory memory = hero.buff(conchMemory.class);
			if (!isEquipped(hero) || memory == null) {
				GLog.w( Messages.get(Artifact.class, "need_to_equip") );
			} else if (cursed && !curseNullified()) {
				GLog.w( Messages.get(this, "cursed") );
			} else if (charge < 1) {
				GLog.w( Messages.get(this, "no_charge") );
			} else if (memory.past( hero, REWIND_TURNS ) == null) {
				GLog.w( Messages.get(this, "no_history") );
			} else if (memory.rewind( hero, REWIND_TURNS, true )) {
				charge--;
				if (level() < levelCap) {
					exp++;
					if (exp >= level() + 2) {
						exp = 0;
						upgrade();
						Catalog.countUse(getClass());
						GLog.p( Messages.get(this, "levelup") );
					}
				}
				GLog.i( GLog.ITEM | GLog.DUNGEON, Messages.get(this, "rewound") );
				hero.spendAndNext( 1f );
				updateQuickslot();
			}
		}
	}

	private int maxCharges(){
		return 1 + level();
	}

	@Override
	public void level( int value ) {
		super.level( value );
		chargeCap = maxCharges();
	}

	@Override
	public Item upgrade() {
		super.upgrade();
		chargeCap = maxCharges();
		return this;
	}

	//기록된 턴을 전부 지움. 방금 문이 닫힌 전투에서 되감아 빠져나올 수 없게 함
	public static void clearHistory( Hero hero ){
		if (hero == null) return;
		conchMemory memory = hero.buff(conchMemory.class);
		if (memory != null) memory.history.clear();
	}

	@Override
	public void charge( Hero target, float amount ) {
		if ((cursed && !curseNullified()) || RatForm.isRat(target)) return;
		if (charge < chargeCap) {
			partialCharge += 0.25f*amount;
			while (partialCharge >= 1f) {
				charge++;
				partialCharge--;
			}
			if (charge >= chargeCap) {
				charge = chargeCap;
				partialCharge = 0;
			}
			updateQuickslot();
		}
	}

	@Override
	protected ArtifactBuff passiveBuff() {
		return new conchMemory();
	}

	@Override
	public String desc() {
		String desc = super.desc();

		if (isEquipped( Dungeon.hero )){
			if (cursed && !curseNullified()) {
				desc += "\n\n" + Messages.get(this, "desc_cursed");
			} else {
				desc += "\n\n" + Messages.get(this, "desc_worn", REWIND_TURNS);
			}
		}

		return desc;
	}

	private static class Moment {
		final Level level;
		final int pos;
		final int hp;

		Moment( Hero hero ){
			level = Dungeon.level;
			pos = hero.pos;
			hp = hero.HP;
		}
	}

	public class conchMemory extends ArtifactBuff {

		//오래된 것부터. 저장 안 됨. 게임을 불러오면 층을 이동할 때처럼 기억이 초기화됨
		private final ArrayDeque<Moment> history = new ArrayDeque<>();

		@Override
		public boolean act() {
			Hero hero = (Hero) target;

			if (recharges( hero )) {
				partialCharge += RingOfEnergy.artifactChargeMultiplier(hero) / TURNS_PER_CHARGE;
				while (partialCharge >= 1f) {
					charge++;
					partialCharge--;
				}
				if (charge >= chargeCap) {
					charge = chargeCap;
					partialCharge = 0;
				}
				updateQuickslot();
			}

			history.addLast( new Moment( hero ) );

			if (isCursed() && Random.Float() < procChance(0.01f) && rewind( hero, 1, false )) {
				hero.interrupt();
				history.addLast( new Moment( hero ) );
				GLog.n( GLog.ITEM | GLog.DUNGEON, Messages.get(RewindConch.class, "cursed_rewind") );
			}

			while (history.size() > REWIND_TURNS + 1) history.removeFirst();

			spend( TICK );
			return true;
		}

		Moment past( Hero hero, int turns ){
			Iterator<Moment> it = history.iterator();
			while (it.hasNext()) {
				if (it.next().level != Dungeon.level) it.remove();
			}

			Moment target = null;
			int back = 0;
			for (Iterator<Moment> desc = history.descendingIterator(); desc.hasNext() && back <= turns; back++) {
				target = desc.next();
			}

			if (target == null || (target.pos == hero.pos && hpAt( hero, target ) == hero.HP)) return null;
			return target;
		}

		private int hpAt( Hero hero, Moment moment ){
			return Math.max( 1, Math.min( hero.HT, moment.hp ) );
		}

		//저주로 저절로 되감길 때는 막혀도 알리지 않는다
		boolean rewind( Hero hero, int turns, boolean tellWhyNot ){
			Moment target = past( hero, turns );
			if (target == null) return false;

			if (target.pos != hero.pos) {
				if (FightZone.keepsIn( hero, target.pos )) {
					if (tellWhyNot) GLog.w( FightZone.leaveText() );
					return false;
				}
				if (!ScrollOfTeleportation.canReach( hero, target.pos )
						|| (Dungeon.level.pit[target.pos] && !hero.flying)) {
					if (tellWhyNot) GLog.w( Messages.get(RewindConch.class, "cant_rewind") );
					return false;
				}
				ScrollOfTeleportation.appear( hero, target.pos );
				Dungeon.level.occupyCell( hero );
				Dungeon.observe();
				GameScene.updateFog();
			}
			GamblerTalents.lookAtVow( hero );
			hero.HP = hpAt( hero, target );
			GamblerTalents.forgiveVow( hero );
			DebtLedger.Debt.onRevived( hero );

			history.clear();
			return true;
		}
	}
}
