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

package dev.catailog.vanisheddungeon.items.wands;

import dev.catailog.vanisheddungeon.effects.EffectLook;
import dev.catailog.vanisheddungeon.effects.Effects;
import dev.catailog.vanisheddungeon.replay.Replay;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.AttackSource;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Paralysis;
import dev.catailog.vanisheddungeon.effects.MagicMissile;
import dev.catailog.vanisheddungeon.effects.Pushing;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.levels.features.Door;
import dev.catailog.vanisheddungeon.levels.traps.TenguDartTrap;
import dev.catailog.vanisheddungeon.mechanics.Ballistica;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class WandOfBlastWave extends DamageWand {

	{
		image = ItemSpriteSheet.WAND_BLAST_WAVE;

		collisionProperties = Ballistica.PROJECTILE;
	}

	public int min(int lvl){
		return 1+lvl;
	}

	public int max(int lvl){
		return 3+3*lvl;
	}

	@Override
	public void onZap(Ballistica bolt) {
		Sample.INSTANCE.play( Assets.Sounds.BLAST );
		BlastWave.blast(bolt.collisionPos);

		//presses all tiles in the AOE first, with the exception of tengu dart traps
		for (int i : PathFinder.NEIGHBOURS9){
			if (!(Dungeon.level.traps.get(bolt.collisionPos+i) instanceof TenguDartTrap)) {
				Dungeon.level.pressCell(bolt.collisionPos + i);
			}
		}

		//throws other chars around the center.
		for (int i  : PathFinder.NEIGHBOURS8){
			Char ch = Actor.findChar(bolt.collisionPos + i);

			if (ch != null){
				if (ch.alignment != Char.Alignment.ALLY) ch.damage(damageRoll(), this);

				//do not push chars that are dieing over a pit, or that move due to the damage
				if ((ch.isAlive() || ch.flying || !Dungeon.level.pit[ch.pos])
						&& ch.pos == bolt.collisionPos + i) {
					Ballistica trajectory = new Ballistica(ch.pos, ch.pos + i, Ballistica.MAGIC_BOLT);
					int strength = Math.round(1.5f + buffedLvl() / 2f);
					throwChar(ch, trajectory, strength, false, true, this);
				}

			}
		}

		//throws the char at the center of the blast
		Char ch = Actor.findChar(bolt.collisionPos);
		if (ch != null){
			ch.damage(damageRoll(), this);

			//do not push chars that are dieing over a pit, or that move due to the damage
			if ((ch.isAlive() || ch.flying || !Dungeon.level.pit[ch.pos])
					&& bolt.path.size() > bolt.dist+1 && ch.pos == bolt.collisionPos) {
				Ballistica trajectory = new Ballistica(ch.pos, bolt.path.get(bolt.dist + 1), Ballistica.MAGIC_BOLT);
				int strength = buffedLvl() + 3;
				throwChar(ch, trajectory, strength, false, true, this);
			}
		}
		
	}

	//벽, 장애물, 다른 캐릭터에 부딪혀 멈춘 뒤에 벌어지는 일. moved는 부딪히기 전까지 밀린 칸 수
	public interface Slam {
		void hit( Char ch, int moved );
	}

	public static void throwChar(final Char ch, Ballistica aimed, int power,
	                             boolean closeDoors, boolean collideDmg, Object cause){
		throwChar(ch, aimed, power, closeDoors, collideDmg ? hurtingSlam(cause) : null, cause);
	}

	private static Slam hurtingSlam( Object cause ){
		return new Slam() {
			@Override
			public void hit( Char ch, int moved ) {
				ch.damage(Random.NormalIntRange(moved, 2*moved), new Knockback(Char.attackerOf(cause)));
				if (ch.isActive()) {
					Paralysis.prolong(ch, Paralysis.class, 1 + moved/2f);
				} else if (ch == Dungeon.hero){
					GLog.n(GLog.ITEM | GLog.HERO, Messages.get(WandOfBlastWave.class, "knockback_ondeath"));
					Dungeon.fail(cause);
				}
			}
		};
	}

	//부딪히면 다치고 마비됨
	public static void throwAway( Char source, Char ch, int power ){
		throwAway(source, ch, power, hurtingSlam(source));
	}

	//source에서 똑바로 멀어지는 쪽으로 밀침
	public static void throwAway( Char source, Char ch, int power, Slam slam ){
		Ballistica away = new Ballistica(source.pos, ch.pos, Ballistica.WONT_STOP);
		int at = away.path.indexOf(ch.pos);
		if (at < 0 || at + 1 >= away.path.size()) return;
		throwChar(ch, new Ballistica(ch.pos, away.path.get(at + 1), Ballistica.MAGIC_BOLT), power, false, slam, source);
	}

	private static void throwChar(final Char ch, Ballistica aimed, int power,
	                              boolean closeDoors, Slam slam, Object cause){
		if (!ch.isAlive()) return;

		final Ballistica trajectory = aimed.forThrownChar();
		if (Char.isBoss(ch)) {
			power = (power+1)/2;
		}

		int dist = Math.min(trajectory.dist, power);

		boolean collided = dist == trajectory.dist;

		if (dist <= 0
				|| ch.rooted
				|| ch.staysPut()) return;

		//large characters cannot be moved into non-open space
		if (Char.hasProp(ch, Char.Property.LARGE)) {
			for (int i = 1; i <= dist; i++) {
				if (!Dungeon.level.openSpace[trajectory.path.get(i)]){
					dist = i-1;
					collided = true;
					break;
				}
			}
		}

		if (ch.keepsOffChasms()) {
			for (int i = 1; i <= dist; i++) {
				if (Dungeon.level.pit[trajectory.path.get(i)]){
					dist = i-1;
					collided = true;
					break;
				}
			}
		}

		if (Actor.findChar(trajectory.path.get(dist)) != null){
			dist--;
			collided = true;
		}

		if (dist < 0) return;

		final int newPos = trajectory.path.get(dist);

		if (newPos == ch.pos) return;

		final int finalDist = dist;
		final boolean finalCollided = collided && slam != null;
		final int initialpos = ch.pos;

		Actor.add(new Pushing(ch, ch.pos, newPos, new Callback() {
			public void call() {
				if (!ch.isAlive() || initialpos != ch.pos || Actor.findChar(newPos) != null) {
					//something caused movement or added chars before pushing resolved, cancel to be safe.
					ch.sprite.place(ch.pos);
					return;
				}
				int oldPos = ch.pos;
				ch.pos = newPos;
				if (finalCollided && ch.isActive()) {
					slam.hit(ch, finalDist);
				}
				if (closeDoors && Dungeon.level.map[oldPos] == Terrain.OPEN_DOOR){
					Door.leave(oldPos);
				}
				Dungeon.level.occupyCell(ch);
				if (ch == Dungeon.hero){
					Dungeon.observe();
					GameScene.updateFog();
				} else if (Dungeon.level.heroFOV[initialpos] != Dungeon.level.heroFOV[newPos]){
					Dungeon.observe();
				}
			}
		}) {
			//밀치는 공격은 밀기를 먼저 걸고 피해를 준다. 그 피해로 죽었으면 전리품과 시체가 남는 제자리에서 쓰러진다
			@Override
			protected boolean act() {
				if (ch.isAlive()) return super.act();
				Actor.remove(this);
				return true;
			}
		});
	}

	public static class Knockback extends AttackSource {
		private Knockback( Object cause ) {
			super( cause instanceof Char ? (Char) cause : null );
		}
	}

	@Override
	public String upgradeStat2(int level) {
		return Integer.toString(3 + level);
	}

	@Override
	public void fx(Ballistica bolt, Callback callback) {
		MagicMissile.boltFromChar( curUser.sprite.parent,
				MagicMissile.FORCE,
				curUser.sprite,
				bolt.collisionPos,
				callback);
		Sample.INSTANCE.play(Assets.Sounds.ZAP);
	}

	public static class BlastWave extends Image {

		private static final float TIME_TO_FADE = 0.35f;
		private static final int CELL = 48, FRAMES = 8;
		//그림에서 고리가 가장 넓을 때의 타일 수
		private static final float DRAWN = 3;

		private static final float OLD_TIME_TO_FADE = 0.2f;

		private final boolean old;
		private float time, widest;

		public BlastWave(){
			super();
			old = EffectLook.classic();
			if (old) {
				copy(Effects.get(Effects.Type.RIPPLE));
				origin.set(width / 2, height / 2);
				return;
			}
			texture(Assets.Effects.SHOCK_WAVE);
			show(0);
			origin.set(CELL / 2f);
		}

		private void show(int frame) {
			frame(frame * CELL, 0, CELL, CELL);
		}

		public void reset(int pos, float size) {
			revive();

			x = (pos % Dungeon.level.width()) * DungeonTilemap.SIZE + (DungeonTilemap.SIZE - width) / 2;
			y = (pos / Dungeon.level.width()) * DungeonTilemap.SIZE + (DungeonTilemap.SIZE - height) / 2;

			resetColor();
			if (old) {
				widest = size;
				scale.set(0);
				time = OLD_TIME_TO_FADE;
				return;
			}
			show(0);
			scale.set(size / DRAWN);

			time = TIME_TO_FADE;
		}

		@Override
		public void update() {
			super.update();

			if ((time -= Game.elapsed) <= 0) {
				kill();
			} else if (old) {
				float p = time / OLD_TIME_TO_FADE;
				alpha(p);
				scale.y = scale.x = (1-p)*widest;
			} else {
				float p = time / TIME_TO_FADE;
				alpha(Math.min(1, 2*p) * 0.85f);
				show(Math.min(FRAMES - 1, (int) ((1-p) * FRAMES)));
			}
		}

		public static void blast(int pos) {
			blast(pos, 3);
		}

		public static void blast(int pos, float radius) {
			blast(pos, radius, -1);
		}

		public static void blast(int pos, float radius, int hardLight){
			Replay.effect( () -> blast( pos, radius, hardLight ) );
			Group parent = Dungeon.hero.sprite.parent;
			BlastWave b = (BlastWave) parent.recycle(BlastWave.class);
			parent.bringToFront(b);
			b.reset(pos, radius);
			if (hardLight != -1){
				b.hardlight(hardLight);
			}
		}

	}
}
