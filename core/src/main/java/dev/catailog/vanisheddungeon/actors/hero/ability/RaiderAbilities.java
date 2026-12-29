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

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Actor;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.Drag;
import dev.catailog.vanisheddungeon.actors.buffs.HarpoonRopes;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.HeroMastery;
import dev.catailog.vanisheddungeon.actors.hero.PirateTalents;
import dev.catailog.vanisheddungeon.actors.hero.RaiderTalents;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.PirateFlag;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.scrolls.ScrollOfTeleportation;
import dev.catailog.vanisheddungeon.levels.FightZone;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.ui.HeroIcon;
import dev.catailog.vanisheddungeon.utils.GLog;
import dev.catailog.vanisheddungeon.windows.WndPirateCrew;
import com.watabou.utils.Callback;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

public class RaiderAbilities {

	private RaiderAbilities() {
	}

	static void addTo( ArrayList<ClassAbility> list ) {
		list.add( new Board() );
		list.add( new PlantFlag() );
		list.add( new OutfitCrew() );
	}

	//goal 옆에서 영웅이 끌려가 설 가장 가까운 칸. 없으면 까닭을 적고 -1
	private static int landingBeside( Hero hero, int goal, HarpoonSpell spell ) {
		ArrayList<Integer> cells = new ArrayList<>();
		boolean fightHolds = false;
		for (int offset : PathFinder.NEIGHBOURS8) {
			int cell = goal + offset;
			if (!Dungeon.level.insideMap( cell ) || !Dungeon.level.passable[cell] || Actor.findChar( cell ) != null) continue;
			if (FightZone.keepsIn( hero, cell )) fightHolds = true;
			else cells.add( cell );
		}
		cells.sort( ( a, b ) -> Float.compare( Dungeon.level.trueDistance( hero.pos, a ), Dungeon.level.trueDistance( hero.pos, b ) ) );
		for (int cell : cells) {
			if (ScrollOfTeleportation.canReach( hero, cell )) return cell;
		}
		if (cells.isEmpty() && fightHolds) GLog.w( FightZone.leaveText() );
		else                               spell.rejected();
		return -1;
	}

	private static void flyTo( Hero hero, int cell, Callback landed ) {
		Sample.INSTANCE.play( Assets.Sounds.CHAINS );
		Drag.pull( hero, cell, PirateTalents.TILE_TIME * Dungeon.level.distance( hero.pos, cell ), landed );
	}

	public static class Board extends HarpoonSpell {

		@Override
		public int heroIcon() {
			return HeroIcon.BOARDING;
		}

		@Override
		public Talent talent() {
			return Talent.BOARDING;
		}

		@Override
		public float cooldown( Hero hero ) {
			return RaiderTalents.boardingCooldown( hero );
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", Math.round( RaiderTalents.boardingCooldown( Dungeon.hero ) ) );
		}

		@Override
		public boolean extraCan( Hero hero ) {
			return HarpoonRopes.stuckFoe( hero ) != null && !hero.rooted;
		}

		@Override
		public String cannotText( Hero hero ) {
			return Messages.get( this, HarpoonRopes.stuckFoe( hero ) == null ? "nothing" : "rooted" );
		}

		@Override
		public void use( Hero hero ) {
			Char enemy = HarpoonRopes.stuckFoe( hero );
			if (Dungeon.level.adjacent( hero.pos, enemy.pos )) {
				GLog.w( Messages.get( this, "beside" ) );
				return;
			}
			int to = landingBeside( hero, enemy.pos, this );
			if (to == -1) return;
			hero.busy();
			hero.sprite.turnTo( hero.pos, enemy.pos );
			//밧줄이 이어진 채 날아가 닿은 자리에서 뽑는다
			flyTo( hero, to, () -> PirateTalents.pullAll( hero, false ) );
			finish( hero, 1f );
		}
	}

	public static class PlantFlag extends HarpoonSpell {

		@Override
		public int heroIcon() {
			return HeroIcon.PLANT_FLAG;
		}

		@Override
		public HeroMastery mastery() {
			return HeroMastery.BLACK_FLAG;
		}

		@Override
		public float cooldown( Hero hero ) {
			return RaiderTalents.FLAG_COOLDOWN;
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", RaiderTalents.FLAG_RANGE, Dungeon.hero == null ? 0 : RaiderTalents.crewSize( Dungeon.hero ), RaiderTalents.crewReach( Dungeon.hero ), Math.round( RaiderTalents.FLAG_TURNS ), Math.round( RaiderTalents.FLAG_COOLDOWN ) );
		}

		@Override
		protected boolean needsHarpoon() {
			return false;
		}

		//대기는 깃발이 사라질 때 FlagPlanted가 시작한다
		@Override
		public boolean extraCan( Hero hero ) {
			return PirateFlag.standing( hero ) == null;
		}

		@Override
		public String cannotText( Hero hero ) {
			return Messages.get( this, "standing" );
		}

		@Override
		public void use( Hero hero ) {
			selectCell( hero, cell -> {
				if (cell == null || cell == hero.pos || !seen( hero, cell )) return;
				if (Dungeon.level.distance( hero.pos, cell ) > RaiderTalents.FLAG_RANGE) {
					GLog.w( Messages.get( this, "too_far" ) );
					return;
				}
				if (!Dungeon.level.passable[cell] || Dungeon.level.solid[cell] || Actor.findChar( cell ) != null) {
					rejected();
					return;
				}
				hero.busy();
				hero.sprite.zap( cell );
				Sample.INSTANCE.play( Assets.Sounds.HIT_CRUSH );
				RaiderTalents.plantFlag( hero, cell );
				Item.updateQuickslot();
				hero.spendAndNext( 1f );
			} );
		}
	}

	public static class OutfitCrew extends HarpoonSpell {

		@Override
		public int heroIcon() {
			return HeroIcon.ARM_THE_CREW;
		}

		@Override
		public Talent talent() {
			return Talent.ARM_THE_CREW;
		}

		@Override
		protected boolean needsHarpoon() {
			return false;
		}

		@Override
		public void use( Hero hero ) {
			GameScene.show( new WndPirateCrew() );
		}
	}
}
