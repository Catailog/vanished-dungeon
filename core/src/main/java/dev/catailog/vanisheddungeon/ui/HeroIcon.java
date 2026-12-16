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

package dev.catailog.vanisheddungeon.ui;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.actors.hero.HeroMastery;
import dev.catailog.vanisheddungeon.actors.hero.HeroSubClass;
import dev.catailog.vanisheddungeon.actors.hero.abilities.ArmorAbility;
import dev.catailog.vanisheddungeon.actors.hero.QuickCast;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;

//icons for hero subclasses and abilities atm, maybe add classes?
public class HeroIcon extends Image {

	private static TextureFilm film;
	private static final int SIZE = 16;

	//transparent icon
	public static final int NONE    = 127;

	//subclasses
	public static final int BERSERKER   = 0;
	public static final int GLADIATOR   = 1;
	public static final int ASSASSIN    = 4;
	public static final int FREERUNNER  = 5;

	public static final int EXECUTIONER    = 112;
	public static final int ERODED         = 113;
	public static final int CONDEMNER      = 114;
	public static final int JUDGE          = 115;
	public static final int FIENDISH_BLADE = 116;
	public static final int DEVOURER_BLADE = 117;

	//abilities
	public static final int HEROIC_LEAP     = 16;
	public static final int SHOCKWAVE       = 17;
	public static final int ENDURE          = 18;
	public static final int SMOKE_BOMB      = 22;
	public static final int DEATH_MARK      = 23;
	public static final int SHADOW_CLONE    = 24;
	public static final int RATMOGRIFY      = 34;

	public static final int SUMMON_DEAD         = 128;
	public static final int WRATH_OF_THE_DEAD   = 129;
	public static final int SHROUD_OF_THE_DEAD  = 130;
	public static final int GATHER_THE_DEAD     = 131;
	public static final int TEMPERING_RITE      = 132;
	public static final int SOUL_OFFERING       = 133;
	public static final int PRICE_OF_THE_LIVING = 134;
	public static final int STITCHED_BODY       = 135;
	public static final int WANDERING_SOUL      = 136;
	public static final int HOOKED_HAND         = 137;
	public static final int PATCHED_FLESH       = 138;
	public static final int BECOMING_SPIRIT     = 139;
	public static final int AUTO_GATHER         = 140;
	public static final int DEATH_SENTENCE      = 141;
	public static final int SOUL_PURGE          = 142;
	public static final int DIRECT_ABOMINATION  = 152;

	public static final int ROLL_THE_DICE       = 143;
	public static final int BLOOD_STAKES        = 144;
	public static final int MARKED_CARDS        = 145;
	public static final int SWITCHEROO          = 146;
	public static final int RENEGOTIATE         = 147;
	public static final int BOLD_BET            = 148;
	public static final int GAMBLE              = 149;
	public static final int DEPOSIT             = 150;
	public static final int FOLD                = 151;

	//빠른 시전 주문은 행동 표시용으로 배경 없는 아이콘을 이만큼 뒤 칸에 따로 둔다
	public static final int SPELL_ACTION_OFFSET      = 32;

	//action indicator visuals
	public static final int BERSERK         = 104;
	public static final int COMBO           = 105;
	public static final int PREPARATION     = 106;
	public static final int MOMENTUM        = 107;

	public HeroIcon(HeroSubClass subCls){
		super( Assets.Interfaces.HERO_ICONS );
		if (film == null){
			film = new TextureFilm(texture, SIZE, SIZE);
		}
		frame(film.get(subCls.icon()));
	}

	public HeroIcon(HeroMastery mastery){
		super( Assets.Interfaces.HERO_ICONS );
		if (film == null){
			film = new TextureFilm(texture, SIZE, SIZE);
		}
		frame(film.get(mastery.icon()));
	}

	public HeroIcon(int icon){
		super( Assets.Interfaces.HERO_ICONS );
		if (film == null){
			film = new TextureFilm(texture, SIZE, SIZE);
		}
		frame(film.get(icon));
	}

	public HeroIcon(ArmorAbility abil){
		super( Assets.Interfaces.HERO_ICONS );
		if (film == null){
			film = new TextureFilm(texture, SIZE, SIZE);
		}
		frame(film.get(abil.icon()));
	}

	public HeroIcon(ActionIndicator.Action action){
		super( Assets.Interfaces.HERO_ICONS );
		if (film == null){
			film = new TextureFilm(texture, SIZE, SIZE);
		}
		frame(film.get(action.actionIcon()));
	}

	public HeroIcon(QuickCast cast){
		this(cast.quickIcon() + SPELL_ACTION_OFFSET);
	}

}
