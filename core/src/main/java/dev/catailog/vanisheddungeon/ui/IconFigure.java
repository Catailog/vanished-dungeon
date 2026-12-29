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
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;

//특성, 버프, 주문 아이콘의 가운데 그림. 각성과 초월의 그림은 영웅 아이콘 시트의 것을 그대로 쓰므로
//그 그림만 고치면 그것을 쓰는 아이콘이 모두 바뀐다. LayeredIcons가 배경색, 이 그림, 배지를 겹친다
public enum IconFigure {

	HIGH_KNIGHT     ( Palette.WARRIOR, HeroIcon.HIGH_KNIGHT, 14, 14 ),
	SEAL_KNIGHT     ( Palette.WARRIOR, HeroIcon.SEAL_KNIGHT, 14, 14 ),
	WEAPONMASTER    ( Palette.WARRIOR, HeroIcon.WEAPONMASTER, 9, 14 ),
	FORTRESS        ( Palette.WARRIOR, HeroIcon.FORTRESS, 13, 13 ),
	UNBROKEN_SEAL   ( Palette.WARRIOR, HeroIcon.UNBROKEN_SEAL, 14, 14 ),
	SHATTERING_SEAL ( Palette.WARRIOR, HeroIcon.SHATTERING_SEAL, 14, 14 ),

	NIGHTWALKER     ( Palette.ROGUE, HeroIcon.NIGHTWALKER, 13, 14 ),
	CUTTHROAT       ( Palette.ROGUE, HeroIcon.CUTTHROAT, 13, 14 ),
	SHADE           ( Palette.ROGUE, HeroIcon.SHADE, 14, 14 ),
	VEIL            ( Palette.ROGUE, HeroIcon.VEIL, 14, 14 ),
	STILETTO        ( Palette.ROGUE, HeroIcon.STILETTO, 14, 14 ),
	GALE            ( Palette.ROGUE, HeroIcon.GALE, 14, 14 ),

	EXECUTIONER     ( Palette.HEXBLADE, HeroIcon.EXECUTIONER, 14, 14, Pulse.CURSED ),
	ERODED          ( Palette.HEXBLADE, HeroIcon.ERODED, 13, 13, Pulse.CURSED ),
	CONDEMNER       ( Palette.HEXBLADE, HeroIcon.CONDEMNER, 14, 14 ),
	JUDGE           ( Palette.HEXBLADE, HeroIcon.JUDGE, 14, 14 ),
	FIENDISH_BLADE  ( Palette.HEXBLADE, HeroIcon.FIENDISH_BLADE, 11, 15, Pulse.FIENDISH ),
	DEVOURER_BLADE  ( Palette.HEXBLADE, HeroIcon.DEVOURER_BLADE, 14, 14 ),

	THRALLMASTER    ( Palette.GRAVEKEEPER, HeroIcon.THRALLMASTER, 13, 14 ),
	MEDIUM          ( Palette.GRAVEKEEPER, HeroIcon.MEDIUM, 12, 14 ),
	LEGION          ( Palette.GRAVEKEEPER, HeroIcon.LEGION, 14, 14 ),
	ABOMINATION     ( Palette.GRAVEKEEPER, HeroIcon.ABOMINATION, 14, 14 ),
	SPIRIT          ( Palette.GRAVEKEEPER, HeroIcon.SPIRIT, 13, 14 ),
	REAPER          ( Palette.GRAVEKEEPER, HeroIcon.REAPER, 13, 13 ),

	HIGH_ROLLER     ( Palette.GAMBLER, HeroIcon.HIGH_ROLLER, 14, 14 ),
	CARD_SHARP      ( Palette.GAMBLER, HeroIcon.CARD_SHARP, 11, 14 ),
	ALL_IN          ( Palette.GAMBLER, HeroIcon.ALL_IN, 13, 14 ),
	FAVORITE        ( Palette.GAMBLER, HeroIcon.FAVORITE, 14, 14 ),
	DEALER          ( Palette.GAMBLER, HeroIcon.DEALER, 14, 14 ),
	SWINDLER        ( Palette.GAMBLER, HeroIcon.SWINDLER, 13, 14 ),

