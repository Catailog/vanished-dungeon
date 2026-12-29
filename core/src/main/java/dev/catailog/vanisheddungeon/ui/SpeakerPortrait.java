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

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.actors.mobs.Mob;
import dev.catailog.vanisheddungeon.actors.mobs.Moirai;
import dev.catailog.vanisheddungeon.actors.mobs.npcs.GorgonMerchant;
import dev.catailog.vanisheddungeon.items.quest.Pickaxe;
import dev.catailog.vanisheddungeon.items.quest.ThracianPickaxe;
import dev.catailog.vanisheddungeon.items.weapon.Weapon;
import dev.catailog.vanisheddungeon.items.weapon.melee.*;
import dev.catailog.vanisheddungeon.items.weapon.missiles.*;
import dev.catailog.vanisheddungeon.sprites.*;
import com.watabou.noosa.Image;
import com.watabou.noosa.RenderedText;
import com.watabou.noosa.TextureFilm;

//기록의 대사 앞에 붙는 말한 이의 얼굴. 기록 글 속에 글자 하나로 들어가 세이브에 남으므로 순서를 바꾸지 않는다
public enum SpeakerPortrait {

	SHOPKEEPER( ShopkeeperSprite.class ),
	GORGON_MERCHANT( GorgonMerchantSprite.class ),
	IMP( ImpSprite.class ),
	GHOST( GhostSprite.class ),
	WANDMAKER( WandmakerSprite.class ),
	RAT_KING( RatKingSprite.class, SmintheusSprite.class ),
	GOO( GooSprite.class ),
	GUARD( GuardSprite.class ),
	TENGU( TenguSprite.class ),
	DM300( DM300Sprite.class ),
	DWARF_KING( KingSprite.class ),
	YOG( YogSprite.class ),
	TORMENTED_SPIRIT( TormentedSpiritSprite.class ),
	SHINOBI( ShinobiSprite.class ),
	IASON( IasonSprite.class ),
	CORE_FLAME( CoreFlameSprite.class ),
	DEMON_GLADIATOR( DemonGladiatorSprite.class ),
	DEVOURED_KING( DevouredKingSprite.class ),
	CLOTHO,
	LACHESIS,
	ATROPOS,
	SISYPHUS( SisyphusSprite.class ),
	AION( AionSprite.class ),

	BAMBOO_SPEAR( BambooSpear.class ), BUCKLER( Buckler.class ), CUDGEL( Cudgel.class ),
	DAGGER( Dagger.class ), EVIL_SWORD( EvilSword.class ), GLOVES( Gloves.class ),
	RAPIER( Rapier.class ), THRESHING_FLAIL( ThreshingFlail.class ), WORN_SHORTSWORD( WornShortsword.class ),
	DIRK( Dirk.class ), HAND_AXE( HandAxe.class ), IRON_KNUCKLES( IronKnuckles.class ),
	QUARTERSTAFF( Quarterstaff.class ), SHORTSWORD( Shortsword.class ), SICKLE( Sickle.class ),
	SPEAR( Spear.class ), WOODEN_SHIELD( WoodenShield.class ), BILLHOOK( Billhook.class ),
	KUKRI( Kukri.class ), MACE( Mace.class ), ROUND_SHIELD( RoundShield.class ),
	SAI( Sai.class ), SCIMITAR( Scimitar.class ), SWORD( Sword.class ),
	TONFA( Tonfa.class ), WHIP( Whip.class ), ASSASSINS_BLADE( AssassinsBlade.class ),
	BATTLE_AXE( BattleAxe.class ), CROSSBOW( Crossbow.class ), FLAIL( Flail.class ),
	GLAIVE( Glaive.class ), KATANA( Katana.class ), KATAR( Katar.class ),
	KITE_SHIELD( KiteShield.class ), LONGSWORD( Longsword.class ), RUNIC_BLADE( RunicBlade.class ),
	GAUNTLET( Gauntlet.class ), GREAT_TACHI( GreatTachi.class ), GREATAXE( Greataxe.class ),
	GREATSHIELD( Greatshield.class ), GREATSWORD( Greatsword.class ), HALBERD( Halberd.class ),
	SHADOW_BLADE( ShadowBlade.class ), WAR_HAMMER( WarHammer.class ), WAR_SCYTHE( WarScythe.class ),
	THROWING_KNIFE( ThrowingKnife.class ), THROWING_SPIKE( ThrowingSpike.class ), THROWING_STONE( ThrowingStone.class ),
	FISHING_SPEAR( FishingSpear.class ), SHURIKEN( Shuriken.class ), THROWING_CLUB( ThrowingClub.class ),
	BOLAS( Bolas.class ), KUNAI( Kunai.class ), THROWING_MACE( ThrowingMace.class ),
	THROWING_SPEAR( ThrowingSpear.class ), HEAVY_BOOMERANG( HeavyBoomerang.class ), JAVELIN( Javelin.class ),
	THROWING_MORNING_STAR( ThrowingMorningStar.class ), THROWING_SICKLE( ThrowingSickle.class ), TOMAHAWK( Tomahawk.class ),
	FORCE_CUBE( ForceCube.class ), ONI_RING( OniRing.class ), THROWING_HAMMER( ThrowingHammer.class ),
	TRIDENT( Trident.class ), PICKAXE( Pickaxe.class ), THRACIAN_PICKAXE( ThracianPickaxe.class ),
	PANDORA( PandoraSprite.class );

