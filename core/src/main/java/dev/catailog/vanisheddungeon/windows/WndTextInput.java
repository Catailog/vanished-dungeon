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

import com.badlogic.gdx.Gdx;
import dev.catailog.vanisheddungeon.Chrome;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.RedButton;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.ui.StyledButton;
import dev.catailog.vanisheddungeon.ui.Window;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Game;
import com.watabou.noosa.TextInput;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.DeviceCompat;

import java.util.ArrayList;

public class WndTextInput extends WndScaffold {

	private static final int WIDTH         = WIDTH_MIN;
	private static final int W_LAND_EXTRA  = 220;
	private static final int MARGIN        = 1;
	private static final int BUTTON_HEIGHT = 16;

	protected TextInput textBox;
	protected RedButton btnCopy;
	protected RedButton btnPaste;
	private RedButton[] btnExtras = {};

	private final String titleStr;
	private final String bodyStr;
	private final int maxLength;
	private final boolean multiLine;
	private final String posTxt;
	private final String negTxt;
	private final boolean withCancel;
	private final Extra[] extras;

	//아래에 한 줄 더 두는 단추. 누르면 창을 닫고 지금 글로 onExtra를 부른다
	public static class Extra {

		private final String text;
		private final Icons icon;
		private final boolean needsText;

		public Extra( String text, Icons icon, boolean needsText ) {
			this.text = text;
			this.icon = icon;
			this.needsText = needsText;
		}
	}

	//화면을 다시 만들 때 치던 글과, 다 쓴 글을 받을 처음 창
	private static WndTextInput last;
	private static String lastText;
	private WndTextInput receiver = this;

	private RenderedTextBlock bodyTxt;

	//PixelScene.restoreWindows에서 씀
	public WndTextInput() {
		this( last.titleStr, last.bodyStr, lastText, last.maxLength, last.multiLine, last.posTxt, last.negTxt, last.withCancel, last.extras );
		receiver = last.receiver;
	}

	public WndTextInput( final String title, final String body, final String initialValue, final int maxLength,
	                     final boolean multiLine, final String posTxt, final String negTxt ) {
		this( title, body, initialValue, maxLength, multiLine, posTxt, negTxt, false );
	}

	public WndTextInput( final String title, final String body, final String initialValue, final int maxLength,
	                     final boolean multiLine, final String posTxt, final String negTxt, final boolean withCancel ) {
		this( title, body, initialValue, maxLength, multiLine, posTxt, negTxt, withCancel, new Extra[0] );
	}

