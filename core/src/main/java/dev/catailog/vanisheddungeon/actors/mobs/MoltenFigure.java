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
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.actors.blobs.Fire;
import dev.catailog.vanisheddungeon.effects.MoltenBurrowEffect;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.levels.features.Door;
import dev.catailog.vanisheddungeon.mechanics.Ballistica;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.MoltenFigureSprite;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.GameMath;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class MoltenFigure extends Mob {

	private static final int FIRE_VOLUME = 4;

	{
		spriteClass = MoltenFigureSprite.class;

		HP = HT = 100;
		defenseSkill = 24;

		EXP = 15;
		maxLvl = 26;

		loot = Generator.Category.STONE;
		lootChance = 0.33f;

		properties.add(Property.FIERY);
		properties.add(Property.INORGANIC);

		HUNTING = new Hunting();
	}

	private int markedCell = -1;

	private float abilityCooldown = 0;

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 24, 34 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 38;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 8);
	}

	private static final String MARKED_CELL = "marked_cell";
	private static final String ABILITY_CD = "ability_cd";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(MARKED_CELL, markedCell);
		bundle.put(ABILITY_CD, abilityCooldown);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		markedCell = bundle.getInt(MARKED_CELL);
		abilityCooldown = bundle.getFloat(ABILITY_CD);
	}

	@Override
	public void forgetForetold() {
		markedCell = -1;
	}

	@Override
	protected boolean act() {
		if (state != HUNTING || paralysed > 0){
			forgetForetold();
		}

		boolean result = super.act();
		if (paralysed <= 0) abilityCooldown--;
		return result;
	}

	private int cellBeside( Char target ) {
		int best = -1;
		for (int n : PathFinder.NEIGHBOURS8) {
			int cell = target.pos + n;
			if (!Dungeon.level.passable[cell] || Dungeon.level.solid[cell] || Actor.findChar( cell ) != null) {
				continue;
			}
			if (best == -1 || Dungeon.level.trueDistance( pos, cell ) < Dungeon.level.trueDistance( pos, best )) {
				best = cell;
			}
		}
		return best;
	}

	private int landingCell( int cell ) {
		if (Actor.findChar( cell ) == null) {
			return cell;
		}
		int bounce = -1;
		for (int n : PathFinder.NEIGHBOURS8) {
			int c = cell + n;
			if (Actor.findChar( c ) == null && Dungeon.level.passable[c]
					&& (bounce == -1 || Dungeon.level.trueDistance( pos, c ) < Dungeon.level.trueDistance( pos, bounce ))) {
				bounce = c;
			}
		}
		return bounce;
	}

	private void burrowTo( int landing ) {
		int origin = pos;
		if (sprite != null && sprite.parent != null) {
			MoltenBurrowEffect.at( origin, sprite.flipHorizontal );
		}

		Door.vacate( pos );
		pos = landing;
		Dungeon.level.occupyCell( this );
		if (sprite != null) {
			sprite.turnTo( origin, landing );
			sprite.place( landing );
			sprite.visible = visibleToHero();
			if (sprite instanceof MoltenFigureSprite) ((MoltenFigureSprite) sprite).unburrow();
		}

		for (int i : PathFinder.NEIGHBOURS9) {
			int cell = landing + i;
			if (!Dungeon.level.solid[cell]) {
				GameScene.add( Blob.seed( cell, FIRE_VOLUME, Fire.class ) );
				Fire.burn( cell );
			}
		}
	}

	@Override
	protected boolean huntsOwnWayWhileSparing() {
		return markedCell != -1;
	}

	private class Hunting extends Mob.Hunting {

		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {

			if (markedCell != -1) {

				abilityCooldown = Random.NormalIntRange(2, 4);

				int landing = rooted ? -1 : landingCell( markedCell );
				markedCell = -1;

				if (landing != -1) {
					burrowTo( landing );
				}
				spend( TICK );
				return true;
			}

			if (enemyInFOV && abilityCooldown <= 0 && !rooted && !canAttack( enemy )
					&& Dungeon.level.distance( pos, enemy.pos ) >= 3) {

				int cell = cellBeside( enemy );
				if (cell != -1) {
					Ballistica b = new Ballistica( pos, cell, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID );
					if (b.collisionPos == cell) {
						markedCell = cell;
						if (sprite != null) {
							sprite.turnTo( pos, cell );
							sprite.idle();
						}
						float delay = GameMath.gate( attackDelay(), (int)Math.ceil( enemy.cooldown() ), 3 * attackDelay() );
						spend( delay );
						if (Dungeon.level.heroFOV[pos] || Dungeon.level.heroFOV[cell]) {
							GLog.w( Messages.get( MoltenFigure.this, "burrow" ) );
							GameScene.targetedCell( cell, delay );
							Dungeon.hero.interrupt();
						}
						return true;
					}
				}
			}

			return super.act( enemyInFOV, justAlerted );
		}
	}
}
