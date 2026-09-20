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
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.actors.blobs.Inferno;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Paralysis;
import dev.catailog.vanisheddungeon.actors.hero.HeroMastery;
import dev.catailog.vanisheddungeon.actors.hero.HeroSubClass;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.effects.TargetedCell;
import dev.catailog.vanisheddungeon.items.Crown;
import dev.catailog.vanisheddungeon.items.ErodedCrown;
import dev.catailog.vanisheddungeon.items.ExecutionersCrown;
import dev.catailog.vanisheddungeon.items.KindOfWeapon;
import dev.catailog.vanisheddungeon.items.NeutralCrown;
import dev.catailog.vanisheddungeon.items.artifacts.DriedRose;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfTeleportation;
import dev.catailog.vanisheddungeon.items.wands.WandOfBlastWave;
import dev.catailog.vanisheddungeon.items.weapon.melee.AssassinsBlade;
import dev.catailog.vanisheddungeon.items.weapon.melee.BattleAxe;
import dev.catailog.vanisheddungeon.items.weapon.melee.Crossbow;
import dev.catailog.vanisheddungeon.items.weapon.melee.Cudgel;
import dev.catailog.vanisheddungeon.items.weapon.melee.Dagger;
import dev.catailog.vanisheddungeon.items.weapon.melee.Dirk;
import dev.catailog.vanisheddungeon.items.weapon.melee.EvilSword;
import dev.catailog.vanisheddungeon.items.weapon.melee.Flail;
import dev.catailog.vanisheddungeon.items.weapon.melee.Gauntlet;
import dev.catailog.vanisheddungeon.items.weapon.melee.Glaive;
import dev.catailog.vanisheddungeon.items.weapon.melee.Gloves;
import dev.catailog.vanisheddungeon.items.weapon.melee.Greataxe;
import dev.catailog.vanisheddungeon.items.weapon.melee.Greatshield;
import dev.catailog.vanisheddungeon.items.weapon.melee.Greatsword;
import dev.catailog.vanisheddungeon.items.weapon.melee.HandAxe;
import dev.catailog.vanisheddungeon.items.weapon.melee.Katana;
import dev.catailog.vanisheddungeon.items.weapon.melee.Longsword;
import dev.catailog.vanisheddungeon.items.weapon.melee.Mace;
import dev.catailog.vanisheddungeon.items.weapon.melee.Quarterstaff;
import dev.catailog.vanisheddungeon.items.weapon.melee.Rapier;
import dev.catailog.vanisheddungeon.items.weapon.melee.RoundShield;
import dev.catailog.vanisheddungeon.items.weapon.melee.RunicBlade;
import dev.catailog.vanisheddungeon.items.weapon.melee.Sai;
import dev.catailog.vanisheddungeon.items.weapon.melee.Scimitar;
import dev.catailog.vanisheddungeon.items.weapon.melee.Shortsword;
import dev.catailog.vanisheddungeon.items.weapon.melee.Sickle;
import dev.catailog.vanisheddungeon.items.weapon.melee.Spear;
import dev.catailog.vanisheddungeon.items.weapon.melee.Sword;
import dev.catailog.vanisheddungeon.items.weapon.melee.WarHammer;
import dev.catailog.vanisheddungeon.items.weapon.melee.WarScythe;
import dev.catailog.vanisheddungeon.items.weapon.melee.Whip;
import dev.catailog.vanisheddungeon.items.weapon.melee.WornShortsword;
import dev.catailog.vanisheddungeon.journal.Bestiary;
import dev.catailog.vanisheddungeon.levels.ForgeBossLevel;
import dev.catailog.vanisheddungeon.mechanics.Ballistica;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.KingSprite;
import dev.catailog.vanisheddungeon.ui.BossHealthBar;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RoyalBlacksmith extends Mob {

	{
		spriteClass = KingSprite.class;

		HP = HT = Dungeon.isChallenged(Challenges.STRONGER_BOSSES) ? 450 : 300;
		EXP = 40;
		defenseSkill = 22;

		properties.add(Property.BOSS);
		properties.add(Property.FIERY);
		properties.add(Property.IMMOVABLE);
	}

	private WeaponCategory category = WeaponCategory.NONE;
	private String textKey = "none";

	private boolean finalForm() {
		return phase == 4;
	}

	public int totalForgeBonus() {
		return forgeLevel + phase2ForgeLevel + phase3ForgeLevel;
	}

	@Override
	public int damageRoll() {
		int base = Random.NormalIntRange( 15, 25 );
		if (phase == 2 || phase == 4) {
			base = Math.round( base * category.damageMult( finalForm() ) );
		}
		return Math.max( 1, base + totalForgeBonus() );
	}

	@Override
	public int attackSkill( Char target ) {
		int skill = 26;
		if (phase == 2 || phase == 4) {
			skill = Math.round( skill * category.accuracyMult( this, target, finalForm() ) );
		}
		return skill;
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		int reach = 1 + (phase == 2 || phase == 4 ? category.reachBonus( finalForm() ) : 0);
		if (reach > 1) {
			return super.canAttack( enemy ) || canReachAt( enemy.pos, reach );
		}
		return super.canAttack( enemy );
	}

	private boolean canReachAt( int target, int reach ) {
		if (Dungeon.level.distance( pos, target ) > reach) return false;
		boolean[] passable = BArray.not( Dungeon.level.solid, null );
		for (Char ch : Actor.chars()) {
			if (ch != this) passable[ch.pos] = false;
		}
		PathFinder.buildDistanceMap( target, passable, reach );
		return PathFinder.distance[pos] <= reach;
	}

	@Override
	public float attackDelay() {
		float speed = (phase == 2 || phase == 4) ? category.speedMult( finalForm() ) : 1f;
		return super.attackDelay() / speed;
	}

	@Override
	public int drRoll() {
		int dr = super.drRoll() + Random.NormalIntRange( 0, 10 );
		if (phase == 2 || phase == 4) {
			int defBonus = category.defenseBonus( finalForm() );
			if (defBonus > 0) dr += Random.NormalIntRange( 0, defBonus );
		}
		return dr;
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		if ((phase == 2 || phase == 4) && enemy == Dungeon.hero) {
			int kb = category.knockbackBonus( finalForm() );
			if (kb > 0) {
				int oppositeAdjacent = enemy.pos + (enemy.pos - pos);
				Ballistica trajectory = new Ballistica( enemy.pos, oppositeAdjacent, Ballistica.MAGIC_BOLT );
				WandOfBlastWave.throwChar( enemy, trajectory, kb, false, false, this );
				//이게 없으면 이동 중인 영웅이 밀려난 뒤에도 멈추지 않고 원래 목적지로 계속 가려 함. DM300 참고
				Dungeon.hero.interrupt();
			}
		}
		return damage;
	}

	private int weaponReachBonus() {
		return category.reachBonus( finalForm() );
	}

	private static WeaponCategory categoryOf( KindOfWeapon w ) {
		if (w instanceof Sword || w instanceof Longsword || w instanceof Shortsword || w instanceof WornShortsword
				|| w instanceof Greatsword || w instanceof RunicBlade || w instanceof EvilSword
				|| w instanceof AssassinsBlade || w instanceof Dagger || w instanceof Dirk) {
			return WeaponCategory.SWORD;
		}
		if (w instanceof Spear || w instanceof Glaive) return WeaponCategory.SPEAR;
		if (w instanceof Whip) return WeaponCategory.WHIP;
		if (w instanceof Scimitar) return WeaponCategory.SCIMITAR;
		if (w instanceof Gauntlet || w instanceof Gloves || w instanceof Sai) return WeaponCategory.GAUNTLET;
		if (w instanceof BattleAxe || w instanceof HandAxe || w instanceof Cudgel
				|| w instanceof Mace || w instanceof WarHammer) {
			return WeaponCategory.AXE;
		}
		if (w instanceof Sickle || w instanceof WarScythe || w instanceof Flail) return WeaponCategory.SICKLE;
		if (w instanceof Katana || w instanceof Quarterstaff || w instanceof Rapier
				|| w instanceof RoundShield || w instanceof Greatshield) {
			return WeaponCategory.GUARD;
		}
		if (w instanceof Crossbow) return WeaponCategory.CROSSBOW;
		if (w instanceof Greataxe) return WeaponCategory.GREATAXE;
		return WeaponCategory.NONE;
	}

	private static String textKeyOf( KindOfWeapon w ) {
		if (w instanceof Sword || w instanceof Longsword || w instanceof Shortsword || w instanceof WornShortsword
				|| w instanceof Greatsword || w instanceof RunicBlade || w instanceof EvilSword
				|| w instanceof AssassinsBlade || w instanceof Dagger || w instanceof Dirk) {
			return "sword";
		}
		if (w instanceof Spear) return "spear";
		if (w instanceof Glaive) return "glaive";
		if (w instanceof Whip) return "whip";
		if (w instanceof Gauntlet) return "gauntlet";
		if (w instanceof Gloves) return "gloves";
		if (w instanceof Sai) return "sai";
		if (w instanceof Scimitar) return "scimitar";
		if (w instanceof BattleAxe) return "battleaxe";
		if (w instanceof HandAxe) return "handaxe";
		if (w instanceof Cudgel) return "cudgel";
		if (w instanceof Mace) return "mace";
		if (w instanceof WarHammer) return "warhammer";
		if (w instanceof Sickle) return "sickle";
		if (w instanceof WarScythe) return "warscythe";
		if (w instanceof Flail) return "flail";
		if (w instanceof Katana) return "katana";
		if (w instanceof Quarterstaff) return "quarterstaff";
		if (w instanceof Rapier) return "rapier";
		if (w instanceof RoundShield) return "roundshield";
		if (w instanceof Greatshield) return "greatshield";
		if (w instanceof Crossbow) return "crossbow";
		if (w instanceof Greataxe) return "greataxe";
		return "none";
	}

	private enum WeaponCategory {
		SWORD, SPEAR, WHIP, SCIMITAR, GAUNTLET, AXE, SICKLE, GUARD, CROSSBOW, GREATAXE, NONE;

		float damageMult( boolean finalForm ) {
			switch (this) {
				case SWORD:
				case GREATAXE:
					return finalForm ? 1.20f : 1.10f;
				case SICKLE:
					return finalForm ? 1.30f : 1.20f;
				default:
					return 1f;
			}
		}

		float accuracyMult( Char owner, Char target, boolean finalForm ) {
			switch (this) {
				case AXE: {
					KindOfWeapon w = Dungeon.hero.belongings.weapon();
					float n = (w != null ? w.accuracyFactor( owner, target ) : 1f) - 1f;
					return 1f + (finalForm ? 2*n : n);
				}
				case SICKLE:
					return finalForm ? 0.70f : 0.80f;
				default:
					return 1f;
			}
		}

		int reachBonus( boolean finalForm ) {
			switch (this) {
				case SPEAR: return finalForm ? 2 : 1;
				case WHIP:  return finalForm ? 3 : 2;
				default:    return 0;
			}
		}

		float speedMult( boolean finalForm ) {
			switch (this) {
				case GAUNTLET: return finalForm ? 2.50f : 2.00f;
				case SCIMITAR: return finalForm ? 1.50f : 1.25f;
				default:       return 1f;
			}
		}

		int defenseBonus( boolean finalForm ) {
			return this == GUARD ? (finalForm ? 10 : 5) : 0;
		}

		int knockbackBonus( boolean finalForm ) {
			return this == CROSSBOW ? (finalForm ? 2 : 1) : 0;
		}
	}

	private int phase = 1;

	private int forgeLevel = 0;
	private int cycleTurn = 0;

	private int phase2ForgeLevel = 0;
	private int reinforce2Cooldown = 0;
	private int reinforce2Progress = 0;
	private static final int REINFORCE2_CYCLE = 8;

	private int phase3ForgeLevel = 0;

	private int phase4Turn = 0;
	private static final int CYCLE4_LENGTH = 5;

	private static final int CYCLE_LENGTH = 8;

	private static final String PHASE = "phase";
	private static final String FORGE_LEVEL = "forge_level";
	private static final String CYCLE_TURN = "cycle_turn";
	private static final String PHASE2_FORGE_LEVEL = "phase2_forge_level";
	private static final String REINFORCE2_COOLDOWN = "reinforce2_cooldown";
	private static final String REINFORCE2_PROGRESS = "reinforce2_progress";
	private static final String PHASE3_FORGE_LEVEL = "phase3_forge_level";
	private static final String PHASE4_TURN = "phase4_turn";
	private static final String CATEGORY = "category";
	private static final String TEXT_KEY = "text_key";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put( PHASE, phase );
		bundle.put( FORGE_LEVEL, forgeLevel );
		bundle.put( CYCLE_TURN, cycleTurn );
		bundle.put( PHASE2_FORGE_LEVEL, phase2ForgeLevel );
		bundle.put( REINFORCE2_COOLDOWN, reinforce2Cooldown );
		bundle.put( REINFORCE2_PROGRESS, reinforce2Progress );
		bundle.put( PHASE3_FORGE_LEVEL, phase3ForgeLevel );
		bundle.put( PHASE4_TURN, phase4Turn );
		bundle.put( CATEGORY, category.name() );
		bundle.put( TEXT_KEY, textKey );
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		phase = bundle.getInt( PHASE );
		forgeLevel = bundle.getInt( FORGE_LEVEL );
		cycleTurn = bundle.getInt( CYCLE_TURN );
		phase2ForgeLevel = bundle.getInt( PHASE2_FORGE_LEVEL );
		reinforce2Cooldown = bundle.getInt( REINFORCE2_COOLDOWN );
		reinforce2Progress = bundle.getInt( REINFORCE2_PROGRESS );
		phase3ForgeLevel = bundle.getInt( PHASE3_FORGE_LEVEL );
		phase4Turn = bundle.getInt( PHASE4_TURN );
		if (bundle.contains( CATEGORY )) category = WeaponCategory.valueOf( bundle.getString( CATEGORY ) );
		if (bundle.contains( TEXT_KEY )) textKey = bundle.getString( TEXT_KEY );

		if (phase != 1) properties.remove(Property.IMMOVABLE);
		if (phase == 3) properties.add(Property.IMMOVABLE);
		if (phase == 3 || phase == 4) BossHealthBar.bleed(true);

		BossHealthBar.assignBoss(this);
	}

	@Override
	public boolean isAlive() {
		return super.isAlive() || (phase != 3 && phase != 4);
	}

	//ForgeAnvil에서 넘어온 피해 표시. 모루가 유효 타깃일 때(아래 isInvulnerable() 참고) 이 보스를 다치게 할 수 있는 유일한 출처.
	//DwarfKing.KingDamager와 같은 방식인데 진짜 공격자도 같이 실어 보냄(ForgeAnvil.damage()가 감쌈).
	//아래 damage()가 영웅이 실제로 때렸는지 알아야 휘두르기 중단을 판정하기 때문.
	//isInvulnerable()은 감싼 클래스만 보고 안쪽은 안 봄
	public static class AnvilDamager {
		public final Object realSrc;
		public AnvilDamager( Object realSrc ) {
			this.realSrc = realSrc;
		}
	}

	//1, 3페이즈는 모루 옆에 서서 모든 타격을 모루가 받게 함. ForgeAnvil.isInvulnerable()이
	//이 검사를 거울처럼 따라가서 둘 중 하나만 항상 유효 타깃이 됨
	public boolean anvilVulnerable() {
		return phase == 1 || phase == 3;
	}

	@Override
	public boolean isInvulnerable( Class effect ) {
		if (effect == AnvilDamager.class) return false;
		return anvilVulnerable() || super.isInvulnerable( effect );
	}

	private static final float DAMAGE_CAP_FRACTION = 0.05f;

	private static final float PHASE1_THRESHOLD = 0.75f;
	private static final float PHASE2_THRESHOLD = 0.50f;
	private static final float PHASE3_THRESHOLD = 0.25f;

	//ForgeAnvil이 같은 값으로 제한한 뒤 자기 표시용 HP(와 떠오르는 피해 숫자)에 적용하게 공개함.
	//안 그러면 아래 공유 HP는 제한됐는데 모루 표시에는 제한 안 된 전체 피해가 뜸
	public int capIncomingDamage( int dmg ) {
		return phase == 4 ? dmg : Math.min( dmg, Math.round( HT * DAMAGE_CAP_FRACTION ) );
	}

	@Override
	public void damage(int dmg, Object src) {
		dmg = capIncomingDamage( dmg );
		super.damage(dmg, src);

		//AnvilDamager가 진짜 공격자를 감쌈. 1, 3페이즈의 모든 타격과 2페이즈 대부분이 이 형태로 들어오므로
		//풀어야 아래 중단 검사가 영웅을 볼 수 있음
		Object realSrc = (src instanceof AnvilDamager) ? ((AnvilDamager) src).realSrc : src;

		if ((phase == 1 || phase == 3) && cycleTurn > CYCLE_LENGTH - 3 && realSrc == Dungeon.hero) {
			cycleTurn = 0;
			GLog.w( Messages.get(this, "reinforce_interrupted") );
		}
		if (phase == 2 && reinforce2Progress > 0 && realSrc == Dungeon.hero) {
			reinforce2Progress = 0;
			reinforce2Cooldown = REINFORCE2_CYCLE;
			GLog.w( Messages.get(this, "reinforce_interrupted") );
		}

		//DwarfKing.damage()와 같이 기준선까지만 깎게 제한함. 큰 한 방이 전환을 통째로 건너뛰면 안 됨
		if (phase == 1) {
			int threshold = Math.round( HT * PHASE1_THRESHOLD );
			if (HP <= threshold) {
				HP = threshold;
				enterPhase2();
			}
		} else if (phase == 2) {
			int threshold = Math.round( HT * PHASE2_THRESHOLD );
			if (HP <= threshold) {
				HP = threshold;
				enterPhase3();
			}
		} else if (phase == 3) {
			int threshold = Math.round( HT * PHASE3_THRESHOLD );
			if (HP <= threshold) {
				HP = threshold;
				enterFinalForm();
			}
		}
	}

	@Override
	protected boolean act() {
		if (phase == 1) {
			return actAtAnvil( false );
		} else if (phase == 2) {
			return act2();
		} else if (phase == 3) {
			return actAtAnvil( true );
		} else if (phase == 4) {
			return act4();
		}
		return super.act();
	}

	private boolean actAtAnvil( boolean phase3 ) {
		cycleTurn++;

		if (cycleTurn == CYCLE_LENGTH/2) {
			ventForgeGas( ForgeBossLevel.anvil );
		}

		if (phase3 && cycleTurn == CYCLE_LENGTH - 2) {
			ForgeBossLevel level = (ForgeBossLevel) Dungeon.level;
			triggerForgeRockfall( this, level.arenaInteriorCells(), false );
			spawnForgeAdd();
		}

		//휘두르기 한 턴 전에 미리 표시함. 구간 자체(아래)는 한 턴 뒤에 열리니까
		//여기 불 들어온 칸이 이번 턴이 아니라 다음 턴에 맞는 칸임
		if (cycleTurn >= CYCLE_LENGTH - 3 && cycleTurn < CYCLE_LENGTH) {
			markKnockbackZone( ForgeBossLevel.anvil, 1 );
		}

		if (cycleTurn > CYCLE_LENGTH - 3) {
			hammerSwing();
		}

		if (cycleTurn >= CYCLE_LENGTH) {
			cycleTurn = 0;
			if (phase3) {
				phase3ForgeLevel = Math.min( phase3ForgeLevel+1, 5 );
				GLog.w( Messages.get(this, "reinforce", totalForgeBonus()) );
				if (phase3ForgeLevel >= 5) enterFinalForm();
			} else {
				forgeLevel = Math.min( forgeLevel+1, 5 );
				GLog.w( Messages.get(this, "reinforce", totalForgeBonus()) );
				if (forgeLevel >= 5) enterPhase2();
			}
		}

		spend(TICK);
		return true;
	}

	private void ventForgeGas( int cell ) {
		GLog.w( Messages.get(this, "gas_vent") );
		Sample.INSTANCE.play( Assets.Sounds.GAS );
		//Blob.seed()는 블롭 데이터만 등록함. 이 코드베이스에서 블롭을 뿌리는 다른 몹은 전부 GameScene.add()로 한 번 더 감쌈.
		//그래야 실제로 붙어서 렌더됨. 이게 없으면 가스가 있어도 안 보임
		GameScene.add( Blob.seed( cell, 150, Inferno.class ) );
	}

	private void markKnockbackZone( int center, int radius ) {
		if (sprite == null || sprite.parent == null) return;
		boolean marked = false;
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dy = -radius; dy <= radius; dy++) {
				if (dx == 0 && dy == 0) continue;
				int cell = center + dx + dy * Dungeon.level.width();
				if (!Dungeon.level.insideMap( cell )) continue;
				if (Dungeon.level.distance( center, cell ) > radius) continue;
				if (!Dungeon.level.passable[cell]) continue;
				sprite.parent.add( new TargetedCell( cell, 0xFF0000, 1f ) );
				marked = true;
			}
		}
		//예고가 뜨면 페이즈와 상관없이 영웅이 예약해 둔 여러 칸 이동을 끊는 게 맞음.
		//안 끊으면 휘두르기 전에 시작한 긴 이동이 경고 구간을 그냥 날려 버림
		if (marked) Dungeon.hero.interrupt();
	}

	private void hammerSwing() {
		int anvilPos = ForgeBossLevel.anvil;
		CellEmitter.get( anvilPos ).burst( Speck.factory( Speck.FORGE ), 6 );
		Sample.INSTANCE.play( Assets.Sounds.EVOKE );
		if (Dungeon.level.adjacent( anvilPos, Dungeon.hero.pos )) {
			GLog.w( Messages.get(this, "shockwave") );
			//궤적은 영웅에서 시작해 모루 반대쪽으로 향해야 함. WandOfBlastWave.throwChar()가 trajectory의 from 칸에서 시작해
			//trajectory.path를 따라 캐릭터를 날리므로, 반대로(모루에서 영웅으로) 만들면 둘이 붙어 있을 때 영웅이 모루 쪽으로 날아감
			int oppositeAdjacent = Dungeon.hero.pos + (Dungeon.hero.pos - anvilPos);
			Ballistica trajectory = new Ballistica( Dungeon.hero.pos, oppositeAdjacent, Ballistica.MAGIC_BOLT );
			WandOfBlastWave.throwChar( Dungeon.hero, trajectory, 20, false, false, this );
			Dungeon.hero.interrupt();
		}
	}

	private boolean act2() {
		if (reinforce2Progress > 0) {
			hammerSwing2();
			reinforce2Progress++;
			if (reinforce2Progress >= 3) {
				reinforce2Progress = 0;
				phase2ForgeLevel = Math.min( phase2ForgeLevel+1, 5 );
				GLog.w( Messages.get(this, "reinforce", totalForgeBonus()) );
				reinforce2Cooldown = REINFORCE2_CYCLE;
				if (phase2ForgeLevel >= 5) enterPhase3();
			}
			spend(TICK);
			return true;
		}

		if (reinforce2Cooldown <= 0) {
			GLog.w( Messages.get(this, "reinforce2_start") );
			ventForgeGas( pos );
			hammerSwing2();
			reinforce2Progress = 1;
			spend(TICK);
			return true;
		}
		reinforce2Cooldown--;

		return super.act();
	}

	private void hammerSwing2() {
		CellEmitter.get( pos ).burst( Speck.factory( Speck.FORGE ), 6 );
		Sample.INSTANCE.play( Assets.Sounds.EVOKE );
	}

	private void enterPhase2() {
		phase = 2;
		properties.remove(Property.IMMOVABLE);
		reinforce2Cooldown = REINFORCE2_CYCLE;
		GLog.n( Messages.get(this, "phase2") );
	}

	private void enterPhase3() {
		phase = 3;
		properties.add(Property.IMMOVABLE);
		BossHealthBar.bleed(true);
		ScrollOfTeleportation.appear( this, ForgeBossLevel.anvilGuardPos );
		GLog.n( Messages.get(this, "phase3") );
	}

	private boolean act4() {
		if (phase4Turn <= 0) {
			hammerSlam();
			phase4Turn = CYCLE4_LENGTH;
			spend(TICK);
			return true;
		}
		if (phase4Turn == 1) {
			//예고 턴에는 추격하지 않고 제자리 유지. 중간에 추격 턴이 끼면 표시한 범위의 중심이
			//실제로 내려치는 위치가 아니라 원래 서 있던 곳이 됨
			markKnockbackZone( pos, 2 + weaponReachBonus() );
			phase4Turn = 0;
			spend(TICK);
			return true;
		}
		phase4Turn--;
		return super.act();
	}

	private void hammerSlam() {
		CellEmitter.get( pos ).burst( Speck.factory( Speck.FORGE ), 8 );
		Sample.INSTANCE.play( Assets.Sounds.EVOKE );

		int reach = 2 + weaponReachBonus();
		if (Dungeon.level.distance( pos, Dungeon.hero.pos ) <= reach) {
			GLog.w( Messages.get(this, "shockwave") );
			int oppositeAdjacent = Dungeon.hero.pos + (Dungeon.hero.pos - pos);
			Ballistica trajectory = new Ballistica( Dungeon.hero.pos, oppositeAdjacent, Ballistica.MAGIC_BOLT );
			WandOfBlastWave.throwChar( Dungeon.hero, trajectory, 3, false, false, this );
			Dungeon.hero.interrupt();
		}

		ForgeBossLevel level = (ForgeBossLevel) Dungeon.level;
		triggerForgeRockfall( this, level.arenaInteriorCells(), true );
	}

	private void spawnForgeAdd() {
		for (int n : PathFinder.NEIGHBOURS8) {
			int cell = pos + n;
			if (Dungeon.level.passable[cell] && Actor.findChar( cell ) == null) {
				ForgeSpawn spawn = new ForgeSpawn();
				spawn.pos = cell;
				spawn.state = spawn.HUNTING;
				spawn.source( this );
				GameScene.add( spawn );
				return;
			}
		}
	}

	private void enterFinalForm() {
		phase = 4;
		phase4Turn = CYCLE4_LENGTH;
		properties.remove(Property.IMMOVABLE);
		GLog.n( Messages.get(this, "anvil_destroyed") );
		((ForgeBossLevel) Dungeon.level).destroyAnvil();
		if (category != WeaponCategory.NONE) {
			GLog.n( Messages.get(this, "curse_transfer") );
			GLog.n( Messages.get(this, textKey + "_b") );
		}
	}

	//Shinobi.ShinobiRockfall과 같은 면역 방식. 대장장이가 항상 이 버프의 시전자이자 대상이라(triggerForgeRockfall 참고)
	//immunities.add()를 못 쓰고, 대신 affectChar()에서 instanceof 예외로 처리함
	private static final float ROCKFALL_CELL_CHANCE = 0.55f;

	public static void triggerForgeRockfall( Char source, List<Integer> candidates, boolean paralyze ) {
		int safeCell;
		do {
			safeCell = Dungeon.hero.pos + PathFinder.NEIGHBOURS8[Random.Int(8)];
		} while (Dungeon.level.solid[safeCell]);

		ArrayList<Integer> cells = new ArrayList<>();
		for (int cell : candidates) {
			if (cell != safeCell && !Dungeon.level.solid[cell] && Random.Float() < ROCKFALL_CELL_CHANCE) {
				cells.add( cell );
			}
		}
		if (cells.isEmpty()) {
			ArrayList<Integer> fallback = new ArrayList<>( candidates );
			fallback.remove( (Integer) safeCell );
			if (!fallback.isEmpty()) cells.add( Random.element( fallback ) );
		}

		for (int cell : cells) {
			if (source.sprite != null && source.sprite.parent != null) {
				source.sprite.parent.add( new TargetedCell( cell, 0xFF0000, 1f ) );
			}
		}
		if (!cells.isEmpty()) Dungeon.hero.interrupt();
		Buff.append( source, ForgeRockfall.class, 1f ).init( cells, paralyze );
	}

	public static class ForgeRockfall extends DelayedRockFall {

		private boolean paralyze;

		public ForgeRockfall init( List<Integer> cells, boolean paralyze ) {
			setRockPositions( cells );
			this.paralyze = paralyze;
			return this;
		}

		@Override
		public void affectChar( Char ch ) {
			if (ch instanceof RoyalBlacksmith || ch instanceof ForgeAnvil || ch instanceof ForgeSpawn) return;
			ch.damage( Random.NormalIntRange( 6, 12 ), this );
			if (paralyze && ch.isAlive()) {
				Buff.prolong( ch, Paralysis.class, 2 );
			}
			if (!ch.isAlive() && ch == Dungeon.hero) {
				Dungeon.fail( RoyalBlacksmith.class );
				GLog.n( Messages.get( RoyalBlacksmith.class, "rockfall_kill" ) );
			}
		}

		private static final String PARALYZE = "paralyze";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put( PARALYZE, paralyze );
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			paralyze = bundle.getBoolean( PARALYZE );
		}
	}

	private String weaponBonusDesc() {
		boolean fin = finalForm();
		switch (category) {
			case SWORD: case GREATAXE:
				return Messages.get( this, fin ? "bonus_damage_final" : "bonus_damage_base",
						Math.round( (category.damageMult( fin )-1) * 100 ) );
			case SICKLE:
				return Messages.get( this, fin ? "bonus_damage_acc_final" : "bonus_damage_acc_base",
						Math.round( (category.damageMult( fin )-1) * 100 ),
						Math.round( (1-category.accuracyMult( this, this, fin )) * 100 ) );
			case SPEAR: case WHIP:
				return Messages.get( this, fin ? "bonus_reach_final" : "bonus_reach_base",
						category.reachBonus( fin ) );
			case GAUNTLET: case SCIMITAR:
				return Messages.get( this, fin ? "bonus_speed_final" : "bonus_speed_base",
						Math.round( (category.speedMult( fin )-1) * 100 ) );
			case AXE:
				return Messages.get( this, fin ? "bonus_accuracy_axe_final" : "bonus_accuracy_axe_base" );
			case GUARD:
				return Messages.get( this, fin ? "bonus_defense_final" : "bonus_defense_base",
						category.defenseBonus( fin ) );
			case CROSSBOW:
				return Messages.get( this, fin ? "bonus_knockback_final" : "bonus_knockback_base",
						category.knockbackBonus( fin ) );
			default:
				return Messages.get( this, "bonus_none" );
		}
	}

	public static class ForgeWeaponIndicator extends Buff {

		@Override
		public boolean act() {
			spend( TICK );
			return true;
		}

		@Override
		public int icon() {
			return BuffIndicator.HOLY_WEAPON;
		}

		@Override
		public String name() {
			RoyalBlacksmith rb = (RoyalBlacksmith) target;
			return Messages.get( this, rb.finalForm() ? "name_final" : "name_base" );
		}

		@Override
		public String desc() {
			RoyalBlacksmith rb = (RoyalBlacksmith) target;
			String noun = rb.category == WeaponCategory.NONE
					? Messages.get( RoyalBlacksmith.class, "none_noun" )
					: Messages.get( RoyalBlacksmith.class, rb.textKey + "_noun" );
			return Messages.get( this, "desc", noun, rb.weaponBonusDesc() );
		}
	}

	public static class ForgeLevelIndicator extends Buff {

		@Override
		public boolean act() {
			spend( TICK );
			return true;
		}

		@Override
		public int icon() {
			return BuffIndicator.UPGRADE;
		}

		@Override
		public String iconTextDisplay() {
			return Integer.toString( ((RoyalBlacksmith) target).totalForgeBonus() );
		}

		@Override
		public String name() {
			return Messages.get( this, "name" );
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", ((RoyalBlacksmith) target).totalForgeBonus() );
		}
	}

	@Override
	public void notice() {
		super.notice();
		if (!BossHealthBar.isAssigned()) {
			BossHealthBar.assignBoss(this);
			//이 시점에 무기는 이미 잠겨 있어서(KindOfWeapon.doEquip()) 여기서 분류하면 전투 내내 확정
			KindOfWeapon weapon = Dungeon.hero.belongings.weapon();
			category = categoryOf( weapon );
			textKey = textKeyOf( weapon );
			yell(Messages.get(this, "welcome"));
			String catA = Messages.get( this, textKey + "_a" );
			GLog.w( Messages.get(this, "copies", catA) );
			Buff.affect( this, ForgeLevelIndicator.class );
			Buff.affect( this, ForgeWeaponIndicator.class );
			if (category == WeaponCategory.NONE) {
				enterPhase2();
			}
			for (Char ch : Actor.chars()){
				if (ch instanceof DriedRose.GhostHero){
					((DriedRose.GhostHero) ch).sayBoss();
				}
			}
		}
	}

	@Override
	public void die(Object cause) {

		GameScene.bossSlain();

		super.die( cause );

		Bestiary.skipCountingEncounters = true;
		for (Mob m : new ArrayList<>( Dungeon.level.mobs )) {
			if (m instanceof ForgeSpawn) m.die( null );
		}
		Bestiary.skipCountingEncounters = false;

		if (Arrays.asList( Dungeon.hero.heroClass.subClasses() ).contains( HeroSubClass.EXECUTIONER )
				&& (Dungeon.hero.mastery == null || Dungeon.hero.mastery == HeroMastery.NONE)) {
			if (Dungeon.hero.subClass == HeroSubClass.EXECUTIONER || Dungeon.hero.subClass == HeroSubClass.ERODED) {
				Crown crown = Dungeon.hero.subClass == HeroSubClass.EXECUTIONER ? new ExecutionersCrown() : new ErodedCrown();
				crown.resolvedMastery = Dungeon.twentiethBoss.mastery( crown.masteries() );
				Dungeon.level.drop(crown, pos).sprite.drop();
			} else {
				NeutralCrown neutral = new NeutralCrown();
				neutral.element = Dungeon.twentiethBoss;
				Dungeon.level.drop(neutral, pos).sprite.drop();
			}
		}

		Badges.validateBossSlain();
		if (Statistics.qualifiedForBossChallengeBadge){
			Badges.validateBossChallengeCompleted();
		}
		Statistics.bossScores[3] += 4000;

		Dungeon.level.unseal();
	}
}
