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
import dev.catailog.vanisheddungeon.actors.buffs.AscensionChallenge;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Paralysis;
import dev.catailog.vanisheddungeon.actors.buffs.Roots;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.GazeLine;
import dev.catailog.vanisheddungeon.effects.Restraint;
import dev.catailog.vanisheddungeon.effects.ShearCut;
import dev.catailog.vanisheddungeon.effects.TargetedCell;
import dev.catailog.vanisheddungeon.effects.ThreadLash;
import dev.catailog.vanisheddungeon.effects.particles.BlastParticle;
import dev.catailog.vanisheddungeon.effects.particles.FateLight;
import dev.catailog.vanisheddungeon.effects.particles.PurpleParticle;
import dev.catailog.vanisheddungeon.items.MoiraiSpindle;
import dev.catailog.vanisheddungeon.journal.Bestiary;
import dev.catailog.vanisheddungeon.journal.Document;
import dev.catailog.vanisheddungeon.levels.MoiraiLevel;
import dev.catailog.vanisheddungeon.mechanics.Ballistica;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.MoiraiSprite;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import dev.catailog.vanisheddungeon.ui.BossHealthBar;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Locale;

public class Moirai extends Mob {

	public enum Sister {
		CLOTHO( Clotho.class, 0.5f, 0x806000, 0xFFE350, 0xFFC81E ),
		LACHESIS( Lachesis.class, 1f, 0x40187A, 0x8C2CFF, 0x8C34F0 ),
		ATROPOS( Atropos.class, 0f, 0x6A0A1A, 0xD4041A, 0xD81434 );

		//어두운 획, 밝은 획, 둘레 조명
		public final int[] colors;
		private final Class<? extends Moirai> text;
		//피해에서 마법인 몫. 나머지는 물리
		private final float magic;

		Sister( Class<? extends Moirai> text, float magic, int dim, int bright, int light ) {
			this.text = text;
			this.magic = magic;
			colors = new int[]{ dim, bright, light };
		}

		public String key() {
			return name().toLowerCase( Locale.ENGLISH );
		}
	}

	//자매마다의 도감 항목과 이름, 설명, 사망 기록에 남는 사인. 싸움터에는 늘 Moirai 하나가 놓임
	public static class Clotho extends Moirai {}

	public static class Lachesis extends Moirai {}

	public static class Atropos extends Moirai {}

	//피해의 마법 몫. 항마의 상형문자와 원소의 반지가 줄임
	public static class FateMagic {}

	private static final int HEALTH = 500;
	private static final int STRONG_HEALTH = 750;

	private final int RUNE_EVERY = stronger() ? 4 : 5;
	private static final int RUNE_WARNING = 2;
	private static final int RUNE_MIN = 15;
	private static final int RUNE_MAX = 25;

	private static final int THREAD_MIN = 10;
	private static final int THREAD_MAX = 20;
	private static final int THREAD_WARNING = 1;
	//가장 짧은 턴에 더 주는 턴
	private final int[] SPARE_TURNS = stronger() ? new int[]{ 1, 0, 0 } : new int[]{ 2, 1, 0 };
	//남은 줄마다
	private static final int[] TIGHTEN_DAMAGE = { 10, 12, 15 };
	private static final int UNREACHABLE = 20;
	//실을 건 뒤 멈춰 있는 턴
	private static final int STRUNG_REST = 2;
	private static final int STELE_LIGHTS = 12;

	private static final int MEASURE_STEPS = 2;
	private final int[] MEASURES = stronger() ? new int[]{ 2, 3, 4 } : new int[]{ 1, 2, 3 };
	private final int FIRST_MEASURE_STEPS = stronger() ? MEASURE_STEPS : 3;
	//영웅이 아무 데도 닿지 못할 때 늦추는 한도
	private static final int MAX_LATE = 12;
	private static final int MEASURE_MIN = 20;
	private static final int MEASURE_MAX = 30;

	private static final int[] STARES = { 1, 2, 3 };
	private final int STARE_TURNS = stronger() ? 2 : 3;
	private static final int STARE_MIN = 30;
	private static final int STARE_MAX = 45;
	private static final int STARE_DISTANCE = 2;
	//노려볼 칸으로 한 번에 옮겨 가는 걸음
	private static final int STARE_STEPS = 3;
	private static final int STARE_MARK = 0xFFFFFF;
	//보인 턴이 셋이면 가위가 다 벌어져 폭 다섯 칸
	//한 번도 안 가려졌을 때의 폭. 자기 둘레의 칸부터 자름
	private static final int WIDEST = 5;

	private static final int W = MoiraiLevel.WIDTH;
	private static final int NONE = -1;

	private static boolean stronger() {
		return Dungeon.isChallenged( Challenges.STRONGER_BOSSES );
	}

	private final HiddenBossThresholds thresholds = new HiddenBossThresholds();

	//나서는 차례. 싸움터에 놓이지 않은 것(도감)은 비어 있음
	private Sister[] order = null;

	private boolean started = false;
	private int lastPhase = 1;
	private int runeCounter = 0;

	//시전 중인 것. 저장 안 함: 불러온 세이브엔 시전이 없음
	private boolean casting = false;
	private boolean runeComing = false;
	private int staresLeft = 0;
	private int measuresLeft = 0;
	private int castSlot = 0;
	//마비로 끊겨 풀린 뒤 예고부터 다시 할 것. 시전 중인 것과 달리 저장함. 임계점의 패턴이 없으면 NONE이고, heldCount는 남은 제비나 노려보기의 수
	private int heldSlot = NONE;
	private int heldCount = 0;
	private boolean heldRune = false;
	private int seenTurns = 0;
	private GazeLine gaze = null;
	//끊기지 않은 줄의 비트
	private int strung = 0;
	//클로토를 관통한 줄과 그때 선 칸
	private int pinned = 0;
	private int pinnedCell = -1;
	private int[] threadAims = new int[FateThread.LINES];
	private final ArrayList<Integer> measured = new ArrayList<>();
	//페이즈가 바뀌거나 쓰러지거나 마비되면 늘려서 예약해 둔 단계를 무효로 만듦
	private int generation = 0;

	{
		spriteClass = MoiraiSprite.class;

		HP = HT = stronger() ? STRONG_HEALTH : HEALTH;
		EXP = 60;
		defenseSkill = 22;
		//홀 어디에 있든 보고 쏠 수 있게
		viewDistance = MoiraiLevel.HEIGHT;

		properties.add( Property.BOSS );
	}

	//공격 한 번에서 마법인 몫. 물리 몫이 방어구를 지난 뒤 더함
	private int strikeMagic = 0;

	@Override
	public int damageRoll() {
		int dmg = Random.NormalIntRange( 20, 30 );
		strikeMagic = magicOf( dmg );
		return dmg - strikeMagic;
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		int magic = Math.round( strikeMagic * AscensionChallenge.statModifier( this ) );
		return super.attackProc( enemy, damage + magicDealt( enemy, magic ) );
	}

	private int magicOf( int dmg ) {
		return (int) (dmg * sister().magic);
	}

	private static int magicDealt( Char ch, int magic ) {
		if (magic <= 0 || ch.isImmune( FateMagic.class )) return 0;
		return Math.max( 0, Math.round( magic * ch.resist( FateMagic.class ) ) - ch.magicDrRoll() );
	}

