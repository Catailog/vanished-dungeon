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

import com.badlogic.gdx.Gdx;
import com.watabou.noosa.Game;
import dev.catailog.vanisheddungeon.Legacy;
import dev.catailog.vanisheddungeon.services.analytics.Analytics;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ConcurrentModificationException;
import java.util.Locale;
import java.util.concurrent.Executor;
import java.util.function.BooleanSupplier;
import java.util.function.LongSupplier;

//로그인되어 있으면 저절로 이어 맞추는 순서. 계정과 주고받는 일은 worker에서, 기기의 기록을 읽고 고치는 일은 render에서 한다.
//기기의 기록을 고치는 것은 타이틀에서만 하고, 던전 안에서는 올리기만 한다
final class CloudLink {

	enum State {
		//타이틀에서 맞추기를 기다림
		WAITING,
		SIGNED_OUT,
		CONNECTING,
		CONNECT_FAILED,
		SYNCING,
		//이으면 오볼 총액이나 계정이 달라지므로 플레이어가 정하기를 기다림
		CONFIRM,
		//플레이어가 잇지 않기로 함
		DECLINED,
		CONNECTED,
		NEWER_VERSION,
		TOO_BIG,
		FAILED,
		DISCONNECTED
	}

	enum Kind { FIRST, RESTORED, OTHER_ACCOUNT }

	static final class Question {
		final Kind kind;
		final String to;
		//계정, 이 기기, 이은 뒤의 오볼 총액
		final int account, device, after;

		Question( Kind kind, String to, int account, int device, int after ) {
			this.kind = kind;
			this.to = to;
			this.account = account;
			this.device = device;
			this.after = after;
		}

		boolean resetsLegacy() {
			return Legacy.spent() > after;
		}
	}

	interface Worker extends Executor {
		void later( Runnable task, long millis );
	}

	static final long INTERVAL          = 3 * 60 * 1000;
	//게임을 켤 때의 로그인은 타이틀이 뜬 뒤에 끝날 수 있다
	static final long SIGN_IN_RETRY     = 2000;
	private static final int SIGN_IN_TRIES      = 15;
	//올리기를 맡긴 것이 서버에 다 올라갔는지 다시 물어보는 간격
	static final long CONFIRM_RETRY     = 5000;
	static final int CONFIRM_TRIES              = 12;

	private final CloudService service;
	private final CloudSync sync;
	private final Worker worker;
	private final Executor render;
	private final BooleanSupplier atTitle;
	private final LongSupplier clock;

	private volatile State state;
	private volatile Question question;
	//플레이어가 무엇을 누르면 하나 늘어, 그 전에 돌던 순서는 거기서 그친다
	private volatile int run;
	private volatile boolean busy, again, scheduled;
	private volatile Long lastTime;
	private volatile int signInTries, confirming;
	//이번에 켠 뒤로 계정에 있다고 아는 기록과, 그것이 서버까지 올라갔는지
	private volatile Profile sent;
	private volatile boolean onServer;
	//인터넷이 되는데도 올라가지 않은 것을 잇달아 본 횟수. 화면을 옮길 때마다 confirmSaved가 처음부터 다시 돌아도 이어 센다
	private volatile int stuckChecks;
	private volatile boolean rewritten;
	private volatile String error;
	//플레이어가 연결하기를 눌러 시작한 순서. 켤 때의 로그인을 기다리는 동안의 SIGNED_OUT은 실패가 아니다
	private volatile int connectRun;

	//로그인 창을 닫았을 때처럼 오류 없이 로그인되지 않았을 때의 코드. 밑줄은 창에서 강조 표시로 읽힌다
	static final String NOT_SIGNED_IN = "signin";

	CloudLink( CloudService service, Worker worker, Executor render, BooleanSupplier atTitle, LongSupplier clock ) {
		this.service = service;
		this.worker = worker;
		this.render = render;
		this.atTitle = atTitle;
		this.clock = clock;
		sync = new CloudSync( service );
		state = service.connected() ? State.WAITING : State.DISCONNECTED;
	}

