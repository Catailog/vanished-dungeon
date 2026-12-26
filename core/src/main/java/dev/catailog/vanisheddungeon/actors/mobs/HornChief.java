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

import dev.catailog.vanisheddungeon.replay.Replay;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Invisibility;
import dev.catailog.vanisheddungeon.actors.buffs.Paralysis;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Blacksmith;
import dev.catailog.vanisheddungeon.effects.Splash;
import dev.catailog.vanisheddungeon.items.quest.Pickaxe;
import dev.catailog.vanisheddungeon.items.wands.WandOfBlastWave;
import dev.catailog.vanisheddungeon.levels.QuartzMiningLevel;
import dev.catailog.vanisheddungeon.mechanics.Ballistica;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.HornChiefSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.tiles.DungeonTilemap;
import dev.catailog.vanisheddungeon.ui.BossHealthBar;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.tweeners.PosTweener;
import com.watabou.noosa.tweeners.Tweener;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;

public class HornChief extends Mob {

	{
		HP = HT = 150;
		spriteClass = HornChiefSprite.class;

		EXP = 20;

		actPriority = MOB_PRIO-1;

		SLEEPING = new Sleeping();
		HUNTING = new Hunting();
		state = SLEEPING;

		viewDistance = 12;

		properties.add(Property.SEMIBOSS);
		properties.add(Property.IMMOVABLE);
		properties.add(Property.INSECT);
	}

	private static final int[] ABILITY_COOLDOWN = {4, 3, 2};
	private static final int[] ROCKFALL_RADIUS = {1, 2, 3};
	private static final int ROLL_REACH = 14;
	private static final int FLING_COOLDOWN = 5;
	private static final int FLING_MIN = 2;
	private static final int FLING_MAX = 3;
	private static final float RIDE_STEP = 0.03f;
	private static final float ROLL_STEP = 0.05f;

	private int hits = 0;
	private int rest = 0;
	private int abilityCooldown = 0;
	private int flingCooldown = 0;
	private ArrayList<ArrayList<Integer>> rollPaths = new ArrayList<>();
	private boolean fleeing = false;
	private boolean inFinalBracket = false;
	private ArrayList<Integer> visited = new ArrayList<>();

	private boolean stunning = false;

	//마비에는 면역이지만 폭탄먼지벌레의 폭발은 듣는다. 불러올 때도 막으면 걸려 있던 것이 사라진다
	@Override
	public boolean isImmune( Class effect ){
		if (effect == Paralysis.class && (stunning || restoringBuffs)) return false;
		return super.isImmune(effect);
	}

	void stun( float turns ){
		stunning = true;
		Buff.prolong(this, Paralysis.class, turns);
		stunning = false;
	}

	private static QuartzMiningLevel mine(){
		return Dungeon.level instanceof QuartzMiningLevel ? (QuartzMiningLevel) Dungeon.level : null;
	}

