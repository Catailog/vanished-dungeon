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

package dev.catailog.vanisheddungeon.seedscan;

import dev.catailog.vanisheddungeon.actors.hero.HeroClass;
import dev.catailog.vanisheddungeon.journal.Journal;
import com.watabou.noosa.Game;

//화면 뒤에서 던전을 지어 보는 일. 하는 동안에는 판의 전역 상태를 빌려 쓰므로 게임 화면이 없을 때 한 번에 하나만 돌리고,
//다른 일을 시작하거나 판을 열거나 이어 하기 전에 stop을 불러야 한다
public abstract class Rehearsal {

	final Descent descent = new Descent();
	volatile boolean stopped;

	private volatile boolean failed;
	private Thread thread;

	Rehearsal( HeroClass hero, int challenges ) {
		descent.hero = hero;
		descent.challenges = challenges;
	}

	//물려받은 쪽의 필드가 다 채워진 뒤에 불러야 한다
	final void start( String name ) {
		thread = new Thread( this::run, name );
		thread.setDaemon( true );
		thread.start();
	}

	private void run() {
		RunState kept = new RunState();
		try {
			build();
		} catch (Throwable e) {
			failed = true;
			Game.reportException( e );
		} finally {
			Journal.endRehearsal();
			kept.restore();
		}
	}

	abstract void build();

	public boolean failed() {
		return failed;
	}

	//짓던 층까지만 짓고 그만둔다. 돌아왔을 때는 판의 상태가 모두 제자리에 있다
	public void stop() {
		stopped = true;
		boolean interrupted = false;
		while (true) {
			try {
				thread.join();
				break;
			} catch (InterruptedException e) {
				interrupted = true;
			}
		}
		if (interrupted) Thread.currentThread().interrupt();
	}
}
