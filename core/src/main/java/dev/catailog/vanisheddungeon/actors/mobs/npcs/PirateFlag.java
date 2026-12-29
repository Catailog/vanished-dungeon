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

package dev.catailog.vanisheddungeon.actors.mobs.npcs;

import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.RaiderTalents;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.PirateFlagSprite;

//해적이 꽂은 검은 깃발. 아군으로 치지 않아야 아군을 세는 특성과 효과에 걸리지 않는다
public class PirateFlag extends NPC {

	public static final int STANDING_ICON = 812;

	{
		spriteClass = PirateFlagSprite.class;

		defenseSkill = 0;

		properties.add( Property.IMMOVABLE );
		properties.add( Property.OBJECT );
		properties.add( Property.UNAFFECTED );
	}

	public static PirateFlag standing( Hero hero ) {
		RaiderTalents.FlagPlanted planted = hero == null ? null : hero.buff( RaiderTalents.FlagPlanted.class );
		return planted == null ? null : planted.flag();
	}

	public static PirateFlag plant( int cell ) {
		PirateFlag flag = new PirateFlag();
		flag.pos = cell;
		GameScene.add( flag );
		Buff.affect( flag, Standing.class );
		if (Dungeon.level.heroFOV[cell]) CellEmitter.get( cell ).burst( Speck.factory( Speck.DUST ), 5 );
		Dungeon.level.occupyCell( flag );
		return flag;
	}

	//남은 턴은 영웅의 FlagPlanted가 세고, 여기서는 깃발을 살펴볼 때 보이기만 한다
	public static class Standing extends Buff {

		@Override
		public boolean isOwnState() {
			return true;
		}

		private RaiderTalents.FlagPlanted planted() {
			return Dungeon.hero == null ? null : Dungeon.hero.buff( RaiderTalents.FlagPlanted.class );
		}

		@Override
		public boolean act() {
			spend( TICK );
			return true;
		}

		@Override
		public int icon() {
			return BuffIndicator.TIME;
		}

		@Override
		public int talentIcon() {
			return STANDING_ICON;
		}

		@Override
		public float iconFadePercent() {
			return planted() == null ? 0f : planted().iconFadePercent();
		}

		@Override
		public String iconTextDisplay() {
			return planted() == null ? "" : planted().iconTextDisplay();
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", iconTextDisplay() );
		}
	}

	@Override
	protected boolean act() {
		//부활이나 금고 출입으로 영웅의 버프가 한꺼번에 떨어지면 깃발만 남는다
		if (standing( Dungeon.hero ) != this) clearAway();
		else                                  spend( TICK );
		return true;
	}

	@Override
	public boolean showsHealthBar() {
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
	public boolean surprisedBy( Char enemy, boolean attacking ) {
		return false;
	}

	@Override
	public void destroy() {
		super.destroy();
		if (Dungeon.hero != null) {
			RaiderTalents.FlagPlanted planted = Dungeon.hero.buff( RaiderTalents.FlagPlanted.class );
			if (planted != null && planted.holds( this )) planted.detach();
		}
	}

	@Override
	public boolean interact( Char c ) {
		return false;
	}

	@Override
	public float spawningWeight() {
		return 0;
	}
}