	HARPOONER       ( Palette.PIRATE, HeroIcon.HARPOONER, 14, 14 ),
	ABYSS           ( Palette.PIRATE, HeroIcon.ABYSS, 14, 14 ),
	HARPOON_RAIN    ( Palette.PIRATE, HeroIcon.HARPOON_RAIN, 13, 13 ),
	RAIDER          ( Palette.PIRATE, HeroIcon.RAIDER, 9, 14 ),
	PLUNDER         ( Palette.PIRATE, HeroIcon.PLUNDER, 14, 14 ),
	BLACK_FLAG      ( Palette.PIRATE, HeroIcon.BLACK_FLAG, 13, 14 ),

	//층 시트의 그림
	WARRIOR_SKULL         ( Palette.WARRIOR, 0 ),
	WARRIOR_DISH          ( Palette.WARRIOR, 1 ),
	WARRIOR_GAUNTLET      ( Palette.WARRIOR, 2 ),
	WARRIOR_GREAT_HELM    ( Palette.WARRIOR, 3 ),
	WARRIOR_ROCK          ( Palette.WARRIOR, 4 ),
	WARRIOR_SCROLL        ( Palette.WARRIOR, 5 ),
	WARRIOR_SEAL          ( Palette.WARRIOR, 6 ),
	ROGUE_CLOAK           ( Palette.ROGUE, 7 ),
	ROGUE_DISH            ( Palette.ROGUE, 8 ),
	ROGUE_EYE             ( Palette.ROGUE, 9 ),
	ROGUE_FOOTPRINT       ( Palette.ROGUE, 10 ),
	ROGUE_MAGNIFIER       ( Palette.ROGUE, 11 ),
	ROGUE_RING            ( Palette.ROGUE, 12 ),
	ROGUE_SCROLL          ( Palette.ROGUE, 13 ),
	ROGUE_STILETTO        ( Palette.ROGUE, 14 ),
	HEXBLADE_CURSE_STAR   ( Palette.HEXBLADE, 15 ),
	HEXBLADE_DISH         ( Palette.HEXBLADE, 16 ),
	HEXBLADE_SCROLL       ( Palette.HEXBLADE, 17 ),
	CURSED_GEAR           ( Palette.HEXBLADE, 18, Pulse.CURSED ),
	CURSED_WEAPON         ( Palette.HEXBLADE, 19, Pulse.CURSED ),
	EVIL_SWORD            ( Palette.HEXBLADE, 20, Pulse.CURSED ),
	GRAVEKEEPER_SKULL     ( Palette.GRAVEKEEPER, 21 ),
	GRAVEKEEPER_CHEST     ( Palette.GRAVEKEEPER, 22 ),
	GRAVEKEEPER_DISH      ( Palette.GRAVEKEEPER, 23 ),
	GRAVEKEEPER_SCROLL    ( Palette.GRAVEKEEPER, 24 ),
	GRAVEKEEPER_SHOVEL    ( Palette.GRAVEKEEPER, 25 ),
	GRAVEKEEPER_TOMBSTONE ( Palette.GRAVEKEEPER, 26 ),
	GAMBLER_CLOVER        ( Palette.GAMBLER, 27 ),
	GAMBLER_COIN          ( Palette.GAMBLER, 28 ),
	GAMBLER_CRYSTAL_BALL  ( Palette.GAMBLER, 29 ),
	GAMBLER_DISH          ( Palette.GAMBLER, 30 ),
	GAMBLER_RUNE_STONE    ( Palette.GAMBLER, 31 ),
	GAMBLER_SCROLL        ( Palette.GAMBLER, 32 ),
	SPELL_HAND            ( Palette.GRAVEKEEPER, 33 ),
	SPELL_SHOVEL          ( Palette.GRAVEKEEPER, 34 ),
	SPELL_CLOAK           ( Palette.GRAVEKEEPER, 35 ),
	SPELL_BAG             ( Palette.GRAVEKEEPER, 36 ),
	SPELL_COIN            ( Palette.GAMBLER, 37 ),
	SPELL_MAW             ( Palette.HEXBLADE, 38 ),
	SPELL_HELM            ( Palette.HEXBLADE, 39 ),
	PIRATE_DISH           ( Palette.PIRATE, 40 ),
	PIRATE_SCROLL         ( Palette.PIRATE, 41 ),
	PIRATE_ROPE           ( Palette.PIRATE, 42 ),
	PIRATE_HARPOON_HEAD   ( Palette.PIRATE, 43 ),
	PIRATE_SHIP           ( Palette.PIRATE, 44 ),
	PIRATE_HOOK           ( Palette.PIRATE, 45 );

