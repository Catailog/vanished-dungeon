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
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Cripple;
import dev.catailog.vanisheddungeon.actors.buffs.FlavourBuff;
import dev.catailog.vanisheddungeon.actors.buffs.Invisibility;
import dev.catailog.vanisheddungeon.mechanics.Ballistica;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.SpoolRatSprite;
import dev.catailog.vanisheddungeon.sprites.ThreadSnareSprite;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.potions.PotionOfHealing;
import com.watabou.utils.Random;

public class SpoolRat extends Mob {

	private static final float SNARE_CRIPPLE = 5f;
	private static final float SNARE_COOLDOWN = 8f;

	{
		spriteClass = SpoolRatSprite.class;

		HP = HT = 22;
		defenseSkill = 11;

		EXP = 6;
		maxLvl = 12;

		loot = PotionOfHealing.class;
		lootChance = 0.05f;
	}

	@Override
	public float lootChance() {
		return super.lootChance() * (5f - Dungeon.LimitedDrops.SWARM_HP.count) / 5f;
	}

	@Override
	public Item createLoot() {
		Dungeon.LimitedDrops.SWARM_HP.count++;
		return super.createLoot();
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 2, 6 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 12;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 2 );
	}

	public static class SnareCooldown extends FlavourBuff {}

	private boolean snareReady( Char enemy ) {
		return buff( SnareCooldown.class ) == null
				&& new Ballistica( pos, enemy.pos, Ballistica.PROJECTILE ).collisionPos == enemy.pos;
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return super.canAttack( enemy ) || snareReady( enemy );
	}

	@Override
	protected boolean doAttack( final Char enemy ) {
		if (Dungeon.level.adjacent( pos, enemy.pos ) || !snareReady( enemy )) {
			return super.doAttack( enemy );
		}

		spend( attackDelay() );
		Invisibility.dispel( this );
		Buff.affect( this, SnareCooldown.class, SNARE_COOLDOWN );

		if (sprite != null && (sprite.visible || enemy.sprite.visible)) {
			sprite.zap( enemy.pos, () -> {
				Sample.INSTANCE.play( Assets.Sounds.MISS, 0.6f, 0.6f, 1.5f );
				ThreadSnareSprite.fromChar( sprite.parent, sprite, enemy.pos, () -> {
					snare( enemy );
					next();
				} );
			} );
			return false;
		} else {
			snare( enemy );
			return true;
		}
	}

	private void snare( Char enemy ) {
		if (!enemy.isAlive()) return;
		//던진 실은 빗나가지 않음
		Cripple snare = Buff.prolong( enemy, Cripple.class, SNARE_CRIPPLE );
		if (enemy == Dungeon.hero && snare.attached()) {
			GLog.n( GLog.MONSTER | GLog.HERO, Messages.get( this, "snared" ) );
		}
	}
}
