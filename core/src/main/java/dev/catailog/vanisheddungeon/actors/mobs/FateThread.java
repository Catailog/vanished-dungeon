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
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Burning;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.FateThreadSprite;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

public class FateThread extends Mob {

	//한 번에 놓이는 줄의 수
	public static final int LINES = 3;

	{
		spriteClass = FateThreadSprite.class;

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

	//이 칸을 지나는 줄의 비트. 줄 번호는 줄이 나온 비석의 자매 순서
	private int lines = 1;
	//줄마다의 과녁. 조사 창의 그림에 씀
	private int[] aims = new int[LINES];

	static void lay( int cell, int lines, int[] aims ) {
		FateThread thread = new FateThread();
		thread.pos = cell;
		thread.lines = lines;
		thread.aims = aims.clone();
		GameScene.add( thread );
	}

	public int lines() {
		return lines;
	}

	public int aim( int line ) {
		return aims[line];
	}

	@Override
	public CharSprite sprite() {
		CharSprite picture = super.sprite();
		if (picture instanceof FateThreadSprite) ((FateThreadSprite) picture).picture( this );
		return picture;
	}

	public static int linesLeft() {
		Moirai boss = Moirai.live();
		int lines = boss == null ? 0 : boss.strung();
		for (Mob mob : Dungeon.level.mobs) {
			if (mob instanceof FateThread) lines |= ((FateThread) mob).lines;
		}
		return Integer.bitCount( lines );
	}

	//줄은 그대로 두고 이 칸의 실만 걷음
	void lift() {
		vanish();
	}

	static void clearAll() {
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
			if (mob instanceof FateThread) ((FateThread) mob).vanish();
		}
	}

	private void vanish() {
		destroy();
		if (sprite != null) sprite.killAndErase();
	}

	//이 칸을 지나는 줄이 모두 통째로 끊김
	public void snap() {
		if (!isAlive()) return;
		cut( lines, pos );
	}

	static void cut( int cut, int cell ) {
		if (Dungeon.level.heroFOV[cell]) Sample.INSTANCE.play( Assets.Sounds.HIT, 0.6f, 1.6f );
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
			if (mob instanceof FateThread) ((FateThread) mob).lose( cut );
		}
		Moirai.onLinesCut( cut );
	}

	private void lose( int cut ) {
		if ((lines & cut) == 0) return;
		lines &= ~cut;
		if (lines == 0) vanish();
	}

	@Override
	protected boolean act() {
		//조일 때까지만 남음
		if (Dungeon.hero.buff( Moirai.TighteningThreads.class ) == null) {
			vanish();
			return true;
		}
		spend( TICK );
		return true;
	}

	@Override
	public boolean heroShouldInteract() {
		return false;
	}

	@Override
	public boolean interruptsHero() {
		return false;
	}

	@Override
	public boolean surprisedBy( Char enemy, boolean attacking ) {
		return false;
	}

	@Override
	public boolean showsHealthBar() {
		return false;
	}

	@Override
	public boolean logsDefeat() {
		return false;
	}

	//처치로 세지 않게 die를 거치지 않음
	@Override
	public void damage( int dmg, Object src ) {
		if (dmg >= 0) snap();
	}

	@Override
	public void die( Object cause ) {
		snap();
	}

	@Override
	public boolean add( Buff buff ) {
		if (buff instanceof Burning) snap();
		return false;
	}

	@Override
	public float spawningWeight() {
		return 0;
	}

	private static final String STRANDS = "strands";
	private static final String AIMS = "aims";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( STRANDS, lines );
		bundle.put( AIMS, aims );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		lines = bundle.getInt( STRANDS );
		if (bundle.contains( AIMS )) aims = bundle.getIntArray( AIMS );
	}
}
