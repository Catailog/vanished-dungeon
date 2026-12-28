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

package dev.catailog.vanisheddungeon.ui;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.QuickSlot;
import dev.catailog.vanisheddungeon.VDAction;
import dev.catailog.vanisheddungeon.VDSettings;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.QuickCastSlot;
import dev.catailog.vanisheddungeon.items.Waterskin;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.CellSelector;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.utils.GLog;
import dev.catailog.vanisheddungeon.windows.WndBag;
import dev.catailog.vanisheddungeon.windows.WndKeyBindings;
import com.watabou.input.GameAction;
import com.watabou.noosa.Image;
import com.watabou.utils.BArray;
import com.watabou.utils.PathFinder;

public class QuickSlotButton extends Button {
	
	private static QuickSlotButton[] instance = new QuickSlotButton[QuickSlot.MAX_SIZE];
	//뒤의 페이지는 앞의 여섯 칸과 번갈아 나와 같은 단축키를 쓴다. 보이는 칸만 키를 받는다
	private static final int KEYS = QuickSlot.MIN_SIZE;
	private int slotNum;

	private ItemSlot slot;
	
	private Image crossB;
	private Image crossM;
	
	public static int targetingSlot = -1;
	public static Char lastTarget = null;
	
	public QuickSlotButton( int slotNum ) {
		super();
		this.slotNum = slotNum;
		item( select( slotNum ) );
		
		instance[slotNum] = this;
	}
	
	@Override
	public void destroy() {
		super.destroy();
		
		reset();
	}

	public static void reset() {
		instance = new QuickSlotButton[QuickSlot.MAX_SIZE];

		lastTarget = null;
		targetingSlot = -1;
		slotChooser = null;
	}
	
	@Override
	protected void createChildren() {
		super.createChildren();
		
		slot = new ItemSlot() {
			@Override
			protected void onClick() {
				if (!Dungeon.hero.isAlive() || !Dungeon.hero.ready){
					return;
				}
				if (takeChosenSlot()) {
					return;
				}
				if (targetingSlot == slotNum && lastTarget != null) {
					TrajectoryPreview.fireAgain( aimCell( slotNum ) );
				} else {
					Item item = select(slotNum);
					if ((item instanceof QuickCastSlot || Dungeon.hero.belongings.contains(item)) && !GameScene.cancel()) {
						GameScene.centerNextWndOnInvPane();
						if (item.useAndAim(Dungeon.hero)) {
							useTargeting();
							if (targetingSlot == slotNum) {
								boolean thrown = Item.AC_THROW.equals( item.defaultAction() );
								CoachMark.showOnce( QuickSlotButton.this, "aim_again", thrown ? "aim_again_throw" : "aim_again" );
							}
						}
					}
				}
			}

			@Override
			protected void onRightClick() {
				QuickSlotButton.this.onLongClick();
			}

			@Override
			protected void onMiddleClick() {
				onClick();
			}

			@Override
			public GameAction keyAction() {
				return QuickSlotButton.this.keyAction();
			}
			@Override
			public GameAction secondaryTooltipAction(){
				return QuickSlotButton.this.secondaryTooltipAction();
			}
			@Override
			protected boolean onLongClick() {
				return QuickSlotButton.this.onLongClick();
			}
			@Override
			protected void onPointerDown() {
				sprite.lightness( 0.7f );
			}
			@Override
			protected void onPointerUp() {
				sprite.resetColor();
				//resetColor는 알파도 1로 되돌리므로, 쓸 수 없는 주문 표식은 눌렀다 떼도 흐린 채로 둔다
				float dim = castDim();
				if (dim < 1f) sprite.alpha( dim );
			}

			@Override
			protected String hoverText() {
				if (item == null){
					return Messages.titleCase(Messages.get(WndKeyBindings.class, "quickslot_" + (slotNum % KEYS + 1)));
				} else {
					return super.hoverText();
				}
			}
		};
		slot.showExtraInfo( false );
		add( slot );
		
		crossB = Icons.TARGET.get();
		crossB.visible = false;
		add( crossB );
		
		crossM = new Image();
		crossM.copy( crossB );
	}
	
	@Override
	protected void layout() {
		super.layout();
		
		slot.fill( this );
		
		crossB.x = x + (width - crossB.width) / 2;
		crossB.y = y + (height - crossB.height) / 2;
		PixelScene.align(crossB);
	}

	public void alpha( float value ){
		slot.alpha(value * castDim());
	}

