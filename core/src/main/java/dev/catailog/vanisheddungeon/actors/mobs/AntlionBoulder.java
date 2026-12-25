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
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.Pushing;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.journal.Bestiary;
import dev.catailog.vanisheddungeon.levels.AntlionBossLevel;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.AntlionBoulderSprite;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;

public class AntlionBoulder extends Mob {

	{
		spriteClass = AntlionBoulderSprite.class;

		HP = HT = 1;
		EXP = 0;
		maxLvl = -2;
		defenseSkill = 0;

		state = PASSIVE;
		alignment = Alignment.NEUTRAL;

		properties.add(Property.IMMOVABLE);
		properties.add(Property.OBJECT);
		properties.add( Property.UNAFFECTED );
	}

	private static final float ROLL_TIME = 0.25f;
	private static final float IMPACT_TIME = 0.15f;

	private static AntlionBossLevel arena() {
		return Dungeon.level instanceof AntlionBossLevel ? (AntlionBossLevel) Dungeon.level : null;
	}

	@Override
	protected boolean act() {
		spend( TICK );
		return true;
	}

	private static Antlion antlion() {
		for (Mob m : Dungeon.level.mobs) {
			if (m instanceof Antlion) return (Antlion) m;
		}
		return null;
	}

	//어느 쪽에서 밀든 개미귀신 쪽으로 한 칸. 개미귀신이 바로 옆이면 그 칸. 밀 수 없으면 -1
	private int pushTarget( int from ) {
		AntlionBossLevel arena = arena();
		if (arena == null || !arena.fighting() || !Dungeon.level.adjacent( from, pos )) return -1;
		Antlion antlion = antlion();
		int target = antlion != null ? antlion.pos : AntlionBossLevel.CENTER;
		if (antlion != null && Dungeon.level.adjacent( pos, antlion.pos )) return antlion.pos;
		return arena.toward( pos, target );
	}

	@Override
	public boolean interact( Char c ) {
		if (c != Dungeon.hero) return true;
		final Hero hero = (Hero) c;
		final int from = hero.pos;
		AntlionBossLevel arena = arena();
		if (arena == null || !arena.fighting()) {
			GLog.w( GLog.DUNGEON, Messages.get( this, "stuck" ) );
			return true;
		}
		if (pushTarget( from ) == -1) {
			GLog.w( GLog.DUNGEON, Messages.get( this, "blocked" ) );
			return true;
		}
		hero.busy();
		hero.sprite.attack( pos, new Callback() {
			@Override
			public void call() {
				hero.sprite.idle();
				push( from );
				hero.spendAndNext( 1f );
			}
		} );
		return false;
	}

	//영웅이 칼로 쳐도 미는 것과 같음. 원거리나 마법은 밀 방향이 없어 아무 일도 없음
	@Override
	public void damage( int dmg, Object src ) {
		if (src == Dungeon.hero) push( Dungeon.hero.pos );
	}

	private void push( int from ) {
		final int to = pushTarget( from );
		if (to == -1) return;
		Sample.INSTANCE.play( Assets.Sounds.ROCKS, 0.6f );

		Char there = Actor.findChar( to );
		if (there instanceof Antlion) {
			final Antlion antlion = (Antlion) there;
			if (sprite != null && sprite.parent != null) {
				Actor.add( new Pushing( this, pos, to, IMPACT_TIME, new Callback() {
					@Override
					public void call() {
						crash( antlion );
					}
				} ) );
			} else {
				crash( antlion );
			}
			return;
		}

		int start = pos;
		pos = to;
		Actor.add( new Pushing( this, start, to, ROLL_TIME, null ) );
		Dungeon.level.obstacleEnters( this );
	}

	private void crash( Antlion antlion ) {
		CellEmitter.get( antlion.pos ).burst( Speck.factory( Speck.ROCK ), 12 );
		if (antlion.canBeJammed()) {
			antlion.jam();
		} else {
			Sample.INSTANCE.play( Assets.Sounds.ROCKS );
			PixelScene.shake( 1, 0.3f );
			GLog.i( GLog.DUNGEON, Messages.get( this, "wasted" ) );
		}
		vanish();
	}

	public void shatter() {
		if (Dungeon.level.heroFOV[pos]) {
			CellEmitter.get( pos ).burst( Speck.factory( Speck.ROCK ), 8 );
		}
		vanish();
	}

	private void vanish() {
		Bestiary.skipCountingEncounters = true;
		die( null );
		Bestiary.skipCountingEncounters = false;
	}

	@Override
	public boolean add( Buff buff ) {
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
}
