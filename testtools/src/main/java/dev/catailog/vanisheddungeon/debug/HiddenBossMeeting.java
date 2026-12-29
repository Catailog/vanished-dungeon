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

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.TestMode;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.buffs.AscensionChallenge;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.mobs.Aion;
import dev.catailog.vanisheddungeon.actors.mobs.Goo;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.Sisyphus;
import dev.catailog.vanisheddungeon.actors.mobs.Smintheus;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.GorgonMerchant;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.RatKing;
import dev.catailog.vanisheddungeon.items.Amulet;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.quest.Pickaxe;
import dev.catailog.vanisheddungeon.items.quest.ThracianPickaxe;
import dev.catailog.vanisheddungeon.items.weapon.missiles.ThrowingStone;
import dev.catailog.vanisheddungeon.levels.BreweryLevel;
import dev.catailog.vanisheddungeon.levels.CavesLevel;
import dev.catailog.vanisheddungeon.levels.CityLevel;
import dev.catailog.vanisheddungeon.levels.DevouredKingTrialLevel;
import dev.catailog.vanisheddungeon.levels.FateSteles;
import dev.catailog.vanisheddungeon.levels.IasonLevel;
import dev.catailog.vanisheddungeon.levels.LastLevel;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.PangaionLevel;
import dev.catailog.vanisheddungeon.levels.RegularLevel;
import dev.catailog.vanisheddungeon.levels.SewerBossLevel;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.levels.rooms.Room;
import dev.catailog.vanisheddungeon.levels.rooms.secret.RatKingRoom;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.InterlevelScene;
import dev.catailog.vanisheddungeon.utils.GLog;
import dev.catailog.vanisheddungeon.windows.WndDebugBoss;
import dev.catailog.vanisheddungeon.windows.WndDebugDungeon;
import dev.catailog.vanisheddungeon.windows.WndDebugHiddenBoss;
import dev.catailog.vanisheddungeon.windows.WndDebugQuest;

import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;

import java.util.ArrayList;

//층을 옮기면 액터가 모두 새로 들어오므로 도착해서 할 일을 영웅의 버프로 들고 간다
public class HiddenBossMeeting extends Buff {

	public enum Boss {
		IASON, SMINTHEUS, GORGON, PANGAION_CAVES, PANGAION_QUARTZ, MOIRAI, SISYPHUS, AION;

		boolean pangaion() {
			return this == PANGAION_CAVES || this == PANGAION_QUARTZ;
		}
	}

	private static final int SMINTHEUS_DEPTH = 5;
	private static final int AION_DEPTH = 26;
	//동굴 구간의 마지막 층. 대장장이가 아직 나오지 않았으면 여기서 반드시 나온다
	private static final int MINE_DEPTH = 14;

	{
		//도착한 층에서 영웅보다 먼저 행동한다
		actPriority = VFX_PRIO;
	}

	private Boss boss = Boss.IASON;
	private int depth = 0;
	private int branch = 0;
	private boolean rebuilt = false;

	public static void go( Boss boss ) {
		go( boss, 0 );
	}

	//아이온을 삼켜진 제왕의 26층에서 만난다
	public static void goAionBelowKing() {
		go( Boss.AION, TestMode.TEST_BRANCH );
	}

	private static void go( Boss boss, int branch ) {
		Hero hero = Dungeon.hero;
		Buff.detach( hero, HiddenBossMeeting.class );
		Amulet.beginAscension( hero );
		forgetMeeting( boss );

		if (boss == Boss.IASON) {
			Dungeon.generatedLevels.remove( Integer.valueOf( 1000 * IasonLevel.HALL_BRANCH ) );
			WndDebugQuest.travel( new LevelTransition( Dungeon.level, hero.pos, LevelTransition.Type.SURFACE,
					0, IasonLevel.HALL_BRANCH, LevelTransition.Type.REGULAR_EXIT ), InterlevelScene.Mode.ASCEND );
			return;
		}

		HiddenBossMeeting meeting = Buff.affect( hero, HiddenBossMeeting.class );
		meeting.boss = boss;
		meeting.branch = branch;
		if (branch != 0 && !Dungeon.levelHasBeenGenerated( AION_DEPTH, branch )) DevouredKingTrialLevel.planBelow();
		if (boss == Boss.AION && branch == 0) yogLastFloor();
		if (wrongRegion( boss )) meeting.rebuild();
		else meeting.depth = floor( boss );
		meeting.travel();
	}

