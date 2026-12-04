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
import dev.catailog.vanisheddungeon.actors.blobs.Web;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Roots;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import com.watabou.utils.Bundle;

//동굴 거미의 거미줄. 어느 지형에나 얹히고, 던진 것을 막고, 떠 있는 것이 지나가도 끊어짐
public class WebTrap extends ScatteredTrap {

	private static final int TURNS = 20;

	private Trap beneath;

	//이미 거미줄이 있으면 더 오래 감
	public static void spin( int cell ) {
		if (at( Dungeon.level, cell ) instanceof WebTrap) GameScene.add( Blob.seed( cell, TURNS, Web.class ) );
		else scatter( new WebTrap(), cell, TURNS );
	}

	@Override
	public Class<? extends ScatteredTurns> turns() {
		return Web.class;
	}

	@Override
	protected boolean spares( Char ch ) {
		return ch.isImmune( Web.class );
	}

	@Override
	public void lay( Level level, int cell ) {
		beneath = level.traps.get( cell );
		set( cell );
		level.traps.put( cell, this );
	}

	@Override
	public void lift( Level level ) {
		super.lift( level );
		if (beneath != null && level.traps.get( pos ) == null) level.traps.put( pos, beneath );
		beneath = null;
	}

	@Override
	public Trap beneath() {
		return beneath;
	}

	@Override
	public boolean drawn() {
		return false;
	}

	@Override
	public boolean springs() {
		return false;
	}

	@Override
	public boolean burns() {
		return true;
	}

	@Override
	public boolean keepsGround( int terrain ) {
		return false;
	}

	@Override
	public boolean staysOn( int terrain ) {
		beneath = null;
		return (Terrain.flags[terrain] & Terrain.PASSABLE) != 0;
	}

	@Override
	public void flag( Level level ) {
		level.solid[pos] = true;
		level.flamable[pos] = true;
	}

	@Override
	public void entered( Char ch ) {
		if (passes( ch )) return;
		disarm();
		Buff.prolong( ch, Roots.class, Roots.DURATION );
	}

	//멈춘 시간이 풀릴 때처럼 밟힘이 뒤늦게 올 때. 밑의 함정도 같이 밟힘
	@Override
	public void trigger() {
		Trap under = beneath;
		disarm();
		if (under != null) under.trigger();
	}

	@Override
	public void activate() {
		Char ch = Actor.findChar( pos );
		if (ch != null && !passes( ch )) Buff.prolong( ch, Roots.class, Roots.DURATION );
	}

	private static final String BENEATH = "beneath";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		if (beneath != null) bundle.put( BENEATH, beneath );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		if (bundle.contains( BENEATH )) beneath = (Trap) bundle.get( BENEATH );
	}
}
