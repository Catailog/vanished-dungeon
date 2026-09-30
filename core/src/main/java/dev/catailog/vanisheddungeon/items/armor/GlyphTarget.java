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

package dev.catailog.vanisheddungeon.items.armor;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.items.BrokenSeal;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.windows.WndOptions;

import java.util.Arrays;

public class GlyphTarget {

	public interface Chooser {
		void onChosen( GlyphTarget target );
	}

	private enum Slot {
		PLAIN,
		ARMOR,
		SEAL
	}

	public final Armor armor;
	private final Slot slot;

	private GlyphTarget( Armor armor, Slot slot ) {
		this.armor = armor;
		this.slot = slot;
	}

	private BrokenSeal seal;

	private static int rank() {
		return Dungeon.hero == null ? 0 : Dungeon.hero.pointsInTalent( Talent.RUNIC_TRANSFERENCE );
	}

	public static boolean sealSelectable( Item item ) {
		return item instanceof BrokenSeal && rank() >= 1;
	}

	public Item item() {
		return armor != null ? armor : seal;
	}

	private boolean onSeal() {
		return slot == Slot.SEAL;
	}

	public Armor.Glyph current() {
		if (onSeal()) return seal.getGlyph();
		if (slot == Slot.ARMOR && seal.getGlyph() != null) return armor.ownGlyph;
		return armor.glyph;
	}

	private boolean leavesOutPowerful() {
		return onSeal() && rank() == 1;
	}

	@SuppressWarnings("unchecked")
	public Armor.Glyph roll( Class<? extends Armor.Glyph>... ignore ) {
		Armor.Glyph glyph;
		do {
			glyph = Armor.Glyph.random( ignore );
		} while (leavesOutPowerful() && Arrays.asList( Armor.Glyph.rare ).contains( glyph.getClass() ));
		return glyph;
	}

	@SuppressWarnings("unchecked")
	public Armor.Glyph roll() {
		Armor.Glyph current = current();
		return current == null ? roll( new Class[0] ) : roll( current.getClass() );
	}

	public void inscribe( Armor.Glyph glyph ) {
		switch (slot) {
			case SEAL:
				if (armor != null) {
					armor.inscribeSeal( glyph );
				} else {
					seal.setGlyph( glyph );
				}
				break;
			case ARMOR:
				armor.inscribeOwn( glyph );
				break;
			default:
				armor.inscribe( glyph );
		}
	}

	public static void choose( final Armor armor, final Chooser chooser, final Runnable onCancel ) {
		final BrokenSeal affixed = armor.checkSeal();
		if (affixed == null || rank() < 1) {
			chooser.onChosen( new GlyphTarget( armor, Slot.PLAIN ) );
			return;
		}

		String message = Messages.get( GlyphTarget.class, "choose" )
				+ "\n\n" + Messages.get( GlyphTarget.class, "armor_note" );
		if (affixed.getGlyph() != null) {
			message += " " + Messages.get( GlyphTarget.class, "armor_hidden" );
		}
		if (rank() == 1) {
			message += "\n\n" + Messages.get( GlyphTarget.class, "seal_note" );
		}

		GameScene.show( new WndOptions( new ItemSprite( armor ),
				Messages.titleCase( Messages.get( GlyphTarget.class, "title" ) ),
				message,
				Messages.titleCase( Messages.get( GlyphTarget.class, "armor" ) ),
				Messages.titleCase( Messages.get( GlyphTarget.class, "seal" ) ),
				Messages.get( GlyphTarget.class, "cancel" ) ) {
			@Override
			protected void onSelect( int index ) {
				if (index == 0 || index == 1) {
					GlyphTarget target = new GlyphTarget( armor, index == 0 ? Slot.ARMOR : Slot.SEAL );
					target.seal = affixed;
					chooser.onChosen( target );
				} else if (onCancel != null) {
					onCancel.run();
				}
			}

			@Override
			public void onBackPressed() {
				super.onBackPressed();
				if (onCancel != null) onCancel.run();
			}
		} );
	}

	public static void confirmSeal( final BrokenSeal seal, final Chooser chooser, final Runnable onCancel ) {
		final GlyphTarget target = new GlyphTarget( null, Slot.SEAL );
		target.seal = seal;

		if (rank() != 1) {
			chooser.onChosen( target );
			return;
		}

		GameScene.show( new WndOptions( new ItemSprite( seal ),
				Messages.titleCase( Messages.get( GlyphTarget.class, "seal" ) ),
				Messages.get( GlyphTarget.class, "seal_note" ),
				Messages.get( GlyphTarget.class, "continue" ),
				Messages.get( GlyphTarget.class, "cancel" ) ) {
			@Override
			protected void onSelect( int index ) {
				if (index == 0) {
					chooser.onChosen( target );
				} else if (onCancel != null) {
					onCancel.run();
				}
			}

			@Override
			public void onBackPressed() {
				super.onBackPressed();
				if (onCancel != null) onCancel.run();
			}
		} );
	}

	public static void chooseFor( Item item, Chooser chooser, Runnable onCancel ) {
		if (item instanceof BrokenSeal) {
			confirmSeal( (BrokenSeal) item, chooser, onCancel );
		} else {
			choose( (Armor) item, chooser, onCancel );
		}
	}
}
