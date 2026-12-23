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

import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.HeroSprite;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

public class RatForm extends FlavourBuff {

	{
		type = buffType.NEGATIVE;
		announced = true;
	}

	@Override
	public boolean attachTo( Char target ) {
		if (super.attachTo( target )) {
			if (target instanceof Hero) ((Hero) target).updateHT( false );
			return true;
		}
		return false;
	}

	@Override
	public void detach() {
		super.detach();
		if (target instanceof Hero) ((Hero) target).updateHT( false );
	}

	public float damageCut = 0f;
	private float duration = 1f;

	public static RatForm affect( Hero hero, float turns, float cut ) {
		RatForm form = Buff.affect( hero, RatForm.class );
		//이미 쥐이면 남은 턴에 더하지 않고 새로 정함
		form.timeToNow();
		Buff.affect( hero, RatForm.class, turns );
		form.duration = Math.max( 1f, turns );
		form.damageCut = cut;
		return form;
	}

	//쥐인 동안은 마법도 꺼진다: 주문서, 마법 막대, 주문, 유물, 반지, 마법 부여, 각인이 듣지 않는다
	public static boolean isRat( Char ch ) {
		return ch.buff( RatForm.class ) != null;
	}

	public static String blockText( Hero hero ) {
		return isRat( hero ) ? Messages.get( RatForm.class, "no_items" ) : null;
	}

	public static boolean blocksItems( Hero hero ) {
		if (!isRat( hero )) return false;
		GLog.w( blockText( hero ) );
		return true;
	}

	@Override
	public int icon() {
		return BuffIndicator.DISGUISE;
	}

	@Override
	public void tintIcon( Image icon ) {
		icon.resetColor();
	}

	@Override
	public float iconFadePercent() {
		return Math.max( 0, (duration - visualcooldown()) / duration );
	}

	@Override
	public void fx( boolean on ) {
		if (target.sprite instanceof HeroSprite) {
			CellEmitter.get( target.pos ).burst( Speck.factory( Speck.WOOL ), 6 );
			((HeroSprite) target.sprite).refreshLook();
			GameScene.updateAvatar();
		}
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc", Math.round( damageCut * 100 ), dispTurns() );
	}

	private static final String CUT = "damage_cut";
	private static final String DURATION_KEY = "duration";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( CUT, damageCut );
		bundle.put( DURATION_KEY, duration );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		damageCut = bundle.getFloat( CUT );
		duration = Math.max( 1f, bundle.getFloat( DURATION_KEY ) );
	}
}
