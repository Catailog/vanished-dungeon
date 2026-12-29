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
import dev.catailog.vanisheddungeon.actors.hero.ClassHudIcons;
import dev.catailog.vanisheddungeon.actors.hero.HeroClass;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.actors.mobs.DeadMinion;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.PirateFlag;
import com.badlogic.gdx.graphics.Pixmap;
import com.watabou.gltextures.TextureCache;

import java.util.Arrays;
import java.util.HashMap;

//특성, 버프, 주문 아이콘을 배경색, 그림, 배지로 겹쳐 아이콘 시트의 빈 칸에 그린다. 시트 파일에는 완성된 아이콘을
//두지 않으므로 그림이나 배지 하나를 고치면 그것을 쓰는 아이콘이 모두 바뀐다. 칸 번호는 파일의 칸과 같다
public class LayeredIcons {

	private static final int SIZE = 16;
	private static final int BLACK = 0x000000FF;
	//아이템 그림을 두르는 반투명 검정과 같은 색
	private static final int SPELL_OUTLINE = 0x00000066;

	private static Pixmap talents;
	private static Pixmap heroIcons;

	//시트마다 칸 번호와 그 칸에 그린 그림
	private static final HashMap<String, HashMap<Integer, IconFigure>> drawn = new HashMap<>();

	//아이콘을 겹쳐 그리는 시트면 다 그린 것을, 아니면 받은 것을 그대로 돌려준다.
	//텍스처 캐시가 소유하므로 캐시가 비워질 때마다 다시 만듦
	public static synchronized Object sheet( Object asset ){
		if (Assets.Interfaces.TALENT_ICONS.equals( asset )){
			if (talents == null || !TextureCache.contains( talents )){
				talents = draw( new Canvas( Assets.Interfaces.TALENT_ICONS, Talent.SHEET_COLUMNS ), false );
			}
			return talents;
		} else if (Assets.Interfaces.HERO_ICONS.equals( asset )){
			if (heroIcons == null || !TextureCache.contains( heroIcons )){
				heroIcons = draw( new Canvas( Assets.Interfaces.HERO_ICONS, HeroIcon.COLUMNS ), true );
			}
			return heroIcons;
		} else {
			return asset;
		}
	}

	//시트의 그 픽셀에 겹쳐 그린 그림. 파일에 이미 있던 칸이면 null
	static IconFigure figureAt( Object asset, int x, int y ){
		HashMap<Integer, IconFigure> figures = drawn.get( asset );
		if (figures == null) return null;
		int columns = Assets.Interfaces.TALENT_ICONS.equals( asset ) ? Talent.SHEET_COLUMNS : HeroIcon.COLUMNS;
		return figures.get( y / SIZE * columns + x / SIZE );
	}

	private static Pixmap draw( Canvas canvas, boolean spells ){
		if (spells) drawSpells( canvas );
		else        drawTalents( canvas );
		canvas.close();
		//캐시에 올려 두어야 다음에 다시 만들지 않는다
		TextureCache.get( canvas.sheet );
		return canvas.sheet;
	}

	private static void drawTalents( Canvas canvas ){
		for (Talent talent : Talent.values()){
			if (talent.iconFigure() != null) canvas.talent( talent.baseIcon(), talent.iconFigure(), talent.iconBadge() );
		}

		canvas.talent( Talent.INQUISITIVE_WILL.icon( HeroClass.WARRIOR ),     IconFigure.WARRIOR_SCROLL,     IconBadge.QUESTION );
		canvas.talent( Talent.INQUISITIVE_WILL.icon( HeroClass.ROGUE ),       IconFigure.ROGUE_SCROLL,       IconBadge.QUESTION );
		canvas.talent( Talent.INQUISITIVE_WILL.icon( HeroClass.GRAVEKEEPER ), IconFigure.GRAVEKEEPER_SCROLL, IconBadge.QUESTION );
		canvas.talent( Talent.INQUISITIVE_WILL.icon( HeroClass.GAMBLER ),     IconFigure.GAMBLER_SCROLL,     IconBadge.QUESTION );
		canvas.talent( Talent.INQUISITIVE_WILL.icon( HeroClass.PIRATE ),      IconFigure.PIRATE_SCROLL,      IconBadge.QUESTION );

		canvas.talent( Talent.SWIFT_CALL.abominationIcon(),         IconFigure.ABOMINATION, IconBadge.HEAL );
		canvas.talent( Talent.SACRIFICIAL_SHIELD.abominationIcon(), IconFigure.ABOMINATION, IconBadge.BARRIER );

		canvas.talent( ClassHudIcons.SHIELD_EFFECTS, IconFigure.SEAL_KNIGHT,  null );
		canvas.talent( ClassHudIcons.SEAL_COOLDOWN,  IconFigure.WARRIOR_SEAL, null );
		canvas.talent( ClassHudIcons.CURSED_GEAR,    IconFigure.CURSED_GEAR,  null );
		canvas.talent( DeadMinion.LIFETIME_ICON,     IconFigure.THRALLMASTER, IconBadge.HOURGLASS );
		canvas.talent( PirateFlag.STANDING_ICON,     IconFigure.BLACK_FLAG,   IconBadge.HOURGLASS );
	}

