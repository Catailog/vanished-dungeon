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

package dev.catailog.vanisheddungeon;

import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.ui.Window;

public final class TestMode {

	private TestMode(){}

	private static final String BACKEND_CLASS = "dev.catailog.vanisheddungeon.testtools.TestBackendImpl";

	private static final TestBackend backend = loadBackend();

	private static TestBackend loadBackend(){
		try {
			return (TestBackend) Class.forName( BACKEND_CLASS ).getDeclaredConstructor().newInstance();
		} catch (Throwable e){
			return new TestBackend(){};
		}
	}

	public static final boolean ENABLED = backend.enabled();

	public static boolean forceLevelGenFailure(){ return backend.forceLevelGenFailure(); }
	public static void forceLevelGenFailure( boolean value ){ backend.forceLevelGenFailure( value ); }
	public static boolean grantTestItems(){ return backend.grantTestItems(); }
	public static void grantTestItems( boolean value ){ backend.grantTestItems( value ); }
	public static boolean unlockAllTalents(){ return backend.unlockAllTalents(); }
	public static void unlockAllTalents( boolean value ){ backend.unlockAllTalents( value ); }
	public static boolean invincible(){ return backend.invincible(); }
	public static void invincible( boolean value ){ backend.invincible( value ); }

	public static boolean wndParade(){ return backend.wndParade(); }

	public static int startDepth(){ return backend.startDepth(); }
	public static int startLevel(){ return backend.startLevel(); }

	public static Integer pickedStartDepth(){ return backend.pickedStartDepth(); }
	public static void pickedStartDepth( Integer depth ){ backend.pickedStartDepth( depth ); }
	public static Integer pickedStartLevel(){ return backend.pickedStartLevel(); }
	public static void pickedStartLevel( Integer level ){ backend.pickedStartLevel( level ); }

	public static void grantItems( Hero hero ){ backend.grantItems( hero ); }

	public static Level trainingGroundsLevel(){ return backend.trainingGroundsLevel(); }
	public static boolean isTrainingGrounds( Level level ){ return backend.isTrainingGrounds( level ); }

	public static Level tileGalleryLevel(){ return backend.tileGalleryLevel(); }
	public static boolean isTileGallery( Level level ){ return backend.isTileGallery( level ); }

	public static Level roomGalleryLevel(){ return backend.roomGalleryLevel(); }
	public static boolean isRoomGallery( Level level ){ return backend.isRoomGallery( level ); }

	public static boolean ignoresHeroBaseDefense( Char enemy ){ return backend.ignoresHeroBaseDefense( enemy ); }

	public static Window debugWindow(){ return backend.debugWindow(); }
	public static Window titleDebugWindow(){ return backend.titleDebugWindow(); }
}
