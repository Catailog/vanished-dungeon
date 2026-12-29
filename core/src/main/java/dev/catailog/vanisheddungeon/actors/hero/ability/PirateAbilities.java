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

package dev.catailog.vanisheddungeon.actors.hero.ability;

import dev.catailog.vanisheddungeon.effects.HarpoonRope;
import dev.catailog.vanisheddungeon.actors.hero.HarpoonerTalents;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Drag;
import dev.catailog.vanisheddungeon.actors.buffs.HarpoonRopes;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.PirateTalents;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfTeleportation;
import dev.catailog.vanisheddungeon.items.weapon.missiles.HarpoonShot;
import dev.catailog.vanisheddungeon.levels.FightZone;
import dev.catailog.vanisheddungeon.mechanics.Ballistica;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.HeroIcon;
import dev.catailog.vanisheddungeon.tiles.DungeonTileSheet;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

public class PirateAbilities {

	private PirateAbilities() {
	}

	public static void addTo( ArrayList<ClassAbility> list ) {
		list.add( new Aim() );
		list.add( new Pull() );
		list.add( new ReelIn() );
		list.add( new WallRope() );
		HarpoonerAbilities.addTo( list );
		RaiderAbilities.addTo( list );
	}

	public static class Aim extends HarpoonSpell {

		@Override
		public int heroIcon() {
			return HeroIcon.HARPOON_SHOT;
		}

		//쏜 작살이 꽂혀 있는 동안에는 당기기가 됨
		@Override
		public ClassAbility current( Hero hero ) {
			return HarpoonRopes.blocksShooting( hero ) ? new Pull() : this;
		}

		//자기 자신의 대기는 ClassTool.useAbility가 먼저 알린다
		@Override
		public boolean extraCan( Hero hero ) {
			return !HarpoonRopes.blocksShooting( hero );
		}

		@Override
		public boolean aims() {
			return true;
		}

		@Override
		protected boolean flies() {
			return true;
		}

		@Override
		protected Ballistica trajectory( Hero hero, int target ) {
			return HarpoonerTalents.shotPath( hero, target );
		}

		@Override
		public String desc() {
			HarpoonShot shot = new HarpoonShot();
			return Messages.get( this, "desc", shot.min(), shot.max(), HarpoonRopes.TURNS, Math.round( PirateTalents.slipCooldown( Dungeon.hero ) ) ) + PirateTalents.ropeSlowText( Dungeon.hero );
		}

		@Override
		public void use( final Hero hero ) {
			selectCell( hero, picked -> {
				if (picked == null || picked == hero.pos) return;
				int cell = PirateTalents.wallFace( hero, picked );
				if (!seen( hero, cell )) return;
				HarpoonerAbilities.shoot( hero, cell, HarpoonShot.of( 1f, false ), turns -> finish( hero, turns ) );
			} );
		}
	}

	public static class Pull extends HarpoonSpell {

		@Override
		public int heroIcon() {
			return HeroIcon.HARPOON_PULL;
		}

		@Override
		protected boolean needsHarpoon() {
			return false;
		}

		@Override
		public boolean extraCan( Hero hero ) {
			return HarpoonRopes.any( hero );
		}

		@Override
		public String cannotText( Hero hero ) {
			return Messages.get( this, "nothing" );
		}

		@Override
		public void use( Hero hero ) {
			hero.busy();
			hero.sprite.operate( hero.pos );
			Sample.INSTANCE.play( Assets.Sounds.CHAINS, 1f, 1.2f );
			PirateTalents.pullAll( hero, true );
			finish( hero, PirateTalents.pullsFree( hero ) ? 0f : 1f );
		}
	}

	public static class ReelIn extends HarpoonSpell {

		@Override
		public int heroIcon() {
			return HeroIcon.REEL_IN;
		}

		@Override
		public Talent talent() {
			return Talent.REEL_IN;
		}

		@Override
		public boolean gains() {
			return true;
		}

		@Override
		public float cooldown( Hero hero ) {
			return PirateTalents.REEL_COOLDOWN;
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", PirateTalents.reelRange( Dungeon.hero ), Math.round( cooldown( Dungeon.hero ) ) );
		}

		@Override
		protected boolean flies() {
			return true;
		}

		@Override
		protected Ballistica trajectory( Hero hero, int target ) {
			return new Ballistica( hero.pos, target, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID | Ballistica.IGNORE_SOFT_SOLID );
		}

		@Override
		protected int trajectoryReach( Hero hero ) {
			return PirateTalents.reelRange( hero );
		}

