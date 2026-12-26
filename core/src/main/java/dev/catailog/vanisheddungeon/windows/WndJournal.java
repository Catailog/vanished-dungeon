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

package dev.catailog.vanisheddungeon.windows;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.VDAction;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.mobs.CrystalSpire;
import dev.catailog.vanisheddungeon.actors.mobs.Mimic;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.Pylon;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.GorgonMerchant;
import dev.catailog.vanisheddungeon.items.EnergyCrystal;
import dev.catailog.vanisheddungeon.items.Gold;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.armor.Armor;
import dev.catailog.vanisheddungeon.items.armor.ClassArmor;
import dev.catailog.vanisheddungeon.items.artifacts.Artifact;
import dev.catailog.vanisheddungeon.items.potions.Potion;
import dev.catailog.vanisheddungeon.items.potions.exotic.ExoticPotion;
import dev.catailog.vanisheddungeon.items.rings.Ring;
import dev.catailog.vanisheddungeon.items.scrolls.Scroll;
import dev.catailog.vanisheddungeon.items.trinkets.Trinket;
import dev.catailog.vanisheddungeon.items.wands.WandOfRegrowth;
import dev.catailog.vanisheddungeon.items.wands.WandOfWarding;
import dev.catailog.vanisheddungeon.items.weapon.Weapon;
import dev.catailog.vanisheddungeon.journal.Bestiary;
import dev.catailog.vanisheddungeon.journal.Catalog;
import dev.catailog.vanisheddungeon.journal.Document;
import dev.catailog.vanisheddungeon.journal.Notes;
import dev.catailog.vanisheddungeon.levels.traps.Trap;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.plants.Plant;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.tiles.TerrainFeaturesTilemap;
import dev.catailog.vanisheddungeon.ui.CoachMark;
import dev.catailog.vanisheddungeon.ui.CustomNoteButton;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.QuickRecipe;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.ui.ScrollPane;
import dev.catailog.vanisheddungeon.ui.ScrollingGridPane;
import dev.catailog.vanisheddungeon.ui.ScrollingListPane;
import com.watabou.input.KeyBindings;
import com.watabou.input.KeyEvent;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.Visual;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.RectF;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;

public class WndJournal extends WndTabbed {
	
	public static final int WIDTH_P     = WndScaffold.WIDTH_MIN;
	public static final int HEIGHT_P    = 180;
	
	public static final int WIDTH_L     = 216;
	public static final int HEIGHT_L    = 130;
	
	private static final int ITEM_HEIGHT	= 18;
	
	private GuideTab guideTab;
	private AlchemyTab alchemyTab;
	private NotesTab notesTab;
	private CatalogTab catalogTab;
	
	public static int last_index = 0;

	private static WndJournal INSTANCE = null;
	
	public WndJournal(){

		if (INSTANCE != null){
			INSTANCE.hide();
		}

		int width = clampWidth(PixelScene.landscape() ? WIDTH_L : WIDTH_P);

		resize(width, PixelScene.landscape() ? HEIGHT_L : HEIGHT_P);
		int height = this.height;

		//addTab()이 layout()을 돌리는 setRect()/updateList() 전에 각 pane을 창에 add()해야 함
		//GuideTab/AlchemyTab/NotesTab/CatalogTab은 모두 실제 ScrollPane을 감싸고, 그 ScrollPane이
		//layout() 중에 부모 체인으로 카메라를 찾는데, pane을 먼저 창에 붙이지 않으면 체인이 없음
		notesTab = new NotesTab();
		addTab( new IconTab( Icons.JOURNAL.get() ) {
			protected void select( boolean value ) {
				super.select( value );
				if (value) last_index = 0;
			}

			@Override
			protected String hoverText() {
				return Messages.get(notesTab, "title");
			}
		}, notesTab );
		notesTab.closeInset = closeInset();
		notesTab.setRect(0, 0, width, height);
		notesTab.updateList();

		guideTab = new GuideTab();
		addTab( new IconTab( new ItemSprite(ItemSpriteSheet.MASTERY, null) ) {
			protected void select( boolean value ) {
				super.select( value );
				if (value) last_index = 1;
			}

			@Override
			protected String hoverText() {
				return Messages.get(guideTab, "title");
			}
		}, guideTab );
		guideTab.setRect(0, 0, width, height);
		guideTab.updateList();

		alchemyTab = new AlchemyTab();
		addTab( new IconTab( Icons.ALCHEMY.get() ) {
			protected void select( boolean value ) {
				super.select( value );
				if (value) last_index = 2;
			}

			@Override
			protected String hoverText() {
				return Messages.get(alchemyTab, "title");
			}
		}, alchemyTab );
		alchemyTab.setRect(0, closeRow(), width, height - closeRow());

		catalogTab = new CatalogTab();
		addTab( new IconTab( Icons.CATALOG.get() ) {
			protected void select( boolean value ) {
				super.select( value );
				if (value) last_index = 3;
			}

			@Override
			protected String hoverText() {
				return Messages.get(catalogTab, "title");
			}
		}, catalogTab );
		catalogTab.setRect(0, closeRow(), width, height - closeRow());
		catalogTab.updateList();

		layoutTabs();

		select(last_index);

		INSTANCE = this;
	}

