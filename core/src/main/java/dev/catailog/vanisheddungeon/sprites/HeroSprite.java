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

package dev.catailog.vanisheddungeon.sprites;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.GhostMode;
import dev.catailog.vanisheddungeon.actors.buffs.HeroDisguise;
import dev.catailog.vanisheddungeon.actors.buffs.RatForm;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.actors.hero.HeroClass;
import dev.catailog.vanisheddungeon.scenes.GameScene;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.RectF;

public class HeroSprite extends CharSprite {
	
	//영웅 스프라이트시트 기하의 기준값은 여기
	//시트는 FRAME_WIDTH x FRAME_HEIGHT 칸의 격자이고 각 행이 갑옷 티어 하나
	//DEFAULT_TIER+1행보다 적은 시트도 있음(film() 보면 됨). 한 행뿐인 시트는 모든 갑옷 티어가 공유하며
	//티어별 갑옷 그림이 없는 직업이 이렇게 그려짐
	public static final int FRAME_WIDTH		= 12;
	public static final int FRAME_HEIGHT		= 15;
	public static final int RAT_FRAME_WIDTH	= 16;

	//armour tier row shown when no specific tier applies: menu icons, summoned copies
	public static final int DEFAULT_TIER	= 6;

	private static final int RUN_FRAMERATE	= 20;

	private static final float GHOST_ALPHA	= 0.5f;


	private Animation fly;
	private Animation read;

	public HeroSprite() {
		super();
		
		texture( sheetFor( Dungeon.hero ) );
		updateArmor();
		
		link( Dungeon.hero );

		stand();
	}

	private void stand() {
		if (GhostMode.active()) {
			idle();
			alpha( GHOST_ALPHA );
		} else if (Dungeon.hero.isAlive()) {
			idle();
		} else {
			die();
		}
	}

	@Override
	protected boolean hovers() {
		return super.hovers() || GhostMode.active() || ch != null && ch.flying;
	}

	public void disguise(HeroClass cls){
		texture( cls.spritesheet() );
		updateArmor();
	}

	private String shownSheet;
	private int shownTier;

	//바뀌었을 때만 갈아입힌다. 매번 하면 하던 동작이 끊긴다
	public void followLook(){
		String sheet = sheetFor( (Hero) ch );
		int tier = ((Hero) ch).tier();
		if (sheet.equals( shownSheet ) && tier == shownTier) return;
		boolean first = shownSheet == null;
		shownSheet = sheet;
		shownTier = tier;
		if (!first) refreshLook();
	}

	public void refreshLook(){
		texture( sheetFor( (Hero) ch ) );
		updateArmor();
	}

	public static String sheetFor( Hero hero ){
		if (hero != null && hero.buff( RatForm.class ) != null) return Assets.Sprites.HERO_RAT;
		return look( hero ).spritesheet();
	}

	private void glow( float amount ){
		ra = ga = ba = amount;
	}
	
	public void updateArmor() {

		TextureFilm film = film( texture, Dungeon.hero.tier() );
		
		idle = idleOf( film );

		run = runOf( film );

		die = new Animation( 20, false );
		die.frames( film, 8, 9, 10, 11, 12, 11 );

		attack = attackOf( film );
		
		zap = attack.clone();
		
		operate = new Animation( 8, false );
		operate.frames( film, 16, 17, 16, 17 );
		
		fly = new Animation( 1, true );
		fly.frames( film, 18 );

		read = new Animation( 20, false );
		read.frames( film, 19, 20, 20, 20, 20, 20, 20, 20, 20, 19 );
		
		stand();
	}
	
	@Override
	public void place( int p ) {
		super.place( p );
		if (Game.scene() instanceof GameScene) Camera.main.panFollow(this, 5f);
	}

	@Override
	public void move( int from, int to ) {
		super.move( from, to );
		if (ch != null && ch.flying) {
			play( fly );
		}
		Camera.main.panFollow(this, 20f);
	}

	@Override
	public void slide( int from, int to ) {
		super.slide( from, to );
		Camera.main.panFollow(this, 20f);
	}

	@Override
	public void idle() {
		super.idle();
		if (ch != null && ch.flying) {
			play( fly );
		}
	}

	@Override
	public void jump( int from, int to, float height, float duration,  Callback callback ) {
		super.jump( from, to, height, duration, callback );
		play( fly );
		Camera.main.panFollow(this, 20f);
	}

	public synchronized void read() {
		animCallback = new Callback() {
			@Override
			public void call() {
				idle();
				ch.onOperateComplete();
			}
		};
		play( read );
	}

	@Override
	public void bloodBurstA(PointF from, int damage) {
		//Does nothing.
	}

	@Override
	public void update() {
		sleeping = ch.isAlive() && ((Hero)ch).resting;

		super.update();
	}

	public void sprint( float speed ) {
		run.delay = 1f / speed / RUN_FRAMERATE;
	}
	
	//영웅 스프라이트시트의 갑옷 티어 행 하나를 FRAME_WIDTH x FRAME_HEIGHT 프레임으로 다루는
	//TextureFilm, 시트 자체 크기에서 계산함
	//요청한 티어보다 행이 적은 시트는 마지막 행으로 제한되니
	//한 행짜리 시트는 어떤 티어를 물어도 항상 0행
	public static TextureFilm film( SmartTexture sheet, int tier ) {
		TextureFilm rows = new TextureFilm( sheet, sheet.width, FRAME_HEIGHT );
		int rowCount = sheet.height / FRAME_HEIGHT;
		int row = Math.min( tier, rowCount - 1 );
		return new TextureFilm( rows, row, frameWidth( sheet ), FRAME_HEIGHT );
	}

	public static int frameWidth( SmartTexture sheet ) {
		return sheet == TextureCache.get( Assets.Sprites.HERO_RAT ) ? RAT_FRAME_WIDTH : FRAME_WIDTH;
	}

	//a single hero-sprite frame: column `frame` of the given armour-tier row
	public static RectF frame( SmartTexture sheet, int tier, int frame ) {
		return film( sheet, tier ).get( frame );
	}

	public static HeroClass look( Hero hero ){
		HeroDisguise disguise = hero.buff(HeroDisguise.class);
		return disguise != null ? disguise.getDisguise() : hero.heroClass;
	}

	public static Image avatar( Hero hero ){
		Image avatar = new Image( sheetFor( hero ) );
		avatar.frame( frame( avatar.texture, hero.tier(), 1 ) );
		return avatar;
	}

	public static Animation idleOf( TextureFilm film ){
		Animation idle = new Animation( 1, true );
		idle.frames( film, 0, 0, 0, 1, 0, 0, 1, 1 );
		return idle;
	}

	public static Animation runOf( TextureFilm film ){
		Animation run = new Animation( RUN_FRAMERATE, true );
		run.frames( film, 2, 3, 4, 5, 6, 7 );
		return run;
	}

	public static Animation attackOf( TextureFilm film ){
		Animation attack = new Animation( 15, false );
		attack.frames( film, 13, 14, 15, 0 );
		return attack;
	}

	public static MovieClip idleIcon( HeroClass cl, int armorTier ){
		SmartTexture sheet = TextureCache.get( cl.spritesheet() );
		return CharSprite.idleIcon( sheet, idleOf( film( sheet, armorTier ) ) );
	}

	public static Image avatar( HeroClass cl, int armorTier ) {
		Image avatar = new Image( cl.spritesheet() );
		avatar.frame( frame( avatar.texture, armorTier, 1 ) );
		return avatar;
	}
}
