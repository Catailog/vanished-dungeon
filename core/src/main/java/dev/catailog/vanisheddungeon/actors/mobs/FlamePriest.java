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
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.blobs.Evaporation;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Dread;
import dev.catailog.vanisheddungeon.actors.buffs.Terror;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.FlamePriestSprite;
import com.watabou.utils.Bundle;

public class FlamePriest extends Necromancer {

	private static final float CHARGE_TIME = 2f;

	private static final int CHARGE_RANGE = 1;

	{
		spriteClass = FlamePriestSprite.class;

		HP = HT = 90;
		defenseSkill = 22;

		EXP = 20;
		maxLvl = 26;

		properties.remove(Property.UNDEAD);
		properties.add(Property.DEMONIC);
		properties.add(Property.FIERY);

		HUNTING = new FlamePriestHunting();
		FLEEING = new FlamePriestFleeing();
	}

	private EmberMinion minion;
	private int storedMinionID = -1;

	@Override
	protected boolean act() {
		if (summoning && state != HUNTING){
			summoning = false;
			if (sprite instanceof FlamePriestSprite) ((FlamePriestSprite) sprite).cancelSummoning();
		}
		return super.act();
	}

	private EmberMinion minion(){
		if (storedMinionID != -1){
			Actor ch = Actor.findById(storedMinionID);
			storedMinionID = -1;
			if (ch instanceof EmberMinion){
				minion = (EmberMinion) ch;
			}
		}
		if (minion != null && (!minion.isAlive()
				|| !Dungeon.level.mobs.contains(minion)
				|| minion.alignment != alignment)){
			minion = null;
		}
		return minion;
	}

	@Override
	public void aggro(Char ch) {
		super.aggro(ch);
		EmberMinion m = minion();
		if (m != null) m.aggro(ch);
	}

	@Override
	public void die(Object cause) {
		EmberMinion m = minion();
		if (m != null) m.die(null);
		super.die(cause);
	}

	private static final String MINION = "minion";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		EmberMinion m = minion();
		if (m != null){
			bundle.put(MINION, m.id());
		}
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains(MINION)){
			storedMinionID = bundle.getInt(MINION);
		}
	}

	private int nearestWater(){
		int best = -1;
		for (int cell = 0; cell < Dungeon.level.length(); cell++){
			if (cell == pos || !Evaporation.isMoltenDross(cell) || !fieldOfView[cell]
					|| Actor.findChar(cell) != null){
				continue;
			}
			if (best == -1 || Dungeon.level.distance(pos, cell) < Dungeon.level.distance(pos, best)){
				best = cell;
			}
		}
		return best;
	}

	@Override
	public void onZapComplete(){
		EmberMinion m = minion();
		if (m == null || m.sprite == null){
			return;
		}

		empower(m);

		next();
	}

	protected EmberMinion createMinion(){
		return new EmberMinion();
	}

	@Override
	public void summonMinion(){
		summoning = firstSummon = false;

		if (Actor.findChar(summoningPos) != null || !Evaporation.isMoltenDross(summoningPos)){
			if (sprite instanceof FlamePriestSprite) ((FlamePriestSprite) sprite).cancelSummoning();
			spend(TICK);
			return;
		}

		EmberMinion spawn = createMinion();
		spawn.pos = summoningPos;
		GameScene.add(spawn);
		Dungeon.level.occupyCell(spawn);

		for (Buff b : buffs()){
			if (b.revivePersists) {
				Buff.affect(spawn, b.getClass());
			}
		}

		minion = spawn;
		((FlamePriestSprite) sprite).finishSummoning();
	}

	private class FlamePriestHunting extends Mob.Hunting {

		@Override
		public boolean act(boolean enemyInFOV, boolean justAlerted) {
			enemySeen = enemyInFOV;

			if (enemySeen){
				target = enemy.pos;
			}

			if (summoning){
				summonMinion();
				return true;
			}

			if (!enemyInFOV){
				return super.act(enemyInFOV, justAlerted);
			}

			EmberMinion m = minion();
			if (m != null){
				return supportMinion(m);
			}

			int water = nearestWater();
			if (water == -1){
				return flee(enemyInFOV, justAlerted);
			}

			if (Dungeon.level.distance(pos, water) <= CHARGE_RANGE){
				startCharging(water);
				return true;
			}

			int oldPos = pos;
			if (getCloser(water)){
				spend(1 / speed());
				return moveSprite(oldPos, pos);
			}

			return flee(enemyInFOV, justAlerted);
		}

		//도망 상태의 act를 그대로 부르면 보이는 물을 보고 곧바로 사냥으로 되돌려, 물로 가는 길이 막혔을 때
		//둘이 같은 순간에 끝없이 서로를 부른다
		private boolean flee(boolean enemyInFOV, boolean justAlerted){
			state = FLEEING;
			return ((FlamePriestFleeing) FLEEING).run(enemyInFOV, justAlerted);
		}

		private void startCharging(int water){
			summoningPos = water;
			summoning = true;
			sprite.zap(summoningPos);

			if (Dungeon.level.heroFOV[pos] || Dungeon.level.heroFOV[summoningPos]){
				Dungeon.hero.interrupt();
			}

			spend(CHARGE_TIME * TICK);
		}

		private boolean supportMinion(EmberMinion m){
			spend(TICK);

			if (!needsEmpowering(m)){
				return true;
			}

			if (sprite != null && sprite.visible){
				sprite.zap(m.pos);
				return false;
			}

			onZapComplete();
			return true;
		}
	}

	private class FlamePriestFleeing extends Mob.Fleeing {

		@Override
		public boolean act(boolean enemyInFOV, boolean justAlerted) {
			if (enemyInFOV && buff(Terror.class) == null && buff(Dread.class) == null
					&& minion() == null && nearestWater() != -1){
				state = HUNTING;
				return state.act(enemyInFOV, justAlerted);
			}
			return run(enemyInFOV, justAlerted);
		}

		private boolean run(boolean enemyInFOV, boolean justAlerted){
			return super.act(enemyInFOV, justAlerted);
		}

		@Override
		protected void escaped() {
			state = WANDERING;
			target = ((Mob.Wandering)WANDERING).randomDestination();
		}

		@Override
		protected void nowhereToRun() {
		}
	}
}
