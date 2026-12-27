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
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Imp;
import dev.catailog.vanisheddungeon.effects.particles.FlowParticle;
import dev.catailog.vanisheddungeon.levels.BreweryLevel;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.levels.rooms.special.SpecialRoom;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.tiles.CustomTilemap;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import dev.catailog.vanisheddungeon.tiles.custom.BurntCarpet;
import dev.catailog.vanisheddungeon.tiles.custom.Carpet;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

public class AmbitiousImpRoom extends SpecialRoom {

	@Override
	public int maxWidth() { return 9; }
	public int minWidth() { return 9; }
	public int maxHeight() { return 9; }
	public int minHeight() { return 9; }

	@Override
	public void paint(Level level) {

		Painter.fill( level, this, Terrain.WALL_DECO );
		Painter.fill( level, this, 1, Terrain.EMPTY );

		Point c = center();

		Painter.set(level, c.x-2, c.y-2, Terrain.REGION_DECO);
		Painter.set(level, c.x+2, c.y-2, Terrain.REGION_DECO);
		Painter.set(level, c.x-2, c.y+2, Terrain.REGION_DECO);
		Painter.set(level, c.x+2, c.y+2, Terrain.REGION_DECO);

		Painter.set(level, c.x-3, c.y-3, Terrain.WALL_DECO);
		Painter.set(level, c.x+3, c.y-3, Terrain.WALL_DECO);
		Painter.set(level, c.x-3, c.y+3, Terrain.WALL_DECO);
		Painter.set(level, c.x+3, c.y+3, Terrain.WALL_DECO);

		Door entrance = entrance();
		Imp npc = new Imp();
		npc.pos = level.pointToCell(c);

		if (entrance.x == left || entrance.x == right){
			npc.pos += Random.IntRange(-1, 1)*level.width();
			npc.pos += entrance.x == left ? -2 : 2;
		} else if (entrance.y == top || entrance.y == bottom){
			npc.pos += Random.IntRange(-1, 1);
			npc.pos += level.width() * (entrance.y == top ? -2 : 2);
		}
		level.mobs.add( npc );

		Painter.drawInside(level, this, entrance, 1, Terrain.EMPTY);
		entrance.set( Door.Type.REGULAR );

		//물약 공방에는 양탄자가 없어, 양탄자 자리에 붉은 타일을 깐다
		if (level instanceof BreweryLevel) {
			Painter.fill( level, left+1, top+3, 7, 3, Terrain.EMPTY_SP);
			Painter.fill( level, left+3, top+1, 3, 7, Terrain.EMPTY_SP);
		} else {
			Painter.fill( level, left+1, top+3, 7, 3, Terrain.CUSTOM_DECO_EMPTY);
			Painter.fill( level, left+3, top+1, 3, 7, Terrain.CUSTOM_DECO_EMPTY);

			Carpet carpet = new BurntCarpet().burnt(c.x - 2, c.y - 2);
			carpet.setRect(left+1, top+3, 7, 3);
			level.customTiles.add(carpet);

			carpet = new BurntCarpet().burnt(c.x - 2, c.y - 2);
			carpet.setRect(left+3, top+1, 3, 7);
			level.customTiles.add(carpet);
		}

		QuestEntrance vis = new QuestEntrance();
		vis.pos(c.x - 2, c.y - 2);
		level.customTiles.add(vis);

		EntranceBarrier vis2 = new EntranceBarrier();
		vis2.pos(c.x - 1, c.y - 1);
		level.customTiles.add(vis2);

		int entrancePos = level.pointToCell(c);

		level.transitions.add(new LevelTransition(level,
				entrancePos,
				LevelTransition.Type.BRANCH_EXIT,
				Dungeon.depth,
				Dungeon.branch + 1,
				LevelTransition.Type.BRANCH_ENTRANCE));
		Painter.set(level, entrancePos, Terrain.EXIT);

	}

	@Override
	public boolean canPlaceCharacter(Point p, Level l) {
		return false;
	}

	@Override
	public boolean canPlaceItem(Point p, Level l) {
		return false;
	}

	@Override
	public boolean canPlaceTrap(Point p) {
		return false;
	}

	@Override
	public boolean canPlaceGrass(Point p) {
		return Point.distance(p, center()) >= 5;
	}

	@Override
	public boolean canPlaceWater(Point p) {
		return Point.distance(p, center()) >= 5;
	}

