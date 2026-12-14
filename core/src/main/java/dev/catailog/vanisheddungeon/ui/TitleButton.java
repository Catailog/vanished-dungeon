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

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.audio.Sample;

public class TitleButton extends Button {

	private static final int ICON_SIZE = 16;
	private static final int PADDING = 4;
	private static final int ICON_GAP = 3;

	private static final int CORNER_LENGTH = 4;

	private static final int COLOR_IDLE = 0x767B6A;
	private static final int COLOR_LINE_IDLE = 0x34383A;
	public static final int COLOR_LIT  = 0x7FE0FF;
	private static final int COLOR_FILL = 0x2F9FC9;

	private static final int COLOR_PLATE = 0xFF0A0D14;
	private static final float PLATE_ALPHA = 0.6f;

	private static final float FILL_LIT     = 0.18f;
	private static final float FILL_PRESSED = 0.32f;

	private boolean hovering = false;
	private boolean pressed = false;
	private boolean selected = false;
	private float centeredTextWidth = 0;
	private int textColor = 0xFFFFFF;

	private ColorBlock plate;
	private NinePatch frame;
	private ColorBlock fill;
	private ColorBlock[] lines;
	private ColorBlock[] corners;
	private Image icon;
	private MarqueeText text;

	//오색 훈장의 창 테두리를 골랐으면 모서리와 불빛을 그 테두리 색으로 그린다
	private static int idleColor() {
		int[] c = Chrome.borderColors();
		return c == null ? COLOR_IDLE : c[0];
	}

	private static int litColor() {
		int[] c = Chrome.borderColors();
		return c == null ? COLOR_LIT : c[1];
	}

	private static int fillColor() {
		int[] c = Chrome.borderColors();
		return c == null ? COLOR_FILL : c[0];
	}

	public TitleButton( String label, Image iconImage ){
		super();

		text = new MarqueeText( 8 );
		text.text( label );
		add( text );

		icon( iconImage );
		refresh();
	}

	@Override
	protected void createChildren() {
		super.createChildren();

		fill = new ColorBlock( 1, 1, 0xFF000000 | fillColor() );
		addToBack( fill );

		plate = new ColorBlock( 1, 1, COLOR_PLATE );
		plate.am = PLATE_ALPHA;
		addToBack( plate );

		lines = new ColorBlock[4];
		for (int i = 0; i < lines.length; i++){
			lines[i] = new ColorBlock( 1, 1, 0xFFFFFFFF );
			add( lines[i] );
		}

		corners = new ColorBlock[8];
		for (int i = 0; i < corners.length; i++){
			corners[i] = new ColorBlock( 1, 1, 0xFFFFFFFF );
			add( corners[i] );
		}

		//창 테두리를 골랐으면 선과 모서리 대신 그 테두리의 창 틀을 그대로 두른다
		if (Chrome.borderColors() != null) {
			frame = Chrome.get( Chrome.Type.WINDOW );
			addToBack( frame );
			plate.visible = false;
			for (ColorBlock line : lines) line.visible = false;
			for (ColorBlock corner : corners) corner.visible = false;
		}
	}

	@Override
	protected void layout() {
		super.layout();

		plate.x = x;
		plate.y = y;
		plate.size( width, height );

		fill.x = x;
		fill.y = y;
		fill.size( width, height );

		if (frame != null) {
			frame.x = x;
			frame.y = y;
			frame.size( width, height );
		}

		float right = x + width - 1;
		float bottom = y + height - 1;

		lines[0].size( width, 1 );
		lines[0].x = x;
		lines[0].y = y;
		lines[1].size( width, 1 );
		lines[1].x = x;
		lines[1].y = bottom;
		lines[2].size( 1, height );
		lines[2].x = x;
		lines[2].y = y;
		lines[3].size( 1, height );
		lines[3].x = right;
		lines[3].y = y;

		float[][] spots = { {x, y}, {right, y}, {x, bottom}, {right, bottom} };
		for (int i = 0; i < spots.length; i++){
			boolean onRight = i % 2 == 1;
			boolean onBottom = i >= 2;

			ColorBlock across = corners[i * 2];
			across.size( CORNER_LENGTH, 1 );
			across.x = onRight ? spots[i][0] - CORNER_LENGTH + 1 : spots[i][0];
			across.y = spots[i][1];

			ColorBlock down = corners[i * 2 + 1];
			down.size( 1, CORNER_LENGTH );
			down.x = spots[i][0];
			down.y = onBottom ? spots[i][1] - CORNER_LENGTH + 1 : spots[i][1];
		}

		if (icon != null) {
			icon.x = text.text().isEmpty() ? x + (width - icon.width()) / 2f : contentLeft() + (ICON_SIZE - icon.width()) / 2f;
			icon.y = y + (height - icon.height()) / 2f;
			PixelScene.align( icon );
		}

		float textLeft = contentLeft() + ICON_SIZE + ICON_GAP;
		text.setRect( textLeft, y + (height - text.height()) / 2f, x + width - PADDING - textLeft, text.height() );
		PixelScene.align( text );
	}

	//칸을 넘쳐 줄이거나 흐르는 글은 맞춘 폭이 아니라 실제로 보이는 폭으로 가운데에 놓는다
	private float contentLeft(){
		if (centeredTextWidth <= 0) return x + PADDING;
		float shown = Math.max( centeredTextWidth, text.shownWidth( textRoom() ) );
		return Math.max( x + PADDING, x + (width - ICON_SIZE - ICON_GAP - shown) / 2f );
	}

	public void centerContent( float textWidth ) {
		centeredTextWidth = textWidth;
		layout();
	}

	public float textWidth() {
		return text.contentWidth();
	}

	public float textRoom() {
		return width - 2 * PADDING - ICON_SIZE - ICON_GAP;
	}

	private void refresh(){
		boolean lit = selected || hovering || pressed;
		for (ColorBlock line : lines){
			line.hardlight( lit ? fillColor() : COLOR_LINE_IDLE );
		}
		for (ColorBlock corner : corners){
			corner.hardlight( lit ? litColor() : idleColor() );
		}
		fill.am = pressed ? FILL_PRESSED : (lit ? FILL_LIT : 0f);
	}

	@Override
	protected void onPointerDown() {
		pressed = true;
		refresh();
		Sample.INSTANCE.play( Assets.Sounds.CLICK );
	}

	@Override
	protected void onPointerUp() {
		pressed = false;
		refresh();
	}

	@Override
	protected void onHover( boolean hovered ) {
		hovering = hovered;
		refresh();
	}

	public void selected( boolean value ) {
		selected = value;
		text.hardlight( selected ? litColor() : textColor );
		refresh();
	}

	public void enable( boolean value ) {
		active = value;
	}

	public void text( String value ) {
		text.text( value );
		layout();
	}

	public void textColor( int value ) {
		textColor = value;
		text.hardlight( selected ? litColor() : textColor );
	}

	public void icon( Image image ) {
		if (icon != null) remove( icon );
		icon = image;
		if (icon != null) add( icon );
		layout();
	}

	protected Image icon(){
		return icon;
	}
}