	@Override
	public boolean onSignal(KeyEvent event) {
		if (event.pressed && KeyBindings.getActionForKey( event ) == VDAction.JOURNAL) {
			onBackPressed();
			return true;
		} else {
			return super.onSignal(event);
		}
	}

	@Override
	public void offset(int xOffset, int yOffset) {
		super.offset(xOffset, yOffset);
		guideTab.layout();
		alchemyTab.layout();
		notesTab.layout();
		catalogTab.layout();
	}
	
	public static class GuideTab extends Component {

		private ScrollingListPane list;
		
		@Override
		protected void createChildren() {
			list = new ScrollingListPane();
			add( list );
		}
		
		@Override
		protected void layout() {
			super.layout();
			list.setRect( x, y, width, height);
		}
		
		public void updateList(){
			list.addTitle(Document.ADVENTURERS_GUIDE.title());

			for (String page : Document.ADVENTURERS_GUIDE.pageNames()){
				boolean found = Document.ADVENTURERS_GUIDE.isPageFound(page);
				ScrollingListPane.ListItem item = new ScrollingListPane.ListItem(
						Document.ADVENTURERS_GUIDE.pageSprite(page),
						null,
						found ? Messages.titleCase(Document.ADVENTURERS_GUIDE.pageTitle(page)) : Messages.titleCase(Messages.get( this, "missing" ))
				){
					@Override
					public boolean onClick(float x, float y) {
						if (inside( x, y ) && found) {
							VanishedDungeon.scene().addToFront( new WndStory( Document.ADVENTURERS_GUIDE.pageSprite(page),
									Document.ADVENTURERS_GUIDE.pageTitle(page),
									Document.ADVENTURERS_GUIDE.pageBody(page) ));
							Document.ADVENTURERS_GUIDE.readPage(page);
							return true;
						} else {
							return false;
						}
					}
				};
				if (!found){
					item.hardlight(0x999999);
					item.hardlightIcon(0x999999);
				}
				list.addItem(item);
			}

			list.setRect(x, y, width, height);
		}

	}
	
	public static class AlchemyTab extends Component {
		
		private RedButton[] pageButtons;
		private static final int NUM_BUTTONS = 9;
		private static final int RECIPE_GAP = 3;
		
		private static final int[] sprites = {
				ItemSpriteSheet.SEED_HOLDER,
				ItemSpriteSheet.STONE_HOLDER,
				ItemSpriteSheet.FOOD_HOLDER,
				ItemSpriteSheet.POTION_HOLDER,
				ItemSpriteSheet.SCROLL_HOLDER,
				ItemSpriteSheet.BOMB_HOLDER,
				ItemSpriteSheet.MISSILE_HOLDER,
				ItemSpriteSheet.ELIXIR_HOLDER,
				ItemSpriteSheet.SPELL_HOLDER
		};
		
		public static int currentPageIdx   = 0;
		
		private IconTitle title;
		private RenderedTextBlock body;
		
		private ScrollPane list;
		private ArrayList<QuickRecipe> recipes = new ArrayList<>();
		
		@Override
		protected void createChildren() {
			pageButtons = new RedButton[NUM_BUTTONS];
			for (int i = 0; i < NUM_BUTTONS; i++){
				final int idx = i;
				pageButtons[i] = new RedButton( "" ){
					@Override
					protected void onClick() {
						currentPageIdx = idx;
						updateList();
					}
				};
				if (Document.ALCHEMY_GUIDE.isPageFound(i)) {
					pageButtons[i].icon(new ItemSprite(sprites[i], null));
				} else {
					pageButtons[i].icon(new ItemSprite(ItemSpriteSheet.SOMETHING, null));
					pageButtons[i].enable(false);
				}
				add( pageButtons[i] );
			}
			
			title = new IconTitle();
			title.icon( new ItemSprite(ItemSpriteSheet.ALCH_PAGE));
			title.visible = false;

			body = PixelScene.renderTextBlock(6);
			
			list = new PaddedScroll(new PaddedBody());
			add(list);
		}
		
