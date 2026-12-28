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

package dev.catailog.vanisheddungeon.replay;

import com.watabou.noosa.Visual;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.VDSettings;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.effects.Pushing;
import dev.catailog.vanisheddungeon.effects.TargetedCell;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.HeroSprite;
import dev.catailog.vanisheddungeon.sprites.MobSprite;
import dev.catailog.vanisheddungeon.ui.BossHealthBar;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import dev.catailog.vanisheddungeon.ui.GameLog;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Rect;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.function.Consumer;

/**
 * Replay가 적어 둔 것을 던전 화면에 다시 보인다.
 * Dungeon.hero와 Dungeon.level에 대역을 끼워 두고 대역만 움직인다. 턴 스레드는 돌지 않고,
 * 진짜 영웅과 층, 액터 목록은 손대지 않았다가 그대로 되돌린다.
 */
public final class ReplayStage {

	private ReplayStage() {}

	//게임 속도(VDSettings.gameSpeed)처럼 2가 보통 빠르기
	private static final int[] SPEEDS = { 2, 3, 4, 8 };

	//배역 하나를 재생 내내 맡는 대역. 화면의 여러 곳이 캐릭터를 붙들고 있어 장면마다 새로 만들지 않고 값만 옮긴다
	private static class Player {
		final Char self;
		final HashMap<Buff, Buff> buffs = new HashMap<>();
		boolean fallen = false;

		Player( Replay.Cast cast ) {
			self = cast.shot.snapshot();
		}
	}

	//재생하는 동안 치워 둔 진짜 판
	private static Hero realHero;
	private static Level realLevel;
	private static int realDepth, realBranch;
	private static Mob realBoss;
	private static boolean realBleeding;
	private static ArrayList<TargetedCell> realWarnings;
	private static ArrayList<GameLog.Entry> realLog;

	private static volatile boolean active = false;

	private static final HashMap<Char, Player> players = new HashMap<>();
	private static final HashMap<Replay.Mark, Visual> marks = new HashMap<>();
	private static int frame;
	private static int cue;
	private static float clock;
	private static boolean moving = false;

	private static boolean paused;
	private static int speed;
	//멈춘 채로 이 턴까지만 재생한다. 없으면 -1
	private static int goal = -1;
	private static boolean rewound = false;
	private static boolean sounding = false;

	//되돌아갔을 때 다시 채울 기록 줄을 찾는 장면 수
	private static final int LOG_FRAMES = 20;

	public static boolean active() {
		return active;
	}

	// *** 들어가고 나오기 ***

	//살아 있는 판에서는 영웅이 명령을 기다릴 때만 볼 수 있다. 화면을 새로 만들면 고르던 칸이 사라진다
	public static boolean canEnter() {
		if (active || moving || !Replay.available()) return false;
		return !Dungeon.hero.isAlive() || Dungeon.hero.ready && !GameScene.awaitingCell();
	}

	//앞 화면이 닫히며 턴 스레드가 하던 일(순위 기록)을 마친 뒤에 시작한다
	public static void enter() {
		if (Dungeon.hero.isAlive()) {
			//다시 보는 동안에는 저장하지 않으므로, 보다가 꺼도 잃는 것이 없게 먼저 저장한다
			if (!canEnter() || !Dungeon.trySaveAll() || !Actor.tryHoldTurns()) return;
			try {
				Replay.hold();
			} finally {
				Actor.releaseTurns();
			}
			if (!Replay.available()) return;
		}
		change( ReplayStage::start );
	}

	public static void leave() {
		change( ReplayStage::stop );
	}

	private static void change( Runnable before ) {
		moving = true;
		Game.switchScene( GameScene.class, new Game.SceneChangeCallback() {
			@Override
			public void beforeCreate() {
				moving = false;
				before.run();
			}

			@Override
			public void afterCreate() {
			}
		} );
	}

	public static void start() {
		if (active || Dungeon.hero == null || !Replay.available()) return;
		realHero = Dungeon.hero;
		realLevel = Dungeon.level;
		realDepth = Dungeon.depth;
		realBranch = Dungeon.branch;
		realBoss = BossHealthBar.boss();
		realBleeding = BossHealthBar.isBleeding();
		realWarnings = new ArrayList<>( TargetedCell.cells.valueList() );
		realLog = GameLog.swap( new ArrayList<>() );
		Music.INSTANCE.end();
		active = true;
		paused = true;
		goal = -1;
		//게임을 하던 빠르기로 시작한다
		speed = 0;
		while (speed < SPEEDS.length - 1 && SPEEDS[speed] < VDSettings.gameSpeed()) speed++;
		set( 0 );
	}

