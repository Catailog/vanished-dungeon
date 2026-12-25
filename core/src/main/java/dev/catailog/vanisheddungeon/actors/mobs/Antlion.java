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
import dev.catailog.vanisheddungeon.actors.buffs.Paralysis;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.MagicMissile;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.items.artifacts.DriedRose;
import dev.catailog.vanisheddungeon.items.artifacts.LloydsBeacon;
import dev.catailog.vanisheddungeon.items.quest.ChitinShard;
import dev.catailog.vanisheddungeon.items.quest.MetalShard;
import dev.catailog.vanisheddungeon.levels.AntlionBossLevel;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.AntlionSprite;
import dev.catailog.vanisheddungeon.ui.BossHealthBar;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class Antlion extends Mob {

	{
		spriteClass = AntlionSprite.class;

		HP = HT = Dungeon.isChallenged(Challenges.STRONGER_BOSSES) ? 400 : 300;
		EXP = 30;
		defenseSkill = LARVA_DEFENSE;

		viewDistance = 12;

		HUNTING = new Hunting();
		state = HUNTING;

		properties.add(Property.BOSS);
		properties.add(Property.IMMOVABLE);
		properties.add(Property.INSECT);
		properties.add(Property.BURROWING);
	}

	private static final int LARVA_DEFENSE = 10;
	private static final int CRAWLING_DEFENSE = 20;

	private static final float PHASE2_THRESHOLD = 0.6f;
	private static final float PHASE3_THRESHOLD = 0.3f;

	//아레나 끝까지 닿음
	private static final int THROW_RANGE = 11;
	private static final int UNDERGROUND_THROW_COOLDOWN = 4;
	private final int ERUPT_COOLDOWN = Dungeon.isChallenged( Challenges.STRONGER_BOSSES ) ? 2 : 3;
	private final int VORTEX_COOLDOWN = Dungeon.isChallenged( Challenges.STRONGER_BOSSES ) ? 4 : 5;
	private static final int VORTEX_RANGE = 6;
	private static final int VORTEX_PULL = 2;
	private static final int PHASE_TWO_BOULDERS = 3;

	private static int jamTurns() {
		return Dungeon.isChallenged( Challenges.STRONGER_BOSSES ) ? 4 : 5;
	}

	private static int refillBoulders() {
		return Dungeon.isChallenged( Challenges.STRONGER_BOSSES ) ? 2 : 3;
	}
	private static final float ROCKFALL_CHANCE = 0.25f;

	private int phase = 1;
	private int throwCooldown = 2;
	private int eruptCooldown = 0;
	private int vortexCooldown = 0;

	private ArrayList<Integer> throwCells = new ArrayList<>();
	private ArrayList<Integer> eruptCells = new ArrayList<>();
	private boolean vortexing = false;

	//땅속에 있는 동안 공격이 닿지 않는다고 이미 알렸는지
	private boolean toldOutOfReach = false;

	private static AntlionBossLevel arena() {
		return Dungeon.level instanceof AntlionBossLevel ? (AntlionBossLevel) Dungeon.level : null;
	}

	//2페이즈에 땅속 둔덕으로 다니는 동안. 바위에 짓눌려 기절하면 모래 위로 드러남
	private boolean burrowed() {
		return phase == 2 && buff( Jammed.class ) == null;
	}

	@Override
	protected boolean isUnderground() {
		return burrowed();
	}

	private int flowTarget() {
		return phase == 3 ? pos : AntlionBossLevel.CENTER;
	}

	public AntlionSprite.Form form() {
		return burrowed() ? AntlionSprite.Form.MOUND : AntlionSprite.Form.LARVA;
	}

	private void refreshForm() {
		if (sprite instanceof AntlionSprite) ((AntlionSprite) sprite).form( form() );
	}

	//마비에는 면역이지만 턱에 박힌 바위는 듣는다
	@Override
	public boolean isImmune( Class effect ) {
		return effect != Jammed.class && super.isImmune( effect );
	}

	public boolean canBeJammed() {
		if (phase == 1) return pos == AntlionBossLevel.CENTER;
		return phase == 2;
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		if (phase == 2) return false;
		return super.canAttack( enemy );
	}

	@Override
	public int damageRoll() {
		return phase < 3 ? Random.NormalIntRange( 20, 30 ) : Random.NormalIntRange( 10, 18 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 30;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 10 );
	}

	@Override
	public boolean isInvulnerable( Class effect ) {
		return burrowed() || super.isInvulnerable( effect );
	}

	@Override
	public float spawningWeight() {
		return 0;
	}

	@Override
	public boolean reset() {
		return true;
	}

	//1, 2페이즈에서는 체력이 0이 되어도 죽지 않고 다음 페이즈 기준선에서 멈춤
	@Override
	public boolean isAlive() {
		return super.isAlive() || phase < 3;
	}

	@Override
	protected int hpFloor( int dmg, Object src ) {
		if (phase == 1) return Math.round( HT * PHASE2_THRESHOLD );
		if (phase == 2) return Math.round( HT * PHASE3_THRESHOLD );
		return NO_HP_FLOOR;
	}

	@Override
	public float lockedFloorTimePerHealth( boolean strongerBosses ) {
		return strongerBosses ? 1/2f : 1;
	}

	//근접과 투척은 무적인 동안 damage()까지 오지 않으므로 두 곳에서 알린다
	@Override
	protected void onAttackedWhileInvulnerable( Char attacker ) {
		if (attacker == Dungeon.hero) tellOutOfReach();
	}

	private void tellOutOfReach() {
		if (!burrowed() || toldOutOfReach) return;
		toldOutOfReach = true;
		GLog.w( Messages.get( this, "burrowed" ) );
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (attackerOf( src ) == Dungeon.hero) tellOutOfReach();
		super.damage( dmg, src );
		if (phase == 1 && HP <= Math.round( HT * PHASE2_THRESHOLD )) {
			enterPhase( 2 );
		} else if (phase == 2 && HP <= Math.round( HT * PHASE3_THRESHOLD )) {
			enterPhase( 3 );
		}
	}

	private void cancelPatterns() {
		throwCells.clear();
		eruptCells.clear();
		vortexing = false;
		refreshForm();
	}

	private void enterPhase( int next ) {
		phase = next;
		cancelPatterns();
		Buff.detach( this, Jammed.class );
		AntlionBossLevel arena = arena();
		if (next == 2) {
			GLog.w( Messages.get( this, "phase2" ) );
			eruptCooldown = 2;
			if (arena != null) {
				arena.crumbleStones( false );
				arena.dropBoulders( PHASE_TWO_BOULDERS );
			}
		} else if (next == 3) {
			GLog.w( Messages.get( this, "phase3" ) );
			vortexCooldown = 3;
			if (arena != null) {
				arena.crumbleStones( true );
				arena.clearBoulders();
			}
			startCrawling();
			BossHealthBar.bleed( true );
		}
		CellEmitter.get( pos ).burst( Speck.factory( Speck.ROCK ), 10 );
		PixelScene.shake( 2, 0.5f );
		Dungeon.hero.interrupt();
		refreshForm();
	}

	private void startCrawling() {
		properties.remove( Property.IMMOVABLE );
		defenseSkill = CRAWLING_DEFENSE;
	}

	public void jam() {
		cancelPatterns();
		toldOutOfReach = false;
		Buff.prolong( this, Jammed.class, jamTurns() );
		refreshForm();
		sprite.flash();
		Sample.INSTANCE.play( Assets.Sounds.HIT_STRONG );
		PixelScene.shake( 2, 0.4f );
		GLog.p( Messages.get( this, phase == 2 ? "crushed" : "jammed" ) );
	}

	@Override
	protected boolean act() {
		if (state != HUNTING) state = HUNTING;
		if (paralysed > 0) cancelPatterns();
		refreshForm();
		return super.act();
	}

	private class Hunting extends Mob.Hunting {
		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			enemySeen = enemyInFOV;
			AntlionBossLevel arena = arena();
			if (arena == null) {
				spend( TICK );
				return true;
			}

			if (!throwCells.isEmpty()) return hurlSand();
			if (!eruptCells.isEmpty()) return erupt();
			if (vortexing) return vortex( arena );

			if (throwCooldown > 0) throwCooldown--;
			if (eruptCooldown > 0) eruptCooldown--;
			if (vortexCooldown > 0) vortexCooldown--;

			if (enemy == null || !enemy.isAlive()) {
				if (phase < 3) superviseBoulders( arena );
				spend( TICK );
				return true;
			}

			if (phase == 3) {
				if (enemyInFOV && vortexCooldown <= 0
						&& Dungeon.level.distance( pos, enemy.pos ) <= VORTEX_RANGE) {
					return prepVortex();
				}
				if (enemyInFOV && canAttack( enemy )) return super.act( enemyInFOV, justAlerted );
				return crawl( arena, true );
			}

			if (phase == 1 && enemyInFOV && canAttack( enemy )) {
				superviseBoulders( arena );
				return super.act( enemyInFOV, justAlerted );
			}
			if (phase == 2) {
				huntUnderground( arena );
			} else if (enemyInFOV && pullsBeforeStrike() && Dungeon.level.distance( pos, enemy.pos ) <= THROW_RANGE) {
				prepThrow( arena );
			} else {
				spend( TICK );
			}
			superviseBoulders( arena );
			return true;
		}
	}

	//낙석이 피할 칸을 비우려면 이번에 옮겨 갈 자리와 3x3 공격이 먼저 정해져 있어야 함
	private void superviseBoulders( AntlionBossLevel arena ) {
		if (arena.boulderCount() > 0 || buff( AntlionRockfall.class ) != null) return;
		ArrayList<Integer> cells = arena.sandCells();
		//앞쪽 칸부터 바위가 놓이므로 섞지 않으면 바위가 아레나 위쪽에만 떨어짐
		Random.shuffle( cells );
		GLog.w( Messages.get( this, "rockfall_warn" ) );
		DelayedRockFall.telegraph( this, cells, ROCKFALL_CHANCE, AntlionRockfall.class, wayOut( arena ) );
	}

	//영웅이 한 걸음 옮긴 뒤 닿는 칸 중 예고한 3x3 공격이 비워 둔 칸 하나
	private int wayOut( AntlionBossLevel arena ) {
		ArrayList<Integer> ends = stepEnds( arena, Dungeon.hero );
		ArrayList<Integer> open = new ArrayList<>( ends );
		open.removeAll( throwCells );
		open.removeAll( eruptCells );
		if (!open.isEmpty()) return Random.element( open );
		return ends.isEmpty() ? endOf( arena, Dungeon.hero, Dungeon.hero.pos ) : Random.element( ends );
	}

	//ch가 cell에 서 있으면 공격이 들어갈 때 있을 칸. 사이에 모래 흐름이 끼면 끌려간 칸
	private int endOf( AntlionBossLevel arena, Char ch, int cell ) {
		return pullsBeforeStrike() ? arena.slideDestination( ch, cell ) : cell;
	}

	private ArrayList<Integer> stepEnds( AntlionBossLevel arena, Char ch ) {
		ArrayList<Integer> ends = new ArrayList<>();
		for (int n : PathFinder.NEIGHBOURS8) {
			int step = ch.pos + n;
			if (!arena.inArena( step ) || !Dungeon.level.passable[step] || Actor.findChar( step ) != null) continue;
			ends.add( endOf( arena, ch, step ) );
		}
		return ends;
	}

	private void telegraph( int cell ) {
		if (sprite != null && sprite.parent != null) {
			GameScene.targetedCell( cell, 1f );
		}
	}

	//예고한 다음 턴에 모래 흐름이 오는지. 흐름은 몹보다 먼저 움직이므로 영웅이 피한 뒤, 공격이 들어가기 전에 끌려감
	private boolean pullsBeforeStrike() {
		SandFlow flow = buff( SandFlow.class );
		return flow != null && flow.flowsNext();
	}

	//3x3 예고 칸. 사이에 모래 흐름이 끼면, 영웅이 그대로 있다 끌려갈 칸을 가운데로 잡고
	//빈틈은 영웅이 한 걸음 옮긴 뒤 끌려가 닿는 칸 중에서 고름. 어디로 피해야 끌려간 뒤 안전한지 계산해야 함.
	//빈틈은 언제나 하나 비워 두고, 한 걸음으로 닿는 칸이 없으면 제자리에 서 있을 때 끌려갈 칸을 비움
	private ArrayList<Integer> strikeArea( AntlionBossLevel arena ) {
		int center = endOf( arena, enemy, enemy.pos );
		ArrayList<Integer> cells = arena.area3x3( center );
		cells.remove( Integer.valueOf( pos ) );

		ArrayList<Integer> gaps = new ArrayList<>();
		for (int end : stepEnds( arena, enemy )) {
			if (end != center && cells.contains( end )) gaps.add( end );
		}
		cells.remove( gaps.isEmpty() ? Integer.valueOf( center ) : Random.element( gaps ) );
		return cells;
	}

	private boolean prepThrow( AntlionBossLevel arena ) {
		throwCells.clear();
		throwCells.addAll( strikeArea( arena ) );
		for (int cell : throwCells) telegraph( cell );
		sprite.turnTo( pos, enemy.pos );
		GLog.w( Messages.get( this, "throw_warn" ) );
		Dungeon.hero.interrupt();
		throwCooldown = UNDERGROUND_THROW_COOLDOWN;
		spend( TICK );
		return true;
	}

	private boolean hurlSand() {
		final ArrayList<Integer> cells = new ArrayList<>( throwCells );
		throwCells.clear();
		spend( TICK );
		if (sprite != null && sprite.parent != null
				&& (Dungeon.level.heroFOV[pos] || Dungeon.level.heroFOV[cells.get( 0 )])) {
			MagicMissile.boltFromChar( sprite.parent, MagicMissile.EARTH, sprite, cells.get( 0 ), new Callback() {
				@Override
				public void call() {
					sandHits( cells );
					next();
				}
			} );
			return false;
		}
		sandHits( cells );
		return true;
	}

	private void sandHits( ArrayList<Integer> cells ) {
		ArrayList<Char> survivors = new ArrayList<>();
		for (int cell : cells) {
			CellEmitter.get( cell ).burst( Speck.factory( Speck.ROCK ), 4 );
			Char ch = Actor.findChar( cell );
			if (ch == null || ch == this || ch instanceof AntlionBoulder) continue;
			if (strike( ch, Random.NormalIntRange( 8, 14 ) ) && AntlionBossLevel.canSlide( ch )) {
				survivors.add( ch );
			}
		}
		Sample.INSTANCE.play( Assets.Sounds.ROCKS );
		AntlionBossLevel arena = arena();
		if (arena != null) arena.slideAll( survivors );
	}

	private void shoveOffStone( Char ch ) {
		AntlionBossLevel arena = arena();
		if (arena != null && ch.isAlive() && !arena.isSand( ch.pos ) && AntlionBossLevel.canSlide( ch )) {
			arena.shoveAway( ch, pos );
		}
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		if (phase == 3) alongWithBlow( enemy, () -> shoveOffStone( enemy ) );
		return damage;
	}

	//맞고 살아남았으면 true
	private boolean strike( Char ch, int dmg ) {
		ch.damage( dmg, this );
		if (ch.isAlive()) return ch.tookLastHit();
		if (ch == Dungeon.hero) {
			Dungeon.fail( this );
			GLog.n( GLog.MONSTER | GLog.HERO, Messages.capitalize( Messages.get( Char.class, "kill", name() ) ) );
		}
		return false;
	}

	private boolean huntUnderground( AntlionBossLevel arena ) {
		boolean adjacent = Dungeon.level.adjacent( pos, enemy.pos );
		if (adjacent && eruptCooldown <= 0) return prepErupt( arena );
		if (!adjacent && throwCooldown <= 0 && pullsBeforeStrike()
				&& Dungeon.level.distance( pos, enemy.pos ) <= THROW_RANGE) {
			return prepThrow( arena );
		}
		return crawl( arena, !adjacent );
	}

	private boolean crawl( AntlionBossLevel arena, boolean move ) {
		if (!move || !stepOverSand( arena )) sprite.idle();
		spend( TICK );
		return true;
	}

	private boolean stepOverSand( AntlionBossLevel arena ) {
		if (rooted) return false;
		boolean[] sand = new boolean[Dungeon.level.length()];
		for (int cell = 0; cell < sand.length; cell++) {
			sand[cell] = arena.isSand( cell ) && Actor.findChar( cell ) == null;
		}
		int step = PathFinder.getStep( pos, enemy.pos, sand );
		if (step == -1 || step == pos || !sand[step]) return false;
		int from = pos;
		move( step );
		moveSprite( from, step );
		if (Dungeon.level.heroFOV[step]) {
			CellEmitter.get( step ).burst( Speck.factory( Speck.ROCK ), 3 );
		}
		return true;
	}

	private boolean prepErupt( AntlionBossLevel arena ) {
		eruptCells.clear();
		eruptCells.addAll( strikeArea( arena ) );
		for (int cell : eruptCells) telegraph( cell );
		Sample.INSTANCE.play( Assets.Sounds.ROCKS );
		GLog.w( Messages.get( this, "ambush_warn" ) );
		Dungeon.hero.interrupt();
		eruptCooldown = ERUPT_COOLDOWN;
		spend( TICK );
		return true;
	}

	private boolean erupt() {
		ArrayList<Integer> cells = new ArrayList<>( eruptCells );
		eruptCells.clear();
		for (int cell : cells) {
			CellEmitter.get( cell ).burst( Speck.factory( Speck.ROCK ), 5 );
			Char ch = Actor.findChar( cell );
			if (ch != null && ch != this && !(ch instanceof AntlionBoulder)) {
				if (strike( ch, Random.NormalIntRange( 15, 25 ) )) shoveOffStone( ch );
			}
		}
		Sample.INSTANCE.play( Assets.Sounds.ROCKS );
		PixelScene.shake( 3, 0.5f );
		spend( TICK );
		return true;
	}

	private ArrayList<Integer> jawRing() {
		ArrayList<Integer> cells = new ArrayList<>();
		for (int n : PathFinder.NEIGHBOURS8) {
			if (!Dungeon.level.solid[pos + n]) cells.add( pos + n );
		}
		return cells;
	}

	private boolean prepVortex() {
		vortexing = true;
		for (int cell : jawRing()) telegraph( cell );
		GLog.w( Messages.get( this, "vortex_warn" ) );
		Dungeon.hero.interrupt();
		vortexCooldown = VORTEX_COOLDOWN;
		spend( TICK );
		return true;
	}

	//주위 모래 위의 모든 것을 끌어당긴 뒤, 끌려가는 연출이 끝나고 나서 둘레를 물어뜯음
	private boolean vortex( AntlionBossLevel arena ) {
		vortexing = false;
		ArrayList<Char> pulled = new ArrayList<>();
		for (Char ch : Actor.chars()) {
			if (ch != this && AntlionBossLevel.canSlide( ch ) && arena.isSand( ch.pos )
					&& Dungeon.level.distance( pos, ch.pos ) <= VORTEX_RANGE) {
				pulled.add( ch );
			}
		}
		arena.pullAll( pulled, pos, VORTEX_PULL );
		for (int cell : arena.sandCells()) {
			if (Dungeon.level.heroFOV[cell] && Dungeon.level.distance( pos, cell ) <= VORTEX_RANGE
					&& Random.Int( 3 ) == 0) {
				CellEmitter.get( cell ).burst( Speck.factory( Speck.ROCK ), 2 );
			}
		}
		Sample.INSTANCE.play( Assets.Sounds.ROCKS );
		PixelScene.shake( 2, 0.6f );

		Actor.add( new Actor() {
			{
				actPriority = VFX_PRIO;
			}

			@Override
			protected boolean act() {
				Actor.remove( this );
				if (!Antlion.this.isAlive()) return true;
				for (int cell : jawRing()) {
					CellEmitter.get( cell ).burst( Speck.factory( Speck.ROCK ), 3 );
					Char ch = Actor.findChar( cell );
					if (ch != null && !(ch instanceof AntlionBoulder)) {
						strike( ch, Random.NormalIntRange( 12, 20 ) );
					}
				}
				if (sprite != null && enemy != null) {
					sprite.attack( enemy.pos, new Callback() {
						@Override
						public void call() {
							sprite.idle();
						}
					} );
				}
				Sample.INSTANCE.play( Assets.Sounds.HIT_STRONG );
				return true;
			}
		} );

		spend( TICK );
		return true;
	}

	@Override
	public void notice() {
		super.notice();
		if (!BossHealthBar.isAssigned()) {
			BossHealthBar.assignBoss( this );
			Buff.affect( this, SandFlow.class );
			GLog.w( Messages.get( this, "notice" ) );
			for (Char ch : Actor.chars()) {
				if (ch instanceof DriedRose.GhostHero) {
					((DriedRose.GhostHero) ch).sayBoss();
				}
			}
		}
	}

	@Override
	public void die( Object cause ) {

		super.die( cause );

		GameScene.bossSlain();
		Dungeon.level.unseal();

		MetalShard.scatter( ChitinShard.class, MetalShard.bossDropAmount(), pos );

		Statistics.bossScores[2] += 3000;

		LloydsBeacon beacon = Dungeon.hero.belongings.getItem( LloydsBeacon.class );
		if (beacon != null) {
			beacon.upgrade();
		}

		GLog.p( Messages.get( this, "defeated" ) );
	}

	@Override
	public String description() {
		return Messages.get( this, phase == 1 ? "desc" : phase == 3 ? "desc_crawling" : burrowed() ? "desc_burrowed" : "desc_jammed" );
	}

	//바위가 턱에 박힌 동안. Paralysis를 상속해서 행동은 똑같이 막지만,
	//Char.damage()는 정확히 Paralysis만 찾아 풀리게 하므로 맞아도 풀리지 않음
	public static class Jammed extends Paralysis {

		@Override
		public DebuffTier debuffTier() {
			return DebuffTier.MINOR;
		}

		@Override
		public int icon() {
			return BuffIndicator.STUNNED;
		}

		@Override
		public float iconFadePercent() {
			return Math.max( 0, (jamTurns() - visualcooldown()) / jamTurns() );
		}

		@Override
		public String name() {
			return Messages.get( this, "name" );
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", dispTurns() );
		}
	}

	public static class AntlionRockfall extends DelayedRockFall {

		private int boulders = refillBoulders();

		@Override
		public void affectChar( Char ch ) {
			if (ch == target || ch instanceof AntlionBoulder) return;
			if (((Antlion) target).strike( ch, Random.NormalIntRange( 8, 14 ) )) {
				Buff.prolong( ch, Paralysis.class, 3 );
			}
		}

		@Override
		public void affectCell( int cell ) {
			AntlionBossLevel arena = arena();
			if (boulders > 0 && arena != null && ((Antlion) target).phase < 3 && arena.canHoldBoulder( cell )) {
				arena.placeBoulder( cell );
				boulders--;
			}
		}
	}

	public static class SandFlow extends Buff {

		//몹보다 먼저 흘러서, 예고를 보고 피한 영웅이 끌려간 다음에 공격이 들어감
		{
			actPriority = MOB_PRIO + 1;
		}

		public static final int INTERVAL = 3;

		private int left = INTERVAL;

		@Override
		public boolean act() {
			if (target.paralysed == 0 && --left <= 0) {
				left = INTERVAL;
				AntlionBossLevel arena = arena();
				if (arena != null && arena.fighting()) arena.flow( ((Antlion) target).flowTarget() );
			}
			spend( TICK );
			return true;
		}

		public boolean flowsNext() {
			return left <= 1;
		}

		@Override
		public int icon() {
			return BuffIndicator.SAND_FLOW;
		}

		//작은 HUD에는 숫자가 나오지 않아서 다음 흐름까지 남은 턴을 회색 차오름으로 보임
		@Override
		public float iconFadePercent() {
			return (INTERVAL - left) / (float) INTERVAL;
		}

		@Override
		public String iconTextDisplay() {
			return Integer.toString( left );
		}

		@Override
		public String name() {
			return Messages.get( this, "name" );
		}

		@Override
		public String desc() {
			return Messages.get( this, ((Antlion) target).phase == 3 ? "desc_crawling" : "desc", INTERVAL, left );
		}

		private static final String LEFT = "left";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( LEFT, left );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			left = bundle.getInt( LEFT );
		}
	}

	private static final String PHASE = "phase";
	private static final String THROW_COOLDOWN_KEY = "throw_cooldown";
	private static final String ERUPT_COOLDOWN_KEY = "erupt_cooldown";
	private static final String VORTEX_COOLDOWN_KEY = "vortex_cooldown";
	private static final String THROW_CELLS = "throw_cells";
	private static final String ERUPT_CELLS = "erupt_cells";
	private static final String VORTEXING = "vortexing";
	private static final String TOLD_OUT_OF_REACH = "told_out_of_reach";

	private static int[] toArray( ArrayList<Integer> cells ) {
		int[] array = new int[cells.size()];
		for (int i = 0; i < array.length; i++) array[i] = cells.get( i );
		return array;
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( PHASE, phase );
		bundle.put( THROW_COOLDOWN_KEY, throwCooldown );
		bundle.put( ERUPT_COOLDOWN_KEY, eruptCooldown );
		bundle.put( VORTEX_COOLDOWN_KEY, vortexCooldown );
		bundle.put( THROW_CELLS, toArray( throwCells ) );
		bundle.put( ERUPT_CELLS, toArray( eruptCells ) );
		bundle.put( VORTEXING, vortexing );
		bundle.put( TOLD_OUT_OF_REACH, toldOutOfReach );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		phase = bundle.getInt( PHASE );
		throwCooldown = bundle.getInt( THROW_COOLDOWN_KEY );
		eruptCooldown = bundle.getInt( ERUPT_COOLDOWN_KEY );
		vortexCooldown = bundle.getInt( VORTEX_COOLDOWN_KEY );
		if (bundle.contains( VORTEXING )) {
			for (int cell : bundle.getIntArray( THROW_CELLS )) throwCells.add( cell );
			for (int cell : bundle.getIntArray( ERUPT_CELLS )) eruptCells.add( cell );
			vortexing = bundle.getBoolean( VORTEXING );
		}
		toldOutOfReach = bundle.getBoolean( TOLD_OUT_OF_REACH );
		if (phase == 3) {
			startCrawling();
			BossHealthBar.bleed( true );
		}
		BossHealthBar.assignBoss( this );
	}
}
