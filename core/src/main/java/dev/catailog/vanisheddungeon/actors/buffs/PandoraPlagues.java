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

package dev.catailog.vanisheddungeon.actors.buffs;

import dev.catailog.vanisheddungeon.actors.AttackSource;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.actors.blobs.Electricity;
import dev.catailog.vanisheddungeon.actors.blobs.PandoraBlob;
import dev.catailog.vanisheddungeon.actors.blobs.ToxicGas;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.Pandora;
import dev.catailog.vanisheddungeon.actors.mobs.PandoraBox;
import dev.catailog.vanisheddungeon.effects.AreaBurst;
import dev.catailog.vanisheddungeon.effects.CellParticles;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.Lightning;
import dev.catailog.vanisheddungeon.effects.TargetedCell;
import dev.catailog.vanisheddungeon.effects.particles.FlameParticle;
import dev.catailog.vanisheddungeon.effects.particles.SparkParticle;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.Camera;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashSet;

//판도라에게 붙어 풀려난 재앙을 굴린다. 보스가 굳거나 마비되어도 재앙은 멈추지 않아야 해서 보스의 차례와 따로 돈다.
//과녁이 뜨는 공격은 판도라의 것까지 모두 여기로 모아, 영웅이 피할 칸을 한곳에서 지킨다
public class PandoraPlagues extends Buff {

	public enum Plague {
		FLAME( 0xFF5A14 ),
		GAS( 0x46DC50 ),
		BOLT( 0x50B4FF ),
		DARK( 0x7A5CC8 ),
		SHADES( 0xC896F0 ),
		HOPE( 0xFFF08C );

		public final int color;

		Plague( int color ) {
			this.color = color;
		}
	}

	//상자 다섯에 든 것. 희망은 재앙이 아님
	public static final int COUNT = 5;

	public enum Kind {
		FLAME( 12, 18 ),
		BOLT( 18, 28 ),
		BREATH( 20, 32 ),
		SWIRL( 22, 34 ),
		RUIN( 26, 38 );

		private final int min, max;

		Kind( int min, int max ) {
			this.min = min;
			this.max = max;
		}
	}

	//저항과 면역이 재앙 전체를 지우지 못하게 피해의 출처를 따로 둠
	public static class Calamity extends AttackSource {
		Calamity( Char pandora ) {
			super( pandora );
		}
	}

	public static class Strike implements Bundlable {
		private Kind kind;
		private int[] cells;
		private int due;

		private static final String KIND = "kind";
		private static final String CELLS = "cells";
		private static final String DUE = "due";

		@Override
		public void storeInBundle( Bundle bundle ) {
			bundle.put( KIND, kind );
			bundle.put( CELLS, cells );
			bundle.put( DUE, due );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			kind = bundle.getEnum( KIND, Kind.class );
			cells = bundle.getIntArray( CELLS );
			due = bundle.getInt( DUE );
		}

		public Kind kind() {
			return kind;
		}

		public int[] cells() {
			return cells;
		}
	}

	private static final int NOWHERE = -1;

	private static final int FIRE_MIN = 8, FIRE_MAX = 12;
	private static final int GAS_MIN = 6, GAS_MAX = 10;
	private static final int BURN_TURNS = 3;
	private static final int WEAK_TURNS = 3;
	private static final int FLAME_LASTS = 5;
	//한 턴에 한 번씩 다시 깔아 둠. 블롭이 먼저 한 번 줄어도 남도록 여유를 둠
	private static final int KEPT = 3;

	private static final int FIRST_WAIT = 3;
	private static final int FLAME_EVERY = 7;
	private static final int FLAME_CELLS = 2, STRONG_FLAME_CELLS = 3;
	private static final int BOLT_EVERY = 6;
	private static final int SHADE_EVERY = 10;
	private static final int MAX_SHADES = 2, STRONG_MAX_SHADES = 3;
	//구름이 가운데에서 뻗는 칸 수
	private static final int CLOUD = 1, STRONG_CLOUD = 2;
	private static final int DRIFT_EVERY = 2;

	//영웅이 한 걸음으로 닿을 수 있게 남겨 두는 칸
	private static final int WAYS_OUT = 2;

