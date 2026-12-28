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

package dev.catailog.vanisheddungeon.actors.blobs;

import dev.catailog.vanisheddungeon.Challenges;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Random;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Hunger;
import dev.catailog.vanisheddungeon.effects.BlobEmitter;
import dev.catailog.vanisheddungeon.effects.FloatingText;
import dev.catailog.vanisheddungeon.effects.EffectLook;
import dev.catailog.vanisheddungeon.effects.GasPuffs;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.effects.classic.ClassicSpeck;
import dev.catailog.vanisheddungeon.items.artifacts.DebtLedger;
import dev.catailog.vanisheddungeon.items.potions.PotionOfHealing;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.CharSprite;

public class HealingMist extends Blob {

	public static final float HEAL_PER_TURN = 0.03f;
	public static final float HUNGER_PER_TURN = 8f;

	@Override
	protected void evolve() {
		super.evolve();

		Char ch;
		int cell;

		for (int i = area.left; i < area.right; i++){
			for (int j = area.top; j < area.bottom; j++){
				cell = i + j*Dungeon.level.width();
				if (cur[cell] > 0 && (ch = Actor.findChar( cell )) != null && !ch.isImmune(getClass())) {
					affect( ch );
				}
			}
		}
	}

	private void affect( Char ch ) {
		if (!ch.isAlive()) return;
		Hunger hunger = ch.buff( Hunger.class );
		if (hunger != null) hunger.satisfy( HUNGER_PER_TURN );
		if (ch == Dungeon.hero && Dungeon.isChallenged( Challenges.NO_HEALING )) {
			PotionOfHealing.pharmacophobiaProc( Dungeon.hero );
			return;
		}
		int heal = DebtLedger.Debt.heal( ch, Math.max( 1, Math.round( ch.HT * HEAL_PER_TURN ) ) );
		if (heal > 0 && ch.sprite != null && Dungeon.level.heroFOV[ch.pos]) {
			ch.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( heal ), FloatingText.HEALING );
		}
	}

	@Override
	public void use( BlobEmitter emitter ) {
		super.use( emitter );
		GasPuffs.fill( emitter, this, GasPuffs.Gas.HEALING );
		if (EffectLook.classic()) emitter.pour( MIST, 0.4f );
		else emitter.pour( PLUS, 0.4f );
	}

	//안개 사이로 가끔 하나씩만 떠오름
	private static final Emitter.Factory PLUS = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			if (Random.Int( 7 ) == 0) Speck.factory( Speck.HEALING ).emit( emitter, index, x, y );
		}
	};

	private static final Emitter.Factory MIST = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			ClassicSpeck.factory( ClassicSpeck.MIST ).emit( emitter, index, x, y );
			PLUS.emit( emitter, index, x, y );
		}
	};

	@Override
	public int tileIcon() {
		return BuffIndicator.HEALING;
	}

	@Override
	public String tileDesc() {
		return Messages.get(this, "desc");
	}
}
