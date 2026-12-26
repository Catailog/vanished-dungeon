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

package dev.catailog.vanisheddungeon.utils;

import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.replay.Replay;
import dev.catailog.vanisheddungeon.ui.SpeakerPortrait;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.Signal;

public class GLog {

	public static final String TAG = "GAME";
	
	public static final String POSITIVE		= "++ ";
	public static final String NEGATIVE		= "-- ";
	public static final String WARNING		= "** ";

	//기록 창의 분류. 적지 않으면 부른 클래스의 자리로 정한다
	public static final int MONSTER = 1;
	public static final int NPC     = 2;
	public static final int ITEM    = 4;
	public static final int HERO    = 8;
	public static final int DUNGEON = 16;

	public static final String NEW_LINE	    = "\n";
	
	public static Signal<String> update = new Signal<>();

	public static void newLine(){
		Replay.log( NEW_LINE );
		update.dispatch( NEW_LINE );
	}
	
	public static void i( String text, Object... args ) {
		i( 0, text, args );
	}

	public static void i( int topics, String text, Object... args ) {
		
		if (args.length > 0) {
			text = Messages.format( text, args );
		}
		
		DeviceCompat.log( TAG, text );
		GLogHistory.record( text, topics );
		Replay.log( text );
		update.dispatch( text );
	}
	
	public static void p( String text, Object... args ) {
		i( POSITIVE + text, args );
	}
	
	public static void n( String text, Object... args ) {
		i( NEGATIVE + text, args );
	}
	
	public static void w( String text, Object... args ) {
		i( WARNING + text, args );
	}
	
	public static void p( int topics, String text, Object... args ) {
		i( topics, POSITIVE + text, args );
	}

	public static void n( int topics, String text, Object... args ) {
		i( topics, NEGATIVE + text, args );
	}

	public static void w( int topics, String text, Object... args ) {
		i( topics, WARNING + text, args );
	}

	public static void say( int topic, SpeakerPortrait face, String name, String text ) {
		newLine();
		i( topic, (face == null ? "" : face.mark()) + "**" + Messages.titleCase( name ) + "**: \"" + text + "\" " );
	}
}
