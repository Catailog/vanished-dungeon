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

package dev.catailog.vanisheddungeon.items.quest;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.Imp;
import dev.catailog.vanisheddungeon.items.EquipableItem;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.armor.ClassArmor;
import dev.catailog.vanisheddungeon.items.artifacts.Artifact;
import dev.catailog.vanisheddungeon.items.rings.Ring;
import dev.catailog.vanisheddungeon.items.wands.Wand;
import dev.catailog.vanisheddungeon.levels.ColosseumLevel;
import dev.catailog.vanisheddungeon.levels.Level;
import dev.catailog.vanisheddungeon.levels.VaultLevel;
import dev.catailog.vanisheddungeon.levels.features.LevelTransition;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.scenes.InterlevelScene;
import dev.catailog.vanisheddungeon.sprites.ImpSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSpriteSheet;
import dev.catailog.vanisheddungeon.ui.QuickSlotButton;
import dev.catailog.vanisheddungeon.utils.GLog;
import dev.catailog.vanisheddungeon.windows.WndBag;
import dev.catailog.vanisheddungeon.windows.WndOptions;
import dev.catailog.vanisheddungeon.windows.WndTitledMessage;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

public class EscapeCrystal extends Item {

	{
		image = ItemSpriteSheet.ESCAPE;

		unique = true;

		defaultAction = AC_USE;
	}

	public static final String AC_USE = "USE";

	private static final int SCORE_CONSUMABLE = 1000;
	private static final int SCORE_PLAIN_GEAR = 2000;
	private static final int SCORE_ANYTHING = 4000;

