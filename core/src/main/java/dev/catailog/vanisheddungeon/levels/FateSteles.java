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

package dev.catailog.vanisheddungeon.levels;

import dev.catailog.vanisheddungeon.Dungeon;

import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

//나머지를 폭발 몇 번으로 모두 깰 수 있는 비석 셋을 고름
public class FateSteles {

	public static final int KEPT = 3;
	public static final int MAX_BLASTS = 4;
	public static final int MIN_STELES = 6;

	private static final int FIRST_FLOOR = 16;
	private static final int FLOORS = 4;

	//특별한 비석 방이 있는 층. 도시가 나오지 않는 판이면 -1
	public static int floor() {
		if (Dungeon.brewery()) return -1;
		Random.pushGenerator( Dungeon.seedForDepth( FIRST_FLOOR + 1, 0 ) );
			int floor = FIRST_FLOOR + Random.Int( FLOORS );
		Random.popGenerator();
		return floor;
	}

	private final int width;
	private final List<Integer> steles;
	//폭발 하나가 깨는 비석 묶음(비석 순번의 비트)
	private final LinkedHashSet<Integer> blasts = new LinkedHashSet<>();

	//centres는 폭탄이 터질 수 있는 칸. 비석이 깨져 새로 비는 칸은 넣지 않으므로 깨는 순서와 상관없이 풀림
	public FateSteles( List<Integer> steles, List<Integer> centres, int width ) {
		if (steles.size() >= Integer.SIZE - 1) throw new IllegalArgumentException( "too many steles: " + steles.size() );
		this.width = width;
		this.steles = steles;
		for (int centre : centres) {
			int broken = 0;
			for (int i = 0; i < steles.size(); i++) {
				if (inBlast( centre, steles.get( i ) )) broken |= 1 << i;
			}
			if (broken != 0) blasts.add( broken );
		}
	}

	private boolean inBlast( int centre, int cell ) {
		return Math.abs( centre % width - cell % width ) <= 1 && Math.abs( centre / width - cell / width ) <= 1;
	}

	public int[] choose() {
		ArrayList<int[]> candidates = candidates();
		return candidates.isEmpty() ? null : Random.element( candidates );
	}

	public ArrayList<int[]> candidates() {
		ArrayList<int[]> found = new ArrayList<>();
		int n = steles.size();
		if (n <= KEPT) return found;
		for (int a = 0; a < n; a++) {
			for (int b = a + 1; b < n; b++) {
				for (int c = b + 1; c < n; c++) {
					if (breakable( 1 << a | 1 << b | 1 << c )) {
						found.add( new int[]{ steles.get( a ), steles.get( b ), steles.get( c ) } );
					}
				}
			}
		}
		return found;
	}

	private boolean breakable( int kept ) {
		ArrayList<Integer> usable = new ArrayList<>();
		for (int blast : blasts) {
			if ((blast & kept) == 0) usable.add( blast );
		}
		return covered( ((1 << steles.size()) - 1) & ~kept, usable, MAX_BLASTS );
	}

	private static boolean covered( int left, List<Integer> blasts, int remaining ) {
		if (left == 0) return true;
		if (remaining == 0) return false;
		int first = Integer.lowestOneBit( left );
		for (int blast : blasts) {
			if ((blast & first) != 0 && covered( left & ~blast, blasts, remaining - 1 )) return true;
		}
		return false;
	}
}
