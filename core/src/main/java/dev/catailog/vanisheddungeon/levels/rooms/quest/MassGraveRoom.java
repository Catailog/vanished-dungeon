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
import dev.catailog.vanisheddungeon.actors.mobs.Skeleton;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.items.Gold;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.potions.PotionOfLiquidFlame;
import dev.catailog.vanisheddungeon.items.quest.CorpseDust;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.levels.rooms.Room;
import dev.catailog.vanisheddungeon.levels.rooms.special.SpecialRoom;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.tiles.CustomTilemap;
import com.watabou.noosa.Image;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Bundle;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;

public class MassGraveRoom extends SpecialRoom {

	private static final long GOLD_SALT = 7211L;

	@Override
	public int minWidth() { return 11; }
	public int maxWidth() { return 11; }
	public int minHeight() { return 10; }
	public int maxHeight() { return 10; }

	public void paint(Level level){

		Door entrance = entrance();
		entrance.set(Door.Type.BARRICADE);
		level.addItemToSpawn(new PotionOfLiquidFlame());

		Painter.fill(level, this, Terrain.WALL);
		Painter.fill(level, this, 1, Terrain.CUSTOM_DECO_EMPTY);

		Painter.fill(level, left+1, top+1, 3, 1, Terrain.WALL);
		Painter.fill(level, left+1, top+2, 2, 1, Terrain.WALL);
		Painter.fill(level, right-3, top+1, 3, 1, Terrain.WALL);
		Painter.fill(level, right-2, top+2, 2, 1, Terrain.WALL);
		Painter.set(level, left+5, top, Terrain.WALL_DECO);

		MassGraveDeco b = new MassGraveDeco();
		b.setRect(left+1, top+1, width()-2, height()-2);
		level.customTiles.add(b);
		MassGraveBones bones = new MassGraveBones();
		bones.setRect(left+1, top+1, width()-2, height()-2);
		bones.scatter(level);
		level.customTiles.add(bones);

		//50% 1 skeleton, 50% 2 skeletons
		for (int i = 0; i <= Random.Int(2); i++){
			Skeleton skele = new Skeleton();

			int pos;
			Point p;
			do {
				p = random(1);
				//pull in range for top two rows
				if (p.y <= top+2) p.x = Random.IntRange(left+4, right-4);
				pos = level.pointToCell(p);
			} while (p.y > top+3 || level.findMob(pos) != null);
			skele.pos = pos;
			level.mobs.add( skele );
		}

		ArrayList<Item> items = new ArrayList<>();
		//100% corpse dust, 2x100% 1 coin, 2x30% gold for the depth, 1x60% random item, 1x30% armor
		items.add(new CorpseDust());
		items.add(new Gold(1));
		items.add(new Gold(1));
		if (Random.Float() <= 0.3f) items.add(gold(0));
		if (Random.Float() <= 0.3f) items.add(gold(1));
		if (Random.Float() <= 0.6f) items.add(Generator.random());
		if (Random.Float() <= 0.3f) items.add(Generator.randomArmor());

		for (Item item : items){
			int pos;
			Point p;
			do {
				p = random(1);
				//pull in range for top two rows
				if (p.y <= top+2) p.x = Random.IntRange(left+4, right-4);
				pos = level.pointToCell(p);
			} while (p.y > top+5 || level.heaps.get(pos) != null);
			Heap h = level.drop(item, pos);
			h.setHauntedIfCursed();
			h.type = Heap.Type.SKELETON;
		}
	}

	//양을 층의 난수에서 뽑으면 뒤에 정하는 것이 모두 밀려 같은 시드의 층이 달라진다
	private static Item gold(int nth) {
		Random.pushGenerator(Dungeon.seedCurDepth() + GOLD_SALT + nth);
			Item gold = new Gold().random();
		Random.popGenerator();
		return gold;
	}

	@Override
	public boolean canConnect(int direction) {
		return super.canConnect(direction) && direction == BOTTOM;
	}

	@Override
	public boolean hasDoorSpot(int direction) {
		return direction == BOTTOM;
	}

	@Override
	public boolean canConnect(Point p) {
		return Math.abs(p.x- center().x) <= 2;
	}

	@Override
	public boolean canConnect(Room r) {
		if (r.isEntrance()){
			return false;
		}

		//must have at least 3 rooms between it and the entrance room
		for (Room r1 : r.connected.keySet()) {
			if (r1.isEntrance()){
				return false;
			}
			for (Room r2 : r1.connected.keySet()) {
				if (r2.isEntrance()){
					return false;
				}
				for (Room r3 : r2.connected.keySet()) {
					if (r3.isEntrance()){
						return false;
					}
				}
			}
		}

		return super.canConnect(r);
	}

	// for pre-v4.0 saves, which still use the old room layout
	public static class Bones extends CustomTilemap {

		private static final int WALL_OVERLAP   = 3;
		private static final int FLOOR          = 7;

		{
			texture = Assets.Environment.PRISON_QUEST;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			int[] data = new int[tileW*tileH];
			for (int i = 0; i < data.length; i++){
				if (i < tileW)  data[i] = WALL_OVERLAP;
				else            data[i] = FLOOR;
			}
			v.map( data, tileW );
			return v;
		}

		@Override
		public Image image(int tileX, int tileY) {
			if (tileY == 0) return null;
			else            return super.image(tileX, tileY);
		}