		@Override
		public void use( final Hero hero ) {
			selectCell( hero, cell -> {
				if (cell == null || cell == hero.pos || !seen( hero, cell )) return;
				final Heap heap = Dungeon.level.heaps.get( cell );
				if (heap == null || heap.type != Heap.Type.HEAP || heap.peek().fixedInPlace) {
					rejected();
					return;
				}
				if (Dungeon.level.distance( hero.pos, cell ) > PirateTalents.reelRange( hero ) || !HarpoonRopes.taut( hero.pos, cell )) {
					GLog.w( Messages.get( this, "too_far" ) );
					return;
				}
				hero.busy();
				hero.sprite.zap( cell );
				Sample.INSTANCE.play( Assets.Sounds.CHAINS );
				PirateTalents.fling( hero, hero.sprite.center(), PirateTalents.spot( cell ), new HarpoonShot(), () -> {
					final Item item = heap.pickUp();
					item.cursedKnown = true;
					PirateTalents.fling( hero, PirateTalents.spot( cell ), hero.sprite.center(), item, () -> {
						if (item.doPickUp( hero, hero.pos )) {
							Item.gained( Messages.capitalize( Messages.get( hero, "you_now_have", item.name() ) ), false );
							//줍는 데 든 턴은 돌려주고 주문의 한 턴만 쓴다
							hero.spend( -item.pickupDelay() );
						} else {
							Dungeon.level.drop( item, hero.pos ).sprite.drop();
						}
						finish( hero, 1f );
					} );
				} );
			} );
		}
	}

	public static class WallRope extends HarpoonSpell {

		@Override
		public int heroIcon() {
			return HeroIcon.WALL_ROPE;
		}

		@Override
		public Talent talent() {
			return Talent.WALL_ROPE;
		}

		@Override
		public float cooldown( Hero hero ) {
			return PirateTalents.wallRopeCooldown( hero );
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", Math.round( PirateTalents.wallRopeCooldown( Dungeon.hero ) ) );
		}

		@Override
		public boolean extraCan( Hero hero ) {
			return !hero.rooted && (HarpoonRopes.inWall( hero ) != null || super.extraCan( hero ));
		}

		@Override
		public String cannotText( Hero hero ) {
			return hero.rooted ? Messages.get( this, "rooted" ) : super.cannotText( hero );
		}

		@Override
		protected boolean flies() {
			return true;
		}

		//고른 칸이 벽이 아니어도 그 방향으로 처음 닿는 벽까지 날아간다
		@Override
		protected Ballistica trajectory( Hero hero, int target ) {
			return new Ballistica( hero.pos, target, Ballistica.STOP_CHARS | Ballistica.STOP_SOLID );
		}

		@Override
		protected int trajectoryWall( Ballistica path, int target ) {
			int wall = PirateTalents.next( path );
			return wall != -1 && DungeonTileSheet.wallStitcheable( Dungeon.level.map[wall] ) ? wall : -1;
		}

		//그 벽 앞에 내려설 수 없으면 까닭을 적고 거짓
		private boolean lands( Hero hero, int to ) {
			String why = null;
			if (to == hero.pos) {
				why = Messages.get( this, "beside" );
			} else if (!Dungeon.level.passable[to] || Actor.findChar( to ) != null) {
				why = Messages.get( this, "blocked" );
			} else if (FightZone.keepsIn( hero, to )) {
				why = FightZone.leaveText();
			} else if (!ScrollOfTeleportation.canReach( hero, to )) {
				why = Messages.get( ScrollOfTeleportation.class, "cant_reach" );
			}
			if (why != null) GLog.w( why );
			return why == null;
		}

		private void ride( Hero hero, int to, int wall ) {
			final HarpoonRope rope = HarpoonRope.show( hero, null, wall );
			Drag.pull( hero, to, PirateTalents.TILE_TIME * Dungeon.level.distance( hero.pos, to ), rope::kill );
			finish( hero, 1f );
		}

		@Override
		public void use( final Hero hero ) {
			HarpoonRopes.Rope stuck = HarpoonRopes.inWall( hero );
			if (stuck != null) {
				if (!lands( hero, stuck.cell )) return;
				hero.busy();
				HarpoonRopes.of( hero ).take( stuck );
				Sample.INSTANCE.play( Assets.Sounds.CHAINS, 1f, 1.2f );
				ride( hero, stuck.cell, stuck.shown );
				return;
			}
			selectCell( hero, cell -> {
				if (cell == null || cell == hero.pos) return;
				Ballistica line = trajectory( hero, cell );
				final int to = line.collisionPos;
				if (!seen( hero, to )) return;
				final int wall = trajectoryWall( line, cell );
				if (wall == -1) {
					rejected();
					return;
				}
				if (!lands( hero, to )) return;
				hero.busy();
				hero.sprite.zap( wall );
				Sample.INSTANCE.play( Assets.Sounds.ATK_CROSSBOW, 1f, 0.8f );
				PirateTalents.fling( hero, hero.sprite.center(), PirateTalents.spot( wall ), new HarpoonShot(), () -> ride( hero, to, wall ) );
			} );
		}
	}
}
