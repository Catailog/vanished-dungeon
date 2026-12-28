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

import dev.catailog.vanisheddungeon.sprites.MoiraiSprite;
import dev.catailog.vanisheddungeon.sprites.SisyphusSprite;
import dev.catailog.vanisheddungeon.sprites.AionSprite;
import dev.catailog.vanisheddungeon.sprites.GorgonMerchantSprite;
import com.watabou.noosa.Image;
import dev.catailog.vanisheddungeon.Legacy;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.items.armor.ClothArmor;
import dev.catailog.vanisheddungeon.journal.Document;
import dev.catailog.vanisheddungeon.items.food.Food;
import dev.catailog.vanisheddungeon.extras.Extras;
import dev.catailog.vanisheddungeon.items.potions.PotionOfHealing;
import dev.catailog.vanisheddungeon.items.potions.PotionOfStrength;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfIdentify;
import dev.catailog.vanisheddungeon.items.weapon.missiles.ThrowingStone;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.plants.Sungrass;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.IasonSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.sprites.RatKingSprite;
import dev.catailog.vanisheddungeon.ui.IconButton;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.LegacyButton;
import dev.catailog.vanisheddungeon.ui.LegacyGroups;
import dev.catailog.vanisheddungeon.ui.ObolAmount;
import dev.catailog.vanisheddungeon.ui.ToggleSwitch;
import dev.catailog.vanisheddungeon.ui.Window;

public class WndLegacy extends WndScaffold {

	private static final int ROW_GAP     = 6;
	private static final int TOP_ROW     = 16;

	private final ObolAmount balance;
	private final IconButton info;
	private final ToggleSwitch toggle;
	private final IconButton reset;
	private final LegacyGroups groups;

	//스위치 손잡이가 다 넘어간 걸 보여 준 뒤에 새 상태로 창을 다시 엶
	private boolean reopenWhenSettled = false;

	public WndLegacy() {
		super();

		header( new IconTitle( Icons.get( Icons.OBOL ), Messages.titleCase( Messages.get( this, "title" ) ) ) );

		balance = new ObolAmount( Legacy.obols(), 8 );
		balance.hardlight( Window.TITLE_COLOR );
		addToBody( balance );

		info = new IconButton( Icons.get( Icons.INFO ) ) {
			@Override
			protected void onClick() {
				super.onClick();
				VanishedDungeon.scene().addToFront( new WndTitledMessage( Icons.get( Icons.OBOL ),
						Messages.titleCase( Messages.get( WndLegacy.class, "info_title" ) ),
						Messages.get( WndLegacy.class, "info" ) + "\n\n" + Legacy.rewardRules( 0 )
								+ "\n\n" + Messages.get( WndLegacy.class, "info_seeded" ) ) );
			}
		};
		addToBody( info );

		groups = new LegacyGroups( upgrade -> !upgrade.available() ? null : new LegacyButton( icon( upgrade ), upgrade.title(),
				Legacy.level( upgrade ), upgrade.maxLevel(), Legacy.isEnabled(), Legacy.nextPrice( upgrade ), Legacy.obols(),
				() -> VanishedDungeon.scene().addToFront( new WndLegacyUpgrade( upgrade, this::reopen ) ) ) );
		groups.addCell( Legacy.Category.KNOWLEDGE, hintCell() );
		addToBody( groups );

		toggle = new ToggleSwitch( Messages.get( this, "switch_on" ), Messages.get( this, "switch_off" ), 6, Legacy.isEnabled() ) {
			@Override
			protected void onToggle( boolean on ) {
				Legacy.setEnabled( on );
				reopenWhenSettled = true;
			}
		};
		addToBody( toggle );

		reset = new IconButton( Icons.REPEAT.get() ) {
			@Override
			protected void onClick() {
				super.onClick();
				confirmReset();
			}

			@Override
			protected String hoverText() {
				return Messages.get( WndLegacy.class, "reset" );
			}
		};
		reset.enable( Legacy.spent() > 0 );
		addToBody( reset );

		layoutWindow();
	}

	@Override
	public void hide() {
		super.hide();
		Extras.onLegacyClosed();
	}

	private void confirmReset() {
		VanishedDungeon.scene().addToFront( new WndOptions( Icons.get( Icons.OBOL ),
				Messages.get( this, "reset" ),
				Messages.get( this, "reset_confirm", Legacy.spent() ),
				Messages.get( this, "reset_yes" ),
				Messages.get( this, "reset_no" ) ) {
			@Override
			protected void onSelect( int index ) {
				if (index == 0) {
					Legacy.reset();
					reopen();
				}
			}
		} );
	}

