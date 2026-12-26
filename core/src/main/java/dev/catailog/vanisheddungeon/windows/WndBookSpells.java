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

import dev.catailog.vanisheddungeon.Chrome;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.VDSettings;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.actors.hero.gravekeeper.AutoGather;
import dev.catailog.vanisheddungeon.actors.hero.gravekeeper.BookSpell;
import dev.catailog.vanisheddungeon.items.artifacts.BookOfTheDead;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.ui.CastBadge;
import dev.catailog.vanisheddungeon.ui.CoachMark;
import dev.catailog.vanisheddungeon.ui.HeroIcon;
import dev.catailog.vanisheddungeon.ui.IconButton;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.DeviceCompat;

import java.util.ArrayList;

public class WndBookSpells extends WndScaffold {

	public static int BTN_SIZE = 20;

	private final BookOfTheDead book;
	private final Hero hero;
	private final boolean info;
	private IconButton lastButton;
	private boolean coached = false;

	public WndBookSpells( BookOfTheDead book, Hero hero, boolean info ) {
		super();
		this.book = book;
		this.hero = hero;
		this.info = info;

		header( info
				? new IconTitle( Icons.INFO.get(), Messages.titleCase( Messages.get( WndBookSpells.class, "info_title" ) ) )
				: new IconTitle( new ItemSprite( book ), Messages.titleCase( Messages.get( WndBookSpells.class, "cast_title" ) ) ) );

		layoutWindow();

		IconButton btnInfo = new IconButton( info ? new ItemSprite( book ) : Icons.INFO.get() ) {
			@Override
			protected void onClick() {
				GameScene.show( new WndBookSpells( book, hero, !info ) );
				hide();
			}
		};
		btnInfo.setRect( width - closeInset() - 16, 0, 16, 16 );
		add( btnInfo );

		if (VDSettings.interfaceSize() != 2) {
			offset( 0, (int)(GameScene.uiCamera.height / 2 - 30 - height / 2) );
		}
	}

	@Override
	protected int fixedWidth() {
		return WIDTH_MIN;
	}

	@Override
	protected int headerRightInset() {
		return 16;
	}

	@Override
	protected float layoutBody( int width ) {
		Component body = bodyContent();

		RenderedTextBlock msg = PixelScene.renderTextBlock( Messages.get( WndBookSpells.class,
				info ? "info_desc" : DeviceCompat.isDesktop() ? "cast_desc_desktop" : "cast_desc_mobile",
				book.usage(), book.capacity() ), 6 );
		msg.maxWidth( width );
		msg.setPos( 0, 0 );
		body.add( msg );

		int top = (int)msg.bottom() + 4;
		int perRow = Math.max( 1, (width - 2) / (BTN_SIZE + 4) );

		boolean first = true;
		for (int tier = 1; tier <= Talent.MAX_TALENT_TIERS; tier++) {
			ArrayList<BookSpell> spells = BookSpell.getSpellList( hero, tier );
			if (spells.isEmpty()) continue;

			if (!first) {
				ColorBlock sep = new ColorBlock( width, 1, 0xFF000000 );
				sep.y = top + 1;
				body.add( sep );
				top += 4;
			}
			first = false;

			int index = 0;
			for (BookSpell spell : spells) {
				IconButton spellBtn = new SpellButton( spell );
				body.add( spellBtn );
				lastButton = spellBtn;

				int column = index % perRow;
				int row = index / perRow;
				int inRow = Math.min( perRow, spells.size() - row * perRow );
				int left = 2 + (width - inRow * (BTN_SIZE + 4)) / 2 + column * (BTN_SIZE + 4);
				spellBtn.setRect( left, top + row * (BTN_SIZE + 4), BTN_SIZE, BTN_SIZE );
				index++;
			}

			top += ((spells.size() + perRow - 1) / perRow) * (BTN_SIZE + 4);
		}

		return top;
	}

	//위의 단추를 가리키면 말풍선이 아래의 단추를 가리므로 맨 아래의 단추를 가리킨다
	@Override
	public synchronized void update() {
		super.update();
		if (coached || info || lastButton == null) return;
		coached = true;
		CoachMark.showOnce( lastButton, "quick_cast" );
	}

	public class SpellButton extends IconButton {

		BookSpell spell;

		NinePatch bg;
		BitmapText badge;

		public SpellButton( BookSpell spell ) {
			super( new HeroIcon( spell ) );

			this.spell = spell;

			if (!book.canCast( Dungeon.hero, spell )) {
				icon.alpha( 0.3f );
			} else if (spell == AutoGather.INSTANCE && book.autoGather) {
				icon.brightness( 3 );
			}

			bg = Chrome.get( Chrome.Type.GREY_BUTTON_TR );
			addToBack( bg );
			badge = CastBadge.add( this, spell, Dungeon.hero );
		}

		@Override
		protected void layout() {
			super.layout();

			if (bg != null) {
				bg.size( width, height );
				bg.x = x;
				bg.y = y;
			}
			CastBadge.place( badge, this );
		}

		@Override
		protected void onClick() {
			if (info) {
				showInfo();
			} else {
				cast();
			}
		}

		private void cast() {
			hide();
			spell.tryCast( book, Dungeon.hero );
		}

		private void showInfo() {
			GameScene.show( new WndTitledMessage( new HeroIcon( spell ), Messages.titleCase( spell.name() ), spell.desc() ) );
		}

		@Override
		protected boolean onLongClick() {
			QuickCastMenu.register( WndBookSpells.this, spell );
			return true;
		}

		@Override
		protected void onRightClick() {
			super.onRightClick();
			QuickCastMenu.menu( this, WndBookSpells.this, spell, this::cast, this::showInfo );
		}

		@Override
		protected String hoverText() {
			return "_" + Messages.titleCase( spell.name() ) + "_\n" + spell.shortDesc();
		}
	}
}
