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
import dev.catailog.vanisheddungeon.actors.AttackSource;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.actors.buffs.AscensionChallenge;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.CroakNoise;
import dev.catailog.vanisheddungeon.effects.CroakRing;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.features.HighGrass;
import dev.catailog.vanisheddungeon.levels.traps.GeyserTrap;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.plants.Plant;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.WatersacToadSprite;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.GameMath;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class WatersacToad extends Mob {

	private static final float CROAK_COOLDOWN = 10f;

	{
		spriteClass = WatersacToadSprite.class;

		HP = HT = 90;
		defenseSkill = 22;

		EXP = 16;
		maxLvl = 26;

		lootChance = 1f;

		HUNTING = new Hunting();
	}

	private float nextCroakTime = 0;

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

	private static final String NEXT_CROAK_TIME = "next_croak_time";

	@Override
	protected void fixTime( float decrement ) {
		super.fixTime( decrement );
		nextCroakTime -= decrement;
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(NEXT_CROAK_TIME, nextCroakTime);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		//당기지 않은 시각이 남은 옛 세이브는 쉬는 턴보다 훨씬 클 수 있음
		nextCroakTime = Math.min(bundle.getFloat(NEXT_CROAK_TIME), CROAK_COOLDOWN + 1);
	}

	//음파는 두꺼비와 따로 끝까지 퍼짐. 두꺼비가 죽으면 두꺼비의 버프도 사라지므로 영웅에게 붙임
	private boolean croak() {
		nextCroakTime = Actor.now() + CROAK_COOLDOWN;
		Buff.append( Dungeon.hero, CroakWave.class ).setup( this );
		if (sprite != null && sprite.visible) {
			sprite.zap( enemy.pos );
		}
		spend( TICK );
		return true;
	}

	private boolean wavesSpreading() {
		if (Dungeon.hero == null) return false;
		for (CroakWave wave : Dungeon.hero.buffs( CroakWave.class )) {
			if (wave.source == id()) return true;
		}
		return false;
	}

	private class Hunting extends Mob.Hunting {

		@Override
		public boolean act(boolean enemyInFOV, boolean justAlerted) {
			if (enemyInFOV && Actor.now() >= nextCroakTime && !wavesSpreading()){
				return croak();
			}
			return super.act(enemyInFOV, justAlerted);
		}
	}

	//저항이 근접 공격과 마법 공격을 구분하게 하려고 씀
	public static class Croak extends AttackSource {
		public Croak( Char attacker ) {
			super( attacker );
		}
	}

	public static class CroakWave extends Buff {

		private static final int MIN_DAMAGE = 14;
		private static final int MAX_DAMAGE = 20;

		public int center;
		private int source;
		private Char.Alignment alignment = Char.Alignment.ENEMY;
		private int depth;
		private int branch;

		private void setup( WatersacToad toad ) {
			center = toad.pos;
			source = toad.id();
			alignment = toad.alignment;
			strength = AscensionChallenge.statModifier( toad );
			depth = Dungeon.depth;
			branch = Dungeon.branch;
		}

		//두꺼비가 먼저 죽어도 파동은 남으므로 울 때 정해 둠
		private float strength = 1f;

		private int phase = Random.Int( CroakRing.FRAME_COUNT );
		private int radius = 0;
		private int[] shown = new int[0];

		private transient java.util.ArrayList<CroakRing> rings = new java.util.ArrayList<>();
		private transient int[] reach;
		private transient int lastRadius;

		private void survey() {
			PathFinder.buildDistanceMap( center, BArray.not( Dungeon.level.solid, null ), Dungeon.level.length() );
			reach = PathFinder.distance.clone();
			lastRadius = 0;
			for (int cell = 0; cell < reach.length; cell++) {
				if (reach[cell] != Integer.MAX_VALUE) {
					lastRadius = Math.max( lastRadius, Dungeon.level.distance( center, cell ) );
				}
			}
		}

		private int[] ring( int r ) {
			int w = Dungeon.level.width();
			int h = Dungeon.level.height();
			int cx = center % w;
			int cy = center / w;
			java.util.ArrayList<Integer> cells = new java.util.ArrayList<>();
			for (int x = cx - r; x <= cx + r; x++) {
				for (int y = cy - r; y <= cy + r; y++) {
					if (Math.max( Math.abs( x - cx ), Math.abs( y - cy ) ) != r) continue;
					if (x < 0 || y < 0 || x >= w || y >= h) continue;
					int cell = x + y * w;
					if (reach[cell] <= 2 * r) cells.add( cell );
				}
			}
			int[] result = new int[cells.size()];
			for (int i = 0; i < result.length; i++) result[i] = cells.get( i );
			return result;
		}

		private void dismissRings() {
			for (CroakRing ring : rings) ring.dismiss();
			rings.clear();
		}

		@Override
		public void detach() {
			dismissRings();
			super.detach();
		}

		//숨은 미믹 같은 중립은 맞지 않음
		private static Char foeAt( int cell ) {
			Char ch = Actor.findChar( cell );
			return ch == null || ch.alignment == Char.Alignment.NEUTRAL ? null : ch;
		}

		private void land( int cell ) {
			CroakNoise.at( cell );

			if (Dungeon.level.map[cell] == Terrain.HIGH_GRASS || Dungeon.level.map[cell] == Terrain.FURROWED_GRASS) {
				HighGrass.trample( Dungeon.level, cell );
			}
			Plant plant = Dungeon.level.plants.get( cell );
			if (plant != null) {
				plant.trigger();
			}

			Char ch = foeAt( cell );
			if (ch != null && ch.id() != source && ch.alignment != alignment) {
				ch.damage( Math.round( Random.NormalIntRange( MIN_DAMAGE, MAX_DAMAGE ) * strength ), new Croak( (Char) Actor.findById( source ) ) );
				if (ch.sprite != null && ch.sprite.visible) {
					CellEmitter.center( cell ).burst( Speck.factory( Speck.CROAK ), 8 );
				}

				if (ch == Dungeon.hero && !ch.isAlive()) {
					Dungeon.fail( WatersacToad.class );
					GLog.n( GLog.MONSTER | GLog.HERO, Messages.get( WatersacToad.class, "croak_kill" ) );
				}
			}
		}

		@Override
		public boolean act() {
			if (depth != Dungeon.depth || branch != Dungeon.branch) {
				detach();
				return true;
			}
			if (reach == null) survey();

			dismissRings();
			for (int cell : shown) {
				land( cell );
			}

			radius++;
			if (radius > lastRadius) {
				detach();
			} else {
				shown = ring( radius );
				for (int cell : shown) {
					GameScene.add( Blob.seed( cell, 2, Warning.class ) );
					CroakRing ring = new CroakRing( cell, phase );
					GameScene.effect( ring );
					rings.add( ring );
				}
			}

			spend( TICK );
			return true;
		}

		private static final String CENTER = "center";
		private static final String RADIUS = "radius";
		private static final String SHOWN = "shown";
		private static final String SOURCE = "source";
		private static final String ALIGNMENT = "alignment";
		private static final String STRENGTH = "strength";
		private static final String DEPTH = "depth";
		private static final String BRANCH = "branch";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put( CENTER, center );
			bundle.put( RADIUS, radius );
			bundle.put( SHOWN, shown );
			bundle.put( SOURCE, source );
			bundle.put( ALIGNMENT, alignment );
			bundle.put( STRENGTH, strength );
			bundle.put( DEPTH, depth );
			bundle.put( BRANCH, branch );
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			center = bundle.getInt( CENTER );
			radius = bundle.getInt( RADIUS );
			shown = bundle.getIntArray( SHOWN );
			source = bundle.getInt( SOURCE );
			alignment = bundle.getEnum( ALIGNMENT, Char.Alignment.class );
			strength = bundle.contains( STRENGTH ) ? bundle.getFloat( STRENGTH ) : 1f;
			depth = bundle.getInt( DEPTH );
			branch = bundle.getInt( BRANCH );
		}

		public static class Warning extends Blob {

			{
				actPriority = BUFF_PRIO - 1;
				alwaysVisible = true;
			}

			@Override
			protected void evolve() {
				for (int i = area.left; i < area.right; i++) {
					for (int j = area.top; j < area.bottom; j++) {
						int cell = i + j * Dungeon.level.width();
						off[cell] = (int) GameMath.gate( 0, cur[cell] - 1, 1 );
						volume += off[cell];
					}
				}
			}

			@Override
			public String tileDesc() {
				return Messages.get(this, "desc");
			}

			@Override
			public String tileName() {
				return Messages.get(this, "name");
			}
		}
	}
}
