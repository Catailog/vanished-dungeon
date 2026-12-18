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

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.android.AndroidApplication;
import com.google.firebase.FirebaseApp;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.firebase.crashlytics.FirebaseCrashlytics;

import java.util.Map;

public class PlayAnalytics extends AnalyticsService {

	private static final String TAG = "PlayAnalytics";

	//백업하지 않는 파일이라 다시 깔거나 기기를 바꾸면 새로 묻는다
	private static final String PREFS = "play_analytics";
	private static final String CONSENT = "consent";

	private static Context context() {
		return ((AndroidApplication) Gdx.app).getContext().getApplicationContext();
	}

	private static SharedPreferences prefs( Context context ) {
		return context.getSharedPreferences( PREFS, Context.MODE_PRIVATE );
	}

	static boolean consented( Context context ) {
		return prefs( context ).getBoolean( CONSENT, false );
	}

	@Override
	public Boolean consent() {
		SharedPreferences prefs = prefs( context() );
		return prefs.contains( CONSENT ) ? (Boolean) prefs.getBoolean( CONSENT, false ) : null;
	}

	@Override
	public void consent( boolean given ) {
		Context context = context();
		prefs( context ).edit().putBoolean( CONSENT, given ).apply();
		try {
			if (given) start( context );
			else       stop( context );
		} catch (RuntimeException e) {
			Log.w( TAG, e );
		}
	}

	private static boolean started( Context context ) {
		return !FirebaseApp.getApps( context ).isEmpty();
	}

	static void start( Context context ) {
		if (!started( context ) && FirebaseApp.initializeApp( context ) == null) return;
		FirebaseAnalytics.getInstance( context ).setAnalyticsCollectionEnabled( true );
		FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled( true );
	}

	private static void stop( Context context ) {
		if (!started( context )) return;
		FirebaseAnalytics analytics = FirebaseAnalytics.getInstance( context );
		analytics.setAnalyticsCollectionEnabled( false );
		analytics.resetAnalyticsData();
		FirebaseCrashlytics crashlytics = FirebaseCrashlytics.getInstance();
		crashlytics.setCrashlyticsCollectionEnabled( false );
		crashlytics.deleteUnsentReports();
	}

	@Override
	public void send( String name, Map<String, Object> values ) {
		try {
			Context context = context();
			if (!started( context )) return;
			Bundle bundle = new Bundle();
			for (Map.Entry<String, Object> value : values.entrySet()) {
				if (value.getValue() instanceof Long) bundle.putLong( value.getKey(), (Long) value.getValue() );
				else                                  bundle.putString( value.getKey(), (String) value.getValue() );
			}
			FirebaseAnalytics.getInstance( context ).logEvent( name, bundle );
		} catch (RuntimeException e) {
			Log.w( TAG, e );
		}
	}

	@Override
	public void report( Throwable error ) {
		try {
			if (started( context() )) FirebaseCrashlytics.getInstance().recordException( error );
		} catch (RuntimeException e) {
			Log.w( TAG, e );
		}
	}
}
