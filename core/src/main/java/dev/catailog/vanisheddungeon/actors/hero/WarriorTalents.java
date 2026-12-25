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

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Bleeding;
import dev.catailog.vanisheddungeon.actors.buffs.Blindness;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Hunger;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.FloatingText;
import dev.catailog.vanisheddungeon.effects.particles.BlastParticle;
import dev.catailog.vanisheddungeon.items.BrokenSeal;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.armor.Armor;
import dev.catailog.vanisheddungeon.items.weapon.Weapon;
import dev.catailog.vanisheddungeon.items.weapon.melee.MeleeWeapon;
import dev.catailog.vanisheddungeon.items.weapon.missiles.MissileWeapon;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;

public final class WarriorTalents {

	private WarriorTalents(){}

	private static Hero hero(){
		return Dungeon.hero;
	}

	private static int points( Talent talent ){
		return Dungeon.hero == null ? 0 : Dungeon.hero.pointsInTalent( talent );
	}

	public static void onItemThrownAt( Hero hero, Item item, Char enemy ){
		if (hero.hasTalent( Talent.IMPROVISED_PROJECTILES )
				&& !(item instanceof MissileWeapon)
				&& hero.buff( Talent.ImprovisedProjectileCooldown.class ) == null
				&& enemy != null && enemy.alignment != hero.alignment){
			Sample.INSTANCE.play( Assets.Sounds.HIT );
			Buff.affect( enemy, Blindness.class, 1f + hero.pointsInTalent( Talent.IMPROVISED_PROJECTILES ) );
			Buff.affect( hero, Talent.ImprovisedProjectileCooldown.class, 50f );
		}
	}

	public static int provokedAngerBonus( Hero hero ){
		return 1 + 2 * hero.pointsInTalent( Talent.PROVOKED_ANGER );
	}

	public static int strReqReduction( Item gear ){
		int rank = points( Talent.GEAR_ADAPTATION );
		if (rank == 0) return 0;

		boolean isWeapon = gear instanceof Weapon;
		if (!isWeapon && rank < 2) return 0;

		int reduction = 1;
		if (rank >= 3 && isEquipped( gear ) && asksForMore( gear )){
			reduction++;
		}
		return reduction;
	}

	private static boolean isEquipped( Item gear ){
		return hero().belongings.weapon() == gear || hero().belongings.armor() == gear;
	}

	private static boolean asksForMore( Item gear ){
		Item other = gear instanceof Weapon ? hero().belongings.armor() : hero().belongings.weapon();
		if (other == null) return true;
		int own = baseStrReq( gear ), theirs = baseStrReq( other );
		return gear instanceof Weapon ? own >= theirs : own > theirs;
	}

	private static int baseStrReq( Item gear ){
		return gear instanceof Weapon ? ((Weapon) gear).STRReq( gear.level() ) : ((Armor) gear).STRReq( gear.level() );
	}

	public static float overflowingStrengthFactor( Char owner ){
		if (!(owner instanceof Hero)) return 1f;
		return 1f + 0.25f * ((Hero) owner).pointsInTalent( Talent.OVERFLOWING_STRENGTH );
	}

	private static int balancedArmamentBonus( int ownLevel, int otherLevel ){
		int rank = points( Talent.BALANCED_ARMAMENT );
		if (rank == 0 || otherLevel <= ownLevel) return 0;
		return Math.min( rank, Math.round( (otherLevel - ownLevel) * 0.25f * rank ) );
	}

	private static final int[] WEAPON_FORGING_LEVELS = {0, 1, 1, 2};

	public static int weaponLevelBonus( MeleeWeapon weapon ){
		Hero hero = hero();
		if (hero == null || hero.belongings.weapon() != weapon) return 0;

		int forging = points( Talent.WEAPON_FORGING );
		int bonus = forging == 0 ? 0 : WEAPON_FORGING_LEVELS[forging - 1];
		if (hero.belongings.armor() != null){
			bonus += balancedArmamentBonus( weapon.level(), hero.belongings.armor().level() );
		}
		return bonus;
	}

	public static int armorLevelBonus( Armor armor ){
		Hero hero = hero();
		if (hero == null || hero.belongings.armor() != armor || hero.belongings.weapon() == null) return 0;
		return balancedArmamentBonus( armor.level(), hero.belongings.weapon().level() );
	}

	public static float gearResonanceFactor( Char ch ){
		if (!(ch instanceof Hero)) return 1f;
		Hero hero = (Hero) ch;
		int rank = hero.pointsInTalent( Talent.GEAR_RESONANCE );
		if (rank == 0) return 1f;

		Weapon.Enchantment enchantment = hero.belongings.weapon() instanceof Weapon ? ((Weapon) hero.belongings.weapon()).enchantment : null;
		Armor.Glyph glyph = hero.belongings.armor() != null ? hero.belongings.armor().glyph : null;
		if (enchantment != null && !enchantment.curse() && glyph != null && !glyph.curse()){
			return 1f + 0.05f * (rank + 1);
		}
		return 1f;
	}

