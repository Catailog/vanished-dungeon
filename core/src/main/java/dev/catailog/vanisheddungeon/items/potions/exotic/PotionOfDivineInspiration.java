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

package dev.catailog.vanisheddungeon.items.potions.exotic;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.effects.Flare;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.ui.StatusPane;
import dev.catailog.vanisheddungeon.ui.TalentsPane;
import dev.catailog.vanisheddungeon.utils.GLog;
import dev.catailog.vanisheddungeon.windows.WndHero;
import dev.catailog.vanisheddungeon.windows.WndOptions;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

public class PotionOfDivineInspiration extends ExoticPotion {
	
	{
		icon = ItemSpriteSheet.Icons.POTION_DIVINE;

		asksWhatToAffect = true;

		talentFactor = 2f;
	}

	protected static boolean identifiedByUse = false;

	@Override
	//need to override drink so that time isn't spent right away
	protected void drink(final Hero hero) {

		if (!isKnown()) {
			identify();
			curItem = detach( hero.belongings.backpack );
			identifiedByUse = true;
		} else {
			identifiedByUse = echo;
		}

		boolean allBoosted = true;
		for (int i = 1; i <= TIERS; i++){
			if (!isBoosted(hero, i)) allBoosted = false;
		}
		if (allBoosted){
			GLog.w(Messages.get(this, "no_more_points"));
			return;
		}

		GameScene.show(new WndTier(this));
	}

	private static final int TIERS = 4;

	private static boolean isBoosted( Hero hero, int tier ){
		DivineInspirationTracker tracker = hero.buff(DivineInspirationTracker.class);
		return tracker != null && tracker.isBoosted(tier);
	}

	public static class WndTier extends WndOptions {

		private static PotionOfDivineInspiration potion;

		//PixelScene.restoreWindows에서 씀. 없으면 고르는 중에 화면을 돌렸을 때 모르고 마신 물약만 사라진다
		public WndTier(){
			this(potion);
		}

		public WndTier( PotionOfDivineInspiration potion ){
			super(new ItemSprite(potion),
					Messages.titleCase(potion.trueName()),
					Messages.get(PotionOfDivineInspiration.class, "select_tier"),
					Messages.titleCase(Messages.get(TalentsPane.class, "tier", 1)),
					Messages.titleCase(Messages.get(TalentsPane.class, "tier", 2)),
					Messages.titleCase(Messages.get(TalentsPane.class, "tier", 3)),
					Messages.titleCase(Messages.get(TalentsPane.class, "tier", 4)));
			WndTier.potion = potion;
		}

		@Override
		protected boolean enabled(int index) {
			return !isBoosted(curUser, index+1);
		}

		@Override
		protected void onSelect(int index) {
			super.onSelect(index);

			if (index != -1){
				if (!identifiedByUse) {
					curItem.detach(curUser.belongings.backpack);
				}
				identifiedByUse = false;

				PotionOfDivineInspiration drunk = potion;
				drunk.consume(curUser, () -> drunk.boost(index+1));
			}
		}

		@Override
		public void onBackPressed() {
			if (canClose()){
				if (potion.echo) identifiedByUse = false;
				super.onBackPressed();
			}
		}

		@Override
		protected boolean canClose() {
			//window can be closed if potion is already IDed
			return potion.echo || !identifiedByUse;
		}
	}

	private void boost( int tier ){
		Buff.affect(curUser, DivineInspirationTracker.class).setBoosted(tier);

		if (!echo) {
			curUser.busy();
			curUser.sprite.operate(curUser.pos);

			curUser.spendAndNext(1f);
		}

		boolean unspentTalents = false;
		for (int i = 1; i <= Dungeon.hero.talents.size(); i++){
			if (Dungeon.hero.talentPointsAvailable(i) > 0){
				unspentTalents = true;
				break;
			}
		}
		if (unspentTalents){
			StatusPane.talentBlink = 10f;
			WndHero.lastIdx = 1;
		}

		GameScene.showlevelUpStars();

		Sample.INSTANCE.play( Assets.Sounds.DRINK );
		Sample.INSTANCE.playDelayed(Assets.Sounds.LEVELUP, 0.3f, 0.7f, 1.2f);
		Sample.INSTANCE.playDelayed(Assets.Sounds.LEVELUP, 0.6f, 0.7f, 1.2f);
		new Flare( 6, 32 ).color(0xFFFF00, true).show( curUser.sprite, 2f );
		GLog.p(GLog.ITEM | GLog.HERO, Messages.get(PotionOfDivineInspiration.class, "bonus"));
	}

	public static class DivineInspirationTracker extends Buff {

		{
			type = buffType.POSITIVE;
			revivePersists = true;
			keptWhenResumed = true;
		}

		private boolean[] boostedTiers = new boolean[5];

		private static final String BOOSTED_TIERS = "boosted_tiers";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(BOOSTED_TIERS, boostedTiers);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			boostedTiers = bundle.getBooleanArray(BOOSTED_TIERS);
		}

		public void setBoosted( int tier ){
			boostedTiers[tier] = true;
		}

		public boolean isBoosted( int tier ){
			return boostedTiers[tier];
		}

	}
	
}
