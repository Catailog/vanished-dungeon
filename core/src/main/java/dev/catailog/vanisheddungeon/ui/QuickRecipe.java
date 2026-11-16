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

package dev.catailog.vanisheddungeon.ui;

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
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.items.ArcaneResin;
import dev.catailog.vanisheddungeon.items.Generator;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.LiquidMetal;
import dev.catailog.vanisheddungeon.items.Recipe;
import dev.catailog.vanisheddungeon.items.bombs.Bomb;
import dev.catailog.vanisheddungeon.items.food.Blandfruit;
import dev.catailog.vanisheddungeon.items.food.Food;
import dev.catailog.vanisheddungeon.items.food.MeatPie;
import dev.catailog.vanisheddungeon.items.food.MysteryMeat;
import dev.catailog.vanisheddungeon.items.food.Pasty;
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
import dev.catailog.vanisheddungeon.items.potions.elixirs.Elixir;
import dev.catailog.vanisheddungeon.items.potions.elixirs.ElixirOfMight;
import dev.catailog.vanisheddungeon.items.potions.elixirs.ElixirOfTreasureSense;
import dev.catailog.vanisheddungeon.items.potions.elixirs.ElixirOfToxicEssence;
import dev.catailog.vanisheddungeon.items.potions.exotic.ExoticPotion;
import dev.catailog.vanisheddungeon.items.scrolls.Scroll;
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
import dev.catailog.vanisheddungeon.items.stones.Runestone;
import dev.catailog.vanisheddungeon.items.wands.Wand;
import dev.catailog.vanisheddungeon.items.weapon.missiles.MissileWeapon;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.plants.Plant;
import dev.catailog.vanisheddungeon.scenes.AlchemyScene;
import dev.catailog.vanisheddungeon.scenes.PixelScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.windows.WndBag;
import dev.catailog.vanisheddungeon.windows.WndInfoItem;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;

public class QuickRecipe extends Component {
	
	private ArrayList<Item> ingredients;
	
	private ArrayList<ItemSlot> inputs;
	//화살촉만 그려 재료 둘짜리 조합법 두 개가 세로 화면 가이드 한 줄에 들어가게 한다
	public static final int ARROW_WIDTH = 6;

	private QuickRecipe.arrow arrow;
	private ItemSlot output;
	
	public QuickRecipe(Recipe.SimpleRecipe r){
		this(r, r.getIngredients(), r.sampleOutput(null));
	}
	
	public QuickRecipe(Recipe r, ArrayList<Item> inputs, final Item output) {
		
		ingredients = inputs;
		int cost = r.cost(inputs);
		boolean hasInputs = true;
		this.inputs = new ArrayList<>();
		for (final Item in : inputs) {
			anonymize(in);
			ItemSlot curr;
			curr = new ItemSlot(in) {
				{
					hotArea.blockLevel = PointerArea.NEVER_BLOCK;
				}

				@Override
				protected void onClick() {
					VanishedDungeon.scene().addToFront(new WndInfoItem(in));
				}
			};

			int quantity = 0;
			if (Dungeon.hero != null) {
				ArrayList<Item> similar = Dungeon.hero.belongings.getAllSimilar(in);
				for (Item sim : similar) {
					//if we are looking for a specific item, it must be IDed
					if (sim.getClass() != in.getClass() || sim.isIdentified())
						quantity += sim.quantity();
				}
				if (quantity < in.quantity()) {
					curr.sprite.alpha(0.3f);
					hasInputs = false;
				}
			} else {
				hasInputs = false;
			}

			curr.showExtraInfo(false);
			add(curr);
			this.inputs.add(curr);
		}
		
		if (cost > 0) {
			arrow = new arrow(Icons.get(Icons.ARROW_HEAD), cost);
			arrow.hardlightText(CharSprite.ENERGY);
		} else {
			arrow = new arrow(Icons.get(Icons.ARROW_HEAD));
		}
		if (hasInputs) {
			arrow.icon.tint(1, 1, 0, 1);
			if (!(VanishedDungeon.scene() instanceof AlchemyScene)) {
				arrow.enable(false);
			}
		} else {
			arrow.icon.color(0, 0, 0);
			arrow.enable(false);
		}
		add(arrow);
		
		anonymize(output);
		this.output = new ItemSlot(output){
			@Override
			protected void onClick() {
				VanishedDungeon.scene().addToFront(new WndInfoItem(output));
			}
		};
		if (Dungeon.hero != null && !hasInputs){
			this.output.sprite.alpha(0.3f);
		}
		this.output.showExtraInfo(false);
		add(this.output);
		
		layout();
	}
	
	@Override
	protected void layout() {
		
		height = 16;
		width = 0;

		for (ItemSlot item : inputs){
			item.setRect(x + width, y, 16, 16);
			width += 16;
		}

		arrow.setRect(x + width, y, ARROW_WIDTH, 16);
		width += ARROW_WIDTH;

		output.setRect(x + width, y, 16, 16);
		width += 16;
	}
	
	//used to ensure that un-IDed items are not spoiled
	private void anonymize(Item item){
		if (item instanceof Potion){
			((Potion) item).anonymize();
		} else if (item instanceof Scroll){
			((Scroll) item).anonymize();
		}
	}
	
