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

import dev.catailog.vanisheddungeon.ShatteredPixelDungeon;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.items.EquipableItem;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.rings.Ring;
import dev.catailog.vanisheddungeon.items.scrolls.Scroll;
import dev.catailog.vanisheddungeon.items.trinkets.Trinket;
import dev.catailog.vanisheddungeon.items.wands.Wand;
import dev.catailog.vanisheddungeon.journal.Notes;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.windows.ButtonColumn;
import dev.catailog.vanisheddungeon.windows.ButtonRow;
import dev.catailog.vanisheddungeon.windows.IconTitle;
import dev.catailog.vanisheddungeon.windows.WndBag;
import dev.catailog.vanisheddungeon.windows.WndJournal;
import dev.catailog.vanisheddungeon.windows.WndJournalItem;
import dev.catailog.vanisheddungeon.windows.WndOptions;
import dev.catailog.vanisheddungeon.windows.WndTextInput;
import dev.catailog.vanisheddungeon.windows.WndTitledMessage;
import dev.catailog.vanisheddungeon.windows.WndUseItem;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

//this is contained in its own class as custom notes have a lot of messy window UI logic
public class CustomNoteButton extends IconButton {

	public CustomNoteButton () {
		super(Icons.PLUS.get());

		width = 11;
		height = 11;
	}

	@Override
	protected void onClick() {
		super.onClick();

		if (Notes.getRecords(Notes.CustomRecord.class).size() >= Notes.customRecordLimit()){
			GameScene.show(new WndTitledMessage(Icons.INFO.get(),
					Messages.get(this, "limit_title"),
					Messages.get(this, "limit_text")));
			return;
		}

		GameScene.show(new WndNoteTypeSelect());

	}

	@Override
	protected String hoverText() {
		return Messages.get(this, "title");
	}

	private static WndNoteTypeSelect NOTE_SELECT_INSTANCE;

	private class WndNoteTypeSelect extends WndOptions {

		public WndNoteTypeSelect(){
			super(Icons.SCROLL_COLOR.get(),
					Messages.get(CustomNoteButton.class, "title"),
					Messages.get(CustomNoteButton.class, "desc"),
					Messages.get(CustomNoteButton.class, "new_text"),
					Messages.get(CustomNoteButton.class, "new_floor"),
					Messages.get(CustomNoteButton.class, "new_inv"),
					Messages.get(CustomNoteButton.class, "new_type"));
			NOTE_SELECT_INSTANCE = this;
		}

		@Override
		protected void onSelect(int index) {
			if (index == 0){
				Notes.CustomRecord custom = new Notes.CustomRecord("", "");
				addNote(null, custom,
						Messages.get(CustomNoteButton.class, "new_text"),
						Messages.get(CustomNoteButton.class, "new_text_title"));
			} else if (index == 1){
				GameScene.show(new WndDepthSelect());
			} else if (index == 2){
				GameScene.selectItem(itemSelector);
			} else {
				GameScene.show(new WndItemtypeSelect());
			}
		}

		@Override
		public void hide() {
			//do nothing, prevents window closing when user steps back in note creation process
		}

		@Override
		public void onBackPressed() {
			super.hide(); //actually hide in this case
			NOTE_SELECT_INSTANCE = null;
		}
	}

	private class WndDepthSelect extends WndTitledMessage {

		private RedButton[] buttons;

		public WndDepthSelect(){
			super(new IconTitle(Icons.STAIRS.get(), Messages.get(CustomNoteButton.class, "new_floor")),
					Messages.get(CustomNoteButton.class, "new_floor_prompt"), false);

			layoutWindow();
		}

		@Override
		protected float layoutBody(int width) {
			float natTop = super.layoutBody(width);

			if (buttons == null) {
				ArrayList<RedButton> built = new ArrayList<>();
				for (int i = Statistics.deepestFloor; i > 0; i --){
					int finalI = i;
					RedButton btnDepth = new RedButton(Integer.toString(finalI)){
						@Override
						protected void onClick() {
							addNote(WndDepthSelect.this, new Notes.CustomRecord(finalI, "", ""),
									Messages.get(CustomNoteButton.class, "new_floor"),
									Messages.get(CustomNoteButton.class, "new_floor_title", finalI));
						}
					};
					addToBody(btnDepth);
					built.add(btnDepth);
				}
				buttons = built.toArray(new RedButton[0]);
			}

			//고정 5열. 크기는 layoutBody가 실제로 받은 너비 기준(창 너비에서 양쪽 WndScaffold의 BODY_PAD를 뺀 값).
			//하드코딩된 23px이면 5번째 열 오른쪽 끝이 패딩된 본문을 넘어
			//스크롤 뷰포트에 잘리므로 쓰지 않음
			final int COLGAP = 1;
			final int colWidth = (width - 4*COLGAP) / 5;

			ArrayList<RedButton> row = new ArrayList<>();
			int top = (int)natTop + 2;
			int i = Statistics.deepestFloor;
			float bottom = top;
			for (RedButton btnDepth : buttons){
				if (i % 5 == 0 && !row.isEmpty()){
					bottom = placeDepthRow(row, top, colWidth, COLGAP, width);
					row.clear();
					top += 17;
				}
				row.add(btnDepth);
				i--;
			}
			if (!row.isEmpty()){
				bottom = placeDepthRow(row, top, colWidth, COLGAP, width);
			}

			return bottom;
		}