	//withCancel이면 긍정과 부정 단추 사이에 아무것도 바꾸지 않고 닫는 취소 단추를 둔다
	public WndTextInput( final String title, final String body, final String initialValue, final int maxLength,
	                     final boolean multiLine, final String posTxt, final String negTxt, final boolean withCancel,
	                     final Extra... extras ) {
		super();
		this.titleStr = title;
		this.bodyStr = body;
		this.maxLength = maxLength;
		this.multiLine = multiLine;
		this.posTxt = posTxt;
		this.negTxt = negTxt;
		this.withCancel = withCancel;
		this.extras = extras;

		if (title != null) header( new TextTitle( title ) );

		final int inputHeight = multiLine ? 64 : 16;

		int textSize = (int) PixelScene.uiCamera.zoom * (multiLine ? 6 : 9);
		textBox = new TextInput( Chrome.get( Chrome.Type.TOAST_WHITE ), multiLine, textSize ) {
			@Override
			public void enterPressed() {
				receiver.onSelect( true, getText() );
				hide();
			}

			@Override
			public void onChanged() {
				super.onChanged();
				if (btnCopy != null) btnCopy.enable( !getText().isEmpty() );
				enableExtras( getText() );
			}

			@Override
			public void onClipBoardUpdate() {
				super.onClipBoardUpdate();
				btnPaste.enable( Gdx.app.getClipboard().hasContents() );
			}
		};
		if (initialValue != null) textBox.setText( initialValue );
		textBox.setMaxLength( maxLength );

		btnCopy = new RedButton( "" ) {
			@Override
			protected void onPointerDown() {
				super.onPointerDown();
				PointerEvent.clearKeyboardThisPress = false;
			}

			@Override
			protected void onPointerUp() {
				super.onPointerUp();
				PointerEvent.clearKeyboardThisPress = false;
			}

			@Override
			protected void onClick() {
				super.onClick();
				textBox.copyToClipboard();
			}
		};
		btnCopy.icon( Icons.COPY.get() );
		btnCopy.enable( !textBox.getText().isEmpty() );

		btnPaste = new RedButton( "" ) {
			@Override
			protected void onPointerDown() {
				super.onPointerDown();
				PointerEvent.clearKeyboardThisPress = false;
			}

			@Override
			protected void onPointerUp() {
				super.onPointerUp();
				PointerEvent.clearKeyboardThisPress = false;
			}

			@Override
			protected void onClick() {
				super.onClick();
				if (Gdx.app.getClipboard().hasContents()) {
					textBox.pasteFromClipboard();
				} else {
					enable( false );
				}
			}
		};
		btnPaste.icon( Icons.PASTE.get() );
		btnPaste.enable( Gdx.app.getClipboard().hasContents() );

		final RedButton positiveBtn = new RedButton( posTxt ) {
			@Override
			protected void onClick() {
				receiver.onSelect( true, textBox.getText() );
				hide();
			}
		};
		final RedButton negativeBtn = negTxt == null ? null : new RedButton( negTxt ) {
			@Override
			protected void onClick() {
				receiver.onSelect( false, textBox.getText() );
				hide();
			}
		};
		final RedButton cancelBtn = !withCancel ? null : new RedButton( Messages.get( WndTextInput.class, "cancel" ) ) {
			@Override
			protected void onClick() {
				hide();
			}
		};
		btnExtras = new RedButton[extras.length];
		for (int i = 0; i < extras.length; i++) {
			int index = i;
			btnExtras[i] = new RedButton( extras[i].text ) {
				@Override
				protected void onClick() {
					String text = textBox.getText();
					hide();
					receiver.onExtra( index, text );
				}
			};
			btnExtras[i].icon( extras[i].icon.get() );
		}
		enableExtras( textBox.getText() );
		final ArrayList<RedButton> buttons = new ArrayList<>();
		buttons.add( positiveBtn );
		if (cancelBtn != null) buttons.add( cancelBtn );
		if (negativeBtn != null) buttons.add( negativeBtn );

		Component foot = new Component() {
			@Override
			protected void layout() {
				float tbW = this.width - 3 * MARGIN - BUTTON_HEIGHT;

				textBox.setRect( this.x + MARGIN, this.y, tbW, inputHeight );
				btnCopy.setRect( this.x + tbW + 2 * MARGIN, this.y, BUTTON_HEIGHT, BUTTON_HEIGHT );
				btnPaste.setRect( btnCopy.left(), btnCopy.bottom() + MARGIN, BUTTON_HEIGHT, BUTTON_HEIGHT );

				float by = this.y + inputHeight + MARGIN;
				float btnW = multiLine ? this.width - 2 * MARGIN : tbW;
				float eachW = (btnW - (buttons.size() - 1) * MARGIN) / buttons.size();
				float bx = this.x + MARGIN;
				for (RedButton b : buttons) {
					b.setRect( bx, by, eachW, BUTTON_HEIGHT );
					bx = b.right() + MARGIN;
				}
				StyledButton.fitText( buttons.toArray( new StyledButton[0] ) );

				height = inputHeight + MARGIN + BUTTON_HEIGHT;
				if (btnExtras.length > 0) {
					float extraW = (this.width - 2 * MARGIN - (btnExtras.length - 1) * MARGIN) / btnExtras.length;
					for (int i = 0; i < btnExtras.length; i++) {
						btnExtras[i].setRect( this.x + MARGIN + i * (extraW + MARGIN), by + BUTTON_HEIGHT + MARGIN, extraW, BUTTON_HEIGHT );
					}
					StyledButton.fitText( btnExtras );
					height += MARGIN + BUTTON_HEIGHT;
				}
			}
		};
		foot.add( textBox );
		foot.add( btnCopy );
		foot.add( btnPaste );
		for (RedButton b : buttons) foot.add( b );
		for (RedButton b : btnExtras) foot.add( b );
		footer( foot );

		layoutWindow();

		//offset 50% up to give space for the soft keyboard
		if (!DeviceCompat.hasHardKeyboard()) {
			offset( 0, -(int) (Game.height / (4 * camera.zoom)) );
			boundOffsetWithMargin( 0 );
		}

		PointerEvent.clearKeyboardThisPress = false;
	}

	@Override
	protected int fixedWidth() {
		return (PixelScene.landscape() && (multiLine || bodyStr != null)) ? W_LAND_EXTRA : WIDTH;
	}

	@Override
	protected float layoutBody( int width ) {
		if (bodyStr == null) return 0;
		if (bodyTxt == null) {
			bodyTxt = PixelScene.renderTextBlock( bodyStr, 6 );
			addToBody( bodyTxt );
		}
		bodyTxt.maxWidth( width );
		bodyTxt.setPos( 0, 0 );
		return bodyTxt.height();
	}

	@Override
	public void offset( int xOffset, int yOffset ) {
		super.offset( xOffset, yOffset );
		if (textBox != null) {
			textBox.setRect( textBox.left(), textBox.top(), textBox.width(), textBox.height() );
		}
	}

	public void onSelect( boolean positive, String text ) { }

	public void onExtra( int index, String text ) { }

	private void enableExtras( String text ) {
		for (int i = 0; i < btnExtras.length; i++) btnExtras[i].enable( !extras[i].needsText || !text.trim().isEmpty() );
	}

	@Override
	public Class<? extends Window> reopenedAs() {
		last = this;
		lastText = textBox.getText();
		return WndTextInput.class;
	}

	@Override
	public void onBackPressed() {
		//Do nothing, prevents accidentally losing writing
	}

	@Override
	protected boolean hasCloseButton() {
		return false;
	}
}
