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

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.AttackSource;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.blobs.Fire;
import dev.catailog.vanisheddungeon.actors.buffs.AscensionChallenge;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.effects.Splash;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.levels.traps.GeyserTrap;
import dev.catailog.vanisheddungeon.mechanics.Ballistica;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.WatersacToadSprite;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.GameMath;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class WatersacToad extends Mob {

	private static final float SPIT_COOLDOWN = 5f;
	private static final int MIN_DAMAGE = 14;
	private static final int MAX_DAMAGE = 20;
	private static final int COOLANT_COLOR = 0xFF8FE4E0;

	{
		spriteClass = WatersacToadSprite.class;

		HP = HT = 90;
		defenseSkill = 22;

		EXP = 16;
		maxLvl = 26;

		lootChance = 1f;

		HUNTING = new Hunting();
	}

	private float nextSpitTime = 0;
	//냉각수가 떨어질 3x3의 가운데. 예고하지 않았으면 -1
	private int markedCell = -1;

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 20, 28 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 36;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 8);
	}

	@Override
	public Item createLoot() {
		return Eye.dewSeedOrStone( pos );
	}

	@Override
	public void die( Object cause ) {
		GeyserTrap geyser = new GeyserTrap();
		geyser.pos = pos;
		geyser.source = this;
		geyser.activate();
		super.die( cause );
	}

	private static final String NEXT_SPIT_TIME = "next_spit_time";
	private static final String MARKED_CELL = "marked_cell";

	@Override
	protected void fixTime( float decrement ) {
		super.fixTime( decrement );
		nextSpitTime -= decrement;
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(NEXT_SPIT_TIME, nextSpitTime);
		bundle.put(MARKED_CELL, markedCell);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		nextSpitTime = Math.min(bundle.getFloat(NEXT_SPIT_TIME), SPIT_COOLDOWN + 1);
		markedCell = bundle.contains(MARKED_CELL) ? bundle.getInt(MARKED_CELL) : -1;
	}

	@Override
	public void forgetForetold() {
		if (markedCell == -1) return;
		markedCell = -1;
		if (sprite != null) sprite.idle();
	}

	@Override
	public void updateSpriteState() {
		super.updateSpriteState();
		if (markedCell != -1 && sprite instanceof WatersacToadSprite) ((WatersacToadSprite) sprite).swell();
	}

	@Override
	protected boolean act() {
		if (state != HUNTING || paralysed > 0) forgetForetold();
		return super.act();
	}

	@Override
	protected boolean huntsOwnWayWhileSparing() {
		return markedCell != -1;
	}

	private boolean canReach( int cell ) {
		return new Ballistica( pos, cell, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID ).collisionPos == cell;
	}

	private void foretell() {
		markedCell = enemy.pos;
		if (sprite != null) {
			sprite.turnTo( pos, markedCell );
			if (sprite instanceof WatersacToadSprite) ((WatersacToadSprite) sprite).swell();
		}
		float delay = GameMath.gate( attackDelay(), (int) Math.ceil( enemy.cooldown() ), 3 * attackDelay() );
		spend( delay );
		if (!Dungeon.level.heroFOV[pos] && !Dungeon.level.heroFOV[markedCell]) return;
		for (int i : PathFinder.NEIGHBOURS9) {
			if (!Dungeon.level.solid[markedCell + i]) GameScene.targetedCell( markedCell + i, delay );
		}
		GLog.w( GLog.MONSTER, Messages.get( this, "swell" ) );
		Dungeon.hero.interrupt();
	}

	private boolean spit() {
		int cell = markedCell;
		markedCell = -1;
		nextSpitTime = Actor.now() + SPIT_COOLDOWN;
		spend( TICK );
		if (sprite instanceof WatersacToadSprite && sprite.parent != null && (sprite.visible || Dungeon.level.heroFOV[cell])) {
			((WatersacToadSprite) sprite).spit( cell, () -> {
				land( cell );
				next();
			} );
			return false;
		}
		land( cell );
		return true;
	}

	private void land( int center ) {
		if (Dungeon.level.heroFOV[center]) {
			Sample.INSTANCE.play( Assets.Sounds.WATER );
			CellEmitter.center( center ).burst( Speck.factory( Speck.COOLANT ), 1 );
		}
		float strength = AscensionChallenge.statModifier( this );
		Fire fire = (Fire) Dungeon.level.blobs.get( Fire.class );
		for (int i : PathFinder.NEIGHBOURS9) {
			int cell = center + i;
			if (Dungeon.level.solid[cell]) continue;
			Dungeon.level.setCellToWater( cell );
			if (fire != null) fire.clear( cell );
			if (Dungeon.level.heroFOV[cell]) Splash.at( cell, COOLANT_COLOR, 3 );

			//숨은 미믹 같은 중립은 맞지 않음
			Char ch = Actor.findChar( cell );
			if (ch == null || ch == this || ch.alignment == Alignment.NEUTRAL) continue;
			ch.damage( Math.round( Random.NormalIntRange( MIN_DAMAGE, MAX_DAMAGE ) * strength ), new Coolant( this ) );
			if (ch.isAlive()) {
				if (!ch.flying) ch.douse();
			} else if (ch == Dungeon.hero) {
				Dungeon.fail( WatersacToad.class );
				GLog.n( GLog.MONSTER | GLog.HERO, Messages.get( this, "coolant_kill" ) );
			}
		}
	}

	private class Hunting extends Mob.Hunting {

		@Override
		public boolean act(boolean enemyInFOV, boolean justAlerted) {
			if (markedCell != -1) return spit();
			if (enemyInFOV && Actor.now() >= nextSpitTime && canReach( enemy.pos )) {
				foretell();
				return true;
			}
			return super.act(enemyInFOV, justAlerted);
		}
	}

	//저항과 약점이 근접 공격과 냉각수를 구분하게 하려고 씀
	public static class Coolant extends AttackSource {
		public Coolant( Char attacker ) {
			super( attacker );
		}
	}
}
