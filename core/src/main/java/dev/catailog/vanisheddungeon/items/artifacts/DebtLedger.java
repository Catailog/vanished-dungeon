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

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.TestMode;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.RatForm;
import dev.catailog.vanisheddungeon.actors.hero.GamblerTalents;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.effects.FloatingText;
import dev.catailog.vanisheddungeon.journal.Catalog;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import dev.catailog.vanisheddungeon.utils.GLog;
import dev.catailog.vanisheddungeon.windows.WndOptions;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

public class DebtLedger extends Artifact {

	{
		image = ItemSpriteSheet.ARTIFACT_LEDGER;

		levelCap = 10;

		defaultAction = AC_BORROW;
	}

	public static final String AC_BORROW = "BORROW";

	private static final float LOANS_PER_LEVEL = 2f;
	private static final float CURSED_DEBT = 0.1f;

	public enum Kind {
		HEALTH, GOLD, EXP
	}

	private float progress = 0;
	private int lastDepth = 0;
	private static final int NO_FLOOR = Integer.MIN_VALUE;
	private int lastFloor = NO_FLOOR;

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		if (isEquipped( hero ) && (!cursed || curseNullified()) && !RatForm.isRat(hero)) {
			actions.add(AC_BORROW);
		}
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute(hero, action);

		if (magicBlocked( hero, action )) return;

