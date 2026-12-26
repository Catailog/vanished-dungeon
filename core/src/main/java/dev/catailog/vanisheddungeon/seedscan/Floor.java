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

package dev.catailog.vanisheddungeon.seedscan;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.actors.blobs.SacrificialFire;
import dev.catailog.vanisheddungeon.actors.blobs.WaterOfAwareness;
import dev.catailog.vanisheddungeon.actors.blobs.WaterOfHealth;
import dev.catailog.vanisheddungeon.actors.mobs.Antlion;
import dev.catailog.vanisheddungeon.actors.mobs.ArmoredStatue;
import dev.catailog.vanisheddungeon.actors.mobs.CoreFlame;
import dev.catailog.vanisheddungeon.actors.mobs.CrystalGuardian;
import dev.catailog.vanisheddungeon.actors.mobs.CrystalMimic;
import dev.catailog.vanisheddungeon.actors.mobs.DM300;
import dev.catailog.vanisheddungeon.actors.mobs.DevouredKing;
import dev.catailog.vanisheddungeon.actors.mobs.DwarfKing;
import dev.catailog.vanisheddungeon.actors.mobs.EbonyMimic;
import dev.catailog.vanisheddungeon.actors.mobs.FetidRat;
import dev.catailog.vanisheddungeon.actors.mobs.GeodeGiant;
import dev.catailog.vanisheddungeon.actors.mobs.GnollGeomancer;
import dev.catailog.vanisheddungeon.actors.mobs.GnollTrickster;
import dev.catailog.vanisheddungeon.actors.mobs.GoldenMimic;
import dev.catailog.vanisheddungeon.actors.mobs.Goo;
import dev.catailog.vanisheddungeon.actors.mobs.GreatCrab;
import dev.catailog.vanisheddungeon.actors.mobs.HornChief;
import dev.catailog.vanisheddungeon.actors.mobs.Mimic;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.Shinobi;
import dev.catailog.vanisheddungeon.actors.mobs.Statue;
import dev.catailog.vanisheddungeon.actors.mobs.Tengu;
import dev.catailog.vanisheddungeon.actors.mobs.YogDzewa;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Blacksmith;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Ghost;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Imp;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Wandmaker;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.armor.Armor;
import dev.catailog.vanisheddungeon.items.trinkets.TrinketCatalyst;
import dev.catailog.vanisheddungeon.items.weapon.Weapon;
import dev.catailog.vanisheddungeon.journal.Notes;
import dev.catailog.vanisheddungeon.levels.AntlionBossLevel;
import dev.catailog.vanisheddungeon.levels.CavesBossLevel;
import dev.catailog.vanisheddungeon.levels.CityBossLevel;
import dev.catailog.vanisheddungeon.levels.ColosseumLevel;
import dev.catailog.vanisheddungeon.levels.CoreFlameBossLevel;
import dev.catailog.vanisheddungeon.levels.DevouredKingLevel;
import dev.catailog.vanisheddungeon.levels.ElementalBossLevel;
import dev.catailog.vanisheddungeon.levels.HallsBossLevel;
import dev.catailog.vanisheddungeon.levels.ImpShopLevel;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.PrisonBossLevel;
import dev.catailog.vanisheddungeon.levels.RegularLevel;
import dev.catailog.vanisheddungeon.levels.SewerBossLevel;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.rooms.Room;
import dev.catailog.vanisheddungeon.levels.rooms.secret.RatKingRoom;
import dev.catailog.vanisheddungeon.levels.rooms.secret.SecretRoom;
import dev.catailog.vanisheddungeon.levels.rooms.special.CrystalVaultRoom;
import dev.catailog.vanisheddungeon.levels.rooms.special.DemonSpawnerRoom;
import dev.catailog.vanisheddungeon.levels.rooms.special.MagicWellRoom;
import dev.catailog.vanisheddungeon.levels.rooms.special.ShopRoom;
import dev.catailog.vanisheddungeon.levels.rooms.special.SpecialRoom;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.DungeonArea;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.CRC32;

