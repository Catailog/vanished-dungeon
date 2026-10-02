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

package dev.catailog.vanisheddungeon.actors.mobs;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Challenges;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Light;
import dev.catailog.vanisheddungeon.actors.buffs.Paralysis;
import dev.catailog.vanisheddungeon.actors.buffs.Roots;
import dev.catailog.vanisheddungeon.effects.TargetedCell;
import dev.catailog.vanisheddungeon.items.PocketWatch;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfTeleportation;
import dev.catailog.vanisheddungeon.levels.LastLevel;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.AionSprite;
import dev.catailog.vanisheddungeon.ui.BossHealthBar;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayDeque;
import java.util.ArrayList;

public class Aion extends Mob {

	private static final int FIGHT_VIEW_DISTANCE = 12;
	private static final float RETURN_DELAY = 3f;

	private static final int[] PHASE_FLOORS = { 60, 30 };
	//슬롯 = (페이즈 - 1) * 3 + 페이즈 내 기준선 순번
	private static final int[][] THRESHOLDS = { { 85, 75, 65 }, { 55, 45, 35 }, { 25, 15, 5 } };

	private static final int REWIND_TURNS = 5;
	private static final int REWIND_CHARGE_TURNS = 7;
	private static final int PLATE_REACH = 6;
	private static final int PLATE_MIN_REACH = 3;
	private static final int PLATE_COLOR = 0x66FFFF;
	private static final int MAX_REWINDS = 3;
	private static final float ROCKFALL_CELL_CHANCE = 0.3f;

	private int phase = 1;
	private boolean[] spent = new boolean[9];
	private int rewinds = 0;

	private final ArrayDeque<AionSnapshot> history = new ArrayDeque<>();
	//남은 충전 턴, 시전 중이 아니면 0. 저장 안 함: 불러온 세이브엔 시전이 없음
	private int castTurns = 0;
	private int plateCell = -1;
	private TargetedCell plateMarker;
	private AionSnapshot rewindTarget;

