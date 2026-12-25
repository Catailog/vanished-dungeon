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
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Cripple;
import dev.catailog.vanisheddungeon.actors.hero.GravekeeperTalents;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.items.artifacts.BookOfTheDead;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.AbominationSprite;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import com.watabou.utils.Bundle;

public class Abomination extends DeadMinion {

	{
		spriteClass = AbominationSprite.class;

		HP = HT = 16;
		defenseSkill = 4;

		WANDERING = new Following();
		HUNTING = new Guarding();
		state = HUNTING;
	}

	public int patch = 0;

	//망자의 서로 지시한 자리. 없으면 헬을 따라다님
	private int defendingPos = -1;
	private boolean movingToDefendPos = false;
	//헬을 골라 따라오라고 지시받으면 다음 지시까지 싸우지 않고 따라오기만 한다
	private boolean holdingBack = false;
	//공격을 지시받은 적. 죽거나 안 보이기 전에는 무적이거나 더 가까운 적이 있어도 그 적만 노린다
	private int ordered = -1;

	@Override
	public void setup( BookOfTheDead book, Hero hero, int cost ) {
		patch = book.patch;
		super.setup( book, hero, cost );
	}

	@Override
	protected boolean act() {
		BookOfTheDead book = GravekeeperTalents.book( Dungeon.hero );
		if (book != null && book.level() != level) refreshStats( book );
		return super.act();
	}

	@Override
	public void refreshStats( BookOfTheDead book ) {
		level = book.level();
		patch = book.patch;
		super.refreshStats( book );
	}

	@Override
	protected float healthScale() {
		return GravekeeperTalents.ABOMINATION_HEALTH;
	}

	@Override
	protected float damageScale() {
		return GravekeeperTalents.ABOMINATION_DAMAGE;
	}

	@Override
	protected int growthSteps() {
		return temper + patch;
	}

	@Override
	public boolean isAbomination() {
		return true;
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		if (Dungeon.hero != null && Dungeon.hero.hasTalent( Talent.HEAVY_GRIP ) && enemy.isAlive()
				&& enemy.alignment == Alignment.ENEMY) {
			Buff.prolong( enemy, Cripple.class, GravekeeperTalents.heavyGripTurns() );
		}
		return damage;
	}

	//적을 고르면 공격, 헬을 고르면 싸우지 않고 따라옴, 빈 칸이면 그 칸으로 가서 머묾
	public void directTo( int cell ) {
		Char ch = Actor.findChar( cell );
		String said;
		ordered = -1;
		if (ch == Dungeon.hero) {
			followHero();
			holdingBack = true;
			said = "follow";
		} else if (ch != null && ch.alignment == Alignment.ENEMY && Dungeon.level.heroFOV[cell]) {
			holdingBack = false;
			defendingPos = -1;
			movingToDefendPos = false;
			ordered = ch.id();
			aggro( ch );
			target = ch.pos;
			said = "attack";
		} else {
			holdingBack = false;
			defendingPos = cell;
			movingToDefendPos = true;
			aggro( null );
			state = WANDERING;
			said = "move";
		}
		//지시가 먹혔는지 알 수 있게 흉물 머리 위에 받은 지시를 띄운다
		if (sprite != null) sprite.showStatus( CharSprite.NEUTRAL, Messages.get( this, "directed_" + said ) );
	}

	//앞서 받은 지시를 모두 잊고 끌어온 적을 먼저 친 뒤, 지시가 없을 때처럼 싸운다
	public void turnTo( Char foe ) {
		ordered = -1;
		holdingBack = false;
		defendingPos = -1;
		movingToDefendPos = false;
		aggro( foe );
	}

	public void followHero() {
		defendingPos = -1;
		movingToDefendPos = false;
		aggro( null );
		state = WANDERING;
	}

	public int defendingPos() {
		return defendingPos;
	}

	public boolean holdingBack() {
		return holdingBack;
	}

	@Override
	protected Char chooseEnemy() {
		if (holdingBack) return null;
		if (ordered != -1) {
			Char foe = (Char) Actor.findById( ordered );
			if (foe != null && foe.isAlive() && foe.alignment == Alignment.ENEMY && inSight( foe )) return foe;
			ordered = -1;
			//그대로 두면 지시가 끝난 뒤에도 그 적을 쫓는다
			if (enemy == foe) enemy = null;
		}
		return super.chooseEnemy();
	}

	//헬만 보고 있는 적도 고를 수 있으므로 헬의 시야도 친다
	private boolean inSight( Char foe ) {
		return foe.invisible <= 0 && (fieldOfView[foe.pos] || Dungeon.level.heroFOV[foe.pos]);
	}

	@Override
	public void aggro( Char ch ) {
		if (holdingBack && ch != null) return;
		enemy = ch;
		if (!movingToDefendPos && state != PASSIVE) {
			state = HUNTING;
		}
	}

	private class Following extends Mob.Wandering {

		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			if (enemyInFOV && !movingToDefendPos
					&& (defendingPos == -1 || !Dungeon.level.heroFOV[defendingPos] || canAttack( enemy ))) {

				enemySeen = true;
				notice();
				alerted = true;
				state = HUNTING;
				target = enemy.pos;

			} else {

				enemySeen = false;

				int oldPos = pos;
				target = defendingPos != -1 ? defendingPos : Dungeon.hero.pos;
				if (getCloser( target )) {
					spend( 1 / speed() );
					if (pos == defendingPos) movingToDefendPos = false;
					return moveSprite( oldPos, pos );
				} else {
					//지킬 자리로 더 갈 수 없으면 지금 자리를 지킨다
					if (movingToDefendPos) {
						defendingPos = pos;
						movingToDefendPos = false;
					}
					spend( TICK );
				}

			}
			return true;
		}
	}

	private class Guarding extends Mob.Hunting {

		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			if (enemyInFOV && defendingPos != -1 && Dungeon.level.heroFOV[defendingPos] && !canAttack( enemy )) {
				target = defendingPos;
				state = WANDERING;
				//시간을 쓰지 않고 넘기면 같은 순간에 사냥과 배회를 끝없이 오가므로 배회에서 시간을 쓴다
				return state.act( enemyInFOV, justAlerted );
			}
			return super.act( enemyInFOV, justAlerted );
		}
	}

	private static final String PATCH = "patch";
	private static final String DEFEND_POS = "defend_pos";
	private static final String MOVING_TO_DEFEND = "moving_to_defend";
	private static final String HOLDING_BACK = "holding_back";
	private static final String ORDERED = "ordered";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( PATCH, patch );
		bundle.put( DEFEND_POS, defendingPos );
		bundle.put( MOVING_TO_DEFEND, movingToDefendPos );
		bundle.put( HOLDING_BACK, holdingBack );
		bundle.put( ORDERED, ordered );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		patch = bundle.getInt( PATCH );
		if (bundle.contains( DEFEND_POS )) defendingPos = bundle.getInt( DEFEND_POS );
		movingToDefendPos = bundle.getBoolean( MOVING_TO_DEFEND );
		holdingBack = bundle.getBoolean( HOLDING_BACK );
		if (bundle.contains( ORDERED )) ordered = bundle.getInt( ORDERED );
	}
}
