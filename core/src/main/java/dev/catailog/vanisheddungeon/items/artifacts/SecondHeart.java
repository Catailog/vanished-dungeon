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
import dev.catailog.vanisheddungeon.TestMode;
import dev.catailog.vanisheddungeon.actors.buffs.MagicImmune;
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

	private boolean protecting = false;
	private int[] floorsBefore = null;
	private boolean spentOnTheWay = false;
	private int deepest = 0;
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

	private void checkFloor(){
		if (floorsBefore != null && Dungeon.depth == lastDepth && Dungeon.branch == lastBranch) return;

		boolean firstWorn = floorsBefore == null;
		int here = Dungeon.depth + 1000*Dungeon.branch;
		protecting = true;
		if (floorsBefore != null) {
			for (int floor : floorsBefore) {
				if (floor == here) protecting = false;
			}
		}
		floorsBefore = new int[Dungeon.generatedLevels.size()];
		for (int i = 0; i < floorsBefore.length; i++) {
			floorsBefore[i] = Dungeon.generatedLevels.get(i);
		}

		if (firstWorn) {
			deepest = Math.max( deepest, Dungeon.depth );
		} else if (Dungeon.depth > deepest || TestMode.isTestFloor( Dungeon.level )) {
			if (!spentOnTheWay && !(cursed && !curseNullified()) && level() < levelCap) {
				upgrade();
				GLog.p( Messages.get(SecondHeart.class, "levelup") );
			}
			spentOnTheWay = false;
			deepest = Math.max( deepest, Dungeon.depth );
		}
		lastDepth = Dungeon.depth;
		lastBranch = Dungeon.branch;
		BuffIndicator.refreshHero();
		updateQuickslot();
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
		if (guard == null || guard.isCursed() || MagicImmune.on(hero) || !guard.heart().protects()) return false;

		SecondHeart heart = guard.heart();
		heart.protecting = false;
		heart.spentOnTheWay = true;

		hero.HP = heart.reviveHP( hero );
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
		}

		return desc;
	}

	private static final String PROTECTING = "protecting";
	private static final String FLOORS_BEFORE = "floors_before";
	private static final String SPENT_ON_THE_WAY = "spent_on_the_way";
	private static final String DEEPEST = "deepest";
	private static final String LAST_DEPTH = "last_depth";
	private static final String LAST_BRANCH = "last_branch";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( PROTECTING, protecting );
		if (floorsBefore != null) bundle.put( FLOORS_BEFORE, floorsBefore );
		bundle.put( SPENT_ON_THE_WAY, spentOnTheWay );
		bundle.put( DEEPEST, deepest );
		bundle.put( LAST_DEPTH, lastDepth );
		bundle.put( LAST_BRANCH, lastBranch );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		protecting = bundle.getBoolean( PROTECTING );
		floorsBefore = bundle.contains( FLOORS_BEFORE ) ? bundle.getIntArray( FLOORS_BEFORE ) : null;
		spentOnTheWay = bundle.getBoolean( SPENT_ON_THE_WAY );
		deepest = bundle.getInt( DEEPEST );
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
