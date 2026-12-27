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

import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.actors.hero.HeroClass;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.journal.Catalog;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.HeroSelectScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.seedscan.Descent;
import dev.catailog.vanisheddungeon.seedscan.Found;
import dev.catailog.vanisheddungeon.seedscan.SeedSearch;
import dev.catailog.vanisheddungeon.seedscan.Want;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.ui.FoundRow;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.ItemCell;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.ui.ScrollingGridPane;
import dev.catailog.vanisheddungeon.ui.StyledButton;
import dev.catailog.vanisheddungeon.ui.Window;
import dev.catailog.vanisheddungeon.utils.DungeonSeed;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

//아이템을 고르면 그것들을 한 판에서 모두 얻을 수 있는 시드를 찾아 준다
public class WndSeedSearch extends Window {

	private static final int WIDTH_L = 160;
	private static final int GAP = 2;
	private static final int BUTTON_HEIGHT = 16;
	private static final int DIM = 0xAAAAAA;
	private static final int DIVIDER = 0xFF7B8073;
	private static final int BAR_ROWS = 2;
	private static final int BAR_ROW_HEIGHT = ScrollingGridPane.ITEM_SIZE + 1;

	//창을 닫았다 열어도 고른 것과 펼친 묶음은 남는다
	private static final List<Want> chosen = new ArrayList<>();
	private static final Set<Catalog> folded = EnumSet.noneOf( Catalog.class );

	private static WndSeedSearch last;
	//조건 창에서 고른 것을 바꾸었는지. 화면을 돌리면 이 창도 새로 만들어지므로 창을 직접 부르지 않는다
	private static boolean changed;

	private final String typed;
	private final HeroClass hero;
	private final int challenges;

	//찾는 중이 아니면 null
	private SeedSearch search;
	//이번에 고른 것으로 지금까지 살펴본 시드 수. 계속 찾으면 이어서 센다
	private int seen;
	//이어서 볼 시드. 임의의 곳에서 시작해 순서대로 본다
	private long next = DungeonSeed.randomSeed();
	private String code;
	private List<Found> found = new ArrayList<>();
	private boolean failed;
	private boolean goOn;

	private final RenderedTextBlock status;
	//고른 아이템. 아래의 목록을 움직여도 늘 보이고, 누르면 고치거나 뺀다
	private final ScrollingGridPane bar;
	private final ColorBlock divider;
	private final ScrollingGridPane list;
	private final List<RedButton> buttons = new ArrayList<>();
	private final float top;

	public WndSeedSearch( String typed, HeroClass hero, int challenges ) {
		super();
		this.typed = typed;
		this.hero = hero;
		this.challenges = challenges;

		int w = WndScaffold.clampWidth( PixelScene.landscape() ? WIDTH_L : WndScaffold.WIDTH_MIN,
				PixelScene.uiCamera.width, chrome.marginHor() );
		resize( w, maxHeight() );

		IconTitle title = new IconTitle( Icons.get( Icons.SEED ), Messages.get( this, "title" ) );
		title.setRect( 0, 0, w - closeInset(), 0 );
		title.onTap( this::foldOrUnfoldAll );
		add( title );
		top = title.bottom() + GAP;

		status = PixelScene.renderTextBlock( 6 );
		status.maxWidth( w );
		status.hardlight( DIM );
		status.setHightlighting( true );
		add( status );

		bar = new ScrollingGridPane();
		add( bar );
		divider = new ColorBlock( w, 1, DIVIDER );
		add( divider );

		list = new ScrollingGridPane();
		add( list );
		refresh();
	}

	//PixelScene.restoreWindows에서 씀
	public WndSeedSearch() {
		this( last.typed, last.hero, last.challenges );
		seen = last.seen;
		next = last.next;
		code = last.code;
		found = last.found;
		failed = last.failed;
		goOn = last.goOn;
		refresh();
	}

	@Override
	public synchronized void update() {
		super.update();
		if (members == null) return;
		if (changed) {
			changed = false;
			forget();
			refresh();
		}
		if (goOn && search == null) {
			if (WndSeedRoom.isOpen()) return;
			search = new SeedSearch( chosen, hero, challenges, next );
		}
		if (search == null) return;

		int now = search.seen();
		if (search.over()) {
			//스레드가 끝나기를 기다려야 실패했는지가 정해진다
			search.stop();
			seen += search.seen();
			next = search.seed();
			failed = search.failed();
			code = search.code();
			found = search.found();
			//찾은 시드도 살펴본 것이다
			if (code != null) {
				seen++;
				next = SeedSearch.after( next );
			}
			endSearch();
			refresh();
		} else {
			status.text( searching( seen + now, search.seed() ) );
		}
	}

