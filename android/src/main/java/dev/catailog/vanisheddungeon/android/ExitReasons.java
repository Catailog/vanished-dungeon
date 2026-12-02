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

package dev.catailog.vanisheddungeon.android;

import android.annotation.TargetApi;
import android.app.ActivityManager;
import android.app.ActivityManager.RunningAppProcessInfo;
import android.app.ApplicationExitInfo;
import android.content.Context;
import android.os.Build;

import dev.catailog.vanisheddungeon.utils.CrashLog;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.List;

//안드로이드 11부터 있는 클래스를 쓰므로, 이 클래스는 버전을 확인한 뒤에만 불러야 한다
@TargetApi(Build.VERSION_CODES.R)
final class ExitReasons {

	private ExitReasons() {}

	private static final int RECORDS = 5;
	private static final int MAX_TRACE = 12 * 1024;

	static void collect( Context context ) {
		ActivityManager manager = (ActivityManager) context.getSystemService( Context.ACTIVITY_SERVICE );
		List<ApplicationExitInfo> exits = manager.getHistoricalProcessExitReasons( null, 0, RECORDS );
		if (exits.isEmpty()) return;

		long seen = CrashLog.exitsSeen();
		long newest = seen;
		boolean unexpected = false;
		StringBuilder text = new StringBuilder();
		for (ApplicationExitInfo e : exits) {
			if (e.getTimestamp() <= seen) continue;
			newest = Math.max( newest, e.getTimestamp() );
			unexpected |= unexpected( e );
			text.append( describe( e ) );
		}
		if (newest == seen) return;
		//이 기능이 들어오기 전의 종료는 알리지 않는다
		CrashLog.systemExits( newest, unexpected && seen >= 0, text.toString() );
	}

	private static boolean unexpected( ApplicationExitInfo e ) {
		switch (e.getReason()) {
			case ApplicationExitInfo.REASON_ANR:
			case ApplicationExitInfo.REASON_CRASH:
			case ApplicationExitInfo.REASON_CRASH_NATIVE:
			case ApplicationExitInfo.REASON_INITIALIZATION_FAILURE:
				return true;
			case ApplicationExitInfo.REASON_LOW_MEMORY:
			case ApplicationExitInfo.REASON_EXCESSIVE_RESOURCE_USAGE:
				return e.getImportance() <= RunningAppProcessInfo.IMPORTANCE_FOREGROUND;
			default:
				return false;
		}
	}

	private static String describe( ApplicationExitInfo e ) {
		StringBuilder b = new StringBuilder();
		b.append( "time " ).append( e.getTimestamp() ).append( ", " ).append( name( e.getReason() ) )
				.append( ", status " ).append( e.getStatus() ).append( ", importance " ).append( e.getImportance() );
		if (e.getDescription() != null) b.append( ", " ).append( e.getDescription() );
		b.append( "\n" );
		if (e.getReason() == ApplicationExitInfo.REASON_ANR) b.append( trace( e ) );
		return b.toString();
	}

	//멈춤 흔적에는 기기 정보도 들어 있어, 게임 코드가 도는 스레드의 줄만 옮긴다
	private static String trace( ApplicationExitInfo e ) {
		StringBuilder kept = new StringBuilder();
		try (BufferedReader in = new BufferedReader( new InputStreamReader( e.getTraceInputStream(), "UTF-8" ) )) {
			StringBuilder thread = new StringBuilder();
			for (String line; (line = in.readLine()) != null && kept.length() < MAX_TRACE; ) {
				if (!line.isEmpty()) {
					thread.append( line ).append( '\n' );
				} else {
					keep( kept, thread.toString() );
					thread = new StringBuilder();
				}
			}
			keep( kept, thread.toString() );
		} catch (Exception ignored) {
		}
		return kept.length() > MAX_TRACE ? kept.toString().substring( 0, MAX_TRACE ) + "\n" : kept.toString();
	}

	private static void keep( StringBuilder kept, String thread ) {
		if (!thread.startsWith( "\"" )) return;
		if (thread.startsWith( "\"main\"" ) || thread.contains( "dev.catailog." ) || thread.contains( "com.watabou." )) kept.append( thread );
	}

	private static String name( int reason ) {
		switch (reason) {
			case ApplicationExitInfo.REASON_ANR:                      return "not responding";
			case ApplicationExitInfo.REASON_CRASH:                    return "crash";
			case ApplicationExitInfo.REASON_CRASH_NATIVE:             return "native crash";
			case ApplicationExitInfo.REASON_INITIALIZATION_FAILURE:   return "failed to start";
			case ApplicationExitInfo.REASON_LOW_MEMORY:               return "low memory";
			case ApplicationExitInfo.REASON_EXCESSIVE_RESOURCE_USAGE: return "excessive resource usage";
			case ApplicationExitInfo.REASON_SIGNALED:                 return "killed by a signal";
			case ApplicationExitInfo.REASON_EXIT_SELF:                return "exited by itself";
			case ApplicationExitInfo.REASON_USER_REQUESTED:           return "closed by the user";
			default:                                                  return "reason " + reason;
		}
	}
}
