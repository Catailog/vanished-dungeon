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
import dev.catailog.vanisheddungeon.actors.mobs.Pangaion;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.armor.Armor;
import dev.catailog.vanisheddungeon.items.quest.DarkGold;
import dev.catailog.vanisheddungeon.items.quest.Pickaxe;
import dev.catailog.vanisheddungeon.items.quest.QuartzOre;
import dev.catailog.vanisheddungeon.items.trinkets.DoubleSidedAce;
import dev.catailog.vanisheddungeon.items.trinkets.ParchmentScrap;
import dev.catailog.vanisheddungeon.items.weapon.Weapon;
import dev.catailog.vanisheddungeon.journal.Notes;
import dev.catailog.vanisheddungeon.levels.rooms.Room;
import dev.catailog.vanisheddungeon.levels.rooms.quest.BlacksmithRoom;
import dev.catailog.vanisheddungeon.levels.rooms.quest.GemcutterRoom;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.BlacksmithSprite;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.GemcutterSprite;
import dev.catailog.vanisheddungeon.ui.Window;
import dev.catailog.vanisheddungeon.utils.GLog;
import dev.catailog.vanisheddungeon.windows.WndBlacksmith;
import dev.catailog.vanisheddungeon.windows.WndQuest;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collection;

public class Blacksmith extends NPC {
	
	{
		spriteClass = BlacksmithSprite.class;

		properties.add(Property.IMMOVABLE);
	}

	@Override
	public Notes.Landmark landmark() {
		return (!Quest.completed() || Quest.rewardsAvailable()) ? Quest.landmark() : null;
	}

	@Override
	protected boolean act() {
		if (Dungeon.hero.buff(AscensionChallenge.class) != null && Pangaion.faithfulPickaxe(Dungeon.hero) == null){
			die(null);
			Notes.remove( landmark() );
			return true;
		} else if (!Quest.rewardsAvailable() && Quest.completed()){
			Notes.remove( landmark() );
		}
		return super.act();
	}
	
