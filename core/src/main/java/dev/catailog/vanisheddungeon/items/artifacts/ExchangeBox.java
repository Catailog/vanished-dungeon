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

package dev.catailog.vanisheddungeon.items.artifacts;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.buffs.RatForm;
import dev.catailog.vanisheddungeon.actors.buffs.Regeneration;
import dev.catailog.vanisheddungeon.actors.hero.Belongings;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.bags.Bag;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfTransmutation;
import dev.catailog.vanisheddungeon.items.wands.Wand;
import dev.catailog.vanisheddungeon.items.weapon.Weapon;
import dev.catailog.vanisheddungeon.items.weapon.missiles.MissileWeapon;
import dev.catailog.vanisheddungeon.items.weapon.missiles.MissileWeapon;
import dev.catailog.vanisheddungeon.items.weapon.missiles.darts.TippedDart;
import dev.catailog.vanisheddungeon.journal.Catalog;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.utils.GLog;
import dev.catailog.vanisheddungeon.windows.WndBag;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class ExchangeBox extends Artifact {

	{
		image = ItemSpriteSheet.ARTIFACT_BOX;

		levelCap = 10;

		defaultAction = AC_INSERT;
	}

	public static final String AC_INSERT = "INSERT";

	private static final int EXCHANGE_TURNS = 500;
	private static final float CURSED_LOSS = 0.25f;

	private Item stored = null;
	private int turnsLeft = 0;

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		if (isEquipped( hero ) && stored == null && !RatForm.isRat(hero)) {
			actions.add(AC_INSERT);
		}
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute(hero, action);

		if (magicBlocked( hero, action )) return;

		if (action.equals(AC_INSERT)){
			if (!isEquipped(hero))   GLog.w( Messages.get(Artifact.class, "need_to_equip") );
			else if (stored != null) GLog.w( Messages.get(this, "busy") );
			else                     GameScene.selectItem( itemSelector );
		}
	}

	public static boolean exchangeable( Item item ){
		return ScrollOfTransmutation.canTransmute( item )
				&& !(item instanceof Artifact)
				&& !item.unique
				&& item.visiblyUpgraded() >= 0
				&& !item.isEquipped( Dungeon.hero );
	}

	public float betterChance(){
		return 0.45f + 0.01f*level();
	}

	private void insert( Hero hero, Item item ){
		if (item instanceof MissileWeapon && !(item instanceof TippedDart)) {
			stored = item.detachAll( hero.belongings.backpack );
		} else {
			stored = item.detach( hero.belongings.backpack );
		}
		turnsLeft = EXCHANGE_TURNS;

		hero.sprite.operate( hero.pos );
		Sample.INSTANCE.play( Assets.Sounds.UNLOCK );
		GLog.i( Messages.get(this, "inserted", stored.name(), EXCHANGE_TURNS) );
		hero.spendAndNext( 1f );
		updateQuickslot();
	}

	public Item takeStored(){
		Item taken = stored;
		stored = null;
		return taken;
	}

	@Override
	public int value() {
		//팔면 안에 든 아이템까지 사라지므로 비어 있을 때만 팔 수 있다
		return stored != null ? -1 : super.value();
	}

	private void deliver( Hero hero ){
		Item given = stored;
		stored = null;

		if (cursed && !curseNullified() && !RatForm.isRat( hero ) && Random.Float() < procChance(CURSED_LOSS)) {
			GLog.n( Messages.get(this, "lost", given.name()) );
			updateQuickslot();
			return;
		}

		Item result = ScrollOfTransmutation.changeItem( given );
		if (result == null) {
			result = given;
		} else {
			//changeItem은 강화된 투척 무기를 한 세트로 채운다
			result.quantity( given.quantity() );
			//상자는 값을 치르지 않고 되풀이해 쓸 수 있다
			result.keepBoughtBack( given );
			ScrollOfTransmutation.releaseContents( given );
			ScrollOfTransmutation.useUpSet( given );
		}
		if (result.isUpgradable()) shiftLevel( result, Random.Float() < betterChance() ? 1 : -1 );
		if (result instanceof Weapon) ((Weapon) result).swapEnchantment();
		//changeItem이 강화하며 거친 낮은 강화 수치는 가루가 되는 것으로 적혀 있다
		if (result instanceof MissileWeapon) MissileWeapon.UpgradedSetTracker.keep( hero, (MissileWeapon) result );

		if (level() < levelCap) {
			upgrade();
			Catalog.countUse(getClass());
			GLog.p( Messages.get(this, "levelup") );
		}

		Sample.INSTANCE.play( Assets.Sounds.ITEM );
		if (result.collect()) {
			Item.gained( Messages.capitalize( Messages.get(hero, "you_now_have", result.name()) ) , false );
		} else {
			Dungeon.level.drop( result, hero.pos ).sprite.drop();
		}
		updateQuickslot();
	}

	//upgrade()는 저주와 마법 부여를 지울 수 있고 투척 무기의 개수와 내구도를 채우므로, 강화 수치만 옮긴다
	private static void shiftLevel( Item item, int by ){
		if (by > 0 && item instanceof Wand && ((Wand) item).resinBonus > 0) ((Wand) item).resinBonus--;
		item.level( item.trueLevel() + by );
	}

	@Override
	public String status() {
		if (stored != null) return Messages.format( "%d", turnsLeft );
		return super.status();
	}

	@Override
	protected ArtifactBuff passiveBuff() {
		return new boxClock();
	}

	@Override
	public String desc() {
		String desc = super.desc();

		if (isEquipped( Dungeon.hero )){
			if (cursed && !curseNullified()) {
				desc += "\n\n" + Messages.get(this, "desc_cursed");
			} else {
				desc += "\n\n" + Messages.get(this, "desc_worn", EXCHANGE_TURNS, Math.round(100*betterChance()));
			}
		}
		if (stored != null) {
			desc += "\n\n" + Messages.get(this, "desc_stored", stored.name(), turnsLeft);
		}

		return desc;
	}

	private static final String STORED = "stored";
	private static final String TURNS_LEFT = "turns_left";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		if (stored != null) bundle.put( STORED, stored );
		bundle.put( TURNS_LEFT, turnsLeft );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		if (bundle.contains( STORED )) stored = (Item) bundle.get( STORED );
		turnsLeft = bundle.getInt( TURNS_LEFT );
	}

	public class boxClock extends ArtifactBuff {

		@Override
		public boolean act() {
			if (stored != null && target instanceof Hero && Regeneration.regenOn()) {
				turnsLeft--;
				if (turnsLeft <= 0) deliver( (Hero) target );
				updateQuickslot();
			}
			spend( TICK );
			return true;
		}
	}

	private static WndBag.ItemSelector itemSelector = new WndBag.ItemSelector() {

		@Override
		public String textPrompt() {
			return Messages.get(ExchangeBox.class, "prompt");
		}

		@Override
		public Class<?extends Bag> preferredBag(){
			return Belongings.Backpack.class;
		}

		@Override
		public boolean itemSelectable( Item item ) {
			return exchangeable( item );
		}

		@Override
		public void onSelect( Item item ) {
			if (item != null && exchangeable( item ) && curItem instanceof ExchangeBox) {
				((ExchangeBox) curItem).insert( Dungeon.hero, item );
			}
		}
	};
}
