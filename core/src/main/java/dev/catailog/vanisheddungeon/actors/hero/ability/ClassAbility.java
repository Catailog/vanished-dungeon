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

import dev.catailog.vanisheddungeon.actors.buffs.AbilityCooldown;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.HeroMastery;
import dev.catailog.vanisheddungeon.actors.hero.QuickCast;
import dev.catailog.vanisheddungeon.actors.hero.Talent;
import dev.catailog.vanisheddungeon.items.ClassTool;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.items.bags.Bag;
import dev.catailog.vanisheddungeon.levels.ColosseumLevel;
import dev.catailog.vanisheddungeon.mechanics.Ballistica;
import dev.catailog.vanisheddungeon.messages.Messages;
import dev.catailog.vanisheddungeon.scenes.CellSelector;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.windows.WndBag;

public abstract class ClassAbility implements QuickCast {

	public abstract Talent talent();

	//특성이 아니라 초월 자체가 주는 능력이면 그 초월
	public HeroMastery mastery() {
		return null;
	}

	@Override
	public int quickIcon() {
		return heroIcon();
	}

	@Override
	public void quickCast( Hero hero ) {
		ClassTool.useAbility( this, hero );
	}

	@Override
	public ClassAbility current( Hero hero ) {
		return this;
	}

	public float cooldown( Hero hero ) {
		return 0f;
	}

	//아이템, 금화, 충전량을 얻거나 아이템을 바꾸는 능력인지. 보스전을 끌어 충전이 멈춘 동안 대기 시간도 멈춘다
	public abstract boolean gains();

	public int icon() {
		return talent() == null || talent().hasBlankIcon() ? -1 : talent().icon();
	}

	public int tier() {
		if (mastery() != null) return 4;
		return talent() == null ? 1 : talent().abilityTier();
	}

	public int heroIcon() {
		return -1;
	}

	public String cannotText( Hero hero ) {
		return null;
	}

	public boolean extraCan( Hero hero ) {
		return true;
	}

	public abstract void use( Hero hero );

	public String name() {
		return Messages.get( this, "name" );
	}

	public String desc() {
		return Messages.get( this, "desc" );
	}

	public String shortDesc() {
		return Messages.get( this, "short_desc" );
	}

	public final boolean unlocked( Hero hero ) {
		if (mastery() != null) return hero.mastery == mastery() && hero.buff( ColosseumLevel.Contender.class ) == null;
		return talent() == null || hero.hasTalent( talent() );
	}

	public final float remaining( Hero hero ) {
		AbilityCooldown cd = AbilityCooldown.of( hero, this );
		return cd == null ? 0f : cd.cooldown();
	}

	@Override
	public String badge( Hero hero ) {
		AbilityCooldown cd = unlocked( hero ) ? AbilityCooldown.of( hero, this ) : null;
		return cd == null ? null : QuickCast.turnsBadge( cd );
	}

	public final boolean ready( Hero hero ) {
		return unlocked( hero ) && hasTool( hero ) && remaining( hero ) <= 0f && extraCan( hero );
	}

	//이 능력을 쓰는 데 있어야 하는 도구. 사검사의 마검 기술은 든 마검이다
	public boolean hasTool( Hero hero ) {
		return hero.belongings.getItem( ClassTool.class ) != null;
	}

	public String missingToolText( Hero hero ) {
		return QuickCast.missingToolText( hero, ClassTool.class,
				QuickCast.needToolText( this, Messages.get( ClassTool.class, "name_" + hero.heroClass.name().toLowerCase() ) ) );
	}

	protected final void finish( Hero hero, float turns ) {
		float cd = cooldown( hero );
		if (cd > 0f) AbilityCooldown.start( hero, this, cd );
		Item.updateQuickslot();
		if (turns > 0f) {
			hero.spendAndNext( turns );
		} else {
			hero.next();
		}
	}

	//날아가는 것이 있으면 궤적 미리보기에 그릴 길. 없으면 null
	protected Ballistica trajectory( Hero hero, int target ) {
		return null;
	}

	//trajectory를 돌려주는 능력인지
	protected boolean flies() {
		return false;
	}

	//그 길에서 몇째 칸까지 닿는지
	protected int trajectoryReach( Hero hero ) {
		return Integer.MAX_VALUE;
	}

	//그 길로 날아가 꽂히는 벽. 꽂히지 않으면 -1
	protected int trajectoryWall( Ballistica path, int target ) {
		return -1;
	}

	protected final void selectCell( final Hero hero, final CellCallback callback ) {
		GameScene.selectCell( new CellSelector.Listener() {
			@Override
			public void onSelect( Integer cell ) {
				callback.onCell( cell );
			}

			@Override
			public String prompt() {
				return Messages.get( ClassAbility.this, "prompt" );
			}

			@Override
			public Ballistica trajectory( int target ) {
				return ClassAbility.this.trajectory( hero, target );
			}

			@Override
			public String fireLabel() {
				return flies() ? name() : null;
			}

			@Override
			public int trajectoryReach( Ballistica path ) {
				return ClassAbility.this.trajectoryReach( hero );
			}

			@Override
			public int trajectoryWall( Ballistica path, int target ) {
				return ClassAbility.this.trajectoryWall( path, target );
			}

			@Override
			public boolean usesOwnCell() {
				return false;
			}
		} );
	}

	protected final void selectItem( Hero hero, final ItemFilter filter, final ItemCallback callback ) {
		selectItem( hero, "prompt", filter, callback );
	}

	protected final void selectItem( Hero hero, final String promptKey, final ItemFilter filter, final ItemCallback callback ) {
		GameScene.selectItem( new WndBag.ItemSelector() {
			@Override
			public String textPrompt() {
				return Messages.get( ClassAbility.this, promptKey );
			}

			@Override
			public Class<? extends Bag> preferredBag() {
				return null;
			}

			@Override
			public boolean itemSelectable( Item item ) {
				return filter.accepts( item );
			}

			@Override
			public void onSelect( Item item ) {
				callback.onItem( item );
			}
		} );
	}

	public interface ItemFilter {
		boolean accepts( Item item );
	}

	public interface ItemCallback {
		void onItem( Item item );
	}

	public interface CellCallback {
		void onCell( Integer cell );
	}
}
