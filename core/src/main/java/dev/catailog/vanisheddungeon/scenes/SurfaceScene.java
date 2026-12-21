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

package dev.catailog.vanisheddungeon.scenes;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Chrome;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.sprites.HeroSprite;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.ui.RenderedTextBlock;
import dev.catailog.vanisheddungeon.ui.StyledButton;
import dev.catailog.vanisheddungeon.ui.Window;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.GameMath;
import com.watabou.utils.PlatformSupport;
import com.watabou.utils.Random;
import com.watabou.utils.RectF;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;

//부적으로 탈출한 뒤 지상에서 영웅이 나온 던전 입구가 사라진다. 하늘은 기기의 현지 시각에 따라 새벽, 낮, 노을, 밤 중 하나다.
//계속 단추를 누르면 순위표로 넘어간다
public class SurfaceScene extends PixelScene {

	//splashes/surface.png 안의 자리. 하늘, 먼 언덕, 풀밭은 가로로 이어 붙일 수 있음
	private static final int TILE_W = 128;
	private static final int SKY_H = 160;
	private static final int HILLS_Y = 160, HILLS_H = 28;
	private static final int GROUND_X = 128, GROUND_Y = 160, GROUND_H = 56;
	private static final int SUN_X = 80, MOON_X = 96, ORB_Y = 188, ORB_SIZE = 16;
	//던전 입구는 따로 한 장으로 그려 사라지게 함. 맨 아랫줄이 풀밭 윗줄에서 4픽셀 아래에 놓임
	private static final int ENTRANCE_X = 0, ENTRANCE_Y = 188, ENTRANCE_W = 72, ENTRANCE_H = 48;
	//입구 그림 안의 문간. 입구가 사라질 때 빛 알갱이가 여기서 떠오름
	private static final int DOOR_X = 26, DOOR_Y = 15, DOOR_W = 20, DOOR_H = 33;
	//횃불 불꽃 그림 줄과, 입구 그림 안에서 불꽃 그림의 왼쪽 위 자리
	private static final int FLAMES_X = 80, FLAMES_Y = 210, FLAME_W = 4, FLAME_H = 6;
	private static final int[][] TORCHES = {{20, 18}, {48, 18}};
	//불꽃 그림을 바꾸는 순서. 두 횃불은 이만큼 어긋나게 탄다
	private static final int[] FLAME_ORDER = {0, 1, 3, 2, 1, 0, 2, 3, 1, 2, 0, 3};
	private static final int TORCH_PHASE = 5;
	//게임의 불꽃 스프라이트처럼 1초에 약 7번 모양이 바뀐다
	private static final float FLAME_DELAY = 0.15f;

	//풀밭 맨 아랫줄 색. 화면이 그림보다 크면 이 색으로 늘림
	private static final int GROUND_BOTTOM = 0xFF32502C;

	//하늘 한 장의 자리와 맨 윗줄 색. 화면이 그림보다 크면 하늘 위를 이 색으로 늘림
	private enum Sky {
		NIGHT(0, 0xFF101228),
		DAWN(128, 0xFF3E60A0),
		DAY(256, 0xFF3068C0),
		SUNSET(384, 0xFF241E48);

		final int x;
		final int top;

		Sky(int x, int top) {
			this.x = x;
			this.top = top;
		}
	}

	//땅, 입구, 영웅에 곱하는 색
	private static final float[] NIGHT_TINT = {0.40f, 0.45f, 0.65f};
	private static final float[] DAY_TINT = {1f, 1f, 1f};
	private static final float[] SUNSET_TINT = {1f, 0.84f, 0.74f};

	//하늘, 땅 색, 해나 달의 높이는 처음 값에서 끝 값으로 바뀜. 높이는 풀밭 윗줄에서 해나 달 위끝까지이고 양수면 땅에 가려짐
	private enum Period {
		DAWN(5, Sky.NIGHT, Sky.DAWN, NIGHT_TINT, DAY_TINT, SUN_X, 2, -24, "dawn"),
		DAY(8, Sky.DAY, Sky.DAY, DAY_TINT, DAY_TINT, SUN_X, -46, -48, "day"),
		SUNSET(17, Sky.SUNSET, Sky.SUNSET, SUNSET_TINT, SUNSET_TINT, SUN_X, -46, -20, "sunset"),
		NIGHT(20, Sky.NIGHT, Sky.NIGHT, NIGHT_TINT, NIGHT_TINT, MOON_X, -48, -50, "night");

