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

package dev.catailog.vanisheddungeon.levels.traps;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.FlavourBuff;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.journal.Bestiary;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

public abstract class Trap implements Bundlable, Cloneable {

	//trap colors
	public static final int RED     = 0;
	public static final int ORANGE  = 1;
	public static final int YELLOW  = 2;
	public static final int GREEN   = 3;
	public static final int TEAL    = 4;
	public static final int VIOLET  = 5;
	public static final int WHITE   = 6;
	public static final int GREY    = 7;
	public static final int BLACK   = 8;

	//trap shapes
	public static final int DOTS        = 0;
	public static final int WAVES       = 1;
	public static final int GRILL       = 2;
	public static final int STARS       = 3;
	public static final int DIAMOND     = 4;
	public static final int CROSSHAIR   = 5;
	public static final int LARGE_DOT   = 6;

	public int color;
	public int shape;

	public int pos;
	public boolean reclaimed = false; //if this trap was spawned by reclaim trap

	public boolean visible;
	public boolean active = true;
	public boolean disarmedByActivation = true;

	//이 함정을 영웅이 직접 밟을 때의 위험도, 0(무해)-5(거의 치명적)
	//함정마다 직접 지정해서 새 함정이 엉뚱한 단계를 물려받지 않게 함
	public int dangerLevel = 1;

	//밟으면 위험도만큼 고통 중첩이 쌓이는지. 망가지지 않는 함정(disarmedByActivation=false)은
	//몇 번이고 밟아 끝없이 쌓을 수 있어 false
	public boolean grantsHazardStack = true;

	public boolean canBeHidden = true;
	public boolean canBeSearched = true;

	public boolean canBeReclaimed = true;

	public boolean avoidsHallways = false; //whether this trap should avoid being placed in hallways

	public Trap snapshot() {
		try {
			return (Trap) super.clone();
		} catch (CloneNotSupportedException e) {
			throw new AssertionError( e );
		}
	}

	public boolean looksLike( Trap other ) {
		return other != null && getClass() == other.getClass() && pos == other.pos && visible == other.visible && active == other.active;
	}

	public Trap set(int pos){
		this.pos = pos;
		return this;
	}

	public Trap reveal() {
		visible = true;
		GameScene.updateMap(pos);
		return this;
	}

	public Trap hide() {
		if (canBeHidden) {
			visible = false;
			GameScene.updateMap(pos);
			return this;
		} else {
			return reveal();
		}
	}

	public void trigger() {
		if (active) {
			if (Dungeon.level.heroFOV[pos]) {
				Sample.INSTANCE.play(Assets.Sounds.TRAP);
			}
			if (disarmedByActivation) disarm();
			Dungeon.level.discover(pos);
			Bestiary.setSeen(getClass());
			Bestiary.countEncounter(getClass());
			activate();
		}
	}

	public abstract void activate();

	//갑자기 나타난 것이 선 칸의 함정을 함정 밟는 소리 없이 작동시킴
	protected static void springUnder( Char appeared ) {
		Trap trap = Dungeon.level.traps.get( appeared.pos );
		if (trap == null || !trap.active) return;
		if (trap instanceof ScatteredTrap && ((ScatteredTrap) trap).undisturbedBy( appeared )) return;
		if (trap.disarmedByActivation) trap.disarm();
		trap.reveal();
		Bestiary.setSeen( trap.getClass() );
		Bestiary.countEncounter( trap.getClass() );
		trap.activate();
	}

	//기록 창이 이 줄을 함정 기록으로 묶도록 레벨이 아니라 함정이 남긴다
	public void announceHidden() {
		GLog.i( Messages.get( Level.class, "hidden_trap", name() ) );
	}

	public void disarm(){
		active = false;
		Dungeon.level.disarmTrap(pos);
	}

	//returns the depth value the trap should use for determining its power
	//If the trap is part of the level, it should use the true depth
	//If it's not part of the level (e.g. effect from reclaim trap), use scaling depth
	protected int scalingDepth(){
		return (reclaimed || Dungeon.level.traps.get(pos) != this) ? Dungeon.scalingDepth() : Dungeon.depth;
	}

	public String name(){
		return Messages.get(this, "name");
	}

	public String desc() {
		String desc = Messages.get(this, "desc");
		if (grantsHazardStack && Dungeon.hero != null && Dungeon.hero.hasTalent(Talent.QUENCHING)){
			desc += "\n\n" + Messages.get(this, "quenching_stacks", dangerLevel);
		}
		return desc;
	}

	private static final String POS	= "pos";
	private static final String VISIBLE	= "visible";
	private static final String ACTIVE = "active";

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		pos = bundle.getInt( POS );
		visible = bundle.getBoolean( VISIBLE );
		if (bundle.contains(ACTIVE)){
			active = bundle.getBoolean(ACTIVE);
		}
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		bundle.put( POS, pos );
		bundle.put( VISIBLE, visible );
		bundle.put( ACTIVE, active );
	}

	//this buff is used to keep track of hazards recently affecting a character
	public static class HazardAssistTracker extends FlavourBuff{
		public static final float DURATION = 50f;
	}
}