	{
		type = buffType.NEUTRAL;
		revivePersists = true;
	}

	private int tick = 0;
	private boolean acting = false;
	//풀려난 차례
	private ArrayList<Plague> released = new ArrayList<>();

	private int[] homes = new int[COUNT];
	private int[] waits = new int[COUNT];
	//불의 상자 둘레의 잔불. 첫 불길이 튄 뒤부터 꺼지지 않음
	private boolean smoulders = false;
	private int gasAt = NOWHERE;
	private int darkAt = NOWHERE;
	private ArrayList<Strike> strikes = new ArrayList<>();

	{
		Arrays.fill( homes, NOWHERE );
	}

	public void release( Plague plague, int home ) {
		released.add( plague );
		homes[plague.ordinal()] = home;
		waits[plague.ordinal()] = FIRST_WAIT;
	}

	public boolean loose( Plague plague ) {
		return homes[plague.ordinal()] != NOWHERE;
	}

	public int releasedCount() {
		return released.size();
	}

	public ArrayList<Strike> strikes() {
		return new ArrayList<>( strikes );
	}

	private Pandora boss() {
		return (Pandora) target;
	}

	@Override
	public boolean act() {
		tick++;
		spend( TICK );
		acting = true;
		land();
		if (Dungeon.hero.isAlive() && target.isAlive()) {
			scorch();
			drift();
			threaten();
		}
		acting = false;
		return true;
	}

	// *** 과녁 ***

	//과녁은 다음에 재앙이 움직일 때가 아니라 그 다음, 곧 영웅이 한 번 행동한 뒤에 맞음
	public void mark( Kind kind, Collection<Integer> cells ) {
		LinkedHashSet<Integer> marked = new LinkedHashSet<>();
		for (int cell : cells) {
			if (Dungeon.level.insideMap( cell ) && !Dungeon.level.solid[cell]) marked.add( cell );
		}
		keepWayOut( marked );
		if (marked.isEmpty()) return;

		Strike strike = new Strike();
		strike.kind = kind;
		strike.cells = new int[marked.size()];
		int i = 0;
		for (int cell : marked) strike.cells[i++] = cell;
		strike.due = tick + (acting ? 1 : 2);
		strikes.add( strike );

		float left = cooldown() + (acting ? 0 : TICK);
		for (int cell : marked) GameScene.targetedCell( cell, left );
		Dungeon.hero.interrupt();
	}

	private static ArrayList<Integer> steps() {
		int from = Dungeon.hero.pos;
		ArrayList<Integer> steps = new ArrayList<>();
		steps.add( from );
		for (int n : PathFinder.NEIGHBOURS8) {
			int cell = from + n;
			if (Dungeon.level.insideMap( cell ) && Dungeon.level.passable[cell] && Actor.findChar( cell ) == null) steps.add( cell );
		}
		return steps;
	}

	private boolean struckSoon( int cell ) {
		for (Strike strike : strikes) {
			for (int c : strike.cells) if (c == cell) return true;
		}
		return false;
	}

	private boolean deadly( int cell ) {
		return struckSoon( cell ) || covers( PandoraBlob.Flame.class, cell ) || covers( PandoraBlob.Gas.class, cell );
	}

	private void keepWayOut( LinkedHashSet<Integer> marked ) {
		int safe = 0;
		ArrayList<Integer> clear = new ArrayList<>(), fouled = new ArrayList<>();
		for (int cell : steps()) {
			boolean deadly = deadly( cell );
			if (!deadly && !marked.contains( cell )) safe++;
			else if (cell != Dungeon.hero.pos) (deadly ? fouled : clear).add( cell );
		}
		Random.shuffle( clear );
		Random.shuffle( fouled );
		//상자를 열러 가는 동안에는 그쪽으로 길을 냄
		if (boss().fallen()) clear.sort( Comparator.comparingDouble( boss()::toNextBox ) );
		//둘레가 몸으로 다 막혔을 때만 선 자리를 비움
		fouled.add( Dungeon.hero.pos );
		while (safe < WAYS_OUT && !clear.isEmpty()) {
			marked.remove( clear.remove( 0 ) );
			safe++;
		}
		//성한 칸이 하나도 없으면 불타거나 이미 과녁이 뜬 칸 하나를 비워서라도 길을 냄
		while (safe == 0 && !fouled.isEmpty()) {
			int cell = fouled.remove( 0 );
			marked.remove( cell );
			spare( cell );
			if (!covers( PandoraBlob.Gas.class, cell )) safe++;
		}
	}

