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

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.hero.HeroClass;
import dev.catailog.vanisheddungeon.effects.particles.LeafParticle;
import dev.catailog.vanisheddungeon.items.weapon.missiles.Shuriken;
import dev.catailog.vanisheddungeon.items.weapon.missiles.ThrowingKnife;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.RegularLevel;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.TitleDungeonMap;
import dev.catailog.vanisheddungeon.levels.painters.Painter;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.DeadMinionSprite;
import dev.catailog.vanisheddungeon.sprites.EmptyArmorSprite;
import dev.catailog.vanisheddungeon.sprites.HeroSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.sprites.MissileSprite;
import dev.catailog.vanisheddungeon.sprites.RatSprite;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Image;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.GameMath;
import com.watabou.utils.PointF;

import java.util.function.Consumer;

//설정 도움말 창에 띄우는 짧은 장면. 하수도 바닥 COLS x ROWS칸을 게임의 타일맵으로 그리고 그 위의 스프라이트를 PERIOD초마다 되풀이해 움직인다.
//장면은 지도 카메라 안에서 움직이며, 매 프레임 지도가 Dungeon.level을 이 지도로 바꿔 둔 동안 돌므로 칸 자리를 셈하는 게임 코드를 그대로 쓴다
public abstract class SettingPreview extends LevelPan {

	//위 한 줄은 벽, 아래 한 줄은 바닥
	public static final int COLS = 3;
	public static final int ROWS = 2;
	//지도 한 픽셀을 화면 두 픽셀로 그린다. 꾸미기 미리보기의 던전 연출과 같은 크기다
	public static final int WIDTH = COLS * DungeonTilemap.SIZE * 2;
	public static final int HEIGHT = ROWS * DungeonTilemap.SIZE * 2;

	private static final DungeonArea AREA = DungeonArea.SEWERS;

	private float time;
	private boolean playing;

	protected SettingPreview( Consumer<RegularLevel> paintFloor ) {
		super( () -> TitleDungeonMap.small( AREA.levelClass, AREA.depth, COLS, ROWS, paintFloor ), AREA.depth, 0, false, 0.5f, 0 );
	}

	@Override
	protected final void built( LevelView map ) {
		stage( map );
		map.wallsInFront();
		map.add( new Gizmo() {
			@Override
			public void update() {
				super.update();
				if (playing) time = (time + Game.elapsed) % period();
				playing = true;
				play( time );
			}
		} );
	}

	//스프라이트를 지도에 넣는다. 아직 Dungeon.level이 이 지도가 아니므로 자리는 play에서 잡는다
	protected abstract void stage( LevelView map );

	protected abstract float period();

	//장면 처음부터 t초 지난 모습
	protected abstract void play( float t );

	//안쪽 칸(왼쪽 위가 0, 0)의 지도 칸 번호
	protected static int cell( int col, int row ) {
		return (row + 1) * (COLS + 2) + col + 1;
	}

	protected static void paintRow( Level level, int row, int terrain ) {
		Painter.fill( level, 1, row + 1, COLS, 1, terrain );
	}

	//t가 [from, to) 사이에서 0부터 1까지 간 정도
	protected static float progress( float t, float from, float to ) {
		return GameMath.gate( 0f, (t - from) / (to - from), 1f );
	}

	//장면을 되풀이할 때 처음 0.3초 동안 나타나고 끝 0.4초 동안 사라진다
	protected float fade( float t ) {
		float end = period() - 0.4f;
		return t < end ? progress( t, 0, 0.3f ) : 1f - progress( t, end, period() );
	}

	//다른 지도를 같은 자리에 겹쳐 그린다. 지도의 지형을 바꾸지 않고 바뀐 모습을 보이려고 쓴다
	protected static class Overlay extends LevelView {

		private final LevelView under;

		Overlay( Level level, LevelView under ) {
			super( level, AREA.depth, 0, false, new Camera( 0, 0, under.camera.width, under.camera.height, under.camera.zoom ) );
			this.under = under;
			visible = false;
		}

		private void follow() {
			camera.x = under.camera.x;
			camera.y = under.camera.y;
			camera.scroll.set( under.camera.scroll );
		}

		@Override
		public void update() {
			follow();
			super.update();
		}

		@Override
		public void draw() {
			follow();
			super.draw();
		}
	}

	//진행 중인 판이 있으면 그 영웅의 모습, 없으면 전사
	protected static class HeroLook extends MovieClip {

		final Animation idle, run, attack;

		HeroLook() {
			super( Dungeon.hero != null ? HeroSprite.sheetFor( Dungeon.hero ) : HeroClass.WARRIOR.spritesheet() );
			TextureFilm film = HeroSprite.film( texture, Dungeon.hero != null ? Dungeon.hero.tier() : HeroSprite.DEFAULT_TIER );
			idle = HeroSprite.idleOf( film );
			run = HeroSprite.runOf( film );
			attack = HeroSprite.attackOf( film );
			play( idle );
		}

