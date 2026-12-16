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

import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.TestMode;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.potions.Potion;
import dev.catailog.vanisheddungeon.items.potions.PotionOfHealing;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.UUID;

//지금 판에서 센 것과 아직 보내지 않은 기록. 센 것은 판의 세이브에 함께 남는다.
//기록은 세이브를 쓴 뒤에 보낸다. 게임이 꺼져 세이브 시점으로 돌아가면 그 뒤의 기록도 함께 없던 일이 되어,
//같은 구간이나 보스를 다시 지나도 두 번 보내지지 않는다
public final class RunLog {

	private RunLog() {}

	private static Run run;
	private static final ArrayList<GameEvent> waiting = new ArrayList<>();
	//세이브에 담겨, 다 쓰이면 보내도 되는 기록
	private static final ArrayList<GameEvent> stored = new ArrayList<>();

	static final class Run {
		String id;
		//이 기능이 없던 버전에서 시작한 판이면 쓴 것과 한 시간을 처음부터 세지 못했다
		boolean partial;
		//시험용 도구를 한 번이라도 켠 판
		boolean tested;
		int region;
		int potions, healingPotions;
		long playedMillis;
		final LinkedHashMap<String, Integer> upgrades = new LinkedHashMap<>();
		//연금술을 세기 전의 버전에서 시작한 판이면 만든 것을 처음부터 세지 못했다
		boolean craftsMissed;
		final LinkedHashMap<String, Integer> crafts = new LinkedHashMap<>();
		Fight fight;
	}

	static final class Fight {
		String boss;
		boolean hidden;
		int depth, branch;
		float start;
		int hp;
		int potions;
	}

	private static long playingSince;

	public static void started() {
		safely( RunLog::start );
	}

	public static void itemUsed( Class<?> item, int uses ) {
		safely( () -> countUse( item, uses ) );
	}

	public static void upgraded( Item item ) {
		safely( () -> countUpgrade( item ) );
	}

	public static void crafted( Item item ) {
		safely( () -> countCraft( item ) );
	}

	public static void bossMet( Mob boss ) {
		safely( () -> startFight( boss ) );
	}

	public static void mobDied( Mob mob ) {
		safely( () -> endFightOf( mob ) );
	}

	public static void heroFell() {
		safely( RunLog::loseFight );
	}

	public static void store( Bundle bundle ) {
		safely( () -> write( bundle ) );
	}

	public static void saved() {
		safely( RunLog::sendStored );
	}

	public static void restore( Bundle bundle ) {
		safely( () -> read( bundle ) );
	}

	public static void ended( boolean escaped, Class<?> cause ) {
		safely( () -> end( escaped, cause ) );
	}

	public static void erased( int slot ) {
		safely( () -> abandon( slot ) );
	}

	//기록을 만들다 잘못돼도 판을 저장하거나 끝내는 일은 막지 않는다. 그 판은 더 세지 않는다
	private static synchronized void safely( Runnable task ) {
		if (run == null && !Analytics.supported()) return;
		try {
			task.run();
		} catch (RuntimeException e) {
			forget();
			VanishedDungeon.reportException( e );
		}
	}

	private static void forget() {
		waiting.clear();
		stored.clear();
		run = null;
	}

	private static void start() {
		forget();
		if (!Analytics.supported()) return;
		begin( false );
		record( RunReport.start( run ) );
	}

	private static void begin( boolean partial ) {
		run = new Run();
		run.id = UUID.randomUUID().toString().substring( 0, 8 );
		run.partial = partial;
		run.craftsMissed = partial;
		run.tested = TestMode.ENABLED;
		run.region = region();
		playingSince = System.nanoTime();
	}

	private static int region() {
		return Math.max( 0, Math.max( Statistics.deepestFloor, Dungeon.branch == 0 ? Dungeon.depth : 0 ) - 1 ) / 5;
	}

	static synchronized void resumed() {
		playingSince = System.nanoTime();
	}

	private static void countTime() {
		long now = System.nanoTime();
		run.playedMillis += Math.max( 0, now - playingSince ) / 1_000_000;
		playingSince = now;
	}

	private static void record( GameEvent event ) {
		if (!run.tested) waiting.add( event );
	}

	private static void countUse( Class<?> item, int uses ) {
		if (run == null || !Potion.class.isAssignableFrom( item )) return;
		run.potions += uses;
		if (item == PotionOfHealing.class) run.healingPotions += uses;
	}

