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

package dev.catailog.vanisheddungeon.actors.buffs;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.PirateTalents;
import dev.catailog.vanisheddungeon.effects.HarpoonRope;
import dev.catailog.vanisheddungeon.mechanics.Ballistica;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.replay.ReplayStage;
import dev.catailog.vanisheddungeon.tiles.DungeonTileSheet;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.concurrent.CopyOnWriteArrayList;

//영웅과 줄로 이어진 채 꽂혀 있는 작살들
public class HarpoonRopes extends Buff {

	public static final int TURNS = 3;

	public static class Rope implements Bundlable {

		//꽂힌 적의 id. 벽이나 바닥에 꽂혔으면 0
		public int target = 0;
		//줄이 닿는 칸. 벽에 꽂혔으면 벽 앞 칸이다
		public int cell;
		//그림이 꽂혀 보이는 칸. 벽일 수 있다
		public int shown;
		public int left;
		//뽑을 때 작살 피해에 곱하는 비율
		public float power = 1f;
		//두 번째 작살로 쏜 것. 꽂혀 있어도 다른 작살을 막지 않는다
		public boolean second = false;

		private HarpoonRope fx;

		public Char ch() {
			Actor a = target == 0 ? null : Actor.findById( target );
			return a instanceof Char ? (Char) a : null;
		}

		public int at() {
			Char ch = ch();
			return ch == null ? cell : ch.pos;
		}

		private void hide() {
			if (fx != null) fx.kill();
			fx = null;
		}

		private static final String TARGET = "target";
		private static final String CELL = "cell";
		private static final String SHOWN = "shown";
		private static final String LEFT = "left";
		private static final String POWER = "power";
		private static final String SECOND = "second";

		@Override
		public void storeInBundle( Bundle bundle ) {
			bundle.put( TARGET, target );
			bundle.put( CELL, cell );
			bundle.put( SHOWN, shown );
			bundle.put( LEFT, left );
			bundle.put( POWER, power );
			bundle.put( SECOND, second );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			target = bundle.getInt( TARGET );
			cell = bundle.getInt( CELL );
			shown = bundle.getInt( SHOWN );
			left = bundle.getInt( LEFT );
			power = bundle.getFloat( POWER );
			second = bundle.getBoolean( SECOND );
		}
	}

	//빠른 주문 단추가 화면 스레드에서 프레임마다 훑는 동안 턴 스레드가 넣고 뺀다
	private final CopyOnWriteArrayList<Rope> ropes = new CopyOnWriteArrayList<>();
	private int depth = Dungeon.depth;
	private int branch = Dungeon.branch;

	public static HarpoonRopes of( Char hero ) {
		return hero == null ? null : hero.buff( HarpoonRopes.class );
	}

	public static boolean any( Char hero ) {
		HarpoonRopes ropes = of( hero );
		return ropes != null && !ropes.ropes.isEmpty();
	}

	//다시 쏘려면 먼저 당겨야 하는 작살이 있는지
	public static boolean blocksShooting( Char hero ) {
		HarpoonRopes ropes = of( hero );
		if (ropes == null) return false;
		for (Rope rope : ropes.ropes) {
			if (!rope.second) return true;
		}
		return false;
	}

	//작살이 꽂혀 있는 살아 있는 적. 없으면 null
	public static Char stuckFoe( Char hero ) {
		HarpoonRopes ropes = of( hero );
		if (ropes == null) return null;
		for (Rope rope : ropes.ropes) {
			Char ch = rope.ch();
			if (ch != null && ch.isAlive()) return ch;
		}
		return null;
	}

	//벽에 꽂아 둔 작살. 여럿이면 가장 나중에 쏜 것, 없으면 null
	public static Rope inWall( Char hero ) {
		HarpoonRopes ropes = of( hero );
		if (ropes == null) return null;
		Rope last = null;
		for (Rope rope : ropes.ropes) {
			if (rope.target == 0 && rope.shown != rope.cell && DungeonTileSheet.wallStitcheable( Dungeon.level.map[rope.shown] )) last = rope;
		}
		return last;
	}

	public static boolean stuckIn( Char hero, Char ch ) {
		HarpoonRopes ropes = of( hero );
		if (ropes == null || ch == null) return false;
		for (Rope rope : ropes.ropes) {
			if (rope.target == ch.id()) return true;
		}
		return false;
	}

	public static Rope stick( Hero hero, Char ch, int cell, int shown, float power ) {
		HarpoonRopes ropes = Buff.affect( hero, HarpoonRopes.class );
		Rope rope = new Rope();
		rope.target = ch == null ? 0 : ch.id();
		rope.cell = cell;
		rope.shown = shown;
		rope.power = power;
		//쏜 차례에 바로 이 버프의 차례가 오면 그 한 번은 세지 않는다
		rope.left = TURNS + (ropes.cooldown() <= 0 ? 1 : 0);
		ropes.ropes.add( rope );
		ropes.show( rope );
		refreshShown();
		return rope;
	}

	//뽑으려고 모두 꺼낸다. 뽑는 피해는 부르는 쪽이 입힌다
	public ArrayList<Rope> takeAll() {
		ArrayList<Rope> all = new ArrayList<>( ropes );
		for (Rope rope : all) rope.hide();
		ropes.clear();
		detach();
		Item.updateQuickslot();
		return all;
	}

	//쏘기 주문이 당기기로 바뀌거나 되돌아오므로 퀵슬롯도 다시 그린다
	private static void refreshShown() {
		BuffIndicator.refreshHero();
		Item.updateQuickslot();
	}

