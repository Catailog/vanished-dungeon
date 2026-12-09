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
import dev.catailog.vanisheddungeon.levels.Level;
import com.watabou.noosa.Group;
import com.watabou.noosa.SkinnedBlock;
import com.watabou.noosa.Tilemap;

//물 밑이 비쳐 보이는 층에서 물 칸 밑에 물보다 먼저 그리는 것: 바닥, 바닥 그림의 물 밑 판, 카펫, 잠긴 함정 흔적(밑에서부터).
//지형 층의 바닥 그림을 쓰므로 지형 층을 만든 뒤에 만든다
public class UnderwaterLayer extends Group {

	private final UnderwaterFloorTilemap floor;
	private final Group art, artOverCarpets;
	private final CarpetLayer carpets;
	private final UnderwaterTrapsTilemap traps;

	public UnderwaterLayer() {
		floor = new UnderwaterFloorTilemap();
		add( floor );
		art = new Group();
		add( art );
		carpets = new CarpetLayer( true );
		add( carpets );
		artOverCarpets = new Group();
		add( artOverCarpets );
		traps = new UnderwaterTrapsTilemap();
		add( traps );
	}

	public Tilemap addArt( CustomTilemap visual ) {
		if (!visual.drawsUnderWater()) return null;
		Tilemap sub = visual.createSubmerged();
		if (sub != null) (visual.overCarpets() ? artOverCarpets : art).add( sub );
		return sub;
	}

	public void rebuildCarpets() {
		carpets.rebuild();
	}

	public void remap() {
		floor.map( Dungeon.level.map, Dungeon.level.width() );
		traps.map( Dungeon.level.map, Dungeon.level.width() );
		carpets.rebuild();
	}

	public void updateMap() {
		floor.updateMap();
		carpets.updateMap();
		traps.updateMap();
	}

	public void updateMapCell( int cell ) {
		floor.updateMapCell( cell );
		carpets.updateMapCell( cell );
		traps.updateMapCell( cell );
	}

	//지형 층과 같이 밝기를 바꾸는 것은 바닥과 함정 흔적뿐이다(카펫과 덧그림은 그 위 판도 그대로다)
	public void brightness( float value ) {
		floor.brightness( value );
		traps.brightness( value );
	}

	//물 밑 위를 덮는 비치는 물. 진짜 물을 따로 까는 층(식은 용암)은 진짜 물 층이 덮으므로 null.
	//맨 밑 물처럼 빛을 빼는 셰이더로 그리면 알파가 먹지 않아 물 밑을 다 가린다
	public static SkinnedBlock veil( Level level ) {
		if (level.realWaterTex() != null) return null;
		SkinnedBlock veil = new SkinnedBlock(
				level.width() * DungeonTilemap.SIZE,
				level.height() * DungeonTilemap.SIZE,
				level.waterTex() );
		veil.autoAdjust = true;
		veil.alpha( level.waterOpacity() );
		return veil;
	}
}
