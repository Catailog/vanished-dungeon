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

package dev.catailog.vanisheddungeon.actors;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.effects.Pushing;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.Terrain;
import com.watabou.utils.BArray;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;
import java.util.HashMap;

//높이(Char.elevation())가 다른 둘은 한 칸에 함께 있을 수 있고, 같은 높이가 되면 한쪽이 비켜난다.
//턴마다 여기서 살피므로 캐릭터는 높이만 바꾸면 되고, 드러나거나 내려앉을 때 겹침을 따로 풀지 않는다
public class CellSharing {

	private static final float PUSH_TIME = 0.15f;
	private static final int REACH = 10;

	//부딪히면 스스로 없어지는 것
	public interface Shatters {
		void shatter();
	}

	private static class Pair {
		final Char a, b;
		final Char.Elevation wasA, wasB;

		Pair( Char a, Char b ) {
			this.a = a;
			this.b = b;
			wasA = a.elevation();
			wasB = b.elevation();
		}

		boolean together() {
			return a.pos == b.pos && a.isAlive() && b.isAlive() && Actor.chars().contains( a ) && Actor.chars().contains( b );
		}
	}

	private static ArrayList<Pair> sharing = new ArrayList<>();

	private static Level level;
	//지난번에 살필 때 열린 칸에 서 있던 것과 그 칸
	private static HashMap<Char, Integer> stood = new HashMap<>();
	private static HashMap<Char, Integer> was = new HashMap<>();

	//땅을 구르는 것이 부딪히지 않고 밑으로 지나가는지
	public static boolean rollsUnder( Char other ) {
		return other.elevation() == Char.Elevation.AIR;
	}

	//처음부터 같은 높이로 겹쳐 둔 것(일부러 겹쳐 놓은 고정물)과 처음부터 벽 속에 있던 것은 건드리지 않고,
	//높이가 바뀌거나 옮겨져 만난 것과 서 있던 칸이 막힌 것만 빈칸으로 보낸다
	public static void settle() {
		followLevel();
		for (Char ch : new ArrayList<>( Actor.chars() )) {
			Integer cell = stood.get( ch );
			if (cell != null && cell == ch.pos && walledIn( ch )) moveOut( ch );
		}
		//자리가 없어 못 떼어 놓은 것은 자리가 날 때까지 다시 살핀다
		ArrayList<Pair> stuck = separateMoved();
		for (Pair pair : sharing) {
			if (pair.together() && pair.a.elevation() == pair.b.elevation() && !separate( pair )) stuck.add( pair );
		}
		sharing = stuck;

		HashMap<Char, Integer> stoodBefore = stood;
		stood = new HashMap<>();
		was.clear();
		HashMap<Integer, ArrayList<Char>> cells = new HashMap<>();
		for (Char ch : Actor.chars()) {
			//가시 위에 떠 있다가 내려앉았거나, 솟은 가시에서 비켜날 자리가 없었던 것
			if (!ch.flying && Dungeon.level.insideMap( ch.pos )) Dungeon.level.shatterSpike( ch.pos );
			//빈자리가 없어 못 나온 것은 다음에 다시 내보낸다
			was.put( ch, ch.pos );
			Integer before = stoodBefore.get( ch );
			if (!blocked( ch ) || before != null && before == ch.pos) stood.put( ch, ch.pos );
			ArrayList<Char> here = cells.get( ch.pos );
			if (here == null) cells.put( ch.pos, here = new ArrayList<>( 1 ) );
			for (Char other : here) {
				if (other.elevation() != ch.elevation()) sharing.add( new Pair( other, ch ) );
			}
			here.add( ch );
		}
	}

	private static void followLevel() {
		if (level == Dungeon.level) return;
		level = Dungeon.level;
		stood.clear();
		was.clear();
		sharing.clear();
	}

	//정해진 칸에 새로 나올 것을 놓기 전에 부른다. 방금 나온 것은 settle()이 겹쳐 둔 것으로 본다
	public static void makeRoom( int cell ) {
		followLevel();
		for (Char ch : new ArrayList<>( Actor.chars() )) {
			if (ch.pos == cell) moveOut( ch );
		}
	}

	private static boolean blocked( Char ch ) {
		int cell = ch.pos;
		if (!level.insideMap( cell )) return true;
		return level.solid[cell] && !(ch.flying ? level.flyable( cell ) : level.passable[cell] || level.avoid[cell]);
	}

	private static boolean walledIn( Char ch ) {
		return ch.isAlive() && blocked( ch ) && !Char.hasProp( ch, Char.Property.IMMOVABLE )
				&& level.map[ch.pos] != Terrain.MINE_CRYSTAL;
	}

	private static boolean moveOut( Char ch ) {
		int to = freeCellNear( ch );
		if (to == -1) return false;
		Pushing.slide( ch, to, PUSH_TIME );
		return true;
	}

