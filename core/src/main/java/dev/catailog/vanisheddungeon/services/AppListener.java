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

package dev.catailog.vanisheddungeon.services;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.LifecycleListener;

import java.lang.ref.WeakReference;

//켜 있는 게임이 화면에서 내려가고 돌아오는 것을 지켜본다.
//안드로이드에서는 게임을 꺼도 프로세스와 정적 변수가 남을 수 있다. 다시 켜면 Gdx.app이 바뀌어, 전에 붙인 것은 더 불리지 않는다
public abstract class AppListener implements LifecycleListener {

	//꺼진 화면을 메모리에 붙잡아 두지 않게 약하게 가리킨다
	private WeakReference<Application> watched = new WeakReference<>( null );

	//아직 지켜보지 않던 게임이면 붙이고 true
	public boolean watch() {
		if (watched.get() == Gdx.app) return false;
		watched = new WeakReference<>( Gdx.app );
		Gdx.app.addLifecycleListener( this );
		return true;
	}

	@Override
	public void pause() {
	}

	@Override
	public void resume() {
	}

	@Override
	public void dispose() {
	}
}
