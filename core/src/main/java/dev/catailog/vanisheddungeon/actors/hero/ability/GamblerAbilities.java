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

package dev.catailog.vanisheddungeon.actors.hero.ability;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.Statistics;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Buff;
import dev.catailog.vanisheddungeon.actors.hero.GamblerTalents;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.items.Heap;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.levels.FightZone;
import dev.catailog.vanisheddungeon.items.potions.PotionOfStrength;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfUpgrade;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.ui.HeroIcon;
import dev.catailog.vanisheddungeon.ui.Icons;
import dev.catailog.vanisheddungeon.utils.GLog;
import dev.catailog.vanisheddungeon.windows.WndIconChoice;
import dev.catailog.vanisheddungeon.windows.WndTextInput;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class GamblerAbilities {

	private GamblerAbilities() {
	}

	public static void addTo( ArrayList<ClassAbility> list ) {
		list.add( new Gamble() );
		list.add( new RollTheDice() );
		list.add( new BloodStakes() );
		list.add( new MarkedCards() );
		list.add( new Switcheroo() );
		list.add( new Renegotiate() );
		list.add( new BoldBet() );
		list.add( new DepositAbility() );
		list.add( new Fold() );
	}

	private static void rejected( ClassAbility ability ) {
		GLog.w( Messages.get( ability, "rejected" ) );
	}

	private static Mob enemyAt( Integer cell ) {
		if (cell == null || cell < 0 || cell >= Dungeon.level.length() || !Dungeon.level.heroFOV[cell]) return null;
		Char ch = Actor.findChar( cell );
		return ch instanceof Mob && ch.alignment == Char.Alignment.ENEMY ? (Mob) ch : null;
	}

	public static class Gamble extends ClassAbility {

		@Override
		public Talent talent() {
			return null;
		}

		@Override
		public int heroIcon() {
			return HeroIcon.GAMBLE;
		}

		@Override
		public float cooldown( Hero hero ) {
			return GamblerTalents.temptFateCooldown();
		}

		@Override
		public String desc() {
			int health = Dungeon.hero == null ? GamblerTalents.TEMPT_FATE_HEALTH_MIN : GamblerTalents.temptFateHealth( Dungeon.hero );
			return Messages.get( this, "desc", health, GamblerTalents.temptFateEnergy(), GamblerTalents.temptFateGold() );
		}

		@Override
		public boolean extraCan( Hero hero ) {
			for (int resource : RESOURCES) {
				if (GamblerTalents.canTemptFate( hero, resource )) return true;
			}
			return false;
		}

		@Override
		public String cannotText( Hero hero ) {
			return Messages.get( this, "cannot" );
		}

		private static final int[] RESOURCES = { GamblerTalents.HEALTH, GamblerTalents.GOLD, GamblerTalents.ENERGY };

		@Override
		public void use( final Hero hero ) {
			Image[] icons = new Image[RESOURCES.length];
			String[] names = new String[RESOURCES.length];
			String[] blocked = new String[RESOURCES.length];
			StringBuilder message = new StringBuilder( Messages.get( this, "choose_resource" ) );
			for (int i = 0; i < RESOURCES.length; i++) {
				int resource = RESOURCES[i];
				icons[i] = (resource == GamblerTalents.HEALTH ? Icons.HEART_SML : resource == GamblerTalents.GOLD ? Icons.COIN_SML : Icons.ENERGY_SML).get();
				names[i] = Messages.get( GamblerTalents.class, resource == GamblerTalents.HEALTH ? "res_health"
						: resource == GamblerTalents.GOLD ? "res_gold" : "res_energy" );
				if (!GamblerTalents.canTemptFate( hero, resource )) {
					blocked[i] = Messages.get( this, resource == GamblerTalents.HEALTH ? "cannot_health" : "cannot_stake", names[i] );
				}
				message.append( "\n" ).append( Messages.get( this, "stake_line", names[i],
						GamblerTalents.have( hero, resource ), GamblerTalents.temptFateAmount( hero, resource ) ) );
			}
			GameScene.show( new WndIconChoice( new HeroIcon( this ), Messages.titleCase( name() ), message.toString(),
					icons, names, blocked, new WndIconChoice.Chosen() {
				@Override
				public void onChosen( int index ) {
					if (!GamblerTalents.temptFate( hero, RESOURCES[index] )) return;
					hero.sprite.operate( hero.pos );
					finish( hero, 1f );
				}
			} ) );
		}
	}

	public static class RollTheDice extends ClassAbility {

		@Override
		public Talent talent() {
			return Talent.ROLL_THE_DICE;
		}

		@Override
		public int heroIcon() {
			return HeroIcon.ROLL_THE_DICE;
		}

		@Override
		public float cooldown( Hero hero ) {
			return GamblerTalents.fortuneCooldown( hero );
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", GamblerTalents.fortuneCount( Dungeon.hero ) );
		}

		@Override
		public void use( Hero hero ) {
			GamblerTalents.readFortune( hero );
			hero.sprite.operate( hero.pos );
			finish( hero, 1f );
		}
	}

	public static class BloodStakes extends ClassAbility {

		@Override
		public Talent talent() {
			return Talent.BLOOD_STAKES;
		}

		@Override
		public int heroIcon() {
			return HeroIcon.BLOOD_STAKES;
		}

		@Override
		public float cooldown( Hero hero ) {
			return GamblerTalents.bloodCooldown( hero );
		}

		@Override
		public boolean extraCan( Hero hero ) {
			return hero.buff( GamblerTalents.Wager.class ) == null;
		}

		@Override
		public String cannotText( Hero hero ) {
			return Messages.get( this, "cannot" );
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", GamblerTalents.BLOOD_TURNS, GamblerTalents.bloodGold( Dungeon.hero ),
					Math.round( GamblerTalents.BLOOD_LOSS * 100 ) );
		}

		@Override
		public void use( final Hero hero ) {
			selectCell( hero, new CellCallback() {
				@Override
				public void onCell( Integer cell ) {
					if (cell == null) return;
					Mob enemy = enemyAt( cell );
					if (enemy == null) {
						GLog.w( Messages.get( BloodStakes.this, "rejected_none" ) );
						return;
					}
					if (enemy.HP < enemy.HT) {
						rejected( BloodStakes.this );
						return;
					}
					Buff.affect( hero, GamblerTalents.Wager.class ).set( enemy );
					hero.sprite.zap( cell );
					finish( hero, 0f );
				}
			} );
		}
	}

	public static class MarkedCards extends ClassAbility {

		@Override
		public Talent talent() {
			return Talent.MARKED_CARDS;
		}

		@Override
		public int heroIcon() {
			return HeroIcon.MARKED_CARDS;
		}

		@Override
		public float cooldown( Hero hero ) {
			return GamblerTalents.peekCooldown( hero );
		}

		@Override
		public void use( final Hero hero ) {
			selectCell( hero, new CellCallback() {
				@Override
				public void onCell( Integer cell ) {
					if (cell == null) return;
					Heap heap = cell >= 0 && cell < Dungeon.level.length() ? Dungeon.level.heaps.get( cell ) : null;
					if (!GamblerTalents.isChest( heap )) {
						rejected( MarkedCards.this );
						return;
					}
					if (!Dungeon.level.heroFOV[cell]) {
						GLog.w( Messages.get( MarkedCards.this, "rejected_far" ) );
						return;
					}
					GamblerTalents.peekChest( hero, heap );
					hero.sprite.operate( cell );
					finish( hero, 1f );
				}
			} );
		}
	}

	public static class Switcheroo extends ClassAbility {

		@Override
		public Talent talent() {
			return Talent.SWITCHEROO;
		}

		@Override
		public int heroIcon() {
			return HeroIcon.SWITCHEROO;
		}

		@Override
		public float cooldown( Hero hero ) {
			return GamblerTalents.switchCooldown( hero );
		}

		@Override
		public boolean extraCan( Hero hero ) {
			ArrayList<Item> carried = new ArrayList<>();
			for (Item item : hero.belongings) carried.add( item );
			for (Item a : carried) {
				for (Item b : carried) {
					if (GamblerTalents.sameKind( a, b )) return true;
				}
			}
			return false;
		}

		@Override
		public String cannotText( Hero hero ) {
			return Messages.get( this, "cannot" );
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", Messages.decimalFormat( "#.#", GamblerTalents.switchChance( Dungeon.hero ) * 100 ) );
		}

		@Override
		public void use( final Hero hero ) {
			selectItem( hero, new ItemFilter() {
				@Override
				public boolean accepts( Item item ) {
					return GamblerTalents.switchable( item );
				}
			}, new ItemCallback() {
				@Override
				public void onItem( final Item first ) {
					if (first == null) return;
					selectItem( hero, "prompt_second", new ItemFilter() {
						@Override
						public boolean accepts( Item item ) {
							return GamblerTalents.sameKind( first, item );
						}
					}, new ItemCallback() {
						@Override
						public void onItem( Item second ) {
							if (second == null) return;
							if (!GamblerTalents.switcheroo( hero, first, second )) {
								rejected( Switcheroo.this );
								return;
							}
							hero.sprite.operate( hero.pos );
							finish( hero, 1f );
						}
					} );
				}
			} );
		}
	}

	public static class Fold extends ClassAbility {

		@Override
		public Talent talent() {
			return Talent.FOLD;
		}

		@Override
		public int heroIcon() {
			return HeroIcon.FOLD;
		}

		@Override
		public float cooldown( Hero hero ) {
			return GamblerTalents.STEP_BACK_COOLDOWN;
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", GamblerTalents.stepBackRange( Dungeon.hero ), Math.round( GamblerTalents.stepBackTurns( Dungeon.hero ) ) );
		}

		@Override
		public void use( final Hero hero ) {
			selectCell( hero, new CellCallback() {
				@Override
				public void onCell( Integer cell ) {
					if (cell == null) return;
					String rejection = GamblerTalents.stepBackRejection( hero, cell );
					if (rejection != null) {
						GLog.w( rejection.equals( GamblerTalents.FIGHT_ZONE ) ? FightZone.leaveText()
								: Messages.get( Fold.this, rejection, GamblerTalents.stepBackRange( hero ) ) );
						return;
					}
					GamblerTalents.stepBack( hero, cell );
					finish( hero, 1f );
				}
			} );
		}
	}

	public static class Renegotiate extends ClassAbility {

		@Override
		public Talent talent() {
			return Talent.RENEGOTIATE;
		}

		@Override
		public int heroIcon() {
			return HeroIcon.RENEGOTIATE;
		}

		@Override
		public float cooldown( Hero hero ) {
			return GamblerTalents.renegotiateCooldown( hero );
		}

		@Override
		public boolean extraCan( Hero hero ) {
			return GamblerTalents.canRenegotiate();
		}

		@Override
		public String cannotText( Hero hero ) {
			return Messages.get( this, "cannot" );
		}

		@Override
		public void use( Hero hero ) {
			GamblerTalents.renegotiate();
			hero.sprite.operate( hero.pos );
			finish( hero, 1f );
		}
	}

	public static class BoldBet extends ClassAbility {

		@Override
		public Talent talent() {
			return Talent.BOLD_BET;
		}

		@Override
		public int heroIcon() {
			return HeroIcon.BOLD_BET;
		}

		private static boolean explored() {
			return Dungeon.depth + 1 <= Statistics.deepestFloor;
		}

		private static Item known( Hero hero, Class<? extends Item> cls ) {
			Item item = hero.belongings.getItem( cls );
			if (item == null) return null;
			boolean known = item instanceof dev.catailog.vanisheddungeon.items.scrolls.Scroll
					? ((dev.catailog.vanisheddungeon.items.scrolls.Scroll) item).isKnown()
					: item instanceof dev.catailog.vanisheddungeon.items.potions.Potion && ((dev.catailog.vanisheddungeon.items.potions.Potion) item).isKnown();
			return known ? item : null;
		}

		@Override
		public boolean extraCan( Hero hero ) {
			return hero.buff( GamblerTalents.BoldBet.class ) == null && Dungeon.branch == 0 && !explored() && !Dungeon.bossLevel( Dungeon.depth + 1 )
					&& (Dungeon.gold > 0 || known( hero, ScrollOfUpgrade.class ) != null || known( hero, PotionOfStrength.class ) != null);
		}

		@Override
		public String cannotText( Hero hero ) {
			GamblerTalents.BoldBet active = hero.buff( GamblerTalents.BoldBet.class );
			if (active != null) return Messages.get( this, "cannot_active", active.vowText() );
			if (Dungeon.branch != 0) return Messages.get( this, "cannot_branch" );
			if (explored()) return Messages.get( this, "cannot_explored" );
			if (Dungeon.bossLevel( Dungeon.depth + 1 )) return Messages.get( this, "cannot_boss" );
			return Messages.get( this, "cannot_nothing" );
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", Math.round( GamblerTalents.boldGold( Dungeon.hero ) * 100 ),
					Math.round( GamblerTalents.boldItem( Dungeon.hero ) * 100 ) );
		}

		@Override
		public void use( final Hero hero ) {
			final ArrayList<Integer> kinds = new ArrayList<>();
			ArrayList<Image> icons = new ArrayList<>();
			ArrayList<String> names = new ArrayList<>();
			if (Dungeon.gold > 0) {
				kinds.add( GamblerTalents.BoldBet.GOLD );
				icons.add( Icons.COIN_SML.get() );
				names.add( Messages.get( GamblerTalents.class, "res_gold" ) );
			}
			Item upgrades = known( hero, ScrollOfUpgrade.class );
			if (upgrades != null) {
				kinds.add( GamblerTalents.BoldBet.UPGRADE );
				icons.add( new ItemSprite( upgrades ) );
				names.add( upgrades.name() );
			}
			Item strength = known( hero, PotionOfStrength.class );
			if (strength != null) {
				kinds.add( GamblerTalents.BoldBet.STRENGTH );
				icons.add( new ItemSprite( strength ) );
				names.add( strength.name() );
			}
			GameScene.show( new WndIconChoice( new HeroIcon( this ), Messages.titleCase( name() ), Messages.get( this, "choose" ),
					icons.toArray( new Image[0] ), names.toArray( new String[0] ), new WndIconChoice.Chosen() {
				@Override
				public void onChosen( int index ) {
					vow( hero, kinds.get( index ) );
				}
			} ) );
		}

		private void vow( Hero hero, int kind ) {
			int amount;
			if (kind == GamblerTalents.BoldBet.GOLD) {
				amount = Dungeon.gold;
				Dungeon.gold = 0;
				Item.updateQuickslot();
			} else {
				Item put = known( hero, kind == GamblerTalents.BoldBet.UPGRADE ? ScrollOfUpgrade.class : PotionOfStrength.class );
				amount = 1;
				put.detach( hero.belongings.backpack );
			}
			Buff.affect( hero, GamblerTalents.BoldBet.class ).set( kind, amount, Dungeon.depth );
			hero.sprite.operate( hero.pos );
			finish( hero, 0f );
		}
	}

	public static class DepositAbility extends ClassAbility {

		@Override
		public Talent talent() {
			return Talent.DEPOSIT;
		}

		@Override
		public int heroIcon() {
			return HeroIcon.DEPOSIT;
		}

		@Override
		public boolean extraCan( Hero hero ) {
			return GamblerTalents.canDeposit( hero );
		}

		@Override
		public String cannotText( Hero hero ) {
			if (hero.buff( GamblerTalents.Deposit.class ) != null) return Messages.get( this, "cannot_active" );
			if (!GamblerTalents.shopCheck.test( hero )) return Messages.get( this, "cannot_shop" );
			return Messages.get( this, "cannot_gold" );
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", Math.round( GamblerTalents.depositInterest( Dungeon.hero ) * 100 ) );
		}

		@Override
		public void use( final Hero hero ) {
			final int most = Dungeon.gold;
			GameScene.show( new WndTextInput( Messages.titleCase( name() ), Messages.get( this, "choose_amount", most ),
					Integer.toString( most ), 9, false, Messages.get( this, "go" ), Messages.get( this, "cancel" ) ) {
				@Override
				public void onSelect( boolean positive, String text ) {
					if (!positive) return;
					int amount;
					try {
						amount = Integer.parseInt( text.trim() );
					} catch (NumberFormatException e) {
						amount = 0;
					}
					if (!GamblerTalents.deposit( hero, amount )) {
						GLog.w( Messages.get( DepositAbility.this, "rejected", most ) );
						return;
					}
					hero.sprite.operate( hero.pos );
					finish( hero, 1f );
				}
			} );
		}
	}
}
