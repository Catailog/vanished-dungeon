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
import dev.catailog.vanisheddungeon.actors.mobs.CoreFlame;
import dev.catailog.vanisheddungeon.actors.mobs.DwarfKing;
import dev.catailog.vanisheddungeon.actors.mobs.Shinobi;
import dev.catailog.vanisheddungeon.actors.mobs.Tengu;
import dev.catailog.vanisheddungeon.items.Gold;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.HeroSelectScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.seedscan.Descent;
import dev.catailog.vanisheddungeon.seedscan.Floor;
import dev.catailog.vanisheddungeon.seedscan.Found;
import dev.catailog.vanisheddungeon.seedscan.SeedScan;
import dev.catailog.vanisheddungeon.seedscan.Want;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.ui.FoundRow;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.ItemCell;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.ui.ScrollingGridPane;
import dev.catailog.vanisheddungeon.ui.Window;
import dev.catailog.vanisheddungeon.utils.DungeonSeed;

import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Image;
import com.watabou.noosa.PointerArea;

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
	//다른 20층 보스를 만났을 때의 20층부터 마지막 층까지. 처음 바꿔 볼 때 짓는다
	private final List<Floor> otherFloors;
	//바꿔 달라고 한 쪽과 지금 보여 주는 쪽. 다 지을 때까지는 서로 다르다
	private boolean askedOther;
	private boolean showsOther;
	//시드 찾기에서 고른 것. 이것이 있는 층과 그 줄을 노랗게 보여 준다
	private final List<Want> wanted;

	//짓는 중이 아니면 null
	private SeedScan scan;
	private int reached;
	private boolean failed;

	private final RenderedTextBlock status;
	private final ScrollingGridPane list;
	//21층이 접혀 있으면 null
	private RedButton btnSwitch;

	public WndSeedScan( String seedText, HeroClass hero, int challenges ) {
		this( seedText, hero, challenges, Collections.emptyList() );
	}

	public WndSeedScan( String seedText, HeroClass hero, int challenges, List<Want> wanted ) {
		this( seedText, hero, challenges, wanted, null );
	}

	//PixelScene.restoreWindows에서 씀
	public WndSeedScan() {
		this( last.seedText, last.hero, last.challenges, last.wanted, last );
		last = null;
	}

	private WndSeedScan( String seedText, HeroClass hero, int challenges, List<Want> wanted, WndSeedScan before ) {
		super();
		this.wanted = wanted;
		this.seedText = seedText;
		this.hero = hero;
		this.challenges = challenges;
		floors = before == null ? new ArrayList<>() : before.floors;
		folded = before == null ? new HashSet<>() : before.folded;
		otherFloors = before == null ? new ArrayList<>() : before.otherFloors;
		askedOther = before != null && before.askedOther;
		showsOther = before != null && before.showsOther;

		int w = WndScaffold.clampWidth( PixelScene.landscape() ? WIDTH_L : WndScaffold.WIDTH_MIN,
				PixelScene.uiCamera.width, chrome.marginHor() );
		int h = maxHeight();
		resize( w, h );

		IconTitle title = new IconTitle( Icons.get( Icons.SEED ), Messages.get( this, "title" ) );
		title.setRect( 0, 0, w - closeInset(), 0 );
		title.onTap( this::foldOrUnfoldAll );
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
		else if (built()) status.text( Messages.get( this, "note" ) );
		else status.text( Messages.get( this, "building", askedOther ? reached : floors.size(), Descent.LAST_FLOOR ) );
	}

	private boolean built() {
		return askedOther ? otherFloors.size() == Descent.LAST_FLOOR - Descent.LAST_ORB_FLOOR + 1 : floors.size() == Descent.LAST_FLOOR;
	}

	@Override
	public synchronized void update() {
		super.update();
		if (members == null || failed) return;
		if (built()) {
			if (askedOther != showsOther) switchBoss();
			return;
		}

		if (scan == null) {
			if (WndSeedRoom.isOpen()) return;
			scan = new SeedScan( DungeonSeed.convertFromText( seedText ), hero, challenges, askedOther );
			reached = 0;
		}

		//지은 층을 다 받기 전에 실패를 먼저 보면 마지막 층들을 놓친다
		boolean broken = scan.failed();
		List<Floor> filling = askedOther ? otherFloors : floors;
		int next = (askedOther ? Descent.LAST_ORB_FLOOR : 1) + filling.size();
		int before = reached;
		Floor floor = scan.poll();
		while (floor != null) {
			reached = floor.depth;
			if (floor.depth >= next) break;
			floor = scan.poll();
		}
		if (floor != null) {
			filling.add( floor );
			if (!askedOther) addFloor( floor );
		} else if (broken) {
			failed = true;
			askedOther = showsOther;
		} else if (reached == before) {
			return;
		}
		if (failed || built()) stopBuilding();
		showStatus();
		//바꿔 볼 쪽을 짓는 동안에는 보던 목록을 그대로 둔다
		if (!askedOther) place();
		enableSwitch();
	}

	//단추가 화면의 같은 자리에 남게 한다
	private void switchBoss() {
		showsOther = askedOther;
		float at = btnSwitch == null ? 0 : list.top() + btnSwitch.top() - list.content().camera.scroll.y;
		boolean open = btnSwitch != null;
		refresh();
		if (open) list.scrollTo( 0, list.top() + btnSwitch.top() - at );
	}

	private void enableSwitch() {
		if (btnSwitch != null) btnSwitch.enable( floors.size() == Descent.LAST_FLOOR && askedOther == showsOther );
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
		btnSwitch = null;
		addLegend();
		for (Floor floor : floors) {
			addFloor( showsOther && floor.depth >= Descent.LAST_ORB_FLOOR ? otherFloors.get( floor.depth - Descent.LAST_ORB_FLOOR ) : floor );
		}
		place();
		list.scrollTo( 0, scrolled );
	}

	//하나라도 접혀 있으면 모두 펼치고, 모두 펼쳐져 있으면 모두 접는다. 아직 짓지 않은 층도 따른다
	private void foldOrUnfoldAll() {
		if (folded.isEmpty()) for (int depth = 1; depth <= Descent.LAST_FLOOR; depth++) folded.add( depth );
		else folded.clear();
		refresh();
		list.scrollTo( 0, 0 );
	}

	private boolean sought( Found one ) {
		for (Want want : wanted) if (want.test( one )) return true;
		return false;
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
		notable.sort( Comparator.comparing( one -> !sought( one ) ) );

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
		for (Found one : floor.found) if (sought( one )) header.highlight();
		list.addRow( header );
		if (!header.open) return;

		if (floor.depth == Descent.LAST_ORB_FLOOR + 1) {
			String dormant = floors.get( Descent.LAST_ORB_FLOOR - 1 ).boss, king = Messages.get( DwarfKing.class, "name" );
			String other = dormant.equals( king ) ? Messages.get( CoreFlame.class, "name" ) : king;
			list.addRow( new TextRow( Messages.get( this, showsOther ? "orb_changed" : "orb_dormant", showsOther ? other : dormant ) ) );
			list.addRow( new SwitchRow( Messages.get( this, "switch_boss", showsOther ? dormant : other ) ) );
		}
		if (floor.boss != null) list.addRow( new TextRow( boss( floor ) ) );
		for (Found one : notable) {
			FoundRow row = new FoundRow( one, one.note(), width ) {
				@Override
				protected void onClick() {
					showRoom( one );
				}
			};
			if (sought( one )) row.highlight();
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
			if (sought( one )) cell.border( WANTED );
			list.addItem( cell );
		}
		if (gold != null) list.addItem( new ItemCell( gold.sprite(), gold.item, coins ) );
		return true;
	}

	//10층과 20층의 보스는 시드가 아니라 제단에서 고른 곡옥과 오브가 정한다.
	//곡옥과 오브의 bossName은 뒤에서 층을 짓는 동안 값이 바뀌므로 쓰지 않는다
	private static String boss( Floor floor ) {
		if (floor.depth == 10) {
			return Messages.get( WndSeedScan.class, "boss_either", Messages.get( Tengu.class, "name" ), Messages.get( Shinobi.class, "name" ) );
		} else if (floor.depth == 20) {
			return Messages.get( WndSeedScan.class, "boss_either", Messages.get( DwarfKing.class, "name" ), Messages.get( CoreFlame.class, "name" ) );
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

	private class SwitchRow extends ScrollingGridPane.Row {

		private final RedButton button;

		SwitchRow( String label ) {
			button = btnSwitch = new RedButton( label, 6 ) {
				@Override
				protected void createChildren() {
					super.createChildren();
					//막지 않아야 단추 위에서 끌어도 목록이 흐른다
					hotArea.blockLevel = PointerArea.NEVER_BLOCK;
				}

				//목록도 같은 누름을 받으므로 줄은 다음 update에서 바꾼다
				@Override
				protected void onClick() {
					askedOther = !showsOther;
					failed = false;
					enableSwitch();
				}
			};
			button.multiline = true;
			button.setSize( WndSeedScan.this.width - 2 * GAP, 0 );
			add( button );
			height = Math.max( ScrollingGridPane.ITEM_SIZE, button.reqHeight() + GAP );
			enableSwitch();
		}

		@Override
		protected void layout() {
			super.layout();
			button.setRect( x + GAP, y, width() - 2 * GAP, height() - GAP );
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