		private float placeDepthRow(ArrayList<RedButton> row, int top, int colWidth, int gap, int width){
			int rowWidth = row.size()*colWidth + (row.size()-1)*gap;
			int left = (width - rowWidth) / 2;
			for (RedButton b : row){
				b.setRect(left, top, colWidth, 16);
				left += colWidth + gap;
			}
			return top + 16;
		}

	}

	private WndBag.ItemSelector itemSelector = new WndBag.ItemSelector() {

		@Override
		public String textPrompt() {
			return	Messages.get(CustomNoteButton.class, "new_inv_prompt");
		}

		@Override
		public boolean hideAfterSelecting() {
			return false;
		}

		@Override
		public boolean itemSelectable(Item item) {
			if (item instanceof EquipableItem){
				if (item instanceof Ring && Notes.findCustomRecord(item.getClass()) != null){
					return false;
				}
				return item.customNoteID == -1
						|| Notes.findCustomRecord(item.customNoteID) == null;
			} else {
				return Notes.findCustomRecord(item.getClass()) == null;
			}
		}

		@Override
		public void onSelect( Item item ) {
			if (item != null){
				Notes.CustomRecord custom;
				if (item instanceof EquipableItem || item instanceof Wand || item instanceof Trinket) {
					custom = new Notes.CustomRecord(item, "", "");
					custom.assignID();
					item.customNoteID = custom.ID();
				} else {
					custom = new Notes.CustomRecord(item.getClass(), "", "");
					custom.assignID();
				}

				addNote(null, custom,
						Messages.get(CustomNoteButton.class, "new_inv"),
						Messages.get(CustomNoteButton.class, "new_item_title", Messages.titleCase(item.name())));
			}
		}
	};

	private static class WndItemtypeSelect extends WndTitledMessage {

		private final ArrayList<Item> items;

		private ItemButton[] buttons;

		public WndItemtypeSelect() {
			super(new IconTitle(Icons.SCROLL_COLOR.get(), Messages.get(CustomNoteButton.class, "new_type")),
					Messages.get(CustomNoteButton.class, "new_type_prompt"), false);

			items = new ArrayList<>();
			for (Class<?> potionCls : Generator.Category.POTION.classes) {
				items.add((Item) Reflection.newInstance(potionCls));
			}
			for (Class<?> potionCls : Generator.Category.SCROLL.classes) {
				items.add((Item) Reflection.newInstance(potionCls));
			}
			for (Class<?> potionCls : Generator.Category.RING.classes) {
				items.add((Item) Reflection.newInstance(potionCls));
			}
			Collections.sort(items, itemVisualcomparator);

			layoutWindow();
		}

		@Override
		protected float layoutBody(int width) {
			float natTop = super.layoutBody(width);

			if (buttons == null) {
				buttons = new ItemButton[items.size()];
				int i = 0;
				for (Item item : items) {
					ItemButton itemButton = new ItemButton(){
						@Override
						protected void onClick() {
							addNote(WndItemtypeSelect.this, new Notes.CustomRecord(item.getClass(), "", ""),
									Messages.get(CustomNoteButton.class, "new_type"),
									Messages.get(CustomNoteButton.class, "new_item_title", Messages.titleCase(item.name())));
						}
					};
					itemButton.item(item);
					addToBody(itemButton);

					if (Notes.findCustomRecord(item.getClass()) != null){
						itemButton.slot.enable(false);
					}

					buttons[i++] = itemButton;
				}
			}

			final int ICON = 19, GAP = 1, STEP = ICON+GAP;
			int perRow = Math.max(1, (width+1) / STEP);
			int rows = (int) Math.ceil(buttons.length / (float) perRow);

			int top = (int)natTop + 2;
			int placed = 0;

			for (int row = 0; row < rows; row++){
				int rowCount = Math.min(perRow, buttons.length - placed);
				int rowWidth = rowCount*ICON + (rowCount-1)*GAP;
				int left = (width - rowWidth) / 2;

				for (int c = 0; c < rowCount; c++){
					buttons[placed++].setRect(left, top, ICON, ICON);
					left += STEP;
				}
				top += 20;
			}

			return top;
		}
	}