	@Override
	public boolean interact(Char c) {
		
		sprite.turnTo( pos, c.pos );

		if (c != Dungeon.hero){
			return true;
		}
		
		if (!Quest.given) {

			String msg1 = "";
			String msg2 = "";

			switch (Dungeon.hero.heroClass){
				case WARRIOR:   msg1 += Messages.get(Blacksmith.this, "intro_quest_warrior"); break;
				case MAGE:      msg1 += Messages.get(Blacksmith.this, "intro_quest_mage"); break;
				case ROGUE:     msg1 += Messages.get(Blacksmith.this, "intro_quest_rogue"); break;
				case HUNTRESS:  msg1 += Messages.get(Blacksmith.this, "intro_quest_huntress"); break;
				case DUELIST:   msg1 += Messages.get(Blacksmith.this, "intro_quest_duelist"); break;
				case CLERIC:    msg1 += Messages.get(Blacksmith.this, "intro_quest_cleric"); break;
			}

			msg1 += "\n\n" + Messages.get(Blacksmith.this, "intro_quest_start");

			msg2 += Messages.get(Blacksmith.this, "intro_quest_" + Quest.typeKey());

			final String msg1Final = msg1;
			final String msg2Final = msg2;
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					GameScene.show(new WndQuest(Blacksmith.this, msg1Final) {
						@Override
						public void hide() {
							super.hide();

							Quest.given = true;
							Quest.completed = false;
							Item pick = Quest.pickaxe != null ? Quest.pickaxe : new Pickaxe();
							if (pick.doPickUp( Dungeon.hero )) {
								GLog.i( Messages.capitalize(Messages.get(Dungeon.hero, "you_now_have", pick.name()) ));
							} else {
								Dungeon.level.drop( pick, Dungeon.hero.pos ).sprite.drop();
							}
							Quest.pickaxe = null;

							if (msg2Final != ""){
								GameScene.show(new WndQuest(Blacksmith.this, msg2Final));
							}

						}
					} );
				}
			});
			
		} else if (Pangaion.faithfulPickaxe(Dungeon.hero) != null) {

			Pangaion.tradeForThracian(Dungeon.hero);
			tell( Messages.get(this, "thracian_pickaxe") );

		} else if (!Quest.completed) {

			tell(Messages.get(this, "reminder") + "\n\n" + Messages.get(this, "reminder_" + Quest.typeKey()));

		} else if (Quest.rewardsAvailable()) {

			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					//대장장이 보상을 고르다가 게임을 껐을 때 대비
					if (Quest.smithRewards != null && Quest.smiths > 0){
						GameScene.show( smithWindow() );
					} else {
						GameScene.show( rewardWindow() );
					}
				}
			});

		} else {
			
			tell( Messages.get(this, "get_lost") );
			
		}

		return true;
	}
	
	protected Window rewardWindow(){
		return new WndBlacksmith(this, Dungeon.hero);
	}

	public Window smithWindow(){
		return new WndBlacksmith.WndSmith(this);
	}

	private void tell( String text ) {
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				GameScene.show( new WndQuest( Blacksmith.this, text ) );
			}
		});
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

	public static class Quest {

		private static int type = 0;
		public static final int CRYSTAL = 1;
		public static final int GNOLL = 2;
		public static final int FUNGI = 3; //The fungi quest is not implemented, only exists partially in code
		public static final int LANTERN = 4;
		public static final int RAIL = 5;

		//quest state information
		private static boolean spawned;
		private static boolean given;
		private static boolean started;
		private static boolean bossBeaten;
		private static boolean completed;

		//reward tracking. Stores remaining favor, the pickaxe, and how many of each reward has been chosen
		public static int favor;
		public static Item pickaxe;
		public static boolean freePickaxe;
		public static int reforges;
		public static int hardens;
		public static int upgrades;
		public static int smiths;
		public static int resonances;
		public static int recasts;

		//시드가 같으면 같게 나오도록 미리 생성
		public static ArrayList<Item> smithRewards;
		public static Weapon.Enchantment smithEnchant;
		public static Armor.Glyph smithGlyph;
		
		public static void reset() {
			type        = 0;

			spawned		= false;
			given		= false;
			started     = false;
			bossBeaten  = false;
			completed	= false;

			favor       = 0;
			pickaxe     = new Pickaxe().identify(false);
			freePickaxe = false;
			reforges    = 0;
			hardens     = 0;
			upgrades    = 0;
			smiths      = 0;
			resonances  = 0;
			recasts     = 0;

			smithRewards = null;
			smithEnchant = null;
			smithGlyph = null;
		}
		
		private static final String NODE	= "blacksmith";

		private static final String TYPE    	= "type";
		private static final String ALTERNATIVE	= "alternative";

		private static final String SPAWNED		= "spawned";
		private static final String GIVEN		= "given";
		private static final String STARTED		= "started";
		private static final String BOSS_BEATEN	= "boss_beaten";
		private static final String COMPLETED	= "completed";

		private static final String FAVOR	    = "favor";
		private static final String PICKAXE	    = "pickaxe";
		private static final String FREE_PICKAXE= "free_pickaxe";
		private static final String REFORGES	= "reforges";
		private static final String HARDENS	    = "hardens";
		private static final String UPGRADES	= "upgrades";
		private static final String SMITHS	    = "smiths";
		private static final String RESONANCES	= "resonances";
		private static final String RECASTS	    = "recasts";
		private static final String SMITH_REWARDS = "smith_rewards";
		private static final String ENCHANT		= "enchant";
		private static final String GLYPH		= "glyph";
		
		public static void storeInBundle( Bundle bundle ) {
			
			Bundle node = new Bundle();
			
			node.put( SPAWNED, spawned );
			
			if (spawned) {
				node.put( TYPE, type );

				node.put( GIVEN, given );
				node.put( STARTED, started );
				node.put( BOSS_BEATEN, bossBeaten );
				node.put( COMPLETED, completed );

				node.put( FAVOR, favor );
				if (pickaxe != null) node.put( PICKAXE, pickaxe );
				node.put( FREE_PICKAXE, freePickaxe );
				node.put( REFORGES, reforges );
				node.put( HARDENS, hardens );
				node.put( UPGRADES, upgrades );
				node.put( SMITHS, smiths );
				node.put( RESONANCES, resonances );
				node.put( RECASTS, recasts );

				if (smithRewards != null) {
					node.put( SMITH_REWARDS, smithRewards );
					if (smithEnchant != null) {
						node.put(ENCHANT, smithEnchant);
						node.put(GLYPH, smithGlyph);
					}
				}
			}
			
			bundle.put( NODE, node );
		}
		
		public static void restoreFromBundle( Bundle bundle ) {

			Bundle node = bundle.getBundle( NODE );
			
			if (!node.isNull() && (spawned = node.getBoolean( SPAWNED ))) {
				type = node.getInt(TYPE);

				given = node.getBoolean( GIVEN );
				started = node.getBoolean( STARTED );
				bossBeaten = node.getBoolean( BOSS_BEATEN );
				completed = node.getBoolean( COMPLETED );

				favor = node.getInt( FAVOR );
				if (node.contains(PICKAXE)) {
					pickaxe = (Item) node.get(PICKAXE);
				} else {
					pickaxe = null;
				}
				if (node.contains(FREE_PICKAXE)){
					freePickaxe = node.getBoolean(FREE_PICKAXE);
				} else {
					//some for pre-3.1 saves, some from incorrect values from v3.1-BETA-1.0
					if (favor >= 2500){
						freePickaxe = true;
					} else {
						freePickaxe = false;
					}
				}
				reforges = node.getInt( REFORGES );
				hardens = node.getInt( HARDENS );
				upgrades = node.getInt( UPGRADES );
				smiths = node.getInt( SMITHS );
				resonances = node.getInt( RESONANCES );
				recasts = node.getInt( RECASTS );

				if (node.contains( SMITH_REWARDS )){
					smithRewards = new ArrayList<>((Collection<Item>) ((Collection<?>) node.getCollection( SMITH_REWARDS )));
					if (node.contains(ENCHANT)) {
						smithEnchant = (Weapon.Enchantment) node.get(ENCHANT);
						smithGlyph   = (Armor.Glyph) node.get(GLYPH);
					}
				} else {
					smithRewards = null;
				}

			} else {
				reset();
			}
		}
		
		public static ArrayList<Room> spawn( ArrayList<Room> rooms, boolean quartzCaves ) {
			if (!spawned && Dungeon.depth > 11 && Random.Int( 15 - Dungeon.depth ) == 0) {

				rooms.add(quartzCaves ? new GemcutterRoom() : new BlacksmithRoom());
				spawned = true;

				//곰팡이 퀘스트는 미완성이라 지금은 뽑히지 않음
				type = quartzCaves ? Random.IntRange(LANTERN, RAIL) : Random.IntRange(CRYSTAL, GNOLL);

				given = false;
				generateRewards( true );

			}
			return rooms;
		}

		public static void generateRewards( boolean useDecks ){
			//퀘스트 보상은 상점 재고처럼 정해진 목록에서 고르므로 양면 에이스가 손대지 않음
			DoubleSidedAce.beginExempt();
			try {
				rollRewards( useDecks );
			} finally {
				DoubleSidedAce.endExempt();
			}
		}

		private static void rollRewards( boolean useDecks ){
			if (quartz()){
				generateRingRewards( useDecks );
				return;
			}

			smithRewards = new ArrayList<>();
			smithRewards.add(Generator.randomWeapon(3, useDecks));
			smithRewards.add(Generator.randomWeapon(3, useDecks));
			ArrayList<Item> toUndo = new ArrayList<>();
			while (smithRewards.get(0).getClass() == smithRewards.get(1).getClass()) {
				if (useDecks)   toUndo.add(smithRewards.get(1));
				smithRewards.remove(1);
				smithRewards.add(Generator.randomWeapon(3, useDecks));
			}
			for (Item i : toUndo){
				Generator.undoDrop(i);
			}
			smithRewards.add(Generator.randomMissile(3, useDecks));
			smithRewards.add(Generator.randomArmor(3));

			int rewardLevel = rollRewardLevel();
			for (Item i : smithRewards){
				i.level(rewardLevel);
				if (i instanceof Weapon) {
					((Weapon) i).enchant(null);
				} else if (i instanceof Armor){
					((Armor) i).inscribe(null);
				}
				i.cursed = false;
			}

			// 기본 30% 확률로 인챈트됨. 상태가 일찍 드러나지 않게 따로 저장
			//먼저 생성해서 결과가 RNG 굴림 횟수에 영향을 주지 않게 함
			smithEnchant = Weapon.Enchantment.random();
			smithGlyph = Armor.Glyph.random();

			float enchantRoll = Random.Float();
			if (enchantRoll > 0.3f * ParchmentScrap.enchantChanceMultiplier()){
				smithEnchant = null;
				smithGlyph = null;
			}

		}

		//30%:+0, 45%:+1, 20%:+2, 5%:+3
		private static int rollRewardLevel(){
			float itemLevelRoll = Random.Float();
			if (itemLevelRoll < 0.3f){
				return 0;
			} else if (itemLevelRoll < 0.75f){
				return 1;
			} else if (itemLevelRoll < 0.95f){
				return 2;
			} else {
				return 3;
			}
		}

		private static final int RING_REWARDS = 3;

		private static void generateRingRewards( boolean useDecks ){
			smithRewards = new ArrayList<>();
			ArrayList<Item> toUndo = new ArrayList<>();
			while (smithRewards.size() < RING_REWARDS){
				Item ring = useDecks ? Generator.random(Generator.Category.RING) : Generator.randomUsingDefaults(Generator.Category.RING);
				boolean duplicate = false;
				for (Item i : smithRewards){
					if (i.getClass() == ring.getClass()) duplicate = true;
				}
				if (duplicate){
					if (useDecks) toUndo.add(ring);
				} else {
					smithRewards.add(ring);
				}
			}
			for (Item i : toUndo){
				Generator.undoDrop(i);
			}

			int rewardLevel = rollRewardLevel();
			for (Item i : smithRewards){
				i.level(rewardLevel);
				i.cursed = false;
			}
			smithEnchant = null;
			smithGlyph = null;
		}

		public static int Type(){
			return type;
		}

		public static void startAs( int questType ){
			spawned = true;
			type = questType;
			given = true;
			started = true;
			bossBeaten = false;
			completed = false;
			pickaxe = null;
			generateRewards( false );
		}

		public static boolean quartz(){
			return type == LANTERN || type == RAIL;
		}

		public static boolean boulderMine(){
			return type == GNOLL || type == RAIL;
		}

		public static String typeKey(){
			switch (type){
				case CRYSTAL: default: return "crystal";
				case GNOLL:   return "gnoll";
				case FUNGI:   return "fungi";
				case LANTERN: return "lantern";
				case RAIL:    return "rail";
			}
		}

		public static Class<? extends Blacksmith> giver(){
			return quartz() ? Gemcutter.class : Blacksmith.class;
		}

		public static CharSprite giverSprite(){
			return quartz() ? new GemcutterSprite() : new BlacksmithSprite();
		}

		public static Notes.Landmark landmark(){
			return quartz() ? Notes.Landmark.GEMCUTTER : Notes.Landmark.TROLL;
		}

		public static DarkGold newOre(){
			return quartz() ? new QuartzOre() : new DarkGold();
		}

		public static boolean given(){
			return given;
		}

		public static boolean started(){
			return started;
		}

		public static void start(){
			started = true;
		}

		public static boolean beatBoss(){
			GameScene.bossSlain();
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					Music.INSTANCE.fadeOut(5f, new Callback() {
						@Override
						public void call() {
							Music.INSTANCE.end();
						}
					});
				}
			});
			return bossBeaten = true;
		}

		public static boolean bossBeaten(){
			return bossBeaten;
		}

		public static boolean completed(){
			return given && completed;
		}

		public static void complete(){
			completed = true;

			favor = 0;
			DarkGold gold = Dungeon.hero.belongings.getItem(DarkGold.class);
			if (gold != null){
				favor += Math.min(2000, gold.quantity()*50);
				gold.detachAll(Dungeon.hero.belongings.backpack);
			}

			Pickaxe pick = Dungeon.hero.belongings.getItem(Pickaxe.class);
			if (pick.isEquipped(Dungeon.hero)) {
				boolean wasCursed = pick.cursed;
				pick.cursed = false; //so that it can always be removed
				pick.doUnequip(Dungeon.hero, false);
				pick.cursed = wasCursed;
			}
			pick.detach(Dungeon.hero.belongings.backpack);
			Quest.pickaxe = pick;

			if (bossBeaten) favor += 1000;

			Statistics.questScores[2] += favor;

			if (favor >= 2500){
				freePickaxe = true;
			}
		}

		public static boolean rewardsAvailable(){
			return favor > 0
					|| (Quest.smithRewards != null && Quest.smiths > 0)
					|| (pickaxe != null && freePickaxe);
		}

	}
}
