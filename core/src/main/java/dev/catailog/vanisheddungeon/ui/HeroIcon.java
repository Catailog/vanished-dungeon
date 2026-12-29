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
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;

//icons for hero subclasses and abilities atm, maybe add classes?
public class HeroIcon extends Image {

	private static TextureFilm film;
	private static final int SIZE = 16;
	static final int COLUMNS = 8;

	//transparent icon
	public static final int NONE    = 127;

	//subclasses and masteries

	public static final int HIGH_KNIGHT    = 0;
	public static final int SEAL_KNIGHT    = 1;
	public static final int WEAPONMASTER   = 2;
	public static final int FORTRESS       = 3;
	public static final int UNBROKEN_SEAL  = 4;
	public static final int SHATTERING_SEAL= 5;

	public static final int NIGHTWALKER    = 8;
	public static final int CUTTHROAT      = 9;
	public static final int SHADE          = 10;
	public static final int VEIL           = 11;
	public static final int STILETTO       = 12;
	public static final int GALE           = 13;

	public static final int THRALLMASTER   = 16;
	public static final int MEDIUM         = 17;
	public static final int LEGION         = 18;
	public static final int ABOMINATION    = 19;
	public static final int SPIRIT         = 20;
	public static final int REAPER         = 21;

	public static final int HIGH_ROLLER    = 24;
	public static final int CARD_SHARP     = 25;
	public static final int ALL_IN         = 26;
	public static final int FAVORITE       = 27;
	public static final int DEALER         = 28;
	public static final int SWINDLER       = 29;

	public static final int HARPOONER      = 40;
	public static final int ABYSS          = 41;
	public static final int HARPOON_RAIN   = 42;
	public static final int RAIDER         = 43;
	public static final int PLUNDER        = 44;
	public static final int BLACK_FLAG     = 45;

	public static final int EXECUTIONER    = 112;
	public static final int ERODED         = 113;
	public static final int CONDEMNER      = 114;
	public static final int JUDGE          = 115;
	public static final int FIENDISH_BLADE = 116;
	public static final int DEVOURER_BLADE = 117;

	//아직 그림이 없는 아이콘. 흰 네모로 보인다
	public static final int BLANK          = 1000;

	//abilities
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
	public static final int FOLD                = 151;

	//마검 능력
	public static final int SWORD_ABSORB        = 157;
	public static final int SWORD_GRAFT         = 158;
	public static final int MALICE_RELEASE      = 153;
	public static final int INESCAPABLE_BLADE   = 154;
	public static final int MOUNTING_KARMA      = 155;
	public static final int FIENDISH_BLOOD      = 156;

	//작살총의 주문
	public static final int HARPOON_SHOT        = 192;
	public static final int HARPOON_PULL        = 193;
	public static final int REEL_IN             = 194;
	public static final int WALL_ROPE           = 195;
	public static final int EBB_TIDE            = 196;
	public static final int ABYSSAL_FANG        = 197;
	public static final int SECOND_HARPOON      = 198;
	public static final int HARPOON_VOLLEY      = 199;
	public static final int BOARDING            = 200;
	public static final int PLANT_FLAG          = 201;
	public static final int ARM_THE_CREW        = 202;

	//빠른 시전 주문은 행동 표시용으로 배경 없는 아이콘을 이만큼 뒤 칸에 따로 둔다
	public static final int SPELL_ACTION_OFFSET      = 32;

	//action indicator visuals
	public static final int BERSERK         = 104;
	public static final int COMBO           = 105;
	public static final int PREPARATION     = 106;
	public static final int MOMENTUM        = 107;

	private static void loadFilm(){
		film = new TextureFilm( LayeredIcons.sheet( Assets.Interfaces.HERO_ICONS ), SIZE, SIZE );

		//폭이 홀수인 그림도 가운데에 오도록 칸 전체가 아니라 그린 크기만 쓴다
		for (IconFigure figure : IconFigure.values()){
			if (figure.isHeroIcon()){
				int icon = figure.top / SIZE * COLUMNS + figure.left / SIZE;
				film.add( icon, figure.left, figure.top, figure.left + figure.width, figure.top + figure.height );
			}
		}
	}

	public HeroIcon(HeroSubClass subCls){
		this( subCls.icon() );
	}

	public HeroIcon(HeroMastery mastery){
		this( mastery.icon() );
	}

	public HeroIcon(int icon){
		super( icon >= BLANK ? TextureCache.createSolid( 0xFFFFFFFF ) : LayeredIcons.sheet( Assets.Interfaces.HERO_ICONS ) );
		if (icon >= BLANK){
			width = height = SIZE;
			updateVertices();
			return;
		}
		if (film == null) loadFilm();
		frame(film.get(icon));
	}

	public HeroIcon(ArmorAbility abil){
		this( abil.icon() );
	}

	public HeroIcon(ActionIndicator.Action action){
		this( action.actionIcon() );
	}

	public HeroIcon(QuickCast cast){
		this(cast.quickIcon() + SPELL_ACTION_OFFSET);
	}

}