	{
		spriteClass = AionSprite.class;

		HP = HT = Dungeon.isChallenged( Challenges.STRONGER_BOSSES ) ? 600 : 400;
		EXP = 60;
		defenseSkill = 25;

		properties.add( Property.BOSS );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 20, 30 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 32;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 12 );
	}

	private boolean casting() {
		return castTurns > 0;
	}

	int phase() {
		return phase;
	}

	//주어진 체력보다 낮은 문턱 중 가장 높은 것(체력값). 체력이 모든 문턱 아래면 -1
	boolean thresholdSpent( int slot ) {
		return spent[slot];
	}

	@Override
	public boolean isInvulnerable( Class effect ) {
		return casting() || super.isInvulnerable( effect );
	}

	@Override
	public void damage( int dmg, Object src ) {
		super.damage( dmg, src );
		if (isAlive()) onHealthChanged( true );
	}

	@Override
	protected boolean act() {
		history.addLast( new AionSnapshot( Dungeon.hero, this ) );
		while (history.size() > REWIND_TURNS + 1) history.removeFirst();

		if (casting()) {
			spend( TICK );
			castTurns--;
			if (castTurns <= 0) executeRewind();
			return true;
		}
		return super.act();
	}

	void onHealthChanged( boolean mayCast ) {
		int reached = HP * 100 <= PHASE_FLOORS[1] * HT ? 3 : HP * 100 <= PHASE_FLOORS[0] * HT ? 2 : 1;
		if (reached > phase) phase = reached;

		int[] thresholds = THRESHOLDS[phase - 1];
		int deepest = -1;
		for (int i = 0; i < thresholds.length; i++) {
			int slot = (phase - 1) * 3 + i;
			if (HP * 100 > thresholds[i] * HT) {
				spent[slot] = false;
			} else if (!spent[slot]) {
				deepest = i;
			}
		}
		if (deepest < 0 || !mayCast || casting()) return;

		for (int i = 0; i <= deepest; i++) spent[(phase - 1) * 3 + i] = true;

		//기준선을 넘긴 타격의 처리가 끝난 뒤 시전 시작
		Actor.add( new Actor() {
			{
				actPriority = VFX_PRIO;
			}

			@Override
			protected boolean act() {
				Actor.remove( this );
				cast();
				return true;
			}
		} );
	}

	private void cast() {
		if (!isAlive() || casting()) return;
		switch (phase) {
			case 1:
				startRewind();
				break;
			default:
				break;
		}
	}

	private void startRewind() {
		rewindTarget = history.isEmpty() ? new AionSnapshot( Dungeon.hero, this ) : history.getFirst();
		castTurns = REWIND_CHARGE_TURNS;
		plateCell = pickPlateCell();

		if (sprite != null) {
			((AionSprite) sprite).charge( true );
			if (plateCell != -1 && sprite.parent != null) {
				plateMarker = new TargetedCell( plateCell, PLATE_COLOR, REWIND_CHARGE_TURNS );
				sprite.parent.add( plateMarker );
			}
		}
		triggerRockfall();

		Dungeon.hero.interrupt();
		yell( Messages.get( this, "rewind_cast" ) );
		GLog.w( Messages.get( this, "plate" ) );
	}

	private int pickPlateCell() {
		PathFinder.buildDistanceMap( Dungeon.hero.pos, Dungeon.level.passable, PLATE_REACH );
		ArrayList<Integer> far = new ArrayList<>();
		ArrayList<Integer> near = new ArrayList<>();
		for (int cell = 0; cell < Dungeon.level.length(); cell++) {
			if (!LastLevel.inArena( cell )) continue;
			int distance = PathFinder.distance[cell];
			if (distance == 0 || distance == Integer.MAX_VALUE || Actor.findChar( cell ) != null) continue;
			(distance >= PLATE_MIN_REACH ? far : near).add( cell );
		}
		if (!far.isEmpty()) return Random.element( far );
		if (!near.isEmpty()) return Random.element( near );
		return -1;
	}

	private void triggerRockfall() {
		int safeCell;
		do {
			safeCell = Dungeon.hero.pos + PathFinder.NEIGHBOURS8[Random.Int( 8 )];
		} while (Dungeon.level.solid[safeCell]);

		boolean[] zone = ((LastLevel) Dungeon.level).arenaZone();
		ArrayList<Integer> cells = new ArrayList<>();
		for (int cell = 0; cell < zone.length; cell++) {
			if (zone[cell] && cell != safeCell && cell != pos && Random.Float() < ROCKFALL_CELL_CHANCE) {
				cells.add( cell );
			}
		}
		if (cells.isEmpty()) return;

		for (int cell : cells) {
			if (sprite != null && sprite.parent != null) {
				sprite.parent.add( new TargetedCell( cell, 0xFF0000, 1f ) );
			}
		}
		Buff.append( this, AionRockfall.class, 1f ).setRockPositions( cells );
	}

	public static class AionRockfall extends DelayedRockFall {

		@Override
		public void affectChar( Char ch ) {
			if (ch instanceof Aion) return;
			ch.damage( Random.NormalIntRange( 15, 25 ), this );
			if (ch.isAlive()) {
				Buff.prolong( ch, Paralysis.class, 3 );
			} else if (ch == Dungeon.hero) {
				Dungeon.fail( Aion.class );
				GLog.n( Messages.get( Aion.class, "rockfall_kill" ) );
			}
		}
	}

	private void executeRewind() {
		AionSnapshot target = rewindTarget;
		endCast();
		if (target == null) return;

		target.restore( Dungeon.hero, this );
		rewinds = Math.min( rewinds + 1, MAX_REWINDS );
		history.clear();
		onHealthChanged( false );

		GameScene.flash( 0x6699FFFF );
		Sample.INSTANCE.play( Assets.Sounds.TELEPORT );
		GLog.w( Messages.get( this, "rewind_done" ) );
	}

	private void cancelRewind() {
		endCast();
		yell( Messages.get( this, "rewind_cancel" ) );
	}

	private void endCast() {
		castTurns = 0;
		plateCell = -1;
		rewindTarget = null;
		if (plateMarker != null) {
			plateMarker.time = 0;
			plateMarker = null;
		}
		if (sprite != null) ((AionSprite) sprite).charge( false );
	}

	private void onStep( Char ch ) {
		if (ch.flying) return;
		if (ch == Dungeon.hero && casting() && ch.pos == plateCell) cancelRewind();
	}

	public static void onCellOccupied( Char ch ) {
		Aion boss = live();
		if (boss != null) boss.onStep( ch );
	}

	private static Aion live() {
		if (Dungeon.level == null) return null;
		for (Mob m : Dungeon.level.mobs) {
			if (m instanceof Aion && m.isAlive()) return (Aion) m;
		}
		return null;
	}

	public static boolean fightActive() {
		return live() != null;
	}

	public static boolean[] fightRoom() {
		Aion boss = live();
		if (boss == null || !(Dungeon.level instanceof LastLevel)) return null;
		return ((LastLevel) Dungeon.level).arenaZone();
	}

	public static void begin() {
		if (!(Dungeon.level instanceof LastLevel) || fightActive()) return;

		LastLevel level = (LastLevel) Dungeon.level;
		if (!level.hasArena()) return;

		level.revealArena();

		Aion boss = new Aion();
		boss.pos = LastLevel.ARENA_CENTER;
		boss.state = boss.HUNTING;
		GameScene.add( boss );

		sendHero( LastLevel.ARENA_HERO_START );

		//시야 거리를 먼저 설정. 영웅이 도착하면서 둘러보는데, 안 하면 다음 걸음까지 마지막 층의 평소 몇 칸만 보임
		onFightEntered();
		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				playMusic();
			}
		} );

		Dungeon.hero.interrupt();
		Dungeon.hero.checkVisibleMobs();

		Camera.main.shake( 3, 0.5f );
		GLog.n( Messages.get( Aion.class, "begin" ) );
		boss.yell( Messages.get( boss, "intro" ) );
	}

	//싸움이 화면에 있는 동안 항상 참이어야 하는 설정 모음
	//저장되지 않아서 싸움 중 세이브를 불러온 뒤에도 다시 실행함
	public static void onFightEntered() {
		Aion boss = live();
		if (boss == null) return;

		Dungeon.level.seal();
		BossHealthBar.assignBoss( boss );
		Dungeon.hero.viewDistance = Math.max( Dungeon.hero.viewDistance, FIGHT_VIEW_DISTANCE );
	}

	public static void endFightForGood() {
		Aion boss = live();
		if (boss == null) return;

		Statistics.aionDone = true;
		Dungeon.level.mobs.remove( boss );
		Actor.remove( boss );
		Dungeon.level.unseal();
	}

	public static void playMusic() {
		Music.INSTANCE.play( Assets.Music.HALLS_BOSS, true );
	}

	private static void restoreHeroView() {
		Light light = Dungeon.hero.buff( Light.class );
		Dungeon.hero.viewDistance = light == null
				? Dungeon.level.viewDistance
				: Math.max( Light.DISTANCE, Dungeon.level.viewDistance );
	}

	//순간이동 주문서와 같은 동작인데, 도착지까지 걸어갈 수 있는지 검사는 뺌
	//아레나는 어디와도 이어지지 않아서
	private static void sendHero( int cell ) {
		ScrollOfTeleportation.appear( Dungeon.hero, cell );
		Dungeon.level.occupyCell( Dungeon.hero );
		Buff.detach( Dungeon.hero, Roots.class );
		Dungeon.observe();
		GameScene.updateFog();
	}

	@Override
	public void die( Object cause ) {
		Statistics.aionDone = true;

		GameScene.bossSlain();
		super.die( cause );

		Dungeon.level.unseal();

		Actor.addDelayed( new Actor() {
			{
				actPriority = VFX_PRIO;
			}

			@Override
			protected boolean act() {
				Actor.remove( this );
				returnHero();
				return true;
			}
		}, RETURN_DELAY );

		GLog.p( Messages.get( this, "victory" ) );
		yell( Messages.get( this, "defeated" ) );
	}

	private static void returnHero() {
		sendHero( LastLevel.AMULET_POS );
		Dungeon.level.drop( new PocketWatch(), LastLevel.AMULET_POS ).sprite.drop();
		restoreHeroView();
		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				Music.INSTANCE.end();
			}
		} );
	}

	private static final String PHASE = "phase";
	private static final String SPENT = "spent";
	private static final String REWINDS = "rewinds";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( PHASE, phase );
		bundle.put( SPENT, spent );
		bundle.put( REWINDS, rewinds );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		phase = Math.max( 1, bundle.getInt( PHASE ) );
		boolean[] storedSpent = bundle.getBooleanArray( SPENT );
		if (storedSpent != null && storedSpent.length == spent.length) spent = storedSpent;
		rewinds = bundle.getInt( REWINDS );
		BossHealthBar.assignBoss( this );
	}
}
