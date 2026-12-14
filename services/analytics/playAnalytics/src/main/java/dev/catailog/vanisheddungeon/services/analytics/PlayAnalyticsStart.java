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

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.database.Cursor;
import android.net.Uri;
import android.util.Log;

//동의한 사람의 게임에서만 Firebase를 시작한다. 켜자마자 튕기는 것도 남도록 첫 화면보다 먼저 도는 여기서 부른다
public class PlayAnalyticsStart extends ContentProvider {

	@Override
	public boolean onCreate() {
		try {
			Context context = getContext();
			boolean debug = (context.getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0;
			if (!debug && PlayAnalytics.consented( context )) PlayAnalytics.start( context );
		} catch (RuntimeException e) {
			//여기서 던지면 게임이 켜지지 않는다
			Log.w( "PlayAnalytics", e );
		}
		return false;
	}

	@Override
	public Cursor query( Uri uri, String[] projection, String selection, String[] args, String order ) {
		return null;
	}

	@Override
	public String getType( Uri uri ) {
		return null;
	}

	@Override
	public Uri insert( Uri uri, ContentValues values ) {
		return null;
	}

	@Override
	public int delete( Uri uri, String selection, String[] args ) {
		return 0;
	}

	@Override
	public int update( Uri uri, ContentValues values, String selection, String[] args ) {
		return 0;
	}
}
