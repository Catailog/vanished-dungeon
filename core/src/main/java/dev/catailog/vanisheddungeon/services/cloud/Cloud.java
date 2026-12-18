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
import com.badlogic.gdx.LifecycleListener;
import com.watabou.noosa.Game;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.TitleScene;

import java.util.Locale;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

//랭킹, 일지, 배지, 오볼 총액을 플레이어 계정과 맞춘다. 플레이어가 연결을 끊으면 아무것도 주고받지 않는다
public final class Cloud {

	private Cloud() {}

	private static CloudLink link;
	private static boolean watchingPause = false;

	private static final CloudLink.Worker worker = new CloudLink.Worker() {
		private final ScheduledExecutorService thread = Executors.newSingleThreadScheduledExecutor( task -> {
			Thread t = new Thread( task, "cloud" );
			t.setDaemon( true );
			return t;
		} );

		@Override
		public void execute( Runnable task ) {
			thread.execute( task );
		}

		@Override
		public void later( Runnable task, long millis ) {
			thread.schedule( task, millis, TimeUnit.MILLISECONDS );
		}
	};

	//계정 저장이 없는 배포처면 null
	public static void use( CloudService service ) {
		link = service == null ? null : new CloudLink( service, worker, task -> Game.runOnRenderThread( task::run ),
				() -> Game.scene() instanceof TitleScene, System::currentTimeMillis );
	}

	public static boolean supported() {
		return link != null && link.supported();
	}

	public static boolean connected() {
		return link.connected();
	}

	//상태마다 창에 보일 글의 열쇠
	public static String state() {
		return link.state().name().toLowerCase( Locale.ROOT );
	}

	//실패해 멈춘 상태가 아니면 null
	public static String errorCode() {
		return link.error();
	}

	public static boolean needsConnecting() {
		switch (link.state()) {
			case DISCONNECTED: case SIGNED_OUT: case CONNECT_FAILED: case DECLINED:
				return true;
			default:
				return false;
		}
	}

	public static boolean confirming() {
		return link != null && link.state() == CloudLink.State.CONFIRM;
	}

	//처음 잇는지, 백업에서 되살렸는지, 다른 계정인지에 따라 달라지는 글의 열쇠 뒷부분
	public static String confirmKind() {
		return link.question().kind.name().toLowerCase( Locale.ROOT );
	}

	//계정, 이 기기, 이은 뒤의 오볼 총액
	public static Object[] confirmTotals() {
		CloudLink.Question question = link.question();
		return new Object[]{ question.account, question.device, question.after };
	}

	public static boolean confirmResetsLegacy() {
		return link.question().resetsLegacy();
	}

	//서버까지 올라간 것을 마지막으로 확인한 때. 없으면 0
	public static long savedAt() {
		return ObolLink.savedAt();
	}

	public static boolean unsaved() {
		return link.unsaved();
	}

	public static boolean onServer() {
		return link.onServer();
	}

	public static boolean canSaveNow() {
		return link.connected() && (link.state() == CloudLink.State.CONNECTED || link.state() == CloudLink.State.FAILED);
	}

	public static void connect() {
		link.connect();
	}

	public static void disconnect() {
		link.disconnect();
	}

	public static void confirm() {
		link.confirm();
	}

	public static void cancel() {
		link.cancel();
	}

	public static void saveNow() {
		link.saveNow();
	}

	public static void sync() {
		if (link == null) return;
		if (!watchingPause) {
			watchingPause = true;
			watchPause();
		}
		link.auto();
	}

	public static void leave() {
		if (link != null) link.leave();
	}

	//던전에서는 다른 스레드가 멈추기를 기다린 뒤 저장하는 GameScene이 직접 부른다
	private static void watchPause() {
		Gdx.app.addLifecycleListener( new LifecycleListener() {
			@Override
			public void pause() {
				if (!(Game.scene() instanceof GameScene)) leave();
			}

			@Override
			public void resume() {
			}

			@Override
			public void dispose() {
			}
		} );
	}
}
