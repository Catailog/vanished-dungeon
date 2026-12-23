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

package dev.catailog.vanisheddungeon.levels.features;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Bleeding;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Cripple;
import dev.catailog.vanisheddungeon.actors.hero.GamblerTalents;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.effects.Pushing;
import dev.catailog.vanisheddungeon.effects.Speck;
import dev.catailog.vanisheddungeon.items.potions.elixirs.ElixirOfFeatherFall;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfTeleportation;
import dev.catailog.vanisheddungeon.journal.Notes;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.RegularLevel;
import dev.catailog.vanisheddungeon.levels.rooms.special.WeakFloorRoom;
import dev.catailog.vanisheddungeon.levels.traps.Trap;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.InterlevelScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.MobSprite;
import dev.catailog.vanisheddungeon.utils.GLog;
import dev.catailog.vanisheddungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class Chasm implements Hero.Doom {

	public static boolean jumpConfirmed = false;
	private static int heroPos;
	
	public static void heroJump( final Hero hero ) {
		heroPos = hero.pos;
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				GameScene.show(
						new WndOptions( new Image(Dungeon.level.tilesTex(), 176, 16, 16, 16),
								Messages.get(Chasm.class, "chasm"),
								Messages.get(Chasm.class, "jump"),
								Messages.get(Chasm.class, "yes"),
								Messages.get(Chasm.class, "no") ) {

							private float elapsed = 0f;

							@Override
							public synchronized void update() {
								super.update();
								elapsed += Game.elapsed;
							}

							@Override
							public void hide() {
								if (elapsed > 0.2f){
									super.hide();
								}
							}

							@Override
							protected void onSelect( int index ) {
								if (index == 0 && elapsed > 0.2f) {
									if (Dungeon.hero.pos == heroPos) {
										jumpConfirmed = true;
										hero.resume();
									}
								}
							}
						}
				);
			}
		});
	}
	
	//이 층에 남으면 거짓이다. 이때는 화면이 바뀌지 않으니, 턴을 멈추고 기다리면 안 된다
	public static boolean heroFall( int pos ) {
		
		jumpConfirmed = false;
				
		Sample.INSTANCE.play( Assets.Sounds.FALLING );

		if (Dungeon.hero.isAlive() && Dungeon.bossDescentBlocked()) {
			fallWithinFloor();
			return false;
		}

		Level.beforeTransition();

		if (Dungeon.hero.isAlive()) {
			Dungeon.hero.interrupt();
			InterlevelScene.mode = InterlevelScene.Mode.FALL;
			if (Dungeon.level instanceof RegularLevel &&
						((RegularLevel)Dungeon.level).room( pos ) instanceof WeakFloorRoom){
				InterlevelScene.fallIntoPit = true;
				Notes.remove(Notes.Landmark.DISTANT_WELL);
			} else {
				InterlevelScene.fallIntoPit = false;
			}
			Game.switchScene( InterlevelScene.class );
		} else {
			Dungeon.hero.sprite.visible = false;
		}
		return true;
	}

	//보스층을 만들지 않고 이 층의 다른 칸에 떨어진다. 그래서 보스도 정해지지 않는다
	private static void fallWithinFloor() {
		Hero hero = Dungeon.hero;
		hero.interrupt();
		GLog.i( Dungeon.bossDescentBlockedMessage() + " " + Messages.get( Chasm.class, "fell_elsewhere" ) );

		int cell = Dungeon.level.fallCell( false );
		if (cell == -1) cell = nearestGround( hero.pos );
		if (cell != -1) {
			hero.sprite.interruptMotion();
			hero.move( cell, false );
			hero.sprite.place( cell );
			Dungeon.observe();
			GameScene.updateFog();
		}
		heroLand();
	}

	@Override
	public void onDeath() {
		Dungeon.fail( Chasm.class );
		GLog.n( GLog.HERO | GLog.DUNGEON, Messages.get(Chasm.class, "ondeath") );
	}

	public static void heroLand() {
		
		Hero hero = Dungeon.hero;
		
		ElixirOfFeatherFall.FeatherBuff b = hero.buff(ElixirOfFeatherFall.FeatherBuff.class);
		
		if (b != null){
			hero.sprite.emitter().burst( Speck.factory( Speck.JET ), 20);
			b.processFall();
			return;
		}
		
		PixelScene.shake( 4, 1f );

		Dungeon.level.occupyCell(hero );
		Buff.prolong( hero, Cripple.class, Cripple.DURATION );

		//The lower the hero's HP, the more bleed and the less upfront damage.
		//Hero has a 50% chance to bleed out at 66% HP, and begins to risk instant-death at 25%
		Buff.affect( hero, Bleeding.class).set( Math.round(hero.HT / (6f + (6f*(hero.HP/(float)hero.HT)))), Chasm.class);
		hero.damage( Math.max( hero.HP / 2, Random.NormalIntRange( hero.HP / 2, hero.HT / 4 )), new Chasm() );
	}

	public static boolean fallsIn( Char ch ) {
		return !ch.flying && !(ch.alignment == Char.Alignment.NEUTRAL && Char.hasProp( ch, Char.Property.IMMOVABLE ));
	}

	public static void mobFall( Mob mob ) {
		if (mob.keepsOffChasms()) {
			if (Dungeon.level.pit[mob.pos]) stepAside( mob );
			return;
		}
		if (mob.isAlive() && mob.comesBackFromChasms()) {
			Buff.affect( mob, ComingBack.class );
			return;
		}
		if (mob.isAlive()) {
			GamblerTalents.onMobLeftFloor( mob );
			Buff.prolong(mob, Trap.HazardAssistTracker.class, Trap.HazardAssistTracker.DURATION);
			mob.die( Chasm.class );
		}
		
		if (mob.sprite != null) ((MobSprite)mob.sprite).fall();
	}

	private static void stepAside( Mob mob ) {
		int cell = nearestGround( mob.pos );
		if (cell == -1) return;
		Actor.add( new Pushing( mob, mob.pos, cell ) );
		mob.pos = cell;
		Dungeon.level.occupyCell( mob );
	}

	//낭떠러지를 건너서라도 닿는 가장 가까운 빈 땅. 없으면 -1
	public static int nearestGround( int from ) {
		return nearestGround( from, null );
	}

	private static int nearestGround( int from, Char self ) {
		Level level = Dungeon.level;
		PathFinder.buildDistanceMap( from, BArray.or( level.passable, level.pit, null ) );
		int best = -1;
		for (int i = 0; i < level.length(); i++) {
			Char at = Actor.findChar( i );
			if (level.passable[i] && !level.pit[i] && (at == null || at == self)
					&& PathFinder.distance[i] != Integer.MAX_VALUE
					&& (best == -1 || PathFinder.distance[i] < PathFinder.distance[best])) {
				best = i;
			}
		}
		return best;
	}
	
	//떨어진 몬스터를 다치지 않은 채 처음 자리로 돌려보낸다. 떨어지는 중에 저장해도 불러온 뒤 이어지도록 버프로 둔다
	public static class ComingBack extends Buff {

		private static final float REST = 2f;

		{
			actPriority = VFX_PRIO;
		}

		private boolean started = false;

		@Override
		public boolean act() {
			final Mob mob = (Mob) target;
			if (started || !seen()) {
				comeBack( mob );
				return true;
			}

			started = true;
			mob.sprite.interruptMotion();
			mob.sprite.place( mob.pos );
			((MobSprite) mob.sprite).fallAway( new Callback() {
				@Override
				public void call() {
					comeBack( mob );
					next();
				}
			} );
			Sample.INSTANCE.play( Assets.Sounds.FALLING );
			spend( TICK );

			//함께 떨어지는 것들은 같이 떨어지고, 마지막 것만 기다린다
			for (Actor a : Actor.all()) {
				if (a instanceof ComingBack && a.cooldown() <= 0 && !((ComingBack) a).started && ((ComingBack) a).seen()) {
					return true;
				}
			}
			return false;
		}

		private boolean seen() {
			return Dungeon.level.heroFOV[target.pos] && target.sprite instanceof MobSprite && target.sprite.parent != null;
		}

		private void comeBack( Mob mob ) {
			detach();
			if (!mob.isAlive()) return;
			int cell = nearestGround( mob.homePos(), mob );
			mob.backFromChasm( REST );
			if (cell != -1) ScrollOfTeleportation.appear( mob, cell );
			if (Char.isBoss( mob )) {
				GLog.i( GLog.ITEM | GLog.DUNGEON, Messages.get( Chasm.class, "came_back", mob.name() ) );
			}
		}
	}

	public static class Falling extends Buff {
		
		{
			actPriority = VFX_PRIO;
		}
		
		@Override
		public boolean act() {
			heroLand();
			detach();
			return true;
		}
	}

}
