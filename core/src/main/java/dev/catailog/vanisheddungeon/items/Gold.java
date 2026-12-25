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

package dev.catailog.vanisheddungeon.items;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.actors.hero.GamblerTalents;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.effects.FloatingText;
import dev.catailog.vanisheddungeon.items.artifacts.DebtLedger;
import dev.catailog.vanisheddungeon.items.artifacts.HungryPurse;
import dev.catailog.vanisheddungeon.journal.Catalog;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class Gold extends Item {

	{
		image = ItemSpriteSheet.GOLD;
		stackable = true;
	}
	
	public Gold() {
		this( 1 );
	}
	
	public Gold( int value ) {
		this.quantity = value;
	}
	
	@Override
	public ArrayList<String> actions( Hero hero ) {
		return new ArrayList<>();
	}
	
	@Override
	public boolean doPickUp(Hero hero, int pos) {

		markSeen();

		//횡재와 지갑은 줍는 금화에만 듣는다
		int amount = GamblerTalents.goldAmount(hero, quantity);
		amount = HungryPurse.goldAmount(hero, amount);
		gain(hero, amount);
		showGain(hero, pos, amount);

		return true;
	}

	//영웅의 것이던 금화를 돌려줄 때는 거치지 않는다. 빌린 금화로 빚을 갚아 장부를 키울 수 있게 된다
	public static void gain(Hero hero, int amount) {
		Statistics.goldCollected += amount;
		Dungeon.gold += DebtLedger.Debt.repayGold(hero, amount);
	}

	//줍지 않고 받는 금화. gained는 이 가운데 되산 것을 다시 판 몫을 뺀 것
	public void receive(Hero hero, int gained) {
		markSeen();
		Dungeon.gold += quantity - gained;
		Statistics.goldCollected += quantity - gained;
		gain(hero, gained);
		showGain(hero, hero.pos, quantity);
	}

	private void markSeen() {
		Catalog.setSeen(getClass());
		Statistics.itemTypesDiscovered.add(getClass());
	}

	private void showGain(Hero hero, int pos, int amount) {
		GameScene.pickUp( this, pos );
		hero.sprite.showStatusWithIcon( CharSprite.GOLD, Integer.toString(amount), FloatingText.GOLD );
		hero.spendAndNext( pickupDelay() );
		
		Sample.INSTANCE.play( Assets.Sounds.GOLD, 1, 1, Random.Float( 0.9f, 1.1f ) );
		updateQuickslot();
	}
	
	@Override
	public boolean isUpgradable() {
		return false;
	}
	
	@Override
	public boolean isIdentified() {
		return true;
	}
	
	@Override
	public Item random() {
		quantity = Random.IntRange( 30 + Dungeon.depth * 10, 60 + Dungeon.depth * 20 );
		return this;
	}

}
