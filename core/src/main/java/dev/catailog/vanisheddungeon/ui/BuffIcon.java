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
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import com.badlogic.gdx.graphics.Pixmap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;

public class BuffIcon extends Image {

	private static TextureFilm smallFilm;
	private static final int SML_SIZE = 7;

	private static TextureFilm largeFilm;
	private static final int LRG_SIZE = 16;

	private static TextureFilm talentFilm;
	private static final int TALENT_SIZE = 16;

	private final boolean large;
	private boolean showsTalent = false;

	public BuffIcon(Buff buff, boolean large){
		super( large ? Assets.Interfaces.BUFFS_LARGE : Assets.Interfaces.BUFFS_SMALL );
		this.large = large;
		refresh(buff);
	}

	public BuffIcon(int icon, boolean large){
		super( large ? Assets.Interfaces.BUFFS_LARGE : Assets.Interfaces.BUFFS_SMALL );
		this.large = large;
		refresh(icon);
	}

	public void refresh(Buff buff){
		int talentIcon = buff.talentIcon();
		int heroIcon = buff.heroIcon();
		if (talentIcon >= 0){
			showTalent(talentIcon, buff.greyTalentIcon());
		} else if (heroIcon >= 0){
			showHeroIcon(heroIcon);
		} else {
			refresh(buff.icon());
			buff.tintIcon(this);
		}
	}

	private void showTalent(int cell, boolean grey){
		SmartTexture sheet = grey ? greyTalentSheet() : TextureCache.get(Assets.Interfaces.TALENT_ICONS);
		if (!showsTalent || texture != sheet){
			texture(sheet);
			showsTalent = true;
			resetColor();
		}
		if (talentFilm == null) talentFilm = new TextureFilm(texture, TALENT_SIZE, TALENT_SIZE);
		frame(talentFilm.get(cell));
		scale.set(large ? 1f : (float) SML_SIZE / TALENT_SIZE);
	}

	private void showHeroIcon(int cell){
		SmartTexture sheet = greyHeroSheet();
		if (!showsTalent || texture != sheet){
			texture(sheet);
			showsTalent = true;
			resetColor();
		}
		if (heroFilm == null) heroFilm = new TextureFilm(texture, TALENT_SIZE, TALENT_SIZE);
		frame(heroFilm.get(cell));
		scale.set(large ? 1f : (float) SML_SIZE / TALENT_SIZE);
	}

	private static TextureFilm heroFilm;
	private static Pixmap greyHero;

	private static SmartTexture greyHeroSheet(){
		if (greyHero == null || !TextureCache.contains(greyHero)){
			Pixmap source = TextureCache.get(Assets.Interfaces.HERO_ICONS).bitmap;
			greyHero = new Pixmap(source.getWidth(), source.getHeight(), Pixmap.Format.RGBA8888);
			greyHero.setBlending(Pixmap.Blending.None);
			for (int y = 0; y < source.getHeight(); y++){
				for (int x = 0; x < source.getWidth(); x++){
					greyHero.drawPixel(x, y, grey(source.getPixel(x, y)));
				}
			}
		}
		return TextureCache.get(greyHero);
	}

	public void refresh(int icon){
		if (showsTalent){
			texture(large ? Assets.Interfaces.BUFFS_LARGE : Assets.Interfaces.BUFFS_SMALL);
			showsTalent = false;
			scale.set(1f);
			resetColor();
		}
		if (large){
			if (largeFilm == null) largeFilm = new TextureFilm(texture, LRG_SIZE, LRG_SIZE);
			frame(largeFilm.get(icon));
		} else {
			if (smallFilm == null ) smallFilm = new TextureFilm(texture, SML_SIZE, SML_SIZE);
			frame(smallFilm.get(icon));
		}
	}

	//특성 아이콘 시트를 회색으로 바꾼 것. 대기 시간이 처음 표시될 때 시트로 만듦.
	//텍스처 캐시가 소유하므로 캐시가 비워질 때마다 다시 만듦
	private static Pixmap greySheet;

	private static SmartTexture greyTalentSheet(){
		if (greySheet == null || !TextureCache.contains(greySheet)){
			Pixmap source = TextureCache.get(Assets.Interfaces.TALENT_ICONS).bitmap;
			greySheet = new Pixmap(source.getWidth(), source.getHeight(), Pixmap.Format.RGBA8888);
			greySheet.setBlending(Pixmap.Blending.None);
			for (int y = 0; y < source.getHeight(); y++){
				for (int x = 0; x < source.getWidth(); x++){
					greySheet.drawPixel(x, y, grey(source.getPixel(x, y)));
				}
			}
		}
		return TextureCache.get(greySheet);
	}

	private static int grey(int rgba){
		int r = rgba >>> 24;
		int g = (rgba >>> 16) & 0xFF;
		int b = (rgba >>> 8) & 0xFF;
		int light = (r * 299 + g * 587 + b * 114) / 1000 * 4 / 5;
		return (light << 24) | (light << 16) | (light << 8) | (rgba & 0xFF);
	}

}
