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
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.items.wands.WandOfBlastWave;
import dev.catailog.vanisheddungeon.mechanics.Ballistica;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.HornSoldierSprite;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

public class HornSoldier extends GnollGuard {

	{
		spriteClass = HornSoldierSprite.class;

		HUNTING = new Hunting();

		properties.add( Property.INSECT );
	}

	private static final int CHARGE_RANGE = 3;
	private static final int CHARGE_COOLDOWN = 5;
	private static final int KNOCKBACK = 1;
	private static final float CHARGE_SECONDS_A_CELL = 0.08f;

	private int chargeCooldown = 0;
	private int chargeStep = 0;

	@Override
	protected boolean canAttack( Char enemy ) {
		return Dungeon.level.adjacent( pos, enemy.pos );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 6, 12 );
	}

	@Override
	public void forgetForetold() {
		chargeStep = 0;
	}

	@Override
	protected boolean act() {
		if (chargeStep != 0 && (paralysed > 0 || state != HUNTING)) {
			forgetForetold();
			if (sprite != null) sprite.idle();
		}
		return super.act();
	}

	private boolean open( int cell ){
		return Dungeon.level.passable[cell] && !Dungeon.level.solid[cell];
	}

	private int chargeStepTo( Char enemy ){
		int w = Dungeon.level.width();
		int dx = enemy.pos % w - pos % w;
		int dy = enemy.pos / w - pos / w;
		int dist = Dungeon.level.distance( pos, enemy.pos );
		if (rooted || dist < 2 || dist > CHARGE_RANGE) return 0;
		if (dx != 0 && dy != 0 && Math.abs(dx) != Math.abs(dy)) return 0;
		int step = Integer.signum(dx) + Integer.signum(dy) * w;
		for (int cell = pos + step; cell != enemy.pos; cell += step){
			if (!open( cell ) || Actor.findChar( cell ) != null) return 0;
		}
		return step;
	}

	private void markCharge( int step ){
		chargeStep = step;
		for (int i = 1, cell = pos + step; i <= CHARGE_RANGE && open( cell ); i++, cell += step){
			GameScene.targetedCell( cell, TICK );
		}
		sprite.turnTo( pos, pos + step );
		if (sprite instanceof HornSoldierSprite){
			((HornSoldierSprite) sprite).charge();
		}
		if (Dungeon.level.heroFOV[pos]){
			GLog.w( Messages.get( this, "charge" ) );
		}
		Dungeon.hero.interrupt();
		chargeCooldown = CHARGE_COOLDOWN;
		spend( TICK );
	}

	@Override
	public void updateSpriteState(){
		super.updateSpriteState();
		if (chargeStep != 0 && sprite instanceof HornSoldierSprite){
			((HornSoldierSprite) sprite).charge();
		}
	}

	private boolean charge(){
		int step = chargeStep;
		chargeStep = 0;

		int end = pos;
		Char hit = null;
		for (int i = 1; i <= CHARGE_RANGE; i++){
			int next = end + step;
			if (!open( next )) break;
			Char ch = Actor.findChar( next );
			if (ch != null){
				if (ch.alignment != alignment) hit = ch;
				break;
			}
			if (rooted) break;
			end = next;
		}

		spend( TICK );
		if (sprite != null) sprite.idle();
		final Char struck = hit;
		final int heading = step;
		int from = pos;
		if (end == pos){
			strike( struck, heading );
			return true;
		}
		move( end );
		if (sprite == null || sprite.parent == null || !(Dungeon.level.heroFOV[from] || Dungeon.level.heroFOV[end])){
			if (sprite != null) sprite.place( end );
			strike( struck, heading );
			return true;
		}
		sprite.dash( from, end, CHARGE_SECONDS_A_CELL * Dungeon.level.distance( from, end ), new Callback() {
			@Override
			public void call() {
				strike( struck, heading );
				next();
			}
		} );
		if (sprite instanceof HornSoldierSprite){
			((HornSoldierSprite) sprite).charge();
		}
		return false;
	}

	private void strike( Char hit, int step ){
		if (hit != null){
			Sample.INSTANCE.play( Assets.Sounds.HIT_STRONG );
			PixelScene.shake( 1, 0.3f );
			hit.damage( Random.NormalIntRange( 8, 14 ), this );
			if (hit.tookLastHit()){
				WandOfBlastWave.throwChar( hit, new Ballistica( hit.pos, hit.pos + step, Ballistica.MAGIC_BOLT ),
						KNOCKBACK, false, true, this );
			} else if (hit == Dungeon.hero && !hit.isAlive()){
				GLog.n( GLog.MONSTER | GLog.HERO, Messages.capitalize( Messages.get( Char.class, "kill", name() ) ) );
				Dungeon.fail( this );
			}
		}
	}

	@Override
	protected boolean huntsOwnWayWhileSparing() {
		return chargeStep != 0;
	}

	protected class Hunting extends Mob.Hunting {

		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			if (chargeStep != 0){
				return charge();
			}
			if (chargeCooldown > 0) chargeCooldown--;
			if (enemyInFOV && chargeCooldown <= 0){
				int step = chargeStepTo( enemy );
				if (step != 0){
					enemySeen = true;
					markCharge( step );
					return true;
				}
			}
			return super.act( enemyInFOV, justAlerted );
		}
	}

	private static final String CHARGE_COOLDOWN_KEY = "charge_cooldown";
	private static final String CHARGE_STEP = "charge_step";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( CHARGE_COOLDOWN_KEY, chargeCooldown );
		bundle.put( CHARGE_STEP, chargeStep );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		chargeCooldown = bundle.getInt( CHARGE_COOLDOWN_KEY );
		chargeStep = bundle.getInt( CHARGE_STEP );
	}
}