		@Override
		protected void layout() {
			super.layout();
			
			if (width() >= 180){
				float buttonWidth = width()/pageButtons.length;
				for (int i = 0; i < NUM_BUTTONS; i++) {
					pageButtons[i].setRect(x + i*buttonWidth, y, buttonWidth, ITEM_HEIGHT);
					PixelScene.align(pageButtons[i]);
				}
			} else {
				//for first row
				float buttonWidth = width()/5;
				float y = 0;
				float x = 0;
				for (int i = 0; i < NUM_BUTTONS; i++) {
					pageButtons[i].setRect(this.x + x, this.y + y, buttonWidth, ITEM_HEIGHT);
					PixelScene.align(pageButtons[i]);
					x += buttonWidth;
					if (i == 4){
						y += ITEM_HEIGHT;
						x = 0;
						buttonWidth = width()/4;
					}
				}
			}
			
			list.setRect(x, pageButtons[NUM_BUTTONS-1].bottom() + 1, width,
					height - pageButtons[NUM_BUTTONS-1].bottom() + y - 1);
			
			updateList();
		}
		
		public void updateList() {

			if (currentPageIdx != -1 && !Document.ALCHEMY_GUIDE.isPageFound(currentPageIdx)){
				currentPageIdx = -1;
			}

			for (int i = 0; i < NUM_BUTTONS; i++) {
				if (i == currentPageIdx) {
					pageButtons[i].icon().color(TITLE_COLOR);
				} else {
					pageButtons[i].icon().resetColor();
				}
			}
			
			if (currentPageIdx == -1){
				return;
			}
			
			for (QuickRecipe r : recipes){
				if (r != null) {
					r.killAndErase();
					r.destroy();
				}
			}
			recipes.clear();
			
			Component content = list.content();

			content.clear();

			int contentWidth = (int) width() - 2*WndScaffold.BODY_PAD;

			title.visible = true;
			title.label(Document.ALCHEMY_GUIDE.pageTitle(currentPageIdx));
			title.setRect(0, 0, contentWidth, 10);
			content.add(title);

			body.maxWidth(contentWidth);
			body.text(Document.ALCHEMY_GUIDE.pageBody(currentPageIdx));
			body.setPos(0, title.bottom());
			content.add(body);

			Document.ALCHEMY_GUIDE.readPage(currentPageIdx);

			ArrayList<QuickRecipe> toAdd = QuickRecipe.getRecipes(currentPageIdx);

			float top = body.bottom()+2;
			ArrayList<QuickRecipe> toAddThisRow = new ArrayList<>();
			while (!toAdd.isEmpty()){
				if (toAdd.get(0) == null){
					toAdd.remove(0);
					top += 6;
				}

				//한 줄을 같은 폭의 칸으로 나누므로, 가장 넓은 조합법도 칸마다 간격을 두고 들어갈 만큼만 담는다
				float widest = 0;
				while (!toAdd.isEmpty() && toAdd.get(0) != null){
					float next = Math.max(widest, toAdd.get(0).width());
					if (!toAddThisRow.isEmpty()
							&& (toAddThisRow.size() + 1) * (next + RECIPE_GAP) > contentWidth){
						break;
					}
					widest = next;
					toAddThisRow.add(toAdd.remove(0));
				}

				float cell = contentWidth / (float) toAddThisRow.size();
				for (int i = 0; i < toAddThisRow.size(); i++){
					QuickRecipe r = toAddThisRow.get(i);
					r.setPos(Math.round(i * cell + (cell - r.width()) / 2f), top);
					if (i > 0) {
						ColorBlock spacer = new ColorBlock(1, 16, 0xFF222222);
						spacer.y = top;
						spacer.x = Math.round(i * cell);
						content.add(spacer);
					}
					recipes.add(r);
					content.add(r);
				}

				if (!toAdd.isEmpty() && toAdd.get(0) == null){
					toAdd.remove(0);
				}

				if (!toAdd.isEmpty() && toAdd.get(0) != null) {
					ColorBlock spacer = new ColorBlock(contentWidth, 1, 0xFF222222);
					spacer.y = top + 16;
					spacer.x = 0;
					content.add(spacer);
				}
				top += 17;
				toAddThisRow.clear();
			}
			top -= 1;
			content.setSize(width(), top + 2*WndScaffold.BODY_PAD);
			list.setSize(list.width(), list.height());
			list.scrollTo(0, 0);
		}
	}
	
	private static class NotesTab extends Component {
		
		private ScrollingGridPane grid;
		private CustomNoteButton custom;
		private int closeInset;
		
		@Override
		protected void createChildren() {
			grid = new ScrollingGridPane();
			add(grid);
		}
		
		@Override
		protected void layout() {
			super.layout();
			grid.setRect( x, y, width, height);
		}
		
