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
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.actors.blobs.Freezing;
import dev.catailog.vanisheddungeon.actors.blobs.FloorHeat;
import dev.catailog.vanisheddungeon.actors.blobs.ScatteredFlame;
import dev.catailog.vanisheddungeon.actors.buffs.BossOpeningCount;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.FlavourBuff;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.MagicMissile;
import dev.catailog.vanisheddungeon.effects.particles.FlameParticle;
import dev.catailog.vanisheddungeon.items.CoreFlameSuppressor;
import dev.catailog.vanisheddungeon.items.artifacts.DriedRose;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfTeleportation;
import dev.catailog.vanisheddungeon.journal.Bestiary;
import dev.catailog.vanisheddungeon.levels.ArenaHallBossLevel;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.CoreFlameSprite;
import dev.catailog.vanisheddungeon.tiles.custom.HotFloor;
import dev.catailog.vanisheddungeon.ui.BossHealthBar;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class CoreFlame extends Mob {

	//1페이즈: 아레나에 불씨 자리를 흩뿌리고, 벽 쪽에서 술통을 굴림
	private static final int SCATTER_INTERVAL = 8;
	private final int SCATTER_SPOTS = Dungeon.isChallenged( Challenges.STRONGER_BOSSES ) ? 8 : 6;
	private static final int SCATTER_LIFETIME = 20;
	private static final int BARREL_INTERVAL = 4;
	private final int BARRELS = Dungeon.isChallenged( Challenges.STRONGER_BOSSES ) ? 3 : 2;
	private static final int MIN_LANE = 5;

	//2페이즈: 아레나 한가운데로 순간이동해 2턴 모았다가 그 자리부터 불길을 한 턴에 한 칸씩 맵 전체로 퍼뜨림.
	//퍼지는 동안 보스는 다시 움직이고, 불길이 다 퍼진 뒤 SPREAD_INTERVAL 턴이 지나면 다시 한가운데로 감
	private final int SPREAD_INTERVAL = Dungeon.isChallenged( Challenges.STRONGER_BOSSES ) ? 6 : 8;
	private static final int SPREAD_WARNING = 1;
	private static final int SPREAD_FIRE = 2;

	//3페이즈: 아레나 한가운데로 순간이동해 불씨를 떼어 내 냉각 밸브로 보내고, 불씨가 어떻게 되든 EMBER_TURNS턴 뒤에 차징을 시작해 냉기 밖 전체를 터뜨림.
	//SUMMON_INTERVAL은 폭발 뒤 영웅이 불이 꺼지길 기다렸다 보스 옆으로 가서 세 번 때릴 수 있게 정한 값.
	//불씨를 잡고 밸브로 돌아가 다시 여는 시간은 불씨가 떠나기 전에 쉬는 한 턴만큼 여유가 있음
	private static final int SUMMON_INTERVAL = 7;
	//방해받지 않은 불씨가 밸브에 닿아 사라지는 턴
	private static final int EMBER_TURNS = 4;
	private static final int BLAST_CHARGE = 4;
	private static final int BLAST_MIN = 25;
	private static final int BLAST_MAX = 35;
	private static final int BLAST_FIRE = 2;

	private static final float COOLED_DAMAGE_MULT = 1.5f;

	private static final int LINE_VARIANTS = 3;

	private static final int[] DIRECTIONS_X = {1, -1, 0, 0};
	private static final int[] DIRECTIONS_Y = {0, 0, 1, -1};

	private enum Pattern {
		NONE, BLAST, SPREAD
	}

	{
		spriteClass = CoreFlameSprite.class;

		HP = HT = Dungeon.isChallenged( Challenges.STRONGER_BOSSES ) ? 600 : 400;
		EXP = 40;
		defenseSkill = 22;

		state = HUNTING;
		//아레나 끝에서 끝까지 보여야 함. 영웅을 놓치면 패턴이 멈춤
		viewDistance = 16;

		flying = true;

		properties.add( Property.BOSS );
		properties.add( Property.FIERY );
		properties.add( Property.INORGANIC );
	}

	private int phase = 1;

	private boolean embersOut = false;
	//불씨를 보낸 뒤 차징을 시작하기까지 남은 보스의 차례
	private int chargeTimer = 0;
	private int summonTimer = 1;

	private int scatterTimer = 1;
	private int barrelTimer = BARREL_INTERVAL;
	//술통 줄을 예고한 뒤 굴리기까지 남은 턴. 예고 중이 아니면 0
	private int barrelDelay = 0;
	private int spreadTimer = SPREAD_INTERVAL;

	private Pattern pending = Pattern.NONE;
	private int pendingDelay = 0;
	private int[] pendingCells = new int[0];
	//술통 한 개마다 출발 칸과 굴러갈 방향
	private int[] barrelStarts = new int[0];
	private int[] barrelDirections = new int[0];
	//불길이 지금 몇 칸째까지 퍼졌는지. 퍼지는 중이 아니면 -1
	private int spreadRadius = -1;
	private int spreadOrigin = -1;

	public static CoreFlame current() {
		for (Mob m : Dungeon.level.mobs) {
			if (m instanceof CoreFlame) return (CoreFlame) m;
		}
		return null;
	}

	private int nextThreshold() {
		return phase == 1 ? HT * 2 / 3 : (phase == 2 ? HT / 3 : 0);
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 15, 25 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 26;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 10 );
	}

	@Override
	protected boolean act() {
		if (paralysed > 0) cancelBarrels();
		if (paralysed <= 0 && state == HUNTING && Dungeon.hero.isAlive()) {
			//아래 갈래들은 Mob의 행동을 거치지 않아, 여기서 보지 않으면 눈앞의 영웅에게 기습당한다
			watch( Dungeon.hero );
			//술통은 보스의 턴을 쓰지 않고 굴러오므로 보스는 그 사이에도 쫓아옴
			if (phase == 1) tickBarrels();

			if (spreadRadius >= 0) spreadStep();

			if (pending != Pattern.NONE) {
				if (--pendingDelay > 0) {
					telegraph();
				} else {
					release();
				}
				spend( TICK );
				return true;
			}

			if (phase == 1) {
				if (--scatterTimer <= 0) {
					return scatterFlames();
				}
			} else if (phase == 3) {
				return holdTheCentre();
			} else if (spreadRadius < 0 && --spreadTimer <= 0) {
				moveToCentre();
				schedule( Pattern.SPREAD, SPREAD_WARNING, new ArrayList<Integer>() );
				yellLine( "spread" );
				spend( TICK );
				return true;
			}
		}

		return super.act();
	}

	//냉각 밸브의 냉기 안에 있는 동안 식음
	public void cool() {
		boolean was = buff( Cooled.class ) != null;
		Buff.prolong( this, Cooled.class, 1f );
		if (!was) GLog.p( Messages.get( this, "cooled" ) );
	}

	private ArrayList<Integer> arenaCells() {
		if (Dungeon.level instanceof ArenaHallBossLevel) {
			return ((ArenaHallBossLevel) Dungeon.level).arenaInteriorCells();
		}
		ArrayList<Integer> cells = new ArrayList<>();
		for (int cell = 0; cell < Dungeon.level.length(); cell++) {
			if (Dungeon.level.passable[cell]) cells.add( cell );
		}
		return cells;
	}

	private void yellLine( String key ) {
		yell( Messages.get( this, key + "_" + Random.IntRange( 1, LINE_VARIANTS ) ) );
	}

	private void schedule( Pattern pattern, int delay, ArrayList<Integer> cells ) {
		pending = pattern;
		showPending();
		pendingDelay = delay;
		pendingCells = new int[cells.size()];
		for (int i = 0; i < pendingCells.length; i++) pendingCells[i] = cells.get( i );
		telegraph();
	}

	//불길 퍼뜨리기는 몸만 달아오르고, 더 큰 전체 폭발은 몸 전체가 불덩이가 됨
	private void showPending() {
		if (!(sprite instanceof CoreFlameSprite)) return;
		if (pending == Pattern.BLAST)       ((CoreFlameSprite) sprite).charge();
		else if (pending == Pattern.SPREAD) ((CoreFlameSprite) sprite).heat();
	}

	//전체 폭발은 빨간 칸이 없어 이 동작이 하나뿐인 예고다. 불러오거나 화면을 새로 만든 뒤에도 보여야 한다
	@Override
	public void updateSpriteState() {
		super.updateSpriteState();
		showPending();
	}

	private void scheduleBlast() {
		schedule( Pattern.BLAST, BLAST_CHARGE, new ArrayList<Integer>() );
		yellLine( "blast" );
		GLog.w( Messages.get( this, "blast_charge" ) );
	}

	private void telegraph() {
		mark( pendingCells, pendingDelay );
	}

	private void mark( int[] cells, float delay ) {
		for (int cell : cells) {
			GameScene.targetedCell( cell, delay );
		}
	}

	//보스에게서 불씨가 날아가 떨어진 자리에 붙음. 날아가는 동안 액터 스레드를 멈춰 두었다가 다 떨어지면 이어 감
	private boolean scatterFlames() {
		scatterTimer = SCATTER_INTERVAL;
		spend( TICK );
		ArrayList<Integer> cells = new ArrayList<>();
		for (int cell : arenaCells()) {
			if (cell != Dungeon.hero.pos && Actor.findChar( cell ) == null && !Freezing.coldAt( cell )) cells.add( cell );
		}
		Random.shuffle( cells );
		while (cells.size() > SCATTER_SPOTS) cells.remove( cells.size() - 1 );
		GLog.w( Messages.get( this, "scatter" ) );
		if (cells.isEmpty()) return true;

		if (sprite == null || !sprite.visible || sprite.parent == null) {
			for (int cell : cells) landEmber( cell );
			return true;
		}
		final int[] flying = {cells.size()};
		for (final int cell : cells) {
			MagicMissile.boltFromChar( sprite.parent, MagicMissile.FIRE, sprite, cell, () -> {
				landEmber( cell );
				if (--flying[0] == 0) next();
			} );
		}
		Sample.INSTANCE.play( Assets.Sounds.BURNING );
		return false;
	}

	private void landEmber( int cell ) {
		GameScene.add( Blob.seed( cell, SCATTER_LIFETIME, ScatteredFlame.class ) );
		if (Dungeon.level.heroFOV[cell]) CellEmitter.get( cell ).burst( FlameParticle.FACTORY, 6 );
	}

	//술통이 출발 칸에서 굴러갈 방향으로 지나가는 칸들
	private ArrayList<Integer> lane( int start, int direction ) {
		ArrayList<Integer> cells = new ArrayList<>();
		int cell = start;
		while (cell >= 0 && cell < Dungeon.level.length() && Dungeon.level.passable[cell]) {
			cells.add( cell );
			cell += direction;
		}
		return cells;
	}

	private void tickBarrels() {
		if (barrelDelay > 0) {
			if (--barrelDelay == 0) {
				releaseBarrels();
			}
		} else if (--barrelTimer <= 0) {
			prepareBarrels();
		}
	}

	private void prepareBarrels() {
		barrelTimer = BARREL_INTERVAL;
		int width = Dungeon.level.width();
		ArrayList<Integer> arena = arenaCells();

		ArrayList<Integer> marked = new ArrayList<>();
		barrelStarts = new int[BARRELS];
		barrelDirections = new int[BARRELS];
		for (int i = 0; i < BARRELS; i++) {
			barrelStarts[i] = -1;
			int d = Random.Int( DIRECTIONS_X.length );
			int direction = DIRECTIONS_X[d] + DIRECTIONS_Y[d] * width;
			//굴러갈 방향의 반대편 이웃이 아레나 밖인 칸, 곧 벽에 붙은 칸에서 출발함
			ArrayList<Integer> starts = new ArrayList<>();
			for (int cell : arena) {
				if (!arena.contains( cell - direction ) && lane( cell, direction ).size() >= MIN_LANE) starts.add( cell );
			}
			if (starts.isEmpty()) continue;
			barrelStarts[i] = Random.element( starts );
			barrelDirections[i] = direction;
			marked.addAll( lane( barrelStarts[i], direction ) );
		}

		int[] lanes = new int[marked.size()];
		for (int i = 0; i < lanes.length; i++) lanes[i] = marked.get( i );
		barrelDelay = 1;
		mark( lanes, barrelDelay );
		GLog.w( Messages.get( this, "barrel" ) );
	}

	private void cancelBarrels() {
		barrelDelay = 0;
		barrelStarts = new int[0];
		barrelDirections = new int[0];
	}

	private void releaseBarrels() {
		for (int i = 0; i < barrelStarts.length; i++) {
			int start = barrelStarts[i];
			if (start == -1 || Actor.findChar( start ) != null) continue;
			RollingBarrel barrel = new RollingBarrel();
			barrel.pos = start;
			barrel.direction = barrelDirections[i];
			GameScene.add( barrel );
		}
		barrelStarts = new int[0];
		barrelDirections = new int[0];
		Sample.INSTANCE.play( Assets.Sounds.ROCKS, 0.6f );
	}

	private void release() {
		if (sprite != null) sprite.idle();
		Pattern done = pending;
		int[] cells = pendingCells;
		pending = Pattern.NONE;
		pendingCells = new int[0];

		switch (done) {
			case BLAST:
				blast();
				break;
			case SPREAD:
				spreadRadius = 0;
				spreadOrigin = pos;
				break;
			default:
				break;
		}
	}

	private void spreadStep() {
		spreadRadius++;
		ArrayList<Integer> ring = new ArrayList<>();
		for (int cell : arenaCells()) {
			if (Dungeon.level.distance( spreadOrigin, cell ) == spreadRadius) ring.add( cell );
		}
		if (ring.isEmpty()) {
			spreadRadius = -1;
			spreadTimer = SPREAD_INTERVAL;
			return;
		}

		//불길은 따로 피해를 주지 않고, 지나간 칸이 데워짐
		for (int cell : ring) {
			if (Freezing.coldAt( cell )) continue;
			GameScene.add( Blob.seed( cell, SPREAD_FIRE, FloorHeat.class ) );
		}
		Sample.INSTANCE.play( Assets.Sounds.BURNING );

		//다음 턴에 불길이 닿을 칸을 미리 보여 줌
		ArrayList<Integer> next = new ArrayList<>();
		for (int cell : arenaCells()) {
			if (Dungeon.level.distance( spreadOrigin, cell ) == spreadRadius + 1 && !Freezing.coldAt( cell )) next.add( cell );
		}
		int[] marks = new int[next.size()];
		for (int i = 0; i < marks.length; i++) marks[i] = next.get( i );
		mark( marks, TICK );
	}

	//페이즈 경계에서 체력이 정확히 멈춤. 한 번에 아무리 크게 맞아도 다음 페이즈를 건너뛰지 않음
	@Override
	protected int hpFloor( int dmg, Object src ) {
		return phase < 3 ? nextThreshold() : NO_HP_FLOOR;
	}

	@Override
	public float lockedFloorTimePerHealth( boolean strongerBosses ) {
		return strongerBosses ? 1/5f : 1/3f;
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (buff( Cooled.class ) != null) {
			dmg = Math.round( dmg * COOLED_DAMAGE_MULT );
		}

		int threshold = nextThreshold();
		super.damage( dmg, src );

		if (isAlive() && phase < 3 && HP <= threshold) {
			enterPhase( phase + 1 );
		}
	}

	private void enterPhase( int next ) {
		phase = next;
		pending = Pattern.NONE;
		pendingCells = new int[0];
		if (sprite != null) sprite.idle();
		if (phase == 2) {
			cancelBarrels();
			//남은 불씨 자리를 모두 빨아들이고, 다음 턴에 한가운데로 옮겨 가 첫 불길을 퍼뜨림
			Blob scattered = Dungeon.level.blobs.get( ScatteredFlame.class );
			if (scattered != null) scattered.fullyClear();
			if (sprite != null) sprite.centerEmitter().burst( FlameParticle.FACTORY, 20 );
			spreadTimer = 1;
		}
		if (phase == 3) {
			spreadRadius = -1;
			moveToCentre();
			properties.add( Property.IMMOVABLE );
			embersOut = false;
			summonTimer = 1;
			state = HUNTING;
		}
	}

	@Override
	protected boolean getCloser( int target ) {
		return phase != 3 && super.getCloser( target );
	}

	private void moveToCentre() {
		if (!(Dungeon.level instanceof ArenaHallBossLevel)) return;
		int centre = ((ArenaHallBossLevel) Dungeon.level).arenaCentre();
		int best = -1;
		for (int cell : arenaCells()) {
			if ((Actor.findChar( cell ) == null || cell == pos)
					&& (best == -1 || Dungeon.level.distance( cell, centre ) < Dungeon.level.distance( best, centre ))) best = cell;
		}
		if (best == -1 || best == pos) return;
		if (Dungeon.level.heroFOV[pos]) CellEmitter.get( pos ).burst( FlameParticle.FACTORY, 12 );
		ScrollOfTeleportation.appear( this, best );
	}

	private int arenaCentre() {
		return Dungeon.level instanceof ArenaHallBossLevel ? ((ArenaHallBossLevel) Dungeon.level).arenaCentre() : pos;
	}

	//3페이즈의 한 턴. 한가운데에서 움직이지 않고 옆에 온 영웅만 때림
	private boolean holdTheCentre() {
		if (embersOut) {
			if (--chargeTimer <= 0) {
				embersOut = false;
				scheduleBlast();
				spend( TICK );
				return true;
			}
		} else if (--summonTimer <= 0) {
			Buff.detach( this, CoolingDown.class );
			summonEmbers();
			spend( TICK );
			return true;
		}

		if (Dungeon.hero.invisible <= 0 && Dungeon.level.adjacent( pos, Dungeon.hero.pos )) {
			enemy = Dungeon.hero;
			return doAttack( Dungeon.hero );
		}
		spend( TICK );
		return true;
	}

	private static void clearEmbers() {
		for (Mob m : new ArrayList<>( Dungeon.level.mobs )) {
			if (m instanceof CoreEmber) ((CoreEmber) m).vanish();
		}
	}

	//망가지지 않은 밸브마다 불씨 하나를 보스 둘레에서 떼어 냄. 불씨는 둘레 칸 중 제 밸브에 가장 가까운 칸에서 나와,
	//밸브에 닿기까지 걸리는 턴이 매번 같음
	private void summonEmbers() {
		ArrayList<Integer> free = new ArrayList<>();
		for (int offset : PathFinder.NEIGHBOURS8) {
			int cell = pos + offset;
			if (Dungeon.level.passable[cell] && Actor.findChar( cell ) == null) free.add( cell );
		}
		int spawned = 0;
		for (Mob m : new ArrayList<>( Dungeon.level.mobs )) {
			if (!(m instanceof CoolingValve) || ((CoolingValve) m).jammed() || free.isEmpty()) continue;
			int best = free.get( 0 );
			for (int cell : free) {
				if (Dungeon.level.trueDistance( cell, m.pos ) < Dungeon.level.trueDistance( best, m.pos )) best = cell;
			}
			free.remove( (Integer) best );
			spawned++;
			CoreEmber ember = new CoreEmber();
			ember.pos = best;
			ember.aimAt( m.pos );
			GameScene.add( ember );
			if (Dungeon.level.heroFOV[ember.pos]) CellEmitter.get( ember.pos ).burst( FlameParticle.FACTORY, 6 );
		}
		if (spawned > 0) {
			embersOut = true;
			chargeTimer = EMBER_TURNS;
			yellLine( "summon" );
			Sample.INSTANCE.play( Assets.Sounds.BURNING );
			Dungeon.hero.checkVisibleMobs();
		} else {
			scheduleBlast();
		}
	}

	//냉기가 덮지 않은 아레나 전체가 터짐. 지나가면 남은 불씨가 사라지고 망가진 밸브가 다시 돌아감
	private void blast() {
		HotFloor.ring( Dungeon.level, pos );
		for (int cell : arenaCells()) {
			if (Freezing.coldAt( cell )) continue;
			Char ch = Actor.findChar( cell );
			if (ch != null && ch != this && ch.alignment != alignment) {
				ch.damage( Math.max( 0, Random.NormalIntRange( BLAST_MIN, BLAST_MAX ) - ch.drRoll() ), this );
				if (ch == Dungeon.hero && !ch.isAlive()) {
					Dungeon.fail( CoreFlame.class );
					GLog.n( GLog.MONSTER | GLog.HERO, Messages.capitalize( Messages.get( Char.class, "kill", name() ) ) );
				}
			}
			GameScene.add( Blob.seed( cell, BLAST_FIRE, FloorHeat.class ) );
		}
		Sample.INSTANCE.play( Assets.Sounds.BLAST );
		PixelScene.shake( 4, 0.8f );
		clearEmbers();
		repairValves();
		summonTimer = SUMMON_INTERVAL;
		CoolingDown opening = Buff.affect( this, CoolingDown.class );
		opening.start( summonTimer );
		if (sprite != null) sprite.showStatus( CharSprite.WARNING, opening.name() );
	}

	private void repairValves() {
		for (Mob m : Dungeon.level.mobs) {
			if (m instanceof CoolingValve) ((CoolingValve) m).repair();
		}
	}

	@Override
	public void notice() {
		super.notice();
		if (!BossHealthBar.isAssigned()) {
			BossHealthBar.assignBoss( this );
			GLog.w( Messages.get( this, "awakens" ) );
			yellLine( "opening" );
			for (Char ch : Actor.chars()) {
				if (ch instanceof DriedRose.GhostHero) {
					((DriedRose.GhostHero) ch).sayBoss();
				}
			}
		}
	}

	@Override
	public void die( Object cause ) {

		GameScene.bossSlain();

		super.die( cause );

		Bestiary.skipCountingEncounters = true;
		for (Mob m : new ArrayList<>( Dungeon.level.mobs )) {
			if (m instanceof RollingBarrel) ((RollingBarrel) m).vanish();
		}
		clearEmbers();
		Bestiary.skipCountingEncounters = false;
		//냉각 밸브는 전투가 끝나도 그 자리에 남고, 망가진 밸브는 망가진 채로 남음
		Blob scattered = Dungeon.level.blobs.get( ScatteredFlame.class );
		if (scattered != null) scattered.fullyClear();

		//각성을 정하지 않았거나 이미 각성 심화를 받았어도 떨어뜨림. 쓸 수 없을 뿐임
		dropLoot( new CoreFlameSuppressor(), pos ).sprite.drop();

		Statistics.bossScores[3] += 4000;

		Dungeon.level.unseal();

		GLog.p( Messages.get( this, "defeated" ) );
		yell( Messages.get( this, "last_words" ) );
	}

	private static final String PHASE = "phase";
	private static final String EMBERS_OUT = "embers_out";
	private static final String CHARGE_TIMER = "charge_timer";
	private static final String SUMMON_TIMER = "summon_timer";
	private static final String SCATTER_TIMER = "scatter_timer";
	private static final String BARREL_TIMER = "barrel_timer";
	private static final String BARREL_DELAY = "barrel_delay";
	private static final String SPREAD_TIMER = "spread_timer";
	private static final String PENDING = "pending";
	private static final String PENDING_DELAY = "pending_delay";
	private static final String PENDING_CELLS = "pending_cells";
	private static final String BARREL_STARTS = "barrel_starts";
	private static final String BARREL_DIRECTIONS = "barrel_directions";
	private static final String SPREAD_RADIUS = "spread_radius";
	private static final String SPREAD_ORIGIN = "spread_origin";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( PHASE, phase );
		bundle.put( EMBERS_OUT, embersOut );
		bundle.put( CHARGE_TIMER, chargeTimer );
		bundle.put( SUMMON_TIMER, summonTimer );
		bundle.put( SCATTER_TIMER, scatterTimer );
		bundle.put( BARREL_TIMER, barrelTimer );
		bundle.put( BARREL_DELAY, barrelDelay );
		bundle.put( SPREAD_TIMER, spreadTimer );
		bundle.put( PENDING, pending.name() );
		bundle.put( PENDING_DELAY, pendingDelay );
		bundle.put( PENDING_CELLS, pendingCells );
		bundle.put( BARREL_STARTS, barrelStarts );
		bundle.put( BARREL_DIRECTIONS, barrelDirections );
		bundle.put( SPREAD_RADIUS, spreadRadius );
		bundle.put( SPREAD_ORIGIN, spreadOrigin );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		phase = bundle.getInt( PHASE );
		embersOut = bundle.getBoolean( EMBERS_OUT );
		//이 셈이 생기기 전의 세이브는 불씨를 보낸 지 몇 턴인지 모르므로, 폭발이 예고 없이 앞당겨지지 않게 처음부터 셈
		chargeTimer = bundle.contains( CHARGE_TIMER ) ? bundle.getInt( CHARGE_TIMER ) : EMBER_TURNS;
		summonTimer = bundle.getInt( SUMMON_TIMER );
		scatterTimer = bundle.getInt( SCATTER_TIMER );
		barrelTimer = bundle.getInt( BARREL_TIMER );
		barrelDelay = bundle.getInt( BARREL_DELAY );
		spreadTimer = bundle.getInt( SPREAD_TIMER );
		pending = Pattern.valueOf( bundle.getString( PENDING ) );
		pendingDelay = bundle.getInt( PENDING_DELAY );
		pendingCells = bundle.getIntArray( PENDING_CELLS );
		barrelStarts = bundle.getIntArray( BARREL_STARTS );
		barrelDirections = bundle.getIntArray( BARREL_DIRECTIONS );
		spreadRadius = bundle.getInt( SPREAD_RADIUS );
		spreadOrigin = bundle.getInt( SPREAD_ORIGIN );
		if (phase == 3) properties.add( Property.IMMOVABLE );
		//표시 버프가 생기기 전의 세이브는 셈만 있다. 폭발 전의 첫 불씨는 셈이 1이라 폭발 뒤에만 1보다 크다
		if (phase == 3 && !embersOut && pending == Pattern.NONE && summonTimer > 1 && buff( CoolingDown.class ) == null) {
			Buff.affect( this, CoolingDown.class ).start( SUMMON_INTERVAL );
		}
		BossHealthBar.assignBoss( this );
	}

	public static class Cooled extends FlavourBuff {

		{
			type = buffType.NEGATIVE;
		}

		@Override
		public int icon() {
			return BuffIndicator.COOLED;
		}
	}

	public static class CoolingDown extends BossOpeningCount {

		@Override
		protected int left() {
			return ((CoreFlame) target).summonTimer;
		}

		@Override
		public int icon() {
			return BuffIndicator.COOLING_DOWN;
		}
	}
}