	private static ArrayList<Pair> separateMoved() {
		ArrayList<Pair> stuck = new ArrayList<>();
		HashMap<Integer, Char> first = new HashMap<>();
		for (Char ch : new ArrayList<>( Actor.chars() )) {
			Char other = first.get( ch.pos );
			if (other == null) {
				first.put( ch.pos, ch );
				continue;
			}
			Integer before = was.get( ch ), otherBefore = was.get( other );
			if (before == null || otherBefore == null || (before == ch.pos && otherBefore == ch.pos)) continue;
			if (!ch.isAlive() || !other.isAlive() || ch.elevation() != other.elevation()) continue;
			if (Char.hasProp( ch, Char.Property.IMMOVABLE ) || Char.hasProp( other, Char.Property.IMMOVABLE )) continue;
			Char moved = ch == Dungeon.hero ? other : other == Dungeon.hero ? ch : before != ch.pos ? ch : other;
			if (!moveOut( moved ) || ch.pos == other.pos) stuck.add( new Pair( moved == ch ? other : ch, moved ) );
			if (moved == other) first.put( ch.pos, ch );
		}
		return stuck;
	}

	//떼어 놓을 자리가 없으면 false
	private static boolean separate( Pair pair ) {
		if (pair.a instanceof Shatters) ((Shatters) pair.a).shatter();
		if (pair.b instanceof Shatters) ((Shatters) pair.b).shatter();
		if (!pair.together()) return true;

		Char moved = pushed( pair );
		if (moved == null) return true;
		return moveOut( moved );
	}

	//영웅과 만나면 상대가, 그 밖에는 높이가 바뀌어 들어온 쪽이 밀려난다. 움직이지 않는 것은 밀리지 않는다
	private static Char pushed( Pair pair ) {
		boolean fixedA = Char.hasProp( pair.a, Char.Property.IMMOVABLE );
		boolean fixedB = Char.hasProp( pair.b, Char.Property.IMMOVABLE );
		if (fixedA && fixedB) return null;
		if (fixedA) return pair.b;
		if (fixedB) return pair.a;
		if (pair.a == Dungeon.hero) return pair.b;
		if (pair.b == Dungeon.hero) return pair.a;
		return pair.a.elevation() != pair.wasA ? pair.a : pair.b;
	}

	//닫힌 문 칸에서는 양쪽이 다 이웃이므로 영웅이 있는 쪽을 고른다. 영웅이 끼었으면 보스가 있는 쪽이다
	private static boolean[] reachableRoom( Char ch ) {
		Char anchor = ch == Dungeon.hero ? null : Dungeon.hero;
		if (anchor == null) {
			for (Char other : Actor.chars()) {
				if (Char.isBoss( other )) anchor = other;
			}
		}
		boolean[] room = new boolean[level.length()];
		if (anchor == null || !level.insideMap( anchor.pos )) return room;
		boolean[] open = BArray.or( level.passable, level.avoid, null );
		PathFinder.buildDistanceMap( anchor.pos, open );
		for (int cell = 0; cell < room.length; cell++) room[cell] = PathFinder.distance[cell] != Integer.MAX_VALUE;
		return room;
	}

	//1칸부터 REACH칸까지 가까운 빈칸을 찾는다. 갈 수 있는 쪽이 그 안에 있으면 그쪽만 본다.
	//모두 찼으면, 설 수 있는 칸에 있던 것은 그대로 두고 막힌 칸에 있던 것은 가장 가까운 칸에 겹쳐 둔다
	private static int freeCellNear( Char ch ) {
		boolean[] open = level.passable.clone();
		if (ch.flying) {
			for (int i = 0; i < open.length; i++) open[i] |= level.avoid[i];
		}
		boolean[] room = reachableRoom( ch );
		PathFinder.buildDistanceMap( ch.pos, open, REACH );

		ArrayList<Integer> near = new ArrayList<>();
		boolean inRoom = false;
		for (int cell = 0; cell < open.length; cell++) {
			if (cell == ch.pos || !open[cell] || PathFinder.distance[cell] > REACH) continue;
			if (Char.hasProp( ch, Char.Property.LARGE ) && !level.openSpace[cell]) continue;
			near.add( cell );
			inRoom |= room[cell];
		}

		int free = -1, taken = -1;
		for (int cell : near) {
			if (inRoom && !room[cell]) continue;
			Char there = Actor.findChar( cell );
			if (there == null) {
				if (free == -1 || PathFinder.distance[cell] < PathFinder.distance[free]) free = cell;
			} else if (!Char.hasProp( there, Char.Property.IMMOVABLE )) {
				if (taken == -1 || PathFinder.distance[cell] < PathFinder.distance[taken]) taken = cell;
			}
		}
		return free != -1 || !blocked( ch ) ? free : taken;
	}
}
