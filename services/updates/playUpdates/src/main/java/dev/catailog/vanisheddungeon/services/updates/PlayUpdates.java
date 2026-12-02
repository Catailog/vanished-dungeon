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

package dev.catailog.vanisheddungeon.services.updates;

import android.app.Activity;
import android.content.IntentSender;

import com.badlogic.gdx.Gdx;
import com.google.android.play.core.appupdate.AppUpdateInfo;
import com.google.android.play.core.appupdate.AppUpdateManager;
import com.google.android.play.core.appupdate.AppUpdateManagerFactory;
import com.google.android.play.core.appupdate.AppUpdateOptions;
import com.google.android.play.core.install.model.AppUpdateType;
import com.google.android.play.core.install.model.UpdateAvailability;
import com.watabou.noosa.Game;

public class PlayUpdates extends UpdateService {

	private static final int UPDATE_REQUEST = 1;

	private AppUpdateManager manager;
	private AppUpdateInfo info;

	private static Activity activity(){
		return (Activity) Gdx.app;
	}

	private AppUpdateManager manager(){
		if (manager == null) manager = AppUpdateManagerFactory.create( activity().getApplicationContext() );
		return manager;
	}

	private static String storeURL(){
		return "https://play.google.com/store/apps/details?id=" + activity().getPackageName();
	}

	@Override
	public boolean supportsUpdatePrompts() {
		return true;
	}

	@Override
	public boolean supportsBackgroundUpdates() {
		return true;
	}

	@Override
	public boolean supportsBetaChannel() {
		return false;
	}

	@Override
	public void checkForUpdate(boolean useMetered, boolean includeBetas, UpdateResultCallback callback) {

		if (!useMetered && !Game.platform.connectedToUnmeteredNetwork()){
			callback.onConnectionFailed();
			return;
		}

		manager().getAppUpdateInfo()
				.addOnSuccessListener( result -> {
					if (result.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE) {
						info = result;
						AvailableUpdateData update = new AvailableUpdateData();
						update.versionCode = result.availableVersionCode();
						update.URL = storeURL();
						callback.onUpdateAvailable( update );
					} else {
						callback.onNoUpdateFound();
					}
				} )
				//Play 스토어에서 받지 않은 설치(사이드로드)나 Play 서비스가 없는 기기도 여기로 온다
				.addOnFailureListener( e -> callback.onConnectionFailed() );
	}

	@Override
	public void initializeUpdate(AvailableUpdateData update) {
		AppUpdateInfo current = info;
		//업데이트 정보는 흐름 한 번에만 쓸 수 있다
		info = null;
		if (current == null || !current.isUpdateTypeAllowed( AppUpdateType.IMMEDIATE )) {
			Game.platform.openURI( update.URL );
			return;
		}
		Activity activity = activity();
		activity.runOnUiThread( () -> {
			try {
				manager().startUpdateFlowForResult( current, activity,
						AppUpdateOptions.defaultOptions( AppUpdateType.IMMEDIATE ), UPDATE_REQUEST );
			} catch (IntentSender.SendIntentException e) {
				Game.platform.openURI( update.URL );
			}
		} );
	}

	@Override
	public boolean supportsReviews() {
		return false;
	}

	@Override
	public void initializeReview(ReviewResultCallback callback) {
		callback.onComplete();
	}

	@Override
	public void openReviewURI() {
		Game.platform.openURI( storeURL() );
	}
}
