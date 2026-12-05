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
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.buffs.Cripple;
import dev.catailog.vanisheddungeon.actors.buffs.Doom;
import dev.catailog.vanisheddungeon.actors.buffs.PinCushion;
import dev.catailog.vanisheddungeon.actors.buffs.ShownTurns;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.effects.FloatingText;
import dev.catailog.vanisheddungeon.effects.Splash;
import dev.catailog.vanisheddungeon.journal.Bestiary;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.Terrain;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.CrystalGuardianSprite;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class CrystalGuardian extends Mob implements CellTurns.Source {

	{
		spriteClass = CrystalGuardianSprite.class;

		HP = HT = 100;
		defenseSkill = 14;

		EXP = 10;
		maxLvl = -2;

		SLEEPING = new Sleeping();
		state = SLEEPING;

		properties.add(Property.INORGANIC);
		properties.add(Property.MINIBOSS);
	}

	private static final int RECOVERY_HEAL = 5;

	private boolean recovering = false;

	public boolean recovering(){
		return recovering;
	}

	//일어서기까지 남은 회복 차례. 차례마다 RECOVERY_HEAL씩 차고 가득 차는 차례에 일어선다
	public int recoveryTurns(){
		return recovering ? turnsToRise( HP ) : 0;
	}

	private int turnsToRise( int hp ){
		return (HT - hp + RECOVERY_HEAL - 1) / RECOVERY_HEAL;
	}

	@Override
	public int turnsAt( int cell ){
		return cell == pos ? recoveryTurns() : 0;
	}

	//몬스터 창의 상태 줄에 남은 회복 차례를 보인다. recovering에서 다시 만들어지는 표시라
	//저장하지 않도록 비정적 내부 클래스로 둔다(Bundle이 건너뜀)
	public class Recovery extends Buff {

		@Override
		public int icon() {
			return BuffIndicator.RISING;
		}

		//이롭게 두면 무효화가 되살아나기를 끊으므로 중립으로 두고 숫자 색만 이롭게
		@Override
		public buffType iconTextType() {
			return buffType.POSITIVE;
		}

		@Override
		public float iconFadePercent() {
			return 1f - recoveryTurns() / (float) turnsToRise( 1 );
		}

		@Override
		public String iconTextDisplay() {
			return Integer.toString( recoveryTurns() );
		}

		@Override
		public String name() {
			return ShownTurns.risingName();
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", RECOVERY_HEAL, recoveryTurns() );
		}
	}

	@Override
	protected boolean act() {
		if (recovering){
			if (buff(PinCushion.class) != null){
				buff(PinCushion.class).detach();
			}
			throwItems();
			HP = Math.min(HT, HP+RECOVERY_HEAL);
			if (Dungeon.level.heroFOV[pos]) {
				sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(RECOVERY_HEAL), FloatingText.HEALING);
			}
			if (HP == HT){
				recovering = false;
				Recovery recovery = buff(Recovery.class);
				if (recovery != null) recovery.detach();
				if (sprite instanceof CrystalGuardianSprite) ((CrystalGuardianSprite) sprite).endCrumple();
			}
			spend(TICK);
			return true;
		}
		return super.act();
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 10, 16 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 20;
	}

	@Override
	public int defenseSkill(Char enemy) {
		if (recovering) return 0;
		else            return super.defenseSkill(enemy);
	}

	@Override
	public boolean surprisedBy(Char enemy, boolean attacking) {
		if (recovering) return false;
		else            return super.surprisedBy(enemy, attacking);
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 10);
	}

	@Override
	public boolean reset() {
		return true;
	}

	@Override
	public boolean attack(Char enemy, float dmgMulti, float dmgBonus, float accMulti) {
		//if enemy is hero, and they aren't currently fighting the spire, -100 points
		if (enemy == Dungeon.hero){
			boolean spireNear = false;
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
				if (m instanceof CrystalSpire && m.HP != m.HT && Dungeon.level.distance(pos, m.pos) <= 8){
					spireNear = true;
				}
			}
			if (!spireNear){
				Statistics.questScores[2] -= 100;
			}
		}
		return super.attack(enemy, dmgMulti, dmgBonus, accMulti);
	}

	@Override
	public int defenseProc(Char enemy, int damage) {
		if (recovering){
			//this triggers before blocking, so the dmg as block-bypassing
			sprite.showStatusWithIcon(CharSprite.NEGATIVE, Integer.toString(damage), FloatingText.PHYS_DMG_NO_BLOCK);
			HP = Math.max(1, HP-damage);
			damage = -1;
		}

		return super.defenseProc(enemy, damage);
	}

	@Override
	public boolean isAlive() {
		if (HP <= 0){
			HP = 1;

			for (Buff b : buffs()){
				if (!(b instanceof Doom || b instanceof Cripple || b instanceof Recovery)) {
					b.detach();
				}
			}

			if (!recovering) {
				recovering = true;
				new Recovery().attachTo(this);
				Bestiary.setSeen(getClass());
				Bestiary.countEncounter(getClass());
				if (sprite != null) ((CrystalGuardianSprite) sprite).crumple();
			}
		}
		return super.isAlive();
	}

	@Override
	public boolean isInvulnerable(Class effect) {
		if (recovering){
			//while recovering, immune to chars that aren't the hero or spire
			// this is sort of a hack to prevent allies from attacking downed guardians
			return super.isInvulnerable(effect) || (Char.class.isAssignableFrom(effect) && !Hero.class.isAssignableFrom(effect) && !CrystalSpire.class.isAssignableFrom(effect));
		}
		return super.isInvulnerable(effect);
	}

	public CrystalGuardian(){
		super();
		switch (Random.Int(3)){
			case 0: default:
				spriteClass = CrystalGuardianSprite.Blue.class;
				break;
			case 1:
				spriteClass = CrystalGuardianSprite.Green.class;
				break;
			case 2:
				spriteClass = CrystalGuardianSprite.Red.class;
				break;
		}
	}

	@Override
	public float spawningWeight() {
		return 0;
	}

	@Override
	public float speed() {
		//crystal guardians take up to 4 turns when moving through an enclosed space
		if (!Dungeon.level.openSpace[pos]) {
			return Math.max(0.25f, super.speed() / 4f);
		}
		return super.speed();
	}

	@Override
	public void move(int step, boolean travelling) {
		super.move(step, travelling);
		if (Dungeon.level.map[pos] == Terrain.MINE_CRYSTAL){
			Level.set(pos, Terrain.EMPTY);
			GameScene.updateMap(pos);
			if (Dungeon.level.heroFOV[pos]){
				Splash.at(pos, 0xFFFFFF, 5);
				Sample.INSTANCE.play( Assets.Sounds.SHATTER );
			}
			//breaking a crystal costs an extra move, not affected by enclosed spaces though
			spend(1/super.speed());
		}
	}

	@Override
	public boolean[] modifyPassable(boolean[] passable) {
		//if we are hunting, we can stomp through crystals, but prefer not to
		if (state == HUNTING && target != -1){
			PathFinder.buildDistanceMap(target, passable);

			if (PathFinder.distance[pos] > 2*Dungeon.level.distance(pos, target)) {
				for (int i = 0; i < Dungeon.level.length(); i++) {
					passable[i] = passable[i] || Dungeon.level.map[i] == Terrain.MINE_CRYSTAL;
				}
			}
		}
		return passable;
	}

	@Override
	public void beckon(int cell) {
		if (state == SLEEPING){
			//do nothing
		} else {
			super.beckon(cell);
		}
	}

	protected class Sleeping extends Mob.Sleeping{

		@Override
		protected void awaken(boolean enemyInFOV) {
			if (enemyInFOV){
				//do not wake up if we see an enemy we can't actually reach
				PathFinder.buildDistanceMap(enemy.pos, Dungeon.level.passable);
				if (PathFinder.distance[pos] == Integer.MAX_VALUE){
					return;
				}
			}
			super.awaken(enemyInFOV);
		}
	}

	public static final String SPRITE = "sprite";
	public static final String RECOVERING = "recovering";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(SPRITE, spriteClass);
		bundle.put(RECOVERING, recovering);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		spriteClass = bundle.getClass(SPRITE);
		recovering = bundle.getBoolean(RECOVERING);
		if (recovering) new Recovery().attachTo(this);
	}
}