	private static final int SIZE = 16;

	//아이콘의 배경색
	enum Palette {
		WARRIOR     ( 0xD15404 ),
		ROGUE       ( 0x26262C ),
		HEXBLADE    ( 0x56030B ),
		GRAVEKEEPER ( 0x3B3458 ),
		GAMBLER     ( 0x4A2880 ),
		PIRATE      ( 0x14506A );

		final int back;

		Palette( int back ){
			this.back = back;
		}
	}

	//저주받은 물건처럼 그림만 맥동하는 색
	private static class Pulse {
		static final int CURSED = ItemSprite.Glowing.CURSE;
		static final int FIENDISH = 0xBB33FF;
	}

	final Palette palette;
	//특성 아이콘에서 이 그림만 맥동하는 색. 맥동하지 않으면 0
	final int pulse;

	private final String sheet;
	final int left, top;
	final int width, height;
	//아이콘 칸 안에서 그림이 놓이는 자리
	final int offsetX, offsetY;

	//각성과 초월의 그림은 시트 칸의 왼쪽 위에 붙어 있고 폭과 높이가 저마다 다르다
	IconFigure( Palette palette, int heroIcon, int width, int height ){
		this( palette, heroIcon, width, height, 0 );
	}

	IconFigure( Palette palette, int heroIcon, int width, int height, int pulse ){
		this.palette = palette;
		this.pulse = pulse;
		sheet = Assets.Interfaces.HERO_ICONS;
		left = (heroIcon % HeroIcon.COLUMNS) * SIZE;
		top = (heroIcon / HeroIcon.COLUMNS) * SIZE;
		this.width = width;
		this.height = height;
		offsetX = 1;
		offsetY = (SIZE - height) / 2;
	}

	IconFigure( Palette palette, int cell ){
		this( palette, cell, 0 );
	}

	IconFigure( Palette palette, int cell, int pulse ){
		this.palette = palette;
		this.pulse = pulse;
		sheet = Assets.Interfaces.ICON_LAYERS;
		left = (cell % IconBadge.COLUMNS) * SIZE;
		top = (IconBadge.ROWS + cell / IconBadge.COLUMNS) * SIZE;
		width = height = SIZE;
		offsetX = offsetY = 0;
	}

	//대기 중에 회색이 되어도 원래 색으로 둘 픽셀. 회색으로 바꾸면 바탕과 밝기가 같아 무늬가 사라진다
	boolean keepsColor( int rgba ){
		int r = rgba >>> 24;
		int g = (rgba >>> 16) & 0xFF;
		int b = (rgba >>> 8) & 0xFF;
		switch (this){
			case WARRIOR_SEAL: case SEAL_KNIGHT: case UNBROKEN_SEAL: case SHATTERING_SEAL:
				return r > 0x60 && g < 0x40 && b < 0x40; //붉은 용
			case ERODED:
				return r > 0x60 && g < 0x40 && b > 0x90; //칼날의 보라색
			default:
				return false;
		}
	}

	boolean isHeroIcon(){
		return Assets.Interfaces.HERO_ICONS.equals( sheet );
	}

	Image image(){
		return new Image( LayeredIcons.sheet( sheet ), left, top, width, height );
	}

}
