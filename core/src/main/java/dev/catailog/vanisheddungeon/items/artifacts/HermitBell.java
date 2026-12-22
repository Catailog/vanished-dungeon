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
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.RatForm;
import dev.catailog.vanisheddungeon.actors.buffs.MagicalSleep;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.items.rings.RingOfEnergy;
import dev.catailog.vanisheddungeon.journal.Catalog;
import dev.catailog.vanisheddungeon.levels.traps.AlarmTrap;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class HermitBell extends Artifact {

	{
		image = ItemSpriteSheet.ARTIFACT_BELL;

		levelCap = 10;

		charge = 100;
		partialCharge = 0;
		chargeCap = 100;

		defaultAction = AC_RING;
	}

	public static final String AC_RING = "RING";

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		if (isEquipped( hero ) && (!cursed || curseNullified()) && !RatForm.isRat(hero)) {
			actions.add(AC_RING);
		}
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute(hero, action);

		if (magicBlocked( hero, action )) return;

		if (action.equals(AC_RING)){
			if (!isEquipped(hero)) {
				GLog.w( Messages.get(Artifact.class, "need_to_equip") );
			} else if (cursed && !curseNullified()) {
				GLog.w( Messages.get(this, "cursed") );
			} else if (charge < chargeCap) {
				GLog.w( Messages.get(this, "no_charge") );
			} else {
				int slept = 0;
				for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (mob.alignment == Char.Alignment.ENEMY
							&& Dungeon.level.heroFOV[mob.pos]
							&& !Char.hasProp( mob, Char.Property.BOSS )
							&& !Char.hasProp( mob, Char.Property.MINIBOSS )) {
						//상태만 바꾸면 다음 차례에 영웅을 알아채고 바로 깸
						Buff.affect( mob, MagicalSleep.class );
						if (mob.buff( MagicalSleep.class ) != null) {
							if (mob.sprite != null) mob.sprite.showSleep();
							slept++;
						}
					}
				}
				charge = 0;
				Catalog.countUse(getClass());
				Sample.INSTANCE.play( Assets.Sounds.LULLABY );
				if (slept == 1) {
					GLog.i( GLog.MONSTER | GLog.ITEM, Messages.get(this, "rang_one") );
				} else {
					GLog.i( GLog.MONSTER | GLog.ITEM, Messages.get(this, "rang", slept) );
				}
				hero.sprite.operate( hero.pos );
				hero.spendAndNext( 1f );
				updateQuickslot();
			}
		}
	}

	public static void onEnemyWoke( Mob mob ){
		if (Dungeon.hero == null || mob.alignment != Char.Alignment.ENEMY || !Dungeon.level.heroFOV[mob.pos]) return;
		bellResonance bell = Dungeon.hero.buff(bellResonance.class);
		if (bell != null && !bell.isCursed()) bell.heard();
	}

	@Override
	public void charge( Hero target, float amount ) {
		if ((cursed && !curseNullified()) || RatForm.isRat(target)) return;
		if (charge < chargeCap) {
			partialCharge += 2*amount;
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
		return new bellResonance();
	}

	@Override
	public String desc() {
		String desc = super.desc();

		if (isEquipped( Dungeon.hero )){
			if (cursed && !curseNullified()) {
				desc += "\n\n" + Messages.get(this, "desc_cursed");
			} else {
				desc += "\n\n" + Messages.get(this, "desc_worn");
			}
		}

		return desc;
	}

	public class bellResonance extends ArtifactBuff {

		void heard(){
			if (level() >= levelCap) return;
			exp++;
			if (exp >= 3 + level()) {
				exp = 0;
				upgrade();
				GLog.p( Messages.get(HermitBell.class, "levelup") );
			}
		}

		@Override
		public boolean act() {
			if (charge < chargeCap && !isCursed() && !RatForm.isRat(target)) {
				partialCharge += chargeCap / (300f - 15f*level()) * RingOfEnergy.artifactChargeMultiplier(target);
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

			if (isCursed() && Random.Float() < procChance(1/300f)) {
				GLog.n( GLog.MONSTER | GLog.ITEM, Messages.get(HermitBell.class, "cursed_ring") );
				AlarmTrap.alarm( target.pos );
			}

			spend( TICK );
			return true;
		}
	}
}