		private void updateList(){

			grid.addHeader("_" + Messages.get(this, "title") + "_", 9, true);

			grid.addHeader(Messages.get(this, "desc"), 6, true);

			ArrayList<Notes.CustomRecord> customRecs = Notes.getRecords(Notes.CustomRecord.class);

			if (!customRecs.isEmpty()){
				grid.addHeader("_" + Messages.get(this, "custom_notes") + "_ (" + customRecs.size() + "/" + Notes.customRecordLimit() + ")");

				for (Notes.CustomRecord rec : customRecs){
					ScrollingGridPane.GridItem gridItem = new ScrollingGridPane.GridItem(rec.icon()){
						@Override
						public boolean onClick(float x, float y) {
							if (inside(x, y)) {
								GameScene.show(new CustomNoteButton.CustomNoteWindow(rec, WndJournal.INSTANCE));
								return true;
							} else {
								return false;
							}
						}
					};

					Visual secondIcon = rec.secondIcon();
					if (secondIcon != null){
						gridItem.addSecondIcon( secondIcon );
					}

					grid.addItem(gridItem);
				}
			}

			for (int i = Statistics.deepestFloor; i > 0; i--){

				ArrayList<Notes.Record> recs = Notes.getRecords(i);

				if (i == Dungeon.depth) {
					grid.addHeader("_" + Messages.get(this, "floor_header", i) + "_");
				} else {
					grid.addHeader(Messages.get(this, "floor_header", i));
				}
				for( Notes.Record rec : recs){

					ScrollingGridPane.GridItem gridItem = new ScrollingGridPane.GridItem(rec.icon()){
						@Override
						public boolean onClick(float x, float y) {
							if (inside(x, y)) {
								GameScene.show(new WndJournalItem(rec.icon(),
										Messages.titleCase(rec.title()),
										rec.desc()));
								return true;
							} else {
								return false;
							}
						}
					};

					Visual secondIcon = rec.secondIcon();
					if (secondIcon != null){
						gridItem.addSecondIcon( secondIcon );
					}

					grid.addItem(gridItem);
				}
			}

			custom = new CustomNoteButton();
			grid.content().add(custom);
			custom.setPos(width-custom.width()-1-closeInset, 0);

			grid.setRect(x, y, width, height);

		}
		
	}
	
	public static class CatalogTab extends Component{

		private RedButton[] itemButtons;
		private static final int NUM_BUTTONS = 4;

		public static int currentItemIdx   = 0;
		private static float[] scrollPositions = new float[NUM_BUTTONS];
		//직접 접거나 편 묶음(Catalog, Bestiary, Document). 여기 없는 것은 처음 모습대로다
		private static final HashMap<Enum<?>, Boolean> unfolded = new HashMap<>();
		
		//sprite locations
		private static final int EQUIP_IDX = 0;
		private static final int CONSUM_IDX = 1;
		private static final int BESTIARY_IDX = 2;
		private static final int LORE_IDX = 3;

		private ScrollingGridPane grid;
		private ScrollingGridPane.GridHeader title = null;
		private boolean coached = false;
		//지금 화면의 묶음과 펼쳐져 있는지
		private final HashMap<Enum<?>, Boolean> shown = new HashMap<>();
		
		@Override
		protected void createChildren() {
			itemButtons = new RedButton[NUM_BUTTONS];
			for (int i = 0; i < NUM_BUTTONS; i++){
				final int idx = i;
				itemButtons[i] = new RedButton( "" ){
					@Override
					protected void onClick() {
						if (currentItemIdx == idx) {
							foldOrUnfoldAll();
						} else {
							currentItemIdx = idx;
							updateList();
						}
					}
				};
				add( itemButtons[i] );
			}
			itemButtons[EQUIP_IDX].icon(new ItemSprite(ItemSpriteSheet.WEAPON_HOLDER));
			itemButtons[CONSUM_IDX].icon(new ItemSprite(ItemSpriteSheet.POTION_HOLDER));
			itemButtons[BESTIARY_IDX].icon(new ItemSprite(ItemSpriteSheet.MOB_HOLDER));
			itemButtons[LORE_IDX].icon(new ItemSprite(ItemSpriteSheet.DOCUMENT_HOLDER));

			grid = new ScrollingGridPane(){
				@Override
				public synchronized void update() {
					super.update();
					scrollPositions[currentItemIdx] = content.camera.scroll.y;
				}
			};
			add( grid );
		}
		
		@Override
		protected void layout() {
			super.layout();
			
			int perRow = NUM_BUTTONS;
			float buttonWidth = width()/perRow;
			
			for (int i = 0; i < NUM_BUTTONS; i++) {
				itemButtons[i].setRect(x +(i%perRow) * (buttonWidth),
						y + (i/perRow) * (ITEM_HEIGHT ),
						buttonWidth, ITEM_HEIGHT);
				PixelScene.align(itemButtons[i]);
			}
			
			grid.setRect(x,
					itemButtons[NUM_BUTTONS-1].bottom() + 1,
					width,
					height - itemButtons[NUM_BUTTONS-1].height() - 1);
		}
		