		final int fromHour;
		final Sky sky, skyTo;
		final float[] tint, tintTo;
		final int orbX;
		final int orbY, orbYTo;
		final String line;

		Period(int fromHour, Sky sky, Sky skyTo, float[] tint, float[] tintTo, int orbX, int orbY, int orbYTo, String line) {
			this.fromHour = fromHour;
			this.sky = sky;
			this.skyTo = skyTo;
			this.tint = tint;
			this.tintTo = tintTo;
			this.orbX = orbX;
			this.orbY = orbY;
			this.orbYTo = orbYTo;
			this.line = line;
		}

		static Period now() {
			int hour = GregorianCalendar.getInstance().get(Calendar.HOUR_OF_DAY);
			//새벽 전 시각은 전날 밤
			Period at = NIGHT;
			for (Period p : values()) {
				if (hour >= p.fromHour) at = p;
			}
			return at;
		}
	}

	private static final float CHANGE_START = 0.3f;
	private static final float CHANGE_TIME = 3.2f;
	private static final float TEXT_START = 2.8f;
	private static final float TEXT_TIME = 0.8f;
	private static final float VANISH_START = 4.2f;
	private static final float VANISH_TIME = 1.4f;
	private static final float VANISHED_TEXT_START = 4.5f;
	//글과 입구가 다 끝난 뒤 계속 단추가 나타남. 그 전에 화면을 누르면 이때로 건너뜀
	private static final float BUTTON_AT = Math.max(VANISHED_TEXT_START + TEXT_TIME, VANISH_START + VANISH_TIME);
	private static final float BUTTON_TIME = 0.5f;
	private static final float LEAVE_TIME = 0.8f;

	private static final int[] MOTE_COLORS = {0xFFF4D0, 0xFFE6A8, 0xF0F0E0};

	private float time = 0;
	private float leaveAt = -1;
	private boolean left = false;

	private Period period;
	private int groundTop;
	//처음 하늘 위로 나타나는 바뀐 하늘
	private final ArrayList<Image> skyTo = new ArrayList<>();
	private Image orb;
	//때에 따라 색을 곱하는 땅, 입구, 영웅
	private final ArrayList<Image> land = new ArrayList<>();
	//던전 입구 그림과 거기 붙은 그림. 함께 사라짐
	private final ArrayList<Image> entrance = new ArrayList<>();
	private Emitter motes;
	private RenderedTextBlock name;
	private RenderedTextBlock arrival;
	private RenderedTextBlock vanished;
	private StyledButton next;
	private ColorBlock blackout;

	{
		inGameScene = true;
	}

