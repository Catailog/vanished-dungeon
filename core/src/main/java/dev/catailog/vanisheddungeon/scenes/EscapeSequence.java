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

package dev.catailog.vanisheddungeon.scenes;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.effects.EscapeLight;
import dev.catailog.vanisheddungeon.items.Amulet;
import com.watabou.noosa.Game;

import java.io.IOException;

//부적으로 탈출하는 연출의 순서. 던전에서 부적이 떠올라 화면이 어두워지고(EscapeLight), 이번 판이 지나온 던전을
//거슬러 오른 뒤(EscapeClimbScene), 지상에서 해가 뜨고(SurfaceScene), 순위표로 간다(Amulet.escape).
//단계마다 끝나거나 건너뛰면 다음 단계를 부른다
public final class EscapeSequence {

	private EscapeSequence() {
	}

	public static void start() {
		//판은 마지막 단계에서야 기록되므로, 연출 도중 앱이 꺼지면 탈출하기 직전부터 이어 하게 한다
		try {
			Dungeon.saveAll();
		} catch (IOException e) {
			VanishedDungeon.reportException( e );
		}
		EscapeLight.play();
	}

	public static void lightDone() {
		Game.switchScene( EscapeClimbScene.class );
	}

	static void climbDone() {
		Game.switchScene( SurfaceScene.class );
	}

	static void surfaceDone() {
		Amulet.escape();
	}
}
