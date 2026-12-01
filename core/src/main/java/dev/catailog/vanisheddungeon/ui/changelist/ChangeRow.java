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

package dev.catailog.vanisheddungeon.ui.changelist;

import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.ui.Button;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.MarqueeText;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.windows.IconTitle;
import dev.catailog.vanisheddungeon.windows.WndJournal;
import dev.catailog.vanisheddungeon.windows.WndScaffold;
import dev.catailog.vanisheddungeon.windows.WndTitledMessage;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.PointerArea;

import java.util.ArrayList;
import java.util.List;

//왼쪽 아이콘은 도구 막대처럼 튀어나온 단추에 넣는다. 테두리는 갈래 색, 앞면은 아이콘이 잘 보이게 갈래 색을 어둡게 누른 색이다.
//제목은 한 줄이고 넘치면 흐른다.
//줄 어디를 눌러도 자세한 내역 창이 뜬다
public class ChangeRow extends Button {

	private static final int ICON = 16;
	private static final int BTN_WIDTH = ICON + 4;
	//맨 아래 한 줄은 단추 그림자
	private static final int BTN_HEIGHT = ICON + 5;
	private static final int GAP = 4;
	private static final float PRESSED_SHADE = 0.35f;
	//앞면, 앞면 맨 윗줄(빛 받는 줄), 맨 아래 그림자 줄에 갈래 색을 얼마나 남기는지
	private static final float FACE = 0.3f;
	private static final float FACE_LIGHT = 0.5f;
	private static final float FACE_SHADOW = 0.15f;

	private final ChangeLog.Change change;

	private final ColorBlock face;
	private final ColorBlock faceLight;
	private final ColorBlock faceShadow;
	private final ColorBlock[] border = new ColorBlock[4];
	private final Image icon;
	private final ColorBlock shade;
	private final MarqueeText text;

	public ChangeRow( ChangeLog.Change change ){
		super();
		this.change = change;

		face = new ColorBlock( 1, 1, darker( change.kind.color, FACE ) );
		add( face );
		faceLight = new ColorBlock( 1, 1, darker( change.kind.color, FACE_LIGHT ) );
		add( faceLight );
		faceShadow = new ColorBlock( 1, 1, darker( change.kind.color, FACE_SHADOW ) );
		add( faceShadow );
		for (int i = 0; i < border.length; i++){
			border[i] = new ColorBlock( 1, 1, 0xFF000000 | change.kind.color );
			add( border[i] );
		}

		icon = change.icon();
		float scale = Math.min( 1f, ICON / Math.max( icon.width(), icon.height() ) );
		icon.scale.set( scale );
		add( icon );

		shade = new ColorBlock( 1, 1, 0xFF000000 );
		shade.am = PRESSED_SHADE;
		shade.visible = false;
		add( shade );

		text = new MarqueeText( 7 );
		text.highlight( change.kind.color );
		text.text( "_" + change.kind.tag() + ":_ " + change.title() );
		add( text );
	}

	@Override
	protected void layout() {
		super.layout();

		height = BTN_HEIGHT;

		face.x = x + 1;
		face.y = y + 1;
		face.size( BTN_WIDTH - 2, BTN_HEIGHT - 3 );
		faceLight.x = x + 1;
		faceLight.y = y + 1;
		faceLight.size( BTN_WIDTH - 2, 1 );
		faceShadow.x = x + 1;
		faceShadow.y = y + BTN_HEIGHT - 1;
		faceShadow.size( BTN_WIDTH - 2, 1 );

		border[0].size( BTN_WIDTH - 2, 1 );
		border[0].x = x + 1;
		border[0].y = y;
		border[1].size( BTN_WIDTH - 2, 1 );
		border[1].x = x + 1;
		border[1].y = y + BTN_HEIGHT - 2;
		border[2].size( 1, BTN_HEIGHT - 3 );
		border[2].x = x;
		border[2].y = y + 1;
		border[3].size( 1, BTN_HEIGHT - 3 );
		border[3].x = x + BTN_WIDTH - 1;
		border[3].y = y + 1;

		icon.x = x + (BTN_WIDTH - icon.width()) / 2f;
		icon.y = y + (BTN_HEIGHT - 1 - icon.height()) / 2f;
		PixelScene.align( icon );

		shade.x = x;
		shade.y = y;
		shade.size( BTN_WIDTH, BTN_HEIGHT - 1 );

		//단추 앞면은 그림자 줄을 뺀 높이다
		text.setRect( x + BTN_WIDTH + GAP, y + (BTN_HEIGHT - 1 - text.height()) / 2f, width - BTN_WIDTH - GAP, text.height() );
		PixelScene.align( text );

		//누르는 자리는 아이콘 단추뿐이고, 막지 않아 그 위에서 끌어도 목록이 흐른다
		hotArea.width = BTN_WIDTH;
		hotArea.height = BTN_HEIGHT;
		hotArea.blockLevel = PointerArea.NEVER_BLOCK;
	}

	//누른 뒤 목록이 흘렀으면 끌어 넘긴 것이라 창을 띄우지 않는다
	private float scrollAtPress;

	private static int darker( int color, float keep ){
		int r = Math.round( ((color >> 16) & 0xFF) * keep );
		int g = Math.round( ((color >> 8) & 0xFF) * keep );
		int b = Math.round( (color & 0xFF) * keep );
		return 0xFF000000 | (r << 16) | (g << 8) | b;
	}

	@Override
	protected void onPointerDown() {
		shade.visible = true;
		scrollAtPress = camera().scroll.y;
	}

	@Override
	protected void onPointerUp() {
		shade.visible = false;
	}

	@Override
	protected void onClick() {
		if (Math.abs( camera().scroll.y - scrollAtPress ) >= 1) return;
		VanishedDungeon.scene().addToFront( new Detail( change ) );
	}

	//화면을 새로 만들 때 어느 줄의 창이 열려 있었는지 알 수 있게 따로 둔다.
	//숨겨진 보스에 관한 줄은 본문에 이름을 쓰지 않고, 스포일러 단추를 눌러야 어느 보스인지 보인다
	public static class Detail extends WndTitledMessage {

		private static final int BTN_HEIGHT = 18;

		public final ChangeLog.Change change;

		public Detail( ChangeLog.Change change ){
			super( new IconTitle( change.windowIcon(), change.title() ), change.desc(), false );
			this.change = change;

			List<Class<? extends Mob>> bosses = change.spoiler();
			if (!bosses.isEmpty()){
				footer( new RedButton( Messages.get( ChangeRow.class, "spoiler" ) ){
					@Override
					protected void onClick() {
						VanishedDungeon.scene().addToFront( new Spoiler( bosses ) );
					}
				}, BTN_HEIGHT );
			}
			layoutWindow();
		}
	}

	private static class Spoiler extends WndScaffold {

		private final List<IconTitle> rows = new ArrayList<>();

		Spoiler( List<Class<? extends Mob>> bosses ){
			super();
			header( new IconTitle( Icons.get( Icons.WARNING ), Messages.get( ChangeRow.class, "spoiler" ) ) );
			for (Class<? extends Mob> boss : bosses){
				Mob mob = WndJournal.catalogMob( boss );
				IconTitle row = new IconTitle( WndJournal.catalogMobIcon( mob ), Messages.titleCase( mob.name() ) );
				rows.add( row );
				addToBody( row );
			}
			layoutWindow();
		}

		@Override
		protected float layoutBody( int width ) {
			float y = 0;
			for (IconTitle row : rows){
				row.setRect( 0, y, width, 0 );
				y = row.bottom() + GAP;
			}
			return Math.max( 0, y - GAP );
		}
	}
}
