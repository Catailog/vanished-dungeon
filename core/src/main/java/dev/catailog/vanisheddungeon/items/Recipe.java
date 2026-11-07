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

import dev.catailog.vanisheddungeon.items.potions.elixirs.ElixirOfImmunity;
import dev.catailog.vanisheddungeon.items.potions.elixirs.ElixirOfInsight;
import dev.catailog.vanisheddungeon.items.potions.elixirs.ElixirOfStealth;
import dev.catailog.vanisheddungeon.items.potions.elixirs.ElixirOfAgility;
import dev.catailog.vanisheddungeon.items.potions.brews.WardingBrew;
import dev.catailog.vanisheddungeon.items.potions.brews.BedlamBrew;
import dev.catailog.vanisheddungeon.items.potions.brews.DecoyBrew;
import dev.catailog.vanisheddungeon.items.potions.brews.SluggishBrew;
import dev.catailog.vanisheddungeon.items.potions.brews.BewilderingBrew;
import dev.catailog.vanisheddungeon.items.potions.brews.RenewalBrew;
import dev.catailog.vanisheddungeon.ShatteredPixelDungeon;
import dev.catailog.vanisheddungeon.items.bombs.Bomb;
import dev.catailog.vanisheddungeon.items.food.Blandfruit;
import dev.catailog.vanisheddungeon.items.food.MeatPie;
import dev.catailog.vanisheddungeon.items.food.StewedMeat;
import dev.catailog.vanisheddungeon.items.potions.Potion;
import dev.catailog.vanisheddungeon.items.potions.brews.AquaBrew;
import dev.catailog.vanisheddungeon.items.potions.brews.BlizzardBrew;
import dev.catailog.vanisheddungeon.items.potions.brews.CausticBrew;
import dev.catailog.vanisheddungeon.items.potions.brews.InfernalBrew;
import dev.catailog.vanisheddungeon.items.potions.brews.ShockingBrew;
import dev.catailog.vanisheddungeon.items.potions.elixirs.ElixirOfRapidHealing;
import dev.catailog.vanisheddungeon.items.potions.elixirs.ElixirOfArcaneArmor;
import dev.catailog.vanisheddungeon.items.potions.elixirs.ElixirOfDragonsBlood;
import dev.catailog.vanisheddungeon.items.potions.elixirs.ElixirOfFeatherFall;
import dev.catailog.vanisheddungeon.items.potions.elixirs.ElixirOfIcyTouch;
import dev.catailog.vanisheddungeon.items.potions.elixirs.ElixirOfMight;
import dev.catailog.vanisheddungeon.items.potions.elixirs.ElixirOfToxicEssence;
import dev.catailog.vanisheddungeon.items.potions.elixirs.ElixirOfTreasureSense;
import dev.catailog.vanisheddungeon.items.potions.exotic.ExoticPotion;
import dev.catailog.vanisheddungeon.items.scrolls.Scroll;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfTeleportation;
import dev.catailog.vanisheddungeon.items.scrolls.exotic.ExoticScroll;
import dev.catailog.vanisheddungeon.items.spells.Alchemize;
import dev.catailog.vanisheddungeon.items.spells.BeaconOfReturning;
import dev.catailog.vanisheddungeon.items.spells.CurseInfusion;
import dev.catailog.vanisheddungeon.items.spells.MagicalInfusion;
import dev.catailog.vanisheddungeon.items.spells.PhaseShift;
import dev.catailog.vanisheddungeon.items.spells.ReclaimTrap;
import dev.catailog.vanisheddungeon.items.spells.Recycle;
import dev.catailog.vanisheddungeon.items.spells.SummonElemental;
import dev.catailog.vanisheddungeon.items.spells.TelekineticGrab;
import dev.catailog.vanisheddungeon.items.spells.WildEnergy;
import dev.catailog.vanisheddungeon.items.trinkets.Trinket;
import dev.catailog.vanisheddungeon.items.trinkets.TrinketCatalyst;
import dev.catailog.vanisheddungeon.items.wands.Wand;
import dev.catailog.vanisheddungeon.items.weapon.missiles.MissileWeapon;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

