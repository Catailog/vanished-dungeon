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
import dev.catailog.vanisheddungeon.actors.AttackSource;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.AionShadows;
import dev.catailog.vanisheddungeon.actors.buffs.AionVigil;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Paralysis;
import dev.catailog.vanisheddungeon.actors.buffs.Roots;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.AionPlateMarker;
import dev.catailog.vanisheddungeon.effects.particles.ShadowParticle;
import dev.catailog.vanisheddungeon.items.Amulet;
import dev.catailog.vanisheddungeon.items.PocketWatch;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfTeleportation;
import dev.catailog.vanisheddungeon.journal.Document;
import dev.catailog.vanisheddungeon.items.wands.WandOfBlastWave;
import dev.catailog.vanisheddungeon.levels.AionLevel;
import dev.catailog.vanisheddungeon.levels.DevouredKingLastLevel;
import dev.catailog.vanisheddungeon.levels.LastLevel;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.AionSprite;
import dev.catailog.vanisheddungeon.ui.BossHealthBar;
import dev.catailog.vanisheddungeon.utils.GLog;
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

	private static final int REWIND_TURNS = 5;
	private static final int REWIND_CHARGE_TURNS = 7;
	//기준선을 넘긴 타격과 같은 턴에 충전이 한 턴 줄어서 영웅이 걸을 수 있는 건 여섯 걸음까지
	private final int[] PLATE_STEPS = Dungeon.isChallenged( Challenges.STRONGER_BOSSES )
			? new int[]{ 5, 6, 6 } : new int[]{ 4, 5, 6 };
	private static final float ROCKFALL_CELL_CHANCE = 0.3f;
	private static final float ROCKFALL_DELAY = 1f;
	private static final int[] ROCKFALL_TURNS = { 0, 3 };
	private static final int MAX_REWINDS = 3;

	private final HiddenBossThresholds thresholds = new HiddenBossThresholds();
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
	private final int FIRST_GEARS = Dungeon.isChallenged( Challenges.STRONGER_BOSSES ) ? 2 : 1;
	private static final float ECHO_SHARE = 0.25f;

	//저장 안 함: 불러온 세이브엔 시전이 없고 레벨에 남은 그림자는 사라짐
	private boolean gearRunning = false;
	private final ArrayList<AionGear> activeGears = new ArrayList<>();
	private int afterimageCount = 0;
	private final ArrayList<AionAfterimage> afterimages = new ArrayList<>();
	private final ArrayList<Integer> trail = new ArrayList<>();

	private static final int PUSH_DISTANCE = 3;
	private static final int PARALYSIS_TURNS = 3;
	static final int FF_CHARGE_TURNS = 6;
	//더 악랄한 보스들에서는 충전만 짧아짐. 행동 수는 그대로라 도망칠 시간이 준 만큼 더 맞음
	private final int FF_CAST_TURNS = Dungeon.isChallenged( Challenges.STRONGER_BOSSES ) ? 5 : FF_CHARGE_TURNS;
	//걷는 데 필요한 것보다 하나 더, 아이온이 태엽을 돌아가야 할 수 있어서
	private static final int FF_SLACK_ACTIONS = 1;

	private static final int CAST_REWIND = 1;
	private static final int CAST_FAST_FORWARD = 2;
	private int castKind = 0;
	private int castSlot = 0;
	//마비로 끊겨 풀린 뒤 예고부터 다시 할 시전. 없으면 0. 시전 중인 것과 달리 저장함
	private int heldKind = 0;
	//끊긴 빨리감기가 영웅을 이미 밀쳤는지. 다시 시작할 때 또 밀치지 않음
	private boolean heldAfterPush = false;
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

		viewDistance = AionLevel.VIEW_DISTANCE;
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
		return casting() || gearRunning || heldKind != 0;
	}

	int phase() {
		return thresholds.phase();
	}

	//슬롯 = (페이즈 - 1) * 3 + 페이즈 내 기준선 순번
	boolean thresholdSpent( int slot ) {
		return thresholds.spent( slot );
	}

	@Override
	public boolean isInvulnerable( Class effect ) {
		return busy() || super.isInvulnerable( effect );
	}

	static int nextThresholdHp( int hp, int ht ) {
		return HiddenBossThresholds.nextThresholdHp( hp, ht );
	}

	static int cappedDamage( int hp, int ht, int dmg ) {
		return HiddenBossThresholds.cappedDamage( hp, ht, dmg );
	}

	//타격이 들어오는 길에 바꾸는 다른 효과도 체력을 기준선 아래로 못 깎아야 함
	@Override
	protected int hpFloor( int dmg, Object src ) {
		int floor = nextThresholdHp( HP, HT );
		return floor >= 0 ? floor : NO_HP_FLOOR;
	}

	@Override
	public float lockedFloorTimePerHealth( boolean strongerBosses ) {
		return strongerBosses ? 1/3f : 1/2f;
	}

	@Override
	public void damage( int dmg, Object src ) {
		super.damage( cappedDamage( HP, HT, dmg ), src );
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

		if (paralysed > 0) {
			if (casting()) holdCast();
		} else if (heldKind != 0) {
			resumeCast();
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
		final int slot = thresholds.update( HP, HT, mayCast && !busy() );
		if (slot < 0) return;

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
		switch (thresholds.phase()) {
			case 1:
				castSlot = slot;
				rewindTarget = history.isEmpty() ? new AionSnapshot( Dungeon.hero, this ) : history.getFirst();
				begin( CAST_REWIND );
				break;
			case 2:
				startAfterimages( slot );
				break;
			case 3:
				begin( CAST_FAST_FORWARD );
				break;
			default:
				break;
		}
	}

	//마비된 채 기준선에 닿았으면 풀릴 때까지 미룸
	private void begin( int kind ) {
		if (paralysed > 0) heldKind = kind;
		else if (kind == CAST_REWIND) startRewind();
		else startFastForward();
	}

	private void holdCast() {
		int kind = castKind;
		AionSnapshot target = rewindTarget;
		AionGear gear = fastForwardGear;
		fastForwardGear = null;
		endCast();
		if (gear != null) gear.spin( false );
		rewindTarget = target;
		heldKind = kind;
		heldAfterPush = kind == CAST_FAST_FORWARD;
	}

	private void resumeCast() {
		int kind = heldKind;
		heldKind = 0;
		if (heldAfterPush) {
			heldAfterPush = false;
			chargeFastForward( Dungeon.level.distance( pos, Dungeon.hero.pos ) );
		} else {
			begin( kind );
		}
	}

	private void startRewind() {
		castTurns = REWIND_CHARGE_TURNS;
		castKind = CAST_REWIND;

		if (sprite != null) ((AionSprite) sprite).charge( true );
		triggerRockfall();
		showPlate( PLATE_STEPS[Math.min( castSlot, PLATE_STEPS.length - 1 )] );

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
		markPlate();
	}

	private void markPlate() {
		if (plateCell != -1 && sprite != null && sprite.parent != null) {
			plateMarker = new AionPlateMarker( plateCell );
			sprite.parent.add( plateMarker );
		}
	}

	//시전하는 동안 화면만 새로 만들면 표시와 준비 동작이 이전 화면과 함께 사라진다
	@Override
	public void updateSpriteState() {
		super.updateSpriteState();
		if (casting() && sprite instanceof AionSprite) ((AionSprite) sprite).charge( true );
		markPlate();
	}

	private int pickPlateCell( int steps ) {
		PathFinder.buildDistanceMap( Dungeon.hero.pos, Dungeon.level.passable, steps );
		for (boolean avoidRocks : new boolean[]{ true, false }) {
			for (int distance = steps; distance >= 1; distance--) {
				ArrayList<Integer> cells = new ArrayList<>();
				for (int cell = 0; cell < Dungeon.level.length(); cell++) {
					if (!AionLevel.inArena( cell ) || PathFinder.distance[cell] != distance) continue;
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
		int safeCell = DelayedRockFall.safeCell();

		boolean[] zone = ((AionLevel) Dungeon.level).arenaZone();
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
				GameScene.targetedCell( cell, 1f );
			}
		}
		Buff.append( this, AionRockfall.class, ROCKFALL_DELAY ).setRockPositions( cells );
	}

	public static class AionRockfall extends DelayedRockFall {

		@Override
		public void affectChar( Char ch ) {
			if (ch instanceof Aion) return;
			ch.damage( Random.NormalIntRange( 15, 25 ), this );
			if (ch.tookLastHit()) {
				Buff.prolong( ch, Paralysis.class, 3 );
			} else if (ch == Dungeon.hero && !ch.isAlive()) {
				Dungeon.fail( Aion.class );
				GLog.n( GLog.MONSTER | GLog.HERO, Messages.get( Aion.class, "rockfall_kill" ) );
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

	private void startAfterimages( int slot ) {
		ArrayList<AionGear> gears = pickGears( Math.min( MAX_GEARS, slot + FIRST_GEARS ) );
		if (gears.isEmpty()) return;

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
		int best = AionLevel.CENTRE;
		int bestDistance = Integer.MAX_VALUE;
		for (int cell = 0; cell < Dungeon.level.length(); cell++) {
			if (!AionLevel.inArena( cell ) || !Dungeon.level.passable[cell] || Actor.findChar( cell ) != null) continue;
			int distance = Dungeon.level.distance( cell, AionLevel.CENTRE );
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

		WandOfBlastWave.throwAway( this, hero, PUSH_DISTANCE, ( ch, moved ) -> {
			Buff.prolong( ch, Paralysis.class, PARALYSIS_TURNS );
			GLog.n( GLog.MONSTER | GLog.HERO, Messages.get( Aion.class, "collide" ) );
		} );

		chargeFastForward( distanceBefore + PUSH_DISTANCE );
	}

	private void chargeFastForward( int distance ) {
		ArrayList<AionGear> picked = pickGears( 1 );
		fastForwardGear = picked.isEmpty() ? null : picked.get( 0 );
		if (fastForwardGear != null) fastForwardGear.spin( true );

		fastForwardActions = freeActions( distance );
		castTurns = FF_CAST_TURNS;
		castKind = CAST_FAST_FORWARD;
		if (sprite != null) ((AionSprite) sprite).charge( true );

		Dungeon.hero.interrupt();
		yell( Messages.get( this, "fastforward_cast" ) );
		GLog.w( Messages.get( this, "fastforward_gear" ) );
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
		GLog.n( GLog.MONSTER | GLog.HERO, Messages.get( Aion.class, "afterimage_hit" ) );
		Hero hero = Dungeon.hero;

		int magic = Math.round( dmg * ECHO_SHARE );
		int physical = Math.max( 0, dmg - magic - hero.drRoll() );
		if (physical > 0) hero.damage( physical, boss );
		if (hero.isAlive() && magic > 0) hero.damage( magic, new TimeEcho( boss ) );
		if (!hero.isAlive()) {
			Dungeon.fail( Aion.class );
			GLog.n( GLog.MONSTER | GLog.HERO, Messages.get( Aion.class, "afterimage_kill" ) );
		}
	}

	//그림자에 맞은 타격 중 마법 부분을 저항이 구별할 수 있게 하려고 씀
	public static class TimeEcho extends AttackSource {
		public TimeEcho( Char attacker ) {
			super( attacker );
		}
	}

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
		if (boss == null || !(Dungeon.level instanceof AionLevel)) return null;
		return ((AionLevel) Dungeon.level).arenaZone();
	}

	//다음 턴에 마지막 층에 있으면 시계가 멈춤. 다른 층에서 턴을 넘기면 다시 0부터 셈
	public static void satisfyCondition() {
		Hero hero = Dungeon.hero;
		if (hero == null || fightActive()) return;
		Statistics.aionDone = false;
		Amulet.beginAscension( hero );
		Buff.affect( hero, AionVigil.class ).callNextTurn();
	}

	public static void begin() {
		if (!(Dungeon.level instanceof LastLevel) || fightActive()) return;

		Document.unlock( Document.AION_HINTS );
		Legacy.onHiddenBossMet( Aion.class );
		noticed = true;

		LastLevel level = (LastLevel) Dungeon.level;
		AionLevel.enter( level.amuletPos(), Dungeon.branch, level instanceof DevouredKingLastLevel );
	}

	public static void place( AionLevel level ) {
		Aion boss = new Aion();
		boss.pos = AionLevel.CENTRE;
		boss.state = boss.HUNTING;
		boss.holdTurn = true;
		level.mobs.add( boss );
		Buff.affect( boss, AionShadows.class );

		for (int i = 0; i < AionLevel.GEAR_COUNT; i++) {
			AionGear gear = new AionGear();
			gear.pos = AionLevel.gearCell( i );
			level.mobs.add( gear );
		}
	}

	//옮겨 가는 동안만 들고 있다가 갈래 층의 화면이 뜬 뒤에 싸움의 시작을 알림
	private static boolean noticed = false;

	public static void sayNotice() {
		if (Dungeon.level instanceof LastLevel && ((LastLevel) Dungeon.level).takeOldFight()) callAgain();
		if (!noticed) return;
		noticed = false;
		Aion boss = live();
		if (boss == null) return;

		PixelScene.shake( 1.5f, 0.5f );
		GLog.w( Messages.get( Aion.class, "begin" ) );
		boss.yell( Messages.get( boss, "intro" ) );
	}

	//옛 판의 26층 아레나에서 싸우다 저장한 판: 부적 칸에 돌려놓고 다음 턴에 갈래 층에서 처음부터 싸움
	private static void callAgain() {
		Hero hero = Dungeon.hero;
		sendHero( ((LastLevel) Dungeon.level).amuletPos() );
		Statistics.aionDone = false;
		Buff.affect( hero, AionVigil.class ).callNextTurn();
	}

	//싸움이 화면에 있는 동안 항상 참이어야 하는 설정 모음
	//저장되지 않아서 싸움 중 세이브를 불러온 뒤에도 다시 실행함
	public static void onFightEntered() {
		Aion boss = live();
		if (boss == null) return;

		Dungeon.level.seal();
		BossHealthBar.assignBoss( boss );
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
		leaveWatch();

		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				Music.INSTANCE.end();
			}
		} );
	}

	private void leaveWatch() {
		Dungeon.level.unseal();
		Legacy.onHiddenBossSlain( Aion.class );
		dropLoot( new PocketWatch(), trophyCell() ).sprite.drop();
		((AionLevel) Dungeon.level).openExit();

		yell( Messages.get( this, "defeated" ) );
	}

	//가운데 칸에는 계단이 나오므로 그 아래 칸에 둠
	private int trophyCell() {
		return pos != AionLevel.CENTRE ? pos : pos + Dungeon.level.width();
	}

	private static final String REWINDS = "rewinds";
	private static final String HOLD_TURN = "hold_turn";
	private static final String HELD_KIND = "held_kind";
	private static final String CAST_SLOT = "cast_slot";
	private static final String HELD_TARGET = "held_target";
	private static final String HELD_AFTER_PUSH = "held_after_push";

	@Override
	protected void fixTime( float decrement ) {
		super.fixTime( decrement );
		rocksUntil -= decrement;
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		thresholds.storeInBundle( bundle );
		bundle.put( REWINDS, rewinds );
		bundle.put( HOLD_TURN, holdTurn );
		//마비된 뒤 아이온의 차례가 오기 전이면 시전이 아직 끊기지 않았지만 곧 끊길 것
		boolean breaking = paralysed > 0 && casting();
		int held = breaking ? castKind : heldKind;
		bundle.put( HELD_KIND, held );
		bundle.put( HELD_AFTER_PUSH, breaking ? castKind == CAST_FAST_FORWARD : heldAfterPush );
		bundle.put( CAST_SLOT, castSlot );
		if (held != 0 && rewindTarget != null) rewindTarget.store( bundle, HELD_TARGET );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		thresholds.restoreFromBundle( bundle );
		rewinds = bundle.getInt( REWINDS );
		holdTurn = bundle.getBoolean( HOLD_TURN );
		heldKind = bundle.getInt( HELD_KIND );
		heldAfterPush = bundle.getBoolean( HELD_AFTER_PUSH );
		castSlot = bundle.getInt( CAST_SLOT );
		rewindTarget = AionSnapshot.stored( bundle, HELD_TARGET );
		BossHealthBar.assignBoss( this );
	}
}
