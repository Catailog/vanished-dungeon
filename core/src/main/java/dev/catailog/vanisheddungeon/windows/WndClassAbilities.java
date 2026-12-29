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
import dev.catailog.vanisheddungeon.VDSettings;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.actors.hero.ability.ClassAbility;
import dev.catailog.vanisheddungeon.items.BarbedHarpoon;
import dev.catailog.vanisheddungeon.items.ClassTool;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.weapon.melee.EvilSword;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.ui.CastBadge;
import dev.catailog.vanisheddungeon.ui.CoachMark;
import dev.catailog.vanisheddungeon.ui.HeroIcon;
import dev.catailog.vanisheddungeon.ui.Window;
import dev.catailog.vanisheddungeon.ui.IconButton;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.DeviceCompat;

import java.util.ArrayList;

public class WndClassAbilities extends WndScaffold {

	public static int BTN_SIZE = 20;

	private final Item tool;
	private final Hero hero;
	private final ArrayList<ClassAbility> abilities;
	private final boolean info;
	private IconButton lastButton;
	private boolean coached = false;

	public WndClassAbilities( Item tool, Hero hero, ArrayList<ClassAbility> abilities, boolean info ) {
		super();
		this.tool = tool;
		this.hero = hero;
		this.abilities = abilities;
		this.info = info;

		header( info
				? new IconTitle( Icons.INFO.get(), Messages.titleCase( Messages.get( WndClassAbilities.class, "info_title" ) ) )
				: new IconTitle( new ItemSprite( tool ), Messages.titleCase( Messages.get( WndClassAbilities.class,
						tool instanceof EvilSword ? "whisper_title" : tool instanceof BarbedHarpoon ? "aim_title" : "divine_title" ) ) ) );

		layoutWindow();

		IconButton btnInfo = new IconButton( info ? new ItemSprite( tool ) : Icons.INFO.get() ) {
			@Override
			protected void onClick() {
				GameScene.show( new WndClassAbilities( WndClassAbilities.this.tool, WndClassAbilities.this.hero,
						WndClassAbilities.this.abilities, !WndClassAbilities.this.info ) );
				hide();
			}
		};
		btnInfo.setRect( width - closeInset() - 16, 0, 16, 16 );
		add( btnInfo );

		if (VDSettings.interfaceSize() != 2) {
			offset( 0, (int)(GameScene.uiCamera.height / 2 - 30 - height / 2) );
		}
	}

	public static Window infoWindow( ClassAbility ability ) {
		return new WndTitledMessage( new HeroIcon( ability ), Messages.titleCase( ability.name() ), ability.desc() );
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

		String key = info ? "info_desc" : DeviceCompat.isDesktop() ? "cast_desc_desktop" : "cast_desc_mobile";
		RenderedTextBlock msg = PixelScene.renderTextBlock( Messages.get( WndClassAbilities.class, key ), 6 );
		msg.maxWidth( width );
		msg.setPos( 0, 0 );
		body.add( msg );

		int top = (int)msg.bottom() + 4;
		int perRow = Math.max( 1, (width - 2) / (BTN_SIZE + 4) );

		boolean first = true;
		for (int tier = 1; tier <= Talent.MAX_TALENT_TIERS; tier++) {
			ArrayList<ClassAbility> inTier = new ArrayList<>();
			for (ClassAbility ability : abilities) {
				if (ability.tier() == tier) inTier.add( ability );
			}
			if (inTier.isEmpty()) continue;

			if (!first) {
				ColorBlock sep = new ColorBlock( width, 1, 0xFF000000 );
				sep.y = top + 1;
				body.add( sep );
				top += 4;
			}
			first = false;

			int index = 0;
			for (ClassAbility ability : inTier) {
				IconButton button = new AbilityButton( ability );
				body.add( button );
				lastButton = button;

				int column = index % perRow;
				int row = index / perRow;
				int inRow = Math.min( perRow, inTier.size() - row * perRow );
				int left = 2 + (width - inRow * (BTN_SIZE + 4)) / 2 + column * (BTN_SIZE + 4);
				button.setRect( left, top + row * (BTN_SIZE + 4), BTN_SIZE, BTN_SIZE );
				index++;
			}
			top += ((inTier.size() + perRow - 1) / perRow) * (BTN_SIZE + 4);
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

	public class AbilityButton extends IconButton {

		private final ClassAbility ability, shown;
		private NinePatch bg;
		private BitmapText badge;

		public AbilityButton( ClassAbility ability ) {
			super( new HeroIcon( info ? ability : ability.current( hero ) ) );
			this.ability = ability;
			shown = info ? ability : ability.current( hero );

			if (!shown.ready( hero )) icon.alpha( 0.3f );

			bg = Chrome.get( Chrome.Type.GREY_BUTTON_TR );
			addToBack( bg );
			badge = CastBadge.add( this, shown, hero );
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
				use();
			}
		}

		private void use() {
			hide();
			ClassTool.useAbility( ability, hero );
		}

		private void showInfo() {
			GameScene.show( infoWindow( ability ) );
		}

		@Override
		protected boolean onLongClick() {
			QuickCastMenu.register( WndClassAbilities.this, ability );
			return true;
		}

		@Override
		protected void onRightClick() {
			super.onRightClick();
			QuickCastMenu.menu( this, WndClassAbilities.this, ability, this::use, this::showInfo );
		}

		@Override
		protected String hoverText() {
			float wait = shown.remaining( hero );
			return "_" + Messages.titleCase( shown.name() ) + "_"
					+ (wait > 0f ? " " + Messages.get( ClassTool.class, "waiting", Math.round( wait ) ) : "") + "\n" + shown.shortDesc();
		}
	}
}
