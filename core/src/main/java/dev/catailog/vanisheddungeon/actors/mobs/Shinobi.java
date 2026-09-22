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
import dev.catailog.vanisheddungeon.Badges;
import dev.catailog.vanisheddungeon.Challenges;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.blobs.CorrosiveGas;
import dev.catailog.vanisheddungeon.actors.blobs.ToxicGas;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Paralysis;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.effects.TargetedCell;
import dev.catailog.vanisheddungeon.items.CinderMask;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.levels.ElementalBossLevel;
import dev.catailog.vanisheddungeon.mechanics.Ballistica;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.ShinobiSprite;
import dev.catailog.vanisheddungeon.ui.BossHealthBar;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.List;

public class Shinobi extends Mob {

	{
		spriteClass = ShinobiSprite.class;

		HP = HT = Dungeon.isChallenged( Challenges.STRONGER_BOSSES ) ? 250 : 200;
		EXP = 20;
		defenseSkill = 10;

		properties.add( Property.BOSS );
		properties.add( Property.IMMOVABLE );

		immunities.add( ToxicGas.class );
		immunities.add( CorrosiveGas.class );

		viewDistance = 12;

		//아래 Hunting 참고. 깨끗한 사선이 안 나오면 추격하지 않고 제자리 대기(방 중앙을 안 떠나므로).
		//Decoy에 똑같은 복사본이 있음. spend()는 실제 Char 하위 클래스에서만 접근돼서
		//공용 독립 헬퍼로 빼려면 Mob을 더 열어야 하는데 그만한 가치가 없음
		HUNTING = new Hunting();
	}