	private static Item keepsakeToDrop = null;

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = new ArrayList<>();
		actions.add(AC_USE);
		return actions;
	}

	@Override
	public void execute( final Hero hero, String action ) {

		super.execute(hero, action);

		if (action.equals( AC_USE )) {

			if (Dungeon.level instanceof ColosseumLevel) {

				escapeColosseum( (ColosseumLevel) Dungeon.level );

			} else if (Dungeon.depth > 15 && Dungeon.depth < 20 && Dungeon.branch == 1 && Dungeon.level instanceof VaultLevel){

				Sample.INSTANCE.play(Assets.Sounds.TELEPORT);

				//for full release this will remove any non revive persists buff, but for now just do item buffs
				for (Buff b : hero.buffs()){
					if (b instanceof Wand.Charger
							|| b instanceof Artifact.ArtifactBuff
							|| b instanceof Ring.RingBuff
							//not melee charger, Duelist should retain her charge count
							|| b instanceof ClassArmor.Charger){
						b.detach();
					}
				}

				restoreHeroBelongings(hero, null);
				hero.updateHT( false );

				Level.beforeTransition();
				InterlevelScene.curTransition = new LevelTransition(Dungeon.level,
						hero.pos,
						LevelTransition.Type.BRANCH_ENTRANCE,
						Dungeon.depth,
						0,
						LevelTransition.Type.BRANCH_EXIT);
				InterlevelScene.mode = InterlevelScene.Mode.ASCEND;
				Game.switchScene( InterlevelScene.class );
				detachAll(hero.belongings.backpack);

			}

		}

	}

	private void escapeColosseum( ColosseumLevel colosseum ) {
		String imp = Messages.titleCase( Messages.get( Imp.class, "name" ) );

		if (colosseum.fighting()) {
			GLog.w( Messages.get( this, "colosseum_fighting" ) );
			return;
		}

		if (colosseum.stagesCleared() == 0) {
			GameScene.show( new WndTitledMessage( new ImpSprite(), imp, Messages.get( this, "colosseum_start" ) ) );
			return;
		}

		final int score = colosseum.score();
		String message;
		if (score <= SCORE_CONSUMABLE)      message = Messages.get( this, "colosseum_early" );
		else if (score <= SCORE_PLAIN_GEAR) message = Messages.get( this, "colosseum_partway" );
		else if (score < SCORE_ANYTHING)    message = Messages.get( this, "colosseum_far" );
		else                                message = Messages.get( this, "colosseum_victory" );

		GameScene.show( new WndOptions( new ImpSprite(), imp, message,
				Messages.get( this, "colosseum_yes" ),
				Messages.get( this, "colosseum_no" ) ) {
			@Override
			protected void onSelect( int index ) {
				if (index == 0) chooseKeepsake( score );
			}
		} );
	}

	private void chooseKeepsake( final int score ) {
		GameScene.selectItem( new WndBag.ItemSelector() {

			@Override
			public String textPrompt() {
				return Messages.get( EscapeCrystal.class, "prompt" );
			}

			@Override
			public boolean itemSelectable( Item item ) {
				if (item instanceof EscapeCrystal || item.unique || item.cursed) return false;
				if (score <= SCORE_CONSUMABLE) {
					return !(item instanceof EquipableItem || item instanceof Wand);
				} else if (score < SCORE_ANYTHING) {
					return item.level() <= (score > SCORE_PLAIN_GEAR ? 1 : 0);
				} else {
					return true;
				}
			}

			@Override
			public void onSelect( Item item ) {
				if (item == null) return;
				final Item keepsake = item.quantity() > 1 && !(item instanceof EquipableItem)
						? item.duplicate().quantity( 1 ) : item;
				GameScene.show( new WndOptions( new ItemSprite( keepsake ),
						Messages.titleCase( keepsake.title() ),
						Messages.get( EscapeCrystal.class, "colosseum_item" ),
						Messages.get( EscapeCrystal.class, "colosseum_yes" ),
						Messages.get( EscapeCrystal.class, "colosseum_no" ) ) {
					@Override
					protected void onSelect( int index ) {
						if (index == 0) leaveColosseum( Dungeon.hero, keepsake, score );
					}
				} );
			}
		} );
	}

	private void leaveColosseum( Hero hero, Item keepsake, int score ) {
		Sample.INSTANCE.play( Assets.Sounds.TELEPORT );

		int depth = storedItems.getInt( RETURN_DEPTH );
		int pos = storedItems.getInt( RETURN_POS );

		if (keepsake instanceof EquipableItem && ((EquipableItem) keepsake).isEquipped( hero )) {
			ColosseumLevel.takeOff( hero, (EquipableItem) keepsake );
		}

		//지나가는 버프 전부 제거. 콜로세움이 영웅의 특성에 건 제약 포함
		hero.live();
		restoreHeroBelongings( hero, keepsake );
		if (keepsake != null && !keepsake.collect()) keepsakeToDrop = keepsake;
		hero.updateHT( false );
		hero.HP = hero.HT;
		detachAll( hero.belongings.backpack );

		Imp.Quest.complete( score );

		Level.beforeTransition();
		InterlevelScene.mode = InterlevelScene.Mode.RETURN;
		InterlevelScene.returnDepth = depth;
		InterlevelScene.returnBranch = 0;
		InterlevelScene.returnPos = pos;
		Game.switchScene( InterlevelScene.class );
	}

	public static void onLevelSwitched( Level level, int pos ) {
		if (keepsakeToDrop != null) {
			level.drop( keepsakeToDrop, pos );
			keepsakeToDrop = null;
		}
	}

	@Override
	public String desc() {
		if (Dungeon.level instanceof ColosseumLevel) return Messages.get( this, "colosseum_desc" );
		return super.desc();
	}

	public static String BELONGINGS = "belongings";
	public static String QUICKSLOTS = "quickslots";
	public static String GOLD       = "gold";
	public static String ENERGY     = "energy";
	public static String RETURN_DEPTH = "return_depth";
	public static String RETURN_POS   = "return_pos";

	public void storeHeroBelongings( Hero hero ){
		storedItems = new Bundle();

		Bundle belongings = new Bundle();
		hero.belongings.storeInBundle(belongings);
		storedItems.put(BELONGINGS, belongings);

		Bundle quickslots = new Bundle();
		Dungeon.quickslot.storePlaceholders(quickslots);
		storedItems.put(QUICKSLOTS, quickslots);

		storedItems.put(GOLD, Dungeon.gold);
		storedItems.put(ENERGY, Dungeon.energy);

		Dungeon.quickslot.reset();
		QuickSlotButton.reset();
		Dungeon.gold = Dungeon.energy = 0;
		hero.belongings.clear();
	}

	public void storeReturn( int depth, int pos ){
		storedItems.put(RETURN_DEPTH, depth);
		storedItems.put(RETURN_POS, pos);
	}

	//보관할 아이템은 먼저 벗겨서 장착 기반 버프를 취소하고 호출자가 챙기게 둠
	public void restoreHeroBelongings( Hero hero, Item preserve ){
		if (preserve != null) {
			preserve.detachAll(hero.belongings.backpack);
		}

		hero.belongings.clear();

		Dungeon.quickslot.reset();
		Dungeon.quickslot.restorePlaceholders(storedItems.getBundle(QUICKSLOTS));
		QuickSlotButton.reset();

		Dungeon.hero.belongings.restoreFromBundle(storedItems.getBundle(BELONGINGS));

		Dungeon.gold = storedItems.getInt(GOLD);
		Dungeon.energy = storedItems.getInt(ENERGY);

		storedItems = null;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	public Bundle storedItems;

	public static String STORED_ITEMS = "stored_items";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(STORED_ITEMS, storedItems);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		storedItems = bundle.getBundle(STORED_ITEMS);
	}
}
