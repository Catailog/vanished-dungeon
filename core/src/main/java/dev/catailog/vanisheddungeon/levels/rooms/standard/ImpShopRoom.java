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

package dev.catailog.vanisheddungeon.levels.rooms.standard;

import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Imp;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.ImpShopkeeper;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.rooms.special.ShopRoom;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import com.watabou.utils.Bundle;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collection;

//shops probably shouldn't extend special room, because of cases like this.
public class ImpShopRoom extends ShopRoom {

	private boolean impSpawned = false;

	//force a certain size here to guarantee enough room for 48 items, and the same center space
	@Override
	public int minWidth() {
		return 9;
	}
	public int minHeight() {
		return 9;
	}
	public int maxWidth() { return 9; }
	public int maxHeight() { return 9; }

	@Override
	public int maxConnections(int direction) {
		return 2;
	}

	@Override
	public void paint(Level level) {
		//this room isn't actually filled in until the city boss is defeated, at the earliest
		//but we want to decide the items as part of levelgen
		if (itemsToSpawn == null) {
			itemsToSpawn = generateItems();
		}
	}

	@Override
	protected void placeShopkeeper(Level level) {

		int pos = level.pointToCell(center());

		for (Point p : getPoints()){
			if (level.map[level.pointToCell(p)] == Terrain.PEDESTAL){
				pos = level.pointToCell(p);
				break;
			}
		}

		Mob shopkeeper = new ImpShopkeeper();
		shopkeeper.pos = pos;
		if (VanishedDungeon.scene() instanceof GameScene) {
			GameScene.add(shopkeeper);
		} else {
			level.mobs.add(shopkeeper);
		}

	}

	//fix for connections not being bundled normally
	@Override
	public Door entrance() {
		return connected.isEmpty() ? new Door((left+right)/2 + 1, bottom-1) : super.entrance();
	}

	//재고가 다 들어갈 때까지 방을 아래로 키우므로 아래에 바닥이 남아 있어야 함
	public void spawnShop(Level level){
		while (spacesNeeded() >= (width()-2)*(height()-2)){
			bottom++;
		}
		impSpawned = true;
		placeShopkeeper(level);
		placeItems(level);
	}

	public boolean putUpForSale(Level level, Item item){
		if (!impSpawned) return false;
		for (Point p : getPoints()){
			if (!inside(p)) continue;
			int cell = level.pointToCell(p);
			if ((level.map[cell] == Terrain.EMPTY_SP || level.map[cell] == Terrain.EMPTY)
					&& level.heaps.get(cell) == null && level.findMob(cell) == null){
				level.drop( item, cell ).type = Heap.Type.FOR_SALE;
				return true;
			}
		}
		return false;
	}

	@Override
	protected void placeItems(Level level) {
		ArrayList<Item> existing = new ArrayList<>();

		//check if there are existing items and remove them
		for (Heap h : level.heaps.valueList()){
			if (inside(level.cellToPoint(h.pos))){
				existing.addAll(h.items);
				level.heaps.remove(h.pos);
				if (h.sprite != null) h.sprite.kill();
			}
		}

		super.placeItems(level);

		//place any existing items below the room
		if (!existing.isEmpty()){
			int pos = level.pointToCell(new Point(left+2, bottom+2));
			for (Item i :existing){
				level.drop(i, pos + Random.Int(5));
			}
		}

	}

	public ArrayList<Item> stock(){
		return new ArrayList<>(itemsToSpawn);
	}

	public void keepStock( ArrayList<Item> stock ){
		itemsToSpawn = stock;
	}

	public boolean shopSpawned(){
		return impSpawned;
	}

	private static final String IMP = "imp_spawned";
	private static final String ITEMS = "items";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(IMP, impSpawned);
		if (itemsToSpawn != null) bundle.put(ITEMS, itemsToSpawn);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		impSpawned = bundle.getBoolean(IMP);
		if (bundle.contains( ITEMS )) {
			itemsToSpawn = new ArrayList<>((Collection<Item>) ((Collection<?>) bundle.getCollection(ITEMS)));
		}
	}

	@Override
	public void onLevelLoad(Level level) {
		super.onLevelLoad(level);

		if (Imp.Quest.opensShop() && !impSpawned){
			spawnShop(level);
		}
	}

	@Override
	public boolean keepsTerrain(){
		return true;
	}

}
