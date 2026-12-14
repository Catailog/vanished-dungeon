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

package dev.catailog.vanisheddungeon.services.analytics;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

//보낼 기록 하나. Firebase가 받는 크기를 넘으면 값이나 기록이 통째로 버려지므로 여기서 맞춘다
public final class GameEvent {

	static final int MAX_VALUES = 25;
	static final int MAX_TEXT = 100;

	public final String name;
	private final LinkedHashMap<String, Object> values = new LinkedHashMap<>();

	GameEvent( String name ) {
		this.name = name;
	}

	GameEvent put( String key, long value ) {
		return add( key, value );
	}

	GameEvent put( String key, boolean value ) {
		return add( key, value ? 1L : 0L );
	}

	GameEvent put( String key, String value ) {
		return add( key, value.length() <= MAX_TEXT ? value : value.substring( 0, MAX_TEXT ) );
	}

	private GameEvent add( String key, Object value ) {
		if (values.size() < MAX_VALUES) values.put( key, value );
		return this;
	}

	public Map<String, Object> values() {
		return Collections.unmodifiableMap( values );
	}

	//다 들어가지 않으면 앞에서부터 들어가는 만큼만 담고, 빠진 개수를 "+3"처럼 끝에 적는다
	static String join( List<String> parts ) {
		String all = String.join( ",", parts );
		if (all.length() <= MAX_TEXT) return all;

		for (int kept = parts.size() - 1; kept > 0; kept--) {
			String cut = String.join( ",", parts.subList( 0, kept ) ) + ",+" + (parts.size() - kept);
			if (cut.length() <= MAX_TEXT) return cut;
		}
		return "+" + parts.size();
	}
}