		if (action.equals(AC_BORROW)){
			if (!isEquipped(hero)) {
				GLog.w( Messages.get(Artifact.class, "need_to_equip") );
			} else if (cursed && !curseNullified()) {
				GLog.w( Messages.get(this, "cursed") );
			} else if (hero.buff(Debt.class) != null) {
				GLog.w( Messages.get(this, "in_debt") );
			} else {
				GameScene.show( new WndOptions( new ItemSprite(this),
						Messages.titleCase(name()),
						Messages.get(this, "borrow_prompt"),
						Messages.get(this, "borrow_health", healthLoan( hero )),
						Messages.get(this, "borrow_gold", goldLimit()),
						Messages.get(this, "borrow_exp", expLimit( hero )) ){
					@Override
					protected boolean enabled( int index ) {
						if (index == 0) return healthLoan( Dungeon.hero ) > 0;
						if (index == 2) return !Dungeon.level.sealsExp();
						return true;
					}

					@Override
					protected void onSelect( int index ) {
						if (index >= 0 && index <= 2) borrow( Dungeon.hero, Kind.values()[index] );
					}
				} );
			}
		}
	}

	//저주받지 않은 장부를 착용하고 있으면 최대 레벨을 넘어서도 레벨이 오른다
	public static boolean liftsLevelCap( Hero hero ){
		ledgerRecord ledger = hero.buff(ledgerRecord.class);
		return ledger != null && ledger.isWorking();
	}

	private int healthLimit( Hero hero ){
		return Math.round( hero.HT * (0.2f + 0.05f*level()) );
	}

	private int healthLoan( Hero hero ){
		return Math.min( healthLimit( hero ), hero.HT - hero.HP );
	}

	private int goldLimit(){
		return Math.round( (40 + 10*Dungeon.scalingDepth()) * (1f + 0.2f*level()) );
	}

	private int expLimit( Hero hero ){
		return Math.round( hero.maxExp() * (0.25f + 0.075f*level()) );
	}

	private int limit( Hero hero, Kind kind ){
		switch (kind) {
			case HEALTH: default: return healthLimit( hero );
			case GOLD: return goldLimit();
			case EXP: return expLimit( hero );
		}
	}

	public void borrow( Hero hero, Kind kind ){
		//빌린 경험치로 레벨이 오르면 한도도 커지므로 빌리기 전에 정해 둔다
		int fullLoan = limit( hero, kind );
		int amount;
		if (kind == Kind.HEALTH) {
			amount = healthLoan( hero );
			hero.HP += amount;
			hero.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString(amount), FloatingText.HEALING );
		} else if (kind == Kind.GOLD) {
			amount = goldLimit();
			Dungeon.gold += amount;
			hero.sprite.showStatusWithIcon( CharSprite.GOLD, Integer.toString(amount), FloatingText.GOLD );
		} else {
			amount = expLimit( hero );
			hero.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString(amount), FloatingText.EXPERIENCE );
			hero.earnExp( amount, getClass() );
		}
		Debt.add( hero, kind, amount, fullLoan );
		Sample.INSTANCE.play( Assets.Sounds.GOLD );
		GLog.i( Messages.get(this, "borrowed_" + kind.name().toLowerCase(), amount) );
		hero.sprite.operate( hero.pos );
		hero.spendAndNext( 1f );
		updateQuickslot();
	}

	@Override
	public String status() {
		//그리는 스레드도 부르므로, 두 번 찾으면 그사이 빚이 갚아져 없을 수 있다
		Debt debt = Dungeon.hero == null ? null : Dungeon.hero.buff(Debt.class);
		if (debt != null) {
			return Messages.format( "%d", debt.owed );
		}
		return super.status();
	}

	@Override
	protected ArtifactBuff passiveBuff() {
		return new ledgerRecord();
	}

	@Override
	public String desc() {
		String desc = super.desc();

		if (isEquipped( Dungeon.hero )){
			if (cursed && !curseNullified()) {
				desc += "\n\n" + Messages.get(this, "desc_cursed");
			} else {
				desc += "\n\n" + Messages.get(this, "desc_worn", healthLimit( Dungeon.hero ), goldLimit(),
						expLimit( Dungeon.hero ));
			}
		}

		return desc;
	}

	private static final String PROGRESS = "progress";
	private static final String LAST_DEPTH = "last_depth";
	private static final String LAST_FLOOR = "last_floor";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( PROGRESS, progress );
		bundle.put( LAST_DEPTH, lastDepth );
		bundle.put( LAST_FLOOR, lastFloor );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		progress = bundle.getFloat( PROGRESS );
		lastDepth = bundle.getInt( LAST_DEPTH );
		lastFloor = bundle.contains( LAST_FLOOR ) ? bundle.getInt( LAST_FLOOR ) : NO_FLOOR;
	}

	public class ledgerRecord extends ArtifactBuff {

		@Override
		public boolean act() {
			int floor = Dungeon.depth + 1000*Dungeon.branch;
			if (floor != lastFloor && (Dungeon.depth > lastDepth || TestMode.isTestFloor( Dungeon.level ))) {
				if (lastFloor != NO_FLOOR && isCursed() && target instanceof Hero && target.buff(Debt.class) == null) {
					int owed = Math.max( 1, Math.round( target.HT * CURSED_DEBT ) );
					Debt.add( (Hero) target, Kind.HEALTH, owed, owed );
					GLog.n( Messages.get(DebtLedger.class, "cursed_debt", owed) );
				}
				lastDepth = Math.max( lastDepth, Dungeon.depth );
			}
			lastFloor = floor;
			spend( TICK );
			return true;
		}

		void repaid( int amount, int fullLoan ){
			if (!isWorking() || level() >= levelCap) return;
			progress += amount / (float) fullLoan;
			if (progress >= LOANS_PER_LEVEL) {
				progress -= LOANS_PER_LEVEL;
				upgrade();
				Catalog.countUse(DebtLedger.class);
				GLog.p( Messages.get(DebtLedger.class, "levelup") );
			}
			updateQuickslot();
		}
	}

	//영웅이 진 빚. 장부를 벗어도 지워지지 않게 영웅에 저장
	public static class Debt extends Buff {

		{
			type = buffType.NEUTRAL;
			revivePersists = true;
		}

		public Kind kind = Kind.HEALTH;
		public int owed = 0;
		public int fullLoan = 1;
		private int lastHP = 0;

		static void add( Hero hero, Kind kind, int amount, int fullLoan ){
			Debt debt = Buff.affect( hero, Debt.class );
			debt.kind = kind;
			debt.owed = amount;
			debt.fullLoan = Math.max( 1, fullLoan );
			debt.lastHP = hero.HP;
		}

		//되살아나거나, 되감기 소라로 되돌리거나, 금고와 투기장을 드나들며 채워진 체력은 회복이 아니라서 빚으로 가져가지 않는다
		public static void onRevived( Hero hero ){
			Debt debt = hero.buff(Debt.class);
			if (debt != null) debt.lastHP = Integer.MAX_VALUE;
		}

		private static final String STASHED = "stashed_debt";

		//금고와 투기장은 금화처럼 빚도 맡겨 두었다가 나올 때 돌려준다. 안에서 진 빚은 나올 때 버린다
		public static void stash( Hero hero, Bundle into ){
			Bundle saved = new Bundle();
			Debt debt = hero.buff(Debt.class);
			if (debt != null) {
				saved.put( KIND, debt.kind );
				saved.put( OWED, debt.owed );
				saved.put( FULL_LOAN, debt.fullLoan );
				debt.detach();
			}
			into.put( STASHED, saved );
		}

		//맡긴 기록이 없는 세이브는 빚을 들고 들어간 것이라 그대로 둔다
		public static void unstash( Hero hero, Bundle from ){
			if (!from.contains( STASHED )) return;
			Debt inside = hero.buff(Debt.class);
			if (inside != null) inside.detach();
			Bundle saved = from.getBundle( STASHED );
			if (!saved.contains( OWED )) return;
			add( hero, saved.getEnum( KIND, Kind.class ), saved.getInt( OWED ), saved.getInt( FULL_LOAN ) );
			onRevived( hero );
		}

		public static int healthOwed( Char ch ){
			Debt debt = ch.buff(Debt.class);
			return debt != null && debt.kind == Kind.HEALTH ? debt.owed : 0;
		}

		public static boolean owesHealth( Char ch ){
			return healthOwed( ch ) > 0;
		}

		public static int takeHealing( Char ch, int amount ){
			Debt debt = ch.buff(Debt.class);
			if (debt == null || debt.kind != Kind.HEALTH || amount <= 0) return amount;
			return amount - debt.repay( amount );
		}

		//빚부터 갚고 남은 만큼 체력을 채운 뒤, 둘을 더한 양을 돌려준다. 체력이 가득 차 넘칠 회복도 빚을 갚으므로
		//회복량을 모자란 체력에 맞춰 미리 줄이지 않고 부른다
		public static int heal( Char ch, int amount ){
			int left = takeHealing( ch, amount );
			int healed = Math.max( 0, Math.min( left, ch.HT - ch.HP ) );
			ch.HP += healed;
			return amount - left + healed;
		}

		public static int repayGold( Hero hero, int amount ){
			Debt debt = hero.buff(Debt.class);
			if (debt == null || debt.kind != Kind.GOLD || amount <= 0) return amount;
			return amount - debt.repay( amount );
		}

		public static int repayExp( Hero hero, int exp ){
			Debt debt = hero.buff(Debt.class);
			if (debt == null || debt.kind != Kind.EXP || exp <= 0) return exp;
			return exp - debt.repay( exp );
		}

		public static int repayKill( Hero hero, int worth, int exp ){
			Debt debt = hero.buff(Debt.class);
			if (debt == null || debt.kind != Kind.EXP || worth <= 0) return exp;
			return Math.max( 0, exp - debt.repay( worth ) );
		}

		private int repay( int amount ){
			int paid = Math.min( owed, amount );
			owed -= paid;
			ledgerRecord ledger = target.buff(ledgerRecord.class);
			if (ledger != null) ledger.repaid( paid, fullLoan );
			if (owed <= 0) {
				GLog.p( Messages.get(DebtLedger.class, "paid_off") );
				detach();
			}
			BuffIndicator.refreshHero();
			return paid;
		}

		@Override
		public boolean act() {
			if (kind == Kind.HEALTH) {
				int healed = target.HP - lastHP;
				if (healed > 0) {
					int paid = Math.min( owed, healed );
					GamblerTalents.beforeHarmlessLoss( target, paid );
					target.HP -= paid;
					repay( paid );
				}
				lastHP = target.HP;
			}
			spend( TICK );
			return true;
		}

		@Override
		public int icon() {
			return BuffIndicator.DEFERRED;
		}

		@Override
		public String iconTextDisplay() {
			return Integer.toString( owed );
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc_" + kind.name().toLowerCase(), owed);
		}

		private static final String KIND = "kind";
		private static final String OWED = "owed";
		private static final String FULL_LOAN = "full_loan";
		private static final String LAST_HP = "last_hp";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( KIND, kind );
			bundle.put( OWED, owed );
			bundle.put( FULL_LOAN, fullLoan );
			bundle.put( LAST_HP, lastHP );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			kind = bundle.contains( KIND ) ? bundle.getEnum( KIND, Kind.class ) : Kind.GOLD;
			owed = bundle.getInt( OWED );
			fullLoan = Math.max( 1, bundle.getInt( FULL_LOAN ) );
			lastHP = bundle.getInt( LAST_HP );
		}
	}
}