	private static void countUpgrade( Item item ) {
		if (run != null) count( run.upgrades, item );
	}

	private static void countCraft( Item item ) {
		if (run != null) count( run.crafts, item );
	}

	private static void count( LinkedHashMap<String, Integer> counts, Item item ) {
		String name = RunReport.name( item.getClass() );
		Integer before = counts.get( name );
		counts.put( name, before == null ? 1 : before + 1 );
	}

	//보스 체력바는 싸움이 시작될 때, 싸우던 층을 불러올 때, 단계가 바뀔 때마다 다시 붙는다
	private static void startFight( Mob boss ) {
		if (run == null || boss == null || Dungeon.hero == null || !Char.hasProp( boss, Char.Property.BOSS )) return;
		String name = RunReport.name( boss.getClass() );
		if (run.fight != null && run.fight.boss.equals( name )) return;

		Fight fight = new Fight();
		fight.boss = name;
		fight.hidden = RunReport.isHiddenBoss( boss.getClass() );
		fight.depth = Dungeon.depth;
		fight.branch = Dungeon.branch;
		fight.start = Statistics.elapsed();
		fight.hp = Dungeon.hero.HP;
		fight.potions = run.potions;
		run.fight = fight;
	}

	private static void endFightOf( Mob mob ) {
		if (run == null || run.fight == null || !run.fight.boss.equals( RunReport.name( mob.getClass() ) )) return;
		endFight( true );
	}

	//쓰러졌지만 판은 이어진다. 되살아난 뒤의 싸움은 새 싸움이다
	private static void loseFight() {
		if (run != null && run.fight != null) endFight( false );
	}

	private static void endFight( boolean slain ) {
		record( RunReport.boss( run, slain ) );
		run.fight = null;
	}

	private static final String RUN = "run_log";
	private static final String ID = "id";
	private static final String PARTIAL = "partial";
	private static final String TESTED = "tested";
	private static final String REGION = "region";
	private static final String POTIONS = "potions";
	private static final String HEALING_POTIONS = "healing_potions";
	private static final String PLAYED = "played";
	private static final String UPGRADED = "upgraded";
	private static final String UPGRADES = "upgrades";
	private static final String CRAFTS_MISSED = "crafts_missed";
	private static final String CRAFTED = "crafted";
	private static final String CRAFTS = "crafts";
	private static final String FIGHT = "fight";
	private static final String BOSS = "boss";
	private static final String HIDDEN = "hidden";
	private static final String DEPTH = "depth";
	private static final String BRANCH = "branch";
	private static final String START = "start";
	private static final String HP = "hp";

	private static void write( Bundle bundle ) {
		if (run == null) return;
		countTime();
		int region = region();
		if (region > run.region) {
			record( RunReport.region( run, region * 5 ) );
			run.region = region;
		}
		//보스를 두고 떠난 층. 잡지도 쓰러지지도 않았으므로 보낼 것이 없다
		if (run.fight != null && (run.fight.depth != Dungeon.depth || run.fight.branch != Dungeon.branch)) run.fight = null;

		Bundle b = new Bundle();
		b.put( ID, run.id );
		b.put( PARTIAL, run.partial );
		b.put( TESTED, run.tested );
		b.put( REGION, run.region );
		b.put( POTIONS, run.potions );
		b.put( HEALING_POTIONS, run.healingPotions );
		b.put( PLAYED, run.playedMillis );
		putCounts( b, UPGRADED, UPGRADES, run.upgrades );
		b.put( CRAFTS_MISSED, run.craftsMissed );
		putCounts( b, CRAFTED, CRAFTS, run.crafts );
		if (run.fight != null) {
			Bundle f = new Bundle();
			f.put( BOSS, run.fight.boss );
			f.put( HIDDEN, run.fight.hidden );
			f.put( DEPTH, run.fight.depth );
			f.put( BRANCH, run.fight.branch );
			f.put( START, run.fight.start );
			f.put( HP, run.fight.hp );
			f.put( POTIONS, run.fight.potions );
			b.put( FIGHT, f );
		}
		bundle.put( RUN, b );

		stored.addAll( waiting );
		waiting.clear();
	}

	private static void putCounts( Bundle b, String namesKey, String countsKey, LinkedHashMap<String, Integer> counts ) {
		int[] values = new int[counts.size()];
		int i = 0;
		for (int count : counts.values()) values[i++] = count;
		b.put( namesKey, counts.keySet().toArray( new String[0] ) );
		b.put( countsKey, values );
	}

