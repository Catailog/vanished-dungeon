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

import dev.catailog.vanisheddungeon.VDSettings;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.ui.CellTurns;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.GameMath;

public class WndIconChoice extends WndScaffold {

	public static int BTN_SIZE = 20;

	public interface Chosen {
		void onChosen( int index );
	}

	private final String message;
	private final Image[] icons;
	private final String[] names;
	private final int[] turnsLeft;
	private final int[] turnsMax;
	private final String[] blocked;
	private final Chosen chosen;
	private boolean keepOpen = false;

	public WndIconChoice( Image headerIcon, String title, String message, Image[] icons, String[] names, Chosen chosen ) {
		this( headerIcon, title, message, icons, names, null, null, null, chosen );
	}

	//blocked: 고를 수 없는 단추를 눌렀을 때 기록창에 띄울 글. 고를 수 있는 단추는 null
	public WndIconChoice( Image headerIcon, String title, String message, Image[] icons, String[] names,
	                      String[] blocked, Chosen chosen ) {
		this( headerIcon, title, message, icons, names, null, null, blocked, chosen );
	}

	//turnsLeft, turnsMax: 단추마다 남은 턴을 버프 아이콘처럼 보인다(큰 화면은 숫자, 작은 화면은 회색 덮개). 없는 단추는 -1
	public WndIconChoice( Image headerIcon, String title, String message, Image[] icons, String[] names,
	                      int[] turnsLeft, int[] turnsMax, Chosen chosen ) {
		this( headerIcon, title, message, icons, names, turnsLeft, turnsMax, null, chosen );
	}

	private WndIconChoice( Image headerIcon, String title, String message, Image[] icons, String[] names,
	                       int[] turnsLeft, int[] turnsMax, String[] blocked, Chosen chosen ) {
		super();
		this.message = message;
		this.icons = icons;
		this.names = names;
		this.turnsLeft = turnsLeft;
		this.turnsMax = turnsMax;
		this.blocked = blocked;
		this.chosen = chosen;

		header( new IconTitle( headerIcon, title ) );
		layoutWindow();
	}

	//고른 것의 창을 이 창 위에 띄워, 그 창을 닫으면 이 목록으로 돌아온다
	public WndIconChoice keepOpen() {
		keepOpen = true;
		return this;
	}

	@Override
	protected int fixedWidth() {
		return WIDTH_MIN;
	}

	@Override
	protected float layoutBody( int width ) {
		Component body = bodyContent();

		RenderedTextBlock msg = PixelScene.renderTextBlock( message, 6 );
		msg.maxWidth( width );
		msg.setPos( 0, 0 );
		body.add( msg );

		int top = (int)msg.bottom() + 4;
		int perRow = Math.max( 1, (width - 2) / (BTN_SIZE + 4) );
		for (int i = 0; i < icons.length; i++) {
			RedButton button = new ChoiceButton( i );
			body.add( button );

			int column = i % perRow;
			int row = i / perRow;
			int inRow = Math.min( perRow, icons.length - row * perRow );
			int left = 2 + (width - inRow * (BTN_SIZE + 4)) / 2 + column * (BTN_SIZE + 4);
			button.setRect( left, top + row * (BTN_SIZE + 4), BTN_SIZE, BTN_SIZE );
		}
		return top + ((icons.length + perRow - 1) / perRow) * (BTN_SIZE + 4);
	}

	private class ChoiceButton extends RedButton {

		private final int index;
		private Image grey;
		private BitmapText turns;

		ChoiceButton( int index ) {
			super( "" );
			this.index = index;
			icon( fit( icons[index] ) );
			if (why() != null) icon.alpha( 0.3f );
			int left = turnsLeft == null ? -1 : turnsLeft[index];
			if (left < 0) return;
			if (VDSettings.interfaceSize() > 0) {
				turns = new BitmapText( PixelScene.pixelFont );
				CellTurns.label( turns, left );
				add( turns );
			} else {
				grey = new Image( TextureCache.createSolid( 0xCC666666 ) );
				add( grey );
			}
		}

		@Override
		protected void layout() {
			super.layout();
			if (turns != null) {
				turns.x = x + 2;
				turns.y = y + 2;
				PixelScene.align( turns );
			}
			if (grey != null) {
				int max = Math.max( 1, turnsMax[index] );
				float fade = GameMath.gate( 0, (max - turnsLeft[index]) / (float) max, 1 );
				grey.x = icon.x;
				grey.y = icon.y;
				grey.scale.set( icon.width(), (float) Math.ceil( icon.height() * fade ) );
			}
		}

		private String why() {
			return blocked == null ? null : blocked[index];
		}

		private Image fit( Image icon ) {
			float room = BTN_SIZE - 4;
			float longest = Math.max( icon.width(), icon.height() );
			if (longest > room) icon.scale.set( room / longest );
			return icon;
		}

		@Override
		protected void onClick() {
			if (!keepOpen) hide();
			if (why() != null) {
				GLog.w( GLog.HERO, why() );
			} else {
				chosen.onChosen( index );
			}
		}

		@Override
		protected String hoverText() {
			return names[index];
		}
	}
}
