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

package dev.catailog.vanisheddungeon.actors.blobs;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Decoy;
import dev.catailog.vanisheddungeon.effects.BlobEmitter;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.GasPuffs;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;

public class DecoyMist extends Blob {

	public static final int MAX_DECOYS = 3;

	//안개는 칸마다 양만 남아 두 병의 안개가 겹치면 구분되지 않는다.
	//그래서 병마다 같은 규칙으로 퍼지는 안개(Cloud)를 따로 굴려, 그 병이 덮은 칸과 그 병의 미끼 수를 센다
	private ArrayList<Cloud> clouds = new ArrayList<>();
	private int nextKey = 1;

	public static class Cloud extends Blob {

		private int key;

		private static final String KEY = "key";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( KEY, key );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			key = bundle.getInt( KEY );
		}
	}

	public static void addCloud( Map<Integer, Integer> seeds ) {
		DecoyMist mist = (DecoyMist) Dungeon.level.blobs.get( DecoyMist.class );
		if (mist == null) return;
		Cloud cloud = new Cloud();
		cloud.key = mist.nextKey++;
		for (Map.Entry<Integer, Integer> seed : seeds.entrySet()) {
			cloud.seed( Dungeon.level, seed.getKey(), seed.getValue() );
		}
		mist.clouds.add( cloud );
	}

	public static boolean holds( Decoy decoy ) {
		DecoyMist mist = (DecoyMist) Dungeon.level.blobs.get( DecoyMist.class );
		if (mist == null || mist.volume == 0) return false;
		Cloud cloud = mist.cloud( decoy.cloud );
		return cloud != null && covers( cloud, mist.cur, decoy.pos );
	}

	public ArrayList<Cloud> clouds() {
		return clouds;
	}

	private static boolean covers( Cloud cloud, int[] mist, int cell ) {
		return cloud.cur[cell] > 0 && mist[cell] > 0;
	}

	private Cloud cloud( int key ) {
		for (Cloud c : clouds) {
			if (c.key == key) return c;
		}
		return null;
	}

	//안개가 다 걷힌 뒤 새로 깨진 병이면 전에 남은 병의 기록은 버린다
	@Override
	public void seed( Level level, int cell, int amount ) {
		if (volume == 0) clouds.clear();
		super.seed( level, cell, amount );
	}

	@Override
	public void fullyClear() {
		super.fullyClear();
		clouds.clear();
	}

	//evolve 안에서 이번 턴의 안개 양은 off에 있다
	@Override
	protected void evolve() {
		super.evolve();
		Iterator<Cloud> it = clouds.iterator();
		while (it.hasNext()) {
			Cloud c = it.next();
			c.act();
			if (c.volume == 0 || volume == 0) it.remove();
		}
		for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )) {
			if (m instanceof Decoy && m.isAlive() && cloud( ((Decoy) m).cloud ) == null) m.die( null );
		}
		for (Cloud c : clouds) tend( c );
	}

	private void tend( Cloud c ) {
		ArrayList<Mob> foes = new ArrayList<>();
		ArrayList<Decoy> decoys = new ArrayList<>();
		for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )) {
			if (!m.isAlive()) continue;
			if (m instanceof Decoy) {
				if (((Decoy) m).cloud != c.key) continue;
				if (covers( c, off, m.pos )) decoys.add( (Decoy) m );
				else m.die( null );
			} else if (m.isFoe() && covers( c, off, m.pos )) {
				foes.add( m );
			}
		}

		int target = Math.min( MAX_DECOYS, foes.size() );
		while (decoys.size() > target) decoys.remove( decoys.size() - 1 ).die( null );

		for (Mob foe : foes) {
			if (decoys.size() >= target) break;
			if (!besideAny( foe, decoys )) spawn( c, foe, decoys );
		}
		for (Mob foe : foes) {
			if (decoys.size() >= target) break;
			spawn( c, foe, decoys );
		}
	}

	private static boolean besideAny( Mob foe, ArrayList<Decoy> decoys ) {
		for (Decoy d : decoys) {
			if (Dungeon.level.adjacent( foe.pos, d.pos )) return true;
		}
		return false;
	}

	private void spawn( Cloud c, Mob foe, ArrayList<Decoy> decoys ) {
		int cell = -1;
		for (int n : PathFinder.NEIGHBOURS8) {
			int at = foe.pos + n;
			if (Dungeon.level.passable[at] && !Dungeon.level.pit[at] && Actor.findChar( at ) == null && covers( c, off, at )) {
				cell = at;
				break;
			}
		}
		if (cell == -1) return;
		Decoy d = new Decoy();
		d.duplicate( Dungeon.hero );
		d.cloud = c.key;
		d.pos = cell;
		GameScene.add( d );
		Dungeon.level.occupyCell( d );
		if (Dungeon.level.heroFOV[cell]) CellEmitter.get( cell ).burst( Speck.factory( Speck.WOOL ), 4 );
		decoys.add( d );
	}

	private static final String CLOUDS = "clouds";
	private static final String NEXT_KEY = "next_key";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( CLOUDS, clouds );
		bundle.put( NEXT_KEY, nextKey );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		clouds.clear();
		if (bundle.contains( CLOUDS )) {
			for (Bundlable b : bundle.getCollection( CLOUDS )) clouds.add( (Cloud) b );
		}
		nextKey = Math.max( 1, bundle.getInt( NEXT_KEY ) );
	}

	@Override
	public void use( BlobEmitter emitter ) {
		super.use( emitter );
		GasPuffs.fill( emitter, this, GasPuffs.Gas.MIRAGE );
	}

	@Override
	public int tileIcon() {
		return BuffIndicator.DISGUISE;
	}

	@Override
	public String tileDesc() {
		return Messages.get(this, "desc");
	}
}