	@Override
	public void create() {
		super.create();

		//화면이 넓으면 그림을 정수배로 키움. 영웅과 입구가 너무 작아 보이지 않게
		int scale = Math.max(1, Math.min(Camera.main.width / 180, Camera.main.height / 130));
		Camera artCamera = Camera.createFullscreen(defaultZoom * scale);
		Camera.add(artCamera);
		Group art = new Group();
		art.camera = artCamera;
		add(art);

		int w = artCamera.width;
		int h = artCamera.height;

		period = Period.now();
		groundTop = h - Math.max(GROUND_H, Math.round(h * 0.28f));
		int skyTop = groundTop + 4 - SKY_H;

		addSky(art, period.sky, skyTop, w);
		if (period.skyTo != period.sky) skyTo.addAll(addSky(art, period.skyTo, skyTop, w));

		orb = new Image(Assets.Splashes.SURFACE, period.orbX, ORB_Y, ORB_SIZE, ORB_SIZE);
		art.add(orb);

		land.addAll(addRow(art, 0, HILLS_Y, HILLS_H, groundTop + 6 - HILLS_H, w));
		land.addAll(addRow(art, GROUND_X, GROUND_Y, GROUND_H, groundTop, w));
		ColorBlock below = new ColorBlock(w, h - (groundTop + GROUND_H), GROUND_BOTTOM);
		below.y = groundTop + GROUND_H;
		art.add(below);
		land.add(below);

		//입구 뒤에도 언덕과 풀밭이 이어져 있어 입구가 사라져도 빈 자리가 남지 않음
		Image gate = new Image(Assets.Splashes.SURFACE, ENTRANCE_X, ENTRANCE_Y, ENTRANCE_W, ENTRANCE_H);
		gate.x = Math.round(w * 0.38f) - ENTRANCE_W / 2;
		gate.y = groundTop + 5 - ENTRANCE_H;
		entrance.add(gate);
		land.add(gate);
		//불꽃은 빛이라 밤에도 어둡게 누르지 않음
		for (int t = 0; t < TORCHES.length; t++) {
			MovieClip flame = new MovieClip(Assets.Splashes.SURFACE);
			RectF[] frames = new RectF[FLAME_ORDER.length];
			for (int i = 0; i < frames.length; i++) {
				int f = FLAME_ORDER[(i + t * TORCH_PHASE) % FLAME_ORDER.length];
				frames[i] = flame.texture.uvRect(FLAMES_X + f * FLAME_W, FLAMES_Y, FLAMES_X + (f + 1) * FLAME_W, FLAMES_Y + FLAME_H);
			}
			MovieClip.Animation burn = new MovieClip.Animation(1, true);
			burn.delay = FLAME_DELAY;
			flame.play(burn.frames(frames));
			flame.x = gate.x + TORCHES[t][0];
			flame.y = gate.y + TORCHES[t][1];
			entrance.add(flame);
		}
		for (Image part : entrance) art.add(part);

		motes = new Emitter();
		motes.pos(gate.x + DOOR_X, gate.y + DOOR_Y, DOOR_W, DOOR_H);
		art.add(motes);

		Hero hero = Dungeon.hero;
		MovieClip heroSprite = new MovieClip(HeroSprite.sheetFor(hero));
		TextureFilm film = HeroSprite.film(heroSprite.texture, hero.tier());
		MovieClip.Animation idle = new MovieClip.Animation(1, true);
		idle.frames(film, 0, 0, 0, 1, 0, 0, 1, 1);
		heroSprite.play(idle);
		heroSprite.x = gate.x + ENTRANCE_W + 4;
		heroSprite.y = groundTop + 6 - HeroSprite.FRAME_HEIGHT;
		art.add(heroSprite);
		land.add(heroSprite);

		//좁은 세로 화면에서도 해나 달이 영웅 뒤에 겹치지 않게 영웅 오른쪽에 둠
		orb.x = Math.min(Math.max(Math.round(w * 0.68f), heroSprite.x + HeroSprite.FRAME_WIDTH + 6), w - ORB_SIZE - 4);

		w = Camera.main.width;
		h = Camera.main.height;
		name = renderTextBlock(hero.ownName(), 7);
		name.hardlight(Window.TITLE_COLOR);
		arrival = renderTextBlock(Messages.get(this, period.line), 9);
		vanished = renderTextBlock(Messages.get(this, "vanished"), 9);
		for (RenderedTextBlock line : new RenderedTextBlock[]{name, arrival, vanished}) {
			line.maxWidth(w - 16);
			line.align(RenderedTextBlock.CENTER_ALIGN);
		}
		name.setPos((w - name.width()) / 2f, Math.round(h * 0.16f));
		arrival.setPos((w - arrival.width()) / 2f, name.bottom() + 3);
		vanished.setPos((w - vanished.width()) / 2f, arrival.bottom() + 3);
		for (RenderedTextBlock line : new RenderedTextBlock[]{name, arrival, vanished}) {
			align(line);
			line.alpha(0);
			add(line);
		}

		add(new PointerArea(0, 0, w, h) {
			@Override
			protected void onClick(PointerEvent event) {
				time = Math.max(time, BUTTON_AT);
			}
		});

		next = new StyledButton(Chrome.Type.GREY_BUTTON_TR, Messages.get(InterlevelScene.class, "continue"), 9) {
			@Override
			protected void onClick() {
				leave();
			}
		};
		next.icon(Icons.RANKINGS.get());
		next.setSize(Math.max(80, next.reqWidth()), 20);
		RectF insets = Game.platform.getSafeInsets(PlatformSupport.INSET_BLK).scale(1f / defaultZoom);
		next.setPos((w - next.width()) / 2f, h - insets.bottom - next.height() - 8);
		align(next);
		add(next);

		blackout = new ColorBlock(uiCamera.width, uiCamera.height, 0xFF000000);
		blackout.camera = uiCamera;
		blackout.alpha(0);
		add(blackout);

		applyTime();
		fadeIn();
	}

