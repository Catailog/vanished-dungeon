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
import dev.catailog.vanisheddungeon.actors.AttackSource;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Invisibility;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Blacksmith;
import dev.catailog.vanisheddungeon.effects.Splash;
import dev.catailog.vanisheddungeon.effects.particles.ShadowParticle;
import dev.catailog.vanisheddungeon.items.quest.Pickaxe;
import dev.catailog.vanisheddungeon.journal.Bestiary;
import dev.catailog.vanisheddungeon.levels.QuartzMiningLevel;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.GeodeGiantSprite;
import dev.catailog.vanisheddungeon.ui.BossHealthBar;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class GeodeGiant extends Mob {

	{
		HP = HT = 300;
		spriteClass = GeodeGiantSprite.class;

		EXP = 20;

		actPriority = MOB_PRIO-1;

		state = PASSIVE;

		alignment = Alignment.NEUTRAL;

		properties.add(Property.IMMOVABLE);
		properties.add(Property.SEMIBOSS);
		properties.add(Property.INORGANIC);
		properties.add(Property.STATIC);
		properties.add( Property.UNAFFECTED );
	}

	private static final int ABILITY_CD = 12;
	public static final int LANTERN_RING = 3;
	private static final int MAX_SHADES = 2;
	private static final int SHADE_RISE_RANGE = 5;
	private static final int SNUFF_RANGE = 8;

	private float abilityCooldown;
	private int hits = 0;

	private ArrayList<Integer> targetedCells = new ArrayList<>();
	private int targetLantern = -1;

	public static class QuartzShard extends AttackSource {
		public QuartzShard( Char attacker ) {
			super( attacker );
		}
	}

	private static QuartzMiningLevel mine(){
		return Dungeon.level instanceof QuartzMiningLevel ? (QuartzMiningLevel) Dungeon.level : null;
	}

	private int lanternsLit(){
		if (mine() == null) return 0;
		int lit = 0;
		for (int dir : PathFinder.NEIGHBOURS4){
			if (mine().lanternLit(pos + LANTERN_RING*dir)) lit++;
		}
		return lit;
	}

	@Override
	protected boolean act() {
		if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()){
			fieldOfView = new boolean[Dungeon.level.length()];
		}
		Dungeon.level.updateFieldOfView( this, fieldOfView );

		throwItems();

		sprite.hideAlert();
		sprite.hideLost();

		enemy = Dungeon.hero;
		enemySeen = enemy.isAlive() && fieldOfView[enemy.pos];

		if (!targetedCells.isEmpty()){
			shatter(targetedCells);
			targetedCells.clear();
		}

		if (hits == 0 || !enemySeen){
			spend(TICK);
			return true;
		}

		if (abilityCooldown <= 0){
			int spreads = prepShards();
			if (spreads > 1){
				callShade();
			}
			if (sprite instanceof GeodeGiantSprite){
				((GeodeGiantSprite) sprite).slam();
			}

			float delay = TICK;
			for (int i : targetedCells){
				GameScene.targetedCell( i, delay );
			}
			abilityCooldown = ABILITY_CD;
			spend(delay);
			Dungeon.hero.interrupt();
		} else {
			abilityCooldown -= 1;
			spend(TICK);
		}
		return true;
	}


	private void callShade(){
		if (mine() == null) return;
		int shades = 0;
		for (Mob m : Dungeon.level.mobs){
			if (m.trueForm() instanceof ShadeMiner && m.isAlive()) shades++;
		}
		if (shades >= MAX_SHADES) return;

		int lantern = mine().nearestLitLantern(pos, Integer.MAX_VALUE);
		int near = lantern != -1 ? lantern : pos;
		ArrayList<Integer> cells = new ArrayList<>();
		for (int i = 0; i < Dungeon.level.length(); i++){
			if (Dungeon.level.passable[i] && !Dungeon.level.solid[i] && !mine().isLit(i)
					&& Actor.findChar(i) == null && Dungeon.level.distance(i, near) <= SHADE_RISE_RANGE){
				cells.add(i);
			}
		}
		if (cells.isEmpty()) return;

		ShadeMiner shade = new ShadeMiner();
		shade.markSummoned();
		shade.pos = Random.element(cells);
		shade.state = shade.HUNTING;
		shade.aggro(Dungeon.hero);
		GameScene.add(shade, TICK);
		Dungeon.level.occupyCell(shade);
		shade.sprite.alpha(0);
		shade.sprite.parent.add(new AlphaTweener(shade.sprite, 1, 0.5f));
		shade.sprite.emitter().burst(ShadowParticle.CURSE, 5);
	}

	private int prepShards(){
		targetedCells.clear();
		targetLantern = mine() != null ? mine().nearestLitLantern(pos, SNUFF_RANGE) : -1;
		targetedCells.add(targetLantern != -1 ? targetLantern : Dungeon.hero.pos);
		int spreads = HP < HT/3f ? 3 : HP < 2*HT/3f ? 2 : 1;
		for (int s = 0; s < spreads; s++){
			ArrayList<Integer> spread = new ArrayList<>();
			for (int i : targetedCells){
				for (int j : PathFinder.NEIGHBOURS4){
					if (!Dungeon.level.solid[i+j] && !targetedCells.contains(i+j) && !spread.contains(i+j)){
						spread.add(i+j);
					}
				}
			}
			targetedCells.addAll(spread);
		}
		return spreads;
	}

	private void shatter( ArrayList<Integer> cells ){
		if (targetLantern != -1 && mine() != null && mine().lanternLit(targetLantern)){
			mine().extinguishLantern(targetLantern);
			GLog.n(GLog.MONSTER | GLog.HERO, Messages.get(this, "snuff"));
		}
		targetLantern = -1;
		for (int i : cells){
			Splash.at(i, 0xFFE8F0, 5);
			Char ch = Actor.findChar(i);
			if (ch != null && ch != this && !ch.flying){
				ch.damage(Random.NormalIntRange(6, 15), new QuartzShard( this ));
				if (ch == Dungeon.hero && !ch.isAlive()){
					GLog.n( GLog.MONSTER | GLog.HERO, Messages.capitalize(Messages.get(Char.class, "kill", name())) );
					Dungeon.fail(this);
				}
			}
		}
		PixelScene.shake( 1, 0.7f );
		Sample.INSTANCE.play( Assets.Sounds.SHATTER );
	}

	@Override
	public void beckon(int cell) {
		//do nothing
	}

	@Override
	public boolean reset() {
		return true;
	}

	@Override
	public void damage(int dmg, Object src) {
		if (hits == 0 && src != null){
			hits++;
			wake();
		}
		if (!(src instanceof Pickaxe)){
			dmg = 0;
		}
		super.damage(dmg, src);
	}

	@Override
	public boolean isInvulnerable(Class effect) {
		return super.isInvulnerable(effect) || effect != Pickaxe.class;
	}

	@Override
	public boolean add( Buff buff ) {
		return false;
	}

	@Override
	public boolean interact(Char c) {
		if (c != Dungeon.hero){
			return true;
		}
		final Pickaxe p = Dungeon.hero.belongings.getItem(Pickaxe.class);
		if (p == null){
			return true;
		}

		Dungeon.hero.sprite.attack(pos, new Callback() {
			@Override
			public void call() {
				if (hits == 0){
					wake();
				}
				hits++;

				if (lanternsLit() > 0) {
					int dmg = p.damageRoll(GeodeGiant.this);
					damage(dmg, p);
					abilityCooldown -= dmg / 10f;
					sprite.bloodBurstA(Dungeon.hero.sprite.center(), dmg);
					sprite.flash();
					BossHealthBar.bleed(HP <= HT / 3);
					Sample.INSTANCE.play(Assets.Sounds.SHATTER, 1f, Random.Float(1.15f, 1.25f));
				} else {
					GLog.w(GLog.MONSTER | GLog.ITEM, Messages.get(GeodeGiant.class, "dark"));
					Sample.INSTANCE.play(Assets.Sounds.MINE, 0.6f);
				}

				if (!isAlive()){
					onShattered();
				}

				Invisibility.dispel(Dungeon.hero);
				Dungeon.hero.spendAndNext(p.delayFactor(GeodeGiant.this));
			}
		});
		return false;
	}

	private void wake(){
		Sample.INSTANCE.play( Assets.Sounds.ROCKS );
		PixelScene.shake( 3, 0.7f );
		GLog.w(Messages.get(GeodeGiant.class, "alert"));
		BossHealthBar.assignBoss(this);
		Dungeon.hero.interrupt();
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				Music.INSTANCE.play(Assets.Music.CAVES_BOSS, true);
			}
		});
		abilityCooldown = 1;

		for (Mob m : Dungeon.level.mobs){
			if (m.trueForm() instanceof ShadeMiner){
				m.aggro(Dungeon.hero);
				m.beckon(pos);
			}
		}
	}

	private void onShattered(){
		Sample.INSTANCE.playDelayed(Assets.Sounds.ROCKS, 0.1f);
		PixelScene.shake( 3, 0.7f );
		Blacksmith.Quest.beatBoss();

		Bestiary.setSeen(GeodeGiant.class);
		Bestiary.countEncounter(GeodeGiant.class);

		Bestiary.skipCountingEncounters = true;
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (m.trueForm() instanceof ShadeMiner){
				m.dieWithHost(null);
			}
		}
		Bestiary.skipCountingEncounters = false;
	}

	@Override
	public float spawningWeight() {
		return 0;
	}

	private static final String HITS = "hits";
	private static final String ABILITY_COOLDOWN = "ability_cooldown";
	private static final String TARGETED_CELLS = "targeted_cells";
	private static final String TARGET_LANTERN = "target_lantern";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(HITS, hits);
		bundle.put(ABILITY_COOLDOWN, abilityCooldown);
		int[] cells = new int[targetedCells.size()];
		for (int i = 0; i < cells.length; i++) cells[i] = targetedCells.get(i);
		bundle.put(TARGETED_CELLS, cells);
		bundle.put(TARGET_LANTERN, targetLantern);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		hits = bundle.getInt(HITS);
		if (hits >= 1){
			BossHealthBar.assignBoss(this);
		}
		abilityCooldown = bundle.getFloat(ABILITY_COOLDOWN);
		targetLantern = bundle.contains(TARGET_LANTERN) ? bundle.getInt(TARGET_LANTERN) : -1;
		targetedCells.clear();
		if (bundle.contains(TARGETED_CELLS)){
			for (int i : bundle.getIntArray(TARGETED_CELLS)) targetedCells.add(i);
		}
	}
}
