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

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.blobs.Blob;
import dev.catailog.vanisheddungeon.effects.BlobEmitter;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.levels.features.Chasm;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.EmptyArmorSprite;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.HashSet;

public class EmptyArmor extends Mob {

	private static final int REASSEMBLE_TURNS = 5;

	{
		spriteClass = EmptyArmorSprite.class;

		HP = HT = 22;
		defenseSkill = 8;

		EXP = 5;
		maxLvl = 10;

		loot = Generator.Category.ARMOR;
		lootChance = 0.1667f;

		properties.add(Property.INORGANIC);
	}

	//쓰러져 흩어지는 것은 처치가 아님. 경험치와 전리품은 조각을 걷어찰 때 줌
	private boolean scattering = false;

	//퀘스트가 부른 갑옷. 퀘스트가 끝나면 조각까지 남김없이 사라짐
	private boolean summoned = false;

	public static int summonedCount() {
		int count = Pieces.summonedCount();
		for (Mob mob : Dungeon.level.mobs) {
			if (mob instanceof EmptyArmor && ((EmptyArmor) mob).summoned) count++;
		}
		return count;
	}

	public static void vanishSummoned() {
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
			if (mob instanceof EmptyArmor && ((EmptyArmor) mob).summoned) {
				if (Dungeon.level.heroFOV[mob.pos]) {
					CellEmitter.get( mob.pos ).burst( Speck.factory( Speck.ROCK ), 6 );
				}
				mob.destroy();
				if (mob.sprite != null) mob.sprite.killAndErase();
			}
		}
		Pieces.vanishSummoned();
	}

	private static final String SUMMONED = "summoned";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( SUMMONED, summoned );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		summoned = bundle.getBoolean( SUMMONED );
	}

	@Override
	public float lootChance() {
		return super.lootChance() * (float)Math.pow(1/3f, Dungeon.LimitedDrops.EMPTY_ARMOR_ARM.count);
	}

	@Override
	public Item createLoot() {
		Dungeon.LimitedDrops.EMPTY_ARMOR_ARM.count++;
		return super.createLoot();
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 2, 8 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 11;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 5 );
	}

	public static EmptyArmor rise( int cell, boolean hunting ) {
		return rise( cell, hunting, false );
	}

	public static EmptyArmor rise( int cell, boolean hunting, boolean summoned ) {
		return rise( new EmptyArmor(), cell, hunting, summoned );
	}

	private static EmptyArmor rise( EmptyArmor armor, int cell, boolean hunting, boolean summoned ) {
		armor.pos = cell;
		armor.summoned = summoned;
		if (hunting) {
			armor.state = armor.HUNTING;
			armor.target = Dungeon.hero.pos;
		} else {
			armor.state = armor.WANDERING;
		}
		GameScene.add( armor, 1f );

		if (armor.sprite instanceof EmptyArmorSprite) {
			((EmptyArmorSprite) armor.sprite).reassemble();
		}
		return armor;
	}

	@Override
	public void die( Object cause ) {
		scattering = alignment == Alignment.ENEMY && cause != Chasm.class
				&& !Dungeon.level.solid[pos];
		super.die( cause );
		if (scattering) {
			Pieces.scatter( pos, summoned, spiked() );
		}
	}

	protected boolean spiked() {
		return false;
	}

	protected void onKicked() {
	}

	@Override
	protected void rewardHero() {
		if (!scattering) super.rewardHero();
	}

	@Override
	public void rollToDropLoot() {
		if (!scattering) super.rollToDropLoot();
	}

	//쓰러진 갑옷의 조각. 칸의 값은 다시 일어서기까지 남은 턴 수
	public static class Pieces extends Blob {

		//불러온 층에서는 쓰러지던 스프라이트가 없으므로 조각 그림을 새로 깔아야 함
		private boolean restored = false;

		private final HashSet<Integer> summonedCells = new HashSet<>();
		private final HashSet<Integer> spikedCells = new HashSet<>();

		public static void scatter( int cell, boolean summoned, boolean spiked ) {
			if (cell < 0 || cell >= Dungeon.level.length() || Dungeon.level.solid[cell]) return;
			Blob existing = Dungeon.level.blobs.get( Pieces.class );
			if (existing != null) existing.clear( cell );
			Pieces pieces = Blob.seed( cell, REASSEMBLE_TURNS, Pieces.class );
			pieces.summonedCells.remove( cell );
			if (summoned) pieces.summonedCells.add( cell );
			pieces.spikedCells.remove( cell );
			if (spiked) pieces.spikedCells.add( cell );
			GameScene.add( pieces );
		}

		private EmptyArmor bodyAt( int cell ) {
			return spikedCells.contains( cell ) ? new SpikedArmor() : new EmptyArmor();
		}

		public static int summonedCount() {
			Pieces pieces = (Pieces) Dungeon.level.blobs.get( Pieces.class );
			return pieces == null ? 0 : pieces.summonedCells.size();
		}

		public static void vanishSummoned() {
			Pieces pieces = (Pieces) Dungeon.level.blobs.get( Pieces.class );
			if (pieces == null) return;
			for (int cell : pieces.summonedCells) {
				pieces.clear( cell );
			}
			pieces.summonedCells.clear();
		}

		public static boolean at( int cell ) {
			return Dungeon.level != null && Blob.volumeAt( cell, Pieces.class ) > 0;
		}

		public static int count() {
			Blob pieces = Dungeon.level.blobs.get( Pieces.class );
			if (pieces == null || pieces.volume == 0) return 0;
			int count = 0;
			for (int value : pieces.cur) {
				if (value > 0) count++;
			}
			return count;
		}

		public static void kick( int cell ) {
			Pieces pieces = (Pieces) Dungeon.level.blobs.get( Pieces.class );
			if (pieces == null) return;
			EmptyArmor armor = pieces.bodyAt( cell );
			pieces.clear( cell );
			pieces.summonedCells.remove( cell );
			pieces.spikedCells.remove( cell );

			if (Dungeon.level.heroFOV[cell]) {
				CellEmitter.get( cell ).burst( Speck.factory( Speck.ROCK ), 6 );
				Sample.INSTANCE.play( Assets.Sounds.HIT_CRUSH );
			}
			GLog.i( Messages.get( Pieces.class, "kicked" ) );

			armor.pos = cell;
			armor.onKicked();
			if (!Dungeon.hero.isAlive()) return;

			//이때가 처치이므로, 그 자리에 쓰러진 갑옷이 있는 것처럼 보상함
			armor.rewardHero();
			armor.rollToDropLoot();
		}

		@Override
		public Image tileIcon( int cell ) {
			return (spikedCells.contains( cell ) ? new EmptyArmorSprite.Spiked() : new EmptyArmorSprite()).lieDead();
		}

		@Override
		protected void evolve() {
			int width = Dungeon.level.width();
			for (int i = area.left; i < area.right; i++) {
				for (int j = area.top; j < area.bottom; j++) {
					int cell = i + j * width;
					int left = 0;
					if (cur[cell] > 0) {
						left = cur[cell] - 1;
						if (left == 0) {
							//누가 그 칸에 서 있으면 비킬 때까지 기다림
							if (Actor.findChar( cell ) == null) {
								reassemble( cell );
							} else {
								left = 1;
							}
						}
					}
					off[cell] = left;
					volume += left;
				}
			}
		}

		private void reassemble( int cell ) {
			rise( bodyAt( cell ), cell, Dungeon.level.heroFOV[cell], summonedCells.remove( cell ) );
			spikedCells.remove( cell );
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
					if (cur[cell] > 0) GameScene.addCorpseBody( spikedCells.contains( cell ) ? EmptyArmorSprite.Spiked.class : EmptyArmorSprite.class, cell );
				}
			}
		}

		private static final String SUMMONED_CELLS = "summoned_cells";
		private static final String SPIKED_CELLS = "spiked_cells";

		private static int[] toArray( HashSet<Integer> set ) {
			int[] cells = new int[set.size()];
			int i = 0;
			for (int cell : set) cells[i++] = cell;
			return cells;
		}

		private static void restoreCells( Bundle bundle, String key, HashSet<Integer> set ) {
			set.clear();
			if (bundle.contains( key )) {
				for (int cell : bundle.getIntArray( key )) set.add( cell );
			}
		}

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( SUMMONED_CELLS, toArray( summonedCells ) );
			bundle.put( SPIKED_CELLS, toArray( spikedCells ) );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			restored = true;
			restoreCells( bundle, SUMMONED_CELLS, summonedCells );
			restoreCells( bundle, SPIKED_CELLS, spikedCells );
		}

		@Override
		public String tileDesc() {
			return Messages.get( this, "desc" );
		}

		@Override
		public String tileDesc( int cell ) {
			return spikedCells.contains( cell ) ? Messages.get( this, "spiked_desc" ) : tileDesc();
		}
	}
}