		//공격처럼 한 번만 도는 애니메이션은 이미 그것이면 끝난 뒤에도 다시 틀지 않는다
		void show( Animation anim ) {
			if (curAnim != anim) play( anim );
		}

		//col은 칸 사이 걸음 중이면 소수다
		void standAt( float col, int row ) {
			x = (col + 1.5f) * DungeonTilemap.SIZE - width() / 2f;
			y = (row + 2) * DungeonTilemap.SIZE - height() - CharSprite.STANDING_RAISE;
		}
	}

	//두 장면을 번갈아 보인다. 묘지기의 소환수가 남은 턴을 세다가 무너져 사라지고,
	//빈 갑옷이 날아온 칼에 맞아 흩어졌다가 남은 턴을 다 세면 다시 일어선다
	public static class CellTurnsScene extends SettingPreview {

		private static final int TURNS = 3;
		private static final float TURN = 1f;
		private static final float FALL = 0.6f;
		private static final float FADE = 0.4f;

		//소환수 장면: 나타나자마자 센다
		private static final float MINION_GONE = TURNS * TURN;
		private static final float MINION_ACT = MINION_GONE + FALL + FADE + 0.3f;

		//갑옷 장면: 칼에 맞아 흩어지는 동작이 끝나면 센다
		private static final float KNIFE_AT = 0.6f;
		private static final float PIECES_AT = KNIFE_AT + 0.2f + FALL;
		private static final float RISE_AT = PIECES_AT + TURNS * TURN;
		private static final float ARMOR_GONE = RISE_AT + 1.4f;
		private static final float ARMOR_ACT = ARMOR_GONE + FADE + 0.3f;

		private Minion minion;
		private Armor armor;
		private EmptyArmorSprite risen;
		private MissileSprite knife;
		private BitmapText turns;
		private boolean minionFell, knifeThrown, armorRose;

		public CellTurnsScene() {
			super( level -> paintRow( level, 1, Terrain.EMPTY ) );
		}

		@Override
		protected void stage( LevelView map ) {
			minion = new Minion();
			map.add( minion );
			armor = new Armor();
			map.add( armor );
			risen = new EmptyArmorSprite();
			map.add( risen );
			knife = new MissileSprite();
			map.add( knife );
			knife.kill();
			turns = new BitmapText( PixelScene.pixelFont );
			map.add( turns );
		}

		@Override
		protected float period() {
			return MINION_ACT + ARMOR_ACT;
		}

		@Override
		protected void play( float t ) {
			int at = cell( 1, 1 );
			minion.place( at );
			armor.place( at );
			risen.place( at );
			minion.visible = t < MINION_ACT;
			if (minion.visible) {
				armor.visible = risen.visible = false;
				playMinion( t );
			} else {
				playArmor( t - MINION_ACT );
			}

			float u = t - MINION_ACT;
			int counted = -1;
			if (t < MINION_GONE)                       counted = (int) (t / TURN);
			else if (u >= PIECES_AT && u < RISE_AT)    counted = (int) ((u - PIECES_AT) / TURN);
			turns.visible = counted >= 0;
			if (turns.visible) {
				CellTurns.label( turns, TURNS - counted );
				CellTurns.place( turns, at, 0, 0 );
			}
		}

		private void playMinion( float t ) {
			minion.alpha( t < MINION_GONE ? progress( t, 0, 0.3f ) : 1f - progress( t, MINION_GONE + FALL, MINION_GONE + FALL + FADE ) );
			if (t < MINION_GONE) {
				minionFell = false;
				minion.stand();
			} else if (!minionFell) {
				minionFell = true;
				minion.collapse();
			}
		}

		private void playArmor( float u ) {
			armor.visible = u < RISE_AT;
			risen.visible = !armor.visible;
			armor.alpha( progress( u, 0, 0.3f ) );
			risen.alpha( 1f - progress( u, ARMOR_GONE, ARMOR_GONE + FADE ) );

			if (u < KNIFE_AT) {
				knifeThrown = armorRose = false;
				armor.stand();
			} else if (!knifeThrown) {
				knifeThrown = true;
				PointF to = armor.center();
				knife.reset( new PointF( DungeonTilemap.SIZE, to.y ), to, new ThrowingKnife(), () -> armor.collapse() );
			}
			if (u >= RISE_AT && !armorRose) {
				armorRose = true;
				risen.reassemble();
			}
		}

		//스프라이트를 되풀이해 쓰므로 쓰러진 뒤에도 다시 서게 하고(게임은 쓰러지는 동작을 끊지 않음),
		//끝나는 동작 뒤에 스스로 사라지거나 몸을 남기지 않게 애니메이션 끝 알림을 받지 않는다
		private static class Minion extends DeadMinionSprite {
			Minion() { listener = null; }
			void stand() { if (curAnim != idle) play( idle, true ); }
			void collapse() { play( die ); }
		}

		private static class Armor extends EmptyArmorSprite {
			Armor() { listener = null; }
			void stand() { if (curAnim != idle) play( idle, true ); }
			void collapse() { play( die ); }
		}
	}