	private static ArrayList<Image> addSky(Group to, Sky sky, int skyTop, int width) {
		ArrayList<Image> layer = new ArrayList<>();
		ColorBlock top = new ColorBlock(width, Math.max(0, skyTop), sky.top);
		to.add(top);
		layer.add(top);
		layer.addAll(addRow(to, sky.x, 0, SKY_H, skyTop, width));
		return layer;
	}

	private static ArrayList<Image> addRow(Group to, int srcX, int srcY, int srcH, float y, int width) {
		ArrayList<Image> row = new ArrayList<>();
		for (int x = 0; x < width; x += TILE_W) {
			Image tile = new Image(Assets.Splashes.SURFACE, srcX, srcY, TILE_W, srcH);
			tile.x = x;
			tile.y = y;
			to.add(tile);
			row.add(tile);
		}
		return row;
	}

	@Override
	public void update() {
		super.update();
		float before = time;
		time += Game.elapsed;
		applyTime();

		if (before < VANISH_START && time >= VANISH_START) motes.pour(MOTE, 0.06f);
		if (before < VANISH_START + VANISH_TIME && time >= VANISH_START + VANISH_TIME) motes.on = false;

		if (leaveAt < 0) return;
		float leaving = (time - leaveAt) / LEAVE_TIME;
		blackout.alpha(GameMath.gate(0, leaving, 1));
		if (leaving >= 1 && !left) {
			left = true;
			EscapeSequence.surfaceDone();
		}
	}

	private void applyTime() {
		float d = smooth((time - CHANGE_START) / CHANGE_TIME);

		for (Image i : skyTo) i.alpha(d);
		orb.y = Math.round(groundTop + period.orbY + (period.orbYTo - period.orbY) * d);

		float[] from = period.tint, to = period.tintTo;
		for (Image i : land) {
			i.rm = from[0] + (to[0] - from[0]) * d;
			i.gm = from[1] + (to[1] - from[1]) * d;
			i.bm = from[2] + (to[2] - from[2]) * d;
		}

		float gone = smooth((time - VANISH_START) / VANISH_TIME);
		for (Image part : entrance) part.alpha(1 - gone);

		float t = smooth((time - TEXT_START) / TEXT_TIME);
		name.alpha(t);
		arrival.alpha(t);
		vanished.alpha(smooth((time - VANISHED_TEXT_START) / TEXT_TIME));

		next.alpha(smooth((time - BUTTON_AT) / BUTTON_TIME));
		next.active = time >= BUTTON_AT && leaveAt < 0;
	}

	private static float smooth(float x) {
		x = GameMath.gate(0, x, 1);
		return x * x * (3 - 2 * x);
	}

	private void leave() {
		if (leaveAt < 0) leaveAt = time;
	}

	@Override
	protected void onBackPressed() {
		if (time >= BUTTON_AT) {
			leave();
		} else {
			time = BUTTON_AT;
		}
	}

	private static final Emitter.Factory MOTE = new Emitter.Factory() {
		@Override
		public void emit(Emitter emitter, int index, float x, float y) {
			Mote m = (Mote) emitter.recycle(Mote.class);
			m.reset(Math.round(x), Math.round(y), MOTE_COLORS[Random.Int(MOTE_COLORS.length)], 1, Random.Float(1.4f, 2.4f));
			m.speed.set(Random.Float(-1.5f, 1.5f), -Random.Float(5, 11));
		}
	};

	//입구가 사라진 자리에서 떠오르며 옅어지는 빛 알갱이
	public static class Mote extends PixelParticle {
		@Override
		public void update() {
			super.update();
			float rest = left / lifespan;
			am = 0.7f * Math.min(1f, 5f * (1f - rest)) * rest;
		}
	}
}
