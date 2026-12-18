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

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;

import com.badlogic.gdx.Gdx;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GoogleApiAvailability;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.games.GamesClientStatusCodes;
import com.google.android.gms.games.PlayGames;
import com.google.android.gms.games.PlayGamesSdk;
import com.google.android.gms.games.SnapshotsClient;
import com.google.android.gms.games.snapshot.Snapshot;
import com.google.android.gms.games.snapshot.SnapshotContents;
import com.google.android.gms.games.snapshot.SnapshotMetadata;
import com.google.android.gms.games.snapshot.SnapshotMetadataBuffer;
import com.google.android.gms.games.snapshot.SnapshotMetadataChange;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.TaskCompletionSource;
import com.google.android.gms.tasks.Tasks;

import java.io.IOException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

//Google Play 게임의 저장된 게임에 문서를 둔다
class PlayCloud extends CloudService {

	private static final int WAIT           = 30;
	//로그인 화면에서 플레이어가 머무를 수 있는 시간
	private static final int WAIT_SIGN_IN   = 300;
	//부딪힌 판을 합쳐 넣는 사이에 또 부딪힐 수 있다
	private static final int MAX_CONFLICTS  = 10;

	//게임 설정과 달리 기기 백업에 들어가지 않는 파일이라, 끊은 것은 그 기기에서만 남는다
	private static final String PREFS       = "play_cloud";
	private static final String CONNECTED   = "connected";

	private final Context context;
	private static Boolean supported;

	PlayCloud( Context context ) {
		this.context = context;
	}

	private static SharedPreferences prefs( Context context ) {
		return context.getSharedPreferences( PREFS, Context.MODE_PRIVATE );
	}

	static boolean connected( Context context ) {
		return prefs( context ).getBoolean( CONNECTED, true );
	}

	private static boolean hasProjectId( Context context ) {
		return context.getString( R.string.play_games_project_id ).matches( "\\d+" );
	}

	@Override
	public boolean supported() {
		return supported( context );
	}

	static synchronized boolean supported( Context context ) {
		if (supported == null) {
			supported = hasProjectId( context )
					&& GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable( context ) == ConnectionResult.SUCCESS;
		}
		return supported;
	}

	@Override
	public boolean online() {
		ConnectivityManager networks = (ConnectivityManager) context.getSystemService( Context.CONNECTIVITY_SERVICE );
		NetworkCapabilities now = networks.getNetworkCapabilities( networks.getActiveNetwork() );
		return now != null && now.hasCapability( NetworkCapabilities.NET_CAPABILITY_VALIDATED );
	}

	@Override
	public boolean connected() {
		return connected( context );
	}

	//라이브러리에는 로그아웃이 없다. 연결을 끊으면 다음에 켤 때부터 로그인하지 않는다
	@Override
	public void connected( boolean value ) {
		prefs( context ).edit().putBoolean( CONNECTED, value ).apply();
	}

	@Override
	public boolean signIn() throws IOException {
		return await( WAIT_SIGN_IN, activity -> {
			PlayGamesSdk.initialize( context );
			return PlayGames.getGamesSignInClient( activity ).signIn();
		} ).isAuthenticated();
	}

	@Override
	public boolean signedIn() throws IOException {
		return await( WAIT, activity -> PlayGames.getGamesSignInClient( activity ).isAuthenticated() ).isAuthenticated();
	}

	@Override
	public String playerId() throws IOException {
		return await( WAIT, activity -> PlayGames.getPlayersClient( activity ).getCurrentPlayerId() );
	}

	@Override
	public int maxBytes() throws IOException {
		return await( WAIT, activity -> PlayGames.getSnapshotsClient( activity ).getMaxDataSize() );
	}

	@Override
	public byte[] read( String name, Merger merger ) throws IOException {
		Snapshot snapshot = openExisting( name, merger );
		if (snapshot == null) return null;
		byte[] data = bytes( snapshot );
		await( WAIT, activity -> PlayGames.getSnapshotsClient( activity ).discardAndClose( snapshot ) );
		return data.length == 0 ? null : data;
	}

