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
import dev.catailog.vanisheddungeon.items.ElementalOrb;
import dev.catailog.vanisheddungeon.items.ForgeOrb;
import dev.catailog.vanisheddungeon.items.Gold;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.HeroSelectScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.seedscan.Descent;
import dev.catailog.vanisheddungeon.seedscan.Floor;
import dev.catailog.vanisheddungeon.seedscan.Found;
import dev.catailog.vanisheddungeon.seedscan.SeedScan;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.ui.FoundRow;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.ItemCell;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.ui.ScrollingGridPane;
import dev.catailog.vanisheddungeon.ui.Window;
import dev.catailog.vanisheddungeon.utils.DungeonSeed;

import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Image;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

//시드의 던전을 층마다 접고 펴는 목록으로 보여 준다. 지은 층부터 차례로 나타난다
public class WndSeedScan extends Window {

	private static final int WIDTH_L = 160;
	private static final int GAP = 2;
	private static final int DIM = 0xAAAAAA;
	private static final int WANTED = 0xFF000000 | TITLE_COLOR;

	//화면을 다시 만들어도 이미 본 층과 접은 층은 그대로 이어 보여 준다
	private static WndSeedScan last;

	private final String seedText;
	private final HeroClass hero;
	private final int challenges;
	private final List<Floor> floors;
	private final Set<Integer> folded;
	//시드 찾기에서 고른 것. 이것이 있는 층과 그 줄을 노랗게 보여 준다
	private final Set<Class<?>> wanted;

	//짓는 중이 아니면 null
	private SeedScan scan;
	private boolean failed;

	private final RenderedTextBlock status;
	private final ScrollingGridPane list;

	public WndSeedScan( String seedText, HeroClass hero, int challenges ) {
		this( seedText, hero, challenges, Collections.emptySet() );
	}

	public WndSeedScan( String seedText, HeroClass hero, int challenges, Set<Class<?>> wanted ) {
		this( seedText, hero, challenges, wanted, new ArrayList<>(), new HashSet<>() );
	}

	//PixelScene.restoreWindows에서 씀
	public WndSeedScan() {
		this( last.seedText, last.hero, last.challenges, last.wanted, last.floors, last.folded );
	}

	private WndSeedScan( String seedText, HeroClass hero, int challenges, Set<Class<?>> wanted, List<Floor> floors, Set<Integer> folded ) {
		super();
		this.wanted = wanted;
		this.seedText = seedText;
		this.hero = hero;
		this.challenges = challenges;
		this.floors = floors;
		this.folded = folded;

		int w = WndScaffold.clampWidth( PixelScene.landscape() ? WIDTH_L : WndScaffold.WIDTH_MIN,
				PixelScene.uiCamera.width, chrome.marginHor() );
		int h = maxHeight();
		resize( w, h );

		IconTitle title = new IconTitle( Icons.get( Icons.SEED ), Messages.get( this, "title" ) );
		title.setRect( 0, 0, w - closeInset(), 0 );
		add( title );

		int on = Integer.bitCount( challenges );
		RenderedTextBlock about = PixelScene.renderTextBlock( on == 0 ? seedText : Messages.get( this, "challenges", seedText, on ), 6 );
		about.setHightlighting( false );
		about.maxWidth( w );
		about.setPos( 0, title.bottom() + GAP );
		add( about );

		status = PixelScene.renderTextBlock( 6 );
		status.maxWidth( w );
		status.hardlight( DIM );
		add( status );

		list = new ScrollingGridPane();
		add( list );

		showStatus();
		status.setPos( 0, about.bottom() + GAP );

		float top = status.bottom() + GAP;
		list.setRect( 0, top, w, h - top );
		refresh();
	}

	private void showStatus() {
		if (failed) status.text( Messages.get( this, "failed" ) );
		else if (floors.size() == Descent.LAST_FLOOR) status.text( Messages.get( this, "note" ) );
		else status.text( Messages.get( this, "building", floors.size(), Descent.LAST_FLOOR ) );
	}

	@Override
	public synchronized void update() {
		super.update();
		if (members == null || failed || floors.size() == Descent.LAST_FLOOR) return;

		if (scan == null) {
			if (WndSeedRoom.isOpen()) return;
			scan = new SeedScan( DungeonSeed.convertFromText( seedText ), hero, challenges );
		}

		//지은 층을 다 받기 전에 실패를 먼저 보면 마지막 층들을 놓친다
		boolean broken = scan.failed();
		Floor floor = scan.poll();
		while (floor != null && floor.depth <= floors.size()) floor = scan.poll();
		if (floor != null) {
			floors.add( floor );
			addFloor( floor );
		} else if (broken) {
			failed = true;
		} else {
			return;
		}
		if (failed || floors.size() == Descent.LAST_FLOOR) stopBuilding();
		showStatus();
		place();
	}

	private void stopBuilding() {
		if (scan != null) scan.stop();
		scan = null;
	}

	//그 방을 보여 주려면 층을 다시 지어야 해서, 아직 짓던 것은 그만두었다가 그 창이 닫히면 이어 간다
	private void showRoom( Found one ) {
		if (one.spot < 0) return;
		stopBuilding();
		VanishedDungeon.scene().addToFront( new WndSeedRoom( seedText, hero, challenges, one ) );
	}

	private void place() {
		float top = status.bottom() + GAP;
		list.setRect( 0, top, width, height - top );
	}

