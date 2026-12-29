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

package dev.catailog.vanisheddungeon.actors.mobs;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.PandoraPlagues.Plague;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.PandoraBoxSprite;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;

import java.util.Locale;

public class PandoraBox extends Mob {

	{
		spriteClass = PandoraBoxSprite.class;

		HP = HT = 1;
		EXP = 0;
		defenseSkill = 0;

		state = PASSIVE;
		alignment = Alignment.NEUTRAL;

		properties.add( Property.IMMOVABLE );
		properties.add( Property.INORGANIC );
	}

	private Plague kind = Plague.HOPE;
	private boolean open = false;

	static PandoraBox of( Plague kind ) {
		PandoraBox box = new PandoraBox();
		box.kind = kind;
		return box;
	}

	public Plague kind() {
		return kind;
	}

	public boolean open() {
		return open;
	}

	private boolean openable() {
		Pandora boss = Pandora.live();
		return boss != null && boss.mayOpen( this );
	}

	void breakOpen() {
		open = true;
		if (sprite == null) return;
		Sample.INSTANCE.play( Assets.Sounds.UNLOCK );
		redress();
		if (sprite instanceof PandoraBoxSprite) ((PandoraBoxSprite) sprite).burstOpen();
	}

	void redress() {
		if (sprite instanceof PandoraBoxSprite) dress( (PandoraBoxSprite) sprite );
	}

	public void dress( PandoraBoxSprite picture ) {
		picture.dress( kind, open, openable(), open && (kind == Plague.HOPE || Pandora.live() != null) );
	}

	@Override
	public CharSprite sprite() {
		CharSprite picture = super.sprite();
		if (picture instanceof PandoraBoxSprite) dress( (PandoraBoxSprite) picture );
		return picture;
	}

	@Override
	public String name() {
		return Messages.get( this, kind.name().toLowerCase( Locale.ROOT ) );
	}

	@Override
	public String description() {
		String desc = Messages.get( this, kind.name().toLowerCase( Locale.ROOT ) + "_desc" );
		return desc + "\n\n" + Messages.get( this, open ? "opened" : openable() ? "ready" : kind == Plague.HOPE ? "last" : "shut" );
	}

	@Override
	public boolean interact( Char ch ) {
		Pandora boss = Pandora.live();
		if (ch != Dungeon.hero || boss == null || open) return true;
		if (!openable()) {
			GLog.w( Messages.get( this, kind == Plague.HOPE ? "log_last" : "log_shut" ) );
			return true;
		}
		Hero hero = Dungeon.hero;
		hero.busy();
		hero.sprite.operate( pos, new Callback() {
			@Override
			public void call() {
				boss.open( PandoraBox.this );
				hero.sprite.idle();
				hero.spendAndNext( TICK );
			}
		} );
		return false;
	}

	@Override
	public boolean isInvulnerable( Class effect ) {
		return true;
	}

	@Override
	protected boolean tellsInvulnerable() {
		return false;
	}

	@Override
	public void damage( int dmg, Object src ) {
	}

	@Override
	protected boolean act() {
		spend( TICK );
		return true;
	}

	@Override
	public boolean interruptsHero() {
		return false;
	}

	@Override
	public boolean add( Buff buff ) {
		return false;
	}

	private static final String KIND = "kind";
	private static final String OPEN = "open";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( KIND, kind );
		bundle.put( OPEN, open );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		kind = bundle.getEnum( KIND, Plague.class );
		open = bundle.getBoolean( OPEN );
	}
}
