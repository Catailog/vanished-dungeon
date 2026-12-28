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

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.effects.TargetedCell;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.MobSprite;
import dev.catailog.vanisheddungeon.ui.BossHealthBar;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.Visual;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.GameMath;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * 쓰러지기 전 100턴을 메모리에만 적어 둔다. 영웅의 차례마다 층과 캐릭터의 모습을 통째로 남기고(Frame),
 * 그 사이의 움직임, 동작, 피해 숫자, 기록 줄은 일어난 차례대로 남긴다(Act). 다시 보이는 일은 ReplayStage가 한다.
 * 난수를 쓰지 않고 판의 것을 바꾸지 않는다. id()처럼 저장되는 값을 새로 만드는 것도 부르지 않는다.
 */
public final class Replay {

	private Replay() {}

	public static final int TURNS = 100;
	//턴이 흐르지 않는 행동이 이어져도 메모리가 늘지 않게 막는다
	private static final int MAX_FRAMES = 600;
	private static final int MAX_ACTS = 400;

	//고민하거나 창을 열어 둔 시간은 빼고, 연출의 간격은 살린다
	private static final float MAX_GAP = 0.5f;
	private static final float FIRST_GAP = 0.1f;
	private static final float MIN_LENGTH = 0.1f;

	public interface Act {
		void play();
	}

	static class Line implements Act {
		final String text;

		Line( String text ) {
			this.text = text;
		}

		@Override
		public void play() {
			GLog.update.dispatch( text );
		}
	}

	static class Cue {
		final float at;
		final Act act;

		Cue( float at, Act act ) {
			this.at = at;
			this.act = act;
		}
	}

	static class Cast {
		final Char who;
		final Char shot;
		final Buff[] worn;
		final CharSprite.Look look;

		Cast( Char who ) {
			this.who = who;
			worn = who.buffs().toArray( new Buff[0] );
			shot = who.snapshot();
			look = who.sprite == null ? null : who.sprite.look();
		}
	}

	static class Warning {
		final int pos, color;
		final float left;

		Warning( TargetedCell cell ) {
			pos = cell.pos;
			color = cell.color;
			left = cell.time - Actor.now();
		}
	}

	//지울 때까지 남아 있는 표시
	static class Mark {
		final Supplier<Visual> again;

		Mark( Supplier<Visual> again ) {
			this.again = again;
		}
	}

	static class Frame {
		float time;
		float now;
		int depth, branch;
		int floor;
		Level level;
		//영웅이 맨 앞
		final ArrayList<Cast> cast = new ArrayList<>();
		final ArrayList<Warning> warnings = new ArrayList<>();
		final ArrayList<Mark> marks = new ArrayList<>();
		Mob boss;
		boolean bleeding;

		final ArrayList<Cue> cues = new ArrayList<>();
		float length = 0;
		boolean eventful = false;
	}

	static {
		Sample.gate = Replay::sound;
	}

	static final ArrayList<Frame> frames = new ArrayList<>();
	private static final LinkedHashMap<Visual, Mark> marks = new LinkedHashMap<>();

	private static Hero hero;
	private static Level level;
	private static int floor = 0;
	private static float stamp;
	private static boolean over = false;
	private static volatile boolean rolling = false;

	public static synchronized boolean available() {
		return frames.size() > 1;
	}

	public static synchronized void forget() {
		rolling = false;
		over = false;
		frames.clear();
		hero = null;
		level = null;
		standing();
	}

	//영웅의 차례마다 부른다
	public static void shoot() {
		if (hero != Dungeon.hero) {
			forget();
			hero = Dungeon.hero;
		}
		if (over) return;
		try {
			keep( take() );
			rolling = true;
		} catch (RuntimeException e) {
			//기록이 잘못돼도 판은 이어져야 한다
			forget();
			hero = Dungeon.hero;
			over = true;
			VanishedDungeon.reportException( e );
		}
	}

	//살아 있는 판에서 다시 보러 갈 때. 지금 모습까지 담고 적기를 멈춘다. 돌아와 영웅의 차례가 오면 shoot이 이어 적는다
	static void hold() {
		shoot();
		rolling = false;
	}

	public static void finish() {
		if (over || !rolling) return;
		shoot();
		rolling = false;
		over = true;
		level = null;
	}

	//잠금은 여기서 쥐지 않는다. 캐릭터의 잠금을 쥔 스레드가 아래 add에서 기다릴 수 있다
	private static Frame take() {
		Frame f = new Frame();
		if (level != Dungeon.level) {
			level = Dungeon.level;
			floor++;
		}
		Frame last = last();
		f.now = Actor.now();
		f.time = Statistics.duration + f.now;
		f.depth = Dungeon.depth;
		f.branch = Dungeon.branch;
		f.floor = floor;
		f.level = level.snapshot( last != null && last.floor == floor ? last.level : null );
		f.cast.add( new Cast( hero ) );
		for (Mob mob : level.mobs) f.cast.add( new Cast( mob ) );
		synchronized (TargetedCell.cells) {
			for (TargetedCell cell : TargetedCell.cells.valueList()) {
				if (cell.time >= f.now) f.warnings.add( new Warning( cell ) );
			}
		}
		f.marks.addAll( standing() );
		f.boss = BossHealthBar.boss();
		f.bleeding = BossHealthBar.isBleeding();
		return f;
	}

	private static synchronized Frame last() {
		return frames.isEmpty() ? null : frames.get( frames.size() - 1 );
	}

