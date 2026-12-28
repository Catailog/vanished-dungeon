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
			showHeroIcon(heroIcon, buff.greyTalentIcon());
		} else {
			refresh(buff.icon());
			buff.tintIcon(this);
		}
	}

	private void showTalent(int cell, boolean grey){
		SmartTexture sheet = grey ? GreyTexture.get(Assets.Interfaces.TALENT_ICONS) : TextureCache.get(LayeredIcons.sheet(Assets.Interfaces.TALENT_ICONS));
		if (!showsTalent || texture != sheet){
			texture(sheet);
			showsTalent = true;
			resetColor();
		}
		if (talentFilm == null) talentFilm = new TextureFilm(texture, TALENT_SIZE, TALENT_SIZE);
		frame(talentFilm.get(cell));
		scale.set(large ? 1f : (float) SML_SIZE / TALENT_SIZE);
	}

	private void showHeroIcon(int cell, boolean grey){
		SmartTexture sheet = grey ? GreyTexture.get(Assets.Interfaces.HERO_ICONS) : TextureCache.get(LayeredIcons.sheet(Assets.Interfaces.HERO_ICONS));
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

}