	//과녁이 뜬 뒤에 판도라나 망령이 남은 칸을 몸으로 막으면 다른 칸을 비움
	public void bodyMoved() {
		if (!strikes.isEmpty()) keepWayOut( new LinkedHashSet<>() );
	}

	private void spare( int cell ) {
		wipe( PandoraBlob.Flame.class, cell );
		for (Strike strike : strikes) {
			strike.cells = Arrays.stream( strike.cells ).filter( c -> c != cell ).toArray();
		}
		strikes.removeIf( strike -> strike.cells.length == 0 );
		synchronized (TargetedCell.cells) {
			TargetedCell mark = TargetedCell.cells.get( cell );
			if (mark != null) mark.time = 0;
		}
	}

	private boolean wayOutWith( Collection<Integer> gas ) {
		for (int cell : steps()) {
			if (!struckSoon( cell ) && !covers( PandoraBlob.Flame.class, cell ) && !gas.contains( cell )) return true;
		}
		return false;
	}

	private void land() {
		ArrayList<Strike> now = new ArrayList<>();
		for (Strike strike : strikes) if (strike.due <= tick) now.add( strike );
		strikes.removeAll( now );
		for (Strike strike : now) land( strike );
	}

	private void land( Strike strike ) {
		show( strike );
		LinkedHashSet<Integer> cells = new LinkedHashSet<>();
		for (int cell : strike.cells) cells.add( cell );

		boolean wild = strike.kind == Kind.FLAME || strike.kind == Kind.BOLT;
		for (int cell : cells) {
			Char ch = Actor.findChar( cell );
			if (ch == null || ch instanceof PandoraBox || ch == target) continue;
			if (ch.alignment == Char.Alignment.ENEMY && !wild) continue;
			harm( ch, strike.kind );
		}
		if (strike.kind == Kind.FLAME) {
			for (int cell : cells) lay( PandoraBlob.Flame.class, cell, FLAME_LASTS );
		}
	}

	private void harm( Char ch, Kind kind ) {
		boolean solid = kind == Kind.RUIN;
		Class<?> ward = kind == Kind.FLAME ? Burning.class : kind == Kind.BOLT ? Electricity.class : null;
		hurt( ch, kind.min, kind.max, solid, ward );
		if (kind == Kind.FLAME) burn( ch );
	}

	private static void burn( Char ch ) {
		if (ch.isAlive() && !ch.isImmune( Burning.class )) Buff.affect( ch, Burning.class ).reignite( ch, BURN_TURNS );
	}

	//면역은 피해를 없애지 않고 반으로 줄임
	private void hurt( Char ch, int min, int max, boolean armor, Class<?> ward ) {
		int dmg = Random.NormalIntRange( min, max );
		if (armor) dmg = Math.max( 0, dmg - ch.drRoll() );
		if (ward != null && ch.isImmune( ward )) dmg /= 2;
		ch.damage( dmg, new Calamity( target ) );
		if (ch == Dungeon.hero && !ch.isAlive()) {
			Dungeon.fail( Pandora.class );
			GLog.n( GLog.MONSTER | GLog.HERO, Messages.get( Pandora.class, "calamity_kill" ) );
		}
	}

	// *** 풀린 재앙 ***

	private void scorch() {
		for (Char ch : Actor.chars().toArray( new Char[0] )) {
			if (ch == target || ch instanceof PandoraBox || !ch.isAlive()) continue;
			if (covers( PandoraBlob.Flame.class, ch.pos )) {
				hurt( ch, FIRE_MIN, FIRE_MAX, false, Burning.class );
				burn( ch );
			}
			if (ch.isAlive() && ch.alignment != Char.Alignment.ENEMY) {
				if (covers( PandoraBlob.Gas.class, ch.pos )) hurt( ch, GAS_MIN, GAS_MAX, false, ToxicGas.class );
				if (ch.isAlive() && covers( PandoraBlob.Dark.class, ch.pos )) Buff.prolong( ch, Weakness.class, WEAK_TURNS );
			}
		}
	}

