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
import dev.catailog.vanisheddungeon.actors.hero.HarpoonerTalents;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.PirateTalents;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.items.weapon.missiles.HarpoonShot;
import dev.catailog.vanisheddungeon.mechanics.Ballistica;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.ui.HeroIcon;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

public class HarpoonerAbilities {

	private HarpoonerAbilities() {
	}

	interface Done {
		void call( float turns );
	}

	//겨눠 쏘는 모든 주문이 거치는 자리. 꿰뚫기, 작살 다발, 되감아 쏘기는 여기서 걸린다. done에는 쓴 턴 수를 준다
	static void shoot( Hero hero, int cell, HarpoonShot shot, Done done ) {
		final float turns = HarpoonerTalents.shotIsFree( hero ) ? 0f : 1f;
		Char front = HarpoonerTalents.pierced( hero, cell );
		Char main = front != null ? HarpoonerTalents.behind( hero, cell, front )
				: Actor.findChar( new Ballistica( hero.pos, cell, Ballistica.PROJECTILE ).collisionPos );
		ArrayList<Char> others = HarpoonerTalents.bundled( hero, main );

		final int[] flying = { 1 + others.size() };
		PirateTalents.Landed landed = ( target, hit ) -> {
			if (--flying[0] == 0) done.call( turns );
		};
		if (front != null) {
			PirateTalents.pierce( hero, front, HarpoonShot.of( HarpoonerTalents.piercingPower( hero ), false ), main.pos, shot, 1f, landed );
		} else {
			PirateTalents.shoot( hero, cell, shot, 1f, landed );
		}
		float power = HarpoonerTalents.bundlePower( hero );
		for (Char other : others) {
			HarpoonShot along = HarpoonShot.of( power, false );
			along.second = shot.second;
			PirateTalents.shoot( hero, other.pos, along, power, landed );
		}
	}

	static void addTo( ArrayList<ClassAbility> list ) {
		list.add( new EbbTide() );
		list.add( new AbyssalFang() );
		list.add( new SecondHarpoon() );
		list.add( new HarpoonVolley() );
	}

	private abstract static class AimedHarpoon extends HarpoonSpell {

		@Override
		public boolean aims() {
			return true;
		}

		@Override
		protected boolean flies() {
			return true;
		}

		@Override
		protected Ballistica trajectory( Hero hero, int target ) {
			return HarpoonerTalents.shotPath( hero, target );
		}

		protected float power( Hero hero ) {
			return 1f;
		}

		//모든 작살이 닿은 뒤, 턴을 쓰기 전
		protected void landed( Hero hero, int cell ) {
		}

		@Override
		public void use( final Hero hero ) {
			selectCell( hero, picked -> {
				if (picked == null || picked == hero.pos) return;
				int cell = PirateTalents.wallFace( hero, picked );
				if (!seen( hero, cell )) return;
				HarpoonShot shot = HarpoonShot.of( power( hero ), false );
				shot.second = whileStuck();
				shoot( hero, cell, shot, turns -> {
					landed( hero, cell );
					finish( hero, turns );
				} );
			} );
		}
	}

	public static class EbbTide extends AimedHarpoon {

		@Override
		public int heroIcon() {
			return HeroIcon.EBB_TIDE;
		}

		@Override
		public Talent talent() {
			return Talent.EBB_TIDE;
		}

		@Override
		public float cooldown( Hero hero ) {
			return HarpoonerTalents.ebbCooldown( hero );
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", Math.round( cooldown( Dungeon.hero ) ) );
		}

		@Override
		protected void landed( Hero hero, int cell ) {
			int back = HarpoonerTalents.recoilCell( hero, cell );
			if (back != -1) Drag.pull( hero, back, PirateTalents.TILE_TIME, null );
		}
	}

	public static class AbyssalFang extends AimedHarpoon {

		@Override
		public int heroIcon() {
			return HeroIcon.ABYSSAL_FANG;
		}

		@Override
		public Talent talent() {
			return Talent.ABYSSAL_FANG;
		}

		@Override
		public float cooldown( Hero hero ) {
			return HarpoonerTalents.FANG_COOLDOWN;
		}

		@Override
		protected float power( Hero hero ) {
			return HarpoonerTalents.fangPower( hero );
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", Math.round( 100 * power( Dungeon.hero ) ), Math.round( HarpoonerTalents.FANG_COOLDOWN ) );
		}
	}

	public static class SecondHarpoon extends AimedHarpoon {

		@Override
		public int heroIcon() {
			return HeroIcon.SECOND_HARPOON;
		}

		@Override
		public Talent talent() {
			return Talent.SECOND_HARPOON;
		}

		@Override
		protected boolean whileStuck() {
			return true;
		}

		@Override
		public float cooldown( Hero hero ) {
			return HarpoonerTalents.secondCooldown( hero );
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", Math.round( cooldown( Dungeon.hero ) ) );
		}
	}

	public static class HarpoonVolley extends HarpoonSpell {

		@Override
		public int heroIcon() {
			return HeroIcon.HARPOON_VOLLEY;
		}

		@Override
		public Talent talent() {
			return Talent.HARPOON_VOLLEY;
		}

		@Override
		protected boolean whileStuck() {
			return true;
		}

		@Override
		public float cooldown( Hero hero ) {
			return HarpoonerTalents.VOLLEY_COOLDOWN;
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", Math.round( 100 * HarpoonerTalents.volleyPower( Dungeon.hero ) ), Math.round( HarpoonerTalents.VOLLEY_COOLDOWN ) );
		}

		@Override
		public void use( final Hero hero ) {
			final ArrayList<Char> targets = HarpoonerTalents.volleyTargets( hero );
			if (targets.isEmpty()) {
				rejected();
				return;
			}
			hero.busy();
			hero.sprite.operate( hero.pos );
			Sample.INSTANCE.play( Assets.Sounds.ATK_CROSSBOW, 1f, 0.8f );
			final int[] flying = { targets.size() };
			for (Char target : targets) {
				PirateTalents.fling( hero, hero.sprite.center(), target.sprite.center(), new HarpoonShot(), () -> {
					if (--flying[0] > 0) return;
					HarpoonerTalents.volley( hero, targets );
					Sample.INSTANCE.play( Assets.Sounds.CHAINS, 1f, 1.2f );
					finish( hero, 1f );
				} );
			}
		}
	}
}
