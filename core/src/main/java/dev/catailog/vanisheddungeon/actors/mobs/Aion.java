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
import dev.catailog.vanisheddungeon.actors.buffs.Adrenaline;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Light;
import dev.catailog.vanisheddungeon.actors.buffs.Paralysis;
import dev.catailog.vanisheddungeon.actors.buffs.Roots;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.TargetedCell;
import dev.catailog.vanisheddungeon.effects.particles.ShadowParticle;
import dev.catailog.vanisheddungeon.items.PocketWatch;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfTeleportation;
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
import java.util.HashMap;
import java.util.List;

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

	private static final int AFTERIMAGE_FIRST_LAG = 2;
	private static final int MAX_AFTERIMAGES = 4;
	private static final int GEAR_DAMAGE_PER_AFTERIMAGE = 2;
	private static final int GEAR_COLOR = 0xFFCC00;

	//저장 안 함: 불러온 세이브엔 시전이 없고 레벨에 남은 그림자는 사라짐
	private boolean gearRunning = false;
	private AionGear activeGear;
	private int afterimageCount = 0;
	private final ArrayList<AionAfterimage> afterimages = new ArrayList<>();
	private final ArrayList<Integer> trail = new ArrayList<>();

	private static final int PUSH_DISTANCE = 3;
	private static final int PARALYSIS_TURNS = 3;
	private static final int ADRENALINE_TURNS = 5;
	private static final float PAD_TURNS = 3f;
	private static final float PAD_STOP_SHARE = 0.3f;
	private static final float PAD_HASTE_SHARE = 0.2f;
	private static final int PAD_STOP = 1;
	private static final int PAD_HASTE = 2;
	private static final int PAD_STOP_COLOR = 0xAA55FF;
	private static final int PAD_HASTE_COLOR = 0xFFCC00;

	private final HashMap<Integer, Integer> pads = new HashMap<>();
	private float padsUntil = 0;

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

	@Override
	public void damage( int dmg, Object src ) {
		super.damage( dmg, src );
		if (isAlive()) onHealthChanged( true );
	}

	@Override
	protected boolean act() {
		history.addLast( new AionSnapshot( Dungeon.hero, this ) );
		while (history.size() > REWIND_TURNS + 1) history.removeFirst();

		if (gearRunning) {
			Dungeon.hero.damage( afterimageCount * GEAR_DAMAGE_PER_AFTERIMAGE, this );
		}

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
		if (deepest < 0 || !mayCast || busy()) return;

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
		if (!isAlive() || busy()) return;
		switch (phase) {
			case 1:
				startRewind();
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

	private void startAfterimages() {
		AionGear gear = pickGear();
		if (gear == null) return;

		activeGear = gear;
		gearRunning = true;
		gear.spin( true );

		afterimageCount = Math.min( MAX_AFTERIMAGES, 1 + rewinds );
		afterimages.clear();
		for (int i = 0; i < afterimageCount; i++) afterimages.add( null );
		trail.clear();
		trail.add( Dungeon.hero.pos );

		if (sprite != null && sprite.parent != null) {
			sprite.parent.add( new TargetedCell( gear.pos, GEAR_COLOR, 1f ) );
		}
		Dungeon.hero.interrupt();
		yell( Messages.get( this, "afterimage_cast" ) );
		GLog.w( Messages.get( this, "gear_on" ) );
	}

	private AionGear pickGear() {
		ArrayList<AionGear> gears = new ArrayList<>();
		for (Mob mob : Dungeon.level.mobs) {
			if (mob instanceof AionGear) gears.add( (AionGear) mob );
		}
		return gears.isEmpty() ? null : Random.element( gears );
	}

	static int afterimageCell( List<Integer> trail, int index ) {
		int at = trail.size() - 1 - (AFTERIMAGE_FIRST_LAG + index);
		return at < 0 ? -1 : trail.get( at );
	}

	private void followHero() {
		int cell = Dungeon.hero.pos;
		if (trail.get( trail.size() - 1 ) == cell) return;
		trail.add( cell );

		for (int i = 0; i < afterimageCount; i++) {
			int at = afterimageCell( trail, i );
			if (at == -1 || Actor.findChar( at ) != null) continue;

			AionAfterimage image = afterimages.get( i );
			if (image == null) {
				image = new AionAfterimage();
				image.pos = at;
				GameScene.add( image );
				CellEmitter.get( at ).burst( ShadowParticle.CURSE, 6 );
				afterimages.set( i, image );
			} else {
				image.move( at );
			}
		}
	}

	private void stopGear() {
		if (!gearRunning) return;
		gearRunning = false;
		if (activeGear != null) activeGear.spin( false );
		activeGear = null;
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

		int landing = hero.pos;
		boolean collided = true;
		Ballistica away = new Ballistica( pos, hero.pos, Ballistica.WONT_STOP );
		int at = away.path.indexOf( hero.pos );
		if (at >= 0 && at + 1 < away.path.size()) {
			Ballistica trajectory = new Ballistica( hero.pos, away.path.get( at + 1 ), Ballistica.MAGIC_BOLT );
			int dist = Math.min( trajectory.dist, PUSH_DISTANCE );
			if (dist > 0 && Actor.findChar( trajectory.path.get( dist ) ) != null) dist--;
			if (dist > 0 && !hero.rooted) {
				landing = trajectory.path.get( dist );
				collided = dist < PUSH_DISTANCE;
				WandOfBlastWave.throwChar( hero, trajectory, PUSH_DISTANCE, false, false, this );
			}
		}

		spawnPads( landing );

		hero.interrupt();
		yell( Messages.get( this, "fastforward_cast" ) );
		GLog.w( Messages.get( this, "pads_on" ) );
		if (collided) {
			Buff.prolong( hero, Paralysis.class, PARALYSIS_TURNS );
			GLog.n( Messages.get( this, "collide" ) );
		}
	}

	static int padKind( float roll ) {
		if (roll < PAD_STOP_SHARE) return PAD_STOP;
		if (roll < PAD_STOP_SHARE + PAD_HASTE_SHARE) return PAD_HASTE;
		return 0;
	}

	private void spawnPads( int heroCell ) {
		pads.clear();
		padsUntil = Actor.now() + PAD_TURNS;
		for (int cell = 0; cell < Dungeon.level.length(); cell++) {
			if (!LastLevel.inArena( cell ) || cell == heroCell) continue;

			int kind = padKind( Random.Float() );
			if (kind == 0) continue;

			pads.put( cell, kind );
			if (sprite != null && sprite.parent != null) {
				sprite.parent.add( new TargetedCell( cell, kind == PAD_STOP ? PAD_STOP_COLOR : PAD_HASTE_COLOR, PAD_TURNS ) );
			}
		}
	}

	private void stepOnPad( Char ch ) {
		if (!pads.isEmpty() && Actor.now() >= padsUntil) pads.clear();

		Integer kind = pads.get( ch.pos );
		if (kind == null) return;

		if (kind == PAD_STOP) {
			Buff.prolong( ch, Paralysis.class, PARALYSIS_TURNS );
			if (ch == Dungeon.hero) GLog.n( Messages.get( this, "pad_stop_hero" ) );
			else if (ch == this) GLog.p( Messages.get( this, "pad_stop_boss" ) );
		} else if (ch == this) {
			Buff.prolong( this, Adrenaline.class, ADRENALINE_TURNS );
			GLog.n( Messages.get( this, "pad_haste" ) );
		}
	}

	private void onStep( Char ch ) {
		if (ch == Dungeon.hero && gearRunning) followHero();
		if (ch.flying) return;
		stepOnPad( ch );
		if (ch == Dungeon.hero && casting() && ch.pos == plateCell) cancelRewind();
	}

	public static void onCellOccupied( Char ch ) {
		Aion boss = live();
		if (boss != null) boss.onStep( ch );
	}

	static void onGearStopped( AionGear gear ) {
		Aion boss = live();
		if (boss != null && boss.activeGear == gear) boss.stopGear();
	}

	static void onAfterimageHit() {
		Aion boss = live();
		if (boss == null) return;
		GLog.n( Messages.get( Aion.class, "afterimage_hit" ) );
		Dungeon.hero.damage( Math.max( 0, boss.damageRoll() - Dungeon.hero.drRoll() ), boss );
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

		Aion boss = new Aion();
		boss.pos = LastLevel.ARENA_CENTER;
		boss.state = boss.HUNTING;
		GameScene.add( boss );

		for (int i = 0; i < LastLevel.GEAR_COUNT; i++) {
			AionGear gear = new AionGear();
			gear.pos = LastLevel.gearCell( i );
			GameScene.add( gear );
		}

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
