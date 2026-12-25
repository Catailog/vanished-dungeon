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
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.blobs.Evaporation;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.LavaCrabSprite;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class LavaCrab extends Mob {

	public AiState LURKING = new Lurking();
	public AiState SWIMMING = new Swimming();

	{
		spriteClass = LavaCrabSprite.class;

		HP = HT = 90;
		defenseSkill = 20;

		EXP = 11;
		maxLvl = 26;

		lootChance = 0.5f;

		properties.add(Property.FIERY);
		properties.add(Property.BURROWING);

		HUNTING = new Hunting();

		state = LURKING;
	}

	public boolean emerged = false;

	private int swimTarget = -1;

	private void climbOut(){
		emerged = true;
		if (state == LURKING){
			state = WANDERING;
		} else if (state == SWIMMING){
			state = HUNTING;
		}
		if (sprite instanceof LavaCrabSprite) ((LavaCrabSprite) sprite).emerge();
	}

	@Override
	protected boolean act() {
		if (!emerged && !Evaporation.isMoltenDross(pos)){
			climbOut();
		}
		return super.act();
	}

	@Override
	protected boolean isUnderground() {
		return !emerged && Evaporation.isMoltenDross(pos);
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 20, 30 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 32;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 12);
	}

	@Override
	public Item createLoot() {
		return Generator.randomUsingDefaults( Random.oneOf( Generator.Category.SEED, Generator.Category.STONE ) );
	}

	@Override
	public void damage( int dmg, Object src ) {
		super.damage( dmg, src );

		if (isAlive() && !emerged && state == LURKING) {
			Object by = attackerOf( src );
			Char culprit = by instanceof Char ? (Char) by : Dungeon.hero;
			if (culprit != null && culprit.isAlive()) {
				aggro( culprit );
			} else {
				state = HUNTING;
			}
		}
	}

	@Override
	public boolean reset() {
		return true;
	}

	@Override
	public CharSprite sprite() {
		CharSprite sprite = super.sprite();
		if (sprite instanceof LavaCrabSprite) ((LavaCrabSprite) sprite).showLanded( emerged );
		return sprite;
	}

	private static final String EMERGED = "emerged";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(EMERGED, emerged);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		emerged = bundle.getBoolean(EMERGED);
	}

	//게의 웅덩이가 영웅에게 닿는지 확인. 게 칸에서 영웅 옆 쇳물 찌꺼기 칸까지
	//쇳물 찌꺼기 길이 이어지면 true. 부수 효과로 PathFinder.distance에 각 쇳물 찌꺼기 칸의
	//영웅까지 거리를 채우고, swimStep()이 이걸 씀
	private boolean poolReaches(Char hero){
		PathFinder.buildDistanceMap(hero.pos, Evaporation.moltenDross(), Dungeon.level.length());
		return PathFinder.distance[pos] != Integer.MAX_VALUE;
	}

	//이 칸 옆의 빈 쇳물 찌꺼기 칸 중 영웅에 가장 가까운 칸. 없으면 -1.
	//poolReaches()가 PathFinder.distance를 먼저 채워야 함
	private int swimStep(){
		int best = -1;
		for (int n : PathFinder.NEIGHBOURS8){
			int cell = pos + n;
			if (!Evaporation.isMoltenDross(cell) || Actor.findChar(cell) != null
					|| PathFinder.distance[cell] >= PathFinder.distance[pos]){
				continue;
			}
			if (best == -1 || PathFinder.distance[cell] < PathFinder.distance[best]){
				best = cell;
			}
		}
		return best;
	}

	//사냥 중에 쇳물 찌꺼기를 밟았을 때, 같은 웅덩이에서 영웅에게 걸어서 가장 가까운 빈 칸.
	//영웅이 이 웅덩이 옆에 없거나 지금 칸이 이미 가장 가까우면 -1
	private int diveTarget(Char enemy){
		//웅덩이에서 떨어져 걷는 영웅을 물속에서 옆으로 한 칸씩 들어갔다 나오며 따라오지 않게 함
		if (rooted || enemy == null || !enemy.isAlive() || !Evaporation.isMoltenDross(pos)
				|| Dungeon.level.adjacent(pos, enemy.pos) || !poolReaches(enemy)){
			return -1;
		}

		//영웅 옆의 다른 웅덩이는 헤엄쳐 갈 수 없으므로 웅덩이는 게 칸에서 다시 구함
		int length = Dungeon.level.length();
		PathFinder.buildDistanceMap(pos, Evaporation.moltenDross(), length);
		boolean[] pool = new boolean[length];
		for (int cell = 0; cell < length; cell++){
			pool[cell] = PathFinder.distance[cell] != Integer.MAX_VALUE;
		}

		PathFinder.buildDistanceMap(enemy.pos, BArray.or(Dungeon.level.passable, Dungeon.level.avoid, null), length);
		//한 걸음이면 닿는데 들어갔다 나오면 매 턴 잠수와 등장만 반복하며 따라옴
		if (PathFinder.distance[pos] <= 2){
			return -1;
		}
		int best = pos;
		for (int cell = 0; cell < length; cell++){
			if (pool[cell] && Actor.findChar(cell) == null && PathFinder.distance[cell] < PathFinder.distance[best]){
				best = cell;
			}
		}
		return best == pos ? -1 : best;
	}

	private boolean dive(int target){
		emerged = false;
		swimTarget = target;
		state = SWIMMING;
		spend(0);

		LavaCrabSprite crab = sprite instanceof LavaCrabSprite ? (LavaCrabSprite) sprite : null;
		if (crab != null && crab.visible && Dungeon.level.heroFOV[pos]){
			//물에 들어가는 동작이 끝난 뒤에 헤엄치기 시작함
			crab.dive(new Callback() {
				@Override
				public void call() {
					next();
				}
			});
			return false;
		}
		if (crab != null) crab.showLanded(false);
		return true;
	}

	private class Lurking implements AiState {

		@Override
		public boolean act(boolean enemyInFOV, boolean justAlerted) {
			Char hero = Dungeon.hero;
			if (hero == null || !hero.isAlive() || hero.invisible > 0 || !poolReaches(hero)){
				enemySeen = false;
				spend(TICK);
				return true;
			}

			enemy = hero;
			enemySeen = true;
			target = hero.pos;

			if (Dungeon.level.adjacent(pos, hero.pos)){
				state = HUNTING;
				return state.act(enemyInFOV, justAlerted);
			}

			int step = rooted ? -1 : swimStep();
			if (step == -1){
				spend(TICK);
				return true;
			}

			//보는 앞에서 한 칸씩 영웅에게 헤엄침. 한 걸음은 게임 시간을 쓰지 않고 스프라이트 이동만 있음
			//(액터 스레드가 그게 끝나길 기다린 뒤 다음 행동). 그래서 헤엄 전체가 다른 누구의 턴 전에 끝남
			int oldPos = pos;
			move(step);
			spend(0);
			return moveSprite(oldPos, pos);
		}
	}

	//잠복할 때처럼 한 걸음에 게임 시간을 쓰지 않음
	private class Swimming implements AiState {

		@Override
		public boolean act(boolean enemyInFOV, boolean justAlerted) {
			int step = -1;
			if (swimTarget != -1 && pos != swimTarget && !rooted){
				PathFinder.buildDistanceMap(swimTarget, Evaporation.moltenDross(), Dungeon.level.length());
				for (int n : PathFinder.NEIGHBOURS8){
					int cell = pos + n;
					if (!Evaporation.isMoltenDross(cell) || Actor.findChar(cell) != null
							|| PathFinder.distance[cell] >= PathFinder.distance[pos]){
						continue;
					}
					if (step == -1 || PathFinder.distance[cell] < PathFinder.distance[step]){
						step = cell;
					}
				}
			}

			if (step == -1){
				swimTarget = -1;
				state = HUNTING;
				return state.act(enemyInFOV, justAlerted);
			}

			int oldPos = pos;
			move(step);
			spend(0);
			return moveSprite(oldPos, pos);
		}
	}

	@Override
	protected boolean huntsOwnWayWhileSparing() {
		return true;
	}

	private class Hunting extends Mob.Hunting {

		@Override
		public boolean act(boolean enemyInFOV, boolean justAlerted) {
			if (!emerged){
				emerged = true;
				if (sprite instanceof LavaCrabSprite) ((LavaCrabSprite) sprite).emerge();
				spend(TICK);
				return true;
			}
			if (enemyInFOV){
				int target = diveTarget(enemy);
				if (target != -1){
					return dive(target);
				}
			}
			return super.act(enemyInFOV, justAlerted);
		}
	}
}
