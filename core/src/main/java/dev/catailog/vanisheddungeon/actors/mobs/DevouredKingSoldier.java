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
import dev.catailog.vanisheddungeon.actors.blobs.BewilderGas;
import dev.catailog.vanisheddungeon.actors.buffs.BossOpeningCount;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.mobs.DevouredKingRules.Order;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.DevouredKingSoldierSprite;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.function.IntPredicate;

//왕의 명령도 요그제바의 명령도 들은 그대로 따르는 병사
public class DevouredKingSoldier extends Mob {

	{
		spriteClass = DevouredKingSoldierSprite.class;

		HP = HT = 60;
		defenseSkill = 20;
		EXP = 0;
		viewDistance = 30;
		state = HUNTING;

		properties.add( Property.SUMMON );
		properties.add( Property.DEMONIC );
	}

	private Order order = null;
	private int orderLeft;
	private int orderedAt;
	private boolean able;
	private int stiffTurns = 0;
	private boolean rising = false;

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 14, 22 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 32;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 8 );
	}

	void rise() {
		rising = true;
	}

	//용암에 덮여 올라오는 동안에는 영웅을 보고 있어도 기습을 받는다
	@Override
	public boolean surprisedBy( Char enemy, boolean attacking ) {
		if (rising && enemy == Dungeon.hero && (!attacking || enemy.canSurpriseAttack())) return true;
		return super.surprisedBy( enemy, attacking );
	}

	public boolean isStiff() {
		return stiffTurns > 0;
	}

	public boolean standsAtOrder() {
		return order == Order.STOP || order == Order.WAIT;
	}

	private DevouredKing king() {
		for (Mob mob : Dungeon.level.mobs) {
			if (mob instanceof DevouredKing) return (DevouredKing) mob;
		}
		return null;
	}

	private IntPredicate goal() {
		int king = king().pos;
		return order == Order.COME
				? cell -> Dungeon.level.distance( cell, king ) <= DevouredKingRules.NEAR
				: cell -> Dungeon.level.distance( cell, king ) >= DevouredKingRules.FAR;
	}

	private boolean[] free( boolean pastOthers ) {
		DevouredKing king = king();
		boolean[] free = new boolean[Dungeon.level.length()];
		for (int cell = 0; cell < free.length; cell++) {
			Char ch = Actor.findChar( cell );
			free[cell] = cell == pos || Dungeon.level.passable[cell] && (ch == null || pastOthers && ch != king);
		}
		return free;
	}

	//다른 이들이 막지만 않으면 지킬 수 있는 명령을 못 지켰을 때만 벌을 받는다
	void hear( Order order, int actions ) {
		this.order = order;
		orderLeft = actions;
		orderedAt = pos;
		able = true;
		if (order.isDistance()) {
			int steps = DevouredKingRules.stepsTo( free( true ), Dungeon.level.width(), pos, goal() );
			able = steps != -1 && steps <= actions;
		}
	}

	void forget() {
		order = null;
	}

	void stiffen( int turns ) {
		if (order != null) judge();
		if (!isAlive()) return;
		stiffTurns = turns;
		Buff.affect( this, Stiffened.class ).start( turns );
	}

	//다 따르기 전에 굳으면 남은 행동으로 닿을 수 있었는지로 가린다
	private boolean obeying() {
		if (order == Order.STOP) return pos == orderedAt;
		if (!order.isDistance() || goal().test( pos )) return true;
		if (orderLeft <= 0 || rooted || paralysed > 0) return false;
		int steps = DevouredKingRules.stepsTo( free( false ), Dungeon.level.width(), pos, goal() );
		return steps != -1 && steps <= orderLeft;
	}

	private void judge() {
		boolean obeyed = obeying();
		order = null;
		if (obeyed || !able) return;
		sprite.showStatus( CharSprite.NEGATIVE, Messages.get( this, "punished" ) );
		if (Dungeon.level.heroFOV[pos]) GLog.i( Messages.get( this, "punished_why", name() ) );
		damage( HT / 2, king() );
	}

	@Override
	protected boolean act() {
		rising = false;
		if (king() == null || !isFoe()) order = null;
		if (stiffTurns > 0) {
			order = null;
			if (--stiffTurns == 0) Buff.detach( this, Stiffened.class );
			spend( TICK );
			return true;
		}

		if (!isFoe()) return super.act();
		if (order == null || !Dungeon.hero.isAlive()) return chase();

		if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()) {
			fieldOfView = new boolean[Dungeon.level.length()];
		}
		Dungeon.level.updateFieldOfView( this, fieldOfView );
		//명령을 따르는 동안에도 영웅을 본다. 안 그러면 명령 내내 기습을 받는다
		enemySeen = Dungeon.hero.invisible <= 0 && fieldOfView[Dungeon.hero.pos];

		Order heard = order;
		int from = pos;
		boolean walked = false;
		if (heard.isDistance() && !rooted && paralysed <= 0) {
			int step = DevouredKingRules.nextStep( free( false ), Dungeon.level.width(), pos, goal() );
			if (step != -1) {
				move( step );
				walked = pos != from;
			}
		}
		if (--orderLeft <= 0) {
			judge();
			if (!isAlive()) return true;
		}

		if (paralysed > 0) return super.act();
		if (walked) {
			spend( 1 / speed() );
			return moveSprite( from, pos );
		}
		if (heard == Order.HANDS_OFF) return follow();
		if (heard != Order.WAIT && Dungeon.hero.invisible <= 0 && !isCharmedBy( Dungeon.hero )
				&& !BewilderGas.spares( this, Dungeon.hero ) && canAttack( Dungeon.hero )) {
			enemy = Dungeon.hero;
			return doAttack( Dungeon.hero );
		}
		spend( TICK );
		return true;
	}

	private boolean chase() {
		if (state == WANDERING) state = HUNTING;
		if (Dungeon.hero.invisible <= 0) target = Dungeon.hero.pos;
		return super.act();
	}

	private boolean follow() {
		int from = pos;
		if (!Dungeon.level.adjacent( pos, Dungeon.hero.pos ) && getCloser( Dungeon.hero.pos )) {
			spend( 1 / speed() );
			return moveSprite( from, pos );
		}
		spend( TICK );
		return true;
	}

	@Override
	public int defenseSkill( Char enemy ) {
		DevouredKingDecree.noteHeroStrike( enemy );
		return super.defenseSkill( enemy );
	}

	@Override
	public void damage( int dmg, Object src ) {
		DevouredKingDecree.noteHeroStrike( src );
		super.damage( dmg, src );
	}

	private static final String STIFF = "stiff";
	private static final String RISING = "rising";
	private static final String ORDER = "order";
	private static final String ORDER_LEFT = "order_left";
	private static final String ORDERED_AT = "ordered_at";
	private static final String ABLE = "able";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( STIFF, stiffTurns );
		bundle.put( RISING, rising );
		if (order == null) return;
		bundle.put( ORDER, order );
		bundle.put( ORDER_LEFT, orderLeft );
		bundle.put( ORDERED_AT, orderedAt );
		bundle.put( ABLE, able );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		stiffTurns = bundle.getInt( STIFF );
		rising = bundle.getBoolean( RISING );
		order = bundle.contains( ORDER ) ? bundle.getEnum( ORDER, Order.class ) : null;
		orderLeft = bundle.getInt( ORDER_LEFT );
		orderedAt = bundle.getInt( ORDERED_AT );
		able = bundle.getBoolean( ABLE );
	}

	public static class Stiffened extends BossOpeningCount {

		@Override
		public int icon() {
			return BuffIndicator.STIFFENED;
		}

		@Override
		protected int left() {
			return target instanceof DevouredKingSoldier ? ((DevouredKingSoldier) target).stiffTurns : 0;
		}
	}
}