	private static void drawSpells( Canvas canvas ){
		canvas.spell( HeroIcon.SUMMON_DEAD,         IconFigure.SPELL_HAND,   null );
		canvas.spell( HeroIcon.WRATH_OF_THE_DEAD,   IconFigure.SPELL_SHOVEL, IconBadge.FLAME );
		canvas.spell( HeroIcon.SHROUD_OF_THE_DEAD,  IconFigure.SPELL_CLOAK,  IconBadge.BARRIER );
		canvas.spell( HeroIcon.GATHER_THE_DEAD,     IconFigure.SPELL_BAG,    IconBadge.SKULL );
		canvas.spell( HeroIcon.AUTO_GATHER,         IconFigure.SPELL_BAG,    IconBadge.CLOCK );
		canvas.spell( HeroIcon.DIRECT_ABOMINATION,  IconFigure.ABOMINATION,  IconBadge.CROSSHAIR );
		canvas.spell( HeroIcon.TEMPERING_RITE,      Talent.TEMPERING_RITE );
		canvas.spell( HeroIcon.SOUL_OFFERING,       Talent.SOUL_OFFERING );
		canvas.spell( HeroIcon.PRICE_OF_THE_LIVING, Talent.PRICE_OF_THE_LIVING );
		canvas.spell( HeroIcon.STITCHED_BODY,       Talent.STITCHED_BODY );
		canvas.spell( HeroIcon.WANDERING_SOUL,      Talent.WANDERING_SOUL );
		canvas.spell( HeroIcon.HOOKED_HAND,         Talent.HOOKED_HAND );
		canvas.spell( HeroIcon.PATCHED_FLESH,       Talent.PATCHED_FLESH );
		canvas.spell( HeroIcon.BECOMING_SPIRIT,     Talent.BECOMING_SPIRIT );
		canvas.spell( HeroIcon.DEATH_SENTENCE,      Talent.DEATH_SENTENCE );
		canvas.spell( HeroIcon.SOUL_PURGE,          Talent.SOUL_PURGE );

		canvas.spell( HeroIcon.GAMBLE,              IconFigure.SPELL_COIN,   IconBadge.RUNE );
		canvas.spell( HeroIcon.ROLL_THE_DICE,       Talent.ROLL_THE_DICE );
		canvas.spell( HeroIcon.BLOOD_STAKES,        Talent.BLOOD_STAKES );
		canvas.spell( HeroIcon.MARKED_CARDS,        Talent.MARKED_CARDS );
		canvas.spell( HeroIcon.SWITCHEROO,          Talent.SWITCHEROO );
		canvas.spell( HeroIcon.RENEGOTIATE,         Talent.RENEGOTIATE );
		canvas.spell( HeroIcon.BOLD_BET,            Talent.BOLD_BET );
		canvas.spell( HeroIcon.FOLD,                Talent.FOLD );

		canvas.spell( HeroIcon.SWORD_ABSORB,        IconFigure.SPELL_MAW,    IconBadge.BLADE_WHITE );
		canvas.spell( HeroIcon.SWORD_GRAFT,         IconFigure.SPELL_HELM,   IconBadge.SPARKLE_MAGIC );
		canvas.spell( HeroIcon.MALICE_RELEASE,      Talent.MALICE_RELEASE );
		canvas.spell( HeroIcon.INESCAPABLE_BLADE,   Talent.INESCAPABLE_BLADE );
		canvas.spell( HeroIcon.MOUNTING_KARMA,      Talent.MOUNTING_KARMA );
		canvas.spell( HeroIcon.FIENDISH_BLOOD,      Talent.FIENDISH_BLOOD );

		canvas.spell( HeroIcon.HARPOON_SHOT,        IconFigure.PIRATE_HARPOON_HEAD, IconBadge.CROSSHAIR );
		canvas.spell( HeroIcon.HARPOON_PULL,        IconFigure.PIRATE_ROPE, IconBadge.RETURN );
		canvas.spell( HeroIcon.REEL_IN,             Talent.REEL_IN );
		canvas.spell( HeroIcon.WALL_ROPE,           Talent.WALL_ROPE );
		canvas.spell( HeroIcon.EBB_TIDE,            Talent.EBB_TIDE );
		canvas.spell( HeroIcon.ABYSSAL_FANG,        Talent.ABYSSAL_FANG );
		canvas.spell( HeroIcon.SECOND_HARPOON,      Talent.SECOND_HARPOON );
		canvas.spell( HeroIcon.HARPOON_VOLLEY,      Talent.HARPOON_VOLLEY );
		canvas.spell( HeroIcon.BOARDING,            Talent.BOARDING );
		canvas.spell( HeroIcon.PLANT_FLAG,          IconFigure.BLACK_FLAG, null );
		canvas.spell( HeroIcon.ARM_THE_CREW,        Talent.ARM_THE_CREW );
	}

