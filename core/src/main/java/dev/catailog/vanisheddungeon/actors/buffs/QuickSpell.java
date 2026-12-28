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

package dev.catailog.vanisheddungeon.actors.buffs;

import dev.catailog.vanisheddungeon.items.QuickCastSlot;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.QuickCast;
import dev.catailog.vanisheddungeon.ui.ActionIndicator;
import dev.catailog.vanisheddungeon.ui.HeroIcon;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Visual;
import com.watabou.utils.Bundle;

public class QuickSpell extends Buff implements ActionIndicator.Action {

	{
		revivePersists = true;
	}

	private QuickCast cast;
	private String shownBadge;
	private int shownIcon;

	public static boolean isSet( Hero hero, QuickCast cast ) {
		QuickSpell quick = hero.buff( QuickSpell.class );
		return quick != null && QuickCast.same( quick.cast, cast );
	}

	public static void toggle( Hero hero, QuickCast cast ) {
		boolean same = isSet( hero, cast );
		QuickSpell old = hero.buff( QuickSpell.class );
		if (old != null) old.detach();
		if (same) return;

		QuickSpell quick = new QuickSpell();
		quick.cast = cast;
		quick.attachTo( hero );
	}

	@Override
	public boolean attachTo( Char target ) {
		if (super.attachTo( target )) {
			if (cast != null) ActionIndicator.setAction( this );
			return true;
		} else {
			return false;
		}
	}

	@Override
	public void detach() {
		super.detach();
		ActionIndicator.clearAction( this );
	}

	private QuickCast current() {
		return target instanceof Hero ? cast.current( (Hero) target ) : cast;
	}

	@Override
	public String actionName() {
		return current().name();
	}

	@Override
	public int actionIcon() {
		return current().quickIcon() + HeroIcon.SPELL_ACTION_OFFSET;
	}

	@Override
	public int indicatorColor() {
		//툴바와 퀵슬롯 칸의 밝은 테두리 색. 회색조 탭에 입히면 테두리는 이 색, 안쪽은 툴바 바탕에 가깝게 나온다
		return 0x62B0C6;
	}

	private String badge() {
		return target instanceof Hero && cast != null ? current().badge( (Hero) target ) : null;
	}

	@Override
	public boolean secondaryStale() {
		if (cast != null && shownIcon != actionIcon()) return true;
		String badge = badge();
		return badge == null ? shownBadge != null : !badge.equals( shownBadge );
	}

	@Override
	public boolean dimmed() {
		return target instanceof Hero && cast != null && !current().ready( (Hero) target );
	}

	@Override
	public Visual secondaryVisual() {
		shownBadge = badge();
		shownIcon = actionIcon();
		if (shownBadge == null) return null;
		BitmapText text = new BitmapText( shownBadge, PixelScene.pixelFont );
		text.measure();
		return text;
	}

	@Override
	public boolean secondaryAtTopLeft() {
		return true;
	}

	@Override
	public Item aimItem() {
		return target instanceof Hero && cast != null && current().aims() ? new QuickCastSlot() : null;
	}

	@Override
	public void doAction() {
		cast.quickCast( (Hero) target );
	}

	private static final String CAST = "cast";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		if (cast != null) bundle.put( CAST, cast.getClass() );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		if (bundle.contains( CAST )) cast = QuickCast.find( bundle.getClass( CAST ) );
	}
}
