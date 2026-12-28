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

package dev.catailog.vanisheddungeon.actors;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.effects.Chains;
import dev.catailog.vanisheddungeon.effects.Effects;
import dev.catailog.vanisheddungeon.effects.Pushing;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.levels.features.Door;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;

/** 캐릭터를 다른 칸으로 끌어당기는 동작. 어디까지 끌지, 무엇을 치르고 무엇을 거는지는 부르는 쪽이 정함 */
public class Drag {

	public static boolean shown( Char puller, Char dragged ) {
		return puller.sprite != null && puller.sprite.parent != null && dragged.sprite != null
				&& (puller.sprite.visible || dragged.sprite.visible);
	}

	//사슬을 던져 끎. puller와 dragged가 같으면 자기가 사슬을 따라 날아감
	//참이면 사슬이 닿을 때까지 turn의 차례가 끝나지 않고, 닿으면 여기서 turn.next()를 부름
	public static boolean chain( Actor turn, Char puller, Char dragged, int to, Effects.Type type, Callback landed ) {
		if (!shown( puller, dragged )) {
			land( dragged, dragged.pos, to, landed );
			return false;
		}
		new Item().throwSound();
		Sample.INSTANCE.play( Assets.Sounds.CHAINS );
		puller.sprite.parent.add( new Chains( puller.sprite.center(),
				puller == dragged ? DungeonTilemap.raisedTileCenterToWorld( to ) : dragged.sprite.destinationCenter(),
				type, () -> {
			pull( dragged, to, landed );
			turn.next();
		} ) );
		return true;
	}

	//사슬 없이 끌려가는 움직임만
	public static void pull( Char ch, int to, Callback landed ) {
		pull( ch, to, Pushing.DELAY, landed );
	}

	public static void pull( Char ch, int to, float duration, Callback landed ) {
		int from = ch.pos;
		if (ch.sprite == null || ch.sprite.parent == null) {
			land( ch, from, to, landed );
		} else {
			Actor.add( new Pushing( ch, from, to, duration, () -> land( ch, from, to, landed ) ) );
		}
	}

	private static void land( Char ch, int from, int to, Callback landed ) {
		//고정됐거나, 끌려가는 사이에 자리가 바뀌었거나 그 칸이 차면 옮기지 않음. 쓰러졌으면 몸만 옮김
		if (ch.pos == from && !ch.staysPut() && Actor.findChar( to ) == null) {
			Door.vacate( from );
			ch.pos = to;
			//낙사와 함정 연출이 도착한 칸에서 나오도록 occupyCell보다 먼저 그림을 옮김
			if (ch.sprite != null) ch.sprite.place( to );
			if (ch.isAlive()) Dungeon.level.occupyCell( ch );
			if (ch == Dungeon.hero) {
				Dungeon.hero.interrupt();
			} else if (ch.sprite != null) {
				ch.sprite.visible = ch.visibleToHero();
			}
			Dungeon.observe();
			GameScene.updateFog();
		} else if (ch.sprite != null) {
			ch.sprite.place( ch.pos );
		}
		if (landed != null) landed.call();
	}
}