//게임이 막 지은 층에서 읽어 낸 것
public final class Floor {

	private static final Map<Class<? extends Level>, Class<? extends Mob>> BOSSES = new LinkedHashMap<>();
	static {
		BOSSES.put( SewerBossLevel.class, Goo.class );
		BOSSES.put( PrisonBossLevel.class, Tengu.class );
		BOSSES.put( ElementalBossLevel.class, Shinobi.class );
		BOSSES.put( CavesBossLevel.class, DM300.class );
		BOSSES.put( AntlionBossLevel.class, Antlion.class );
		BOSSES.put( CityBossLevel.class, DwarfKing.class );
		BOSSES.put( CoreFlameBossLevel.class, CoreFlame.class );
		BOSSES.put( HallsBossLevel.class, YogDzewa.class );
		BOSSES.put( DevouredKingLevel.class, DevouredKing.class );
	}

	public final int depth;
	public final String level;
	public final Level.Feeling feeling;
	public final String area;
	public final String boss;
	public final List<String> rooms = new ArrayList<>();
	public final List<Found> found = new ArrayList<>();
	public final String size;
	public final long mapPrint;

	//의뢰인과 의뢰. 의뢰인이 없으면 둘 다 null
	public String questGiver;
	public String quest;

	Floor( Level built ) {
		depth = Dungeon.depth;
		level = built.getClass().getSimpleName();
		feeling = built.feeling;
		area = area( built );
		boss = BOSSES.containsKey( built.getClass() ) ? Messages.get( BOSSES.get( built.getClass() ), "name" ) : null;
		size = built.width() + "x" + built.height();
		CRC32 print = new CRC32();
		for (int tile : built.map) print.update( tile );
		mapPrint = print.getValue();

		readRooms( built );
		readHeaps( built );
		readMobs( built );
		SacrificialFire fire = (SacrificialFire) built.blobs.get( SacrificialFire.class );
		if (fire != null && fire.prize() != null) {
			Found prize = new Found( depth, Found.Place.SACRIFICE, -1, fire.prize() );
			for (int cell = 0; cell < fire.cur.length; cell++) if (fire.cur[cell] > 0) prize.spot = cell;
			found.add( prize );
		}
		if (built instanceof ImpShopLevel) {
			for (Item item : ((ImpShopLevel) built).impShop().stock()) found.add( new Found( depth, Found.Place.IMP_SHOP, -1, item ) );
		}
		for (Found one : found) {
			one.area = area;
			if (one.spot >= 0) readSurroundings( built, one );
			for (Found other : found) if (other != one && one.onlyOneOf != null && one.onlyOneOf.equals( other.onlyOneOf )) one.contested = true;
		}
	}

	private static String area( Level built ) {
		DungeonArea own = DungeonArea.of( built );
		if (own != null) return own.title();
		boolean furnace = Dungeon.depth > 24 && Dungeon.twentiethBoss != null && Dungeon.twentiethBoss.isAlternateBoss();
		return (furnace ? DungeonArea.FORGE : DungeonArea.at( Dungeon.depth )).title();
	}

	private void readRooms( Level built ) {
		if (!(built instanceof RegularLevel)) return;
		for (Room room : ((RegularLevel) built).rooms()) {
			String name = roomName( room, built );
			if (name != null) rooms.add( name );
		}
		rooms.sort( null );
	}

	//의뢰인의 방과 의뢰로 생긴 방은 퀘스트 줄에서 알려 준다
	private static String roomName( Room room, Level built ) {
		if (!(room instanceof SpecialRoom) || room.getClass().getPackage().getName().endsWith( ".quest" )) return null;
		if (room instanceof ShopRoom) return Messages.get( Notes.Landmark.SHOP, "shop" );
		if (room instanceof RatKingRoom) return Messages.get( Notes.Landmark.RAT_KING, "rat_king" );
		if (room instanceof DemonSpawnerRoom) return Messages.get( Notes.Landmark.DEMON_SPAWNER, "demon_spawner" );
		if (room instanceof MagicWellRoom) {
			Class<? extends Blob> water = built.blobs.containsKey( WaterOfHealth.class ) ? WaterOfHealth.class : WaterOfAwareness.class;
			return Messages.get( Notes.Landmark.class, water == WaterOfHealth.class ? "well_of_health" : "well_of_awareness" );
		}
		return Messages.get( Floor.class, "room." + room.getClass().getSimpleName() );
	}

