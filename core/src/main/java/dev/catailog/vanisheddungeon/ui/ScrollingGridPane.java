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

import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.Visual;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ScrollingGridPane extends ScrollPane {

	private ArrayList<Component> items = new ArrayList<>();
	private ArrayList<ColorBlock> separators = new ArrayList<>();

	public static final int ITEM_SIZE	= 17;
	private static final int MIN_GROUP_SIZE = 6*(ITEM_SIZE+1);
	private static final int MAX_INDENT = 6;

	public ScrollingGridPane(){
		super(new Component());
	}

	@Override
	public void onClick(float x, float y) {
		for (Component item : items) {
			if ((item instanceof ScrollingGridPane.GridItem) && ((ScrollingGridPane.GridItem) item).onClick( x, y )) {
				break;
			}
			if ((item instanceof Row) && ((Row) item).onClick( x, y )) {
				break;
			}
			if (item instanceof GridHeader && ((GridHeader) item).onTap != null && item.inside( x, y )) {
				((GridHeader) item).onTap.run();
				break;
			}
		}
	}

	public void addItem( ScrollingGridPane.GridItem item ){
		content.add(item);
		items.add(item);
	}

	public void addRow( Row row ){
		content.add(row);
		items.add(row);
	}

	public void addHeader( String text ){
		addHeader( text, 7, false );
	}

	public void addRowHeader( String text ){
		GridHeader header = new GridHeader(text, 7, false);
		header.ownRow = true;
		content.add(header);
		items.add(header);
	}

	public GridHeader addTitle( String text, Runnable onTap ){
		GridHeader header = new GridHeader(text, 9, true);
		header.onTap = onTap;
		content.add(header);
		items.add(header);
		return header;
	}

	public void addHeader( String text, int size, boolean center ){
		GridHeader header = new GridHeader(text, size, center);
		content.add(header);
		items.add(header);
	}

	@Override
	public synchronized void clear() {
		content.destroyMembers();
		items.clear();
		separators.clear();
	}

	@Override
	protected void layout() {

		float left = 0;
		float top = 0;

		int sepsUsed = 0;

		//these variables help control logic for laying out multiple grid groups on one line
		boolean freshRow = true; //whether the previous group is still on its first row
		boolean lastWasSmallheader = false; //whether the last UI element was a header on its own
		float widthThisGroup = 0; //how wide the current group is (we use a min of 3 items)
		float indent = 0;

		for (int i = 0; i < items.size(); i++){
			Component item = items.get(i);
			if (item instanceof Row){
				if (left > 0){
					left = 0;
					top += ITEM_SIZE + 2;
				}
				item.setRect(0, top, width(), item.height());
				top += item.height()+1;
				freshRow = true;
				lastWasSmallheader = false;
				widthThisGroup = 0;
				//들여 써도 한 줄에 들어가는 칸 수는 줄지 않게 한다
				int perRow = (int)((width()+1) / (ITEM_SIZE+1));
				indent = Math.min(MAX_INDENT, width() - (perRow*(ITEM_SIZE+1) - 1));
			} else if (item instanceof GridHeader){
				indent = 0;
				//we can sometimes get two smaller headers next to each other if a group has no items in it
				//so we need to treat it as if there were grid items for proper layout
				if (left > 0 || lastWasSmallheader){

					//this bit of logic exists so that multiple headers can be on one row
					// if all of their groups have a small number of items, with a min space for 3
					float spacing = Math.max(0, MIN_GROUP_SIZE - widthThisGroup);
					float spaceLeft = width() - (left + spacing);
					int spaceReq = 0;
					for (int j = i+1; j < items.size(); j++){
						if (items.get(j) instanceof GridItem){
							spaceReq += ITEM_SIZE+1;
						} else {
							break;
						}
					}
					spaceReq = Math.max(spaceReq, MIN_GROUP_SIZE);
					if (!((GridHeader) item).center && !((GridHeader) item).ownRow && freshRow && spaceLeft >= spaceReq){
						left = left + spacing;
						top -= item.height()+1;
						ColorBlock sep;
						if (separators.size() > sepsUsed){
							sep = separators.get(sepsUsed++);
						} else {
							sep = new ColorBlock(1, 1, 0xFF222222);
							separators.add(sep);
							content.add(sep);
							sepsUsed++;
						}
						sep.size(1, item.height()+1+ITEM_SIZE);
						sep.x = left-1;
						sep.y = top;
					} else {
						left = 0;
						top += ITEM_SIZE + 2;
						freshRow = true;
					}
				}
				item.setRect(left, top, width(), item.height());
				top += item.height()+1;
				widthThisGroup = 0;

				if (!((GridHeader) item).center){
					lastWasSmallheader = true;
				} else {
					lastWasSmallheader = false;
				}

			} if (item instanceof GridItem){
				if (left + ITEM_SIZE > width()) {
					left = 0;
					widthThisGroup = 0;
					top += ITEM_SIZE+1;
					freshRow = false;
				}
				item.setRect(left + indent, top, ITEM_SIZE, ITEM_SIZE);
				left += ITEM_SIZE+1;
				widthThisGroup += ITEM_SIZE+1;
				lastWasSmallheader = false;
			}

		}
		if (left > 0){
			left = 0;
			top += ITEM_SIZE+1;
		}

		while (separators.size() > sepsUsed){
			ColorBlock sep = separators.remove(sepsUsed);
			content.remove(sep);
		}

		content.setSize(width, top);
		super.layout();
	}

	public static class GridItem extends Component {

		protected Image icon;

		protected Visual secondIcon;

		protected ColorBlock bg;

		private ColorBlock[] border;

		public GridItem( Image icon ) {
			super();

			if (icon instanceof ItemSprite){
				this.icon = new ItemSprite();
			} else if (icon instanceof TalentIcon){
				this.icon = ((TalentIcon) icon).duplicate();
			} else {
				this.icon = new Image();
			}
			this.icon.copy(icon);
			add(this.icon);
		}

		public void addSecondIcon( Visual icon ){
			secondIcon = icon;
			add(secondIcon);
			layout();
		}

		//칸을 꽉 채우는 그림에 끊기지 않게 그림 위에 그린다
		public void border( int color ){
			border = new ColorBlock[4];
			for (int i = 0; i < border.length; i++){
				border[i] = new ColorBlock( 1, 1, color );
				add(border[i]);
			}
			layout();
		}

		public void hardLightBG( float r, float g, float b ){
			bg.hardlight(r, g, b);
		}

		public boolean onClick( float x, float y ){
			return false;
		}

		@Override
		protected void createChildren() {
			bg = new ColorBlock( 1, 1, 0x9953564D);
			add(bg);
		}

		@Override
		protected void layout() {

			bg.x = x;
			bg.y = y;
			bg.size(width(), height());

			icon.y = y + (height() - icon.height()) / 2f;
			icon.x = x + (width() - icon.width())/2f;
			PixelScene.align(icon);

			if (secondIcon != null){
				secondIcon.x = x + width()-secondIcon.width();
				secondIcon.y = y;
			}

			if (border != null){
				side(border[0], x, y, width(), 1);
				side(border[1], x, y + height() - 1, width(), 1);
				side(border[2], x, y + 1, 1, height() - 2);
				side(border[3], x + width() - 1, y + 1, 1, height() - 2);
			}

		}

	}

	private static void side( ColorBlock side, float x, float y, float width, float height ){
		side.x = x;
		side.y = y;
		side.size(width, height);
	}

	//전체 수는 늘 노란색이고, 다 채우면 본 수도 노란색이다
	public static String progress( int seen, int total ){
		return seen >= total ? "_" + seen + "/" + total + "_" : seen + "/_" + total + "_";
	}

	//한 줄을 통째로 쓰는 것
	public static abstract class Row extends Component {

		public boolean onClick( float x, float y ){
			return false;
		}
	}

	//줄 전체를 눌러 아래의 칸들을 접고 편다. 칸을 넣고 빼는 것은 만드는 쪽이 한다
	public static class FoldHeader extends Row {

		private static final int HEIGHT = ITEM_SIZE;
		private static final int MARGIN = 3;
		private static final int TITLE_LEFT = 10;
		private static final int UNREAD_COLOR = 0x66AAFF;
		private static final int ICON_SIZE = 16;
		private static final int ICON_GAP = 1;
		private static final int MIN_ICONS = 2;
		//"+12"와 그 앞의 틈
		private static final int MORE_WIDTH = 12;

		public final boolean open;

		private int color = Window.WHITE;
		private final ColorBlock bg;
		private final RenderedTextBlock sign;
		private final MarqueeText title;
		private final RenderedTextBlock count;
		private List<? extends Image> icons = Collections.emptyList();
		private List<? extends Image> kinds = Collections.emptyList();
		private List<BitmapText> levels = Collections.emptyList();

		public FoldHeader( String title, String count, boolean open ){
			super();
			this.open = open;

			bg = new ColorBlock( 1, 1, 0x6653564D );
			add(bg);
			sign = PixelScene.renderTextBlock( open ? "-" : "+", 7 );
			add(sign);
			this.title = new MarqueeText( 7 );
			this.title.text( title );
			add(this.title);
			this.count = PixelScene.renderTextBlock( count, 6 );
			add(this.count);

			height = HEIGHT;
		}

		public void highlight(){
			color = Window.TITLE_COLOR;
			sign.hardlight( color );
			title.hardlight( color );
		}

		public void unread( boolean unread ){
			title.hardlight( unread ? UNREAD_COLOR : color );
		}

		//접어 둔 줄에서도 무엇이 들었는지 보이는 그림. 다 놓지 못하면 남은 수를 오른쪽 끝에 적는다
		//kinds와 levels는 같은 차례의 그림 오른쪽 위와 왼쪽 위에 겹칠 종류 표시와 강화 수치이고, 없는 자리는 null이다
		public void icons( List<? extends Image> icons, List<? extends Image> kinds, List<BitmapText> levels ){
			this.levels = levels;
			this.icons = icons;
			this.kinds = kinds;
			for (Image icon : icons) add( icon );
			for (Image kind : kinds) if (kind != null) add( kind );
			for (BitmapText level : levels) if (level != null) add( level );
		}

		protected void onClick(){
		}

		@Override
		public final boolean onClick( float x, float y ){
			if (!inside( x, y )) return false;
			onClick();
			return true;
		}

		@Override
		protected void layout() {
			super.layout();

			bg.x = x;
			bg.y = y;
			bg.size( width(), height() );

			sign.setPos( x + MARGIN, y + (height() - sign.height()) / 2f );
			PixelScene.align( sign );
			int shown = iconsBeside( title.contentWidth() );
			if (shown < icons.size()) count.text( "+" + (icons.size() - shown) );
			count.setPos( x + width() - MARGIN - count.width(), y + (height() - count.height()) / 2f );
			PixelScene.align( count );
			float left = count.left() - (count.width() > 0 ? ICON_GAP : 0) - shown * ICON_SIZE;
			for (int i = 0; i < icons.size(); i++) {
				Image icon = icons.get( i );
				//ItemSprite는 update에서 스스로 다시 보이게 하므로 움직임도 멈춘다
				icon.active = icon.visible = i < shown;
				icon.x = left + i * ICON_SIZE + (ICON_SIZE - icon.width()) / 2f;
				icon.y = y + (height() - icon.height()) / 2f;
				PixelScene.align( icon );
				BitmapText level = levels.get( i );
				if (level != null) {
					level.visible = i < shown;
					level.x = left + i * ICON_SIZE;
					level.y = y;
					PixelScene.align( level );
				}
				Image kind = kinds.get( i );
				if (kind == null) continue;
				kind.visible = i < shown;
				kind.x = left + (i + 1) * ICON_SIZE - kind.width();
				kind.y = y;
				PixelScene.align( kind );
			}
			title.fit( left - MARGIN - (x + TITLE_LEFT) );
			title.setPos( x + TITLE_LEFT, y + (height() - title.height()) / 2f );
			PixelScene.align( title );
		}

		private int iconsBeside( float titleWidth ){
			float room = width() - TITLE_LEFT - titleWidth - 2 * MARGIN;
			if (icons.size() * ICON_SIZE <= room) return icons.size();
			return Math.min( icons.size(), Math.max( MIN_ICONS, (int) ((room - MORE_WIDTH) / ICON_SIZE) ) );
		}
	}

	public static class Legend extends Row {

		private static final int SWATCH_WIDTH = 6;
		private static final int SWATCH_HEIGHT = 4;
		private static final int GAP = 2;
		private static final int SPACING = 8;

		private final ArrayList<ColorBlock> swatches = new ArrayList<>();
		private final ArrayList<RenderedTextBlock> names = new ArrayList<>();

		public void add( int color, String name ){
			ColorBlock swatch = new ColorBlock( SWATCH_WIDTH, SWATCH_HEIGHT, color );
			swatches.add( swatch );
			add( swatch );
			RenderedTextBlock text = PixelScene.renderTextBlock( name, 6 );
			names.add( text );
			add( text );
			height = Math.max( height, text.height() + 2 );
		}

		@Override
		protected void layout() {
			super.layout();

			float left = x;
			for (int i = 0; i < names.size(); i++) {
				ColorBlock swatch = swatches.get( i );
				RenderedTextBlock name = names.get( i );
				swatch.x = left;
				swatch.y = y + (height() - SWATCH_HEIGHT) / 2f;
				PixelScene.align( swatch );
				name.setPos( left + SWATCH_WIDTH + GAP, y + (height() - name.height()) / 2f );
				PixelScene.align( name );
				left = name.right() + SPACING;
			}
		}
	}

	public static class GridHeader extends Component {

		protected RenderedTextBlock text;
		boolean center;
		boolean ownRow;
		private Runnable onTap = null;

		public GridHeader( String text ){
			this(text, 7, false);
		}

		public GridHeader( String text, int size, boolean center ){
			super();

			this.center = center;
			this.text = PixelScene.renderTextBlock(text, size);
			add(this.text);

		}

		@Override
		protected void createChildren() {
			super.createChildren();
		}

		@Override
		protected void layout() {
			super.layout();

			if (center){
				text.align(RenderedTextBlock.CENTER_ALIGN);
				text.maxWidth((int)width());
				text.setPos(x + (width() - text.width()) / 2, y+1);
			} else {
				text.maxWidth((int)width());
				text.setPos(x, y+1);
			}
		}

		@Override
		public float height() {
			if (center){
				return text.height() + 3;
			} else {
				return text.height() + 2;
			}
		}
	}

}
