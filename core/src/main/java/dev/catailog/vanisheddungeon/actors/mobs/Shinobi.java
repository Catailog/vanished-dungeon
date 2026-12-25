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
import dev.catailog.vanisheddungeon.actors.buffs.BossOpening;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.FlavourBuff;
import dev.catailog.vanisheddungeon.actors.buffs.Paralysis;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.FloatingText;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.effects.Wound;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.effects.particles.BlastParticle;
import dev.catailog.vanisheddungeon.effects.particles.SmokeParticle;
import dev.catailog.vanisheddungeon.items.CinderMask;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.artifacts.DriedRose;
import dev.catailog.vanisheddungeon.levels.ElementalBossLevel;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.traps.CaltropTrap;
import dev.catailog.vanisheddungeon.levels.traps.ScatteredTrap;
import dev.catailog.vanisheddungeon.levels.traps.Trap;
import dev.catailog.vanisheddungeon.mechanics.Ballistica;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.sprites.MissileSprite;
import dev.catailog.vanisheddungeon.sprites.ShinobiSprite;
import dev.catailog.vanisheddungeon.sprites.ShurikenThrowerSprite;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import dev.catailog.vanisheddungeon.ui.BossHealthBar;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

public class Shinobi extends Mob {

	{
		spriteClass = ShinobiSprite.class;

		HP = HT = Dungeon.isChallenged( Challenges.STRONGER_BOSSES ) ? 250 : 200;
		EXP = 20;
		defenseSkill = 10;

		properties.add( Property.BOSS );
		properties.add( Property.ASSASSIN );

		viewDistance = 12;

		HUNTING = new Hunting();
	}

	//내리꽂기는 추격 중에만 이어지는데, 들보 위에서는 다치지도 영웅을 보지도 못해 잠들거나 배회하면 스스로 돌아오지 못함
	@Override
	protected boolean act() {
		if (onRafters()) state = HUNTING;
		if (paralysed > 0) cancelTechnique();
		return super.act();
	}

	//들보 위에서는 내리꽂아야만 내려올 수 있어, 지우지 않고 예고부터 다시 함
	private void cancelTechnique() {
		if (technique == AIMING || technique == STANCE) {
			technique = READY;
			dashes = 0;
		} else if (technique == DIVING) {
			technique = POISED;
		}
	}

