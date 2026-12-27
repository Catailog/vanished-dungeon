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

import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.hero.HeroClass;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.seedscan.Found;
import dev.catailog.vanisheddungeon.seedscan.SeedPeek;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.ui.RoomView;
import dev.catailog.vanisheddungeon.ui.Window;
import dev.catailog.vanisheddungeon.utils.DungeonSeed;

//시드에서 나온 아이템 하나가 있는 방을 보여 준다
public class WndSeedRoom extends Window {

	private static final int WIDTH_L = 160;
	private static final int GAP = 2;
	private static final int DIM = 0xAAAAAA;
	private static final int WARNING = 0xFF6666;

	private static WndSeedRoom last;
	private static int open;

	private final String seedText;
	private final HeroClass hero;
	private final int challenges;
	private final Found one;

	private final RenderedTextBlock status;
	private SeedPeek peek;
	private boolean done;
	private boolean closed;

	public WndSeedRoom( String seedText, HeroClass hero, int challenges, Found one ) {
		super();
		open++;
		this.seedText = seedText;
		this.hero = hero;
		this.challenges = challenges;
		this.one = one;

		int w = WndScaffold.clampWidth( PixelScene.landscape() ? WIDTH_L : WndScaffold.WIDTH_MIN,
				PixelScene.uiCamera.width, chrome.marginHor() );

		IconTitle title = new IconTitle( one.sprite(), Messages.titleCase( one.title() ) );
		title.setRect( 0, 0, w - closeInset(), 0 );
		add( title );

		RenderedTextBlock floor = PixelScene.renderTextBlock( Messages.get( WndSeedScan.class, "floor", one.depth, one.area ), 6 );
		floor.maxWidth( w );
		floor.setPos( 0, title.bottom() + GAP );
		add( floor );
		float bottom = floor.bottom();

		String place = one.where();
		if (!place.isEmpty()) {
			RenderedTextBlock where = PixelScene.renderTextBlock( place, 6 );
			where.hardlight( DIM );
			where.setHightlighting( true, WARNING );
			where.maxWidth( w );
			where.setPos( 0, bottom + GAP );
			add( where );
			bottom = where.bottom();
		}

		status = PixelScene.renderTextBlock( Messages.get( this, "building" ), 6 );
		status.maxWidth( w );
		status.hardlight( DIM );
		status.setPos( 0, bottom + 2 * GAP );
		add( status );

		resize( w, (int) Math.ceil( status.bottom() ) );
	}

	//PixelScene.restoreWindows에서 씀
	public WndSeedRoom() {
		this( last.seedText, last.hero, last.challenges, last.one );
	}

	//이 창이 떠 있는 동안에는 그림이 층을 읽으므로 다른 층을 짓지 않아야 한다
	static boolean isOpen() {
		return open > 0;
	}

	@Override
	public synchronized void update() {
		super.update();
		if (members == null || done) return;

		if (peek == null) peek = new SeedPeek( DungeonSeed.convertFromText( seedText ), hero, challenges, one.depth, one.spot, one.otherBoss );
		if (peek.failed()) {
			peek.stop();
			done = true;
			status.text( Messages.get( this, "failed" ) );
			resize( width, (int) Math.ceil( status.bottom() ) );
		} else if (peek.level() != null && Actor.tryHoldTurns()) {
			try {
				peek.stop();
				done = true;
				showRoom();
			} finally {
				Actor.releaseTurns();
			}
		}
	}

	private void showRoom() {
		float top = status.top();
		RoomView room = new RoomView( peek.level(), one.depth, peek.variance(), peek.area(), one.spot, maxHeight() - top );
		add( room );
		room.fit( width, PixelScene.uiCamera );
		room.setPos( (width - room.width()) / 2f, top );
		status.visible = false;
		resize( width, (int) Math.ceil( room.bottom() ) );
	}

	@Override
	public Class<? extends Window> reopenedAs() {
		last = this;
		return super.reopenedAs();
	}

	@Override
	public void destroy() {
		super.destroy();
		if (closed) return;
		closed = true;
		open--;
		if (peek != null) peek.stop();
	}
}
