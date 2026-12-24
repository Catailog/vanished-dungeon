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

package dev.catailog.vanisheddungeon.items.quest;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.mobs.EmptyArmor;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class WardenKeys extends Item {

	{
		image = ItemSpriteSheet.WARDEN_KEYS;

		unique = true;
		staysOnFloor = true;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		return new ArrayList<>();
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public boolean doPickUp( Hero hero, int pos ) {
		if (super.doPickUp( hero, pos )) {
			GLog.w( Messages.get( this, "jingle" ) );
			Buff.affect( hero, Noise.class );
			return true;
		}
		return false;
	}

	@Override
	protected void onDetach() {
		Noise noise = Dungeon.hero.buff( Noise.class );
		if (noise != null) noise.detach();
		EmptyArmor.vanishSummoned();
	}

	public static class Noise extends Buff {

		//이 턴 수만큼 가만히 있어야 소음이 1 줄어듦. 1이면 한 칸 걷고 한 턴 쉬기로 소음을 없앨 수 있음
		private static final int QUIET_TURNS = 3;
		private static final int MAX_NEEDED  = 49;
		private static final int MIN_RISE_DISTANCE = 2;
		private static final int MAX_RISE_DISTANCE = 3;

		{
			revivePersists = true;
		}

		private int noise = 0;
		private int still = 0;
		private int lastPos = -1;

		@Override
		public boolean act() {
			if (target instanceof Hero && ((Hero) target).belongings.getItem( WardenKeys.class ) == null) {
				noise = 0;
				spend( TICK );
				return true;
			}

			if (lastPos != -1 && lastPos != target.pos) {
				noise++;
				still = 0;
			} else if (++still >= QUIET_TURNS) {
				noise = Math.max( 0, noise - 1 );
				still = 0;
			}
			lastPos = target.pos;

			int needed = needed();
			if (noise >= needed) {
				if (rouseArmor()) {
					noise -= needed;
				} else {
					noise = Math.min( noise, 2 * needed );
				}
			}
			BuffIndicator.refreshHero();

			spend( TICK );
			return true;
		}

		private int remaining() {
			return Math.max( 0, needed() - noise );
		}

		private static int needed() {
			int root = EmptyArmor.summonedCount() + 1;
			return Math.min( MAX_NEEDED, root * root );
		}

		private boolean rouseArmor() {
			int cell = cellAroundHero();
			if (cell == -1) {
				return false;
			}

			EmptyArmor.rise( cell, true, true );

			Sample.INSTANCE.play( Assets.Sounds.HIT_CRUSH, 0.6f, 1.4f );
			GLog.w( GLog.MONSTER | GLog.ITEM, Messages.get( this, "roused" ) );
			return true;
		}

		private int cellAroundHero() {
			Level level = Dungeon.level;
			ArrayList<Integer> candidates = new ArrayList<>();
			for (int i = 0; i < level.length(); i++) {
				int distance = level.distance( i, target.pos );
				if (distance >= MIN_RISE_DISTANCE && distance <= MAX_RISE_DISTANCE
						&& level.heroFOV[i] && level.passable[i] && !level.avoid[i]
						&& Actor.findChar( i ) == null) {
					candidates.add( i );
				}
			}
			return candidates.isEmpty() ? -1 : Random.element( candidates );
		}

		@Override
		public int icon() {
			return BuffIndicator.JINGLING_KEYS;
		}

		@Override
		public float iconFadePercent() {
			return Math.max( 0, 1f - noise / (float) needed() );
		}

		@Override
		public String iconTextDisplay() {
			return Integer.toString( remaining() );
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", remaining() );
		}

		private static final String NOISE    = "noise";
		private static final String STILL    = "still";
		private static final String LAST_POS = "last_pos";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( NOISE, noise );
			bundle.put( STILL, still );
			bundle.put( LAST_POS, lastPos );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			noise = bundle.getInt( NOISE );
			still = bundle.getInt( STILL );
			lastPos = bundle.getInt( LAST_POS );
		}
	}
}
