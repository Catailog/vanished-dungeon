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

package dev.catailog.vanisheddungeon.actors.hero;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.actors.blobs.SmokeScreen;
import dev.catailog.vanisheddungeon.actors.blobs.VeilSmoke;
import dev.catailog.vanisheddungeon.actors.buffs.Blindness;
import dev.catailog.vanisheddungeon.actors.mobs.Brute;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Invisibility;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.effects.FloatingText;
import dev.catailog.vanisheddungeon.effects.MawBite;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.KindOfWeapon;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfMirrorImage;
import dev.catailog.vanisheddungeon.items.weapon.missiles.MissileWeapon;
import dev.catailog.vanisheddungeon.mechanics.Ballistica;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.RegularLevel;
import dev.catailog.vanisheddungeon.levels.rooms.Room;
import dev.catailog.vanisheddungeon.levels.rooms.secret.SecretRoom;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import com.watabou.utils.BArray;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public final class RogueTalents {

	private RogueTalents(){}

	private static int points( Talent talent ){
		return Dungeon.hero == null ? 0 : Dungeon.hero.pointsInTalent( talent );
	}

	private static int points( Char ch, Talent talent ){
		return ch instanceof Hero ? ((Hero) ch).pointsInTalent( talent ) : 0;
	}

	//ROGUES_FORESIGHT: 이 층에 도착했을 때 영웅이 비밀 방이 있음을 감지하는지. 확률 75%/100%.
	//레벨 시드로 정해서 같은 레벨이면 같은 결과가 나오고, 출력 패턴이 생기지 않게 시드를 조금 어긋나게 함
	public static boolean noticesSecret( Hero hero, Level level ){
		if (!hero.hasTalent( Talent.ROGUES_FORESIGHT ) || !(level instanceof RegularLevel) || Dungeon.branch != 0) return false;

		int reqSecrets = level.feeling == Level.Feeling.SECRETS ? 2 : 1;
		for (Room r : ((RegularLevel) level).rooms()){
			if (r instanceof SecretRoom) reqSecrets--;
		}

		Random.pushGenerator( Dungeon.seedCurDepth() + 1 );
		boolean notices = reqSecrets <= 0 && Random.Int( 4 ) < 2 + hero.pointsInTalent( Talent.ROGUES_FORESIGHT );
		Random.popGenerator();
		return notices;
	}

	public static final float CLOAK_TURNS_PER_CHARGE = 4f;

	private static final float[] LONG_DARKNESS_TURNS = {1f, 1.5f, 2f};

	public static float cloakTurnsPerCharge( Char ch ){
		int rank = points( ch, Talent.LONG_DARKNESS );
		return CLOAK_TURNS_PER_CHARGE + (rank == 0 ? 0f : LONG_DARKNESS_TURNS[rank - 1]);
	}

	private static final float[] HUNTING_DARKNESS_SLOWING = {0.2f, 0.3f, 0.4f, 0.5f};
	private static final float[] INTO_SHADOW_SLOWING = {0.25f, 0.5f, 0.75f, 1f};

	public static float cloakDrainRate( Char ch ){
		float rate = 1f;
		if (!(ch instanceof Hero)) return rate;
		Hero hero = (Hero) ch;

		rate *= 1f - huntingDarknessSlowing( hero );
		rate *= 1f - intoShadowSlowing( hero );
		return rate;
	}

	public static float huntingDarknessSlowing( Hero hero ){
		int rank = hero.pointsInTalent( Talent.HUNTING_DARKNESS );
		return rank > 0 && hero.buff( Talent.HuntingDarknessTracker.class ) != null ? HUNTING_DARKNESS_SLOWING[rank - 1] : 0f;
	}

	public static float intoShadowSlowing( Hero hero ){
		int rank = hero.pointsInTalent( Talent.INTO_SHADOW );
		return rank > 0 && enemyNextTo( hero ) ? INTO_SHADOW_SLOWING[rank - 1] : 0f;
	}

	public static boolean enemyNextTo( Char ch ){
		if (ch.pos < 0 || Dungeon.level == null) return false;
		for (int offset : PathFinder.NEIGHBOURS8){
			Char other = Actor.findChar( ch.pos + offset );
			if (other != null && other.isAlive() && other.alignment == Char.Alignment.ENEMY) return true;
		}
		return false;
	}

	public static float speedFactor( Hero hero ){
		return (1f + darkSprintBonus( hero )) * (1f + domainOfNightBonus( hero ));
	}

	public static float darkSprintBonus( Hero hero ){
		return hero.invisible > 0 ? 0.25f * hero.pointsInTalent( Talent.DARK_SPRINT ) : 0f;
	}

	public static float domainOfNightBonus( Hero hero ){
		return inSmoke( hero ) ? 0.25f * hero.pointsInTalent( Talent.DOMAIN_OF_NIGHT ) : 0f;
	}

	public static int nightSightRange( Hero hero ){
		int rank = hero.pointsInTalent( Talent.NIGHT_SIGHT );
		return rank > 0 && hero.invisible > 0 ? 1 + 2 * rank : 0;
	}

	private static final int[] BLINDING_DARK_TURNS = {2, 3, 4};

	private static final int[] CHAIN_AMBUSH_TURNS = {2, 3, 4};
	private static final int[] BLOODIED_HANDS_HEAL = {1, 3, 5};
	private static final int[] TARGET_MARK_TURNS = {5, 7, 9};
	private static final float[] TARGET_MARK_BONUS = {0.15f, 0.25f, 0.35f};

	public static float targetMarkBonus( Hero hero ){
		int rank = hero.pointsInTalent( Talent.TARGET_MARK );
		return rank == 0 ? 0f : TARGET_MARK_BONUS[rank - 1];
	}

	public static boolean chainAmbushActive( Char ch ){
		return ch instanceof Hero && ch.buff( Talent.ChainAmbushTracker.class ) != null;
	}

	public static boolean isRogueThrown( Item item ){
		return item instanceof MissileWeapon && ((MissileWeapon) item).isRogueProficient();
	}

	public static void damageBonus( Hero hero, Char enemy, boolean ambush, TalentDamage bonus ){
		Item weapon = hero.belongings.attackingWeapon();
		boolean thrown = weapon instanceof MissileWeapon;
		boolean rogueThrown = isRogueThrown( weapon );

		if (ambush){
			bonus.add( 0.1f * hero.pointsInTalent( Talent.SHARPENED_AMBUSH ) );
			if (rogueThrown){
				bonus.add( 0.1f * hero.pointsInTalent( Talent.VITAL_THROW ) );
			}
		}
		if (!thrown && enemy.buff( Talent.TargetMark.class ) != null){
			bonus.add( targetMarkBonus( hero ) );
		}
	}

	public static int onAttackProc( Hero hero, Char enemy, int dmg ){
		if (!enemy.isFoe()) return dmg;

		int blinding = hero.pointsInTalent( Talent.BLINDING_DARK );
		if (blinding > 0 && hero.invisible > 0){
			Buff.prolong( enemy, Blindness.class, BLINDING_DARK_TURNS[blinding - 1] );
		}

		if (isRogueThrown( hero.belongings.attackingWeapon() )){
			int mark = hero.pointsInTalent( Talent.TARGET_MARK );
			if (mark > 0){
				Buff.prolong( enemy, Talent.TargetMark.class, TARGET_MARK_TURNS[mark - 1] );
			}
		}
		return dmg;
	}

	public static void onEnemyKilled( Hero hero, Mob mob ){
		if (!hero.surpriseAttackHit || mob.alignment != Char.Alignment.ENEMY) return;

		int chain = hero.pointsInTalent( Talent.CHAIN_AMBUSH );
		if (chain > 0){
			Talent.ChainAmbushTracker tracker = Buff.prolong( hero, Talent.ChainAmbushTracker.class, CHAIN_AMBUSH_TURNS[chain - 1] );
			tracker.fresh = true;
			TalentAnnounce.show( hero, Talent.CHAIN_AMBUSH );
		}

		int bloodied = hero.pointsInTalent( Talent.BLOODIED_HANDS );
		if (bloodied > 0 && hero.HP < hero.HT){
			int heal = Math.min( BLOODIED_HANDS_HEAL[bloodied - 1], hero.HT - hero.HP );
			hero.HP += heal;
			hero.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( heal ), FloatingText.HEALING );
		}
	}

	private static final float[] PERFECT_CONCEALMENT_COOLDOWN = {125f, 100f, 75f, 50f};
	private static final float[] LEFT_BEHIND_COOLDOWN = {225f, 200f, 175f, 150f};

	public static float perfectConcealmentCooldown( Hero hero ){
		return PERFECT_CONCEALMENT_COOLDOWN[Math.max( hero.pointsInTalent( Talent.PERFECT_CONCEALMENT ), 1 ) - 1];
	}

	public static float leftBehindCooldown( Hero hero ){
		return LEFT_BEHIND_COOLDOWN[Math.max( hero.pointsInTalent( Talent.LEFT_BEHIND ), 1 ) - 1];
	}

	public static boolean keepsInvisibility( Hero hero, Char target, boolean melee ){
		if (hero.invisible <= 0) return false;

		if (melee && target != null && !target.isAlive() && hero.hasTalent( Talent.HUNTING_DARKNESS )){
			Buff.affect( hero, Talent.HuntingDarknessTracker.class );
			TalentAnnounce.show( hero, Talent.HUNTING_DARKNESS );
			return true;
		}

		int rank = hero.pointsInTalent( Talent.PERFECT_CONCEALMENT );
		if (rank > 0 && hero.buff( Talent.PerfectConcealmentCooldown.class ) == null){
			Buff.affect( hero, Talent.PerfectConcealmentCooldown.class, PERFECT_CONCEALMENT_COOLDOWN[rank - 1] );
			TalentAnnounce.show( hero, Talent.PERFECT_CONCEALMENT );
			return true;
		}
		return false;
	}

	private static final int[] SMOKE_VEIL_TURNS = {2, 3, 3, 4};
	private static final float[] SMOKE_VEIL_COOLDOWN = {40f, 35f, 30f, 25f};

	public static float smokeVeilCooldown( Hero hero ){
		return SMOKE_VEIL_COOLDOWN[Math.max( hero.pointsInTalent( Talent.SMOKE_VEIL ), 1 ) - 1];
	}

	public static boolean inSmoke( Char ch ){
		if (ch.pos < 0 || Dungeon.level == null) return false;
		for (Blob blob : Dungeon.level.blobs.values()){
			if (blob instanceof SmokeScreen && blob.volume > 0 && blob.cur != null && blob.cur[ch.pos] > 0) return true;
		}
		return false;
	}

	//투명해지는 버프가 하나 붙을 때마다 불림
	public static void onInvisible( Char ch ){
		if (ch.restoringBuffs()) return;
		if (ch instanceof Hero && ((Hero) ch).hasTalent( Talent.PROTECTIVE_SHADOWS )){
			Buff.affect( ch, Talent.ProtectiveShadowsTracker.class );
		}
		if (ch.invisible == 1) onInvisibleStart( ch );
	}

	private static void onInvisibleStart( Char ch ){
		if (!(ch instanceof Hero) || ch.sprite == null || Dungeon.level == null) return;
		Hero hero = (Hero) ch;

		int veil = hero.pointsInTalent( Talent.SMOKE_VEIL );
		if (veil > 0 && hero.buff( Talent.SmokeVeilCooldown.class ) == null){
			Buff.affect( hero, Talent.SmokeVeilCooldown.class, SMOKE_VEIL_COOLDOWN[veil - 1] );
			int radius = veil >= 3 ? 2 : 1;
			int width = Dungeon.level.width();
			for (int dy = -radius; dy <= radius; dy++){
				for (int dx = -radius; dx <= radius; dx++){
					int cell = hero.pos + dx + dy * width;
					if (Dungeon.level.insideMap( cell ) && !Dungeon.level.solid[cell]
							&& Math.abs( cell % width - hero.pos % width ) <= radius){
						GameScene.add( Blob.seed( cell, SMOKE_VEIL_TURNS[veil - 1], VeilSmoke.class ) );
					}
				}
			}
		}

		Talent.ReachingBladeTracker reaching = hero.buff( Talent.ReachingBladeTracker.class );
		if (reaching != null){
			reaching.turns = 0;
			reaching.skipTick = true;
		}

		int left = hero.pointsInTalent( Talent.LEFT_BEHIND );
		if (left > 0 && hero.buff( Talent.LeftBehindCooldown.class ) == null){
			if (ScrollOfMirrorImage.spawnImages( hero, ScrollOfMirrorImage.NIMAGES ) > 0){
				Buff.affect( hero, Talent.LeftBehindCooldown.class, LEFT_BEHIND_COOLDOWN[left - 1] );
			}
		}

		Dungeon.observe();
	}

	public static void onInvisibleEnd( Char ch ){
		if (!(ch instanceof Hero) || ch.sprite == null || Dungeon.level == null) return;

		Buff tracker = ch.buff( Talent.HuntingDarknessTracker.class );
		if (tracker != null) tracker.detach();

		Dungeon.observe();
	}

	public static int catchBreathInterval( Hero hero ){
		int rank = hero.pointsInTalent( Talent.CATCH_BREATH );
		return rank == 0 ? 0 : 5 - rank;
	}

	public static boolean veiledStep( Hero hero ){
		return Random.Float() < veiledStepChance( hero );
	}

	public static float veiledStepChance( Hero hero ){
		return inSmoke( hero ) ? 0.25f * hero.pointsInTalent( Talent.VEILED_STEP ) : 0f;
	}

	public static int ambushArmor( Hero hero, int armor ){
		int rank = hero.pointsInTalent( Talent.PIERCING_THRUST );
		return rank == 0 ? armor : Math.round( armor * (1f - 0.25f * rank) );
	}

	private static final float[] EXECUTION_STAB_SHARE = {0.02f, 0.05f, 0.08f, 0.10f};

	public static boolean canExecute( Hero hero, Char enemy ){
		int rank = hero.pointsInTalent( Talent.EXECUTION_STAB );
		return rank > 0 && enemy.isAlive() && enemy.isFoe()
				&& !Char.isBoss( enemy )
				&& !enemy.isInvulnerable( hero.getClass() )
				&& enemy.HP <= enemy.HT * EXECUTION_STAB_SHARE[rank - 1];
	}

	public static void executeAmbushed( Hero hero, Char enemy ){
		if (!canExecute( hero, enemy )) return;

		MawBite.bite( enemy );
		enemy.HP = 0;
		if (enemy.buff( Brute.BruteRage.class ) != null){
			enemy.buff( Brute.BruteRage.class ).detach();
		}
		if (!enemy.isAlive()){
			enemy.die( hero );
		} else {
			//피해 시 발동해야 하는 효과가 제대로 터지게 함
			enemy.damage( -1, hero );
		}
		TalentAnnounce.show( hero, Talent.EXECUTION_STAB );
	}

	private static final int[] HIDDEN_BLADE_TURNS = {2, 3, 4, 5};
	private static final float[] HIDDEN_BLADE_COOLDOWN = {150f, 130f, 110f, 90f};
	private static final int[] REACHING_BLADE_DELAY = {3, 2, 1, 0};

	public static float hiddenBladeCooldown( Hero hero ){
		return HIDDEN_BLADE_COOLDOWN[Math.max( hero.pointsInTalent( Talent.HIDDEN_BLADE ), 1 ) - 1];
	}

	public static int reachingBladeTurnsLeft( Hero hero ){
		int rank = hero.pointsInTalent( Talent.REACHING_BLADE );
		if (rank == 0) return 0;
		Talent.ReachingBladeTracker tracker = hero.buff( Talent.ReachingBladeTracker.class );
		return Math.max( REACHING_BLADE_DELAY[rank - 1] - (tracker == null ? 0 : tracker.turns), 0 );
	}

	public static void afterAttack( Hero hero ){
		boolean ambush = hero.surpriseAttackHit;
		hero.surpriseAttackHit = false;

		Talent.ChainAmbushTracker chain = hero.buff( Talent.ChainAmbushTracker.class );
		if (chain != null){
			if (chain.fresh) chain.fresh = false;
			else             chain.detach();
		}

		int blade = hero.pointsInTalent( Talent.HIDDEN_BLADE );
		if (ambush && blade > 0 && hero.buff( Talent.HiddenBladeCooldown.class ) == null){
			Buff.affect( hero, Talent.HiddenBladeCooldown.class, HIDDEN_BLADE_COOLDOWN[blade - 1] );
			Buff.prolong( hero, Invisibility.class, HIDDEN_BLADE_TURNS[blade - 1] );
		}
	}

	public static boolean reachingBladeActive( Hero hero ){
		int rank = hero.pointsInTalent( Talent.REACHING_BLADE );
		if (rank == 0 || hero.invisible <= 0) return false;
		Talent.ReachingBladeTracker tracker = hero.buff( Talent.ReachingBladeTracker.class );
		return REACHING_BLADE_DELAY[rank - 1] == 0 || (tracker != null && tracker.turns >= REACHING_BLADE_DELAY[rank - 1]);
	}

	public static boolean canReachWhileInvisible( Hero hero, Char enemy ){
		if (!reachingBladeActive( hero )) return false;

		KindOfWeapon weapon = hero.belongings.attackingWeapon();
		int reach = (weapon != null ? weapon.reachFactor( hero ) : 1) + 1;
		if (Dungeon.level.distance( hero.pos, enemy.pos ) > reach) return false;

		boolean[] passable = BArray.not( Dungeon.level.solid, null );
		for (Char ch : Actor.chars()){
			if (ch != hero) passable[ch.pos] = false;
		}
		PathFinder.buildDistanceMap( enemy.pos, passable, reach );
		return PathFinder.distance[hero.pos] <= reach;
	}

	private static boolean galeThrow( Hero hero, Item item ){
		return hero != null && hero.mastery == HeroMastery.GALE && isRogueThrown( item );
	}

	public static boolean twinThrow( Hero hero, Item item ){
		return galeThrow( hero, item ) && Random.Float() < 0.05f * hero.pointsInTalent( Talent.TWIN_THROW );
	}

	public static boolean rapidThrow( Hero hero, Item item ){
		if (!galeThrow( hero, item ) || Random.Float() >= 0.05f * hero.pointsInTalent( Talent.RAPID_THROW )) return false;
		TalentAnnounce.show( hero, Talent.RAPID_THROW );
		return true;
	}

	private static final float[] RETURN_THROW_CHANCE = {0.2f, 0.35f, 0.5f, 0.65f};

	public static boolean returnThrow( Hero hero, Item item ){
		int rank = hero == null ? 0 : hero.pointsInTalent( Talent.RETURN_THROW );
		return rank > 0 && galeThrow( hero, item ) && Random.Float() < RETURN_THROW_CHANCE[rank - 1];
	}

	public static Char ricochetTarget( Hero hero, Item item, Char killed ){
		int rank = hero == null ? 0 : hero.pointsInTalent( Talent.CAROM );
		if (rank == 0 || !galeThrow( hero, item ) || Random.Float() >= 0.05f * rank) return null;

		Char nearest = null;
		int best = Integer.MAX_VALUE;
		for (Mob mob : Dungeon.level.mobs){
			if (mob == killed || !mob.isAlive() || mob.alignment != Char.Alignment.ENEMY) continue;
			int distance = Dungeon.level.distance( killed.pos, mob.pos );
			if (distance < best
					&& new Ballistica( killed.pos, mob.pos, Ballistica.PROJECTILE ).collisionPos == mob.pos){
				best = distance;
				nearest = mob;
			}
		}
		return nearest;
	}
}