	@Override
	public int attackSkill( Char target ) {
		return 38;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 8 );
	}

	private static MoiraiLevel hall() {
		return (MoiraiLevel) Dungeon.level;
	}

	public int phase() {
		return thresholds.phase();
	}

	public Sister sister() {
		if (order != null) return order[lastPhase - 1];
		for (Sister s : Sister.values()) {
			if (s.text == getClass()) return s;
		}
		return Sister.CLOTHO;
	}

	@Override
	public String name() {
		return order == null ? super.name() : Messages.get( sister().text, "name" );
	}

	@Override
	public String description() {
		return Messages.get( sister().text, "desc" );
	}

	@Override
	public CharSprite sprite() {
		CharSprite copy = super.sprite();
		if (copy instanceof MoiraiSprite) ((MoiraiSprite) copy).dress( sister() );
		return copy;
	}

	@Override
	public Class<?> rankingsCause() {
		return order == null ? super.rankingsCause() : sister().text;
	}

	//체력 하나를 셋이 나눠 쓰지만 나선 자매의 몫만 보임
	@Override
	public int barHP() {
		return Math.max( 0, Math.min( barHT(), HP - HiddenBossThresholds.phaseFloor( lastPhase, HT ) ) );
	}

	@Override
	public int barHT() {
		return HiddenBossThresholds.phaseTop( lastPhase, HT ) - HiddenBossThresholds.phaseFloor( lastPhase, HT );
	}

	public boolean started() {
		return started;
	}

	public boolean casting() {
		return casting;
	}

	private boolean busy() {
		return casting || runeComing || staresLeft > 0 || held() || Dungeon.hero.buff( TighteningThreads.class ) != null;
	}

	//다음 자매가 가득 찬 체력으로 나오도록 자매가 바뀌는 자리에서도 멈춤
	private int nextFloor() {
		int floor = HiddenBossThresholds.nextThresholdHp( HP, HT );
		int share = HiddenBossThresholds.phaseFloor( lastPhase, HT );
		if (share < HP) floor = Math.max( floor, share );
		return floor;
	}

	@Override
	protected int hpFloor( int dmg, Object src ) {
		int floor = nextFloor();
		return floor >= 0 ? floor : NO_HP_FLOOR;
	}

	@Override
	public float lockedFloorTimePerHealth( boolean strongerBosses ) {
		return strongerBosses ? 1/3f : 1/2f;
	}

	@Override
	public void damage( int dmg, Object src ) {
		int floor = nextFloor();
		super.damage( floor < 0 ? dmg : Math.min( dmg, HP - floor ), src );
		if (isAlive()) onHealthChanged();
	}

	private void onHealthChanged() {
		int reached = thresholds.phase();
		final int slot = thresholds.update( HP, HT, !busy() );
		if (thresholds.phase() != reached) newPhase();
		if (slot < 0) return;

		//임계점을 넘긴 타격의 처리가 끝난 뒤 시전 시작
		casting = true;
		final int gen = generation;
		Actor.add( new Actor() {
			{
				actPriority = VFX_PRIO;
			}

			@Override
			protected boolean act() {
				Actor.remove( this );
				if (isAlive() && gen == generation) cast( slot );
				return true;
			}
		} );
	}

	private boolean held() {
		return heldSlot != NONE || heldRune;
	}

	private void cast( int slot ) {
		perform( slot, sister() == Sister.LACHESIS ? MEASURES[slot] : sister() == Sister.ATROPOS ? STARES[slot] : 1 );
	}

	//마비된 채 임계점에 닿았으면 풀릴 때까지 미룸
	private void perform( int slot, int count ) {
		castSlot = slot;
		casting = paralysed <= 0;
		if (!casting) {
			heldSlot = slot;
			heldCount = count;
			return;
		}
		switch (sister()) {
			case CLOTHO:
				yell( Messages.get( this, "spin" ) );
				if (sprite != null) sprite.showStatus( CharSprite.WARNING, Messages.get( this, "spinning" ) );
				spin( slot );
				break;
			case LACHESIS:
				yell( Messages.get( this, "measure" ) );
				measure( slot, count );
				break;
			default:
				yell( Messages.get( this, "stare" ) );
				staresLeft = count;
				beginStare();
				break;
		}
	}

	private int countLeft() {
		return sister() == Sister.LACHESIS ? measuresLeft : sister() == Sister.ATROPOS ? staresLeft : 1;
	}

	private void hold() {
		if (casting) {
			heldSlot = castSlot;
			heldCount = countLeft();
		}
		if (runeComing) heldRune = true;
		dropCast();
		if (sprite != null) sprite.idle();
	}

	private void showCast() {
		if (sprite instanceof MoiraiSprite) ((MoiraiSprite) sprite).cast();
	}

	//노려보며 옮겨 선 뒤 걷는 동작이 남지 않게 시전하던 모습으로 돌아감
	@Override
	public void onMotionComplete() {
		super.onMotionComplete();
		if (casting && sprite != null) {
			if (staresLeft > 0) sprite.turnTo( pos, Dungeon.hero.pos );
			sprite.idle();
		}
	}

	@Override
	protected boolean act() {
		Hero hero = Dungeon.hero;
		watch( hero );
		//정화 등으로 조임이 먼저 사라졌으면 줄도 함께 걷음
		if (strung != 0 && (hero == null || hero.buff( TighteningThreads.class ) == null)) endThreads();
		restring();

		state = HUNTING;
		if (hero != null && hero.isAlive()) {
			aggro( hero );
			target = hero.pos;
		}

		if (paralysed > 0) {
			if (casting || runeComing) hold();
		} else if (heldRune) {
			heldRune = false;
			warnRune();
		} else if (heldSlot != NONE) {
			int held = heldSlot;
			heldSlot = NONE;
			perform( held, heldCount );
			spend( TICK );
			return true;
		}

		if (casting) {
			spend( TICK );
			return true;
		}

		//시전할 수 없던 동안 닿은 임계점
		int slot = thresholds.update( HP, HT, !busy() );
		if (slot >= 0) {
			cast( slot );
			spend( TICK );
			return true;
		}

		if (!busy() && ++runeCounter >= RUNE_EVERY && paralysed <= 0) {
			runeCounter = 0;
			warnRune();
		}
		return actAroundThreads();
	}

	//자기가 길을 막아 실을 다 끊는 데 걸리는 턴이 늘면 그만큼 조임을 늦춤
	private boolean actAroundThreads() {
		TighteningThreads tightening = Dungeon.hero.buff( TighteningThreads.class );
		if (strung == 0 || tightening == null) return super.act();
		int before = turnsToCut( Dungeon.hero, throughMap() );
		boolean next = super.act();
		if (strung != 0) tightening.delay( turnsToCut( Dungeon.hero, throughMap() ) - before );
		return next;
	}

	private void begin() {
		started = true;
		Statistics.moiraiDone = true;

		Document.unlock( Document.MOIRAI_HINTS );
		Legacy.onHiddenBossMet( sister().text );

		Dungeon.level.seal();
		BossHealthBar.assignBoss( this );

		Dungeon.observe();
		appear();
		Dungeon.hero.interrupt();
		Dungeon.hero.checkVisibleMobs();
		Sample.INSTANCE.play( Assets.Sounds.CHARGEUP );
		GLog.w( Messages.get( this, "begin" ) );
		yell( Messages.get( this, "intro" ) );
	}

	@Override
	protected boolean getCloser( int target ) {
		if (rooted || pierced() || target == pos || !Dungeon.level.insideMap( target )) return false;

		boolean[] passable = Dungeon.level.passable.clone();
		for (Char ch : Actor.chars()) {
			if (ch != this && !(ch instanceof FateThread)) passable[ch.pos] = false;
		}
		passable[target] = true;
		int step = PathFinder.getStep( pos, target, passable );
		if (step < 0 || step == pos || !Dungeon.level.passable[step]) return false;

		Char inWay = Actor.findChar( step );
		if (inWay instanceof FateThread) {
			((FateThread) inWay).lift();
		} else if (inWay != null) {
			return false;
		}
		move( step );
		restring();
		return true;
	}

	private boolean pierced() {
		if (pos != pinnedCell) pinned = 0;
		return pinned != 0;
	}

	//관통된 동안에는 돌에 가리지 않은 적을 거리와 상관없이 침
	@Override
	protected boolean canAttack( Char enemy ) {
		return super.canAttack( enemy ) || (pierced() && sees( pos, enemy.pos ));
	}

	@Override
	protected boolean doAttack( Char enemy ) {
		if (!Dungeon.level.adjacent( pos, enemy.pos ) && (Dungeon.level.heroFOV[pos] || Dungeon.level.heroFOV[enemy.pos])) {
			GameScene.effect( new ThreadLash( pos, enemy.pos, Sister.CLOTHO.colors ) );
		}
		return super.doAttack( enemy );
	}

	private void warn( Iterable<Integer> cells, float delay ) {
		for (int cell : cells) GameScene.castTargetedCell( cell, delay );
		Dungeon.hero.interrupt();
	}

	private void hurt( Char ch, int min, int max, String cause ) {
		int dmg = Random.NormalIntRange( min, max );
		int magic = magicOf( dmg );
		int dealt = Math.max( 0, dmg - magic - ch.drRoll() ) + magicDealt( ch, magic );
		if (ch == Dungeon.hero) tell( cause );
		ch.damage( dealt, this );
		if (ch == Dungeon.hero && !ch.isAlive()) {
			Dungeon.fail( this );
			GLog.n( GLog.MONSTER | GLog.HERO, Messages.get( this, cause + "_kill", name() ) );
		}
	}

	//맞은 까닭
	private void tell( String cause ) {
		GLog.n( GLog.MONSTER | GLog.HERO, Messages.get( this, cause + "_hit", name() ) );
	}

	private void warnRune() {
		runeComing = true;
		final ArrayList<Integer> cells = new ArrayList<>();
		for (int i : PathFinder.NEIGHBOURS9) {
			int cell = Dungeon.hero.pos + i;
			if (!hall().wall( cell )) cells.add( cell );
		}
		if (sprite != null) sprite.showStatus( CharSprite.WARNING, Messages.get( this, "rune_ready" ) );
		Dungeon.hero.interrupt();
		later( RUNE_WARNING - 1, () -> {
			warn( cells, 1 );
			later( 1, () -> burst( cells ) );
		} );
	}

	private void burst( ArrayList<Integer> cells ) {
		runeComing = false;
		Sample.INSTANCE.play( Assets.Sounds.BLAST );
		for (int cell : cells) {
			if (Dungeon.level.heroFOV[cell]) CellEmitter.get( cell ).burst( BlastParticle.FACTORY, 6 );
			Char ch = Actor.findChar( cell );
			if (ch instanceof FateThread) {
				((FateThread) ch).snap();
			} else if (ch != null && ch != this) {
				hurt( ch, RUNE_MIN, RUNE_MAX, "rune" );
			}
		}
	}

	private void spin( final int slot ) {
		threadAims = aims();
		final LinkedHashSet<Integer> cells = new LinkedHashSet<>();
		for (int i = 0; i < threadAims.length; i++) {
			cells.addAll( line( MoiraiLevel.stele( i ), threadAims[i] ) );
			lightStele( i );
		}
		warn( cells, THREAD_WARNING );
		showCast();
		later( THREAD_WARNING, () -> {
			Sample.INSTANCE.play( Assets.Sounds.CHAINS );
			strung = (1 << threadAims.length) - 1;
			pinnedCell = pos;
			pinned = linesThrough( pos );
			ArrayList<Char> caught = new ArrayList<>();
			for (int cell : cells) {
				Char ch = Actor.findChar( cell );
				if (ch != null && !(ch instanceof FateThread)) caught.add( ch );
			}
			for (Char ch : caught) {
				if (ch != this) hurt( ch, THREAD_MIN, THREAD_MAX, "thread" );
				if (!ch.isAlive()) continue;
				Roots.prolong( ch, Restraint.THREAD, 1 );
				Roots.strands( ch, linesThrough( ch.pos ) );
			}
			restring();
			showStrings();
			casting = false;
			if (Dungeon.hero.isAlive()) {
				int turns = turnsToCut( Dungeon.hero, throughMap() ) + SPARE_TURNS[slot];
				Buff.affect( Dungeon.hero, TighteningThreads.class ).start( turns, TIGHTEN_DAMAGE[slot] );
				//줄이 끊기거나 조일 때까지 속박
				for (Char ch : caught) {
					if (ch.isAlive() && ch.buff( Roots.class ) != null) Roots.prolong( ch, Restraint.THREAD, turns );
				}
				GLog.w( Messages.get( this, "strung" ) );
				Dungeon.hero.interrupt();
			} else {
				endThreads();
			}
			postpone( STRUNG_REST );
			if (sprite != null) sprite.idle();
		} );
	}

	//비석마다의 과녁. 과녁이 그 비석 자리에 있으면 방향이 없어 홀 가운데를 겨눔
	private int[] aims() {
		int[] aims = { pos, MoiraiLevel.CENTRE, Dungeon.hero.pos };
		for (int i = 0; i < aims.length; i++) {
			if (aims[i] == MoiraiLevel.stele( i )) aims[i] = MoiraiLevel.CENTRE;
		}
		return aims;
	}

	//비석에서 과녁을 지나 벽까지 한쪽으로 이어지는 칸. 비석이 없으면 그 자리에도 실이 놓임
	public static ArrayList<Integer> line( int stele, int aim ) {
		ArrayList<Integer> cells = new ArrayList<>();
		for (int cell : new Ballistica( stele, aim, Ballistica.WONT_STOP ).path) {
			if (hall().wall( cell )) break;
			cells.add( cell );
		}
		return cells;
	}

	private void lightStele( int sister ) {
		int stele = MoiraiLevel.stele( sister );
		if (hall().steleStands( sister )) hall().flashRune( stele );
		if (Dungeon.level.heroFOV[stele]) {
			CellEmitter.get( stele ).burst( FateLight.factory( DungeonTilemap.tileCenterToWorld( stele ), Sister.values()[sister].colors[2] ), STELE_LIGHTS );
		}
	}

	//줄이 끊겼어도 지나던 칸인지까지 보려면 strung 대신 모든 줄을 줌
	private int linesThrough( int cell, int lines ) {
		int through = 0;
		for (int i = 0; i < threadAims.length; i++) {
			if ((lines >> i & 1) != 0 && line( MoiraiLevel.stele( i ), threadAims[i] ).contains( cell )) through |= 1 << i;
		}
		return through;
	}

	private int linesThrough( int cell ) {
		return linesThrough( cell, strung );
	}

	private int[] throughMap() {
		int[] through = new int[Dungeon.level.length()];
		for (int i = 0; i < threadAims.length; i++) {
			if ((strung >> i & 1) == 0) continue;
			for (int cell : line( MoiraiLevel.stele( i ), threadAims[i] )) through[cell] |= 1 << i;
		}
		return through;
	}

	private void showStrings() {
		hall().showStrings( strung, threadAims );
	}

	//영웅이 관통된 칸의 줄을 그 자리에서 끊음
	public static boolean cutUnderfoot( Hero hero ) {
		Moirai boss = live();
		int here = boss == null ? 0 : boss.linesThrough( hero.pos );
		if (here == 0) return false;
		hero.sprite.operate( hero.pos );
		hero.busy();
		hero.spendAndNext( hero.attackDelay() );
		FateThread.cut( here, hero.pos );
		return true;
	}

	//걷기 한 칸과 치기(선 칸의 줄 끊기 포함)를 한 턴씩 써서 줄을 모두 끊는 가장 짧은 턴. 관통된 줄을 다 끊기 전에는 못 걸음
	private static int turnsToCut( Hero hero, int[] through ) {
		int from = hero.pos, length = through.length, masks = 1 << FateThread.LINES;
		int bound = hero.rooted ? through[from] : 0;
		boolean[] walkable = new boolean[length], cuttable = new boolean[length];
		int all = 0;
		for (int cell = 0; cell < length; cell++) {
			Char ch = Actor.findChar( cell );
			walkable[cell] = Dungeon.level.passable[cell] && (ch == null || ch == hero || ch instanceof FateThread);
			cuttable[cell] = cell == from || ch == null || ch instanceof FateThread;
			if (cuttable[cell]) all |= through[cell];
		}
		boolean[] seen = new boolean[length * masks];
		ArrayList<Integer> now = new ArrayList<>();
		now.add( from * masks + all );
		seen[from * masks + all] = true;
		for (int turns = 0; !now.isEmpty(); turns++) {
			ArrayList<Integer> next = new ArrayList<>();
			for (int at : now) {
				int cell = at / masks, left = at % masks;
				if (left == 0) return turns;
				for (int i : PathFinder.NEIGHBOURS9) {
					int to = cell + i;
					if (!Dungeon.level.insideMap( to )) continue;
					int here = cuttable[to] ? through[to] & left : 0;
					int state;
					if (here != 0) state = cell * masks + (left & ~here);
					else if (walkable[to] && (left & bound) == 0) state = to * masks + left;
					else continue;
					if (seen[state]) continue;
					seen[state] = true;
					next.add( state );
				}
			}
			now = next;
		}
		return UNREACHABLE;
	}

	//남은 줄에서 누가 섰다 떠난 칸을 다시 이음
	private void restring() {
		if (strung == 0) return;
		int[] through = throughMap();
		for (int cell = 0; cell < through.length; cell++) {
			if (through[cell] != 0 && Actor.findChar( cell ) == null) FateThread.lay( cell, through[cell], threadAims );
		}
	}

	//줄이 하나 이상 끊어진 뒤
	static void onLinesCut( int lines ) {
		Moirai boss = live();
		if (boss != null) {
			boss.strung &= ~lines;
			boss.pinned &= ~lines;
			boss.showStrings();
			boss.unroot( lines );
		}
		Hero hero = Dungeon.hero;
		if (hero == null || hero.buff( TighteningThreads.class ) == null) return;
		if (FateThread.linesLeft() == 0) {
			GLog.p( GLog.MONSTER | GLog.DUNGEON, Messages.get( Moirai.class, "all_cut" ) );
			endThreads();
		}
	}

	//cut 줄이 지나던 칸에서 남은 줄이 없는 것을 풀어 줌
	//공간이동으로 줄에서 벗어난 것은 줄이 모두 사라져야 풀림
	private void unroot( int cut ) {
		for (Char ch : Actor.chars()) {
			boolean away = strung == 0 && Roots.heldBy( ch, Restraint.THREAD );
			if (linesThrough( ch.pos, cut ) == 0 && !away) continue;
			int left = linesThrough( ch.pos );
			if (left == 0) Buff.detach( ch, Roots.class );
			else           Roots.strands( ch, left );
		}
	}

	private void dropStrings() {
		int cut = strung;
		strung = 0;
		pinned = 0;
		if (cut == 0) return;
		showStrings();
		unroot( cut );
	}

	private static void endThreads() {
		Moirai boss = live();
		if (boss != null) boss.dropStrings();
		if (Dungeon.hero != null) Buff.detach( Dungeon.hero, TighteningThreads.class );
		FateThread.clearAll();
	}

	//남은 줄마다 조임. 영웅이 어디에 있든 같음
	private void tighten( int damage ) {
		int left = FateThread.linesLeft();
		if (left > 0) {
			Sample.INSTANCE.play( Assets.Sounds.CHAINS );
			if (Dungeon.hero.sprite != null) Dungeon.hero.sprite.flash();
			hurt( Dungeon.hero, damage * left, damage * left, "tighten" );
		}
		endThreads();
	}

	//머리 위에 잰 거리를 띄우고, 정해진 턴 뒤 그 거리가 아닌 칸을 모두 침
	private void measure( int slot, int count ) {
		boolean ahead = slot == MEASURES.length - 1;
		int steps = slot == 0 ? FIRST_MEASURE_STEPS : MEASURE_STEPS;
		measured.clear();
		int late = drawDistances( ahead ? count : 1, steps );
		tellDistances();
		countMeasure( count, steps + late );
	}

	private void tellDistances() {
		//하나뿐이면 머리 위 숫자로 충분함
		if (measured.size() > 1) {
			StringBuilder all = new StringBuilder();
			for (int n : measured) all.append( all.length() == 0 ? "" : ", " ).append( n );
			GLog.w( Messages.get( this, "distances", all ) );
		}
		Dungeon.hero.interrupt();
	}

	private void countMeasure( final int count, final int turns ) {
		measuresLeft = count;
		final int n = measured.get( 0 );
		final ArrayList<Integer> struck = new ArrayList<>();
		showCast();
		if (sprite != null) sprite.showStatus( CharSprite.WARNING, Integer.toString( n ) );
		if (turns == 1) markDistance( n, struck );
		later( 1, () -> {
			if (turns > 1) countMeasure( count, turns - 1 );
			else strikeDistance( struck, count );
		} );
	}

	private void markDistance( int n, ArrayList<Integer> struck ) {
		boolean[] safe = safeAt( n );
		for (int cell = 0; cell < Dungeon.level.length(); cell++) {
			if (hall().wall( cell ) || hall().stone( cell )) continue;
			if (!safe[cell]) struck.add( cell );
		}
		warn( struck, 1 );
	}

	private void strikeDistance( ArrayList<Integer> struck, int count ) {
		measured.remove( 0 );
		Sample.INSTANCE.play( Assets.Sounds.RAY );
		for (int cell : struck) {
			if (Dungeon.level.heroFOV[cell]) CellEmitter.get( cell ).burst( PurpleParticle.BURST, 1 );
			Char ch = Actor.findChar( cell );
			if (ch == null || ch == this || ch instanceof FateThread) continue;
			hurt( ch, MEASURE_MIN, MEASURE_MAX, "measure" );
		}
		if (count > 1) {
			int late = 0;
			if (measured.isEmpty()) {
				late = drawDistances( 1, MEASURE_STEPS );
				tellDistances();
			}
			countMeasure( count - 1, MEASURE_STEPS + late );
		} else {
			endCast();
		}
	}

	//안전한 칸: 자매에게서 정확히 n칸
	private boolean[] safeAt( int n ) {
		boolean[] safe = new boolean[Dungeon.level.length()];
		for (int cell = 0; cell < safe.length; cell++) {
			safe[cell] = !hall().wall( cell ) && !hall().stone( cell ) && Dungeon.level.distance( pos, cell ) == n;
		}
		return safe;
	}

	//영웅이 그 턴 안에 닿을 수 있는 거리만 차례로 뽑아 measured에 더함. 묶여 있어 걸음이 모자라면 늦춘 턴 수를 돌려줌
	private int drawDistances( int count, int steps ) {
		Hero hero = Dungeon.hero;
		int late = 0, passed = 0;
		int still = stillTurns( hero );
		boolean[] reach = null;
		int previous = Dungeon.level.distance( pos, hero.pos );
		for (int i = 0; i < count; i++) {
			ArrayList<Integer> options = new ArrayList<>();
			boolean[] from = reach;
			int turns;
			do {
				boolean[] starting = from != null ? from : new boolean[Dungeon.level.length()];
				if (from == null) starting[hero.pos] = true;
				turns = i == 0 ? steps + late : MEASURE_STEPS;
				int free = Math.max( 0, turns - Math.max( 0, still - passed ) );
				reach = walk( starting, (int) (free * hero.speed()) );
				for (int n = 1; n < Dungeon.level.width(); n++) {
					if (n != previous && hits( reach, safeAt( n ) )) options.add( n );
				}
				if (options.isEmpty() && hits( reach, safeAt( previous ) )) options.add( previous );
			} while (options.isEmpty() && i == 0 && ++late < MAX_LATE);
			if (options.isEmpty()) break;
			passed += turns;
			int n = Random.element( options );
			measured.add( n );
			boolean[] safe = safeAt( n );
			for (int cell = 0; cell < reach.length; cell++) reach[cell] &= safe[cell];
			previous = n;
		}
		//갇혀 어디로도 못 가면 지금 거리를 잼
		if (measured.isEmpty()) measured.add( previous );
		return late;
	}

	private static int stillTurns( Hero hero ) {
		float turns = 0;
		if (hero.buff( Roots.class ) != null) turns = hero.buff( Roots.class ).cooldown();
		if (hero.buff( Paralysis.class ) != null) turns = Math.max( turns, hero.buff( Paralysis.class ).cooldown() );
		return (int) Math.ceil( turns );
	}

	private boolean[] walk( boolean[] from, int steps ) {
		boolean[] now = from.clone();
		for (int s = 0; s < steps; s++) {
			boolean[] next = now.clone();
			for (int cell = 0; cell < now.length; cell++) {
				if (!now[cell]) continue;
				for (int i : PathFinder.NEIGHBOURS8) {
					int to = cell + i;
					if (hall().wall( to ) || !Dungeon.level.passable[to]) continue;
					Char ch = Actor.findChar( to );
					if (ch == null || ch == Dungeon.hero) next[to] = true;
				}
			}
			now = next;
		}
		return now;
	}

	private static boolean hits( boolean[] cells, boolean[] others ) {
		for (int i = 0; i < cells.length; i++) {
			if (cells[i] && others[i]) return true;
		}
		return false;
	}

	//눈에서 영웅까지 이어지는 칸. 돌에 막히면 그 돌에서 끝남
	private static ArrayList<Integer> sight( int from, int to ) {
		ArrayList<Integer> cells = new ArrayList<>();
		for (int cell : new Ballistica( from, to, Ballistica.WONT_STOP ).path) {
			if (cell == from) continue;
			cells.add( cell );
			if (cell == to || hall().stone( cell ) || hall().wall( cell )) break;
		}
		return cells;
	}

	private static boolean sees( int from, int to ) {
		ArrayList<Integer> cells = sight( from, to );
		return !cells.isEmpty() && cells.get( cells.size() - 1 ) == to;
	}

	//폭만큼 나란한 줄의 칸. [줄][보스에서 떨어진 칸 수]이고 자르지 않는 칸은 NONE.
	//through면 돌을 지나 벽까지, 아니면 돌에서 멈춤. 가장 넓으면 보스가 선 줄부터
	private static int[][] swath( int from, int to, int width, boolean through ) {
		int dx = to % W - from % W, dy = to / W - from / W;
		int length = Math.max( Math.abs( dx ), Math.abs( dy ) );
		boolean flat = Math.abs( dx ) >= Math.abs( dy );
		ArrayList<Integer> path = new Ballistica( from, to, Ballistica.WONT_STOP ).path;
		int[][] swath = new int[width][MoiraiLevel.HEIGHT + width];
		for (int lane = 0; lane < width; lane++) {
			Arrays.fill( swath[lane], NONE );
			int aside = lane - width / 2;
			for (int at = width < WIDEST ? 1 : 0; at < swath[lane].length; at++) {
				//가운데 줄이 지도를 벗어난 뒤에도 옆 줄은 이어지므로, 줄의 모양을 되풀이해 이어 감
				int x = path.get( at % length ) % W + at / length * dx + (flat ? 0 : aside);
				int y = path.get( at % length ) / W + at / length * dy + (flat ? aside : 0);
				int cell = x + y * W;
				if (cell == from && x >= 0) continue;
				if (x < 0 || x >= W || y < 0 || y >= MoiraiLevel.HEIGHT || hall().wall( cell )) {
					if (width < WIDEST) break;
					continue;
				}
				swath[lane][at] = cell;
				if (!through && hall().stone( cell )) break;
			}
		}
		return swath;
	}

	//자를 칸. 가장 넓으면 보스와 닿는 칸을 모두 더함
	private static LinkedHashSet<Integer> cutCells( int from, int[][] swath ) {
		LinkedHashSet<Integer> cells = new LinkedHashSet<>();
		for (int[] lane : swath) {
			for (int cell : lane) if (cell != NONE) cells.add( cell );
		}
		if (swath.length == WIDEST) {
			for (int i : PathFinder.NEIGHBOURS8) if (!hall().wall( from + i )) cells.add( from + i );
		}
		return cells;
	}

	private void beginStare() {
		seenTurns = 0;
		if (sprite != null) {
			showCast();
			sprite.showStatus( CharSprite.WARNING, Messages.get( this, "shears" ) );
		}
		announce( stareTurns() );
	}

	//정해진 세기로는 어떻게 움직여도 맞는 자리면, 피할 길이 생기는 만큼만 더 셈
	private int stareTurns() {
		Hero hero = Dungeon.hero;
		for (int turns = STARE_TURNS; turns < MAX_LATE; turns++) {
			if (new Plan().avoidable( pos, hero.pos, 0, turns, 0 )) return turns;
		}
		return STARE_TURNS;
	}

	//다음에 노려볼 칸을 한 턴 먼저 알리고, 영웅의 행동 뒤에 그리로 옮겨 가 노려봄
	private void announce( final int left ) {
		final int next = nextSpot( left );
		GameScene.castTargetedCell( next, 1, STARE_MARK );
		Dungeon.hero.interrupt();
		later( 1, () -> {
			walkTo( next );
			stare( left );
		} );
	}

	//피할 길이 남는 칸 가운데 임의로. 영웅이 한 걸음으로는 가려질 수 없는 칸을 먼저 고름
	private int nextSpot( int left ) {
		Plan plan = new Plan();
		int hero = Dungeon.hero.pos;
		ArrayList<Integer> spots = plan.spots( pos, hero );
		Random.shuffle( spots );
		int best = -1, bestWorth = -1;
		for (int spot : spots) {
			if (bestWorth == 3) break;
			int worth = plan.hides( pos, hero, spot ) ? 0 : 1;
			if (worth + 2 > bestWorth && plan.avoidableAt( spot, pos, hero, seenTurns, left, 0 )) worth += 2;
			if (worth > bestWorth) {
				best = spot;
				bestWorth = worth;
			}
		}
		return best;
	}

	private void walkTo( int spot ) {
		ArrayList<Integer> way = way( pos, Dungeon.hero.pos, spot );
		if (way.isEmpty()) return;
		int from = pos;
		move( way.get( way.size() - 1 ) );
		if (sprite instanceof MoiraiSprite) {
			((MoiraiSprite) sprite).walk( from, way );
		} else {
			moveSprite( from, pos );
		}
	}

	private int strides() {
		return rooted || paralysed > 0 ? 0 : STARE_STEPS;
	}

	//from에서 spot까지 걷는 칸. 영웅이 길을 막으면 돌아서, 닿지 못하면 가장 가까운 칸까지
	private ArrayList<Integer> way( int from, int hero, int spot ) {
		ArrayList<Integer> reach = within( from, hero, strides() == 0 ? 0 : Dungeon.level.length() );
		int to = from;
		for (int cell : reach) {
			if (Dungeon.level.trueDistance( cell, spot ) < Dungeon.level.trueDistance( to, spot )) to = cell;
		}
		ArrayList<Integer> way = new ArrayList<>();
		for (int cell = to, at = reach.indexOf( to ); cell != from; ) {
			way.add( 0, cell );
			//앞서 닿은 이웃 칸일수록 from에 가까움
			for (int i = 0; i < at; i++) {
				if (Dungeon.level.adjacent( reach.get( i ), cell )) {
					cell = reach.get( i );
					at = i;
					break;
				}
			}
		}
		return way;
	}

	//한 번 노려보는 동안 영웅이 피할 길을 셈. 자매는 피할 길이 남는 칸으로만 움직인다고 봄
	private class Plan {

		private final int still = stillTurns( Dungeon.hero );
		private final HashSet<Integer> hopeless = new HashSet<>();
		private final HashMap<Integer, Boolean> sight = new HashMap<>();
		private final HashMap<Integer, ArrayList<Integer>> spots = new HashMap<>();

		private int key( int a, int b ) {
			return a * Dungeon.level.length() + b;
		}

		boolean sees( int from, int to ) {
			Boolean known = sight.get( key( from, to ) );
			if (known == null) sight.put( key( from, to ), known = Moirai.sees( from, to ) );
			return known;
		}

		//영웅이 보이는 칸. 없으면 가장 가까워지는 칸
		ArrayList<Integer> spots( int from, int hero ) {
			ArrayList<Integer> known = spots.get( key( from, hero ) );
			if (known != null) return known;
			ArrayList<Integer> seeing = new ArrayList<>();
			int nearest = from;
			for (int cell : within( from, hero, strides() )) {
				if (Dungeon.level.distance( cell, hero ) < STARE_DISTANCE) continue;
				if (sees( cell, hero )) seeing.add( cell );
				if (Dungeon.level.trueDistance( cell, hero ) < Dungeon.level.trueDistance( nearest, hero )) nearest = cell;
			}
			if (seeing.isEmpty()) seeing.add( sees( from, hero ) ? from : nearest );
			spots.put( key( from, hero ), seeing );
			return seeing;
		}

		//영웅이 이번 걸음으로 spot에서 가려질 수 있는지
		boolean hides( int from, int hero, int spot ) {
			for (int cell : within( hero, from, heroSteps( 0, still ) )) {
				if (cell != spot && !sees( spot, cell )) return true;
			}
			return false;
		}

		boolean avoidable( int from, int hero, int seen, int left, int turn ) {
			int key = ((key( from, hero ) * (STARE_TURNS + 1) + seen) * (MAX_LATE + 1) + left);
			if (hopeless.contains( key )) return false;
			for (int spot : spots( from, hero )) {
				if (avoidableAt( spot, from, hero, seen, left, turn )) return true;
			}
			hopeless.add( key );
			return false;
		}

		//spot에서 노려볼 때
		boolean avoidableAt( int spot, int from, int hero, int seen, int left, int turn ) {
			for (int cell : within( hero, from, heroSteps( turn, still ) )) {
				if (cell == spot) continue;
				int now = left <= STARE_TURNS && sees( spot, cell ) ? seen + 1 : seen;
				if (left > 1) {
					if (avoidable( spot, cell, now, left - 1, turn + 1 )) return true;
				} else if (now == 0) {
					return true;
				} else {
					LinkedHashSet<Integer> cut = cutCells( spot, aim( spot, cell, now ) );
					for (int aside : within( cell, spot, heroSteps( turn + 1, still ) )) {
						if (!cut.contains( aside )) return true;
					}
				}
			}
			return false;
		}
	}

	//한 번 이하로 가려졌으면 돌을 뚫음
	private boolean through( int seen ) {
		return STARE_TURNS - seen <= 1;
	}

	//자를 줄. 뚫지 못하는데 돌에 가려져 있으면 그 돌까지
	private int[][] aim( int from, int hero, int seen ) {
		if (through( seen ) || sees( from, hero )) return swath( from, hero, seen == STARE_TURNS ? WIDEST : 1, through( seen ) );
		ArrayList<Integer> cells = sight( from, hero );
		int[][] swath = new int[1][cells.size() + 1];
		swath[0][0] = NONE;
		for (int i = 0; i < cells.size(); i++) swath[0][i + 1] = cells.get( i );
		return swath;
	}

	//지금부터 turn턴이 지난 뒤의 한 턴에 영웅이 걷는 칸 수
	private static int heroSteps( int turn, int still ) {
		if (turn < still) return 0;
		float speed = Dungeon.hero.speed();
		return (int) ((turn + 1) * speed) - (int) (turn * speed);
	}

	//hero에서 steps칸 안에 설 수 있는 칸. 보스는 boss에 있는 것으로 봄
	private ArrayList<Integer> within( int hero, int boss, int steps ) {
		ArrayList<Integer> cells = new ArrayList<>();
		cells.add( hero );
		for (int from = 0, s = 0; s < steps; s++) {
			int until = cells.size();
			for (; from < until; from++) {
				for (int i : PathFinder.NEIGHBOURS8) {
					int cell = cells.get( from ) + i;
					if (cell == boss || hall().wall( cell ) || !Dungeon.level.passable[cell] || cells.contains( cell )) continue;
					Char ch = Actor.findChar( cell );
					if (ch == null || ch == Dungeon.hero || ch == this) cells.add( cell );
				}
			}
		}
		return cells;
	}

	//영웅이 보인 턴을 세고, 마지막 턴에 자를 칸을 못 박음
	private void stare( int left ) {
		int hero = Dungeon.hero.pos;
		boolean visible = sees( pos, hero );
		if (visible && left <= STARE_TURNS) seenTurns++;
		dropGaze();
		if (sprite != null) {
			//걷는 동안은 걷는 쪽을 보다가 멈추면 돌아봄
			if (!sprite.isMoving) sprite.turnTo( pos, hero );
			sprite.showStatus( CharSprite.WARNING, Integer.toString( left ) );
		}
		if (left > 1) {
			showGaze( sight( pos, hero ) );
			announce( left - 1 );
		} else {
			if (seenTurns == 0) {
				later( 1, () -> {
					staresLeft--;
					casting = false;
					nextStare();
				} );
				return;
			}
			boolean through = through( seenTurns );
			int[][] swath = aim( pos, hero, seenTurns );
			LinkedHashSet<Integer> pinned = cutCells( pos, swath );
			warn( pinned, 1 );
			showGaze( sight( pos, hero ) );
			later( 1, () -> {
				dropGaze();
				showCut( swath, pinned, hero, through );
				cut( pinned, hero );
			} );
		}
	}

	//보인 턴마다 굵어짐
	private void showGaze( ArrayList<Integer> cells ) {
		if (cells.isEmpty() || sprite == null || sprite.parent == null) return;
		gaze = new GazeLine( sprite, DungeonTilemap.raisedTileCenterToWorld( pos ),
				DungeonTilemap.raisedTileCenterToWorld( cells.get( cells.size() - 1 ) ), Math.max( 1, seenTurns ), Sister.ATROPOS.colors[2] );
		sprite.parent.add( gaze );
	}

	private void showCut( int[][] swath, LinkedHashSet<Integer> pinned, int aimed, boolean through ) {
		GameScene.effectOverFog( new ShearCut( pos, aimed, drawn( swath, through ), behind( swath, pinned ), Sister.ATROPOS.colors ) );
	}

	//줄마다 날이 지나는 칸. 멈춘 돌은 그 앞까지, 돌이 바로 앞이면 그 돌
	private static boolean[][] drawn( int[][] swath, boolean through ) {
		boolean[][] drawn = new boolean[swath.length][swath[0].length];
		for (int lane = 0; lane < swath.length; lane++) {
			for (int at = 0; at < swath[lane].length; at++) {
				int cell = swath[lane][at];
				drawn[lane][at] = cell != NONE && (through || !hall().stone( cell ) || (at == 1 && swath.length == 1));
			}
		}
		return drawn;
	}

	//줄에 들지 않는, 보스와 닿는 칸
	private static int[] behind( int[][] swath, LinkedHashSet<Integer> pinned ) {
		LinkedHashSet<Integer> rest = new LinkedHashSet<>( pinned );
		for (int[] lane : swath) {
			for (int cell : lane) rest.remove( cell );
		}
		int[] cells = new int[rest.size()];
		int i = 0;
		for (int cell : rest) cells[i++] = cell;
		return cells;
	}

	private void dropGaze() {
		if (gaze != null) gaze.killAndErase();
		gaze = null;
	}

	private void cut( LinkedHashSet<Integer> pinned, int aimed ) {
		Sample.INSTANCE.play( Assets.Sounds.HIT_SLASH );
		staresLeft--;
		casting = false;
		if (sprite != null) sprite.attack( aimed, () -> {
			if (sprite != null) sprite.idle();
		} );
		for (int cell : pinned) {
			Char ch = Actor.findChar( cell );
			if (ch != null && ch != this && !(ch instanceof FateThread)) hurt( ch, STARE_MIN, STARE_MAX, "stare" );
		}
		nextStare();
	}

	private void nextStare() {
		if (staresLeft > 0) {
			casting = true;
			beginStare();
		} else {
			endCast();
		}
	}

	//마지막으로 친 턴에 이어 움직이거나 때리지 않게 다음 턴부터 움직임
	private void endCast() {
		casting = false;
		postpone( TICK );
		if (sprite != null) sprite.idle();
	}

	//한 단계를 정해진 게임 시간 뒤에 실행함. 같은 시각에는 영웅의 행동 뒤에 옴.
	//그 사이 페이즈가 바뀌거나 쓰러졌으면 실행하지 않음
	private void later( float delay, Runnable step ) {
		final int gen = generation;
		Actor.addDelayed( new Actor() {
			{
				actPriority = MOB_PRIO;
			}

			@Override
			protected boolean act() {
				Actor.remove( this );
				if (!isAlive() || gen != generation || !(Dungeon.level instanceof MoiraiLevel)) return true;
				if (paralysed > 0) hold();
				else step.run();
				return true;
			}
		}, delay );
	}

	private void dropCast() {
		generation++;
		dropGaze();
		casting = false;
		runeComing = false;
		staresLeft = 0;
		measured.clear();
		TargetedCell.dismissAll();
	}

	private void cancelPatterns() {
		dropCast();
		heldSlot = NONE;
		heldRune = false;
		runeCounter = 0;
		dropStrings();
		endThreads();
	}

	private void newPhase() {
		cancelPatterns();
		int old = pos;
		Sister gone = sister();
		fell();
		lastPhase = thresholds.phase();
		Legacy.onHiddenBossMet( sister().text );

		pos = appearCell( hall(), sister().ordinal(), this );
		if (sprite instanceof MoiraiSprite) {
			((MoiraiSprite) sprite).change( gone, old, sister(), pos );
		}
		BossHealthBar.assignBoss( this, true );
		appear();
		Dungeon.level.occupyCell( this );
		timeToNow();
		spend( TICK );
		yell( Messages.get( this, "phase_" + sister().key() ) );
	}

	//비석에서 빛이 흘러나와 모이며 나타남
	private void appear() {
		if (!(sprite instanceof MoiraiSprite)) return;
		int stele = MoiraiLevel.stele( sister().ordinal() );
		hall().flashRune( stele );
		((MoiraiSprite) sprite).appear( stele, sister().colors[2], Dungeon.level.heroFOV[pos] );
	}

	private void fell() {
		hall().breakStele( sister().ordinal() );
		Bestiary.countEncounter( sister().text );
	}

	private static int appearCell( MoiraiLevel level, int sister, Char self ) {
		int stele = MoiraiLevel.stele( sister );
		int dx = (int) Math.signum( MoiraiLevel.CENTRE % W - stele % W );
		int dy = (int) Math.signum( MoiraiLevel.CENTRE / W - stele / W );
		int wanted = stele + dx + dy * W;
		int best = -1;
		for (int cell = 0; cell < level.length(); cell++) {
			Char ch = Actor.findChar( cell );
			if (level.wall( cell ) || level.stone( cell ) || cell == MoiraiLevel.ARRIVAL || (ch != null && ch != self)) continue;
			if (best < 0 || level.distance( cell, wanted ) < level.distance( best, wanted )) best = cell;
		}
		return best;
	}

	int strung() {
		return strung;
	}

	static Moirai live() {
		if (!(Dungeon.level instanceof MoiraiLevel)) return null;
		for (Mob m : Dungeon.level.mobs) {
			if (m instanceof Moirai && m.isAlive()) return (Moirai) m;
		}
		return null;
	}

	//층을 불러온 뒤 남은 줄을 다시 그림
	public void restoreStrings( MoiraiLevel level ) {
		level.showStrings( strung, threadAims );
	}

	public static boolean fightActive() {
		return live() != null;
	}

	//깨어 있는 채 나와 싸움을 시작하고, 나온 턴에는 그 자리에 있음
	public static void comeForth( MoiraiLevel level ) {
		Moirai boss = new Moirai();
		boss.order = Sister.values();
		Random.pushGenerator( Dungeon.seedForDepth( Dungeon.depth, MoiraiLevel.BRANCH ) );
			Random.shuffle( boss.order );
		Random.popGenerator();
		boss.pos = appearCell( level, boss.sister().ordinal(), boss );
		boss.state = boss.HUNTING;
		GameScene.add( boss );
		boss.begin();
		boss.watch( Dungeon.hero );
		boss.spend( TICK );
	}

	//옮겨 온 층의 화면이 뜬 뒤 보여야 해서 그때까지 들고 있음
	private static boolean noticed = false;

	public static void announceLater() {
		noticed = true;
	}

	public static void sayNotice() {
		if (noticed) GLog.w( GLog.MONSTER | GLog.DUNGEON, Messages.get( Moirai.class, "arrive" ) );
		noticed = false;
	}

	public static void endFightForGood() {
		Moirai boss = live();
		if (boss == null) return;

		Statistics.moiraiDone = true;
		boss.cancelPatterns();
		Dungeon.level.mobs.remove( boss );
		Actor.remove( boss );
		Dungeon.level.unseal();
	}

	@Override
	public void die( Object cause ) {
		cancelPatterns();

		GameScene.bossSlain();
		super.die( cause );
		leaveSpindle();
	}

	private void leaveSpindle() {
		Statistics.moiraiDone = true;
		fell();
		Dungeon.level.unseal();
		Legacy.onHiddenBossSlain( Moirai.class );
		dropLoot( new MoiraiSpindle(), trophyCell() ).sprite.drop();
		hall().openExit();

		yell( Messages.get( this, "defeated_" + sister().key() ) );
	}

	private int trophyCell() {
		return pos != MoiraiLevel.CENTRE ? pos : pos + W;
	}

	private static final String ORDER = "order";
	private static final String STARTED = "started";
	private static final String LAST_PHASE = "last_phase";
	private static final String RUNE_COUNTER = "rune_counter";
	private static final String HELD_SLOT = "held_slot";
	private static final String HELD_COUNT = "held_count";
	private static final String HELD_RUNE = "held_rune";
	private static final String STRUNG = "strung";
	private static final String PINNED = "pinned";
	private static final String PINNED_CELL = "pinned_cell";
	private static final String THREAD_AIMS = "thread_aims";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		thresholds.storeInBundle( bundle );
		if (order != null) {
			String[] names = new String[order.length];
			for (int i = 0; i < order.length; i++) names[i] = order[i].name();
			bundle.put( ORDER, names );
		}
		bundle.put( STARTED, started );
		bundle.put( LAST_PHASE, lastPhase );
		bundle.put( RUNE_COUNTER, runeCounter );
		//마비된 뒤 자매의 차례가 오기 전이면 시전이 아직 끊기지 않았지만 곧 끊길 것
		boolean breaking = paralysed > 0 && casting;
		bundle.put( HELD_SLOT, breaking ? castSlot : heldSlot );
		bundle.put( HELD_COUNT, breaking ? countLeft() : heldCount );
		bundle.put( HELD_RUNE, heldRune || (paralysed > 0 && runeComing) );
		bundle.put( STRUNG, strung );
		bundle.put( PINNED, pinned );
		bundle.put( PINNED_CELL, pinnedCell );
		bundle.put( THREAD_AIMS, threadAims );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		thresholds.restoreFromBundle( bundle );
		order = Sister.values();
		if (bundle.contains( ORDER )) {
			String[] names = bundle.getStringArray( ORDER );
			for (int i = 0; i < order.length; i++) order[i] = Sister.valueOf( names[i] );
		}
		started = bundle.getBoolean( STARTED );
		lastPhase = Math.max( 1, bundle.getInt( LAST_PHASE ) );
		runeCounter = bundle.getInt( RUNE_COUNTER );
		if (bundle.contains( HELD_SLOT )) heldSlot = bundle.getInt( HELD_SLOT );
		heldCount = bundle.getInt( HELD_COUNT );
		heldRune = bundle.getBoolean( HELD_RUNE );
		strung = bundle.getInt( STRUNG );
		pinned = bundle.getInt( PINNED );
		pinnedCell = bundle.getInt( PINNED_CELL );
		if (bundle.contains( THREAD_AIMS )) threadAims = bundle.getIntArray( THREAD_AIMS );
		if (started) BossHealthBar.assignBoss( this );
	}

	//실이 조일 때까지 영웅의 버프 줄에 남은 턴을 보임
	public static class TighteningThreads extends Buff {

		{
			type = buffType.NEGATIVE;
			announced = true;
		}

		private int total;
		private int left;
		private int damage;

		//정화는 몸에 걸린 속박만 풀고, 홀에 걸린 실은 직접 끊어야 함
		@Override
		public boolean cleansable() {
			return false;
		}

		void start( int turns, int damage ) {
			total = left = turns;
			this.damage = damage;
			timeToNow();
			spend( TICK );
		}

		void delay( int turns ) {
			if (turns <= 0) return;
			left += turns;
			total = Math.max( total, left );
		}

		@Override
		public boolean act() {
			Moirai boss = live();
			if (boss == null || FateThread.linesLeft() == 0) {
				endThreads();
				return true;
			}
			boss.restring();
			if (--left <= 0) {
				boss.tighten( damage );
			} else {
				if (left == 1) {
					GLog.w( Messages.get( this, "soon" ) );
					hall().flashStrings();
					Dungeon.hero.interrupt();
				}
				spend( TICK );
			}
			return true;
		}

		@Override
		public int icon() {
			return BuffIndicator.MOIRAI_TIGHTENING_THREADS;
		}

		@Override
		public float iconFadePercent() {
			return total <= 0 ? 0 : (total - left) / (float) total;
		}

		@Override
		public String iconTextDisplay() {
			return Integer.toString( left );
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", left );
		}

		private static final String TOTAL = "total";
		private static final String LEFT = "left";
		private static final String DAMAGE = "damage";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( TOTAL, total );
			bundle.put( LEFT, left );
			bundle.put( DAMAGE, damage );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			total = bundle.getInt( TOTAL );
			left = bundle.getInt( LEFT );
			damage = bundle.getInt( DAMAGE );
		}
	}
}
