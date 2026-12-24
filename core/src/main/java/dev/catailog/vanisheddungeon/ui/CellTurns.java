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

package dev.catailog.vanisheddungeon.ui;

import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.VDSettings;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.MobSprite;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Group;
import com.watabou.utils.PointF;
import com.watabou.utils.SparseArray;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;

//칸에 쓰러진 것(시체, 흩어진 빈 갑옷, 웅크린 수정 수호자)이나 시간이 정해진 몬스터(소환수)가 끝나기까지 남은 턴을
//그 칸 오른쪽 아래에 숫자로 보인다. 몬스터의 숫자는 스프라이트를 따라 움직인다
public class CellTurns extends Group {

	//칸 블롭은 몸 그림이 보이는 칸에서, 몬스터는 제 칸에서 스프라이트가 보일 때 숫자가 뜬다
	public interface Source {
		//그 칸에서 가장 먼저 끝나는 것의 남은 턴. 없으면 0
		int turnsAt( int cell );
	}

	public static void label( BitmapText text, int turns ) {
		text.text( Integer.toString( turns ) );
		text.hardlight( turns <= 1 ? CharSprite.WARNING : CharSprite.DEFAULT );
		text.measure();
	}

	private static class Label extends BitmapText {
		int turns;

		Label() {
			super( PixelScene.pixelFont );
		}
	}

	private final SparseArray<Label> shown = new SparseArray<>();
	private final HashMap<Mob, Label> riding = new HashMap<>();
	private int[] soonest = new int[0];

	private void keep( int cell, int turns ) {
		if (turns > 0 && (soonest[cell] == 0 || turns < soonest[cell])) soonest[cell] = turns;
	}

	private static void show( Label text, int turns ) {
		if (text.turns == turns) return;
		text.turns = turns;
		label( text, turns );
	}

	//칸 오른쪽 아래. 숫자 글꼴은 baseLine 줄까지 그려지므로 그 줄이 칸 아래 끝에서 1픽셀 위에 오게 한다
	public static void place( BitmapText text, int cell, float dx, float dy ) {
		int width = Dungeon.level.width();
		text.x = (cell % width + 1) * DungeonTilemap.SIZE - text.width() - 1 + dx;
		text.y = (cell / width + 1) * DungeonTilemap.SIZE - text.baseLine() - 2 + dy;
	}

	@Override
	public void update() {
		super.update();
		visible = VDSettings.cellTurns() && !VanishedDungeon.plainVisuals;
		if (!visible || Dungeon.level == null) return;

		int length = Dungeon.level.length();
		if (soonest.length != length) soonest = new int[length];
		Arrays.fill( soonest, 0 );
		//층의 몬스터와 블롭 모음은 턴 스레드가 잠금 없이 바꾸므로 잠그고 베껴 주는 액터 목록에서 찾는다
		HashSet<Actor> actors = Actor.all();
		for (Actor actor : actors) {
			if (!(actor instanceof Blob)) continue;
			Blob blob = (Blob) actor;
			if (!(blob instanceof Source) || blob.volume <= 0 || blob.cur == null) continue;
			for (int cell = 0; cell < length; cell++) {
				if (blob.cur[cell] > 0 && MobSprite.bodyVisible( cell )) keep( cell, ((Source) blob).turnsAt( cell ) );
			}
		}

		//한 칸에는 맨 위에 선 것의 숫자 하나만 보인다. 몬스터가 바닥(시체, 가스)보다 위라서 몬스터의 숫자가 보이고 그 칸의 숫자는 감춘다
		HashMap<Mob, Integer> moving = new HashMap<>();
		for (Actor actor : actors) {
			if (!(actor instanceof Mob)) continue;
			Mob mob = (Mob) actor;
			if (!(mob instanceof Source) || mob.sprite == null || !mob.sprite.visible) continue;
			int turns = ((Source) mob).turnsAt( mob.pos );
			if (turns <= 0) continue;
			soonest[mob.pos] = 0;
			moving.put( mob, turns );
		}

		for (Mob mob : riding.keySet().toArray( new Mob[0] )) {
			if (!moving.containsKey( mob )) riding.remove( mob ).killAndErase();
		}
		for (Mob mob : moving.keySet()) {
			Label text = riding.get( mob );
			if (text == null) {
				text = new Label();
				add( text );
				riding.put( mob, text );
			}
			show( text, moving.get( mob ) );
			//걸어가는 동안 스프라이트가 제 칸 자리에서 벗어난 만큼 숫자도 옮긴다
			PointF home = mob.sprite.worldToCamera( mob.pos );
			place( text, mob.pos, mob.sprite.x - home.x, mob.sprite.y - home.y );
		}

		for (int cell : shown.keyArray()) {
			if (soonest[cell] == 0) shown.remove( cell ).killAndErase();
		}

		for (int cell = 0; cell < length; cell++) {
			if (soonest[cell] == 0) continue;
			Label text = shown.get( cell );
			if (text == null) {
				text = new Label();
				add( text );
				shown.put( cell, text );
			} else if (text.turns == soonest[cell]) {
				continue;
			}
			show( text, soonest[cell] );
			place( text, cell, 0, 0 );
		}
	}
}
