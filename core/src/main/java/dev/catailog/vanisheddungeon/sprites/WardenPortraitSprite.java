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

package dev.catailog.vanisheddungeon.sprites;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.effects.particles.SoulParticle;
import dev.catailog.vanisheddungeon.effects.Lighting;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import com.badlogic.gdx.graphics.Pixmap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Texture;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.particles.Emitter;

//이젤 위 초상화가 장애물로 보이지 않도록 액자 둘레가 푸르게 빛나고 영혼이 피어오른다
public class WardenPortraitSprite extends MobSprite {

	private static final int WIDTH = 14;
	private static final int HEIGHT = 18;
	//이젤을 뺀 액자 부분의 줄 수
	private static final int FRAME_ROWS = 8;
	private static final int GLOW = 2;
	private static final int GLOW_COLOR = 0x78D2FF;
	private static final float PULSE = 2f;

	private Lighting.Lit glow;
	private Emitter souls;
	private float time;

	public WardenPortraitSprite() {
		super();

		texture( Assets.Sprites.WARDEN_PORTRAIT );

		TextureFilm frames = new TextureFilm( texture, WIDTH, HEIGHT );

		idle = new Animation( 1, true );
		idle.frames( frames, 0 );

		run = new Animation( 1, true );
		run.frames( frames, 0 );

		die = new Animation( 1, false );
		die.frames( frames, 0 );

		play( idle );
	}

	@Override
	public void link( Char ch ) {
		super.link( ch );

		glow = new Lighting.Lit( glowTexture() );
		glow.hardlight( GLOW_COLOR );
		GameScene.effect( glow );

		souls = GameScene.emitter();
		if (souls != null) {
			souls.pos( this, 2, 0, WIDTH - 4, 3 );
			souls.pour( SoulParticle.WARDEN, 0.3f );
		}
	}

	@Override
	public Image smallIcon() {
		return new Icon();
	}

	//게임 밖의 초상화: 게임에서처럼 액자 둘레 빛이 맥동하고 영혼이 피어오른다
	private static class Icon extends Image {

		private final Lighting.Lit glow;
		private final Emitter souls;
		private float time;

		Icon() {
			super( Assets.Sprites.WARDEN_PORTRAIT );
			frame( new TextureFilm( texture, WIDTH, HEIGHT ).get( 0 ) );
			glow = new Lighting.Lit( glowTexture() );
			glow.hardlight( GLOW_COLOR );
			souls = new Emitter();
			souls.pour( SoulParticle.WARDEN, 0.3f );
		}

		@Override
		public void update() {
			super.update();
			time += Game.elapsed;
			float t = 0.5f + 0.5f * (float) Math.sin( time * Math.PI * 2 / PULSE );
			glow.x = x - GLOW * scale.x;
			glow.y = y - GLOW * scale.y;
			glow.scale.set( scale );
			glow.alpha( 0.45f + 0.4f * t );
			souls.pos( x + 2 * scale.x, y, (WIDTH - 4) * scale.x, 3 * scale.y );
			souls.update();
		}

		@Override
		public void draw() {
			super.draw();
			glow.camera = camera();
			glow.draw();
			souls.camera = camera();
			souls.draw();
		}
	}

	private static SmartTexture glowTexture() {
		Object key = WardenPortraitSprite.class;
		if (!TextureCache.contains( key )) {
			Pixmap src = TextureCache.get( Assets.Sprites.WARDEN_PORTRAIT ).bitmap;
			int w = WIDTH + 2 * GLOW, h = FRAME_ROWS + 2 * GLOW;
			SmartTexture tx = TextureCache.create( key, w, h );
			Pixmap pm = tx.bitmap;
			pm.setBlending( Pixmap.Blending.None );
			pm.setColor( 0 );
			pm.fill();
			for (int y = 0; y < h; y++) {
				for (int x = 0; x < w; x++) {
					if (solid( src, x - GLOW, y - GLOW )) continue;
					int d = distance( src, x - GLOW, y - GLOW );
					if (d == 1) pm.drawPixel( x, y, 0xFFFFFFFF );
					else if (d == 2) pm.drawPixel( x, y, 0xFFFFFF80 );
				}
			}
			tx.filter( Texture.NEAREST, Texture.NEAREST );
		}
		return TextureCache.get( key );
	}

	private static boolean solid( Pixmap src, int x, int y ) {
		return x >= 0 && y >= 0 && x < WIDTH && y < FRAME_ROWS && (src.getPixel( x, y ) & 0xFF) != 0;
	}

	//가장 가까운 액자 픽셀까지의 맨해튼 거리. GLOW보다 멀면 GLOW + 1
	private static int distance( Pixmap src, int x, int y ) {
		int best = GLOW + 1;
		for (int dy = -GLOW; dy <= GLOW; dy++) {
			for (int dx = -GLOW; dx <= GLOW; dx++) {
				int d = Math.abs( dx ) + Math.abs( dy );
				if (d < best && solid( src, x + dx, y + dy )) best = d;
			}
		}
		return best;
	}

	@Override
	public void update() {
		super.update();
		if (glow != null) {
			time += Game.elapsed;
			float t = 0.5f + 0.5f * (float) Math.sin( time * Math.PI * 2 / PULSE );
			glow.x = x - GLOW;
			glow.y = y - GLOW;
			glow.alpha( 0.45f + 0.4f * t );
			glow.visible = visible;
		}
		if (souls != null) souls.visible = visible;
	}

	private void stopGlow() {
		if (glow != null) {
			glow.killAndErase();
			glow = null;
		}
		if (souls != null) {
			souls.on = false;
			souls = null;
		}
	}

	@Override
	public void die() {
		stopGlow();
		super.die();
	}

	@Override
	public void kill() {
		stopGlow();
		super.kill();
	}
}