	private static synchronized void keep( Frame f ) {
		Frame last = last();
		if (last != null) {
			//명령을 기다리기 시작할 때와 명령을 받았을 때 두 번 불린다
			if (last.time == f.time && last.floor == f.floor && !last.eventful
					&& last.cast.get( 0 ).shot.pos == f.cast.get( 0 ).shot.pos) {
				frames.remove( frames.size() - 1 );
			} else {
				last.length = Math.max( MIN_LENGTH, last.length + gap( MAX_GAP ) );
			}
		}
		stamp = Game.timeRunning;
		frames.add( f );
		while (frames.size() > 2 && (frames.get( 0 ).time < f.time - TURNS || frames.size() > MAX_FRAMES)) {
			frames.remove( 0 );
		}
	}

	private static float gap( float max ) {
		return GameMath.gate( 0, Game.timeRunning - stamp, max );
	}

	private static synchronized void add( Act act, boolean eventful ) {
		Frame f = last();
		if (!rolling || f == null || f.cues.size() >= MAX_ACTS) return;
		f.length += gap( f.cues.isEmpty() ? FIRST_GAP : MAX_GAP );
		stamp = Game.timeRunning;
		f.cues.add( new Cue( f.length, act ) );
		f.eventful |= eventful;
	}

	// *** 일어난 일 ***

	//조사 창에 뜬 그림처럼 판에 서 있지 않은 그림의 동작은 적지 않는다
	private static Char actor( CharSprite sprite ) {
		return rolling && sprite.ch != null && sprite.ch.sprite == sprite ? sprite.ch : null;
	}

	public static void step( CharSprite sprite, int from, int to, float interval ) {
		Char ch = actor( sprite );
		if (ch != null) add( () -> ReplayStage.step( ch, from, to, interval ), true );
	}

	public static void dash( CharSprite sprite, int from, int to, float duration ) {
		Char ch = actor( sprite );
		if (ch != null) add( () -> ReplayStage.dash( ch, from, to, duration ), true );
	}

	public static void jump( CharSprite sprite, int from, int to, float height, float duration ) {
		Char ch = actor( sprite );
		if (ch != null) add( () -> ReplayStage.jump( ch, from, to, height, duration ), true );
	}

	//밀리거나 끌려가거나 자리를 바꾼 것
	public static void push( CharSprite sprite, int from, int to, float duration ) {
		Char ch = actor( sprite );
		if (ch != null) add( () -> ReplayStage.push( ch, from, to, duration ), true );
	}

	//캐릭터에 붙는 그림. 재생할 때는 대역을 넘겨 다시 띄운다
	public static void on( Char ch, Consumer<Char> show ) {
		if (ch.sprite != null && actor( ch.sprite ) != null) add( () -> ReplayStage.on( ch, show ), true );
	}

	//재생하는 동안에는 적어 둔 소리와 단추 소리만 낸다. 그림을 다시 움직이며 나는 소리까지 내면 두 번 들린다
	private static boolean sound( Object id, float left, float right, float pitch ) {
		if (Assets.Sounds.CLICK.equals( id )) return true;
		if (ReplayStage.active()) return ReplayStage.sounding();
		if (rolling) add( () -> ReplayStage.sound( id, left, right, pitch ), true );
		return true;
	}

	public static void anim( CharSprite sprite, MovieClip.Animation anim ) {
		Char ch = anim == null ? null : actor( sprite );
		if (ch == null) return;
		boolean flipped = sprite.flipHorizontal;
		add( () -> ReplayStage.anim( ch, anim, flipped ), !anim.looped );
	}

	public static void death( CharSprite sprite ) {
		Char ch = actor( sprite );
		if (ch != null) add( () -> ReplayStage.death( ch ), true );
	}

	public static void fall( MobSprite sprite ) {
		Char ch = actor( sprite );
		if (ch != null) add( () -> ReplayStage.fall( ch ), true );
	}

	public static void health( CharSprite sprite ) {
		Char ch = actor( sprite );
		if (ch == null) return;
		int hp = ch.HP;
		add( () -> ReplayStage.health( ch, hp ), true );
	}

	public static void log( String text ) {
		if (rolling) add( new Line( text ), true );
	}

	public static void effect( Act act ) {
		if (rolling) add( act, true );
	}

	//지울 때까지 여러 턴 남는 표시. 도중부터 재생해도 보이게 장면마다 남아 있는 것을 함께 담는다
	public static void mark( Visual shown, Supplier<Visual> again ) {
		if (ReplayStage.active()) return;
		Mark mark = new Mark( again );
		synchronized (marks) {
			marks.put( shown, mark );
		}
		effect( () -> ReplayStage.show( mark ) );
	}

	public static void unmark( Visual shown ) {
		Mark mark;
		synchronized (marks) {
			mark = marks.remove( shown );
		}
		if (mark != null) effect( () -> ReplayStage.hide( mark ) );
	}

	private static ArrayList<Mark> standing() {
		synchronized (marks) {
			marks.keySet().removeIf( shown -> !onScreen( shown ) );
			return new ArrayList<>( marks.values() );
		}
	}

	private static boolean onScreen( Gizmo shown ) {
		while (shown.parent != null) shown = shown.parent;
		return shown == Game.scene();
	}

	//가만히 있을 때도 나는 입자. 이것만으로는 무슨 일이 일어난 것으로 치지 않는다
	public static void spark( Act act ) {
		if (rolling) add( act, false );
	}
}