	public static int weaponApexBonus( MeleeWeapon weapon, int min, int max ){
		Hero hero = hero();
		int rank = points( Talent.WEAPON_APEX );
		if (rank == 0 || !weapon.isEquipped( hero )) return 0;
		return Math.round( (max - min) * (0.10f + 0.05f * rank) );
	}

	public static int echoEnchantment( Weapon weapon, Char attacker, Char defender, int damage ){
		Weapon.Enchantment enchantment = weapon.enchantment;
		if (!(attacker instanceof Hero) || enchantment == null || !enchantment.justProcced || enchantment.curse()
				|| !defender.isAlive() || !weapon.isEquipped( (Hero) attacker )
				//석궁으로 쏜 다트는 석궁의 마법 부여를 발동시키지만 근접 공격이 아니다
				|| !(((Hero) attacker).belongings.attackingWeapon() instanceof MeleeWeapon)){
			return damage;
		}

		int rank = ((Hero) attacker).pointsInTalent( Talent.ENCHANTMENT_ECHO );
		if (rank == 0 || Random.Float() >= 0.1f * rank) return damage;

		return enchantment.echo( weapon, attacker, defender, damage );
	}

	public static void announceEnchantmentEcho( Char attacker ){
		TalentAnnounce.show( attacker, Talent.ENCHANTMENT_ECHO );
	}

	public static void onMeleeHit( Hero hero, Char target, int damage ){
		int rank = hero.pointsInTalent( Talent.PIERCING_STRIKE );
		if (rank == 0 || !(hero.belongings.attackingWeapon() instanceof MeleeWeapon)) return;

		int splash = Math.round( damage * 0.1f * rank );
		if (splash <= 0) return;

		for (int offset : PathFinder.NEIGHBOURS8){
			Char ch = Actor.findChar( target.pos + offset );
			if (ch != null && ch != hero && ch.isAlive() && ch.alignment == Char.Alignment.ENEMY){
				ch.damage( splash, hero );
			}
		}
	}

	public static int armorApexBonus( Armor armor, int min, int max ){
		int rank = points( Talent.ARMOR_APEX );
		if (rank == 0 || !armor.isEquipped( hero() )) return 0;
		return Math.round( (max - min) * 0.05f * rank );
	}

	public static float lastBulwarkCooldown( int rank ){
		switch (rank){
			case 1:  return 500f;
			case 2: case 3: return 450f;
			default: return 400f;
		}
	}

	public static int lastBulwarkShield( int rank ){
		return rank <= 2 ? 10 : 20;
	}

	public static int lastBulwarkDamage( Hero hero, int damage, Object src ){
		if (!(src instanceof Hunger)
				&& hero.hasTalent( Talent.LAST_BULWARK )
				&& hero.belongings.armor() != null
				&& hero.buff( Talent.LastBulwarkCooldown.class ) == null
				&& damage >= hero.healthWithShields()){
			return hero.healthWithShields() - 1;
		}
		return damage;
	}

