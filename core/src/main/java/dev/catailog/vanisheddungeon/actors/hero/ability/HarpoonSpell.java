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

import dev.catailog.vanisheddungeon.actors.buffs.HarpoonRopes;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.PirateTalents;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.mechanics.Ballistica;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.utils.GLog;

//미늘 작살의 주문. 작살을 쏘는 주문은 작살이 손에 있어야 쓸 수 있다
public abstract class HarpoonSpell extends ClassAbility {

	@Override
	public Talent talent() {
		return null;
	}

	@Override
	public boolean gains() {
		return false;
	}

	//작살이 손에 있어야 하는지
	protected boolean needsHarpoon() {
		return true;
	}

	//이미 꽂아 둔 작살이 있어도 쓸 수 있는지
	protected boolean whileStuck() {
		return false;
	}

	private boolean blockedByStuck( Hero hero ) {
		return !whileStuck() && HarpoonRopes.blocksShooting( hero );
	}

	@Override
	public boolean extraCan( Hero hero ) {
		return !needsHarpoon() || !blockedByStuck( hero ) && !PirateTalents.onCooldown( hero );
	}

	@Override
	public String cannotText( Hero hero ) {
		if (!needsHarpoon()) return null;
		return Messages.get( HarpoonSpell.class, blockedByStuck( hero ) ? "stuck" : "winding" );
	}

	//쏘는 주문은 벽을 겨누면 벽에 꽂힌다
	@Override
	protected int trajectoryWall( Ballistica path, int target ) {
		return aims() ? PirateTalents.wallHit( path, target ) : -1;
	}

	//겨눈 칸을 직접 보고 있지 않으면 까닭을 적고 거짓
	protected static boolean seen( Hero hero, int cell ) {
		if (PirateTalents.sees( hero, cell )) return true;
		GLog.w( Messages.get( HarpoonSpell.class, "unseen" ) );
		return false;
	}

	protected final void rejected() {
		GLog.w( Messages.get( this, "rejected" ) );
	}
}