		//하나라도 접혀 있으면 모두 펼치고, 모두 펼쳐져 있으면 모두 접는다
		private void foldOrUnfoldAll(){
			boolean unfold = shown.containsValue(false);
			for (Enum<?> group : shown.keySet()){
				unfolded.put(group, unfold);
			}
			scrollPositions[currentItemIdx] = 0;
			updateList();
		}

		//탭이 처음 보일 때 알려야 하므로 만들 때가 아니라 여기서 띄운다
		@Override
		public synchronized void update() {
			super.update();
			if (coached || title == null) return;
			coached = true;
			CoachMark.showOnce( title, "fold_all" );
		}

		public void updateList() {
			
			grid.clear();
			shown.clear();
			
			for (int i = 0; i < NUM_BUTTONS; i++){
				if (i == currentItemIdx){
					itemButtons[i].icon().color(TITLE_COLOR);
				} else {
					itemButtons[i].icon().resetColor();
				}
			}
			
			grid.scrollTo( 0, 0 );

			if (currentItemIdx == EQUIP_IDX) {
				int totalItems = 0;
				int totalSeen = 0;
				for (Catalog catalog : Catalog.equipmentCatalogs){
					totalItems += catalog.totalItems();
					totalSeen += catalog.totalSeen();
				}
				addTitle("title_equipment", totalSeen, totalItems);

				for (Catalog catalog : Catalog.equipmentCatalogs){
					ScrollingGridPane.FoldHeader header = addGroup(catalog, Messages.titleCase(catalog.title()),
							catalog.totalSeen(), catalog.totalItems());
					if (header.open) addGridItems(grid, catalog.items());
				}

			} else if (currentItemIdx == CONSUM_IDX){
				int totalItems = 0;
				int totalSeen = 0;
				for (Catalog catalog : Catalog.consumableCatalogs){
					totalItems += catalog.totalItems();
					totalSeen += catalog.totalSeen();
				}
				addTitle("title_consumables", totalSeen, totalItems);

				for (Catalog catalog : Catalog.consumableCatalogs){
					ScrollingGridPane.FoldHeader header = addGroup(catalog, Messages.titleCase(catalog.title()),
							catalog.totalSeen(), catalog.totalItems());
					if (header.open) addGridItems(grid, catalog.items());
				}

			} else if (currentItemIdx == BESTIARY_IDX){
				int totalItems = 0;
				int totalSeen = 0;
				for (Bestiary bestiary : Bestiary.values()){
					totalItems += bestiary.totalEntities();
					totalSeen += bestiary.totalSeen();
				}
				addTitle("title_bestiary", totalSeen, totalItems);

				ScrollingGridPane.Legend legend = new ScrollingGridPane.Legend();
				for (Bestiary.Grade grade : Bestiary.Grade.values()){
					if (grade == Bestiary.Grade.NORMAL) continue;
					legend.add(grade.color, Messages.titleCase(grade.title()));
				}
				grid.addRow(legend);

				for (Bestiary bestiary : Bestiary.values()){
					ScrollingGridPane.FoldHeader header = addGroup(bestiary, Messages.titleCase(bestiary.title()),
							bestiary.totalSeen(), bestiary.totalEntities());
					if (header.open) addGridEntities(grid, bestiary.entities());
				}

			} else {
				int totalItems = 0;
				int totalSeen = 0;
				for (Document doc : Document.values()){
					if (!doc.isLoreDoc()){
						continue;
					}
					for (String page : doc.pageNames()){
						totalItems++;
						if (doc.isPageFound(page)){
							totalSeen++;
						}
					}
				}
				addTitle("title_lore", totalSeen, totalItems);

				for (Document doc : Document.values()){
					if (!doc.isLoreDoc()){
						continue;
					}
					totalItems = totalSeen = 0;
					for (String page : doc.pageNames()){
						totalItems++;
						if (doc.isPageFound(page)){
							totalSeen++;
						}
					}
					ScrollingGridPane.FoldHeader header = addGroup(doc,
							doc.anyPagesFound() ? Messages.titleCase(doc.title()) : "???", totalSeen, totalItems);
					header.unread( doc.anyPagesUnread() );
					if (header.open) addGridDocuments(grid, doc, header);
				}
			}

			grid.setRect(x, itemButtons[NUM_BUTTONS-1].bottom() + 1, width,
					height - itemButtons[NUM_BUTTONS-1].height() - 1);

			grid.scrollTo(0, scrollPositions[currentItemIdx]);
		}

		private void addTitle( String key, int seen, int total ){
			String name = Messages.get(this, key);
			title = grid.addTitle((seen >= total ? "_" + name + "_" : name) + " (" + ScrollingGridPane.progress(seen, total) + ")", this::foldOrUnfoldAll);
		}

