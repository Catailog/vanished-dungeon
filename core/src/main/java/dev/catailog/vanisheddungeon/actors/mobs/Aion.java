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
import dev.catailog.vanisheddungeon.Legacy;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.AionShadows;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Light;
import dev.catailog.vanisheddungeon.actors.buffs.Paralysis;
import dev.catailog.vanisheddungeon.actors.buffs.Roots;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.AionPlateMarker;
import dev.catailog.vanisheddungeon.effects.TargetedCell;
import dev.catailog.vanisheddungeon.effects.particles.ShadowParticle;
import dev.catailog.vanisheddungeon.items.PocketWatch;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfTeleportation;
import dev.catailog.vanisheddungeon.journal.Document;
import dev.catailog.vanisheddungeon.items.wands.WandOfBlastWave;
import dev.catailog.vanisheddungeon.levels.LastLevel;
import dev.catailog.vanisheddungeon.mechanics.Ballistica;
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
import java.util.List;

public class Aion extends Mob {

	private static final int FIGHT_VIEW_DISTANCE = 20;
	private static final float RETURN_DELAY = 0f;

	private static final int[] PHASE_FLOORS = { 60, 30 };
	//슬롯 = (페이즈 - 1) * 3 + 페이즈 내 기준선 순번
	private static final int[][] THRESHOLDS = { { 85, 75, 65 }, { 55, 45, 35 }, { 25, 15, 5 } };

	private static final int REWIND_TURNS = 5;
	private static final int REWIND_CHARGE_TURNS = 7;
	private static final int[] PLATE_STEPS = { 4, 5, 6 };
	private static final float ROCKFALL_CELL_CHANCE = 0.3f;
	private static final float ROCKFALL_DELAY = 1f;
	private static final int[] ROCKFALL_TURNS = { 0, 3 };
	private static final int MAX_REWINDS = 3;

	private int phase = 1;
	private boolean[] spent = new boolean[9];
	private int rewinds = 0;

	private final ArrayDeque<AionSnapshot> history = new ArrayDeque<>();
	//남은 충전 턴, 시전 중이 아니면 0. 저장 안 함: 불러온 세이브엔 시전이 없음
	private int castTurns = 0;
	private int plateCell = -1;
	private AionPlateMarker plateMarker;
	private ArrayList<Integer> lastRocks = new ArrayList<>();
	private float rocksUntil = 0;
	private AionSnapshot rewindTarget;

	private static final int AFTERIMAGE_FIRST_LAG = 1;
	public static final int MAX_AFTERIMAGES = 4;
	private static final int MAX_GEARS = 3;
	private static final float ECHO_SHARE = 0.25f;

	//저장 안 함: 불러온 세이브엔 시전이 없고 레벨에 남은 그림자는 사라짐
	private boolean gearRunning = false;
	private final ArrayList<AionGear> activeGears = new ArrayList<>();
	private int gearCasts = 0;
	private int afterimageCount = 0;
	private final ArrayList<AionAfterimage> afterimages = new ArrayList<>();
	private final ArrayList<Integer> trail = new ArrayList<>();

	private static final int PUSH_DISTANCE = 3;
	private static final int PARALYSIS_TURNS = 3;
	static final int FF_CHARGE_TURNS = 6;
	//걷는 데 필요한 것보다 하나 더, 아이온이 태엽을 돌아가야 할 수 있어서
	private static final int FF_SLACK_ACTIONS = 1;

	private static final int CAST_REWIND = 1;
	private static final int CAST_FAST_FORWARD = 2;
	private int castKind = 0;
	private AionGear fastForwardGear;
	private int fastForwardActions = 0;
	private int freeActionsLeft = 0;

	private boolean holdTurn = false;

