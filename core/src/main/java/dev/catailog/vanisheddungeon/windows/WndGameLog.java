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

import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.utils.GLogHistory;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;
import java.util.Calendar;

//게임 기록 창. 가장 최근 기록이 맨 아래에 있고, 위로 올리면 지난 기록이 나온다
public class WndGameLog extends WndScaffold {

	private static final int BTN_HEIGHT = 16;
	private static final int TIME_WIDTH = 24;

	//창을 다시 열어도 고른 것이 남는다
	private static int shownTags = -1;
	private static boolean showRealTime = true;
	private static boolean filterOpen = false;

	private final ArrayList<RenderedTextBlock[]> rows = new ArrayList<>();

	public WndGameLog() {
		super();

		header( new IconTitle( Icons.get( Icons.JOURNAL ), Messages.get( this, "title" ) ) );

		Controls controls = new Controls();
		footer( controls, (int) controls.height() );

		long lastDay = -1;
		int lastDepth = Integer.MIN_VALUE;
		for (GLogHistory.Entry e : GLogHistory.entries()) {
			if (!shown( e )) continue;
			Calendar c = Calendar.getInstance();
			c.setTimeInMillis( e.realTime );
			long day = c.get( Calendar.YEAR ) * 1000L + c.get( Calendar.DAY_OF_YEAR );
			if (showRealTime && day != lastDay) {
				addHeading( Messages.get( this, "date", c.get( Calendar.MONTH ) + 1, c.get( Calendar.DAY_OF_MONTH ) ) );
				lastDay = day;
			}
			if (e.depth != lastDepth) {
				addHeading( Messages.get( this, "depth", e.depth ) );
				lastDepth = e.depth;
			}
			String stamp = showRealTime
					? Messages.get( this, "clock", c.get( Calendar.HOUR_OF_DAY ), c.get( Calendar.MINUTE ) )
					: Messages.get( this, "turn", e.turn );
			RenderedTextBlock time = PixelScene.renderTextBlock( stamp, 6 );
			time.hardlight( 0x888888 );
			RenderedTextBlock text = PixelScene.renderTextBlock( e.text, 6 );
			text.hardlight( colour( e ) );
			addToBody( time );
			addToBody( text );
			rows.add( new RenderedTextBlock[]{ time, text } );
		}
		if (rows.isEmpty()) {
			RenderedTextBlock none = PixelScene.renderTextBlock( Messages.get( this, "empty" ), 6 );
			addToBody( none );
			rows.add( new RenderedTextBlock[]{ null, none } );
		}

		layoutWindow();
		scrollBodyToBottom();
	}

	private void addHeading( String text ) {
		RenderedTextBlock h = PixelScene.renderTextBlock( text, 7 );
		h.hardlight( TITLE_COLOR );
		addToBody( h );
		rows.add( new RenderedTextBlock[]{ h } );
	}

	//종류와 주제를 둘 다 켠 기록만 보인다. 종류를 모두 끄면 아무것도 보이지 않는다
	private static boolean shown( GLogHistory.Entry e ) {
		return (e.tags & shownTags & GLogHistory.KIND_MASK) != 0 && (e.tags & shownTags & GLogHistory.TOPIC_MASK) != 0;
	}

	private static int tagColour( GLogHistory.Tag tag ) {
		switch (tag) {
			case GOOD:      return CharSprite.POSITIVE;
			case BAD:       return CharSprite.NEGATIVE;
			case WARNING:   return CharSprite.WARNING;
			case HIGHLIGHT: return CharSprite.NEUTRAL;
			default:        return CharSprite.DEFAULT;
		}
	}

	private static int colour( GLogHistory.Entry e ) {
		switch (e.colour()) {
			case GOOD:      return CharSprite.POSITIVE;
			case BAD:       return CharSprite.NEGATIVE;
			case WARNING:   return CharSprite.WARNING;
			case HIGHLIGHT: return CharSprite.NEUTRAL;
			default:        return CharSprite.DEFAULT;
		}
	}

	@Override
	protected int fixedWidth() {
		return WIDTH_MAX;
	}

	@Override
	protected float layoutBody( int width ) {
		float y = 0;
		for (RenderedTextBlock[] row : rows) {
			if (row.length == 1) {
				row[0].maxWidth( width );
				row[0].setPos( 0, y + (y > 0 ? 3 : 0) );
				y = row[0].bottom() + 2;
			} else {
				float x = 0;
				if (row[0] != null) {
					row[0].setPos( 0, y );
					x = TIME_WIDTH;
				}
				row[1].maxWidth( (int) (width - x) );
				row[1].setPos( x, y );
				y = row[1].bottom() + 2;
			}
		}
		return y;
	}

