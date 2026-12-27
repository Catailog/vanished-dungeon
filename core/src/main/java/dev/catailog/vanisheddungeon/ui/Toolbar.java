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

import dev.catailog.vanisheddungeon.windows.WndTitledMessage;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Chrome;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.QuickSlot;
import dev.catailog.vanisheddungeon.VDAction;
import dev.catailog.vanisheddungeon.VDSettings;
import dev.catailog.vanisheddungeon.actors.hero.Belongings;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.bags.Bag;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.replay.ReplayStage;
import dev.catailog.vanisheddungeon.scenes.CellSelector;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.tiles.DungeonTerrainTilemap;
import dev.catailog.vanisheddungeon.windows.WndBag;
import dev.catailog.vanisheddungeon.windows.WndKeyBindings;
import dev.catailog.vanisheddungeon.windows.WndQuickBag;
import dev.catailog.vanisheddungeon.windows.WndUseItem;
import com.watabou.input.ControllerHandler;
import com.watabou.input.GameAction;
import com.watabou.input.KeyBindings;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Image;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.Visual;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Point;
import com.watabou.utils.PointF;

import java.util.ArrayList;

public class Toolbar extends Component {

	private Tool btnWait;
	private Tool btnSearch;
	private Tool btnInventory;
	private QuickslotTool[] btnQuick;
	private SlotSwapTool btnSwap;
	
	private PickedUpItem pickedUp;
	
	private boolean lastEnabled = true;

	//대기, 돋보기, 가방 단추와 두 페이지, 전환 단추의 폭
	private static final int TWO_PAGES_WIDTH = 194;
	//이보다 넓으면 전환 단추 없이 6칸이 한 줄에 다 들어간다
	private static final int SIX_SLOTS_WIDTH = 170;

	//열린 창이 닫힌 뒤에 말풍선을 띄우려고 적어 둔다
	private boolean examined, bagOpened;
	public boolean examining = false;

	private static Toolbar instance;

	public enum Mode {
		SPLIT,
		GROUP,
		CENTER
	}
	
	public Toolbar() {
		super();

		instance = this;

		height = btnInventory.height();
	}

	@Override
	public synchronized void destroy() {
		super.destroy();
		if (instance == this) instance = null;
	}

