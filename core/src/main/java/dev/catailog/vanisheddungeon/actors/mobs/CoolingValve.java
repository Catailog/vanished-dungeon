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
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.actors.blobs.CoolingMist;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.CoolingValveSprite;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

//세 번 때려 열면 몇 턴 동안 둘레에 냉기를 뿜고, 멈춘 뒤 몇 턴이 지나야 다시 돌릴 수 있음.
//노심 화염의 불씨가 닿으면 망가져 냉기가 끊기고, 노심 화염이 폭발한 뒤에 다시 돌아감
public class CoolingValve extends Mob {

	private static final int HITS_TO_OPEN = 3;
	private static final int OPEN_TURNS = 5;
	private static final int COOLDOWN_TURNS = 4;
	public static final int MIST_RADIUS = 2;
	private static final int MIST_AMOUNT = 2;

	{
		spriteClass = CoolingValveSprite.class;

		HP = HT = 1;
		EXP = 0;
		maxLvl = -2;
		defenseSkill = 0;

		state = PASSIVE;
		alignment = Alignment.NEUTRAL;

		properties.add( Property.IMMOVABLE );
		properties.add( Property.STATIC );
		properties.add( Property.OBJECT );
		properties.add( Property.UNAFFECTED );
	}

	private int hits = 0;
	private int openTurns = 0;
	private int cooldown = 0;
	private boolean jammed = false;

	public boolean jammed() {
		return jammed;
	}

	public boolean open() {
		return openTurns > 0;
	}

	@Override
	protected boolean act() {
		if (openTurns > 0) {
			emitMist();
			if (--openTurns == 0) {
				cooldown = COOLDOWN_TURNS;
				if (sprite != null) ((CoolingValveSprite) sprite).vent( false );
			}
		} else if (cooldown > 0) {
			cooldown--;
		}
		spend( TICK );
		return true;
	}

	private ArrayList<Integer> mistCells() {
		PathFinder.buildDistanceMap( pos, BArray.not( Dungeon.level.solid, null ), MIST_RADIUS );
		ArrayList<Integer> cells = new ArrayList<>();
		for (int cell = 0; cell < Dungeon.level.length(); cell++) {
			if (PathFinder.distance[cell] <= MIST_RADIUS) cells.add( cell );
		}
		return cells;
	}

	//매 턴 덧쌓으면 닫힌 뒤에도 냉기가 몇 턴씩 남으므로 정해진 양까지만 채움
	private void emitMist() {
		Blob mist = Dungeon.level.blobs.get( CoolingMist.class );
		for (int cell : mistCells()) {
			int amount = MIST_AMOUNT - (mist == null || mist.cur == null ? 0 : mist.cur[cell]);
			if (amount > 0) GameScene.add( Blob.seed( cell, amount, CoolingMist.class ) );
		}
	}

	public void jam() {
		jammed = true;
		hits = 0;
		openTurns = 0;
		//망가지는 즉시 냉기가 걷혀 그 자리는 더는 피할 곳이 아님
		Blob mist = Dungeon.level.blobs.get( CoolingMist.class );
		if (mist != null) {
			for (int cell : mistCells()) mist.clear( cell );
		}
		if (sprite != null) {
			((CoolingValveSprite) sprite).vent( false );
			((CoolingValveSprite) sprite).broken( true );
			sprite.showStatus( CharSprite.NEGATIVE, Messages.get( this, "broken_status" ) );
		}
		GLog.w( GLog.DUNGEON, Messages.get( this, "jammed" ) );
	}

	public void repair() {
		if (!jammed) return;
		jammed = false;
		if (sprite != null) ((CoolingValveSprite) sprite).broken( false );
	}

	private void turn() {
		if (jammed) {
			GLog.w( GLog.DUNGEON, Messages.get( this, "too_hot" ) );
		} else if (openTurns > 0) {
			GLog.w( GLog.DUNGEON, Messages.get( this, "already_open" ) );
		} else if (cooldown > 0) {
			GLog.w( GLog.DUNGEON, Messages.get( this, "not_ready", cooldown ) );
		} else if (++hits >= HITS_TO_OPEN) {
			hits = 0;
			openTurns = OPEN_TURNS;
			emitMist();
			GLog.p( GLog.DUNGEON, Messages.get( this, "opened" ) );
			Sample.INSTANCE.play( Assets.Sounds.GAS );
			if (sprite != null) ((CoolingValveSprite) sprite).vent( true );
		} else {
			Sample.INSTANCE.play( Assets.Sounds.HIT );
			if (sprite != null) {
				((CoolingValveSprite) sprite).turnWheel();
				sprite.showStatus( CharSprite.NEUTRAL, Messages.get( this, "turned", hits, HITS_TO_OPEN ) );
			}
		}
	}

	@Override
	public boolean interact( Char c ) {
		if (c != Dungeon.hero) return true;
		final Hero hero = (Hero) c;
		hero.busy();
		hero.sprite.attack( pos, new Callback() {
			@Override
			public void call() {
				hero.sprite.idle();
				turn();
				hero.spendAndNext( 1f );
			}
		} );
		return false;
	}

	//영웅이 무엇으로 쳐도 한 번 돌린 것으로 침. 밸브는 부서지지 않음
	@Override
	public void damage( int dmg, Object src ) {
		if (src == Dungeon.hero) turn();
	}

	@Override
	public String description() {
		String desc = super.description();
		String state;
		if (jammed) state = Messages.get( this, CoreFlame.current() != null ? "state_broken" : "state_broken_for_good" );
		else if (openTurns > 0) state = Messages.get( this, "state_open", openTurns );
		else if (cooldown > 0) state = Messages.get( this, "state_cooldown", cooldown );
		else state = Messages.get( this, "state_ready", hits, HITS_TO_OPEN );
		return desc + "\n\n" + state;
	}

	@Override
	public boolean add( Buff buff ) {
		return false;
	}

	//죽은 것으로 치지 않고 치움. 죽음으로 치우면 시야 밖에서 "멀리서 무언가 죽는 소리"가 뜸
	@Override
	public float spawningWeight() {
		return 0;
	}

	@Override
	public boolean reset() {
		return true;
	}

	private static final String HITS = "hits";
	private static final String OPEN_LEFT = "open_left";
	private static final String COOLDOWN = "cooldown";
	private static final String JAMMED = "jammed";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( HITS, hits );
		bundle.put( OPEN_LEFT, openTurns );
		bundle.put( COOLDOWN, cooldown );
		bundle.put( JAMMED, jammed );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		hits = bundle.getInt( HITS );
		openTurns = bundle.getInt( OPEN_LEFT );
		cooldown = bundle.getInt( COOLDOWN );
		jammed = bundle.getBoolean( JAMMED );
	}
}
