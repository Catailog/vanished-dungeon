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

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.extras.Borders;
import dev.catailog.vanisheddungeon.extras.Extras;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.TitleDungeonMap;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.services.purchases.Purchases;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import dev.catailog.vanisheddungeon.windows.WndWindowBorder;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Random;
//훈장이 여는 꾸미기를 게임이 그리는 그대로 미리 보여 준다.
//던전 연출은 샹들리에가 있는 작은 관저 지도에 연출을 켜서, 창 테두리는 네 테두리로 그린 작은 창으로,
//타이틀 배경은 원정 훈장 아이콘과 같은 던전을 훑어서 보여 준다
public class TokenPreview extends Component {

	//던전 연출 미리보기 지도: 고르기 창의 작은 그림과 같은 3x2칸을 두 배로
	private static final int MAP_W = TitleDungeonMap.THUMB_COLS * DungeonTilemap.SIZE * 2;
	private static final int MAP_H = TitleDungeonMap.THUMB_ROWS * DungeonTilemap.SIZE * 2;
	private static final long THUMB_VARIANCE_SEED = 0;

	private static final int BORDER_H = 20;
	private static final int BORDER_GAP = 3;
	private static final int TITLE_PAN_SPEED = 6;

	private ColorBlock edge;
	private LevelPan pan;
	private NinePatch[] borders;
	private RenderedTextBlock[] borderNames;

	//원정 훈장이 보여 주는 던전은 고른 타이틀 배경, 없으면 하수도다.
	//지원 화면을 열 때마다 짓지 않게 앱이 켜져 있는 동안 지은 지도를 둔다
	private static DungeonArea titleDungeon;
	private static Level titleLevel;
	private static long titleVarianceSeed;

	public TokenPreview( int token ) {
		super();

		if (token == Purchases.TOKEN_BORDERS) {
			borders = new NinePatch[Borders.BORDERS];
			borderNames = new RenderedTextBlock[Borders.BORDERS];
			for (int i = 0; i < Borders.BORDERS; i++) {
				borders[i] = Borders.window( i + 1 );
				add( borders[i] );
				borderNames[i] = PixelScene.renderTextBlock( WndWindowBorder.name( i + 1 ), 6 );
				borderNames[i].align( RenderedTextBlock.CENTER_ALIGN );
				add( borderNames[i] );
			}
			return;
		}

		edge = new ColorBlock( 1, 1, 0xFF000000 );
		add( edge );
		if (token == Purchases.TOKEN_EFFECTS) {
			Level level = TitleDungeonMap.thumbnail( DungeonArea.RESIDENCE.levelClass, DungeonArea.RESIDENCE.depth,
					Terrain.REGION_DECO_ALT );
			pan = new LevelPan( level, DungeonArea.RESIDENCE.depth, THUMB_VARIANCE_SEED, true, 0.5f, 0 );
		} else {
			pan = titlePan( 1f, TITLE_PAN_SPEED );
		}
		if (pan != null) add( pan );
	}

	//지도를 지을 수 없으면 null
	public static LevelPan titlePan( float mapPixelsPerUiPixel, float panSpeed ) {
		DungeonArea dungeon = Extras.chosenTitleDungeon();
		if (dungeon == null) dungeon = DungeonArea.SEWERS;
		if (dungeon != titleDungeon) {
			//꾸미기라 시드 없이 짓는다
			titleDungeon = dungeon;
			titleLevel = TitleDungeonMap.create( dungeon.levelClass, dungeon.depth );
			titleVarianceSeed = Random.Long();
		}
		if (titleLevel == null) return null;
		return new LevelPan( titleLevel, dungeon.depth, titleVarianceSeed, false, mapPixelsPerUiPixel, panSpeed );
	}

	@Override
	protected void layout() {
		if (borders != null) {
			float cellW = (width - (Borders.BORDERS - 1) * BORDER_GAP) / Borders.BORDERS;
			float bottom = y;
			for (int i = 0; i < Borders.BORDERS; i++) {
				float cx = x + i * (cellW + BORDER_GAP);
				borders[i].x = cx;
				borders[i].y = y;
				borders[i].size( cellW, BORDER_H );
				PixelScene.align( borders[i] );
				borderNames[i].maxWidth( (int) cellW + BORDER_GAP );
				borderNames[i].setPos( cx + (cellW - borderNames[i].width()) / 2f, y + BORDER_H + 2 );
				PixelScene.align( borderNames[i] );
				bottom = Math.max( bottom, borderNames[i].bottom() );
			}
			height = bottom - y;
			return;
		}

		float left = x + (width - MAP_W) / 2f;
		edge.size( MAP_W + 2, MAP_H + 2 );
		edge.x = left - 1;
		edge.y = y;
		PixelScene.align( edge );
		if (pan != null) pan.setRect( edge.x + 1, edge.y + 1, MAP_W, MAP_H );
		height = MAP_H + 2;
	}
}
