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

package dev.catailog.vanisheddungeon.actors.mobs;

import dev.catailog.vanisheddungeon.Legacy;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.PandoraCasket;
import dev.catailog.vanisheddungeon.items.potions.Potion;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.buffs.AscensionChallenge;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Challenges;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.BossOpening;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.PandoraPlagues;
import dev.catailog.vanisheddungeon.actors.buffs.Warded;
import dev.catailog.vanisheddungeon.actors.buffs.PandoraPlagues.Kind;
import dev.catailog.vanisheddungeon.actors.buffs.PandoraPlagues.Plague;
import dev.catailog.vanisheddungeon.effects.Beam;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.FloatingText;
import dev.catailog.vanisheddungeon.effects.particles.ShadowParticle;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfTeleportation;
import dev.catailog.vanisheddungeon.journal.Document;
import dev.catailog.vanisheddungeon.levels.IasonLevel;
import dev.catailog.vanisheddungeon.levels.PandoraLevel;
import dev.catailog.vanisheddungeon.levels.RegularLevel;
import dev.catailog.vanisheddungeon.levels.rooms.Room;
import dev.catailog.vanisheddungeon.levels.rooms.secret.SecretLaboratoryRoom;
import dev.catailog.vanisheddungeon.levels.rooms.special.LaboratoryRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.DistilleryRoom;
import dev.catailog.vanisheddungeon.levels.rooms.standard.HerbDryingRoom;
import dev.catailog.vanisheddungeon.mechanics.Ballistica;
import dev.catailog.vanisheddungeon.mechanics.ConeAOE;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.PandoraSprite;
import dev.catailog.vanisheddungeon.ui.BossHealthBar;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

public class Pandora extends Mob {

	private static final int HEALTH = 500;
	private static final int STRONG_HEALTH = 750;

	//상자를 하나 열 때마다 이만큼(퍼센트)까지만 깎이고, 닿으면 지쳐 무적이 됨. 마지막 칸에서는 남은 재앙과 희망을 잇달아 엶
	private static final int[] STOPS = { 85, 70, 55, 40, 30 };

	private static final int BREATH_EVERY = 6;
	private static final int BREATH_RANGE = 5;
	private static final float BREATH_DEGREES = 70;
	private final int BEATS = stronger() ? 5 : 4;

	//판도라 둘레를 나눈 살의 수와, 성한 줄 사이의 간격
	private static final int SPOKES = 16;
	private static final int LANE_GAP = 3;
	private static final int RAIN_CLUSTERS = 9;

	private static final int REEL_TURNS = 3;

	private static final int SHADE_HEALTH = 25;

	public static boolean stronger() {
		return Dungeon.isChallenged( Challenges.STRONGER_BOSSES );
	}

	{
		spriteClass = PandoraSprite.class;

		HP = HT = stronger() ? STRONG_HEALTH : HEALTH;
		EXP = 60;
		defenseSkill = 22;
		viewDistance = PandoraLevel.SIZE;

		state = HUNTING;

		properties.add( Property.BOSS );
	}

	private boolean started = false;
	//지쳐 가운데에 주저앉음. 상자를 열어야 일어남
	private boolean fallen = false;
	private boolean posing = false;

	private Volley volley = Volley.RINGS;
	private int beats = 0;
	private int spin = 1;
	private int lane = 0;