	@Override
	protected void createChildren() {

		add(btnSwap = new SlotSwapTool(128, 0, 21, 23));

		btnQuick = new QuickslotTool[QuickSlot.MAX_SIZE];
		for (int i = 0; i < btnQuick.length; i++){
			add( btnQuick[i] = new QuickslotTool(64, 0, 22, 24, i) );
		}

		//hidden button for quickslot selector keybind
		add(new Button(){
			@Override
			protected void onClick() {
				if (QuickSlotButton.targetingSlot != -1){
					TrajectoryPreview.fireAgain( QuickSlotButton.aimCell( QuickSlotButton.targetingSlot ) );
					return;
				}

				if (Dungeon.hero != null && Dungeon.hero.ready && !GameScene.cancel()) {

					//칸이 많으면 고르기 어려우므로 지금 보이는 페이지가 든 여섯 칸만 보여 준다
					int first = shownSet * pagesAtOnce * QuickSlot.PAGE_SIZE / QuickSlot.MIN_SIZE * QuickSlot.MIN_SIZE;
					String[] slotNames = new String[Math.min(QuickSlot.MIN_SIZE, QuickSlotButton.lastVisible - first)];
					Image[] slotIcons = new Image[slotNames.length];
					for (int i = 0; i < slotNames.length; i++){
						int slot = first + i;
						Item item = Dungeon.quickslot.getItem(slot);

						if (item != null && !Dungeon.quickslot.isPlaceholder(slot) &&
								(!Dungeon.hero.belongings.lostInventory() || item.keptThroughLostInventory())){
							slotNames[i] = Messages.titleCase(item.name());
							slotIcons[i] = new ItemSprite(item);
						} else {
							slotNames[i] = Messages.get(Toolbar.class, "quickslot_assign");
							slotIcons[i] = new ItemSprite(ItemSpriteSheet.SOMETHING);
						}
					}

					String info = "";
					if (ControllerHandler.controllerActive){
						info += KeyBindings.getKeyName(KeyBindings.getFirstKeyForAction(GameAction.LEFT_CLICK, true)) + ": " + Messages.get(Toolbar.class, "quickslot_select") + "\n";
						info += KeyBindings.getKeyName(KeyBindings.getFirstKeyForAction(GameAction.RIGHT_CLICK, true)) + ": " + Messages.get(Toolbar.class, "quickslot_assign") + "\n";
						info += KeyBindings.getKeyName(KeyBindings.getFirstKeyForAction(GameAction.BACK, true)) + ": " + Messages.get(Toolbar.class, "quickslot_cancel");
					} else {
						info += Messages.get(WndKeyBindings.class, VDAction.LEFT_CLICK.name()) + ": " + Messages.get(Toolbar.class, "quickslot_select") + "\n";
						info += Messages.get(WndKeyBindings.class, VDAction.RIGHT_CLICK.name()) + ": " + Messages.get(Toolbar.class, "quickslot_assign") + "\n";
						info += KeyBindings.getKeyName(KeyBindings.getFirstKeyForAction(GameAction.BACK, false)) + ": " + Messages.get(Toolbar.class, "quickslot_cancel");
					}

					Game.scene().addToFront(new RadialMenu(Messages.get(Toolbar.class, "quickslot_prompt"), info, slotNames, slotIcons) {
						@Override
						public void onSelect(int idx, boolean alt) {
							int slot = first + idx;
							Item item = Dungeon.quickslot.getItem(slot);

							if (item == null || Dungeon.quickslot.isPlaceholder(slot)
									|| (Dungeon.hero.belongings.lostInventory() && !item.keptThroughLostInventory())
									|| alt){
								//TODO would be nice to use a radial menu for this too
								// Also a bunch of code could be moved out of here into subclasses of RadialMenu
								GameScene.selectItem(new WndBag.ItemSelector() {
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
											QuickSlotButton.set(slot, item);
										}
									}
								});
							} else {

								if (item.useAndAim(Dungeon.hero)) {
									QuickSlotButton.useTargeting(slot);
								}
							}
							super.onSelect(idx, alt);
						}
					});
				}
			}

			@Override
			public GameAction keyAction() {
				if (btnWait.active) return VDAction.QUICKSLOT_SELECTOR;
				else				return null;
			}
		});
		
		add(btnWait = new Tool(24, 0, 20, 26) {
			@Override
			protected void onClick() {
				if (Dungeon.hero != null &&  Dungeon.hero.ready && !GameScene.cancel()) {
					examining = false;
					Dungeon.hero.rest(false);
					coach( btnWait, "rest" );
				}
			}
			
			@Override
			public GameAction keyAction() {
				return VDAction.WAIT;
			}

			@Override
			public GameAction secondaryTooltipAction() {
				return VDAction.WAIT_OR_PICKUP;
			}

			@Override
			protected String hoverText() {
				return Messages.titleCase(Messages.get(WndKeyBindings.class, "wait"));
			}

			protected boolean onLongClick() {
				if (Dungeon.hero != null && Dungeon.hero.ready && !GameScene.cancel()) {
					examining = false;
					Dungeon.hero.rest(true);
				}
				return true;
			}
		});
		btnWait.icon( 176, 0, 16, 16 );

		//hidden button for rest keybind
		add(new Button(){
			@Override
			protected void onClick() {
				if (Dungeon.hero != null && Dungeon.hero.ready && !GameScene.cancel()) {
					examining = false;
					Dungeon.hero.rest(true);
				}
			}

			@Override
			public GameAction keyAction() {
				if (btnWait.active) return VDAction.REST;
				else				return null;
			}
		});

		//hidden button for wait / pickup keybind
		add(new Button(){
			@Override
			protected void onClick() {
				if (Dungeon.hero != null && Dungeon.hero.ready && !GameScene.cancel()) {
					if (Dungeon.hero.actUnderfoot()) return;
					boolean somethingUnderfoot = Dungeon.level.heaps.get(Dungeon.hero.pos) != null || Dungeon.hero.canSelfTrample();
					Dungeon.hero.waitOrPickup = true;
					if (somethingUnderfoot
						&& Dungeon.hero.handle(Dungeon.hero.pos)){
						Dungeon.hero.next();
					} else {
						examining = false;
						Dungeon.hero.rest(false);
					}
				}
			}

			protected boolean onLongClick() {
				if (Dungeon.hero != null && Dungeon.hero.ready && !GameScene.cancel()) {
					examining = false;
					Dungeon.hero.rest(true);
				}
				return true;
			}

			@Override
			public GameAction keyAction() {
				if (btnWait.active) return VDAction.WAIT_OR_PICKUP;
				else				return null;
			}
		});
		
		add(btnSearch = new Tool(44, 0, 20, 26) {
			@Override
			protected void onClick() {
				if (Dungeon.hero != null && Dungeon.hero.ready) {
					if (!examining && !GameScene.cancel()) {
						GameScene.selectCell(informer);
						examining = true;
					} else if (examining) {
						informer.onSelect(null);
						Dungeon.hero.search(true);
					}
				}
			}
			
			@Override
			public GameAction keyAction() {
				return VDAction.EXAMINE;
			}

			@Override
			protected String hoverText() {
				return Messages.titleCase(Messages.get(WndKeyBindings.class, "examine"));
			}
			
			@Override
			protected boolean onLongClick() {
				Dungeon.hero.search(true);
				return true;
			}
		});
		btnSearch.icon( 192, 0, 16, 16 );
		
		add(btnInventory = new Tool(0, 0, 24, 26) {
			private CurrencyIndicator ind;

			@Override
			protected void onClick() {
				if (Dungeon.hero != null && (Dungeon.hero.ready || !Dungeon.hero.isAlive())) {
					if (VDSettings.interfaceSize() == 2) {
						GameScene.toggleInvPane();
						bagOpened = !GameScene.invPaneShown();
					} else {
						if (!GameScene.cancel()) {
							GameScene.show(new WndBag(Dungeon.hero.belongings.backpack));
							bagOpened = true;
						}
					}
				}
			}
			
			@Override
			public GameAction keyAction() {
				return VDAction.INVENTORY;
			}

			@Override
			public GameAction secondaryTooltipAction() {
				return VDAction.INVENTORY_SELECTOR;
			}

			@Override
			protected String hoverText() {
				return Messages.titleCase(Messages.get(WndKeyBindings.class, "inventory"));
			}
			
			@Override
			protected boolean onLongClick() {
				GameScene.show(new WndQuickBag(null));
				return true;
			}

			@Override
			protected void createChildren() {
				super.createChildren();
				ind = new CurrencyIndicator();
				add(ind);
			}

			@Override
			protected void layout() {
				super.layout();
				ind.fill(this);
				bringToFront(ind);
			}
		});
		btnInventory.icon( 160, 0, 16, 16 );

		//hidden button for inventory selector keybind
		add(new Button(){
			@Override
			protected void onClick() {
				if (Dungeon.hero != null && Dungeon.hero.ready && !GameScene.cancel()) {
					ArrayList<Bag> bags = Dungeon.hero.belongings.getBags();
					String[] names = new String[bags.size()];
					Image[] images = new Image[bags.size()];
					for (int i = 0; i < bags.size(); i++){
						names[i] = Messages.titleCase(bags.get(i).name());
						images[i] = new ItemSprite(bags.get(i));
					}
					String info = "";
					if (ControllerHandler.controllerActive){
						info += KeyBindings.getKeyName(KeyBindings.getFirstKeyForAction(GameAction.LEFT_CLICK, true)) + ": " + Messages.get(Toolbar.class, "container_select") + "\n";
						info += KeyBindings.getKeyName(KeyBindings.getFirstKeyForAction(GameAction.BACK, true)) + ": " + Messages.get(Toolbar.class, "container_cancel");
					} else {
						info += Messages.get(WndKeyBindings.class, VDAction.LEFT_CLICK.name()) + ": " + Messages.get(Toolbar.class, "container_select") + "\n";
						info += KeyBindings.getKeyName(KeyBindings.getFirstKeyForAction(GameAction.BACK, false)) + ": " + Messages.get(Toolbar.class, "container_cancel");
					}

					Game.scene().addToFront(new RadialMenu(Messages.get(Toolbar.class, "container_prompt"), info, names, images){
						@Override
						public void onSelect(int idx, boolean alt) {
							super.onSelect(idx, alt);
							Bag bag = bags.get(idx);
							ArrayList<Item> items = (ArrayList<Item>) bag.items.clone();

							for(Item i : bag.items){
								if (i instanceof Bag) items.remove(i);
								if (Dungeon.hero.belongings.lostInventory() && !i.keptThroughLostInventory()) items.remove(i);
							}

							if (idx == 0){
								Belongings b = Dungeon.hero.belongings;
								if (b.ring() != null) items.add(0, b.ring());
								if (b.misc() != null) items.add(0, b.misc());
								if (b.artifact() != null) items.add(0, b.artifact());
								if (b.armor() != null) items.add(0, b.armor());
								if (b.weapon() != null) items.add(0, b.weapon());
							}

							if (items.size() == 0){
								GameScene.show(emptyBagWindow(bag));
								return;
							}

							String[] itemNames = new String[items.size()];
							Image[] itemIcons = new Image[items.size()];
							for (int i = 0; i < items.size(); i++){
								itemNames[i] = Messages.titleCase(items.get(i).name());
								itemIcons[i] = new ItemSprite(items.get(i));
							}

							String info = "";
							if (ControllerHandler.controllerActive){
								info += KeyBindings.getKeyName(KeyBindings.getFirstKeyForAction(GameAction.LEFT_CLICK, true)) + ": " + Messages.get(Toolbar.class, "item_select") + "\n";
								info += KeyBindings.getKeyName(KeyBindings.getFirstKeyForAction(GameAction.RIGHT_CLICK, true)) + ": " + Messages.get(Toolbar.class, "item_use") + "\n";
								info += KeyBindings.getKeyName(KeyBindings.getFirstKeyForAction(GameAction.BACK, true)) + ": " + Messages.get(Toolbar.class, "item_cancel");
							} else {
								info += Messages.get(WndKeyBindings.class, VDAction.LEFT_CLICK.name()) + ": " + Messages.get(Toolbar.class, "item_select") + "\n";
								info += Messages.get(WndKeyBindings.class, VDAction.RIGHT_CLICK.name()) + ": " + Messages.get(Toolbar.class, "item_use") + "\n";
								info += KeyBindings.getKeyName(KeyBindings.getFirstKeyForAction(GameAction.BACK, false)) + ": " + Messages.get(Toolbar.class, "item_cancel");
							}

							Game.scene().addToFront(new RadialMenu(Messages.get(Toolbar.class, "item_prompt"), info, itemNames, itemIcons){
								@Override
								public void onSelect(int idx, boolean alt) {
									super.onSelect(idx, alt);
									Item item = items.get(idx);
									if (alt && item.defaultAction() != null) {
										item.execute(Dungeon.hero);
									} else {
										InventoryPane.clearTargetingSlot();
										Game.scene().addToFront(new WndUseItem(null, item));
									}
								}
							});
						}
					});
				}
			}

			@Override
			public GameAction keyAction() {
				if (btnWait.active) return VDAction.INVENTORY_SELECTOR;
				else				return null;
			}
		});

		add(pickedUp = new PickedUpItem());
	}
	
	@Override
	protected void layout() {

		float right = width;

		int before = pagesAtOnce;
		pagesAtOnce = wide(width - x) ? 2 : 1;
		if (before != pagesAtOnce) shownSet = shownSet * before / pagesAtOnce;
		int[] slots;
		if (VDSettings.quickslotPages() > QuickSlot.MIN_PAGES || PixelScene.uiCamera.width <= SIX_SLOTS_WIDTH){
			if (shownSet >= pages()) shownSet = 0;
			slots = slotsOfPage(shownSet);
			btnSwap.visible = true;
			btnSwap.active = lastEnabled;
			QuickSlotButton.lastVisible = pages() * slots.length;
		} else {
			slots = new int[QuickSlot.MIN_SIZE];
			for (int i = 0; i < slots.length; i++) slots[i] = i;
			btnSwap.visible = btnSwap.active = false;
			btnSwap.setPos(0, PixelScene.uiCamera.height);
			QuickSlotButton.lastVisible = slots.length;
		}

		for (QuickslotTool tool : btnQuick) tool.visible = false;
		QuickslotTool[] shown = new QuickslotTool[slots.length];
		for (int i = 0; i < slots.length; i++){
			shown[i] = btnQuick[slots[i]];
			shown[i].visible = true;
		}
		for (QuickslotTool tool : btnQuick){
			tool.enable(lastEnabled);
			if (!tool.visible) tool.setPos(tool.left(), PixelScene.uiCamera.height);
		}
		int last = shown.length-1;

		if (VDSettings.interfaceSize() > 0){
			btnInventory.setPos(right - btnInventory.width(), y);
			btnWait.setPos(btnInventory.left() - btnWait.width(), y);
			btnSearch.setPos(btnWait.left() - btnSearch.width(), y);

			right = btnSearch.left();
			for(int i = last; i >= 0; i--) {
				if (i == last){
					shown[i].border(0, 2);
					shown[i].frame(106, 0, 19, 24);
				} else if (i == 0){
					shown[i].border(2, 1);
					shown[i].frame(86, 0, 20, 24);
				} else {
					shown[i].border(0, 1);
					shown[i].frame(88, 0, 18, 24);
				}
				shown[i].setPos(right-shown[i].width(), y+2);
				right = shown[i].left();
			}

			if (btnSwap.visible) btnSwap.setPos(right - (btnSwap.width()-2), y+3);

			return;
		}

		for(int i = 0; i <= last; i++) {
			if (i == 0 && !VDSettings.flipToolbar() ||
				i == last && VDSettings.flipToolbar()){
				shown[i].border(0, 2);
				shown[i].frame(106, 0, 19, 24);
			} else if (i == 0 && VDSettings.flipToolbar() ||
					i == last && !VDSettings.flipToolbar()){
				shown[i].border(2, 1);
				shown[i].frame(86, 0, 20, 24);
			} else {
				shown[i].border(0, 1);
				shown[i].frame(88, 0, 18, 24);
			}
		}

		float shift = 0;
		Toolbar.Mode mode;
		try {
			mode = Mode.valueOf(VDSettings.toolbarMode());
		} catch (Exception e){
			Game.reportException(e);
			mode = PixelScene.landscape() ? Mode.GROUP : Mode.SPLIT;
		}
		switch(mode){
			case SPLIT:
				btnWait.setPos(x, y);
				btnSearch.setPos(btnWait.right(), y);

				btnInventory.setPos(right - btnInventory.width(), y);

				float left = 0;

				shown[0].setPos(btnInventory.left() - shown[0].width(), y + 2);
				for (int i = 1; i <= last; i++) {
					shown[i].setPos(shown[i-1].left() - shown[i].width(), y + 2);
					shift = btnSearch.right() - shown[i].left();
				}

				if (btnSwap.visible){
					btnSwap.setPos(shown[last].left() - (btnSwap.width()-2), y+3);
					shift = btnSearch.right() - btnSwap.left();
				}

				break;

			//center = group but.. well.. centered, so all we need to do is pre-emptively set the right side further in.
			case CENTER:
				float toolbarWidth = btnWait.width() + btnSearch.width() + btnInventory.width();
				for(Button slot : btnQuick){
					if (slot.visible) toolbarWidth += slot.width();
				}
				if (btnSwap.visible) toolbarWidth += btnSwap.width()-2;
				right = (width + toolbarWidth)/2;

			case GROUP:
				btnWait.setPos(right - btnWait.width(), y);
				btnSearch.setPos(btnWait.left() - btnSearch.width(), y);
				btnInventory.setPos(btnSearch.left() - btnInventory.width(), y);

				shown[0].setPos(btnInventory.left() - shown[0].width(), y + 2);
				for (int i = 1; i <= last; i++) {
					shown[i].setPos(shown[i-1].left() - shown[i].width(), y + 2);
					shift = -shown[i].left();
				}

				if (btnSwap.visible){
					btnSwap.setPos(shown[last].left() - (btnSwap.width()-2), y+3);
					shift = -btnSwap.left();
				}
				
				break;
		}

		if (shift > 0){
			shift /= 2; //we want to center;
			for (int i = 0; i <= last; i++) {
				shown[i].setPos(shown[i].left()+shift,  shown[i].top());
			}
			if (btnSwap.visible){
				btnSwap.setPos(btnSwap.left()+shift, btnSwap.top());
			}
		}

		right = width;

		if (VDSettings.flipToolbar()) {

			btnWait.setPos( (right - btnWait.right()), y);
			btnSearch.setPos( (right - btnSearch.right()), y);
			btnInventory.setPos( (right - btnInventory.right()), y);

			for(int i = 0; i <= last; i++) {
				shown[i].setPos( right - shown[i].right(), y+2);
			}

			if (btnSwap.visible){
				btnSwap.setPos( right - btnSwap.right(), y+3);
			}

		}

	}

	public static void updateLayout(){
		if (instance != null) instance.layout();
	}

	public static void updatePages(){
		if (instance == null) return;
		QuickSlotButton.refresh();
		instance.layout();
	}

	private static boolean wide( float room ){
		if (VDSettings.interfaceSize() > 0) room -= StatusPane.LARGE_PANE_WIDTH;
		return room >= TWO_PAGES_WIDTH;
	}

	/** 한 페이지에 3칸짜리 페이지가 몇 개 들어가는지. 도구 줄이 없는 화면에서는 화면 폭으로 어림한다 */
	public static int pagesAtOnce(){
		return instance != null ? pagesAtOnce : wide(PixelScene.uiCamera.width) ? 2 : 1;
	}

	/** 지금 화면에서 세는 페이지 수. 6칸씩 보이는 화면에서는 반으로 올림한다 */
	public static int pages(){
		return (VDSettings.quickslotPages() + pagesAtOnce() - 1) / pagesAtOnce();
	}

	public static int minPages(){
		return QuickSlot.MIN_PAGES / pagesAtOnce();
	}

	public static int maxPages(){
		return QuickSlot.MAX_PAGES / pagesAtOnce();
	}

	private static int[] slotsOfPage( int page ){
		int[] slots = new int[pagesAtOnce * QuickSlot.PAGE_SIZE];
		for (int i = 0; i < slots.length; i++) slots[i] = page * slots.length + i;
		return slots;
	}
	
	@Override
	public void update() {
		super.update();
		
		if (lastEnabled != (Dungeon.hero.ready && Dungeon.hero.isAlive())) {
			lastEnabled = (Dungeon.hero.ready && Dungeon.hero.isAlive());
			
			for (Gizmo tool : members.toArray(new Gizmo[0])) {
				if (tool instanceof Tool) {
					((Tool)tool).enable( lastEnabled );
				}
			}
		}
		
		if (!Dungeon.hero.isAlive()) {
			btnInventory.enable(true);
		}
		coach();
	}

	private void coach() {
		if (!examined && !bagOpened) return;
		if (CoachMark.showing() || !Dungeon.hero.ready || !Dungeon.hero.isAlive()
				|| GameScene.awaitingChoice() || GameScene.interfaceBlockingHero() || ReplayStage.active()) return;
		if (examined) {
			examined = false;
			if (coach( btnSearch, "search" )) return;
		}
		if (bagOpened) {
			bagOpened = false;
			coach( btnInventory, "quick_bag" );
		}
	}

	private static boolean coach( Component button, String id ) {
		if (!button.isVisible() || VDSettings.coachMarkSeen( id )) return false;
		CoachMark.showOnce( button, id );
		return true;
	}

	public void alpha( float value ){
		btnWait.alpha( value );
		btnSearch.alpha( value );
		btnInventory.alpha( value );
		for (QuickslotTool tool : btnQuick){
			tool.alpha(value);
		}
		btnSwap.alpha( value );
	}

	public void pickup( Item item, int cell ) {
		pickedUp.reset( item,
			cell,
			btnInventory.centerX(),
			btnInventory.centerY());
	}
	
	private static CellSelector.Listener informer = new CellSelector.Listener() {
		@Override
		public void onSelect( Integer cell ) {
			if (instance != null) {
				instance.examining = false;
				GameScene.examineCell(cell);
				if (cell != null && GameScene.showingWindow()) instance.examined = true;
			}
		}
		@Override
		public String prompt() {
			return Messages.get(Toolbar.class, "examine_prompt");
		}
	};
	
	private static class Tool extends Button {
		
		private static final int BGCOLOR = 0x7B8073;
		
		private Image base;
		private Image icon;
		
		public Tool( int x, int y, int width, int height ) {
			super();

			hotArea.blockLevel = PointerArea.ALWAYS_BLOCK;
			frame(x, y, width, height);
		}

		public void frame( int x, int y, int width, int height) {
			base.frame( x, y, width, height );

			this.width = width;
			this.height = height;
		}

		public void icon( int x, int y, int width, int height){
			if (icon == null) icon = new Image( Chrome.themed(Assets.Interfaces.TOOLBAR) );
			add(icon);

			icon.frame( x, y, width, height);
		}
		
		@Override
		protected void createChildren() {
			super.createChildren();
			
			base = new Image( Chrome.themed(Assets.Interfaces.TOOLBAR) );
			add( base );
		}
		
		@Override
		protected void layout() {
			super.layout();
			
			base.x = x;
			base.y = y;

			if (icon != null){
				icon.x = x + (width()- icon.width())/2f;
				icon.y = y + (height()- icon.height())/2f;
			}
		}

		public void alpha( float value ){
			base.alpha(value);
			if (icon != null) icon.alpha(value);
		}

		@Override
		protected void onPointerDown() {
			base.brightness( 1.4f );
		}
		
		@Override
		protected void onPointerUp() {
			if (active) {
				base.resetColor();
			} else {
				base.tint( BGCOLOR, 0.7f );
			}
		}
		
		public void enable( boolean value ) {
			if (value != active) {
				if (icon != null) icon.alpha( value ? 1f : 0.4f);
				active = value;
			}
		}
	}
	
	private static class QuickslotTool extends Tool {
		
		private QuickSlotButton slot;
		private int borderLeft = 2;
		private int borderRight = 2;
		
		public QuickslotTool( int x, int y, int width, int height, int slotNum ) {
			super( x, y, width, height );

			slot = new QuickSlotButton( slotNum );
			add( slot );
		}

		public void border( int left, int right ){
			borderLeft = left;
			borderRight = right;
			layout();
		}
		
		@Override
		protected void layout() {
			super.layout();
			slot.setRect( x, y, width, height );
			slot.slotMargins(borderLeft, 2, borderRight, 2);
		}

		@Override
		public void alpha(float value) {
			super.alpha(value);
			slot.alpha(value);
		}

		@Override
		public void enable( boolean value ) {
			super.enable( value && visible );
			slot.enable( value && visible );
		}
	}

	public static int shownSet = 0;
	private static int pagesAtOnce = 1;
	public static SlotSwapTool SWAP_INSTANCE;

	public static class SlotSwapTool extends Tool {

		//단추는 십자로 넷으로 나뉜다. 왼쪽 위에는 지금 페이지의 번호, 나머지 셋에는 다음 페이지의 앞 세 아이템
		private static final int CELL = 8;
		private static final int CELL_HEIGHT = 9;
		private static final int[][] ITEM_CELLS = { { 11, 2 }, { 2, 12 }, { 11, 12 } };
		private static final float ITEM_SCALE = 0.45f;

		private BitmapText number;
		private final Image[] icons = new Image[ITEM_CELLS.length];
		private final Item[] items = new Item[ITEM_CELLS.length];

		public SlotSwapTool(int x, int y, int width, int height) {
			super(x, y, width, height);
			SWAP_INSTANCE = this;
		}

		@Override
		public synchronized void destroy() {
			super.destroy();
			if (SWAP_INSTANCE == this) SWAP_INSTANCE = null;
		}

		@Override
		protected void createChildren() {
			super.createChildren();
			number = new BitmapText(PixelScene.pixelFont);
			add(number);
		}

		@Override
		protected void onClick() {
			super.onClick();
			shownSet = (shownSet + 1) % pages();
			updateLayout();
			if (pages() < maxPages()) CoachMark.showOnce( this, "quickslot_pages" );
		}

		@Override
		public GameAction keyAction() {
			return visible ? VDAction.QUICKSLOT_SWAP : null;
		}

		@Override
		protected String hoverText() {
			return Messages.titleCase(Messages.get(WndKeyBindings.class, "quickslot_swap"));
		}

		public void updateVisuals(){
			//부모 생성자가 배치를 부를 때는 아직 이 배열이 없다
			if (icons == null) return;
			number.text(Integer.toString(shownSet + 1));
			number.measure();
			place(number, 2, 2, number.width(), number.baseLine());

			int first = slotsOfPage((shownSet + 1) % pages())[0];
			for (int i = 0; i < icons.length; i++){
				int slot = first + (VDSettings.flipToolbar() ? i : icons.length - 1 - i);
				Item item = Dungeon.quickslot.getItem(slot);
				if (items[i] != item){
					items[i] = item;
					if (icons[i] != null) icons[i].killAndErase();
					icons[i] = null;
					if (item != null) add(icons[i] = new ItemSprite(item));
				}
				if (icons[i] == null) continue;
				icons[i].scale.set(PixelScene.align(ITEM_SCALE));
				place(icons[i], ITEM_CELLS[i][0], ITEM_CELLS[i][1], icons[i].width(), icons[i].height());
			}
			fade(1f);
		}

		private void place(Visual v, int left, int top, float w, float h){
			v.x = x + left + (CELL - w) / 2f;
			v.y = y + top + (CELL_HEIGHT - h) / 2f;
			PixelScene.align(v);
		}

		private void fade(float value){
			if (icons == null) return;
			if (!active) value *= 0.3f;
			number.alpha(value);
			for (int i = 0; i < icons.length; i++){
				if (icons[i] != null) icons[i].alpha(items[i].quantity() == 0 ? value * 0.29f : value);
			}
		}

		@Override
		protected void layout() {
			super.layout();
			updateVisuals();
		}

		@Override
		public void alpha(float value) {
			super.alpha(value);
			fade(value);
		}

		@Override
		public void enable(boolean value) {
			super.enable(value);
			fade(1f);
		}
	}
	
	public static class PickedUpItem extends ItemSprite {
		
		private static final float DURATION = 0.5f;
		
		private float startScale;
		private float startX, startY;
		private float endX, endY;
		private float left;
		
		public PickedUpItem() {
			super();
			
			originToCenter();
			
			active =
			visible =
				false;
		}
		
		public void reset( Item item, int cell, float endX, float endY ) {
			view( item );
			
			active =
			visible =
				true;
			
			PointF tile = DungeonTerrainTilemap.raisedTileCenterToWorld(cell);
			Point screen = Camera.main.cameraToScreen(tile.x, tile.y);
			PointF start = camera().screenToCamera(screen.x, screen.y);
			
			x = this.startX = start.x - width() / 2;
			y = this.startY = start.y - width() / 2;
			
			this.endX = endX - width() / 2;
			this.endY = endY - width() / 2;
			left = DURATION;
			
			scale.set( startScale = Camera.main.zoom / camera().zoom );
			
		}
		
		@Override
		public void update() {
			super.update();
			
			if ((left -= Game.elapsed) <= 0) {
				
				visible =
				active =
					false;
				if (emitter != null) emitter.on = false;
				
			} else {
				float p = left / DURATION;
				scale.set( startScale * (float)Math.sqrt( p ) );
				
				x = startX*p + endX*(1-p);
				y = startY*p + endY*(1-p);
			}
		}
	}

	public static Window emptyBagWindow( Bag bag ) {
		return new WndTitledMessage( new ItemSprite( bag ), Messages.get( Toolbar.class, "container_empty_title" ),
				Messages.get( Toolbar.class, "container_empty" ) );
	}
}
