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

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Amok;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.FlavourBuff;
import dev.catailog.vanisheddungeon.effects.FloatingText;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.food.SmallRation;
import dev.catailog.vanisheddungeon.items.potions.PotionOfHealing;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.QuartermasterSprite;
import com.watabou.utils.Random;

public class Quartermaster extends Mob {

	private static final int SUPPLY_RANGE = 6;
	private static final float SUPPLY_COOLDOWN = 6f;
	private static final float SUPPLY_HEAL = 0.5f;
	private static final float RATION_CHANCE = 1/6f;

	{
		spriteClass = QuartermasterSprite.class;

		HP = HT = 30;
		defenseSkill = 10;

		EXP = 7;
		maxLvl = 14;

		loot = PotionOfHealing.class;
		lootChance = 0.2f;

		HUNTING = new Hunting();
		WANDERING = new Wandering();
	}

	@Override
	public float lootChance() {
		return super.lootChance() * ((6f - Dungeon.LimitedDrops.QUARTERMASTER_HP.count) / 6f);
	}

	@Override
	public Item createLoot() {
		Dungeon.LimitedDrops.QUARTERMASTER_HP.count++;
		return super.createLoot();
	}

	@Override
	public void rollToDropLoot() {
		super.rollToDropLoot();
		if (!outleveled() && Random.Float() < rationChance()) {
			Item ration = new SmallRation();
			dropLoot( ration, pos ).sprite.drop();
		}
	}

	protected float rationChance() {
		return RATION_CHANCE;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 2, 8 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 12;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 4 );
	}

	public static class SupplyCooldown extends FlavourBuff {}

	//체력 비율이 가장 낮은 다친 동료. 바로 옆의 동료가 먼저이고, besideOnly가 아니면 보이는 범위까지 찾음
	private Mob woundedAlly( boolean besideOnly ) {
		if (buff( SupplyCooldown.class ) != null || buff( Amok.class ) != null) return null;

		Mob beside = null, near = null;
		for (Mob mob : Dungeon.level.mobs) {
			if (mob == this || mob == enemy || mob.alignment != alignment || !mob.isAlive() || mob.HP >= mob.HT) continue;
			if (!fieldOfView[mob.pos] || distance( mob ) > SUPPLY_RANGE) continue;
			if (Dungeon.level.adjacent( pos, mob.pos )) {
				if (beside == null || lessHealthy( mob, beside )) beside = mob;
			} else if (near == null || lessHealthy( mob, near )) {
				near = mob;
			}
		}
		return beside != null || besideOnly ? beside : near;
	}

	private static boolean lessHealthy( Mob a, Mob b ) {
		return a.HP / (float) a.HT < b.HP / (float) b.HT;
	}

	//다친 동료에게 다가가거나 옆에서 식량을 건넴. 할 일이 없으면 null
	private Boolean supply( boolean besideOnly ) {
		Mob ally = woundedAlly( besideOnly );
		if (ally == null) return null;

		if (Dungeon.level.adjacent( pos, ally.pos )) {
			return handOver( ally );
		}

		int oldPos = pos;
		if (getCloser( ally.pos )) {
			spend( 1 / speed() );
			return moveSprite( oldPos, pos );
		}
		return null;
	}

	private boolean handOver( final Mob ally ) {
		spend( TICK );
		Buff.affect( this, SupplyCooldown.class, SUPPLY_COOLDOWN );

		if (sprite != null && (sprite.visible || ally.sprite.visible)) {
			sprite.attack( ally.pos, () -> {
				sprite.idle();
				feed( ally );
				next();
			} );
			return false;
		}
		feed( ally );
		return true;
	}

	private void feed( Mob ally ) {
		if (!ally.isAlive()) return;
		int heal = Math.min( ally.HT - ally.HP, Math.round( ally.HT * SUPPLY_HEAL ) );
		if (heal <= 0) return;
		ally.HP += heal;
		if (ally.sprite != null && ally.sprite.visible) {
			ally.sprite.emitter().burst( Speck.factory( Speck.HEALING ), 3 );
			ally.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( heal ), FloatingText.HEALING );
		}
		onFed( ally );
	}

	protected void onFed( Mob ally ) {
	}

	@Override
	protected boolean huntsOwnWayWhileSparing() {
		return true;
	}

	private class Hunting extends Mob.Hunting {

		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			//적이 바로 옆이면 자리를 뜨지 않고 바로 옆의 다친 동료만 챙김. 그런 동료가 없으면 적과 싸움
			boolean enemyBeside = enemyInFOV && Dungeon.level.adjacent( pos, enemy.pos );
			Boolean acted = supply( enemyBeside );
			if (acted != null) {
				enemySeen = enemyInFOV;
				return acted;
			}
			return super.act( enemyInFOV, justAlerted );
		}
	}

	private class Wandering extends Mob.Wandering {

		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			if (!enemyInFOV) {
				Boolean acted = supply( false );
				if (acted != null) {
					enemySeen = false;
					return acted;
				}
			}
			return super.act( enemyInFOV, justAlerted );
		}
	}
}