	State state() {
		return state;
	}

	Question question() {
		return question;
	}

	//실패해 멈춘 상태일 때만 그 까닭. 연결하기가 실패한 뒤 켤 때의 로그인을 다시 기다리는 동안에도 남긴다
	String error() {
		State now = state;
		return now == State.CONNECT_FAILED || now == State.FAILED || now == State.SIGNED_OUT ? error : null;
	}

	boolean supported() {
		return service.supported();
	}

	boolean connected() {
		return service.connected();
	}

	void connect() {
		int mine = begin( State.CONNECTING );
		connectRun = mine;
		onWorker( mine, State.CONNECT_FAILED, () -> {
			if (!service.signIn()) {
				fail( mine, State.CONNECT_FAILED, NOT_SIGNED_IN, null );
				return;
			}
			service.connected( true );
			onRender( mine, () -> {
				ObolLink.decline( "" );
				lastTime = null;
				exchange( mine, null );
			} );
		} );
	}

	void disconnect() {
		run++;
		busy = again = false;
		error = null;
		service.connected( false );
		state = State.DISCONNECTED;
	}

	void confirm() {
		if (state != State.CONFIRM) return;
		exchange( begin( State.SYNCING ), question.to );
	}

	void cancel() {
		if (state != State.CONFIRM) return;
		run++;
		state = State.DECLINED;
		guard( run, State.DECLINED, () -> ObolLink.decline( question.to ) );
	}

	void saveNow() {
		if (busy || !service.connected() || state == State.CONFIRM) return;
		lastTime = null;
		rewritten = false;
		auto();
	}

	//아직 계정에 올라가지 않은 기록이 있는지. 이번에 켠 뒤로 맞춘 적이 없으면 알 수 없어 false
	boolean unsaved() {
		if (sent == null || !ObolLink.linked()) return false;
		Profile local = snapshot();
		return !onServer || local == null || !isSent( local );
	}

	boolean onServer() {
		return onServer;
	}

	//게임을 껐다 켜면 render에 맡긴 일이 꺼진 화면과 함께 버려져, 돌던 순서는 끝나지 않는다. 그 순서를 버리고 처음부터 맞춘다
	void restarted() {
		if (!busy) return;
		run++;
		busy = again = false;
		lastTime = null;
		state = service.connected() ? State.WAITING : State.DISCONNECTED;
	}

	//타이틀이면 주고받고, 아니면 바뀐 것이 있을 때 올리기만 한다. 너무 잦으면 때가 될 때까지 미룬다
	void auto() {
		if (!service.connected() || state == State.CONFIRM) return;
		if (busy) {
			again = true;
			return;
		}
		if (sent != null && !onServer) confirmSaved();

		boolean title = atTitle.getAsBoolean();
		Profile local = null;
		if (!title) {
			if (!ObolLink.linked()) return;
			local = snapshot();
			if (local != null && isSent( local )) return;
		}

		long wait = lastTime == null ? 0 : lastTime + INTERVAL - clock.getAsLong();
		//기기의 시계를 되돌리면 한없이 기다리게 된다
		if (wait > INTERVAL) wait = 0;
		if (wait > 0) {
			if (title) local = snapshot();
			if (local == null || !isSent( local )) schedule( wait );
		} else if (title) {
			exchange( begin( state ), null );
		} else if (local == null) {
			schedule( INTERVAL );
		} else {
			push( local );
		}
	}

	//게임이 화면에서 내려갈 때. 그 뒤로 render가 멈추므로 기록은 지금 읽고 나머지는 worker에서 끝낸다
	void leave() {
		if (!service.connected() || !ObolLink.linked()) return;
		Profile local = snapshot();
		if (local == null || isSent( local )) return;
		String account = ObolLink.account();
		worker.execute( () -> {
			try {
				if (service.connected() && service.signedIn() && account().equals( account ) && sync.upload( local )) uploaded( local );
			} catch (IOException | RuntimeException e) {
				log( e );
			}
		} );
	}

