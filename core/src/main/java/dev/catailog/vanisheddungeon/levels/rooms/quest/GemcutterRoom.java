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

package dev.catailog.vanisheddungeon.levels.rooms.quest;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Blacksmith;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Gemcutter;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.tiles.CustomTilemap;

public class GemcutterRoom extends BlacksmithRoom {

	@Override
	protected Blacksmith newNpc() {
		return new Gemcutter();
	}

	@Override
	protected void paintBackRow( Level level, boolean entranceOnLeft ) {
		Painter.fill( level, left+2, top+1, width()-4, 1, Terrain.BOOKSHELF );
		int sign = (entranceOnLeft ? left+2 : right-2) + (top+1)*level.width();
		//책장 위에 바로 세우면 밑 바닥이 기록되지 않아 표지판 밑이 판석이 된다
		Painter.set( level, sign, Terrain.EMPTY );
		Painter.set( level, sign, Terrain.REGION_DECO_ALT );
		level.fixVariant( sign, Level.SIGN_PROHIBITION );
	}

	@Override
	protected CustomTilemap newEntranceVisual() {
		return new QuartzQuestEntrance();
	}

	@Override
	protected CustomTilemap newWorkshopVisuals() {
		return new WorkshopVisuals();
	}

	@Override
	protected CustomTilemap newWorkshopOverhang() {
		return new WheelOverhang();
	}

	public static class QuartzQuestEntrance extends QuestEntrance {
		{
			texture = Assets.Environment.QUARTZ_QUEST;
		}
	}

	public static class WorkshopVisuals extends SmithyVisuals {
		{
			texture = Assets.Environment.QUARTZ_QUEST;
		}

		@Override
		protected int interiorTile() {
			return PLATE;
		}
	}

	//철판 3x3 조각의 가운데 칸(테 없는 안쪽 판)
	public static final int PLATE = 9;

	public static class WheelOverhang extends FurnaceOverhang {
		{
			texture = Assets.Environment.QUARTZ_QUEST;
		}
	}
}
