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
import dev.catailog.vanisheddungeon.actors.buffs.Burning;
import dev.catailog.vanisheddungeon.actors.buffs.LostInventory;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.effects.particles.ElmoParticle;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.scrolls.Scroll;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.DriftingTomeSprite;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class DriftingTome extends Mob {

	private static final int FIRE_WEAKNESS = 2;

	public Item item;

	{
		spriteClass = DriftingTomeSprite.class;

		HP = HT = 20;
		defenseSkill = 12;

		EXP = 5;
		maxLvl = 11;

		loot = Random.oneOf( Generator.Category.RING, Generator.Category.ARTIFACT );
		lootChance = 0.03f;

		flying = true;

		properties.add(Property.INORGANIC);
		properties.add( Property.PAPER );
	}

	@Override
	public void forgetStolenItem() {
		item = null;
	}

	private static final String ITEM = "item";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( ITEM, item );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		item = (Item) bundle.get( ITEM );
	}

	@Override
	public float lootChance() {
		return super.lootChance() * (float)Math.pow(1/3f, Dungeon.LimitedDrops.TOME_MISC.count);
	}

	@Override
	public Item createLoot() {
		Dungeon.LimitedDrops.TOME_MISC.count++;
		return super.createLoot();
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 1, 8 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 12;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 2 );
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (isWeakTo( src )) {
			burnStolenScroll();
		}
		super.damage( dmg, src );
	}

	protected void announceBurnedItem() {
		if (Dungeon.level.heroFOV[pos]) {
			GLog.n( GLog.MONSTER | GLog.ITEM, Messages.get( this, "burned", item.name() ) );
		}
	}

	private void burnStolenScroll() {
		if (item == null) return;
		if (sprite != null) {
			sprite.emitter().burst( ElmoParticle.FACTORY, 6 );
		}
		announceBurnedItem();
		item = null;
	}

	@Override
	public void die( Object cause ) {
		flying = false;
		super.die( cause );
	}

	@Override
	public void rollToDropLoot() {
		dropHeldItem();
		super.rollToDropLoot();
	}

	protected void dropHeldItem() {
		//불타며 죽으면 훔친 주문서도 함께 타 버림
		if (buff( Burning.class ) != null) {
			burnStolenScroll();
		}
		if (item != null) {
			dropLoot( item, pos ).sprite.drop();
			item = null;
		}
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );

		//한 번에 하나만 들 수 있어서, 든 주문서가 없을 때만 훔침
		if (alignment == Alignment.ENEMY && item == null && enemy instanceof Hero) {
			steal( (Hero) enemy );
		}

		return damage;
	}

	private void steal( Hero hero ) {
		if (hero.buff( LostInventory.class ) != null) return;

		ArrayList<Scroll> scrolls = new ArrayList<>();
		for (Scroll scroll : hero.belongings.getAllItems( Scroll.class )) {
			if (!scroll.unique) scrolls.add( scroll );
		}
		if (scrolls.isEmpty()) return;

		Item toSteal = Random.element( scrolls );
		GLog.n( GLog.MONSTER | GLog.ITEM, Messages.get( this, "stole", toSteal.name() ) );
		item = toSteal.detach( hero.belongings.backpack );
		Item.updateQuickslot();
	}

	@Override
	public String description() {
		String desc = super.description();
		if (item != null) {
			desc += Messages.get( this, "carries", item.name() );
		}
		return desc;
	}
}
