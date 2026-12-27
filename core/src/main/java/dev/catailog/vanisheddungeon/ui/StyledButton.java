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

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Chrome;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.audio.Sample;

//simple button which support a background chrome, text, and an icon.
public class StyledButton extends Button {

	public static final float PRESSED_BRIGHTNESS = 1.6f;
	
	protected NinePatch bg;
	protected RenderedTextBlock text;
	protected Image icon;
	public boolean leftJustify = false;

	public boolean multiline;

	private final int size;
	private boolean shrunk;
	//함께 놓인 단추에 맞춰 줄인 글은 혼자 넓어져도 되돌리지 않는다
	private boolean shrunkWithRow;
	//글을 놓는 자리가 달라 넘치는 글을 스스로 다루는 단추
	protected boolean fitsOwnText;
	//한 단계 줄인 글도 넘칠 때 text 대신 보인다
	private MarqueeText flowing;
	
	public StyledButton(Chrome.Type type, String label ) {
		this(type, label, 9);
	}
	
	public StyledButton(Chrome.Type type, String label, int size ){
		super();
		this.size = size;
		
		bg = Chrome.get( type );
		addToBack( bg );
		
		text = PixelScene.renderTextBlock( size );
		text.text( label );
		add( text );
	}
	
	@Override
	protected void layout() {
		
		super.layout();

		if (shrunk && !shrunkWithRow && !fitsOwnText) {
			shrunk = false;
			text.grow();
		}
		if (oneLine() && textOverflows()) shrinkText();
		
		bg.x = x;
		bg.y = y;
		bg.size( width, height );
		
		float componentWidth = 0;
		
		if (icon != null) componentWidth += icon.width() + 2;
		
		if (text != null && !text.text().equals("")){
			if (multiline) text.maxWidth( (int)(width - componentWidth - bg.marginHor() - 2));
			componentWidth += text.width() + 2;

			text.setPos(
					x + (width() + componentWidth)/2f - text.width() - 1,
					y + (height() - text.height()) / 2f
			);
			PixelScene.align(text);
			
		}
		
		if (icon != null) {
			
			icon.x = x + (width() - componentWidth)/2f + 1;
			icon.y = y + (height() - icon.height()) / 2f;
			PixelScene.align(icon);
		}

		if (leftJustify){
			if (icon != null){
				icon.x = x + bg.marginLeft() + 1;
				PixelScene.align(icon);
				text.setPos( icon.x + icon.width() + 1, text.top());
				PixelScene.align(text);
			} else if (text != null) {
				text.setPos( x + bg.marginLeft() + 1, text.top());
				PixelScene.align(text);
			}
		}

		if (oneLine() && textOverflows()){
			float left = x + bg.marginLeft();
			if (icon != null){
				icon.x = left;
				PixelScene.align(icon);
				left += icon.width() + 2;
			}
			flowText( left, x + bg.marginLeft() + width - bg.marginHor() - left );
		} else if (flowing != null){
			flowing.visible = false;
			text.visible = true;
		}

	}

	protected final void shrinkText() {
		if (shrunk) return;
		shrunk = true;
		text.shrink();
	}

	protected final void flowText( float left, float room ) {
		if (flowing == null) add( flowing = new MarqueeText( size ) );
		if (!text.text().equals( flowing.text() )) flowing.text( text.text() );
		flowing.lookLike( text );
		flowing.setRect( left, text.top(), room, text.height() );
		flowing.visible = true;
		text.visible = false;
	}
	
	private boolean oneLine() {
		return !multiline && !fitsOwnText && text.text().indexOf( '\n' ) < 0;
	}

	//글 폭에는 글자 둘레의 테두리가 들어 있어 1까지는 넘어 보이지 않는다
	private boolean textOverflows() {
		if (text.width() == 0) return false;
		float room = width - bg.marginHor() - (icon == null ? 0 : icon.width() + 2);
		return width > 0 && text.width() > room + 1.01f;
	}

	//글이 테두리를 넘으면 저절로 한 단계 줄고, 그래도 넘치면 흐른다. 나란히 놓인 단추는 하나라도 줄면 모두 같은 크기로 맞춘다
	public static void fitText( StyledButton... buttons ) {
		boolean overflows = false;
		for (StyledButton b : buttons) overflows |= b.shrunk || (b.oneLine() && b.textOverflows());
		if (!overflows) return;
		for (StyledButton b : buttons) {
			b.shrunkWithRow = true;
			b.shrinkText();
			b.layout();
		}
	}
	
	@Override
	protected void onPointerDown() {
		bg.brightness( PRESSED_BRIGHTNESS );
		Sample.INSTANCE.play( Assets.Sounds.CLICK );
	}
	
	@Override
	protected void onPointerUp() {
		bg.resetColor();
	}
	
	public void enable( boolean value ) {
		active = value;
		text.alpha( value ? 1.0f : 0.3f );
		if (flowing != null) flowing.lookLike( text );
		if (icon != null) icon.alpha( value ? 1.0f : 0.3f );
	}
	
	public void text( String value ) {
		text.text( value );
		layout();
	}

	public String text(){
		return text.text();
	}
	
	public void textColor( int value ) {
		text.hardlight( value );
		if (flowing != null) flowing.lookLike( text );
	}
	
	public void icon( Image icon ) {
		if (this.icon != null) {
			remove( this.icon );
		}
		this.icon = icon;
		if (this.icon != null) {
			add( this.icon );
			layout();
		}
	}
	
	public Image icon(){
		return icon;
	}

	public void alpha(float value){
		if (icon != null)   icon.alpha(value);
		if (bg != null)     bg.alpha(value);
		if (text != null)   text.alpha(value);
		if (flowing != null) flowing.lookLike(text);
	}

	public float alpha(){
		if (icon != null)   return icon.alpha();
		else                return bg.alpha();
	}
	
	public float reqWidth() {
		float reqWidth = 0;
		if (icon != null){
			reqWidth += icon.width() + 2;
		}
		if (text != null && !text.text().equals("")){
			//이 폭으로 놓은 단추의 글이 넘치는 것으로 재지지 않아야 한다
			reqWidth += text.width() + Math.max( 2, bg.marginHor() - 1 );
		}
		return reqWidth;
	}
	
	public float reqHeight() {
		float reqHeight = 0;
		if (icon != null){
			reqHeight = Math.max(icon.height() + 4, reqHeight);
		}
		if (text != null && !text.text().equals("")){
			reqHeight = Math.max(text.height() + 4, reqHeight);
		}
		return reqHeight;
	}
}