	private boolean due( Plague plague ) {
		return loose( plague ) && --waits[plague.ordinal()] <= 0;
	}

	private void drift() {
		boolean step = tick % DRIFT_EVERY == 0;

		if (gasAt != NOWHERE) {
			int next = step ? toward( gasAt, Dungeon.hero.pos ) : gasAt;
			if (next != gasAt && (strikes.isEmpty() || wayOutWith( around( next ) ))) gasAt = next;
			cloak( PandoraBlob.Gas.class, around( gasAt ) );
		} else if (due( Plague.GAS )) {
			gasAt = homes[Plague.GAS.ordinal()];
			cloak( PandoraBlob.Gas.class, around( gasAt ) );
		}

		if (darkAt != NOWHERE) {
			if (step) darkAt = toward( darkAt, target.pos );
			spreadDark();
		} else if (due( Plague.DARK )) {
			darkAt = homes[Plague.DARK.ordinal()];
			spreadDark();
		}

		if (smoulders) {
			for (int n : PathFinder.NEIGHBOURS8) {
				int cell = homes[Plague.FLAME.ordinal()] + n;
				if (!Dungeon.level.solid[cell]) lay( PandoraBlob.Flame.class, cell, KEPT );
			}
		}
	}

	//과녁이 떠 있는 동안에는 새로 겨누지 않아 한 번에 하나만 피하면 됨
	private void threaten() {
		if (due( Plague.SHADES )) {
			waits[Plague.SHADES.ordinal()] = SHADE_EVERY;
			boss().raiseShade( homes[Plague.SHADES.ordinal()], Pandora.stronger() ? STRONG_MAX_SHADES : MAX_SHADES );
		}
		boolean flame = due( Plague.FLAME ), bolt = due( Plague.BOLT );
		if (!strikes.isEmpty()) return;
		if (flame && bolt) {
			if (Random.Int( 2 ) == 0) flame = false;
			else bolt = false;
		}
		if (flame) {
			waits[Plague.FLAME.ordinal()] = FLAME_EVERY;
			smoulders = true;
			mark( Kind.FLAME, flameCells() );
		} else if (bolt) {
			waits[Plague.BOLT.ordinal()] = BOLT_EVERY;
			mark( Kind.BOLT, boltCells() );
		}
	}

	private static ArrayList<Integer> flameCells() {
		int centre = Dungeon.hero.pos;
		ArrayList<Integer> near = new ArrayList<>();
		for (int cell = 0; cell < Dungeon.level.length(); cell++) {
			if (cell != centre && !Dungeon.level.solid[cell] && Dungeon.level.distance( cell, centre ) <= 2) near.add( cell );
		}
		Random.shuffle( near );
		ArrayList<Integer> cells = new ArrayList<>( near.subList( 0, Math.min( Pandora.stronger() ? STRONG_FLAME_CELLS : FLAME_CELLS, near.size() ) ) );
		cells.add( centre );
		return cells;
	}

	//영웅을 지나는 가로나 세로 한 줄, 더 악랄한 보스들에서는 두 줄 모두. 기둥에 막히고, 물에 닿으면 이어진 물 전체로 번짐
	private static ArrayList<Integer> boltCells() {
		LinkedHashSet<Integer> cells = new LinkedHashSet<>();
		boolean across = Random.Int( 2 ) == 0;
		if (across || Pandora.stronger()) cells.addAll( line( Dungeon.hero.pos, 1 ) );
		if (!across || Pandora.stronger()) cells.addAll( line( Dungeon.hero.pos, Dungeon.level.width() ) );

		ArrayDeque<Integer> wet = new ArrayDeque<>( cells );
		while (!wet.isEmpty()) {
			int cell = wet.poll();
			if (!Dungeon.level.water[cell]) continue;
			for (int n : PathFinder.NEIGHBOURS4) {
				if (Dungeon.level.water[cell + n] && cells.add( cell + n )) wet.add( cell + n );
			}
		}
		return new ArrayList<>( cells );
	}