	public class arrow extends IconButton {
		
		BitmapText text;
		
		public arrow(){
			super();
		}
		
		public arrow( Image icon ){
			super( icon );
		}
		
		public arrow( Image icon, int count ){
			super( icon );
			hotArea.blockLevel = PointerArea.NEVER_BLOCK;

			text = new BitmapText( Integer.toString(count), PixelScene.pixelFont);
			text.measure();
			add(text);
		}
		
		@Override
		protected void layout() {
			super.layout();
			
			//결과 칸 위쪽의 수량 숫자와 붙어 읽히지 않게 아래쪽에 둔다
			if (text != null){
				text.x = x + (width - text.width()) / 2f;
				text.y = y + height - text.height();
				PixelScene.align(text);
			}
		}
		
		@Override
		protected void onPointerUp() {
			icon.brightness(1f);
		}

		@Override
		protected void onClick() {
			super.onClick();
			
			//find the window this is inside of and close it
			Group parent = this.parent;
			while (parent != null){
				if (parent instanceof Window){
					((Window) parent).hide();
					break;
				} else {
					parent = parent.parent;
				}
			}
			
			((AlchemyScene)VanishedDungeon.scene()).populate(ingredients, Dungeon.hero.belongings);
		}
		
		public void hardlightText(int color ){
			if (text != null) text.hardlight(color);
		}
	}
	
