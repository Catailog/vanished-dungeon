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
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Blacksmith;
import dev.catailog.vanisheddungeon.levels.CavesLevel;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.QuartzMiningLevel;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.levels.rooms.Room;
import dev.catailog.vanisheddungeon.levels.rooms.secret.SecretRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.CaveRoom;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.tiles.CustomTilemap;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Bundle;
import com.watabou.utils.GameMath;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class MineEntrance extends CaveRoom {

	@Override
	public float[] sizeCatProbs() {
		return new float[]{1, 0, 0};
	}

	@Override
	public int minWidth() {
		return Math.max(super.minWidth(), 7);
	}

	@Override
	public int minHeight() {
		return Math.max(super.minHeight(), 7);
	}

	@Override
	public boolean isEntrance() {
		return true;
	}

	@Override
	public void paint(Level level) {
		super.paint(level);

		int entrance;
		boolean valid;
		do {
			valid = false;
			entrance = level.pointToCell(random(3));
			for (int i : PathFinder.NEIGHBOURS9){
				if (level.map[entrance+i] != Terrain.WALL){
					valid = true;
				}
			}
			if (height() == 7 && width() == 7){
				valid = true;
			}
		} while (level.findMob(entrance) != null || !valid);
		Painter.set( level, entrance, Terrain.ENTRANCE );

		for (int i : PathFinder.NEIGHBOURS8){
			Painter.set( level, entrance+i, Terrain.EMPTY );
		}

		level.customTiles.addAll(exitTiles(new QuestExit(), entrance, level.width()));

		level.transitions.add(new LevelTransition(level,
				entrance,
				LevelTransition.Type.BRANCH_ENTRANCE,
				Dungeon.depth,
				0,
				LevelTransition.Type.BRANCH_EXIT));

		if (Blacksmith.Quest.Type() == Blacksmith.Quest.CRYSTAL){
			for (int i = 0; i < width()*height()/2; i ++){
				Point r = random(1);
				if (level.distance(level.pointToCell(r), entrance) > 1
					&& level.map[level.pointToCell(r)] != Terrain.WALL) {
					Painter.set(level, r, Terrain.MINE_CRYSTAL);
				}
			}
		} else if (Blacksmith.Quest.boulderMine()) {

			//connections to non-secret rooms have a 9/10 chance to become empty, otherwise wall
			for (Room n : connected.keySet()){
				if (!(n instanceof SecretRoom) && connected.get(n).type == Door.Type.REGULAR){
					if (Random.Int(10) == 0){
						connected.get(n).set(Door.Type.EMPTY);
					} else {
						connected.get(n).set(Door.Type.WALL);
					}
					connected.get(n).lockTypeChanges(true);
				}
			}

			ArrayList<Door> doors = new ArrayList<>();
			for (Door d : connected.values()){
				if (d.type == Door.Type.WALL){
					doors.add(d);
				}
			}

			for (Point p : getPoints()){
				int cell = level.pointToCell(p);
				if (level.distance(cell, entrance) > 1 && level.map[cell] == Terrain.EMPTY){
					float dist = 1000;
					for (Door d : doors){
						dist = Math.min(dist, Point.distance(p, d));
					}
					dist = GameMath.gate(1f, dist-0.5f, 5f);
					float val = Random.Float((float) Math.pow(dist, 2));
					if (val <= 0.75f || dist <= 1) {
						Painter.set(level, cell, Terrain.MINE_BOULDER);
					} else if (val <= 5f && dist <= 3){
						Painter.set(level, cell, Terrain.EMPTY_DECO);
					}
				}
			}

		} else if (Blacksmith.Quest.Type() == Blacksmith.Quest.LANTERN) {
			for (int lantern : QuartzMiningLevel.placeLanterns(level, this, 1)){
				((QuartzMiningLevel) level).lightLantern(lantern);
			}
		}
	}

	//광산 출구: 철판(3x3) 가운데의 사다리 칸
	public static class QuestExit extends MineTile {

		{
			tileW = tileH = 1;
		}

		private static final int LADDER = 22;

		//옛 세이브에서 철판까지 한 덧그림(3x3)이던 출구. 불러온 뒤 철판을 따로 깐다
		private boolean withoutPlate = false;

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			v.map(new int[]{LADDER}, 1);
			return v;
		}

		protected ExitPlate plate() {
			return new ExitPlate();
		}

		@Override
		public boolean replacesFixture() {
			return true;
		}

		@Override
		public String name(int tileX, int tileY) {
			return Messages.get(this, "name");
		}

		@Override
		public String desc(int tileX, int tileY) {
			return Messages.get(this, quartz() ? "desc_quartz" : "desc");
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			if (tileW == ExitPlate.SIZE) {
				tileX += 1;
				tileY += 1;
				tileW = tileH = 1;
				withoutPlate = true;
			}
		}
	}

	public static class ExitPlate extends MineTile {

		static final int SIZE = 3;

		{
			tileW = tileH = SIZE;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			v.map(mapSimpleImage(0, 1, TEX_WIDTH), SIZE);
			return v;
		}

		//석영 광산의 철판도 동굴 특수 바닥과 같은 금속판이다
		@Override
		public String name(int tileX, int tileY) {
			return Messages.get(CavesLevel.class, "special_floor_name");
		}

		@Override
		public String desc(int tileX, int tileY) {
			return Messages.get(CavesLevel.class, "special_floor_desc");
		}
	}

	//출구 사다리 밑에 철판을 깐다. 철판이 먼저 들어가야 사다리가 그 위에 그려진다
	public static ArrayList<CustomTilemap> exitTiles( QuestExit ladder, int entrance, int width ) {
		ExitPlate plate = ladder.plate();
		plate.pos(entrance % width - 1, entrance / width - 1);
		ladder.pos(entrance % width, entrance / width);
		ArrayList<CustomTilemap> tiles = new ArrayList<>();
		tiles.add(plate);
		tiles.add(ladder);
		return tiles;
	}

	public static void layOldExitPlates( Level level ) {
		for (int i = 0; i < level.customTiles.size(); i++) {
			CustomTilemap t = level.customTiles.get(i);
			if (t instanceof QuestExit && ((QuestExit) t).withoutPlate) {
				((QuestExit) t).withoutPlate = false;
				ExitPlate plate = ((QuestExit) t).plate();
				plate.pos(t.tileX - 1, t.tileY - 1);
				level.customTiles.add(i, plate);
				i++;
			}
		}
	}

	public abstract static class MineTile extends CustomTilemap {

		static final int TEX_WIDTH = 64;

		protected boolean quartz() {
			return Dungeon.level instanceof QuartzMiningLevel;
		}

		@Override
		protected boolean cutsForWater() {
			return true;
		}

		@Override
		public Tilemap create() {
			texture = quartz() ? Assets.Environment.QUARTZ_QUEST : Assets.Environment.CAVES_QUEST;
			return super.create();
		}

		public void remove() {
			if (vis != null && vis.alive) vis.killAndErase();
		}
	}
}
