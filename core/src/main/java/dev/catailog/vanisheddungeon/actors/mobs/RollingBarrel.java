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
import dev.catailog.vanisheddungeon.actors.CellSharing;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.actors.blobs.Fire;
import dev.catailog.vanisheddungeon.actors.blobs.ScatteredFlame;
import dev.catailog.vanisheddungeon.actors.blobs.SpilledSpirits;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Burning;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.Splash;
import dev.catailog.vanisheddungeon.effects.particles.FlameParticle;
import dev.catailog.vanisheddungeon.items.bombs.Bomb;
import dev.catailog.vanisheddungeon.items.wands.WandOfBlastWave;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.RollingBarrelSprite;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

//한 방향으로 굴러가다가 불에 닿거나 누군가와 부딪히면 터지고, 벽에 부딪히면 깨져 약액을 쏟음.
//칼로 칠 수는 없고, 폭탄이나 충격파의 막대에 맞으면 밀려나지 않고 그 자리에서 터짐
public class RollingBarrel extends Mob implements CellSharing.Shatters {

	private static final int STEPS_PER_TURN = 2;
	private static final int BLAST_MIN = 20;
	private static final int BLAST_MAX = 30;
	private static final int BLAST_FIRE = 2;
	private static final int SPIRITS_LIFETIME = 40;
	private static final int SPLASH_COLOR = 0xC9A04E;

	{
		spriteClass = RollingBarrelSprite.class;

		HP = HT = 1;
		EXP = 0;
		maxLvl = -2;
		defenseSkill = 0;

		state = PASSIVE;
		alignment = Alignment.NEUTRAL;

		properties.add( Property.IMMOVABLE );
		properties.add( Property.OBJECT );
		properties.add( Property.UNAFFECTED );
	}

	public int direction = 1;

	//불이 옮겨 붙었음. 불을 퍼뜨리는 도중에 터지면 그 불을 망가뜨리므로 자기 차례에 터짐
	private boolean ignited = false;

	@Override
	protected boolean act() {
		int start = pos;
		//떠 있는 것의 밑은 부딪히지 않고 지나감. 한 칸에 둘이 남지 않게 그 밑에서는 멈추지 않고 더 구름
		boolean under = false;
		for (int step = 0; step < STEPS_PER_TURN || under; step++) {
			if (ignited || ScatteredFlame.burningAt( pos )) {
				moveSpriteTo( start );
				explode();
				return true;
			}
			int next = pos + direction;
			if (next < 0 || next >= Dungeon.level.length() || !Dungeon.level.passable[next]) {
				moveSpriteTo( start );
				breakApart();
				return true;
			}
			Char ahead = Actor.findChar( next );
			if (ahead != null && !CellSharing.rollsUnder( ahead )) {
				moveSpriteTo( start );
				explode();
				return true;
			}
			pos = next;
			under = ahead != null;
		}
		moveSpriteTo( start );
		Dungeon.level.occupyCell( this );
		if (ScatteredFlame.burningAt( pos )) {
			explode();
			return true;
		}
		spend( TICK );
		return true;
	}

	private void moveSpriteTo( int from ) {
		if (sprite != null && from != pos) sprite.move( from, pos );
	}

	@Override
	public void shatter() {
		explode();
	}

	private void explode() {
		for (int offset : PathFinder.NEIGHBOURS9) {
			int cell = pos + offset;
			if (Dungeon.level.solid[cell]) continue;

			Char ch = otherAt( cell );
			if (ch != null && !ch.isImmune( Fire.class )) {
				//방어구로 줄어드는 폭발 피해
				ch.damage( Math.max( 0, Random.NormalIntRange( BLAST_MIN, BLAST_MAX ) - ch.drRoll() ), this );
				if (ch.isActive() && !ch.slipped()) Buff.affect( ch, Burning.class ).reignite( ch );
				if (ch == Dungeon.hero && !ch.isAlive()) {
					Dungeon.fail( CoreFlame.class );
					GLog.n( GLog.HERO | GLog.DUNGEON, Messages.get( this, "ondeath" ) );
				}
			}
			GameScene.add( Blob.seed( cell, BLAST_FIRE, Fire.class ) );
			GameScene.add( Blob.seed( cell, SPIRITS_LIFETIME, SpilledSpirits.class ) );
			if (Dungeon.level.heroFOV[cell]) CellEmitter.get( cell ).burst( FlameParticle.FACTORY, 6 );
		}
		Sample.INSTANCE.play( Assets.Sounds.BLAST );
		PixelScene.shake( 2, 0.3f );
		vanish();
	}

	//떠 있는 것의 밑에서 터질 때는 한 칸에 둘이 있어 findChar가 이 통을 돌려줄 수 있음
	private Char otherAt( int cell ) {
		for (Char ch : Actor.chars()) {
			if (ch != this && ch.pos == cell) return ch;
		}
		return null;
	}

	private void breakApart() {
		for (int offset : PathFinder.NEIGHBOURS9) {
			int cell = pos + offset;
			if (Dungeon.level.solid[cell]) continue;
			GameScene.add( Blob.seed( cell, SPIRITS_LIFETIME, SpilledSpirits.class ) );
		}
		if (Dungeon.level.heroFOV[pos]) Splash.at( pos, SPLASH_COLOR, 8 );
		Sample.INSTANCE.play( Assets.Sounds.SHATTER );
		vanish();
	}

	//죽은 것으로 치지 않고 치움. 죽음으로 치우면 시야 밖에서 "멀리서 무언가 죽는 소리"가 뜸
	public void vanish() {
		destroy();
		if (sprite != null) sprite.killAndErase();
	}

	@Override
	public boolean interact( Char c ) {
		return true;
	}

	@Override
	public boolean isInvulnerable( Class effect ) {
		return true;
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (isAlive() && (src instanceof Bomb || src instanceof WandOfBlastWave)) explode();
	}

	@Override
	public boolean add( Buff buff ) {
		if (buff instanceof Burning) ignited = true;
		return false;
	}

	@Override
	public float spawningWeight() {
		return 0;
	}

	@Override
	public boolean reset() {
		return true;
	}

	private static final String DIRECTION = "direction";
	private static final String IGNITED = "ignited";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( DIRECTION, direction );
		bundle.put( IGNITED, ignited );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		direction = bundle.getInt( DIRECTION );
		ignited = bundle.getBoolean( IGNITED );
	}
}
