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

package dev.catailog.vanisheddungeon.levels.rooms.quest.vault;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Imp;
import dev.catailog.vanisheddungeon.actors.mobs.quest.vault.VaultBossElemental;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.armor.Armor;
import dev.catailog.vanisheddungeon.items.quest.ImpStatue;
import dev.catailog.vanisheddungeon.items.rings.Ring;
import dev.catailog.vanisheddungeon.items.wands.Wand;
import dev.catailog.vanisheddungeon.items.weapon.melee.MeleeWeapon;
import dev.catailog.vanisheddungeon.items.weapon.missiles.MissileWeapon;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.levels.rooms.Room;
import dev.catailog.vanisheddungeon.levels.rooms.special.SpecialRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.EmptyRoom;
import dev.catailog.vanisheddungeon.messages.Languages;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.ImpSprite;
import dev.catailog.vanisheddungeon.tiles.CustomTilemap;
import dev.catailog.vanisheddungeon.tiles.DungeonTileSheet;
import dev.catailog.vanisheddungeon.tiles.custom.Carpet;
import dev.catailog.vanisheddungeon.utils.GLog;
import dev.catailog.vanisheddungeon.windows.WndTitledMessage;
import com.watabou.noosa.Image;
import com.watabou.noosa.Tilemap;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class VaultFinalRoom extends SpecialRoom {

	@Override
	public int minWidth() {
		return 21;
	}

	@Override
	public int maxWidth() {
		return 21;
	}

	@Override
	public int minHeight() {
		return 21;
	}

	@Override
	public int maxHeight(){
		return 21;
	}

	@Override
	public boolean isExit() {
		return true;
	}

	@Override
	public boolean canConnect(Point p) {
		return (Math.abs(p.x - center().x) <= 5 || Math.abs(p.y - center().y) <= 5);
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

	@Override
	public boolean canPlaceGrass(Point p) {
		return false;
	}

	@Override
	public boolean canPlaceWater(Point p) {
		return false;
	}

	@Override
	public boolean canPlaceItem(Point p, Level l) {
		return false;
	}

	public Point entryDoor;
	public Point lockedDoor;

	@Override
	public void paint(Level level) {
		Painter.fill( level, this, Terrain.WALL );
		Painter.fillEllipse( level, this, 5, Terrain.EMPTY_SP );

		Point c = center();

		MarkerTiles marker = new MarkerTiles();
		marker.pos(c.x-4, c.y-4);
		level.customTiles.add(marker);

		Door entrance = entrance();
		entrance.set( Door.Type.REGULAR );
		Room entry = new EmptyRoom();
		Room treasure = new EmptyRoom();;
		if (entrance.x == left) {
			entry.set(left + 1, top + 5, left + 3, bottom - 5);
			entryDoor = new Point(left+4, c.y);
			treasure.set(right - 3,  top + 3, right - 1, bottom - 3);
			lockedDoor = new Point(right-4, c.y);
		} else if (entrance.x == right){
			treasure.set(left + 1, top + 3, left + 3, bottom - 3);
			lockedDoor = new Point(left+4, c.y);
			entry.set(right - 3,  top + 5, right - 1, bottom - 5);
			entryDoor = new Point(right-4, c.y);
		} else if (entrance.y == top) {
			entry.set(left + 5, top + 1, right-5, top + 3);
			entryDoor = new Point(c.x, top+4);
			treasure.set(left + 3, bottom - 3, right-3, bottom - 1);
			lockedDoor = new Point(c.x, bottom-4);
		} else {
			treasure.set(left + 3, top + 1, right-3, top + 3);
			lockedDoor = new Point(c.x, top+4);
			entry.set(left + 5, bottom - 3, right-5, bottom - 1);
			entryDoor = new Point(c.x, bottom-4);
		}

		Painter.set(level, entryDoor, Terrain.DOOR);
		Painter.set(level, lockedDoor, Terrain.LOCKED_DOOR);
		Painter.fill(level, entry, Terrain.CUSTOM_DECO_EMPTY);

		Carpet carpet = new Carpet();
		carpet.setRect(entry.left, entry.top, entry.width(), entry.height());
		level.customTiles.add(carpet);

		ArrayList<Integer> treasureSpots = new ArrayList<>();

		if (entry.width() > entry.height()){
			Painter.set(level, entry.left+1, entry.top+1, Terrain.REGION_DECO);
			carpet.overrideTile(level, entry.left+1, entry.top+1, Carpet.CITY_PEDESTAL);
			Painter.set(level, entry.left+3, entry.top+1, Terrain.REGION_DECO);
			carpet.overrideTile(level, entry.left+3, entry.top+1, Carpet.CITY_PEDESTAL);
			Painter.set(level, entry.left+7, entry.top+1, Terrain.REGION_DECO);
			carpet.overrideTile(level, entry.left+7, entry.top+1, Carpet.CITY_PEDESTAL);
			Painter.set(level, entry.left+9, entry.top+1, Terrain.REGION_DECO);
			carpet.overrideTile(level, entry.left+9, entry.top+1, Carpet.CITY_PEDESTAL);

			treasureSpots.add(treasure.left+1 + (treasure.top+1)*level.width());
			treasureSpots.add(treasure.left+3 + (treasure.top+1)*level.width());
			treasureSpots.add(treasure.left+5 + (treasure.top+1)*level.width());
			treasureSpots.add(treasure.left+7 + (treasure.top+1)*level.width());
			treasureSpots.add(treasure.left+9 + (treasure.top+1)*level.width());
			treasureSpots.add(treasure.left+11 + (treasure.top+1)*level.width());
			treasureSpots.add(treasure.left+13 + (treasure.top+1)*level.width());
		} else {
			Painter.set(level, entry.left+1, entry.top+1, Terrain.REGION_DECO);
			carpet.overrideTile(level, entry.left+1, entry.top+1, Carpet.CITY_PEDESTAL);
			Painter.set(level, entry.left+1, entry.top+3, Terrain.REGION_DECO);
			carpet.overrideTile(level, entry.left+1, entry.top+3, Carpet.CITY_PEDESTAL);
			Painter.set(level, entry.left+1, entry.top+7, Terrain.REGION_DECO);
			carpet.overrideTile(level, entry.left+1, entry.top+7, Carpet.CITY_PEDESTAL);
			Painter.set(level, entry.left+1, entry.top+9, Terrain.REGION_DECO);
			carpet.overrideTile(level, entry.left+1, entry.top+9, Carpet.CITY_PEDESTAL);

			treasureSpots.add(treasure.left+1 + (treasure.top+1)*level.width());
			treasureSpots.add(treasure.left+1 + (treasure.top+3)*level.width());
			treasureSpots.add(treasure.left+1 + (treasure.top+5)*level.width());
			treasureSpots.add(treasure.left+1 + (treasure.top+7)*level.width());
			treasureSpots.add(treasure.left+1 + (treasure.top+9)*level.width());
			treasureSpots.add(treasure.left+1 + (treasure.top+11)*level.width());
			treasureSpots.add(treasure.left+1 + (treasure.top+13)*level.width());
		}

		Painter.fill(level, treasure, Terrain.EMPTY_SP);

		for (int cell : treasureSpots){
			Painter.set(level, cell, Terrain.PEDESTAL);
		}

		//always place imp statue in the center
		level.drop(new ImpStatue(), treasureSpots.remove(3));

		Random.shuffle(treasureSpots);

		for (Item i : Imp.Quest.rewardOptions){
			level.drop(i, treasureSpots.remove(0));
		}
		Imp.Quest.rewardOptions.clear();

		VaultTreasure vis = new VaultTreasure();
		vis.setRect(treasure.left, treasure.top-1, treasure.width(), treasure.height()+1);
		level.customTiles.add(vis);

		FinalRoomDoor doorVis = new FinalRoomDoor();
		doorVis.pos(entryDoor.x, entryDoor.y);
		level.customTiles.add(doorVis);

		doorVis = new FinalRoomDoor();
		doorVis.pos(lockedDoor.x, lockedDoor.y);
		level.customTiles.add(doorVis);

		FinalRoomDoorOverhang doorOver = new FinalRoomDoorOverhang();
		doorOver.pos(entryDoor.x, entryDoor.y-1);
		level.customWalls.add(doorOver);

		doorOver = new FinalRoomDoorOverhang();
		doorOver.pos(lockedDoor.x, lockedDoor.y-1);
		level.customWalls.add(doorOver);

	}

	private int warnState = 0;
	private boolean lockTriggered = false;

	public void processHeroStep(Hero hero){
		if (!lockTriggered){
			Point heroPos = Dungeon.level.cellToPoint(hero.pos);
			int distance = Math.max(Math.abs(heroPos.x - lockedDoor.x), Math.abs(heroPos.y - lockedDoor.y));
			//clear warned state if hero leaves
			if (distance <= 3){
				int bossPoss = Dungeon.level.pointToCell(center());
				//if something is occupying the space, try to move the boss adjacent cell
				if (Actor.findChar(bossPoss) != null){
					ArrayList<Integer> candidates = new ArrayList<>();
					for (int i : PathFinder.NEIGHBOURS8){
						if (Actor.findChar(bossPoss + i) == null){
							candidates.add(bossPoss + i);
						}
					}

					if (!candidates.isEmpty()){
						bossPoss = Random.element(candidates);
						//if there are no adjacent cells, wait and do nothing
					} else {
						return;
					}
				}

				Level.set(Dungeon.level.pointToCell(entryDoor), Terrain.LOCKED_DOOR);
				GameScene.updateMap(Dungeon.level.pointToCell(entryDoor));
				VaultBossElemental boss = new VaultBossElemental();
				boss.pos = bossPoss;
				GameScene.add(boss, 1);
				//we add a 1 turn delay, but compute FOV to prevent an opening surprise attack
				boss.fieldOfView = new boolean[Dungeon.level.length()];
				Dungeon.level.updateFieldOfView( boss, boss.fieldOfView );
				boss.aggro(Dungeon.hero);
				boss.sprite.turnTo(boss.pos, Dungeon.hero.pos);
				boss.setElementalForm(boss.curForm()); //re-assert default form for particle fx
				Dungeon.level.seal();
				Level.set(Dungeon.level.pointToCell(entryDoor), Terrain.LOCKED_DOOR);
				GameScene.updateMap(Dungeon.level.pointToCell(entryDoor));
				GameScene.updateMap(Dungeon.level.pointToCell(lockedDoor)); //to update custom visual
				lockTriggered = true;
			} else if (distance == 4 && warnState < 2) {
				GLog.n(Messages.get(VaultFinalRoom.class, "final_warning"));
				Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
				hero.interrupt();
				warnState = 2;
			} else if (distance >= 5 && warnState == 2){
				warnState = 1;
			} else if (distance <= 10 && warnState < 1){
				hero.interrupt();
				VanishedDungeon.runOnRenderThread(new Callback() {
					@Override
					public void call() {
						//we check to ensure the hero has at least a T2 each of:
						// melee weapon, thrown weapon, armor, and wand

						boolean[] prepCriteria = new boolean[4];
						for (Item i : Dungeon.hero.belongings){
							//+2 or higher items means they're T2 or T3 vault loot
							if (i.level() >= 2){
								if (i instanceof MeleeWeapon) prepCriteria[0] = true;
								else if (i instanceof MissileWeapon) prepCriteria[1] = true;
								else if (i instanceof Armor) prepCriteria[2] = true;
								else if (i instanceof Wand) prepCriteria[3] = true;
							}
						}

						boolean prepared = true;
						for (Boolean b : prepCriteria){
							prepared = prepared && b;
						}

						if (!Imp.Quest.mirrorUsed){
							prepared = false;
						}

						//if they don't, they are likely unprepared, and get a warning
						if (!prepared) {
							GameScene.show(new WndTitledMessage(new ImpSprite(),
									Messages.titleCase(Messages.get(Imp.class, "name")),
									Messages.get(VaultFinalRoom.class, "imp_warning_unprepared")));
						} else {
							GameScene.show(new WndTitledMessage(new ImpSprite(),
									Messages.titleCase(Messages.get(Imp.class, "name")),
									Messages.get(VaultFinalRoom.class, "imp_warning_prepared")));
						}
					}
				});
				warnState = 1;
			} else if (distance > 12){
				warnState = 0;
			}
		}
	}

	public boolean elementalWasSummoned(){
		return lockTriggered;
	}

	public void unlock(){
		Level.set(Dungeon.level.pointToCell(entryDoor), Terrain.DOOR);
		GameScene.updateMap(Dungeon.level.pointToCell(entryDoor));
		Level.set(Dungeon.level.pointToCell(lockedDoor), Terrain.DOOR);
		GameScene.updateMap(Dungeon.level.pointToCell(lockedDoor));
		for (Heap h : Dungeon.level.heaps.valueList()){
			Item i = h.peek();
			//only final treasure rings don't have level known
			if (i instanceof Ring && !i.levelKnown){
				i.identify(false);
			}
		}
	}

	private static final String ENTRY_DOOR_X = "entry_door_x";
	private static final String ENTRY_DOOR_Y = "entry_door_y";
	private static final String LOCKED_DOOR_X = "locked_door_x";
	private static final String LOCKED_DOOR_Y = "locked_door_y";
	private static final String WARN_STATE = "warn_state";
	private static final String LOCK_TRIGGERED = "lock_triggered";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);

		bundle.put(ENTRY_DOOR_X, entryDoor.x);
		bundle.put(ENTRY_DOOR_Y, entryDoor.y);

		bundle.put(LOCKED_DOOR_X, lockedDoor.x);
		bundle.put(LOCKED_DOOR_Y, lockedDoor.y);

		bundle.put(WARN_STATE, warnState);
		bundle.put(LOCK_TRIGGERED, lockTriggered);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);

		entryDoor = new Point();
		entryDoor.x = bundle.getInt(ENTRY_DOOR_X);
		entryDoor.y = bundle.getInt(ENTRY_DOOR_Y);

		lockedDoor = new Point();
		lockedDoor.x = bundle.getInt(LOCKED_DOOR_X);
		lockedDoor.y = bundle.getInt(LOCKED_DOOR_Y);

		warnState = bundle.getInt(WARN_STATE);
		lockTriggered = bundle.getBoolean(LOCK_TRIGGERED);
	}

	public static class MarkerTiles extends CustomTilemap {

		{
			texture = Assets.Environment.CITY_QUEST;
			tileW = tileH = 9;
		}

		@Override
		protected boolean cutsForWater() {
			return true;
		}

		final int TEX_WIDTH = 256;

		//표식 구역 전체가 표식이라, 그림 픽셀이 없는 귀퉁이까지 풀이 생기지 않는다
		@Override
		protected int[] artTiles( Level level ) {
			return mapSimpleImage( 5, 4, TEX_WIDTH );
		}

		//그림 픽셀이 하나도 없는 칸: 네 귀퉁이 세 칸씩
		private boolean blank( int tileX, int tileY ) {
			int x = Math.min( tileX, tileW-1 - tileX ), y = Math.min( tileY, tileH-1 - tileY );
			return x + y < 2;
		}

		//가장자리의 테라코타 타일과 구리 징도 제단 그림이라 물이 들지 않는다. 물은 그림이 없는 귀퉁이에만 든다
		@Override
		public boolean allowWater( int tileX, int tileY ) {
			return blank( tileX, tileY );
		}

		@Override
		public Image image(int tileX, int tileY) {
			if (blank( tileX, tileY )) return null;
			return super.image(tileX, tileY);
		}

		@Override
		public String name(int tileX, int tileY) {
			return Messages.get(this, "name");
		}

		@Override
		public String desc(int tileX, int tileY) {
			return Messages.get(this, "desc");
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);

			//prior to BETA-4
			if (tileW == 7){
				tileW = tileH = 9;
				tileX -= 1;
				tileY -= 1;
			}

		}
	}

	public static class FinalRoomDoor extends CustomTilemap {

		{
			texture = Assets.Environment.CITY_QUEST;
			tileW = tileH = 1;
		}

		@Override
		protected boolean cutsForWater() {
			return true;
		}

		@Override
		protected int[] artTiles( Level level ) {
			int[] data = new int[1];
			int w = level.width();
			int cell = tileX + tileY*w;

			//Horizontal
			if (level.map[cell+w] != Terrain.WALL){
				if (level.map[cell] == Terrain.OPEN_DOOR || level.map[cell] == Terrain.EMBERS){
					data[0] = 16*9 + 1;
				} else if (level.map[cell] == Terrain.DOOR){
					data[0] = 16*9 + 2;
				} else if (level.map[cell] == Terrain.LOCKED_DOOR){
					data[0] = 16*9 + (level.locked ? 3 : 2);
				}
				if (level.dryTerrain( cell+w ) != Terrain.EMPTY_SP){
					data[0] += 16;
				} else if (level.dryTerrain( cell-w ) != Terrain.EMPTY_SP) {
					data[0] += 32;
				}

			//Vertical
			} else {
				data[0] = 16*12;

				if (level.dryTerrain( cell-1 ) != Terrain.EMPTY_SP){
					data[0] += 1;
				} else if (level.dryTerrain( cell+1 ) != Terrain.EMPTY_SP) {
					data[0] += 2;
				}
			}
			return data;
		}

		@Override
		protected boolean updateCell(int cell, int[] data){
			updateAll(data);
			return true;
		}

		@Override
		protected void updateAll(int[] data) {
			data[0] = artTiles( Dungeon.level )[0];
		}

		@Override
		public Image image(int tileX, int tileY) {
			if (Dungeon.level.map[this.tileX + this.tileY*Dungeon.level.width()] == Terrain.EMBERS){
				return null;
			}
			//always shows the door as facing the hero
			Image img = new Image(texture);
			if (!Dungeon.level.locked){
				img.frame(32, 140, 16, 16);
			} else {
				img.frame(48, 140, 16, 16);
			}
			return img;
		}

		@Override
		public String desc(int tileX, int tileY) {
			if (Messages.lang() == Languages.ENGLISH){
				//TODO, translate this in either v4.1 or v4.0 patches that have other text changes
				if (!Dungeon.level.locked){
					return "This door has symbols on it that seem similar to the marker on this room's floor. Perhaps they're tied together in some way?";
				} else {
					return "The symbols on the door are glowing and emitting the same energy as the greater elemental.\n\nThere's no way you're going to be able to open the door while it courses with the elemental's energy.";
				}
			} else {
				return super.desc(tileX, tileY);
			}
		}
	}

	public static class FinalRoomDoorOverhang extends CustomTilemap {

		{
			texture = Assets.Environment.CITY_QUEST;
			tileW = 1;
			tileH = 2; //always placed 1 tile above door, for vertical overlap
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			int[] data = new int[2];
			updateCell(0, data);
			v.map( data, tileW );
			return v;
		}

		@Override
		protected boolean updateCell(int cell, int[] data){
			updateAll(data);
			return true;
		}

		@Override
		protected void updateAll(int[] data) {
			int w = Dungeon.level.width();
			int cell = tileX + tileY*w + w; //cell of the door

			//Horizontal
			if (Dungeon.level.map[cell+w] != Terrain.WALL){
				data[1] = -1; //no second row for horizontal
				if (Dungeon.level.map[cell] == Terrain.OPEN_DOOR
						|| Dungeon.level.map[cell] == Terrain.EMBERS){
					data[0] = -1;
				} else if (Dungeon.level.map[cell] == Terrain.DOOR){
					data[0] = 16*8 + 2;
				} else if (Dungeon.level.map[cell] == Terrain.LOCKED_DOOR){
					data[0] = 16*8 + (Dungeon.level.locked ? 3 : 2);
				}

			//vertical
			} else {
				if (Dungeon.level.map[cell] == Terrain.OPEN_DOOR
						|| Dungeon.level.map[cell] == Terrain.EMBERS){
					data[0] = -1;
					data[1] = -1;
				} else if (Dungeon.level.map[cell] == Terrain.DOOR){
					data[0] = 16*13;
					data[1] = 16*13+3;
				} else if (Dungeon.level.map[cell] == Terrain.LOCKED_DOOR){
					data[0] = 16*13 + (Dungeon.level.locked ? 2 : 1);
					data[1] = 16*13 + (Dungeon.level.locked ? 7 : 4);
					if (Dungeon.level.map[cell-1] != Terrain.EMPTY_SP){
						data[1] += 1;
					} else if (Dungeon.level.map[cell+1] != Terrain.EMPTY_SP) {
						data[1] += 2;
					}
				}
			}
		}

	}

	//맨 윗줄 벽에 건 깃발과 그 아래 바닥 없이 그린 금화 더미. 금화는 특수 바닥 위에 깐 타일 위 그림이고,
	//받침대는 설치물 층이 그 위에 그린다
	public static class VaultTreasure extends CustomTilemap {

		{
			texture = Assets.Environment.VAULT_TREASURE;
		}

		//벽 옆 금화(오른쪽 벽, 왼쪽 벽), 벽 바로 아래 금화(+1 오른쪽 벽, +2 왼쪽 벽), 금화 더미 변주 셋, 깃발
		private static final int BESIDE_WALL = 0, BELOW_WALL = 2, PILE = 8, BANNER_RIGHT = 5, BANNER_LEFT = 6;

		@Override
		protected boolean cutsForWater() {
			return true;
		}

		@Override
		public boolean coversFixtures() {
			return false;
		}

		@Override
		protected int[] artTiles( Level level ) {
			int[] data = new int[tileW*tileH];
			int w = level.width();
			for (int i = 0; i < data.length; i++){
				data[i] = -1;
				if (i < tileW) {
					if (i == 0)         data[i] = BANNER_LEFT;
					if (i == tileW-1)   data[i] = BANNER_RIGHT;
				} else {
					int cell = tileX + i%tileW + (tileY + i/tileW)*w;
					if (level.map[cell] == Terrain.PEDESTAL){
						continue;
					} else if (level.map[cell-w] == Terrain.WALL || level.map[cell-w] == Terrain.WALL_DECO) {
						data[i] = BELOW_WALL;
						if (level.map[cell+1] == Terrain.WALL){
							data[i] += 1;
						} else if (level.map[cell-1] == Terrain.WALL){
							data[i] += 2;
						}
					} else if (level.map[cell+1] == Terrain.WALL){
						data[i] = BESIDE_WALL;
					} else if (level.map[cell-1] == Terrain.WALL){
						data[i] = BESIDE_WALL + 1;
					} else {
						byte[] variance = DungeonTileSheet.tileVariance;
						data[i] = PILE + (variance != null && cell < variance.length ? variance[cell]/34 : 0);
					}
				}
			}
			return data;
		}

		@Override
		public Image image(int tileX, int tileY) {
			if (tileY < 1){
				return null;
			}
			return super.image(tileX, tileY);
		}

		@Override
		public String desc(int tileX, int tileY) {
			int cell = tileX+this.tileX + (tileY+this.tileY)*Dungeon.level.width();
			if (Dungeon.level.map[cell] != Terrain.PEDESTAL){
				return Messages.get(this, "desc");
			} else {
				return super.desc(tileX, tileY);
			}
		}
	}
}