public abstract class Recipe {
	
	public abstract boolean testIngredients(ArrayList<Item> ingredients);
	
	public abstract int cost(ArrayList<Item> ingredients);
	
	public abstract Item brew(ArrayList<Item> ingredients);
	
	public abstract Item sampleOutput(ArrayList<Item> ingredients);
	
	//subclass for the common situation of a recipe with static inputs and outputs
	public static abstract class SimpleRecipe extends Recipe {
		
		//*** These elements must be filled in by subclasses
		protected Class<?extends Item>[] inputs; //each class should be unique
		protected int[] inQuantity;
		
		protected int cost;
		
		protected Class<?extends Item> output;
		protected int outQuantity;
		//***
		
		//gets a simple list of items based on inputs
		public ArrayList<Item> getIngredients() {
			ArrayList<Item> result = new ArrayList<>();
			for (int i = 0; i < inputs.length; i++) {
				Item ingredient = Reflection.newInstance(inputs[i]);
				ingredient.quantity(inQuantity[i]);
				result.add(ingredient);
			}
			return result;
		}
		
		@Override
		public boolean testIngredients(ArrayList<Item> ingredients) {
			
			int[] needed = inQuantity.clone();
			
			for (Item ingredient : ingredients){
				if (!ingredient.isIdentified()) return false;
				for (int i = 0; i < inputs.length; i++){
					if (ingredient.getClass() == inputs[i]){
						needed[i] -= ingredient.quantity();
						break;
					}
				}
			}
			
			for (int i : needed){
				if (i > 0){
					return false;
				}
			}
			
			return true;
		}
		
		public int cost(ArrayList<Item> ingredients){
			return cost;
		}
		
		@Override
		public Item brew(ArrayList<Item> ingredients) {
			if (!testIngredients(ingredients)) return null;
			
			int[] needed = inQuantity.clone();
			
			for (Item ingredient : ingredients){
				for (int i = 0; i < inputs.length; i++) {
					if (ingredient.getClass() == inputs[i] && needed[i] > 0) {
						if (needed[i] <= ingredient.quantity()) {
							ingredient.quantity(ingredient.quantity() - needed[i]);
							needed[i] = 0;
						} else {
							needed[i] -= ingredient.quantity();
							ingredient.quantity(0);
						}
					}
				}
			}
			
			//sample output and real output are identical in this case.
			return sampleOutput(null);
		}
		
		//ingredients are ignored, as output doesn't vary
		public Item sampleOutput(ArrayList<Item> ingredients){
			try {
				Item result = Reflection.newInstance(output);
				result.quantity(outQuantity);
				return result;
			} catch (Exception e) {
				ShatteredPixelDungeon.reportException( e );
				return null;
			}
		}
	}

	//base로 중간 재료를 만드는 조합과 그 중간 재료로 결과를 만드는 조합(second)을 한 번에 한다.
	//second의 첫 재료가 중간 재료여야 하고, 에너지는 두 조합의 합이다
	public static class SkipStep extends SimpleRecipe {

		public SkipStep( Class<? extends Item> base, int firstCost, SimpleRecipe second ){
			inputs = second.inputs.clone();
			inputs[0] = base;
			inQuantity = second.inQuantity.clone();
			cost = firstCost + second.cost;
			output = second.output;
			outQuantity = second.outQuantity;
		}
	}

	public static SkipStep[] skipStepRecipes(){
		return new SkipStep[]{
			new SkipStep(ScrollOfTeleportation.class, ExoticScroll.ScrollToExotic.COST, new BeaconOfReturning.Recipe())
		};
	}


	//*******
	// Static members
	//*******

	private static Recipe[] variableRecipes = new Recipe[]{
			//none for now
	};
	