	//하나만 거둔다. 끊어진 것이 아니라 다시 쏠 때까지 기다리지 않는다
	public void take( Rope rope ) {
		drop( rope );
		if (ropes.isEmpty()) detach();
		refreshShown();
	}

	//영웅이나 꽂힌 적이 움직였을 때 줄이 끊어지는지 본다
	public static void onMoved( Char ch ) {
		HarpoonRopes ropes = of( Dungeon.hero );
		if (ropes != null && (ch == ropes.target || stuckIn( ropes.target, ch ))) ropes.check();
	}

	//비스듬한 선은 긋는 방향에 따라 지나는 칸이 달라, 양쪽에서 모두 막혔을 때만 끊는다
	public static boolean taut( int from, int to ) {
		return reaches( from, to ) || reaches( to, from );
	}

	private static boolean reaches( int from, int to ) {
		return new Ballistica( from, to, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID | Ballistica.IGNORE_SOFT_SOLID ).collisionPos == to;
	}

	//적이 다른 것에 쓰러져도 바로 다시 쏠 수 있게 한다
	public static void onGone( Char ch ) {
		HarpoonRopes ropes = of( Dungeon.hero );
		if (ropes != null && stuckIn( ropes.target, ch )) ropes.check();
	}

	private boolean leftFloor() {
		return Dungeon.depth != depth || Dungeon.branch != branch;
	}

	//다른 층에 내리면 영웅이 움직이기 전에 끊는다. 늦으면 앞 층의 작살을 새 층에서 당길 수 있다
	//금고와 투기장에서 되돌려받을 때는 아직 그 안이지만 곧 꽂아 둔 층으로 돌아가므로 그대로 둔다
	@Override
	protected void onAdd() {
		if (ropes.isEmpty() || !leftFloor() || target.restoringBuffs()) return;
		actPriority = HERO_PRIO + 1;
		timeToNow();
	}

	private void check() {
		if (!(target instanceof Hero)) return;
		boolean left = leftFloor();
		String told = null;
		for (Rope rope : new ArrayList<>( ropes )) {
			Char ch = rope.ch();
			//적이 쓰러진 뒤에도 마지막으로 있던 칸에서 돌아온다
			if (ch != null && !left) rope.cell = ch.pos;
			if (rope.target != 0 && !left && (ch == null || !ch.isAlive())) {
				//쓰러진 적에게서는 작살이 그냥 돌아온다
				drop( rope );
			} else if (left || !taut( target.pos, rope.at() )) {
				told = slip( rope, "cut", told );
			} else if (rope.left <= 0) {
				told = slip( rope, "slipped", told );
			}
		}
		if (ropes.isEmpty()) detach();
		refreshShown();
	}

	private void drop( Rope rope ) {
		rope.hide();
		ropes.remove( rope );
	}

	//여럿이 같은 까닭으로 한꺼번에 빠지면 한 번만 알린다
	private String slip( Rope rope, String why, String told ) {
		drop( rope );
		if (!why.equals( told )) PirateTalents.onSlipped( (Hero) target, Messages.get( this, why ) );
		return why;
	}

	@Override
	public boolean act() {
		for (Rope rope : ropes) rope.left--;
		check();
		if (target != null) spend( TICK );
		return true;
	}

	private void show( Rope rope ) {
		if (rope.fx != null || target == null || target.sprite == null || target.sprite.parent == null) return;
		rope.fx = HarpoonRope.show( target, rope.ch(), rope.shown );
	}

	//재생 화면의 밧줄은 HarpoonRope가 남긴 표시로 따로 그린다
	@Override
	public void fx( boolean on ) {
		if (ropes.isEmpty() || ReplayStage.active()) return;
		//화면을 새로 만들었으면 앞 화면에 있던 밧줄은 버린다
		for (Rope rope : ropes) rope.hide();
		if (!on) return;
		//화면을 만드는 동안에는 영웅 그림이 아직 놓이지 않았고 적의 그림도 없다
		if (target.sprite.parent == null) Game.runOnRenderThread( this::showAll );
		else                              showAll();
	}

	private void showAll() {
		if (of( target ) != this || leftFloor()) return;
		for (Rope rope : new ArrayList<>( ropes )) show( rope );
	}

	private int least() {
		int least = TURNS;
		for (Rope rope : ropes) least = Math.min( least, rope.left );
		return least;
	}

	@Override
	public int icon() {
		return BuffIndicator.PINCUSHION;
	}

	@Override
	public String iconTextDisplay() {
		return Integer.toString( least() );
	}

	@Override
	public float iconFadePercent() {
		return Math.max( 0, (TURNS - least()) / (float) TURNS );
	}

	@Override
	public String desc() {
		Hero hero = (Hero) target;
		int slow = PirateTalents.ropeSlowPercent( hero ), less = PirateTalents.tautRope( hero );
		String desc = Messages.get( this, "desc" ) + "\n";
		if (slow > 0) desc += "\n" + Messages.get( this, "slow", slow );
		if (less > 0) desc += "\n" + Messages.get( this, "taut", less );
		return desc + "\n" + Messages.get( this, "turns", least() );
	}

	private static final String ROPES = "ropes";
	private static final String DEPTH = "depth";
	private static final String BRANCH = "branch";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( ROPES, ropes );
		bundle.put( DEPTH, depth );
		bundle.put( BRANCH, branch );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		ropes.clear();
		for (Bundlable rope : bundle.getCollection( ROPES )) ropes.add( (Rope) rope );
		depth = bundle.getInt( DEPTH );
		branch = bundle.getInt( BRANCH );
	}
}