		private ScrollingGridPane.FoldHeader addGroup( Enum<?> group, String title, int seen, int total){
			ScrollingGridPane.FoldHeader header = new ScrollingGridPane.FoldHeader(title, ScrollingGridPane.progress(seen, total), unfolded.getOrDefault(group, true)){
				@Override
				protected void onClick() {
					unfolded.put(group, !open);
					scrollPositions[currentItemIdx] = grid.content().camera.scroll.y;
					updateList();
				}
			};
			if (seen >= total) header.highlight();
			grid.addRow(header);
			shown.put(group, header.open);
			return header;
		}
		
	}

	//seen_hint는 이름을 미리 알리지 않으려고 본 뒤에만 보이는 글이라, 못 본 것에는 쓰지 않는다
	public static String howToGet( Class<?> cls, boolean seen ) {
		String named = seen ? Messages.get(cls, "seen_hint") : Messages.NO_TEXT_FOUND;
		return named.equals(Messages.NO_TEXT_FOUND) ? Messages.get(cls, "discover_hint") : named;
	}

	public static String seenItemDesc( Item item ) {
		String desc = "";
		//some items don't include direct stats, generally when they're not applicable
		if (item instanceof ClassArmor){
			desc += item.desc();
		} else {
			desc += item.info();
		}

		if (Catalog.useCount(item.getClass()) > 1) {
			if (item.isUpgradable() || item instanceof Artifact) {
				desc += "\n\n" + Messages.get(CatalogTab.class, "upgrade_count", Catalog.useCount(item.getClass()));
			} else if (item instanceof Trinket) {
				desc += "\n\n" + Messages.get(CatalogTab.class, "trinket_count", Catalog.useCount(item.getClass()));
			} else if (item instanceof Gold) {
				desc += "\n\n" + Messages.get(CatalogTab.class, "gold_count", Catalog.useCount(item.getClass()));
			} else if (item instanceof EnergyCrystal) {
				desc += "\n\n" + Messages.get(CatalogTab.class, "energy_count", Catalog.useCount(item.getClass()));
			} else {
				desc += "\n\n" + Messages.get(CatalogTab.class, "use_count", Catalog.useCount(item.getClass()));
			}
		}

		return desc + "\n\n" + howToGet(item.getClass(), true);
	}

	//also includes item-like things such as enchantments, glyphs, curses.
	private static void addGridItems( ScrollingGridPane grid, Collection<Class<?>> classes) {
		for (Class<?> itemClass : classes) {

			boolean seen = Catalog.isSeen(itemClass);;
			ItemSprite sprite = null;
			Image secondIcon = null;
			String title = "";
			String desc = "";

			if (Item.class.isAssignableFrom(itemClass)) {

				Item item = (Item) Reflection.newInstance(itemClass);

				if (seen) {
					if (item instanceof Ring) {
						((Ring) item).anonymize();
					} else if (item instanceof Potion) {
						((Potion) item).anonymize();
					} else if (item instanceof Scroll) {
						((Scroll) item).anonymize();
					}
				}

				sprite = new ItemSprite(item.image, seen ? item.glowing() : null);
				if (!seen)  {
					if (item instanceof ExoticPotion){
						sprite.frame(ItemSpriteSheet.POTION_CRIMSON);
					}
					sprite.lightness(0);
					title = "???";
					desc = Messages.get(CatalogTab.class, "not_seen_item");
					desc += "\n\n" + howToGet(item.getClass(), false);
				} else {
					title = Messages.titleCase( item.name() );
					desc = seenItemDesc(item);

					if (item.icon != -1) {
						secondIcon = new Image(Assets.Sprites.ITEM_ICONS);
						secondIcon.frame(ItemSpriteSheet.Icons.film.get(item.icon));
					}
				}

			} else if (Weapon.Enchantment.class.isAssignableFrom(itemClass)){

				Weapon.Enchantment ench = (Weapon.Enchantment) Reflection.newInstance(itemClass);

				if (seen){
					sprite = new ItemSprite(ItemSpriteSheet.WORN_SHORTSWORD, ench.glowing());
					title = Messages.titleCase(ench.name());
					desc = ench.desc() + "\n\n" + howToGet(ench.getClass(), true);
				} else {
					sprite = new ItemSprite(ItemSpriteSheet.WORN_SHORTSWORD);
					sprite.lightness(0f);
					title = "???";
					desc = Messages.get(CatalogTab.class, "not_seen_enchantment");
					desc += "\n\n" + howToGet(ench.getClass(), false);
				}

			} else if (Armor.Glyph.class.isAssignableFrom(itemClass)){

				Armor.Glyph glyph = (Armor.Glyph) Reflection.newInstance(itemClass);

				if (seen){
					sprite = new ItemSprite(ItemSpriteSheet.ARMOR_CLOTH, glyph.glowing());
					title = Messages.titleCase(glyph.name());
					desc = glyph.desc() + "\n\n" + howToGet(glyph.getClass(), true);
				} else {
					sprite = new ItemSprite(ItemSpriteSheet.ARMOR_CLOTH);
					sprite.lightness(0f);
					title = "???";
					desc = Messages.get(CatalogTab.class, "not_seen_glyph");
					desc += "\n\n" + howToGet(glyph.getClass(), false);
				}

			}

			String finalTitle = title;
			String finalDesc = desc;
			ScrollingGridPane.GridItem gridItem = new ScrollingGridPane.GridItem(sprite) {
				@Override
				public boolean onClick(float x, float y) {
					if (inside(x, y)) {
						Image sprite = new ItemSprite();
						sprite.copy(icon);
						if (VanishedDungeon.scene() instanceof GameScene){
							GameScene.show(new WndJournalItem(sprite, finalTitle, finalDesc));
						} else {
							VanishedDungeon.scene().addToFront(new WndJournalItem(sprite, finalTitle, finalDesc));
						}
						return true;
					} else {
						return false;
					}
				}
			};
			if (secondIcon != null){
				gridItem.addSecondIcon(secondIcon);
			}
			if (!seen) {
				gridItem.hardLightBG(2f, 1f, 2f);
			}
			grid.addItem(gridItem);
		}
	}

