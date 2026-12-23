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
import dev.catailog.vanisheddungeon.actors.buffs.AscensionChallenge;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.ChampionEnemy;
import dev.catailog.vanisheddungeon.actors.buffs.FlavourBuff;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.EarthenTotemistSprite;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class EarthenTotemist extends Mob {

	private static final float MAGIC_DAMAGE_FRACTION = 0.1f;

	private static final int WALL_TRIGGER_DISTANCE = 2;

	private static final int WALL_RING_RADIUS = 2;

	private static final float WALL_LIFETIME = 5f;
	private static final float WALL_COOLDOWN = 10f;

	{
		spriteClass = EarthenTotemistSprite.class;

		HP = HT = 50;
		defenseSkill = 17;

		EXP = 9;
		maxLvl = 17;

		loot = Generator.Category.WAND;
		lootChance = 0.03f;

		baseSpeed = 2f;

		HUNTING = new Hunting();
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 10, 20 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 22;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 6 );
	}

	//동굴의 놀 주술사와 같은 횟수를 셈
	@Override
	public float lootChance() {
		return super.lootChance() * (float)Math.pow( 1/3f, Dungeon.LimitedDrops.SHAMAN_WAND.count );
	}

	@Override
	public Item createLoot() {
		Dungeon.LimitedDrops.SHAMAN_WAND.count++;
		return super.createLoot();
	}

	//저항이 근접 공격과 마법 공격을 구분하게 하려고 씀
	public static class EarthenFist extends AttackSource {
		public EarthenFist( Char attacker ) {
			super( attacker );
		}
	}

	@Override
	public boolean attack( Char enemy, float dmgMulti, float dmgBonus, float accMulti ) {
		if (enemy == null) return false;

		if (enemy.isInvulnerable( getClass() )) {
			return super.attack( enemy, dmgMulti, dmgBonus, accMulti );
		}

		boolean visibleFight = Dungeon.level.heroFOV[pos] || Dungeon.level.heroFOV[enemy.pos];

		if (hit( this, enemy, accMulti, false )) {
			float dmg = damageRoll() * MAGIC_DAMAGE_FRACTION * dmgMulti + dmgBonus;
			dmg *= AscensionChallenge.statModifier( this );

			if (visibleFight) {
				Sample.INSTANCE.play( Assets.Sounds.HIT_MAGIC, 1f, Random.Float( 0.87f, 1.15f ) );
			}

			for (ChampionEnemy buff : buffs( ChampionEnemy.class )) {
				buff.onAttackProc( enemy );
			}
			dealScaledBlow( enemy, Math.round( dmg ), new EarthenFist( this ) );

			if (enemy.sprite != null) {
				enemy.sprite.flash();
			}

			if (!enemy.isAlive() && enemy == Dungeon.hero) {
				Dungeon.fail( this );
				GLog.n( GLog.MONSTER | GLog.HERO, Messages.capitalize( Messages.get( Char.class, "kill", name() ) ) );
			}
			return true;

		} else {
			if (enemy.sprite != null) {
				enemy.sprite.showStatus( CharSprite.NEUTRAL, enemy.defenseVerb() );
			}
			if (visibleFight) {
				Sample.INSTANCE.play( Assets.Sounds.MISS );
			}
			return false;
		}
	}

	public static class WallCooldown extends FlavourBuff {}

	private boolean raiseWalls() {
		Level level = Dungeon.level;
		int width = level.width();
		int height = level.height();
		int heroX = enemy.pos % width;
		int heroY = enemy.pos / width;

		ArrayList<Integer> cells = new ArrayList<>();
		for (int dy = -WALL_RING_RADIUS; dy <= WALL_RING_RADIUS; dy++) {
			for (int dx = -WALL_RING_RADIUS; dx <= WALL_RING_RADIUS; dx++) {
				boolean onRing = Math.max( Math.abs( dx ), Math.abs( dy ) ) == WALL_RING_RADIUS;
				boolean corner = Math.abs( dx ) == WALL_RING_RADIUS && Math.abs( dy ) == WALL_RING_RADIUS;
				if (!onRing || corner) continue;

				int x = heroX + dx;
				int y = heroY + dy;
				if (x < 0 || y < 0 || x >= width || y >= height) continue;

				int cell = x + y * width;
				if (canRaiseWall( cell )) {
					cells.add( cell );
				}
			}
		}

		if (cells.isEmpty()) return false;

		for (int cell : cells) {
			TotemWall.raise( cell, WALL_LIFETIME );
		}

		Sample.INSTANCE.play( Assets.Sounds.ROCKS );
		Dungeon.hero.interrupt();
		return true;
	}

	private boolean canRaiseWall( int cell ) {
		Level level = Dungeon.level;
		boolean shutDoor = level.map[cell] == Terrain.DOOR;
		boolean hazard = level.avoid[cell] && level.traps.get( cell ) == null;
		return level.passable[cell] && (shutDoor || !level.solid[cell]) && !hazard
				&& level.getTransition( cell ) == null
				&& level.heaps.get( cell ) == null
				&& Actor.findChar( cell ) == null;
	}

	private class Hunting extends Mob.Hunting {

		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			if (enemyInFOV && enemy == Dungeon.hero
					&& buff( WallCooldown.class ) == null
					&& distance( enemy ) <= WALL_TRIGGER_DISTANCE
					&& raiseWalls()) {
				Buff.prolong( EarthenTotemist.this, WallCooldown.class, WALL_COOLDOWN );
				spend( TICK );
				return true;
			}
			return super.act( enemyInFOV, justAlerted );
		}
	}
}
