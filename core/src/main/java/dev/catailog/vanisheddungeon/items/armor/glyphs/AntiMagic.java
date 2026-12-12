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

package dev.catailog.vanisheddungeon.items.armor.glyphs;

import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.buffs.Charm;
import dev.catailog.vanisheddungeon.actors.buffs.Degrade;
import dev.catailog.vanisheddungeon.actors.buffs.Hex;
import dev.catailog.vanisheddungeon.actors.buffs.MagicalSleep;
import dev.catailog.vanisheddungeon.actors.buffs.Vulnerable;
import dev.catailog.vanisheddungeon.actors.buffs.Weakness;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.actors.hero.abilities.duelist.ElementalStrike;
import dev.catailog.vanisheddungeon.actors.hero.abilities.mage.ElementalBlast;
import dev.catailog.vanisheddungeon.actors.hero.abilities.mage.WarpBeacon;
import dev.catailog.vanisheddungeon.actors.hero.gravekeeper.SoulPurge;
import dev.catailog.vanisheddungeon.actors.hero.spells.GuidingLight;
import dev.catailog.vanisheddungeon.actors.hero.spells.HolyLance;
import dev.catailog.vanisheddungeon.actors.hero.spells.HolyWeapon;
import dev.catailog.vanisheddungeon.actors.hero.spells.Judgement;
import dev.catailog.vanisheddungeon.actors.hero.spells.Smite;
import dev.catailog.vanisheddungeon.actors.hero.spells.Sunray;
import dev.catailog.vanisheddungeon.actors.mobs.CrystalWisp;
import dev.catailog.vanisheddungeon.actors.mobs.DM100;
import dev.catailog.vanisheddungeon.actors.mobs.EarthenTotemist;
import dev.catailog.vanisheddungeon.actors.mobs.Eye;
import dev.catailog.vanisheddungeon.actors.mobs.Moirai;
import dev.catailog.vanisheddungeon.actors.mobs.Searchlight;
import dev.catailog.vanisheddungeon.actors.mobs.Shaman;
import dev.catailog.vanisheddungeon.actors.mobs.Sisyphus;
import dev.catailog.vanisheddungeon.actors.mobs.Aion;
import dev.catailog.vanisheddungeon.actors.mobs.Warlock;
import dev.catailog.vanisheddungeon.actors.mobs.WatersacToad;
import dev.catailog.vanisheddungeon.actors.mobs.YogFist;
import dev.catailog.vanisheddungeon.items.armor.Armor;
import dev.catailog.vanisheddungeon.items.artifacts.BookOfTheDead;
import dev.catailog.vanisheddungeon.items.artifacts.ChaliceOfBlood;
import dev.catailog.vanisheddungeon.items.bombs.HolyBomb;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfRetribution;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfTeleportation;
import dev.catailog.vanisheddungeon.items.scrolls.exotic.ScrollOfPsionicBlast;
import dev.catailog.vanisheddungeon.items.wands.CursedWand;
import dev.catailog.vanisheddungeon.items.wands.WandOfBlastWave;
import dev.catailog.vanisheddungeon.items.wands.WandOfDisintegration;
import dev.catailog.vanisheddungeon.items.wands.WandOfFireblast;
import dev.catailog.vanisheddungeon.items.wands.WandOfFrost;
import dev.catailog.vanisheddungeon.items.wands.WandOfLightning;
import dev.catailog.vanisheddungeon.items.wands.WandOfLivingEarth;
import dev.catailog.vanisheddungeon.items.wands.WandOfMagicMissile;
import dev.catailog.vanisheddungeon.items.wands.WandOfPrismaticLight;
import dev.catailog.vanisheddungeon.items.wands.WandOfTransfusion;
import dev.catailog.vanisheddungeon.items.wands.WandOfWarding;
import dev.catailog.vanisheddungeon.items.weapon.enchantments.Blazing;
import dev.catailog.vanisheddungeon.items.weapon.enchantments.Crystal;
import dev.catailog.vanisheddungeon.items.weapon.enchantments.Grim;
import dev.catailog.vanisheddungeon.items.weapon.enchantments.Shocking;
import dev.catailog.vanisheddungeon.items.weapon.missiles.darts.HolyDart;
import dev.catailog.vanisheddungeon.levels.traps.DisintegrationTrap;
import dev.catailog.vanisheddungeon.levels.traps.GrimTrap;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import com.watabou.utils.Random;

