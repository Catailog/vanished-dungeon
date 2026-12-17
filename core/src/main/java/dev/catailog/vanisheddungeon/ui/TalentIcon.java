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
import dev.catailog.vanisheddungeon.actors.hero.HeroClass;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.sprites.GlowPulse;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import com.badlogic.gdx.graphics.Pixmap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;

import java.util.HashMap;

public class TalentIcon extends Image {

	private static TextureFilm film;
	private static final int SIZE = 16;

	private static final ItemSprite.Glowing PULSE = new ItemSprite.Glowing( 0xBB1111 );
	private static final ItemSprite.Glowing FIENDISH_PULSE = new ItemSprite.Glowing( 0xBB33FF );

	private Image figure;
	private Image badge;
	private GlowPulse pulse;

	private boolean blank;

	private static final String[][] DIGITS = {
			{"###", "#.#", "#.#", "#.#", "###"},
			{".#.", "##.", ".#.", ".#.", "###"},
			{"###", "..#", "###", "#..", "###"},
			{"###", "..#", "###", "..#", "###"},
			{"#.#", "#.#", "###", "..#", "..#"},
			{"###", "#..", "###", "..#", "###"},
			{"###", "#..", "###", "#.#", "###"},
			{"###", "..#", "..#", "..#", "..#"},
			{"###", "#.#", "###", "#.#", "###"},
			{"###", "#.#", "###", "..#", "###"}
	};
	private static final int DIGIT_SCALE = 2;

	private static final HashMap<Integer, SmartTexture> digitTextures = new HashMap<>();

	private static SmartTexture digitTexture( int digit ){
		SmartTexture tx = digitTextures.get( digit );
		if (tx == null){
			Pixmap pixmap = new Pixmap( SIZE, SIZE, Pixmap.Format.RGBA8888 );
			pixmap.setColor( 0xFFFFFFFF );
			pixmap.fill();
			pixmap.setColor( 0x000000FF );

			String[] rows = DIGITS[digit];
			int left = (SIZE - rows[0].length() * DIGIT_SCALE) / 2;
			int top = (SIZE - rows.length * DIGIT_SCALE) / 2;
			for (int y = 0; y < rows.length; y++){
				for (int x = 0; x < rows[y].length(); x++){
					if (rows[y].charAt( x ) == '#'){
						pixmap.fillRectangle( left + x * DIGIT_SCALE, top + y * DIGIT_SCALE, DIGIT_SCALE, DIGIT_SCALE );
					}
				}
			}

			tx = new SmartTexture( pixmap );
			digitTextures.put( digit, tx );
		}
		return tx;
	}

	public TalentIcon(Talent talent){
		this(talent.layers() != null ? talent.layers()[0] : talent.icon(), talent.hasBlankIcon(), talent.revisions());

		if (!blank && talent.layers() != null) addLayers(talent.layers());
	}

	public TalentIcon(Talent talent, HeroClass cls){
		this(talent.layers() != null ? talent.layers()[0] : talent.icon( cls ), talent.hasBlankIcon(), talent.revisions());

		if (!blank && talent.layers() != null) addLayers(talent.layers());
	}

	public TalentIcon(int icon){
		this(icon, false, 0);
	}

	private TalentIcon(int icon, boolean blank, int revision){
		super( blank
				? (revision > 0 ? digitTexture( revision ) : TextureCache.createSolid( 0xFFFFFFFF ))
				: Assets.Interfaces.TALENT_ICONS );

		this.blank = blank;

		if (blank){
			width = SIZE;
			height = SIZE;
			updateVertices();
			return;
		}

		if (film == null) film = new TextureFilm(texture, SIZE, SIZE);

		frame(film.get(icon));
	}

	private int[] layers;

	private void addLayers(int[] layers){
		this.layers = layers;
		figure = layer(layers[1]);
		badge = layer(layers[2]);
		pulse = new GlowPulse();
	}

	//Image.copy()는 배경 칸만 복사하므로 레이어 아이콘을 그냥 복사하면 그림과 배지가 사라짐.
	//아이콘 복사본이 필요하면(ScrollingGridPane의 그리드) 이걸 호출
	public TalentIcon duplicate(){
		TalentIcon copy = new TalentIcon(0);
		copy.copy(this);
		if (layers != null) copy.addLayers(layers);
		return copy;
	}

	private Image layer(int icon){
		Image layer = new Image( Assets.Interfaces.TALENT_ICONS );
		layer.frame(film.get(icon));
		return layer;
	}

	@Override
	public void update() {
		super.update();

		if (figure != null){
			//맥동이 그림의 색조를 통째로 덮어쓰므로,
			//배경 자체의 색조(호버 시 밝아짐, 잠기면 흐려짐)는 그 뒤에 합침
			pulse.update(figure, layers[1] == Talent.FIENDISH_SWORD_FIGURE ? FIENDISH_PULSE : PULSE);
			figure.rm *= rm;
			figure.gm *= gm;
			figure.bm *= bm;
			figure.ra += ra;
			figure.ga += ga;
			figure.ba += ba;
			figure.am = am;
			figure.aa = aa;

			badge.rm = rm;
			badge.gm = gm;
			badge.bm = bm;
			badge.am = am;
			badge.ra = ra;
			badge.ga = ga;
			badge.ba = ba;
			badge.aa = aa;
		}
	}

	@Override
	public void draw() {
		super.draw();

		if (figure != null){
			drawLayer(figure);
			drawLayer(badge);
		}
	}

	private void drawLayer(Image layer){
		layer.x = x;
		layer.y = y;
		layer.scale.set(scale);
		layer.origin.set(origin);
		layer.angle = angle;
		layer.camera = camera();
		layer.draw();
	}

}
