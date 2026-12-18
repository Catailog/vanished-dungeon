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

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.LifecycleListener;

public final class Analytics {

	private Analytics() {}

	private static AnalyticsService service;
	private static boolean watchingResume = false;

	//보내지 않는 배포처면 null
	public static void use( AnalyticsService service ) {
		Analytics.service = service;
	}

	public static boolean supported() {
		return service != null;
	}

	public static boolean asking() {
		return service != null && service.consent() == null;
	}

	public static boolean on() {
		return service != null && Boolean.TRUE.equals( service.consent() );
	}

	public static void consent( boolean given ) {
		service.consent( given );
	}

	static void send( GameEvent event ) {
		if (on()) service.send( event.name, event.values() );
	}

	public static void report( Throwable error ) {
		if (on()) service.report( error );
	}

	//화면에서 내려가 있던 시간은 플레이한 시간이 아니다
	public static void watchResume() {
		if (service == null || watchingResume) return;
		watchingResume = true;
		Gdx.app.addLifecycleListener( new LifecycleListener() {
			@Override
			public void pause() {
			}

			@Override
			public void resume() {
				RunLog.resumed();
			}

			@Override
			public void dispose() {
			}
		} );
	}
}
