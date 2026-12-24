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
import dev.catailog.vanisheddungeon.ui.StyledButton;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.utils.GLogHistory;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Locale;

//게임 기록 창. 가장 최근 기록이 맨 아래에 있고, 위로 올리면 지난 기록이 나온다
public class WndGameLog extends WndScaffold {

	private static final int BTN_HEIGHT = 16;
	private static final int TIME_WIDTH = 24;

	//창을 다시 열어도 고른 것이 남는다
	//아무 분류도 고르지 않으면 모두 보인다
	private static int shownTopics = 0;
	private static final int ALL_FLOORS = Integer.MIN_VALUE;
	private static int shownFloor = ALL_FLOORS;
	private static boolean showRealTime = true;

	private final ArrayList<Integer> floors = new ArrayList<>();

	private final ArrayList<Row> rows = new ArrayList<>();

	//글은 색이나 폭을 바꿀 때마다 낱말을 모두 다시 만든다. 줄이 많으므로 색과 폭을 정한 뒤 layoutBody에서 글을 넣는다
	private static class Row {
		private final RenderedTextBlock time;
		private final RenderedTextBlock block;
		private final String text;
		private final boolean heading;

		private Row( RenderedTextBlock time, RenderedTextBlock block, String text, boolean heading ) {
			this.time = time;
			this.block = block;
			this.text = text;
			this.heading = heading;
		}
	}

	public WndGameLog() {
		super();

		header( new IconTitle( Icons.get( Icons.JOURNAL ), Messages.get( this, "title" ) ) );

		ArrayList<GLogHistory.Entry> entries = GLogHistory.entries();
		for (GLogHistory.Entry e : entries) {
			if (!floors.contains( e.depth )) floors.add( e.depth );
		}
		Collections.sort( floors );
		if (!floors.contains( shownFloor )) shownFloor = ALL_FLOORS;

		footer( new Controls() );

		long lastDay = -1;
		int lastDepth = Integer.MIN_VALUE;
		for (GLogHistory.Entry e : entries) {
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
			RenderedTextBlock text = PixelScene.renderTextBlock( 6 );
			text.logStyle( colour( e ) );
			addToBody( time );
			addToBody( text );
			rows.add( new Row( time, text, e.text, false ) );
		}
		if (rows.isEmpty()) {
			RenderedTextBlock none = PixelScene.renderTextBlock( 6 );
			addToBody( none );
			rows.add( new Row( null, none, Messages.get( this, "empty" ), false ) );
		}

		layoutWindow();
		scrollBodyToBottom();
	}

	private void addHeading( String text ) {
		RenderedTextBlock h = PixelScene.renderTextBlock( 7 );
		h.hardlight( TITLE_COLOR );
		addToBody( h );
		rows.add( new Row( null, h, text, true ) );
	}

	private static boolean shown( GLogHistory.Entry e ) {
		return (shownFloor == ALL_FLOORS || e.depth == shownFloor)
				&& (shownTopics == 0 || (e.tags & shownTopics) != 0);
	}

	private static int colour( GLogHistory.Entry e ) {
		switch (e.colour()) {
			case GOOD:      return CharSprite.POSITIVE;
			case BAD:       return CharSprite.NEGATIVE;
			case WARNING:   return CharSprite.WARNING;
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
		for (Row row : rows) {
			float x = 0;
			if (row.heading) {
				if (y > 0) y += 3;
			} else if (row.time != null) {
				row.time.setPos( 0, y );
				x = TIME_WIDTH;
			}
			row.block.text( row.text, (int) (width - x) );
			row.block.setPos( x, y );
			y = row.block.bottom() + 2;
		}
		return y;
	}

	private void reopen() {
		hide();
		GameScene.show( new WndGameLog() );
	}

	private void showFloor( int step ) {
		int i = floors.indexOf( shownFloor );
		if (i == -1) i = step > 0 ? 0 : floors.size() - 1;
		else i = Math.max( 0, Math.min( floors.size() - 1, i + step ) );
		shownFloor = floors.get( i );
		reopen();
	}

	private class Controls extends Component {

		private static final int ARROW_WIDTH = 16;
		private static final int TIME_BTN_WIDTH = 40;

		//Component의 생성자가 createChildren을 먼저 부르므로 필드 초기화 대신 여기서 만든다
		private ArrayList<RedButton> topics;
		private RedButton up, floor, down, time;

		@Override
		protected void createChildren() {
			up = new RedButton( "<", 7 ) {
				@Override
				protected void onClick() {
					showFloor( -1 );
				}
			};
			add( up );
			boolean all = shownFloor == ALL_FLOORS;
			floor = new RedButton( all ? Messages.get( WndGameLog.class, "all_floors" ) : Messages.get( WndGameLog.class, "depth", shownFloor ), 7 ) {
				@Override
				protected void onClick() {
					shownFloor = ALL_FLOORS;
					reopen();
				}
			};
			if (!all) floor.textColor( TITLE_COLOR );
			add( floor );
			down = new RedButton( ">", 7 ) {
				@Override
				protected void onClick() {
					showFloor( 1 );
				}
			};
			add( down );
			up.enable( !floors.isEmpty() && shownFloor != floors.get( 0 ) );
			down.enable( !floors.isEmpty() && shownFloor != floors.get( floors.size() - 1 ) );

			time = new RedButton( Messages.get( WndGameLog.class, showRealTime ? "show_turns" : "show_time" ), 7 ) {
				@Override
				protected void onClick() {
					showRealTime = !showRealTime;
					reopen();
				}
			};
			add( time );

			topics = new ArrayList<>();
			for (GLogHistory.Tag tag : GLogHistory.Tag.TOPICS) {
				RedButton chip = new RedButton( Messages.get( WndGameLog.class, "tag_" + tag.name().toLowerCase( Locale.ENGLISH ) ), 7 ) {
					@Override
					protected void onClick() {
						shownTopics ^= tag.bit();
						reopen();
					}
				};
				if ((shownTopics & tag.bit()) != 0) chip.textColor( TITLE_COLOR );
				topics.add( chip );
				add( chip );
			}
		}

		@Override
		protected void layout() {
			float time = Math.max( TIME_BTN_WIDTH, this.time.reqWidth() );
			this.time.setRect( x + width - time, y, time, BTN_HEIGHT );
			up.setRect( x, y, ARROW_WIDTH, BTN_HEIGHT );
			down.setRect( this.time.left() - GAP - ARROW_WIDTH, y, ARROW_WIDTH, BTN_HEIGHT );
			floor.setRect( up.right() + GAP, y, down.left() - up.right() - 2 * GAP, BTN_HEIGHT );
			StyledButton.fitText( floor );

			//글자가 긴 언어에서는 한 줄에 다 들어가지 않는다
			float widest = 0;
			for (RedButton chip : topics) widest = Math.max( widest, chip.reqWidth() );
			int perRow = topics.size();
			if (perRow * widest + GAP * (perRow - 1) > width) perRow = (perRow + 1) / 2;

			float top = y + BTN_HEIGHT + GAP;
			for (int from = 0; from < topics.size(); from += perRow) {
				int n = Math.min( perRow, topics.size() - from );
				float w = (width - GAP * (n - 1)) / n;
				for (int i = 0; i < n; i++) {
					topics.get( from + i ).setRect( x + i * (w + GAP), top, w, BTN_HEIGHT );
				}
				top += BTN_HEIGHT + GAP;
			}
			height = top - GAP - y;
		}
	}
}