	private class Hunting extends Mob.Hunting {
		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			enemySeen = enemyInFOV;
			if (enemyInFOV && !isCharmedBy( enemy ) && canAttack( enemy )) {
				target = enemy.pos;
				return doAttack( enemy );
			}
			if (enemyInFOV) target = enemy.pos;
			spend( TICK );
			return true;
		}
	}

	public boolean phaseTwo() {
		return HP <= HT / 2;
	}

	private static final int TELEPORT_HP_BRACKETS = 8;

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
	public void damage( int dmg, Object src ) {
		if (dying) return;

		int hpBracket = HT / TELEPORT_HP_BRACKETS;
		int curBracket = HP / hpBracket;

		//아래 제한은 한 방에 구간이 넘어가지 못하게 하므로 미리 상한을 둠.
		//떠오르는 피해 숫자는 super.damage() 안에서 그려져서 실제로 받은 피해를 보여야 함
		if (curBracket > 0) {
			dmg = Math.min( dmg, HP - ((curBracket - 1) * hpBracket + 1) );
		}

		super.damage( dmg, src );

		//이미 가장 낮은 구간이라 제한할 대상이 없으니, 치명타가 비로소 전투를 끝낼 수 있는 곳.
		//Tengu의 HP==0 && state==FIGHT_ARENA 검사와 같은 분리(Tengu.damage() 참고).
		//위에서 isAlive()를 오버라이드해 엔진이 die()를 스스로 호출하지 않으므로 여기서 직접 죽여야 함
		if (curBracket == 0) {
			if (HP <= 0) {
				dying = true;
				Actor.add( new Actor() {
					{
						actPriority = VFX_PRIO;
					}

					@Override
					protected boolean act() {
						Actor.remove( this );
						die( src );
						return true;
					}
				} );
			}
			return;
		}

		if (HP <= (curBracket - 1) * hpBracket) {
			HP = (curBracket - 1) * hpBracket + 1;
		}

		int newBracket = HP / hpBracket;
		if (newBracket != curBracket) {
			//이 피해를 준 공격이 먼저 끝까지 처리되게 함. Tengu의 미룬 jump()와 같은 방식
			Actor.add( new Actor() {
				{
					actPriority = VFX_PRIO;
				}

				@Override
				protected boolean act() {
					Actor.remove( this );
					teleportToNewRoom();
					return true;
				}
			} );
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

	private void teleportToNewRoom() {
		ElementalBossLevel level = (ElementalBossLevel) Dungeon.level;

		int currentRoom = level.roomOf( pos );
		ArrayList<Integer> candidates = new ArrayList<>();
		for (int i = 0; i < 4; i++) {
			if (i != currentRoom) candidates.add( i );
		}
		int newRoom = Random.element( candidates );

		int oldPos = pos;
		int newPos = level.roomCenter( newRoom );

		if (level.heroFOV[oldPos]) CellEmitter.get( oldPos ).burst( Speck.factory( Speck.WOOL ), 6 );

		pos = newPos;
		if (sprite != null) sprite.place( pos );

		if (level.heroFOV[newPos]) CellEmitter.get( newPos ).burst( Speck.factory( Speck.WOOL ), 6 );
		Sample.INSTANCE.play( Assets.Sounds.PUFF );

		level.onShinobiTeleport( newRoom, phaseTwo() );
	}

	private static final float ROCKFALL_CELL_CHANCE = 0.55f;

	public static void triggerRockfall( Char source, List<Integer> candidates ) {
		ArrayList<Integer> cells = new ArrayList<>();
		for (int cell : candidates) {
			if (!Dungeon.level.solid[cell] && Random.Float() < ROCKFALL_CELL_CHANCE) cells.add( cell );
		}
		if (cells.isEmpty() && !candidates.isEmpty()) {
			cells.add( Random.element( candidates ) );
		}

		for (int cell : cells) {
			if (source.sprite != null && source.sprite.parent != null) {
				source.sprite.parent.add( new TargetedCell( cell, 0xFF0000, 1f ) );
			}
		}
		Buff.append( source, ShinobiRockfall.class, 1f ).setRockPositions( cells );
	}

	public static class ShinobiRockfall extends DelayedRockFall {

		//Shinobi에 immunities.add(ShinobiRockfall.class)를 쓸 수 없음. Buff.attachTo()가 대상이 면역인 버프는
		//조용히 붙이지 않는데 시노비가 항상 이 버프의 대상이자 시전자이기 때문(triggerRockfall 참고).
		//붙지 않은 버프에서도 setRockPositions()는 멀쩡히 돌아 낙하 먼지 효과는 시작되지만,
		//붙지 않아서 act()가 안 불리니 돌이 떨어지지도 효과가 꺼지지도 않음.
		//그래서 예고만 뜨고 끝나지 않는 현상이 생김
		@Override
		public void affectChar( Char ch ) {
			if (ch instanceof Shinobi || ch instanceof Decoy) return;
			ch.damage( Random.NormalIntRange( 6, 12 ), this );
			if (ch.isAlive()) {
				Buff.prolong( ch, Paralysis.class, 3 );
			} else if (ch == Dungeon.hero) {
				Dungeon.fail( Shinobi.class );
				GLog.n( Messages.get( Shinobi.class, "rockfall_kill" ) );
			}
		}

		//affectCell은 일부러 오버라이드 안 함. 베이스는 바닥을 건드리지 않아서 빗나가면 아무 일도 없고 돌무더기도 안 남음
	}

	public static class Decoy extends Mob {

		{
			spriteClass = ShinobiSprite.class;

			HP = HT = 1;
			defenseSkill = 10;

			viewDistance = 12;
			properties.add( Property.IMMOVABLE );

			immunities.add( ToxicGas.class );
			immunities.add( CorrosiveGas.class );

			HUNTING = new Hunting();
		}

		private class Hunting extends Mob.Hunting {
			@Override
			public boolean act( boolean enemyInFOV, boolean justAlerted ) {
				enemySeen = enemyInFOV;
				if (enemyInFOV && !isCharmedBy( enemy ) && canAttack( enemy )) {
					target = enemy.pos;
					return doAttack( enemy );
				}
				if (enemyInFOV) target = enemy.pos;
				spend( TICK );
				return true;
			}
		}

		@Override
		public int damageRoll() {
			return 0;
		}

		@Override
		public int attackSkill( Char target ) {
			return 16;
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
			//Tengu의 jump(), Shinobi의 teleportToNewRoom()과 같은 지연 액터 방식. Game.runOnRenderThread()는 쓰면 안 됨.
			//Actor.process()는 렌더 스레드와 별개인 액터 스레드에서 돌고, pop()은 레벨/몹 상태(punishDecoyRoom, destroy())를 바꿈.
			//액터 스레드가 턴 중간인데 렌더 스레드에서 바꾸면 게임이 멈춤. 액터 스레드가 일관된 몹 목록을 못 보게 되어 턴이 끝나지 않음
			Actor.add( new Actor() {
				{
					actPriority = VFX_PRIO;
				}

				@Override
				protected boolean act() {
					Actor.remove( this );
					pop();
					return true;
				}
			} );
		}

		private void pop() {
			ElementalBossLevel level = (ElementalBossLevel) Dungeon.level;
			int room = level.roomOf( pos );
			if (sprite != null && sprite.visible) {
				Sample.INSTANCE.play( Assets.Sounds.MIMIC );
				GLog.w( Messages.get( Shinobi.class, "decoy_popped", Messages.get( Shinobi.class, "name" ) ) );
			}
			level.punishDecoyRoom( room );
			destroy();
			if (sprite != null) ((ShinobiSprite) sprite).vanish();
		}

		//진짜 시노비와는 다른 이름을 씀. 일반 처치 문구가 뜨면 진짜 전투가 끝난 것처럼 보이기 때문.
		//decoy_popped은 실제 정체 공개 때 진짜 시노비 이름을 직접 말함
		@Override
		public String name() {
			return Messages.get( Shinobi.class, "decoy_name" );
		}

		@Override
		public String description() {
			return Messages.get( Shinobi.class, "decoy_desc" );
		}
	}

	@Override
	public void die( Object cause ) {
		Item mask = new CinderMask();
		Dungeon.level.drop( mask, pos ).sprite.drop();

		GameScene.bossSlain();
		super.die( cause );

		Dungeon.level.unseal();

		Badges.validateBossSlain();
		if (Statistics.qualifiedForBossChallengeBadge) {
			Badges.validateBossChallengeCompleted();
		}
		Statistics.bossScores[1] += 2000;

		yell( Messages.get( this, "defeated" ) );
	}

	@Override
	public void notice() {
		super.notice();
		if (!BossHealthBar.isAssigned()) {
			BossHealthBar.assignBoss( this );
			if (phaseTwo()) BossHealthBar.bleed( true );
		}
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		BossHealthBar.assignBoss( this );
		if (phaseTwo()) BossHealthBar.bleed( true );
	}
}