	//gets recipes for a particular alchemy guide page
	//a null entry indicates a break in section
	public static ArrayList<QuickRecipe> getRecipes( int pageIdx ){
		ArrayList<QuickRecipe> result = new ArrayList<>();
		switch (pageIdx){
			case 0: default:
				result.add(new QuickRecipe( new Potion.SeedToPotion(), new ArrayList<>(Arrays.asList(new Plant.Seed.PlaceHolder().quantity(3))), new WndBag.Placeholder(ItemSpriteSheet.POTION_HOLDER){
					@Override
					public String name() {
						return Messages.get(Potion.SeedToPotion.class, "name");
					}

					@Override
					public String info() {
						return "";
					}
				}));
				return result;
			case 1:
				Recipe r = new Scroll.ScrollToStone();
				for (Class<?> cls : Generator.Category.SCROLL.classes){
					Scroll scroll = (Scroll) Reflection.newInstance(cls);
					if (!scroll.isKnown()) scroll.anonymize();
					ArrayList<Item> in = new ArrayList<Item>(Arrays.asList(scroll));
					result.add(new QuickRecipe( r, in, r.sampleOutput(in)));
				}
				return result;
			case 2:
				result.add(new QuickRecipe( new StewedMeat.oneMeat() ));
				result.add(new QuickRecipe( new StewedMeat.twoMeat() ));
				result.add(new QuickRecipe( new StewedMeat.threeMeat() ));
				result.add(null);
				result.add(new QuickRecipe( new MeatPie.Recipe(),
						new ArrayList<Item>(Arrays.asList(new Pasty(), new Food(), new MysteryMeat.PlaceHolder())),
						new MeatPie()));
				result.add(null);
				result.add(new QuickRecipe( new Blandfruit.CookFruit(),
						new ArrayList<>(Arrays.asList(new Blandfruit(), new Plant.Seed.PlaceHolder())),
						new Blandfruit(){

							public String name(){
								return Messages.get(Blandfruit.class, "cooked");
							}
							
							@Override
							public String info() {
								return "";
							}
						}));
				return result;
			case 3:
				r = new ExoticPotion.PotionToExotic();
				for (Class<?> cls : Generator.Category.POTION.classes){
					Potion pot = (Potion) Reflection.newInstance(cls);
					ArrayList<Item> in = new ArrayList<>(Arrays.asList(pot));
					result.add(new QuickRecipe( r, in, r.sampleOutput(in)));
				}
				return result;
			case 4:
				r = new ExoticScroll.ScrollToExotic();
				for (Class<?> cls : Generator.Category.SCROLL.classes){
					Scroll scroll = (Scroll) Reflection.newInstance(cls);
					ArrayList<Item> in = new ArrayList<>(Arrays.asList(scroll));
					result.add(new QuickRecipe( r, in, r.sampleOutput(in)));
				}
				return result;
			case 5:
				r = new Bomb.EnhanceBomb();
				//물약 재료를 먼저, 주문서 재료를 나중에, 각각 물약과 주문서 조합법 쪽과 같은 순서로 보인다
				ArrayList<Class<?>> ingredients = new ArrayList<>();
				for (Class<?> cls : Generator.Category.POTION.classes){
					if (Bomb.EnhanceBomb.validIngredients.containsKey(cls)) ingredients.add(cls);
				}
				int potionCount = ingredients.size();
				for (Class<?> cls : Generator.Category.SCROLL.classes){
					if (Bomb.EnhanceBomb.validIngredients.containsKey(cls)) ingredients.add(cls);
				}
				for (Class<?> cls : Bomb.EnhanceBomb.validIngredients.keySet()){
					if (!ingredients.contains(cls)) ingredients.add(cls);
				}
				int i = 0;
				Class<?> previousBomb = null;
				for (int k = 0; k < ingredients.size(); k++){
					Class<?> cls = ingredients.get(k);
					if (k == potionCount && i != 0){
						result.add(null);
						i = 0;
					}
					//같은 폭탄을 만드는 다른 재료는 짝을 새로 세지 않고 앞 재료와 같은 줄에 붙인다
					Class<?> bomb = Bomb.EnhanceBomb.validIngredients.get(cls);
					boolean sameBomb = bomb == previousBomb;
					previousBomb = bomb;
					if (i == 2 && !sameBomb){
						result.add(null);
						i = 0;
					}
					Item item = (Item) Reflection.newInstance(cls);
					ArrayList<Item> in = new ArrayList<>(Arrays.asList(new Bomb(), item));
					result.add(new QuickRecipe( r, in, r.sampleOutput(in)));
					if (!sameBomb) i++;
				}
				return result;
			case 6:
				result.add(new QuickRecipe( new LiquidMetal.Recipe(),
						new ArrayList<Item>(Arrays.asList(new MissileWeapon.PlaceHolder())),
						new LiquidMetal()));
				result.add(new QuickRecipe( new ArcaneResin.Recipe(),
						new ArrayList<Item>(Arrays.asList(new Wand.PlaceHolder())),
						new ArcaneResin()));
				return result;
			case 7:
				result.add(new QuickRecipe(new CausticBrew.Recipe()));
				result.add(new QuickRecipe(new BlizzardBrew.Recipe()));
				result.add(new QuickRecipe(new ShockingBrew.Recipe()));
				result.add(new QuickRecipe(new InfernalBrew.Recipe()));
				result.add(new QuickRecipe(new AquaBrew.Recipe(), new ArrayList<>(Arrays.asList(new Potion.PlaceHolder())), new AquaBrew().quantity(AquaBrew.Recipe.OUT_QUANTITY)));
				result.add(new QuickRecipe(new RenewalBrew.Recipe()));
				result.add(new QuickRecipe(new BewilderingBrew.Recipe()));
				result.add(new QuickRecipe(new SluggishBrew.Recipe()));
				result.add(new QuickRecipe(new DecoyBrew.Recipe()));
				result.add(new QuickRecipe(new BedlamBrew.Recipe()));
				result.add(new QuickRecipe(new WardingBrew.Recipe()));
				result.add(null);
				result.add(null);
				result.add(new QuickRecipe(new ElixirOfRapidHealing.Recipe()));
				result.add(new QuickRecipe(new ElixirOfArcaneArmor.Recipe()));
				result.add(new QuickRecipe(new ElixirOfIcyTouch.Recipe()));
				result.add(new QuickRecipe(new ElixirOfToxicEssence.Recipe()));
				result.add(new QuickRecipe(new ElixirOfDragonsBlood.Recipe()));
				result.add(new QuickRecipe(new ElixirOfFeatherFall.Recipe()));
				result.add(new QuickRecipe(new ElixirOfMight.Recipe()));
				result.add(new QuickRecipe(new ElixirOfTreasureSense.Recipe()));
				result.add(new QuickRecipe(new ElixirOfAgility.Recipe()));
				result.add(new QuickRecipe(new ElixirOfStealth.Recipe()));
				result.add(new QuickRecipe(new ElixirOfInsight.Recipe()));
				result.add(new QuickRecipe(new ElixirOfImmunity.Recipe()));
				return result;
			case 8:
				result.add(new QuickRecipe(new WildEnergy.Recipe()));
				result.add(new QuickRecipe(new WildEnergy.ChitinRecipe()));
				result.add(new QuickRecipe(new TelekineticGrab.Recipe()));
				result.add(new QuickRecipe(new PhaseShift.Recipe()));
				if (!PixelScene.landscape()) result.add(null);
				result.add(null);
				result.add(new QuickRecipe(new Alchemize.Recipe(), new ArrayList<>(Arrays.asList(new Plant.Seed.PlaceHolder(), new Runestone.PlaceHolder())), new Alchemize().quantity(8)));
				result.add(new QuickRecipe(new CurseInfusion.Recipe()));
				result.add(new QuickRecipe(new CurseInfusion.ChitinRecipe()));
				result.add(new QuickRecipe(new MagicalInfusion.Recipe()));
				result.add(new QuickRecipe(new Recycle.Recipe()));
				if (!PixelScene.landscape()) result.add(null);
				result.add(null);
				result.add(new QuickRecipe(new ReclaimTrap.Recipe()));
				result.add(new QuickRecipe(new ReclaimTrap.ChitinRecipe()));
				result.add(new QuickRecipe(new SummonElemental.Recipe()));
				result.add(new QuickRecipe(new BeaconOfReturning.Recipe()));
				if (!PixelScene.landscape()) result.add(null);
				result.add(null);
				for (Recipe.SkipStep skip : Recipe.skipStepRecipes()){
					if (!(skip.sampleOutput(null) instanceof Elixir)) result.add(new QuickRecipe(skip));
				}
				return result;
		}
	}
	
}