	//쓸 수 없는 주문 표식은 흐리게만 보이고 눌리기는 한다. 꺼 두면 누를 때 칸 바꾸기 창이 떠 버린다
	private float castDim(){
		Item item = Dungeon.quickslot.getItem( slotNum );
		return item instanceof QuickCastSlot && !((QuickCastSlot) item).ready( Dungeon.hero ) ? 0.3f : 1f;
	}

	@Override
	public void update() {
		super.update();
		if (targetingSlot != -1 && lastTarget != null && lastTarget.sprite != null){
			crossM.point(lastTarget.sprite.center(crossM));
			crossM.visible = !TrajectoryPreview.picked();
		}
	}

	@Override
	public GameAction keyAction() {
		switch (slotNum % KEYS){
			case 0:
				return VDAction.QUICKSLOT_1;
			case 1:
				return VDAction.QUICKSLOT_2;
			case 2:
				return VDAction.QUICKSLOT_3;
			case 3:
				return VDAction.QUICKSLOT_4;
			case 4:
				return VDAction.QUICKSLOT_5;
			case 5:
				return VDAction.QUICKSLOT_6;
			default:
				return super.keyAction();
		}
	}

	@Override
	public GameAction secondaryTooltipAction() {
		return VDAction.QUICKSLOT_SELECTOR;
	}

	@Override
	protected String hoverText() {
		if (slot.item == null){
			return Messages.titleCase(Messages.get(WndKeyBindings.class, "quickslot_" + (slotNum % KEYS + 1)));
		} else {
			return super.hoverText();
		}
	}
	
	@Override
	protected void onClick() {
		if (slotChooser != null || !lostItem()) {
			reassign();
		} else if (Dungeon.hero.ready && !GameScene.cancel()) {
			GLog.w( GLog.ITEM, Messages.get(QuickSlotButton.class, "lost_item") );
		}
	}

	private void reassign() {
		if (takeChosenSlot()) {
			return;
		}
		if (Dungeon.hero.ready && !GameScene.cancel()) {
			GameScene.selectItem(itemSelector);
		}
	}

	private boolean lostItem() {
		return Dungeon.quickslot.isNonePlaceholder( slotNum )
				&& Dungeon.hero.belongings.lostInventory()
				&& !Dungeon.quickslot.getItem( slotNum ).keptThroughLostInventory();
	}

	public interface SlotChooser {
		void onSlot( int slot );
	}

	private static SlotChooser slotChooser;

	//가방에 없어 가방 고르기 창에 나오지 않는 것(주문 표식)을 올릴 때 쓴다.
	//안내를 띄우고 다음에 누르는 퀵슬롯 칸에 넣으며, 맵을 누르거나 취소하면 그만둔다
	public static void chooseSlot( final String prompt, SlotChooser chooser ) {
		GameScene.selectCell( new CellSelector.Listener() {
			@Override
			public void onSelect( Integer cell ) {
				slotChooser = null;
			}

			@Override
			public String prompt() {
				return prompt;
			}
		} );
		slotChooser = chooser;
	}

	private boolean takeChosenSlot() {
		if (slotChooser == null) return false;
		SlotChooser chooser = slotChooser;
		slotChooser = null;
		GameScene.cancelCellSelector();
		chooser.onSlot( slotNum );
		return true;
	}

	@Override
	protected void onRightClick() {
		reassign();
	}

	@Override
	protected void onMiddleClick() {
		onClick();
	}

	@Override
	protected boolean onLongClick() {
		reassign();
		return true;
	}

	private WndBag.ItemSelector itemSelector = new WndBag.ItemSelector() {

		@Override
		public String textPrompt() {
			return Messages.get(QuickSlotButton.class, "select_item");
		}

		@Override
		public boolean itemSelectable(Item item) {
			return item.defaultAction() != null;
		}

		@Override
		public void onSelect(Item item) {
			if (item != null) {
				set( slotNum , item );
			}
		}
	};

	public static int lastVisible = KEYS;

	public static void set(Item item){
		for (int i = 0; i < lastVisible; i++) {
			if (select(i) == null || select(i) == item) {
				set(i, item);
				return;
			}
		}
		set(0, item);
	}

	public static void set(int slotNum, Item item){
		//넓은 화면은 홀수 페이지를 올림해 보여 주므로, 설정보다 뒤의 칸에 넣으면 설정도 따라 늘린다
		if (slotNum >= QuickSlot.size()) VDSettings.quickslotPages( slotNum / QuickSlot.PAGE_SIZE + 1 );
		Dungeon.quickslot.setSlot( slotNum , item );
		refresh();

		//Remember if the player adds the waterskin as one of their first actions.
		if (Statistics.elapsed() <= 10){
			boolean containsWaterskin = false;
			for (int i = 0; i < instance.length; i++) {
				if (select(i) instanceof Waterskin) containsWaterskin = true;
			}
			if (containsWaterskin) VDSettings.quickslotWaterskin(true);
		}
	}