	private static final int WIDTH = 11;
	private static final int HEIGHT = 7;
	//유니코드가 어떤 글자로도 쓰지 않는 자리
	private static final char FIRST = 0xE000;

	//몬스터는 스프라이트 클래스, 무기는 자기 클래스
	private final Class<?>[] looks;

	SpeakerPortrait( Class<?>... looks ) {
		this.looks = looks;
	}

	public String mark() {
		return String.valueOf( (char) (FIRST + ordinal()) );
	}

	//얼굴이 없는 상대면 null
	public static SpeakerPortrait of( Mob mob ) {
		if (mob instanceof Moirai) return valueOf( ((Moirai) mob).sister().name() );
		if (mob instanceof GorgonMerchant && !((GorgonMerchant) mob).revealed()) return SHOPKEEPER;
		return of( mob.spriteClass );
	}

	public static SpeakerPortrait of( Weapon weapon ) {
		return of( weapon.getClass() );
	}

	private static SpeakerPortrait of( Class<?> look ) {
		for (SpeakerPortrait p : values()) {
			for (Class<?> l : p.looks) {
				if (l == look) return p;
			}
		}
		return null;
	}

	static boolean isMark( String token ) {
		return token.length() == 1 && token.charAt( 0 ) >= FIRST && token.charAt( 0 ) < FIRST + values().length;
	}

	static RenderedText word( String mark ) {
		return new Word( mark.charAt( 0 ) - FIRST );
	}

	//글줄 속에서 낱말처럼 놓이는 그림. 글자색은 받지 않는다
	private static class Word extends RenderedText {

		//이웃한 대사의 얼굴끼리 붙지 않을 만큼만 줄을 넓힌다
		private static final float LINE_HEIGHT = 5.334f;

		private final Image face;

		Word( int cell ) {
			face = new Image( Assets.Interfaces.LOG_PORTRAITS );
			face.frame( new TextureFilm( face.texture, WIDTH, HEIGHT ).get( cell ) );
			width = WIDTH;
			height = LINE_HEIGHT;
			visible = true;
		}

		@Override
		public float width() {
			return WIDTH;
		}

		@Override
		public float height() {
			return LINE_HEIGHT;
		}

		@Override
		public void hardlight( int color ) {
		}

		@Override
		public void draw() {
			face.camera = camera();
			face.x = x;
			face.y = y - 1;
			face.am = am;
			face.aa = aa;
			face.draw();
		}
	}
}