	private static ArrayList<Integer> line( int through, int step ) {
		int start = through;
		while (!Dungeon.level.solid[start - step]) start -= step;
		ArrayList<Integer> cells = new ArrayList<>();
		for (int cell = start; !Dungeon.level.solid[cell]; cell += step) cells.add( cell );
		return cells;
	}

	private static ArrayList<Integer> around( int centre ) {
		int reach = Pandora.stronger() ? STRONG_CLOUD : CLOUD;
		ArrayList<Integer> cells = new ArrayList<>();
		for (int cell = 0; cell < Dungeon.level.length(); cell++) {
			if (Dungeon.level.distance( cell, centre ) <= reach && Dungeon.level.insideMap( cell ) && !Dungeon.level.solid[cell]) cells.add( cell );
		}
		return cells;
	}

	private static int toward( int from, int to ) {
		int best = from;
		for (int n : PathFinder.NEIGHBOURS8) {
			int cell = from + n;
			if (!Dungeon.level.insideMap( cell ) || Dungeon.level.map[cell] == Terrain.WALL) continue;
			if (Dungeon.level.trueDistance( cell, to ) < Dungeon.level.trueDistance( best, to )) best = cell;
		}
		return best;
	}

	private static void layShades() {
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
			if (mob instanceof Pandora.Shade && mob.isAlive()) mob.die( null );
		}
	}

	public void dropStrikes() {
		strikes.clear();
		TargetedCell.dismissAll();
	}

	//쓰러진 뒤 싸움터에 남은 것을 모두 거둠
	public void clearAll() {
		dropStrikes();
		wipeAll( PandoraBlob.Flame.class );
		wipeAll( PandoraBlob.Gas.class );
		gasAt = NOWHERE;
		clearDark();
		layShades();
	}

	// *** 블롭 ***

	private static boolean covers( Class<? extends Blob> type, int cell ) {
		Blob blob = Dungeon.level.blobs.get( type );
		return blob != null && blob.volume > 0 && blob.cur[cell] > 0;
	}

	private static void lay( Class<? extends Blob> type, int cell, int amount ) {
		Blob blob = Dungeon.level.blobs.get( type );
		int there = blob == null || blob.cur == null ? 0 : blob.cur[cell];
		if (there < amount) GameScene.add( Blob.seed( cell, amount - there, type ) );
	}

	private static void wipe( Class<? extends Blob> type, int cell ) {
		Blob blob = Dungeon.level.blobs.get( type );
		if (blob != null) blob.clear( cell );
	}

	private static void wipeAll( Class<? extends Blob> type ) {
		Blob blob = Dungeon.level.blobs.get( type );
		if (blob != null) blob.fullyClear();
	}

	private static void cloak( Class<? extends Blob> type, Collection<Integer> cells ) {
		for (int cell = 0; cell < Dungeon.level.length(); cell++) {
			if (covers( type, cell ) && !cells.contains( cell )) wipe( type, cell );
		}
		for (int cell : cells) lay( type, cell, KEPT );
	}

	private void spreadDark() {
		ArrayList<Integer> changed = darkCells();
		ArrayList<Integer> cells = around( darkAt );
		cloak( PandoraBlob.Dark.class, cells );
		changed.addAll( cells );
		refreshSight( changed );
	}

	private void clearDark() {
		darkAt = NOWHERE;
		ArrayList<Integer> changed = darkCells();
		wipeAll( PandoraBlob.Dark.class );
		refreshSight( changed );
	}

	private static ArrayList<Integer> darkCells() {
		ArrayList<Integer> cells = new ArrayList<>();
		for (int cell = 0; cell < Dungeon.level.length(); cell++) {
			if (covers( PandoraBlob.Dark.class, cell )) cells.add( cell );
		}
		return cells;
	}

	private static void refreshSight( Collection<Integer> cells ) {
		if (cells.isEmpty()) return;
		for (int cell : cells) Dungeon.level.updateCellFlags( cell );
		Dungeon.observe();
	}

	// *** 보이는 것 ***

	private static boolean seen( int cell ) {
		return Dungeon.level.heroFOV[cell];
	}

	private void show( Strike strike ) {
		switch (strike.kind) {
			case FLAME:
				burst( strike, FlameParticle.FACTORY, 6 );
				Sample.INSTANCE.play( Assets.Sounds.BURNING );
				break;
			case BOLT:
				showBolt( strike );
				break;
			case BREATH:
				sweep( strike, CellParticles.Grain.SHADOW );
				Sample.INSTANCE.play( Assets.Sounds.CURSED );
				break;
			case SWIRL:
				sweep( strike, tick % 2 == 0 ? CellParticles.Grain.FLAME : CellParticles.Grain.SPARK );
				Sample.INSTANCE.play( tick % 2 == 0 ? Assets.Sounds.BURNING : Assets.Sounds.LIGHTNING );
				break;
			case RUIN:
				sweep( strike, CellParticles.Grain.SHADOW );
				Sample.INSTANCE.play( Assets.Sounds.BLAST );
				Camera.main.shake( 2, 0.3f );
				break;
		}
	}

	private static void sweep( Strike strike, CellParticles.Grain look ) {
		AreaBurst.show( Arrays.stream( strike.cells ).filter( PandoraPlagues::seen ).toArray(), look );
	}

	private static void burst( Strike strike, Emitter.Factory particles, int count ) {
		for (int cell : strike.cells) if (seen( cell )) CellEmitter.get( cell ).burst( particles, count );
	}

	//first에서 가로나 세로로 가장 먼 과녁까지 번개를 그음
	private void arc( int first, boolean across ) {
		int w = Dungeon.level.width(), last = first;
		while (!Dungeon.level.solid[last + (across ? 1 : w)]) last += across ? 1 : w;
		if (target.sprite != null && target.sprite.parent != null && first != last) {
			target.sprite.parent.addToFront( new Lightning( first, last, null ) );
		}
	}

	private void showBolt( Strike strike ) {
		int w = Dungeon.level.width(), first = strike.cells[0];
		//과녁은 줄을 따라 차례로 담겨 있음. 방향이 꺾이면 십자의 다른 줄
		boolean across = strike.cells.length > 1 && strike.cells[1] / w == first / w;
		arc( first, across );
		if (Pandora.stronger() && across) {
			for (int cell : strike.cells) {
				if (cell / w == first / w) continue;
				arc( cell, false );
				break;
			}
		}
		burst( strike, SparkParticle.FACTORY, 4 );
		Sample.INSTANCE.play( Assets.Sounds.LIGHTNING );
	}

	private static final String TICK_COUNT = "tick";
	private static final String RELEASED = "released";
	private static final String HOMES = "homes";
	private static final String WAITS = "waits";
	private static final String SMOULDERS = "smoulders";
	private static final String GAS_AT = "gas_at";
	private static final String DARK_AT = "dark_at";
	private static final String STRIKES = "strikes";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( TICK_COUNT, tick );
		int[] order = new int[released.size()];
		for (int i = 0; i < order.length; i++) order[i] = released.get( i ).ordinal();
		bundle.put( RELEASED, order );
		bundle.put( HOMES, homes );
		bundle.put( WAITS, waits );
		bundle.put( SMOULDERS, smoulders );
		bundle.put( GAS_AT, gasAt );
		bundle.put( DARK_AT, darkAt );
		bundle.put( STRIKES, strikes );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		tick = bundle.getInt( TICK_COUNT );
		released = new ArrayList<>();
		for (int plague : bundle.getIntArray( RELEASED )) released.add( Plague.values()[plague] );
		homes = bundle.getIntArray( HOMES );
		waits = bundle.getIntArray( WAITS );
		smoulders = bundle.getBoolean( SMOULDERS );
		gasAt = bundle.getInt( GAS_AT );
		darkAt = bundle.getInt( DARK_AT );
		strikes = new ArrayList<>();
		for (Bundlable strike : bundle.getCollection( STRIKES )) strikes.add( (Strike) strike );
	}
}
