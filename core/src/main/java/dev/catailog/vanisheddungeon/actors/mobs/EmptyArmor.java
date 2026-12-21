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

import java.util.ArrayList;
import java.util.Collections;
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

	//소음을 낼 때마다 끝없이 나오므로 경험치도 전리품도 주지 않음
	private void setSummoned( boolean summoned ) {
		this.summoned = summoned;
		if (summoned) {
			EXP = 0;
			maxLvl = -2;
		}
	}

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
		setSummoned( bundle.getBoolean( SUMMONED ) );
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
		armor.setSummoned( summoned );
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
			Pieces.scatter( pos, summoned, spiked(), HT );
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

	//쓰러진 갑옷의 조각. 한 칸에 여럿이 쓰러져도 하나로 합쳐지지 않고 저마다 따로 다시 일어선다.
	//칸의 값은 그 칸에서 가장 늦게 일어설 조각까지 남은 턴 수
	public static class Pieces extends Blob implements CellTurns.Source {

		private static class Fallen {
			int cell;
			int left;
			int ht;
			boolean spiked;
			boolean summoned;
		}

		private final ArrayList<Fallen> fallen = new ArrayList<>();

		//불러온 층에서는 쓰러지던 스프라이트가 없으므로 조각 그림을 새로 깔아야 함
		private boolean restored = false;

		public static void scatter( int cell, boolean summoned, boolean spiked, int ht ) {
			if (cell < 0 || cell >= Dungeon.level.length() || Dungeon.level.solid[cell]) return;
			Blob existing = Dungeon.level.blobs.get( Pieces.class );
			if (existing != null) existing.clear( cell );
			Pieces pieces = Blob.seed( cell, REASSEMBLE_TURNS, Pieces.class );
			Fallen f = new Fallen();
			f.cell = cell;
			f.left = REASSEMBLE_TURNS;
			f.ht = ht;
			f.spiked = spiked;
			f.summoned = summoned;
			pieces.fallen.add( f );
			GameScene.add( pieces );
		}

		private static Pieces get() {
			return Dungeon.level == null ? null : (Pieces) Dungeon.level.blobs.get( Pieces.class );
		}

		private void refresh( int cell ) {
			int left = 0;
			for (Fallen f : fallen) {
				if (f.cell == cell) left = Math.max( left, f.left );
			}
			volume += left - cur[cell];
			cur[cell] = left;
		}

		private ArrayList<Fallen> takeAt( int cell ) {
			ArrayList<Fallen> taken = new ArrayList<>();
			for (Fallen f : fallen.toArray( new Fallen[0] )) {
				if (f.cell == cell) {
					fallen.remove( f );
					taken.add( f );
				}
			}
			refresh( cell );
			return taken;
		}

		private static EmptyArmor body( Fallen f ) {
			EmptyArmor armor = f.spiked ? new SpikedArmor() : new EmptyArmor();
			armor.setSummoned( f.summoned );
			return armor;
		}

		public static int summonedCount() {
			Pieces pieces = get();
			if (pieces == null) return 0;
			int count = 0;
			for (Fallen f : pieces.fallen) {
				if (f.summoned) count++;
			}
			return count;
		}

		public static void vanishSummoned() {
			Pieces pieces = get();
			if (pieces == null) return;
			HashSet<Integer> cells = new HashSet<>();
			for (Fallen f : pieces.fallen.toArray( new Fallen[0] )) {
				if (f.summoned) {
					pieces.fallen.remove( f );
					cells.add( f.cell );
				}
			}
			for (int cell : cells) pieces.refresh( cell );
		}

		public static boolean at( int cell ) {
			return Dungeon.level != null && Blob.volumeAt( cell, Pieces.class ) > 0;
		}

		public static int count() {
			Pieces pieces = get();
			return pieces == null ? 0 : pieces.fallen.size();
		}

		public static void kick( int cell ) {
			Pieces pieces = get();
			if (pieces == null) return;
			ArrayList<Fallen> kicked = pieces.takeAt( cell );
			if (kicked.isEmpty()) return;

			if (Dungeon.level.heroFOV[cell]) {
				CellEmitter.get( cell ).burst( Speck.factory( Speck.ROCK ), 6 );
				Sample.INSTANCE.play( Assets.Sounds.HIT_CRUSH );
			}
			GLog.i( Messages.get( Pieces.class, "kicked" ) );

			for (Fallen f : kicked) {
				EmptyArmor armor = body( f );
				armor.pos = cell;
				armor.onKicked();
				if (!Dungeon.hero.isAlive()) return;

				//이때가 처치이므로, 그 자리에 쓰러진 갑옷이 있는 것처럼 보상함
				armor.rewardHero();
				armor.rollToDropLoot();
			}
		}

		@Override
		protected void evolve() {
			//누가 그 칸에 서 있으면 비킬 때까지 기다림. 같은 칸의 다른 조각은 먼저 일어선 갑옷이 비킬 때까지 기다린다
			for (Fallen f : fallen.toArray( new Fallen[0] )) {
				if (f.left > 1) {
					f.left--;
				} else if (Actor.findChar( f.cell ) == null) {
					fallen.remove( f );
					reassemble( f );
				}
			}

			int width = Dungeon.level.width();
			for (int i = area.left; i < area.right; i++) {
				for (int j = area.top; j < area.bottom; j++) {
					off[i + j * width] = 0;
				}
			}
			for (Fallen f : fallen) {
				off[f.cell] = Math.max( off[f.cell], f.left );
			}
			for (int i = area.left; i < area.right; i++) {
				for (int j = area.top; j < area.bottom; j++) {
					volume += off[i + j * width];
				}
			}
		}

		private void reassemble( Fallen f ) {
			EmptyArmor armor = body( f );
			armor.HT = armor.HP = Math.max( 1, f.ht / 2 );
			rise( armor, f.cell, Dungeon.level.heroFOV[f.cell], f.summoned );
			if (Dungeon.level.heroFOV[f.cell]) {
				Sample.INSTANCE.play( Assets.Sounds.HIT_CRUSH, 0.6f, 1.4f );
				GLog.w( Messages.get( Pieces.class, "reassembled" ) );
			}
		}

		@Override
		public void use( BlobEmitter emitter ) {
			super.use( emitter );
			if (restored) {
				restored = false;
				for (Fallen f : fallen) {
					GameScene.addCorpseBody( f.spiked ? EmptyArmorSprite.Spiked.class : EmptyArmorSprite.class, f.cell );
				}
			}
		}

		private static final String CELLS = "fallen_cells";
		private static final String LEFT = "fallen_left";
		private static final String MAX_HP = "fallen_ht";
		private static final String SPIKED = "fallen_spiked";
		private static final String SUMMONED = "fallen_summoned";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			int n = fallen.size();
			int[] cells = new int[n], left = new int[n], ht = new int[n];
			boolean[] spiked = new boolean[n], summoned = new boolean[n];
			for (int i = 0; i < n; i++) {
				Fallen f = fallen.get( i );
				cells[i] = f.cell;
				left[i] = f.left;
				ht[i] = f.ht;
				spiked[i] = f.spiked;
				summoned[i] = f.summoned;
			}
			bundle.put( CELLS, cells );
			bundle.put( LEFT, left );
			bundle.put( MAX_HP, ht );
			bundle.put( SPIKED, spiked );
			bundle.put( SUMMONED, summoned );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			restored = true;
			fallen.clear();
			if (!bundle.contains( CELLS )) return;
			int[] cells = bundle.getIntArray( CELLS );
			int[] left = bundle.getIntArray( LEFT );
			int[] ht = bundle.getIntArray( MAX_HP );
			boolean[] spiked = bundle.getBooleanArray( SPIKED );
			boolean[] summoned = bundle.getBooleanArray( SUMMONED );
			for (int i = 0; i < cells.length; i++) {
				Fallen f = new Fallen();
				f.cell = cells[i];
				f.left = left[i];
				f.ht = ht[i];
				f.spiked = spiked[i];
				f.summoned = summoned[i];
				fallen.add( f );
			}
		}

		@Override
		public int turnsAt( int cell ) {
			int soonest = 0;
			for (Fallen f : fallen) {
				if (f.cell == cell && (soonest == 0 || f.left < soonest)) soonest = f.left;
			}
			return soonest;
		}

		//먼저 일어설 것(left가 작은 것)부터
		@Override
		public ArrayList<Lying> lyingAll( int cell ) {
			ArrayList<Fallen> here = new ArrayList<>();
			for (Fallen f : fallen) {
				if (f.cell == cell) here.add( f );
			}
			Collections.sort( here, ( a, b ) -> Integer.compare( a.left, b.left ) );
			ArrayList<Lying> all = new ArrayList<>();
			for (Fallen f : here) all.add( lying( f ) );
			return all;
		}

		private static Lying lying( Fallen f ) {
			return new Lying() {
				@Override
				public String name() {
					return Messages.get( Pieces.class, f.spiked ? "spiked_name" : "name" );
				}

				@Override
				public String desc() {
					return Messages.get( Pieces.class, f.spiked ? "spiked_desc" : "desc" );
				}

				@Override
				public Image look() {
					return (f.spiked ? new EmptyArmorSprite.Spiked() : new EmptyArmorSprite()).lieDead();
				}

				@Override
				public int turnsLeft() {
					return f.left;
				}

				@Override
				public int turnsMax() {
					return REASSEMBLE_TURNS;
				}
			};
		}
	}
}
