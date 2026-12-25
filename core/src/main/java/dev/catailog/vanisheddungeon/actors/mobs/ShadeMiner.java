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

package dev.catailog.vanisheddungeon.actors.mobs;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.levels.QuartzMiningLevel;
import dev.catailog.vanisheddungeon.sprites.ShadeMinerSprite;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

public class ShadeMiner extends Mob {

	{
		spriteClass = ShadeMinerSprite.class;

		HP = HT = 70;
		defenseSkill = 14;

		EXP = 8;
		maxLvl = -2;

		properties.add(Property.UNDEAD);

		SLEEPING = new Sleeping();
		WANDERING = new Wandering();
		HUNTING = new Hunting();
		state = SLEEPING;
	}

	private static final int LANTERN_RANGE = 8;

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 8, 16 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 20;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 6);
	}

	@Override
	public boolean reset() {
		return true;
	}

	@Override
	public float spawningWeight() {
		return 0;
	}

	private static QuartzMiningLevel mine(){
		return Dungeon.level instanceof QuartzMiningLevel ? (QuartzMiningLevel) Dungeon.level : null;
	}

	private int lanternToPutOut(){
		return mine() == null || alignment == Alignment.ALLY ? -1 : mine().nearestLitLantern(pos, LANTERN_RANGE);
	}

	private boolean goPutOut( final int lantern ){
		enemySeen = false;
		if (Dungeon.level.adjacent(pos, lantern)){
			spend(TICK);
			if (sprite != null && Dungeon.level.heroFOV[pos]){
				sprite.attack(lantern, new Callback() {
					@Override
					public void call() {
						mine().extinguishLantern(lantern);
						next();
					}
				});
				return false;
			}
			mine().extinguishLantern(lantern);
			return true;
		}
		int oldPos = pos;
		if (getCloser(lantern)){
			spend(1 / speed());
			return moveSprite(oldPos, pos);
		}
		spend(TICK);
		return true;
	}

	protected class Sleeping extends Mob.Sleeping {

		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			if (mine() != null && mine().isLit(pos)){
				awaken(enemyInFOV);
				return true;
			}
			enemySeen = false;
			spend(TICK);
			return true;
		}
	}

	protected class Wandering extends Mob.Wandering {

		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			int lantern = lanternToPutOut();
			if (lantern != -1){
				return goPutOut(lantern);
			}
			return super.act(enemyInFOV, justAlerted);
		}
	}

	@Override
	protected boolean huntsOwnWayWhileSparing() {
		return true;
	}

	protected class Hunting extends Mob.Hunting {

		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			int lantern = lanternToPutOut();
			if (lantern != -1 && !(enemyInFOV && enemy != null
					&& Dungeon.level.distance(pos, enemy.pos) < Dungeon.level.distance(pos, lantern))){
				return goPutOut(lantern);
			}
			return super.act(enemyInFOV, justAlerted);
		}
	}
}
