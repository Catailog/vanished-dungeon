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

package dev.catailog.vanisheddungeon.services.analytics;

import dev.catailog.vanisheddungeon.Challenges;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.Legacy;
import dev.catailog.vanisheddungeon.Rankings;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.actors.hero.Belongings;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.HeroMastery;
import dev.catailog.vanisheddungeon.actors.hero.HeroSubClass;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.items.HiddenBossTrophy;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.armor.Armor;
import dev.catailog.vanisheddungeon.items.potions.PotionOfHealing;
import dev.catailog.vanisheddungeon.items.weapon.Weapon;
import dev.catailog.vanisheddungeon.ui.DungeonArea;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

//판의 상태를 보낼 기록으로 바꾼다. 이름은 모두 코드의 이름이고, 플레이어가 직접 적은 글은 담지 않는다
final class RunReport {

	private RunReport() {}

	static final String ESCAPE = "escape";
	static final String ABANDON = "abandon";
	private static final String NONE = "none";

	static GameEvent start( RunLog.Run run ) {
		Rankings.INSTANCE.load();
		return new GameEvent( "run_start" )
				.put( "run_id", run.id )
				.put( "run_kind", kind() )
				.put( "hero", hero() )
				.put( "challenges", challenges() )
				.put( "legacy", legacy() )
				.put( "run_number", Rankings.INSTANCE.totalNumber + 1 );
	}

	//방금 끝낸 구간의 마지막 층
	static GameEvent region( RunLog.Run run, int lastFloor ) {
		Hero hero = Dungeon.hero;
		return new GameEvent( "region_end" )
				.put( "run_id", run.id )
				.put( "hero", hero() )
				.put( "dungeon", area( lastFloor ) )
				.put( "hero_level", hero.lvl )
				.put( "hp", hero.HP )
				.put( "turns", turns() )
				.put( "upgrades", Statistics.upgradesUsed )
				.put( "healing_potions", held( PotionOfHealing.class ) )
				.put( "gold", Dungeon.gold );
	}

	static GameEvent boss( RunLog.Run run, boolean slain ) {
		RunLog.Fight fight = run.fight;
		return new GameEvent( "boss" )
				.put( "run_id", run.id )
				.put( "hero", hero() )
				.put( "boss", fight.boss )
				.put( "hidden", fight.hidden )
				.put( "floor", fight.depth )
				.put( "slain", slain )
				.put( "fight_turns", Math.round( Statistics.elapsed() - fight.start ) )
				.put( "hp_start", fight.hp )
				.put( "hp_end", slain ? Math.max( 0, Dungeon.hero.HP ) : 0 )
				.put( "potions", run.potions - fight.potions );
	}

	static GameEvent end( RunLog.Run run, boolean escaped, String cause ) {
		Hero hero = Dungeon.hero;
		GameEvent event = new GameEvent( "run_end" )
				.put( "run_id", run.id )
				.put( "run_kind", kind() )
				.put( "hero", hero() )
				.put( "path", path() )
				.put( "hero_level", hero.lvl )
				.put( "escaped", escaped )
				.put( "depth", Statistics.deepestFloor )
				.put( "cause", cause )
				.put( "turns", turns() );
		if (!run.partial) event.put( "minutes", Math.round( run.playedMillis / 60_000f ) );
		event.put( "weapon", name( hero.belongings.weapon ) )
				.put( "armor", name( hero.belongings.armor ) )
				.put( "challenges", challenges() )
				.put( "hidden_bosses", hiddenBosses() )
				.put( "talents", talentPoints() )
				.put( "gear", gear() )
				.put( "route", route( escaped ) );
		if (!run.partial) event.put( "used", used( run ) );
		return event;
	}

	//점수를 하나라도 준 티어는 안 찍은 특성도 0점으로 보내 고른 비율을 셀 수 있게 한다.
	//점수를 하나도 안 준 티어는 고를 수 있었는지 모르므로 보내지 않는다
	static List<GameEvent> talents( RunLog.Run run, boolean escaped ) {
		ArrayList<GameEvent> events = new ArrayList<>();
		ArrayList<LinkedHashMap<Talent, Integer>> tiers = Dungeon.hero.talents;
		for (int t = 0; t < tiers.size(); t++) {
			if (!spent( tiers.get( t ) )) continue;
			int slot = 0;
			for (Map.Entry<Talent, Integer> talent : tiers.get( t ).entrySet()) {
				events.add( new GameEvent( "talent" )
						.put( "run_id", run.id )
						.put( "hero", hero() )
						.put( "path", path() )
						.put( "talent", lower( talent.getKey() ) )
						.put( "tier", t + 1 )
						.put( "slot", ++slot )
						.put( "points", talent.getValue() )
						.put( "escaped", escaped )
						.put( "depth", Statistics.deepestFloor ) );
			}
		}
		return events;
	}

	private static boolean spent( Map<Talent, Integer> tier ) {
		for (int points : tier.values()) if (points > 0) return true;
		return false;
	}

	//도전에 따라 만드는 것이 크게 달라지므로 도전을 함께 담는다
	static List<GameEvent> crafts( RunLog.Run run, boolean escaped ) {
		ArrayList<GameEvent> events = new ArrayList<>();
		for (Map.Entry<String, Integer> craft : run.crafts.entrySet()) {
			events.add( new GameEvent( "craft" )
					.put( "run_id", run.id )
					.put( "run_kind", kind() )
					.put( "hero", hero() )
					.put( "challenges", challenges() )
					.put( "item", craft.getKey() )
					.put( "times", craft.getValue() )
					.put( "escaped", escaped )
					.put( "depth", Statistics.deepestFloor ) );
		}
		return events;
	}

	private static String kind() {
		if (Dungeon.daily) return "daily";
		return Dungeon.customSeedText.isEmpty() ? "normal" : "seed";
	}