	private static Recipe[] oneIngredientRecipes = new Recipe[]{
		new Scroll.ScrollToStone(),
		new ExoticPotion.PotionToExotic(),
		new ExoticScroll.ScrollToExotic(),
		new ArcaneResin.Recipe(),
		new LiquidMetal.Recipe(),
		new BlizzardBrew.Recipe(),
		new InfernalBrew.Recipe(),
		new AquaBrew.Recipe(),
		new ShockingBrew.Recipe(),
		new CausticBrew.Recipe(),
		new BewilderingBrew.Recipe(),
		new SluggishBrew.Recipe(),
		new DecoyBrew.Recipe(),
		new BedlamBrew.Recipe(),
		new WardingBrew.Recipe(),
		new ElixirOfDragonsBlood.Recipe(),
		new ElixirOfIcyTouch.Recipe(),
		new ElixirOfToxicEssence.Recipe(),
		new ElixirOfFeatherFall.Recipe(),
		new ElixirOfArcaneArmor.Recipe(),
		new ElixirOfTreasureSense.Recipe(),
		new ElixirOfAgility.Recipe(),
		new ElixirOfStealth.Recipe(),
		new ElixirOfImmunity.Recipe(),
		new MagicalInfusion.Recipe(),
		new BeaconOfReturning.Recipe(),
		new PhaseShift.Recipe(),
		new Recycle.Recipe(),
		new TelekineticGrab.Recipe(),
		new SummonElemental.Recipe(),
		new StewedMeat.oneMeat(),
		new TrinketCatalyst.Recipe(),
		new Trinket.UpgradeTrinket()
	};
	
	private static Recipe[] twoIngredientRecipes = new Recipe[]{
		new Blandfruit.CookFruit(),
		new Bomb.EnhanceBomb(),
		new RenewalBrew.Recipe(),
		new ElixirOfRapidHealing.Recipe(),
		new ElixirOfMight.Recipe(),
		new ElixirOfInsight.Recipe(),
		new Alchemize.Recipe(),
		new CurseInfusion.Recipe(),
		new CurseInfusion.ChitinRecipe(),
		new ReclaimTrap.Recipe(),
		new ReclaimTrap.ChitinRecipe(),
		new WildEnergy.Recipe(),
		new WildEnergy.ChitinRecipe(),
		new StewedMeat.twoMeat()
	};
	
	private static final SkipStep[] skipSteps = skipStepRecipes();

	private static Recipe[] threeIngredientRecipes = new Recipe[]{
		new Potion.SeedToPotion(),
		new StewedMeat.threeMeat(),
		new MeatPie.Recipe()
	};
	
	public static ArrayList<Recipe> findRecipes(ArrayList<Item> ingredients){

		ArrayList<Recipe> result = new ArrayList<>();

		for (Recipe recipe : variableRecipes){
			if (recipe.testIngredients(ingredients)){
				result.add(recipe);
			}
		}

		if (ingredients.size() == 1){
			for (Recipe recipe : oneIngredientRecipes){
				if (recipe.testIngredients(ingredients)){
					result.add(recipe);
				}
			}
			
		} else if (ingredients.size() == 2){
			for (Recipe recipe : twoIngredientRecipes){
				if (recipe.testIngredients(ingredients)){
					result.add(recipe);
				}
			}
			
		} else if (ingredients.size() == 3){
			for (Recipe recipe : threeIngredientRecipes){
				if (recipe.testIngredients(ingredients)){
					result.add(recipe);
				}
			}
		}

		for (SkipStep recipe : skipSteps){
			if (recipe.inputs.length == ingredients.size() && recipe.testIngredients(ingredients)){
				result.add(recipe);
			}
		}

		return result;
	}
	
	public static boolean usableInRecipe(Item item){
		//only upgradeable thrown weapons and wands allowed among equipment items
		if (item instanceof EquipableItem){
			return item.cursedKnown && !item.cursed &&
					item instanceof MissileWeapon && item.isUpgradable();
		} else if (item instanceof Wand) {
			return item.cursedKnown && !item.cursed;
		} else {
			//other items can be unidentified, but not cursed
			return !item.cursed;
		}
	}
}


