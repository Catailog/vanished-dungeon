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

package dev.catailog.vanisheddungeon.items.artifacts;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.effects.SpellSprite;
import dev.catailog.vanisheddungeon.journal.Catalog;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.ui.BuffIndicator;
import dev.catailog.vanisheddungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class SecondHeart extends Artifact {

	{
		image = ItemSpriteSheet.ARTIFACT_HEART;

		levelCap = 10;

		bones = false;
	}

	private static final float HIDDEN_CHANCE = 0.01f;

	private static final int NEVER = -1;

	private boolean protecting = false;
	//마지막으로 끼고 있던 때의 Dungeon.stay()
	private int wornStay = NEVER;
	//1.0.6까지의 세이브가 대신 적어 둔, 마지막으로 끼고 있던 때까지 가 본 층
	private int[] floorsBefore = null;
	//마지막으로 되살렸을 때 가 본 가장 깊은 층. 그보다 깊은 층에 처음 내려갈 때는 자라지 않는다
	private int spentDeepest = NEVER;
	private int lastDepth = 0;
	private int lastBranch = 0;

	public static boolean rollFromTransmute(){
		if (Dungeon.LimitedDrops.SECOND_HEART.dropped()) return false;

		int nth = ++Dungeon.LimitedDrops.ARTIFACT_TRANSMUTES.count;
		Random.pushGenerator( Dungeon.seed + 7919L*nth );
		boolean found = Random.Float() < HIDDEN_CHANCE;
		Random.popGenerator();

		if (found) Dungeon.LimitedDrops.SECOND_HEART.drop();
		return found;
	}

	public boolean protects(){
		checkFloor();
		return protecting;
	}

	private boolean neverWorn(){
		return wornStay == NEVER && floorsBefore == null;
	}

	//끼고 있든 벗고 있든, 이 층에서 지켜 줄 수 있는지
	private boolean guardsHere(){
		if (neverWorn()) return true;
		if (wornStay == Dungeon.stay()) return protecting;
		if (floorsBefore != null) {
			if (Dungeon.stay() == 0 && Dungeon.depth == lastDepth && Dungeon.branch == lastBranch) return protecting;
			for (int floor : floorsBefore) {
				if (floor == Dungeon.depth + 1000*Dungeon.branch) return false;
			}
		}
		return Dungeon.onNewFloor();
	}

	private void checkFloor(){
		if (wornStay == Dungeon.stay()) return;

		protecting = guardsHere();
		wornStay = Dungeon.stay();
		floorsBefore = null;
		BuffIndicator.refreshHero();
		updateQuickslot();
	}

	//deepestBefore는 이 층에 오기 전까지 가 본 가장 깊은 층.
	//착용하지 않고 간 층은 나중에 착용해도 세지 않으므로, 도착하는 그때 자란다
	public static void onNewDepth( Hero hero, int deepestBefore ){
		heartGuard guard = hero == null ? null : hero.buff(heartGuard.class);
		if (guard != null) guard.heart().grow( hero, deepestBefore );
	}

	private void grow( Hero hero, int deepestBefore ){
		boolean spent = spentDeepest == deepestBefore;
		spentDeepest = NEVER;
		if (spent || !works( hero ) || level() >= levelCap) return;

		upgrade();
		Catalog.countUse(getClass());
		GLog.p( Messages.get(SecondHeart.class, "levelup") );
	}

	@Override
	public void fillCharge() {
		protecting = true;
		BuffIndicator.refreshHero();
		updateQuickslot();
	}

	private int reviveHP( Hero hero ){
		if (level() == 0) return 1;
		return Math.max( 1, Math.round( hero.HT * 0.1f * level() ) );
	}

	public static boolean revive( Hero hero ){
		heartGuard guard = hero.buff(heartGuard.class);
		if (guard == null || !guard.isWorking() || !guard.heart().protects()) return false;

		SecondHeart heart = guard.heart();
		heart.protecting = false;
		heart.spentDeepest = Statistics.deepestFloor;

		hero.reviveAt( heart.reviveHP( hero ) );
		hero.interrupt();

		SpellSprite.show( hero, SpellSprite.ANKH );
		GameScene.flash( 0x80FF4040 );
		Sample.INSTANCE.play( Assets.Sounds.TELEPORT );
		GLog.p( Messages.get(SecondHeart.class, "revive") );
		Catalog.countUse(SecondHeart.class);
		BuffIndicator.refreshHero();
		heart.updateQuickslot();
		return true;
	}

	private String reviveText(){
		if (level() == 0) return Messages.get(SecondHeart.class, "revive_one");
		return Messages.get(SecondHeart.class, "revive_share", 10*level());
	}

	@Override
	protected ArtifactBuff passiveBuff() {
		return new heartGuard();
	}

	@Override
	public String desc() {
		String desc = super.desc();

		if (isEquipped( Dungeon.hero )){
			if (cursed && !curseNullified()) {
				desc += "\n\n" + Messages.get(this, "desc_cursed");
			} else {
				desc += "\n\n" + reviveText();
				desc += "\n\n" + Messages.get(this, protects() ? "desc_ready" : "desc_spent");
			}
		} else if (!(cursed && cursedKnown && !curseNullified())
				&& (!neverWorn() || (Dungeon.hero != null && Dungeon.hero.belongings.contains( this )))) {
			desc += "\n\n" + Messages.get(this, guardsHere() ? "desc_ready_unworn" : "desc_spent");
		}

		return desc;
	}

	private static final String PROTECTING = "protecting";
	private static final String WORN_STAY = "worn_stay";
	private static final String FLOORS_BEFORE = "floors_before";
	private static final String SPENT_DEEPEST = "spent_deepest";
	//1.0.6까지의 세이브에만 있다
	private static final String SPENT_ON_THE_WAY = "spent_on_the_way";
	private static final String DEEPEST = "deepest";
	private static final String LAST_DEPTH = "last_depth";
	private static final String LAST_BRANCH = "last_branch";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( PROTECTING, protecting );
		bundle.put( WORN_STAY, wornStay );
		if (floorsBefore != null) {
			bundle.put( FLOORS_BEFORE, floorsBefore );
			bundle.put( LAST_DEPTH, lastDepth );
			bundle.put( LAST_BRANCH, lastBranch );
		}
		bundle.put( SPENT_DEEPEST, spentDeepest );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		protecting = bundle.getBoolean( PROTECTING );
		wornStay = bundle.contains( WORN_STAY ) ? bundle.getInt( WORN_STAY ) : NEVER;
		floorsBefore = bundle.contains( FLOORS_BEFORE ) ? bundle.getIntArray( FLOORS_BEFORE ) : null;
		if (bundle.contains( SPENT_DEEPEST )) {
			spentDeepest = bundle.getInt( SPENT_DEEPEST );
		} else {
			spentDeepest = bundle.getBoolean( SPENT_ON_THE_WAY ) ? bundle.getInt( DEEPEST ) : NEVER;
		}
		lastDepth = bundle.getInt( LAST_DEPTH );
		lastBranch = bundle.getInt( LAST_BRANCH );
	}

	public class heartGuard extends ArtifactBuff {

		SecondHeart heart(){
			return SecondHeart.this;
		}

		@Override
		public boolean act() {
			checkFloor();
			spend( TICK );
			return true;
		}

		@Override
		public int icon() {
			return !isCursed() && protects() ? BuffIndicator.ANKH : BuffIndicator.NONE;
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc") + "\n\n" + reviveText();
		}
	}
}
