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
import dev.catailog.vanisheddungeon.actors.hero.Belongings;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.items.BrokenSeal;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.armor.Armor;
import dev.catailog.vanisheddungeon.items.bags.Bag;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfTransmutation;
import dev.catailog.vanisheddungeon.items.weapon.melee.MeleeWeapon;
import dev.catailog.vanisheddungeon.items.weapon.melee.ShieldWeapon;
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

public class GluttonStomach extends Artifact {

	{
		image = ItemSpriteSheet.ARTIFACT_STOMACH;

		levelCap = 10;

		defaultAction = AC_FEED;
	}

	public static final String AC_FEED = "FEED";

	private static final int ITEMS_PER_LEVEL = 2;
	private static final float DAMAGE_PER_WEAPON = 1.25f;
	private static final float BLOCK_PER_ARMOR = 0.25f;

	private int weaponsEaten = 0;
	private int armorEaten = 0;

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		if (isEquipped( hero ) && (!cursed || curseNullified()) && !RatForm.isRat(hero)) {
			actions.add(AC_FEED);
		}
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute(hero, action);

		if (magicBlocked( hero, action )) return;

		if (action.equals(AC_FEED)){
			if (!isEquipped(hero))                GLog.w( Messages.get(Artifact.class, "need_to_equip") );
			else if (cursed && !curseNullified()) GLog.w( Messages.get(this, "cursed") );
			else if (level() >= levelCap)         GLog.w( Messages.get(this, "full") );
			else                                  GameScene.selectItem( itemSelector );
		}
	}

	public static boolean edible( Item item ){
		return (item instanceof MeleeWeapon || item instanceof Armor)
				&& !item.unique && !item.indestructible
				&& !item.isEquipped( Dungeon.hero );
	}

	private static boolean isShield( Item item ){
		return item instanceof ShieldWeapon;
	}

	//갑옷에 붙은 인장이나 유물에 넣어 둔 아이템까지 먹지는 않는다
	private static void swallow( Hero hero, Item item ){
		item.detach( hero.belongings.backpack );
		ScrollOfTransmutation.releaseContents( item );
		if (item instanceof Armor) {
			BrokenSeal seal = ((Armor) item).detachSeal();
			if (seal != null && !seal.collect()) Dungeon.level.drop( seal, hero.pos );
		}
	}

	public void eat( Hero hero, Item item ){
		swallow( hero, item );
		if (isShield( item )) {
			weaponsEaten++;
			armorEaten++;
		} else if (item instanceof Armor) {
			armorEaten++;
		} else {
			weaponsEaten++;
		}

		if (level() < levelCap) {
			exp++;
			if (exp >= ITEMS_PER_LEVEL) {
				exp = 0;
				upgrade();
				Catalog.countUse(getClass());
				GLog.p( Messages.get(this, "levelup") );
			}
		}

		hero.sprite.operate( hero.pos );
		Sample.INSTANCE.play( Assets.Sounds.EAT );
		GLog.i( Messages.get(this, "ate", item.name()) );
		hero.spendAndNext( 1f );
		updateQuickslot();
	}

	@Override
	protected void grantLevels( int levels ){
		super.grantLevels( levels );
		fillMissingMeals();
	}

	//먹여서 키웠으면 강화 수치 x 2개 이상을 먹었으므로, 모자라면 먹이지 않고 강화 수치를 받은 것이다.
	//라이브 랜덤: 변환의 주문서가 새 유물을 고르는 것과 같다
	private void fillMissingMeals(){
		int missing = level()*ITEMS_PER_LEVEL - (weaponsEaten + armorEaten);
		for (int i = 0; i < missing; i++){
			if (Random.Int( 2 ) == 0) weaponsEaten++;
			else                      armorEaten++;
		}
	}

	public float damageBonus(){
		return DAMAGE_PER_WEAPON * weaponsEaten;
	}

	public float armorBonus(){
		return BLOCK_PER_ARMOR * armorEaten;
	}

	private static int roll( float bonus ){
		int whole = (int) bonus;
		return Random.Float() < bonus - whole ? whole + 1 : whole;
	}

	public static int damageBonus( Hero hero ){
		stomachDigestion stomach = hero.buff(stomachDigestion.class);
		return stomach == null || !stomach.isWorking() ? 0 : roll( stomach.stomach().damageBonus() );
	}

	public static int armorBonus( Hero hero ){
		stomachDigestion stomach = hero.buff(stomachDigestion.class);
		return stomach == null || !stomach.isWorking() ? 0 : roll( stomach.stomach().armorBonus() );
	}

	@Override
	protected ArtifactBuff passiveBuff() {
		return new stomachDigestion();
	}

	@Override
	public String desc() {
		String desc = super.desc();

		if (isEquipped( Dungeon.hero )){
			if (cursed && !curseNullified()) {
				desc += "\n\n" + Messages.get(this, "desc_cursed");
			} else {
				desc += "\n\n" + Messages.get(this, "desc_worn", Messages.decimalFormat("#.##", damageBonus()),
						Messages.decimalFormat("#.##", armorBonus()));
			}
		}

		return desc;
	}

	private static final String WEAPONS = "weapons_eaten";
	private static final String ARMOR = "armor_eaten";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( WEAPONS, weaponsEaten );
		bundle.put( ARMOR, armorEaten );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		weaponsEaten = bundle.getInt( WEAPONS );
		armorEaten = bundle.getInt( ARMOR );
		fillMissingMeals();
	}

	public class stomachDigestion extends ArtifactBuff {

		GluttonStomach stomach(){
			return GluttonStomach.this;
		}

		@Override
		public boolean act() {
			if (isCursed() && Random.Float() < procChance(1/500f) && target instanceof Hero) {
				ArrayList<Item> food = new ArrayList<>();
				for (Item item : ((Hero) target).belongings.backpack.items) {
					if (!(item instanceof Bag) && !item.unique && !item.indestructible && !item.isEquipped( (Hero) target )) {
						food.add( item );
					}
				}
				if (!food.isEmpty()) {
					Item eaten = Random.element( food );
					swallow( (Hero) target, eaten );
					((Hero) target).interrupt();
					GLog.n( Messages.get(GluttonStomach.class, "ate_cursed", eaten.name()) );
				}
			}
			spend( TICK );
			return true;
		}
	}

	private static WndBag.ItemSelector itemSelector = new WndBag.ItemSelector() {

		@Override
		public String textPrompt() {
			return Messages.get(GluttonStomach.class, "prompt");
		}

		@Override
		public Class<?extends Bag> preferredBag(){
			return Belongings.Backpack.class;
		}

		@Override
		public boolean itemSelectable( Item item ) {
			return edible( item );
		}

		@Override
		public void onSelect( Item item ) {
			if (item != null && edible( item ) && curItem instanceof GluttonStomach) {
				((GluttonStomach) curItem).eat( Dungeon.hero, item );
			}
		}
	};
}