	private void push( Profile local ) {
		int mine = begin( State.SYNCING );
		String account = ObolLink.account();
		onWorker( mine, State.FAILED, () -> {
			if (!service.signedIn()) {
				finish( mine, State.SIGNED_OUT );
			} else if (!account().equals( account )) {
				finish( mine, State.WAITING );
			} else if (!sync.upload( local )) {
				finish( mine, State.TOO_BIG );
			} else {
				uploaded( local );
				finish( mine, State.CONNECTED );
			}
		} );
	}

	//agreed: 플레이어가 잇기로 한 계정. 묻지 않고 이어도 되는 때가 아니면 물어보고 멈춘다
	private void exchange( int mine, String agreed ) {
		onWorker( mine, State.FAILED, () -> {
			if (!service.supported()) {
				finish( mine, State.WAITING );
				return;
			}
			if (!service.signedIn()) {
				//로그인 창에서 계속을 눌러도 Google 쪽 설정이 맞지 않으면 여기로 온다
				if (mine == connectRun) fail( mine, State.SIGNED_OUT, NOT_SIGNED_IN, null );
				else                    finish( mine, State.SIGNED_OUT );
				if (signInTries++ < SIGN_IN_TRIES) worker.later( () -> render.execute( this::auto ), SIGN_IN_RETRY );
				return;
			}
			String account = account();
			onRender( mine, () -> {
				if (!atTitle.getAsBoolean()) {
					postpone( mine );
					return;
				}
				lastTime = clock.getAsLong();
				if (!ObolLink.linkedTo( account ) && !account.equals( agreed ) && ObolLink.declined().equals( account )) {
					finish( mine, State.DECLINED );
					return;
				}
				state = State.SYNCING;
				onWorker( mine, State.FAILED, () -> {
					Profile cloud = sync.download();
					onRender( mine, () -> merge( mine, account, agreed, cloud ) );
				} );
			} );
		} );
	}

	private void merge( int mine, String account, String agreed, Profile cloud ) throws IOException {
		//받아 오는 사이에 던전으로 들어갔으면 다음 타이틀에서 처음부터 다시 한다
		if (!atTitle.getAsBoolean()) {
			postpone( mine );
			return;
		}
		Question ask = account.equals( agreed ) ? null : ObolLink.ask( account, cloud.obols );
		if (ask != null) {
			question = ask;
			lastTime = null;
			finish( mine, State.CONFIRM );
			return;
		}

		ObolLink.link( account, cloud.obols );
		Profile local = ProfileStore.read();
		Profile merged = Profile.merge( cloud, local );
		ObolLink.learn( merged.obols );
		if (!merged.sameAs( local ) || !ObolLink.upToDate( merged.obols )) ProfileStore.apply( merged );

		onWorker( mine, State.FAILED, () -> {
			if (!merged.sameAs( cloud ) && !sync.upload( merged )) {
				finish( mine, State.TOO_BIG );
				return;
			}
			sent = null;
			uploaded( merged );
			finish( mine, State.CONNECTED );
		} );
	}

	private void postpone( int mine ) {
		lastTime = null;
		finish( mine, State.WAITING );
	}

	private void uploaded( Profile profile ) {
		Profile known = sent;
		sent = known == null ? profile : Profile.merge( known, profile );
		lastTime = clock.getAsLong();
		onServer = false;
		confirmSaved();
	}

	private boolean isSent( Profile local ) {
		Profile known = sent;
		return known != null && Profile.merge( known, local ).sameAs( known );
	}

	//올리기가 끝났다는 것은 기기가 맡았다는 뜻이라, 서버까지 올라간 뒤에야 저장한 때로 친다
	private void confirmSaved() {
		int mine = ++confirming;
		worker.execute( () -> confirmSaved( mine, 0 ) );
	}

