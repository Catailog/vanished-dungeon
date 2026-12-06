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
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import com.watabou.input.GameAction;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.ui.Component;

public class Toast extends Component {

	private static final float MARGIN_HOR	= 2;
	private static final float MARGIN_VER	= 2;
	//닫기 단추를 잘못 누르지 않게 그 옆만 조금 더 띄운다
	private static final float ACTIONS_GAP	= 4;

	protected NinePatch bg;
	protected IconButton close;
	protected RenderedTextBlock text;
	protected Component actions;

	public Toast( String text ) {
		this( text, null );
	}

	public Toast( String text, Component actions ) {
		super();
		text( text );

		width = this.text.width() + close.width() + bg.marginHor() + MARGIN_HOR * 3;
		height = Math.max( this.text.height(), close.height() ) + bg.marginVer() + MARGIN_VER * 2;

		this.actions = actions;
		if (actions != null) {
			add( actions );
			width += actions.width() + ACTIONS_GAP;
		}
	}

	@Override
	protected void createChildren() {
		super.createChildren();

		bg = Chrome.get( Chrome.Type.TOAST_TR );
		add( bg );

		close = new IconButton( Icons.get( Icons.CLOSE ) ) {
			protected void onClick() {
				onClose();
			}

			@Override
			public GameAction keyAction() {
				return GameAction.BACK;
			}
		};
		close.setSize(close.icon.width(), close.icon.height());
		add( close );

		text = PixelScene.renderTextBlock(8);
		add( text );
	}
	
	@Override
	protected void layout() {
		super.layout();
		
		bg.x = x;
		bg.y = y;
		bg.size( width, height );
		
		close.setPos(
			bg.x + bg.width() - bg.marginHor() / 2f - MARGIN_HOR - close.width(),
			y + (height - close.height()) / 2f );
		PixelScene.align(close);

		float textRight = close.left() - MARGIN_HOR;
		if (actions != null) {
			//손가락으로 누르기 쉽게 알림 줄 높이 전체를 누르는 칸으로 쓴다
			actions.setRect( close.left() - ACTIONS_GAP - actions.width(), y, actions.width(), height );
			textRight = actions.left() - MARGIN_HOR;
		}

		text.setPos(textRight - text.width(), y + (height - text.height()) / 2);
		PixelScene.align(text);
	}

	public void maxWidth( float max ) {
		if (width <= max) return;
		float others = width - text.width();
		text.maxWidth( (int) (max - others) );
		width = text.width() + others;
		height = Math.max( text.height(), close.height() ) + bg.marginVer() + MARGIN_VER * 2;
		layout();
	}

	public void text( String txt ) {
		text.text( txt );
	}
	
	protected void onClose() {}
}
