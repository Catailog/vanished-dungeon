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
import dev.catailog.vanisheddungeon.actors.buffs.LostInventory;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.items.ForgeOrb;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.armor.PlateArmor;
import dev.catailog.vanisheddungeon.items.artifacts.Artifact;
import dev.catailog.vanisheddungeon.items.trinkets.DoubleSidedAce;
import dev.catailog.vanisheddungeon.items.wands.Wand;
import dev.catailog.vanisheddungeon.items.weapon.Weapon;
import dev.catailog.vanisheddungeon.journal.Notes;
import dev.catailog.vanisheddungeon.levels.ColosseumLevel;
import dev.catailog.vanisheddungeon.levels.rooms.Room;
import dev.catailog.vanisheddungeon.levels.rooms.quest.AmbitiousImpRoom;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.ImpSprite;
import dev.catailog.vanisheddungeon.windows.WndOptions;
import dev.catailog.vanisheddungeon.windows.WndQuest;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collection;

public class Imp extends NPC {

	{
		spriteClass = ImpSprite.class;

		properties.add(Property.IMMOVABLE);
	}

	private boolean seenBefore = false;

	@Override
	public boolean holdsGround() {
		return true;
	}

	@Override
	public Notes.Landmark landmark() {
		return Quest.isCompleted() ? null : Notes.Landmark.IMP;
	}

	@Override
	protected boolean act() {
		if (Dungeon.hero.buff(AscensionChallenge.class) != null){
			die(null);
			Notes.remove( landmark() );
			return true;
		}

		//extra logic in case imp is holding the quest reward
		if (Quest.isCompleted() && Quest.reward != null){
			Dungeon.level.drop(Quest.reward, pos);
			throwItems();
			Quest.reward = null;
		}

		if (Quest.colosseum && Quest.completed){
			flee();
			return true;
		}

		if (Quest.opensShop() && fieldOfView != null && !fieldOfView[Dungeon.hero.pos]){
			flee();
			return true;
		} else if (!Quest.given && Dungeon.level.visited[pos]) {
			if (!seenBefore && Dungeon.level.heroFOV[pos]) {
				yell(Messages.get(this, "hey", Messages.titleCase(Dungeon.hero.name())));
				seenBefore = true;
			}
		} else {
			seenBefore = false;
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

	@Override
	public boolean interact(Char c) {

		sprite.turnTo( pos, Dungeon.hero.pos );

		if (c != Dungeon.hero){
			return true;
		}

		if (Quest.colosseum) {

			if (Quest.colosseumOpenTo( Dungeon.hero )) {
				offerColosseum( Dungeon.hero );
			} else if (Quest.given) {
				tell( Messages.get(this, "colosseum_2", Messages.titleCase(Dungeon.hero.name())) );
			} else {
				Game.runOnRenderThread(new Callback() {
					@Override
					public void call() {
						GameScene.show( new WndQuest( Imp.this,
								Messages.get(Imp.this, "colosseum_1", Messages.titleCase(Dungeon.hero.name())) ) {
							@Override
							public void hide() {
								super.hide();

								Quest.given = true;
								Quest.completed = false;

								tell( Messages.get(Imp.this, "colosseum_rules") );
							}
						} );
					}
				});
			}

		} else if (!Quest.given) {

			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					GameScene.show(new WndQuest(Imp.this, Messages.get(Imp.this, "quest_intro_1")) {
						@Override
						public void hide() {
							super.hide();

							Quest.given = true;
							Quest.completed = false;

							tell(Messages.get(Imp.this, "quest_intro_2"));
						}
					});
				}
			});

		} else if (!Quest.isCompleted()) {
			tell(Messages.get(this, "quest_in_progress"));
		} else if (Quest.score() <= Quest.SHOP_SCORE) {
			tell(Messages.get(this, "quest_completed_bad"));
		} else if (Quest.score() < Quest.FULL_SCORE) {
			tell(Messages.get(this, "quest_completed_good"));
		} else {
			tell(Messages.get(this, "quest_completed_great"));
		}

