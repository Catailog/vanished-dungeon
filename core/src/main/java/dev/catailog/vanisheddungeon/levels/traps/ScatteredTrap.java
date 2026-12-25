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

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.actors.blobs.ScatteredTurns;
import dev.catailog.vanisheddungeon.actors.buffs.Amok;
import dev.catailog.vanisheddungeon.actors.buffs.Bleeding;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.effects.Wound;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import com.watabou.utils.Bundle;

//바닥에 깔리는 것. 지형은 그대로 두고 그 위에 얹히며, 처음부터 보이고, 한 번 밟으면 꺼진 함정 자국 없이 사라짐.
//함정이 아니라 식물처럼 다룸: 함정에 듣는 특성과 주문이 듣지 않음
public abstract class ScatteredTrap extends Trap {

	private static final int NOT_COVERED = -1;

	//지형을 함정 칸으로 바꾸던 저장에서만 있음: 그 전의 지형
	private int covered = NOT_COVERED;

	protected Trap beneath;

	{
		dangerLevel = 1;
		color = GREY;
		shape = WAVES;

		visible = true;
		canBeHidden = false;
		canBeSearched = false;
		canBeReclaimed = false;
		grantsHazardStack = false;
	}

	//뿌린 쪽과 면역인 것은 밟아도 다치거나 걸리지 않고, 밟고 지나가도 그대로 남음
	protected abstract boolean spares( Char ch );

	//밟고 지나가도 그대로 남아 있는지
	public boolean undisturbedBy( Char ch ) {
		return ch != null && spares( ch );
	}

	//영웅과 아군은 피하지 않는다. 적은 돌아갈 길이 있을 때만 피한다(Dungeon.findPath)
	public boolean avoidedBy( Char ch ) {
		return ch.alignment != Char.Alignment.ALLY && !ch.flying && ch.buff( Amok.class ) == null && !spares( ch );
	}

	//남은 턴을 세는 것. 없으면 밟힐 때까지 남음
	public Class<? extends ScatteredTurns> turns() {
		return null;
	}

	public static ScatteredTrap at( Level level, int cell ) {
		Trap trap = level.traps.get( cell );
		return trap instanceof ScatteredTrap ? (ScatteredTrap) trap : null;
	}

	public static void scatter( ScatteredTrap trap, int cell ) {
		scatter( trap, cell, 0 );
	}

	public static void scatter( ScatteredTrap trap, int cell, int turns ) {
		Level level = Dungeon.level;
		if (Level.fixture( level.map[cell] ) || level.keepsBare( cell )) return;
		//덮이는 진짜 함정은 숨은 것까지 그 순간 발동하고, 작동된 함정으로 그 밑에 남는다
		Trap under = level.groundTrap( cell );
		if (under != null && under.active) {
			under.trigger();
			if (level.solid[cell] || level.pit[cell]) return;
		}
		Blob left = trap.turns() == null ? null : level.blobs.get( trap.turns() );
		if (left != null) left.clear( cell );
		//밑에 풀과 불씨가 남지 않는 것은 풀, 불씨, 식물을 덮어써 없애고 깔린다. 아무것도 발동하지 않는다
		if (trap.keepsGround( Terrain.GRASS )) {
			if (level.plants.get( cell ) != null) level.uproot( cell );
			if (trap.keepsGround( level.map[cell] )) Level.set( cell, level.floorAt( cell ), level );
		}
		trap.lay( level, cell );
		level.updateCellFlags( cell );
		trap.reveal();
		if (trap.turns() != null) GameScene.add( Blob.seed( cell, turns, trap.turns() ) );
	}

	//옛 저장을 옮길 때도 이것으로 깔므로 밑의 함정을 발동시키지 않는다
	public void lay( Level level, int cell ) {
		Trap under = level.groundTrap( cell );
		ScatteredTrap old = at( level, cell );
		if (old != null) {
			old.beneath = null;
			old.lift( level );
		}
		level.setTrap( this, cell );
		beneath = under;
	}

	//지형이나 턴이 없애는 것까지 모두 이것을 거쳐 걷힘. 덮였던 함정은 그 칸에 돌아온다
	public void lift( Level level ) {
		active = false;
		if (level.traps.get( pos ) == this) level.traps.remove( pos );
		if (beneath != null && level.traps.get( pos ) == null) level.traps.put( pos, beneath );
		beneath = null;
		Blob left = turns() == null ? null : level.blobs.get( turns() );
		if (left != null) left.clear( pos );
	}

	public Trap beneath() {
		return beneath;
	}

	//타일로 그려지는지. 아니면 그 칸의 함정이 아니라 칸의 설명에 나옴
	public boolean drawn() {
		return true;
	}

	//밟는 것과 별개로 그 칸에 들어선 순간
	public void entered( Char ch ) {
	}

	//함정처럼 발동하는지. 아니면 무게가 실릴 때 걷히기만 함
	public boolean springs() {
		return true;
	}

	//불에 타는지
	public boolean burns() {
		return false;
	}

	//그 칸의 지형이 함정 아닌 것으로 바뀔 때. 그대로 얹혀 있는지
	public boolean staysOn( int terrain ) {
		return false;
	}

	public int turnsLeft() {
		return turns() == null ? 0 : Blob.volumeAt( pos, turns() );
	}

	//얹힌 칸의 성질. 바닥의 것 그대로임
	public void flag( Level level ) {
	}

	//얹힌 동안에는 그 밑에 풀이 자라거나 불씨가 남지 않음
	public boolean keepsGround( int terrain ) {
		return terrain == Terrain.GRASS || terrain == Terrain.HIGH_GRASS || terrain == Terrain.FURROWED_GRASS || terrain == Terrain.EMBERS;
	}

	@Override
	public void activate() {

		Char c = Actor.findChar( pos );

		if (c != null && !c.flying && !spares( c )) {
			wound( c );
			Wound.hit( c );
		} else {
			Wound.hit( pos );
		}

	}

	protected void wound( Char c ) {
		Buff.affect( c, Bleeding.class ).set( Math.max( 1, 3 + scalingDepth() / 4 - c.drRoll() / 2 ) );
	}

	//밑에 아직 작동하는 함정(발동해도 꺼지지 않는 것)이 있으면 그것이 먼저 밟히고 이것도 밟혀 사라진다
	@Override
	public void trigger() {
		Trap under = beneath;
		if (under != null) under.trigger();
		springAlone();
	}

	public void springAlone() {
		super.trigger();
	}

	@Override
	public void disarm() {
		if (Dungeon.level.heroFOV[pos]) GameScene.fadeTrap( this );
		lift( Dungeon.level );
		Dungeon.level.updateCellFlags( pos );
		GameScene.updateMap( pos );
	}

	@Override
	public String desc() {
		int left = turnsLeft();
		return left == 0 ? super.desc() : super.desc() + "\n\n" + Messages.get( ScatteredTrap.class, "turns_left", left );
	}

	//지형을 함정 칸으로 바꾸던 저장을 얹힌 것으로 옮김
	public void uncoverGround( Level level ) {
		if (covered != NOT_COVERED && level.map[pos] == Terrain.TRAP) Painter.set( level, pos, covered );
		covered = NOT_COVERED;
	}

	private static final String GROUND = "ground";
	private static final String BENEATH = "beneath";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		if (beneath != null) bundle.put( BENEATH, beneath );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		if (bundle.contains( GROUND )) covered = bundle.getInt( GROUND );
		if (bundle.contains( BENEATH )) beneath = (Trap) bundle.get( BENEATH );
	}
}