	static void add( Want want ) {
		chosen.add( want );
		changed = true;
	}

	static void replace( Want before, Want want ) {
		int index = chosen.indexOf( before );
		if (index < 0 || before == want) return;
		chosen.set( index, want );
		changed = true;
	}

	static void remove( Want want ) {
		if (chosen.remove( want )) changed = true;
	}

	private static Want firstOf( Class<?> type ) {
		for (Want want : chosen) if (want.type == type) return want;
		return null;
	}

	//하나라도 접혀 있으면 모두 펼치고, 모두 펼쳐져 있으면 모두 접는다
	private void foldOrUnfoldAll() {
		if (code != null) return;
		if (folded.isEmpty()) folded.addAll( SeedSearch.choices().keySet() );
		else folded.clear();
		refresh();
		list.scrollTo( 0, 0 );
	}

	private void begin() {
		code = null;
		failed = false;
		goOn = true;
		refresh();
	}

	private void halt() {
		endSearch();
		refresh();
	}

	private void endSearch() {
		goOn = false;
		pause();
	}

	//멈춘 자리를 적어 두어, 다시 찾으면 거기서 이어진다
	private void pause() {
		if (search == null) return;
		search.stop();
		if (!search.over() || code == null) {
			seen += search.seen();
			next = search.seed();
		}
		search = null;
	}

	private void forget() {
		code = null;
		failed = false;
		seen = 0;
		next = DungeonSeed.randomSeed();
	}

	private String searching( int seen, long seed ) {
		return Messages.get( this, "searching", seen, DungeonSeed.convertToCode( seed ) );
	}

	private void refresh() {
		float scrolled = list.content().camera.scroll.y;
		status.text( statusText() );
		listChosen();
		list.clear();
		if (code != null) listFound();
		else listChoices();
		for (RedButton button : buttons) {
			remove( button );
			button.destroy();
		}
		buttons.clear();
		addButtons();
		place();
		list.scrollTo( 0, scrolled );
	}

	private String statusText() {
		if (code != null) {
			String text = Messages.get( this, "found", code, seen );
			for (Found one : found) if (one.depth > Descent.LAST_ORB_FLOOR) return text + "\n" + Messages.get( WndSeedScan.class, "orb_route" );
			return text;
		}
		if (goOn) return searching( seen, next );
		if (failed) return Messages.get( this, "failed" );
		if (seen > 0) return Messages.get( this, "none", seen, DungeonSeed.convertToCode( next ) );
		return "";
	}

	private void listFound() {
		for (Found one : found) {
			String floor = Messages.get( WndSeedScan.class, "floor", one.depth, one.area );
			String note = one.note();
			list.addRow( new FoundRow( one, note.isEmpty() ? floor : floor + ", " + note, width ) {
				@Override
				protected void onClick() {
					if (one.spot >= 0) VanishedDungeon.scene().addToFront( new WndSeedRoom( code, hero, challenges, one ) );
				}
			} );
		}
	}

	private void listChosen() {
		bar.clear();
		if (code != null) return;
		for (Want want : chosen) {
			ItemCell cell = new ItemCell( want.sprite(), want.sample(), 1 ) {
				@Override
				protected void onClick() {
					//찾는 동안에는 고른 것을 바꿀 수 없다
					if (goOn) return;
					VanishedDungeon.scene().addToFront( WndSeedWant.edit( want ) );
				}
			};
			bar.addItem( cell );
		}
	}

	private void listChoices() {
		for (Map.Entry<Catalog, List<Class<?>>> entry : SeedSearch.choices().entrySet()) {
			Catalog catalog = entry.getKey();
			ScrollingGridPane.FoldHeader header = new ScrollingGridPane.FoldHeader( Messages.titleCase( catalog.title() ), "", !folded.contains( catalog ) ) {
				@Override
				protected void onClick() {
					if (!folded.remove( catalog )) folded.add( catalog );
					refresh();
				}
			};
			List<Want> inside = new ArrayList<>();
			for (Want want : chosen) if (entry.getValue().contains( want.type )) inside.add( want );
			if (!inside.isEmpty()) header.highlight();
			List<ItemSprite> icons = new ArrayList<>();
			List<Image> kinds = new ArrayList<>();
			List<BitmapText> levels = new ArrayList<>();
			if (!header.open) {
				for (Want want : inside) {
					Item item = want.sample();
					icons.add( want.sprite() );
					kinds.add( ItemCell.kind( item ) );
					levels.add( ItemCell.level( item ) );
				}
			}
			header.icons( icons, kinds, levels );
			list.addRow( header );
			if (header.open) for (Class<?> cls : entry.getValue()) list.addItem( choice( catalog, cls ) );
		}
	}