	private static void readSurroundings( Level built, Found one ) {
		one.tilesTex = built.tilesTex();
		Room room = built instanceof RegularLevel ? ((RegularLevel) built).room( one.spot ) : null;
		if (room == null) return;
		one.room = roomName( room, built );
		Room.Door entrance = room instanceof SpecialRoom ? ((SpecialRoom) room).entrance() : null;
		if (entrance == null) return;
		switch (entrance.type) {
			case LOCKED:    one.doors.add( Found.Door.LOCKED ); break;
			case CRYSTAL:   one.doors.add( Found.Door.CRYSTAL ); break;
			case BARRICADE: one.doors.add( Found.Door.BARRICADE ); break;
			case HIDDEN:    one.doors.add( Found.Door.HIDDEN ); break;
			default:
		}
		if (behindCrystalDoor( built, room, built.pointToCell( entrance ), one.spot )) one.doors.add( Found.Door.CRYSTAL );
	}

	//방 안을 다시 수정 문으로 나눈 방이 있다
	private static boolean behindCrystalDoor( Level built, Room room, int entrance, int goal ) {
		List<Integer> reached = new ArrayList<>();
		reached.add( entrance );
		boolean crystal = false;
		for (int i = 0; i < reached.size(); i++) {
			for (int step : new int[]{ -1, 1, -built.width(), built.width() }) {
				int cell = reached.get( i ) + step;
				if (cell == goal) return false;
				if (cell < 0 || cell >= built.length() || !room.inside( built.cellToPoint( cell ) ) || reached.contains( cell )) continue;
				int tile = built.map[cell];
				if (tile == Terrain.CRYSTAL_DOOR) crystal = true;
				else if ((Terrain.flags[tile] & Terrain.SOLID) == 0 || tile == Terrain.DOOR) reached.add( cell );
			}
		}
		return crystal;
	}

	private void readHeaps( Level built ) {
		List<Heap> heaps = new ArrayList<>( built.heaps.valueList() );
		heaps.sort( Comparator.comparingInt( heap -> heap.pos ) );
		for (Heap heap : heaps) {
			Found.Place place = heap.type == Heap.Type.FOR_SALE ? Found.Place.SHOP : Found.Place.valueOf( heap.type.name() );
			for (Item item : heap.items) {
				Found one = new Found( depth, place, heap.pos, item );
				one.hidden = heap.hidden;
				one.onlyOneOf = sharedKey( built, heap.pos );
				found.add( one );
				if (item instanceof TrinketCatalyst) readTrinkets( heap.pos );
			}
		}
	}

	private void readTrinkets( int cell ) {
		for (Item trinket : TrinketCatalyst.foreseen()) {
			Found one = new Found( depth, Found.Place.CATALYST, cell, trinket );
			one.onlyOneOf = "trinket";
			found.add( one );
		}
	}

	//수정 상자 방에는 열쇠가 하나뿐이다
	private static String sharedKey( Level built, int cell ) {
		if (!(built instanceof RegularLevel)) return null;
		Room room = ((RegularLevel) built).room( cell );
		return room instanceof CrystalVaultRoom ? Dungeon.depth + " vault " + room.left + "," + room.top : null;
	}