	{
		spriteClass = AionSprite.class;

		HP = HT = Dungeon.isChallenged( Challenges.STRONGER_BOSSES ) ? 600 : 400;
		EXP = 60;
		defenseSkill = 25;

		properties.add( Property.BOSS );

		viewDistance = FIGHT_VIEW_DISTANCE;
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

	private boolean busy() {
		return casting() || gearRunning;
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
		return busy() || super.isInvulnerable( effect );
	}

	//한 번 맞아도 체력이 그 문턱을 넘지 못함(cappedDamage 참조). 그래서 모든 문턱에 정확히 닿아
	//패턴이 시전되고, 아무리 세게 맞아도 건너뛰지 않음
	static int nextThresholdHp( int hp, int ht ) {
		int best = -1;
		for (int[] phaseThresholds : THRESHOLDS) {
			for (int percent : phaseThresholds) {
				int at = percent * ht / 100;
				if (at < hp && at > best) best = at;
			}
		}
		return best;
	}

	//페이즈를 앞으로 진행(보스가 아무리 회복해도 되돌리지 않음)
	static int cappedDamage( int hp, int ht, int dmg ) {
		int floor = nextThresholdHp( hp, ht );
		return floor < 0 ? dmg : Math.min( dmg, hp - floor );
	}

	@Override
	public void damage( int dmg, Object src ) {
		int floor = nextThresholdHp( HP, HT );
		super.damage( cappedDamage( HP, HT, dmg ), src );
		//타격이 들어오는 길에 바꾸는 다른 효과도 체력을 기준선 아래로 못 깎아야 함
		if (floor >= 0 && isAlive() && HP < floor) HP = floor;
		if (isAlive()) onHealthChanged( true );
	}

	@Override
	protected Char chooseEnemy() {
		if (!gearRunning) return super.chooseEnemy();

		for (AionAfterimage image : afterimages) {
			if (image != null && image.isAlive() && canAttack( image )) return image;
		}

		Char nearest = Dungeon.hero;
		int nearestDistance = Dungeon.level.distance( pos, nearest.pos );
		for (AionAfterimage image : afterimages) {
			if (image == null || !image.isAlive()) continue;
			int distance = Dungeon.level.distance( pos, image.pos );
			if (distance < nearestDistance) {
				nearest = image;
				nearestDistance = distance;
			}
		}
		return nearest;
	}

	@Override
	protected void spend( float time ) {
		if (freeActionsLeft > 0) return;
		super.spend( time );
	}

	@Override
	protected boolean act() {
		state = HUNTING;
		if (freeActionsLeft > 0) {
			freeActionsLeft--;
			return super.act();
		}
		history.addLast( new AionSnapshot( Dungeon.hero, this ) );
		while (history.size() > REWIND_TURNS + 1) history.removeFirst();

		if (holdTurn) {
			holdTurn = false;
			spend( TICK );
			return true;
		}

		if (casting()) {
			spend( TICK );
			castTurns--;
			if (castKind == CAST_REWIND) onChargeTurn();
			if (castTurns <= 0) {
				if (castKind == CAST_REWIND) executeRewind();
				else executeFastForward();
			}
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
		if (deepest < 0 || !mayCast || busy()) return;
		final int slot = deepest;

		for (int i = 0; i <= deepest; i++) spent[(phase - 1) * 3 + i] = true;

		//기준선을 넘긴 타격의 처리가 끝난 뒤 시전 시작
		Actor.add( new Actor() {
			{
				actPriority = VFX_PRIO;
			}

			@Override
			protected boolean act() {
				Actor.remove( this );
				cast( slot );
				return true;
			}
		} );
	}

	private void cast( int slot ) {
		if (!isAlive() || busy()) return;
		switch (phase) {
			case 1:
				startRewind( slot );
				break;
			case 2:
				startAfterimages();
				break;
			case 3:
				startFastForward();
				break;
			default:
				break;
		}
	}

	private void startRewind( int slot ) {
		rewindTarget = history.isEmpty() ? new AionSnapshot( Dungeon.hero, this ) : history.getFirst();
		castTurns = REWIND_CHARGE_TURNS;
		castKind = CAST_REWIND;

		if (sprite != null) ((AionSprite) sprite).charge( true );
		triggerRockfall();
		showPlate( PLATE_STEPS[Math.min( slot, PLATE_STEPS.length - 1 )] );

		Dungeon.hero.interrupt();
		yell( Messages.get( this, "rewind_cast" ) );
		GLog.w( Messages.get( this, "plate" ) );
	}

	private void onChargeTurn() {
		int elapsed = REWIND_CHARGE_TURNS - castTurns;
		for (int turn : ROCKFALL_TURNS) {
			if (turn == elapsed && turn > 0 && castTurns > 0) triggerRockfall();
		}
	}

	private void showPlate( int steps ) {
		plateCell = pickPlateCell( steps );
		if (plateCell != -1 && sprite != null && sprite.parent != null) {
			plateMarker = new AionPlateMarker( plateCell );
			sprite.parent.add( plateMarker );
		}
	}

	private int pickPlateCell( int steps ) {
		PathFinder.buildDistanceMap( Dungeon.hero.pos, Dungeon.level.passable, steps );
		for (boolean avoidRocks : new boolean[]{ true, false }) {
			for (int distance = steps; distance >= 1; distance--) {
				ArrayList<Integer> cells = new ArrayList<>();
				for (int cell = 0; cell < Dungeon.level.length(); cell++) {
					if (!LastLevel.inArena( cell ) || PathFinder.distance[cell] != distance) continue;
					if (Actor.findChar( cell ) != null || (avoidRocks && lastRocks.contains( cell ))) continue;
					cells.add( cell );
				}
				if (!cells.isEmpty()) return Random.element( cells );
			}
		}
		return -1;
	}

	private void triggerRockfall() {
		lastRocks = new ArrayList<>();
		rocksUntil = Actor.now() + ROCKFALL_DELAY;
		Dungeon.hero.interrupt();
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
		lastRocks = cells;

		for (int cell : cells) {
			if (sprite != null && sprite.parent != null) {
				sprite.parent.add( new TargetedCell( cell, 0xFF0000, 1f ) );
			}
		}
		Buff.append( this, AionRockfall.class, ROCKFALL_DELAY ).setRockPositions( cells );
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
		castKind = 0;
		plateCell = -1;
		rewindTarget = null;
		if (plateMarker != null) {
			plateMarker.remove();
			plateMarker = null;
		}
		if (sprite != null) ((AionSprite) sprite).charge( false );
	}

	private void startAfterimages() {
		ArrayList<AionGear> gears = pickGears( Math.min( MAX_GEARS, gearCasts + 1 ) );
		if (gears.isEmpty()) return;
		gearCasts++;

		activeGears.clear();
		activeGears.addAll( gears );
		gearRunning = true;
		for (AionGear gear : gears) gear.spin( true );

		afterimageCount = Math.min( MAX_AFTERIMAGES, 1 + rewinds );
		afterimages.clear();
		for (int i = 0; i < afterimageCount; i++) afterimages.add( null );
		trail.clear();
		trail.add( Dungeon.hero.pos );

		Dungeon.hero.interrupt();
		yell( Messages.get( this, "afterimage_cast" ) );
		GLog.w( Messages.get( this, "gear_on" ) );
	}

	private ArrayList<AionGear> pickGears( int count ) {
		ArrayList<AionGear> gears = new ArrayList<>();
		for (Mob mob : Dungeon.level.mobs) {
			if (mob instanceof AionGear) gears.add( (AionGear) mob );
		}
		ArrayList<AionGear> picked = new ArrayList<>();
		while (picked.size() < count && !gears.isEmpty()) {
			picked.add( gears.remove( Random.Int( gears.size() ) ) );
		}
		return picked;
	}

	static int afterimageCell( List<Integer> trail, int index ) {
		if (trail.size() - 1 < AFTERIMAGE_FIRST_LAG) return -1;
		int at = trail.size() - 1 - (AFTERIMAGE_FIRST_LAG + index);
		return trail.get( Math.max( at, 0 ) );
	}

	private void followHero() {
		int cell = Dungeon.hero.pos;
		if (trail.get( trail.size() - 1 ) == cell) return;
		trail.add( cell );

		for (int i = 0; i < afterimageCount; i++) {
			int at = afterimageCell( trail, i );
			if (at == -1) continue;
			Char other = Actor.findChar( at );
			if (other != null && !(other instanceof AionAfterimage)) continue;

			AionAfterimage image = afterimages.get( i );
			if (image == null) {
				image = new AionAfterimage();
				image.pos = at;
				GameScene.add( image );
				CellEmitter.get( at ).burst( ShadowParticle.CURSE, 6 );
				afterimages.set( i, image );
			} else {
				image.follow( at );
			}
		}
	}

	private void stopGear( AionGear gear ) {
		if (!gearRunning || !activeGears.remove( gear )) return;
		gear.spin( false );
		if (!activeGears.isEmpty()) return;

		gearRunning = false;
		removeAfterimages();
		trail.clear();

		sendHero( cellNearCentre() );
		yell( Messages.get( this, "gear_stopped" ) );
	}

	private void removeAfterimages() {
		for (AionAfterimage image : afterimages) {
			if (image != null) image.vanish();
		}
		afterimages.clear();
		afterimageCount = 0;
	}

	private static int cellNearCentre() {
		int best = LastLevel.ARENA_CENTER;
		int bestDistance = Integer.MAX_VALUE;
		for (int cell = 0; cell < Dungeon.level.length(); cell++) {
			if (!LastLevel.inArena( cell ) || !Dungeon.level.passable[cell] || Actor.findChar( cell ) != null) continue;
			int distance = Dungeon.level.distance( cell, LastLevel.ARENA_CENTER );
			if (distance < bestDistance) {
				best = cell;
				bestDistance = distance;
			}
		}
		return best;
	}

	private static void clearHelpers() {
		for (Mob mob : new ArrayList<>( Dungeon.level.mobs )) {
			if (mob instanceof AionAfterimage) {
				((AionAfterimage) mob).vanish();
			} else if (mob instanceof AionGear) {
				((AionGear) mob).vanish();
			}
		}
	}

	private void startFastForward() {
		Hero hero = Dungeon.hero;
		int distanceBefore = Dungeon.level.distance( pos, hero.pos );

		boolean collided = true;
		Ballistica away = new Ballistica( pos, hero.pos, Ballistica.WONT_STOP );
		int at = away.path.indexOf( hero.pos );
		if (at >= 0 && at + 1 < away.path.size()) {
			Ballistica trajectory = new Ballistica( hero.pos, away.path.get( at + 1 ), Ballistica.MAGIC_BOLT );
			int dist = Math.min( trajectory.dist, PUSH_DISTANCE );
			if (dist > 0 && Actor.findChar( trajectory.path.get( dist ) ) != null) dist--;
			if (dist > 0 && !hero.rooted) {
				collided = dist < PUSH_DISTANCE;
				WandOfBlastWave.throwChar( hero, trajectory, PUSH_DISTANCE, false, false, this );
			}
		}

		ArrayList<AionGear> picked = pickGears( 1 );
		fastForwardGear = picked.isEmpty() ? null : picked.get( 0 );
		if (fastForwardGear != null) fastForwardGear.spin( true );

		fastForwardActions = freeActions( distanceBefore + PUSH_DISTANCE );
		castTurns = FF_CHARGE_TURNS;
		castKind = CAST_FAST_FORWARD;
		if (sprite != null) ((AionSprite) sprite).charge( true );

		hero.interrupt();
		yell( Messages.get( this, "fastforward_cast" ) );
		GLog.w( Messages.get( this, "fastforward_gear" ) );
		if (collided) {
			Buff.prolong( hero, Paralysis.class, PARALYSIS_TURNS );
			GLog.n( Messages.get( this, "collide" ) );
		}
	}

	//영웅이 밀쳐진 뒤 아이온과 이만큼 떨어져 있을 때 시전이 아이온에게 주는 행동 수
	//충전 내내 걸어 도망친 영웅은 거리 + FF_CHARGE_TURNS칸 떨어져 있음
	//옆에 서려면 거리 + FF_CHARGE_TURNS - 1걸음, 때리려면 행동 하나 더
	static int freeActions( int distance ) {
		return distance + FF_CHARGE_TURNS + FF_SLACK_ACTIONS;
	}

	private void executeFastForward() {
		AionGear gear = fastForwardGear;
		fastForwardGear = null;
		int actions = fastForwardActions;
		endCast();
		if (gear != null) gear.spin( false );

		Dungeon.hero.interrupt();
		yell( Messages.get( this, "fastforward_done" ) );
		GLog.n( Messages.get( this, "fastforward_hasted" ) );

		freeActionsLeft = actions;
	}

	private void cancelFastForward() {
		AionGear gear = fastForwardGear;
		fastForwardGear = null;
		endCast();
		if (gear != null) gear.spin( false );
		yell( Messages.get( this, "fastforward_cancel" ) );
	}

	private void onStep( Char ch ) {
		if (ch == Dungeon.hero && gearRunning) followHero();
		if (ch.flying) return;
		if (ch == Dungeon.hero && casting() && ch.pos == plateCell) cancelRewind();
	}

	public static void onCellOccupied( Char ch ) {
		Aion boss = live();
		if (boss != null) boss.onStep( ch );
	}

	static void onGearStopped( AionGear gear ) {
		Aion boss = live();
		if (boss == null) return;
		if (boss.fastForwardGear == gear) boss.cancelFastForward();
		else if (boss.activeGears.contains( gear )) boss.stopGear( gear );
	}

	static void onAfterimageStruck( int dmg, Aion boss ) {
		GLog.n( Messages.get( Aion.class, "afterimage_hit" ) );
		Hero hero = Dungeon.hero;

		int magic = Math.round( dmg * ECHO_SHARE );
		int physical = Math.max( 0, dmg - magic - hero.drRoll() );
		if (physical > 0) hero.damage( physical, boss );
		if (hero.isAlive() && magic > 0) hero.damage( magic, new TimeEcho() );
		if (!hero.isAlive()) {
			Dungeon.fail( Aion.class );
			GLog.n( Messages.get( Aion.class, "afterimage_kill" ) );
		}
	}

	//그림자에 맞은 타격 중 마법 부분을 저항이 구별할 수 있게 하려고 씀
	public static class TimeEcho {}

	public static void avoidRocks( boolean[] passable ) {
		Aion boss = live();
		if (boss == null || Actor.now() >= boss.rocksUntil) return;
		for (int cell : boss.lastRocks) {
			if (cell != Dungeon.hero.pos) passable[cell] = false;
		}
	}

	public static int shadowCount() {
		Aion boss = live();
		return boss == null ? 0 : Math.min( MAX_AFTERIMAGES, 1 + boss.rewinds );
	}

	static boolean afterimagesWanted() {
		Aion boss = live();
		return boss != null && boss.gearRunning;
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
		Document.unlock( Document.AION_HINTS );

		Aion boss = new Aion();
		boss.pos = LastLevel.ARENA_CENTER;
		boss.state = boss.HUNTING;
		boss.holdTurn = true;
		GameScene.add( boss );
		Buff.affect( boss, AionShadows.class );

		for (int i = 0; i < LastLevel.GEAR_COUNT; i++) {
			AionGear gear = new AionGear();
			gear.pos = LastLevel.gearCell( i );
			GameScene.add( gear );
		}

		//시야 거리를 먼저 설정. 영웅이 도착하면서 둘러보는데, 안 하면 다음 걸음까지 마지막 층의 평소 몇 칸만 보임
		onFightEntered();
		sendHero( LastLevel.ARENA_HERO_START );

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
		clearHelpers();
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
		clearHelpers();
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
		Legacy.onHiddenBossSlain( Aion.class );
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