	private ItemCell choice( Catalog catalog, Class<?> cls ) {
		Want plain = new Want( cls );
		return new ItemCell( plain.sprite(), plain.sample(), 1 ) {
			@Override
			protected void onClick() {
				//찾는 동안에는 고른 것을 바꿀 수 없다
				if (goOn) return;
				//장신구는 걸 조건이 없고, 한 판에 하나만 얻을 수 있어 둘을 고르면 찾을 수 없다
				if (catalog != Catalog.TRINKETS) {
					//유물은 한 판에 같은 것이 둘 나오지 않으므로 이미 고른 것을 고친다
					Want before = catalog == Catalog.ARTIFACTS ? firstOf( cls ) : null;
					VanishedDungeon.scene().addToFront( before != null ? WndSeedWant.edit( before ) : new WndSeedWant( plain ) );
					return;
				}
				chosen.removeIf( want -> SeedSearch.choices().get( catalog ).contains( want.type ) );
				chosen.add( plain );
				forget();
				refresh();
			}
		};
	}

	private void addButtons() {
		if (code != null) {
			button( Messages.get( HeroSelectScene.class, "scan_seed" ), Icons.MAGNIFY, () -> leaveFor( new WndSeedScan( code, hero, challenges, new ArrayList<>( chosen ) ) ) );
			button( Messages.get( this, "use" ), null, () -> leaveFor( HeroSelectScene.seedInput( code ) ) );
			button( Messages.get( this, "go_on" ), null, this::begin );
			button( Messages.get( this, "again" ), null, () -> {
				forget();
				refresh();
			} );
		} else if (goOn) {
			button( Messages.get( this, "stop" ), null, this::halt );
		} else {
			button( Messages.get( this, seen > 0 ? "go_on" : "start" ), seen > 0 ? null : Icons.MAGNIFY, this::begin ).enable( !chosen.isEmpty() );
			button( Messages.get( HeroSelectScene.class, "custom_seed_clear" ), null, () -> {
				chosen.clear();
				forget();
				refresh();
			} ).enable( !chosen.isEmpty() );
		}
	}

	private RedButton button( String text, Icons icon, Runnable action ) {
		RedButton button = new RedButton( text ) {
			@Override
			protected void onClick() {
				action.run();
			}
		};
		if (icon != null) button.icon( icon.get() );
		buttons.add( button );
		add( button );
		return button;
	}

	private void leaveFor( Window next ) {
		hide();
		VanishedDungeon.scene().addToFront( next );
	}

	private void place() {
		status.setPos( 0, top );
		int perRow = Math.min( 2, buttons.size() );
		int rows = (buttons.size() + perRow - 1) / perRow;
		float buttonW = (width - (perRow - 1) * GAP) / (float) perRow;
		float buttonTop = height - rows * BUTTON_HEIGHT - (rows - 1) * GAP;
		for (int i = 0; i < buttons.size(); i++) {
			buttons.get( i ).setRect( i % perRow * (buttonW + GAP), buttonTop + i / perRow * (BUTTON_HEIGHT + GAP), buttonW, BUTTON_HEIGHT );
		}
		StyledButton.fitText( buttons.toArray( new StyledButton[0] ) );
		float listTop = status.text().isEmpty() ? top : status.bottom() + GAP;
		boolean barShown = code == null && !chosen.isEmpty();
		bar.visible = bar.active = divider.visible = barShown;
		if (barShown) {
			int perRowInBar = (width + 1) / BAR_ROW_HEIGHT;
			int barRows = Math.min( BAR_ROWS, (chosen.size() + perRowInBar - 1) / perRowInBar );
			bar.setRect( 0, listTop, width, barRows * BAR_ROW_HEIGHT );
			divider.x = 0;
			divider.y = bar.bottom() + 1;
			listTop = divider.y + 1 + GAP;
		}
		list.setRect( 0, listTop, width, buttonTop - GAP - listTop );
	}

	@Override
	public Class<? extends Window> reopenedAs() {
		last = this;
		if (search != null) seen += search.seen();
		return super.reopenedAs();
	}

	@Override
	public void onBackPressed() {
		super.onBackPressed();
		if (VanishedDungeon.scene() instanceof HeroSelectScene) VanishedDungeon.scene().addToFront( HeroSelectScene.seedInput( typed ) );
	}

	@Override
	public void destroy() {
		super.destroy();
		if (search != null) search.stop();
		search = null;
	}
}
