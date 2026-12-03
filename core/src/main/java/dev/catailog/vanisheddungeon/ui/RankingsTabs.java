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

import dev.catailog.vanisheddungeon.Chrome;
import dev.catailog.vanisheddungeon.Rankings;
import dev.catailog.vanisheddungeon.TestMode;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.actors.hero.HeroClass;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.HeroSelectScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;
import java.util.List;

public class RankingsTabs extends Component {

	private static final int ROW = 14;
	private static final int ROW_GAP = 2;
	public static final int HEIGHT = ROW * 2 + ROW_GAP;

	//null이면 순위표를 열 때 가장 최근 판의 분류로 정한다
	public static Rankings.Category shownCategory = null;
	//null이면 전체 기록
	public static HeroClass shownClass = null;
	private static HeroClass lastClass = null;

	private ArrayList<TabButton> categories;
	private TabButton all;
	private TabButton byClass;

	@Override
	protected void createChildren() {
		super.createChildren();

		categories = new ArrayList<>();
		for (Rankings.Category category : Rankings.Category.values()) {
			TabButton btn = new CategoryButton( category );
			add( btn );
			categories.add( btn );
		}
		all = new ViewButton( Messages.get( this, "all" ), false );
		add( all );
		byClass = new ViewButton( Messages.get( this, "by_class" ), true );
		add( byClass );
	}

	@Override
	protected void layout() {
		super.layout();

		float left = x;
		for (int i = 0; i < categories.size(); i++) {
			float right = x + (int)(width * (i + 1) / categories.size());
			categories.get( i ).setRect( left, y, right - left - (i < categories.size() - 1 ? 1 : 0), ROW );
			left = right;
		}

		float half = (int)(width / 2);
		all.setRect( x, y + ROW + ROW_GAP, half - 1, ROW );
		byClass.setRect( x + half, y + ROW + ROW_GAP, width - half, ROW );
	}

	public static void reset() {
		shownCategory = null;
		shownClass = null;
	}

	public static List<Rankings.Record> shownRecords() {
		List<Rankings.Record> records = shownClass == null ? Rankings.INSTANCE.top( shownCategory )
				: Rankings.INSTANCE.forClass( shownCategory, shownClass );
		List<Rankings.Record> shown = new ArrayList<>();
		for (Rankings.Record example : TestMode.exampleRankings()) {
			if (Rankings.Category.of( example ) == shownCategory && (shownClass == null || example.heroClass == shownClass)) shown.add( example );
		}
		if (shown.isEmpty()) return records;
		//화면에 들어가는 줄 수까지만 보인다. 저장된 기록은 그대로다
		for (Rankings.Record record : records) {
			if (shown.size() < Rankings.TABLE_SIZE) shown.add( record );
		}
		return shown;
	}

	private static HeroClass firstListed() {
		for (HeroClass cl : HeroClass.values()) {
			if (cl.isListed()) return cl;
		}
		return HeroClass.values()[0];
	}

	private static void show( HeroClass cl ) {
		if (shownClass != cl) {
			shownClass = cl;
			if (cl != null) lastClass = cl;
			VanishedDungeon.seamlessResetScene();
		}
	}

	private static void show( Rankings.Category category ) {
		if (shownCategory != category) {
			shownCategory = category;
			VanishedDungeon.seamlessResetScene();
		}
	}

	private static abstract class TabButton extends StyledButton {

		public TabButton( String label ) {
			super( Chrome.Type.GREY_BUTTON_TR, label, 7 );
		}

		//부모 생성자 뒤에 하위 클래스 필드가 정해지므로 고른 상태는 만든 쪽에서 칠한다
		protected void paint() {
			if (selected()) {
				textColor( Window.TITLE_COLOR );
			} else {
				textColor( 0x999999 );
				bg.brightness( 0.7f );
			}
		}

		protected abstract boolean selected();

		@Override
		protected void onPointerUp() {
			super.onPointerUp();
			if (!selected()) bg.brightness( 0.7f );
		}
	}

	private static class CategoryButton extends TabButton {

		private final Rankings.Category category;

		public CategoryButton( Rankings.Category category ) {
			super( Messages.get( RankingsTabs.class, category.name() ) );
			this.category = category;
			paint();
		}

		@Override
		protected boolean selected() {
			return shownCategory == category;
		}

		@Override
		protected void onClick() {
			if (!selected()) show( category );
		}
	}

	private static class ViewButton extends TabButton {

		private final boolean byClass;

		public ViewButton( String label, boolean byClass ) {
			super( label );
			this.byClass = byClass;
			paint();
		}

		@Override
		protected boolean selected() {
			return (shownClass != null) == byClass;
		}

		@Override
		protected void onClick() {
			if (!selected()) show( byClass ? (lastClass != null ? lastClass : firstListed()) : null );
		}
	}

	public static class HeroStrip extends Component {

		public static final int HEIGHT = 24;
		private static final int BUTTON_WIDTH = 23;
		public static final int WIDTH = BUTTON_WIDTH;
		private static final int GAP = 2;

		//부모 생성자가 createChildren을 먼저 부르므로 필드 초기화로 만들면 아직 null이다
		private ArrayList<HeroButton> buttons;

		@Override
		protected void createChildren() {
			super.createChildren();
			buttons = new ArrayList<>();
			for (HeroClass cl : HeroClass.values()) {
				if (!cl.isListed()) continue;
				HeroButton btn = new HeroButton( cl );
				add( btn );
				buttons.add( btn );
			}
		}

		@Override
		protected void layout() {
			super.layout();
			if (height > HEIGHT) {
				float btnHeight = Math.min( HEIGHT, (height - (buttons.size() - 1) * GAP) / buttons.size() );
				float top = y + (height - (buttons.size() * btnHeight + (buttons.size() - 1) * GAP)) / 2f;
				for (HeroButton btn : buttons) {
					btn.setRect( x, top, width, btnHeight );
					PixelScene.align( btn );
					top += btnHeight + GAP;
				}
				return;
			}
			float btnWidth = Math.min( BUTTON_WIDTH, (width - (buttons.size() - 1) * GAP) / buttons.size() );
			float left = x + (width - (buttons.size() * btnWidth + (buttons.size() - 1) * GAP)) / 2f;
			for (HeroButton btn : buttons) {
				btn.setRect( left, y, btnWidth, HEIGHT );
				PixelScene.align( btn );
				left += btnWidth + GAP;
			}
		}

		private static class HeroButton extends TitleButton {

			private final HeroClass cl;

			HeroButton( HeroClass cl ) {
				super( "", HeroSelectScene.heroIcon( cl ) );
				this.cl = cl;
			}

			@Override
			public void update() {
				super.update();
				icon().brightness( cl == shownClass ? 1f : 0.6f );
			}

			@Override
			protected void onClick() {
				super.onClick();
				show( cl );
			}

			@Override
			protected String hoverText() {
				return Messages.titleCase( cl.title() );
			}
		}
	}
}