	//items are sorted first sorted potions -> scrolls -> rings, and then based on their sprites.
	private static Comparator<Item> itemVisualcomparator = new Comparator<Item>() {
		@Override
		public int compare(Item i1, Item i2) {
			int i1Idx = i1.image();
			int i2Idx = i2.image();

			if (i1 instanceof Scroll)   i1Idx += 1000;
			if (i1 instanceof Ring)     i1Idx += 2000;

			if (i2 instanceof Scroll)   i2Idx += 1000;
			if (i2 instanceof Ring)     i2Idx += 2000;

			return i1Idx - i2Idx;
		}
	};

	public static class CustomNoteWindow extends WndJournalItem {

		public CustomNoteWindow(final Notes.CustomRecord rec, final Window parentWindow) {
			super(rec.icon(), rec.title(), rec.desc(), false);

			RedButton title = new RedButton( Messages.get(CustomNoteWindow.class, "edit_title") ){
				@Override
				protected void onClick() {
					GameScene.show(new WndTextInput(Messages.get(CustomNoteWindow.class, "edit_title"),
							"",
							rec.title(),
							50,
							false,
							Messages.get(CustomNoteWindow.class, "confirm"),
							Messages.get(CustomNoteWindow.class, "cancel")){
						@Override
						public void onSelect(boolean positive, String text) {
							if (positive && !text.isEmpty()){
								rec.editText(text, rec.desc());
								CustomNoteWindow.this.hide();
								if (parentWindow instanceof WndUseItem){
									WndUseItem newParent = new WndUseItem(((WndUseItem) parentWindow).owner, ((WndUseItem) parentWindow).item);
									GameScene.show(newParent);
									GameScene.show(new CustomNoteWindow(rec, newParent));
								} else {
									GameScene.show(new CustomNoteWindow(rec, parentWindow));
								}
							}
						}
					});
				}
			};

			String editBodyText = rec.desc().isEmpty() ? Messages.get(CustomNoteWindow.class, "add_text") : Messages.get(CustomNoteWindow.class, "edit_text");
			RedButton body = new RedButton(editBodyText){
				@Override
				protected void onClick() {
					GameScene.show(new WndTextInput(editBodyText,
							"",
							rec.desc(),
							500,
							true,
							Messages.get(CustomNoteWindow.class, "confirm"),
							Messages.get(CustomNoteWindow.class, "cancel")){
						@Override
						public void onSelect(boolean positive, String text) {
							if (positive){
								rec.editText(rec.title(), text);
								CustomNoteWindow.this.hide();
								GameScene.show(new CustomNoteWindow(rec, parentWindow));
							}
						}
					});
				}
			};

			RedButton delete = new RedButton( Messages.get(CustomNoteWindow.class, "delete") ){
				@Override
				protected void onClick() {
					GameScene.show(new WndOptions(Icons.WARNING.get(),
							Messages.get(CustomNoteWindow.class, "delete"),
							Messages.get(CustomNoteWindow.class, "delete_warn"),
							Messages.get(CustomNoteWindow.class, "confirm"),
							Messages.get(CustomNoteWindow.class, "cancel")){
						@Override
						protected void onSelect(int index) {
							if (index == 0){
								Notes.remove(rec);
								CustomNoteWindow.this.hide();
								if (parentWindow instanceof WndJournal || parentWindow == null){
									ShatteredPixelDungeon.scene().addToFront(new WndJournal());
								} else if (parentWindow instanceof WndUseItem){
									GameScene.show(new WndUseItem(((WndUseItem) parentWindow).owner, ((WndUseItem) parentWindow).item));
								}
							}
						}
					});
				}
			};

			footer( new ButtonColumn( 16, 1, new ButtonRow( 16, 2, title, body ), delete ), 33 );

			layoutWindow();
		}

		@Override
		protected boolean useHighlighting() {
			return false;
		}
	}

	private static void addNote(Window parentWindow, Notes.CustomRecord note, String promptTitle, String prompttext){
		GameScene.show(new WndTextInput(promptTitle,
				prompttext,
				"",
				50,
				false,
				Messages.get(CustomNoteWindow.class, "confirm"),
				Messages.get(CustomNoteWindow.class, "cancel")){
			@Override
			public void onSelect(boolean positive, String text) {
				if (positive && !text.isEmpty()){
					Notes.add(note);
					note.editText(text, "");
					if (parentWindow != null) {
						parentWindow.hide();
					}
					if (WndBag.INSTANCE != null) {
						WndBag.INSTANCE.hide();
					}
					if (NOTE_SELECT_INSTANCE != null){
						NOTE_SELECT_INSTANCE.onBackPressed();
					}
					hide();
					WndJournal wnd = new WndJournal();
					ShatteredPixelDungeon.scene().addToFront(wnd);
					ShatteredPixelDungeon.scene().addToFront(new CustomNoteWindow(note, wnd));
				}
			}
		});
	}

}