		return true;
	}

	public static void offerColosseum( Hero hero ) {
		Game.runOnRenderThread( () -> GameScene.show( new WndOptions( new ImpSprite(),
				Messages.titleCase( Messages.get( Imp.class, "name" ) ),
				Messages.get( Imp.class, "colosseum_2", Messages.titleCase( hero.name() ) ),
				Messages.get( Imp.class, "colosseum_yes" ),
				Messages.get( Imp.class, "colosseum_no" ) ) {
			@Override
			protected void onSelect( int index ) {
				if (index == 0) ColosseumLevel.enter( hero );
			}
		} ) );
	}

	private void tell( String text ) {
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				GameScene.show( new WndQuest( Imp.this, text ));
			}
		});
	}

	public void flee() {

		yell( Messages.get(this, "cya", Messages.titleCase(Dungeon.hero.name())) );

		destroy();
		sprite.die();
	}

	public static class Quest {

		private static boolean colosseum;

		private static boolean spawned;
		private static boolean given;
		private static boolean completed;

		//just used to hold the reward if hero's inventory is full
		public static Item reward;

		public static ArrayList<Item> rewardOptions = new ArrayList<>();
		//player gets two free hits from hazards before they start penalizing score
		public static int hazardFreebies;
		public static boolean mirrorUsed;

		public static void reset() {
			spawned = false;
			given = false;
			completed = false;

			reward = null;
			rewardOptions.clear();
			hazardFreebies = 2;
			mirrorUsed = false;
		}

		private static final String NODE		= "demon";

		private static final String COLOSSEUM	= "colosseum";
		private static final String SPAWNED		= "spawned";
		private static final String GIVEN		= "given";
		private static final String COMPLETED	= "completed";
		private static final String REWARD		= "reward";
		private static final String HAZARD_FREEBIES	= "hazard_freebies";
		private static final String REWARD_OPTIONS	= "reward_options";
		private static final String MIRROR_USED		= "mirror_used";

		public static void storeInBundle( Bundle bundle ) {

			Bundle node = new Bundle();

			node.put( SPAWNED, spawned );

			if (spawned) {
				node.put( COLOSSEUM, colosseum );

				node.put( GIVEN, given );
				node.put( COMPLETED, completed );
				node.put( REWARD, reward );

				node.put( HAZARD_FREEBIES, hazardFreebies );
				node.put( REWARD_OPTIONS, rewardOptions );
				node.put( MIRROR_USED, mirrorUsed );
			}

			bundle.put( NODE, node );
		}

		public static void restoreFromBundle( Bundle bundle ) {

			Bundle node = bundle.getBundle( NODE );

			if (!node.isNull() && (spawned = node.getBoolean( SPAWNED ))) {
				colosseum	= node.getBoolean( COLOSSEUM );

				given = node.getBoolean( GIVEN );
				completed = node.getBoolean( COMPLETED );
				reward = (Item)node.get( REWARD );

				hazardFreebies = node.getInt( HAZARD_FREEBIES );
				mirrorUsed = node.getBoolean( MIRROR_USED );
				rewardOptions = new ArrayList<>((Collection<Item>) (Collection<?>) node.getCollection( REWARD_OPTIONS ));
			}
		}

		private static boolean roomForced;

		//켜 둔 동안 만드는 층에는 퀘스트를 건드리지 않고 임프 방만 놓는다
		public static void forceRoom( boolean force ) {
			roomForced = force;
		}

		public static ArrayList<Room> spawn( ArrayList<Room> rooms ) {
			if (roomForced) {

				rooms.add(new AmbitiousImpRoom());

			} else if (!spawned && Dungeon.depth > 16 && Random.Int( 20 - Dungeon.depth ) == 0) {

				rooms.add(new AmbitiousImpRoom());
				begin( ForgeOrb.dormantElement().isAlternateBoss() );
			}

			return rooms;
		}

		public static void start( boolean asColosseum ){
			begin( asColosseum );
			given = true;
		}

		private static void begin( boolean asColosseum ){
			spawned = true;

			colosseum = asColosseum;
			given = false;
			completed = false;
			reward = null;
			mirrorUsed = false;
			hazardFreebies = 2;

			rewardOptions.clear();
			if (!colosseum) {
				DoubleSidedAce.beginExempt();
				try {
					generateVaultRewards();
				} finally {
					DoubleSidedAce.endExempt();
				}
			}
		}

		private static final long FIRST_REWARD_SALT = 4657L;

		private static void generateVaultRewards(){
			Item artif = Generator.randomArtifact();
			//어느 유물이 나오는지, 바닥났는지는 진행을 따른다. 바닥나도 유물이 나왔을 때(저주 굴림 한 번)와 똑같이 뽑고,
			//강화 수치를 받으며 굴리는 유물(쇠 포식자)도 있으니 나머지는 따로 굴려야 층이 달라지지 않는다
			if (artif == null) Random.Float();

			Item ring = Generator.random(Generator.Category.RING);
			//we delay the ID on rings until the boss is defeated
			ring.level(Random.IntRange(2, 4));

			Random.pushGenerator( Dungeon.seed + FIRST_REWARD_SALT );
			//generate a ring instead
			if (artif != null){
				((Artifact)artif.identify(false)).transferUpgrade(5);
			} else {
				do {
					artif = Generator.randomUsingDefaults(Generator.Category.RING);
				} while (ring.getClass() == artif.getClass()); //rare cases of the same kind of ring twice
				artif.level(Random.IntRange(2, 4));
			}
			Random.popGenerator();
			rewardOptions.add(artif);
			rewardOptions.add(ring);

			if (Random.Int(2) == 0) {
				rewardOptions.add(identified(((Weapon)Generator.random(Generator.Category.WEP_T5)).enchant(), Random.IntRange(2, 4)));
				rewardOptions.add(identified(((Weapon)Generator.random(Generator.Category.MIS_T4)).enchant(), Random.IntRange(3, 5)));
			} else {
				rewardOptions.add(identified(((Weapon)Generator.random(Generator.Category.MIS_T5)).enchant(), Random.IntRange(2, 4)));
				rewardOptions.add(identified(((Weapon)Generator.random(Generator.Category.WEP_T4)).enchant(), Random.IntRange(3, 5)));
			}
			rewardOptions.add(identified(new PlateArmor().inscribe(), Random.IntRange(2, 4)));
			Wand w = (Wand) identified(Generator.random(Generator.Category.WAND), Random.IntRange(2, 4));
			w.curCharges = w.maxCharges;
			rewardOptions.add(w);

			for (Item i : rewardOptions){
				i.cursed = false;
			}
		}

		private static Item identified( Item item, int level ){
			item.identify(false);
			item.level(level);
			return item;
		}

		public static boolean given(){
			return given;
		}

		public static boolean colosseum(){
			return colosseum;
		}

		public static boolean colosseumOpen(){
			return spawned && colosseum && given && !completed;
		}

		//들어가면 소지품을 맡겼다가 통째로 돌려받으므로, 배낭을 잃은 채 들어가면 찾으러 가지 않고 되찾게 된다
		private static boolean admits( Hero hero ){
			return hero.buff( AscensionChallenge.class ) == null && hero.buff( LostInventory.class ) == null;
		}

		public static boolean colosseumOpenTo( Hero hero ){
			return colosseumOpen() && admits( hero );
		}

		public static boolean vaultOpenTo( Hero hero ){
			return vaultOpen() && admits( hero );
		}

		public static boolean vaultOpen(){
			return spawned && !colosseum && given && !completed;
		}

		private static final int SHOP_SCORE = 2000;
		private static final int FULL_SCORE = 4000;

		public static void complete( int score ) {
			spawned = true;
			given = true;
			completed = true;

			Statistics.questScores[3] = score;
			Notes.remove( Notes.Landmark.IMP );
		}

		private static int score(){
			return Statistics.questScores[3];
		}

		public static boolean isCompleted() {
			return spawned && completed;
		}

		public static boolean opensShop() {
			return isCompleted() && score() > SHOP_SCORE;
		}
	}
}