	//요그제바 다음 26층에서 만나므로, 이 판이 앞서 삼켜진 제왕 판으로 갔어도 요그제바 판 26층을 새로 지음
	private static void yogLastFloor() {
		WndDebugBoss.setTwentiethBossRoute( false );
		Dungeon.generatedLevels.remove( Integer.valueOf( AION_DEPTH ) );
	}

	private static void forgetMeeting( Boss boss ) {
		switch (boss) {
			case IASON:     Statistics.iasonDone = false;     break;
			case SMINTHEUS: Statistics.smintheusDone = false; break;
			case MOIRAI:    Statistics.moiraiDone = false;    break;
			case SISYPHUS:  Statistics.sisyphusDone = false;  break;
			case AION:      Statistics.aionDone = false;      break;
			case GORGON:    bringGorgonBack();                break;
			default:        Statistics.pangaionDone = false;  break;
		}
	}

	//떠났다는 기록은 역행 버프 안에만 있어서 버프를 새로 건다
	private static void bringGorgonBack() {
		Hero hero = Dungeon.hero;
		if (!hero.buff( AscensionChallenge.class ).isGorgonGone()) return;
		int reached = Statistics.highestAscent;
		Buff.detach( hero, AscensionChallenge.class );
		Amulet.beginAscension( hero );
		Statistics.highestAscent = reached;
	}

	private static boolean wrongRegion( Boss boss ) {
		switch (boss) {
			case PANGAION_CAVES:  return Dungeon.quartzCaves();
			case PANGAION_QUARTZ: return !Dungeon.quartzCaves();
			case MOIRAI:          return Dungeon.brewery();
			case SISYPHUS:        return !Dungeon.brewery();
			default:              return false;
		}
	}

	private static int floor( Boss boss ) {
		switch (boss) {
			case SMINTHEUS: return SMINTHEUS_DEPTH;
			case GORGON:    return GorgonMerchant.gorgonFloor();
			case MOIRAI:    return FateSteles.floor();
			case SISYPHUS:  return Sisyphus.TOP_DEPTH;
			case AION:      return AION_DEPTH;
			default:
				boolean here = Dungeon.level instanceof PangaionLevel
						|| Dungeon.level instanceof CavesLevel && mineEntrance( Dungeon.level ) != null;
				return here ? Dungeon.depth : MINE_DEPTH;
		}
	}

	//이미 지은 층에 그 보스를 만날 자리가 남아 있지 않거나 다른 쪽 던전이면 새로 짓는다
	private void rebuild() {
		rebuilt = true;
		switch (boss) {
			case PANGAION_CAVES:
				WndDebugDungeon.prepare( WndDebugDungeon.Region.CAVES );
				depth = MINE_DEPTH;
				break;
			case PANGAION_QUARTZ:
				WndDebugDungeon.prepare( WndDebugDungeon.Region.QUARTZ_CAVES );
				depth = MINE_DEPTH;
				break;
			case MOIRAI:
				if (Dungeon.brewery()) WndDebugDungeon.prepare( WndDebugDungeon.Region.CITY );
				depth = floor( boss );
				break;
			case SISYPHUS:
				WndDebugDungeon.prepare( WndDebugDungeon.Region.BREWERY );
				depth = floor( boss );
				break;
			default:
				depth = floor( boss );
				break;
		}
		if (branch != 0) DevouredKingTrialLevel.planBelow();
		else Dungeon.generatedLevels.remove( Integer.valueOf( depth ) );
	}

	private void travel() {
		WndDebugQuest.travel( new LevelTransition( Dungeon.level, Dungeon.hero.pos, LevelTransition.Type.REGULAR_EXIT,
				depth, branch, LevelTransition.Type.REGULAR_ENTRANCE ), InterlevelScene.Mode.DESCEND );
	}

