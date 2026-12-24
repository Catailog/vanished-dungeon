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

package dev.catailog.vanisheddungeon.actors.mobs.npcs;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.AscensionChallenge;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.mobs.ArmorCaptain;
import dev.catailog.vanisheddungeon.actors.mobs.Elemental;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.RotHeart;
import dev.catailog.vanisheddungeon.actors.mobs.TomeKeeper;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.quest.CaptainMedal;
import dev.catailog.vanisheddungeon.items.quest.CeremonialCandle;
import dev.catailog.vanisheddungeon.items.quest.CorpseDust;
import dev.catailog.vanisheddungeon.items.quest.Embers;
import dev.catailog.vanisheddungeon.items.quest.ForbiddenLedger;
import dev.catailog.vanisheddungeon.items.quest.WardenKeys;
import dev.catailog.vanisheddungeon.items.trinkets.DoubleSidedAce;
import dev.catailog.vanisheddungeon.items.wands.Wand;
import dev.catailog.vanisheddungeon.journal.Notes;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.RegularLevel;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.rooms.Room;
import dev.catailog.vanisheddungeon.levels.rooms.quest.ForbiddenLibraryRoom;
import dev.catailog.vanisheddungeon.levels.rooms.quest.GuardHallRoom;
import dev.catailog.vanisheddungeon.levels.rooms.quest.MassGraveRoom;
import dev.catailog.vanisheddungeon.levels.rooms.quest.RitualSiteRoom;
import dev.catailog.vanisheddungeon.levels.rooms.quest.RotGardenRoom;
import dev.catailog.vanisheddungeon.levels.rooms.quest.WardenOfficeRoom;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.plants.Rotberry;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.WandmakerSprite;
import dev.catailog.vanisheddungeon.windows.WndQuest;
import dev.catailog.vanisheddungeon.windows.WndWandmaker;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class Wandmaker extends NPC {

	{
		spriteClass = WandmakerSprite.class;

		properties.add(Property.IMMOVABLE);
	}

	@Override
	public boolean holdsGround() {
		return true;
	}

	@Override
	public Notes.Landmark landmark() {
		return Quest.landmark();
	}

	@Override
	protected boolean act() {
		if (Dungeon.hero.buff(AscensionChallenge.class) != null){
			die(null);
			Notes.remove( landmark() );
			return true;
		}
		return super.act();
	}
	
	@Override
	public int defenseSkill( Char enemy ) {
		return INFINITE_EVASION;
	}

	@Override
	public void damage( int dmg, Object src ) {
		//do nothing
	}

	@Override
	public boolean add( Buff buff ) {
		return false;
	}
	
	@Override
	public boolean reset() {
		return true;
	}
	
	protected String greetingKey() {
		return "intro_" + Dungeon.hero.heroClass.name();
	}

	public String farewell() {
		return Messages.get(WndWandmaker.class, "farewell", Messages.titleCase(Dungeon.hero.name()));
	}

	@Override
	public boolean interact(Char c) {
		sprite.turnTo( pos, Dungeon.hero.pos );

		if (c != Dungeon.hero){
			return true;
		}

		if (Quest.given) {
			
			final Item item = Dungeon.hero.belongings.getItem(Quest.itemClass());

			if (item != null) {
				Game.runOnRenderThread(new Callback() {
					@Override
					public void call() {
						GameScene.show( new WndWandmaker( Wandmaker.this, item ) );
					}
				});
			} else {
				String msg = Messages.get(this, Quest.reminderKey(), Messages.titleCase(Dungeon.hero.name()));
				Game.runOnRenderThread(new Callback() {
					@Override
					public void call() {
						GameScene.show(new WndQuest(Wandmaker.this, msg));
					}
				});
			}
			
		} else {

			String msg1 = "";
			String msg2 = "";
			msg1 += Messages.get(this, greetingKey(), Messages.titleCase(Dungeon.hero.name()));
			msg1 += Messages.get(this, "intro_1");

			msg2 += Messages.get(this, "intro_" + Quest.key());
			msg2 += Messages.get(this, "intro_2");
			final String msg1Final = msg1;
			final String msg2Final = msg2;
			
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					GameScene.show(new WndQuest(Wandmaker.this, msg1Final){
						@Override
						public void hide() {
							super.hide();
							GameScene.show(new WndQuest(Wandmaker.this, msg2Final));
						}
					});
				}
			});

			Quest.given = true;
		}

		return true;
	}
	
	public static class Quest {

		public static final int DUST    = 1;
		public static final int EMBER   = 2;
		public static final int BERRY   = 3;
		public static final int KEYS    = 4;
		public static final int CAPTAIN = 5;
		public static final int LEDGER  = 6;

		private static final int TYPES_PER_REGION = 3;

		private static int type;
		
		private static boolean spawned;
		
		private static boolean given;

		private static boolean ledgerBurned;
		
		public static Wand wand1;
		public static Wand wand2;
		
		public static void reset() {
			spawned = false;
			type = 0;
			ledgerBurned = false;

			wand1 = null;
			wand2 = null;
		}
		
		private static final String NODE		= "wandmaker";
		
		private static final String SPAWNED		= "spawned";
		private static final String TYPE		= "type";
		private static final String GIVEN		= "given";
		private static final String LEDGER_BURNED = "ledger_burned";
		private static final String WAND1		= "wand1";
		private static final String WAND2		= "wand2";

		private static final String RITUALPOS	= "ritualpos";
		
		public static void storeInBundle( Bundle bundle ) {
			
			Bundle node = new Bundle();
			
			node.put( SPAWNED, spawned );
			
			if (spawned) {
				
				node.put( TYPE, type );
				
				node.put( GIVEN, given );
				node.put( LEDGER_BURNED, ledgerBurned );
				
				node.put( WAND1, wand1 );
				node.put( WAND2, wand2 );

				if (type == 2){
					node.put( RITUALPOS, CeremonialCandle.ritualPos );
				}

			}
			
			bundle.put( NODE, node );
		}
		
		public static void restoreFromBundle( Bundle bundle ) {

			Bundle node = bundle.getBundle( NODE );
			
			if (!node.isNull() && (spawned = node.getBoolean( SPAWNED ))) {

				type = node.getInt(TYPE);
				
				given = node.getBoolean( GIVEN );
				ledgerBurned = node.getBoolean( LEDGER_BURNED );
				
				wand1 = (Wand)node.get( WAND1 );
				wand2 = (Wand)node.get( WAND2 );

				if (type == 2){
					CeremonialCandle.ritualPos = node.getInt( RITUALPOS );
				}

			} else {
				reset();
			}
		}
		
		private static boolean questRoomSpawned;
		
		public static void spawnWandmaker( Level level, Room room ) {
			if (questRoomSpawned) {
				
				questRoomSpawned = false;
				
				Wandmaker npc = type >= KEYS ? new WardenPortrait() : new Wandmaker();
				boolean validPos;
				//Do not spawn wandmaker on the entrance, in front of a door, or on bad terrain.
				int tries = 0;
				int dist = 2;
				do {
					validPos = true;
					if (tries > 30 && dist > 0){
						tries = 0;
						dist--;
					}
					npc.pos = level.pointToCell(room.random(dist));
					if (npc.pos == level.entrance() || level.solid[npc.pos]){
						validPos = false;
					}
					//입구 방은 그 던전 일반 방이라 문 앞이나 특수 바닥 말고는 설 자리가 없을 수 있다
					boolean anyFloor = dist == 0 && tries > 100;
					for (int i : PathFinder.NEIGHBOURS4){
						if (level.map[npc.pos+i] == Terrain.DOOR && !anyFloor){
							validPos = false;
						}
					}
					if (level.traps.get(npc.pos) != null
							|| !level.passable[npc.pos]
							|| level.map[npc.pos] == Terrain.EMPTY_SP && !anyFloor){
						validPos = false;
					}
					tries++;
				} while (!validPos);
				level.mobs.add( npc );

				spawned = true;

				given = false;
				ArrayList<Item> toUndo = new ArrayList<>();
				DoubleSidedAce.beginExempt();
				try {
					wand1 = (Wand) Generator.random(Generator.Category.WAND);
					wand1.cursed = false;
					wand1.upgrade();

					wand2 = (Wand) Generator.random(Generator.Category.WAND);
					while (wand2.getClass() == wand1.getClass()) {
						toUndo.add(wand2);
						wand2 = (Wand) Generator.random(Generator.Category.WAND);
					}
				} finally {
					DoubleSidedAce.endExempt();
				}
				for (Item i :toUndo){
					Generator.undoDrop(i);
				}
				wand2.cursed = false;
				wand2.upgrade();
				
			}
		}
		
		//다음에 만드는 층에 이 퀘스트가 반드시 나오게 함
		public static void forceNext( int questType ) {
			spawned = false;
			given = false;
			ledgerBurned = false;
			wand1 = null;
			wand2 = null;
			type = questType;
		}

		public static String key() {
			switch (type) {
				case EMBER:   return "ember";
				case BERRY:   return "berry";
				case KEYS:    return "keys";
				case CAPTAIN: return "captain";
				case LEDGER:  return "ledger";
				case DUST: default: return "dust";
			}
		}

		public static void burnLedger() {
			ledgerBurned = true;
		}

		public static String reminderKey() {
			return ledgerBurned ? "reminder_ledger_burned" : "reminder_" + key();
		}

		public static Class<? extends Item> itemClass() {
			switch (type) {
				case EMBER:   return Embers.class;
				case BERRY:   return Rotberry.Seed.class;
				case KEYS:    return WardenKeys.class;
				case CAPTAIN: return CaptainMedal.class;
				case LEDGER:  return ForbiddenLedger.class;
				case DUST: default: return CorpseDust.class;
			}
		}

		public static ArrayList<Room> spawnRoom( ArrayList<Room> rooms, boolean residence ) {
			questRoomSpawned = false;
			if (!spawned && (type != 0 || (Dungeon.depth > 6 && Random.Int( 10 - Dungeon.depth ) == 0))) {

				if (type == 0) type = (residence ? KEYS : DUST) + Random.Int(TYPES_PER_REGION);

				switch (type){
					case DUST: default:
						rooms.add(new MassGraveRoom());
						break;
					case EMBER:
						rooms.add(new RitualSiteRoom());
						break;
					case BERRY:
						rooms.add(new RotGardenRoom());
						break;
					case KEYS:
						rooms.add(new WardenOfficeRoom());
						break;
					case CAPTAIN:
						rooms.add(new GuardHallRoom());
						break;
					case LEDGER:
						rooms.add(new ForbiddenLibraryRoom());
						break;
				}
		
				questRoomSpawned = true;
				
			}
			return rooms;
		}

		//quest is active if:
		public static boolean active(){
			//it is not completed
			if (wand1 == null || wand2 == null
					|| !(Dungeon.level instanceof RegularLevel) || Dungeon.hero == null){
				return false;
			}

			//and...
			if (type == 1){
				//hero is in the mass grave room
				if (((RegularLevel) Dungeon.level).room(Dungeon.hero.pos) instanceof MassGraveRoom) {
					return true;
				}

				//or if they are corpse dust cursed
				for (Buff b : Dungeon.hero.buffs()) {
					if (b instanceof CorpseDust.DustGhostSpawner) {
						return true;
					}
				}

				return false;
			} else if (type == 2){
				//hero has summoned the newborn elemental
				for (Mob m : Dungeon.level.mobs) {
					if (m instanceof Elemental.NewbornFireElemental) {
						return true;
					}
				}

				//or hero is in the ritual room and all 4 candles are with them
				if (((RegularLevel) Dungeon.level).room(Dungeon.hero.pos) instanceof RitualSiteRoom) {
					int candles = 0;
					if (Dungeon.hero.belongings.getItem(CeremonialCandle.class) != null){
						candles += Dungeon.hero.belongings.getItem(CeremonialCandle.class).quantity();
					}

					if (candles >= 4){
						return true;
					}

					for (Heap h : Dungeon.level.heaps.valueList()){
						if (((RegularLevel) Dungeon.level).room(h.pos) instanceof RitualSiteRoom){
							for (Item i : h.items){
								if (i instanceof CeremonialCandle){
									candles += i.quantity();
								}
							}
						}
					}

					if (candles >= 4){
						return true;
					}

				}

				return false;
			} else if (type == KEYS) {
				return Dungeon.hero.buff(WardenKeys.Noise.class) != null;
			} else if (type == CAPTAIN) {
				return ((RegularLevel) Dungeon.level).room(Dungeon.hero.pos) instanceof GuardHallRoom
						&& (levelHas(ArmorCaptain.class) || ArmorCaptain.Pieces.present());
			} else if (type == LEDGER) {
				return ((RegularLevel) Dungeon.level).room(Dungeon.hero.pos) instanceof ForbiddenLibraryRoom
						&& levelHas(TomeKeeper.class);
			} else {
				//hero is in the rot garden room and the rot heart is alive
				if (((RegularLevel) Dungeon.level).room(Dungeon.hero.pos) instanceof RotGardenRoom) {
					for (Mob m : Dungeon.level.mobs) {
						if (m instanceof RotHeart) {
							return true;
						}
					}
				}

				return false;
			}
		}
		
		public static Notes.Landmark landmark() {
			return type >= KEYS ? Notes.Landmark.WARDEN_PORTRAIT : Notes.Landmark.WANDMAKER;
		}

		private static boolean levelHas( Class<? extends Mob> mobClass ) {
			for (Mob m : Dungeon.level.mobs) {
				if (mobClass.isInstance(m)) return true;
			}
			return false;
		}

		public static void complete() {
			wand1 = null;
			wand2 = null;
			
			Notes.remove( landmark() );
			//other quests award score when their boss is defeated
			if (Quest.type == DUST || Quest.type == KEYS) {
				Statistics.questScores[1] += 2000;
			}
		}
	}
}