	private void reopen() {
		hide();
		GameScene.show( new WndGameLog() );
	}

	//창 아래의 단추 줄. 분류를 펼치면 그 위에 분류 단추가 나오고, 누르는 대로 바로 목록에 반영된다.
	//종류 단추는 그 기록의 글자 색으로, 꺼진 단추는 회색으로 보인다
	private class Controls extends Component {

		private static final int CHIP_HEIGHT = 12;
		private static final int COLUMNS = 5;

		//Component의 생성자가 createChildren을 먼저 부르므로 필드 초기화 대신 여기서 만든다
		private ArrayList<RedButton> kinds, topics;
		private ColorBlock divider;
		private RedButton all, filter, time;

		@Override
		protected void createChildren() {
			kinds = new ArrayList<>();
			topics = new ArrayList<>();
			if (filterOpen) {
				for (GLogHistory.Tag tag : GLogHistory.Tag.values()) {
					RedButton chip = chip( tag );
					add( chip );
					(tag.isKind() ? kinds : topics).add( chip );
				}
				divider = new ColorBlock( 1, 1, 0xFF555555 );
				add( divider );
				all = new RedButton( Messages.get( WndGameLog.class, "all" ), 7 ) {
					@Override
					protected void onClick() {
						//주제만 켜고 끄고 위의 종류 다섯은 그대로 둔다. 이미 모두 보이면 모두 꺼서 몇 개만 골라 켜기 쉽게 한다
						int topics = GLogHistory.TOPIC_MASK;
						shownTags = (shownTags & topics) == topics ? shownTags & ~topics : shownTags | topics;
						reopen();
					}
				};
				add( all );
			}
			filter = new RedButton( Messages.get( WndGameLog.class, filterOpen ? "filter_close" : "filter" ), 7 ) {
				@Override
				protected void onClick() {
					filterOpen = !filterOpen;
					reopen();
				}
			};
			add( filter );
			time = new RedButton( Messages.get( WndGameLog.class, showRealTime ? "show_turns" : "show_time" ), 7 ) {
				@Override
				protected void onClick() {
					showRealTime = !showRealTime;
					reopen();
				}
			};
			add( time );
		}

		private RedButton chip( GLogHistory.Tag tag ) {
			RedButton chip = new RedButton( Messages.get( WndGameLog.class, "tag_" + tag.name().toLowerCase() ), 6 ) {
				@Override
				protected void onClick() {
					shownTags ^= tag.bit();
					reopen();
				}
			};
			boolean on = (shownTags & tag.bit()) != 0;
			chip.textColor( on ? (tag.isKind() ? tagColour( tag ) : 0xFFFFFF) : 0x555555 );
			return chip;
		}

		private float groupHeight( int n ) {
			return ((n + COLUMNS - 1) / COLUMNS) * (CHIP_HEIGHT + GAP);
		}

		@Override
		public float height() {
			if (!filterOpen) return BTN_HEIGHT;
			return groupHeight( kinds.size() ) + 3 + groupHeight( topics.size() ) + BTN_HEIGHT + GAP + BTN_HEIGHT;
		}

		private float layoutGroup( ArrayList<RedButton> group, float y ) {
			float w = (width - GAP * (COLUMNS - 1)) / COLUMNS;
			for (int i = 0; i < group.size(); i++) {
				group.get( i ).setRect( x + (i % COLUMNS) * (w + GAP), y + (i / COLUMNS) * (CHIP_HEIGHT + GAP), w, CHIP_HEIGHT );
			}
			return y + groupHeight( group.size() );
		}

		@Override
		protected void layout() {
			float y = this.y;
			if (filterOpen) {
				y = layoutGroup( kinds, y );
				divider.size( width, 1 );
				divider.x = x;
				divider.y = y;
				y = layoutGroup( topics, y + 3 );
				all.setRect( x, y, width, BTN_HEIGHT );
				y += BTN_HEIGHT + GAP;
			}
			float half = (width - GAP) / 2f;
			filter.setRect( x, y, half, BTN_HEIGHT );
			time.setRect( x + half + GAP, y, half, BTN_HEIGHT );
			height = height();
		}
	}
}
