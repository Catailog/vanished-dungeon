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
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.LavaCrabSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class LavaCrab extends Mob {

	public AiState LURKING = new Lurking();

	{
		spriteClass = LavaCrabSprite.class;

		HP = HT = 90;
		defenseSkill = 20;

		EXP = 11;
		maxLvl = 26;

		properties.add(Property.FIERY);

		HUNTING = new Hunting();

		state = LURKING;
	}

	public boolean emerged = false;

	private void climbOut(){
		emerged = true;
		if (state == LURKING){
			state = WANDERING;
		}
		if (sprite instanceof LavaCrabSprite) ((LavaCrabSprite) sprite).emerge();
	}

	@Override
	protected boolean act() {
		if (!emerged && !Evaporation.isColdLava(pos)){
			climbOut();
		}
		return super.act();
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
	public void damage( int dmg, Object src ) {
		super.damage( dmg, src );

		if (isAlive() && !emerged && state == LURKING) {
			Char culprit = src instanceof Char ? (Char) src : Dungeon.hero;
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

	//게의 웅덩이가 영웅에게 닿는지 확인. 게 칸에서 영웅 옆 차가운 용암 칸까지
	//차가운 용암 길이 이어지면 true. 부수 효과로 PathFinder.distance에 각 차가운 용암 칸의
	//영웅까지 거리를 채우고, swimStep()이 이걸 씀
	private boolean poolReaches(Char hero){
		PathFinder.buildDistanceMap(hero.pos, Evaporation.coldLava(), Dungeon.level.length());
		return PathFinder.distance[pos] != Integer.MAX_VALUE;
	}

	//이 칸 옆의 빈 차가운 용암 칸 중 영웅에 가장 가까운 칸. 없으면 -1.
	//poolReaches()가 PathFinder.distance를 먼저 채워야 함
	private int swimStep(){
		int best = -1;
		for (int n : PathFinder.NEIGHBOURS8){
			int cell = pos + n;
			if (!Evaporation.isColdLava(cell) || Actor.findChar(cell) != null
					|| PathFinder.distance[cell] >= PathFinder.distance[pos]){
				continue;
			}
			if (best == -1 || PathFinder.distance[cell] < PathFinder.distance[best]){
				best = cell;
			}
		}
		return best;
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

			int step = swimStep();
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

	private class Hunting extends Mob.Hunting {

		@Override
		public boolean act(boolean enemyInFOV, boolean justAlerted) {
			if (!emerged){
				emerged = true;
				if (sprite instanceof LavaCrabSprite) ((LavaCrabSprite) sprite).emerge();
				spend(TICK);
				return true;
			}
			return super.act(enemyInFOV, justAlerted);
		}
	}
}
