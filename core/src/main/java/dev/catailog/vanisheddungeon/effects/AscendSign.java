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

package dev.catailog.vanisheddungeon.effects;

import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.PointF;
import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.HeroMastery;
import dev.catailog.vanisheddungeon.actors.hero.HeroSubClass;
import dev.catailog.vanisheddungeon.actors.hero.abilities.ArmorAbility;
import dev.catailog.vanisheddungeon.effects.particles.ChallengeParticle;
import dev.catailog.vanisheddungeon.effects.particles.RainbowParticle;
import dev.catailog.vanisheddungeon.effects.particles.ShadowParticle;
import dev.catailog.vanisheddungeon.effects.particles.SmokeParticle;
import dev.catailog.vanisheddungeon.effects.particles.SoulParticle;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import dev.catailog.vanisheddungeon.sprites.CharSprite;
import dev.catailog.vanisheddungeon.sprites.ItemSprite;
import dev.catailog.vanisheddungeon.ui.HeroIcon;

//가면이나 왕관이 몸의 제자리로 다가와 씌워지고, 고른 길의 문양이 떠오른다
public class AscendSign extends Group {

	//아이템마다 씌워지는 자리. 가로 자리는 바라보는 쪽이 양수, 세로 자리는 영웅 그림의 맨 위부터
	public enum Wear {
		HAT( 1, 2.5f, 0, -14, 1, -45, false ),
		CROWN( 1.5f, 0, 0, -14, 0.75f, 0, false ),
		//그림이 왼쪽을 보고 있어 오른쪽을 볼 때 뒤집음
		MASK( 1.5f, 3.5f, 12, -2, 0.85f, 0, true ),
		CHEST( 1, 9.5f, 12, 0, 0.45f, 0, false );

		private final float x, y, fromX, fromY, scale, tilt;
		private final boolean facesLeft;

		Wear( float x, float y, float fromX, float fromY, float scale, float tilt, boolean facesLeft ) {
			this.x = x;
			this.y = y;
			this.fromX = fromX;
			this.fromY = fromY;
			this.scale = scale;
			this.tilt = tilt;
			this.facesLeft = facesLeft;
		}
	}

	//다가오는 때, 씌워진 때, 문양이 다 떠오른 때, 끝
	private static final float DROP = 0.6f, WORN = 1.1f, RISEN = 1.7f, HELD = 2.4f, END = 2.9f;
	private static final int GLINTS = 8, SPARKS = 16;
	//문양 둘레로 불티가 피어나는 너비의 절반
	private static final int SPREAD = 11;

	private final MovieClip hero;
	private final Image worn, emblem;
	private final Emitter.Factory sparks;
	private final Wear wear;
	private float time = 0;
	private boolean crowned = false, shown = false;

	public AscendSign( MovieClip hero, Item item, Wear wear, HeroMastery way ) {
		this( hero, item, wear, way.icon(), sparks( way.parentSubClass() ) );
	}

	private AscendSign( MovieClip hero, Item item, Wear wear, int icon, Emitter.Factory sparks ) {
		this.hero = hero;
		this.wear = wear;
		this.sparks = sparks;
		//아이템 그림 속 삿갓은 비스듬해, 바로 쓴 그림을 기울였다가 세움
		worn = wear == Wear.HAT ? new Image( Assets.Effects.WORN_HAT ) : new Image( new ItemSprite( item ) );
		worn.origin.set( worn.width / 2, worn.height / 2 );
		add( worn );
		emblem = icon < 0 ? null : new HeroIcon( icon );
		if (emblem != null) {
			emblem.origin.set( emblem.width / 2, emblem.height / 2 );
			add( emblem );
		}
		if (hero instanceof CharSprite) ((CharSprite) hero).holdIdle( END );
		place();
	}

	public static void show( CharSprite hero, Item item, Wear wear, HeroSubClass way ) {
		if (EffectLook.classic()) EffectLook.ascend( hero, false );
		else GameScene.effectGroup( new AscendSign( hero, item, wear, way.icon(), sparks( way ) ) );
	}