import java.util.HashSet;

public class AntiMagic extends Armor.Glyph {

	private static ItemSprite.Glowing TEAL = new ItemSprite.Glowing( 0x88EEFF );
	
	public static final HashSet<Class> RESISTS = new HashSet<>();
	static {
		RESISTS.add( MagicalSleep.class );
		RESISTS.add( Charm.class );
		RESISTS.add( Weakness.class );
		RESISTS.add( Vulnerable.class );
		RESISTS.add( Hex.class );
		RESISTS.add( Degrade.class );
		
		RESISTS.add( DisintegrationTrap.class );
		RESISTS.add( GrimTrap.class );

		RESISTS.add( HolyBomb.HolyDamage.class );
		RESISTS.add( ScrollOfRetribution.class );
		RESISTS.add( ScrollOfPsionicBlast.class );
		RESISTS.add( ScrollOfTeleportation.class );
		RESISTS.add( HolyDart.class );

		RESISTS.add( GuidingLight.class );
		RESISTS.add( HolyWeapon.class );
		RESISTS.add( Sunray.class );
		RESISTS.add( HolyLance.class );
		RESISTS.add( Smite.class );
		RESISTS.add( Judgement.class );

		RESISTS.add( ElementalBlast.class );
		RESISTS.add( CursedWand.class );
		RESISTS.add( WandOfBlastWave.class );
		RESISTS.add( WandOfDisintegration.class );
		RESISTS.add( WandOfFireblast.class );
		RESISTS.add( WandOfFrost.class );
		RESISTS.add( WandOfLightning.class );
		RESISTS.add( WandOfLivingEarth.class );
		RESISTS.add( WandOfMagicMissile.class );
		RESISTS.add( WandOfPrismaticLight.class );
		RESISTS.add( WandOfTransfusion.class );
		RESISTS.add( WandOfWarding.Ward.class );

		RESISTS.add( ChaliceOfBlood.class );
		RESISTS.add( BookOfTheDead.class );
		RESISTS.add( SoulPurge.class );
		RESISTS.add( Talent.ChainOfCondemnationDamage.class );

		RESISTS.add( ElementalStrike.class );
		RESISTS.add( Blazing.class );
		RESISTS.add( Shocking.class );
		RESISTS.add( Crystal.class );
		RESISTS.add( Grim.class );

		RESISTS.add( WarpBeacon.class );
		
		RESISTS.add( DM100.LightningBolt.class );
		RESISTS.add( Shaman.EarthenBolt.class );
		RESISTS.add( EarthenTotemist.EarthenFist.class );
		RESISTS.add( CrystalWisp.LightBeam.class );
		RESISTS.add( Searchlight.LightBeam.class );
		RESISTS.add( Warlock.DarkBolt.class );
		RESISTS.add( Aion.TimeEcho.class );
		RESISTS.add( Moirai.FateMagic.class );
		RESISTS.add( Sisyphus.Grasp.class );
		RESISTS.add( Eye.DeathGaze.class );
		RESISTS.add( WatersacToad.Croak.class );
		RESISTS.add( YogFist.BrightFist.LightBeam.class );
		RESISTS.add( YogFist.DarkFist.DarkBolt.class );
	}
	
	@Override
	public int proc(Armor armor, Char attacker, Char defender, int damage) {
		//no proc effect, triggers in Char.damage
		return damage;
	}
	
	public static int drRoll( Char owner, int level ){
		if (level == -1){
			return 0;
		} else {
			return Random.NormalIntRange(
					Math.round(level * genericProcChanceMultiplier(owner)),
					Math.round((3 + (level * 1.5f)) * genericProcChanceMultiplier(owner)));
		}
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return TEAL;
	}

}