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
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Paralysis;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.effects.Splash;
import dev.catailog.vanisheddungeon.effects.TargetedCell;
import dev.catailog.vanisheddungeon.effects.particles.BlastParticle;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.mechanics.Ballistica;
import dev.catailog.vanisheddungeon.mechanics.ConeAOE;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.BombardierSprite;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class Bombardier extends GnollSapper {

	{
		spriteClass = BombardierSprite.class;
	}

	private static final float CHIEF_STUN = 3f;

	private static final int SPRAY_RANGE = 3;
	private static final float SPRAY_DEGREES = 90f;

	private ArrayList<Integer> sprayCells = new ArrayList<>();

	@Override
	protected boolean useAbility() {
		if (Dungeon.level.distance(pos, enemy.pos) > SPRAY_RANGE) return false;

		ConeAOE cone = new ConeAOE(new Ballistica(pos, enemy.pos, Ballistica.STOP_SOLID), SPRAY_RANGE, SPRAY_DEGREES,
				Ballistica.STOP_SOLID);
		sprayCells.clear();
		sprayCells.addAll(cone.cells);
		sprayCells.remove((Integer) pos);
		if (!sprayCells.contains(enemy.pos)) return false;

		for (int i : sprayCells){
			sprite.parent.add(new TargetedCell(i, 0xFF0000));
		}
		sprite.turnTo(pos, enemy.pos);
		Dungeon.hero.interrupt();
		abilityCooldown = Random.NormalIntRange(4, 6);
		spend(TICK);
		return true;
	}

	private void spray(){
		final ArrayList<Integer> cells = new ArrayList<>(sprayCells);
		sprayCells.clear();
		int aim = cells.get(0);
		for (int i : cells){
			if (Dungeon.level.distance(pos, i) > Dungeon.level.distance(pos, aim)) aim = i;
		}
		//모션만 재생. 분무는 즉시 들어가고, 모션이 끝난 뒤 근접 타격으로 들어가지 않음
		if (sprite != null && sprite.visible){
			sprite.attack(aim, new Callback() {
				@Override
				public void call() {
				}
			});
		}
		Sample.INSTANCE.play(Assets.Sounds.GAS);
		for (int i : cells){
			CellEmitter.get(i).burst(Speck.factory(Speck.STEAM), 4);
			Char ch = Actor.findChar(i);
			if (ch == null || ch == this || ch.alignment == alignment || !ch.isAlive()) continue;
			ch.damage(Random.NormalIntRange(6, 12), this);
			if (ch == Dungeon.hero && !ch.isAlive()){
				GLog.n( Messages.capitalize(Messages.get(Char.class, "kill", name())) );
				Dungeon.fail( this );
			}
		}
	}

	private boolean primed = false;
	private Object killer;

	@Override
	protected boolean act() {
		if (primed){
			super.die( killer );
			burst();
			return true;
		}
		if (!sprayCells.isEmpty()){
			spray();
			spend(TICK);
			return true;
		}
		return super.act();
	}

	private static final String SPRAY_CELLS = "spray_cells";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		int[] cells = new int[sprayCells.size()];
		for (int i = 0; i < cells.length; i++) cells[i] = sprayCells.get(i);
		bundle.put( SPRAY_CELLS, cells );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		sprayCells.clear();
		if (bundle.contains( SPRAY_CELLS )){
			for (int i : bundle.getIntArray( SPRAY_CELLS )) sprayCells.add( i );
		}
	}

	@Override
	public void die( Object cause ) {
		if (primed) return;
		primed = true;
		killer = cause;
		HP = 1;
		timeToNow();
		spend( TICK );

		for (int i : PathFinder.NEIGHBOURS9){
			if (!Dungeon.level.solid[pos + i]){
				sprite.parent.add( new TargetedCell( pos + i, 0xFF0000 ) );
			}
		}
		if (sprite instanceof BombardierSprite){
			((BombardierSprite) sprite).prime();
		}
		Sample.INSTANCE.play( Assets.Sounds.BURNING );
		if (Dungeon.level.heroFOV[pos]){
			GLog.w( Messages.get( this, "primed" ) );
		}
	}

	@Override
	public boolean isInvulnerable( Class effect ) {
		return primed || super.isInvulnerable( effect );
	}

	private void burst(){
		Sample.INSTANCE.play( Assets.Sounds.BLAST );
		CellEmitter.center( pos ).burst( BlastParticle.FACTORY, 20 );

		for (int i : PathFinder.NEIGHBOURS9){
			int cell = pos + i;
			if (Dungeon.level.map[cell] == Terrain.MINE_BOULDER || Dungeon.level.map[cell] == Terrain.BARRICADE){
				Level.set( cell, Terrain.EMPTY_DECO );
				GameScene.updateMap( cell );
				Splash.at( cell, 0x555555, 8 );
			}

			Char ch = Actor.findChar( cell );
			if (ch == null || ch == this || !ch.isAlive()) continue;

			if (ch instanceof HornChief){
				Buff.prolong( ch, Paralysis.class, CHIEF_STUN );
			} else {
				ch.damage( Random.NormalIntRange( 6, 12 ), this );
				if (ch == Dungeon.hero && !ch.isAlive()){
					GLog.n( Messages.capitalize(Messages.get(Char.class, "kill", name())) );
					Dungeon.fail( this );
				}
			}
		}
		Dungeon.observe();
	}
}