	private static class Canvas {

		private final Pixmap sheet;
		private final int columns;
		private final HashMap<Integer, IconFigure> cells = new HashMap<>();
		private final Pixmap layers;
		private final Pixmap figures;

		private final int[] icon = new int[SIZE * SIZE];

		Canvas( String asset, int columns ){
			sheet = TextureCache.getBitmap( asset );
			sheet.setBlending( Pixmap.Blending.None );
			this.columns = columns;
			drawn.put( asset, cells );
			layers = TextureCache.getBitmap( Assets.Interfaces.ICON_LAYERS );
			figures = TextureCache.getBitmap( Assets.Interfaces.HERO_ICONS );
		}

		void close(){
			layers.dispose();
			figures.dispose();
		}

		void talent( int cell, IconFigure figure, IconBadge badge ){
			cells.put( cell, figure );
			compose( figure, badge, false );
			put( cell, back( figure ) );
		}

		//특성에서 여는 주문은 그 특성의 그림과 배지를 쓴다
		void spell( int cell, Talent talent ){
			spell( cell, talent.iconFigure(), talent.iconBadge() );
		}

		//주문은 그림의 검은 선을 모두 아이템처럼 반투명하게 하고, 배경이 있는 판과 없는 판을 둔다
		void spell( int cell, IconFigure figure, IconBadge badge ){
			cells.put( cell, figure );
			cells.put( cell + HeroIcon.SPELL_ACTION_OFFSET, figure );
			compose( figure, badge, true );
			put( cell, back( figure ) );
			put( cell + HeroIcon.SPELL_ACTION_OFFSET, 0 );
		}

		private int back( IconFigure figure ){
			return opaque( figure.palette.back );
		}

		private int opaque( int rgb ){
			return (rgb << 8) | 0xFF;
		}

		private void compose( IconFigure figure, IconBadge badge, boolean softOutline ){
			Arrays.fill( icon, 0 );
			add( figure.isHeroIcon() ? figures : layers, figure.left, figure.top, figure.width, figure.height, figure.offsetX, figure.offsetY );
			if (softOutline) softenOutline();
			if (badge != null) add( layers, badge.left(), badge.top(), SIZE, SIZE, 0, 0 );

			icon[0] = icon[SIZE - 1] = icon[SIZE * (SIZE - 1)] = icon[SIZE * SIZE - 1] = 0;
		}

		private void add( Pixmap from, int left, int top, int width, int height, int offsetX, int offsetY ){
			for (int y = 0; y < height; y++){
				for (int x = 0; x < width; x++){
					int pixel = from.getPixel( left + x, top + y );
					if ((pixel & 0xFF) != 0) icon[(y + offsetY) * SIZE + x + offsetX] = pixel;
				}
			}
		}

		private void softenOutline(){
			for (int i = 0; i < icon.length; i++){
				if (icon[i] == BLACK) icon[i] = SPELL_OUTLINE;
			}
		}

		//배경이 있는 칸은 반투명한 선을 배경에 섞어 불투명하게 둔다
		private int over( int back, int pixel ){
			if (back == 0 || pixel != SPELL_OUTLINE) return pixel;
			int left = 0xFF - (SPELL_OUTLINE & 0xFF);
			int r = (back >>> 24) * left / 0xFF;
			int g = ((back >>> 16) & 0xFF) * left / 0xFF;
			int b = ((back >>> 8) & 0xFF) * left / 0xFF;
			return (r << 24) | (g << 16) | (b << 8) | 0xFF;
		}

		//네 모서리는 배경이 있어도 비운다
		private void put( int cell, int back ){
			int left = (cell % columns) * SIZE;
			int top = (cell / columns) * SIZE;
			for (int y = 0; y < SIZE; y++){
				for (int x = 0; x < SIZE; x++){
					boolean corner = (x == 0 || x == SIZE - 1) && (y == 0 || y == SIZE - 1);
					int pixel = icon[y * SIZE + x];
					sheet.drawPixel( left + x, top + y, pixel == 0 && !corner ? back : over( back, pixel ) );
				}
			}
		}
	}

}