	public static Mob catalogMob( Class<?> mobClass ) {
		Mob mob = (Mob) Reflection.newInstance(mobClass);

		if (mob instanceof Mimic || mob instanceof Pylon || mob instanceof CrystalSpire
				|| Bestiary.HIDDEN_BOSSES.entities().contains(mobClass)) {
			mob.alignment = Char.Alignment.ENEMY;
		}
		if (mob instanceof GorgonMerchant){
			((GorgonMerchant) mob).showTrueForm();
		}
		if (mob instanceof WandOfWarding.Ward){
			if (mob instanceof WandOfWarding.Ward.WardSentry){
				((WandOfWarding.Ward) mob).upgrade(3);
				((WandOfWarding.Ward) mob).upgrade(3);
				((WandOfWarding.Ward) mob).upgrade(3);
				((WandOfWarding.Ward) mob).upgrade(3);
			} else {
				((WandOfWarding.Ward) mob).upgrade(0);
			}
		}
		return mob;
	}

	public static Image catalogMobIcon( Mob mob ) {
		CharSprite sprite = mob.sprite();
		sprite.idle();

		Image icon = new Image(sprite);

		float[] columns = CharSprite.drawnColumns( icon );
		RectF drawn = icon.frame();
		float uPerPixel = drawn.width() / icon.width();
		drawn.left += columns[0] * uPerPixel;
		drawn.right = drawn.left + columns[1] * uPerPixel;
		icon.frame(drawn);

		if (icon.width() >= 17 || icon.height() >= 17) {
			RectF frame = icon.frame();

			float wShrink = frame.width() * (1f - 17f / icon.width());
			if (wShrink > 0) {
				frame.left += wShrink / 2f;
				frame.right -= wShrink / 2f;
			}
			float hShrink = frame.height() * (1f - 17f / icon.height());
			if (hShrink > 0) {
				frame.top += hShrink / 2f;
				frame.bottom -= hShrink / 2f;
			}
			icon.frame(frame);
		}
		return icon;
	}

	public static String notSeenMobDesc( Mob mob ) {
		String desc;
		if (mob instanceof WandOfRegrowth.Lotus){
			desc = Messages.get(CatalogTab.class, "not_seen_plant");
		} else if (mob.alignment == Char.Alignment.ENEMY){
			desc = Messages.get(CatalogTab.class, "not_seen_enemy");
		} else {
			desc = Messages.get(CatalogTab.class, "not_seen_ally");
		}
		boolean hiddenBoss = Bestiary.HIDDEN_BOSSES.entities().contains(mob.getClass());
		return desc + "\n\n" + (hiddenBoss ? Messages.get(CatalogTab.class, "hidden_boss_hint") : Messages.get(mob, "discover_hint"));
	}