	private static Item select(int slotNum){
		return Dungeon.quickslot.getItem( slotNum );
	}
	
	public void item( Item item ) {
		slot.item( item );
		enableSlot();
	}

	public void enable( boolean value ) {
		active = value;
		if (value) {
			enableSlot();
		} else {
			slot.enable( false );
		}
	}
	
	private void enableSlot() {
		Item item = Dungeon.quickslot.getItem( slotNum );
		if (item instanceof QuickCastSlot) {
			slot.enable( true );
			slot.alpha( castDim() );
			return;
		}
		slot.enable(Dungeon.quickslot.isNonePlaceholder( slotNum ) && !lostItem());
	}

	public void slotMargins( int left, int top, int right, int bottom){
		slot.setMargins(left, top, right, bottom);
	}

	public static void useTargeting(int idx){
		instance[idx].useTargeting();
	}

	//마지막 대상을 그대로 다시 겨눌 수 있는지
	public static boolean targetInSight() {
		return lastTarget != null &&
				Actor.chars().contains( lastTarget ) &&
				lastTarget.isAlive() &&
				lastTarget.alignment != Char.Alignment.ALLY &&
				Dungeon.level.heroFOV[lastTarget.pos];
	}

	private void useTargeting() {

		if (targetInSight()) {

			targetingSlot = slotNum;
			CharSprite sprite = lastTarget.sprite;

			if (sprite.parent != null) {
				sprite.parent.addToFront(crossM);
				crossM.point(sprite.center(crossM));
			}

			crossB.point(slot.sprite.center(crossB));
			crossB.visible = true;
			TrajectoryPreview.aim( aimCell( slotNum ) );

		} else {

			lastTarget = null;
			targetingSlot = -1;

		}

	}

	//같은 퀵슬롯을 한 번 더 누르면 쏠 칸. 미리보기가 처음 그리는 길도 이 칸이라 둘이 늘 같다
	public static int aimCell( int slot ){
		return aimCell( select( slot ) );
	}

	public static int aimCell( Item item ){
		int cell = autoAim( lastTarget, item );
		//couldn't auto-aim, just target the position and hope for the best.
		return cell != -1 ? cell : lastTarget.pos;
	}

	public static int autoAim(Char target){
		//will use generic projectile logic if no item is specified
		return autoAim(target, new Item());
	}

	//FIXME: this is currently very expensive, should either optimize ballistica or this, or both
	public static int autoAim(Char target, Item item){
		if (Dungeon.hero == null || target == null){
			return -1;
		}

		//first try to directly target
		if (item.targetingPos(Dungeon.hero, target.pos) == target.pos) {
			return target.pos;
		}

		//Otherwise pick nearby tiles to try and 'angle' the shot, auto-aim basically.
		PathFinder.buildDistanceMap( target.pos, BArray.not( new boolean[Dungeon.level.length()], null ), 2 );
		for (int i = 0; i < PathFinder.distance.length; i++) {
			if (PathFinder.distance[i] < Integer.MAX_VALUE
					&& item.targetingPos(Dungeon.hero, i) == target.pos)
				return i;
		}

		//couldn't find a cell, give up.
		return -1;
	}

	public static void refresh() {
		for (int i = 0; i < instance.length; i++) {
			if (instance[i] != null) {
				instance[i].item(select(i));
				instance[i].enable(instance[i].active);
			}
		}
		if (Toolbar.SWAP_INSTANCE != null) Toolbar.SWAP_INSTANCE.updateVisuals();
		//Remember if the player removes the waterskin as one of their first actions.
		if (Statistics.elapsed() <= 10){
			boolean containsWaterskin = false;
			for (int i = 0; i < instance.length; i++) {
				if (select(i) instanceof Waterskin) containsWaterskin = true;
			}
			if (!containsWaterskin) VDSettings.quickslotWaterskin(false);
		}
	}
	
	public static void target( Char target ) {
		if (target != null
				&& target.alignment != Char.Alignment.ALLY
				&& !Char.hasProp(target, Char.Property.OBJECT)) {
			lastTarget = target;

			if (TargetHealthIndicator.instance != null) TargetHealthIndicator.instance.target( target );
			InventoryPane.lastTarget = target;
		}
	}
	
	public static void cancel() {
		ActionIndicator.stopAiming();
		if (targetingSlot != -1) {
			for (QuickSlotButton btn : instance) {
				btn.crossB.visible = false;
				btn.crossM.remove();
				targetingSlot = -1;
			}
		}
	}
}