	//적을 겨누면 날아갈 길과 과녁이 먼저 그려지고, 그다음 그 길로 표창을 던진다
	public static class TrajectoryScene extends SettingPreview {

		private static final float AIM_AT = 0.3f;
		private static final float THROW_AT = 1.9f;
		private static final float LAUNCH_AT = THROW_AT + 0.15f;

		private HeroLook hero;
		private RatSprite rat;
		private MissileSprite shuriken;
		private ColorBlock[][] dots;
		private Image aim;
		private boolean thrown;

		public TrajectoryScene() {
			super( level -> paintRow( level, 1, Terrain.EMPTY ) );
		}

		@Override
		protected void stage( LevelView map ) {
			hero = new HeroLook();
			map.add( hero );
			rat = new RatSprite();
			map.add( rat );
			shuriken = new MissileSprite();
			map.add( shuriken );
			shuriken.kill();
		}

		@Override
		protected float period() {
			return 3.6f;
		}

		@Override
		protected void play( float t ) {
			hero.standAt( 0, 1 );
			rat.place( cell( 2, 1 ) );
			rat.flipHorizontal = true;

			if (dots == null) {
				dots = new ColorBlock[COLS][];
				for (int col = 0; col < COLS; col++) {
					dots[col] = TrajectoryPreview.dot( cell( col, 1 ), true );
					for (ColorBlock b : dots[col]) hero.parent.add( b );
				}
				aim = TrajectoryPreview.hitAim( rat );
				hero.parent.add( aim );
			}
			boolean aiming = t >= AIM_AT && t < LAUNCH_AT;
			for (ColorBlock[] dot : dots) for (ColorBlock b : dot) b.visible = aiming;
			aim.visible = aiming;

			if (t < THROW_AT) {
				hero.show( hero.idle );
				thrown = false;
			} else {
				hero.show( hero.attack );
				if (!thrown && t >= LAUNCH_AT) {
					thrown = true;
					shuriken.reset( hero.center(), rat.center(), new Shuriken(), () -> rat.flash() );
				}
			}
		}
	}

	//풀밭을 멈추지 않고 걸어가며, 높은 풀을 헤치자마자 나온 씨앗과 그 앞의 금화를 지나가면서 줍는다
	public static class AutoPickUpScene extends SettingPreview {

		private static final float WALK_FROM = 0.6f;
		private static final float STEP = 0.4f;
		private static final float PICK = 0.25f;
		private static final float HOP = 0.2f;
		private static final float RISE = 6;

		private Overlay trampled;
		private HeroLook hero;
		private ItemSprite seed, gold;
		private Emitter leaves;

		public AutoPickUpScene() {
			super( level -> {
				paintRow( level, 1, Terrain.GRASS );
				Painter.set( level, cell( 1, 1 ), Terrain.HIGH_GRASS );
			} );
		}

		@Override
		protected void stage( LevelView map ) {
			trampled = new Overlay( TitleDungeonMap.small( AREA.levelClass, AREA.depth, COLS, ROWS,
					level -> paintRow( level, 1, Terrain.GRASS ) ), map );
			map.add( trampled );
			seed = new ItemSprite( ItemSpriteSheet.SEED_SUNGRASS );
			map.add( seed );
			gold = new ItemSprite( ItemSpriteSheet.GOLD );
			map.add( gold );
			hero = new HeroLook();
			map.add( hero );
			leaves = new Emitter();
			map.add( leaves );
		}

		@Override
		protected float period() {
			return 3.6f;
		}

		@Override
		protected void play( float t ) {
			float col = 2 * progress( t, WALK_FROM, WALK_FROM + 2 * STEP );
			hero.standAt( col, 1 );
			hero.show( t >= WALK_FROM && col < 2 ? hero.run : hero.idle );
			hero.alpha( fade( t ) );

			//칸 경계를 넘어 들어서는 순간 풀을 헤친다
			float enterGrass = WALK_FROM + STEP / 2f;
			int grass = cell( 1, 1 );
			if (t >= enterGrass && !trampled.visible) {
				trampled.visible = true;
				PointF p = DungeonTilemap.tileToWorld( grass );
				leaves.pos( p.x, p.y, DungeonTilemap.SIZE, DungeonTilemap.SIZE );
				leaves.burst( LeafParticle.LEVEL_SPECIFIC, 4 );
			} else if (t < enterGrass) {
				trampled.visible = false;
			}

			seed.visible = t >= enterGrass;
			seed.place( grass );
			seed.y -= 4 * (float) Math.sin( Math.PI * progress( t, enterGrass, enterGrass + HOP ) );
			pickUp( seed, t, enterGrass + HOP );

			gold.place( cell( 2, 1 ) );
			pickUp( gold, t, WALK_FROM + 1.5f * STEP );
		}

		private void pickUp( ItemSprite item, float t, float at ) {
			float picked = progress( t, at, at + PICK );
			item.y -= RISE * picked;
			item.alpha( (1f - picked) * fade( t ) );
		}
	}
}