	private int breathWait = 3;

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 20, 35 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 38;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 12 );
	}

	@Override
	public int defenseSkill( Char enemy ) {
		return helpless() ? 0 : super.defenseSkill( enemy );
	}

	public boolean casting() {
		return posing;
	}

	public boolean helpless() {
		return fallen || buff( Reeling.class ) != null;
	}

	//지쳐 주저앉아 상자를 열 수 있음
	public boolean fallen() {
		return fallen;
	}

	private PandoraPlagues plagues() {
		return buff( PandoraPlagues.class );
	}

	public static Pandora live() {
		if (Dungeon.level == null) return null;
		for (Mob mob : Dungeon.level.mobs) {
			if (mob instanceof Pandora && mob.isAlive()) return (Pandora) mob;
		}
		return null;
	}

	public static boolean fightActive() {
		return live() != null;
	}

	//영웅이 쓰러졌다가 앙크로 되살아날 때 부른다. 이 판에서는 다시 만나지 않는다
	public static void endFightForGood() {
		Pandora boss = live();
		if (boss == null) return;

		Statistics.pandoraDone = true;
		boss.plagues().clearAll();
		Dungeon.level.mobs.remove( boss );
		Actor.remove( boss );
		Dungeon.level.unseal();
	}

	// *** 시작 ***

	public static final int HARMFUL_KINDS = 3;

	/** 해로운 줄 알면서 물약을 마실 때마다 부른다. 싸움터로 끌려가 그 물약이 퍼지지 않으면 참 */
	public static boolean tempted( Hero hero, Class<? extends Potion> potion ) {
		if (Statistics.pandoraDone || hero.buff( AscensionChallenge.class ) == null || !inLaboratory( hero )) return false;

		Tasting tasting = Buff.affect( hero, Tasting.class );
		if (!tasting.kinds.contains( potion.getSimpleName() )) tasting.kinds.add( potion.getSimpleName() );
		if (tasting.kinds.size() < HARMFUL_KINDS) return false;
		//싸움 중인 층은 떠날 수 없으므로, 그다음에 마실 때로 미룬다
		if (Dungeon.level.locked) return false;

		Statistics.pandoraDone = true;
		Document.unlock( Document.PANDORA_HINTS );
		tasting.detach();
		for (Buff b : hero.buffs()) if (b.cleansable()) b.detach();
		GLog.n( Messages.get( Pandora.class, "tempted" ) );
		PandoraLevel.enter( 1 );
		return true;
	}

	private static boolean inLaboratory( Char ch ) {
		if (!(Dungeon.level instanceof RegularLevel)) return false;
		Room room = ((RegularLevel) Dungeon.level).room( ch.pos );
		if (Dungeon.level instanceof IasonLevel) return room instanceof DistilleryRoom || room instanceof HerbDryingRoom;
		return Dungeon.branch == 0 && (room instanceof LaboratoryRoom || room instanceof SecretLaboratoryRoom);
	}

	//연금술 솥이 있는 방에서 마신 해로운 물약. 방을 나서면 처음부터 다시 센다
	public static class Tasting extends Buff {

		private static final String KINDS = "kinds";

		private final ArrayList<String> kinds = new ArrayList<>();

		@Override
		public boolean act() {
			if (inLaboratory( target )) spend( TICK );
			else detach();
			return true;
		}

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( KINDS, kinds.toArray( new String[0] ) );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			Collections.addAll( kinds, bundle.getStringArray( KINDS ) );
		}
	}

	//opened는 이미 열고 시작할 상자의 수
	public static void place( PandoraLevel level, int opened ) {
		Pandora boss = new Pandora();
		boss.pos = PandoraLevel.BOSS_START;
		level.mobs.add( boss );
		PandoraPlagues plagues = Buff.affect( boss, PandoraPlagues.class );

		ArrayList<Plague> kinds = new ArrayList<>( Arrays.asList( Plague.values() ) );
		kinds.remove( Plague.HOPE );
		Random.shuffle( kinds );
		kinds.add( Plague.HOPE );
		ArrayList<Integer> spots = PandoraLevel.boxSpots();
		Random.shuffle( spots );
		for (Plague kind : kinds) {
			PandoraBox box = PandoraBox.of( kind );
			box.pos = spots.remove( 0 );
			level.mobs.add( box );
			if (plagues.releasedCount() < opened) {
				box.breakOpen();
				plagues.release( kind, box.pos );
			}
		}
		//마지막 칸은 싸울 체력이 없으므로 바로 지친 채로 시작함
		if (opened > 0) boss.HP = STOPS[opened == STOPS.length - 1 ? opened : opened - 1] * boss.HT / 100;
	}

	public static void onFightEntered() {
		Pandora boss = live();
		if (boss == null) return;
		Dungeon.level.seal();
		BossHealthBar.assignBoss( boss );
	}

	// *** 상자 ***

	private int boxesOpened() {
		return plagues() == null ? 0 : plagues().releasedCount();
	}

	//지금 더 깎이지 않는 체력
	private int floor() {
		return boxesOpened() < STOPS.length ? STOPS[boxesOpened()] * HT / 100 : HT;
	}

	//주저앉은 동안 체력이 회복되어도 상자를 열기 전에는 풀리지 않음
	public boolean warded() {
		return fallen || HP <= floor();
	}

	private boolean lastBoxes() {
		return boxesOpened() >= STOPS.length - 1;
	}

	private float lastTies = -1;

	//열 수 있는 상자에서 판도라로 빛줄기를 이음
	private void showTies() {
		if (sprite == null || sprite.parent == null || lastTies == Actor.now()) return;
		lastTies = Actor.now();
		for (PandoraBox box : boxes()) {
			if (mayOpen( box ) && box.sprite != null) sprite.parent.add( new Beam.LightRay( box.sprite.center(), sprite.center() ) );
		}
	}

	private static ArrayList<PandoraBox> boxes() {
		ArrayList<PandoraBox> boxes = new ArrayList<>();
		for (Mob mob : Dungeon.level.mobs) if (mob instanceof PandoraBox) boxes.add( (PandoraBox) mob );
		return boxes;
	}

	private static void redressBoxes() {
		for (PandoraBox box : boxes()) box.redress();
	}

	//가장 가까운 열 수 있는 상자까지의 거리
	public float toNextBox( int cell ) {
		float least = PandoraLevel.SIZE;
		for (PandoraBox box : boxes()) {
			if (mayOpen( box )) least = Math.min( least, Dungeon.level.trueDistance( cell, box.pos ) );
		}
		return least;
	}

	//희망은 재앙이 모두 풀려난 뒤에만 열림
	public boolean mayOpen( PandoraBox box ) {
		return fallen && !box.open() && (box.kind() != Plague.HOPE || boxesOpened() == PandoraPlagues.COUNT);
	}

	public void open( PandoraBox box ) {
		box.breakOpen();
		if (box.kind() == Plague.HOPE) {
			GameScene.flash( 0x80FFFFFF );
			Sample.INSTANCE.play( Assets.Sounds.TELEPORT );
			lose( HP );
			die( Dungeon.hero );
			redressBoxes();
			return;
		}
		plagues().release( box.kind(), box.pos );
		if (boxesOpened() == PandoraPlagues.COUNT) {
			lose( HP - HP / 2 );
			beats = 0;
			redressBoxes();
			GLog.w( Messages.get( this, "hope" ) );
			showTies();
		} else {
			fallen = false;
			Buff.detach( this, Warded.class );
			redressBoxes();
			GLog.w( Messages.get( this, "vulnerable" ) );
			timeToNow();
			spend( REEL_TURNS );
			BossOpening.mark( this, Reeling.class );
			pose( false );
		}
	}

	//닫힌 상자끼리 자리를 뒤섞음. 연 상자는 그 재앙이 깔린 자리에 남음
	private void shuffleBoxes() {
		ArrayList<PandoraBox> shut = boxes();
		shut.removeIf( PandoraBox::open );
		ArrayList<Integer> spots = new ArrayList<>();
		for (PandoraBox box : shut) spots.add( box.pos );
		Random.shuffle( spots );
		for (int i = 0; i < shut.size(); i++) {
			if (shut.get( i ).pos != spots.get( i )) ScrollOfTeleportation.appear( shut.get( i ), spots.get( i ) );
		}
		redressBoxes();
		Dungeon.observe();
		plagues().bodyMoved();
	}

	//무적을 지나쳐 상자만이 깎는 체력
	private void lose( int amount ) {
		HP -= amount;
		if (sprite == null) return;
		sprite.showStatusWithIcon( CharSprite.NEGATIVE, Integer.toString( amount ), FloatingText.PHYS_DMG_NO_BLOCK );
		sprite.flash();
	}

	@Override
	public void move( int step, boolean travelling ) {
		super.move( step, travelling );
		plagues().bodyMoved();
	}

	// *** 피해 ***

	@Override
	public boolean isInvulnerable( Class effect ) {
		return warded() || super.isInvulnerable( effect );
	}

	//보호막 빛과 버프 아이콘이 대신 알려 줌
	@Override
	protected boolean tellsInvulnerable() {
		return false;
	}

	@Override
	protected int hpFloor( int dmg, Object src ) {
		return dmg < HP ? floor() : NO_HP_FLOOR;
	}

	@Override
	public float lockedFloorTimePerHealth( boolean strongerBosses ) {
		return strongerBosses ? 1/3f : 1/2f;
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (warded()) {
			showTies();
			super.damage( dmg, src );
			return;
		}
		super.damage( Math.min( dmg, HP - floor() ), src );
		if (isAlive() && warded()) {
			//굳어 있던 남은 턴을 기다리지 않고 곧바로 주저앉음
			Buff.detach( this, Reeling.class );
			timeToNow();
		}
	}

	// *** 차례 ***

	@Override
	protected Char chooseEnemy() {
		//자기가 푼 어둠에 눈이 가려지지 않음
		if (fieldOfView != null) fieldOfView[Dungeon.hero.pos] = true;
		return super.chooseEnemy();
	}

	private Char prey() {
		return enemy != null && enemy.isAlive() && enemy.alignment != alignment ? enemy : Dungeon.hero;
	}

	private boolean pass() {
		spend( TICK );
		return true;
	}

	@Override
	protected boolean act() {
		state = HUNTING;
		if (!started) {
			started = true;
			Legacy.onHiddenBossMet( Pandora.class );
			yell( Messages.get( this, "notice" ) );
			return pass();
		}
		if (!Dungeon.hero.isAlive()) return super.act();
		if (warded()) {
			if (!fallen) collapse();
			else if (lastBoxes()) return barrage();
			return pass();
		}
		//표시는 이 차례가 끝난 뒤에야 저절로 사라지므로, 그대로 두면 때리고 나서도 주저앉은 모습이 남음
		if (buff( Reeling.class ) != null) {
			Buff.detach( this, Reeling.class );
			pose( false );
		}
		if (paralysed > 0) return super.act();

		if (--breathWait <= 0 && Dungeon.level.distance( pos, prey().pos ) <= BREATH_RANGE) return breathe();
		if (posing) pose( false );
		return super.act();
	}

	//가운데로 물러나 주저앉고 닫힌 상자끼리 자리가 바뀜
	private void collapse() {
		fallen = true;
		posing = false;
		beats = 0;
		Buff.detach( this, Reeling.class );
		Buff.affect( this, Warded.class );
		int seat = seat();
		if (seat != pos) ScrollOfTeleportation.appear( this, seat );
		shuffleBoxes();
		pose( false );
		showTies();
		if (lastBoxes()) yell( Messages.get( this, "last_words" ) );
		else if (boxesOpened() == 0) yell( Messages.get( this, "tired" ) );
		GLog.w( Messages.get( this, lastBoxes() ? "last_boxes" : "invulnerable" ) );
	}

	private int seat() {
		int best = pos;
		for (int cell = 0; cell < Dungeon.level.length(); cell++) {
			if (Dungeon.level.passable[cell] && Actor.findChar( cell ) == null
					&& Dungeon.level.trueDistance( cell, PandoraLevel.CENTRE ) < Dungeon.level.trueDistance( best, PandoraLevel.CENTRE )) best = cell;
		}
		return best;
	}

	private void pose( boolean on ) {
		posing = on;
		if (!(sprite instanceof PandoraSprite)) return;
		if (on) {
			sprite.turnTo( pos, prey().pos );
			((PandoraSprite) sprite).open();
		} else {
			sprite.idle();
		}
	}

	private boolean breathe() {
		breathWait = BREATH_EVERY;
		pose( true );
		plagues().mark( Kind.BREATH, breath( pos, prey().pos ) );
		return pass();
	}

	//영웅이 가까울 때만 뿜지만, 뿜으면 벽까지 닿음
	public static ArrayList<Integer> breath( int from, int to ) {
		Ballistica core = new Ballistica( from, to, Ballistica.WONT_STOP );
		return new ArrayList<>( new ConeAOE( core, BREATH_RANGE, BREATH_DEGREES, Ballistica.STOP_SOLID ).cells );
	}

	private static ArrayList<Integer> cross( int centre ) {
		int w = Dungeon.level.width();
		return new ArrayList<>( Arrays.asList( centre, centre - w - 1, centre - w + 1, centre + w - 1, centre + w + 1 ) );
	}

	private enum Volley { RINGS, SPOKES, LANES, RAIN }

	//남은 두 상자의 힘이 모양을 바꿔 가며 턴마다 터뜨림. 모양이 바뀌는 한 턴은 풀려난 불과 번개가 겨누게 비움
	private boolean barrage() {
		if (beats == 0) {
			Volley last = volley;
			while (volley == last) volley = Random.element( Volley.values() );
			beats = BEATS;
			spin = Random.Int( 2 ) == 0 ? 1 : -1;
			lane = Random.Int( LANE_GAP * 2 );
			return pass();
		}
		beats--;
		switch (volley) {
			case RINGS:  plagues().mark( Kind.SWIRL, rings( pos, beats % 2 ) );                       break;
			case SPOKES: plagues().mark( Kind.SWIRL, spokes( pos, beats * spin ) );                   break;
			case LANES:  plagues().mark( Kind.RUIN, lanes( lane % 2 == 0, lane / 2 + beats * spin ) ); break;
			case RAIN:   plagues().mark( Kind.SWIRL, rain( Dungeon.hero.pos ) );                      break;
		}
		return pass();
	}

	//판도라에게서 홀수 칸과 짝수 칸 떨어진 고리가 번갈아 터짐
	public static ArrayList<Integer> rings( int centre, int parity ) {
		ArrayList<Integer> cells = new ArrayList<>();
		for (int cell = 0; cell < Dungeon.level.length(); cell++) {
			if (cell != centre && Dungeon.level.distance( cell, centre ) % 2 == parity) cells.add( cell );
		}
		return cells;
	}

	//판도라에게서 뻗은 살이 반 칸씩 돎
	public static ArrayList<Integer> spokes( int centre, int turn ) {
		int w = Dungeon.level.width();
		ArrayList<Integer> cells = new ArrayList<>();
		for (int cell = 0; cell < Dungeon.level.length(); cell++) {
			double angle = Math.atan2( cell / w - centre / w, cell % w - centre % w ) / (2 * Math.PI) * SPOKES;
			if (cell != centre && Math.floorMod( (int) Math.floor( angle + turn * 0.5 ), 2 ) == 0) cells.add( cell );
		}
		return cells;
	}

	//성한 줄이 한 턴에 한 줄씩 옆으로 옮겨 감
	public static ArrayList<Integer> lanes( boolean rows, int shift ) {
		int w = Dungeon.level.width();
		ArrayList<Integer> cells = new ArrayList<>();
		for (int cell = 0; cell < Dungeon.level.length(); cell++) {
			if (Math.floorMod( (rows ? cell / w : cell % w) + shift, LANE_GAP ) != 0) cells.add( cell );
		}
		return cells;
	}

	private static ArrayList<Integer> rain( int hero ) {
		ArrayList<Integer> cells = cross( hero );
		for (int i = 0; i < RAIN_CLUSTERS; i++) cells.addAll( cross( Dungeon.level.randomRespawnCell( null ) ) );
		return cells;
	}

	public void raiseShade( int home, int most ) {
		int alive = 0;
		for (Mob mob : Dungeon.level.mobs) if (mob instanceof Shade && mob.isAlive()) alive++;
		if (alive >= most) return;

		ArrayList<Integer> free = new ArrayList<>();
		for (int n : PathFinder.NEIGHBOURS8) {
			if (Dungeon.level.passable[home + n] && Actor.findChar( home + n ) == null) free.add( home + n );
		}
		if (free.isEmpty()) return;
		Shade shade = new Shade();
		shade.adjustStats( 0 );
		shade.pos = Random.element( free );
		shade.state = shade.HUNTING;
		GameScene.add( shade, TICK );
		plagues().bodyMoved();
		if (Dungeon.level.heroFOV[shade.pos]) CellEmitter.get( shade.pos ).burst( ShadowParticle.CURSE, 6 );
		Sample.INSTANCE.play( Assets.Sounds.CURSED );
	}

	private void leaveCasket() {
		//가운데에는 돌아가는 계단이 놓인다
		Heap heap = dropLoot( new PandoraCasket(), pos != PandoraLevel.CENTRE ? pos : pos + Dungeon.level.width() );
		if (heap.sprite != null) heap.sprite.drop();
	}

	@Override
	public void die( Object cause ) {
		plagues().clearAll();
		GameScene.bossSlain();
		super.die( cause );
		Legacy.onHiddenBossSlain( Pandora.class );
		leaveCasket();
		freeTheFloor();
		yell( Messages.get( this, "defeated" ) );

		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				Music.INSTANCE.end();
			}
		} );
	}

	private void freeTheFloor() {
		Dungeon.level.unseal();
		((PandoraLevel) Dungeon.level).openExit();
	}

	private static final String STARTED = "started";
	private static final String FALLEN = "fallen";
	private static final String VOLLEY = "volley";
	private static final String SKILLS = "skills";
	private static final String POSING = "posing";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( STARTED, started );
		bundle.put( FALLEN, fallen );
		bundle.put( SKILLS, new int[]{ breathWait, beats, spin, lane } );
		bundle.put( VOLLEY, volley );
		bundle.put( POSING, posing );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		started = bundle.getBoolean( STARTED );
		fallen = bundle.getBoolean( FALLEN );
		int[] skills = bundle.getIntArray( SKILLS );
		breathWait = skills[0];
		beats = skills[1];
		spin = skills[2];
		lane = skills[3];
		volley = bundle.getEnum( VOLLEY, Volley.class );
		posing = bundle.getBoolean( POSING );
		BossHealthBar.assignBoss( this );
	}

	public static class Reeling extends BossOpening {
		@Override
		public int icon() {
			return BuffIndicator.STUNNED;
		}

		@Override
		public String name() {
			return Messages.get( DemonGladiator.Stunned.class, "name" );
		}

		@Override
		public String desc() {
			return Messages.get( Pandora.class, "desc" );
		}
	}

	//망령의 상자에서 나오는 망령
	public static class Shade extends Wraith {
		{
			HP = HT = SHADE_HEALTH;
		}

		@Override
		public void adjustStats( int level ) {
			super.adjustStats( level );
			defenseSkill = 12;
		}

		@Override
		public void move( int step, boolean travelling ) {
			super.move( step, travelling );
			Pandora boss = live();
			if (boss != null) boss.plagues().bodyMoved();
		}

		@Override
		public int damageRoll() {
			return Random.NormalIntRange( 8, 14 );
		}

		@Override
		public int attackSkill( Char target ) {
			return 30;
		}

		@Override
		protected Char chooseEnemy() {
			if (fieldOfView != null) fieldOfView[Dungeon.hero.pos] = true;
			return super.chooseEnemy();
		}
	}
}
