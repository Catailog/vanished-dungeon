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

package dev.catailog.vanisheddungeon.tiles;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.blobs.Evaporation;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.SkinnedBlock;

//물 칸이 다른 액체로 보이는 층(용광로의 차가운 용암)에서 진짜 물 칸만 따로 물 그림으로 덮음.
//맵 전체에 깔린 물 위, 지형 타일 아래에 놓여서 지형 타일의 물 칸 구멍으로 보임. 물 밑이 비쳐 보이는 층에서는 물 밑 층 위에 비치게 덮음.
//액터 스레드는 다시 그릴 표시만 하고, 칸 블록은 화면 스레드의 update()에서 만듦
public class RealWaterLayer extends Group {

	private final String texture;
	private final float opacity;
	private volatile boolean dirty = true;
	private float offsetY;

	public RealWaterLayer( String texture, float opacity ) {
		this.texture = texture;
		this.opacity = opacity;
	}

	public void updateMap() {
		dirty = true;
	}

	//맵 전체 물과 같은 무늬가 같은 속도로 흐르게 함
	public void offsetTo( float offsetY ) {
		this.offsetY = offsetY;
	}

	@Override
	public synchronized void update() {
		if (dirty) {
			dirty = false;
			rebuild();
		}
		for (Gizmo g : members) {
			if (g instanceof SkinnedBlock) {
				SkinnedBlock block = (SkinnedBlock) g;
				block.offsetTo( block.x, block.y + offsetY );
			}
		}
		super.update();
	}

	private void rebuild() {
		clear();
		int width = Dungeon.level.width();
		for (int cell = 0; cell < Dungeon.level.length(); cell++) {
			if (Evaporation.isRealWater( cell )) {
				SkinnedBlock block = new SkinnedBlock( DungeonTilemap.SIZE, DungeonTilemap.SIZE, texture );
				block.autoAdjust = true;
				block.alpha( opacity );
				block.x = (cell % width) * DungeonTilemap.SIZE;
				block.y = (cell / width) * DungeonTilemap.SIZE;
				add( block );
			}
		}
	}
}
