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

package dev.catailog.vanisheddungeon.debug;

import dev.catailog.vanisheddungeon.Badges;
import dev.catailog.vanisheddungeon.Challenges;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.Legacy;
import dev.catailog.vanisheddungeon.Rankings;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.HeroClass;
import dev.catailog.vanisheddungeon.actors.hero.HeroMastery;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.actors.mobs.Rat;
import dev.catailog.vanisheddungeon.items.Amulet;
import dev.catailog.vanisheddungeon.items.Crown;
import dev.catailog.vanisheddungeon.items.HiddenBossTrophy;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.armor.Armor;
import dev.catailog.vanisheddungeon.items.armor.ClothArmor;
import dev.catailog.vanisheddungeon.items.armor.PlateArmor;
import dev.catailog.vanisheddungeon.items.artifacts.ChaliceOfBlood;
import dev.catailog.vanisheddungeon.items.artifacts.HornOfPlenty;
import dev.catailog.vanisheddungeon.items.potions.Potion;
import dev.catailog.vanisheddungeon.items.potions.PotionOfHealing;
import dev.catailog.vanisheddungeon.items.rings.Ring;
import dev.catailog.vanisheddungeon.items.rings.RingOfMight;
import dev.catailog.vanisheddungeon.items.scrolls.Scroll;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfTeleportation;
import dev.catailog.vanisheddungeon.items.trinkets.AlembicShard;
import dev.catailog.vanisheddungeon.items.wands.WandOfFireblast;
import dev.catailog.vanisheddungeon.items.wands.WandOfFrost;
import dev.catailog.vanisheddungeon.items.wands.WandOfLightning;
import dev.catailog.vanisheddungeon.items.weapon.Weapon;
import dev.catailog.vanisheddungeon.items.weapon.melee.Greatsword;
import dev.catailog.vanisheddungeon.items.weapon.melee.WornShortsword;
import dev.catailog.vanisheddungeon.items.weapon.missiles.ThrowingStone;
import dev.catailog.vanisheddungeon.journal.Bestiary;
import dev.catailog.vanisheddungeon.journal.Notes;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.RankingsScene;
import dev.catailog.vanisheddungeon.ui.RankingsTabs;
import dev.catailog.vanisheddungeon.utils.DungeonSeed;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;

//긴 랭킹 창을 보려고 만든 예시 기록. 이번 실행 동안 순위표에 얹어 보이기만 하고 Rankings의 기록에는 넣지 않으므로 저장되지 않는다
public final class RankingExamples {

	private RankingExamples() {}

	private static final List<Rankings.Record> examples = new ArrayList<>();

	public static List<Rankings.Record> shown() {
		return examples;
	}

	public static void fill() {
		examples.clear();
		Class<?> longest = longestDeath();
		for (HeroClass cls : HeroClass.values()) {
			if (!cls.isPlayable()) continue;
			boolean win = examples.isEmpty();
			examples.add( record( cls, win, win ? Amulet.class : examples.size() == 1 ? longest : Rat.class ) );
		}
		examples.add( firstFloorDeath() );
		Dungeon.hero = null;
	}

	public static void open() {
		RankingsTabs.reset();
		RankingsTabs.shownCategory = Rankings.Category.NORMAL;
		VanishedDungeon.switchNoFade( RankingsScene.class );
	}

	public static void clear() {
		examples.clear();
	}

	private static Class<?> longestDeath() {
		Class<?> longest = Rat.class;
		for (Bestiary page : Bestiary.values()) {
			for (Class<?> mob : page.entities()) {
				if (death( mob ).length() > death( longest ).length()) longest = mob;
			}
		}
		return longest;
	}

	private static String death( Class<?> mob ) {
		String text = Messages.get( mob, "rankings_desc", (Object) Messages.get( mob, "name" ) );
		return text.contains( Messages.NO_TEXT_FOUND ) ? "" : text;
	}

	//얻거나 배우는 처리는 배지와 일지를 저장하므로, 물건은 자리에 바로 넣고 특성 점수는 바로 적는다
	private static Hero newHero( HeroClass cls, int level ) {
		Notes.reset();
		Scroll.initLabels();
		Potion.initColors();
		Ring.initGems();
		Statistics.reset();
		Dungeon.quickslot.reset();
		Dungeon.level = null;
		Dungeon.seed = DungeonSeed.convertFromCode( "AAA-AAA-AAA" );
		Dungeon.customSeedText = "";
		Dungeon.daily = Dungeon.dailyReplay = false;
		Dungeon.initialVersion = Game.versionCode;
		Dungeon.challenges = 0;

		Hero hero = new Hero();
		hero.heroClass = cls;
		hero.lvl = level;
		Talent.initClassTalents( hero );
		Dungeon.hero = hero;
		return hero;
	}

