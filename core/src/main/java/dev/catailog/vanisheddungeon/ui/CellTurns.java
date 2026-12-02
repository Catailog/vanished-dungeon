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
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.MobSprite;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Group;
import com.watabou.utils.SparseArray;

import java.util.Arrays;

//칸에 쓰러진 것(시체, 흩어진 빈 갑옷, 웅크린 수정 수호자)이 끝나기까지 남은 턴을 그 칸 오른쪽 아래에 숫자로 보인다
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
	private int[] soonest = new int[0];

	private void keep( int cell, int turns ) {
		if (turns > 0 && (soonest[cell] == 0 || turns < soonest[cell])) soonest[cell] = turns;
	}

	@Override
	public void update() {
		super.update();
		visible = VDSettings.cellTurns() && !VanishedDungeon.plainVisuals;
		if (!visible || Dungeon.level == null) return;

		int length = Dungeon.level.length();
		if (soonest.length != length) soonest = new int[length];
		Arrays.fill( soonest, 0 );
		for (Blob blob : Dungeon.level.blobs.values().toArray( new Blob[0] )) {
			if (!(blob instanceof Source) || blob.volume <= 0 || blob.cur == null) continue;
			for (int cell = 0; cell < length; cell++) {
				if (blob.cur[cell] > 0 && MobSprite.bodyVisible( cell )) keep( cell, ((Source) blob).turnsAt( cell ) );
			}
		}
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
			if (mob instanceof Source && mob.sprite != null && mob.sprite.visible) keep( mob.pos, ((Source) mob).turnsAt( mob.pos ) );
		}

		for (int cell : shown.keyArray()) {
			if (soonest[cell] == 0) shown.remove( cell ).killAndErase();
		}

		int width = Dungeon.level.width();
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
			text.turns = soonest[cell];
			label( text, text.turns );
			text.x = (cell % width + 1) * DungeonTilemap.SIZE - text.width() - 1;
			//숫자 글꼴은 baseLine 줄까지 그려지므로 그 줄이 칸 아래 끝에서 1픽셀 위에 오게 한다
			text.y = (cell / width + 1) * DungeonTilemap.SIZE - text.baseLine() - 2;
		}
	}
}