	public static Image icon( Legacy.Upgrade upgrade ) {
		switch (upgrade) {
			case HEALTH:         return Icons.get( Icons.HEART_SML );
			case START_POTION:   return new ItemSprite( new PotionOfHealing() );
			case START_SCROLL:   return new ItemSprite( new ScrollOfIdentify() );
			case START_GOLD:     return new ItemSprite( ItemSpriteSheet.GOLD );
			case BOSS_BONUS:     return Icons.get( Icons.SKULL );
			case START_STRENGTH: return new ItemSprite( new PotionOfStrength() );
			case REVIVE:         return new ItemSprite( ItemSpriteSheet.ANKH );
			case TRINKET_REROLL: return new ItemSprite( ItemSpriteSheet.TRINKET_CATA );
			case START_SEED:     return new ItemSprite( new Sungrass.Seed() );
			case START_ARMOR:    return new ItemSprite( new ClothArmor() );
			case TRINKET_CHOICE: return new ItemSprite( ItemSpriteSheet.TRINKET_HOLDER );
			case KNOW_POTION:    return new ItemSprite( ItemSpriteSheet.POTION_HOLDER );
			case KNOW_SCROLL:    return new ItemSprite( ItemSpriteSheet.SCROLL_HOLDER );
			case KNOW_RING:      return new ItemSprite( ItemSpriteSheet.RING_HOLDER );
			case RAT_KING_ROOM:  return new Image( new RatKingSprite() );
			case START_DEW:      return new ItemSprite( ItemSpriteSheet.DEWDROP );
			case START_FOOD:     return new ItemSprite( new Food() );
			case START_ENERGY:   return new ItemSprite( ItemSpriteSheet.ENERGY );
			case START_MISSILE:  return new ItemSprite( new ThrowingStone() );
			case QUEST_ORE:      return new ItemSprite( ItemSpriteSheet.ORE );
			case PASSAGE:        return new ItemSprite( ItemSpriteSheet.EXOTIC_ISAZ );
			case IASON_KILLS:    return new Image( new IasonSprite() );
			case GORGON_FLOOR:   return new Image( new GorgonMerchantSprite() );
			case AION_TURNS:     return new Image( new AionSprite() );
			case SMINTHEUS_PRICE: return new ItemSprite( ItemSpriteSheet.FAKE_KINGS_CROWN );
			case SISYPHUS_CLIMB: return new Image( new SisyphusSprite() );
			case MOIRAI_FLOOR:   return new Image( new MoiraiSprite() );
			default:             return Icons.get( Icons.OBOL );
		}
	}

	//숨겨진 보스 단서 쪽지 칸. 모서리 숫자는 찾은 쪽지/전체 쪽지이고, 다 찾으면 구매 완료로 보인다
	private LegacyButton hintCell() {
		boolean left = !Legacy.hintsLeft().isEmpty();
		int found = 0, total = 0;
		for (Document doc : Document.HIDDEN_BOSS_HINTS) {
			for (String page : doc.pageNames()) {
				total++;
				if (doc.isPageFound( page )) found++;
			}
		}
		return new LegacyButton( hintIcon(), Messages.get( this, "hint_title" ), found, total, true,
				left ? Legacy.HINT_PRICE : -1, Legacy.obols(),
				() -> VanishedDungeon.scene().addToFront( new WndLegacyHint( this::reopen ) ) );
	}

	public static Image hintIcon() {
		return Document.HIDDEN_BOSS_HINTS[0].pageSprite();
	}

	private void reopen() {
		hide();
		VanishedDungeon.scene().add( new WndLegacy() );
	}

	@Override
	public void update() {
		super.update();
		if (reopenWhenSettled && toggle.settled()) {
			reopenWhenSettled = false;
			reopen();
		}
	}

	@Override
	protected float layoutBody( int width ) {
		info.setRect( width - TOP_ROW, 0, TOP_ROW, TOP_ROW );
		reset.setRect( info.left() - GAP - TOP_ROW, 0, TOP_ROW, TOP_ROW );
		float right = reset.left() - GAP;
		//스위치 글이 긴 언어에서는 오볼과 한 줄에 다 들어가지 않는다
		boolean fits = balance.width() + GAP <= right - toggle.reqWidth();
		if (!fits) right = width;
		toggle.setRect( right - toggle.reqWidth(), fits ? 0 : TOP_ROW, toggle.reqWidth(), TOP_ROW );
		balance.setPos( 0, (TOP_ROW - balance.height()) / 2f );
		PixelScene.align( balance );

		groups.setRect( 0, toggle.bottom() + ROW_GAP, width, 0 );
		return groups.bottom();
	}
}
