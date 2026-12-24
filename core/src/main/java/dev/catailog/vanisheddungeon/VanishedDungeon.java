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

import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.scenes.TitleScene;
import dev.catailog.vanisheddungeon.utils.CrashLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.FileUtils;
import com.watabou.utils.PlatformSupport;

public class VanishedDungeon extends Game {

	//층 장식과 타일에 남은 턴 표시를 빼고 게임을 이어 하는 중. 타이틀로 나오면 풀린다
	public static boolean plainVisuals = false;

	public VanishedDungeon( PlatformSupport platform ) {
		super( sceneClass == null ? TitleScene.class : sceneClass, platform );

		SaveAliases.register();

	}
	
	private static boolean checkedTempFiles = false;
	private static boolean saveInterrupted = false;

	//저장하다 꺼진 적이 있는지. 한 번 알리면 지운다
	public static boolean takeSaveInterrupted() {
		boolean result = saveInterrupted;
		saveInterrupted = false;
		return result;
	}

	@Override
	public void create() {
		super.create();
		//내려간 사이에 새로 만들어진 게임에는 resume이 오지 않는다
		CrashLog.resumed();

		//되살리기 전에 기록을 읽으면 없는 파일로 여겨 빈 기록을 쓰고, 다음 저장이 되살린 파일을 덮는다
		if (!checkedTempFiles) {
			checkedTempFiles = true;
			saveInterrupted = FileUtils.cleanTempFiles();
		}

		updateSystemUI();
		VDAction.loadBindings();
		
		Music.INSTANCE.enable( VDSettings.music() );
		Music.INSTANCE.volume( VDSettings.musicVol()*VDSettings.musicVol()/100f );
		Sample.INSTANCE.enable( VDSettings.soundFx() );
		Sample.INSTANCE.volume( VDSettings.SFXVol()*VDSettings.SFXVol()/100f );

		Sample.INSTANCE.load( Assets.Sounds.all );
		
	}

	@Override
	public void pause() {
		CrashLog.paused();
		super.pause();
		Legacy.saveIfNeeded();
		Rankings.INSTANCE.saveIfNeeded();
	}

	@Override
	public void resume() {
		super.resume();
		CrashLog.resumed();
	}

	@Override
	protected void logException( Throwable tr ) {
		super.logException( tr );
		CrashLog.note( tr );
	}

	@Override
	public void finish() {
		if (!DeviceCompat.isiOS()) {
			super.finish();
		} else {
			//can't exit on iOS (Apple guidelines), so just go to title screen
			switchScene(TitleScene.class);
		}
	}

	public static void switchNoFade(Class<? extends PixelScene> c){
		switchNoFade(c, null);
	}

	public static void switchNoFade(Class<? extends PixelScene> c, SceneChangeCallback callback) {
		PixelScene.noFade = true;
		switchScene( c, callback );
	}
	
	public static void seamlessResetScene(SceneChangeCallback callback) {
		if (scene() instanceof PixelScene){
			((PixelScene) scene()).saveWindows();
			switchNoFade((Class<? extends PixelScene>) sceneClass, callback );
		} else {
			resetScene();
		}
	}
	
	public static void seamlessResetScene(){
		seamlessResetScene(null);
	}
	
	@Override
	protected void switchScene() {
		super.switchScene();
		if (scene instanceof PixelScene){
			((PixelScene) scene).restoreWindows();
		}
	}
	
	@Override
	protected void closeInheritedScene() {
		keepWindows();
		super.closeInheritedScene();
	}

	private void keepWindows() {
		if (scene instanceof PixelScene) {
			PixelScene.noFade = true;
			((PixelScene) scene).saveWindows();
		}
	}

	@Override
	public void resize( int width, int height ) {
		if (width == 0 || height == 0){
			return;
		}

		if (needsNewScene( width, height )) keepWindows();

		super.resize( width, height );

		updateDisplaySize();

	}
	
	@Override
	public void destroy(){
		super.destroy();
		GameScene.endActorThread();
	}
	
	public void updateDisplaySize(){
		platform.updateDisplaySize();
	}

	public static void updateSystemUI() {
		platform.updateSystemUI();
	}
}