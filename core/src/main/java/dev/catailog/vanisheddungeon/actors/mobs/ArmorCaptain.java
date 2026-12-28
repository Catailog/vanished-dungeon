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

import dev.catailog.vanisheddungeon.ui.CellTurns;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.effects.BlobEmitter;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.Pushing;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.items.quest.CaptainMedal;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.RegularLevel;
import dev.catailog.vanisheddungeon.levels.features.Chasm;
import dev.catailog.vanisheddungeon.levels.features.Door;
import dev.catailog.vanisheddungeon.levels.rooms.Room;
import dev.catailog.vanisheddungeon.mechanics.Ballistica;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.ArmorCaptainSprite;
import dev.catailog.vanisheddungeon.sprites.EmptyArmorSprite;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.GameMath;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class ArmorCaptain extends Mob {

	private static final int PIECES           = 4;
	private static final int HP_PER_PIECE     = 15;
	private static final int SCATTER_RANGE    = 2;
	//조각을 주변 5x5 범위에 흩으면 옆에서 쓰러뜨린 영웅이 넷을 다 밟는 데 최악 14걸음이 든다.
	//조각은 놓인 다음 턴부터 줄어 영웅은 이 값보다 한 걸음 적게 움직인다. 다시 일어설 때마다 1턴씩 늘어난다
	private static final int REASSEMBLE_TURNS = 16;
	private static final int CHARGE_RANGE     = 5;
	private static final float CHARGE_DAMAGE  = 1.5f;
	private static final int HIT_SCORE_LOSS   = 200;
	private static final int QUEST_SCORE      = 2000;

	{
		spriteClass = ArmorCaptainSprite.class;

		HP = HT = PIECES * HP_PER_PIECE;
		defenseSkill = 12;

		EXP = 10;
		maxLvl = 20;

		state = SLEEPING;

		properties.add( Property.ELITE );
		properties.add( Property.INORGANIC );
	}

	private int chargePos = -1;
	private float chargeCooldown = 0;
	private int revivals = 0;

	@Override
	public boolean keepsOffChasms() {
		return true;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 8, 12 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 15;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 5 );
	}

	@Override
	public void forgetForetold() {
		chargePos = -1;
	}

	@Override
	protected boolean act() {
		if (paralysed > 0 || state != HUNTING) {
			forgetForetold();
		} else if (chargePos != -1) {
			return charge();
		}
		if (paralysed <= 0) chargeCooldown--;
		return super.act();
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return super.canAttack( enemy ) || canCharge( enemy );
	}

	private boolean canCharge( Char enemy ) {
		if (chargeCooldown > 0 || rooted) return false;
		int distance = Dungeon.level.distance( pos, enemy.pos );
		if (distance < 2 || distance > CHARGE_RANGE) return false;
		Ballistica line = new Ballistica( pos, enemy.pos, Ballistica.STOP_SOLID | Ballistica.STOP_TARGET );
		return line.collisionPos == enemy.pos && reach( line, line.dist ) == line.dist;
	}

	//낭떠러지 앞까지만 달린다
	private static int reach( Ballistica line, int upTo ) {
		for (int i = 1; i <= upTo; i++) {
			if (Dungeon.level.pit[line.path.get( i )]) return i - 1;
		}
		return upTo;
	}

	@Override
	protected boolean doAttack( Char enemy ) {
		if (super.canAttack( enemy )) {
			return super.doAttack( enemy );
		}

		Ballistica line = new Ballistica( pos, enemy.pos, Ballistica.STOP_SOLID | Ballistica.STOP_TARGET );
		chargePos = line.collisionPos;
		float delay = GameMath.gate( attackDelay(), (int) Math.ceil( Dungeon.hero.cooldown() ), 3 * attackDelay() );
		for (int cell : line.subPath( 1, line.dist )) {
			GameScene.targetedCell( cell, delay );
		}
		if (Dungeon.level.heroFOV[pos]) {
			GLog.w( Messages.get( this, "charging" ) );
		}
		spend( delay );
		Dungeon.hero.interrupt();
		return true;
	}

	private boolean charge() {
		Ballistica line = new Ballistica( pos, chargePos,
				Ballistica.STOP_SOLID | Ballistica.STOP_TARGET | Ballistica.STOP_CHARS | Ballistica.STOP_UNDERGROUND );
		chargePos = -1;
		chargeCooldown = Random.NormalIntRange( 3, 5 );

		//밀려나 목표 칸에 서 있거나 벽이 바로 앞이면 선이 제자리에서 끝남
		Char victim = line.dist > 0 ? Actor.findChar( line.collisionPos ) : null;
		int last = victim != null ? line.dist - 1 : line.dist;
		int reached = reach( line, last );
		if (reached < last || (rooted && reached > 0)) victim = null;
		int end = line.path.get( reached );

		if (end != pos && !rooted) {
			Actor.add( new Pushing( this, pos, end ) );
			Door.vacate( pos );
			pos = end;
			Dungeon.level.occupyCell( this );
		}

		if (victim != null && victim.alignment != alignment) {
			if (victim == Dungeon.hero) {
				Statistics.questScores[1] -= HIT_SCORE_LOSS;
			}
			attack( victim, CHARGE_DAMAGE, 0, Char.INFINITE_ACCURACY );
		}

		spend( attackDelay() );
		return true;
	}

	@Override
	protected boolean scatters( Object cause ) {
		return alignment == Alignment.ENEMY;
	}

	@Override
	public void die( Object cause ) {
		scattering = scatters( cause );
		super.die( cause );
		if (scattering) {
			ArrayList<Integer> pieces = Pieces.scatter( pos, HT, revivals );
			if (sprite instanceof ArmorCaptainSprite) {
				((ArmorCaptainSprite) sprite).scatterAfterDying( pos, pieces );
			}
		}
	}

	@Override
	protected void onGone() {
		dropLoot( new CaptainMedal(), pos ).sprite.drop();
		Statistics.questScores[1] += QUEST_SCORE;
	}

	private static final String CHARGE_POS      = "charge_pos";
	private static final String CHARGE_COOLDOWN = "charge_cooldown";
	private static final String REVIVALS        = "revivals";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( CHARGE_POS, chargePos );
		bundle.put( CHARGE_COOLDOWN, chargeCooldown );
		bundle.put( REVIVALS, revivals );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		chargePos = bundle.getInt( CHARGE_POS );
		chargeCooldown = bundle.getFloat( CHARGE_COOLDOWN );
		revivals = bundle.getInt( REVIVALS );
	}

	//칸의 값은 다시 일어서기까지 남은 턴 수
	public static class Pieces extends Blob implements CellTurns.Source {

		private boolean restored = false;

		//다시 일어서면 흩어질 때의 최대 체력에 남은 조각의 비율을 곱한다
		private int scattered;
		private int ht;
		private int revivals;

		public static ArrayList<Integer> scatter( int origin, int ht, int revivals ) {
			Level level = Dungeon.level;
			Room room = level instanceof RegularLevel ? ((RegularLevel) level).room( origin ) : null;
			boolean[] walkable = level.passable.clone();
			if (room != null) {
				for (int i = 0; i < walkable.length; i++) {
					walkable[i] = walkable[i] && room.inside( level.cellToPoint( i ) );
				}
			}
			PathFinder.buildDistanceMap( origin, walkable, SCATTER_RANGE );

			ArrayList<Integer> cells = new ArrayList<>();
			for (int i = 0; i < level.length(); i++) {
				if (PathFinder.distance[i] >= 1 && PathFinder.distance[i] <= SCATTER_RANGE
						&& !level.avoid[i] && Actor.findChar( i ) == null) {
					cells.add( i );
				}
			}
			if (cells.isEmpty()) cells.add( origin );

			Random.shuffle( cells );
			ArrayList<Integer> scattered = new ArrayList<>( cells.subList( 0, Math.min( PIECES, cells.size() ) ) );
			Pieces pieces = null;
			for (int cell : scattered) {
				pieces = Blob.seed( cell, REASSEMBLE_TURNS + revivals, Pieces.class );
				GameScene.add( pieces );
			}
			pieces.scattered = scattered.size();
			pieces.ht = ht;
			pieces.revivals = revivals;
			return scattered;
		}

		public static boolean at( int cell ) {
			return Dungeon.level != null && Blob.volumeAt( cell, Pieces.class ) > 0;
		}

		public static boolean present() {
			Blob pieces = Dungeon.level.blobs.get( Pieces.class );
			return pieces != null && pieces.volume > 0;
		}

		public static void kick( int cell ) {
			Blob pieces = Dungeon.level.blobs.get( Pieces.class );
			if (pieces == null) return;
			pieces.clear( cell );

			if (Dungeon.level.heroFOV[cell]) {
				CellEmitter.get( cell ).burst( Speck.factory( Speck.RUBBLE ), 6 );
				Sample.INSTANCE.play( Assets.Sounds.HIT_CRUSH );
			}

			if (present()) {
				GLog.i( Messages.get( Pieces.class, "kicked" ) );
				return;
			}

			GLog.p( Messages.get( Pieces.class, "destroyed" ) );
			ArmorCaptain captain = new ArmorCaptain();
			captain.pos = cell;
			captain.slainByKick();
			captain.goForGood();
		}

		@Override
		public int turnsAt( int cell ) {
			return cur == null ? 0 : cur[cell];
		}

		@Override
		public Lying lyingAt( int cell ) {
			if (cur[cell] <= 0) return null;
			return new Lying() {
				@Override
				public String name() {
					return Messages.get( Pieces.class, "name" );
				}

				@Override
				public String desc() {
					return Messages.get( Pieces.class, "desc" );
				}

				@Override
				public Image look() {
					return new ArmorCaptainSprite().lieDead();
				}

				@Override
				public int turnsLeft() {
					return cur[cell];
				}

				@Override
				public int turnsMax() {
					return REASSEMBLE_TURNS + revivals;
				}
			};
		}

		@Override
		protected void evolve() {
			int width = Dungeon.level.width();
			int expired = 0;
			int freeCell = -1;
			for (int i = area.left; i < area.right; i++) {
				for (int j = area.top; j < area.bottom; j++) {
					int cell = i + j * width;
					int left = 0;
					if (cur[cell] > 0) {
						left = cur[cell] - 1;
						if (left == 0) {
							expired++;
							if (freeCell == -1 && Actor.findChar( cell ) == null) freeCell = cell;
						}
					}
					off[cell] = left;
					volume += left;
				}
			}

			if (expired == 0) return;

			//조각마다 누가 서 있으면 비킬 때까지 기다림
			if (freeCell == -1) {
				for (int i = area.left; i < area.right; i++) {
					for (int j = area.top; j < area.bottom; j++) {
						int cell = i + j * width;
						if (cur[cell] > 0 && off[cell] == 0) {
							off[cell] = 1;
							volume++;
						}
					}
				}
			} else {
				reassemble( freeCell, expired );
			}
		}

		private void reassemble( int cell, int pieces ) {
			if (Dungeon.level.pit[cell]) {
				int ground = Chasm.nearestGround( cell );
				if (ground != -1) cell = ground;
			}
			ArmorCaptain captain = new ArmorCaptain();
			captain.pos = cell;
			//조각이 흩어질 때를 기억하지 않는 옛 세이브는 조각 하나당 체력으로 셈
			captain.HT = captain.HP = scattered > 0
					? Math.max( 1, Math.round( ht * pieces / (float) scattered ) )
					: pieces * HP_PER_PIECE;
			captain.revivals = revivals + 1;
			captain.state = captain.HUNTING;
			captain.target = Dungeon.hero.pos;
			GameScene.add( captain, 1f );

			if (captain.sprite instanceof EmptyArmorSprite) {
				((EmptyArmorSprite) captain.sprite).reassemble();
			}
			if (Dungeon.level.heroFOV[cell]) {
				Sample.INSTANCE.play( Assets.Sounds.HIT_CRUSH, 0.6f, 1.4f );
				GLog.w( Messages.get( Pieces.class, "reassembled" ) );
			}
		}

		@Override
		public void use( BlobEmitter emitter ) {
			super.use( emitter );
			if (restored && cur != null) {
				restored = false;
				for (int cell = 0; cell < cur.length; cell++) {
					if (cur[cell] > 0) GameScene.addCorpseBody( ArmorCaptainSprite.class, cell );
				}
			}
		}

		private static final String SCATTERED   = "scattered";
		private static final String SCATTERED_HT = "scattered_ht";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( SCATTERED, scattered );
			bundle.put( SCATTERED_HT, ht );
			bundle.put( REVIVALS, revivals );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			scattered = bundle.getInt( SCATTERED );
			ht = bundle.getInt( SCATTERED_HT );
			revivals = bundle.getInt( REVIVALS );
			restored = true;
		}
	}
}