	private void refresh() {
		float scrolled = list.content().camera.scroll.y;
		list.clear();
		addLegend();
		for (Floor floor : floors) addFloor( floor );
		place();
		list.scrollTo( 0, scrolled );
	}

	private void addLegend() {
		if (wanted.isEmpty()) return;
		ScrollingGridPane.Legend legend = new ScrollingGridPane.Legend();
		legend.add( WANTED, Messages.get( this, "wanted" ) );
		list.addRow( legend );
	}

	private void addFloor( Floor floor ) {
		List<Found> notable = new ArrayList<>();
		for (Found one : floor.found) if (one.notable()) notable.add( one );
		//접힌 줄에는 앞의 몇 개만 보이므로 찾던 아이템을 앞에 둔다
		notable.sort( Comparator.comparing( one -> !wanted.contains( one.item.getClass() ) ) );

		ScrollingGridPane.FoldHeader header = new ScrollingGridPane.FoldHeader(
				Messages.get( this, "floor", floor.depth, floor.area ), "", !folded.contains( floor.depth ) ) {
			@Override
			protected void onClick() {
				if (!folded.remove( floor.depth )) folded.add( floor.depth );
				refresh();
			}
		};
		List<ItemSprite> icons = new ArrayList<>();
		List<Image> kinds = new ArrayList<>();
		List<BitmapText> levels = new ArrayList<>();
		if (!header.open) for (Found one : notable) {
			icons.add( one.sprite() );
			kinds.add( ItemCell.kind( one.item ) );
			levels.add( ItemCell.level( one.item ) );
		}
		header.icons( icons, kinds, levels );
		for (Found one : floor.found) if (wanted.contains( one.item.getClass() )) header.highlight();
		list.addRow( header );
		if (!header.open) return;

		if (floor.boss != null) list.addRow( new TextRow( boss( floor ) ) );
		for (Found one : notable) {
			FoundRow row = new FoundRow( one, one.note(), width ) {
				@Override
				protected void onClick() {
					showRoom( one );
				}
			};
			if (wanted.contains( one.item.getClass() )) row.highlight();
			list.addRow( row );
		}

		boolean more = addCells( floor, "shop", Found.Place.SHOP );
		more |= addCells( floor, "imp_shop", Found.Place.IMP_SHOP );
		more |= addCells( floor, "others", null );
		if (notable.isEmpty() && !more) list.addRow( new TextRow( Messages.get( this, "nothing" ) ) );
	}

	//따로 보여 주지 않은 것들. shop이 null이면 파는 것을 뺀 나머지이고, 그 층에서만 쓰는 열쇠는 뺀다. 금화는 한 칸에 모은다
	private boolean addCells( Floor floor, String title, Found.Place shop ) {
		List<Found> all = new ArrayList<>();
		Found gold = null;
		int coins = 0;
		for (Found one : floor.found) {
			boolean sold = one.place == Found.Place.SHOP || one.place == Found.Place.IMP_SHOP;
			if (one.notable() || (shop == null ? sold : one.place != shop) || one.isKey()) continue;
			if (one.item instanceof Gold) {
				gold = one;
				coins += one.item.quantity();
			} else {
				all.add( one );
			}
		}
		if (all.isEmpty() && gold == null) return false;
		list.addRowHeader( Messages.get( this, title ) );
		for (Found one : all) {
			ItemCell cell = new ItemCell( one.sprite(), one.item, one.item.quantity() ) {
				@Override
				protected void onClick() {
					showRoom( one );
				}
			};
			if (wanted.contains( one.item.getClass() )) cell.border( WANTED );
			list.addItem( cell );
		}
		if (gold != null) list.addItem( new ItemCell( gold.sprite(), gold.item, coins ) );
		return true;
	}

	//10층과 20층의 보스는 시드가 아니라 제단에서 고른 곡옥과 오브가 정한다
	private static String boss( Floor floor ) {
		if (floor.depth == 10) {
			return Messages.get( WndSeedScan.class, "boss_either", ElementalOrb.Element.EMBER.bossName(), ElementalOrb.Element.RIME.bossName() );
		} else if (floor.depth == 20) {
			return Messages.get( WndSeedScan.class, "boss_either", ForgeOrb.Element.EMBER.bossName(), ForgeOrb.Element.RIME.bossName() );
		}
		return Messages.get( WndSeedScan.class, "boss", floor.boss );
	}

	private class TextRow extends ScrollingGridPane.Row {

		private final RenderedTextBlock text;

		TextRow( String value ) {
			text = PixelScene.renderTextBlock( value, 6 );
			text.hardlight( DIM );
			text.setHightlighting( true );
			text.maxWidth( WndSeedScan.this.width - 2 * GAP );
			add( text );
			height = text.height() + 2 * GAP;
		}

		@Override
		protected void layout() {
			super.layout();
			text.setPos( x + GAP, y + GAP );
			PixelScene.align( text );
		}
	}

	@Override
	public Class<? extends Window> reopenedAs() {
		last = this;
		return super.reopenedAs();
	}

	@Override
	public void onBackPressed() {
		super.onBackPressed();
		if (VanishedDungeon.scene() instanceof HeroSelectScene) VanishedDungeon.scene().addToFront( HeroSelectScene.seedInput( seedText ) );
	}

	@Override
	public void destroy() {
		super.destroy();
		stopBuilding();
	}
}
