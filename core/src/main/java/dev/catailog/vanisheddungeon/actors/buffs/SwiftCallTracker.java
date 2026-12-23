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

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.hero.GravekeeperTalents;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.actors.mobs.Abomination;
import dev.catailog.vanisheddungeon.effects.FloatingText;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;

//재빠른 부름은 다음 무료 소환까지 남은 횟수를, 흉물을 부리면(돋아나는 새살) 다음 회복까지 남은 턴을 센다
public class SwiftCallTracker extends Buff {

	public static final int MEND_TURNS = 25;

	{
		type = buffType.POSITIVE;
		revivePersists = true;
	}

	//마지막 무료 소환 뒤로 턴을 쓴 소환 횟수
	public int calls = 0;
	public int mend = 0;

	private boolean abominationForm() {
		return target instanceof Hero && ((Hero) target).hasTalent( Talent.STITCHED_BODY );
	}

	public int callsBeforeFree() {
		return Math.max( 0, GravekeeperTalents.swiftCallEvery() - 1 - calls );
	}

	public boolean onSummon() {
		if (callsBeforeFree() == 0) {
			calls = 0;
			return true;
		}
		calls++;
		return false;
	}

	@Override
	public boolean act() {
		if (!(target instanceof Hero) || ((Hero) target).learnedPoints( Talent.SWIFT_CALL ) == 0) {
			detach();
			return true;
		}
		//쥐로 변했거나 투기장에 있어 특성이 꺼진 동안에는 센 것을 그대로 둠
		if (!((Hero) target).hasTalent( Talent.SWIFT_CALL )) {
			spend( TICK );
			return true;
		}
		Abomination abomination = abominationForm() ? GravekeeperTalents.abomination() : null;
		if (abomination == null) {
			mend = 0;
		} else if (++mend >= MEND_TURNS) {
			mend = 0;
			int heal = Math.min( abomination.HT - abomination.HP,
					Math.max( 1, Math.round( abomination.HT * GravekeeperTalents.mendFraction() ) ) );
			if (heal > 0) {
				abomination.HP += heal;
				if (abomination.sprite != null && Dungeon.level.heroFOV[abomination.pos]) {
					abomination.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( heal ), FloatingText.HEALING );
					abomination.sprite.emitter().burst( Speck.factory( Speck.HEALING ), 2 );
				}
			}
		}
		spend( TICK );
		return true;
	}

	@Override
	public int icon() {
		if (!((Hero) target).hasTalent( Talent.SWIFT_CALL )) return BuffIndicator.NONE;
		if (abominationForm()) {
			return GravekeeperTalents.abomination() == null ? BuffIndicator.NONE : BuffIndicator.HEALING;
		}
		return BuffIndicator.UPGRADE;
	}

	@Override
	public int talentIcon() {
		return Talent.SWIFT_CALL.icon();
	}

	@Override
	public boolean greyTalentIcon() {
		return !abominationForm() && callsBeforeFree() > 0;
	}

	@Override
	public String iconTextDisplay() {
		if (abominationForm()) return Integer.toString( MEND_TURNS - mend );
		int left = callsBeforeFree();
		return left > 0 ? Integer.toString( left ) : "";
	}

	@Override
	public String name() {
		return Talent.SWIFT_CALL.title();
	}

	@Override
	public String desc() {
		if (abominationForm()) {
			return Messages.get( this, "desc_mend", Math.round( GravekeeperTalents.mendFraction() * 100 ), MEND_TURNS - mend );
		}
		int left = callsBeforeFree();
		return left > 0 ? Messages.get( this, "desc", GravekeeperTalents.swiftCallEvery(), left ) : Messages.get( this, "desc_free" );
	}

	private static final String CALLS = "calls";
	private static final String MEND = "mend";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( CALLS, calls );
		bundle.put( MEND, mend );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		calls = bundle.getInt( CALLS );
		mend = bundle.getInt( MEND );
	}
}
