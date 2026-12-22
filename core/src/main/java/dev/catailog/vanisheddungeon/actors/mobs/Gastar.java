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
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.particles.BlastParticle;
import dev.catailog.vanisheddungeon.effects.particles.SmokeParticle;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.potions.PotionOfHealing;
import dev.catailog.vanisheddungeon.levels.features.Chasm;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.GastarSprite;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class Gastar extends Mob {

	private static final float BURST_DAMAGE_MULTIPLIER = 1.25f;

	//체력이 바닥나도 가스타르는 바로 안 죽음. 제자리에서 깜빡이다가 터질 때 진짜로 죽음(경험치 지급).
	//gnoll brute의 격노와 같은 방식으로, 그때까지 isAlive()는 true를 반환
	private boolean primed = false;

	{
		spriteClass = GastarSprite.class;

		HP = HT = 40;
		defenseSkill = 15;

		EXP = 8;
		maxLvl = 16;

		loot = PotionOfHealing.class;
		lootChance = 0.1667f;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 5, 25 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 20;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 8);
	}

	//동굴의 흡혈 박쥐와 같은 횟수를 셈
	@Override
	public float lootChance() {
		return super.lootChance() * ((7f - Dungeon.LimitedDrops.BAT_HP.count) / 7f);
	}

	@Override
	public Item createLoot() {
		Dungeon.LimitedDrops.BAT_HP.count++;
		return super.createLoot();
	}

	protected int burstRange() {
		return 1;
	}

	protected int burstTurns() {
		return 1;
	}

	@Override
	public boolean isAlive() {
		return super.isAlive() || primed;
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (primed) return;
		super.damage( dmg, src );
	}

	@Override
	public void die( Object cause ) {
		if (!primed && cause != Chasm.class) {
			prime();
			return;
		}

		int cell = pos;
		primed = false;
		super.die( cause );
		if (cause != Chasm.class) {
			burst( cell );
		}
	}

	private void prime() {
		primed = true;
		HP = 0;

		if (sprite instanceof GastarSprite) {
			((GastarSprite) sprite).prime();
		}
		if (Dungeon.level.heroFOV[pos]) {
			GLog.w( Messages.get( Gastar.class, "warning", name() ) );
			Dungeon.hero.interrupt();
		}

		postpone( burstTurns() * TICK );
	}

	@Override
	protected boolean act() {
		if (primed) {
			die( null );
			return true;
		}
		return super.act();
	}

	@Override
	public synchronized void updateSpriteState() {
		super.updateSpriteState();
		if (primed && sprite instanceof GastarSprite) {
			((GastarSprite) sprite).prime();
		}
	}

	private void burst( int cell ) {
		Sample.INSTANCE.play( Assets.Sounds.BLAST );

		if (Dungeon.level.heroFOV[cell]) {
			CellEmitter.center( cell ).burst( BlastParticle.FACTORY, 30 );
		}

		boolean[] open = new boolean[Dungeon.level.length()];
		BArray.not( Dungeon.level.solid, open );
		PathFinder.buildDistanceMap( cell, open, burstRange() );

		ArrayList<Char> victims = new ArrayList<>();
		for (int i = 0; i < PathFinder.distance.length; i++) {
			if (PathFinder.distance[i] == Integer.MAX_VALUE) continue;

			if (Dungeon.level.heroFOV[i]) {
				CellEmitter.get( i ).burst( SmokeParticle.FACTORY, 4 );
			}
			Char ch = Actor.findChar( i );
			if (ch != null) {
				victims.add( ch );
			}
		}

		for (Char ch : victims) {
			if (!ch.isAlive()) continue;

			int dmg = Math.max( 0, Math.round( damageRoll() * BURST_DAMAGE_MULTIPLIER ) - (ch.drRoll() + ch.drRoll()) );
			ch.damage( dmg, this );

			if (ch == Dungeon.hero && !ch.isAlive()) {
				Dungeon.fail( this );
				GLog.n( GLog.MONSTER | GLog.HERO, Messages.get( Gastar.class, "explo_kill" ) );
			}
		}
	}

	private static final String PRIMED = "primed";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( PRIMED, primed );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		primed = bundle.getBoolean( PRIMED );
	}
}