	private static String hero() {
		return lower( Dungeon.hero.heroClass );
	}

	private static String path() {
		Hero hero = Dungeon.hero;
		if (hero.subClass == HeroSubClass.NONE) return NONE;
		return hero.mastery == HeroMastery.NONE ? lower( hero.subClass ) : lower( hero.subClass ) + "/" + lower( hero.mastery );
	}

	private static long turns() {
		return Math.round( (double) Statistics.elapsed() );
	}

	//아홉 개를 다 켜도 들어가게 줄인 이름. 순서는 Challenges.MASKS와 같다
	static final String[] CHALLENGE_NAMES = {
			"champions", "bosses", "food", "armor", "healing", "herbalism", "swarm", "darkness", "scrolls"
	};

	private static String challenges() {
		ArrayList<String> on = new ArrayList<>();
		for (int i = 0; i < Challenges.MASKS.length; i++) {
			if (Dungeon.isChallenged( Challenges.MASKS[i] )) on.add( CHALLENGE_NAMES[i] );
		}
		return listed( on );
	}

	//판에 적용된 유산의 단계를 Legacy.Upgrade 순서로 한 자리씩 잇고 묶음마다 끊는다
	private static String legacy() {
		StringBuilder levels = new StringBuilder();
		Legacy.Category last = null;
		for (Legacy.Upgrade upgrade : Legacy.Upgrade.values()) {
			if (last != null && upgrade.category != last) levels.append( '-' );
			levels.append( Legacy.active( upgrade ) );
			last = upgrade.category;
		}
		return levels.toString();
	}

	private static String talentPoints() {
		StringBuilder points = new StringBuilder();
		for (Map<Talent, Integer> tier : Dungeon.hero.talents) {
			if (tier.isEmpty()) continue;
			if (points.length() > 0) points.append( '-' );
			for (int p : tier.values()) points.append( p );
		}
		return points.toString();
	}

	private static String hiddenBosses() {
		ArrayList<String> names = new ArrayList<>();
		for (String id : Statistics.hiddenBossesSlain) names.add( snake( id ) );
		return listed( names );
	}

	static boolean isHiddenBoss( Class<?> boss ) {
		return HiddenBossTrophy.bossNamed( boss.getSimpleName() ) != null;
	}

	//무기와 갑옷의 이름은 따로 보내므로 수치와 부여된 마법만 적는다
	private static String gear() {
		Belongings worn = Dungeon.hero.belongings;
		ArrayList<String> parts = new ArrayList<>();
		if (worn.weapon != null) {
			Weapon.Enchantment enchantment = worn.weapon instanceof Weapon ? ((Weapon) worn.weapon).enchantment : null;
			parts.add( "w" + level( worn.weapon ) + (enchantment == null ? "" : ":" + name( enchantment.getClass() )) );
		}
		if (worn.armor != null) {
			Armor.Glyph glyph = worn.armor.glyph;
			parts.add( "a" + level( worn.armor ) + (glyph == null ? "" : ":" + name( glyph.getClass() )) );
		}
		for (Item item : new Item[]{ worn.artifact, worn.misc, worn.ring }) {
			if (item != null) parts.add( name( item ).replace( "ring_of_", "r_" ) + level( item ) );
		}
		return listed( parts );
	}

	private static String level( Item item ) {
		int level = item.trueLevel();
		return level < 0 ? String.valueOf( level ) : "+" + level;
	}

	private static String route( boolean escaped ) {
		ArrayList<String> areas = new ArrayList<>();
		int regions = Math.min( 5, Math.max( 1, (Statistics.deepestFloor + 4) / 5 ) );
		for (int i = 1; i <= regions; i++) areas.add( area( i * 5 - 4 ) );
		String route = GameEvent.join( areas );
		if (escaped) return route;
		route += "@" + Dungeon.depth;
		return Dungeon.branch == 0 || Dungeon.level == null ? route : route + ":" + name( Dungeon.level.getClass() );
	}

	private static String area( int floor ) {
		return lower( DungeonArea.at( Math.min( floor, 24 ) ) );
	}

	//많이 강화한 것부터 적어, 넘치면 적게 강화한 것이 빠진다
	private static String used( RunLog.Run run ) {
		ArrayList<Map.Entry<String, Integer>> upgrades = new ArrayList<>( run.upgrades.entrySet() );
		upgrades.sort( (a, b) -> b.getValue() - a.getValue() );

		ArrayList<String> parts = new ArrayList<>();
		parts.add( "heal:" + run.healingPotions );
		parts.add( "ankh:" + Statistics.ankhsUsed );
		for (Map.Entry<String, Integer> upgrade : upgrades) {
			parts.add( upgrade.getKey().replace( "ring_of_", "r_" ).replace( "wand_of_", "w_" ) + ":" + upgrade.getValue() );
		}
		return GameEvent.join( parts );
	}

	private static int held( Class<? extends Item> kind ) {
		int count = 0;
		for (Item item : Dungeon.hero.belongings.getAllItems( kind )) count += item.quantity();
		return count;
	}

	private static String listed( List<String> parts ) {
		return parts.isEmpty() ? NONE : GameEvent.join( parts );
	}

	private static String name( Item item ) {
		return item == null ? NONE : name( item.getClass() );
	}

	static String name( Class<?> cls ) {
		while (cls.isAnonymousClass()) cls = cls.getSuperclass();
		return snake( cls.getSimpleName() );
	}

	private static String snake( String name ) {
		return name.replaceAll( "([a-z0-9])([A-Z])", "$1_$2" ).toLowerCase( Locale.ROOT );
	}

	private static String lower( Enum<?> value ) {
		return value.name().toLowerCase( Locale.ROOT );
	}
}