	private static void getCounts( Bundle b, String namesKey, String countsKey, LinkedHashMap<String, Integer> counts ) {
		String[] names = b.getStringArray( namesKey );
		int[] values = b.getIntArray( countsKey );
		for (int i = 0; i < names.length; i++) counts.put( names[i], values[i] );
	}

	//세이브를 다 쓴 뒤
	private static void sendStored() {
		for (GameEvent event : stored) Analytics.send( event );
		stored.clear();
	}

	private static void read( Bundle bundle ) {
		forget();
		if (!Analytics.supported()) return;
		if (!bundle.contains( RUN )) {
			begin( true );
			return;
		}

		Bundle b = bundle.getBundle( RUN );
		run = new Run();
		run.id = b.getString( ID );
		run.partial = b.getBoolean( PARTIAL );
		run.tested = b.getBoolean( TESTED ) || TestMode.ENABLED;
		run.region = b.getInt( REGION );
		run.potions = b.getInt( POTIONS );
		run.healingPotions = b.getInt( HEALING_POTIONS );
		run.playedMillis = b.getLong( PLAYED );
		getCounts( b, UPGRADED, UPGRADES, run.upgrades );
		if (b.contains( CRAFTED )) {
			run.craftsMissed = b.getBoolean( CRAFTS_MISSED );
			getCounts( b, CRAFTED, CRAFTS, run.crafts );
		} else {
			run.craftsMissed = true;
		}
		if (b.contains( FIGHT )) {
			Bundle f = b.getBundle( FIGHT );
			run.fight = new Fight();
			run.fight.boss = f.getString( BOSS );
			run.fight.hidden = f.getBoolean( HIDDEN );
			run.fight.depth = f.getInt( DEPTH );
			run.fight.branch = f.getInt( BRANCH );
			run.fight.start = f.getFloat( START );
			run.fight.hp = f.getInt( HP );
			run.fight.potions = f.getInt( POTIONS );
		}
		playingSince = System.nanoTime();
	}

	//까닭은 쓰러뜨린 것의 클래스. 탈출했으면 쓰지 않는다
	private static void end( boolean escaped, Class<?> cause ) {
		if (run == null) return;
		countTime();
		finish( escaped, escaped ? RunReport.ESCAPE : RunReport.name( cause ) );
	}

	//타이틀에서 지운 판. 세이브를 지우기 전에 부른다
	private static void abandon( int slot ) {
		if (!Analytics.on()) return;
		try {
			Dungeon.loadGame( slot, false );
			run.fight = null;
			finish( false, RunReport.ABANDON );
		} catch (IOException e) {
			VanishedDungeon.reportException( e );
		} finally {
			forget();
			Dungeon.hero = null;
		}
	}

	private static void finish( boolean escaped, String cause ) {
		if (markEnded( run.id )) {
			if (run.fight != null && !escaped) endFight( false );
			record( RunReport.end( run, escaped, cause ) );
			for (GameEvent talent : RunReport.talents( run, escaped )) record( talent );
			if (!run.craftsMissed) for (GameEvent craft : RunReport.crafts( run, escaped )) record( craft );
			stored.addAll( waiting );
			sendStored();
		}
		forget();
	}

	private static final String ENDED_FILE = "runs.dat";
	private static final String ENDED = "ended";
	private static final int KEPT = 20;

	//탈출한 판은 기록을 남긴 뒤에 세이브를 지우므로, 그 사이에 꺼지면 같은 판이 한 번 더 끝날 수 있다
	private static boolean markEnded( String id ) {
		ArrayList<String> ended = new ArrayList<>();
		try {
			ended.addAll( Arrays.asList( FileUtils.bundleFromFile( ENDED_FILE ).getStringArray( ENDED ) ) );
		} catch (IOException | RuntimeException e) {
			//아직 끝난 판이 없다
		}
		if (ended.contains( id )) return false;

		ended.add( id );
		while (ended.size() > KEPT) ended.remove( 0 );
		Bundle bundle = new Bundle();
		bundle.put( ENDED, ended.toArray( new String[0] ) );
		try {
			FileUtils.bundleToFile( ENDED_FILE, bundle );
		} catch (IOException e) {
			VanishedDungeon.reportException( e );
		}
		return true;
	}
}
