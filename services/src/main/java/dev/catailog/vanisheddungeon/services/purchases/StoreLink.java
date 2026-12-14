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

package dev.catailog.vanisheddungeon.services.purchases;

import java.util.ArrayList;

//스토어 연결 하나를 맡는다. 일은 연결된 클라이언트를 받아서 돌고, 연결 전이면 연결될 때까지 기다린다.
//실패하거나 끊긴 클라이언트는 버리고 다음 일이 올 때 새로 연결한다.
//스토어는 끊긴 클라이언트를 알아서 다시 붙이고 연결됐다고 또 알려 오므로, 버린 클라이언트가 보낸 알림은 무시한다.
//알림은 어느 스레드에서든 올 수 있다
public abstract class StoreLink<C> {

	public interface Task<C> {
		void run( C client );
	}

	private C client;
	private boolean connected;
	private final ArrayList<Task<C>> waiting = new ArrayList<>();
	private final ArrayList<Runnable> waitingFailures = new ArrayList<>();

	protected abstract C create();

	//연결을 시작한다. 결과는 ready와 lost로 알린다
	protected abstract void connect( C client );

	protected abstract void close( C client );

	public void run( Task<C> task, Runnable onFail ) {
		C ready = null, created = null;
		synchronized (this) {
			if (connected) {
				ready = client;
			} else {
				waiting.add( task );
				waitingFailures.add( onFail );
				if (client == null) client = created = create();
			}
		}
		if (ready != null) task.run( ready );
		else if (created != null) connect( created );
	}

	//연결돼 있으면 그 클라이언트, 아니면 null
	public synchronized C connected() {
		return connected ? client : null;
	}

	public void ready( C from ) {
		ArrayList<Task<C>> tasks;
		synchronized (this) {
			if (from != client) {
				tasks = null;
			} else {
				connected = true;
				tasks = new ArrayList<>( waiting );
				waiting.clear();
				waitingFailures.clear();
			}
		}
		if (tasks == null) {
			close( from );
			return;
		}
		for (Task<C> task : tasks) task.run( from );
	}

	//연결하지 못했거나 연결이 끊겼다
	public void lost( C from ) {
		ArrayList<Runnable> failures = new ArrayList<>();
		synchronized (this) {
			if (from == client) {
				client = null;
				connected = false;
				failures.addAll( waitingFailures );
				waiting.clear();
				waitingFailures.clear();
			}
		}
		close( from );
		for (Runnable failure : failures) failure.run();
	}
}
