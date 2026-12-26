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
import dev.catailog.vanisheddungeon.GhostMode;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.blobs.BewilderGas;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.items.Gold;
import dev.catailog.vanisheddungeon.sprites.InvisibleCloakSprite;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class InvisibleCloak extends Mob {

	private static final float HIDE_TIME = 1f;
	private static final float STEALTH_SPEED = 2f;

	{
		spriteClass = InvisibleCloakSprite.class;

		HP = HT = 40;
		defenseSkill = 22;

		EXP = 9;
		maxLvl = 20;

		loot = Gold.class;
		lootChance = 0.2f;

		HUNTING = new Hunting();
	}

	private boolean stealthed = false;

	//피해를 받아 드러나면 영웅을 한 번 놓치기 전까지 다시 숨지 못함
	private boolean stealthLocked = false;

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 14, 20 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 24;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 3 );
	}

	@Override
	public float speed() {
		return stealthed ? super.speed() * STEALTH_SPEED : super.speed();
	}

	public boolean stealthed() {
		return stealthed;
	}

	@Override
	public boolean stealthedFromHero() {
		return stealthed && !Dungeon.hero.sensesByMind( this ) && !GhostMode.active();
	}

	@Override
	public boolean visibleToHero() {
		return !stealthedFromHero() && super.visibleToHero();
	}

	@Override
	protected boolean act() {
		if (stealthed && state != HUNTING) {
			stealthed = false;
			if (sprite != null) sprite.visible = visibleToHero();
		}
		boolean result = super.act();
		if (!enemySeen) stealthLocked = false;
		return result;
	}

	private boolean hide() {
		stealthed = true;
		spend( HIDE_TIME );
		if (sprite != null && sprite.visible && sprite.parent != null) {
			((InvisibleCloakSprite) sprite).vanish( () -> {
				sprite.visible = visibleToHero();
				next();
			} );
			return false;
		}
		if (sprite != null) sprite.visible = visibleToHero();
		return true;
	}

	//거꾸로 재생하는 숨기 동작이 끝나야 다음 행동을 이어 감
	private boolean reveal() {
		stealthed = false;
		if (sprite != null && sprite.parent != null) {
			sprite.visible = visibleToHero();
			if (sprite.visible) {
				((InvisibleCloakSprite) sprite).reveal( this::next );
				return false;
			}
		}
		return true;
	}

	@Override
	protected boolean moveSprite( int from, int to ) {
		//심안 같은 효과로 보이고 있으면 걸어와서 드러난다. 드러나는 투명도 변화는 스프라이트가 한다
		if (stealthed && Dungeon.level.adjacent( to, Dungeon.hero.pos )
				&& sprite.isVisible() && sprite.parent != null && Dungeon.hero.sensesByMind( this )) {
			stealthed = false;
			sprite.move( from, to );
			return true;
		}
		if (stealthed && Dungeon.level.adjacent( to, Dungeon.hero.pos )) {
			sprite.turnTo( from, to );
			sprite.place( to );
			return reveal();
		}
		return super.moveSprite( from, to );
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (stealthed && dmg > 0) {
			stealthed = false;
			stealthLocked = true;
			if (sprite != null) {
				sprite.visible = visibleToHero();
				if (sprite.visible && sprite.parent != null) {
					((InvisibleCloakSprite) sprite).reveal( null );
				}
			}
		}
		super.damage( dmg, src );
	}

	@Override
	public void onHeroBump( Hero hero ) {
		stealthed = false;
		enemy = hero;
		enemySeen = true;
		state = HUNTING;
		target = hero.pos;

		boolean stabs = paralysed <= 0 && !isCharmedBy( hero ) && !BewilderGas.spares( this, hero );
		Sample.INSTANCE.play( Assets.Sounds.MIMIC );
		if (sprite != null) {
			sprite.visible = true;
			((InvisibleCloakSprite) sprite).reveal( stabs ? () -> sprite.attack( hero.pos, sprite::idle ) : null );
		}
		if (!stabs) return;
		attack( hero );
		spend( attackDelay() );
	}

	private static final String STEALTHED = "stealthed";
	private static final String STEALTH_LOCKED = "stealth_locked";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( STEALTHED, stealthed );
		bundle.put( STEALTH_LOCKED, stealthLocked );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		stealthed = bundle.getBoolean( STEALTHED );
		stealthLocked = bundle.getBoolean( STEALTH_LOCKED );
	}

	@Override
	protected boolean huntsOwnWayWhileSparing() {
		return true;
	}

	private class Hunting extends Mob.Hunting {

		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			if (enemyInFOV && enemy == Dungeon.hero) {
				boolean adjacent = Dungeon.level.adjacent( pos, enemy.pos );
				if (stealthed && adjacent) {
					enemySeen = true;
					return reveal();
				}
				if (!stealthed && !adjacent && !stealthLocked && !isCharmedBy( enemy )) {
					enemySeen = true;
					target = enemy.pos;
					return hide();
				}
			}
			return super.act( enemyInFOV, justAlerted );
		}
	}
}