	private void readMobs( Level built ) {
		List<Mob> mobs = new ArrayList<>( built.mobs );
		mobs.sort( Comparator.comparingInt( mob -> mob.pos ) );
		for (Mob mob : mobs) {
			if (mob instanceof Mimic) readMimic( built, (Mimic) mob );
			else if (mob instanceof ArmoredStatue) {
				found.add( new Found( depth, Found.Place.ARMORED_STATUE, mob.pos, ((ArmoredStatue) mob).weapon() ) );
				found.add( new Found( depth, Found.Place.ARMORED_STATUE, mob.pos, ((ArmoredStatue) mob).armor() ) );
			} else if (mob instanceof Statue) {
				found.add( new Found( depth, Found.Place.STATUE, mob.pos, ((Statue) mob).weapon() ) );
			} else if (mob instanceof Ghost) {
				Class<? extends Mob> target = depth == 2 ? FetidRat.class : depth == 3 ? GnollTrickster.class : GreatCrab.class;
				quest( mob, Messages.get( target, "name" ) );
				reward( mob, Ghost.Quest.weapon, Ghost.Quest.enchant, Ghost.Quest.glyph );
				reward( mob, Ghost.Quest.armor, Ghost.Quest.enchant, Ghost.Quest.glyph );
			} else if (mob instanceof Wandmaker) {
				quest( mob, Messages.get( Wandmaker.Quest.itemClass(), "name" ) );
				reward( mob, Wandmaker.Quest.wand1, null, null );
				reward( mob, Wandmaker.Quest.wand2, null, null );
			} else if (mob instanceof Blacksmith) {
				quest( mob, Messages.get( mineGuard(), "name" ) );
				for (Item item : Blacksmith.Quest.smithRewards) {
					reward( mob, item, Blacksmith.Quest.smithEnchant, Blacksmith.Quest.smithGlyph );
				}
			} else if (mob instanceof Imp) {
				boolean colosseum = Imp.Quest.colosseum();
				quest( mob, Messages.get( Floor.class, colosseum ? "colosseum" : "vault" ) );
				if (colosseum) quest += ": " + Messages.get( Floor.class, "treasure" );
				for (Item item : colosseum ? colosseumTreasure() : Imp.Quest.rewardOptions) reward( mob, item );
			}
		}
	}

	private void readMimic( Level built, Mimic mimic ) {
		if (mimic.items == null) return;
		Found.Place place = mimic instanceof CrystalMimic ? Found.Place.CRYSTAL_MIMIC
				: mimic instanceof EbonyMimic ? Found.Place.EBONY_MIMIC
				: mimic instanceof GoldenMimic ? Found.Place.GOLDEN_MIMIC : Found.Place.MIMIC;
		for (Item item : mimic.items) found.add( new Found( depth, place, mimic.pos, item ) );
	}

	private void quest( Mob giver, String what ) {
		questGiver = giver.name();
		quest = questGiver + " (" + what + ")";
	}

	private void reward( Mob giver, Item item ) {
		reward( giver, item, item instanceof Weapon ? ((Weapon) item).enchantment : null, item instanceof Armor ? ((Armor) item).glyph : null );
	}

	private void reward( Mob giver, Item item, Weapon.Enchantment enchantment, Armor.Glyph glyph ) {
		Found one = new Found( depth, Found.Place.QUEST, -1, item, enchantment, glyph );
		one.onlyOneOf = "quest " + giver.getClass().getSimpleName();
		one.spot = giver.pos;
		found.add( one );
	}

	private static Class<? extends Mob> mineGuard() {
		switch (Blacksmith.Quest.Type()) {
			case Blacksmith.Quest.GNOLL:   return GnollGeomancer.class;
			case Blacksmith.Quest.LANTERN: return GeodeGiant.class;
			case Blacksmith.Quest.RAIL:    return HornChief.class;
			default:                       return CrystalGuardian.class;
		}
	}

	//투기장을 미리 지어 보되, 다음 층이 달라지지 않게 뽑기 덱과 지금 층을 되돌린다
	private static List<Item> colosseumTreasure() {
		Bundle decks = new Bundle();
		Generator.storeInBundle( decks );
		Level here = Dungeon.level;
		Dungeon.branch = ColosseumLevel.BRANCH;
		try {
			return ((ColosseumLevel) Dungeon.newLevel()).treasure( 0 );
		} finally {
			Dungeon.branch = 0;
			Dungeon.level = here;
			Generator.restoreFromBundle( decks );
		}
	}
}
