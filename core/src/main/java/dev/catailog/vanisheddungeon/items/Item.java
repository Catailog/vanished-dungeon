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

package dev.catailog.vanisheddungeon.items;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Blindness;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Degrade;
import dev.catailog.vanisheddungeon.actors.buffs.RatForm;
import dev.catailog.vanisheddungeon.actors.hero.Belongings;
import dev.catailog.vanisheddungeon.actors.hero.GamblerTalents;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.RogueTalents;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.actors.hero.TalentAnnounce;
import dev.catailog.vanisheddungeon.actors.hero.WarriorTalents;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.items.bags.Bag;
import dev.catailog.vanisheddungeon.items.weapon.missiles.MissileWeapon;
import dev.catailog.vanisheddungeon.items.weapon.missiles.darts.Dart;
import dev.catailog.vanisheddungeon.items.weapon.missiles.darts.TippedDart;
import dev.catailog.vanisheddungeon.journal.Catalog;
import dev.catailog.vanisheddungeon.journal.Notes;
import dev.catailog.vanisheddungeon.mechanics.Ballistica;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.CellSelector;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.MissileSprite;
import dev.catailog.vanisheddungeon.ui.QuickSlotButton;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class Item implements Bundlable {

	//기록 창은 남긴 클래스로 분류하므로, 어디서 얻었든 여기를 거쳐야 아이템으로 분류된다
	public static void gained( String text, boolean special ) {
		if (special) GLog.p( text );
		else GLog.i( text );
	}

	public static String counted( String name, int quantity ) {
		return quantity > 1 ? Messages.get( Item.class, "counted", name, quantity ) : name;
	}

	protected static final String TXT_TO_STRING_LVL		= "%s %+d";
	protected static final String TXT_TO_STRING_X		= "%s x%d";
	
	protected static final float TIME_TO_THROW		= 1.0f;
	protected static final float TIME_TO_PICK_UP	= 1.0f;
	protected static final float TIME_TO_DROP		= 1.0f;
	
	public static final String AC_DROP		= "DROP";
	public static final String AC_THROW		= "THROW";
	
	protected String defaultAction;
	public boolean usesTargeting;

	//TODO should these be private and accessed through methods?
	public int image = 0;
	public int icon = -1; //used as an identifier for items with randomized images
	
	public boolean stackable = false;
	protected int quantity = 1;
	public boolean dropsDownHeap = false;
	//적이 그 칸에 놓아 둔 장치. 옮기거나 다른 층으로 챙기지 않는다
	public boolean fixedInPlace = false;
	//쓰거나 건네거나 되찾을 곳이 제 층이라, 바닥에 두고 떠나면 따라오지 않는다
	public boolean staysOnFloor = false;

	//주울 수 없는 것도 따라오면 치울 길이 없다
	public boolean staysOnFloor() {
		return staysOnFloor || fixedInPlace;
	}
	
	private int level = 0;

	public boolean levelKnown = false;
	
	public boolean cursed;
	public boolean cursedKnown;

	public boolean droppedByMonster = false;
	//자동 줍기가 건너뛴다. 영웅이 다시 주우면 지워진다
	public boolean droppedByHero = false;
	public boolean pickedUp = false;
	public boolean permanentCurse = false;

	public boolean indestructible = false;

	public boolean unique = false;

	// These items are preserved even if the hero's inventory is lost via unblessed ankh
	// this is largely set by the resurrection window, items can override this to always be kept
	public boolean keptThoughLostInvent = false;

	// whether an item can be included in heroes remains
	public boolean bones = false;

	public int customNoteID = -1;
	
	public static final Comparator<Item> itemComparator = new Comparator<Item>() {
		@Override
		public int compare( Item lhs, Item rhs ) {
			return Generator.Category.order( lhs ) - Generator.Category.order( rhs );
		}
	};
	
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = new ArrayList<>();
		actions.add( AC_DROP );
		actions.add( AC_THROW );
		return actions;
	}

	public String actionName(String action, Hero hero){
		return Messages.get(this, "ac_" + action);
	}

	//궤적 미리보기의 쏘기 단추 이름
	public String throwLabel( Hero hero ){
		return actionName( AC_THROW, hero );
	}

	public final boolean doPickUp( Hero hero ) {
		return doPickUp( hero, hero.pos );
	}

	public boolean doPickUp(Hero hero, int pos) {
		boolean first = !pickedUp;
		if (collect( hero.belongings.backpack )) {
			
			GameScene.pickUp( this, pos );
			Sample.INSTANCE.play( Assets.Sounds.ITEM );
			hero.spendAndNext( pickupDelay() );
			if (first) GamblerTalents.twoForOne( hero, this );
			return true;
			
		} else {
			return false;
		}
	}
	
	public void doDrop( Hero hero ) {
		hero.spendAndNext(TIME_TO_DROP);
		int pos = hero.pos;
		Item dropped = detachAll(hero.belongings.backpack);
		dropped.droppedByHero = true;
		Dungeon.level.drop(dropped, pos).sprite.drop(pos);
	}

	//resets an item's properties, to ensure consistency between runs
	public void reset(){
		keptThoughLostInvent = false;
		boughtBack = 0;
	}

	public boolean keptThroughLostInventory(){
		return keptThoughLostInvent;
	}

	public void doThrow( Hero hero ) {
		GameScene.selectCell(thrower);
	}
	
	public void execute( Hero hero, String action ) {

		GameScene.cancel();
		curUser = hero;
		curItem = this;
		
		if (action.equals( AC_DROP )) {
			
			if (hero.belongings.backpack.contains(this) || isEquipped(hero)) {
				doDrop(hero);
			}
			
		} else if (action.equals( AC_THROW )) {
			
			if ((hero.belongings.backpack.contains(this) || isEquipped(hero)) && !RatForm.blocksItems(hero)) {
				doThrow(hero);
			}
			
		}
	}

	//can be overridden if default action is variable
	public String defaultAction(){
		return defaultAction;
	}
	
	public void execute( Hero hero ) {
		String action = defaultAction();
		if (action != null) {
			execute(hero, defaultAction());
		}
	}

	//퀵슬롯과 소지품 칸에서 쓸 때 부른다. 돌려준 값이 참이면 그 칸이 마지막 표적을 조준한다.
	//쓰기가 막혀 칸 고르기도 창도 열리지 않았으면 조준하지 않는다(조준한 채 한 번 더 누르면 영웅이 표적에게 걸어감)
	public final boolean useAndAim( Hero hero ) {
		return useAndAim( hero, defaultAction() );
	}

	public final boolean useAndAim( Hero hero, String action ) {
		if (action == null) return false;
		execute( hero, action );
		return usesTargeting && action.equals( defaultAction() ) && GameScene.awaitingChoice();
	}
	
	protected void onThrow( int cell ) {
		Heap heap = Dungeon.level.drop( this, cell );
		if (!heap.isEmpty()) {
			heap.sprite.drop( cell );
		}
	}
	
	//takes two items and merges them (if possible)
	public Item merge( Item other ){
		if (isSimilar( other )){
			boughtBack = boughtBack() + other.boughtBack();
			quantity += other.quantity;
			other.quantity = 0;
			droppedByHero |= other.droppedByHero;
		}
		return this;
	}
	
	public boolean collect( Bag container ) {

		if (quantity <= 0){
			return true;
		}

		ArrayList<Item> items = container.items;

		if (items.contains( this )) {
			return true;
		}

		for (Item item:items) {
			if (item instanceof Bag && ((Bag)item).canHold( this )) {
				if (collect( (Bag)item )){
					return true;
				}
			}
		}

		if (!container.canHold(this)){
			return false;
		}

		droppedByHero = false;

		if (stackable) {
			for (Item item:items) {
				if (isSimilar( item )) {
					if (Dungeon.hero != null && Dungeon.hero.isAlive()) {
						Talent.onItemPickedUp( Dungeon.hero, this );
					}
					item.merge( this );
					if (!Dungeon.quickslot.contains( item )) Dungeon.quickslot.replacePlaceholder( item );
					item.updateQuickslot();
					if (Dungeon.hero != null && Dungeon.hero.isAlive()) {
						Talent.onItemCollected(Dungeon.hero, item);
						if (isIdentified()) {
							Catalog.setSeen(getClass());
							Statistics.itemTypesDiscovered.add(getClass());
						}
					}
					if (TippedDart.lostDarts > 0){
						Dart d = new Dart();
						d.quantity(TippedDart.lostDarts);
						TippedDart.lostDarts = 0;
						if (!d.collect()){
							//have to handle this in an actor as we can't manipulate the heap during pickup
							Actor.add(new Actor() {
								{ actPriority = VFX_PRIO; }
								@Override
								protected boolean act() {
									d.dropAtHero();
									Actor.remove(this);
									return true;
								}
							});
						}
					}
					return true;
				}
			}
		}

		if (Dungeon.hero != null && Dungeon.hero.isAlive()) {
			Talent.onItemPickedUp( Dungeon.hero, this );
			Talent.onItemCollected( Dungeon.hero, this );
			if (isIdentified()){
				Catalog.setSeen(getClass());
				Statistics.itemTypesDiscovered.add(getClass());
			}
		}

		items.add( this );
		Dungeon.quickslot.replacePlaceholder(this);
		Collections.sort( items, itemComparator );
		updateQuickslot();
		return true;

	}
	
	public final boolean collect() {
		return collect( Dungeon.hero.belongings.backpack );
	}
	
	//배낭에 넣고, 자리가 없으면 영웅이 선 자리에 놓는다. 배낭에 들어갔으면 참
	public final boolean collectOrDrop() {
		if (collect()) return true;
		dropAtHero();
		return false;
	}

	public final void dropAtHero() {
		Heap heap = Dungeon.level.drop( this, Dungeon.hero.pos );
		//연금술 화면에서는 바닥의 그림이 화면에 없다
		if (heap.sprite != null && heap.sprite.parent != null) heap.sprite.drop();
	}

	//영웅이 스스로 만들거나 돌려받은 것을 넣는다. 자리가 없으면 부른 쪽이 바닥에 놓는데, 그것을 줍는다고 1+1의 덤을 주지 않는다
	public final boolean collectMade() {
		if (collect()) return true;
		if (GamblerTalents.strengthOrUpgrade( this )) pickedUp = true;
		return false;
	}
	
	//returns a new item if the split was sucessful and there are now 2 items, otherwise null
	public Item split( int amount ){
		if (amount <= 0 || amount >= quantity()) {
			return null;
		} else {
			//pssh, who needs copy constructors?
			Item split = Reflection.newInstance(getClass());
			
			if (split == null){
				return null;
			}
			
			Bundle copy = new Bundle();
			this.storeInBundle(copy);
			split.restoreFromBundle(copy);
			split.quantity(amount);
			split.boughtBack = Math.min(boughtBack(), amount);
			boughtBack = boughtBack() - split.boughtBack;
			quantity -= amount;
			
			return split;
		}
	}

	//이 묶음에서 상인에게 되산 개수. 합치고 나눠도 이어져야 빌린 금화로 되사고 다시 팔기를 되풀이해 빚을 갚지 못한다
	private int boughtBack = 0;

	public int boughtBack(){
		return Math.min(boughtBack, quantity);
	}

	public void markBoughtBack(){
		boughtBack = quantity;
	}

	public void keepBoughtBack( Item from ){
		boughtBack = Math.min(from.boughtBack(), quantity);
	}

	public Item duplicate(){
		Item dupe = Reflection.newInstance(getClass());
		if (dupe == null){
			return null;
		}
		Bundle copy = new Bundle();
		this.storeInBundle(copy);
		dupe.restoreFromBundle(copy);
		return dupe;
	}
	
	public final Item detach( Bag container ) {
		
		if (quantity <= 0) {
			
			return null;
			
		} else
		if (quantity == 1) {

			if (stackable){
				Dungeon.quickslot.convertToPlaceholder(this);
			}

			return detachAll( container );
			
		} else {
			
			
			Item detached = split(1);
			updateQuickslot();
			if (detached != null) detached.onDetach( );
			return detached;
			
		}
	}
	
	public final Item detachAll( Bag container ) {
		Dungeon.quickslot.clearItem( this );

		for (Item item : container.items) {
			if (item == this) {
				container.items.remove(this);
				item.onDetach();
				container.grabItems(); //try to put more items into the bag as it now has free space
				updateQuickslot();
				return this;
			} else if (item instanceof Bag) {
				Bag bag = (Bag)item;
				if (bag.contains( this )) {
					return detachAll( bag );
				}
			}
		}

		updateQuickslot();
		return this;
	}
	
	public boolean isSimilar( Item item ) {
		return getClass() == item.getClass();
	}

	protected void onDetach(){}

	//returns the true level of the item, ignoring all modifiers aside from upgrades
	public final int trueLevel(){
		return level;
	}

	//returns the persistant level of the item, only affected by modifiers which are persistent (e.g. curse infusion)
	public int level(){
		return level;
	}
	
	//returns the level of the item, after it may have been modified by temporary boosts/reductions
	//note that not all item properties should care about buffs/debuffs! (e.g. str requirement)
	public int buffedLvl(){
		//only the hero can be affected by Degradation
		if (Dungeon.hero != null && Dungeon.hero.buff( Degrade.class ) != null
			&& (isEquipped( Dungeon.hero ) || Dungeon.hero.belongings.contains( this ))) {
			return Degrade.reduceLevel(level());
		} else {
			return level();
		}
	}

	public void level( int value ){
		level = value;

		updateQuickslot();
	}
	
	public Item upgrade() {
		
		this.level++;

		updateQuickslot();
		
		return this;
	}
	
	final public Item upgrade( int n ) {
		for (int i=0; i < n; i++) {
			upgrade();
		}
		
		return this;
	}
	
	public Item degrade() {
		
		this.level--;
		
		return this;
	}
	
	final public Item degrade( int n ) {
		for (int i=0; i < n; i++) {
			degrade();
		}
		
		return this;
	}
	
	public int visiblyUpgraded() {
		return levelKnown ? level() : 0;
	}

	public int buffedVisiblyUpgraded() {
		return levelKnown ? buffedLvl() : 0;
	}
	
	public boolean visiblyCursed() {
		return cursed && cursedKnown;
	}
	
	public boolean isUpgradable() {
		return true;
	}
	
	public boolean isIdentified() {
		return levelKnown && cursedKnown;
	}
	
	public boolean isEquipped( Hero hero ) {
		return false;
	}

	public final Item identify(){
		return identify(true);
	}

	public Item identify( boolean byHero ) {

		if (byHero && Dungeon.hero != null && Dungeon.hero.isAlive()){
			Catalog.setSeen(getClass());
			Statistics.itemTypesDiscovered.add(getClass());
		}

		levelKnown = true;
		cursedKnown = true;
		Item.updateQuickslot();
		
		return this;
	}
	
	//저주가 있는지와 어떤 저주인지를 함께 드러낸다
	public void revealCurse(){
		cursedKnown = true;
	}

	public void onHeroGainExp( float levelPercent, Hero hero ){
		//do nothing by default
	}
	
	public static void evoke( Hero hero ) {
		hero.sprite.emitter().burst( Speck.factory( Speck.EVOKE ), 5 );
	}

	public String title() {

		String name = name();

		if (visiblyUpgraded() != 0)
			name = Messages.format( TXT_TO_STRING_LVL, name, visiblyUpgraded()  );

		if (quantity > 1)
			name = Messages.format( TXT_TO_STRING_X, name, quantity );

		return name;

	}
	
	public String name() {
		return trueName();
	}
	
	public final String trueName() {
		return Messages.get(this, "name");
	}
	
	public int image() {
		return image;
	}
	
	public ItemSprite.Glowing glowing() {
		return null;
	}

	public Emitter emitter() { return null; }
	
	public String info() {

		String info = null;
		if (Dungeon.hero != null) {
			Notes.CustomRecord note = Notes.findCustomRecord(customNoteID);
			if (note != null) {
				//아이템 창에서 강조되지 않게 밑줄(0x5F)을 low macron(0x2CD)으로 바꿈
				info = Messages.get(this, "custom_note", note.title().replace('_', 'ˍ')) + "\n\n" + desc();
			} else {
				note = Notes.findCustomRecord(getClass());
				if (note != null) {
					//아이템 창에서 강조되지 않게 밑줄(0x5F)을 low macron(0x2CD)으로 바꿈
					info = Messages.get(this, "custom_note_type", note.title().replace('_', 'ˍ')) + "\n\n" + desc();
				}
			}
		}
		if (info == null) info = desc();

		if (indestructible) {
			info += "\n\n" + Messages.get(Item.class, "indestructible");
		}

		return info;
	}
	
	public String desc() {
		return Messages.get(this, "desc");
	}
	
	public int quantity() {
		return quantity;
	}
	
	public Item quantity( int value ) {
		quantity = value;
		return this;
	}

	//item's value in gold coins
	public int value() {
		return 0;
	}

	public static final float PRICE_LOSS_PER_NEGATIVE_LEVEL = 0.25f;

	protected int priceForLevel( int price ) {
		if (levelKnown && level() < 0) {
			return Math.max( 0, Math.round( price * (1 + PRICE_LOSS_PER_NEGATIVE_LEVEL * level()) ) );
		}
		if (levelKnown && level() > 0) {
			price *= (level() + 1);
		}
		return Math.max( 1, price );
	}

	//item's value in energy crystals
	public int energyVal() {
		return 0;
	}
	
	public Item virtual(){
		Item item = Reflection.newInstance(getClass());
		if (item == null) return null;
		
		item.quantity = 0;
		item.level = level;
		return item;
	}
	
	public Item random() {
		return this;
	}
	
	public String status() {
		return quantity != 1 ? Integer.toString( quantity ) : null;
	}

	public static void updateQuickslot() {
		GameScene.updateItemDisplays = true;
	}
	
	private static final String QUANTITY		= "quantity";
	protected static final String LEVEL		= "level";
	private static final String LEVEL_KNOWN		= "levelKnown";
	private static final String CURSED			= "cursed";
	private static final String CURSED_KNOWN	= "cursedKnown";
	private static final String QUICKSLOT		= "quickslotpos";
	private static final String KEPT_LOST       = "kept_lost";
	private static final String CUSTOM_NOTE_ID = "custom_note_id";
	private static final String DROPPED_BY_MONSTER = "dropped_by_monster";
	private static final String DROPPED_BY_HERO = "dropped_by_hero";
	private static final String PICKED_UP = "talent_rolled";
	private static final String BOUGHT_BACK = "bought_back";

	@Override
	public void storeInBundle( Bundle bundle ) {
		bundle.put( QUANTITY, quantity );
		bundle.put( LEVEL, level );
		bundle.put( LEVEL_KNOWN, levelKnown );
		bundle.put( CURSED, cursed );
		bundle.put( CURSED_KNOWN, cursedKnown );
		if (Dungeon.quickslot.contains(this)) {
			bundle.put( QUICKSLOT, Dungeon.quickslot.getSlot(this) );
		}
		bundle.put( KEPT_LOST, keptThoughLostInvent );
		if (customNoteID != -1)     bundle.put(CUSTOM_NOTE_ID, customNoteID);
		if (droppedByMonster)       bundle.put(DROPPED_BY_MONSTER, true);
		if (droppedByHero)          bundle.put(DROPPED_BY_HERO, true);
		if (pickedUp)               bundle.put(PICKED_UP, true);
		if (boughtBack() > 0)       bundle.put(BOUGHT_BACK, boughtBack());
	}
	
	@Override
	public void restoreFromBundle( Bundle bundle ) {
		quantity	= bundle.getInt( QUANTITY );
		levelKnown	= bundle.getBoolean( LEVEL_KNOWN );
		cursedKnown	= bundle.getBoolean( CURSED_KNOWN );
		
		int level = bundle.getInt( LEVEL );
		if (level > 0) {
			upgrade( level );
		} else if (level < 0) {
			degrade( -level );
		}
		
		cursed	= bundle.getBoolean( CURSED );

		//only want to populate slots when restoring belongings
		if (Belongings.bundleRestoring) {
			if (bundle.contains(QUICKSLOT)) {
				Dungeon.quickslot.setSlot(bundle.getInt(QUICKSLOT), this);
			}
		}

		keptThoughLostInvent = bundle.getBoolean( KEPT_LOST );
		if (bundle.contains(CUSTOM_NOTE_ID))    customNoteID = bundle.getInt(CUSTOM_NOTE_ID);
		droppedByMonster = bundle.getBoolean(DROPPED_BY_MONSTER);
		droppedByHero = bundle.getBoolean(DROPPED_BY_HERO);
		pickedUp = bundle.getBoolean(PICKED_UP);
		boughtBack = bundle.getInt(BOUGHT_BACK);
	}

	public int targetingPos( Hero user, int dst ){
		return throwPos( user, dst );
	}

	public int throwPos( Hero user, int dst){
		return new Ballistica( user.pos, dst, Ballistica.PROJECTILE ).collisionPos;
	}

	//목표 칸에 닿기 전에 벽, 문, 장애물, 캐릭터에 막혀 멈춘 칸. 그 칸이 낭떠러지여도 부딪힐 때 깨지거나 발동한다
	private static int struckCell = -1;

	private int aim( Hero user, int dst ) {
		int cell = throwPos( user, dst );
		struckCell = cell != dst && cell == new Ballistica( user.pos, dst, Ballistica.PROJECTILE ).collisionPos ? cell : -1;
		return cell;
	}

	protected boolean fallsIntoPit( int cell ) {
		return Dungeon.level.pit[cell] && cell != struckCell && Actor.findChar( cell ) == null;
	}

	public void throwSound(){
		Sample.INSTANCE.play(Assets.Sounds.MISS, 0.6f, 0.6f, 1.5f);
	}
	
	public void cast( final Hero user, final int dst ) {
		
		final int cell = aim( user, dst );
		user.sprite.zap( cell );
		user.busy();

		throwSound();

		Char enemy = Actor.findChar( cell );
		QuickSlotButton.target(enemy);
		
		final float delay = castDelay(user, cell);
		final boolean hasSpare = quantity() >= 2;

		if (enemy != null) {
			((MissileSprite) user.sprite.parent.recycle(MissileSprite.class)).
					reset(user.sprite,
							enemy.sprite,
							this,
							new Callback() {
						@Override
						public void call() {
							curUser = user;
							Item i = Item.this.detach(user.belongings.backpack);
							if (i != null) i.thrownFromHand(cell);
							struckCell = -1;
							WarriorTalents.onItemThrownAt(curUser, Item.this, enemy);
							if (user.buff(Talent.LethalMomentumTracker.class) != null){
								user.buff(Talent.LethalMomentumTracker.class).detach();
								user.next();
							} else {
								finishThrow(user, cell, enemy, delay, i, hasSpare);
							}
						}
					});
		} else {
			((MissileSprite) user.sprite.parent.recycle(MissileSprite.class)).
					reset(user.sprite,
							cell,
							this,
							new Callback() {
						@Override
						public void call() {
							curUser = user;
							Item i = Item.this.detach(user.belongings.backpack);
							user.spend(RogueTalents.rapidThrow(user, Item.this) ? 0f : delay);
							if (i != null) i.thrownFromHand(cell);
							struckCell = -1;
							user.next();
						}
					});
		}
	}
	
	//영웅이 던져 바닥에 남은 것은 버린 것으로 친다. 투척 무기는 thrownByHero가 따로 자동 줍기를 허락한다
	private void thrownFromHand( int cell ){
		droppedByHero = true;
		onThrow( cell );
	}

	protected void afterThrow( Callback done ){
		done.call();
	}

	private void finishThrow( final Hero user, final int cell, final Char enemy, final float delay,
							  Item thrown, final boolean hasSpare ){
		Callback end = new Callback() {
			@Override
			public void call() {
				endThrow(user, cell, enemy, delay, hasSpare);
			}
		};
		if (thrown != null) thrown.afterThrow(end);
		else                end.call();
	}

	private void endThrow( final Hero user, final int cell, final Char enemy, float delay, boolean hasSpare ){
		final float spendTime = RogueTalents.rapidThrow(user, this) ? 0f : delay;

		if (hasSpare && enemy.isAlive() && user.belongings.backpack.contains(this) && RogueTalents.twinThrow(user, this)){
			final Item second = detach(user.belongings.backpack);
			if (second != null){
				TalentAnnounce.show(user, Talent.TWIN_THROW);
				((MissileSprite) user.sprite.parent.recycle(MissileSprite.class)).
						reset(user.sprite, enemy.sprite, second, new Callback() {
							@Override
							public void call() {
								curUser = user;
								second.thrownFromHand(cell);
								second.afterThrow(new Callback() {
									@Override
									public void call() {
										user.plainAction();
										user.spendAndNext(spendTime);
									}
								});
							}
						});
				return;
			}
		}
		//적에게 던진 것은 공격이라 목줄 풀린 검이 발동하지 않는다
		user.plainAction();
		user.spendAndNext(spendTime);
	}

	public float castDelay( Char user, int cell ){
		return TIME_TO_THROW;
	}

	public float pickupDelay(){
		return TIME_TO_PICK_UP;
	}
	
	protected static Hero curUser = null;
	protected static Item curItem = null;

	protected static CellSelector.Listener thrower = new CellSelector.Listener() {
		@Override
		public void onSelect( Integer target ) {
			if (target != null) {
				curItem.cast( curUser, target );
			}
		}
		@Override
		public String prompt() {
			return Messages.get(Item.class, "prompt");
		}
		@Override
		public Ballistica trajectory( int target ) {
			return new Ballistica( curUser.pos, target, Ballistica.PROJECTILE );
		}
		@Override
		public String fireLabel() {
			return curItem.throwLabel( curUser );
		}
	};
}