	public static void stop() {
		moving = false;
		if (!active) return;
		active = false;
		Dungeon.hero = realHero;
		Dungeon.level = realLevel;
		Dungeon.depth = realDepth;
		Dungeon.branch = realBranch;
		PathFinder.setMapSize( realLevel.width(), realLevel.height() );
		TargetedCell.cells.clear();
		for (TargetedCell cell : realWarnings) TargetedCell.cells.put( cell.pos, cell );
		BossHealthBar.show( realBoss, realBleeding );
		GameLog.swap( realLog );
		CharSprite.setMoveInterval( CharSprite.DEFAULT_MOVE_INTERVAL );
		players.clear();
		marks.clear();
		realHero = null;
		realLevel = null;
		realBoss = null;
		realWarnings = null;
		realLog = null;
	}

	// *** 조작 ***

	public static boolean paused() {
		return paused;
	}

	public static boolean ended() {
		return frame >= Replay.frames.size() - 1;
	}

	public static void togglePause() {
		goal = -1;
		if (ended()) restart();
		else paused = !paused;
	}

	public static void restart() {
		paused = false;
		rewind( 0 );
	}

	private static void rewind( int to ) {
		goal = -1;
		rewound = true;
		GameLog.wipe();
		jump( to );
	}

	public static boolean canGoBack() {
		return frame > 0;
	}

	//다음 턴이 시작될 때까지만 재생하고 멈춘다. 재생하는 중에 또 부르면 한 턴 더 간다
	public static void nextTurn() {
		if (moving || ended()) return;
		paused = true;
		goal = Math.max( goal, turn() ) + 1;
	}

	//바로 앞 턴이 시작되던 때로 되돌아가 멈춘다
	public static void previousTurn() {
		if (moving || !canGoBack()) return;
		paused = true;
		int to = frame;
		while (to > 0 && turn( to ) == turn()) to--;
		while (to > 0 && turn( to - 1 ) == turn( to )) to--;
		rewind( to );
	}

	public static float speed() {
		return SPEEDS[speed] / 2f;
	}

	public static void nextSpeed() {
		speed = (speed + 1) % SPEEDS.length;
	}

	public static int turn() {
		return turn( frame );
	}

	private static int turn( int at ) {
		return (int) (Replay.frames.get( at ).time - Replay.frames.get( 0 ).time);
	}

	public static int turns() {
		return turn( Replay.frames.size() - 1 );
	}

	// *** 장면 ***

	//층이 바뀌거나 처음으로 돌아갈 때는 화면을 새로 만든다
	private static void jump( int to ) {
		PixelScene.noFade = Replay.frames.get( to ).floor == Replay.frames.get( frame ).floor;
		change( () -> set( to ) );
	}

	private static void set( int to ) {
		frame = to;
		cue = 0;
		clock = 0;
		Replay.Frame f = Replay.frames.get( to );
		players.clear();
		marks.clear();
		Dungeon.depth = f.depth;
		Dungeon.branch = f.branch;
		Level level = f.level.snapshot( null );
		PathFinder.setMapSize( level.width(), level.height() );
		Dungeon.level = level;
		Dungeon.hero = (Hero) cast( f, f.cast.get( 0 ) ).self;
		for (int i = 1; i < f.cast.size(); i++) level.mobs.add( (Mob) cast( f, f.cast.get( i ) ).self );
		for (Blob blob : level.blobs.values()) blob.retimeFrom( f.now );

		TargetedCell.cells.clear();
		for (Replay.Warning w : f.warnings) {
			TargetedCell cell = new TargetedCell();
			cell.pos = w.pos;
			cell.color = w.color;
			cell.time = Actor.now() + w.left;
			TargetedCell.cells.put( w.pos, cell );
		}
		showBoss( f );
	}

