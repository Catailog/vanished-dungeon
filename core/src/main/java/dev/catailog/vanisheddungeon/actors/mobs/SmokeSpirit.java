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
import dev.catailog.vanisheddungeon.actors.blobs.Smog;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.mechanics.Ballistica;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.SmokeSpiritSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class SmokeSpirit extends Mob {

	private static final int SMOG_VOLUME = 120;

	private static final float SMOG_COOLDOWN = 10f;

	{
		spriteClass = SmokeSpiritSprite.class;

		HP = HT = 60;
		defenseSkill = 26;

		EXP = 12;
		maxLvl = 26;

		flying = true;

		properties.add( Property.INORGANIC );

		lootChance = 0.33f;

		HUNTING = new Hunting();
	}

	private int smogTarget = -1;

	private float nextSmogTime = 0;

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 18, 26 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 34;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 4);
	}

	@Override
	public Item createLoot() {
		return Succubus.randomScroll();
	}

	@Override
	public void die( Object cause ) {
		flying = false;
		GameScene.add( Blob.seed( pos, SMOG_VOLUME, Smog.class ) );
		super.die( cause );
	}

	private static final String NEXT_SMOG_TIME = "next_smog_time";

	@Override
	protected void fixTime( float decrement ) {
		super.fixTime( decrement );
		nextSmogTime -= decrement;
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(NEXT_SMOG_TIME, nextSmogTime);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		//당기지 않은 시각이 남은 옛 세이브는 쉬는 턴보다 훨씬 클 수 있음
		nextSmogTime = Math.min(bundle.getFloat(NEXT_SMOG_TIME), SMOG_COOLDOWN + 1);
	}

	private int cellInFrontOf( Char target ) {
		Ballistica line = new Ballistica( pos, target.pos, Ballistica.STOP_TARGET );
		int cell = line.path.get( Math.max( 0, line.dist - 1 ) );
		//모퉁이 너머를 겨누면 바로 앞 칸이 벽 속일 수 있음
		return Dungeon.level.solid[cell] ? target.pos : cell;
	}

	private boolean shootSmog( int cell ) {
		nextSmogTime = Actor.now() + SMOG_COOLDOWN;
		smogTarget = cell;
		spend( TICK );

		if (sprite != null && sprite.visible) {
			sprite.zap( cell );
			return false;
		}

		releaseSmog();
		return true;
	}

	private void releaseSmog() {
		GameScene.add( Blob.seed( smogTarget, SMOG_VOLUME, Smog.class ) );
		smogTarget = -1;
	}

	public void onZapComplete() {
		releaseSmog();
		next();
	}

	private class Hunting extends Mob.Hunting {

		@Override
		public boolean act(boolean enemyInFOV, boolean justAlerted) {
			if (enemyInFOV && Actor.now() >= nextSmogTime){
				return shootSmog( cellInFrontOf( enemy ) );
			}
			return super.act(enemyInFOV, justAlerted);
		}
	}
}
