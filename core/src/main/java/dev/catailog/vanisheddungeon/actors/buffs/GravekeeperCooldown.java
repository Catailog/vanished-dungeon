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

package dev.catailog.vanisheddungeon.actors.buffs;

import dev.catailog.vanisheddungeon.actors.hero.GravekeeperTalents;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;

public abstract class GravekeeperCooldown extends FlavourBuff implements LockedFloor.Held {

	public abstract float total();

	protected abstract Talent talent();

	//아이템, 금화, 충전량을 얻거나 아이템을 바꾸는 능력의 대기인지
	protected abstract boolean gains();

	@Override
	public void holdTurn() {
		if (gains()) spend( TICK );
	}

	@Override
	public int icon() {
		return BuffIndicator.TIME;
	}

	@Override
	public int talentIcon() {
		return talent().icon();
	}

	@Override
	public boolean greyTalentIcon() {
		return true;
	}

	@Override
	public float iconFadePercent() {
		return Math.max( 0, visualcooldown() / total() );
	}

	//시전할 때 랭크에 따라 정한 전체 턴을 저장해 두어야 불러온 뒤에도 아이콘이 같은 비율로 흐려진다
	public static abstract class Measured extends GravekeeperCooldown {
		public float total = 1f;

		@Override
		public float total() {
			return Math.max( 1f, total );
		}

		private static final String TOTAL = "total";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( TOTAL, total );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			total = bundle.contains( TOTAL ) ? bundle.getFloat( TOTAL ) : cooldown();
		}
	}

	public static class PriceOfTheLiving extends Measured {

		@Override
		protected Talent talent() {
			return Talent.PRICE_OF_THE_LIVING;
		}

		@Override
		protected boolean gains() {
			return true;
		}
	}

	public static class HookedHand extends Measured {

		@Override
		protected Talent talent() {
			return Talent.HOOKED_HAND;
		}

		@Override
		protected boolean gains() {
			return false;
		}
	}

	public static class DeathSentence extends Measured {

		@Override
		protected Talent talent() {
			return Talent.DEATH_SENTENCE;
		}

		@Override
		protected boolean gains() {
			return false;
		}
	}

	public static class Epitaph extends GravekeeperCooldown {

		@Override
		public float total() {
			return Math.max( 1f, GravekeeperTalents.epitaphCooldown() );
		}

		@Override
		protected Talent talent() {
			return Talent.EPITAPH;
		}

		@Override
		protected boolean gains() {
			return false;
		}
	}

	//협공 표적을 새로 만들 수 없는 동안
	public static class Flanking extends GravekeeperCooldown {
		public static final float TOTAL = 15f;

		@Override
		public float total() {
			return TOTAL;
		}

		@Override
		protected Talent talent() {
			return Talent.FLANKING_ATTACK;
		}

		@Override
		protected boolean gains() {
			return false;
		}
	}

	//흉물이 쓰러진 뒤 다시 만들 수 있을 때까지
	public static class StitchedBody extends GravekeeperCooldown {

		@Override
		public float total() {
			return Math.max( 1f, GravekeeperTalents.stitchCooldown() );
		}

		@Override
		protected Talent talent() {
			return Talent.STITCHED_BODY;
		}

		@Override
		protected boolean gains() {
			return false;
		}
	}

	public static class TieToLife extends GravekeeperCooldown {
		public static final float TOTAL = 250f;

		@Override
		public float total() {
			return TOTAL;
		}

		@Override
		protected Talent talent() {
			return Talent.TIE_TO_LIFE;
		}

		@Override
		protected boolean gains() {
			return false;
		}
	}
}