	public static void show( CharSprite hero, Item item, Wear wear, HeroMastery way ) {
		if (EffectLook.classic()) EffectLook.ascend( hero, false );
		else GameScene.effectGroup( new AscendSign( hero, item, wear, way ) );
	}

	//갑옷의 힘을 얻을 때. 고른 힘의 문양이 없으면 지금 걷는 길의 문양이 뜸
	public static void show( Hero hero, Item crown, ArmorAbility ability ) {
		if (EffectLook.classic()) {
			EffectLook.ascend( hero.sprite, true );
			return;
		}
		boolean mastered = hero.mastery != null && hero.mastery != HeroMastery.NONE;
		int icon = ability != null ? ability.icon() : mastered ? hero.mastery.icon() : hero.subClass.icon();
		GameScene.effectGroup( new AscendSign( hero.sprite, crown, Wear.CROWN, icon == HeroIcon.NONE ? -1 : icon, sparks( hero.subClass ) ) );
	}

	private static Emitter.Factory sparks( HeroSubClass way ) {
		switch (way) {
			case EXECUTIONER:   return ChallengeParticle.FACTORY;
			case ERODED:        return ShadowParticle.UP;
			case SEAL_KNIGHT:   return Speck.factory( Speck.BLUE_GLEAM );
			case NIGHTWALKER:   return SmokeParticle.FACTORY;
			case CUTTHROAT:     return Speck.factory( Speck.RED_GLEAM );
			case THRALLMASTER:  return Speck.factory( Speck.BONE );
			case MEDIUM:        return SoulParticle.FACTORY;
			case HIGH_ROLLER:   return Speck.factory( Speck.COIN );
			case CARD_SHARP:    return RainbowParticle.BURST;
			case HARPOONER:     return Speck.factory( Speck.BUBBLE );
			case RAIDER:        return Speck.factory( Speck.EVOKE );
			default:            return Speck.factory( Speck.STAR );
		}
	}

	private static float ease( float p ) {
		p = Math.max( 0, Math.min( 1, p ) );
		return p * p * (3 - 2 * p);
	}

	private Emitter emitter( float x, float y, float width, float height ) {
		Emitter emitter = hero instanceof CharSprite ? ((CharSprite) hero).emitter() : (Emitter) hero.parent.add( new Emitter() );
		emitter.pos( x, y, width, height );
		return emitter;
	}

	private void place() {
		PointF center = hero.center();
		float drop = ease( time / DROP );
		int ahead = hero.flipHorizontal ? -1 : 1;
		worn.flipHorizontal = wear.facesLeft && !hero.flipHorizontal;
		worn.frame( worn.frame() );
		worn.scale.set( 1 + (wear.scale - 1) * drop );
		worn.angle = wear.tilt * (1 - drop);
		worn.point( new PointF(
				center.x + ahead * (wear.x + wear.fromX * (1 - drop)) - worn.width / 2,
				hero.y + wear.y + wear.fromY * (1 - drop) - worn.height / 2 ) );
		worn.alpha( Math.min( 1, time / DROP * 1.5f ) * (1 - ease( (time - WORN) / (RISEN - WORN) )) );
		if (emblem == null) return;
		float rise = ease( (time - WORN) / (RISEN - WORN) );
		emblem.scale.set( 0.4f + 0.6f * rise );
		emblem.point( new PointF( center.x - emblem.width / 2, hero.y - 2 - 10 * rise - emblem.height / 2 ) );
		emblem.alpha( rise * (1 - ease( (time - HELD) / (END - HELD) )) );
	}

	@Override
	public void update() {
		super.update();
		time += Game.elapsed;
		if (time > END || hero.parent == null) {
			killAndErase();
			return;
		}
		visible = hero.visible;
		if (!crowned && time >= DROP) {
			crowned = true;
			emitter( hero.x, hero.y, hero.width(), hero.height() ).burst( Speck.factory( Speck.EVOKE ), GLINTS );
		}
		if (!shown && sparks != null && time >= RISEN) {
			shown = true;
			emitter( hero.center().x - SPREAD, hero.y - 12 - SPREAD, SPREAD * 2, SPREAD * 2 ).burst( sparks, SPARKS );
		}
		place();
	}
}
