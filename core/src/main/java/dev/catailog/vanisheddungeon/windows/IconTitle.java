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

import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.ui.Button;
import dev.catailog.vanisheddungeon.ui.HealthBar;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.ui.Window;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;

public class IconTitle extends Component {

	private static final float FONT_SIZE = 9;

	private static final float GAP = 2;

	protected Image imIcon;
	protected RenderedTextBlock tfLabel;
	protected HealthBar health;

	private float healthLvl = Float.NaN;

	private Button tapArea;

	public IconTitle() {
		super();
	}

	public IconTitle( Item item ) {
		ItemSprite icon = new ItemSprite();
		icon( icon );
		label( Messages.titleCase( item.title() ) );
		icon.view( item );
		layout();
	}
	
	public IconTitle( Heap heap ){
		ItemSprite icon = new ItemSprite();
		icon( icon );
		label( Messages.titleCase( heap.title() ) );
		icon.view( heap );
		layout();
	}

	public IconTitle( Image icon, String label ) {
		icon( icon );
		label( label );
		layout();
	}

	public void onTap( Runnable action ) {
		tapArea = new Button() {
			@Override
			protected void onClick() {
				action.run();
			}
		};
		add( tapArea );
		layout();
	}

	@Override
	protected void createChildren() {
		imIcon = new Image();
		add( imIcon );

		tfLabel = PixelScene.renderTextBlock( (int)FONT_SIZE );
		tfLabel.hardlight( Window.TITLE_COLOR );
		tfLabel.setHightlighting(false);
		add( tfLabel );

		health = new HealthBar();
		add( health );
	}

	@Override
	protected void layout() {

		health.visible = !Float.isNaN( healthLvl );

		float[] columns = CharSprite.drawnColumns( imIcon );
		//흐르는 물처럼 텍스처를 되풀이해 까는 아이콘은 그림 칸이 텍스처 전체라 그린 폭이 아이콘보다 넓게 나온다
		if (columns[1] > imIcon.width()) columns = new float[]{ 0, imIcon.width() };
		imIcon.x = x - columns[0] + (Math.max(0, 8 - columns[1]/2));
		imIcon.y = y + (Math.max(0, 8 - imIcon.height()/2));
		PixelScene.align(imIcon);

		int imWidth = (int)Math.max(columns[1], 16);
		int imHeight = (int)Math.max(imIcon.height(), 16);

		tfLabel.maxWidth((int)(width - (imWidth + GAP)));
		tfLabel.setPos(x + imWidth + GAP,
						imHeight > tfLabel.height() ? y +(imHeight - tfLabel.height()) / 2 : y);
		PixelScene.align(tfLabel);

		if (health.visible) {
			health.setRect( tfLabel.left(), tfLabel.bottom(), tfLabel.maxWidth(), 0 );
			height = Math.max( imHeight, health.bottom() );
		} else {
			height = Math.max( imHeight, tfLabel.height() );
		}
		if (tapArea != null) tapArea.setRect( x, y, width, height );
	}

	public float reqWidth(){
		return CharSprite.drawnColumns( imIcon )[1] + tfLabel.width() + GAP;
	}

	public void icon( Image icon ) {
		if (icon != null) {
			remove(imIcon);
			add(imIcon = icon);
		}
	}

	public void label( String label ) {
		tfLabel.text( label );
	}

	public void label( String label, int color ) {
		tfLabel.text( label );
		tfLabel.hardlight( color );
	}

	public void color( int color ) {
		tfLabel.hardlight( color );
	}

	public float alpha(){
		return imIcon.alpha();
	}

	public void alpha( float value ){
		tfLabel.alpha(value);
		imIcon.alpha(value);
	}

	public void health( float value ) {
		health.level( healthLvl = value );
		layout();
	}
}