	private static void addGridEntities(ScrollingGridPane grid, Collection<Class<?>> classes) {
		for (Class<?> entityCls : classes){

			boolean seen = Bestiary.isSeen(entityCls);
			Mob mob = null;
			Image icon = null;
			String title = null;
			String desc = null;

			if (Mob.class.isAssignableFrom(entityCls)) {

				mob = catalogMob(entityCls);

				icon = catalogMobIcon(mob);
				boolean hiddenBoss = Bestiary.HIDDEN_BOSSES.entities().contains(entityCls);
				if (seen) {
					title = Messages.titleCase(mob.name());
					desc = mob.description();
					if (hiddenBoss){
						desc += "\n\n" + Messages.get(CatalogTab.class, "encounter", Messages.get(mob, "encounter"));
					}
					if (Bestiary.encounterCount(entityCls) > 1){
						desc += "\n\n" + Messages.get(CatalogTab.class, "enemy_count", Bestiary.encounterCount(entityCls));
					}
				} else {
					icon.lightness(0f);
					title = "???";
					desc = notSeenMobDesc(mob);
				}
			} else if (Trap.class.isAssignableFrom(entityCls)){

				Trap trap = (Trap) Reflection.newInstance(entityCls);
				icon = TerrainFeaturesTilemap.getTrapVisual(trap);

				if (seen) {
					title = Messages.titleCase(trap.name());
					desc = trap.desc();
					if (Bestiary.encounterCount(entityCls) > 1){
						desc += "\n\n" + Messages.get(CatalogTab.class, "trap_count", Bestiary.encounterCount(entityCls));
					}
				} else {
					icon.lightness(0f);
					title = "???";
					desc = Messages.get(CatalogTab.class, "not_seen_trap");
					desc += "\n\n" + Messages.get(trap, "discover_hint");
				}

			} else if (Plant.class.isAssignableFrom(entityCls)){

				Plant plant = (Plant) Reflection.newInstance(entityCls);
				icon = TerrainFeaturesTilemap.getPlantVisual(plant);

				if (seen) {
					title = Messages.titleCase(plant.name());
					desc = plant.desc();
					if (Bestiary.encounterCount(entityCls) > 1){
						desc += "\n\n" + Messages.get(CatalogTab.class, "plant_count", Bestiary.encounterCount(entityCls));
					}
				} else {
					icon.lightness(0f);
					title = "???";
					desc = Messages.get(CatalogTab.class, "not_seen_plant");
					desc += "\n\n" + Messages.get(plant, "discover_hint");
				}

			}

			Mob finalMob = mob;
			String finalTitle = title;
			String finalDesc = desc;
			ScrollingGridPane.GridItem gridItem = new ScrollingGridPane.GridItem(icon) {
				@Override
				public boolean onClick(float x, float y) {
					if (inside(x, y)) {
						Image image;
						if (seen && finalMob != null){
							image = finalMob.sprite();
						} else {
							image = new Image(icon);
						}

						if (VanishedDungeon.scene() instanceof GameScene){
							GameScene.show(new WndJournalItem(image, finalTitle, finalDesc));
						} else {
							VanishedDungeon.scene().addToFront(new WndJournalItem(image, finalTitle, finalDesc));
						}

						return true;
					} else {
						return false;
					}
				}
			};
			if (!seen) {
				gridItem.hardLightBG(2f, 1f, 2f);
			}
			Bestiary.Grade grade = Bestiary.gradeOf(entityCls, mob);
			if (grade != Bestiary.Grade.NORMAL) {
				gridItem.border(grade.color);
			}
			grid.addItem(gridItem);
		}
	};

	private static void addGridDocuments( ScrollingGridPane grid, Document doc, ScrollingGridPane.FoldHeader header ){
		for (String page : doc.pageNames()){

			Image sprite = doc.pageSprite(page);

			boolean seen = doc.isPageFound(page);
			boolean read = doc.isPageRead(page);

			if (!seen){
				sprite.lightness(0f);
			}

			ScrollingGridPane.GridItem gridItem = new ScrollingGridPane.GridItem(sprite) {
				@Override
				public boolean onClick(float x, float y) {
					if (inside(x, y)) {
						Image sprite = new Image(icon);
						if (seen) {
							if (VanishedDungeon.scene() instanceof GameScene){
								GameScene.show(new WndStory(sprite, doc.pageTitle(page), doc.pageBody(page)));
							} else {
								VanishedDungeon.scene().addToFront(new WndStory(sprite, doc.pageTitle(page), doc.pageBody(page)));
							}

							doc.readPage(page);
							hardLightBG(1, 1, 1);
							header.unread( doc.anyPagesUnread() );
						} else {
							if (VanishedDungeon.scene() instanceof GameScene){
								GameScene.show(new WndJournalItem(sprite, "???",
										Messages.get(CatalogTab.class, "not_seen_lore") + "\n\n" + doc.discoverHint()));
							} else {
								VanishedDungeon.scene().addToFront(new WndJournalItem(sprite, "???",
										Messages.get(CatalogTab.class, "not_seen_lore") + "\n\n" + doc.discoverHint()));
							}

						}
						return true;
					} else {
						return false;
					}
				}
			};

			if (seen){
				BitmapText text = new BitmapText(Integer.toString(doc.pageIdx(page)+1), PixelScene.pixelFont);
				text.measure();
				gridItem.addSecondIcon( text );
				if (!read) {
					gridItem.hardLightBG(0.6f, 1f, 2f);
				}
			} else {
				gridItem.hardLightBG(2.2f, 1f, 2.2f);
			}
			grid.addItem(gridItem);
		}
	}

}