	@Override
	public void write( String name, byte[] data, Merger merger ) throws IOException {
		Snapshot snapshot = open( name, true, merger );
		byte[] current = bytes( snapshot );
		byte[] merged = current.length == 0 ? data : merger.merge( current, data );
		if (merged == current) {
			await( WAIT, activity -> PlayGames.getSnapshotsClient( activity ).discardAndClose( snapshot ) );
			return;
		}
		if (!snapshot.getSnapshotContents().writeBytes( merged )) throw new IOException( "could not write snapshot" );
		await( WAIT, activity -> PlayGames.getSnapshotsClient( activity ).commitAndClose( snapshot, SnapshotMetadataChange.EMPTY_CHANGE ) );
	}

	private Snapshot openExisting( String name, Merger merger ) throws IOException {
		try {
			return open( name, false, merger );
		} catch (IOException e) {
			if (e.getCause() instanceof ApiException
					&& ((ApiException) e.getCause()).getStatusCode() == GamesClientStatusCodes.SNAPSHOT_NOT_FOUND) return null;
			throw e;
		}
	}

	private Snapshot open( String name, boolean create, Merger merger ) throws IOException {
		SnapshotsClient.DataOrConflict<Snapshot> opened = await( WAIT, activity ->
				PlayGames.getSnapshotsClient( activity ).open( name, create, SnapshotsClient.RESOLUTION_POLICY_MANUAL ) );
		for (int i = 0; i < MAX_CONFLICTS && opened.isConflict(); i++) {
			SnapshotsClient.SnapshotConflict conflict = opened.getConflict();
			byte[] merged = merger.merge( bytes( conflict.getSnapshot() ), bytes( conflict.getConflictingSnapshot() ) );
			SnapshotContents contents = conflict.getResolutionSnapshotContents();
			if (!contents.writeBytes( merged )) throw new IOException( "could not write snapshot" );
			opened = await( WAIT, activity -> PlayGames.getSnapshotsClient( activity ).resolveConflict( conflict.getConflictId(),
					conflict.getSnapshot().getMetadata().getSnapshotId(), SnapshotMetadataChange.EMPTY_CHANGE, contents ) );
		}
		if (opened.isConflict()) throw new IOException( "too many conflicts" );
		return opened.getData();
	}

	@Override
	public boolean pending( String name ) throws IOException {
		SnapshotMetadataBuffer saves = await( WAIT, activity -> PlayGames.getSnapshotsClient( activity ).load( false ) ).get();
		if (saves == null) throw new IOException( "no snapshot list" );
		try {
			for (SnapshotMetadata save : saves) {
				if (name.equals( save.getUniqueName() )) return save.hasChangePending();
			}
			return true;
		} finally {
			saves.release();
		}
	}

	@Override
	public void delete( String name ) throws IOException {
		Snapshot snapshot = openExisting( name, ( cloud, local ) -> cloud );
		if (snapshot == null) return;
		SnapshotMetadata metadata = snapshot.getMetadata().freeze();
		await( WAIT, activity -> PlayGames.getSnapshotsClient( activity ).discardAndClose( snapshot ) );
		await( WAIT, activity -> PlayGames.getSnapshotsClient( activity ).delete( metadata ) );
	}

	@Override
	public String errorCode( Exception e ) {
		for (Throwable cause = e; cause != null; cause = cause.getCause()) {
			if (cause instanceof ApiException) return String.valueOf( ((ApiException) cause).getStatusCode() );
			if (cause instanceof TimeoutException) return "timeout";
		}
		return null;
	}

	private static byte[] bytes( Snapshot snapshot ) throws IOException {
		return snapshot.getSnapshotContents().readFully();
	}

	private interface Call<T> {
		Task<T> start( Activity activity );
	}

	private static <T> T await( int seconds, Call<T> call ) throws IOException {
		TaskCompletionSource<T> result = new TaskCompletionSource<>();
		Activity activity = (Activity) Gdx.app;
		activity.runOnUiThread( () -> {
			try {
				call.start( activity )
						.addOnSuccessListener( result::trySetResult )
						.addOnFailureListener( result::trySetException )
						.addOnCanceledListener( () -> result.trySetException( new IOException( "cancelled" ) ) );
			} catch (RuntimeException e) {
				result.trySetException( e );
			}
		} );
		try {
			return Tasks.await( result.getTask(), seconds, TimeUnit.SECONDS );
		} catch (ExecutionException e) {
			throw new IOException( e.getCause() );
		} catch (TimeoutException e) {
			throw new IOException( e );
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new IOException( e );
		}
	}
}