	private void confirmSaved( int mine, int tries ) {
		if (mine != confirming || !service.connected()) return;
		try {
			if (!sync.pending()) {
				onServer = true;
				stuckChecks = 0;
				long now = clock.getAsLong();
				render.execute( () -> {
					try {
						ObolLink.savedAt( now );
					} catch (IOException e) {
						log( e );
					}
				} );
				return;
			}
			if (sync.online()) stuckChecks++;
			if (stuckChecks >= CONFIRM_TRIES && !rewritten && account().equals( ObolLink.account() ) && sync.rewrite( sent )) {
				rewritten = true;
				stuckChecks = tries = 0;
			}
		} catch (IOException | RuntimeException e) {
			log( e );
		}
		int next = tries + 1;
		if (next <= CONFIRM_TRIES) worker.later( () -> confirmSaved( mine, next ), CONFIRM_RETRY );
	}

	//던전 안에서는 다른 스레드가 배지를 더하는 중일 수 있다. 나머지 기록은 자리가 정해져 있어 읽는 사이에 바뀌어도 괜찮다
	private static Profile snapshot() {
		for (int i = 0; i < 3; i++) {
			try {
				return ProfileStore.read();
			} catch (ConcurrentModificationException ignored) {
			}
		}
		return null;
	}

	private void schedule( long millis ) {
		if (scheduled) return;
		scheduled = true;
		worker.later( () -> {
			scheduled = false;
			render.execute( this::auto );
		}, millis );
	}

	private int begin( State shown ) {
		busy = true;
		state = shown;
		return ++run;
	}

	private void finish( int mine, State result ) {
		if (mine != run) return;
		state = result;
		busy = false;
		if (result == State.CONNECTED) error = null;
		if (result == State.FAILED) schedule( INTERVAL );
		if (again) {
			again = false;
			render.execute( this::auto );
		}
	}

	private interface Task {
		void run() throws IOException;
	}

	private void onWorker( int mine, State onError, Task task ) {
		worker.execute( () -> guard( mine, onError, task ) );
	}

	private void onRender( int mine, Task task ) {
		render.execute( () -> guard( mine, State.FAILED, task ) );
	}

	//계정 쪽 오류로 게임이 멈추면 안 된다. 기록만 남기고 다음에 다시 한다
	private void guard( int mine, State onError, Task task ) {
		if (mine != run) return;
		try {
			task.run();
		} catch (CloudBlob.NewerFormatException e) {
			finish( mine, State.NEWER_VERSION );
		} catch (IOException | RuntimeException e) {
			log( e );
			fail( mine, onError, code( e ), e );
		}
	}

	//인터넷이 없을 때의 실패는 늘 있는 일이라 보내지 않는다
	private void fail( int mine, State result, String code, Exception cause ) {
		if (mine != run) return;
		error = code;
		if (service.online()) Analytics.report( new IOException( "cloud " + result.name().toLowerCase( Locale.ROOT ) + ": " + code, cause ) );
		finish( mine, result );
	}

	private String code( Exception e ) {
		String code = service.errorCode( e );
		if (code != null) return code;
		Throwable root = e;
		while (root.getCause() != null) root = root.getCause();
		return root.getClass().getSimpleName();
	}

	private static void log( Exception e ) {
		if (e instanceof RuntimeException) Game.reportException( e );
		else if (Gdx.app != null) Gdx.app.error( "CLOUD", String.valueOf( e.getCause() != null ? e.getCause() : e ) );
	}

	//플레이어 번호를 그대로 남기지 않는다
	private String account() throws IOException {
		byte[] digest = CloudBlob.sha256( ("vd-cloud:" + service.playerId()).getBytes( StandardCharsets.UTF_8 ) );
		StringBuilder hex = new StringBuilder();
		for (int i = 0; i < 8; i++) hex.append( String.format( Locale.ROOT, "%02x", digest[i] ) );
		return hex.toString();
	}
}
