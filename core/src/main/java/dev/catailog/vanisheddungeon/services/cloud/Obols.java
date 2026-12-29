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

package dev.catailog.vanisheddungeon.services.cloud;

import com.watabou.utils.Bundle;

import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

//계정의 오볼 총액(남은 오볼 + 산 유산의 값)을 이루는 것들. 총액 숫자만 두면 같은 것을 다시 올릴 때 두 배가 되므로,
//연결마다 만든 번호로 번 양과 쪽지에 쓴 양을 처음부터 세어 올리고 번호마다 큰 쪽을 남긴다
final class Obols {

	//처음 연결한 기기가 가지고 온 오볼. 총액에는 가장 큰 것 하나만 든다
	static final class Opening {
		final int amount;
		//amount에 이미 들어 있는, 계정에 한 번만 주는 보상들
		final Set<String> rewards;

		Opening( int amount, Set<String> rewards ) {
			this.amount = amount;
			this.rewards = rewards;
		}
	}

	final TreeMap<String, Opening> openings = new TreeMap<>();
	final TreeMap<String, Integer> earned = new TreeMap<>();
	final TreeMap<String, Integer> hints = new TreeMap<>();
	//한 번만 주는 보상과 그 오볼. 해금한 영웅의 값은 음수로 들어간다
	final TreeMap<String, Integer> rewards = new TreeMap<>();

	void add( Obols other ) {
		openings.putAll( other.openings );
		Profile.addMax( earned, other.earned );
		Profile.addMax( hints, other.hints );
		Profile.addMax( rewards, other.rewards );
	}

	static Obols merge( Obols a, Obols b ) {
		Obols result = new Obols();
		result.add( a );
		result.add( b );
		return result;
	}

	int total() {
		int brought = rewardsBeyond( new TreeSet<>() );
		for (Opening o : openings.values()) brought = Math.max( brought, o.amount + rewardsBeyond( o.rewards ) );
		return Math.max( 0, brought + counted() );
	}

	private int counted() {
		return sum( earned ) - sum( hints );
	}

	private int rewardsBeyond( Set<String> included ) {
		int sum = 0;
		for (Map.Entry<String, Integer> r : rewards.entrySet()) {
			if (!included.contains( r.getKey() )) sum += r.getValue();
		}
		return sum;
	}

	//오볼을 total만큼 가진 기기가 처음 연결할 때. 총액은 지금 총액과 total 중 큰 쪽이 된다
	void open( String id, int total, Set<String> includedRewards ) {
		openings.put( id, new Opening( total - counted() - rewardsBeyond( includedRewards ), new TreeSet<>( includedRewards ) ) );
	}

	private static int sum( Map<String, Integer> amounts ) {
		int sum = 0;
		for (int amount : amounts.values()) sum += amount;
		return sum;
	}

	boolean sameAs( Obols other ) {
		return openings.keySet().equals( other.openings.keySet() ) && earned.equals( other.earned )
				&& hints.equals( other.hints ) && rewards.equals( other.rewards );
	}

	private static final String OPENINGS    = "openings";
	private static final String AMOUNT      = "amount";
	private static final String INCLUDED    = "included";
	private static final String EARNED      = "earned";
	private static final String HINTS       = "hints";
	private static final String REWARDS     = "rewards";

	Bundle toBundle() {
		Bundle bundle = new Bundle();
		Bundle all = new Bundle();
		for (Map.Entry<String, Opening> e : openings.entrySet()) {
			Bundle opening = new Bundle();
			opening.put( AMOUNT, e.getValue().amount );
			opening.put( INCLUDED, e.getValue().rewards.toArray( new String[0] ) );
			all.put( e.getKey(), opening );
		}
		bundle.put( OPENINGS, all );
		bundle.put( EARNED, Profile.toBundleOf( earned ) );
		bundle.put( HINTS, Profile.toBundleOf( hints ) );
		bundle.put( REWARDS, Profile.toBundleOf( rewards ) );
		return bundle;
	}

	static Obols from( Bundle bundle ) {
		Obols result = new Obols();
		if (bundle.isNull()) return result;
		if (bundle.contains( OPENINGS )) {
			Bundle all = bundle.getBundle( OPENINGS );
			for (String id : all.getKeys()) {
				Bundle opening = all.getBundle( id );
				result.openings.put( id, new Opening( opening.getInt( AMOUNT ), new TreeSet<>( Arrays.asList( opening.getStringArray( INCLUDED ) ) ) ) );
			}
		}
		Profile.readInts( bundle, EARNED, result.earned );
		Profile.readInts( bundle, HINTS, result.hints );
		Profile.readInts( bundle, REWARDS, result.rewards );
		return result;
	}
}