	private int lost(){
		return 2 - Math.min(2, HP / (HT / 3));
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return false;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 6);
	}

	@Override
	public boolean reset() {
		return true;
	}

	@Override
	public float spawningWeight() {
		return 0;
	}

	@Override
	protected boolean getCloser( int target ) {
		return false;
	}

	@Override
	protected boolean getFurther( int target ) {
		return false;
	}

	@Override
	public boolean isInvulnerable( Class effect ) {
		return super.isInvulnerable(effect) || state == SLEEPING;
	}

	@Override
	public boolean add( Buff buff ) {
		if (state == SLEEPING && !restoringBuffs && !(buff instanceof GnollGeomancer.RockArmor)){
			return false;
		}
		return super.add(buff);
	}

	//조사 창에 새로 그려지는 모습도 실제로 웅크려 있는 동안은 껍질 속 모양이어야 함
	@Override
	public CharSprite sprite() {
		CharSprite sprite = super.sprite();
		if (buff(GnollGeomancer.RockArmor.class) != null && sprite instanceof HornChiefSprite){
			((HornChiefSprite) sprite).showShell();
		}
		return sprite;
	}

	@Override
	public boolean heroShouldInteract() {
		return super.heroShouldInteract() || state == SLEEPING;
	}

	@Override
	public boolean interact( Char c ) {
		if (c != Dungeon.hero || state != SLEEPING) {
			return super.interact(c);
		}
		final Pickaxe p = Dungeon.hero.belongings.getItem(Pickaxe.class);
		if (p == null){
			return true;
		}
		Dungeon.hero.sprite.attack(pos, new Callback() {
			@Override
			public void call() {
				sprite.flash();
				hits++;
				if (hits == 1){
					GLog.w( Messages.get(HornChief.this, "warning") );
				} else if (hits >= 3){
					wake();
				}
				Sample.INSTANCE.play(Assets.Sounds.MINE, 1f, Random.Float(0.85f, 1.15f));
				Invisibility.dispel(Dungeon.hero);
				Dungeon.hero.spendAndNext(p.delayFactor(HornChief.this));
			}
		});
		return false;
	}

	private void wake(){
		GLog.w( Messages.get(this, "alert") );
		Buff.detach(this, GnollGeomancer.RockArmor.class);
		Splash.around(sprite, 0x555555, 30);
		sprite.idle();
		state = HUNTING;
		enemy = Dungeon.hero;
		rest = 1;
		if (mine() != null && !mine().stations().isEmpty()) visited.add(mine().stations().get(0));
		BossHealthBar.assignBoss(this);
		for (Mob m : Dungeon.level.mobs){
			if (m instanceof HornSoldier || m instanceof Bombardier){
				m.aggro(Dungeon.hero);
			}
		}
	}

	@Override
	protected int hpFloor( int dmg, Object src ) {
		int hpBracket = HT / 3;
		int curBracket = Math.min(2, HP / hpBracket);
		return curBracket > 0 ? (curBracket-1)*hpBracket + 1 : NO_HP_FLOOR;
	}

	@Override
	public void damage( int dmg, Object src ) {
		int hpBracket = HT / 3;
		int curBracket = Math.min(2, HP / hpBracket);
		inFinalBracket = curBracket == 0;
		super.damage(dmg, src);
		int newBracket = Math.min(2, HP / hpBracket);
		if (newBracket != curBracket) {
			BossHealthBar.bleed(newBracket <= 0);
			Buff.detach(this, Paralysis.class);
			cancelRoll();
			fleeing = true;
		}
	}

	@Override
	public boolean isAlive() {
		return super.isAlive() || !inFinalBracket;
	}

	@Override
	public void die( Object cause ) {
		super.die(cause);
		Blacksmith.Quest.beatBoss();
		Sample.INSTANCE.playDelayed(Assets.Sounds.ROCKS, 0.1f);
		PixelScene.shake( 3, 0.7f );
	}

	@Override
	protected boolean act() {
		if (paralysed > 0 || state != HUNTING) cancelRoll();
		return super.act();
	}

	private void cancelRoll() {
		if (rollPaths.isEmpty()) return;
		rollPaths.clear();
		if (sprite != null) sprite.idle();
	}

	private class Sleeping extends Mob.Sleeping {
		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			enemySeen = false;
			spend(TICK);
			return true;
		}
	}

	private class Hunting extends Mob.Hunting {
		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			enemySeen = enemyInFOV;
			if (mine() == null){
				spend(TICK);
				return true;
			}
			if (fleeing){
				return flee();
			}
			if (!rollPaths.isEmpty()){
				return roll();
			}
			if (flingCooldown > 0) flingCooldown--;
			if (abilityCooldown > 0) abilityCooldown--;
			if (rest > 0 || enemy == null || !enemy.isAlive()){
				if (rest > 0) rest--;
				spend(TICK);
				return true;
			}
			boolean beside = Dungeon.level.adjacent(pos, enemy.pos);
			if (beside && flingCooldown <= 0 && fling()){
				return true;
			}
			if (enemyInFOV && abilityCooldown <= 0 && (prepRoll() || prepRockfall())){
				abilityCooldown = ABILITY_COOLDOWN[lost()];
				return true;
			}
			spend(TICK);
			return true;
		}
	}

	private boolean prepRoll(){
		if (!mine().isRail(enemy.pos) || !mine().isRail(pos)) return false;
		ArrayList<Integer> way = railRoute(pos, enemy.pos);
		if (way.isEmpty() || way.size() > ROLL_REACH) return false;
		int last = way.get(way.size()-1);
		int dir = last - (way.size() > 1 ? way.get(way.size()-2) : pos);
		while (way.size() < ROLL_REACH && mine().isRail(last + dir) && !Dungeon.level.solid[last + dir]){
			last += dir;
			way.add(last);
		}
		rollPaths.clear();
		rollPaths.add(way);
		ArrayList<Integer> others = mine().railWays(pos);
		others.remove(Integer.valueOf(way.get(0) - pos));
		Random.shuffle(others);
		for (int other : others){
			if (rollPaths.size() > lost()) break;
			ArrayList<Integer> straight = straightRun(pos, other);
			if (!straight.isEmpty()) rollPaths.add(straight);
		}
		for (ArrayList<Integer> path : rollPaths){
			for (int cell : path) GameScene.targetedCell(cell, TICK);
		}
		if (sprite instanceof HornChiefSprite){
			((HornChiefSprite) sprite).charge();
		}
		Dungeon.hero.interrupt();
		spend(TICK);
		return true;
	}

	@Override
	public void updateSpriteState(){
		super.updateSpriteState();
		if (!rollPaths.isEmpty() && sprite instanceof HornChiefSprite){
			((HornChiefSprite) sprite).charge();
		}
	}

	private ArrayList<Integer> straightRun( int from, int dir ){
		ArrayList<Integer> run = new ArrayList<>();
		for (int cell = from + dir; run.size() < ROLL_REACH && mine().isRail(cell) && !Dungeon.level.solid[cell]; cell += dir){
			run.add(cell);
		}
		return run;
	}

	private boolean roll(){
		ArrayList<ArrayList<Integer>> paths = new ArrayList<>(rollPaths);
		rollPaths.clear();
		sprite.idle();
		spend(TICK);

		final HashSet<Char> struckAlready = new HashSet<>();
		final int[] rolling = {0};
		for (ArrayList<Integer> path : paths){
			final ArrayList<Integer> cells = new ArrayList<>();
			Char hit = null;
			int dir = 0;
			int prev = pos;
			for (int cell : path){
				if (Dungeon.level.solid[cell]) break;
				cells.add(cell);
				Char ch = Actor.findChar(cell);
				if (ch != null && ch != this){
					hit = ch;
					dir = cell - prev;
					break;
				}
				prev = cell;
			}
			if (cells.isEmpty()) continue;

			final Char struck = hit;
			final int heading = dir;
			boolean seen = false;
			for (int cell : cells) seen |= Dungeon.level.heroFOV[cell];
			if (!seen || sprite == null || sprite.parent == null){
				strike(struckAlready.add(struck) ? struck : null, heading, cells.get(cells.size()-1));
				continue;
			}
			final ItemSprite boulder = rollingBoulder(pos);
			sprite.parent.add(boulder);
			rolling[0]++;
			final int start = pos;
			Replay.effect(() -> rollAgain(start, cells));
			rollAlong(boulder, cells, 0, new Callback() {
				@Override
				public void call() {
					boulder.killAndErase();
					strike(struckAlready.add(struck) ? struck : null, heading, cells.get(cells.size()-1));
					if (--rolling[0] == 0) next();
				}
			});
		}
		if (rolling[0] == 0) return true;
		Sample.INSTANCE.play(Assets.Sounds.ROCKS);
		return false;
	}

	private static void rollAgain( int from, ArrayList<Integer> cells ){
		ItemSprite boulder = rollingBoulder(from);
		GameScene.effect(boulder);
		rollAlong(boulder, cells, 0, boulder::killAndErase);
	}

	private static ItemSprite rollingBoulder( int cell ){
		ItemSprite boulder = new ItemSprite(ItemSpriteSheet.GEO_BOULDER);
		boulder.point(boulderAt(cell, boulder));
		boulder.origin.set(boulder.width()/2f, boulder.height()/2f);
		boulder.angularSpeed = 720;
		return boulder;
	}

	private static PointF boulderAt( int cell, ItemSprite boulder ){
		PointF c = DungeonTilemap.tileCenterToWorld(cell);
		return new PointF(c.x - boulder.width()/2f, c.y - boulder.height()/2f);
	}

	private static void rollAlong( final ItemSprite boulder, final ArrayList<Integer> cells, final int i, final Callback done ){
		if (i >= cells.size() || boulder.parent == null){
			done.call();
			return;
		}
		PosTweener step = new PosTweener(boulder, boulderAt(cells.get(i), boulder), ROLL_STEP);
		step.listener = new Tweener.Listener() {
			@Override
			public void onComplete( Tweener tweener ) {
				rollAlong(boulder, cells, i + 1, done);
			}
		};
		boulder.parent.add(step);
	}

	private void strike( Char ch, int heading, int end ){
		Splash.at(end, 0x555555, 12);
		Sample.INSTANCE.play(Assets.Sounds.ROCKS);
		PixelScene.shake(1, 0.3f);
		if (ch == null) return;
		Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG);
		ch.damage(Random.NormalIntRange(10, 18), this);
		if (!ch.isAlive()){
			if (ch == Dungeon.hero){
				GLog.n( GLog.MONSTER | GLog.HERO, Messages.capitalize(Messages.get(Char.class, "kill", name())) );
				Dungeon.fail(this);
			}
			return;
		}
		if (!ch.slipped()) WandOfBlastWave.throwChar(ch, new Ballistica(ch.pos, ch.pos + heading, Ballistica.MAGIC_BOLT), 1, false, false, this);
	}

	private boolean prepRockfall(){
		int r = ROCKFALL_RADIUS[lost()];
		int w = Dungeon.level.width();
		int ex = enemy.pos % w, ey = enemy.pos / w;
		ArrayList<Integer> cells = new ArrayList<>();
		for (int y = ey - r; y <= ey + r; y++){
			for (int x = ex - r; x <= ex + r; x++){
				if (x < 0 || y < 0 || x >= w || y >= Dungeon.level.height()) continue;
				int cell = x + y*w;
				if (cell != pos && !Dungeon.level.solid[cell] && !mine().isRail(cell)) cells.add(cell);
			}
		}
		if (!cells.contains(enemy.pos)) return false;
		for (int cell : cells){
			GameScene.targetedCell(cell, TICK);
		}
		Buff.append(this, ChiefRockFall.class, TICK).setRockPositions(cells);
		sprite.attack(enemy.pos, new Callback() {
			@Override
			public void call() {
				sprite.idle();
			}
		});
		Dungeon.hero.interrupt();
		spend(TICK);
		return true;
	}

	public static class ChiefRockFall extends GnollGeomancer.GnollRockFall {
		@Override
		public void affectChar( Char ch ) {
			if (ch instanceof HornChief) return;
			ch.damage(Random.NormalIntRange(6, 12), this);
			if (!ch.isAlive() && ch == Dungeon.hero){
				Dungeon.fail( target );
				GLog.n( GLog.MONSTER | GLog.HERO, Messages.capitalize(Messages.get(Char.class, "kill", target.name())) );
			}
		}
	}

	private boolean fling(){
		final Char ch = enemy;
		if (ch.staysPut() || ch.rooted || ch.flying) return false;
		int w = Dungeon.level.width();
		int dx = ch.pos % w - pos % w, dy = ch.pos / w - pos / w;
		int land = -1;
		int bestScore = Integer.MIN_VALUE;
		for (int y = pos / w - FLING_MAX; y <= pos / w + FLING_MAX; y++){
			for (int x = pos % w - FLING_MAX; x <= pos % w + FLING_MAX; x++){
				if (x < 0 || y < 0 || x >= w || y >= Dungeon.level.height()) continue;
				int cell = x + y*w;
				int d = Dungeon.level.distance(pos, cell);
				if (d < FLING_MIN || d > FLING_MAX || !mine().isRail(cell) || Dungeon.level.solid[cell]
						|| !Dungeon.level.passable[cell] || Actor.findChar(cell) != null) continue;
				int score = 4 * ((x - pos % w) * dx + (y - pos / w) * dy) - Dungeon.level.distance(ch.pos, cell);
				if (score > bestScore){
					bestScore = score;
					land = cell;
				}
			}
		}
		if (land == -1) return false;

		sprite.attack(ch.pos, new Callback() {
			@Override
			public void call() {
				sprite.idle();
			}
		});
		Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG);
		flingCooldown = FLING_COOLDOWN;
		spend(TICK);

		final int from = ch.pos;
		ch.pos = land;
		Dungeon.level.occupyCell(ch);
		if (ch.sprite != null){
			ch.sprite.jump(from, land, new Callback() {
				@Override
				public void call() {
					if (ch == Dungeon.hero) Dungeon.observe();
				}
			});
		}
		if (ch == Dungeon.hero){
			Dungeon.hero.interrupt();
			Dungeon.observe();
			GameScene.updateFog();
			GLog.n( GLog.MONSTER | GLog.HERO, Messages.get(this, "fling") );
		}
		abilityCooldown = 0;
		return true;
	}

	private boolean flee(){
		fleeing = false;
		int[] fromHero = railDistances(Dungeon.hero.pos);
		int bestStation = -1, bestCell = -1;
		boolean bestNew = false;
		for (int station : mine().stations()){
			int cell = freeRailNear(station);
			if (cell == -1 || cell == pos) continue;
			boolean fresh = !visited.contains(station);
			if (bestCell == -1 || (fresh && !bestNew)
					|| (fresh == bestNew && fromHero[cell] > fromHero[bestCell])){
				bestStation = station;
				bestCell = cell;
				bestNew = fresh;
			}
		}
		if (bestCell != -1){
			moveAlong(railRoute(pos, bestCell));
			if (!visited.contains(bestStation)) visited.add(bestStation);
			GLog.w( Messages.get(this, "flee") );
		}
		spend(TICK);
		return true;
	}

	private int freeRailNear( int station ){
		int best = -1;
		for (int cell = 0; cell < Dungeon.level.length(); cell++){
			if (!mine().isRail(cell) || Dungeon.level.solid[cell] || (Actor.findChar(cell) != null && cell != pos)) continue;
			if (best == -1 || Dungeon.level.distance(station, cell) < Dungeon.level.distance(station, best)){
				best = cell;
			}
		}
		return best;
	}

	private int[] railDistances( int from ){
		int[] dist = new int[Dungeon.level.length()];
		Arrays.fill(dist, Integer.MAX_VALUE);
		int start = nearestRail(from);
		if (start == -1) return dist;
		dist[start] = 0;
		ArrayDeque<Integer> open = new ArrayDeque<>();
		open.add(start);
		while (!open.isEmpty()){
			int cell = open.poll();
			for (int dir : mine().railWays(cell)){
				if (dist[cell + dir] == Integer.MAX_VALUE){
					dist[cell + dir] = dist[cell] + 1;
					open.add(cell + dir);
				}
			}
		}
		return dist;
	}

	private int nearestRail( int from ){
		int best = -1;
		for (int cell = 0; cell < Dungeon.level.length(); cell++){
			if (mine().isRail(cell) && (best == -1
					|| Dungeon.level.distance(from, cell) < Dungeon.level.distance(from, best))){
				best = cell;
			}
		}
		return best;
	}

	private ArrayList<Integer> railRoute( int from, int to ){
		int[] dist = railDistances(to);
		ArrayList<Integer> route = new ArrayList<>();
		int cell = from;
		while (cell != to && dist[cell] != Integer.MAX_VALUE){
			int next = cell;
			for (int dir : mine().railWays(cell)){
				if (dist[cell + dir] < dist[next]) next = cell + dir;
			}
			if (next == cell) break;
			route.add(next);
			cell = next;
		}
		return route;
	}

	private void moveAlong( final ArrayList<Integer> cells ){
		if (cells.isEmpty()) return;
		int from = pos;
		pos = cells.get(cells.size()-1);
		Dungeon.level.occupyCell(this);
		if (sprite == null || sprite.parent == null) return;
		sprite.turnTo(cells.size() > 1 ? cells.get(cells.size()-2) : pos, pos);
		slide(from, cells, 0);
	}

	private void slide( int from, final ArrayList<Integer> cells, final int i ){
		if (i >= cells.size() || sprite == null || sprite.parent == null) return;
		Replay.push(sprite, from, cells.get(i), RIDE_STEP);
		PosTweener step = new PosTweener(sprite, sprite.worldToCamera(cells.get(i)), RIDE_STEP);
		step.listener = new Tweener.Listener() {
			@Override
			public void onComplete( Tweener tweener ) {
				slide(cells.get(i), cells, i + 1);
			}
		};
		sprite.parent.add(step);
	}

	@Override
	public String description() {
		if (state == SLEEPING){
			return Messages.get(this, "desc_sleeping");
		}
		return super.description();
	}

	private static final String HITS = "hits";
	private static final String REST = "rest";
	private static final String ABILITY_COOLDOWN_KEY = "ability_cooldown";
	private static final String FLING_COOLDOWN_KEY = "fling_cooldown";
	private static final String ROLL_PATHS = "roll_paths";
	private static final String FLEEING = "fleeing";
	private static final String VISITED = "visited";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(HITS, hits);
		bundle.put(REST, rest);
		bundle.put(ABILITY_COOLDOWN_KEY, abilityCooldown);
		bundle.put(FLING_COOLDOWN_KEY, flingCooldown);
		bundle.put(ROLL_PATHS, rollPaths.size());
		for (int i = 0; i < rollPaths.size(); i++){
			int[] path = new int[rollPaths.get(i).size()];
			for (int j = 0; j < path.length; j++) path[j] = rollPaths.get(i).get(j);
			bundle.put(ROLL_PATHS + i, path);
		}
		bundle.put(FLEEING, fleeing);
		int[] v = new int[visited.size()];
		for (int i = 0; i < v.length; i++) v[i] = visited.get(i);
		bundle.put(VISITED, v);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		hits = bundle.getInt(HITS);
		rest = bundle.getInt(REST);
		abilityCooldown = bundle.getInt(ABILITY_COOLDOWN_KEY);
		flingCooldown = bundle.getInt(FLING_COOLDOWN_KEY);
		rollPaths.clear();
		for (int i = 0; i < bundle.getInt(ROLL_PATHS); i++){
			ArrayList<Integer> path = new ArrayList<>();
			for (int cell : bundle.getIntArray(ROLL_PATHS + i)) path.add(cell);
			rollPaths.add(path);
		}
		fleeing = bundle.getBoolean(FLEEING);
		visited.clear();
		if (bundle.contains(VISITED)){
			for (int v : bundle.getIntArray(VISITED)) visited.add(v);
		}
		//역을 옮긴 뒤 쉬던 옛 세이브는 쉼을 버린다. 깨어날 때의 쉼은 첫 역에만 있다
		if (visited.size() > 1) rest = 0;
		if (hits >= 3){
			BossHealthBar.assignBoss(this);
		}
	}
}