	//화면이 다 만들어진 뒤에 부른다
	public static void dress() {
		for (Replay.Cast c : Replay.frames.get( frame ).cast) {
			Char self = players.get( c.who ).self;
			if (self.sprite == null) continue;
			self.sprite.actOut();
			if (c.look != null) self.sprite.wear( c.look );
		}
		followMarks( Replay.frames.get( frame ) );
		if (!rewound) return;
		rewound = false;
		for (int i = Math.max( 0, frame - LOG_FRAMES ); i < frame; i++) {
			for (Replay.Cue c : Replay.frames.get( i ).cues) {
				if (c.act instanceof Replay.Line) c.act.play();
			}
			GLog.newLine();
		}
	}

	//화면이 프레임마다 부른다
	public static void update() {
		if (!active || moving) return;
		GameScene.applySpeed();
		if (goal >= 0 && (ended() || turn() >= goal)) goal = -1;
		if (paused && goal < 0 || ended()) return;
		try {
			clock += Game.elapsed;
			Replay.Frame f = Replay.frames.get( frame );
			while (cue < f.cues.size() && f.cues.get( cue ).at <= clock) f.cues.get( cue++ ).act.play();
			if (cue >= f.cues.size() && clock >= f.length) {
				clock -= f.length;
				follow( Replay.frames.get( frame + 1 ) );
			}
		} catch (RuntimeException e) {
			VanishedDungeon.reportException( e );
			leave();
		}
	}

	private static void follow( Replay.Frame next ) {
		Replay.Frame last = Replay.frames.get( frame );
		if (next.floor != last.floor || !sameArt( last.level, next.level )) {
			jump( frame + 1 );
			return;
		}
		frame++;
		cue = 0;

		Level level = Dungeon.level;
		ArrayList<Integer> redraw = new ArrayList<>();
		Rect lit = level.follow( next.level, redraw );
		for (int cell : redraw) GameScene.updateMap( cell );
		if (!lit.isEmpty()) GameScene.updateFog( lit.left, lit.top, lit.width(), lit.height() );

		followHeaps( level, last.level, next.level );
		followBlobs( level, next );

		HashSet<Char> present = new HashSet<>();
		for (Replay.Cast c : next.cast) {
			present.add( c.who );
			follow( next, c );
		}
		for (Char who : players.keySet().toArray( new Char[0] )) {
			if (!present.contains( who )) remove( who );
		}
		followWarnings( next );
		followMarks( next );
		showBoss( next );
		BuffIndicator.refreshHero();
		BuffIndicator.refreshBoss();
		GameScene.sortMobSprites();
		GLog.newLine();
	}

	private static boolean sameArt( Level a, Level b ) {
		return a.customTiles.equals( b.customTiles ) && a.customTerrain.equals( b.customTerrain ) && a.customWalls.equals( b.customWalls );
	}

	private static void followHeaps( Level level, Level last, Level next ) {
		for (int cell : level.heaps.keyArray()) {
			if (next.heaps.get( cell ) != last.heaps.get( cell )) {
				Heap heap = level.heaps.remove( cell );
				if (heap.sprite != null) heap.sprite.killAndErase();
			}
		}
		for (int cell : next.heaps.keyArray()) {
			if (level.heaps.get( cell ) != null) continue;
			Heap heap = next.heaps.get( cell ).snapshot();
			level.heaps.put( cell, heap );
			GameScene.showHeap( heap );
		}
	}

	private static void followBlobs( Level level, Replay.Frame next ) {
		for (Class<? extends Blob> type : level.blobs.keySet()) {
			if (!next.level.blobs.containsKey( type )) level.blobs.get( type ).volume = 0;
		}
		for (Class<? extends Blob> type : next.level.blobs.keySet()) {
			Blob shot = next.level.blobs.get( type );
			Blob blob = level.blobs.get( type );
			if (blob == null) {
				blob = shot.snapshot();
				level.blobs.put( type, blob );
				GameScene.showBlob( blob );
			} else {
				imitate( shot, blob );
			}
			blob.retimeFrom( next.now );
		}
	}

	private static void followWarnings( Replay.Frame next ) {
		HashSet<Integer> kept = new HashSet<>();
		for (Replay.Warning w : next.warnings) {
			kept.add( w.pos );
			TargetedCell cell = TargetedCell.cells.get( w.pos );
			if (cell == null || cell.color != w.color) GameScene.targetedCell( w.pos, w.left, w.color );
			else cell.time = Actor.now() + w.left;
		}
		for (TargetedCell cell : TargetedCell.cells.valueList()) {
			if (!kept.contains( cell.pos )) cell.time = Actor.now() - 1;
		}
	}