	//걷지 않으므로 사선이 안 나오면 추격 대신 자리를 옮김(actPattern 참고)
	private class Hunting extends Mob.Hunting {
		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			enemySeen = enemyInFOV;
			if (enemyInFOV) target = enemy.pos;
			return actPattern( enemyInFOV );
		}
	}

	private static final int HP_BRACKETS = 12;
	private static final int PHASE_TWO_BRACKET = 8;
	private static final int PHASE_THREE_BRACKET = 4;
	//이 칸 수 아래로 내려가면 거합을 두 번 이음. 더 악랄한 보스들에서는 3페이즈 내내
	private final int DOUBLE_DASH_BRACKET = Dungeon.isChallenged( Challenges.STRONGER_BOSSES ) ? HP_BRACKETS : 2;

	private static final int ATTACKS_PER_HIDE = 2;
	private final float FLUSHED_TIME = Dungeon.isChallenged( Challenges.STRONGER_BOSSES ) ? 4f : 5f;

	private final int AMBUSH_INTERVAL = Dungeon.isChallenged( Challenges.STRONGER_BOSSES ) ? 6 : 8;
	private static final int SUBSTITUTE_COOLDOWN = 5;

	private static final int PATTERN_INTERVAL = 3;
	//3페이즈 진입 때 떨어지는 들보에 맞아 마비된 동안 거합이 들어오지 않게 함
	private static final int PHASE_THREE_GRACE = 4;
	private static final int CALTROPS_PER_DASH = 2;
	private static final int MAX_CALTROPS = 8;

	private static final float EXPOSED_TIME = 2f;
	//3x3 한가운데 선 영웅이 범위 밖으로 걸어 나가려면 두 걸음이 필요함
	private static final float DIVE_WARNING_TIME = 1f;
	//돌진한 턴과 바로 이어서 쉬는 한 턴
	private static final float DASH_RECOVERY_TIME = 2f;
	private static final float TAG_DELAY = 2f;
	private static final int LINE_VARIANTS = 3;

	private int phase = 1;

	private int attacksSinceHide = ATTACKS_PER_HIDE;
	private boolean smoking = false;
	private boolean flushed = false;
	private int ambushTimer = AMBUSH_INTERVAL / 2;
	private int substituteCooldown = 0;
	private int patternTimer = PHASE_THREE_GRACE;
	private boolean tagNext = false;

	private static final int READY = 0;
	private static final int PERCHED = 1;
	private static final int DIVING = 2;
	private static final int STANCE = 3;
	private static final int AIMING = 4;
	//들보 위에서 내리꽂을 자리를 정한 뒤 예고를 띄우기 전
	private static final int POISED = 5;

	private int technique = READY;
	private int[] techniqueCells = new int[0];
	private int techniqueTarget = -1;
	private int dashes = 0;

	private ElementalBossLevel arena() {
		return (ElementalBossLevel) Dungeon.level;
	}

	private int bracketSize() {
		return HT / HP_BRACKETS;
	}

	//층에 있는 동안 HP가 0이 돼도 실제로 죽지 않음. Tengu와 같은 수법(Tengu.isAlive() 참고).
	//진짜 죽음은 가장 낮은 구간에 들어간 뒤 아래 damage() 안에서 직접 정함.
	//그 외에는 여기서 살아 있음을 유지해야 Tengu와 같은 사후 제한 계산이 돌 수 있음.
	//안 그러면 super.damage() 안에서 HP가 0이 되는 순간 엔진이 die()를 자동 호출해 끊어 버림
	@Override
	public boolean isAlive() {
		return super.isAlive() || Dungeon.level.mobs.contains( this );
	}

	private boolean dying = false;

	@Override
	protected int hpFloor( int dmg, Object src ) {
		int size = bracketSize();
		int curBracket = HP / size;
		return curBracket > 0 ? (curBracket - 1) * size + 1 : NO_HP_FLOOR;
	}

	@Override
	public float lockedFloorTimePerHealth( boolean strongerBosses ) {
		return strongerBosses ? 2/3f : 1;
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (dying || onRafters()) return;

		int size = bracketSize();
		int curBracket = HP / size;

		super.damage( dmg, src );

		//이미 가장 낮은 구간이라 제한할 대상이 없으니, 치명타가 비로소 전투를 끝낼 수 있는 곳.
		//위에서 isAlive()를 오버라이드해 엔진이 die()를 스스로 호출하지 않으므로 여기서 직접 죽여야 함
		if (curBracket == 0) {
			if (HP <= 0) {
				dying = true;
				final Object cause = src;
				afterAction( new Callback() {
					@Override
					public void call() {
						die( cause );
					}
				} );
			}
			return;
		}

		final int newBracket = HP / size;
		if (newBracket != curBracket) {
			afterAction( new Callback() {
				@Override
				public void call() {
					onBracketCrossed( newBracket );
				}
			} );
		}
	}

	//이 피해를 준 공격이 먼저 끝까지 처리되게 함. Tengu의 미룬 jump()와 같은 방식.
	//Game.runOnRenderThread()는 쓰면 안 됨. 레벨과 몹 목록을 바꾸는 일이라 액터 스레드에서 해야 턴이 멈추지 않음
	private static void afterAction( final Callback callback ) {
		Actor.add( new Actor() {
			{
				actPriority = VFX_PRIO;
			}

			@Override
			protected boolean act() {
				Actor.remove( this );
				callback.call();
				return true;
			}
		} );
	}

	private void onBracketCrossed( int newBracket ) {
		if (dying || !isAlive()) return;

		if (phase == 1 && newBracket < PHASE_TWO_BRACKET) {
			enterPhaseTwo();
		} else if (phase == 2 && newBracket < PHASE_THREE_BRACKET) {
			enterPhaseThree();
		} else if (phase == 1) {
			if (!flushed) hide();
		} else if (phase == 2) {
			arena().reshuffle();
		}
	}

	private void enterPhaseTwo() {
		phase = 2;
		technique = READY;
		smoking = false;
		flushed = false;
		ambushTimer = AMBUSH_INTERVAL / 2;
		substituteCooldown = 0;
		arena().onPhaseTwo();
		yellLine( "phase_two" );
	}

	private void enterPhaseThree() {
		phase = 3;
		technique = READY;
		patternTimer = PHASE_THREE_GRACE;
		tagNext = false;
		dashes = 0;
		arena().onPhaseThree();
		BossHealthBar.bleed( true );
		yellLine( "phase_three" );
	}

	private boolean actPattern( boolean enemyInFOV ) {
		arena().revealShinobi( -1 );
		if (substituteCooldown > 0) substituteCooldown--;

		switch (technique) {
			case PERCHED: return chooseLanding();
			case POISED:  return markLanding();
			case DIVING:  return dive();
			case STANCE:  return dash();
			case AIMING:  return throwAimed();
		}

		boolean canStrike = enemyInFOV && !isCharmedBy( enemy ) && canAttack( enemy );

		switch (phase) {
			case 1:  return actInShadow( enemyInFOV, canStrike );
			case 2:  return actWithDecoys( enemyInFOV, canStrike );
			default: return actInDuel( enemyInFOV, canStrike );
		}
	}

	private void yellLine( String key ) {
		yell( Messages.get( this, key + "_" + Random.IntRange( 1, LINE_VARIANTS ) ) );
	}

	public void greet() {
		yellLine( "opening" );
		for (Char ch : Actor.chars()) {
			if (ch instanceof DriedRose.GhostHero) {
				((DriedRose.GhostHero) ch).sayBoss();
			}
		}
	}

	private boolean rest() {
		spend( TICK );
		return true;
	}

	private boolean actInShadow( boolean enemyInFOV, boolean canStrike ) {
		if (flushed) {
			flushed = false;
			arena().smokeOutLanterns();
			hide();
			return rest();
		}

		if (smoking || (!enemyInFOV && !heroInvisible())) {
			hide();
			return rest();
		}

		if (!enemyInFOV) return rest();

		if (attacksSinceHide >= ATTACKS_PER_HIDE || !canStrike) return smokeOut();

		attacksSinceHide++;
		if (!Dungeon.level.heroFOV[pos] && !arena().inLanternLight( pos )) return doAttack( enemy );
		if (Dungeon.level.adjacent( pos, enemy.pos )) return doAttack( enemy );
		return aim();
	}

	private boolean aim() {
		Ballistica line = new Ballistica( pos, enemy.pos, Ballistica.STOP_SOLID );
		List<Integer> path = line.subPath( 1, line.dist );
		if (path.isEmpty()) return rest();

		techniqueCells = new int[path.size()];
		for (int i = 0; i < techniqueCells.length; i++) {
			techniqueCells[i] = path.get( i );
		}
		technique = AIMING;
		telegraph( this, techniqueCells, 1f );
		Dungeon.hero.interrupt();
		return rest();
	}

	private boolean throwAimed() {
		technique = READY;
		for (int cell : techniqueCells) {
			Char ch = Actor.findChar( cell );
			if (isFoe( ch )) {
				enemy = ch;
				return doAttack( ch );
			}
		}

		int end = techniqueCells[techniqueCells.length - 1];
		if (sprite != null && sprite.parent != null && Dungeon.level.heroFOV[pos]) {
			((MissileSprite) sprite.parent.recycle( MissileSprite.class )).
					reset( pos, end, new ShurikenThrowerSprite.Shuriken(), null );
		}
		return rest();
	}

	private boolean smokeOut() {
		smoking = true;
		if (Dungeon.level.heroFOV[pos]) {
			CellEmitter.get( pos ).burst( Speck.factory( Speck.WOOL ), 6 );
		}
		return rest();
	}

	private void hide() {
		attacksSinceHide = 0;
		smoking = false;
		if (technique == AIMING) technique = READY;
		int cell = arena().shadowSpot( Dungeon.hero );
		if (cell != -1) vanishTo( cell );
	}

	public void flushOut() {
		if (phase != 1 || dying || flushed) return;
		flushed = true;
		smoking = false;
		technique = READY;
		attacksSinceHide = 0;
		expose( FLUSHED_TIME, Exposed.class );
	}

	private boolean actWithDecoys( boolean enemyInFOV, boolean canStrike ) {
		if (ambushTimer > 0) ambushTimer--;
		if (!enemyInFOV) {
			if (!heroInvisible()) relocate();
			return rest();
		}

		if (ambushTimer <= 0) {
			ambushTimer = AMBUSH_INTERVAL;
			return leap();
		}

		if (canStrike) return doAttack( enemy );

		relocate();
		return rest();
	}

	//3페이즈에 영웅이 표창이 닿지 않는 곳으로 숨으면 그 바로 옆으로 옮겨 감.
	//다가온 시노비를 먼저 칠 수 있게 하는 것이 이 페이즈의 공략법이라 대사로 알려 줌
	private boolean actInDuel( boolean enemyInFOV, boolean canStrike ) {
		if (patternTimer > 0) patternTimer--;
		if (!enemyInFOV || !canStrike) {
			if (heroInvisible()) return rest();
			return blinkBeside();
		}

		if (patternTimer <= 0) {
			patternTimer = PATTERN_INTERVAL;
			boolean tag = tagNext;
			tagNext = !tagNext;
			return tag ? throwTag() : takeStance();
		}

		return doAttack( enemy );
	}

	private boolean blinkBeside() {
		ArrayList<Integer> cells = new ArrayList<>();
		for (int n : PathFinder.NEIGHBOURS8) {
			int cell = Dungeon.hero.pos + n;
			if (isFreeCell( cell ) && Dungeon.level.traps.get( cell ) == null) cells.add( cell );
		}
		if (cells.isEmpty()) {
			relocate();
			return rest();
		}
		vanishTo( Random.element( cells ) );
		if (sprite != null) sprite.showStatus( CharSprite.NEUTRAL, Messages.get( this, "found_status" ) );
		yellLine( "found_you" );
		return rest();
	}

	//투명해진 영웅은 쫓지 않고 제자리에서 기다림. 시야가 막혀서 못 본 것이면 보이는 자리로 옮김
	private boolean heroInvisible() {
		return Dungeon.hero.invisible > 0;
	}

	private void relocate() {
		int cell = arena().hidingSpot( Dungeon.hero, false, new ArrayList<Integer>() );
		if (cell != -1) vanishTo( cell );
	}

	public void vanishTo( int cell ) {
		if (!onRafters() && Dungeon.level.heroFOV[pos]) {
			CellEmitter.get( pos ).burst( Speck.factory( Speck.WOOL ), 6 );
		}
		moveTo( cell );
		if (Dungeon.level.heroFOV[cell]) {
			CellEmitter.get( cell ).burst( Speck.factory( Speck.WOOL ), 6 );
		}
		Sample.INSTANCE.play( Assets.Sounds.PUFF );
	}

	private void moveTo( int cell ) {
		pos = cell;
		if (sprite != null) {
			sprite.place( pos );
			sprite.visible = visibleToHero();
		}
	}

	private boolean onRafters() {
		return technique == PERCHED || technique == POISED || technique == DIVING;
	}

	//들보 위에 있는 동안 아래의 효과가 그녀의 칸을 옮기지 못하게 한다
	@Override
	public HashSet<Property> properties() {
		HashSet<Property> now = super.properties();
		if (onRafters()) now.add( Property.IMMOVABLE );
		return now;
	}

	@Override
	public boolean visibleToHero() {
		return !onRafters() && super.visibleToHero();
	}

	@Override
	public boolean isInvulnerable( Class effect ) {
		return onRafters() || super.isInvulnerable( effect );
	}

	private boolean leap() {
		if (Dungeon.level.heroFOV[pos]) {
			CellEmitter.get( pos ).burst( Speck.factory( Speck.WOOL ), 6 );
		}
		Sample.INSTANCE.play( Assets.Sounds.PUFF );
		if (sprite != null) sprite.showStatus( CharSprite.WARNING, Messages.get( this, "leap_status" ) );
		technique = PERCHED;
		moveTo( arena().perchCell() );
		GLog.w( Messages.get( this, "leap" ) );
		return rest();
	}

	//내리꽂을 자리는 소리로 알린 이 턴의 영웅 자리다. 예고는 한 턴 전에야 뜨므로 소리를 듣고 미리 비켜나야 한다
	private boolean chooseLanding() {
		technique = POISED;
		techniqueTarget = Dungeon.hero.pos;
		techniqueCells = areaAround( techniqueTarget );
		GLog.w( Messages.get( this, "dive_hint" ) );
		//영웅이 아니라 시노비가 떨어질 칸에 띄운다
		PointF mark = DungeonTilemap.tileCenterToWorld( techniqueTarget );
		FloatingText.show( mark.x, mark.y - DungeonTilemap.SIZE / 2f, techniqueTarget, Messages.get( this, "dive_hint_status" ), CharSprite.WARNING );
		Dungeon.hero.interrupt();
		return rest();
	}

	private boolean markLanding() {
		technique = DIVING;
		telegraph( this, techniqueCells, DIVE_WARNING_TIME );
		Dungeon.hero.interrupt();
		spend( DIVE_WARNING_TIME );
		return true;
	}

	private boolean dive() {
		int landing = -1;
		if (isFreeCell( techniqueTarget )) {
			landing = techniqueTarget;
		} else {
			for (int cell : techniqueCells) {
				if (isFreeCell( cell )) {
					landing = cell;
					break;
				}
			}
		}
		if (landing == -1) {
			landing = arena().hidingSpot( Dungeon.hero, false, new ArrayList<Integer>() );
		}
		if (landing == -1) {
			return rest();
		}

		technique = READY;
		moveTo( landing );

		boolean hitHero = false;
		for (int cell : techniqueCells) {
			CellEmitter.get( cell ).burst( Speck.factory( Speck.DUST ), 3 );
			Char ch = Actor.findChar( cell );
			if (isFoe( ch )) {
				strike( ch, Random.NormalIntRange( 10, 16 ), this );
				if (ch == Dungeon.hero) hitHero = true;
			}
		}
		Sample.INSTANCE.play( Assets.Sounds.HIT_SLASH );
		PixelScene.shake( 2, 0.3f );

		if (hitHero) return rest();
		expose( EXPOSED_TIME, OffGuard.class );
		return true;
	}

	private void expose( float time, Class<? extends BossOpening> kind ) {
		spend( time );
		BossOpening opening = BossOpening.mark( this, kind );
		if (sprite != null) {
			sprite.showStatus( CharSprite.WARNING, opening.name() );
		}
	}

	private boolean substitutesAgainst( Char attacker ) {
		return attacker != null && phase == 2 && substituteCooldown <= 0 && !onRafters() && buff( OffGuard.class ) == null
				&& (attacker == Dungeon.hero || attacker.alignment == Alignment.ALLY)
				&& Dungeon.level.adjacent( pos, attacker.pos )
				&& (attacker != Dungeon.hero || Dungeon.hero.belongings.thrownWeapon == null);
	}

	//defenseVerb()는 누가 쳤는지 모르므로, 지금 판정 중인 공격을 바꿔치기로 피하는지 기억함
	private boolean substituting = false;
	private Char substitutedFor = null;

	@Override
	public int defenseSkill( Char enemy ) {
		substituting = substitutesAgainst( enemy );
		if (substituting) {
			substitutedFor = enemy;
			return INFINITE_EVASION;
		}
		return super.defenseSkill( enemy );
	}

	//바꿔치기는 빗나감을 표시하는 이 자리에서 시작함. defenseSkill()은 명중 이유를 고를 때도
	//여러 번 불려서 거기서 시작하면 한 번의 공격에 여러 번 일어남
	@Override
	public String defenseVerb() {
		if (substituting) {
			substituting = false;
			substituteCooldown = SUBSTITUTE_COOLDOWN;
			final Char attacker = substitutedFor;
			afterAction( new Callback() {
				@Override
				public void call() {
					substitute( attacker );
				}
			} );
			return Messages.get( this, "substitute" );
		}
		return super.defenseVerb();
	}

	private void substitute( Char attacker ) {
		int from = pos;

		int dest = -1;
		int behind = attacker.pos + (attacker.pos - from);
		if (Dungeon.level.adjacent( behind, attacker.pos ) && isFreeCell( behind )) {
			dest = behind;
		} else {
			for (int n : PathFinder.NEIGHBOURS8) {
				int cell = attacker.pos + n;
				if (cell != from && isFreeCell( cell )
						&& (dest == -1 || Dungeon.level.distance( cell, from ) > Dungeon.level.distance( dest, from ))) {
					dest = cell;
				}
			}
		}
		if (dest == -1) return;

		vanishTo( dest );
		Dungeon.hero.interrupt();
	}

	private boolean takeStance() {
		Ballistica line = new Ballistica( pos, Dungeon.hero.pos, Ballistica.STOP_SOLID );
		List<Integer> path = line.subPath( 1, line.dist );
		if (path.isEmpty()) return rest();

		techniqueCells = new int[path.size()];
		for (int i = 0; i < techniqueCells.length; i++) {
			techniqueCells[i] = path.get( i );
		}
		technique = STANCE;
		telegraph( this, techniqueCells, 1f );
		Dungeon.hero.interrupt();
		if (sprite != null) {
			sprite.showStatus( CharSprite.WARNING, Messages.get( this, "stance" ) );
		}
		return rest();
	}

	private boolean dash() {
		technique = READY;

		int end = -1;
		for (int i = techniqueCells.length - 1; i >= 0; i--) {
			int cell = techniqueCells[i];
			if (isFreeCell( cell )) {
				end = i;
				break;
			}
		}

		for (int cell : techniqueCells) {
			if (Dungeon.level.heroFOV[cell]) {
				CellEmitter.get( cell ).burst( Speck.factory( Speck.WOOL ), 2 );
			}
			Char ch = Actor.findChar( cell );
			if (isFoe( ch )) {
				Wound.hit( ch );
				strike( ch, Random.NormalIntRange( 10, 16 ), this );
			}
		}
		Sample.INSTANCE.play( Assets.Sounds.HIT_SLASH );

		if (end != -1) {
			moveTo( techniqueCells[end] );
			scatterCaltrops( end );
		}

		dashes++;
		if (HP / bracketSize() < DOUBLE_DASH_BRACKET && dashes < 2 && Dungeon.hero.isAlive()) {
			return takeStance();
		}
		dashes = 0;
		spend( DASH_RECOVERY_TIME );
		return true;
	}

	private void scatterCaltrops( int end ) {
		int active = 0;
		for (Trap trap : Dungeon.level.traps.valueList()) {
			if (trap instanceof CaltropTrap && trap.active) active++;
		}
		int count = Math.min( CALTROPS_PER_DASH, MAX_CALTROPS - active );
		if (count <= 0) return;

		//이미 마름쇠가 깔린 칸도 후보에 넣고, 뽑히면 다른 칸으로 옮기지 않고 그냥 건너뜀
		ArrayList<Integer> cells = new ArrayList<>();
		for (int i = 0; i < end; i++) {
			int cell = techniqueCells[i];
			if (Actor.findChar( cell ) != null) continue;
			int terrain = Dungeon.level.map[cell];
			if (terrain == Terrain.EMPTY || terrain == Terrain.EMPTY_SP || terrain == Terrain.EMBERS
					|| Dungeon.level.traps.get( cell ) instanceof CaltropTrap) {
				cells.add( cell );
			}
		}
		Random.shuffle( cells );
		for (int i = 0; i < Math.min( count, cells.size() ); i++) {
			int cell = cells.get( i );
			if (Dungeon.level.traps.get( cell ) != null) continue;
			ScatteredTrap.scatter( new CaltropTrap(), cell );
		}
	}

	private boolean throwTag() {
		int center = Dungeon.hero.pos;
		if (sprite != null && sprite.parent != null) {
			((MissileSprite) sprite.parent.recycle( MissileSprite.class )).
					reset( pos, center, new ShinobiSprite.Kunai(), null );
		}
		plantTag( center );
		Dungeon.hero.interrupt();
		return rest();
	}

	private void plantTag( int center ) {
		Buff.append( this, ExplosiveTag.class, TAG_DELAY ).plant( center );
	}

	private static int[] areaAround( int center ) {
		ArrayList<Integer> cells = new ArrayList<>();
		cells.add( center );
		for (int n : PathFinder.NEIGHBOURS8) {
			if (!Dungeon.level.solid[center + n]) cells.add( center + n );
		}
		int[] result = new int[cells.size()];
		for (int i = 0; i < result.length; i++) {
			result[i] = cells.get( i );
		}
		return result;
	}

	//제 마름쇠 위에는 내려서지 않음
	private static boolean isFreeCell( int cell ) {
		return cell >= 0 && cell < Dungeon.level.length()
				&& Dungeon.level.passable[cell] && Actor.findChar( cell ) == null
				&& !(Dungeon.level.traps.get( cell ) instanceof CaltropTrap);
	}

	private static boolean isFoe( Char ch ) {
		return ch != null && !(ch instanceof Shinobi) && !(ch instanceof Decoy);
	}

	private static void telegraph( Char source, int[] cells, float turns ) {
		if (source.sprite == null || source.sprite.parent == null) return;
		for (int cell : cells) {
			GameScene.targetedCell( cell, turns );
		}
	}

	private static void strike( Char ch, int dmg, Object src ) {
		ch.damage( dmg, src );
		if (ch == Dungeon.hero && !ch.isAlive()) {
			Dungeon.fail( Shinobi.class );
			GLog.n( GLog.MONSTER | GLog.HERO, Messages.capitalize( Messages.get( Char.class, "kill", Messages.get( Shinobi.class, "name" ) ) ) );
		}
	}

	public void clearPendingStrikes() {
		for (Buff b : new ArrayList<>( buffs() )) {
			if (b instanceof ShinobiRockfall || b instanceof ExplosiveTag) b.detach();
		}
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 4, 10 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 16;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 3 );
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return super.canAttack( enemy )
				|| new Ballistica( pos, enemy.pos, Ballistica.PROJECTILE ).collisionPos == enemy.pos;
	}

	public static void triggerRockfall( Char source, List<Integer> candidates, float chance ) {
		DelayedRockFall.telegraph( source, candidates, chance, ShinobiRockfall.class );
	}

	public static class ShinobiRockfall extends DelayedRockFall {

		//Shinobi에 immunities.add(ShinobiRockfall.class)를 쓸 수 없음. Buff.attachTo()가 대상이 면역인 버프는
		//조용히 붙이지 않는데 시노비가 항상 이 버프의 대상이자 시전자이기 때문(triggerRockfall 참고).
		//붙지 않은 버프에서도 setRockPositions()는 멀쩡히 돌아 낙하 먼지 효과는 시작되지만,
		//붙지 않아서 act()가 안 불리니 돌이 떨어지지도 효과가 꺼지지도 않음.
		//그래서 예고만 뜨고 끝나지 않는 현상이 생김
		@Override
		public void affectChar( Char ch ) {
			if (!isFoe( ch )) return;
			ch.damage( Random.NormalIntRange( 6, 12 ), this );
			if (ch.tookLastHit()) {
				Buff.prolong( ch, Paralysis.class, 3 );
			} else if (ch == Dungeon.hero && !ch.isAlive()) {
				Dungeon.fail( Shinobi.class );
				GLog.n( GLog.MONSTER | GLog.HERO, Messages.get( Shinobi.class, "rockfall_kill" ) );
			}
		}

		//affectCell은 일부러 오버라이드 안 함. 베이스는 바닥을 건드리지 않아서 빗나가면 아무 일도 없고 돌무더기도 안 남음
	}

	public static class ExplosiveTag extends FlavourBuff {

		private int center = -1;

		public void plant( int center ) {
			this.center = center;
			Heap heap = Dungeon.level.drop( new TagBomb(), center );
			if (heap.sprite != null) heap.sprite.drop();
		}

		@Override
		public boolean act() {
			for (int cell : areaAround( center )) {
				CellEmitter.center( cell ).burst( BlastParticle.FACTORY, 8 );
				Char ch = Actor.findChar( cell );
				if (isFoe( ch )) {
					strike( ch, Random.NormalIntRange( 8, 12 ), this );
				}
			}
			Sample.INSTANCE.play( Assets.Sounds.BLAST );
			return super.act();
		}

		@Override
		public void detach() {
			super.detach();
			Heap heap = Dungeon.level.heaps.get( center );
			if (heap == null) return;
			for (Item item : heap.items) {
				if (item instanceof TagBomb) {
					heap.remove( item );
					break;
				}
			}
		}

		private static final String CENTER = "center";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( CENTER, center );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			center = bundle.getInt( CENTER );
		}
	}

	public static class TagBomb extends Item {

		{
			image = ItemSpriteSheet.TENGU_BOMB;
			dropsDownHeap = true;
			fixedInPlace = true;
			unique = true;
		}

		@Override
		public boolean doPickUp( Hero hero, int pos ) {
			GLog.w( GLog.MONSTER | GLog.ITEM, Messages.get( this, "cant_pickup" ) );
			return false;
		}

		@Override
		public Emitter emitter() {
			Emitter emitter = new Emitter();
			emitter.pos( 7.5f, 3.5f );
			emitter.fillTarget = false;
			emitter.pour( SmokeParticle.SPEW, 0.05f );
			return emitter;
		}
	}

	public static class OffGuard extends BossOpening {

		@Override
		public int icon() {
			return BuffIndicator.OFF_GUARD;
		}
	}

	public static class Exposed extends BossOpening {

		@Override
		public int icon() {
			return BuffIndicator.EXPOSED;
		}
	}

	public static class Decoy extends Mob {

		{
			spriteClass = ShinobiSprite.class;

			HP = HT = 1;
			defenseSkill = 10;

			EXP = 0;

			viewDistance = 12;
			properties.add( Property.SUMMON );
			//독성 가스 면역이 없으면 다른 분신이 터지며 뿜은 가스에 같이 터진다
			properties.add( Property.ASSASSIN );

			//본체가 면역인 것에 분신만 걸리면 본체가 드러남
			resistances.addAll( Property.BOSS.resistances() );
			immunities.addAll( Property.BOSS.immunities() );

			HUNTING = new Hunting();
		}

		@Override
		protected boolean transformable() {
			return false;
		}

		//분신은 한 턴 걸러 던짐. 넷이 매 턴 던지면 피할 틈이 없음
		private boolean winded = Random.Int( 2 ) == 0;

		private class Hunting extends Mob.Hunting {
			@Override
			public boolean act( boolean enemyInFOV, boolean justAlerted ) {
				enemySeen = enemyInFOV;
				updateShimmer();
				if (enemyInFOV) target = enemy.pos;
				if (!winded && enemyInFOV && !isCharmedBy( enemy ) && canAttack( enemy )) {
					winded = true;
					return doAttack( enemy );
				}
				winded = false;
				spend( TICK );
				return true;
			}
		}

		public void updateShimmer() {
			if (sprite instanceof ShinobiSprite && Dungeon.level instanceof ElementalBossLevel) {
				((ShinobiSprite) sprite).shimmer( ((ElementalBossLevel) Dungeon.level).isLit( pos ) );
			}
		}

		//분신의 표창은 빗나가고, 상대가 회피할 수 없는 상태여서 맞아도 피해가 없음
		@Override
		public int attackSkill( Char target ) {
			return 0;
		}

		@Override
		public int damageRoll() {
			return 0;
		}

		@Override
		protected boolean canAttack( Char enemy ) {
			return super.canAttack( enemy )
					|| new Ballistica( pos, enemy.pos, Ballistica.PROJECTILE ).collisionPos == enemy.pos;
		}

		//빗나가면 들킨 게 아니라 헛친 공격처럼 보이므로 항상 명중시킴. Random.Float(0)은 항상 0이고
		//공격자의 명중 굴림은 음수가 안 되니 acuRoll >= defRoll이 항상 성립(Char.hit() 참고)
		@Override
		public int defenseSkill( Char enemy ) {
			return 0;
		}

		private boolean popped = false;

		//근접, 원거리, 마법, 지속 피해 등 모든 피해를 크기와 상관없이 한 방에 터뜨리는 한 경로로 모음.
		//받은 피해는 항상 0으로 표시함(dmg는 진짜 공격인지 부수적인 0 피해 호출인지 구별하는 데만 쓰고 super.damage()에는 안 넘김).
		//HP도 안 움직이므로 isAlive()는 그대로 true. 반환 직후 Char.attack()의 !enemy.isAlive() 검사를 따로 피할 필요가 없고
		//일반 처치 문구가 대역에 뜰 일도 없음. 실제 제거는 아래 pop() 공개 연출만 함
		@Override
		public void damage( int dmg, Object src ) {
			if (!isAlive() || popped || dmg <= 0) return;
			popped = true;
			super.damage( 0, src );
			afterAction( new Callback() {
				@Override
				public void call() {
					pop();
				}
			} );
		}

		private void pop() {
			if (sprite != null && sprite.visible) {
				Sample.INSTANCE.play( Assets.Sounds.MIMIC );
				GLog.w( Messages.get( Shinobi.class, "decoy_popped" ) );
			}
			((ElementalBossLevel) Dungeon.level).onDecoyPopped( this );
			destroy();
			if (sprite instanceof ShinobiSprite) ((ShinobiSprite) sprite).vanish();
		}

		@Override
		public String name() {
			return Messages.get( Shinobi.class, "name" );
		}

		@Override
		public String description() {
			return Messages.get( Shinobi.class, "desc" );
		}
	}

	@Override
	public void die( Object cause ) {
		Item mask = new CinderMask();
		dropLoot( mask, pos ).sprite.drop();

		GameScene.bossSlain();
		super.die( cause );

		Dungeon.level.unseal();

		Statistics.bossScores[1] += 2000;

		yell( Messages.get( this, "defeated" ) );
	}

	@Override
	public void notice() {
		super.notice();
		if (!BossHealthBar.isAssigned()) {
			BossHealthBar.assignBoss( this );
			if (phase >= 3) BossHealthBar.bleed( true );
		}
	}

	private static final String PHASE = "phase";
	private static final String ATTACKS_SINCE_HIDE = "attacks_since_hide";
	private static final String SMOKING = "smoking";
	private static final String FLUSHED = "flushed";
	private static final String AMBUSH_TIMER = "ambush_timer";
	private static final String SUBSTITUTE_TIMER = "substitute_cooldown";
	private static final String PATTERN_TIMER = "pattern_timer";
	private static final String TAG_NEXT = "tag_next";
	private static final String TECHNIQUE = "technique";
	private static final String TECHNIQUE_CELLS = "technique_cells";
	private static final String TECHNIQUE_TARGET = "technique_target";
	private static final String DASHES = "dashes";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( PHASE, phase );
		bundle.put( ATTACKS_SINCE_HIDE, attacksSinceHide );
		bundle.put( SMOKING, smoking );
		bundle.put( FLUSHED, flushed );
		bundle.put( AMBUSH_TIMER, ambushTimer );
		bundle.put( SUBSTITUTE_TIMER, substituteCooldown );
		bundle.put( PATTERN_TIMER, patternTimer );
		bundle.put( TAG_NEXT, tagNext );
		bundle.put( TECHNIQUE, technique );
		bundle.put( TECHNIQUE_CELLS, techniqueCells );
		bundle.put( TECHNIQUE_TARGET, techniqueTarget );
		bundle.put( DASHES, dashes );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		if (bundle.contains( PHASE )) phase = bundle.getInt( PHASE );
		attacksSinceHide = bundle.getInt( ATTACKS_SINCE_HIDE );
		smoking = bundle.getBoolean( SMOKING );
		flushed = bundle.getBoolean( FLUSHED );
		ambushTimer = bundle.getInt( AMBUSH_TIMER );
		substituteCooldown = bundle.getInt( SUBSTITUTE_TIMER );
		patternTimer = bundle.getInt( PATTERN_TIMER );
		tagNext = bundle.getBoolean( TAG_NEXT );
		technique = bundle.getInt( TECHNIQUE );
		if (bundle.contains( TECHNIQUE_CELLS )) techniqueCells = bundle.getIntArray( TECHNIQUE_CELLS );
		techniqueTarget = bundle.getInt( TECHNIQUE_TARGET );
		dashes = bundle.getInt( DASHES );

		BossHealthBar.assignBoss( this );
		if (phase >= 3) BossHealthBar.bleed( true );
	}
}