	//imp_entrance.png: 0-4줄에 금고 입구(0번 칸부터)와 투기장 철창(5번 칸부터), 5-7줄에 금고 결계(0번 칸부터)와 투기장 결계(3번 칸부터)
	private static final int TEX_WIDTH = 256;

	//imp_entrance_falls.png의 물줄기 장면 수
	public static final int HOLE_FALL_FRAMES = 4;

	//구멍 둘레 칸에 물이 들면 구멍 쪽 변에서 물방울이 구멍으로 떨어진다. 입자가 아래로 떨어지므로 구멍이 아래나 옆에 있는 윗줄과 양옆 칸에만 둔다
	public static void addHoleFalls( CustomTilemap hole, Group visuals ) {
		final int edge = 4, size = DungeonTilemap.SIZE;
		int w = Dungeon.level.width();
		int center = hole.tileX + hole.tileW / 2 + (hole.tileY + hole.tileH / 2) * w;
		for (int dy = -1; dy <= 0; dy++) {
			for (int dx = -1; dx <= 1; dx++) {
				if (dx == 0 && dy == 0) continue;
				float x = dx < 0 ? size - edge : 0, y = dy < 0 ? size - edge : 0;
				visuals.add( new FlowParticle.IntoHole( center + dx + dy * w, x, y, dx == 0 ? size : edge, dy == 0 ? size : edge ) );
			}
		}
	}

	//구멍 그림(5x5)이 한 픽셀이라도 있는 칸에는 물이 들지 않는다. 네 귀퉁이만 비어 있다. 투기장 철창 그림은 가운데에서 두 칸 안의 마름모다
	public static boolean holeTakesWater( int tileX, int tileY, int tileW, int tileH ) {
		return (tileX == 0 || tileX == tileW-1) && (tileY == 0 || tileY == tileH-1);
	}

	public static class QuestEntrance extends CustomTilemap {

		{
			texture = Assets.Environment.IMP_ENTRANCE;

			tileW = tileH = 5;
		}

		@Override
		public boolean overCarpets() {
			return true;
		}

		@Override
		protected boolean cutsForWater() {
			return true;
		}

		@Override
		protected Object overWater() {
			return Assets.Environment.IMP_ENTRANCE_FALLS;
		}

		@Override
		public boolean allowWater( int tileX, int tileY ) {
			if (Imp.Quest.colosseum()) return Math.abs( tileX - tileW/2 ) + Math.abs( tileY - tileH/2 ) > 2;
			return holeTakesWater( tileX, tileY, tileW, tileH );
		}

		@Override
		protected int waterFrames() {
			return HOLE_FALL_FRAMES;
		}

		@Override
		public void addVisuals( Group visuals ) {
			addHoleFalls( this, visuals );
		}

		//물이 드는 칸(구멍은 네 귀퉁이, 콜로세움 철창은 마름모 밖)은 그림 픽셀이 없는 칸이다
		@Override
		protected int[] artTiles( Level level ) {
			int[] data = mapSimpleImage( Imp.Quest.colosseum() ? 5 : 0, 0, TEX_WIDTH );
			for (int i = 0; i < data.length; i++) {
				if (allowWater( i % tileW, i / tileW )) data[i] = -1;
			}
			return data;
		}

		@Override
		public String name(int tileX, int tileY) {
			return Messages.get(this, Imp.Quest.colosseum() ? "colosseum_name" : "name");
		}

		@Override
		public String desc(int tileX, int tileY) {
			return Messages.get(this, Imp.Quest.colosseum() ? "colosseum_desc" : "desc");
		}

		@Override
		public Image image(int tileX, int tileY) {
			//no custom image-msg for corner tiles
			if ((tileX == 0 || tileX == tileW-1)
					&& (tileY == 0 || tileY == tileH-1)){
				return null;
			} else {
				return super.image(tileX, tileY);
			}
		}
	}

	public static class EntranceBarrier extends CustomTilemap {
		{
			texture = Assets.Environment.IMP_ENTRANCE;

			tileW = tileH = 3;
		}

		@Override
		public boolean overCarpets() {
			return true;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			v.map(mapSimpleImage(Imp.Quest.colosseum() ? 3 : 0, 5, TEX_WIDTH), 3);
			return v;
		}

		@Override
		protected void updateVisual() {
			vis.alpha(0.3f + 0.3f*(float)Math.sin(Game.timeTotal));
		}

		@Override
		public Image image(int tileX, int tileY) {
			return null;
		}
	}

	@Override
	public boolean keepsTerrain(){
		return true;
	}

}
