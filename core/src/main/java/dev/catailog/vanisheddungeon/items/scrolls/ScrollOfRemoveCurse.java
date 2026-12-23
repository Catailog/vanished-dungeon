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

package dev.catailog.vanisheddungeon.items.scrolls;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.buffs.Degrade;
import dev.catailog.vanisheddungeon.actors.hero.Belongings;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.actors.mobs.TormentedSpirit;
import dev.catailog.vanisheddungeon.effects.Flare;
import dev.catailog.vanisheddungeon.effects.particles.ShadowParticle;
import dev.catailog.vanisheddungeon.items.EquipableItem;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.armor.Armor;
import dev.catailog.vanisheddungeon.items.wands.Wand;
import dev.catailog.vanisheddungeon.items.weapon.Weapon;
import dev.catailog.vanisheddungeon.items.weapon.melee.EvilSword;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;

public class ScrollOfRemoveCurse extends InventoryScroll {

	{
		icon = ItemSpriteSheet.Icons.SCROLL_REMCURSE;
		preferredBag = Belongings.Backpack.class;
	}

	@Override
	public void doRead() {

		TormentedSpirit spirit = null;
		for (int i : PathFinder.NEIGHBOURS8){
			if (Actor.findChar(curUser.pos+i) instanceof TormentedSpirit){
				spirit = (TormentedSpirit) Actor.findChar(curUser.pos+i);
			}
		}
		if (spirit != null){
			identify();
			Sample.INSTANCE.play( Assets.Sounds.READ );
			detach(curUser.belongings.backpack);
			readAnimation();

			new Flare( 6, 32 ).show( curUser.sprite, 2f );

			if (curUser.buff(Degrade.class) != null) {
				Degrade.detach(curUser, Degrade.class);
			}

			GLog.p(Messages.get(this, "spirit"));
			spirit.cleanse();
		} else {
			super.doRead();
		}
	}

	@Override
	protected boolean usableOnItem(Item item) {
		return uncursable(item);
	}

	public static boolean uncursable( Item item ){
		//마검의 저주는 실제로는 절대 풀리지 않음. 사검사가 마검 단련을
		//익혀야 대상이 됨. uncurse() 참고
		if (item instanceof EvilSword){
			return Dungeon.hero.hasTalent(Talent.BLADE_TEMPERING);
		}
		if (item.isEquipped(Dungeon.hero) && Dungeon.hero.buff(Degrade.class) != null) {
			return true;
		} if ((item instanceof EquipableItem || item instanceof Wand) && ((!item.isIdentified() && !item.cursedKnown) || item.cursed)){
			return true;
		} else if (item instanceof Weapon){
			return ((Weapon)item).hasCurseEnchant();
		} else if (item instanceof Armor){
			return ((Armor)item).hasCurseGlyph();
		} else {
			return false;
		}
	}

	@Override
	protected void onItemSelected(Item item) {
		new Flare( 6, 32 ).show( curUser.sprite, 2f );

		cleanse( curUser, item );
	}

	//마검이 단련된 것과 다른 장비의 저주나 장비 약화가 풀린 것은 따로 기록한다
	public static void cleanse( Hero hero, Item... items ) {
		boolean tempered = false;
		for (Item item : items) tempered |= tempers( hero, item );

		boolean lifted = uncurse( hero, items );
		if (hero.buff(Degrade.class) != null) {
			Degrade.detach(hero, Degrade.class);
			lifted = true;
		}

		if (tempered) GLog.p( Messages.get(EvilSword.class, "tempered") );
		if (lifted) {
			GLog.p( Messages.get(ScrollOfRemoveCurse.class, "cleansed") );
		} else if (!tempered) {
			GLog.i( Messages.get(ScrollOfRemoveCurse.class, "not_cleansed") );
		}
	}

	private static boolean tempers( Hero hero, Item item ) {
		return item instanceof EvilSword && hero != null && hero.hasTalent(Talent.BLADE_TEMPERING);
	}

	//저주가 풀린 아이템이 있는지 돌려준다. 마검 단련은 저주를 푸는 것이 아니라서 세지 않는다
	public static boolean uncurse( Hero hero, Item... items ) {
		
		boolean procced = false;
		int lifted = 0;
		for (Item item : items) {
			boolean itemLifted = false;
			if (item != null) {
				item.cursedKnown = true;
				if (item instanceof EvilSword && hero != null && hero.hasTalent(Talent.BLADE_TEMPERING)){
					((EvilSword) item).recordRemoveCurseScrollUse();
					procced = true;
				} else if (item.cursed && !item.permanentCurse) {
					procced = true;
					itemLifted = true;
					item.cursed = false;
				}
			}
			if (item instanceof Weapon){
				Weapon w = (Weapon) item;
				if (w.hasCurseEnchant() && !(w instanceof EvilSword)){
					w.enchant(null);
					procced = true;
					itemLifted = true;
				}
			}
			if (item instanceof Armor){
				Armor a = (Armor) item;
				if (a.hasCurseGlyph()){
					a.inscribe(null);
					procced = true;
					itemLifted = true;
				}
			}
			if (itemLifted) lifted++;
			if (item instanceof Wand){
				((Wand) item).updateLevel();
			}
		}
		
		if (procced) {
			if (hero != null) {
				hero.sprite.emitter().start(ShadowParticle.UP, 0.05f, 10);
				hero.updateHT(false); //for ring of might
				updateQuickslot();
			}

			Statistics.cursesRemoved += lifted;
		}
		
		return procced;
	}
	
	@Override
	public int value() {
		return isKnown() ? 30 * quantity : super.value();
	}
}