		@Override
		public String name(int tileX, int tileY) {
			return Messages.get(MassGraveDeco.class, "name");
		}

		@Override
		public String desc(int tileX, int tileY) {
			return Messages.get(MassGraveDeco.class, "desc");
		}
	}

	//방 안쪽 9x8칸의 그을린 자리. 밑이 장식 바닥(CUSTOM_DECO_EMPTY)이라 물과 풀은 그림과 상관없이 어느 칸에도 생기지 않는다
	public static class MassGraveDeco extends CustomTilemap {

		{
			texture = Assets.Environment.MASS_GRAVE;

			tileW = 9;
			tileH = 8;
		}

		private static final int SHEET_WIDTH = 144;

		@Override
		protected int[] artTiles(Level level) {
			return mapSimpleImage( 0, 0, SHEET_WIDTH );
		}

		@Override
		protected boolean cutsForWater() {
			return true;
		}

		//그을음이 있는 칸(#). 나머지는 바닥 그림 그대로다
		private static final String SCORCHED =
				"...##...." +
				"..#####.." +
				".########" +
				".########" +
				".#######." +
				"..#####.." +
				"..###...." +
				".........";

		@Override
		public boolean coversGround(Level level, int tileX, int tileY) {
			return SCORCHED.charAt( tileX + tileY * tileW ) == '#';
		}

		private String text(int tileX, int tileY, String key) {
			return coversGround(Dungeon.level, tileX, tileY) ? Messages.get(this, "scorched_" + key) : null;
		}

		@Override
		public String name(int tileX, int tileY) {
			return text(tileX, tileY, "name");
		}

		@Override
		public boolean namesFloor(int tileX, int tileY) {
			return text(tileX, tileY, "name") != null;
		}

		@Override
		public String desc(int tileX, int tileY) {
			return text(tileX, tileY, "desc");
		}

		//예전 그림은 방 위 벽 줄부터 9x9칸이었다
		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			if (tileH == 9) {
				tileY++;
				tileH = 8;
			}
		}
	}

	//그을린 자리 위에 흩어진 뼈 조각. 칸마다 조각 하나이고, 층을 지을 때 던전 시드로 고른 자리와 조각을 세이브에 남긴다
	public static class MassGraveBones extends CustomTilemap {

		{
			texture = Assets.Environment.MASS_GRAVE;

			tileW = 9;
			tileH = 8;
		}

		private static final int PIECE_FIRST = 72;
		private static final int PIECES = 8;
		private static final int SCATTERED = 14;

		private int[] pieces;

		void scatter(Level level) {
			pieces = new int[tileW*tileH];
			Arrays.fill(pieces, -1);
			ArrayList<Integer> floor = new ArrayList<>();
			for (int i = 0; i < pieces.length; i++) {
				int cell = tileX + i % tileW + (tileY + i / tileW) * level.width();
				if (level.map[cell] == Terrain.CUSTOM_DECO_EMPTY) floor.add(i);
			}
			Random.pushGenerator(Dungeon.seedCurDepth() + tileX + tileY * level.width());
			Random.shuffle(floor);
			for (int k = 0; k < Math.min(SCATTERED, floor.size()); k++) {
				pieces[floor.get(k)] = PIECE_FIRST + Random.Int(PIECES);
			}
			Random.popGenerator();
		}

		@Override
		protected int[] artTiles(Level level) {
			if (pieces == null) {
				int[] none = new int[tileW*tileH];
				Arrays.fill(none, -1);
				return none;
			}
			return pieces.clone();
		}

		@Override
		protected boolean cutsForWater() {
			return true;
		}

		private boolean bone(int tileX, int tileY) {
			return pieces != null && pieces[tileX + tileY*tileW] >= 0;
		}

		@Override
		public String name(int tileX, int tileY) {
			return bone(tileX, tileY) ? Messages.get(MassGraveDeco.class, "name") : null;
		}

		@Override
		public String desc(int tileX, int tileY) {
			return bone(tileX, tileY) ? Messages.get(MassGraveDeco.class, "desc") : null;
		}

		@Override
		public Image image(int tileX, int tileY) {
			return bone(tileX, tileY) ? super.image(tileX, tileY) : null;
		}

		private static final String PIECES_KEY = "pieces";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			if (pieces != null) bundle.put(PIECES_KEY, pieces);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			if (bundle.contains(PIECES_KEY)) pieces = bundle.getIntArray(PIECES_KEY);
		}
	}

	public static class StatueRaised extends CustomTilemap {

		{
			texture = Assets.Environment.PRISON_QUEST;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			int[] data = new int[tileW*tileH];
			Arrays.fill(data,4); //constant for statues in tilesheet
			v.map(data, tileW);
			return v;
		}

		//공동묘지 덧그림과 이 그림이 원작 석상(십자가 묘비)을 그리므로 감옥 석상 장애물 그림은 그리지 않는다
		@Override
		public boolean hidesObstacle(int tileX, int tileY) {
			return true;
		}

		@Override
		public String name(int tileX, int tileY) {
			return Messages.get(this, "name");
		}

		@Override
		public String desc(int tileX, int tileY) {
			return Messages.get(this, "desc");
		}
	}

	@Override
	public boolean keepsTerrain(){
		return true;
	}

}