	@Override
	public boolean act() {
		if (boss.pangaion() && Dungeon.level instanceof PangaionLevel) {
			detach();
			CellMove.place( ((PangaionLevel) Dungeon.level).centre() );
		} else if (Dungeon.depth != depth || Dungeon.branch != branch) {
			detach();
		} else if (meet()) {
			if (!boss.pangaion() || !hasItem()) detach();
		} else if (!rebuilt) {
			rebuild();
			travel();
		} else {
			detach();
			GLog.w( Messages.get( WndDebugHiddenBoss.class, "meet_failed" ) );
		}
		return true;
	}

	//이 층에서는 만날 수 없으면 거짓
	private boolean meet() {
		switch (boss) {
			case SMINTHEUS: return meetSmintheus();
			case GORGON:    return meetGorgon();
			case MOIRAI:    return meetMoirai();
			case SISYPHUS:  return meetSisyphus();
			case AION:      return meetAion();
			default:        return enterMine();
		}
	}

	private static <T extends Mob> T find( Class<T> type ) {
		for (Mob m : Dungeon.level.mobs) {
			if (type.isInstance( m ) && m.isAlive()) return type.cast( m );
		}
		return null;
	}

	private static boolean free( int cell ) {
		return Dungeon.level.insideMap( cell ) && Dungeon.level.passable[cell] && Actor.findChar( cell ) == null;
	}

	private static boolean meetSmintheus() {
		if (!(Dungeon.level instanceof SewerBossLevel)) return false;
		RatKing king = find( RatKing.class );
		if (king == null) return false;

		clearGoo();
		openRatKingRoom();
		for (int n : PathFinder.NEIGHBOURS8) {
			if (free( king.pos + n )) {
				CellMove.place( king.pos + n );
				break;
			}
		}
		Smintheus.begin( king );
		return Smintheus.fightActive();
	}

	//쥐 대왕에게 왕관을 건네는 것은 구를 쓰러뜨리고 한참 뒤다
	private static void clearGoo() {
		Goo goo = find( Goo.class );
		if (goo == null) return;
		Dungeon.level.mobs.remove( goo );
		Actor.remove( goo );
		if (goo.sprite != null) goo.sprite.killAndErase();
		int exit = Dungeon.level.exit();
		if (Dungeon.level.map[exit] == Terrain.LOCKED_EXIT) {
			Level.set( exit, Terrain.UNLOCKED_EXIT );
			GameScene.updateMap( exit );
		}
	}

	private static void openRatKingRoom() {
		Room room = ((RegularLevel) Dungeon.level).room( RatKingRoom.class );
		if (room == null) return;
		for (int x = room.left; x <= room.right; x++) {
			for (int y = room.top; y <= room.bottom; y++) {
				int cell = Dungeon.level.pointToCell( new Point( x, y ) );
				if (Dungeon.level.map[cell] == Terrain.SECRET_DOOR) Dungeon.level.discover( cell );
			}
		}
	}

	private static boolean meetGorgon() {
		GorgonMerchant keeper = find( GorgonMerchant.class );
		if (keeper == null || keeper.revealed()) return false;
		int cell = shopCell( keeper );
		if (cell >= 0) CellMove.place( cell );
		keeper.revealAndFight();
		return keeper.revealed();
	}

	//물건이 없는 칸 중 상인에게서 가장 먼 칸
	private static int shopCell( GorgonMerchant keeper ) {
		int best = -1, bare = -1;
		for (int cell = 0; cell < Dungeon.level.length(); cell++) {
			if (!free( cell ) || !keeper.inShop( cell )) continue;
			if (farther( cell, best, keeper.pos )) best = cell;
			if (Dungeon.level.heaps.get( cell ) == null && farther( cell, bare, keeper.pos )) bare = cell;
		}
		return bare >= 0 ? bare : best;
	}

	private static boolean farther( int cell, int than, int from ) {
		return than < 0 || Dungeon.level.trueDistance( cell, from ) > Dungeon.level.trueDistance( than, from );
	}

