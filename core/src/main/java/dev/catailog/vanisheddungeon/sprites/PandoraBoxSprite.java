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
import dev.catailog.vanisheddungeon.actors.buffs.PandoraPlagues.Plague;
import dev.catailog.vanisheddungeon.actors.mobs.PandoraBox;
import dev.catailog.vanisheddungeon.effects.EffectLook;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.effects.particles.FlameParticle;
import dev.catailog.vanisheddungeon.effects.particles.ShadowParticle;
import dev.catailog.vanisheddungeon.effects.particles.SparkParticle;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.GameMath;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
import com.watabou.utils.RectF;

//열 수 없는 상자는 어둡고, 열 수 있으면 제 색을 되찾아 재앙이 새어 나온다. 빛은 뚜껑이 날아간 뒤에만 뿜어 나온다
public class PandoraBoxSprite extends MobSprite {

	private static final int WIDTH = 16, HEIGHT = 18;
	private static final int SHUT = 0, OPEN = 1, LID = 2, LIGHT = 3, COLUMNS = 4;
	//그림에서 본체의 맨 윗줄
	private static final int RIM = 9;
	//뚜껑 꼭대기의 줄
	private static final int PEAK = 5;
	private static final float WISP_FAN = 0.25f;

	private static final float DIM = 0.45f;
	private static final int BURST = 20, WISPS = 14;
	private static final float LID_TIME = 0.6f;
	private static final float LID_RISE = 14;
	private static final float BEAM_TIME = 1.4f;
	private static final float GLOW_FADE = 1f;

	private final TextureFilm film;

	private Plague kind = Plague.HOPE;
	private boolean ready = false;
	private boolean open = false;
	//열린 채 빛을 뿜는지와 지금의 세기
	private boolean lit = false;
	private float glow = 0;
	private float time = 0;
	//뚜껑이 떨어져 나간 뒤 지난 시간. 음수면 재생하지 않음
	private float opening = -1;

	private Emitter leak;
	private final Image light;
	private final Image lid;

	public PandoraBoxSprite() {
		super();

		texture( Assets.Sprites.PANDORA_BOX );
		film = new TextureFilm( texture, WIDTH, HEIGHT );
		light = new Image( texture );
		lid = new Image( texture );
		perspectiveRaise = 3 / 16f;
		shadowWidth = 1f;
		shadowOffset = -0.5f;

		show( SHUT );
	}

	private RectF frameOf( int column ) {
		return film.get( kind.ordinal() * COLUMNS + column );
	}

	private void show( int column ) {
		//상자는 이 동작들을 하지 않지만 바탕 클래스가 그냥 재생함
		idle = run = still( column );
		//가만히 있는 동작과 같은 것이면 한 바퀴 돌 때마다 공격이 끝났거나 쓰러진 것으로 침
		attack = zap = still( column );
		die = still( column );
		play( idle );
	}

	private Animation still( int column ) {
		Animation still = new Animation( 1, true );
		still.frames( film, kind.ordinal() * COLUMNS + column );
		return still;
	}

	public void dress( Plague kind, boolean open, boolean ready, boolean lit ) {
		this.kind = kind;
		this.open = open;
		this.ready = ready;
		this.lit = lit;
		//이미 놓여 있던 상자가 아니면 서서히 켜지지 않음
		if (parent == null) glow = lit ? 1 : 0;
		light.frame( frameOf( LIGHT ) );
		light.hardlight( kind.color );
		lid.frame( frameOf( LID ) );
		show( open ? OPEN : SHUT );
		resetColor();
		leak();
	}

	//뒤집으면 상자만 한 픽셀 밀려 빛과 뚜껑이 어긋남
	@Override
	public void turnTo( int from, int to ) {}

	@Override
	public void link( Char ch ) {
		super.link( ch );
		if (ch instanceof PandoraBox) ((PandoraBox) ch).dress( this );
	}

