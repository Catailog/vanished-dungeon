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

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.database.Cursor;
import android.net.Uri;
import android.util.Log;

import com.google.android.gms.games.PlayGamesSdk;

//게임을 켤 때의 로그인을 시작한다. 라이브러리는 첫 화면이 만들어지는 것을 보고 로그인하므로 그보다 먼저 도는 여기서 부른다.
//라이브러리의 시작점은 연결을 끊은 사람까지 로그인하게 하므로 대신 이것을 쓴다
public class PlayCloudStart extends ContentProvider {

	@Override
	public boolean onCreate() {
		try {
			Context context = getContext();
			//디버그 빌드는 패키지 이름이 달라 로그인할 수 없다
			boolean debug = (context.getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0;
			if (!debug && PlayCloud.connected( context ) && PlayCloud.supported( context )) PlayGamesSdk.initialize( context );
		} catch (RuntimeException e) {
			//여기서 던지면 게임이 켜지지 않는다
			Log.w( "PlayCloud", e );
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