	private static void followMarks( Replay.Frame next ) {
		for (Replay.Mark mark : marks.keySet().toArray( new Replay.Mark[0] )) {
			if (!next.marks.contains( mark )) hide( mark );
		}
		for (Replay.Mark mark : next.marks) show( mark );
	}

	static void show( Replay.Mark mark ) {
		if (marks.containsKey( mark )) return;
		Visual shown = mark.again.get();
		if (shown == null) return;
		marks.put( mark, shown );
		GameScene.effect( shown );
	}

	static void hide( Replay.Mark mark ) {
		Visual shown = marks.remove( mark );
		if (shown != null) shown.killAndErase();
	}

	private static void showBoss( Replay.Frame f ) {
		Player boss = f.boss == null ? null : players.get( f.boss );
		BossHealthBar.show( boss == null ? null : (Mob) boss.self, f.bleeding );
	}

	// *** 대역 ***

	private static Player cast( Replay.Frame f, Replay.Cast c ) {
		Player p = new Player( c );
		players.put( c.who, p );
		mimic( p, f, c );
		return p;
	}

	private static void follow( Replay.Frame f, Replay.Cast c ) {
		Player p = players.get( c.who );
		//쓰러졌다가 되살아난 것은 새 그림으로 세운다
		if (p != null && c.who != realHero && (p.fallen && c.shot.isAlive() || changedSprite( p, c ))) {
			if (p.self.sprite != null) p.self.sprite.killAndErase();
			remove( c.who );
			p = null;
		}
		if (p == null) {
			enter( f, c );
			return;
		}

		mimic( p, f, c );
		CharSprite sprite = p.self.sprite;
		if (sprite == null) return;
		if (sprite instanceof HeroSprite) ((HeroSprite) sprite).followLook();
		if (c.look != null) sprite.wear( c.look );
		if (p.fallen) return;
		if (c.who == realHero && !c.shot.isAlive()) {
			p.fallen = true;
			sprite.die();
		} else if (!sprite.isMoving && PointF.distance( sprite.point(), sprite.worldToCamera( p.self.pos ) ) > 1.5f) {
			//영웅의 place는 화면까지 끌고 가므로 제자리에 있으면 부르지 않는다
			sprite.place( p.self.pos );
		}
	}

	private static boolean changedSprite( Player p, Replay.Cast c ) {
		return p.self.sprite != null && c.look != null && p.self.sprite.getClass() != c.look.type;
	}

	private static void enter( Replay.Frame f, Replay.Cast c ) {
		Mob mob = (Mob) cast( f, c ).self;
		Dungeon.level.mobs.add( mob );
		if (GameScene.showMob( mob )) {
			mob.sprite.actOut();
			if (c.look != null) mob.sprite.wear( c.look );
		}
	}

	private static void remove( Char who ) {
		Player p = players.remove( who );
		if (p.self instanceof Mob) Dungeon.level.mobs.remove( p.self );
		if (!p.fallen && p.self.sprite != null) p.self.sprite.killAndErase();
	}

	private static void mimic( Player p, Replay.Frame f, Replay.Cast c ) {
		Char self = p.self;
		imitate( c.shot, self );
		if (self instanceof Hero) {
			Hero hero = (Hero) self;
			hero.belongings = hero.belongings.snapshot( hero );
			//기다리는 중 표시가 재생 내내 돌지 않게 한다
			hero.ready = true;
			hero.curAction = hero.lastAction = null;
		}

		LinkedHashSet<Buff> worn = new LinkedHashSet<>();
		ArrayList<Buff> put = new ArrayList<>();
		int i = 0;
		for (Buff shot : c.shot.buffs()) {
			Buff original = c.worn[i++];
			Buff buff = p.buffs.get( original );
			if (buff == null) {
				buff = (Buff) shot.snapshot();
				p.buffs.put( original, buff );
				put.add( buff );
			} else {
				imitate( shot, buff );
			}
			buff.target = self;
			worn.add( buff );
		}
		self.wear( worn );
		self.retimeFrom( f.now );
		for (Buff buff : worn) buff.retimeFrom( f.now );

		ArrayList<Buff> taken = new ArrayList<>();
		for (Buff original : p.buffs.keySet().toArray( new Buff[0] )) {
			if (!worn.contains( p.buffs.get( original ) )) taken.add( p.buffs.remove( original ) );
		}
		if (self.sprite == null) return;
		for (Buff buff : taken) buff.fx( false );
		for (Buff buff : put) buff.fx( true );
	}