	private static Rankings.Record record( HeroClass cls, boolean win, Class<?> cause ) {
		Hero hero = newHero( cls, 30 );
		hero.STR = 22;
		hero.HP = hero.HT = 150;
		hero.subClass = cls.subClasses()[0];
		hero.mastery = Crown.masteriesFor( hero.subClass )[0];
		Talent.initSubclassTalents( hero );
		if (hero.mastery != HeroMastery.NONE) Talent.initMasteryTalents( hero );
		for (LinkedHashMap<Talent, Integer> tier : hero.talents) {
			for (Talent talent : tier.keySet()) tier.put( talent, talent.maxPoints() );
		}
		equip( hero );

		Dungeon.challenges = Challenges.MAX_VALUE;
		Statistics.deepestFloor = 26;
		Statistics.highestAscent = win ? 1 : 0;
		Statistics.duration = 34567;
		Statistics.enemiesSlain = 789;
		Statistics.goldCollected = 45678;
		Statistics.foodEaten = 43;
		Statistics.itemsCrafted = 65;
		for (Legacy.Reward reward : Legacy.Reward.values()) Statistics.obolRewards.put( reward, 12 );
		for (Class<?> boss : Bestiary.HIDDEN_BOSSES.entities()) {
			if (HiddenBossTrophy.of( boss ) != null) Statistics.hiddenBossesSlain.add( boss.getSimpleName() );
		}
		setBadges( new HashSet<>( Arrays.asList( Badges.Badge.values() ) ) );
		return pack( hero, win, cause );
	}

	private static Rankings.Record firstFloorDeath() {
		Hero hero = newHero( HeroClass.ROGUE, 1 );
		hero.HP = 0;
		hero.belongings.weapon = new WornShortsword();
		hero.belongings.armor = new ClothArmor();
		Statistics.deepestFloor = 1;
		Statistics.duration = 45;
		setBadges( new HashSet<>() );
		return pack( hero, false, Rat.class );
	}

	private static void equip( Hero hero ) {
		Greatsword sword = new Greatsword();
		sword.upgrade( 10 );
		sword.enchantment = Weapon.Enchantment.random();
		hero.belongings.weapon = sword;
		PlateArmor plate = new PlateArmor();
		plate.upgrade( 9 );
		plate.glyph = Armor.Glyph.random();
		hero.belongings.armor = plate;
		hero.belongings.artifact = new ChaliceOfBlood();
		hero.belongings.misc = new HornOfPlenty();
		hero.belongings.ring = new RingOfMight();
		hero.belongings.ring.level( 5 );
		for (Item item : new Item[]{ sword, plate, hero.belongings.artifact, hero.belongings.misc, hero.belongings.ring }) item.identify( false );

		Item[] slots = { new WandOfFireblast(), new WandOfFrost(), new WandOfLightning(), new PotionOfHealing(),
				new ScrollOfTeleportation(), new ThrowingStone().quantity( 7 ) };
		for (int i = 0; i < slots.length; i++) {
			slots[i].identify( false );
			hero.belongings.backpack.items.add( slots[i] );
			Dungeon.quickslot.setSlot( i, slots[i] );
		}
		hero.belongings.backpack.items.add( new AlembicShard() );
		while (hero.belongings.backpack.items.size() < hero.belongings.backpack.capacity()) {
			hero.belongings.backpack.items.add( new WornShortsword().identify( false ) );
		}
	}

	private static void setBadges( HashSet<Badges.Badge> badges ) {
		Bundle bundle = new Bundle();
		Badges.store( bundle, badges );
		Badges.loadLocal( bundle );
	}

	private static Rankings.Record pack( Hero hero, boolean win, Class<?> cause ) {
		Rankings.Record rec = new Rankings.Record();
		rec.version = Messages.get( RankingExamples.class, "version" );
		rec.date = "2026-01-01";
		rec.win = win;
		rec.cause = cause;
		rec.heroClass = hero.heroClass;
		rec.armorTier = hero.tier();
		rec.herolevel = hero.lvl;
		rec.depth = Statistics.highestAscent == 0 ? Statistics.deepestFloor : Statistics.highestAscent;
		rec.score = Legacy.runObols();
		rec.customSeed = "";
		rec.daily = false;
		rec.gameID = "example" + examples.size();
		Rankings.INSTANCE.saveGameData( rec );
		return rec;
	}
}