	private void leak() {
		if (leak == null) {
			if (!ready || parent == null) return;
			leak = emitter();
			//멎었다가 다시 열 수 있게 되면 또 새어 나와야 함
			leak.autoKill = false;
			leak.pour( source(), 0.12f );
		}
		leak.on = ready;
	}

	public void burstOpen() {
		opening = 0;
	}

	public static Emitter.Factory particles( Plague kind ) {
		switch (kind) {
			case FLAME:  return FlameParticle.FACTORY;
			case GAS:    return Speck.factory( Speck.TOXIC );
			case BOLT:   return SparkParticle.FACTORY;
			case DARK:   return Speck.factory( Speck.GLOOM );
			case SHADES: return ShadowParticle.UP;
			default:     return Speck.factory( Speck.LIGHT );
		}
	}

	private boolean wispy() {
		return !EffectLook.classic() && kind == Plague.SHADES;
	}

	//꼬리가 긴 가닥은 몸통 아무 데서나 나오면 상자를 가로지르므로, 뚜껑의 윗선이나 열린 입에서 바깥으로만 나감
	private Emitter.Factory source() {
		if (!wispy()) return particles( kind );
		return new Emitter.Factory() {
			@Override
			public void emit( Emitter emitter, int index, float ex, float ey ) {
				//한꺼번에 뿜을 때 한쪽에 뭉치지 않게 차례대로 벌림
				float side = open ? 2 * (index % WISPS + Random.Float()) / WISPS - 1 : Random.Float( -1, 1 );
				float top = open ? RIM : PEAK + (RIM - PEAK) * Math.abs( side );
				((ShadowParticle) emitter.recycle( ShadowParticle.class )).resetOut(
						PandoraBoxSprite.this.x + WIDTH / 2f + side * (WIDTH / 2f - 1.5f), PandoraBoxSprite.this.y + top,
						-PointF.PI / 2 + side * WISP_FAN, open ? Random.Float( 18, 46 ) : Random.Float( 22, 30 ) );
			}
		};
	}

	@Override
	public void resetColor() {
		super.resetColor();
		//바탕 클래스의 생성자에서도 불림
		if (kind != null && !ready && !open) brightness( DIM );
	}

	@Override
	public void update() {
		super.update();
		time += Game.elapsed;
		if (opening >= 0) {
			boolean closed = opening < LID_TIME;
			opening += Game.elapsed;
			if (closed && opening >= LID_TIME && parent != null) emitter().burst( source(), wispy() ? WISPS : BURST );
			if (opening > LID_TIME + BEAM_TIME) opening = -1;
		}
		if (opening < 0 || opening >= LID_TIME) glow = GameMath.gate( 0, glow + (lit ? 1 : -1) * Game.elapsed / GLOW_FADE, 1 );
		if (leak != null) {
			leak.visible = visible;
			//자리를 옮기면 새어 나오는 곳도 옮김
			leak.pos( this );
		}
	}

	@Override
	public void draw() {
		super.draw();
		if (opening >= 0 && opening < LID_TIME) {
			float gone = opening / LID_TIME;
			lid.camera = camera();
			lid.x = x;
			lid.y = y - LID_RISE * (float) Math.sqrt( gone );
			lid.alpha( 1 - gone );
			lid.update();
			lid.draw();
			return;
		}
		float pulse = glow * (0.65f + 0.35f * (float) Math.sin( time * 5 ));
		float burst = opening < 0 ? 0 : 1 - (opening - LID_TIME) / BEAM_TIME;
		if (Math.max( pulse, burst ) > 0) drawLight( Math.max( pulse, Math.min( 1, burst * 1.5f ) ) );
	}

	private void drawLight( float strength ) {
		light.camera = camera();
		light.x = x;
		light.y = y + RIM - HEIGHT;
		light.alpha( strength * alpha() );
		light.update();
		Blending.setLightMode();
		light.draw();
		Blending.setNormalMode();
	}

	@Override
	public void kill() {
		super.kill();
		if (leak != null) leak.killAndErase();
	}

	@Override
	public void destroy() {
		super.destroy();
		light.destroy();
		lid.destroy();
	}
}