	private static final HashMap<Class<?>, ArrayList<Field>> FIELDS = new HashMap<>();

	//그림은 화면에 있는 것을 그대로 쓰므로 옮기지 않는다
	private static void imitate( Object from, Object to ) {
		try {
			for (Field f : fieldsOf( from.getClass() )) f.set( to, f.get( from ) );
		} catch (IllegalAccessException e) {
			throw new IllegalStateException( e );
		}
	}

	private static ArrayList<Field> fieldsOf( Class<?> type ) {
		ArrayList<Field> all = FIELDS.get( type );
		if (all != null) return all;
		all = new ArrayList<>();
		for (Class<?> c = type; c != Object.class; c = c.getSuperclass()) {
			for (Field f : c.getDeclaredFields()) {
				if (Modifier.isStatic( f.getModifiers() ) || Gizmo.class.isAssignableFrom( f.getType() )) continue;
				f.setAccessible( true );
				all.add( f );
			}
		}
		FIELDS.put( type, all );
		return all;
	}

	// *** 적어 둔 일 ***

	private static Player player( Char who ) {
		Player p = players.get( who );
		if (p != null || ended()) return p;
		//두 장면 사이에 나타난 것은 다음 장면의 모습으로 먼저 세운다
		Replay.Frame next = Replay.frames.get( frame + 1 );
		if (next.floor != Replay.frames.get( frame ).floor) return null;
		for (Replay.Cast c : next.cast) {
			if (c.who == who) {
				enter( next, c );
				return players.get( who );
			}
		}
		return null;
	}

	//재생하는 동안 who를 맡은 대역의 그림. 쓰러졌거나 없으면 null
	public static CharSprite sprite( Char who ) {
		Player p = player( who );
		return p == null || p.fallen ? null : p.self.sprite;
	}

	static void step( Char who, int from, int to, float interval ) {
		CharSprite sprite = sprite( who );
		Player p = players.get( who );
		if (p != null) p.self.pos = to;
		if (sprite == null) return;
		sprite.interruptMotion();
		sprite.place( from );
		CharSprite.setMoveInterval( interval );
		sprite.move( from, to );
	}

	static void dash( Char who, int from, int to, float duration ) {
		CharSprite sprite = sprite( who );
		Player p = players.get( who );
		if (p != null) p.self.pos = to;
		if (sprite != null) sprite.dash( from, to, duration, null );
	}

	static void push( Char who, int from, int to, float duration ) {
		CharSprite sprite = sprite( who );
		Player p = players.get( who );
		if (p != null) p.self.pos = to;
		if (sprite == null) return;
		sprite.interruptMotion();
		new Pushing.Glide( sprite, from, to, duration, null );
	}

	static void on( Char who, Consumer<Char> show ) {
		if (sprite( who ) != null) show.accept( players.get( who ).self );
	}

	static boolean sounding() {
		return sounding;
	}

	static void sound( Object id, float left, float right, float pitch ) {
		sounding = true;
		Sample.INSTANCE.play( id, left, right, pitch );
		sounding = false;
	}

	static void jump( Char who, int from, int to, float height, float duration ) {
		CharSprite sprite = sprite( who );
		Player p = players.get( who );
		if (p != null) p.self.pos = to;
		if (sprite != null) sprite.jump( from, to, height, duration, sprite::idle );
	}

	static void anim( Char who, MovieClip.Animation anim, boolean flipped ) {
		CharSprite sprite = sprite( who );
		if (sprite != null) sprite.act( anim, flipped );
	}

	static void death( Char who ) {
		CharSprite sprite = sprite( who );
		Player p = players.get( who );
		if (p == null) return;
		p.self.HP = 0;
		p.fallen = true;
		if (sprite != null) sprite.die();
	}

	static void fall( Char who ) {
		CharSprite sprite = sprite( who );
		Player p = players.get( who );
		if (p == null) return;
		p.fallen = true;
		if (sprite != null) ((MobSprite) sprite).fall();
	}

	static void health( Char who, int hp ) {
		Player p = player( who );
		if (p != null) p.self.HP = hp;
	}
}