	private static boolean meetMoirai() {
		if (!(Dungeon.level instanceof CityLevel)) return false;
		CityLevel city = (CityLevel) Dungeon.level;
		if (!city.fulfilFate()) return false;
		Room room = city.room( city.fateKept()[0] );
		for (int cell = 0; cell < city.length(); cell++) {
			if (free( cell ) && city.room( cell ) == room) {
				//방 안을 밟으면 층이 다음 행동 뒤에 영웅을 옮긴다
				CellMove.place( cell );
				return true;
			}
		}
		return false;
	}

	private boolean meetSisyphus() {
		LevelTransition up = transition( Dungeon.level, LevelTransition.Type.REGULAR_ENTRANCE );
		if (!(Dungeon.level instanceof BreweryLevel) || up == null) return false;
		Statistics.sisyphusClimb = Sisyphus.TOP_DEPTH;
		give( new ThrowingStone() );
		if (!hasItem()) return warnFullBag();
		return Dungeon.level.activateTransition( Dungeon.hero, up );
	}

	private boolean enterMine() {
		LevelTransition mine = mineEntrance( Dungeon.level );
		if (!(Dungeon.level instanceof CavesLevel) || mine == null) return false;
		PangaionLevel.forcedQuartz = boss == Boss.PANGAION_QUARTZ;
		give( ThracianPickaxe.from( new Pickaxe() ) );
		if (!hasItem()) return warnFullBag();
		return Dungeon.level.activateTransition( Dungeon.hero, mine );
	}

	private static LevelTransition mineEntrance( Level level ) {
		return transition( level, LevelTransition.Type.BRANCH_EXIT );
	}

	//Level.getTransition()은 그 종류가 없으면 다른 계단을 돌려준다
	private static LevelTransition transition( Level level, LevelTransition.Type type ) {
		LevelTransition found = level.getTransition( type );
		return found != null && found.type == type ? found : null;
	}

	private void give( Item item ) {
		if (hasItem()) return;
		if (!item.collect()) Dungeon.level.drop( item, Dungeon.hero.pos ).sprite.drop();
	}

	private boolean hasItem() {
		Class<? extends Item> needed = boss == Boss.SISYPHUS ? ThrowingStone.class : ThracianPickaxe.class;
		return Dungeon.hero.belongings.getItem( needed ) != null;
	}

	//받지 못한 물건은 발밑에 떨어져 있다
	private static boolean warnFullBag() {
		GLog.w( Messages.get( WndDebugHiddenBoss.class, "meet_bag_full" ) );
		return true;
	}

	private static boolean meetAion() {
		if (!(Dungeon.level instanceof LastLevel)) return false;
		giveAmulet();
		Aion.begin();
		return true;
	}

	public static void giveAmulet() {
		Hero hero = Dungeon.hero;
		if (hero.belongings.getItem( Amulet.class ) != null) return;
		Item amulet = null;
		for (Heap heap : new ArrayList<>( Dungeon.level.heaps.valueList() )) {
			for (Item item : heap.items.toArray( new Item[0] )) {
				if (!(item instanceof Amulet)) continue;
				heap.remove( item );
				amulet = item;
			}
		}
		if (amulet == null) amulet = new Amulet();
		if (!amulet.collect()) {
			Heap heap = Dungeon.level.drop( amulet, ((LastLevel) Dungeon.level).amuletPos() );
			if (heap.sprite != null) heap.sprite.drop();
		}
	}

	private static final String BOSS = "boss";
	private static final String DEPTH = "depth";
	private static final String BRANCH = "branch";
	private static final String REBUILT = "rebuilt";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( BOSS, boss );
		bundle.put( DEPTH, depth );
		bundle.put( BRANCH, branch );
		bundle.put( REBUILT, rebuilt );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		boss = bundle.getEnum( BOSS, Boss.class );
		depth = bundle.getInt( DEPTH );
		branch = bundle.getInt( BRANCH );
		rebuilt = bundle.getBoolean( REBUILT );
	}
}