	public static void onLastBulwark( Hero hero ){
		int rank = hero.pointsInTalent( Talent.LAST_BULWARK );
		Buff.affect( hero, Talent.LastBulwarkCooldown.class, lastBulwarkCooldown( rank ) );
		int shield = lastBulwarkShield( rank );
		Buff.affect( hero, Talent.LastBulwarkBarrier.class ).incShield( shield );
		TalentAnnounce.show( hero, Talent.LAST_BULWARK );
		hero.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( shield ), FloatingText.SHIELDING );
	}

	public static void onArmorBlocked( Hero hero, Char attacker, int blocked ){
		int rank = hero.pointsInTalent( Talent.RETALIATING_PLATING );
		if (rank == 0 || hero.belongings.armor() == null || blocked <= 0 || !attacker.isAlive() || !Dungeon.level.adjacent( hero.pos, attacker.pos )) return;

		int returned = Math.round( blocked * 0.025f * rank );
		if (returned > 0){
			strikeBack( hero, attacker, returned );
		}
	}

	private static final int[] IRON_STANDOFF_PER_ENEMY = {1, 1, 2, 2};
	private static final int[] IRON_STANDOFF_CAP = {4, 6, 8, 10};

	public static int ironStandoffArmor( Hero hero ){
		int rank = hero.pointsInTalent( Talent.IRON_STANDOFF );
		if (rank == 0 || hero.belongings.armor() == null || hero.pos < 0 || Dungeon.level == null) return 0;

		int adjacent = 0;
		for (int offset : PathFinder.NEIGHBOURS8){
			Char ch = Actor.findChar( hero.pos + offset );
			if (ch != null && ch.isAlive() && ch.isFoe()) adjacent++;
		}
		return Math.min( adjacent * IRON_STANDOFF_PER_ENEMY[rank - 1], IRON_STANDOFF_CAP[rank - 1] );
	}

	public static int sealCooldownStart( Char ch ){
		int start = BrokenSeal.WarriorShield.COOLDOWN_BASE;
		if (ch instanceof Hero){
			start -= 10 * ((Hero) ch).pointsInTalent( Talent.SEAL_CYCLE );
		}
		return start;
	}

	public static int sealGrowthCap( Hero hero ){
		return 5 * hero.pointsInTalent( Talent.SEAL_GROWTH );
	}

	public static float sealShieldBonus( Hero hero, int armorLevel ){
		float bonus = 0;

		if (hero.hasTalent( Talent.SEAL_GROWTH ) && hero.buff( Talent.SealGrowthStacks.class ) != null){
			bonus += hero.buff( Talent.SealGrowthStacks.class ).appliedBonus();
		}

		bonus += sealIntegrationBonus( hero, armorLevel );
		return bonus;
	}

	public static float sealIntegrationBonus( Hero hero, int armorLevel ){
		return hero.pointsInTalent( Talent.SEAL_INTEGRATION ) * 0.25f * armorLevel;
	}

	public static float barrierResonanceBonus( Hero hero ){
		int rank = hero.pointsInTalent( Talent.BARRIER_RESONANCE );
		if (rank == 0) return 0f;
		return Math.min( 4 * (rank + 1), hero.shielding() / 2 ) / 100f;
	}

	public static void damageBonus( Hero hero, TalentDamage bonus ){
		bonus.add( barrierResonanceBonus( hero ) );
	}

	public static int sealsBlessingArmor( Hero hero ){
		return hero.buff( Talent.SealsBlessingBuff.class ) != null ? hero.pointsInTalent( Talent.SEALS_BLESSING ) : 0;
	}

	public static float shieldDecayScale( Char target, int shielding ){
		if (!(target instanceof Hero) || shielding <= 0) return 1f;
		int rank = ((Hero) target).pointsInTalent( Talent.UNBREAKABLE_BARRIER );
		if (rank == 0) return 1f;

		int protectedShield = Math.min( shielding, 5 * rank );
		return 1f - 0.25f * rank * protectedShield / shielding;
	}

	private static final float[] DAMAGE_CAP_SHARE = {0.5f, 0.4f, 0.33f, 0.25f};

	public static int damageCapLimit( Hero hero ){
		int rank = hero.pointsInTalent( Talent.DAMAGE_CAP );
		if (rank == 0 || hero.shielding() <= 0) return 0;
		return Math.max( 1, Math.round( hero.HT * DAMAGE_CAP_SHARE[rank - 1] ) );
	}

	public static int capDamage( Hero hero, int damage ){
		int limit = damageCapLimit( hero );
		if (limit == 0 || damage <= limit) return damage;
		TalentAnnounce.show( hero, Talent.DAMAGE_CAP );
		return limit;
	}

	public static float purifyingSealSpeed( Char target ){
		if (!(target instanceof Hero)) return 1f;
		int rank = ((Hero) target).pointsInTalent( Talent.PURIFYING_SEAL );
		BrokenSeal.WarriorShield seal = target.buff( BrokenSeal.WarriorShield.class );
		if (rank == 0 || seal == null || seal.shielding() <= 0) return 1f;
		return 1f + 0.25f * rank;
	}

	public static void purifyDebuffs( Hero hero ){
		float extra = purifyingSealSpeed( hero ) - 1f;
		if (extra <= 0f) return;
		for (Buff buff : new ArrayList<>( hero.buffs() )){
			if (buff.type == Buff.buffType.NEGATIVE) buff.hasten( extra * Actor.TICK );
		}
	}

	private static ArrayList<Char> adjacentEnemies( Hero hero ){
		ArrayList<Char> enemies = new ArrayList<>();
		for (int offset : PathFinder.NEIGHBOURS8){
			Char ch = Actor.findChar( hero.pos + offset );
			if (ch != null && ch.isAlive() && ch.alignment == Char.Alignment.ENEMY) enemies.add( ch );
		}
		return enemies;
	}

	private static boolean strikingBack = false;

	//맞은 것에 되갚는 피해를 주는 중. 영웅의 공격이 아니므로 처치해도 치명적인 관성이 듣지 않는다
	public static boolean strikingBack(){
		return strikingBack;
	}

	private static void strikeBack( Hero hero, Char target, int damage ){
		boolean outer = strikingBack;
		strikingBack = true;
		try {
			target.damage( damage, hero );
		} finally {
			strikingBack = outer;
		}
	}

	public static void onShieldedHit( Hero hero ){
		int rank = hero.pointsInTalent( Talent.SHATTER_BLAST );
		if (rank == 0 || !hero.isAlive()) return;

		int bleedRank = hero.pointsInTalent( Talent.SHARD_PIERCING );
		for (Char ch : adjacentEnemies( hero )){
			strikeBack( hero, ch, Random.IntRange( rank + 2, 2 * (rank + 2) ) );
			if (bleedRank > 0 && ch.isActive() && !ch.isImmune( Bleeding.class )){
				Buff.affect( ch, Bleeding.class ).set( bleedLevel( bleedRank + 1 ) );
			}
		}

		Sample.INSTANCE.play( Assets.Sounds.SHATTER, 0.5f );
		shardBurst( hero.pos, SMALL_SHARDS, 2 );
	}

	private static final int SHARD_COLOR = 0xFFC832;

	//방향마다 팩토리를 따로 둔다. 이미터는 다음 프레임에야 팩토리를 읽으므로 하나를 고쳐 쓰면 모두 마지막 방향으로 날아간다
	private static final ShardFactory[] SMALL_SHARDS = shardFactories( 3, 50, 70, 0.25f, 0.4f );
	private static final ShardFactory[] BIG_SHARDS = shardFactories( 4, 80, 120, 0.35f, 0.55f );

	private static ShardFactory[] shardFactories( int size, float minSpeed, float maxSpeed, float minLife, float maxLife ){
		ShardFactory[] factories = new ShardFactory[8];
		for (int i = 0; i < factories.length; i++){
			factories[i] = new ShardFactory( (float) (i * Math.PI / 4), size, minSpeed, maxSpeed, minLife, maxLife );
		}
		return factories;
	}

	private static void shardBurst( int cell, ShardFactory[] factories, int perDirection ){
		PointF center = DungeonTilemap.tileCenterToWorld( cell );
		for (ShardFactory factory : factories){
			Emitter emitter = GameScene.emitter();
			if (emitter == null) return;
			emitter.pos( center );
			emitter.burst( factory, perDirection );
		}
	}

	private static class ShardFactory extends Emitter.Factory {
		private final float dir;
		private final int size;
		private final float minSpeed, maxSpeed, minLife, maxLife;

		ShardFactory( float dir, int size, float minSpeed, float maxSpeed, float minLife, float maxLife ){
			this.dir = dir;
			this.size = size;
			this.minSpeed = minSpeed;
			this.maxSpeed = maxSpeed;
			this.minLife = minLife;
			this.maxLife = maxLife;
		}

		@Override
		public void emit( Emitter emitter, int index, float x, float y ){
			PixelParticle p = (PixelParticle) emitter.recycle( PixelParticle.Shrinking.class );
			p.reset( x, y, SHARD_COLOR, size, Random.Float( minLife, maxLife ) );
			p.speed.polar( Random.Float( dir - 0.2f, dir + 0.2f ), Random.Float( minSpeed, maxSpeed ) );
		}
	}

	private static final float[] CONDENSATION_SHARE = {0.5f, 0.67f, 0.84f, 1f};

	public static void onShieldBroken( Hero hero ){
		int rank = hero.pointsInTalent( Talent.CONDENSATION );
		BrokenSeal.WarriorShield seal = hero.buff( BrokenSeal.WarriorShield.class );
		if (rank == 0 || seal == null) return;

		int damage = Math.round( seal.maxShield() * CONDENSATION_SHARE[rank - 1] );
		ArrayList<Char> targets = adjacentEnemies( hero );
		for (Char ch : targets){
			strikeBack( hero, ch, damage );
		}

		Sample.INSTANCE.play( Assets.Sounds.BLAST );
		CellEmitter.center( hero.pos ).burst( BlastParticle.FACTORY, 10 );
		shardBurst( hero.pos, BIG_SHARDS, 5 );

		int recoveryRank = hero.pointsInTalent( Talent.SHARD_RECOVERY );
		if (recoveryRank > 0 && !targets.isEmpty()){
			seal.reduceCooldownTurns( Math.min( targets.size() * (3 * recoveryRank + 2), 10 * (recoveryRank + 2) ) );
		}
	}

	//대략 주어진 턴 수만큼 지속되는 출혈 레벨. 턴마다 평균 3/4로 줄고 0으로 내림되면 끝남
	private static float bleedLevel( int turns ){
		return 0.5f / (float) Math.pow( 0.75, turns );
	}
}
